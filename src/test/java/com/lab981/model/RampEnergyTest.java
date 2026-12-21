package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RampEnergyTest {
    @Test void workAndPower() {
        double end = Math.sqrt(1.2);
        var energy = new RampEnergy(new RampMotion(2, 0, 10, 0, 0, 0, end));
        assertEquals(30, energy.appliedWork(end), 1e-10);
        assertEquals(30, energy.kinetic(end), 1e-10);
        assertEquals(15, energy.comparisonPower(end, 2), 1e-10);
        assertEquals(7.5, energy.comparisonPower(end, 4), 1e-10);
        assertTrue(Double.isNaN(energy.averagePower(0)));
    }
    @Test void energyBalanceDuringReversalAndFriction() {
        for (double coefficient : new double[]{0, .2}) {
            var energy = new RampEnergy(new RampMotion(2, 25, 2, coefficient, coefficient, 4, 5));
            for (double t : new double[]{0, .5, 2, 5}) {
                assertEquals(energy.kinetic(t) - energy.kinetic(0), energy.netWork(t), 1e-9);
                assertEquals(energy.mechanical(0) + energy.appliedWork(t) - energy.dissipated(t),
                        energy.mechanical(t), 1e-9);
            }
            assertTrue(energy.gravityWork(5) > 0);
        }
        var ideal = new RampEnergy(new RampMotion(2, 30, 0, 0, 0, 0, 3));
        assertEquals(ideal.mechanical(0), ideal.mechanical(3), 1e-9);
    }
}
