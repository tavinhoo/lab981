package com.lab981.experiments;

import com.lab981.model.DecaySample;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;
import static com.lab981.experiments.BulbExperiment.*;

public final class DecayExperiment {
    public Node view(){
        return new MotionWorkbench("decay",List.of(new Parameter("decay.count",100,1,144),new Parameter("decay.halfLife",5,1,30),
                new Parameter("decay.seed",981,0,1000000),new Parameter("motion.duration",20,0,120)),this::run)
                .withTopDownBackdrop("science-room.png").view();
    }
    private Run run(Map<String,Double> p){
        double count=p.get("decay.count"),seed=p.get("decay.seed");
        if(count!=Math.rint(count)||seed!=Math.rint(seed))throw new IllegalArgumentException("wholeNumber");
        var model=new DecaySample((int)count,p.get("decay.halfLife"),(long)seed);
        double end=p.get("motion.duration");
        List<Milestone> milestones=new java.util.ArrayList<>();
        if(model.halfLife()<=end)milestones.add(new Milestone("decay.oneHalf",model.halfLife()));
        if(2*model.halfLife()<=end)milestones.add(new Milestone("decay.twoHalves",2*model.halfLife()));
        return new Run(end,true,List.of(),List.of(new MotionGraph.Chart(Text.get("decay.chart"),List.of(series("decay.expected",model::expected,BLUE),series("decay.observed",model::observed,ORANGE)))),
                new Readouts(List.of(reading("decay.expected",model::expected,""),reading("decay.observed",model::observed,""),reading("decay.fraction",t->100*model.expected(t)/model.initialCount(),"%")),
                        List.of(new ReadingGroup("readings.instant",List.of(reading("decay.decayed",t->model.initialCount()-model.observed(t),""),reading("decay.constant",t->model.decayConstant(),"s⁻¹"),reading("decay.halfLife",t->model.halfLife(),"s")))),
                        t->Text.get("decay.status")),model.expected(end),Text.get("decay.reason",Text.number(model.expected(end))),milestones,(g,w,h,t)->draw(g,w,h,t,model));
    }
    private static void draw(GraphicsContext g,double w,double h,double t,DecaySample model){
        panel(g,w,h);int columns=(int)Math.ceil(Math.sqrt(model.initialCount())),rows=(model.initialCount()+columns-1)/columns;
        double spacing=Math.min(.48*w/columns,.57*h/rows),left=.35*w-(columns-1)*spacing/2,top=.50*h-(rows-1)*spacing/2;
        double radius=Math.min(8,spacing*.31);
        label(g,Text.get("decay.virtualSample"),.13*w,.16*h);
        for(int i=0;i<model.initialCount();i++){
            double x=left+(i%columns)*spacing,y=top+(i/columns)*spacing;
            g.setFill(model.survives(i,t)?Color.web("#246b99"):Color.web("#c2cbd1"));g.fillOval(x-radius,y-radius,2*radius,2*radius);
        }
        double percentage=model.expected(t)/model.initialCount(),observed=(double)model.observed(t)/model.initialCount();
        label(g,Text.get("decay.expected"),.64*w,.32*h);bar(g,.64*w,.36*h,.22*w,percentage,BLUE);
        label(g,Text.summaryNumber(percentage*100)+" %",.64*w,.45*h);
        label(g,Text.get("decay.observed"),.64*w,.56*h);bar(g,.64*w,.60*h,.22*w,observed,ORANGE);
        label(g,Text.summaryNumber(observed*100)+" %",.64*w,.69*h);
        label(g,Text.get("decay.legend"),.13*w,.85*h);
    }
    private static void bar(GraphicsContext g,double x,double y,double width,double fraction,Color color){
        g.setFill(Color.web("#dce4e8"));g.fillRoundRect(x,y,width,13,6,6);g.setFill(color);g.fillRoundRect(x,y,width*fraction,13,6,6);
    }
}
