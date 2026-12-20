package com.lab981.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class WalkModel {
    public static final BigDecimal MIN = BigDecimal.TEN.negate();
    public static final BigDecimal MAX = BigDecimal.TEN;
    private final List<BigDecimal> positions = new ArrayList<>();
    private BigDecimal distance = BigDecimal.ZERO;

    public WalkModel() { reset(BigDecimal.ZERO); }

    public void reset(BigDecimal start) {
        Numbers.requireRange(start, MIN, MAX);
        positions.clear();
        positions.add(start);
        distance = BigDecimal.ZERO;
    }

    public void move(BigDecimal delta) {
        BigDecimal next = current().add(delta);
        Numbers.requireRange(next, MIN, MAX);
        positions.add(next);
        distance = distance.add(delta.abs());
    }

    public BigDecimal start() { return positions.getFirst(); }
    public BigDecimal current() { return positions.getLast(); }
    public BigDecimal distance() { return distance; }
    public BigDecimal displacement() { return current().subtract(start()); }
    public List<BigDecimal> positions() { return List.copyOf(positions); }

    public boolean challengeComplete() {
        return distance.compareTo(BigDecimal.valueOf(6)) == 0 && displacement().signum() == 0;
    }
}
