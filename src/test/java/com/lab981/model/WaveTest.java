package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WaveTest {
    @Test void propagationReflectionAndEcho() {
        var wave=new Wave(.4,2,3,0);
        assertEquals(6,wave.speed());
        assertEquals(1.5,wave.wavelengthIn(3));
        assertEquals(.1,Wave.echoTime(17.15),1e-12);
        assertEquals(wave.displacement(0,0),wave.displacement(3,.5),1e-12);
        var fixed=new Wave(.4,2,3,-1);
        for(double t:new double[]{0,.2,1,2}) assertEquals(0,fixed.displacement(Wave.LENGTH,t),1e-12);
        var free=new Wave(.4,2,3,1);
        assertEquals(2*free.incident(Wave.LENGTH,.1),free.displacement(Wave.LENGTH,.1),1e-12);
    }
}
