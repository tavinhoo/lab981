package com.lab981.model;

/** Ideal dipole in a plane and an infinitely long wire normal to that plane. */
public record MagneticFields(double moment,double radius,double angle,double current,double testCharge,double speed,double velocityAngle) {
    public static final double MU0=4*Math.PI*1e-7;
    public MagneticFields {
        Motion1D.finite(moment,radius,angle,current,testCharge,speed,velocityAngle);
        if(Math.abs(moment)>10||radius<.1||radius>1||Math.abs(angle)>Math.PI||Math.abs(current)>10||Math.abs(testCharge)>10e-6||speed<0||speed>1000||Math.abs(velocityAngle)>Math.PI)
            throw new IllegalArgumentException("range");
    }
    public double dipoleX(){return MU0/(4*Math.PI)*moment*(3*Math.cos(angle)*Math.cos(angle)-1)/Math.pow(radius,3);}
    public double dipoleY(){return MU0/(4*Math.PI)*moment*3*Math.cos(angle)*Math.sin(angle)/Math.pow(radius,3);}
    public double dipoleMagnitude(){return Math.hypot(dipoleX(),dipoleY());}
    public double wireField(){return MU0*current/(2*Math.PI*radius);}
    /** At the point to the right of the wire, B is along +y for positive current. */
    public double forceZ(){
        double sine=Math.sin(velocityAngle);
        return Math.abs(sine)<1e-15?0:testCharge*speed*wireField()*sine;
    }
}
