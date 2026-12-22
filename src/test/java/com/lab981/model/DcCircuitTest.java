package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DcCircuitTest {
    @Test void closedOpenAndZeroVoltage() {
        var circuit=new DcCircuit(6,3,true);
        assertEquals(2,circuit.current());assertEquals(12,circuit.power());assertEquals(6,circuit.loadVoltage());
        var open=new DcCircuit(6,3,false);
        assertEquals(0,open.current());assertEquals(0,open.loadVoltage());assertEquals(6,open.switchVoltage());
        assertEquals(0,new DcCircuit(0,3,true).power());
        assertThrows(IllegalArgumentException.class,()->new DcCircuit(6,0,true));
    }
}
