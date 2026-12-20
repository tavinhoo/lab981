package com.lab981.model;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WalkPlaybackTest {
    @Test void samplesByDistanceThroughAnExactReversal() {
        WalkModel walk = new WalkModel();
        walk.reset(BigDecimal.valueOf(-2));
        walk.move(BigDecimal.valueOf(3));
        walk.move(BigDecimal.ZERO);
        walk.move(BigDecimal.valueOf(-3));
        assertEquals(1, walk.sample(0.25).direction());
        assertEquals(-1, walk.sample(0.5).direction());
        assertEquals(1, walk.sample(0.5).position().doubleValue());
        assertEquals(-0.5, walk.sample(0.75).position().doubleValue());
        assertEquals(6, walk.sample(1).distance().doubleValue());
        assertEquals(walk.start(), walk.sample(1).position());
        assertTrue(walk.sample(1).finished());
        walk.reset(BigDecimal.ZERO);
        assertTrue(walk.sample(0).finished());
    }
}
