package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LightInterfaceTest {
    @Test void snellReflectionAndCriticalAngle() {
        var ray=new LightInterface(1,1.5,Math.toRadians(30));
        assertEquals(19.471220634,Math.toDegrees(ray.refracted().orElseThrow()),1e-8);
        assertEquals(ray.incident(),ray.reflected());
        double critical=Math.asin(1/1.5);
        var boundary=new LightInterface(1.5,1,critical);
        assertFalse(boundary.totalInternalReflection());
        assertEquals(90,Math.toDegrees(boundary.refracted().orElseThrow()),1e-6);
        assertTrue(new LightInterface(1.5,1,Math.toRadians(50)).refracted().isEmpty());
        assertEquals(-.3,LightInterface.mirrorImage(.3));
    }
}
