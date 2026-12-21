package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IdealGasTest {
    @Test void processesAndEnergyBalance() {
        var gas = new IdealGas(.025,300,.5);
        assertEquals(2*gas.pressure(),gas.state(IdealGas.Process.ISOTHERMAL,1).pressure(),1e-9);
        assertEquals(gas.pressure(),gas.state(IdealGas.Process.ISOBARIC,1).pressure(),1e-9);
        assertEquals(0,gas.state(IdealGas.Process.ISOCHORIC,1).work());
        for (var process : IdealGas.Process.values()) {
            var state=gas.state(process,1);
            assertEquals(state.internalEnergy(),state.heat()-state.work(),1e-9);
            assertEquals(gas.pressure(),gas.state(process,0).pressure(),1e-9);
        }
    }
    @Test void engineLimit() {
        var engine=new IdealGas.Engine(600,300,1000);
        assertEquals(.5,engine.efficiency());
        assertEquals(1000,engine.work()+engine.rejected());
        assertEquals(0,new IdealGas.Engine(300,300,1000).work());
    }
}
