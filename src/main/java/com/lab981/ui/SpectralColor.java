package com.lab981.ui;

import javafx.scene.paint.Color;

/** Approximate display hues for visible wavelengths; numerical readings remain authoritative. */
public final class SpectralColor {
    private static final double[] WAVELENGTHS={380,450,495,530,570,590,620,780};
    private static final double[] HUES={285,240,185,120,60,35,0,0};
    private SpectralColor(){}
    public static Color at(double nanometers){
        if(nanometers<380)return Color.web("#7953a1");
        if(nanometers>780)return Color.web("#ad654f");
        for(int i=1;i<WAVELENGTHS.length;i++){
            if(nanometers<=WAVELENGTHS[i]){
                double fraction=(nanometers-WAVELENGTHS[i-1])/(WAVELENGTHS[i]-WAVELENGTHS[i-1]);
                return Color.hsb(HUES[i-1]+fraction*(HUES[i]-HUES[i-1]),.85,.92);
            }
        }
        return Color.RED;
    }
}
