package com.caisseflow.app.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.CashBalanceEntity;
import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.repository.CashRegisterRepository;
import com.caisseflow.app.data.repository.OperationRepository;
import com.caisseflow.app.util.AppExecutors;
import com.caisseflow.app.util.DateUtils;

import java.math.BigDecimal;
import java.util.List;

public class DashboardViewModel extends ViewModel {

    private final OperationRepository operationRepository;
    private final CashRegisterRepository cashRegisterRepository;
    private final SessionManager sessionManager;
    private final AppExecutors executors;

    private final MutableLiveData<DashboardStats> stats = new MutableLiveData<>();
    private final MutableLiveData<Integer> selectedPeriodDays = new MutableLiveData<>(7);

    public DashboardViewModel(OperationRepository operationRepository,
                               CashRegisterRepository cashRegisterRepository,
                               SessionManager sessionManager,
                               AppExecutors executors) {
        this.operationRepository = operationRepository;
        this.cashRegisterRepository = cashRegisterRepository;
        this.sessionManager = sessionManager;
        this.executors = executors;
        loadStats(7);
    }

    public String getUserName() {
        return sessionManager.getUserName();
    }

    public LiveData<DashboardStats> getStats() {
        return stats;
    }

    public LiveData<Integer> getSelectedPeriodDays() {
        return selectedPeriodDays;
    }

    public LiveData<List<CashBalanceEntity>> observeCashBalances() {
        return cashRegisterRepository.observeBalances();
    }

    public LiveData<List<CashClosureEntity>> observeOpenClosures() {
        return cashRegisterRepository.observeOpenClosures();
    }

    public LiveData<Integer> observePendingSyncCount() {
        return operationRepository.observePendingSyncCount();
    }

    public LiveData<Integer> observeConflictCount() {
        return operationRepository.observeConflictCount();
    }

    public LiveData<List<OperationEntity>> observeRecentOperations() {
        return operationRepository.observeRecent(5);
    }

    public void loadStats(int periodDays) {
        selectedPeriodDays.setValue(periodDays);
        executors.diskIO().execute(() -> {
            long from = DateUtils.startOfPeriod(periodDays);
            long to = DateUtils.endOfDay(System.currentTimeMillis());
            List<OperationEntity> operations = operationRepository.getValidatedBetweenSync(from, to);

            long todayFrom = DateUtils.startOfDay(System.currentTimeMillis());
            long todayTo = DateUtils.endOfDay(System.currentTimeMillis());
            int todayCount = operationRepository.getValidatedBetweenSync(todayFrom, todayTo).size();

            DashboardStats result = new DashboardStats();
            result.totalOperations = operations.size();
            result.todayOperations = todayCount;
            for (OperationEntity op : operations) {
                BigDecimal amount = op.getAmount() != null ? op.getAmount() : BigDecimal.ZERO;
                result.totalVolume = result.totalVolume.add(amount);

                result.volumeByCurrency.merge(op.getSourceCurrency(), amount, BigDecimal::add);

                String typeKey = op.getType() != null ? op.getType().name() : "AUTRE";
                result.volumeByType.merge(typeKey, amount, BigDecimal::add);

                String dayKey = DateUtils.isoDateFromMillis(op.getCreatedAt());
                result.volumeByDay.merge(dayKey, amount, BigDecimal::add);
            }
            stats.postValue(result);
        });
    }
}
