package com.lab981.model;

/** Infinite straight incline; positive coordinates point uphill. Coulomb friction with one possible stop. */
public record RampMotion(double mass, double angle, double push, double muStatic, double muKinetic,
                         double initialVelocity, double duration) {
    public record State(double position, double velocity, double acceleration, double friction, boolean sliding) {}

    public RampMotion {
        Motion1D.finite(mass, angle, push, muStatic, muKinetic, initialVelocity, duration);
        if (mass < 1 || mass > 20 || angle < 0 || angle > 45 || Math.abs(push) > 80
                || muStatic < 0 || muStatic > 1 || muKinetic < 0 || muKinetic > muStatic
                || Math.abs(initialVelocity) > 10 || duration < 0 || duration > 8)
            throw new IllegalArgumentException("range");
    }

    public double radians() { return Math.toRadians(angle); }
    public double weight() { return mass * CartDynamics.G; }
    public double normal() { return weight() * Math.cos(radians()); }
    public double staticLimit() { return muStatic * normal(); }
    public double drive() { return push - weight() * Math.sin(radians()); }

    public State at(double time) {
        Motion1D.finite(time);
        if (time < 0 || time > duration) throw new IllegalArgumentException("range");
        if (initialVelocity == 0) return fromRest(0, time);
        double friction = -Math.signum(initialVelocity) * muKinetic * normal();
        double acceleration = (drive() + friction) / mass;
        double stop = acceleration * initialVelocity < 0 ? -initialVelocity / acceleration : Double.POSITIVE_INFINITY;
        if (time < stop) return new State(initialVelocity * time + 0.5 * acceleration * time * time,
                initialVelocity + acceleration * time, acceleration, friction, true);
        return fromRest(initialVelocity * stop + 0.5 * acceleration * stop * stop, time - stop);
    }

    private State fromRest(double position, double time) {
        if (Math.abs(drive()) <= staticLimit()) return new State(position, 0, 0, drive() == 0 ? 0 : -drive(), false);
        double friction = -Math.signum(drive()) * muKinetic * normal();
        double acceleration = (drive() + friction) / mass;
        return new State(position + 0.5 * acceleration * time * time, acceleration * time, acceleration, friction, true);
    }

    public double distance(double time) {
        State state = at(time);
        if (initialVelocity == 0) return Math.abs(state.position());
        double a = (drive() - Math.signum(initialVelocity) * muKinetic * normal()) / mass;
        double stop = a * initialVelocity < 0 ? -initialVelocity / a : Double.POSITIVE_INFINITY;
        if (stop >= time) return Math.abs(state.position());
        double turningPoint = initialVelocity * stop + 0.5 * a * stop * stop;
        return Math.abs(turningPoint) + Math.abs(state.position() - turningPoint);
    }
}
