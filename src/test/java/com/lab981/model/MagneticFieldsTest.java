package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MagneticFieldsTest {
    @Test void reversalAndParallelMotion(){
        var a=new MagneticFields(1,.3,Math.PI/4,5,2e-6,100,Math.PI/2);
        var b=new MagneticFields(-1,.3,Math.PI/4,-5,2e-6,100,Math.PI/2);
        assertEquals(-a.wireField(),b.wireField());assertEquals(-a.dipoleX(),b.dipoleX());assertEquals(-a.forceZ(),b.forceZ());
        assertEquals(0,new MagneticFields(1,.3,0,5,2e-6,100,0).forceZ());
        assertEquals(0,new MagneticFields(1,.3,0,5,2e-6,100,Math.PI).forceZ());
    }
}
