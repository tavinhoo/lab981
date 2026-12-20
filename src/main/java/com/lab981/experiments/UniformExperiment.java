package com.lab981.experiments;

import com.lab981.model.Motion1D;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionScene;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class UniformExperiment {
    public Node view() {
        return new MotionWorkbench("uniform", List.of(
                new Parameter("motion.x0", 0, -100, 100),
                new Parameter("motion.v0", 3, -30, 30),
                new Parameter("uniform.xB", 6, -100, 100),
                new Parameter("uniform.vB", 1, -30, 30),
                new Parameter("uniform.origin", 0, -100, 100),
                new Parameter("uniform.observer", 0, -30, 30),
                new Parameter("motion.duration", 6, 0, 30)), this::run).view();
    }

    private Run run(Map<String, Double> p) {
        double end = p.get("motion.duration");
        double origin = p.get("uniform.origin");
        double observer = p.get("uniform.observer");
        Motion1D a = new Motion1D(p.get("motion.x0"), p.get("motion.v0"), 0, end).relativeTo(origin, observer);
        Motion1D b = new Motion1D(p.get("uniform.xB"), p.get("uniform.vB"), 0, end).relativeTo(origin, observer);
        return new Run(end, false, List.of(body(a, "student.png", "track.markerA", BLUE),
                body(b, "student-b.png", "track.markerB", ORANGE)),
                List.of(new MotionGraph.Chart(Text.get("motion.positionChart"), List.of(
                                series("uniform.positionA", a::position, BLUE), series("uniform.positionB", b::position, ORANGE))),
                        new MotionGraph.Chart(Text.get("motion.velocityChart"), List.of(
                                series("uniform.velocityA", a::velocity, BLUE), series("uniform.velocityB", b::velocity, ORANGE)))),
                new Readouts(List.of(reading("uniform.positionA", a::position, "m"),
                                reading("uniform.positionB", b::position, "m")),
                        List.of(new ReadingGroup("readings.instant", List.of(
                                        reading("uniform.positionA", a::position, "m"),
                                        reading("uniform.positionB", b::position, "m"),
                                        reading("uniform.velocityA", a::velocity, "m/s"),
                                        reading("uniform.velocityB", b::velocity, "m/s"))),
                                new ReadingGroup("readings.interval", List.of(
                                        reading("motion.displacement", a::displacement, "m"),
                                        reading("motion.distance", a::distance, "m"),
                                        reading("motion.avgVelocity", a::averageVelocity, "m/s"),
                                        reading("motion.avgSpeed", a::averageSpeed, "m/s"))))),
                a.displacement(end), Text.get("uniform.reason", Text.number(a.velocity(0)), Text.number(end)));
    }

    static MotionScene.Body body(Motion1D model, String asset, String label, javafx.scene.paint.Color color) {
        return new MotionScene.Body(asset, Text.get(label),
                t -> new MotionScene.Position(model.position(t), 0, model.velocity(t), 0, model.acceleration(), 0), color);
    }
}
