package com.caisseflow.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.caisseflow.app.domain.model.ClosureStatus;
import com.caisseflow.app.domain.model.SyncStatus;

import java.math.BigDecimal;

@Entity(tableName = "cash_closures")
public class CashClosureEntity {

    @PrimaryKey
    @NonNull
    private String id = "";

    @ColumnInfo(name = "closure_date")
    private String closureDate;

    @ColumnInfo(name = "agent_id")
    private String agentId;

    @ColumnInfo(name = "agent_name")
    private String agentName;

    @NonNull
    @ColumnInfo(name = "currency_code")
    private String currencyCode = "";

    @ColumnInfo(name = "theoretical_amount")
    private BigDecimal theoreticalAmount;

    @ColumnInfo(name = "real_amount")
    private BigDecimal realAmount;

    @ColumnInfo(name = "difference")
    private BigDecimal difference;

    @ColumnInfo(name = "status")
    private ClosureStatus status;

    @ColumnInfo(name = "notes", defaultValue = "")
    private String notes;

    @ColumnInfo(name = "opened_at")
    private long openedAt;

    @ColumnInfo(name = "closed_at")
    private long closedAt;

    @ColumnInfo(name = "sync_status")
    private SyncStatus syncStatus;

    public CashClosureEntity() {
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public String getClosureDate() {
        return closureDate;
    }

    public void setClosureDate(String closureDate) {
        this.closureDate = closureDate;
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

    @NonNull
    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(@NonNull String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public BigDecimal getTheoreticalAmount() {
        return theoreticalAmount;
    }

    public void setTheoreticalAmount(BigDecimal theoreticalAmount) {
        this.theoreticalAmount = theoreticalAmount;
    }

    public BigDecimal getRealAmount() {
        return realAmount;
    }

    public void setRealAmount(BigDecimal realAmount) {
        this.realAmount = realAmount;
    }

    public BigDecimal getDifference() {
        return difference;
    }

    public void setDifference(BigDecimal difference) {
        this.difference = difference;
    }

    public ClosureStatus getStatus() {
        return status;
    }

    public void setStatus(ClosureStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(long openedAt) {
        this.openedAt = openedAt;
    }

    public long getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(long closedAt) {
        this.closedAt = closedAt;
    }

    public SyncStatus getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(SyncStatus syncStatus) {
        this.syncStatus = syncStatus;
    }
}
