package com.lab981.experiments;

import com.lab981.model.Calorimetry;
import com.lab981.model.HeatingSample;
import com.lab981.model.ThermalTransfer;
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

public final class HeatingExperiment {
    public Node view() {
        return new StaticWorkbench("heating", "science-room.png", List.of(
                new Parameter("heating.mass", .5, .1, 1),
                new Parameter("heating.energy", 209, 0, HeatingSample.BOIL_END/1000),
                new Parameter("heating.hot", 60, 0, 100),
                new Parameter("heating.cold", 20, 0, 100),
                new Parameter("heating.conductivity", .2, .04, 400),
                new Parameter("heating.barLength", 1, .1, 3),
                new Parameter("heating.coefficient", 23, 1, 30)), this::result).view();
    }

    private Result result(Map<String, Double> p) {
        var sample = new HeatingSample(p.get("heating.mass"), p.get("heating.energy")*1000*p.get("heating.mass"));
        var transfer = new ThermalTransfer(Calorimetry.kelvin(p.get("heating.hot")), Calorimetry.kelvin(p.get("heating.cold")), .05, p.get("heating.conductivity"));
        double extension = ThermalTransfer.expansion(p.get("heating.barLength"), p.get("heating.coefficient")*1e-6,
                transfer.hotKelvin()-transfer.coldKelvin());
        double temperature = Calorimetry.celsius(sample.temperature());
        return new Result(List.of(new Value("heating.temperature", temperature, "°C"),
                        new Value("heating.liquid", sample.liquidFraction()*100, "%"),
                        new Value("heating.vapor", sample.vaporFraction()*100, "%")),
                List.of(new Value("heating.solid", sample.solidFraction()*100, "%"),
                        new Value("heating.sensible", sample.sensibleEnergy()/1000, "kJ"),
                        new Value("heating.latent", sample.latentEnergy()/1000, "kJ"),
                        new Value("heating.conduction", transfer.conduction(), "W"),
                        new Value("heating.convection", transfer.convection(), "W"),
                        new Value("heating.radiation", transfer.radiation(), "W"),
                        new Value("heating.expansion", extension*1000, "mm")),
                Text.get("heating.status"), List.of(), (g,w,h) -> draw(g,w,h,sample,transfer,extension), temperature,
                Text.get("heating.reason", Text.number(temperature)));
    }

    private static void draw(GraphicsContext g, double w, double h, HeatingSample sample, ThermalTransfer transfer, double extension) {
        g.setFill(Color.rgb(255,255,255,.95));
        g.fillRoundRect(.06*w,.13*h,.88*w,.76*h,14,14);
        double x=.16*w, y=.22*h, width=.69*w, height=.34*h;
        g.setStroke(Color.web("#536775"));
        g.strokeLine(x,y,x,y+height); g.strokeLine(x,y+height,x+width,y+height);
        g.setFill(Color.web("#243b4b"));
        g.fillText("T (°C)",x,y-8); g.fillText("Q (kJ)",x+width/2-20,y+height+20);
        double[] q={0,HeatingSample.MELT_START,HeatingSample.MELT_END,HeatingSample.BOIL_START,HeatingSample.BOIL_END};
        double[] t={-20,0,0,100,100};
        g.setStroke(Color.web("#23779a")); g.setLineWidth(3);
        for(int i=1;i<q.length;i++) g.strokeLine(x+width*q[i-1]/HeatingSample.BOIL_END,y+height*(100-t[i-1])/120,
                x+width*q[i]/HeatingSample.BOIL_END,y+height*(100-t[i])/120);
        g.setFill(Color.web("#c34e38"));
        g.fillOval(x+width*sample.specificEnergy()/HeatingSample.BOIL_END-5,y+height*(100-Calorimetry.celsius(sample.temperature()))/120-5,10,10);
        g.setFill(Color.web("#243b4b"));
        g.fillText("0",x,y+height+20); g.fillText(Text.summaryNumber(HeatingSample.BOIL_END*sample.mass()/1000),x+width-55,y+height+20);
        g.fillText("100",x-32,y+4); g.fillText("0",x-20,y+height*100/120); g.fillText("−20",x-32,y+height);
        g.fillText(Text.get("heating.conduction")+": "+Text.summaryNumber(transfer.conduction())+" W",x,.67*h);
        g.fillText(Text.get("heating.convection")+": "+Text.summaryNumber(transfer.convection())+" W",x,.72*h);
        g.fillText(Text.get("heating.radiation")+": "+Text.summaryNumber(transfer.radiation())+" W",x,.77*h);
        g.fillText(Text.get("heating.expansion")+": "+Text.summaryNumber(extension*1000)+" mm",x,.82*h);
        g.setFill(Color.web("#9eacb5")); g.fillRect(.62*w,.68*h,.16*w,12);
        g.setFill(Color.web("#ce6748")); g.fillRect(.62*w,.73*h,.16*w+extension*1000*.01*w,12);
    }
}
