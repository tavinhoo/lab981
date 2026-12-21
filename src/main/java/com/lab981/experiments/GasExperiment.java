package com.lab981.experiments;

import com.lab981.model.IdealGas;
import com.lab981.model.IdealGas.Process;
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

public final class GasExperiment {
    public Node view() {
        return new StaticWorkbench("gas", "science-room.png", List.of(
                new Parameter("gas.volume", .025, .005, .1),
                new Parameter("gas.temperature", 300, 100, 600),
                new Parameter("gas.ratio", .5, .5, 2),
                new Parameter("gas.hot", 600, 300, 900),
                new Parameter("gas.cold", 300, 100, 300),
                new Parameter("gas.input", 1000, 0, 5000)), this::result).view();
    }

    private Result result(Map<String, Double> p) {
        var gas = new IdealGas(p.get("gas.volume"), p.get("gas.temperature"), p.get("gas.ratio"));
        var engine = new IdealGas.Engine(p.get("gas.hot"),p.get("gas.cold"),p.get("gas.input"));
        List<Value> details = new ArrayList<>();
        for (Process process : Process.values()) {
            var state = gas.state(process,1);
            String key = "gas."+process.name().toLowerCase(java.util.Locale.ROOT);
            details.add(new Value(key+".volume",state.volume(),"m³"));
            details.add(new Value(key+".temperature",state.temperature(),"K"));
            details.add(new Value(key+".pressure",state.pressure()/1000,"kPa"));
            details.add(new Value(key+".heat",state.heat(),"J"));
            details.add(new Value(key+".work",state.work(),"J"));
            details.add(new Value(key+".internal",state.internalEnergy(),"J"));
        }
        details.add(new Value("gas.engineWork",engine.work(),"J"));
        details.add(new Value("gas.rejected",engine.rejected(),"J"));
        var isothermal = gas.state(Process.ISOTHERMAL,1);
        return new Result(List.of(new Value("gas.initialPressure",Math.round(gas.pressure()/10)/100.0,"kPa"),
                        new Value("gas.isothermal.pressure",Math.round(isothermal.pressure()/10)/100.0,"kPa"),
                        new Value("gas.efficiency",engine.efficiency()*100,"%")), details,
                Text.get("gas.status"), List.of(), (g,w,h) -> draw(g,w,h,gas,engine),
                isothermal.pressure()/1000,Text.get("gas.reason",Text.number(isothermal.pressure()/1000)));
    }

    private static void draw(GraphicsContext g,double w,double h,IdealGas gas,IdealGas.Engine engine) {
        g.setFill(Color.rgb(255,255,255,.95)); g.fillRoundRect(.06*w,.1*h,.88*w,.79*h,14,14);
        double x=.15*w,y=.20*h, width=.50*w,height=.46*h;
        double maxV=gas.volume()*2.2,maxP=gas.pressure()*2.2;
        g.setStroke(Color.web("#536775")); g.strokeLine(x,y,x,y+height); g.strokeLine(x,y+height,x+width,y+height);
        g.setFill(Color.web("#243b4b")); g.fillText("P (kPa)",x,y-8); g.fillText("V (m³)",x+width/2,y+height+22);
        g.fillText(Text.axis(maxP/1000),x-47,y+4); g.fillText(Text.axis(maxV),x+width-20,y+height+16);
        Color[] colors={Color.web("#23779a"),Color.web("#c34e38"),Color.web("#7b529e")};
        int index=0;
        for (Process process : Process.values()) {
            Color color=colors[index]; g.setStroke(color); g.setFill(color); g.setLineWidth(3);
            var previous=gas.state(process,0);
            for (int i=1;i<=60;i++) {
                var next=gas.state(process,i/60.0);
                g.strokeLine(x+width*previous.volume()/maxV,y+height*(1-previous.pressure()/maxP),
                        x+width*next.volume()/maxV,y+height*(1-next.pressure()/maxP)); previous=next;
            }
            g.fillOval(x+width*previous.volume()/maxV-4,y+height*(1-previous.pressure()/maxP)-4,8,8);
            g.fillText(Text.get("gas."+process.name().toLowerCase(java.util.Locale.ROOT)),.70*w,(.22+.05*index)*h);
            index++;
        }
        var end=gas.state(Process.ISOTHERMAL,1);
        double pistonX=.73*w,pistonY=.42*h,pistonW=.12*w,pistonH=.20*h;
        g.setStroke(Color.web("#536775")); g.setLineWidth(2); g.strokeRect(pistonX,pistonY,pistonW,pistonH);
        double fill=pistonH*end.volume()/maxV;
        g.setFill(Color.rgb(67,160,210,.45)); g.fillRect(pistonX,pistonY+pistonH-fill,pistonW,fill);
        g.setFill(Color.web("#536775"));g.fillRect(pistonX,pistonY+pistonH-fill-5,pistonW,7);
        g.fillText(Text.get("gas.engine")+": Qₕ = "+Text.summaryNumber(engine.heatInput())+" J",x,.76*h);
        g.fillText("W = "+Text.summaryNumber(engine.work())+" J     Qc = "+Text.summaryNumber(engine.rejected())+" J",x,.81*h);
    }
}
