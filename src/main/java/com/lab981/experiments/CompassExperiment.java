package com.lab981.experiments;

import com.lab981.model.MagneticFields;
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
import static com.lab981.experiments.BulbExperiment.*;

public final class CompassExperiment {
    public Node view(){return new StaticWorkbench("magnet","science-room.png",List.of(
            new Parameter("magnet.moment",1,-10,10),new Parameter("magnet.radius",.3,.1,1),new Parameter("magnet.angle",45,-180,180),
            new Parameter("magnet.current",5,-10,10),new Parameter("magnet.charge",2,-10,10),new Parameter("magnet.speed",100,0,1000),
            new Parameter("magnet.velocityAngle",90,-180,180)),this::result).view();}
    private Result result(Map<String,Double> p){
        var m=new MagneticFields(p.get("magnet.moment"),p.get("magnet.radius"),Math.toRadians(p.get("magnet.angle")),p.get("magnet.current"),p.get("magnet.charge")*1e-6,p.get("magnet.speed"),Math.toRadians(p.get("magnet.velocityAngle")));
        double force=m.forceZ();
        return new Result(List.of(new Value("magnet.dipoleField",m.dipoleMagnitude()*1e6,"µT"),new Value("magnet.wireField",m.wireField()*1e6,"µT"),
                        new Value("magnet.force",force*1e9,"nN")),List.of(new Value("magnet.dipoleX",m.dipoleX()*1e6,"µT"),new Value("magnet.dipoleY",m.dipoleY()*1e6,"µT")),
                Text.get(Math.abs(force)<1e-18?"magnet.zero":force>0?"magnet.out":"magnet.in"),List.of(),(g,w,h)->draw(g,w,h,m),m.wireField()*1e6,Text.get("magnet.reason",Text.number(m.wireField()*1e6)));
    }
    private static void draw(GraphicsContext g,double w,double h,MagneticFields m){
        panel(g,w,h);double scale=Math.min(.20*w,.27*h),mx=.26*w,my=.48*h,wx=.70*w,wy=.48*h;
        label(g,Text.get("magnet.bar"),.12*w,.17*h);label(g,Text.get("magnet.wire"),.58*w,.17*h);
        g.setFill(Color.web(m.moment()>=0?"#246b99":"#b65a3d"));g.fillRect(mx-28,my-12,28,24);
        g.setFill(Color.web(m.moment()>=0?"#b65a3d":"#246b99"));g.fillRect(mx,my-12,28,24);
        if(m.moment()!=0){g.setFill(Color.WHITE);g.fillText(m.moment()>0?"S":"N",mx-20,my+4);g.fillText(m.moment()>0?"N":"S",mx+9,my+4);}
        double px=mx+scale*m.radius()*Math.cos(m.angle()),py=my-scale*m.radius()*Math.sin(m.angle());
        g.setFill(Color.WHITE);g.fillOval(px-13,py-13,26,26);g.setStroke(Color.web("#607d8b"));g.strokeOval(px-13,py-13,26,26);
        ElectricChargeExperiment.arrow(g,px,py,m.dipoleX(),m.dipoleY(),Color.web("#246b99"));
        label(g,Text.get("magnet.compass"),px+16,py-12);
        g.setStroke(Color.web("#246b99"));g.setLineWidth(1.5);
        if(m.current()!=0)for(double r:new double[]{.30*scale,.60*scale,scale}){
            g.strokeOval(wx-r,wy-r,2*r,2*r);
            double sign=Math.signum(m.current());g.setFill(Color.web("#246b99"));
            g.fillPolygon(new double[]{wx+r,wx+r-4,wx+r+4},new double[]{wy-7*sign,wy+3*sign,wy+3*sign},3);
        }
        symbol(g,wx,wy,m.current());
        double probe=wx+m.radius()*scale;g.setFill(Color.web("#508263"));g.fillOval(probe-5,wy-5,10,10);
        ElectricChargeExperiment.arrow(g,probe,wy-8,0,m.wireField(),Color.web("#246b99"));
        ElectricChargeExperiment.arrow(g,probe,wy+8,m.speed()*Math.sin(m.velocityAngle()),m.speed()*Math.cos(m.velocityAngle()),Color.web("#b65a3d"));
        symbol(g,probe,wy+56,m.forceZ());label(g,"F",probe+14,wy+60);
        label(g,Text.get("magnet.legend"),.12*w,.82*h);
    }
    static void symbol(GraphicsContext g,double x,double y,double signed){
        g.setFill(Color.WHITE);g.fillOval(x-10,y-10,20,20);g.setStroke(Color.web("#455f70"));g.strokeOval(x-10,y-10,20,20);
        if(signed>0){g.setFill(Color.web("#455f70"));g.fillOval(x-3,y-3,6,6);}else if(signed<0){wire(g,x-5,y-5,x+5,y+5);wire(g,x-5,y+5,x+5,y-5);}else label(g,"0",x-4,y+4);
    }
}
