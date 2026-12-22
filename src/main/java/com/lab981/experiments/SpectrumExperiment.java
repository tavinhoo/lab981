package com.lab981.experiments;

import com.lab981.model.HydrogenTransition;
import com.lab981.model.PhotoelectricEffect;
import com.lab981.ui.MotionWorkbench.Choice;
import com.lab981.ui.MotionWorkbench.ChoiceParameter;
import com.lab981.ui.SpectralColor;
import com.lab981.ui.StaticWorkbench;
import com.lab981.ui.StaticWorkbench.Result;
import com.lab981.ui.StaticWorkbench.Value;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static com.lab981.experiments.BulbExperiment.*;

public final class SpectrumExperiment {
    public Node view(){
        List<Choice> from=List.of(new Choice("spectrum.n3",3),new Choice("spectrum.n1",1),new Choice("spectrum.n2",2),new Choice("spectrum.n4",4),new Choice("spectrum.n5",5),new Choice("spectrum.n6",6));
        List<Choice> to=List.of(new Choice("spectrum.n2",2),new Choice("spectrum.n1",1),new Choice("spectrum.n3",3),new Choice("spectrum.n4",4),new Choice("spectrum.n5",5),new Choice("spectrum.n6",6));
        return new StaticWorkbench("spectrum","science-room.png",List.of(),List.of(new ChoiceParameter("spectrum.initial",from),new ChoiceParameter("spectrum.target",to)),this::result).view();
    }
    private Result result(Map<String,Double> p){
        var m=new HydrogenTransition(p.get("spectrum.initial").intValue(),p.get("spectrum.target").intValue());
        double energy=PhotoelectricEffect.ev(m.photonEnergy());
        List<Value> focus=new ArrayList<>(List.of(new Value("spectrum.photon",energy,"eV")));
        List<Value> detail=new ArrayList<>(List.of(new Value("spectrum.initialEnergy",PhotoelectricEffect.ev(HydrogenTransition.levelEnergy(m.initial())),"eV"),
                new Value("spectrum.targetEnergy",PhotoelectricEffect.ev(HydrogenTransition.levelEnergy(m.target())),"eV")));
        m.wavelength().ifPresent(w->focus.add(new Value("photoelectric.wavelength",Math.round(w*1e11)/100.0,"nm")));
        m.frequency().ifPresent(f->detail.add(new Value("photoelectric.frequency",f/1e12,"THz")));
        String status=Text.get(m.initial()==m.target()?"spectrum.none":m.emission()?"spectrum.emission":"spectrum.absorption");
        return new Result(focus,detail,status,List.of(),(g,w,h)->draw(g,w,h,m),energy,Text.get("spectrum.reason",Text.number(energy),status));
    }
    private static void draw(GraphicsContext g,double w,double h,HydrogenTransition m){
        panel(g,w,h);double left=.17*w,right=.48*w,top=.18*h,bottom=.68*h;
        label(g,Text.get("spectrum.levels"),left,top-12);
        for(int n=1;n<=6;n++){
            double y=levelY(n,top,bottom);wire(g,left,y,right,y);label(g,"n = "+n,left-38,y+4);
            label(g,Text.summaryNumber(PhotoelectricEffect.ev(HydrogenTransition.levelEnergy(n)))+" eV",right-57,y-5);
        }
        if(m.initial()!=m.target()){
            double y1=levelY(m.initial(),top,bottom),y2=levelY(m.target(),top,bottom),x=(left+right)/2;
            LightExperiment.ray(g,x,y1,x,y2,m.emission()?Color.web("#b65a3d"):Color.web("#246b99"));
        }
        double x=.57*w,width=.30*w,y=.28*h,height=.085*h;
        label(g,Text.get("spectrum.continuous"),x,y-10);
        for(int i=0;i<240;i++){
            g.setFill(SpectralColor.at(380+400*i/239.0));g.fillRect(x+width*i/240,y,width/240+1,height);
        }
        double lineY=y+.19*h;
        label(g,Text.get("spectrum.balmer"),x,lineY-10);
        g.setFill(Color.web("#24303b"));g.fillRect(x,lineY,width,height);
        for(int n=3;n<=6;n++){
            double nm=new HydrogenTransition(n,2).wavelength().orElseThrow()*1e9;
            g.setStroke(SpectralColor.at(nm));g.setLineWidth(3);double xx=x+width*(nm-380)/400;g.strokeLine(xx,lineY,xx,lineY+height);
        }
        double selectedY=lineY+.19*h;
        label(g,Text.get("spectrum.selected"),x,selectedY-10);
        g.setFill(m.emission()?Color.web("#24303b"):Color.web("#e4e9ec"));g.fillRect(x,selectedY,width,height);
        m.wavelength().ifPresent(wavelength->{
            double nm=wavelength*1e9;
            String region=Text.get(nm<380?"photoelectric.uv":nm>780?"photoelectric.ir":"photoelectric.visible");
            if(nm>=380&&nm<=780){
                if(!m.emission())for(int i=0;i<240;i++){g.setFill(SpectralColor.at(380+400*i/239.0));g.fillRect(x+width*i/240,selectedY,width/240+1,height);}
                g.setStroke(m.emission()?SpectralColor.at(nm):Color.BLACK);g.setLineWidth(4);double xx=x+width*(nm-380)/400;g.strokeLine(xx,selectedY,xx,selectedY+height);
            }
            label(g,region+" · "+Text.summaryNumber(nm)+" nm",x,selectedY+height+18);
        });
        label(g,Text.get("spectrum.scale"),x,.20*h);
        label(g,Text.get("spectrum.schematic"),.13*w,.83*h);
    }
    private static double levelY(int n,double top,double bottom){return bottom-(bottom-top)*(n-1)/5.0;}
}
