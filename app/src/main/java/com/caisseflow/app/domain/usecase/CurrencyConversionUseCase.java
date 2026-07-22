package com.caisseflow.app.domain.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CurrencyConversionUseCase {

    public BigDecimal convert(BigDecimal amount, BigDecimal rate) {
        if (amount == null || rate == null) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal totalWithCommission(BigDecimal convertedAmount, BigDecimal commission) {
        BigDecimal safeCommission = commission == null ? BigDecimal.ZERO : commission;
        BigDecimal safeConverted = convertedAmount == null ? BigDecimal.ZERO : convertedAmount;
        return safeConverted.add(safeCommission).setScale(2, RoundingMode.HALF_UP);
    }
}
