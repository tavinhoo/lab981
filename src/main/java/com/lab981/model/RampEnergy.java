package com.lab981.model;

/** Work and energy bookkeeping for the same analytic ramp trajectory. */
public record RampEnergy(RampMotion motion) {
    public double kinetic(double t) {
        double velocity = motion.at(t).velocity();
        return 0.5 * motion.mass() * velocity * velocity;
    }
    public double potential(double t) { return motion.weight() * motion.at(t).position() * Math.sin(motion.radians()); }
    public double mechanical(double t) { return kinetic(t) + potential(t); }
    public double appliedWork(double t) { return motion.push() * motion.at(t).position(); }
    public double gravityWork(double t) { return -potential(t); }
    public double frictionWork(double t) { return -motion.muKinetic() * motion.normal() * motion.distance(t); }
    public double dissipated(double t) { return -frictionWork(t); }
    public double netWork(double t) { return appliedWork(t) + gravityWork(t) + frictionWork(t); }
    public double averagePower(double t) { return t == 0 ? Double.NaN : appliedWork(t) / t; }
    public double comparisonPower(double t, double seconds) {
        Motion1D.finite(seconds);
        if (seconds <= 0) throw new IllegalArgumentException("range");
        return appliedWork(t) / seconds;
    }
}
