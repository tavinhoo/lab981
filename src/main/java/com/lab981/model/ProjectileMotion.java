package com.lab981.model;

/** Ideal projectile in a vertical plane, with an upward positive axis. */
public record ProjectileMotion(double initialHeight, double speed, double angleDegrees, double gravity) {
    public ProjectileMotion {
        Motion1D.finite(initialHeight, speed, angleDegrees, gravity);
        if (speed < 0 || speed > 30 || Math.abs(angleDegrees) > 90) throw new IllegalArgumentException("range");
        double vertical = verticalComponent(speed, angleDegrees);
        double horizontal = speed * Math.cos(Math.toRadians(angleDegrees));
        if (speed != 0 && ((angleDegrees != 0 && vertical == 0)
                || (Math.abs(angleDegrees) != 90 && horizontal == 0))) throw new IllegalArgumentException("number");
        new VerticalMotion(initialHeight, vertical, gravity);
    }

    private static double verticalComponent(double speed, double angle) {
        return speed * Math.sin(Math.toRadians(angle));
    }

    public double horizontalVelocity() {
        return Math.abs(angleDegrees) == 90 ? 0 : speed * Math.cos(Math.toRadians(angleDegrees));
    }

    public double initialVerticalVelocity() { return verticalComponent(speed, angleDegrees); }

    public VerticalMotion vertical() { return new VerticalMotion(initialHeight, initialVerticalVelocity(), gravity); }

    public double duration() { return vertical().duration(); }

    public double x(double time) {
        Motion1D.finite(time);
        if (time < 0 || time > duration()) throw new IllegalArgumentException("range");
        return horizontalVelocity() * time;
    }

    public double y(double time) { return vertical().height(time); }
    public double vx(double time) { x(time); return horizontalVelocity(); }
    public double vy(double time) { return vertical().velocity(time); }
    public double ax() { return 0; }
    public double ay() { return -gravity; }
    public double range() { return x(duration()); }
}
