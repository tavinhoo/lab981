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

    public record Sample(BigDecimal position, BigDecimal distance, int direction, boolean finished) {}

    public List<BigDecimal> pathThrough(BigDecimal traveled) {
        List<BigDecimal> path = new ArrayList<>();
        path.add(start());
        BigDecimal remaining = traveled;
        for (int i = 1; i < positions.size() && remaining.signum() > 0; i++) {
            BigDecimal from = positions.get(i - 1);
            BigDecimal delta = positions.get(i).subtract(from);
            if (delta.signum() == 0) continue;
            BigDecimal length = remaining.min(delta.abs());
            path.add(from.add(length.multiply(BigDecimal.valueOf(delta.signum()))));
            remaining = remaining.subtract(length);
        }
        return path;
    }

    public Sample sample(double fraction) {
        if (!(fraction >= 0 && fraction <= 1)) throw new IllegalArgumentException("range");
        BigDecimal traveled = distance.multiply(BigDecimal.valueOf(fraction));
        BigDecimal remaining = traveled;
        int direction = 1;
        for (int i = 1; i < positions.size(); i++) {
            BigDecimal from = positions.get(i - 1);
            BigDecimal delta = positions.get(i).subtract(from);
            if (delta.signum() == 0) continue;
            direction = delta.signum();
            if (remaining.compareTo(delta.abs()) < 0) {
                return new Sample(from.add(remaining.multiply(BigDecimal.valueOf(direction))), traveled, direction, false);
            }
            remaining = remaining.subtract(delta.abs());
        }
        return new Sample(current(), distance, direction, true);
    }

    public boolean challengeComplete() {
        return distance.compareTo(BigDecimal.valueOf(6)) == 0 && displacement().signum() == 0;
    }
}
