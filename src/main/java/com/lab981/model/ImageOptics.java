package com.lab981.model;

import java.util.OptionalDouble;

/** Thin lenses and paraxial spherical mirrors. Real image distances are positive. */
public record ImageOptics(Type type,double objectDistance,double focalMagnitude,double objectHeight) {
    public enum Type { CONVERGING_LENS, DIVERGING_LENS, CONCAVE_MIRROR, CONVEX_MIRROR }
    public ImageOptics {
        Motion1D.finite(objectDistance,focalMagnitude,objectHeight);
        if(type==null || objectDistance<.05 || objectDistance>1 || focalMagnitude<.05 || focalMagnitude>.5 || objectHeight<=0)
            throw new IllegalArgumentException("range");
    }
    public boolean mirror() { return type==Type.CONCAVE_MIRROR || type==Type.CONVEX_MIRROR; }
    public double focalLength() { return type==Type.CONVERGING_LENS || type==Type.CONCAVE_MIRROR?focalMagnitude:-focalMagnitude; }
    public OptionalDouble imageDistance() {
        double f=focalLength();
        if(Math.abs(objectDistance-f)<=1e-12) return OptionalDouble.empty();
        return OptionalDouble.of(f*objectDistance/(objectDistance-f));
    }
    public OptionalDouble magnification() { return imageDistance().isPresent()?OptionalDouble.of(-imageDistance().getAsDouble()/objectDistance):OptionalDouble.empty(); }
    public OptionalDouble imageHeight() { return magnification().isPresent()?OptionalDouble.of(objectHeight*magnification().getAsDouble()):OptionalDouble.empty(); }
}
