package com.caisseflow.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.caisseflow.app.domain.model.RateSource;

import java.math.BigDecimal;

@Entity(
        tableName = "exchange_rates",
        indices = {@Index(value = {"base_code", "target_code"}, unique = true)}
)
public class ExchangeRateEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "base_code")
    private String baseCode = "";

    @NonNull
    @ColumnInfo(name = "target_code")
    private String targetCode = "";

    @ColumnInfo(name = "rate")
    private BigDecimal rate;

    @ColumnInfo(name = "fetched_at")
    private long fetchedAt;

    @ColumnInfo(name = "source")
    private RateSource source;

    public ExchangeRateEntity() {
    }

    @Ignore
    public ExchangeRateEntity(@NonNull String baseCode, @NonNull String targetCode, BigDecimal rate,
                               long fetchedAt, RateSource source) {
        this.baseCode = baseCode;
        this.targetCode = targetCode;
        this.rate = rate;
        this.fetchedAt = fetchedAt;
        this.source = source;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getBaseCode() {
        return baseCode;
    }

    public void setBaseCode(@NonNull String baseCode) {
        this.baseCode = baseCode;
    }

    @NonNull
    public String getTargetCode() {
        return targetCode;
    }

    public void setTargetCode(@NonNull String targetCode) {
        this.targetCode = targetCode;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public long getFetchedAt() {
        return fetchedAt;
    }

    public void setFetchedAt(long fetchedAt) {
        this.fetchedAt = fetchedAt;
    }

    public RateSource getSource() {
        return source;
    }

    public void setSource(RateSource source) {
        this.source = source;
    }
}
