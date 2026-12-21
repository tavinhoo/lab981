package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalorimetryTest {
    @Test void equalMassesBalanceHeat() {
        var mix = new Calorimetry(.5, Calorimetry.kelvin(20), .5, Calorimetry.kelvin(60));
        assertEquals(40, Calorimetry.celsius(mix.equilibrium()), 1e-9);
        assertEquals(104, Calorimetry.fahrenheit(mix.equilibrium()), 1e-9);
        assertEquals(41860, mix.heatA(), 1e-9);
        assertEquals(-mix.heatA(), mix.heatB(), 1e-9);
    }

    @Test void unequalMassesAndEqualTemperatures() {
        var mix = new Calorimetry(1, Calorimetry.kelvin(20), .5, Calorimetry.kelvin(80));
        assertEquals(40, Calorimetry.celsius(mix.equilibrium()), 1e-9);
        assertEquals(0, mix.heatA()+mix.heatB(), 1e-8);
        assertEquals(0, new Calorimetry(1, 300, 2, 300).heatB());
        assertThrows(IllegalArgumentException.class, () -> new Calorimetry(0, 300, 1, 300));
        assertThrows(IllegalArgumentException.class, () -> new Calorimetry(1, Double.NaN, 1, 300));
    }
}
