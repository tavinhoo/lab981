package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VerticalMotionTest {
    @Test void droppedObjectAndDifferentGravity() {
        VerticalMotion earth = new VerticalMotion(5, 0, 9.81);
        VerticalMotion moon = new VerticalMotion(5, 0, 1.62);
        assertEquals(Math.sqrt(10 / 9.81), earth.duration(), 1e-12);
        assertTrue(moon.duration() > earth.duration());
        assertEquals(5, earth.height(0));
        assertEquals(0, earth.height(earth.duration()));
        assertEquals(-Math.sqrt(2 * 9.81 * 5), earth.velocity(earth.duration()), 1e-12);
    }

    @Test void upwardLaunchHasZeroVelocityAtApexAndGravityContinues() {
        VerticalMotion motion = new VerticalMotion(0, 9.81, 9.81);
        assertEquals(1, motion.apexTime(), 1e-12);
        assertEquals(2, motion.duration(), 1e-12);
        assertEquals(4.905, motion.maxHeight(), 1e-12);
        assertEquals(0, motion.velocity(motion.apexTime()));
        assertEquals(-9.81, motion.acceleration());
        assertEquals(0, motion.height(motion.duration()));
        assertEquals(motion.duration(), Samples.evaluate(motion.duration(), motion::height).getLast().time());
        assertEquals(0, Samples.evaluate(motion.duration(), motion::height).getLast().value());
    }

    @Test void downwardLaunchAndZeroDuration() {
        VerticalMotion downward = new VerticalMotion(1e-200, -20, 9.81);
        assertTrue(downward.duration() > 0);
        assertEquals(0, downward.height(downward.duration()));
        assertEquals(-20, downward.velocity(0));
        VerticalMotion atGround = new VerticalMotion(0, -3, 9.81);
        assertEquals(0, atGround.duration());
        assertEquals(-3, atGround.velocity(0));
        assertThrows(IllegalArgumentException.class, () -> new VerticalMotion(-1, 0, 9.81));
        assertThrows(IllegalArgumentException.class, () -> new VerticalMotion(1, Double.MAX_VALUE, 9.81));
        assertThrows(IllegalArgumentException.class, () -> new VerticalMotion(0, Double.MIN_VALUE, 9.81));
    }
}
