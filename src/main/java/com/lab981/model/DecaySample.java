package com.lab981.model;

import java.util.SplittableRandom;

/** Independent exponential decay lifetimes sampled once from a reproducible seed. */
public final class DecaySample {
    private final int initialCount;
    private final double halfLife;
    private final double[] lifetimes;

    public DecaySample(int initialCount,double halfLife,long seed){
        Motion1D.finite(halfLife);
        if(initialCount<1||initialCount>144||halfLife<1||halfLife>30||seed<0||seed>1_000_000)throw new IllegalArgumentException("range");
        this.initialCount=initialCount;this.halfLife=halfLife;
        lifetimes=new double[initialCount];
        var random=new SplittableRandom(seed);
        for(int i=0;i<initialCount;i++)lifetimes[i]=-Math.log1p(-Math.max(1e-16,random.nextDouble()))/decayConstant();
    }
    public int initialCount(){return initialCount;}
    public double halfLife(){return halfLife;}
    public double decayConstant(){return Math.log(2)/halfLife;}
    public double expected(double time){checkTime(time);return initialCount*Math.exp(-decayConstant()*time);}
    public boolean survives(int particle,double time){checkTime(time);return lifetimes[particle]>time;}
    public int observed(double time){
        checkTime(time);int remaining=0;
        for(double lifetime:lifetimes)if(lifetime>time)remaining++;
        return remaining;
    }
    private static void checkTime(double time){Motion1D.finite(time);if(time<0||time>120)throw new IllegalArgumentException("range");}
}
