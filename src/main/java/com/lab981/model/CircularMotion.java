package com.lab981.model;

/** Uniform circular motion in an x-y plane, counterclockwise positive. */
public record CircularMotion(double radius, double omega, double duration) {
    public CircularMotion {
        Motion1D.finite(radius, omega, duration);
        if (radius < 0.1 || radius > 20 || Math.abs(omega) > 6 || duration < 0 || duration > 30) {
            throw new IllegalArgumentException("range");
        }
        if (omega != 0) {
            Motion1D.finite(2 * Math.PI / Math.abs(omega));
            if (radius * omega == 0 || radius * omega * omega == 0) throw new IllegalArgumentException("number");
        }
    }

    public double period() { return omega == 0 ? Double.NaN : 2 * Math.PI / Math.abs(omega); }
    public double frequency() { return Math.abs(omega) / (2 * Math.PI); }
    public double speed() { return radius * Math.abs(omega); }
    public double centripetalAcceleration() { return radius * omega * omega; }

    public double angle(double time) {
        Motion1D.finite(time);
        if (time < 0 || time > duration) throw new IllegalArgumentException("range");
        return omega * time;
    }

    public double x(double time) { return radius * cosine(angle(time)); }
    public double y(double time) { return radius * sine(angle(time)); }
    public double vx(double time) { return -radius * omega * sine(angle(time)); }
    public double vy(double time) { return radius * omega * cosine(angle(time)); }
    public double ax(double time) { return -centripetalAcceleration() * cosine(angle(time)); }
    public double ay(double time) { return -centripetalAcceleration() * sine(angle(time)); }

    private static double cosine(double angle) {
        int quadrant = exactQuadrant(angle);
        return switch (quadrant) {
            case 0 -> 1;
            case 1, 3 -> 0;
            case 2 -> -1;
            default -> Math.cos(angle);
        };
    }

    private static double sine(double angle) {
        int quadrant = exactQuadrant(angle);
        return switch (quadrant) {
            case 0, 2 -> 0;
            case 1 -> 1;
            case 3 -> -1;
            default -> Math.sin(angle);
        };
    }

    private static int exactQuadrant(double angle) {
        double quarter = Math.rint(angle / (Math.PI / 2));
        return angle == quarter * (Math.PI / 2) ? Math.floorMod((int) quarter, 4) : -1;
    }
}
