package com.caisseflow.app.domain.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CashDiscrepancyUseCase {

    private static final BigDecimal TOLERANCE = new BigDecimal("0.01");

    public BigDecimal computeDifference(BigDecimal theoreticalAmount, BigDecimal realAmount) {
        BigDecimal theoretical = theoreticalAmount == null ? BigDecimal.ZERO : theoreticalAmount;
        BigDecimal real = realAmount == null ? BigDecimal.ZERO : realAmount;
        return real.subtract(theoretical).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean hasDiscrepancy(BigDecimal difference) {
        return difference != null && difference.abs().compareTo(TOLERANCE) > 0;
    }
}
