package com.caisseflow.app.util;

import android.util.Patterns;

import java.math.BigDecimal;

public final class InputValidator {

    private InputValidator() {
    }

    public static boolean isValidEmail(String email) {
        return email != null && !email.trim().isEmpty()
                && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.valueOf(Constants.MIN_OPERATION_AMOUNT)) >= 0;
    }
}
