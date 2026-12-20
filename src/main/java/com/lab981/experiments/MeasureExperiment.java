package com.lab981.experiments;

import java.math.BigDecimal;
import com.lab981.model.MeasureModel;
import com.lab981.model.Measurement;
import com.lab981.model.Unit;
import com.lab981.ui.Bench;
import com.lab981.ui.Controls;
import com.lab981.ui.CourtView;
import com.lab981.ui.ReadingPanel;
import com.lab981.ui.Text;
import com.lab981.ui.RulerComparison;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public final class MeasureExperiment {
    private final MeasureModel model = new MeasureModel();
    private final MeasureCourt court = new MeasureCourt();
    private final Label main = Controls.label("", "reading");
    private final Label conversions = Controls.label("", "muted");
    private final Label feedback = Controls.label("", "feedback");
    private final RulerComparison rulers = new RulerComparison();
    private final Label precision = Controls.label("", "muted");
    private final Label timeReading = Controls.label("", "muted");
    private final Label magnitude = Controls.label("", "muted");
    private final Controls.NumberField duration = new Controls.NumberField("measure.time", "action.apply",
            BigDecimal.ZERO, BigDecimal.valueOf(3600), this::showTime);
    private final ComboBox<Unit> unit = new ComboBox<>();
    private final Controls.NumberField first = new Controls.NumberField("measure.first", "action.apply",
            MeasureModel.MIN, MeasureModel.MAX, value -> { model.setFirst(value); refresh(); });
    private final Controls.NumberField second = new Controls.NumberField("measure.second", "action.apply",
            MeasureModel.MIN, MeasureModel.MAX, value -> { model.setSecond(value); refresh(); });
    private final Controls.NumberField prediction = new Controls.NumberField("measure.answer", "action.check",
            BigDecimal.ZERO, new BigDecimal("1000000"), this::check);

    public Node view() {
        unit.getItems().setAll(Unit.values());
        unit.setValue(Unit.METERS);
        unit.setMaxWidth(Double.MAX_VALUE);
        unit.setOnAction(event -> readings());
        VBox tools = new VBox(14,
                Controls.label(Text.get("readings.focus"), "section-title"),
                ReadingPanel.tile("measure.reading", main),
                ReadingPanel.details("readings.conversions", new VBox(8, conversions, magnitude)),
                Controls.label(Text.get("tools.settings"), "section-title"),
                first, second, Controls.label(Text.get("measure.unit"), "field-label"), unit,
                Controls.label(Text.get("measure.resolution"), "section-title"), rulers, precision,
                Controls.label(Text.get("measure.resolutionExplanation"), "muted"),
                Controls.label(Text.get("measure.timeTopic"), "section-title"), duration, timeReading,
                Controls.button("action.reset", "secondary", this::reset),
                Controls.label(Text.get("tools.predict"), "section-title"),
                Controls.label(Text.get("measure.challenge"), "challenge"), prediction, feedback,
                Controls.label(Text.get("tools.explain"), "section-title"),
                Controls.label(Text.get("measure.explain"), "muted"));
        showTime(BigDecimal.valueOf(2.5));
        duration.setValue(BigDecimal.valueOf(2.5));
        refresh();
        return new Bench("measure", court, tools);
    }

    private void check(BigDecimal value) {
        model.setFirst(BigDecimal.ONE);
        model.setSecond(new BigDecimal("3.5"));
        unit.setValue(Unit.CENTIMETERS);
        refresh();
        feedback.setText(Text.get(value.compareTo(new BigDecimal("250")) == 0
                ? "measure.correct" : "measure.incorrect"));
    }

    private void reset() {
        model.reset();
        unit.setValue(Unit.METERS);
        prediction.clear();
        duration.setValue(BigDecimal.valueOf(2.5));
        showTime(BigDecimal.valueOf(2.5));
        feedback.setText("");
        refresh();
    }

    private void refresh() {
        feedback.setText("");
        first.setValue(model.first());
        second.setValue(model.second());
        readings();
        court.redraw();
    }

    private void readings() {
        if (unit.getValue() == null) return;
        BigDecimal distance = model.distance();
        main.setText(Text.number(unit.getValue().convert(distance)) + " " + unit.getValue());
        conversions.setText(Text.number(distance) + " " + Unit.METERS + "\n"
                + Text.number(Unit.CENTIMETERS.convert(distance)) + " " + Unit.CENTIMETERS + "\n"
                + Text.number(Unit.MILLIMETERS.convert(distance)) + " " + Unit.MILLIMETERS);
        if (distance.signum() == 0) {
            magnitude.setText(Text.get("measure.zeroMagnitude"));
        } else {
            BigDecimal normalized = distance.stripTrailingZeros();
            int exponent = normalized.precision() - normalized.scale() - 1;
            magnitude.setText(Text.get("measure.magnitude", Text.number(normalized.scaleByPowerOfTen(-exponent)),
                    Integer.toString(exponent), Integer.toString(Measurement.orderOfMagnitude(distance))));
        }
        rulers.setLength(distance);
        precision.setText(Text.get("measure.rulerReading",
                Text.number(Measurement.reading(distance, new BigDecimal("0.1"))),
                Text.number(Measurement.uncertainty(new BigDecimal("0.1"))),
                Text.number(Measurement.reading(distance, new BigDecimal("0.01"))),
                Text.number(Measurement.uncertainty(new BigDecimal("0.01")))));
    }

    private void showTime(BigDecimal seconds) {
        timeReading.setText(Text.get("measure.timeReading", Text.number(seconds),
                Text.number(Measurement.secondsToMilliseconds(seconds)),
                Text.number(seconds.divide(BigDecimal.valueOf(60), java.math.MathContext.DECIMAL64))));
    }

    private final class MeasureCourt extends CourtView {
        private final ImageView markerA = marker("marker-blue.png", true);
        private final ImageView markerB = marker("marker-orange.png", false);

        private MeasureCourt() {
            super(0, 10);
            addObject(markerA);
            addObject(markerB);
        }

        private ImageView marker(String image, boolean isFirst) {
            ImageView view = new ImageView(Text.image(image));
            view.setFitHeight(42);
            view.setFitWidth(42);
            view.setPreserveRatio(true);
            view.setCursor(javafx.scene.Cursor.H_RESIZE);
            view.setOnMouseDragged(event -> {
                BigDecimal value = position(sceneToLocal(event.getSceneX(), event.getSceneY()).getX());
                if (isFirst) model.setFirst(value);
                else model.setSecond(value);
                refresh();
            });
            return view;
        }

        @Override
        protected void drawState(GraphicsContext g) {
            double a = x(model.first());
            double b = x(model.second());
            double y = trackY();
            g.setStroke(BLUE);
            g.setLineWidth(5);
            g.strokeLine(a, y, b, y);
            g.setFill(BLUE);
            g.fillOval(a - 4, y - 4, 8, 8);
            g.setFill(TERRACOTTA);
            g.fillOval(b - 4, y - 4, 8, 8);
            markerA.relocate(a - markerA.getBoundsInLocal().getWidth() / 2, y - 84);
            markerB.relocate(b - markerB.getBoundsInLocal().getWidth() / 2, y - 43);
            g.setStroke(BLUE);
            g.setLineWidth(1);
            g.strokeLine(a, y - 42, a, y);
            g.setFill(BLUE);
            g.fillText(Text.get("track.markerA"), a + 22, y - 55);
            g.setFill(TERRACOTTA);
            g.fillText(Text.get("track.markerB"), b + 22, y - 15);
        }
    }
}
