package com.lab981.experiments;

import java.math.BigDecimal;
import java.util.List;
import com.lab981.model.WalkModel;
import com.lab981.ui.Bench;
import com.lab981.ui.Controls;
import com.lab981.ui.CourtView;
import com.lab981.ui.Text;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public final class WalkExperiment {
    private final WalkModel model = new WalkModel();
    private final WalkCourt court = new WalkCourt();
    private final Label current = Controls.label("", "reading");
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
        VBox tools = new VBox(12,
                Controls.label(Text.get("tools.title"), "section-title"),
                start, move,
                Controls.label(Text.get("walk.current"), "field-label"), current,
                Controls.label(Text.get("walk.distance"), "field-label"), distance,
                Controls.label(Text.get("walk.displacement"), "field-label"), displacement,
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
        start.setValue(model.start());
        current.setText(Text.meters(model.current()));
        distance.setText(Text.meters(model.distance()));
        displacement.setText((model.displacement().signum() > 0 ? "+" : "") + Text.meters(model.displacement()));
        feedback.setText(Text.get(model.challengeComplete() ? "walk.success" : "walk.pending"));
        court.redraw();
    }

    private final class WalkCourt extends CourtView {
        private final ImageView student = new ImageView(Text.image("student.png"));

        private WalkCourt() {
            super(-10, 10);
            student.setFitHeight(108);
            student.setFitWidth(80);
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
            List<BigDecimal> positions = model.positions();
            for (int i = 1; i < positions.size(); i++) {
                double lane = y - 15 - ((i - 1) % 3) * 10;
                arrow(g, x(positions.get(i - 1)), x(positions.get(i)), lane, BLUE);
            }
            arrow(g, x(model.start()), x(model.current()), y - 49, TERRACOTTA);
            g.setFill(BLUE);
            g.fillText(Text.get("walk.path"), 30, y + 36);
            g.setFill(TERRACOTTA);
            g.fillText(Text.get("walk.delta"), getWidth() - 120, y + 36);
            g.setFill(BLUE);
            g.fillOval(x(model.current()) - 4, y - 4, 8, 8);
            student.relocate(x(model.current()) - student.getBoundsInLocal().getWidth() / 2, y - 198);
        }
    }
}
