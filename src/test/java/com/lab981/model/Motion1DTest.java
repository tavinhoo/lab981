package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Motion1DTest {
    @Test void constantVelocityAndObserver() {
        Motion1D original = new Motion1D(2, -3, 0, 5);
        Motion1D relative = original.relativeTo(1, -4);
        assertEquals(1, relative.position(0));
        assertEquals(6, relative.position(5));
        assertEquals(1, relative.velocity(5));
        assertEquals(5, relative.distance(5));
        assertEquals(-15, original.displacement(5));
        assertTrue(Double.isNaN(original.averageVelocity(0)));
        assertEquals(3, original.averageSpeed(5));
        assertEquals(0, new Motion1D(1, 0, 0, 3).distance(3));
    }

    @Test void graphSamplesIncludeEndAndSlopeMatchesVelocity() {
        Motion1D motion = new Motion1D(1, -2, 0, 7);
        var points = Samples.evaluate(motion.duration(), motion::position);
        assertEquals(Samples.MAX, points.size());
        assertEquals(7, points.getLast().time());
        assertEquals(motion.position(7), points.getLast().value());
        assertEquals(-2, (points.getLast().value() - points.getFirst().value()) / 7, 1e-12);
        assertEquals(motion.displacement(7), motion.velocity(0) * 7, 1e-12);
        assertEquals(1, Samples.evaluate(0, motion::position).size());
    }

    @Test void invalidMotionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Motion1D(0, Double.NaN, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> new Motion1D(0, 0, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> new Motion1D(0, 1e308, 0, 1));
    }
}
