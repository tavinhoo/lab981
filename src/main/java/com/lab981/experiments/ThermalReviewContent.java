package com.lab981.experiments;

import com.lab981.model.Calorimetry;
import com.lab981.model.HeatingSample;
import com.lab981.model.IdealGas;
import com.lab981.model.ImageOptics;
import com.lab981.model.LightInterface;
import com.lab981.model.Oscillations;
import com.lab981.model.ThermalReviewSession.Question;
import com.lab981.model.Wave;
import com.lab981.ui.Text;

final class ThermalReviewContent {
    private ThermalReviewContent() {}
    static String explanation(Question question) {
        String key="thermalReview."+question.key()+".explain";
        return switch(question) {
            case MIX -> Text.get(key,Text.number(Calorimetry.celsius(new Calorimetry(.5,Calorimetry.kelvin(20),.5,Calorimetry.kelvin(60)).equilibrium())));
            case MELT -> {
                var sample=new HeatingSample(.5,104500);
                yield Text.get(key,Text.number(Calorimetry.celsius(sample.temperature())),Text.number(sample.liquidFraction()*100));
            }
            case GAS -> {
                var gas=new IdealGas(.025,300,.5);
                yield Text.get(key,Text.number(gas.state(IdealGas.Process.ISOTHERMAL,1).pressure()/gas.pressure()));
            }
            case ENGINE -> {
                var engine=new IdealGas.Engine(600,300,1000);
                yield Text.get(key,Text.number(engine.efficiency()*100),Text.number(engine.rejected()));
            }
            case PENDULUM -> {
                var shortPendulum=new Oscillations(1,10,1,.3,.1);
                var longPendulum=new Oscillations(1,10,4,.3,.1);
                yield Text.get(key,Text.number(longPendulum.pendulumPeriod()/shortPendulum.pendulumPeriod()));
            }
            case WAVE -> Text.get(key,Text.number(new Wave(.4,2,3,0).speed()));
            case ECHO -> Text.get(key,Text.number(Wave.echoTime(17.15)));
            case REFRACTION -> Text.get(key,Text.summaryNumber(Math.toDegrees(new LightInterface(1,1.5,Math.toRadians(30)).refracted().orElseThrow())));
            case LENS -> {
                var lens=new ImageOptics(ImageOptics.Type.CONVERGING_LENS,.2,.1,.04);
                yield Text.get(key,Text.number(lens.imageDistance().orElseThrow()*100),Text.number(lens.magnification().orElseThrow()));
            }
        };
    }
}
