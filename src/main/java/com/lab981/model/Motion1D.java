package com.lab981.model;

/** Constant acceleration along a signed axis, with SI values and an inclusive time interval. */
public record Motion1D(double initialPosition, double initialVelocity, double acceleration, double duration) {
    public Motion1D {
        finite(initialPosition, initialVelocity, acceleration, duration);
        if (Math.abs(initialPosition) > 1000 || Math.abs(initialVelocity) > 1000
                || Math.abs(acceleration) > 100 || duration < 0 || duration > 120) {
            throw new IllegalArgumentException("range");
        }
    }

    public double displacement(double time) {
        checkTime(time);
        return time * Math.fma(0.5 * acceleration, time, initialVelocity);
    }

    public double position(double time) { return initialPosition + displacement(time); }

    public double velocity(double time) {
        checkTime(time);
        return Math.fma(acceleration, time, initialVelocity);
    }

    public double distance(double time) {
        double displacement = displacement(time);
        double turn = stoppingTime();
        if (turn > 0 && turn < time) {
            double toTurn = displacement(turn);
            return Math.abs(toTurn) + Math.abs(displacement - toTurn);
        }
        return Math.abs(displacement);
    }

    public double stoppingTime() {
        return acceleration == 0 ? Double.NaN : -initialVelocity / acceleration;
    }

    public Motion1D relativeTo(double origin, double observerVelocity) {
        return new Motion1D(initialPosition - origin, initialVelocity - observerVelocity, acceleration, duration);
    }

    public double averageVelocity(double time) {
        checkTime(time);
        return time == 0 ? Double.NaN : Math.fma(acceleration / 2, time, initialVelocity);
    }

    public double averageSpeed(double time) {
        checkTime(time);
        if (time == 0) return Double.NaN;
        double turn = stoppingTime();
        return turn > 0 && turn < time ? distance(time) / time : Math.abs(averageVelocity(time));
    }

    public double averageAcceleration(double time) {
        checkTime(time);
        return time == 0 ? Double.NaN : acceleration;
    }

    private void checkTime(double time) {
        finite(time);
        if (time < 0 || time > duration) throw new IllegalArgumentException("range");
    }

    public static void finite(double... values) {
        for (double value : values) {
            if (!Double.isFinite(value)) throw new IllegalArgumentException("number");
        }
    }
}
