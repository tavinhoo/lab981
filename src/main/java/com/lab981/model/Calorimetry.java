package com.lab981.model;

/** Two samples of liquid water in an isolated container, with constant specific heat. */
public record Calorimetry(double massA, double kelvinA, double massB, double kelvinB) {
    public static final double SPECIFIC_HEAT = 4186;
    public static final double CELSIUS_OFFSET = 273.15;

    public Calorimetry {
        Motion1D.finite(massA, kelvinA, massB, kelvinB);
        if (massA < .05 || massA > 2 || massB < .05 || massB > 2
                || kelvinA < CELSIUS_OFFSET || kelvinA > 373.15
                || kelvinB < CELSIUS_OFFSET || kelvinB > 373.15) {
            throw new IllegalArgumentException("range");
        }
    }

    public static double kelvin(double celsius) { return celsius + CELSIUS_OFFSET; }
    public static double celsius(double kelvin) { return kelvin - CELSIUS_OFFSET; }
    public static double fahrenheit(double kelvin) { return celsius(kelvin) * 1.8 + 32; }
    public double capacityA() { return massA * SPECIFIC_HEAT; }
    public double capacityB() { return massB * SPECIFIC_HEAT; }
    public double equilibrium() { return kelvinA + massB / (massA + massB) * (kelvinB - kelvinA); }
    public double heatA() { return capacityA() * (equilibrium() - kelvinA); }
    public double heatB() { return capacityB() * (equilibrium() - kelvinB); }
}
