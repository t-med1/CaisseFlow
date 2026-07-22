package com.caisseflow.app.data.remote.firebase;

import androidx.annotation.NonNull;

import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.domain.model.ClosureStatus;
import com.caisseflow.app.domain.model.OperationStatus;
import com.caisseflow.app.domain.model.OperationType;
import com.caisseflow.app.domain.model.SyncStatus;
import com.caisseflow.app.util.Constants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseSyncManager {

    public interface SyncCallback {
        void onComplete(boolean success, String errorMessage);
    }

    public interface PullOperationsCallback {
        void onResult(List<OperationEntity> operations);

        void onError(String errorMessage);
    }

    public interface PullClosuresCallback {
        void onResult(List<CashClosureEntity> closures);

        void onError(String errorMessage);
    }

    public interface RemoteTimestampCallback {
        void onResult(Long remoteUpdatedAt);
    }

    private final DatabaseReference rootRef;

    public FirebaseSyncManager() {
        this.rootRef = FirebaseDatabase.getInstance(Constants.FIREBASE_DATABASE_URL).getReference();
    }

    public void checkRemoteOperationTimestamp(OperationEntity operation, RemoteTimestampCallback callback) {
        rootRef.child(Constants.FB_NODE_OPERATIONS)
                .child(safeAgentId(operation))
                .child(operation.getId())
                .child("updatedAt")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Long value = snapshot.getValue(Long.class);
                        callback.onResult(value);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onResult(null);
                    }
                });
    }

    public void pushOperation(OperationEntity operation, SyncCallback callback) {
        rootRef.child(Constants.FB_NODE_OPERATIONS)
                .child(safeAgentId(operation))
                .child(operation.getId())
                .setValue(operationToMap(operation))
                .addOnCompleteListener(task ->
                        callback.onComplete(task.isSuccessful(), errorOf(task.getException())));
    }

    public void pullAllOperations(PullOperationsCallback callback) {
        rootRef.child(Constants.FB_NODE_OPERATIONS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<OperationEntity> results = new ArrayList<>();
                        for (DataSnapshot agentNode : snapshot.getChildren()) {
                            for (DataSnapshot opNode : agentNode.getChildren()) {
                                OperationEntity entity = mapToOperation(opNode);
                                if (entity != null) {
                                    results.add(entity);
                                }
                            }
                        }
                        callback.onResult(results);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onError(error.getMessage());
                    }
                });
    }

    private String safeAgentId(OperationEntity operation) {
        return operation.getAgentId() != null ? operation.getAgentId() : "unknown";
    }

    private Map<String, Object> operationToMap(OperationEntity op) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", op.getId());
        map.put("type", op.getType() != null ? op.getType().name() : null);
        map.put("amount", op.getAmount() != null ? op.getAmount().toPlainString() : null);
        map.put("sourceCurrency", op.getSourceCurrency());
        map.put("targetCurrency", op.getTargetCurrency());
        map.put("rateApplied", op.getRateApplied() != null ? op.getRateApplied().toPlainString() : null);
        map.put("commission", op.getCommission() != null ? op.getCommission().toPlainString() : null);
        map.put("clientName", op.getClientName());
        map.put("clientPhone", op.getClientPhone());
        map.put("agentId", op.getAgentId());
        map.put("agentName", op.getAgentName());
        map.put("status", op.getStatus() != null ? op.getStatus().name() : null);
        map.put("notes", op.getNotes());
        map.put("createdAt", op.getCreatedAt());
        map.put("updatedAt", op.getUpdatedAt());
        return map;
    }

    private OperationEntity mapToOperation(DataSnapshot snapshot) {
        String id = getString(snapshot, "id");
        if (id == null) {
            return null;
        }
        OperationEntity entity = new OperationEntity();
        entity.setId(id);
        entity.setType(enumOrNull(getString(snapshot, "type"), OperationType.class));
        entity.setAmount(bigDecimalOrNull(getString(snapshot, "amount")));
        entity.setSourceCurrency(nullToEmpty(getString(snapshot, "sourceCurrency")));
        entity.setTargetCurrency(nullToEmpty(getString(snapshot, "targetCurrency")));
        entity.setRateApplied(bigDecimalOrNull(getString(snapshot, "rateApplied")));
        entity.setCommission(bigDecimalOrNull(getString(snapshot, "commission")));
        entity.setClientName(getString(snapshot, "clientName"));
        entity.setClientPhone(getString(snapshot, "clientPhone"));
        entity.setAgentId(getString(snapshot, "agentId"));
        entity.setAgentName(getString(snapshot, "agentName"));
        entity.setStatus(enumOrNull(getString(snapshot, "status"), OperationStatus.class));
        entity.setNotes(getString(snapshot, "notes"));
        Long createdAt = snapshot.child("createdAt").getValue(Long.class);
        Long updatedAt = snapshot.child("updatedAt").getValue(Long.class);
        entity.setCreatedAt(createdAt != null ? createdAt : 0L);
        entity.setUpdatedAt(updatedAt != null ? updatedAt : 0L);
        entity.setSyncStatus(SyncStatus.SYNCED);
        return entity;
    }

    public void pushClosure(CashClosureEntity closure, SyncCallback callback) {
        rootRef.child(Constants.FB_NODE_CASH_CLOSURES)
                .child(closure.getId())
                .setValue(closureToMap(closure))
                .addOnCompleteListener(task ->
                        callback.onComplete(task.isSuccessful(), errorOf(task.getException())));
    }

    public void pullAllClosures(PullClosuresCallback callback) {
        rootRef.child(Constants.FB_NODE_CASH_CLOSURES)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<CashClosureEntity> results = new ArrayList<>();
                        for (DataSnapshot node : snapshot.getChildren()) {
                            CashClosureEntity entity = mapToClosure(node);
                            if (entity != null) {
                                results.add(entity);
                            }
                        }
                        callback.onResult(results);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onError(error.getMessage());
                    }
                });
    }

    private Map<String, Object> closureToMap(CashClosureEntity closure) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", closure.getId());
        map.put("closureDate", closure.getClosureDate());
        map.put("agentId", closure.getAgentId());
        map.put("agentName", closure.getAgentName());
        map.put("currencyCode", closure.getCurrencyCode());
        map.put("theoreticalAmount", closure.getTheoreticalAmount() != null ? closure.getTheoreticalAmount().toPlainString() : null);
        map.put("realAmount", closure.getRealAmount() != null ? closure.getRealAmount().toPlainString() : null);
        map.put("difference", closure.getDifference() != null ? closure.getDifference().toPlainString() : null);
        map.put("status", closure.getStatus() != null ? closure.getStatus().name() : null);
        map.put("notes", closure.getNotes());
        map.put("openedAt", closure.getOpenedAt());
        map.put("closedAt", closure.getClosedAt());
        return map;
    }

    private CashClosureEntity mapToClosure(DataSnapshot snapshot) {
        String id = getString(snapshot, "id");
        if (id == null) {
            return null;
        }
        CashClosureEntity entity = new CashClosureEntity();
        entity.setId(id);
        entity.setClosureDate(getString(snapshot, "closureDate"));
        entity.setAgentId(getString(snapshot, "agentId"));
        entity.setAgentName(getString(snapshot, "agentName"));
        entity.setCurrencyCode(nullToEmpty(getString(snapshot, "currencyCode")));
        entity.setTheoreticalAmount(bigDecimalOrNull(getString(snapshot, "theoreticalAmount")));
        entity.setRealAmount(bigDecimalOrNull(getString(snapshot, "realAmount")));
        entity.setDifference(bigDecimalOrNull(getString(snapshot, "difference")));
        entity.setStatus(enumOrNull(getString(snapshot, "status"), ClosureStatus.class));
        entity.setNotes(getString(snapshot, "notes"));
        Long openedAt = snapshot.child("openedAt").getValue(Long.class);
        Long closedAt = snapshot.child("closedAt").getValue(Long.class);
        entity.setOpenedAt(openedAt != null ? openedAt : 0L);
        entity.setClosedAt(closedAt != null ? closedAt : 0L);
        entity.setSyncStatus(SyncStatus.SYNCED);
        return entity;
    }

    private String getString(DataSnapshot snapshot, String key) {
        return snapshot.child(key).getValue(String.class);
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private BigDecimal bigDecimalOrNull(String value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private <E extends Enum<E>> E enumOrNull(String value, Class<E> enumClass) {
        if (value == null) {
            return null;
        }
        try {
            return Enum.valueOf(enumClass, value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String errorOf(Exception exception) {
        return exception != null ? exception.getMessage() : null;
    }
}
