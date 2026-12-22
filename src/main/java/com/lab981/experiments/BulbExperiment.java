package com.lab981.experiments;

import com.lab981.model.DcCircuit;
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
import java.util.List;
import java.util.Map;

public final class BulbExperiment {
    public Node view(){
        return new StaticWorkbench("bulb","science-room.png",List.of(new Parameter("bulb.voltage",6,0,12),new Parameter("bulb.resistance",3,1,100)),
                List.of(new ChoiceParameter("bulb.switch",List.of(new Choice("bulb.closed",1),new Choice("bulb.open",0)))),this::result).view();
    }
    private Result result(Map<String,Double> p){
        var m=new DcCircuit(p.get("bulb.voltage"),p.get("bulb.resistance"),p.get("bulb.switch")==1);
        return new Result(List.of(new Value("bulb.current",m.current(),"A"),new Value("bulb.loadVoltage",m.loadVoltage(),"V"),new Value("bulb.power",m.power(),"W")),
                List.of(new Value("bulb.switchVoltage",m.switchVoltage(),"V"),new Value("bulb.sourceVoltage",m.voltage(),"V")),Text.get(m.closed()?"bulb.closedStatus":"bulb.openStatus"),
                List.of(),(g,w,h)->draw(g,w,h,m),m.current(),Text.get("bulb.reason",Text.number(m.current())));
    }
    private static void draw(GraphicsContext g,double w,double h,DcCircuit m){
        panel(g,w,h);double left=.22*w,right=.70*w,top=.30*h,bottom=.69*h,mid=(top+bottom)/2;
        wire(g,left,top,left,mid-18);wire(g,left,mid+18,left,bottom);wire(g,left,bottom,right,bottom);
        battery(g,left,mid);wire(g,left,top,.38*w,top);switchSymbol(g,.38*w,top,.49*w,top,m.closed());wire(g,.49*w,top,right,top);
        wire(g,right,top,right,mid-23);wire(g,right,mid+23,right,bottom);meter(g,right,bottom-20,"A");
        bulb(g,right,mid,m.power());
        wire(g,right,mid-35,.85*w,mid-35);wire(g,.85*w,mid-35,.85*w,mid-19);wire(g,.85*w,mid+19,.85*w,mid+35);wire(g,.85*w,mid+35,right,mid+35);meter(g,.85*w,mid,"V");
        label(g,Text.number(m.voltage())+" V",left-60,mid+6);label(g,Text.number(m.resistance())+" Ω",right-76,mid+6);
        label(g,Text.get(m.closed()?"bulb.closed":"bulb.open"),.39*w,top-25);label(g,Text.summaryNumber(m.current())+" A",right-65,bottom-18);
        label(g,Text.summaryNumber(m.loadVoltage())+" V",.80*w,mid+60);
        if(m.current()>0){ElectricChargeExperiment.arrow(g,.28*w,top,1,0,Color.web("#246b99"));ElectricChargeExperiment.arrow(g,.55*w,bottom,-1,0,Color.web("#246b99"));}
        label(g,Text.get("bulb.currentLegend"),.16*w,.18*h);label(g,Text.get("bulb.meterLegend"),.16*w,.83*h);
    }
    static void panel(GraphicsContext g,double w,double h){g.setFill(Color.rgb(255,255,255,.95));g.fillRoundRect(.06*w,.09*h,.88*w,.82*h,12,12);}
    static void wire(GraphicsContext g,double x1,double y1,double x2,double y2){g.setStroke(Color.web("#455f70"));g.setLineWidth(2.5);g.strokeLine(x1,y1,x2,y2);}
    static void label(GraphicsContext g,String text,double x,double y){g.setFill(Color.web("#243b4b"));g.fillText(text,x,y);}
    static void battery(GraphicsContext g,double x,double y){
        wire(g,x,y-18,x,y-8);wire(g,x,y+8,x,y+18);wire(g,x-16,y-8,x+16,y-8);wire(g,x-10,y+8,x+10,y+8);
        label(g,"+",x+20,y-5);label(g,"−",x+17,y+13);
    }
    static void switchSymbol(GraphicsContext g,double x1,double y1,double x2,double y2,boolean closed){
        wire(g,x1,y1,x2,closed?y2:y2-20);g.setFill(Color.web("#455f70"));g.fillOval(x1-4,y1-4,8,8);g.fillOval(x2-4,y2-4,8,8);
    }
    static void meter(GraphicsContext g,double x,double y,String symbol){
        g.setFill(Color.WHITE);g.fillOval(x-17,y-17,34,34);g.setStroke(Color.web("#455f70"));g.strokeOval(x-17,y-17,34,34);label(g,symbol,x-4,y+4);
    }
    static void bulb(GraphicsContext g,double x,double y,double power){
        double alpha=Math.min(1,power/12);g.setFill(Color.rgb(255,229,116,alpha));g.fillOval(x-31,y-31,62,62);
        g.setFill(Color.rgb(255,255,255,.65));g.fillOval(x-22,y-22,44,44);g.setStroke(Color.web("#455f70"));g.strokeOval(x-22,y-22,44,44);
        wire(g,x-15,y-15,x+15,y+15);wire(g,x-15,y+15,x+15,y-15);
    }
}
