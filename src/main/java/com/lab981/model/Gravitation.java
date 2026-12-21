package com.lab981.model;

/** Newtonian point-mass gravity, with a negligible orbiting mass. SI throughout. */
public final class Gravitation {
    public static final double G = 6.67430e-11;
    public static final double EARTH_MASS = 5.972e24;

    private Gravitation() {}

    public record Orbit(double centralMass, double radius, double satelliteMass) {
        public Orbit {
            Motion1D.finite(centralMass, radius, satelliteMass);
            if (centralMass < 1e24 || centralMass > 2e25 || radius < 6_371_000 || radius > 30_000_000
                    || satelliteMass < 1 || satelliteMass > 1000) throw new IllegalArgumentException("range");
        }
        public double gravity() { return G * centralMass / (radius * radius); }
        public double force() { return satelliteMass * gravity(); }
        public double speed() { return Math.sqrt(G * centralMass / radius); }
        public double period() { return 2 * Math.PI * radius / speed(); }
        public double angularSpeed() { return speed() / radius; }
        public double areaSwept(double time) {
            Motion1D.finite(time);
            if (time < 0) throw new IllegalArgumentException("range");
            return 0.5 * radius * speed() * time;
        }
        public double phase(double time, double initial) {
            Motion1D.finite(time, initial);
            if (time < 0) throw new IllegalArgumentException("range");
            return initial + angularSpeed() * time;
        }
    }
}
