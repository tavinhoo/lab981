package com.lab981.experiments;

import com.lab981.model.Oscillations;
import com.lab981.ui.MotionScene;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class OscillationExperiment {
    public Node view() {
        return new MotionWorkbench("oscillation",List.of(
                new Parameter("oscillation.mass",1,.1,3),
                new Parameter("oscillation.stiffness",10,2,30),
                new Parameter("oscillation.length",1,.25,4),
                new Parameter("oscillation.amplitude",.3,0,.5),
                new Parameter("oscillation.angle",10,0,15),
                new Parameter("motion.duration",8,0,20)),this::run).withTopDownBackdrop("science-room.png").view();
    }

    private Run run(Map<String,Double> p) {
        var m=new Oscillations(p.get("oscillation.mass"),p.get("oscillation.stiffness"),p.get("oscillation.length"),
                p.get("oscillation.amplitude"),Math.toRadians(p.get("oscillation.angle")));
        double length=m.length();
        var spring=new MotionScene.Body("wood-block.png",Text.get("oscillation.spring"),
                t -> new MotionScene.Position(-2+m.springX(t),-length/2,m.springV(t),0,-m.springOmega()*m.springOmega()*m.springX(t),0),
                BLUE,t->List.of(),null,new MotionScene.Connection(-3,-length/2,true));
        var pendulum=new MotionScene.Body("basketball.png",Text.get("oscillation.pendulum"),t->{
            double a=m.theta(t), v=m.thetaVelocity(t), acc=-m.pendulumOmega()*m.pendulumOmega()*a;
            return new MotionScene.Position(1+length*Math.sin(a),-length*Math.cos(a),length*Math.cos(a)*v,
                    length*Math.sin(a)*v,length*(Math.cos(a)*acc-Math.sin(a)*v*v),length*(Math.sin(a)*acc+Math.cos(a)*v*v));
        },ORANGE,t->List.of(),null,new MotionScene.Connection(1,0,false));
        return new Run(p.get("motion.duration"),true,List.of(spring,pendulum),List.of(
                new MotionGraph.Chart(Text.get("oscillation.positionChart"),List.of(series("oscillation.spring",m::springX,BLUE),
                        series("oscillation.pendulum",t->length*m.theta(t),ORANGE))),
                new MotionGraph.Chart(Text.get("oscillation.springEnergy"),List.of(series("oscillation.kinetic",m::springKinetic,BLUE),series("oscillation.potential",m::springPotential,ORANGE))),
                new MotionGraph.Chart(Text.get("oscillation.pendulumEnergy"),List.of(series("oscillation.kinetic",m::pendulumKinetic,BLUE),series("oscillation.potential",m::pendulumPotential,ORANGE)))),
                new Readouts(List.of(reading("oscillation.springPeriod",t->m.springPeriod(),"s"),reading("oscillation.pendulumPeriod",t->m.pendulumPeriod(),"s")),
                        List.of(new ReadingGroup("readings.cycle",List.of(reading("oscillation.springFrequency",t->1/m.springPeriod(),"Hz"),reading("oscillation.pendulumFrequency",t->1/m.pendulumPeriod(),"Hz"))),
                                new ReadingGroup("oscillation.springEnergy",List.of(reading("oscillation.kinetic",m::springKinetic,"J"),reading("oscillation.potential",m::springPotential,"J"))),
                                new ReadingGroup("oscillation.pendulumEnergy",List.of(reading("oscillation.kinetic",m::pendulumKinetic,"J"),reading("oscillation.potential",m::pendulumPotential,"J"))))),
                m.pendulumPeriod(),Text.get("oscillation.reason",Text.number(m.pendulumPeriod())));
    }
}
