package com.lab981.model;

import java.util.OptionalDouble;

/** Geometrical optics at a flat stationary boundary; angles in radians from the normal. */
public record LightInterface(double n1,double n2,double incident) {
    public LightInterface {
        Motion1D.finite(n1,n2,incident);
        if(n1<1 || n1>2.5 || n2<1 || n2>2.5 || incident<0 || incident>Math.PI/2) throw new IllegalArgumentException("range");
    }
    public double reflected() { return incident; }
    public OptionalDouble criticalAngle() { return n1>n2?OptionalDouble.of(Math.asin(n2/n1)):OptionalDouble.empty(); }
    public boolean totalInternalReflection() { return criticalAngle().isPresent() && incident>criticalAngle().getAsDouble(); }
    public OptionalDouble refracted() {
        return totalInternalReflection()?OptionalDouble.empty():OptionalDouble.of(Math.asin(Math.min(1,n1/n2*Math.sin(incident))));
    }
    public static double mirrorImage(double objectDistance) {
        Motion1D.finite(objectDistance);
        if(objectDistance<=0) throw new IllegalArgumentException("range");
        return -objectDistance;
    }
}
