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
    private double axisDuration;
    private double min;
    private double max;
    private double time;
    private boolean shadeArea;
    // Review charts are illustrative, without a playback timeline.
    private TrajectoryDisplay display = TrajectoryDisplay.STATIC;

    public MotionGraph() {
        setMinHeight(155);
        setPrefHeight(205);
        getStyleClass().add("graph");
        getChildren().addAll(graph, cursor);
    }

    public void configure(Chart chart, double duration) {
        this.duration = duration;
        time = 0;
        this.shadeArea = chart.shadeArea();
        plots = chart.series().stream().map(series -> new Plot(series, Samples.evaluate(duration, series.values()))).toList();
        min = Math.min(0, plots.stream().flatMap(plot -> plot.points().stream()).mapToDouble(Samples.Point::value).min().orElse(0));
        max = Math.max(0, plots.stream().flatMap(plot -> plot.points().stream()).mapToDouble(Samples.Point::value).max().orElse(0));
        if (min == max) { min = -1; max = 1; }
        double yStep = AxisTicks.step(max - min, 4);
        min = Math.floor(min / yStep) * yStep;
        max = Math.ceil(max / yStep) * yStep;
        double timeStep = AxisTicks.step(duration, 4);
        axisDuration = duration == 0 ? 1 : Math.ceil(duration / timeStep) * timeStep;
        drawGraph();
        drawCursor();
    }

    public void setTime(double time) {
        this.time = time;
        drawCursor();
    }

    public void setDisplay(TrajectoryDisplay display) {
        this.display = display;
        drawGraph();
        drawCursor();
    }

    @Override protected void layoutChildren() {
        graph.setWidth(getWidth()); graph.setHeight(getHeight());
        cursor.setWidth(getWidth()); cursor.setHeight(getHeight());
        drawGraph();
        drawCursor();
    }

    private double x(double time) {
        return 62 + (getWidth() - 80) * (time / axisDuration);
    }

    private double y(double value) {
        return 28 + (getHeight() - 62) * (max - value) / (max - min);
    }

    private void drawGraph() {
        if (getWidth() < 100 || getHeight() < 100 || plots.isEmpty()) return;
        GraphicsContext g = graph.getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        g.setLineWidth(1);
        g.setStroke(Color.web("#dce6eb"));
        g.setFill(Color.web("#526b79"));
        for (double value : AxisTicks.values(min, max, AxisTicks.step(max - min, 4))) {
            g.strokeLine(x(0), y(value), x(axisDuration), y(value));
            g.fillText(Text.axis(value), 6, y(value) + 4);
        }
        for (double t : AxisTicks.values(0, axisDuration, AxisTicks.step(axisDuration, 4))) {
            g.fillText(Text.axis(t), x(t) - (t == axisDuration ? 23 : 7), getHeight() - 12);
        }
        g.fillText(Text.get("motion.timeAxis"), getWidth() - 90, getHeight() - 2);
        g.setStroke(Color.web("#8299a5"));
        g.strokeLine(x(0), y(0), x(axisDuration), y(0));
        double legendX = 62;
        for (Plot plot : plots) {
            g.setStroke(plot.series().color());
            g.setFill(plot.series().color());
            g.fillText(plot.series().label(), legendX, 16);
            legendX += Math.max(95, plot.series().label().length() * 7);
            if (display == TrajectoryDisplay.STATIC) drawSeries(g, plot, plot.points());
        }
    }

    private void drawSeries(GraphicsContext g, Plot plot, List<Samples.Point> points) {
        if (points.isEmpty()) return;
        g.setStroke(plot.series().color());
        if (shadeArea && points.size() > 1) {
            Color color = plot.series().color();
            g.setFill(new Color(color.getRed(), color.getGreen(), color.getBlue(), 0.18));
            g.beginPath();
            g.moveTo(x(0), y(0));
            for (Samples.Point point : points) g.lineTo(x(point.time()), y(point.value()));
            g.lineTo(x(points.getLast().time()), y(0));
            g.closePath();
            g.fill();
        }
        g.setLineWidth(2);
        g.beginPath();
        Samples.Point first = points.getFirst();
        g.moveTo(x(first.time()), y(first.value()));
        for (int i = 1; i < points.size(); i++) {
            Samples.Point point = points.get(i);
            g.lineTo(x(point.time()), y(point.value()));
        }
        g.stroke();
    }

    private void drawCursor() {
        if (getWidth() < 100 || getHeight() < 100 || plots.isEmpty()) return;
        GraphicsContext g = cursor.getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        if (display == TrajectoryDisplay.ANIMATED) {
            for (Plot plot : plots) {
                drawSeries(g, plot, Samples.prefix(plot.points(), duration, time,
                        t -> new Samples.Point(t, plot.series().values().applyAsDouble(t))));
            }
        }
        g.setStroke(Color.web("#b65a3d"));
        g.setLineWidth(1);
        g.strokeLine(x(time), 28, x(time), getHeight() - 34);
        for (Plot plot : plots) {
            g.setFill(plot.series().color());
            g.fillOval(x(time) - 4, y(plot.series().values().applyAsDouble(time)) - 4, 8, 8);
        }
    }
}
