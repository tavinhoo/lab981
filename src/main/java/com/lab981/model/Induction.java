package com.lab981.model;

/** Uniform field over a coil, with axial Gaussian field profile from a moving magnet. */
public record Induction(double initialPosition,double speed,double turns,double area,double angle,double peakField,double resistance,boolean closed) {
    public static final double WIDTH=.25;
    public Induction {
        Motion1D.finite(initialPosition,speed,turns,area,angle,peakField,resistance);
        if(turns!=Math.rint(turns))throw new IllegalArgumentException("integer");
        if(Math.abs(initialPosition)>1||Math.abs(speed)>.5||turns<1||turns>500||area<.005||area>.05||angle<0||angle>Math.PI||peakField<0||peakField>.2||resistance<1||resistance>100)
            throw new IllegalArgumentException("range");
    }
    public double position(double t){return initialPosition+speed*t;}
    public double flux(double t){
        double cosine=Math.cos(angle);if(Math.abs(cosine)<1e-15)return 0;
        return peakField*area*cosine*Math.exp(-Math.pow(position(t)/WIDTH,2)/2);
    }
    public double emf(double t){
        double emf=turns*flux(t)*position(t)*speed/(WIDTH*WIDTH);
        return emf==0?0:emf;
    }
    public double current(double t){return closed?emf(t)/resistance:0;}
}
