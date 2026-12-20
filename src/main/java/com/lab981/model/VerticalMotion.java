package com.lab981.model;

/** Ideal vertical motion with positive height up and the ground at zero. */
public record VerticalMotion(double initialHeight, double initialVelocity, double gravity) {
    public VerticalMotion {
        Motion1D.finite(initialHeight, initialVelocity, gravity);
        if (initialHeight < 0 || initialHeight > 100 || Math.abs(initialVelocity) > 30
                || gravity < 1 || gravity > 10) throw new IllegalArgumentException("range");
        double impact = impactTime(initialHeight, initialVelocity, gravity);
        Motion1D.finite(impact);
        if ((initialHeight > 0 || initialVelocity > 0) && impact == 0) throw new IllegalArgumentException("number");
    }

    private static double impactTime(double height, double velocity, double gravity) {
        if (height == 0 && velocity <= 0) return 0;
        double root = Math.hypot(velocity, Math.sqrt(2 * gravity) * Math.sqrt(height));
        return velocity < 0 ? height / ((root - velocity) / 2) : (velocity + root) / gravity;
    }

    public double duration() { return impactTime(initialHeight, initialVelocity, gravity); }
    public double apexTime() { return initialVelocity > 0 ? initialVelocity / gravity : 0; }
    public double maxHeight() { return initialHeight + Math.max(0, initialVelocity) * apexTime() / 2; }

    public double height(double time) {
        checkTime(time);
        if (time == duration()) return 0;
        if (time == 0) return initialHeight;
        if (time == apexTime()) return maxHeight();
        return Math.max(0, Math.fma(time, Math.fma(-gravity / 2, time, initialVelocity), initialHeight));
    }

    public double velocity(double time) {
        checkTime(time);
        if (time == 0) return initialVelocity;
        if (time == apexTime()) return 0;
        if (time == duration()) return -Math.hypot(initialVelocity, Math.sqrt(2 * gravity) * Math.sqrt(initialHeight));
        return Math.fma(-gravity, time, initialVelocity);
    }

    public double acceleration() { return -gravity; }

    private void checkTime(double time) {
        Motion1D.finite(time);
        if (time < 0 || time > duration()) throw new IllegalArgumentException("range");
    }
}
