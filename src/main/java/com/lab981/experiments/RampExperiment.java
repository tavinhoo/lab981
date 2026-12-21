package com.lab981.experiments;

import com.lab981.model.RampMotion;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionScene;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class RampExperiment {
    public Node view() {
        return new MotionWorkbench("ramp", parameters(), RampExperiment::run).view();
    }

    static List<Parameter> parameters() {
        return List.of(new Parameter("mechanics.mass", 2, 1, 20),
                new Parameter("ramp.angle", 0, 0, 45), new Parameter("ramp.push", 5, -80, 80),
                new Parameter("ramp.muStatic", 0.5, 0, 1), new Parameter("ramp.muKinetic", 0.3, 0, 1),
                new Parameter("motion.v0", 0, -10, 10), new Parameter("motion.duration", 3, 0, 8));
    }

    static RampMotion model(Map<String, Double> p) {
        return new RampMotion(p.get("mechanics.mass"), p.get("ramp.angle"), p.get("ramp.push"),
                p.get("ramp.muStatic"), p.get("ramp.muKinetic"), p.get("motion.v0"), p.get("motion.duration"));
    }

    static MotionScene.Body body(RampMotion model) {
        double cos = Math.cos(model.radians()), sin = Math.sin(model.radians());
        return new MotionScene.Body("wood-block.png", Text.get("ramp.block"), t -> {
            var state = model.at(t);
            return new MotionScene.Position(state.position() * cos, state.position() * sin,
                    state.velocity() * cos, state.velocity() * sin, state.acceleration() * cos, state.acceleration() * sin);
        }, BLUE, t -> List.of(
                new MotionScene.Force(Text.get("force.appliedSymbol"), model.push() * cos, model.push() * sin),
                new MotionScene.Force(Text.get("ramp.frictionSymbol"), model.at(t).friction() * cos, model.at(t).friction() * sin),
                new MotionScene.Force(Text.get("force.normalSymbol"), -model.normal() * sin, model.normal() * cos),
                new MotionScene.Force(Text.get("force.weightSymbol"), 0, -model.weight())), model.radians());
    }

    private static Run run(Map<String, Double> p) {
        RampMotion model = model(p);
        return new Run(model.duration(), true, List.of(body(model)),
                List.of(new MotionGraph.Chart(Text.get("motion.positionChart"), List.of(series("ramp.position", t -> model.at(t).position(), BLUE))),
                        new MotionGraph.Chart(Text.get("motion.velocityChart"), List.of(series("accelerated.velocity", t -> model.at(t).velocity(), BLUE))),
                        new MotionGraph.Chart(Text.get("ramp.frictionChart"), List.of(series("ramp.friction", t -> model.at(t).friction(), ORANGE)))),
                new Readouts(List.of(reading("ramp.friction", t -> model.at(t).friction(), "N"),
                                reading("accelerated.velocity", t -> model.at(t).velocity(), "m/s")),
                        List.of(new ReadingGroup("force.forces", List.of(
                                reading("force.weight", t -> model.weight(), "N"), reading("force.normal", t -> model.normal(), "N"),
                                reading("ramp.staticLimit", t -> model.staticLimit(), "N"),
                                reading("force.net", t -> model.mass() * model.at(t).acceleration(), "N"),
                                reading("accelerated.acceleration", t -> model.at(t).acceleration(), "m/s²"))),
                                new ReadingGroup("readings.instant", List.of(reading("ramp.position", t -> model.at(t).position(), "m")))),
                        t -> Text.get(model.at(t).sliding() ? "ramp.sliding" : "ramp.sticking")),
                model.at(model.duration()).velocity(), Text.get("ramp.reason", Text.number(model.staticLimit()),
                        Text.number(model.at(model.duration()).velocity())));
    }
}
