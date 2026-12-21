package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GravitationTest {
    @Test void inverseSquareAndKepler() {
        var a = new Gravitation.Orbit(Gravitation.EARTH_MASS, 7e6, 100);
        var b = new Gravitation.Orbit(Gravitation.EARTH_MASS, 14e6, 100);
        assertEquals(a.gravity() / 4, b.gravity(), 1e-12);
        assertEquals(a.force() / 4, b.force(), 1e-9);
        assertEquals(Math.sqrt(8), b.period() / a.period(), 1e-12);
        assertEquals(2 * Math.PI, a.phase(a.period(), 0), 1e-12);
        assertEquals(a.areaSwept(10), a.areaSwept(20) - a.areaSwept(10), 1e-5);
        assertEquals(Math.PI * a.radius() * a.radius(), a.areaSwept(a.period()), 0.1);
        assertThrows(IllegalArgumentException.class, () -> new Gravitation.Orbit(Gravitation.EARTH_MASS, 0, 1));
    }
}
