package com.lab981.experiments;

import com.lab981.model.Induction;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;
import static com.lab981.experiments.BulbExperiment.*;

public final class InductionExperiment {
    public Node view(){return new MotionWorkbench("induction",List.of(new Parameter("induction.position",-.4,-1,1),
            new Parameter("induction.speed",.2,-.5,.5),new Parameter("induction.turns",100,1,500),new Parameter("induction.area",.02,.005,.05),
            new Parameter("induction.angle",0,0,180),new Parameter("induction.field",.1,0,.2),new Parameter("bulb.resistance",10,1,100),
            new Parameter("motion.duration",4,0,10)),List.of(new ChoiceParameter("induction.loop",List.of(new Choice("bulb.closed",1),new Choice("bulb.open",0)))),this::run)
            .withTopDownBackdrop("science-room.png").view();}
    private Run run(Map<String,Double> p){
        var m=new Induction(p.get("induction.position"),p.get("induction.speed"),p.get("induction.turns"),p.get("induction.area"),Math.toRadians(p.get("induction.angle")),p.get("induction.field"),p.get("bulb.resistance"),p.get("induction.loop")==1);
        double end=p.get("motion.duration");
        return new Run(end,true,List.of(),List.of(new MotionGraph.Chart(Text.get("induction.fluxChart"),List.of(series("induction.flux",t->m.flux(t)*1000,BLUE))),
                new MotionGraph.Chart(Text.get("induction.emfChart"),List.of(series("induction.emf",m::emf,ORANGE))),
                new MotionGraph.Chart(Text.get("induction.currentChart"),List.of(series("induction.current",m::current,GREEN)))),
                new Readouts(List.of(reading("induction.flux",t->m.flux(t)*1000,"mWb"),reading("induction.emf",m::emf,"V"),reading("induction.current",m::current,"A")),
                        List.of(new ReadingGroup("readings.instant",List.of(reading("induction.position",m::position,"m"),reading("induction.linkage",t->m.turns()*m.flux(t),"Wb·turn")))),
                        t->Text.get(!m.closed()?"induction.openStatus":Math.abs(m.current(t))<1e-12?"induction.zero":m.current(t)>0?"induction.ccw":"induction.cw")),
                m.emf(0),Text.get("induction.reason",Text.number(m.emf(0))),List.of(),(g,w,h,t)->draw(g,w,h,t,end,m));
    }
    private static void draw(GraphicsContext g,double w,double h,double t,double end,Induction m){
        panel(g,w,h);double center=.5*w,y=.45*h,scale=.30*w/Math.max(1,Math.max(Math.abs(m.position(0)),Math.abs(m.position(end))));
        double x=center+scale*m.position(t);
        wire(g,.13*w,y,.87*w,y);g.setFill(Color.web("#246b99"));g.fillRoundRect(x-31,y-14,31,28,4,4);
        g.setFill(Color.web("#b65a3d"));g.fillRoundRect(x,y-14,31,28,4,4);g.setFill(Color.WHITE);g.fillText("S",x-20,y+4);g.fillText("N",x+10,y+4);
        g.save();g.translate(center,y);g.rotate(-Math.toDegrees(m.angle()));g.setStroke(Color.web("#a47a41"));g.setLineWidth(3);
        for(int i=-2;i<=2;i++)g.strokeOval(i*8-13,-.23*h,26,.46*h);
        g.restore();
        ElectricChargeExperiment.arrow(g,x,y-28,m.speed(),0,Color.web("#b65a3d"));
        ElectricChargeExperiment.arrow(g,center,y-.29*h,Math.cos(m.angle()),Math.sin(m.angle()),Color.web("#246b99"));
        label(g,Text.get("induction.magnet"),x-25,y+35);label(g,Text.get("induction.coil"),center+35,y-.18*h);
        label(g,Text.get("induction.positionLabel",Text.summaryNumber(m.position(t))),.12*w,.16*h);
        label(g,Text.get("induction.directionLabel"),.12*w,.70*h);
        label(g,Text.get(!m.closed()?"induction.openStatus":Math.abs(m.current(t))<1e-12?"induction.zero":m.current(t)>0?"induction.ccw":"induction.cw"),.12*w,.76*h);
        switchSymbol(g,.72*w,.77*h,.83*w,.77*h,m.closed());
    }
}
