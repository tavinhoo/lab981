package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GeneratorTest {
    @Test void rotatingCoilAndTransformer(){
        var generator=new Generator(100,.1,.02,1);
        assertEquals(generator.amplitude(),generator.emf(.25),1e-12);
        assertEquals(-generator.amplitude(),generator.emf(.75),1e-12);
        assertEquals(2*generator.amplitude(),new Generator(100,.1,.02,2).amplitude(),1e-12);
        assertEquals(0,new Generator(100,.1,.02,0).emf(1));
        var ac=new Generator.Transformer(50,100,6,1,true);
        assertEquals(12,ac.secondaryRms());assertEquals(2*ac.primaryAt(.25),ac.secondaryAt(.25),1e-12);
        var dc=new Generator.Transformer(50,100,6,1,false);
        assertEquals(6,dc.primaryAt(.25));assertEquals(0,dc.secondaryRms());assertEquals(0,dc.secondaryAt(.25));
        assertEquals(0,new Generator.Transformer(50,100,6,0,true).secondaryRms());
    }
}
