package com.lab981.experiments;

import com.lab981.model.LeverBalance;
import com.lab981.ui.MotionWorkbench.Parameter;
import com.lab981.ui.StaticWorkbench;
import com.lab981.ui.StaticWorkbench.*;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import java.util.List;
import java.util.Map;

public final class LeverExperiment {
    public Node view() {
        return new StaticWorkbench("lever", "court.png", List.of(
                new Parameter("lever.leftMass", 2, 0, 20), new Parameter("lever.leftArm", 2, 0, 3),
                new Parameter("lever.rightMass", 4, 0, 20), new Parameter("lever.rightArm", 1, 0, 3)), this::result).view();
    }

    private Result result(Map<String, Double> p) {
        LeverBalance lever = new LeverBalance(p.get("lever.leftMass"), p.get("lever.leftArm"),
                p.get("lever.rightMass"), p.get("lever.rightArm"));
        double left = 0.5 - lever.leftArm() * 0.12, right = 0.5 + lever.rightArm() * 0.12;
        return new Result(List.of(new Value("lever.leftTorque", lever.leftTorque(), "N·m"),
                        new Value("lever.rightTorque", lever.rightTorque(), "N·m"),
                        new Value("lever.netTorque", lever.netTorque(), "N·m")),
                List.of(new Value("lever.support", lever.support(), "N")),
                Text.get(lever.balanced() ? "lever.balanced" : lever.netTorque() > 0 ? "lever.counterclockwise" : "lever.clockwise"),
                List.of(new Sprite("wood-block.png", left, 0.54, 0.12, 0.10),
                        new Sprite("wood-block.png", right, 0.54, 0.12, 0.10)),
                (g, w, h) -> {
                    g.setFill(Color.web("#465c68"));
                    g.fillPolygon(new double[]{w * .46, w * .54, w * .5}, new double[]{h * .75, h * .75, h * .62}, 3);
                    g.setStroke(Color.web("#a45c32")); g.setLineWidth(12);
                    g.strokeLine(w * .12, h * .60, w * .88, h * .60);
                    g.setFill(Color.WHITE); g.fillRoundRect(w * .12, h * .78, w * .76, 45, 10, 10);
                    g.setFill(Color.web("#334e60"));
                    g.fillText(Text.get("lever.axis"), w * .44, h * .83);
                    g.fillText(Text.number(lever.leftArm()) + " m", w * left, h * .83);
                    g.fillText(Text.number(lever.rightArm()) + " m", w * right, h * .83);
                    g.setStroke(Color.web("#7953a1")); g.setLineWidth(3);
                    for (double x : new double[]{left, right}) {
                        g.strokeLine(w*x, h*.42, w*x, h*.52);
                        g.strokeLine(w*x, h*.52, w*x-5, h*.50);
                        g.strokeLine(w*x, h*.52, w*x+5, h*.50);
                    }
                }, lever.netTorque(), Text.get("lever.reason", Text.number(lever.leftTorque()), Text.number(lever.rightTorque()), Text.number(lever.netTorque())));
    }
}
