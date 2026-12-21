package com.lab981.experiments;

import com.lab981.model.RampEnergy;
import com.lab981.model.RampMotion;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class EnergyExperiment {
    public Node view() {
        return new MotionWorkbench("energy", List.of(
                new Parameter("mechanics.mass", 2, 1, 20),
                new Parameter("ramp.angle", 0, 0, 45),
                new Parameter("ramp.push", 10, -80, 80),
                new Parameter("ramp.muStatic", 0, 0, 1),
                new Parameter("ramp.muKinetic", 0, 0, 1),
                new Parameter("motion.v0", 0, -10, 10),
                new Parameter("motion.duration", Math.sqrt(1.2), 0, 8),
                new Parameter("energy.compareTime", 2, 0.1, 30)), this::run).view();
    }

    private Run run(Map<String, Double> p) {
        RampMotion model = RampExperiment.model(p);
        RampEnergy energy = new RampEnergy(model);
        double end = model.duration();
        double comparison = p.get("energy.compareTime");
        return new Run(end, true, List.of(RampExperiment.body(model)),
                List.of(new MotionGraph.Chart(Text.get("energy.chart"), List.of(
                                series("energy.kinetic", energy::kinetic, BLUE),
                                series("energy.potential", energy::potential, ORANGE),
                                series("energy.mechanical", energy::mechanical, GREEN))),
                        new MotionGraph.Chart(Text.get("energy.workChart"), List.of(
                                series("energy.netWork", energy::netWork, BLUE),
                                series("energy.appliedWork", energy::appliedWork, ORANGE)))),
                new Readouts(List.of(reading("energy.kinetic", energy::kinetic, "J"),
                                reading("energy.potential", energy::potential, "J"),
                                reading("energy.appliedWork", energy::appliedWork, "J")),
                        List.of(new ReadingGroup("energy.account", List.of(
                                reading("energy.mechanical", energy::mechanical, "J"),
                                reading("energy.gravityWork", energy::gravityWork, "J"),
                                reading("energy.frictionWork", energy::frictionWork, "J"),
                                reading("energy.normalWork", t -> 0, "J"),
                                reading("energy.dissipated", energy::dissipated, "J"),
                                reading("energy.netWork", energy::netWork, "J"),
                                reading("energy.deltaK", t -> energy.kinetic(t) - energy.kinetic(0), "J"))),
                                new ReadingGroup("energy.power", List.of(
                                        reading("energy.averagePower", energy::averagePower, "W"),
                                        reading("energy.comparisonPower", t -> energy.comparisonPower(t, comparison), "W"),
                                        reading("ramp.position", t -> model.at(t).position(), "m"))))),
                energy.appliedWork(end), Text.get("energy.reason", Text.number(model.push()),
                        Text.number(model.at(end).position()), Text.number(energy.appliedWork(end))));
    }
}
