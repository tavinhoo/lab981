package com.lab981.model;

import java.util.OptionalDouble;

/** Two resistive loads, either series or parallel; switch B opens the series loop or branch B. */
public record ResistorNetwork(double voltage,double resistanceA,double resistanceB,boolean parallel,boolean closedB,double duration) {
    public ResistorNetwork {
        Motion1D.finite(voltage,resistanceA,resistanceB,duration);
        if(voltage<0||voltage>12||resistanceA<1||resistanceA>100||resistanceB<1||resistanceB>100||duration<0||duration>120)
            throw new IllegalArgumentException("range");
    }
    public OptionalDouble equivalentResistance(){
        if(parallel) return OptionalDouble.of(closedB?resistanceA*resistanceB/(resistanceA+resistanceB):resistanceA);
        return closedB?OptionalDouble.of(resistanceA+resistanceB):OptionalDouble.empty();
    }
    public double currentA(){return parallel?voltage/resistanceA:closedB?voltage/(resistanceA+resistanceB):0;}
    public double currentB(){return parallel?(closedB?voltage/resistanceB:0):currentA();}
    public double totalCurrent(){return parallel?currentA()+currentB():currentA();}
    public double voltageA(){return resistanceA*currentA();}
    public double voltageB(){return resistanceB*currentB();}
    public double switchVoltage(){return closedB?0:voltage;}
    public double powerA(){return voltageA()*currentA();}
    public double powerB(){return voltageB()*currentB();}
    public double power(){return powerA()+powerB();}
    public double energy(){return power()*duration;}
}
