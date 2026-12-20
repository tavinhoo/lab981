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

    @Test void stoppingAndReversal() {
        Motion1D motion = new Motion1D(0, 6, -2, 6);
        assertEquals(3, motion.stoppingTime());
        assertEquals(9, motion.position(3));
        assertEquals(0, motion.velocity(3));
        assertEquals(0, motion.displacement(6));
        assertEquals(18, motion.distance(6));
        assertEquals(-2, motion.averageAcceleration(6));
        assertEquals(3, motion.averageSpeed(6));
        assertEquals(0, motion.averageVelocity(6));
        var values = Samples.evaluate(6, motion::velocity);
        double area = 0;
        for (int i = 1; i < values.size(); i++) {
            var a = values.get(i - 1);
            var b = values.get(i);
            area += (a.value() + b.value()) / 2 * (b.time() - a.time());
        }
        assertEquals(motion.displacement(6), area, 1e-10);
        double t = 1.5;
        double slope = (motion.position(t + 0.001) - motion.position(t - 0.001)) / 0.002;
        assertEquals(motion.velocity(t), slope, 1e-9);
        assertEquals(motion.velocity(6) - motion.velocity(0), motion.acceleration() * 6);
    }

    @Test void invalidMotionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Motion1D(0, Double.NaN, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> new Motion1D(0, 0, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> new Motion1D(0, 1e308, 0, 1));
    }
}
