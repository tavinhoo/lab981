package com.lab981.experiments;

import com.lab981.model.Hydrostatics;
import com.lab981.ui.MotionWorkbench.Parameter;
import com.lab981.ui.StaticWorkbench;
import com.lab981.ui.StaticWorkbench.*;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.List;
import java.util.Map;

public final class FloatExperiment {
    public Node view() {
        return new StaticWorkbench("fluid", "science-room.png", List.of(
                new Parameter("fluid.objectDensity", 500, 100, 2000),
                new Parameter("fluid.liquidDensity", 1000, 500, 1500),
                new Parameter("fluid.volume", .02, .001, .05),
                new Parameter("fluid.depth", 1, 0, 2)), this::result).view();
    }

    private Result result(Map<String, Double> p) {
        Hydrostatics model = new Hydrostatics(p.get("fluid.objectDensity"), p.get("fluid.liquidDensity"),
                p.get("fluid.volume"), p.get("fluid.depth"));
        double centerY = switch (model.state()) {
            case FLOATS -> .44 + (model.submergedFraction() - .5) * .14;
            case NEUTRAL -> .58;
            case SINKS -> .67;
        };
        return new Result(List.of(new Value("fluid.submerged", model.submergedFraction() * 100, "%"),
                        new Value("fluid.buoyancy", model.buoyancy(), "N"),
                        new Value("fluid.pressure", model.gaugePressure(), "Pa")),
                List.of(new Value("fluid.displaced", model.displacedVolume(), "m³"),
                        new Value("force.weight", model.weight(), "N"), new Value("fluid.downward", model.downwardResultant(), "N"),
                        new Value("fluid.objectMass", model.objectMass(), "kg"),
                        new Value("fluid.pressureA", model.gaugePressure(), "Pa"),
                        new Value("fluid.pressureB", model.gaugePressure(), "Pa"),
                        new Value("fluid.absolute", model.absolutePressure(), "Pa")),
                Text.get(switch (model.state()) {
                    case FLOATS -> "fluid.floats";
                    case NEUTRAL -> "fluid.neutral";
                    case SINKS -> "fluid.sinks";
                }),
                List.of(new Sprite("wood-block.png", .38, centerY, .24, .14)),
                (g, w, h) -> draw(g, w, h, model, centerY),
                model.submergedFraction() * 100,
                Text.get("fluid.reason", Text.number(model.submergedFraction() * 100),
                        Text.number(model.buoyancy()), Text.number(model.weight())));
    }

    private static void draw(GraphicsContext g, double w, double h, Hydrostatics model, double bodyY) {
        double left = .16*w, right = .60*w, surface = .44*h, bottom = .79*h;
        double columnL = .72*w, columnR = .84*w;
        g.setFill(Color.rgb(75, 168, 221, .30));
        g.fillRect(left, surface, right-left, bottom-surface);
        g.fillRect(columnL, surface, columnR-columnL, bottom-surface);
        g.fillRect(right, bottom-.055*h, columnL-right, .055*h);
        g.setStroke(Color.web("#4e879e")); g.setLineWidth(3);
        g.strokeLine(left, .27*h, left, bottom); g.strokeLine(left, bottom, columnR, bottom);
        g.strokeLine(right, .27*h, right, bottom-.055*h);
        g.strokeLine(right, bottom-.055*h, columnL, bottom-.055*h);
        g.strokeLine(columnL, .27*h, columnL, bottom-.055*h);
        g.strokeLine(columnR, .27*h, columnR, bottom);
        g.setStroke(Color.web("#246b99")); g.setLineDashes(6, 5);
        g.strokeLine(left, surface, columnR, surface);
        double pointY = surface + (bottom-.055*h-surface) * model.depth()/2;
        g.strokeLine(.52*w, pointY, .78*w, pointY);
        g.setLineDashes();
        g.setFill(Color.web("#246b99"));
        for (double x : new double[]{.52*w, .78*w}) g.fillOval(x-4, pointY-4, 8, 8);
        g.fillText("A", .52*w+8, pointY-5); g.fillText("B", .78*w+8, pointY-5);
        g.setFill(Color.rgb(255,255,255,.92)); g.fillRoundRect(.18*w, .83*h, .66*w, 40, 8, 8);
        g.setFill(Color.web("#334e60"));
        g.fillText(Text.get("fluid.equalDepth", Text.number(model.depth()), Text.number(model.gaugePressure())), .20*w, .87*h);
        double max = Math.max(model.buoyancy(), model.weight());
        arrow(g, .38*w, bodyY*h, -42*model.buoyancy()/max, Text.get("fluid.buoyancySymbol"));
        arrow(g, .38*w, bodyY*h, 42*model.weight()/max, Text.get("force.weightSymbol"));
    }

    private static void arrow(GraphicsContext g, double x, double y, double dy, String label) {
        g.setStroke(Color.web("#7953a1")); g.setFill(Color.web("#7953a1")); g.setLineWidth(3);
        double tip = y + dy;
        g.strokeLine(x, y, x, tip);
        g.fillPolygon(new double[]{x, x-5, x+5}, new double[]{tip, tip-Math.signum(dy)*8, tip-Math.signum(dy)*8}, 3);
        g.fillText(label, x+8, tip);
    }
}
