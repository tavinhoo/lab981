package com.lab981.experiments;

import com.lab981.model.Motion1D;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class AccelerationExperiment {
    public Node view() {
        return new MotionWorkbench("accelerated", List.of(
                new Parameter("motion.x0", 0, -100, 100),
                new Parameter("motion.v0", 6, -30, 30),
                new Parameter("accelerated.a", -2, -10, 10),
                new Parameter("motion.duration", 6, 0, 30)), this::run).view();
    }

    private Run run(Map<String, Double> p) {
        double end = p.get("motion.duration");
        Motion1D model = new Motion1D(p.get("motion.x0"), p.get("motion.v0"), p.get("accelerated.a"), end);
        return new Run(end, false, List.of(UniformExperiment.body(model, "student.png", "track.markerA", BLUE)),
                List.of(new MotionGraph.Chart(Text.get("motion.positionChart"), List.of(
                                series("accelerated.position", model::position, BLUE))),
                        new MotionGraph.Chart(Text.get("motion.velocityChart"), List.of(
                                series("accelerated.velocity", model::velocity, BLUE)), true),
                        new MotionGraph.Chart(Text.get("motion.accelerationChart"), List.of(
                                series("accelerated.acceleration", t -> model.acceleration(), ORANGE)), true)),
                new Readouts(List.of(reading("accelerated.velocity", model::velocity, "m/s"),
                                reading("accelerated.acceleration", t -> model.acceleration(), "m/s²")),
                        List.of(new ReadingGroup("readings.instant", List.of(
                                        reading("accelerated.position", model::position, "m"),
                                        reading("accelerated.velocity", model::velocity, "m/s"),
                                        reading("accelerated.acceleration", t -> model.acceleration(), "m/s²"))),
                                new ReadingGroup("readings.interval", List.of(
                                        reading("accelerated.avgAcceleration", model::averageAcceleration, "m/s²"),
                                        reading("motion.displacement", model::displacement, "m"),
                                        reading("motion.distance", model::distance, "m"),
                                        note(t -> stopping(model)))),
                                new ReadingGroup("readings.graphs", List.of(
                                        reading("accelerated.areaVelocity", model::displacement, "m"),
                                        reading("accelerated.areaAcceleration", t -> model.acceleration() * t, "m/s")))),
                        t -> Text.get(regime(model, t))),
                model.distance(end), Text.get("accelerated.reason", Text.number(model.displacement(end)),
                        Text.number(model.distance(end))));
    }

    private static String regime(Motion1D model, double t) {
        double velocity = model.velocity(t);
        if (model.acceleration() == 0) return velocity == 0 ? "accelerated.rest" : "accelerated.uniform";
        if (velocity == 0) return "accelerated.stopped";
        return Math.signum(velocity) == Math.signum(model.acceleration())
                ? "accelerated.speeding" : "accelerated.slowing";
    }

    private static String stopping(Motion1D model) {
        double stop = model.stoppingTime();
        return stop >= 0 && stop <= model.duration()
                ? Text.get("accelerated.stopTime", Text.number(stop))
                : Text.get("accelerated.noStop");
    }
}
