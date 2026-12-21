package com.lab981.model;

/** Incompressible still liquid, homogeneous object, negligible air buoyancy and surface tension. */
public record Hydrostatics(double objectDensity, double liquidDensity, double volume, double depth) {
    public enum State { FLOATS, NEUTRAL, SINKS }

    public Hydrostatics {
        Motion1D.finite(objectDensity, liquidDensity, volume, depth);
        if (objectDensity < 100 || objectDensity > 2000 || liquidDensity < 500 || liquidDensity > 1500
                || volume < .001 || volume > .05 || depth < 0 || depth > 2)
            throw new IllegalArgumentException("range");
    }

    public State state() {
        return objectDensity < liquidDensity ? State.FLOATS : objectDensity > liquidDensity ? State.SINKS : State.NEUTRAL;
    }
    public double submergedFraction() { return Math.min(1, objectDensity / liquidDensity); }
    public double displacedVolume() { return volume * submergedFraction(); }
    public double objectMass() { return objectDensity * volume; }
    public double weight() { return objectMass() * CartDynamics.G; }
    public double buoyancy() { return liquidDensity * CartDynamics.G * displacedVolume(); }
    public double downwardResultant() { return Math.max(0, weight() - buoyancy()); }
    public double gaugePressure() { return liquidDensity * CartDynamics.G * depth; }
    public double absolutePressure() { return 101325 + gaugePressure(); }
}
