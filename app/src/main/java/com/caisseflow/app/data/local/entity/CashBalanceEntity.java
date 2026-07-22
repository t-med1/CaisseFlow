package com.caisseflow.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

@Entity(tableName = "cash_balances")
public class CashBalanceEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "currency_code")
    private String currencyCode = "";

    @ColumnInfo(name = "amount")
    private BigDecimal amount;

    @ColumnInfo(name = "updated_at")
    private long updatedAt;

    public CashBalanceEntity() {
    }

    @Ignore
    public CashBalanceEntity(@NonNull String currencyCode, BigDecimal amount, long updatedAt) {
        this.currencyCode = currencyCode;
        this.amount = amount;
        this.updatedAt = updatedAt;
    }

    @NonNull
    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(@NonNull String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
