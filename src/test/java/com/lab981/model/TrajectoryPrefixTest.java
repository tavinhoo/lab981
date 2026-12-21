package com.lab981.model;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrajectoryPrefixTest {
    @Test void revealsOnlyReachedSamplesAndTheExactCurrentPoint() {
        var samples = Samples.evaluate(6, t -> t * t);
        var start = Samples.prefix(samples, 6, 0, t -> new Samples.Point(t, t * t));
        assertEquals(1, start.size());
        var middle = Samples.prefix(samples, 6, 1.237, t -> new Samples.Point(t, t * t));
        assertEquals(1.237, middle.getLast().time());
        assertEquals(1.237 * 1.237, middle.getLast().value());
        assertTrue(middle.stream().allMatch(point -> point.time() <= 1.237));
        var backward = Samples.prefix(samples, 6, 0.5, t -> new Samples.Point(t, t * t));
        assertEquals(0.5, backward.getLast().time());
        assertTrue(backward.size() < middle.size());
        assertEquals(samples, Samples.prefix(samples, 6, 6, t -> new Samples.Point(t, t * t)));
        var zero = Samples.evaluate(0, t -> 2);
        assertEquals(zero, Samples.prefix(zero, 0, 0, t -> new Samples.Point(t, 2)));
    }

    @Test void walkingPathRevealsLegsAtReversalAndZeroLengthMovement() {
        WalkModel walk = new WalkModel();
        walk.move(BigDecimal.valueOf(3));
        walk.move(BigDecimal.ZERO);
        walk.move(BigDecimal.valueOf(-3));
        assertEquals(List.of(BigDecimal.ZERO), walk.pathThrough(BigDecimal.ZERO));
        assertEquals(List.of(BigDecimal.ZERO, BigDecimal.valueOf(3)), walk.pathThrough(BigDecimal.valueOf(3)));
        var prefix = walk.pathThrough(new BigDecimal("4.5"));
        assertEquals(3, prefix.size());
        assertEquals(0, prefix.getLast().compareTo(new BigDecimal("1.5")));
        assertEquals(0, walk.pathThrough(walk.distance()).getLast().signum());
    }
}
