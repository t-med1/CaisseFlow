package com.caisseflow.app.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class CurrencyFormatter {

    private CurrencyFormatter() {
    }

    public static String format(BigDecimal amount, String currencyCode) {
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.FRANCE);
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        String value = format.format(amount.setScale(2, RoundingMode.HALF_UP));
        return value + " " + (currencyCode == null ? "" : currencyCode);
    }

    public static String formatSigned(BigDecimal amount, String currencyCode) {
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }
        String prefix = amount.signum() > 0 ? "+" : "";
        return prefix + format(amount, currencyCode);
    }

    public static BigDecimal parseInput(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return null;
        }
        try {
            String normalized = rawInput.trim().replace(",", ".");
            return new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
