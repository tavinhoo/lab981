package com.lab981.experiments;

import com.lab981.model.Wave;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;

public final class WaveExperiment {
    public Node view() {
        return new MotionWorkbench("wave",List.of(new Parameter("wave.amplitude",.4,0,.8),
                new Parameter("wave.frequency",2,.25,4),new Parameter("wave.wavelength",3,1,6),
                new Parameter("wave.reflection",0,-1,1),new Parameter("wave.secondSpeed",3,1,20),
                new Parameter("wave.soundFrequency",440,100,2000),new Parameter("wave.soundAmplitude",.5,0,1),
                new Parameter("wave.echoDistance",17.15,1,50),new Parameter("motion.duration",4,0,10)),this::run)
                .withTopDownBackdrop("science-room.png").view();
    }

    private Run run(Map<String,Double> p) {
        var wave=new Wave(p.get("wave.amplitude"),p.get("wave.frequency"),p.get("wave.wavelength"),p.get("wave.reflection"));
        double echo=Wave.echoTime(p.get("wave.echoDistance"));
        double soundFrequency=p.get("wave.soundFrequency"),soundAmplitude=p.get("wave.soundAmplitude");
        return new Run(p.get("motion.duration"),true,List.of(),List.of(new MotionGraph.Chart(Text.get("wave.history"),List.of(
                series("wave.point",t->wave.displacement(3,t),BLUE),series("wave.incident",t->wave.incident(3,t),ORANGE),
                series("wave.reflected",t->wave.reflected(3,t),GREEN)))),
                new Readouts(List.of(reading("wave.speed",t->wave.speed(),"m/s"),reading("wave.frequency",t->wave.frequency(),"Hz"),
                                reading("wave.wavelength",t->wave.wavelength(),"m")),
                        List.of(new ReadingGroup("wave.interface",List.of(reading("wave.secondSpeed",t->p.get("wave.secondSpeed"),"m/s"),
                                        reading("wave.secondWavelength",t->wave.wavelengthIn(p.get("wave.secondSpeed")),"m"),reading("wave.frequency",t->wave.frequency(),"Hz"))),
                                new ReadingGroup("wave.sound",List.of(reading("wave.soundFrequency",t->soundFrequency,"Hz"),reading("wave.soundAmplitude",t->soundAmplitude,""),
                                        reading("wave.echoTime",t->echo,"s"))),new ReadingGroup("readings.instant",List.of(reading("wave.point",t->wave.displacement(3,t),"m"))))),
                wave.speed(),Text.get("wave.reason",Text.number(wave.speed())),List.of(),(g,w,h,t)->draw(g,w,h,t,wave,soundFrequency,soundAmplitude,echo));
    }

    private static void draw(GraphicsContext g,double w,double h,double t,Wave wave,double soundFrequency,double soundAmplitude,double echo) {
        g.setFill(Color.rgb(255,255,255,.92));g.fillRoundRect(.05*w,.08*h,.9*w,.84*h,12,12);
        double left=.12*w,width=.76*w,mid=.36*h,scale=.10*h;
        g.setStroke(Color.web("#8ba3b0"));g.setLineDashes(5,5);g.strokeLine(left,mid,left+width,mid);g.setLineDashes();
        g.setStroke(BLUE);g.setLineWidth(3);g.beginPath();
        for(int i=0;i<=240;i++) {
            double x=Wave.LENGTH*i/240,y=mid-scale*wave.displacement(x,t);
            if(i==0)g.moveTo(left,y);else g.lineTo(left+width*i/240,y);
        }g.stroke();
        for(int i=0;i<=12;i++) {
            double x=left+width*i/12,y=mid-scale*wave.displacement(i,t);
            g.setFill(i==3?ORANGE:BLUE);g.fillOval(x-4,y-4,8,8);
        }
        g.setFill(Color.web("#243b4b"));g.fillText(Text.get("wave.shape"),left,.16*h);g.fillText("0 m",left,.58*h);
        g.fillText("12 m",left+width-24,.58*h);g.fillText(Text.get("wave.sound"),left,.66*h);
        double start=left, length=.45*w, center=.78*h;
        g.setStroke(ORANGE);g.beginPath();
        for(int i=0;i<=200;i++){
            double time=.005*i/200,y=center-.08*h*soundAmplitude*Math.sin(2*Math.PI*soundFrequency*time);
            if(i==0)g.moveTo(start,y);else g.lineTo(start+length*i/200,y);
        }g.stroke();
        g.fillText("0 – 5 ms",left,.89*h);g.fillText(Text.get("wave.echoLabel",Text.summaryNumber(echo)),.62*w,.80*h);
    }
}
