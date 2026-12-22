package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ResistorNetworkTest {
    @Test void seriesAndParallelConserveCurrentAndEnergy(){
        var series=new ResistorNetwork(6,3,3,false,true,10);
        assertEquals(6,series.equivalentResistance().orElseThrow());assertEquals(1,series.totalCurrent());
        assertEquals(6,series.voltageA()+series.voltageB()+series.switchVoltage());
        var parallel=new ResistorNetwork(6,3,3,true,true,10);
        assertEquals(1.5,parallel.equivalentResistance().orElseThrow());assertEquals(4,parallel.totalCurrent());
        assertEquals(parallel.totalCurrent(),parallel.currentA()+parallel.currentB());assertEquals(240,parallel.energy());
        var open=new ResistorNetwork(6,3,3,true,false,10);
        assertEquals(2,open.totalCurrent());assertEquals(0,open.currentB());assertEquals(6,open.switchVoltage());
        var seriesOpen=new ResistorNetwork(6,3,3,false,false,0);
        assertTrue(seriesOpen.equivalentResistance().isEmpty());assertEquals(0,seriesOpen.totalCurrent());assertEquals(0,seriesOpen.energy());
    }
}
