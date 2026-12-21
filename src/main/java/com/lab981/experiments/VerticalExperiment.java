package com.lab981.experiments;

import com.lab981.model.VerticalMotion;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionScene;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class VerticalExperiment {
    public Node view() {
        return new MotionWorkbench("vertical", List.of(
                new Parameter("vertical.height", 2, 0, 100),
                new Parameter("motion.v0", 8, -30, 30)),
                List.of(new ChoiceParameter("vertical.planet", List.of(
                        new Choice("vertical.earth", 9.81), new Choice("vertical.moon", 1.62),
                        new Choice("vertical.mars", 3.71)))), this::run).view();
    }

    private Run run(Map<String, Double> p) {
        VerticalMotion model = new VerticalMotion(p.get("vertical.height"), p.get("motion.v0"), p.get("vertical.planet"));
        double end = model.duration();
        MotionScene.Body ball = new MotionScene.Body("basketball.png", Text.get("vertical.ball"),
                t -> new MotionScene.Position(0, model.height(t), 0, model.velocity(t), 0, model.acceleration()), BLUE);
        return new Run(end, true, List.of(ball), List.of(
                new MotionGraph.Chart(Text.get("vertical.heightChart"), List.of(series("vertical.heightNow", model::height, BLUE))),
                new MotionGraph.Chart(Text.get("motion.velocityChart"), List.of(series("vertical.velocity", model::velocity, BLUE)), true),
                new MotionGraph.Chart(Text.get("motion.accelerationChart"), List.of(series("accelerated.acceleration", t -> model.acceleration(), ORANGE)), true)),
                new Readouts(List.of(reading("vertical.heightNow", model::height, "m"),
                                reading("vertical.velocity", model::velocity, "m/s"),
                                forecast(reading("vertical.flight", t -> end, "s"),
                                        reading("readings.elapsed", t -> t, "s"))),
                        List.of(new ReadingGroup("readings.instant", List.of(
                                        reading("vertical.heightNow", model::height, "m"),
                                        reading("vertical.velocity", model::velocity, "m/s"),
                                        reading("accelerated.acceleration", t -> model.acceleration(), "m/s²"))),
                                new ReadingGroup("readings.forecast", List.of(
                                        reading("vertical.flight", t -> end, "s"),
                                        reading("vertical.maximum", t -> model.maxHeight(), "m"),
                                        reading("vertical.apexTime", t -> model.apexTime(), "s"),
                                        reading("vertical.apexVelocity", t -> model.velocity(model.apexTime()), "m/s"),
                                        reading("vertical.apexAcceleration", t -> model.acceleration(), "m/s²"))),
                                new ReadingGroup("readings.initial", List.of(
                                        reading("vertical.initialHeight", t -> model.initialHeight(), "m"),
                                        reading("vertical.initialVelocity", t -> model.initialVelocity(), "m/s")))),
                        t -> Text.get(t == end ? "vertical.impact" : t == 0 ? "vertical.initial" :
                                t == model.apexTime() ? "vertical.apex" : "vertical.inFlight")),
                end, Text.get("vertical.reason", Text.number(model.gravity()), Text.number(model.maxHeight())),
                List.of(new Milestone("vertical.initialButton", 0), new Milestone("vertical.apexButton", model.apexTime()),
                        new Milestone("vertical.impactButton", end)));
    }
}
