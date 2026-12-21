package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FrictionLeverTest {
    @Test void staticAndKineticFriction() {
        var staticRun = new RampMotion(2, 0, 5, .5, .3, 0, 3);
        assertEquals(0, staticRun.at(3).position());
        assertEquals(-5, staticRun.at(3).friction());
        var moving = new RampMotion(2, 0, 15, .5, .3, 0, 3);
        assertTrue(moving.at(1).velocity() > 0);
        assertEquals(-.3 * moving.normal(), moving.at(1).friction());
        var stop = new RampMotion(2, 0, 0, .5, .3, 2, 3);
        assertEquals(0, stop.at(3).velocity());
        assertEquals(0, stop.at(3).friction());
        assertEquals(stop.at(3).position(), stop.distance(3));
        assertThrows(IllegalArgumentException.class, () -> new RampMotion(2, 0, 0, .2, .3, 0, 3));
    }
    @Test void leverTorquesBalance() {
        var lever = new LeverBalance(2, 2, 4, 1);
        assertTrue(lever.balanced());
        assertEquals(0, lever.netTorque());
        assertTrue(new LeverBalance(2, 2, 4, 2).netTorque() < 0);
    }
}
