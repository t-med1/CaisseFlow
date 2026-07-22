package com.caisseflow.app.ui.currency;

import java.math.BigDecimal;

public class CurrencyRateItem {
    public final String code;
    public final String name;
    public final boolean isBase;
    public final BigDecimal rate;
    public final long fetchedAt;

    public CurrencyRateItem(String code, String name, boolean isBase, BigDecimal rate, long fetchedAt) {
        this.code = code;
        this.name = name;
        this.isBase = isBase;
        this.rate = rate;
        this.fetchedAt = fetchedAt;
    }
}
