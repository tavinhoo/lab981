package com.lab981.experiments;

import com.lab981.model.ResistorNetwork;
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
import static com.lab981.experiments.BulbExperiment.*;

public final class CircuitExperiment {
    public Node view(){
        return new StaticWorkbench("network","science-room.png",List.of(new Parameter("bulb.voltage",6,0,12),new Parameter("network.resistanceA",3,1,100),
                new Parameter("network.resistanceB",3,1,100),new Parameter("motion.duration",10,0,120)),List.of(
                new ChoiceParameter("network.layout",List.of(new Choice("network.series",0),new Choice("network.parallel",1))),
                new ChoiceParameter("network.switchB",List.of(new Choice("bulb.closed",1),new Choice("bulb.open",0)))),this::result).view();
    }
    private Result result(Map<String,Double> p){
        var m=new ResistorNetwork(p.get("bulb.voltage"),p.get("network.resistanceA"),p.get("network.resistanceB"),p.get("network.layout")==1,p.get("network.switchB")==1,p.get("motion.duration"));
        List<Value> focus=new ArrayList<>();m.equivalentResistance().ifPresent(r->focus.add(new Value("network.equivalent",r,"Ω")));
        focus.add(new Value("network.totalCurrent",m.totalCurrent(),"A"));focus.add(new Value("network.totalPower",m.power(),"W"));
        return new Result(focus,List.of(new Value("network.currentA",m.currentA(),"A"),new Value("network.currentB",m.currentB(),"A"),
                new Value("network.voltageA",m.voltageA(),"V"),new Value("network.voltageB",m.voltageB(),"V"),new Value("bulb.switchVoltage",m.switchVoltage(),"V"),
                new Value("network.powerA",m.powerA(),"W"),new Value("network.powerB",m.powerB(),"W"),new Value("network.energy",m.energy(),"J")),
                Text.get(m.parallel()?m.closedB()?"network.parallelStatus":"network.branchOpen":m.closedB()?"network.seriesStatus":"network.loopOpen"),List.of(),
                (g,w,h)->draw(g,w,h,m),m.totalCurrent(),Text.get("network.reason",Text.number(m.totalCurrent())));
    }
    private static void draw(GraphicsContext g,double w,double h,ResistorNetwork m){
        panel(g,w,h);double left=.20*w,right=.82*w,top=.27*h,bottom=.73*h,mid=(top+bottom)/2;
        wire(g,left,top,left,mid-18);wire(g,left,mid+18,left,bottom);battery(g,left,mid);label(g,Text.number(m.voltage())+" V",left-55,mid+4);
        if(m.parallel()){
            double branchLeft=.37*w,branchRight=.75*w,upper=.36*h,lower=.62*h;
            wire(g,left,top,branchLeft,top);wire(g,branchLeft,top,branchLeft,lower);wire(g,branchRight,upper,branchRight,bottom);wire(g,branchRight,bottom,left,bottom);
            branch(g,branchLeft,branchRight,upper,m.resistanceA(),m.currentA(),m.voltageA(),m.powerA(),"A",true,false);
            branch(g,branchLeft,branchRight,lower,m.resistanceB(),m.currentB(),m.voltageB(),m.powerB(),"B",m.closedB(),true);
            g.setFill(Color.web("#455f70"));g.fillOval(branchLeft-4,upper-4,8,8);g.fillOval(branchRight-4,upper-4,8,8);
        }else{
            double a=.39*w,b=.67*w;
            wire(g,left,top,a-22,top);bulb(g,a,top,m.powerA());wire(g,a+22,top,.48*w,top);switchSymbol(g,.48*w,top,.56*w,top,m.closedB());
            wire(g,.56*w,top,b-22,top);bulb(g,b,top,m.powerB());wire(g,b+22,top,right,top);wire(g,right,top,right,bottom);wire(g,right,bottom,left,bottom);
            label(g,"A · "+Text.number(m.resistanceA())+" Ω",a-30,top+49);label(g,"B · "+Text.number(m.resistanceB())+" Ω",b-30,top+49);
            label(g,Text.summaryNumber(m.voltageA())+" V",a-25,top+68);label(g,Text.summaryNumber(m.voltageB())+" V",b-25,top+68);
            if(m.totalCurrent()>0)ElectricChargeExperiment.arrow(g,.55*w,bottom,-1,0,Color.web("#246b99"));
        }
        label(g,Text.get("network.totalLabel",Text.summaryNumber(m.totalCurrent()),Text.summaryNumber(m.power())),.15*w,.16*h);
        label(g,Text.get("network.energyLabel",Text.summaryNumber(m.energy())),.15*w,.84*h);
    }
    private static void branch(GraphicsContext g,double left,double right,double y,double r,double current,double voltage,double power,String name,boolean closed,boolean hasSwitch){
        double lamp=left+(right-left)*.66;
        if(hasSwitch){double a=left+15,b=left+(right-left)*.30;wire(g,left,y,a,y);switchSymbol(g,a,y,b,y,closed);wire(g,b,y,lamp-22,y);}
        else wire(g,left,y,lamp-22,y);
        bulb(g,lamp,y,power);wire(g,lamp+22,y,right,y);
        label(g,name+" · "+Text.summaryNumber(r)+" Ω",lamp-34,y-34);
        label(g,Text.summaryNumber(current)+" A · "+Text.summaryNumber(voltage)+" V",left+8,y+40);
        if(current>0)ElectricChargeExperiment.arrow(g,left+4,y,1,0,Color.web("#246b99"));
    }
}
