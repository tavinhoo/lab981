package com.lab981.experiments;

import com.lab981.model.Gravitation;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionScene;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class GravitationExperiment {
    public Node view() {
        return new MotionWorkbench("gravity", List.of(
                new Parameter("gravity.radiusA", 7000, 6371, 30000),
                new Parameter("gravity.radiusB", 14000, 6371, 30000),
                new Parameter("gravity.satelliteMass", 100, 1, 1000)), this::run)
                .withTopDownBackdrop("science-room.png").withPlaybackRate(2000).view();
    }

    private Run run(Map<String, Double> p) {
        var a = new Gravitation.Orbit(Gravitation.EARTH_MASS, p.get("gravity.radiusA") * 1000, p.get("gravity.satelliteMass"));
        var b = new Gravitation.Orbit(Gravitation.EARTH_MASS, p.get("gravity.radiusB") * 1000, p.get("gravity.satelliteMass"));
        double end = Math.max(a.period(), b.period());
        var earth = new MotionScene.Body("earth.png", Text.get("gravity.earth"), t -> new MotionScene.Position(0, 0, 0, 0, 0, 0), GREEN);
        return new Run(end, true, List.of(earth, satellite(a, 0, "A", BLUE), satellite(b, Math.PI / 2, "B", ORANGE)),
                List.of(new MotionGraph.Chart(Text.get("motion.positionChart"), List.of(
                                series("uniform.positionA", t -> a.radius() * Math.cos(a.phase(t, 0)), BLUE),
                                series("uniform.positionB", t -> b.radius() * Math.cos(b.phase(t, Math.PI / 2)), ORANGE))),
                        new MotionGraph.Chart(Text.get("gravity.areaChart"), List.of(
                                series("gravity.areaA", a::areaSwept, BLUE), series("gravity.areaB", b::areaSwept, ORANGE)))),
                new Readouts(List.of(reading("gravity.gA", t -> a.gravity(), "m/s²"),
                                reading("gravity.gB", t -> b.gravity(), "m/s²")),
                        List.of(new ReadingGroup("gravity.comparison", List.of(
                                reading("gravity.forceA", t -> a.force(), "N"),
                                reading("gravity.forceB", t -> b.force(), "N"),
                                reading("gravity.localWeight", t -> a.satelliteMass() * 9.81, "N"),
                                reading("gravity.speedA", t -> a.speed(), "m/s"),
                                reading("gravity.speedB", t -> b.speed(), "m/s"),
                                reading("gravity.periodA", t -> a.period(), "s"),
                                reading("gravity.periodB", t -> b.period(), "s"),
                                reading("gravity.periodRatio", t -> b.period() / a.period(), ""),
                                reading("gravity.radiusCubeRatio", t -> Math.pow(b.radius() / a.radius(), 3), ""),
                                reading("gravity.periodSquareRatio", t -> Math.pow(b.period() / a.period(), 2), ""))),
                                new ReadingGroup("readings.instant", List.of(
                                        reading("gravity.areaA", a::areaSwept, "m²"), reading("gravity.areaB", b::areaSwept, "m²")))),
                        t -> Text.get("gravity.playback")),
                b.period() / a.period(), Text.get("gravity.reason", Text.number(b.radius() / a.radius()),
                        Text.number(b.period() / a.period())),
                List.of(new Milestone("vertical.initialButton", 0), new Milestone("gravity.fullA", a.period()),
                        new Milestone("gravity.fullB", b.period())));
    }

    private static MotionScene.Body satellite(Gravitation.Orbit orbit, double initial, String label, javafx.scene.paint.Color color) {
        return new MotionScene.Body("satellite.png", label, t -> {
            double phase = orbit.phase(t, initial);
            double cos = Math.cos(phase), sin = Math.sin(phase);
            return new MotionScene.Position(orbit.radius() * cos, orbit.radius() * sin, -orbit.speed() * sin,
                    orbit.speed() * cos, -orbit.gravity() * cos, -orbit.gravity() * sin);
        }, color);
    }
}
