package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlanarMotionTest {
    @Test void horizontalLaunchIndependenceAndEndpoint() {
        ProjectileMotion a = new ProjectileMotion(5, 10, 0, 9.81);
        ProjectileMotion b = new ProjectileMotion(5, 20, 0, 9.81);
        assertEquals(a.duration(), b.duration());
        assertEquals(a.y(0.5), b.y(0.5));
        assertEquals(2 * a.x(0.5), b.x(0.5));
        assertEquals(0, a.y(a.duration()));
        assertEquals(a.range(), Samples.evaluate(a.duration(), a::x).getLast().value());
    }

    @Test void angledAndVerticalLimitingCases() {
        ProjectileMotion angled = new ProjectileMotion(0, 10, 30, 9.81);
        assertEquals(5, angled.initialVerticalVelocity(), 1e-12);
        assertEquals(10 * Math.sqrt(3) / 2, angled.horizontalVelocity(), 1e-12);
        assertEquals(0, angled.vy(angled.vertical().apexTime()), 1e-12);
        ProjectileMotion vertical = new ProjectileMotion(2, 10, 90, 9.81);
        assertEquals(0, vertical.range());
        assertEquals(new VerticalMotion(2, 10, 9.81).duration(), vertical.duration());
        ProjectileMotion instant = new ProjectileMotion(0, 10, 0, 9.81);
        assertEquals(0, instant.duration());
        assertEquals(0, instant.range());
        assertThrows(IllegalArgumentException.class, () -> new ProjectileMotion(2, 1e308, 0, 9.81));
        assertThrows(IllegalArgumentException.class, () -> new ProjectileMotion(2, 10, Double.MIN_VALUE, 9.81));
    }

    @Test void circularPeriodAndVectorDirections() {
        CircularMotion motion = new CircularMotion(4, Math.PI / 2, 8);
        assertEquals(4, motion.period(), 1e-12);
        assertEquals(0.25, motion.frequency(), 1e-12);
        assertEquals(0, motion.x(1));
        assertEquals(0, motion.vy(1));
        assertEquals(2 * Math.PI, motion.speed(), 1e-12);
        double time = 1.25;
        assertEquals(4, Math.hypot(motion.x(time), motion.y(time)), 1e-12);
        assertEquals(0, motion.x(time) * motion.vx(time) + motion.y(time) * motion.vy(time), 1e-12);
        assertTrue(motion.x(time) * motion.ax(time) + motion.y(time) * motion.ay(time) < 0);
        assertEquals(motion.centripetalAcceleration(), Math.hypot(motion.ax(time), motion.ay(time)), 1e-12);
        assertEquals(motion.x(0), motion.x(motion.period()), 1e-12);
        assertEquals(motion.y(0), motion.y(motion.period()), 1e-12);
        CircularMotion reverse = new CircularMotion(4, -Math.PI / 2, 8);
        assertTrue(reverse.vy(0) < 0);
        assertEquals(motion.period(), reverse.period());
    }

    @Test void stationaryAndInvalidCircularInputs() {
        CircularMotion stationary = new CircularMotion(2, 0, 3);
        assertTrue(Double.isNaN(stationary.period()));
        assertEquals(0, stationary.frequency());
        assertEquals(0, stationary.speed());
        assertEquals(2, stationary.x(3));
        assertThrows(IllegalArgumentException.class, () -> new CircularMotion(0, 1, 3));
        assertThrows(IllegalArgumentException.class, () -> new CircularMotion(2, Double.POSITIVE_INFINITY, 3));
        assertThrows(IllegalArgumentException.class, () -> new CircularMotion(2, 1e-300, 3));
    }
}
