package com.lab981.experiments;

import com.lab981.model.CartDynamics;
import com.lab981.model.Motion1D;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionScene;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class ForceExperiment {
    public Node view() {
        return new MotionWorkbench("force", List.of(
                new Parameter("mechanics.mass", 2, 1, 20),
                new Parameter("force.push", 10, -40, 40),
                new Parameter("force.external", 0, -40, 40),
                new Parameter("motion.v0", 0, -10, 10),
                new Parameter("motion.duration", 3, 0, 8)), this::run).view();
    }

    private Run run(Map<String, Double> p) {
        CartDynamics model = new CartDynamics(p.get("mechanics.mass"), p.get("force.push"),
                p.get("force.external"), p.get("motion.v0"), p.get("motion.duration"));
        Motion1D motion = model.motion();
        MotionScene.Body cart = new MotionScene.Body("cart-blue.png", Text.get("force.cart"),
                t -> new MotionScene.Position(motion.position(t), 0, motion.velocity(t), 0, model.acceleration(), 0), BLUE,
                t -> List.of(new MotionScene.Force(Text.get("force.appliedSymbol"), model.applied(), 0),
                        new MotionScene.Force(Text.get("force.externalSymbol"), model.external(), 0),
                        new MotionScene.Force(Text.get("force.weightSymbol"), 0, -model.weight()),
                        new MotionScene.Force(Text.get("force.normalSymbol"), 0, model.normal())));
        MotionScene.Body pusher = new MotionScene.Body("student.png", Text.get("force.person"),
                t -> new MotionScene.Position(motion.position(t) - (model.applied() < 0 ? -1 : 1), 0,
                        motion.velocity(t), 0, model.acceleration(), 0), ORANGE,
                t -> List.of(new MotionScene.Force(Text.get("force.reactionSymbol"), model.reaction(), 0)));
        return new Run(model.duration(), false, List.of(cart, pusher),
                List.of(new MotionGraph.Chart(Text.get("motion.positionChart"), List.of(series("accelerated.position", motion::position, BLUE))),
                        new MotionGraph.Chart(Text.get("motion.velocityChart"), List.of(series("accelerated.velocity", motion::velocity, BLUE))),
                        new MotionGraph.Chart(Text.get("force.netChart"), List.of(series("force.net", t -> model.netForce(), ORANGE)))),
                new Readouts(List.of(reading("force.net", t -> model.netForce(), "N"),
                                reading("accelerated.acceleration", t -> model.acceleration(), "m/s²"),
                                reading("accelerated.velocity", motion::velocity, "m/s")),
                        List.of(new ReadingGroup("force.forces", List.of(
                                reading("mechanics.mass", t -> model.mass(), "kg"),
                                reading("force.weight", t -> model.weight(), "N"),
                                reading("force.normal", t -> model.normal(), "N"),
                                reading("force.push", t -> model.applied(), "N"),
                                reading("force.external", t -> model.external(), "N"),
                                reading("force.reaction", t -> model.reaction(), "N"))),
                                new ReadingGroup("readings.instant", List.of(reading("accelerated.position", motion::position, "m")))),
                        t -> Text.get(model.netForce() == 0 ? (model.initialVelocity() == 0 ? "force.rest" : "force.inertia") : "force.unbalanced")),
                model.acceleration(), Text.get("force.reason", Text.number(model.netForce()), Text.number(model.mass()), Text.number(model.acceleration())));
    }
}
