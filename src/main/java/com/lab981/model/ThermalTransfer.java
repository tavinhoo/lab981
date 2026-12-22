package com.lab981.model;

/** Steady transfer across a one-centimeter layer and from a surface to surroundings. */
public record ThermalTransfer(double hotKelvin, double coldKelvin, double area, double conductivity) {
    public ThermalTransfer {
        Motion1D.finite(hotKelvin, coldKelvin, area, conductivity);
        if (hotKelvin < 273.15 || hotKelvin > 373.15 || coldKelvin < 273.15 || coldKelvin > 373.15
                || area < .01 || area > .1 || conductivity < .04 || conductivity > 400) throw new IllegalArgumentException("range");
    }
    public double conduction() { return conductivity * area * (hotKelvin-coldKelvin) / .01; }
    public double convection() { return 10 * area * (hotKelvin-coldKelvin); }
    public double radiation() { return .9 * 5.670374419e-8 * area * (Math.pow(hotKelvin,4)-Math.pow(coldKelvin,4)); }
    public static double expansion(double length, double coefficient, double deltaKelvin) {
        Motion1D.finite(length, coefficient, deltaKelvin);
        return length * coefficient * deltaKelvin;
    }
}
