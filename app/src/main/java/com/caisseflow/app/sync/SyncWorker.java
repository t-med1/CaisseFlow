package com.caisseflow.app.sync;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.caisseflow.app.R;
import com.caisseflow.app.data.local.AppDatabase;
import com.caisseflow.app.data.local.dao.CashClosureDao;
import com.caisseflow.app.data.local.dao.OperationDao;
import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.data.remote.firebase.FirebaseSyncManager;
import com.caisseflow.app.domain.model.SyncStatus;
import com.caisseflow.app.notification.NotificationHelper;
import com.caisseflow.app.util.Constants;
import com.caisseflow.app.util.NetworkUtils;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class SyncWorker extends Worker {

    private static final String TAG = "SyncWorker";
    private static final long CALLBACK_TIMEOUT_SECONDS = 15L;

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        if (!NetworkUtils.isConnected(context)) {
            return Result.retry();
        }

        AppDatabase database = AppDatabase.getInstance(context);
        OperationDao operationDao = database.operationDao();
        CashClosureDao cashClosureDao = database.cashClosureDao();
        FirebaseSyncManager syncManager = new FirebaseSyncManager();

        boolean allSucceeded = true;
        boolean anyConflict = false;

        for (OperationEntity operation : operationDao.getPendingSyncSync()) {
            SyncOutcome outcome = syncOperation(syncManager, operationDao, operation);
            if (outcome == SyncOutcome.CONFLICT) {
                anyConflict = true;
            } else if (outcome == SyncOutcome.FAILED) {
                allSucceeded = false;
            }
        }

        for (CashClosureEntity closure : cashClosureDao.getPendingSyncSync()) {
            boolean success = pushClosureBlocking(syncManager, closure);
            if (success) {
                closure.setSyncStatus(SyncStatus.SYNCED);
                cashClosureDao.update(closure);
            } else {
                allSucceeded = false;
            }
        }

        if (anyConflict) {
            NotificationHelper.createNotificationChannel(context);
            NotificationHelper.showNotification(context, Constants.NOTIF_ID_SYNC_CONFLICT,
                    context.getString(R.string.notif_sync_conflict_title),
                    context.getString(R.string.notif_sync_conflict_body));
        }

        return allSucceeded ? Result.success() : Result.retry();
    }

    private enum SyncOutcome {SUCCESS, CONFLICT, FAILED}

    private SyncOutcome syncOperation(FirebaseSyncManager syncManager, OperationDao operationDao, OperationEntity operation) {
        Long remoteUpdatedAt = checkRemoteTimestampBlocking(syncManager, operation);
        if (remoteUpdatedAt != null && remoteUpdatedAt > operation.getUpdatedAt()) {
            operation.setSyncStatus(SyncStatus.CONFLICT);
            operationDao.update(operation);
            Log.w(TAG, "Conflit détecté sur l'opération " + operation.getId());
            return SyncOutcome.CONFLICT;
        }

        boolean success = pushOperationBlocking(syncManager, operation);
        if (success) {
            operation.setSyncStatus(SyncStatus.SYNCED);
            operationDao.update(operation);
            return SyncOutcome.SUCCESS;
        }
        return SyncOutcome.FAILED;
    }

    private Long checkRemoteTimestampBlocking(FirebaseSyncManager syncManager, OperationEntity operation) {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Long> result = new AtomicReference<>(null);
        syncManager.checkRemoteOperationTimestamp(operation, value -> {
            result.set(value);
            latch.countDown();
        });
        awaitQuietly(latch);
        return result.get();
    }

    private boolean pushOperationBlocking(FirebaseSyncManager syncManager, OperationEntity operation) {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean success = new AtomicBoolean(false);
        syncManager.pushOperation(operation, (isSuccess, errorMessage) -> {
            success.set(isSuccess);
            if (!isSuccess) {
                Log.w(TAG, "Échec de synchro opération " + operation.getId() + " : " + errorMessage);
            }
            latch.countDown();
        });
        awaitQuietly(latch);
        return success.get();
    }

    private boolean pushClosureBlocking(FirebaseSyncManager syncManager, CashClosureEntity closure) {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean success = new AtomicBoolean(false);
        syncManager.pushClosure(closure, (isSuccess, errorMessage) -> {
            success.set(isSuccess);
            if (!isSuccess) {
                Log.w(TAG, "Échec de synchro clôture " + closure.getId() + " : " + errorMessage);
            }
            latch.countDown();
        });
        awaitQuietly(latch);
        return success.get();
    }

    private void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await(CALLBACK_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
