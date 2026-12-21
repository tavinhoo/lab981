package com.lab981.model;

/** Ideal horizontal motion; the applied and external forces are signed along x. */
public record CartDynamics(double mass, double applied, double external, double initialVelocity, double duration) {
    public static final double G = 9.81;

    public CartDynamics {
        Motion1D.finite(mass, applied, external, initialVelocity, duration);
        if (mass < 1 || mass > 20 || Math.abs(applied) > 40 || Math.abs(external) > 40
                || Math.abs(initialVelocity) > 10 || duration < 0 || duration > 8)
            throw new IllegalArgumentException("range");
    }

    public double netForce() { return applied + external; }
    public double acceleration() { return netForce() / mass; }
    public double weight() { return mass * G; }
    public double normal() { return weight(); }
    public double reaction() { return -applied; }
    public Motion1D motion() { return new Motion1D(0, initialVelocity, acceleration(), duration); }
}
