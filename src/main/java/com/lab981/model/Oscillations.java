package com.lab981.model;

/** Undamped harmonic oscillator, including the linearized small-angle pendulum. */
public record Oscillations(double mass, double stiffness, double length, double amplitude, double angle) {
    public Oscillations {
        Motion1D.finite(mass,stiffness,length,amplitude,angle);
        if (mass < .1 || mass > 3 || stiffness < 2 || stiffness > 30 || length < .25 || length > 4
                || amplitude < 0 || amplitude > .5 || angle < 0 || angle > Math.toRadians(15)) throw new IllegalArgumentException("range");
    }
    public double springOmega() { return Math.sqrt(stiffness/mass); }
    public double pendulumOmega() { return Math.sqrt(CartDynamics.G/length); }
    public double springPeriod() { return 2*Math.PI/springOmega(); }
    public double pendulumPeriod() { return 2*Math.PI/pendulumOmega(); }
    public double springX(double t) { return amplitude*Math.cos(springOmega()*t); }
    public double springV(double t) { return -amplitude*springOmega()*Math.sin(springOmega()*t); }
    public double springKinetic(double t) { return .5*mass*springV(t)*springV(t); }
    public double springPotential(double t) { return .5*stiffness*springX(t)*springX(t); }
    public double theta(double t) { return angle*Math.cos(pendulumOmega()*t); }
    public double thetaVelocity(double t) { return -angle*pendulumOmega()*Math.sin(pendulumOmega()*t); }
    public double pendulumKinetic(double t) { return .5*mass*Math.pow(length*thetaVelocity(t),2); }
    public double pendulumPotential(double t) { return .5*mass*CartDynamics.G*length*theta(t)*theta(t); }
}
