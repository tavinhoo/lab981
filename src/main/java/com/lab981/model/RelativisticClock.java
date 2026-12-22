package com.lab981.model;

/** Two events on the worldline of a clock moving uniformly relative to the selected inertial frame. */
public record RelativisticClock(double speed,double properInterval) {
    public RelativisticClock {
        Motion1D.finite(speed,properInterval);
        if(speed<0||speed>.999*PhotoelectricEffect.C||properInterval<0||properInterval>30)throw new IllegalArgumentException("range");
    }
    public double beta(){return speed/PhotoelectricEffect.C;}
    public double gamma(){return 1/Math.sqrt((1-beta())*(1+beta()));}
    public double frameInterval(){return gamma()*properInterval;}
    public double elapsedProper(double frameTime){
        Motion1D.finite(frameTime);
        if(frameTime<0||frameTime>frameInterval())throw new IllegalArgumentException("range");
        return frameTime/gamma();
    }
}
