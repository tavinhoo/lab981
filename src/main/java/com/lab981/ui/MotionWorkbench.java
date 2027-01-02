package com.lab981.ui;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleFunction;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Function;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public final class MotionWorkbench {
    public static final Color BLUE = Color.web("#246b99");
    public static final Color ORANGE = Color.web("#b65a3d");
    public static final Color GREEN = Color.web("#508263");

    public record Parameter(String key, double initial, double min, double max) {}
    public record Choice(String label, double value) {
        @Override public String toString() { return Text.get(label); }
    }
    public record ChoiceParameter(String key, List<Choice> choices) {}
    public record Milestone(String label, double time) {}
    public record Reading(String key, DoubleFunction<String> full, DoubleFunction<String> compact, Reading observed) {
        public Reading(String key, DoubleFunction<String> full, DoubleFunction<String> compact) {
            this(key, full, compact, null);
        }
    }
    public record ReadingGroup(String title, List<Reading> readings) {}
    public record Readouts(List<Reading> focus, List<ReadingGroup> detail, DoubleFunction<String> status) {
        public Readouts(List<Reading> focus, List<ReadingGroup> detail) {
            this(focus, detail, time -> "");
        }
    }

    private record ReadingLabel(Label label, DoubleFunction<String> format) {
        void update(double time) {
            String value = format.apply(time);
            if (!label.getText().equals(value)) label.setText(value);
        }
    }

    public record Run(double end, boolean plane, List<MotionScene.Body> bodies, List<MotionGraph.Chart> charts,
                      Readouts readings, double answer, String explanation, List<Milestone> milestones,
                      MotionScene.FrameDrawing frameDrawing) {
        public Run(double end, boolean plane, List<MotionScene.Body> bodies, List<MotionGraph.Chart> charts,
                   Readouts readings, double answer, String explanation, List<Milestone> milestones) {
            this(end,plane,bodies,charts,readings,answer,explanation,milestones,null);
        }
        public Run(double end, boolean plane, List<MotionScene.Body> bodies, List<MotionGraph.Chart> charts,
                   Readouts readings, double answer, String explanation) {
            this(end, plane, bodies, charts, readings, answer, explanation, List.of());
        }
    }

    private final String prefix;
    private final List<Parameter> parameters;
    private final Function<Map<String, Double>, Run> factory;
    private final List<ChoiceParameter> choiceParameters;
    private final Map<String, ComboBox<Choice>> choices = new LinkedHashMap<>();
    private final HBox milestoneBar = new HBox(8);
    private boolean resetting;
    private final Map<String, Double> values = new LinkedHashMap<>();
    private final Map<String, Controls.NumberField> fields = new LinkedHashMap<>();
    private final MotionScene scene = new MotionScene();
    private final MotionGraph graph = new MotionGraph();
    private final Slider time = new Slider();
    private final Label clock = Controls.label("", "motion-clock");
    private final VBox readingHighlights = new VBox(7);
    private final VBox readingDetails = new VBox(10);
    private final TitledPane detailPane = ReadingPanel.details("readings.details", readingDetails);
    private final List<ReadingLabel> focusLabels = new ArrayList<>();
    private final List<ReadingLabel> detailLabels = new ArrayList<>();
    private final Label feedback = Controls.label("", "feedback");
    private final ComboBox<MotionGraph.Chart> charts = new ComboBox<>();
    private final Button play = Controls.button("motion.play", "primary", this::togglePlay);
    private final Controls.NumberField prediction = new Controls.NumberField("motion.answer", "action.check",
            BigDecimal.valueOf(-1e12), BigDecimal.valueOf(1e12), this::check);
    private Run run;
    private TrajectoryDisplay display = TrajectoryDisplay.selected();
    private boolean playing;
    private double playbackRate = 1;
    private Node guidedActivity;
    public interface Companion {
        Node toolbar(java.util.function.BiPredicate<String, Double> edit);
        void render(Map<String, Double> settings, double selected, boolean playing);
        void close();
    }

    private Companion companion;

    public MotionWorkbench withCompanion(Companion companion) {
        this.companion = companion;
        return this;
    }
    private Runnable resetGuidedActivity = () -> {};
    private long previous;
    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) {
            if (previous != 0) {
                double next = Math.min(run.end(), time.getValue() + (now - previous) / 1e9 * playbackRate);
                time.setValue(next);
                if (next >= run.end()) pause();
            }
            previous = now;
        }
    };

    public MotionWorkbench(String prefix, List<Parameter> parameters, Function<Map<String, Double>, Run> factory) {
        this(prefix, parameters, List.of(), factory);
    }

    public MotionWorkbench(String prefix, List<Parameter> parameters, List<ChoiceParameter> choices,
                           Function<Map<String, Double>, Run> factory) {
        this.prefix = prefix;
        this.parameters = parameters;
        this.choiceParameters = choices;
        this.factory = factory;
    }

    public MotionWorkbench withTopDownCourt() {
        scene.useTopDownCourt();
        return this;
    }

    public MotionWorkbench withTopDownBackdrop(String asset) {
        scene.useTopDownBackdrop(asset);
        return this;
    }

    public MotionWorkbench withPlaybackRate(double rate) {
        if (!(rate > 0) || !Double.isFinite(rate)) throw new IllegalArgumentException("range");
        playbackRate = rate;
        return this;
    }

    public MotionWorkbench withSharedTrack() {
        scene.useSharedTrack();
        return this;
    }

    public MotionWorkbench withGuidedActivity(Node activity, Runnable resetActivity) {
        guidedActivity = activity;
        resetGuidedActivity = resetActivity;
        return this;
    }

    public Node view() {
        detailPane.expandedProperty().addListener((obs, before, expanded) -> {
            if (expanded) updateReadings(detailLabels, time.getValue());
        });
        VBox tools = new VBox(12, readingHighlights, detailPane,
                Controls.label(Text.get("tools.settings"), "section-title"));
        for (ChoiceParameter parameter : choiceParameters) {
            ComboBox<Choice> choice = new ComboBox<>();
            choice.getItems().setAll(parameter.choices());
            choice.setMaxWidth(Double.MAX_VALUE);
            Label choiceError = Controls.label("", "error");
            choiceError.visibleProperty().bind(choiceError.textProperty().isNotEmpty());
            choiceError.managedProperty().bind(choiceError.visibleProperty());
            choice.setOnAction(event -> {
                if (resetting || choice.getValue() == null) {
                    choiceError.setText("");
                    return;
                }
                try {
                    update(parameter.key(), choice.getValue().value());
                    choiceError.setText("");
                } catch (IllegalArgumentException ex) {
                    resetting = true;
                    choice.getSelectionModel().select(parameter.choices().stream()
                            .filter(option -> option.value() == values.get(parameter.key())).findFirst().orElseThrow());
                    resetting = false;
                    choiceError.setText(Text.get("error.number"));
                }
            });
            choices.put(parameter.key(), choice);
            tools.getChildren().addAll(Controls.label(Text.get(parameter.key()), "field-label"), choice, choiceError);
        }
        for (Parameter parameter : parameters) {
            Controls.NumberField field = new Controls.NumberField(parameter.key(), "action.apply",
                    BigDecimal.valueOf(parameter.min()), BigDecimal.valueOf(parameter.max()),
                    value -> update(parameter.key(), value.doubleValue()));
            fields.put(parameter.key(), field);
            tools.getChildren().add(field);
        }
        tools.getChildren().add(Controls.button("action.reset", "secondary", this::reset));
        if (guidedActivity != null) tools.getChildren().add(guidedActivity);
        tools.getChildren().addAll(
                Controls.label(Text.get("tools.predict"), "section-title"),
                Controls.label(Text.get(prefix + ".challenge"), "challenge"), prediction, feedback,
                Controls.label(Text.get("tools.explain"), "section-title"),
                Controls.label(Text.get(prefix + ".explain"), "muted"),
                ReadingPanel.details("readings.assumptions",
                        Controls.label(Text.get(prefix + ".assumptions"), "muted")));

        time.setMin(0);
        time.valueProperty().addListener((obs, oldValue, newValue) -> render(newValue.doubleValue()));
        charts.setMaxWidth(Double.MAX_VALUE);
        charts.setOnAction(event -> {
            if (run != null && charts.getValue() != null) {
                graph.configure(charts.getValue(), run.end());
                graph.setTime(time.getValue());
            }
        });
        scene.setDisplay(display);
        graph.setDisplay(display);
        clock.setMinWidth(175);
        clock.setPrefWidth(175);
        clock.setMaxWidth(175);
        HBox playback = new HBox(10, play, time, clock, TrajectoryDisplay.control(this::changeDisplay));
        playback.setPadding(new Insets(10, 0, 6, 0));
        HBox.setHgrow(time, Priority.ALWAYS);
        milestoneBar.managedProperty().bind(milestoneBar.visibleProperty());
        VBox work = new VBox(8, scene, playback, milestoneBar, charts, graph);
        if (companion != null) {
            work.getChildren().addFirst(companion.toolbar(this::editAtStart));
            javafx.event.EventHandler<javafx.stage.WindowEvent> close = event -> {
                pause();
                companion.close();
            };
            work.sceneProperty().addListener((obs, before, after) -> {
                if (before != null) {
                    if (before.getWindow() != null) before.getWindow().removeEventHandler(javafx.stage.WindowEvent.WINDOW_HIDDEN, close);
                    companion.close();
                }
                if (after != null && after.getWindow() != null) {
                    after.getWindow().addEventHandler(javafx.stage.WindowEvent.WINDOW_HIDDEN, close);
                }
            });
        }
        VBox.setVgrow(scene, Priority.ALWAYS);
        work.sceneProperty().addListener((obs, oldScene, newScene) -> { if (newScene == null) pause(); });
        reset();
        ScrollPane workspace = new ScrollPane(work);
        workspace.setFitToWidth(true);
        workspace.setFitToHeight(true);
        workspace.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        workspace.setMinWidth(400);
        workspace.setPrefWidth(760);
        workspace.getStyleClass().add("motion-workspace");
        return new Bench(prefix, workspace, tools);
    }

    private boolean editAtStart(String key, double value) {
        if (playing || time.getValue() != 0 || !Double.isFinite(value)) return false;
        for (Parameter parameter : parameters) {
            if (parameter.key().equals(key) && value >= parameter.min() && value <= parameter.max()) {
                update(key, value);
                fields.get(key).setValue(BigDecimal.valueOf(value));
                return true;
            }
        }
        return false;
    }

    private void update(String key, double value) {
        Map<String, Double> candidate = new LinkedHashMap<>(values);
        candidate.put(key, value);
        Run next = factory.apply(Map.copyOf(candidate));
        values.put(key, value);
        configure(next);
        prediction.clear();
        feedback.setText("");
    }

    private void changeDisplay(TrajectoryDisplay mode) {
        display = mode;
        scene.setDisplay(mode);
        graph.setDisplay(mode);
        render(time.getValue());
    }

    private void reset() {
        resetting = true;
        values.clear();
        for (ChoiceParameter parameter : choiceParameters) {
            Choice choice = parameter.choices().getFirst();
            values.put(parameter.key(), choice.value());
            choices.get(parameter.key()).setValue(choice);
        }
        resetting = false;
        for (Parameter parameter : parameters) {
            values.put(parameter.key(), parameter.initial());
            fields.get(parameter.key()).setValue(BigDecimal.valueOf(parameter.initial()));
        }
        configure(factory.apply(Map.copyOf(values)));
        prediction.clear();
        feedback.setText("");
        resetGuidedActivity.run();
    }

    private void configure(Run next) {
        pause();
        time.setValue(0);
        run = next;
        configureReadings(run.readings());
        time.setMax(run.end());
        milestoneBar.getChildren().setAll(run.milestones().stream().map(milestone ->
                Controls.button(milestone.label(), "secondary", () -> {
                    pause();
                    time.setValue(milestone.time());
                })).toList());
        milestoneBar.setVisible(!run.milestones().isEmpty());
        time.setDisable(run.end() == 0);
        play.setDisable(run.end() == 0);
        scene.setFrameDrawing(run.frameDrawing());
        scene.configure(run.bodies(), run.end(), run.plane());
        int selected = charts.getSelectionModel().getSelectedIndex();
        charts.getItems().setAll(run.charts());
        charts.getSelectionModel().select(Math.max(0, Math.min(selected, run.charts().size() - 1)));
        graph.configure(charts.getValue(), run.end());
        render(0);
    }

    private void render(double selected) {
        if (run == null) return;
        clock.setText(display == TrajectoryDisplay.ANIMATED && selected < run.end()
                ? Text.get("trajectory.elapsedClock", Text.number(selected))
                : Text.get("motion.clock", Text.number(selected), Text.number(run.end())));
        updateReadings(focusLabels, selected);
        if (detailPane.isExpanded()) updateReadings(detailLabels, selected);
        scene.setTime(selected);
        graph.setTime(selected);
        notifyCompanion();
    }

    private void notifyCompanion() {
        if (companion != null && run != null) companion.render(Map.copyOf(values), time.getValue(), playing);
    }

    private void configureReadings(Readouts readouts) {
        focusLabels.clear();
        detailLabels.clear();
        VBox[] tiles = readouts.focus().stream().map(reading -> {
            Label value = Controls.label("", "reading");
            VBox tile = ReadingPanel.tile(reading.key(), value);
            Label name = (Label) tile.getChildren().getFirst();
            focusLabels.add(new ReadingLabel(name, t -> {
                String label = Text.get(focusReading(reading, t).key());
                return reading.observed() != null && display == TrajectoryDisplay.STATIC && t < run.end()
                        ? Text.get("readings.predicted", label) : label;
            }));
            focusLabels.add(new ReadingLabel(value, t -> focusReading(reading, t).compact().apply(t)));
            return tile;
        }).toArray(VBox[]::new);
        Label status = Controls.label("", "reading-status");
        status.visibleProperty().bind(status.textProperty().isNotEmpty());
        status.managedProperty().bind(status.visibleProperty());
        focusLabels.add(new ReadingLabel(status, readouts.status()));
        readingHighlights.getChildren().setAll(Controls.label(Text.get("readings.focus"), "section-title"),
                ReadingPanel.highlights(tiles), status);
        readingDetails.getChildren().clear();
        for (ReadingGroup group : readouts.detail()) {
            var table = ReadingPanel.table();
            int row = 0;
            for (Reading reading : group.readings()) {
                Label value = Controls.label("", "reading-detail-value");
                value.setMinHeight(Label.USE_PREF_SIZE);
                detailLabels.add(new ReadingLabel(value, reading.full()));
                if (reading.key().isEmpty()) table.add(value, 0, row, 2, 1);
                else ReadingPanel.row(table, row, reading.key(), value);
                row++;
            }
            readingDetails.getChildren().add(new VBox(5, Controls.label(Text.get(group.title()), "field-label"), table));
        }
    }

    private static void updateReadings(List<ReadingLabel> labels, double time) {
        for (ReadingLabel label : labels) label.update(time);
    }

    private Reading focusReading(Reading reading, double selected) {
        return reading.observed() != null && display == TrajectoryDisplay.ANIMATED && selected < run.end()
                ? reading.observed() : reading;
    }

    private void togglePlay() {
        if (playing) { pause(); return; }
        if (run.end() == 0) return;
        if (time.getValue() >= run.end()) time.setValue(0);
        previous = 0;
        playing = true;
        notifyCompanion();
        play.setText(Text.get("motion.pause"));
        timer.start();
    }

    private void pause() {
        timer.stop();
        playing = false;
        notifyCompanion();
        previous = 0;
        play.setText(Text.get("motion.play"));
    }

    private void check(BigDecimal value) {
        boolean correct = Math.abs(value.doubleValue() - run.answer()) <= Math.max(1e-9, Math.abs(run.answer()) * 0.005);
        feedback.setText(Text.get(correct ? "motion.correct" : "motion.incorrect", Text.number(run.answer()), run.explanation()));
        pause();
        time.setValue(run.end());
    }

    public static Reading reading(String key, DoubleUnaryOperator value, String unit) {
        return new Reading(key, time -> formatReading(value.applyAsDouble(time), unit, false),
                time -> formatReading(value.applyAsDouble(time), unit, true));
    }

    public static Reading forecast(Reading result, Reading observed) {
        return new Reading(result.key(), result.full(), result.compact(), observed);
    }

    public static Reading note(DoubleFunction<String> text) {
        return new Reading("", text, text);
    }

    private static String formatReading(double value, String unit, boolean compact) {
        if (Double.isNaN(value)) return Text.get("motion.undefined");
        return (compact ? Text.summaryNumber(value) : Text.number(value)) + (unit.isEmpty() ? "" : " " + unit);
    }

    public static MotionGraph.Series series(String label, java.util.function.DoubleUnaryOperator values, Color color) {
        return new MotionGraph.Series(Text.get(label), values, color);
    }
}
