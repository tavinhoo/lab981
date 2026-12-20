package com.lab981.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import com.lab981.model.Measurement;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/** Equal magnification for two instruments measuring the same interval. */
public final class RulerComparison extends Region {
    private final Canvas canvas = new Canvas();
    private BigDecimal length = BigDecimal.ZERO;
    private static final BigDecimal COARSE = new BigDecimal("0.1");
    private static final BigDecimal FINE = new BigDecimal("0.01");
    private static final BigDecimal SPAN = new BigDecimal("0.3");

    public RulerComparison() {
        setMinHeight(115);
        setPrefHeight(115);
        setMaxHeight(115);
        getChildren().add(canvas);
    }

    public void setLength(BigDecimal length) {
        this.length = length;
        draw();
    }

    @Override protected void layoutChildren() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        draw();
    }

    private void draw() {
        if (getWidth() < 100 || getHeight() < 100) return;
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        BigDecimal base = length.divide(COARSE, 0, RoundingMode.FLOOR).multiply(COARSE)
                .subtract(COARSE).max(BigDecimal.ZERO).min(new BigDecimal("9.7"));
        ruler(g, base, COARSE, 25, "measure.coarse");
        ruler(g, base, FINE, 78, "measure.fine");
    }

    private void ruler(GraphicsContext g, BigDecimal base, BigDecimal resolution, double y, String title) {
        int divisions = SPAN.divide(resolution).intValueExact();
        g.setFill(Color.web("#526b79"));
        g.fillText(Text.get(title), 8, y - 10);
        g.setStroke(Color.web("#8396a1"));
        g.setLineWidth(1);
        g.strokeLine(12, y, getWidth() - 12, y);
        for (int i = 0; i <= divisions; i++) {
            BigDecimal tick = base.add(resolution.multiply(BigDecimal.valueOf(i)));
            double x = x(base, tick);
            g.strokeLine(x, y - 4, x, y + 5);
            if (i == 0 || i == divisions) g.fillText(Text.number(tick), i == 0 ? x : x - 25, y + 17);
        }
        double reading = x(base, Measurement.reading(length, resolution));
        g.setFill(Color.web("#b65a3d"));
        g.fillOval(reading - 4, y - 4, 8, 8);
        double actual = x(base, length);
        g.setStroke(Color.web("#246b99"));
        g.setLineWidth(2);
        g.strokeLine(actual, y - 7, actual, y + 8);
    }

    private double x(BigDecimal base, BigDecimal value) {
        return 12 + (getWidth() - 24) * value.subtract(base).divide(SPAN, java.math.MathContext.DECIMAL64).doubleValue();
    }
}
