package com.lab981.experiments;

import com.lab981.model.Calorimetry;
import com.lab981.ui.MotionWorkbench.Parameter;
import com.lab981.ui.StaticWorkbench;
import com.lab981.ui.StaticWorkbench.Result;
import com.lab981.ui.StaticWorkbench.Value;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import java.util.List;
import java.util.Map;

public final class CalorimetryExperiment {
    public Node view() {
        return new StaticWorkbench("calorimetry", "science-room.png", List.of(
                new Parameter("calorimetry.massA", .5, .05, 2),
                new Parameter("calorimetry.tempA", 20, 0, 100),
                new Parameter("calorimetry.massB", .5, .05, 2),
                new Parameter("calorimetry.tempB", 60, 0, 100)), this::result).view();
    }

    private Result result(Map<String, Double> p) {
        var model = new Calorimetry(p.get("calorimetry.massA"), Calorimetry.kelvin(p.get("calorimetry.tempA")),
                p.get("calorimetry.massB"), Calorimetry.kelvin(p.get("calorimetry.tempB")));
        double equilibrium = Calorimetry.celsius(model.equilibrium());
        return new Result(List.of(new Value("calorimetry.equilibrium", equilibrium, "°C"),
                        new Value("calorimetry.heatA", model.heatA(), "J"),
                        new Value("calorimetry.heatB", model.heatB(), "J")),
                List.of(new Value("calorimetry.fahrenheit", Calorimetry.fahrenheit(model.equilibrium()), "°F"),
                        new Value("calorimetry.kelvin", model.equilibrium(), "K"),
                        new Value("calorimetry.capacityA", model.capacityA(), "J/K"),
                        new Value("calorimetry.capacityB", model.capacityB(), "J/K"),
                        new Value("calorimetry.specificHeat", Calorimetry.SPECIFIC_HEAT, "J/(kg·K)")),
                Text.get("calorimetry.balance"), List.of(),
                (g, w, h) -> draw(g, w, h, model), equilibrium,
                Text.get("calorimetry.reason", Text.number(equilibrium)));
    }

    private static void draw(GraphicsContext g, double w, double h, Calorimetry model) {
        g.setFill(Color.rgb(250, 252, 253, .95));
        g.fillRoundRect(.08*w, .32*h, .84*w, .57*h, 16, 16);
        g.setFont(Font.font(14));
        sample(g, .22*w, .40*h, .22*h, model.kelvinA(), model.massA(), Text.get("calorimetry.sampleA"));
        sample(g, .50*w, .40*h, .22*h, model.kelvinB(), model.massB(), Text.get("calorimetry.sampleB"));
        sample(g, .78*w, .40*h, .22*h, model.equilibrium(), model.massA()+model.massB(), Text.get("calorimetry.mixed"));
    }

    private static void sample(GraphicsContext g, double x, double y, double height, double kelvin, double mass, String label) {
        double c = Calorimetry.celsius(kelvin);
        g.setFill(Color.web("#243b4b"));
        g.fillText(label, x-38, y-12);
        g.setFill(Color.web("#e1e9ed"));
        g.fillRoundRect(x-10, y, 20, height, 12, 12);
        g.setFill(Color.web("#c34e38"));
        g.fillRect(x-4, y+height*(1-c/100), 8, height*c/100);
        g.fillOval(x-9, y+height-8, 18, 18);
        g.setStroke(Color.web("#536775"));
        for (int i=0; i<=4; i++) {
            double tick = y+height*i/4;
            g.strokeLine(x+13, tick, x+20, tick);
            g.setFill(Color.web("#243b4b"));
            g.fillText(Integer.toString(100-i*25), x+24, tick+4);
        }
        g.fillText(Text.summaryNumber(c)+" °C", x-38, y+height+30);
        g.fillText(Text.summaryNumber(Calorimetry.fahrenheit(kelvin))+" °F", x-38, y+height+50);
        g.fillText(Text.summaryNumber(kelvin)+" K", x-38, y+height+70);
        g.fillText(Text.summaryNumber(mass)+" kg", x-38, y+height+90);
    }
}
