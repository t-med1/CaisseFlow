package com.caisseflow.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.caisseflow.app.data.local.AppDatabase;
import com.caisseflow.app.data.local.dao.CashBalanceDao;
import com.caisseflow.app.data.local.dao.OperationDao;
import com.caisseflow.app.data.local.entity.CashBalanceEntity;
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.domain.model.OperationStatus;
import com.caisseflow.app.domain.model.SyncStatus;
import com.caisseflow.app.sync.SyncScheduler;
import com.caisseflow.app.util.AppExecutors;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class OperationRepository {

    public interface OperationCallback {
        void onSuccess(OperationEntity operation);

        void onError(String message);
    }

    private final AppDatabase database;
    private final OperationDao operationDao;
    private final CashBalanceDao cashBalanceDao;
    private final AppExecutors executors;
    private final Context appContext;

    public OperationRepository(AppDatabase database, AppExecutors executors, Context appContext) {
        this.database = database;
        this.operationDao = database.operationDao();
        this.cashBalanceDao = database.cashBalanceDao();
        this.executors = executors;
        this.appContext = appContext.getApplicationContext();
    }

    public LiveData<List<OperationEntity>> observeFiltered(String typeFilter, String query, long fromMillis, long toMillis) {
        return operationDao.observeFiltered(typeFilter, query, fromMillis, toMillis);
    }

    public LiveData<List<OperationEntity>> observeAll() {
        return operationDao.observeAll();
    }

    public LiveData<OperationEntity> observeById(String id) {
        return operationDao.observeById(id);
    }

    public LiveData<Integer> observePendingSyncCount() {
        return operationDao.observePendingSyncCount();
    }

    public LiveData<Integer> observeConflictCount() {
        return operationDao.observeConflictCount();
    }

    public LiveData<List<OperationEntity>> observeRecent(int limit) {
        return operationDao.observeRecent(limit);
    }

    public List<OperationEntity> getValidatedBetweenSync(long fromMillis, long toMillis) {
        return operationDao.getValidatedBetweenSync(fromMillis, toMillis);
    }

    public boolean hasSufficientBalanceSync(String currencyCode, BigDecimal amount) {
        CashBalanceEntity balance = cashBalanceDao.getByCurrencySync(currencyCode);
        BigDecimal current = balance != null && balance.getAmount() != null ? balance.getAmount() : BigDecimal.ZERO;
        return current.compareTo(amount) >= 0;
    }

    public void createOperation(OperationEntity operation, OperationCallback callback) {
        executors.diskIO().execute(() -> {
            try {
                long now = System.currentTimeMillis();
                if (operation.getId() == null || operation.getId().isEmpty()) {
                    operation.setId(UUID.randomUUID().toString());
                }
                operation.setCreatedAt(now);
                operation.setUpdatedAt(now);
                operation.setSyncStatus(SyncStatus.PENDING);

                database.runInTransaction(() -> {
                    operationDao.insert(operation);
                    applyBalanceEffect(operation, 1);
                });

                executors.mainThread(() -> callback.onSuccess(operation));
                SyncScheduler.enqueueImmediateSync(appContext);
            } catch (Exception e) {
                executors.mainThread(() -> callback.onError(e.getMessage() != null ? e.getMessage() : "Erreur lors de l'enregistrement"));
            }
        });
    }

    public void cancelOperation(String operationId, OperationCallback callback) {
        executors.diskIO().execute(() -> {
            try {
                OperationEntity operation = operationDao.getByIdSync(operationId);
                if (operation == null) {
                    executors.mainThread(() -> callback.onError("OPERATION_NOT_FOUND"));
                    return;
                }
                if (operation.getStatus() == OperationStatus.ANNULEE) {
                    executors.mainThread(() -> callback.onError("ALREADY_CANCELLED"));
                    return;
                }

                long now = System.currentTimeMillis();
                database.runInTransaction(() -> {
                    applyBalanceEffect(operation, -1);
                    operation.setStatus(OperationStatus.ANNULEE);
                    operation.setUpdatedAt(now);
                    operation.setSyncStatus(SyncStatus.PENDING);
                    operationDao.update(operation);
                });

                executors.mainThread(() -> callback.onSuccess(operation));
                SyncScheduler.enqueueImmediateSync(appContext);
            } catch (Exception e) {
                executors.mainThread(() -> callback.onError(e.getMessage() != null ? e.getMessage() : "Erreur lors de l'annulation"));
            }
        });
    }

    private void applyBalanceEffect(OperationEntity op, int sign) {
        BigDecimal amount = (op.getAmount() != null ? op.getAmount() : BigDecimal.ZERO).multiply(BigDecimal.valueOf(sign));
        BigDecimal commission = (op.getCommission() != null ? op.getCommission() : BigDecimal.ZERO).multiply(BigDecimal.valueOf(sign));
        BigDecimal rate = op.getRateApplied();

        adjustBalance(op.getSourceCurrency(), commission);

        switch (op.getType()) {
            case DEPOT:
                adjustBalance(op.getSourceCurrency(), amount);
                break;
            case RETRAIT:
                adjustBalance(op.getSourceCurrency(), amount.negate());
                break;
            case TRANSFERT_ENVOI:
                adjustBalance(op.getSourceCurrency(), amount);
                break;
            case TRANSFERT_RECEPTION: {
                BigDecimal payout = rate != null ? amount.multiply(rate) : amount;
                adjustBalance(op.getTargetCurrency(), payout.negate());
                break;
            }
            case CHANGE: {
                BigDecimal converted = rate != null ? amount.multiply(rate) : amount;
                adjustBalance(op.getSourceCurrency(), amount);
                adjustBalance(op.getTargetCurrency(), converted.negate());
                break;
            }
        }
    }

    private void adjustBalance(String currencyCode, BigDecimal delta) {
        if (currencyCode == null || currencyCode.isEmpty()) {
            return;
        }
        CashBalanceEntity balance = cashBalanceDao.getByCurrencySync(currencyCode);
        BigDecimal current = balance != null && balance.getAmount() != null ? balance.getAmount() : BigDecimal.ZERO;
        BigDecimal updated = current.add(delta);
        cashBalanceDao.upsert(new CashBalanceEntity(currencyCode, updated, System.currentTimeMillis()));
    }
}
