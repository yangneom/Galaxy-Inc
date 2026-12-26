package com.galaxyinc.service;

import java.math.BigDecimal;

public final class Validation {
    private Validation() {
    }

    public static String text(String value, String label, int maxLength) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty() || trimmed.length() > maxLength) {
            throw new ValidationException(label + " is required (up to " + maxLength + " characters).");
        }
        return trimmed;
    }

    public static String username(String value) {
        String name = value == null ? "" : value.trim().toLowerCase();
        if (!name.matches("[a-z0-9._]{3,40}")) {
            throw new ValidationException("Username needs 3 to 40 letters, numbers, dots or underscores.");
        }
        return name;
    }

    public static String password(String value) {
        if (value == null || value.length() < 8 || !value.matches(".*[A-Za-z].*") || !value.matches(".*\\d.*")) {
            throw new ValidationException("Password needs at least 8 characters with a letter and a number.");
        }
        return value;
    }

    public static BigDecimal amount(String value, String label, boolean allowZero) {
        try {
            BigDecimal amount = new BigDecimal(value.trim());
            boolean tooSmall = allowZero ? amount.signum() < 0 : amount.signum() <= 0;
            if (tooSmall || amount.scale() > 2 || amount.compareTo(new BigDecimal("1000000")) > 0) {
                throw new NumberFormatException();
            }
            return amount;
        } catch (NumberFormatException | NullPointerException error) {
            throw new ValidationException(label + " must be a " + (allowZero ? "zero or positive" : "positive") + " number.");
        }
    }

    public static int wholeNumber(String value, String label) {
        try {
            int number = Integer.parseInt(value.trim());
            if (number < 0 || number > 1_000_000) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException | NullPointerException error) {
            throw new ValidationException(label + " must be a whole number, zero or more.");
        }
    }
}
