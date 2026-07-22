package com.caisseflow.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.caisseflow.app.R;
import com.caisseflow.app.data.local.dao.CashBalanceDao;
import com.caisseflow.app.data.local.dao.CashClosureDao;
import com.caisseflow.app.data.local.entity.CashBalanceEntity;
import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.domain.model.ClosureStatus;
import com.caisseflow.app.domain.model.SyncStatus;
import com.caisseflow.app.domain.usecase.CashDiscrepancyUseCase;
import com.caisseflow.app.notification.NotificationHelper;
import com.caisseflow.app.sync.SyncScheduler;
import com.caisseflow.app.util.AppExecutors;
import com.caisseflow.app.util.Constants;
import com.caisseflow.app.util.DateUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class CashRegisterRepository {

    public interface ClosureCallback {
        void onSuccess(CashClosureEntity closure, boolean hasDiscrepancy);

        void onError(String message);
    }

    private final CashBalanceDao cashBalanceDao;
    private final CashClosureDao cashClosureDao;
    private final CashDiscrepancyUseCase discrepancyUseCase;
    private final AppExecutors executors;
    private final Context appContext;

    public CashRegisterRepository(CashBalanceDao cashBalanceDao, CashClosureDao cashClosureDao,
                                   AppExecutors executors, Context appContext) {
        this.cashBalanceDao = cashBalanceDao;
        this.cashClosureDao = cashClosureDao;
        this.discrepancyUseCase = new CashDiscrepancyUseCase();
        this.executors = executors;
        this.appContext = appContext.getApplicationContext();
    }

    public LiveData<List<CashBalanceEntity>> observeBalances() {
        return cashBalanceDao.observeAll();
    }

    public LiveData<CashBalanceEntity> observeBalance(String currencyCode) {
        return cashBalanceDao.observeByCurrency(currencyCode);
    }

    public LiveData<List<CashClosureEntity>> observeClosureHistory() {
        return cashClosureDao.observeAll();
    }

    public LiveData<List<CashClosureEntity>> observeOpenClosures() {
        return cashClosureDao.observeOpenClosures();
    }

    public boolean isAlreadyClosedTodaySync(String currencyCode) {
        return cashClosureDao.getForDateAndCurrencySync(DateUtils.todayIso(), currencyCode) != null;
    }

    public void createClosure(String currencyCode, BigDecimal realAmount, String agentId,
                               String agentName, String notes, ClosureCallback callback) {
        executors.diskIO().execute(() -> {
            try {
                CashBalanceEntity balance = cashBalanceDao.getByCurrencySync(currencyCode);
                BigDecimal theoretical = balance != null && balance.getAmount() != null
                        ? balance.getAmount() : BigDecimal.ZERO;
                BigDecimal difference = discrepancyUseCase.computeDifference(theoretical, realAmount);
                boolean discrepancy = discrepancyUseCase.hasDiscrepancy(difference);

                long now = System.currentTimeMillis();
                CashClosureEntity closure = new CashClosureEntity();
                closure.setId(UUID.randomUUID().toString());
                closure.setClosureDate(DateUtils.todayIso());
                closure.setAgentId(agentId);
                closure.setAgentName(agentName);
                closure.setCurrencyCode(currencyCode);
                closure.setTheoreticalAmount(theoretical);
                closure.setRealAmount(realAmount);
                closure.setDifference(difference);
                closure.setStatus(ClosureStatus.CLOTUREE);
                closure.setNotes(notes);
                closure.setOpenedAt(now);
                closure.setClosedAt(now);
                closure.setSyncStatus(SyncStatus.PENDING);

                cashClosureDao.insert(closure);

                if (discrepancy) {
                    NotificationHelper.createNotificationChannel(appContext);
                    NotificationHelper.showNotification(appContext, Constants.NOTIF_ID_DISCREPANCY,
                            appContext.getString(R.string.notif_discrepancy_title),
                            appContext.getString(R.string.notif_discrepancy_body));
                }

                boolean finalDiscrepancy = discrepancy;
                executors.mainThread(() -> callback.onSuccess(closure, finalDiscrepancy));
                SyncScheduler.enqueueImmediateSync(appContext);
            } catch (Exception e) {
                executors.mainThread(() -> callback.onError(e.getMessage() != null ? e.getMessage() : "Erreur lors de la clôture"));
            }
        });
    }
}
