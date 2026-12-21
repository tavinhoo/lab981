package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CartDynamicsTest {
    @Test void newtonAndInertia() {
        var cart = new CartDynamics(2, 10, 0, 0, 3);
        assertEquals(5, cart.acceleration());
        assertEquals(22.5, cart.motion().position(3));
        assertEquals(cart.netForce() * 3, cart.mass() * (cart.motion().velocity(3) - cart.initialVelocity()), 1e-12);
        assertEquals(-10, cart.reaction());
        assertEquals(cart.weight(), cart.normal());
        var balanced = new CartDynamics(2, 10, -10, -3, 3);
        assertEquals(0, balanced.netForce());
        assertEquals(-3, balanced.motion().velocity(3));
        assertEquals(0, new CartDynamics(2, 0, 0, 0, 0).motion().position(0));
        assertThrows(IllegalArgumentException.class, () -> new CartDynamics(0, 1, 0, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new CartDynamics(2, Double.NaN, 0, 0, 1));
    }
}
