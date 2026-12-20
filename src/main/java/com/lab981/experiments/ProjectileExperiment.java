package com.lab981.experiments;

import com.lab981.model.ProjectileMotion;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionScene;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class ProjectileExperiment {
    public Node view() {
        return new MotionWorkbench("projectile", List.of(
                new Parameter("vertical.height", 2, 0, 100),
                new Parameter("projectile.speed", 10, 0, 30),
                new Parameter("projectile.angle", 30, -90, 90)), this::run).view();
    }

    private Run run(Map<String, Double> p) {
        ProjectileMotion model = new ProjectileMotion(p.get("vertical.height"), p.get("projectile.speed"),
                p.get("projectile.angle"), 9.81);
        double end = model.duration();
        MotionScene.Body ball = new MotionScene.Body("soccer-ball.png", Text.get("vertical.ball"),
                t -> new MotionScene.Position(model.x(t), model.y(t), model.vx(t), model.vy(t), model.ax(), model.ay()), BLUE);
        return new Run(end, true, List.of(ball), List.of(
                new MotionGraph.Chart(Text.get("motion.positionChart"), List.of(series("plane.x", model::x, BLUE),
                        series("plane.y", model::y, ORANGE))),
                new MotionGraph.Chart(Text.get("motion.velocityChart"), List.of(series("plane.vx", model::vx, BLUE),
                        series("plane.vy", model::vy, ORANGE)), true),
                new MotionGraph.Chart(Text.get("motion.accelerationChart"), List.of(series("plane.ax", t -> model.ax(), BLUE),
                        series("plane.ay", t -> model.ay(), ORANGE)), true)),
                t -> String.join("\n", reading("plane.x", model.x(t), "m"), reading("plane.y", model.y(t), "m"),
                        reading("plane.vx", model.vx(t), "m/s"), reading("plane.vy", model.vy(t), "m/s"),
                        reading("plane.ax", model.ax(), "m/s²"), reading("plane.ay", model.ay(), "m/s²"),
                        reading("projectile.range", model.range(), "m"), reading("vertical.flight", end, "s"),
                        reading("vertical.maximum", model.vertical().maxHeight(), "m"),
                        Text.get(t == end ? "vertical.impact" : "vertical.inFlight")),
                model.range(), Text.get("projectile.reason", Text.number(model.horizontalVelocity()), Text.number(end)),
                List.of(new Milestone("vertical.initialButton", 0),
                        new Milestone("vertical.apexButton", model.vertical().apexTime()), new Milestone("vertical.impactButton", end)));
    }
}
