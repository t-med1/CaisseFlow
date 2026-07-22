package com.caisseflow.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "currencies")
public class CurrencyEntity {

    @PrimaryKey
    @NonNull
    private String code = "";

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "symbol")
    private String symbol;

    @ColumnInfo(name = "is_base")
    private boolean isBase;

    @ColumnInfo(name = "active")
    private boolean active;

    public CurrencyEntity() {
    }

    @Ignore
    public CurrencyEntity(@NonNull String code, String name, String symbol, boolean isBase, boolean active) {
        this.code = code;
        this.name = name;
        this.symbol = symbol;
        this.isBase = isBase;
        this.active = active;
    }

    @NonNull
    public String getCode() {
        return code;
    }

    public void setCode(@NonNull String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public boolean isBase() {
        return isBase;
    }

    public void setBase(boolean base) {
        isBase = base;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
