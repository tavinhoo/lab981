package com.lab981.model;

import java.math.BigDecimal;

public enum Unit {
    METERS("m", 0), CENTIMETERS("cm", 2), MILLIMETERS("mm", 3);

    private final String symbol;
    private final int power;

    Unit(String symbol, int power) {
        this.symbol = symbol;
        this.power = power;
    }

    public BigDecimal convert(BigDecimal meters) {
        return meters.scaleByPowerOfTen(power);
    }

    @Override
    public String toString() {
        return symbol;
    }
}
