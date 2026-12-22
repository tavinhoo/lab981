package com.lab981.model;

/** Single-photon ideal emission; SI units, constant yield above threshold. */
public record PhotoelectricEffect(double frequency, double irradiance, double workFunction) {
    public static final double H = 6.62607015e-34;
    public static final double E_CHARGE = 1.602176634e-19;
    public static final double C = 299792458;
    public static final double YIELD = .1;
    public enum EnergyState { BELOW, THRESHOLD, ABOVE }

    public PhotoelectricEffect {
        Motion1D.finite(frequency, irradiance, workFunction);
        if (frequency < 200e12 || frequency > 1800e12 || irradiance < 0 || irradiance > 10
                || workFunction < 2*E_CHARGE || workFunction > 5*E_CHARGE) throw new IllegalArgumentException("range");
    }
    public static double joules(double electronVolts) { return electronVolts*E_CHARGE; }
    public static double ev(double joules) { return joules/E_CHARGE; }
    public double photonEnergy() { return H*frequency; }
    public double thresholdFrequency() { return workFunction/H; }
    public double wavelength() { return C/frequency; }
    public EnergyState energyState() {
        double difference=photonEnergy()-workFunction;
        // Half the last displayed digit of the threshold in THz.
        if (Math.abs(frequency-thresholdFrequency())<=500_000) return EnergyState.THRESHOLD;
        return difference<0?EnergyState.BELOW:EnergyState.ABOVE;
    }
    public double maxKineticEnergy() { return energyState()==EnergyState.ABOVE?photonEnergy()-workFunction:0; }
    public double photonFlux() { return irradiance/photonEnergy(); }
    public double emissionFlux() { return energyState()==EnergyState.ABOVE?YIELD*photonFlux():0; }
}
