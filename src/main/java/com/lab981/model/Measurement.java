package com.lab981.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Measurement {
    private Measurement() {}

    public static BigDecimal reading(BigDecimal length, BigDecimal resolution) {
        if (length.signum() < 0 || resolution.signum() <= 0) throw new IllegalArgumentException("range");
        return length.divide(resolution, 0, RoundingMode.HALF_UP).multiply(resolution);
    }

    public static BigDecimal uncertainty(BigDecimal resolution) {
        if (resolution.signum() <= 0) throw new IllegalArgumentException("range");
        return resolution.divide(BigDecimal.TWO);
    }

    public static int orderOfMagnitude(BigDecimal value) {
        if (value.signum() == 0) throw new IllegalArgumentException("number");
        BigDecimal normalized = value.abs().stripTrailingZeros();
        int exponent = normalized.precision() - normalized.scale() - 1;
        BigDecimal coefficient = normalized.scaleByPowerOfTen(-exponent);
        return coefficient.multiply(coefficient).compareTo(BigDecimal.TEN) >= 0 ? exponent + 1 : exponent;
    }

    public static BigDecimal secondsToMilliseconds(BigDecimal seconds) {
        return seconds.scaleByPowerOfTen(3);
    }
}
