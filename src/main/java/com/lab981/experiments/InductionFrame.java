package com.lab981.experiments;

import com.lab981.model.Induction;
import com.lab981.ui.Text;

/** A sample from the same Java model and selected instant used by the 2D chart. */
record InductionFrame(long sequence, double time, double position, double angle, boolean closed,
                      double flux, double emf, double current, int sense, boolean editable,
                      double extent, double speed, double area, double turns, double peakField) {
    static InductionFrame sample(long sequence, Induction model, double time, double end, boolean playing) {
        return new InductionFrame(sequence, time, model.position(time), Math.toDegrees(model.angle()),
                model.closed(), model.flux(time), model.emf(time), model.current(time), sense(model, time),
                !playing && time == 0, Math.max(1, Math.abs(model.position(end))),
                model.speed(), model.area(), model.turns(), model.peakField());
    }

    static int sense(Induction model, double time) {
        double current = model.current(time);
        return Math.abs(current) < 1e-12 ? 0 : current > 0 ? 1 : -1;
    }

    static String status(Induction model, double time) {
        if (!model.closed()) return "induction.openStatus";
        return switch (sense(model, time)) {
            case 1 -> "induction.ccw";
            case -1 -> "induction.cw";
            default -> "induction.zero";
        };
    }

    String encode(String result) {
        return String.join("\t", "S", "1", Long.toString(sequence), Double.toString(time),
                Double.toString(position), Double.toString(angle), closed ? "1" : "0",
                Double.toString(flux), Double.toString(emf), Double.toString(current),
                Integer.toString(sense), editable ? "1" : "0", Double.toString(extent),
                Double.toString(speed), Double.toString(area), Double.toString(turns),
                Double.toString(peakField), result,
                "t = " + Text.summaryNumber(time) + " s      x = " + Text.number(position) + " m      v = "
                        + Text.number(speed) + " m/s      θ = " + Text.number(angle) + "°",
                "Φ = " + Text.number(flux*1000) + " mWb      ε = " + Text.number(emf) + " V      I = "
                        + Text.number(current) + " A",
                Text.get(!closed ? "induction.openStatus" : sense == 0 ? "induction.zero"
                        : sense > 0 ? "induction.ccw" : "induction.cw"));
    }
}
