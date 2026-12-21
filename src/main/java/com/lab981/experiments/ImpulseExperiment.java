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

public final class ImpulseExperiment {
    public Node view() {
        return new MotionWorkbench("impulse", List.of(
                new Parameter("mechanics.mass", 2, 1, 20),
                new Parameter("force.push", 10, -40, 40),
                new Parameter("motion.v0", 0, -10, 10),
                new Parameter("motion.duration", 2, 0, 8)), this::run).view();
    }

    private Run run(Map<String, Double> p) {
        CartDynamics model = new CartDynamics(p.get("mechanics.mass"), p.get("force.push"), 0,
                p.get("motion.v0"), p.get("motion.duration"));
        Motion1D motion = model.motion();
        var body = new MotionScene.Body("cart-blue.png", Text.get("force.cart"),
                t -> new MotionScene.Position(motion.position(t), 0, motion.velocity(t), 0, model.acceleration(), 0), BLUE,
                t -> List.of(new MotionScene.Force(Text.get("force.appliedSymbol"), model.applied(), 0)));
        return new Run(model.duration(), false, List.of(body),
                List.of(new MotionGraph.Chart(Text.get("impulse.forceChart"), List.of(series("force.net", t -> model.netForce(), BLUE)), true),
                        new MotionGraph.Chart(Text.get("impulse.momentumChart"), List.of(series("impulse.momentum", t -> model.mass() * motion.velocity(t), BLUE)))),
                new Readouts(List.of(reading("impulse.impulse", t -> model.netForce() * t, "N·s"),
                                reading("impulse.deltaP", t -> model.mass() * (motion.velocity(t) - model.initialVelocity()), "kg·m/s")),
                        List.of(new ReadingGroup("readings.instant", List.of(
                                reading("impulse.momentum", t -> model.mass() * motion.velocity(t), "kg·m/s"),
                                reading("impulse.initialP", t -> model.mass() * model.initialVelocity(), "kg·m/s"),
                                reading("accelerated.velocity", motion::velocity, "m/s"))))),
                model.netForce() * model.duration(), Text.get("impulse.reason", Text.number(model.netForce() * model.duration())));
    }
}
