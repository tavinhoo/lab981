package com.lab981.experiments;

import java.math.BigDecimal;
import java.util.List;
import com.lab981.model.WalkModel;
import com.lab981.ui.Bench;
import com.lab981.ui.Controls;
import com.lab981.ui.CourtView;
import com.lab981.ui.ReadingPanel;
import com.lab981.ui.Text;
import com.lab981.ui.TrajectoryDisplay;
import javafx.scene.Node;
import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

public final class WalkExperiment {
    private final WalkModel model = new WalkModel();
    private WalkModel.Sample sample = model.sample(0);
    private final Slider progress = new Slider(0, 1, 0);
    private TrajectoryDisplay display = TrajectoryDisplay.selected();
    private final Label waypoints = Controls.label("", "muted");
    private final Button play = Controls.button("motion.play", "primary", this::toggle);
    private boolean playing;
    private long previous;
    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) {
            if (previous != 0) {
                double meters = (now - previous) / 1e9 * 1.5;
                progress.setValue(Math.min(1, progress.getValue() + meters / model.distance().doubleValue()));
                if (progress.getValue() == 1) pause();
            }
            previous = now;
        }
    };
    private final WalkCourt court = new WalkCourt();
    private final Label current = Controls.label("", "reading-detail-value");
    private final Label distance = Controls.label("", "reading");
    private final Label displacement = Controls.label("", "reading");
    private final Label feedback = Controls.label("", "feedback");
    private final Controls.NumberField start = new Controls.NumberField("walk.start", "walk.begin",
            WalkModel.MIN, WalkModel.MAX, value -> { model.reset(value); refresh(); });
    private final Controls.NumberField move = new Controls.NumberField("walk.move", "walk.add",
            BigDecimal.valueOf(-20), BigDecimal.valueOf(20), value -> {
                try {
                    model.move(value);
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException("move");
                }
                refresh();
            });

    public Node view() {
        progress.setAccessibleText(Text.get("walk.progress"));
        progress.valueProperty().addListener((obs, old, value) -> render());
        court.sceneProperty().addListener((obs, old, scene) -> { if (scene == null) pause(); });
        VBox tools = new VBox(12,
                Controls.label(Text.get("readings.focus"), "section-title"),
                ReadingPanel.highlights(ReadingPanel.tile("walk.distance", distance),
                        ReadingPanel.tile("walk.displacement", displacement)),
                ReadingPanel.details("readings.details", new VBox(4,
                        Controls.label(Text.get("walk.current"), "field-label"), current)),
                Controls.label(Text.get("tools.settings"), "section-title"),
                start, move, waypoints, Controls.label(Text.get("walk.progress"), "field-label"), progress,
                new HBox(8, play, TrajectoryDisplay.control(mode -> {
                    display = mode;
                    court.redraw();
                })),
                Controls.button("action.reset", "secondary", this::reset),
                Controls.label(Text.get("tools.predict"), "section-title"),
                Controls.label(Text.get("walk.challenge"), "challenge"), feedback,
                Controls.label(Text.get("tools.explain"), "section-title"),
                Controls.label(Text.get("walk.explain"), "muted"));
        reset();
        return new Bench("walk", court, tools);
    }

    private void reset() {
        model.reset(BigDecimal.ZERO);
        move.setValue(BigDecimal.valueOf(3));
        refresh();
    }

    private void refresh() {
        pause();
        start.setValue(model.start());
        progress.setValue(0);
        waypoints.setText(Text.get("walk.waypoints", model.positions().stream().map(Text::number)
                .collect(java.util.stream.Collectors.joining(" → "))));
        play.setDisable(model.distance().signum() == 0);
        progress.setDisable(play.isDisabled());
        render();
    }

    private void pause() {
        timer.stop();
        playing = false;
        previous = 0;
        play.setText(Text.get("motion.play"));
    }

    private void toggle() {
        if (playing) { pause(); return; }
        if (progress.getValue() == 1) progress.setValue(0);
        playing = true;
        play.setText(Text.get("motion.pause"));
        timer.start();
    }

    private void render() {
        sample = model.sample(progress.getValue());
        BigDecimal delta = sample.position().subtract(model.start());
        current.setText(Text.meters(sample.position()));
        distance.setText(Text.meters(sample.distance()));
        displacement.setText((delta.signum() > 0 ? "+" : "") + Text.meters(delta));
        feedback.setText(Text.get(sample.finished() && model.challengeComplete() ? "walk.success" : "walk.pending"));
        court.redraw();
    }

    private final class WalkCourt extends CourtView {
        private final ImageView student = new ImageView(Text.image("walk-cycle.png"));

        private WalkCourt() {
            super(-10, 10);
            student.setFitHeight(108);
            student.setFitWidth(108);
            student.setPreserveRatio(true);
            student.setMouseTransparent(true);
            addObject(student);
        }

        @Override
        protected void drawState(GraphicsContext g) {
            double y = trackY();
            double origin = x(BigDecimal.ZERO);
            g.setFill(Color.web("#334e60"));
            g.fillText(Text.get("track.origin"), origin + 6, y + 36);
            g.fillText(Text.get("track.positive"), getWidth() - 165, y - 69);
            List<BigDecimal> positions = display == TrajectoryDisplay.ANIMATED
                    ? model.pathThrough(sample.distance()) : model.positions();
            for (int i = 1; i < positions.size(); i++) {
                double lane = y - 15 - ((i - 1) % 3) * 10;
                arrow(g, x(positions.get(i - 1)), x(positions.get(i)), lane, BLUE);
            }
            arrow(g, x(model.start()), x(sample.position()), y - 49, TERRACOTTA);
            g.setFill(BLUE);
            g.fillText(Text.get("walk.path"), 30, y + 36);
            g.setFill(TERRACOTTA);
            g.fillText(Text.get("walk.delta"), getWidth() - 120, y + 36);
            g.setFill(BLUE);
            double px = x(sample.position());
            g.fillOval(px - 4, y - 4, 8, 8);
            double pixelsTraveled = sample.distance().doubleValue() * (x(BigDecimal.ONE) - x(BigDecimal.ZERO));
            int frame = sample.finished() || sample.distance().signum() == 0 ? 0 : 1 + (int)(pixelsTraveled / 12 % 6);
            student.setViewport(new Rectangle2D(frame * 128, 0, 128, 128));
            student.setScaleX(sample.direction());
            student.relocate(px - 54, y - 194);
        }
    }
}
