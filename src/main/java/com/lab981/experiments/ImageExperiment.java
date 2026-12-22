package com.lab981.experiments;

import com.lab981.model.ImageOptics;
import com.lab981.ui.MotionWorkbench.Parameter;
import com.lab981.ui.MotionWorkbench.Choice;
import com.lab981.ui.MotionWorkbench.ChoiceParameter;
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

public final class ImageExperiment {
    public Node view() {
        return new StaticWorkbench("imaging","science-room.png",List.of(new Parameter("imaging.object",.2,.05,1),
                new Parameter("imaging.focal",.1,.05,.5)),List.of(new ChoiceParameter("imaging.type",List.of(
                new Choice("imaging.converging",0),new Choice("imaging.diverging",1),new Choice("imaging.concave",2),new Choice("imaging.convex",3)))),this::result).view();
    }
    private Result result(Map<String,Double> p) {
        var model=new ImageOptics(ImageOptics.Type.values()[p.get("imaging.type").intValue()],p.get("imaging.object"),p.get("imaging.focal"),.04);
        List<Value> focus=new ArrayList<>(List.of(new Value("imaging.signedFocal",model.focalLength(),"m")));
        List<Value> details=new ArrayList<>(List.of(new Value("imaging.objectHeight",model.objectHeight()*100,"cm")));
        String status=Text.get("imaging.infinity");double answer=Double.NaN;
        if(model.imageDistance().isPresent()) {
            answer=model.imageDistance().getAsDouble();double m=model.magnification().orElseThrow();
            focus.add(new Value("imaging.imageDistance",answer,"m"));focus.add(new Value("imaging.magnification",m,"×"));
            details.add(new Value("imaging.imageHeight",Math.abs(model.imageHeight().orElseThrow())*100,"cm"));
            status=Text.get(answer>0?"imaging.real":"imaging.virtual",Text.get(m<0?"imaging.inverted":"imaging.upright"));
        }
        return new Result(focus,details,status,List.of(),(g,w,h)->draw(g,w,h,model),answer,
                Double.isFinite(answer)?Text.get("imaging.reason",Text.number(answer)):status);
    }
    private static void draw(GraphicsContext g,double w,double h,ImageOptics model) {
        g.setFill(Color.rgb(255,255,255,.95));g.fillRoundRect(.06*w,.15*h,.88*w,.7*h,12,12);
        double center=.5*w,axis=.50*h,xScale=.36*w/Math.max(model.objectDistance(),model.focalMagnitude()),yScale=.18*h/model.objectHeight();
        double objectX=center-model.objectDistance()*xScale,objectY=axis-model.objectHeight()*yScale;
        double direction=model.mirror()?-1:1;
        g.setStroke(Color.web("#8299a5"));g.setLineWidth(1);g.strokeLine(.09*w,axis,.91*w,axis);
        g.setStroke(Color.web("#607d8b"));g.setLineWidth(5);
        if(model.mirror())g.strokeArc(model.focalLength()>0?center-.08*w:center,.23*h,.08*w,.54*h,model.focalLength()>0?-90:90,180,javafx.scene.shape.ArcType.OPEN);
        else g.strokeLine(center,.22*h,center,.78*h);
        g.setFill(Color.web("#243b4b"));double focus=center+direction*model.focalLength()*xScale;
        g.fillOval(focus-3,axis-3,6,6);g.fillText("F",focus-4,axis+18);
        if(!model.mirror()) {double other=2*center-focus;g.fillOval(other-3,axis-3,6,6);g.fillText("F",other-4,axis+18);}
        g.save();g.beginPath();g.rect(.08*w,.18*h,.84*w,.64*h);g.clip();
        LightExperiment.ray(g,objectX,axis,objectX,objectY,Color.web("#b65a3d"));
        LightExperiment.ray(g,objectX,objectY,center,objectY,Color.web("#246b99"));
        LightExperiment.ray(g,objectX,objectY,center,axis,Color.web("#7953a1"));
        double span=.42*w/xScale;
        LightExperiment.ray(g,center,objectY,center+direction*span*xScale,axis-model.objectHeight()*(1-span/model.focalLength())*yScale,Color.web("#246b99"));
        LightExperiment.ray(g,center,axis,center+direction*span*xScale,axis+model.objectHeight()*span/model.objectDistance()*yScale,Color.web("#7953a1"));
        model.imageDistance().ifPresent(distance->{
            double imageX=center+direction*distance*xScale,imageY=axis-model.imageHeight().orElseThrow()*yScale;
            if(distance<0){g.setLineDashes(5,4);g.setStroke(Color.web("#246b99"));g.strokeLine(center,objectY,imageX,imageY);
                g.setStroke(Color.web("#7953a1"));g.strokeLine(center,axis,imageX,imageY);}
            LightExperiment.ray(g,imageX,axis,imageX,imageY,Color.web("#508263"));g.setLineDashes();
        });g.restore();
        g.setFill(Color.web("#243b4b"));g.fillText(Text.get("imaging.objectLabel"),.10*w,.20*h);
        g.fillText(Text.get("imaging.imageLabel"),.72*w,.20*h);
        g.fillText(Text.get("imaging.diagram"),.12*w,.81*h);
    }
}
