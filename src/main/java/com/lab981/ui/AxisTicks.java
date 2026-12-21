package com.lab981.ui;

import java.util.ArrayList;
import java.util.List;

/** Stable, rounded scale divisions that do not label a model's extrema as measurements. */
final class AxisTicks {
    private AxisTicks() {}

    static double step(double extent, int divisions) {
        double raw = Math.max(Double.MIN_VALUE, extent / divisions);
        double power = Math.max(Double.MIN_VALUE, Math.pow(10, Math.floor(Math.log10(raw))));
        double ratio = raw / power;
        return (ratio <= 1 ? 1 : ratio <= 2 ? 2 : ratio <= 5 ? 5 : 10) * power;
    }

    static List<Double> values(double min, double max, double step) {
        List<Double> ticks = new ArrayList<>();
        double first = Math.ceil(min / step);
        for (int i = 0; i < 12; i++) {
            double tick = (first + i) * step;
            if (tick > max) break;
            if (tick >= min) ticks.add(tick);
        }
        return ticks;
    }
}
