package com.lab981.model;

import java.util.OptionalDouble;

/** Bohr hydrogen energy levels, using 13.6 eV binding energy at n = 1. */
public record HydrogenTransition(int initial,int target) {
    public HydrogenTransition {
        if(initial<1||initial>6||target<1||target>6)throw new IllegalArgumentException("range");
    }
    public static double levelEnergy(int n){
        if(n<1||n>6)throw new IllegalArgumentException("range");
        return -PhotoelectricEffect.joules(13.6)/(n*n);
    }
    public double energyChange(){return levelEnergy(target)-levelEnergy(initial);}
    public double photonEnergy(){return Math.abs(energyChange());}
    public boolean emission(){return target<initial;}
    public OptionalDouble frequency(){return initial==target?OptionalDouble.empty():OptionalDouble.of(photonEnergy()/PhotoelectricEffect.H);}
    public OptionalDouble wavelength(){return frequency().isPresent()?OptionalDouble.of(PhotoelectricEffect.C/frequency().getAsDouble()):OptionalDouble.empty();}
}
