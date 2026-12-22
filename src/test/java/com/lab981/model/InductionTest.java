package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InductionTest {
    @Test void faradayAndOpenLoop(){
        var forward=new Induction(-.4,.2,100,.02,0,.1,10,true);
        var reverse=new Induction(-.4,-.2,100,.02,0,.1,10,true);
        assertEquals(-forward.emf(0),reverse.emf(0),1e-12);
        double t=1,dt=1e-5;
        assertEquals(-100*(forward.flux(t+dt)-forward.flux(t-dt))/(2*dt),forward.emf(t),1e-9);
        assertEquals(0,new Induction(-.4,0,100,.02,0,.1,10,true).emf(1));
        assertEquals(0,new Induction(-.4,.2,100,.02,Math.PI/2,.1,10,true).emf(0));
        var open=new Induction(-.4,.2,100,.02,0,.1,10,false);
        assertEquals(forward.emf(0),open.emf(0));assertEquals(0,open.current(0));
    }
}
