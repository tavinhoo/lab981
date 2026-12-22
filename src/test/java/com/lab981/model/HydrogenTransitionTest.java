package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HydrogenTransitionTest {
    @Test void emissionAndAbsorption(){
        var emission=new HydrogenTransition(3,2);var absorption=new HydrogenTransition(2,3);
        assertTrue(emission.emission());assertFalse(absorption.emission());
        assertEquals(emission.photonEnergy(),absorption.photonEnergy());
        assertEquals(1.8888888889,PhotoelectricEffect.ev(emission.photonEnergy()),1e-9);
        assertEquals(656.4,emission.wavelength().orElseThrow()*1e9,.5);
        assertTrue(new HydrogenTransition(2,2).frequency().isEmpty());
        assertThrows(IllegalArgumentException.class,()->new HydrogenTransition(0,2));
    }
}
