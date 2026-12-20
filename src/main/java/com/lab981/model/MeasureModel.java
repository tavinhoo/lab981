package com.lab981.model;

import java.math.BigDecimal;

public final class MeasureModel {
    public static final BigDecimal MIN = BigDecimal.ZERO;
    public static final BigDecimal MAX = BigDecimal.TEN;
    private BigDecimal first;
    private BigDecimal second;

    public MeasureModel() { reset(); }

    public void reset() {
        first = BigDecimal.ONE;
        second = new BigDecimal("3.5");
    }

    public void setFirst(BigDecimal value) {
        Numbers.requireRange(value, MIN, MAX);
        first = value;
    }

    public void setSecond(BigDecimal value) {
        Numbers.requireRange(value, MIN, MAX);
        second = value;
    }

    public BigDecimal first() { return first; }
    public BigDecimal second() { return second; }
    public BigDecimal distance() { return second.subtract(first).abs(); }
}
