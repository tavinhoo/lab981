package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OscillationsTest {
    @Test void periodsAndEnergy() {
        var m=new Oscillations(1,10,1,.3,Math.toRadians(10));
        var longPendulum=new Oscillations(1,10,4,.3,Math.toRadians(10));
        assertEquals(2*m.pendulumPeriod(),longPendulum.pendulumPeriod(),1e-12);
        assertEquals(0,m.springX(m.springPeriod()/4),1e-12);
        assertEquals(0,m.theta(m.pendulumPeriod()/4),1e-12);
        for (double t : new double[]{0,.2,1,5}) {
            assertEquals(m.springPotential(0),m.springPotential(t)+m.springKinetic(t),1e-12);
            assertEquals(m.pendulumPotential(0),m.pendulumPotential(t)+m.pendulumKinetic(t),1e-12);
        }
    }
}
