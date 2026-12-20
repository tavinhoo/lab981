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
                new Readouts(List.of(reading("circular.speed", t -> model.speed(), "m/s"),
                                reading("circular.period", t -> model.omega() == 0 ? Double.NaN : model.period(), "s")),
                        List.of(new ReadingGroup("readings.cycle", List.of(
                                        reading("circular.speed", t -> model.speed(), "m/s"),
                                        model.omega() == 0 ? note(t -> Text.get("circular.noPeriod"))
                                                : reading("circular.period", t -> model.period(), "s"),
                                        reading("circular.frequency", t -> model.frequency(), "Hz"),
                                        reading("circular.angularSpeed", t -> Math.abs(model.omega()), "rad/s"),
                                        reading("circular.centripetal", t -> model.centripetalAcceleration(), "m/s²"))),
                                new ReadingGroup("readings.instant", List.of(
                                        reading("circular.phase", model::angle, "rad"),
                                        reading("readings.x", model::x, "m"), reading("readings.y", model::y, "m"),
                                        reading("readings.vx", model::vx, "m/s"), reading("readings.vy", model::vy, "m/s"),
                                        reading("readings.ax", model::ax, "m/s²"), reading("readings.ay", model::ay, "m/s²"))))),
                model.speed(), Text.get("circular.reason", Text.number(model.radius()), Text.number(Math.abs(model.omega()))),
                List.of(new Milestone("vertical.initialButton", 0), new Milestone("circular.end", end)));
    }
}
