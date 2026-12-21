package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HydrostaticsTest {
    @Test void floatingAndPressure() {
        var floating = new Hydrostatics(500, 1000, .02, 1);
        assertEquals(Hydrostatics.State.FLOATS, floating.state());
        assertEquals(.5, floating.submergedFraction());
        assertEquals(.01, floating.displacedVolume(), 1e-12);
        assertEquals(floating.weight(), floating.buoyancy(), 1e-12);
        assertEquals(9810, floating.gaugePressure(), 1e-12);
        assertEquals(floating.gaugePressure(), new Hydrostatics(1500, 1000, .001, 1).gaugePressure());
        assertEquals(2 * floating.gaugePressure(), new Hydrostatics(500, 1000, .02, 2).gaugePressure());
    }
    @Test void neutralAndSinking() {
        var neutral = new Hydrostatics(1000, 1000, .02, 0);
        assertEquals(Hydrostatics.State.NEUTRAL, neutral.state());
        assertEquals(1, neutral.submergedFraction());
        assertEquals(neutral.weight(), neutral.buoyancy(), 1e-12);
        var sinking = new Hydrostatics(1500, 1000, .02, 1);
        assertEquals(Hydrostatics.State.SINKS, sinking.state());
        assertEquals(1, sinking.submergedFraction());
        assertTrue(sinking.downwardResultant() > 0);
        assertThrows(IllegalArgumentException.class, () -> new Hydrostatics(500, 0, .02, 1));
    }
}
