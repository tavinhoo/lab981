package com.lab981.experiments;

import com.lab981.model.LightInterface;
import com.lab981.ui.MotionWorkbench.Parameter;
import com.lab981.ui.StaticWorkbench;
import com.lab981.ui.StaticWorkbench.Result;
import com.lab981.ui.StaticWorkbench.Value;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class LightExperiment {
    public Node view() {
        return new StaticWorkbench("light","science-room.png",List.of(new Parameter("light.incident",30,0,89),
                new Parameter("light.n1",1,1,2.5),new Parameter("light.n2",1.5,1,2.5),
                new Parameter("light.objectDistance",.3,.1,.8)),this::result).view();
    }
    private Result result(Map<String,Double> p) {
        var light=new LightInterface(p.get("light.n1"),p.get("light.n2"),Math.toRadians(p.get("light.incident")));
        double object=p.get("light.objectDistance");
        List<Value> focus=new ArrayList<>(List.of(new Value("light.incidentAngle",Math.toDegrees(light.incident()),"°"),
                new Value("light.reflected",Math.toDegrees(light.reflected()),"°")));
        light.refracted().ifPresent(angle->focus.add(new Value("light.refracted",Math.round(Math.toDegrees(angle)*100)/100.0,"°")));
        List<Value> details=new ArrayList<>(List.of(new Value("light.imageDistance",LightInterface.mirrorImage(object),"m")));
        light.criticalAngle().ifPresent(angle->details.add(new Value("light.critical",Math.toDegrees(angle),"°")));
        return new Result(focus,details,Text.get(light.totalInternalReflection()?"light.tir":"light.transmitted"),List.of(),
                (g,w,h)->draw(g,w,h,light,object),Math.toDegrees(light.reflected()),Text.get("light.reason",Text.number(Math.toDegrees(light.reflected()))));
    }
    private static void draw(GraphicsContext g,double w,double h,LightInterface light,double object) {
        g.setFill(Color.rgb(255,255,255,.94));g.fillRoundRect(.06*w,.1*h,.88*w,.80*h,12,12);
        double x=.35*w,y=.43*h,r=Math.min(.24*w,.26*h);
        g.setFill(Color.rgb(93,174,220,.25));g.fillRect(.1*w,y,.50*w,.28*h);
        g.setFill(Color.web("#243b4b"));g.fillText("n₁ = "+Text.number(light.n1()),.12*w,.16*h);
        g.fillText("n₂ = "+Text.number(light.n2()),.12*w,.68*h);
        g.setStroke(Color.web("#6c8393"));g.setLineWidth(2);g.strokeLine(.1*w,y,.60*w,y);
        g.setLineDashes(5,4);g.strokeLine(x,.17*h,x,.71*h);g.setLineDashes();g.fillText(Text.get("light.normal"),x+5,.17*h);
        double a=light.incident();
        ray(g,x-r*Math.sin(a),y-r*Math.cos(a),x,y,Color.web("#b65a3d"));
        ray(g,x,y,x+r*Math.sin(a),y-r*Math.cos(a),Color.web("#7953a1"));
        light.refracted().ifPresent(b->ray(g,x,y,x+r*Math.sin(b),y+r*Math.cos(b),Color.web("#246b99")));
        g.setStroke(Color.web("#536775"));g.setLineWidth(1.4);
        g.strokeArc(x-25,y-25,50,50,90,Math.toDegrees(a),javafx.scene.shape.ArcType.OPEN);
        g.strokeArc(x-30,y-30,60,60,90,-Math.toDegrees(a),javafx.scene.shape.ArcType.OPEN);
        light.refracted().ifPresent(b->g.strokeArc(x-25,y-25,50,50,270,Math.toDegrees(b),javafx.scene.shape.ArcType.OPEN));
        g.setFill(Color.web("#243b4b"));g.fillText(Text.get("light.incidentAngle"),.12*w,.77*h);
        g.setFill(Color.web("#b65a3d"));g.fillRect(.10*w,.75*h,7,7);
        g.setFill(Color.web("#7953a1"));g.fillRect(.10*w,.79*h,7,7);
        g.setFill(Color.web("#243b4b"));g.fillText(Text.get("light.reflected"),.12*w,.81*h);
        g.setFill(Color.web("#246b99"));g.fillRect(.10*w,.83*h,7,7);
        g.setFill(Color.web("#243b4b"));g.fillText(Text.get("light.refracted"),.12*w,.85*h);
        double mirror=.77*w,base=.60*h,d=object/.8*.13*w;
        g.setStroke(Color.web("#617a89"));g.setLineWidth(4);g.strokeLine(mirror,.26*h,mirror,.66*h);
        g.setFill(Color.web("#243b4b"));g.fillText(Text.get("light.mirror"),.65*w,.20*h);
        ray(g,mirror-d,base,mirror-d,base-.17*h,Color.web("#b65a3d"));
        g.setLineDashes(5,4);ray(g,mirror+d,base,mirror+d,base-.17*h,Color.web("#7953a1"));
        g.setStroke(Color.web("#7953a1"));g.strokeLine(mirror,.49*h,mirror+d,base-.17*h);g.setLineDashes();
        ray(g,mirror-d,base-.17*h,mirror,.49*h,Color.web("#b65a3d"));
        ray(g,mirror,.49*h,mirror-d,.55*h,Color.web("#7953a1"));
        g.setFill(Color.web("#243b4b"));g.fillText(Text.get("light.virtual"),.65*w,.75*h);
        g.fillText(Text.number(object)+" m",.65*w,.80*h);
    }
    static void ray(GraphicsContext g,double x1,double y1,double x2,double y2,Color color) {
        g.setStroke(color);g.setFill(color);g.setLineWidth(2.5);g.strokeLine(x1,y1,x2,y2);
        double dx=x2-x1,dy=y2-y1,len=Math.hypot(dx,dy);
        if(len==0)return;dx/=len;dy/=len;
        g.fillPolygon(new double[]{x2,x2-9*dx+4*dy,x2-9*dx-4*dy},new double[]{y2,y2-9*dy-4*dx,y2-9*dy+4*dx},3);
    }
}
