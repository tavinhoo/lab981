package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HeatingSampleTest {
    @Test void latentHeatChangesPhaseAtConstantTemperature() {
        var sample = new HeatingSample(.5, 104500);
        assertEquals(273.15, sample.temperature(), 1e-9);
        assertEquals(.5, sample.liquidFraction(), 1e-9);
        assertEquals(83500, sample.latentEnergy(), 1e-9);
        assertEquals(21000, sample.sensibleEnergy(), 1e-9);
        var boil = new HeatingSample(1, HeatingSample.BOIL_START + HeatingSample.VAPORIZATION_HEAT/2);
        assertEquals(373.15, boil.temperature(), 1e-9);
        assertEquals(.5, boil.vaporFraction(), 1e-9);
        assertEquals(1, new HeatingSample(1, HeatingSample.BOIL_END).vaporFraction());
        assertThrows(IllegalArgumentException.class, () -> new HeatingSample(1, -1));
    }
    @Test void heatTransferAndExpansion() {
        var transfer = new ThermalTransfer(333.15,293.15,.05,.2);
        assertEquals(40, transfer.conduction(), 1e-9);
        assertEquals(20, transfer.convection(), 1e-9);
        assertTrue(transfer.radiation() > 0);
        assertEquals(.00092, ThermalTransfer.expansion(1,23e-6,40),1e-12);
    }
}
