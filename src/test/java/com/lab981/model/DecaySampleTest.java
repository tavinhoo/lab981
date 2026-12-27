package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DecaySampleTest {
    @Test void halfLifeAndSeededObservations(){
        var first=new DecaySample(100,5,981);var same=new DecaySample(100,5,981);
        assertEquals(100,first.observed(0));assertEquals(50,first.expected(5),1e-12);assertEquals(25,first.expected(10),1e-12);
        int previous=100;
        for(int t=0;t<=120;t++){
            assertEquals(first.observed(t),same.observed(t));assertTrue(first.observed(t)<=previous);
            int count=0;for(int i=0;i<100;i++)if(first.survives(i,t))count++;
            assertEquals(count,first.observed(t));previous=count;
        }
        assertThrows(IllegalArgumentException.class,()->new DecaySample(100,0,981));
    }
}
