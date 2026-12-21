package com.lab981.model;

/** Massless horizontal lever, counterclockwise torque positive. */
public record LeverBalance(double leftMass, double leftArm, double rightMass, double rightArm) {
    public LeverBalance {
        Motion1D.finite(leftMass, leftArm, rightMass, rightArm);
        if (leftMass < 0 || leftMass > 20 || rightMass < 0 || rightMass > 20
                || leftArm < 0 || leftArm > 3 || rightArm < 0 || rightArm > 3)
            throw new IllegalArgumentException("range");
    }
    public double leftTorque() { return leftMass * CartDynamics.G * leftArm; }
    public double rightTorque() { return -rightMass * CartDynamics.G * rightArm; }
    public double netTorque() { return leftTorque() + rightTorque(); }
    public double support() { return (leftMass + rightMass) * CartDynamics.G; }
    public boolean balanced() { return Math.abs(netTorque()) < 1e-9; }
}
