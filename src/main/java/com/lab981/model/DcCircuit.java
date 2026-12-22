package com.lab981.model;

/** Ideal DC source, positive finite resistance, ideal switch and measuring instruments. */
public record DcCircuit(double voltage,double resistance,boolean closed) {
    public DcCircuit {
        Motion1D.finite(voltage,resistance);
        if(voltage<0 || voltage>12 || resistance<1 || resistance>100) throw new IllegalArgumentException("range");
    }
    public double current(){return closed?voltage/resistance:0;}
    public double loadVoltage(){return current()*resistance;}
    public double switchVoltage(){return voltage-loadVoltage();}
    public double power(){return loadVoltage()*current();}
}
