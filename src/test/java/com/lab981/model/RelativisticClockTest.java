package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RelativisticClockTest {
    @Test void restDilationAndBoundary(){
        var rest=new RelativisticClock(0,8);assertEquals(8,rest.frameInterval());assertEquals(1,rest.gamma());
        var moving=new RelativisticClock(.6*PhotoelectricEffect.C,8);
        assertEquals(10,moving.frameInterval(),1e-12);assertEquals(8,moving.elapsedProper(10),1e-12);
        var near=new RelativisticClock(.999*PhotoelectricEffect.C,8);
        assertTrue(Double.isFinite(near.frameInterval()));assertTrue(near.gamma()>20);
        assertEquals(0,new RelativisticClock(.6*PhotoelectricEffect.C,0).frameInterval());
        assertThrows(IllegalArgumentException.class,()->new RelativisticClock(PhotoelectricEffect.C,8));
    }
}
