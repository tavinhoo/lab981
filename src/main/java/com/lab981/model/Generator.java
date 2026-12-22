package com.lab981.model;

/** Rigid coil rotating in a uniform static field; ideal unloaded generator. */
public record Generator(double turns,double field,double area,double frequency) {
    public Generator {
        Motion1D.finite(turns,field,area,frequency);
        if(turns!=Math.rint(turns))throw new IllegalArgumentException("integer");
        if(turns<10||turns>200||field<0||field>.1||area<.005||area>.02||frequency<0||frequency>3)
            throw new IllegalArgumentException("range");
    }
    public double angle(double t){return 2*Math.PI*frequency*t;}
    public double flux(double t){return field*area*Math.cos(angle(t));}
    public double amplitude(){return turns*field*area*2*Math.PI*frequency;}
    public double emf(double t){return amplitude()*Math.sin(angle(t));}
    public record Transformer(double primaryTurns,double secondaryTurns,double primaryVoltage,double frequency,boolean ac){
        public Transformer {
            Motion1D.finite(primaryTurns,secondaryTurns,primaryVoltage,frequency);
            if(primaryTurns!=Math.rint(primaryTurns)||secondaryTurns!=Math.rint(secondaryTurns))throw new IllegalArgumentException("integer");
            if(primaryTurns<50||primaryTurns>200||secondaryTurns<25||secondaryTurns>100
                    ||primaryVoltage<0||primaryVoltage>6||frequency<0||frequency>3)throw new IllegalArgumentException("range");
        }
        public double ratio(){return secondaryTurns/primaryTurns;}
        public double secondaryRms(){return ac&&frequency>0?primaryVoltage*ratio():0;}
        public double primaryAt(double t){return ac?frequency==0?0:Math.sqrt(2)*primaryVoltage*Math.sin(2*Math.PI*frequency*t):primaryVoltage;}
        public double secondaryAt(double t){return Math.sqrt(2)*secondaryRms()*Math.sin(2*Math.PI*frequency*t);}
    }
}
