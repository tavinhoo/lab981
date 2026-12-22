package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PhotoelectricEffectTest {
    private static PhotoelectricEffect fixture(double ev,double irradiance,double work){
        return new PhotoelectricEffect(PhotoelectricEffect.joules(ev)/PhotoelectricEffect.H,irradiance,PhotoelectricEffect.joules(work));
    }
    @Test void thresholdAndIntensity(){
        assertEquals(0,fixture(1.5,10,2).emissionFlux());
        var a=fixture(3,2,2);var b=fixture(3,4,2);
        assertEquals(1,PhotoelectricEffect.ev(a.maxKineticEnergy()),1e-12);
        assertEquals(a.maxKineticEnergy(),b.maxKineticEnergy());assertEquals(2*a.emissionFlux(),b.emissionFlux());
        assertEquals(0,fixture(3,0,2).emissionFlux());
        var threshold=fixture(2,2,2);
        assertEquals(PhotoelectricEffect.EnergyState.THRESHOLD,threshold.energyState());assertEquals(0,threshold.maxKineticEnergy());assertEquals(0,threshold.emissionFlux());
        assertEquals(PhotoelectricEffect.EnergyState.BELOW,fixture(3,2,4.5).energyState());
        assertEquals(2*a.photonFlux()/3,fixture(4.5,2,2).photonFlux(),1e4);
        assertThrows(IllegalArgumentException.class,()->fixture(3,-1,2));
    }
}
