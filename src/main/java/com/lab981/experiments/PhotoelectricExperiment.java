package com.lab981.experiments;

import com.lab981.model.PhotoelectricEffect;
import com.lab981.ui.Controls;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import java.util.List;
import java.util.Map;
import static com.lab981.ui.MotionWorkbench.*;
import static com.lab981.experiments.BulbExperiment.*;

public final class PhotoelectricExperiment {
    private static final double THZ=1e12;
    private static final double FLUX_SCALE=1e18;

    public Node view(){
        var guide=new GuidedComparison();
        return new MotionWorkbench("photoelectric",List.of(new Parameter("photoelectric.frequency",725.4,200,1800),
                new Parameter("photoelectric.intensity",2,0,10)),List.of(new ChoiceParameter("photoelectric.material",List.of(
                new Choice("photoelectric.materialA",2),new Choice("photoelectric.materialB",2.3),new Choice("photoelectric.materialC",4.5)))),this::run)
                .withTopDownBackdrop("science-room.png").withGuidedActivity(guide,guide::reset).view();
    }

    private Run run(Map<String,Double> p){
        var m=new PhotoelectricEffect(p.get("photoelectric.frequency")*THZ,p.get("photoelectric.intensity"),PhotoelectricEffect.joules(p.get("photoelectric.material")));
        return new Run(6,true,List.of(),List.of(new MotionGraph.Chart(Text.get("photoelectric.fluxChart"),List.of(
                        series("photoelectric.photons",t->m.photonFlux()/FLUX_SCALE,ORANGE),series("photoelectric.electrons",t->m.emissionFlux()/FLUX_SCALE,BLUE)))),
                new Readouts(List.of(reading("photoelectric.energy",t->PhotoelectricEffect.ev(m.photonEnergy()),"eV"),
                                reading("photoelectric.kinetic",t->m.energyState()==PhotoelectricEffect.EnergyState.BELOW?Double.NaN:PhotoelectricEffect.ev(m.maxKineticEnergy()),"eV"),
                                reading("photoelectric.electrons",t->m.emissionFlux()/FLUX_SCALE,"10¹⁸/(m²·s)")),
                        List.of(new ReadingGroup("photoelectric.details",List.of(reading("photoelectric.threshold",t->m.thresholdFrequency()/THZ,"THz"),
                                reading("photoelectric.work",t->PhotoelectricEffect.ev(m.workFunction()),"eV"),reading("photoelectric.wavelength",t->m.wavelength()*1e9,"nm"),
                                reading("photoelectric.photons",t->m.photonFlux()/FLUX_SCALE,"10¹⁸/(m²·s)")))),t->status(m)),
                m.thresholdFrequency()/THZ,Text.get("photoelectric.reason",Text.number(m.thresholdFrequency()/THZ)),List.of(),(g,w,h,t)->draw(g,w,h,t,m));
    }

    private static String status(PhotoelectricEffect m){
        if(m.irradiance()==0)return Text.get("photoelectric.dark");
        return Text.get(switch(m.energyState()){
            case BELOW -> "photoelectric.below";
            case THRESHOLD -> "photoelectric.boundary";
            case ABOVE -> "photoelectric.above";
        });
    }

    private static void draw(GraphicsContext g,double w,double h,double t,PhotoelectricEffect m){
        panel(g,w,h);double lamp=.17*w,plate=.55*w,collector=.84*w,y=.47*h;
        double nm=m.wavelength()*1e9;
        String band=Text.get(nm<380?"photoelectric.uv":nm>780?"photoelectric.ir":"photoelectric.visible");
        Color light=nm<380?Color.web("#7953a1"):nm>780?Color.web("#ad654f"):Color.hsb(Math.max(0,Math.min(270,(780-nm)*270/400)),.75,.90);
        g.setFill(Color.web("#536775"));g.fillRoundRect(lamp-22,y-36,44,72,8,8);
        g.setFill(m.irradiance()>0?light:Color.web("#9ba5ab"));g.fillRoundRect(lamp+12,y-28,14,56,5,5);
        g.setFill(Color.web("#9aabb7"));g.fillRoundRect(plate-8,y-.20*h,16,.40*h,6,6);
        g.setFill(Color.web("#536775"));g.fillRoundRect(collector-8,y-.20*h,16,.40*h,6,6);
        int photons=representatives(m.photonFlux(),4e19,14),electrons=representatives(m.emissionFlux(),4e18,12);
        for(int i=0;i<photons;i++){
            double phase=(t*.8+i/(double)photons)%1;
            double x=lamp+27+phase*(plate-lamp-35),py=y+((i%5)-2)*.055*h;
            g.setFill(light);g.fillOval(x-3,py-3,6,6);
        }
        for(int i=0;i<electrons;i++){
            double speed=.28+.30*Math.sqrt(PhotoelectricEffect.ev(m.maxKineticEnergy()));
            double phase=(t*speed+i/(double)electrons)%1;
            double x=plate+9+phase*(collector-plate-18),py=y+((i%5)-2)*.055*h;
            g.setFill(BLUE);g.fillOval(x-4,py-4,8,8);g.setFill(Color.WHITE);g.fillText("−",x-3,py+3);
        }
        label(g,Text.get("photoelectric.source"),lamp-24,y-.25*h);label(g,Text.get("photoelectric.plate"),plate-24,y-.25*h);
        label(g,Text.get("photoelectric.collector"),collector-42,y-.25*h);
        label(g,band+" · "+Text.summaryNumber(nm)+" nm",.12*w,.15*h);
        label(g,Text.get("photoelectric.motionLegend"),.12*w,.80*h);
        label(g,status(m),.12*w,.85*h);
    }

    private static int representatives(double flux,double scale,int maximum){
        return flux==0?0:Math.max(1,Math.min(maximum,(int)Math.ceil(flux/scale*maximum)));
    }

    private static final class GuidedComparison extends VBox {
        GuidedComparison(){super(8);}
        void reset(){show(0);}
        private void show(int step){
            boolean below=step==0;
            Label feedback=Controls.label("","feedback");
            Button next=Controls.button(below?"photoelectric.guideNext":"photoelectric.guideRestart","secondary",()->show(below?1:0));
            next.setDisable(true);
            Button first=Controls.button(below?"photoelectric.guideYes":"photoelectric.guideSame","secondary",()->answer(below,!below,feedback,next));
            Button second=Controls.button(below?"photoelectric.guideNo":"photoelectric.guideMore","secondary",()->answer(below,below,feedback,next));
            for(Button button:List.of(first,second)){button.setWrapText(true);button.setMaxWidth(Double.MAX_VALUE);}
            getChildren().setAll(Controls.label(Text.get("photoelectric.guideTitle"),"section-title"),
                    Controls.label(Text.get(below?"photoelectric.guideBelow":"photoelectric.guideAbove"),"challenge"),first,second,feedback,next);
        }
        private void answer(boolean below,boolean correct,Label feedback,Button next){
            double energy=PhotoelectricEffect.joules(below?1.5:3);
            var low=new PhotoelectricEffect(energy/PhotoelectricEffect.H,2,PhotoelectricEffect.joules(2));
            var high=new PhotoelectricEffect(energy/PhotoelectricEffect.H,4,PhotoelectricEffect.joules(2));
            String reason=below?Text.get("photoelectric.guideBelowResult",Text.number(low.emissionFlux()),Text.number(high.emissionFlux())):
                    Text.get("photoelectric.guideAboveResult",Text.number(PhotoelectricEffect.ev(low.maxKineticEnergy())),Text.number(low.emissionFlux()/FLUX_SCALE),Text.number(high.emissionFlux()/FLUX_SCALE));
            feedback.setText(Text.get(correct?"photoelectric.guideCorrect":"photoelectric.guideIncorrect",reason));
            next.setDisable(false);
        }
    }
}
