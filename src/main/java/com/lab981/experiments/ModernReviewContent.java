package com.lab981.experiments;

import com.lab981.model.DecaySample;
import com.lab981.model.HydrogenTransition;
import com.lab981.model.ModernReviewSession.Question;
import com.lab981.model.PhotoelectricEffect;
import com.lab981.model.RelativisticClock;
import com.lab981.ui.Text;

final class ModernReviewContent {
    private ModernReviewContent(){}
    private static PhotoelectricEffect photo(double energy,double irradiance){
        return new PhotoelectricEffect(PhotoelectricEffect.joules(energy)/PhotoelectricEffect.H,irradiance,PhotoelectricEffect.joules(2));
    }
    static String explanation(Question question){
        String key="modernReview."+question.key()+".explain";
        return switch(question){
            case THRESHOLD -> Text.get(key,Text.number(photo(1.5,10).emissionFlux()));
            case INTENSITY -> {
                var a=photo(3,2);var b=photo(3,4);
                yield Text.get(key,Text.number(PhotoelectricEffect.ev(b.maxKineticEnergy())),Text.number(b.emissionFlux()/a.emissionFlux()));
            }
            case FLUX -> Text.get(key,Text.number(photo(3,2).photonFlux()/photo(1.5,2).photonFlux()));
            case SPECTRUM -> {
                var transition=new HydrogenTransition(3,2);
                yield Text.get(key,Text.summaryNumber(PhotoelectricEffect.ev(transition.photonEnergy())),Text.summaryNumber(transition.wavelength().orElseThrow()*1e9));
            }
            case ABSORPTION -> Text.get(key,Text.number(new HydrogenTransition(2,3).photonEnergy()/new HydrogenTransition(3,2).photonEnergy()));
            case CLOCK -> Text.get(key,Text.number(new RelativisticClock(.6*PhotoelectricEffect.C,8).frameInterval()));
            case DECAY -> Text.get(key,Text.number(new DecaySample(100,5,981).expected(10)));
            case RANDOM -> {
                var sample=new DecaySample(100,5,981);
                yield Text.get(key,Text.number(sample.expected(5)),Text.number(sample.observed(5)));
            }
        };
    }
}
