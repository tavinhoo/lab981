package com.lab981.ui;

import com.lab981.model.Samples;
import java.util.List;
import java.util.function.DoubleUnaryOperator;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

public final class MotionGraph extends Pane {
    public record Series(String label, DoubleUnaryOperator values, Color color) {}
    public record Chart(String label, List<Series> series, boolean shadeArea) {
        public Chart(String label, List<Series> series) { this(label, series, false); }
        @Override public String toString() { return label; }
    }
    private record Plot(Series series, List<Samples.Point> points) {}
    private final Canvas graph = new Canvas();
    private final Canvas cursor = new Canvas();
    private List<Plot> plots = List.of();
    private double duration;
    private double min;
    private double max;
    private double time;
    private boolean shadeArea;

    public MotionGraph() {
        setMinHeight(155);
        setPrefHeight(205);
        getStyleClass().add("graph");
        getChildren().addAll(graph, cursor);
    }

    public void configure(Chart chart, double duration) {
        this.duration = duration;
        this.shadeArea = chart.shadeArea();
        plots = chart.series().stream().map(series -> new Plot(series, Samples.evaluate(duration, series.values()))).toList();
        min = Math.min(0, plots.stream().flatMap(plot -> plot.points().stream()).mapToDouble(Samples.Point::value).min().orElse(0));
        max = Math.max(0, plots.stream().flatMap(plot -> plot.points().stream()).mapToDouble(Samples.Point::value).max().orElse(0));
        if (min == max) { min = -1; max = 1; }
        drawGraph();
        drawCursor();
    }

    public void setTime(double time) {
        this.time = time;
        drawCursor();
    }

    @Override protected void layoutChildren() {
        graph.setWidth(getWidth()); graph.setHeight(getHeight());
        cursor.setWidth(getWidth()); cursor.setHeight(getHeight());
        drawGraph();
        drawCursor();
    }

    private double x(double time) {
        return 62 + (getWidth() - 80) * (duration == 0 ? 0 : time / duration);
    }

    private double y(double value) {
        return 28 + (getHeight() - 62) * (max - value) / (max - min);
    }

    private void drawGraph() {
        if (getWidth() < 100 || getHeight() < 100 || plots.isEmpty()) return;
        GraphicsContext g = graph.getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        g.setStroke(Color.web("#dce6eb"));
        g.setFill(Color.web("#526b79"));
        for (int i = 0; i <= 4; i++) {
            double value = min + (max - min) * i / 4;
            g.strokeLine(x(0), y(value), x(duration), y(value));
            g.fillText(Text.axis(value), 6, y(value) + 4);
            double t = duration * i / 4;
            g.fillText(Text.axis(t), x(t) - (i == 4 ? 23 : 7), getHeight() - 12);
        }
        g.fillText(Text.get("motion.timeAxis"), getWidth() - 90, getHeight() - 2);
        g.setStroke(Color.web("#8299a5"));
        g.strokeLine(x(0), y(0), x(duration), y(0));
        double legendX = 62;
        for (Plot plot : plots) {
            g.setStroke(plot.series().color());
            g.setFill(plot.series().color());
            g.fillText(plot.series().label(), legendX, 16);
            legendX += Math.max(95, plot.series().label().length() * 7);
            if (shadeArea && duration > 0) {
                Color color = plot.series().color();
                g.setFill(new Color(color.getRed(), color.getGreen(), color.getBlue(), 0.18));
                g.beginPath();
                g.moveTo(x(0), y(0));
                for (Samples.Point point : plot.points()) g.lineTo(x(point.time()), y(point.value()));
                g.lineTo(x(duration), y(0));
                g.closePath();
                g.fill();
            }
            g.setLineWidth(2);
            g.beginPath();
            boolean first = true;
            for (Samples.Point point : plot.points()) {
                if (first) { g.moveTo(x(point.time()), y(point.value())); first = false; }
                else g.lineTo(x(point.time()), y(point.value()));
            }
            g.stroke();
        }
    }

    private void drawCursor() {
        if (getWidth() < 100 || getHeight() < 100 || plots.isEmpty()) return;
        GraphicsContext g = cursor.getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        g.setStroke(Color.web("#b65a3d"));
        g.strokeLine(x(time), 28, x(time), getHeight() - 34);
        for (Plot plot : plots) {
            g.setFill(plot.series().color());
            g.fillOval(x(time) - 4, y(plot.series().values().applyAsDouble(time)) - 4, 8, 8);
        }
    }
}
