package com.lab981.experiments;

import com.lab981.model.Collision1D;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionScene;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class CollisionExperiment {
    public Node view() {
        return new MotionWorkbench("collision", List.of(
                new Parameter("collision.massA", 2, 1, 20), new Parameter("collision.massB", 2, 1, 20),
                new Parameter("uniform.velocityA", 2, -10, 10), new Parameter("uniform.velocityB", 0, -10, 10),
                new Parameter("collision.gap", 4, 0, 20), new Parameter("motion.duration", 4, 0, 8)),
                List.of(new ChoiceParameter("collision.type", List.of(new Choice("collision.elastic", 1),
                        new Choice("collision.inelastic", 0)))), this::run).withSharedTrack().view();
    }

    private Run run(Map<String, Double> p) {
        Collision1D model = new Collision1D(p.get("collision.massA"), p.get("collision.massB"),
                p.get("uniform.velocityA"), p.get("uniform.velocityB"), p.get("collision.gap"),
                p.get("motion.duration"), p.get("collision.type") == 1);
        double end = model.duration();
        var a = new MotionScene.Body("cart-blue.png", "A", t -> {
            var s = model.at(t); return new MotionScene.Position(s.xA(), 0, s.vA(), 0, 0, 0);
        }, BLUE);
        var b = new MotionScene.Body("cart-orange.png", "B", t -> {
            var s = model.at(t); return new MotionScene.Position(s.xB(), 0, s.vB(), 0, 0, 0);
        }, ORANGE);
        List<Milestone> milestones = new ArrayList<>();
        milestones.add(new Milestone("vertical.initialButton", 0));
        if (model.collisionTime() <= end) milestones.add(new Milestone("collision.contact", model.collisionTime()));
        milestones.add(new Milestone("circular.end", end));
        return new Run(end, false, List.of(a, b),
                List.of(new MotionGraph.Chart(Text.get("motion.positionChart"), List.of(series("uniform.positionA", t -> model.at(t).xA(), BLUE),
                                series("uniform.positionB", t -> model.at(t).xB(), ORANGE))),
                        new MotionGraph.Chart(Text.get("motion.velocityChart"), List.of(series("uniform.velocityA", t -> model.at(t).vA(), BLUE),
                                series("uniform.velocityB", t -> model.at(t).vB(), ORANGE))),
                        new MotionGraph.Chart(Text.get("impulse.momentumChart"), List.of(series("impulse.totalP", model::momentum, BLUE))),
                        new MotionGraph.Chart(Text.get("energy.chart"), List.of(series("energy.kinetic", model::kinetic, ORANGE)))),
                new Readouts(List.of(reading("uniform.velocityA", t -> model.at(t).vA(), "m/s"),
                                reading("uniform.velocityB", t -> model.at(t).vB(), "m/s")),
                        List.of(new ReadingGroup("collision.conservation", List.of(
                                reading("impulse.initialP", t -> model.initialMomentum(), "kg·m/s"),
                                reading("impulse.totalP", model::momentum, "kg·m/s"),
                                reading("collision.initialK", t -> model.initialKinetic(), "J"),
                                reading("energy.kinetic", model::kinetic, "J"),
                                reading("collision.energyLoss", t -> model.initialKinetic() - model.kinetic(t), "J"),
                                reading("collision.impulseA", model::impulseA, "N·s"),
                                reading("collision.impulseB", model::impulseB, "N·s")))),
                        t -> Text.get(model.at(t).collided() ? "collision.after" : "collision.before")),
                model.at(end).vB(), Text.get("collision.reason", Text.number(model.at(end).vB()), Text.number(model.momentum(end)),
                        Text.number(model.kinetic(end))), milestones);
    }
}
