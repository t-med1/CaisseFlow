package com.caisseflow.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.caisseflow.app.domain.model.OperationStatus;
import com.caisseflow.app.domain.model.OperationType;
import com.caisseflow.app.domain.model.SyncStatus;

import java.math.BigDecimal;

@Entity(tableName = "operations")
public class OperationEntity {

    @PrimaryKey
    @NonNull
    private String id = "";

    @ColumnInfo(name = "type")
    private OperationType type;

    @ColumnInfo(name = "amount")
    private BigDecimal amount;

    @NonNull
    @ColumnInfo(name = "source_currency")
    private String sourceCurrency = "";

    @NonNull
    @ColumnInfo(name = "target_currency")
    private String targetCurrency = "";

    @ColumnInfo(name = "rate_applied")
    private BigDecimal rateApplied;

    @ColumnInfo(name = "commission")
    private BigDecimal commission;

    @ColumnInfo(name = "client_name")
    private String clientName;

    @ColumnInfo(name = "client_phone")
    private String clientPhone;

    @ColumnInfo(name = "agent_id")
    private String agentId;

    @ColumnInfo(name = "agent_name")
    private String agentName;

    @ColumnInfo(name = "status")
    private OperationStatus status;

    @ColumnInfo(name = "notes")
    private String notes;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @ColumnInfo(name = "updated_at")
    private long updatedAt;

    @ColumnInfo(name = "sync_status")
    private SyncStatus syncStatus;

    public OperationEntity() {
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public OperationType getType() {
        return type;
    }

    public void setType(OperationType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    @NonNull
    public String getSourceCurrency() {
        return sourceCurrency;
    }

    public void setSourceCurrency(@NonNull String sourceCurrency) {
        this.sourceCurrency = sourceCurrency;
    }

    @NonNull
    public String getTargetCurrency() {
        return targetCurrency;
    }

    public void setTargetCurrency(@NonNull String targetCurrency) {
        this.targetCurrency = targetCurrency;
    }

    public BigDecimal getRateApplied() {
        return rateApplied;
    }

    public void setRateApplied(BigDecimal rateApplied) {
        this.rateApplied = rateApplied;
    }

    public BigDecimal getCommission() {
        return commission;
    }

    public void setCommission(BigDecimal commission) {
        this.commission = commission;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientPhone() {
        return clientPhone;
    }

    public void setClientPhone(String clientPhone) {
        this.clientPhone = clientPhone;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public OperationStatus getStatus() {
        return status;
    }

    public void setStatus(OperationStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public SyncStatus getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(SyncStatus syncStatus) {
        this.syncStatus = syncStatus;
    }
}
