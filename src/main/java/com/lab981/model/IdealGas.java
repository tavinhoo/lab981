package com.lab981.model;

/** One mole of a monatomic ideal gas, quasistatic processes; positive work is done by the gas. */
public record IdealGas(double volume, double temperature, double ratio) {
    public static final double R = 8.314462618;
    public enum Process { ISOTHERMAL, ISOBARIC, ISOCHORIC }
    public record State(double volume, double temperature, double pressure, double work, double internalEnergy, double heat) {}

    public IdealGas {
        Motion1D.finite(volume, temperature, ratio);
        if (volume < .005 || volume > .1 || temperature < 100 || temperature > 600 || ratio < .5 || ratio > 2)
            throw new IllegalArgumentException("range");
    }

    public double pressure() { return R*temperature/volume; }

    public State state(Process process, double fraction) {
        Motion1D.finite(fraction);
        if (fraction < 0 || fraction > 1) throw new IllegalArgumentException("range");
        double scale = 1 + (ratio-1)*fraction;
        double v = process == Process.ISOCHORIC ? volume : volume*scale;
        double t = process == Process.ISOTHERMAL ? temperature : temperature*scale;
        double work = switch (process) {
            case ISOTHERMAL -> R*temperature*Math.log(scale);
            case ISOBARIC -> pressure()*(v-volume);
            case ISOCHORIC -> 0;
        };
        double deltaU = 1.5*R*(t-temperature);
        return new State(v,t,R*t/v,work,deltaU,deltaU+work);
    }

    public record Engine(double hot, double cold, double heatInput) {
        public Engine {
            Motion1D.finite(hot,cold,heatInput);
            if (cold <= 0 || hot < cold || heatInput < 0) throw new IllegalArgumentException("range");
        }
        public double efficiency() { return 1-cold/hot; }
        public double work() { return efficiency()*heatInput; }
        public double rejected() { return heatInput-work(); }
    }
}
