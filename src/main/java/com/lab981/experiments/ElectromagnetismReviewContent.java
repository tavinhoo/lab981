package com.lab981.experiments;

import com.lab981.model.ElectricCharges;
import com.lab981.model.DcCircuit;
import com.lab981.model.ResistorNetwork;
import com.lab981.model.MagneticFields;
import com.lab981.model.Induction;
import com.lab981.model.Generator;
import com.lab981.model.ElectromagnetismReviewSession.Question;
import com.lab981.ui.Text;

final class ElectromagnetismReviewContent {
    private ElectromagnetismReviewContent(){}
    static String explanation(Question question){
        String key="electricReview."+question.key()+".explain";
        return switch(question){
            case COULOMB -> {
                var first=new ElectricCharges(2e-6,-2e-6,.4,.35,1e-6);
                var second=new ElectricCharges(2e-6,-2e-6,.8,.35,1e-6);
                yield Text.get(key,Text.number(second.forceOnB()/first.forceOnB()));
            }
            case FIELD -> {
                var first=new ElectricCharges(2e-6,-2e-6,.4,.35,1e-6);
                var second=new ElectricCharges(2e-6,-2e-6,.4,.35,-1e-6);
                yield Text.get(key,Text.number(second.fieldMagnitude()/first.fieldMagnitude()),Text.number(second.testForceX()/first.testForceX()));
            }
            case OHM -> {
                var circuit=new DcCircuit(6,3,true);
                yield Text.get(key,Text.number(circuit.current()),Text.number(circuit.power()));
            }
            case SERIES -> Text.get(key,Text.number(new ResistorNetwork(6,3,3,false,true,10).equivalentResistance().orElseThrow()));
            case PARALLEL -> {
                var parallel=new ResistorNetwork(6,3,3,true,true,10);
                var open=new ResistorNetwork(6,3,3,true,false,10);
                yield Text.get(key,Text.number(parallel.equivalentResistance().orElseThrow()),Text.number(open.currentA()));
            }
            case MAGNET -> Text.get(key,Text.number(new MagneticFields(1,.3,0,5,2e-6,100,0).forceZ()));
            case INDUCTION -> Text.get(key,Text.number(new Induction(-.4,0,100,.02,0,.1,10,true).emf(1)));
            case OPEN -> {
                var open=new Induction(-.4,.2,100,.02,0,.1,10,false);
                yield Text.get(key,Text.summaryNumber(open.emf(0)),Text.number(open.current(0)));
            }
            case TRANSFORMER -> {
                var ac=new Generator.Transformer(50,100,6,1,true);
                var dc=new Generator.Transformer(50,100,6,1,false);
                yield Text.get(key,Text.number(ac.secondaryRms()),Text.number(dc.secondaryRms()));
            }
        };
    }
}
