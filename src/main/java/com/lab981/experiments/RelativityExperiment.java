package com.lab981.experiments;

import com.lab981.model.PhotoelectricEffect;
import com.lab981.model.RelativisticClock;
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

public final class RelativityExperiment {
    public Node view(){
        return new MotionWorkbench("relativity",List.of(new Parameter("relativity.beta",.6,0,.999),
                new Parameter("relativity.properInterval",8,0,30)),this::run).withTopDownBackdrop("science-room.png").view();
    }
    private Run run(Map<String,Double> p){
        var model=new RelativisticClock(p.get("relativity.beta")*PhotoelectricEffect.C,p.get("relativity.properInterval"));
        double end=model.frameInterval();
        return new Run(end,true,List.of(),List.of(new MotionGraph.Chart(Text.get("relativity.chart"),List.of(
                        series("relativity.frame",t->t,BLUE),series("relativity.proper",model::elapsedProper,ORANGE)))),
                new Readouts(List.of(reading("relativity.proper",model::elapsedProper,"s"),reading("relativity.frame",t->t,"s"),reading("relativity.gamma",t->model.gamma(),"×")),
                        List.of(new ReadingGroup("relativity.events",List.of(reading("relativity.properInterval",t->model.properInterval(),"s"),reading("relativity.frameInterval",t->end,"s"),reading("relativity.speed",t->model.speed(),"m/s")))),
                        t->Text.get("relativity.status",Text.summaryNumber(model.frameInterval()))),
                end,Text.get("relativity.reason",Text.number(end)),List.of(),(g,w,h,t)->draw(g,w,h,t,model));
    }
    private static void draw(GraphicsContext g,double w,double h,double t,RelativisticClock m){
        panel(g,w,h);double proper=m.elapsedProper(t),step=Math.floor(proper),phase=proper-step;
        boolean upward=((long)step&1)==0;
        double xRest=.26*w,xFrame=.58*w,bottom=.70*h;
        // One half-tick has unit vertical separation in both diagrams and gamma*beta horizontal displacement in the selected frame.
        double drift=m.gamma()*m.beta(),scale=Math.min(.36*h,.25*w/Math.max(1,drift));
        double top=bottom-scale,start=upward?bottom:top,finish=upward?top:bottom;
        label(g,Text.get("relativity.restClock"),.13*w,.17*h);label(g,Text.get("relativity.frameClock"),.53*w,.17*h);
        label(g,Text.get("relativity.elapsedLabel",Text.summaryNumber(proper)),.13*w,.24*h);
        label(g,Text.get("relativity.elapsedLabel",Text.summaryNumber(t)),.53*w,.24*h);
        mirror(g,xRest,top);mirror(g,xRest,bottom);
        g.setStroke(Color.web("#b65a3d"));g.setLineWidth(2);g.strokeLine(xRest,start,xRest,finish);
        photon(g,xRest,start+(finish-start)*phase);
        double endX=xFrame+drift*scale,clockX=xFrame+drift*scale*phase;
        g.setStroke(Color.web("#b65a3d"));g.setLineWidth(2);g.strokeLine(xFrame,start,endX,finish);
        g.setStroke(Color.web("#8299a5"));g.setLineDashes(4,4);g.strokeLine(xFrame,start,endX,start);g.strokeLine(endX,start,endX,finish);g.setLineDashes();
        mirror(g,clockX,top);mirror(g,clockX,bottom);photon(g,clockX,start+(finish-start)*phase);
        label(g,Text.get("relativity.tick",Text.summaryNumber(m.gamma())),.13*w,.80*h);
        label(g,Text.get("relativity.pathLegend"),.13*w,.86*h);
    }
    private static void mirror(GraphicsContext g,double x,double y){
        g.setFill(Color.web("#8299a5"));g.fillRoundRect(x-17,y-4,34,8,4,4);
    }
    private static void photon(GraphicsContext g,double x,double y){
        g.setFill(Color.web("#b65a3d"));g.fillOval(x-5,y-5,10,10);
    }
}
