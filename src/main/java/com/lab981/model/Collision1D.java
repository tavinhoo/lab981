package com.lab981.model;

/** Isolated collinear carts with a one-meter contact separation, one instantaneous encounter. */
public record Collision1D(double massA, double massB, double velocityA, double velocityB,
                          double gap, double duration, boolean elastic) {
    public record State(double xA, double xB, double vA, double vB, boolean collided) {}
    public static final double CART_LENGTH = 1;

    public Collision1D {
        Motion1D.finite(massA, massB, velocityA, velocityB, gap, duration);
        if (massA < 1 || massA > 20 || massB < 1 || massB > 20 || Math.abs(velocityA) > 10
                || Math.abs(velocityB) > 10 || gap < 0 || gap > 20 || duration < 0 || duration > 8)
            throw new IllegalArgumentException("range");
    }

    public double collisionTime() {
        return velocityA > velocityB ? gap / (velocityA - velocityB) : Double.POSITIVE_INFINITY;
    }
    public double initialMomentum() { return massA * velocityA + massB * velocityB; }
    public double initialKinetic() { return 0.5 * (massA * velocityA * velocityA + massB * velocityB * velocityB); }
    public double commonVelocity() { return initialMomentum() / (massA + massB); }
    public double afterA() { return elastic ? commonVelocity() - massB / (massA + massB) * (velocityA - velocityB) : commonVelocity(); }
    public double afterB() { return elastic ? commonVelocity() + massA / (massA + massB) * (velocityA - velocityB) : commonVelocity(); }

    public State at(double t) {
        Motion1D.finite(t);
        if (t < 0 || t > duration) throw new IllegalArgumentException("range");
        double hit = collisionTime();
        if (t < hit) return new State(velocityA * t, gap + CART_LENGTH + velocityB * t, velocityA, velocityB, false);
        double contactA = velocityA * hit;
        double elapsed = t - hit;
        return new State(contactA + afterA() * elapsed, contactA + CART_LENGTH + afterB() * elapsed,
                afterA(), afterB(), true);
    }

    public double momentum(double t) { State s = at(t); return massA * s.vA() + massB * s.vB(); }
    public double kinetic(double t) { State s = at(t); return 0.5 * (massA * s.vA() * s.vA() + massB * s.vB() * s.vB()); }
    public double impulseA(double t) { return massA * (at(t).vA() - velocityA); }
    public double impulseB(double t) { return massB * (at(t).vB() - velocityB); }
}
