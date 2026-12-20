package com.lab981.experiments;

import com.lab981.model.CircularMotion;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionScene;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class CircularExperiment {
    public Node view() {
        return new MotionWorkbench("circular", List.of(
                new Parameter("circular.radius", 4, 0.1, 20),
                new Parameter("circular.omega", Math.PI / 2, -6, 6),
                new Parameter("motion.duration", 8, 0, 30)), this::run).withTopDownCourt().view();
    }

    private Run run(Map<String, Double> p) {
        CircularMotion model = new CircularMotion(p.get("circular.radius"), p.get("circular.omega"), p.get("motion.duration"));
        MotionScene.Body ball = new MotionScene.Body("basketball.png", Text.get("vertical.ball"),
                t -> new MotionScene.Position(model.x(t), model.y(t), model.vx(t), model.vy(t), model.ax(t), model.ay(t)), BLUE);
        double end = model.duration();
        return new Run(end, true, List.of(ball), List.of(
                new MotionGraph.Chart(Text.get("motion.positionChart"), List.of(series("plane.x", model::x, BLUE),
                        series("plane.y", model::y, ORANGE))),
                new MotionGraph.Chart(Text.get("motion.velocityChart"), List.of(series("plane.vx", model::vx, BLUE),
                        series("plane.vy", model::vy, ORANGE))),
                new MotionGraph.Chart(Text.get("motion.accelerationChart"), List.of(series("plane.ax", model::ax, BLUE),
                        series("plane.ay", model::ay, ORANGE)))),
                t -> String.join("\n", reading("plane.x", model.x(t), "m"), reading("plane.y", model.y(t), "m"),
                        reading("plane.vx", model.vx(t), "m/s"), reading("plane.vy", model.vy(t), "m/s"),
                        reading("plane.ax", model.ax(t), "m/s²"), reading("plane.ay", model.ay(t), "m/s²"),
                        reading("circular.phase", model.angle(t), "rad"), reading("circular.angularSpeed", Math.abs(model.omega()), "rad/s"),
                        model.omega() == 0 ? Text.get("circular.noPeriod") : reading("circular.period", model.period(), "s"),
                        reading("circular.frequency", model.frequency(), "Hz"), reading("circular.speed", model.speed(), "m/s"),
                        reading("circular.centripetal", model.centripetalAcceleration(), "m/s²")),
                model.speed(), Text.get("circular.reason", Text.number(model.radius()), Text.number(Math.abs(model.omega()))),
                List.of(new Milestone("vertical.initialButton", 0), new Milestone("circular.end", end)));
    }
}
