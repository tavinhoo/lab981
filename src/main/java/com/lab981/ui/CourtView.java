package com.lab981.ui;

import java.math.BigDecimal;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public abstract class CourtView extends Pane {
    protected static final Color BLUE = Color.web("#246b99");
    protected static final Color TERRACOTTA = Color.web("#b65a3d");
    private final ImageView scenery = new ImageView(Text.image("court.png"));
    protected final Canvas overlay = new Canvas();
    protected final int min;
    protected final int max;

    protected CourtView(int min, int max) {
        this.min = min;
        this.max = max;
        setMinSize(400, 340);
        setPrefSize(760, 560);
        getStyleClass().add("court");
        scenery.setMouseTransparent(true);
        overlay.setMouseTransparent(true);
        getChildren().addAll(scenery, overlay);
    }

    protected void addObject(Node object) {
        getChildren().add(object);
    }

    protected double x(BigDecimal meters) {
        return 48 + (getWidth() - 96) * (meters.doubleValue() - min) / (max - min);
    }

    protected double trackY() { return getHeight() * 0.81; }

    protected BigDecimal position(double screenX) {
        double value = min + (screenX - 48) / (getWidth() - 96) * (max - min);
        double clamped = Math.max(min, Math.min(max, value));
        return BigDecimal.valueOf(Math.round(clamped * 100) / 100.0);
    }

    @Override
    protected void layoutChildren() {
        scenery.setFitWidth(getWidth());
        scenery.setFitHeight(getHeight());
        overlay.setWidth(getWidth());
        overlay.setHeight(getHeight());
        redraw();
    }

    public final void redraw() {
        if (getWidth() < 100 || getHeight() < 100) return;
        GraphicsContext g = overlay.getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        double y = trackY();
        g.setFill(Color.rgb(255, 255, 255, 0.94));
        g.fillRoundRect(16, y - 90, getWidth() - 32, 134, 14, 14);
        g.setStroke(Color.web("#8396a1"));
        g.setLineWidth(2);
        g.strokeLine(x(BigDecimal.valueOf(min)), y, x(BigDecimal.valueOf(max)), y);
        g.setFont(Font.font("Segoe UI", 12));
        g.setTextAlign(TextAlignment.CENTER);
        g.setFill(Color.web("#334e60"));
        int step = getWidth() < 650 && max - min > 10 ? 2 : 1;
        for (int i = min; i <= max; i++) {
            double tick = x(BigDecimal.valueOf(i));
            g.strokeLine(tick, y - 5, tick, y + 5);
            if (i % step == 0) g.fillText(Integer.toString(i), tick, y + 21);
        }
        g.setTextAlign(TextAlignment.LEFT);
        g.fillText(Text.get("track.scale"), 30, y - 69);
        drawState(g);
    }

    protected abstract void drawState(GraphicsContext graphics);

    protected void arrow(GraphicsContext g, double from, double to, double y, Color color) {
        g.setStroke(color);
        g.setFill(color);
        g.setLineWidth(3);
        g.strokeLine(from, y, to, y);
        if (Math.abs(to - from) < 1) {
            g.fillOval(to - 4, y - 4, 8, 8);
        } else {
            double direction = Math.signum(to - from);
            g.fillPolygon(new double[]{to, to - direction * 9, to - direction * 9},
                    new double[]{y, y - 5, y + 5}, 3);
        }
    }
}
