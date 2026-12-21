package com.lab981.model;

/** Water initially at -20 °C, heated at atmospheric pressure. Idealized constant material properties. */
public record HeatingSample(double mass, double energy) {
    public static final double ICE_HEAT = 2100, MELTING_HEAT = 334000, WATER_HEAT = 4186, VAPORIZATION_HEAT = 2256000;
    public static final double MELT_START = 20 * ICE_HEAT, MELT_END = MELT_START + MELTING_HEAT;
    public static final double BOIL_START = MELT_END + 100 * WATER_HEAT, BOIL_END = BOIL_START + VAPORIZATION_HEAT;

    public HeatingSample {
        Motion1D.finite(mass, energy);
        if (mass < .1 || mass > 1 || energy < 0 || energy > BOIL_END * mass) throw new IllegalArgumentException("range");
    }

    public double specificEnergy() { return energy / mass; }
    public double temperature() {
        double q = specificEnergy();
        if (q < MELT_START) return Calorimetry.kelvin(-20 + q / ICE_HEAT);
        if (q <= MELT_END) return Calorimetry.kelvin(0);
        if (q < BOIL_START) return Calorimetry.kelvin((q - MELT_END) / WATER_HEAT);
        return Calorimetry.kelvin(100);
    }

    public double liquidFraction() {
        double q = specificEnergy();
        if (q < MELT_START) return 0;
        if (q < MELT_END) return (q - MELT_START) / MELTING_HEAT;
        if (q < BOIL_START) return 1;
        return 1 - vaporFraction();
    }
    public double vaporFraction() { return Math.min(1, Math.max(0, (specificEnergy() - BOIL_START) / VAPORIZATION_HEAT)); }
    public double solidFraction() { return 1 - liquidFraction() - vaporFraction(); }
    public double latentEnergy() {
        return mass * (Math.min(MELTING_HEAT, Math.max(0, specificEnergy() - MELT_START))
                + Math.max(0, specificEnergy() - BOIL_START));
    }
    public double sensibleEnergy() { return energy - latentEnergy(); }
}
