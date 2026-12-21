package com.lab981.model;

/** Established sinusoidal traveling wave and optional reflection from x = 12 m. */
public record Wave(double amplitude, double frequency, double wavelength, double reflection) {
    public static final double LENGTH=12;
    public Wave {
        Motion1D.finite(amplitude,frequency,wavelength,reflection);
        if(amplitude<0 || amplitude>.8 || frequency<.25 || frequency>4 || wavelength<1 || wavelength>6 || Math.abs(reflection)>1)
            throw new IllegalArgumentException("range");
    }
    public double speed() { return frequency*wavelength; }
    public double incident(double x,double t) { return amplitude*Math.sin(2*Math.PI*(frequency*t-x/wavelength)); }
    public double reflected(double x,double t) { return reflection*amplitude*Math.sin(2*Math.PI*(frequency*t-(2*LENGTH-x)/wavelength)); }
    public double displacement(double x,double t) { return incident(x,t)+reflected(x,t); }
    public double wavelengthIn(double newSpeed) { return newSpeed/frequency; }
    public static double echoTime(double distance) { return 2*distance/343; }
}
