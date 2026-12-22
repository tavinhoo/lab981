package com.lab981.ui;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

/** Shared controls and readouts for immediate, non-playback interactions. */
public final class StaticWorkbench {
    public record Value(String key, double value, String unit) {}
    public record Sprite(String asset, double x, double y, double width, double height) {}
    @FunctionalInterface public interface Drawing { void draw(GraphicsContext graphics, double width, double height); }
    public record Result(List<Value> focus, List<Value> details, String status, List<Sprite> sprites,
                         Drawing drawing, double answer, String explanation) {}

    private final String prefix;
    private final String background;
    private final List<MotionWorkbench.Parameter> parameters;
    private final List<MotionWorkbench.ChoiceParameter> choiceParameters;
    private final Function<Map<String, Double>, Result> factory;
    private final Map<String, Double> values = new LinkedHashMap<>();
    private final Map<String, Controls.NumberField> fields = new LinkedHashMap<>();
    private final Map<String, ComboBox<MotionWorkbench.Choice>> choices = new LinkedHashMap<>();
    private boolean resetting;
    private final Diagram diagram = new Diagram();
    private final VBox highlights = new VBox(6);
    private final VBox details = new VBox(6);
    private final Label feedback = Controls.label("", "feedback");
    private final Controls.NumberField prediction = new Controls.NumberField("motion.answer", "action.check",
            BigDecimal.valueOf(-1e12), BigDecimal.valueOf(1e12), this::check);
    private Result result;

    public StaticWorkbench(String prefix, String background, List<MotionWorkbench.Parameter> parameters,
                           Function<Map<String, Double>, Result> factory) {
        this(prefix,background,parameters,List.of(),factory);
    }

    public StaticWorkbench(String prefix, String background, List<MotionWorkbench.Parameter> parameters,
                           List<MotionWorkbench.ChoiceParameter> choiceParameters, Function<Map<String, Double>, Result> factory) {
        this.prefix = prefix;
        this.background = background;
        this.parameters = parameters;
        this.choiceParameters = choiceParameters;
        this.factory = factory;
    }

    public Node view() {
        VBox tools = new VBox(12, highlights, ReadingPanel.details("readings.details", details),
                Controls.label(Text.get("tools.settings"), "section-title"));
        for (var parameter : choiceParameters) {
            var choice = new ComboBox<MotionWorkbench.Choice>();
            choice.getItems().setAll(parameter.choices());
            choice.setMaxWidth(Double.MAX_VALUE);
            choice.setOnAction(event -> {
                if (!resetting && choice.getValue()!=null) update(parameter.key(),choice.getValue().value());
            });
            choices.put(parameter.key(),choice);
            tools.getChildren().addAll(Controls.label(Text.get(parameter.key()),"field-label"),choice);
        }
        for (var parameter : parameters) {
            var field = new Controls.NumberField(parameter.key(), "action.apply",
                    BigDecimal.valueOf(parameter.min()), BigDecimal.valueOf(parameter.max()), value -> update(parameter.key(),value.doubleValue()));
            fields.put(parameter.key(), field);
            tools.getChildren().add(field);
        }
        tools.getChildren().addAll(Controls.button("action.reset", "secondary", this::reset),
                Controls.label(Text.get("tools.predict"), "section-title"),
                Controls.label(Text.get(prefix + ".challenge"), "challenge"), prediction, feedback,
                Controls.label(Text.get("tools.explain"), "section-title"),
                Controls.label(Text.get(prefix + ".explain"), "muted"),
                ReadingPanel.details("readings.assumptions", Controls.label(Text.get(prefix + ".assumptions"), "muted")));
        diagram.backdrop.setImage(Text.image(background));
        reset();
        return new Bench(prefix, diagram, tools);
    }

    private void reset() {
        values.clear();
        resetting=true;
        for(var parameter:choiceParameters) {
            var choice=parameter.choices().getFirst();
            values.put(parameter.key(),choice.value());
            choices.get(parameter.key()).setValue(choice);
        }
        resetting=false;
        for (var parameter : parameters) {
            values.put(parameter.key(), parameter.initial());
            fields.get(parameter.key()).setValue(BigDecimal.valueOf(parameter.initial()));
        }
        show(factory.apply(Map.copyOf(values)));
    }

    private void update(String key,double value) {
        var next = new LinkedHashMap<>(values);
        next.put(key,value);
        Result candidate = factory.apply(Map.copyOf(next));
        values.put(key,value);
        show(candidate);
    }

    private void show(Result next) {
        result = next;
        VBox[] tiles = next.focus().stream().map(value -> ReadingPanel.tile(value.key(),
                Controls.label(format(value), "reading"))).toArray(VBox[]::new);
        highlights.getChildren().setAll(Controls.label(Text.get("readings.focus"), "section-title"),
                ReadingPanel.highlights(tiles), Controls.label(next.status(), "reading-status"));
        var table = ReadingPanel.table();
        int row = 0;
        for (Value value : next.details()) ReadingPanel.row(table, row++, value.key(),
                Controls.label(format(value), "reading-detail-value"));
        details.getChildren().setAll(table);
        diagram.setResult(next);
        prediction.clear();
        prediction.setDisable(!Double.isFinite(next.answer()));
        feedback.setText("");
    }

    private static String format(Value value) {
        return Text.number(value.value()) + " " + value.unit();
    }

    private void check(BigDecimal number) {
        boolean correct = Math.abs(number.doubleValue() - result.answer()) <= Math.max(1e-9, Math.abs(result.answer()) * 0.005);
        feedback.setText(Text.get(correct ? "motion.correct" : "motion.incorrect", Text.number(result.answer()), result.explanation()));
    }

    private static final class Diagram extends Pane {
        private final ImageView backdrop = new ImageView();
        private final Canvas canvas = new Canvas();
        private final java.util.ArrayList<ImageView> objects = new java.util.ArrayList<>();
        private Result state;

        Diagram() {
            setMinSize(400, 340);
            setPrefSize(760, 560);
            getChildren().addAll(backdrop, canvas);
        }

        void setResult(Result state) {
            this.state = state;
            getChildren().removeAll(objects);
            objects.clear();
            for (Sprite sprite : state.sprites()) {
                ImageView view = new ImageView(Text.image(sprite.asset()));
                view.setPreserveRatio(true);
                objects.add(view);
                getChildren().add(view);
            }
            canvas.toFront();
            requestLayout();
        }

        @Override protected void layoutChildren() {
            double w = getWidth(), h = getHeight();
            backdrop.setFitWidth(w); backdrop.setFitHeight(h);
            canvas.setWidth(w); canvas.setHeight(h);
            if (state == null) return;
            for (int i = 0; i < objects.size(); i++) {
                Sprite sprite = state.sprites().get(i);
                ImageView view = objects.get(i);
                view.setFitWidth(sprite.width() * w);
                view.setFitHeight(sprite.height() * h);
                view.relocate(sprite.x() * w - view.getBoundsInLocal().getWidth() / 2,
                        sprite.y() * h - view.getBoundsInLocal().getHeight() / 2);
            }
            GraphicsContext g = canvas.getGraphicsContext2D();
            g.clearRect(0, 0, w, h);
            state.drawing().draw(g, w, h);
        }
    }
}
