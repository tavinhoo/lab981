package com.lab981.experiments;

import com.lab981.model.ElectricCharges;
import com.lab981.ui.MotionWorkbench.Parameter;
import com.lab981.ui.StaticWorkbench;
import com.lab981.ui.StaticWorkbench.Result;
import com.lab981.ui.StaticWorkbench.Value;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.List;
import java.util.Map;

public final class ElectricChargeExperiment {
    public Node view() {
        return new StaticWorkbench("charges","science-room.png",List.of(
                new Parameter("charges.a",2,-10,10),new Parameter("charges.b",-2,-10,10),
                new Parameter("charges.separation",.4,.1,1),new Parameter("charges.probe",.35,0,1),
                new Parameter("charges.test",1,-10,10)),this::result).view();
    }
    private Result result(Map<String,Double> p) {
        var model=new ElectricCharges(p.get("charges.a")*1e-6,p.get("charges.b")*1e-6,p.get("charges.separation"),p.get("charges.probe"),p.get("charges.test")*1e-6);
        double force=model.forceOnB();
        return new Result(List.of(new Value("charges.force",Math.abs(force),"N"),new Value("charges.field",Math.round(model.fieldMagnitude()),"N/C"),
                        new Value("charges.testForce",Math.hypot(model.testForceX(),model.testForceY()),"N")),
                List.of(new Value("charges.forceSigned",force,"N"),new Value("charges.fieldX",model.fieldX(),"N/C"),new Value("charges.fieldY",model.fieldY(),"N/C"),
                        new Value("charges.potential",model.potential(model.probeY()),"V"),new Value("charges.difference",model.potentialDifference(),"V")),
                Text.get(force>0?"charges.repulsion":force<0?"charges.attraction":"charges.neutral"),List.of(),(g,w,h)->draw(g,w,h,model),Math.abs(force),
                Text.get("charges.reason",Text.number(Math.abs(force))));
    }
    private static void draw(GraphicsContext g,double w,double h,ElectricCharges m) {
        g.setFill(Color.rgb(255,255,255,.94));g.fillRoundRect(.06*w,.08*h,.88*w,.83*h,14,14);
        double center=.5*w,axis=.70*h,scale=Math.min(.62*w,.49*h),a=center-m.separation()*scale/2,b=center+m.separation()*scale/2,py=axis-m.probeY()*scale;
        g.setStroke(Color.web("#8299a5"));g.setLineDashes(5,4);g.strokeLine(.12*w,axis,.88*w,axis);g.strokeLine(center,axis,center,axis-scale);g.setLineDashes();
        particle(g,a,axis,m.chargeA(),"A");particle(g,b,axis,m.chargeB(),"B");
        arrow(g,a,axis,-m.forceOnB(),0,Color.web("#7953a1"));arrow(g,b,axis,m.forceOnB(),0,Color.web("#7953a1"));
        g.setFill(Color.web("#243b4b"));g.fillText(Text.get("charges.separationLabel",Text.number(m.separation())),center-55,axis+43);
        g.setStroke(Color.web("#8299a5"));g.strokeOval(center-6,axis-scale-6,12,12);g.fillText(Text.get("charges.reference"),center+10,axis-scale-4);
        g.setFill(Color.web("#508263"));g.fillOval(center-5,py-5,10,10);g.fillText(Text.get("charges.probeLabel"),center+10,py-10);
        arrow(g,center,py-6,m.fieldX(),m.fieldY(),Color.web("#246b99"));arrow(g,center,py+6,m.testForceX(),m.testForceY(),Color.web("#b65a3d"));
        g.setFill(Color.web("#246b99"));g.fillText(Text.get("charges.fieldLegend"),.12*w,.13*h);
        g.setFill(Color.web("#b65a3d"));g.fillText(Text.get("charges.testLegend"),.12*w,.18*h);
        g.setFill(Color.web("#7953a1"));g.fillText(Text.get("charges.sourceLegend"),.12*w,.23*h);
    }
    private static void particle(GraphicsContext g,double x,double y,double q,String label) {
        g.setFill(Color.web(q>0?"#b65a3d":q<0?"#246b99":"#8299a5"));g.fillOval(x-13,y-13,26,26);
        g.setFill(Color.WHITE);g.fillText(q>0?"+":q<0?"−":"0",x-4,y+4);g.setFill(Color.web("#243b4b"));g.fillText(label,x-4,y+29);
    }
    static void arrow(GraphicsContext g,double x,double y,double dx,double dy,Color color) {
        double m=Math.hypot(dx,dy);if(m==0)return;
        double ux=dx/m,uy=-dy/m,length=38,tx=x+ux*length,ty=y+uy*length;
        g.setStroke(color);g.setFill(color);g.setLineWidth(2.5);g.strokeLine(x,y,tx,ty);
        g.fillPolygon(new double[]{tx,tx-8*ux+4*uy,tx-8*ux-4*uy},new double[]{ty,ty-8*uy-4*ux,ty-8*uy+4*ux},3);
    }
}
