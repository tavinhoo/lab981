package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ElectricChargesTest {
    @Test void coulombAndSuperposition() {
        var a=new ElectricCharges(2e-6,-2e-6,.4,.35,1e-6);
        var b=new ElectricCharges(2e-6,-2e-6,.8,.35,1e-6);
        assertEquals(a.forceOnB()/4,b.forceOnB(),1e-12);
        assertEquals(-a.forceOnB(),new ElectricCharges(2e-6,2e-6,.4,.35,1e-6).forceOnB(),1e-12);
        var reversed=new ElectricCharges(2e-6,-2e-6,.4,.35,-2e-6);
        assertEquals(a.fieldMagnitude(),reversed.fieldMagnitude());
        assertEquals(-2*a.testForceX(),reversed.testForceX());
        assertEquals(0,a.fieldY());
        assertEquals(0,a.potentialDifference());
        assertThrows(IllegalArgumentException.class,()->new ElectricCharges(1e-6,1e-6,0,0,1e-6));
    }
}
