package com.lab981.experiments;

import com.lab981.model.Generator;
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

public final class GeneratorExperiment {
    public Node view(){return new MotionWorkbench("generator",List.of(new Parameter("generator.turns",100,10,200),
            new Parameter("induction.field",.1,0,.1),new Parameter("induction.area",.02,.005,.02),new Parameter("generator.frequency",1,0,3),
            new Parameter("generator.primary",50,50,200),new Parameter("generator.secondary",100,25,100),new Parameter("generator.input",6,0,6),
            new Parameter("motion.duration",3,0,10)),List.of(new ChoiceParameter("generator.supply",List.of(new Choice("generator.ac",1),new Choice("generator.dc",0)))),this::run)
            .withTopDownBackdrop("science-room.png").view();}
    private Run run(Map<String,Double> p){
        var g=new Generator(p.get("generator.turns"),p.get("induction.field"),p.get("induction.area"),p.get("generator.frequency"));
        var tr=new Generator.Transformer(p.get("generator.primary"),p.get("generator.secondary"),p.get("generator.input"),g.frequency(),p.get("generator.supply")==1);
        return new Run(p.get("motion.duration"),true,List.of(),List.of(new MotionGraph.Chart(Text.get("generator.emfChart"),List.of(series("induction.emf",g::emf,BLUE))),
                new MotionGraph.Chart(Text.get("generator.transformerChart"),List.of(series("generator.primaryInstant",tr::primaryAt,BLUE),series("generator.secondaryInstant",tr::secondaryAt,ORANGE)))),
                new Readouts(List.of(reading("generator.amplitude",t->g.amplitude(),"V"),reading("generator.frequency",t->g.frequency(),"Hz"),reading("generator.output",t->tr.secondaryRms(),"V")),
                        List.of(new ReadingGroup("readings.instant",List.of(reading("induction.flux",t->g.flux(t)*1000,"mWb"),reading("induction.emf",g::emf,"V"),
                                reading("generator.primaryInstant",tr::primaryAt,"V"),reading("generator.secondaryInstant",tr::secondaryAt,"V"))),new ReadingGroup("generator.transformer",List.of(reading("generator.ratio",t->tr.ratio(),"×"),reading("generator.primaryRms",t->tr.ac()&&tr.frequency()==0?0:tr.primaryVoltage(),"V")))),
                        t->Text.get(!tr.ac()?"generator.dcStatus":g.frequency()==0?"generator.stopped":"generator.acStatus")),
                tr.secondaryRms(),Text.get("generator.reason",Text.number(tr.secondaryRms())),List.of(),(gc,w,h,t)->draw(gc,w,h,t,g,tr));
    }
    private static void draw(GraphicsContext gc,double w,double h,double t,Generator g,Generator.Transformer tr){
        panel(gc,w,h);double x=.28*w,y=.45*h;
        label(gc,Text.get("generator.rotor"),.12*w,.18*h);label(gc,Text.get("generator.transformer"),.57*w,.18*h);
        gc.setFill(Color.web("#b65a3d"));gc.fillRoundRect(x-65,y-45,25,90,6,6);gc.setFill(Color.web("#246b99"));gc.fillRoundRect(x+40,y-45,25,90,6,6);
        gc.setFill(Color.WHITE);gc.fillText("N",x-57,y+4);gc.fillText("S",x+49,y+4);
        for(int i=-1;i<=1;i++)ElectricChargeExperiment.arrow(gc,x-31,y+i*19,1,0,Color.web("#246b99"));
        gc.setStroke(Color.web("#a47a41"));gc.setLineWidth(4);double width=Math.max(3,64*Math.abs(Math.sin(g.angle(t))));gc.strokeOval(x-width/2,y-42,width,84);
        ElectricChargeExperiment.arrow(gc,x,y,Math.cos(g.angle(t)),Math.sin(g.angle(t)),Color.web("#b65a3d"));
        label(gc,"ε = "+Text.summaryNumber(g.emf(t))+" V",x-58,y+70);
        double tx=.72*w,ty=y;gc.setStroke(Color.web("#607d8b"));gc.setLineWidth(9);gc.strokeRect(tx-45,ty-45,90,90);
        windings(gc,tx-45,ty,(int)Math.round(3+tr.primaryTurns()/40));windings(gc,tx+45,ty,(int)Math.round(3+tr.secondaryTurns()/20));
        label(gc,"N₁ = "+Text.number(tr.primaryTurns()),tx-82,ty+65);label(gc,"N₂ = "+Text.number(tr.secondaryTurns()),tx+15,ty+65);
        label(gc,"V₁ = "+Text.summaryNumber(tr.primaryAt(t))+" V",tx-90,ty+83);label(gc,"V₂ = "+Text.summaryNumber(tr.secondaryAt(t))+" V",tx+15,ty+83);
        label(gc,Text.get(tr.ac()?"generator.ac":"generator.dc"),.59*w,.77*h);label(gc,Text.get("generator.legend"),.12*w,.85*h);
    }
    private static void windings(GraphicsContext gc,double x,double y,int turns){
        gc.setStroke(Color.web("#a47a41"));gc.setLineWidth(2.5);
        for(int i=0;i<turns;i++)gc.strokeOval(x-18,y-30+60.0*i/turns,36,12);
    }
}
