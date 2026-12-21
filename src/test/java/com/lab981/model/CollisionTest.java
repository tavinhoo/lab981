package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CollisionTest {
    @Test void elasticAndInelasticEqualMass() {
        var elastic = new Collision1D(2, 2, 2, 0, 4, 4, true);
        assertEquals(2, elastic.collisionTime());
        assertEquals(2, elastic.at(1).vA());
        assertEquals(0, elastic.at(2).vA());
        assertEquals(2, elastic.at(2).vB());
        assertEquals(elastic.initialMomentum(), elastic.momentum(4));
        assertEquals(elastic.initialKinetic(), elastic.kinetic(4));
        var sticky = new Collision1D(2, 2, 2, 0, 4, 4, false);
        assertEquals(1, sticky.at(4).vA());
        assertEquals(1, sticky.at(4).vB());
        assertEquals(1, sticky.at(4).xB() - sticky.at(4).xA());
        assertEquals(sticky.initialMomentum(), sticky.momentum(4));
        assertTrue(sticky.kinetic(4) < sticky.initialKinetic());
        assertEquals(0, sticky.impulseA(4) + sticky.impulseB(4));
    }
    @Test void signedVelocitiesAndNoContact() {
        var headOn = new Collision1D(2, 3, 3, -2, 5, 5, true);
        assertEquals(headOn.initialMomentum(), headOn.momentum(5), 1e-12);
        assertEquals(headOn.initialKinetic(), headOn.kinetic(5), 1e-12);
        var separating = new Collision1D(2, 3, -2, 3, 0, 5, false);
        assertFalse(separating.at(5).collided());
        assertEquals(-2, separating.at(5).vA());
        assertFalse(new Collision1D(1, 1, 2, 0, 10, 0, true).at(0).collided());
        assertThrows(IllegalArgumentException.class, () -> new Collision1D(0, 2, 0, 1, 0, 1, true));
    }
}
