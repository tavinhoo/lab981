package com.lab981.model;

/** Two point sources on the x axis and a probe on their perpendicular bisector. SI units. */
public record ElectricCharges(double chargeA, double chargeB, double separation, double probeY, double testCharge) {
    public static final double K = 8.9875517923e9;
    public ElectricCharges {
        Motion1D.finite(chargeA,chargeB,separation,probeY,testCharge);
        if (Math.abs(chargeA)>10e-6 || Math.abs(chargeB)>10e-6 || Math.abs(testCharge)>10e-6
                || separation<.1 || separation>1 || probeY<0 || probeY>1) throw new IllegalArgumentException("range");
    }
    public double forceOnB() { return K*chargeA*chargeB/(separation*separation); }
    public double probeDistance() { return Math.hypot(separation/2,probeY); }
    public double fieldX() { return K*(chargeA-chargeB)*separation/2/Math.pow(probeDistance(),3); }
    public double fieldY() { return K*(chargeA+chargeB)*probeY/Math.pow(probeDistance(),3); }
    public double fieldMagnitude() { return Math.hypot(fieldX(),fieldY()); }
    public double testForceX() { return testCharge*fieldX(); }
    public double testForceY() { return testCharge*fieldY(); }
    public double potential(double y) {
        Motion1D.finite(y);
        return K*(chargeA+chargeB)/Math.hypot(separation/2,y);
    }
    public double potentialDifference() { return potential(probeY)-potential(1); }
}
