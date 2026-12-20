package com.lab981.model;

import java.math.BigDecimal;

public final class Numbers {
    private Numbers() {}

    public static BigDecimal parse(String text, BigDecimal min, BigDecimal max) {
        String value = text.strip();
        if (!value.matches("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?")) {
            throw new IllegalArgumentException("number");
        }
        BigDecimal result;
        try {
            result = new BigDecimal(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("number");
        }
        double approximation = result.doubleValue();
        if (!Double.isFinite(approximation) || (approximation == 0 && result.signum() != 0)) {
            throw new IllegalArgumentException("number");
        }
        requireRange(result, min, max);
        return result.signum() == 0 ? BigDecimal.ZERO : result.stripTrailingZeros();
    }

    public static void requireRange(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            throw new IllegalArgumentException("range");
        }
    }
}
