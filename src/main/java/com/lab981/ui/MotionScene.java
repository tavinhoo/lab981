package com.lab981.ui;

import com.lab981.model.Samples;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

/** Calibrated coordinates independent of the decorative background. */
public final class MotionScene extends Pane {
    public record Position(double x, double y, double vx, double vy, double ax, double ay) {}
    public record Force(String label, double x, double y) {}
    public record Connection(double x, double y, boolean spring) {}
    @FunctionalInterface public interface FrameDrawing {
        void draw(GraphicsContext graphics, double width, double height, double time);
    }
    public record Body(String asset, String label, DoubleFunction<Position> at, Color color,
                       DoubleFunction<List<Force>> forces, Double incline, Connection connection) {
        public Body(String asset, String label, DoubleFunction<Position> at, Color color,
                    DoubleFunction<List<Force>> forces, Double incline) {
            this(asset,label,at,color,forces,incline,null);
        }
        public Body(String asset, String label, DoubleFunction<Position> at, Color color) {
            this(asset, label, at, color, t -> List.of(), null);
        }
        public Body(String asset, String label, DoubleFunction<Position> at, Color color,
                    DoubleFunction<List<Force>> forces) {
            this(asset, label, at, color, forces, null);
        }
    }
    private record Track(Body body, List<Position> path, List<Position> quarterSeconds, ImageView sprite) {}
    private final ImageView background = new ImageView(Text.image("court.png"));
    private final Canvas paths = new Canvas();
    private final Canvas annotations = new Canvas();
    private final List<Track> tracks = new ArrayList<>();
    private double xMin, xMax, yMin, yMax;
    private double time;
    private double duration;
    private TrajectoryDisplay display = TrajectoryDisplay.ANIMATED;
    private boolean plane;
    private boolean verticalOnly;
    private boolean topDown;
    private boolean showProjections = true;
    private boolean sharedTrack;
    private FrameDrawing frameDrawing;

    public MotionScene() {
        setMinSize(400, 210);
        setPrefSize(760, 400);
        getChildren().addAll(background, paths, annotations);
    }

    public void useTopDownCourt() {
        useTopDownBackdrop("court-top.png");
        showProjections = true;
    }

    public void useTopDownBackdrop(String asset) {
        background.setImage(Text.image(asset));
        topDown = true;
        showProjections = false;
    }

    public void useSharedTrack() { sharedTrack = true; }
    public void setFrameDrawing(FrameDrawing drawing) { frameDrawing = drawing; }

    public void configure(List<Body> bodies, double duration, boolean plane) {
        this.duration = duration;
        this.time = 0;
        this.plane = plane;
        getChildren().removeAll(tracks.stream().map(Track::sprite).toList());
        tracks.clear();
        xMin = xMax = yMin = yMax = 0;
        for (Body body : bodies) {
            List<Position> positions = Samples.evaluate(duration, t -> t).stream()
                    .map(sample -> body.at().apply(sample.time())).toList();
            for (Position position : positions) {
                xMin = Math.min(xMin, position.x()); xMax = Math.max(xMax, position.x());
                yMin = Math.min(yMin, position.y()); yMax = Math.max(yMax, position.y());
            }
            if (body.connection() != null) {
                xMin = Math.min(xMin, body.connection().x()); xMax = Math.max(xMax, body.connection().x());
                yMin = Math.min(yMin, body.connection().y()); yMax = Math.max(yMax, body.connection().y());
            }
            ImageView sprite = new ImageView(Text.image(body.asset()));
            sprite.setPreserveRatio(true);
            sprite.setFitHeight(topDown ? 32 : plane ? 42 : 65);
            sprite.setFitWidth(topDown ? 32 : plane ? 42 : 65);
            List<Position> markers = new ArrayList<>();
            for (int tick = 0; tick < 240 && tick * 0.25 <= duration; tick++) {
                markers.add(body.at().apply(tick * 0.25));
            }
            tracks.add(new Track(body, positions, markers, sprite));
            getChildren().add(sprite);
        }
        verticalOnly = plane && xMax == xMin && bodies.stream().noneMatch(body -> body.incline() != null);
        if (xMax == xMin) { xMin -= 1; xMax += 1; }
        if (yMax == yMin) { yMin -= 1; yMax += 1; }
        double xPad = (xMax - xMin) * 0.05;
        double yPad = (yMax - yMin) * 0.05;
        xMin -= xPad; xMax += xPad; yMin -= yPad; yMax += yPad;
        if (topDown || sharedTrack || bodies.stream().anyMatch(body -> !body.forces().apply(0).isEmpty())) annotations.toFront();
        drawPaths();
        drawMoving();
    }

    public void setTime(double time) {
        this.time = time;
        drawMoving();
    }

    public void setDisplay(TrajectoryDisplay display) {
        this.display = display;
        drawPaths();
        drawMoving();
    }

    @Override protected void layoutChildren() {
        background.setFitWidth(getWidth()); background.setFitHeight(getHeight());
        paths.setWidth(getWidth()); paths.setHeight(getHeight());
        annotations.setWidth(getWidth()); annotations.setHeight(getHeight());
        drawPaths();
        drawMoving();
    }

    private double scale() {
        return Math.min((getWidth() - 110) / (xMax - xMin), (getHeight() - 100) / (yMax - yMin));
    }

    private double x(double value) {
        if (!plane) return 50 + (getWidth() - 100) * ((value - xMin) / (xMax - xMin));
        return getWidth() / 2 + (value - (xMin + xMax) / 2) * scale();
    }

    private double y(double value) {
        return plane ? getHeight() / 2 - (value - (yMin + yMax) / 2) * scale() : getHeight() * 0.78;
    }

    private void drawPaths() {
        if (tracks.isEmpty() || getWidth() < 100 || getHeight() < 100) return;
        GraphicsContext g = paths.getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        g.setFill(Color.rgb(255, 255, 255, 0.78));
        if (plane) g.fillRoundRect(16, 12, getWidth() - 32, getHeight() - 24, 10, 10);
        else g.fillRoundRect(16, y(0) - 82, getWidth() - 32, 114, 10, 10);
        g.setStroke(Color.web("#8299a5"));
        g.setFill(Color.web("#334e60"));
        g.setLineWidth(1);
        if (verticalOnly) {
            g.strokeLine(28, y(0), getWidth() - 28, y(0));
            g.fillText(Text.get("vertical.ground"), 35, y(0) + 18);
        } else {
            g.strokeLine(x(xMin), y(0), x(xMax), y(0));
            g.fillText(Text.get("motion.xAxis"), x(xMax) - 32, y(0) - 12);
            int xTicks = Math.max(1, Math.min(4, (int) ((x(xMax) - x(xMin)) / 70)));
            for (double value : AxisTicks.values(xMin, xMax, AxisTicks.step(xMax - xMin, xTicks))) {
                g.strokeLine(x(value), y(0) - 4, x(value), y(0) + 4);
                g.fillText(Text.axis(value), x(value) - 12, y(0) + 18);
            }
        }
        if (plane) {
            g.strokeLine(x(0), y(yMin), x(0), y(yMax));
            g.fillText(Text.get("motion.yAxis"), x(0) + 6, y(yMax) - 5);
            int yTicks = Math.max(1, Math.min(4, (int) ((y(yMin) - y(yMax)) / 35)));
            for (double value : AxisTicks.values(yMin, yMax, AxisTicks.step(yMax - yMin, yTicks))) {
                if (value == 0 && !verticalOnly) continue;
                g.strokeLine(x(0) - 5, y(value), x(0) + 5, y(value));
                g.fillText(Text.axis(value), x(0) - 45, y(value) + 4);
            }
            g.setFill(Color.web("#246b99"));
            g.fillText(Text.get("motion.velocityVector"), 28, 25);
            g.setFill(Color.web("#b65a3d"));
            g.fillText(Text.get("motion.accelerationVector"), 160, 25);
        }
        for (Track track : tracks) {
            if (track.body().incline() == null) continue;
            double slope = Math.tan(track.body().incline());
            g.setStroke(Color.web("#aa8c70"));
            g.setLineWidth(5);
            g.strokeLine(x(xMin), y(xMin * slope), x(xMax), y(xMax * slope));
            break;
        }
        if (display == TrajectoryDisplay.STATIC) {
            int lane = 0;
            for (Track track : tracks) {
                drawTrace(g, track, track.path(), plane || sharedTrack ? 0 : lane++ * 48);
            }
        }
        if (!topDown) {
            g.setFill(Color.web("#334e60"));
            g.fillText(Text.get("motion.timeDots"), 30, plane ? 45 : y(0) - 66);
        }
    }

    private void drawMoving() {
        if (frameDrawing != null) {
            GraphicsContext g = annotations.getGraphicsContext2D();
            g.clearRect(0,0,getWidth(),getHeight());
            frameDrawing.draw(g,getWidth(),getHeight(),time);
            return;
        }
        if (tracks.isEmpty() || getWidth() < 100 || getHeight() < 100) return;
        GraphicsContext g = annotations.getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        int lane = 0;
        for (Track track : tracks) {
            Position state = track.body().at().apply(time);
            double px = x(state.x());
            double py = y(state.y());
            double offset = plane || sharedTrack ? 0 : lane++ * 48;
            if (track.body().connection() != null) {
                Connection connection = track.body().connection();
                double anchorX = x(connection.x()), anchorY = y(connection.y());
                g.setStroke(Color.web("#536775")); g.setLineWidth(2);
                if (connection.spring()) {
                    g.beginPath(); g.moveTo(anchorX, anchorY);
                    for (int i=1;i<16;i++) g.lineTo(anchorX+(px-anchorX)*i/16,anchorY+(i%2==0?6:-6));
                    g.lineTo(px,py); g.stroke();
                } else g.strokeLine(anchorX,anchorY,px,py);
                g.setFill(Color.web("#536775")); g.fillOval(anchorX-4,anchorY-4,8,8);
            }
            if (display == TrajectoryDisplay.ANIMATED) {
                drawTrace(g, track, Samples.prefix(track.path(), duration, time, t -> state), offset);
            }
            if (!topDown) {
                g.setFill(track.body().color());
                int visible = Math.min(track.quarterSeconds().size(), (int)(time / 0.25) + 1);
                for (int i = 0; i < visible; i++) {
                    Position dot = track.quarterSeconds().get(i);
                    g.fillOval(x(dot.x()) - 2, y(dot.y()) - offset - 2, 4, 4);
                }
            }
            if (!plane) vector(g, px, py - offset - 6, state.vx(), 0, track.body().color());
            ImageView sprite = track.sprite();
            if (sharedTrack) {
                sprite.setFitWidth(Math.min(100, Math.abs(x(1) - x(0))));
                sprite.setFitHeight(80);
            }
            sprite.setScaleX(state.vx() < 0 ? -1 : 1);
            sprite.relocate(px - sprite.getBoundsInLocal().getWidth() / 2,
                    py - sprite.getBoundsInLocal().getHeight() * (topDown ? 0.5 : 1) - offset);
            g.setFill(track.body().color());
            g.fillOval(px - 4, py - 4, 8, 8);
            if (sharedTrack) g.fillText(track.body().label(), px - 4, py - sprite.getBoundsInLocal().getHeight() - 7);
            else g.fillText(track.body().label(), px + 24, py - 10 - offset);
            if (offset > 0) {
                g.setStroke(track.body().color());
                g.setLineWidth(1);
                g.strokeLine(px, py, px, py - offset);
            }
            if (plane) {
                if (!verticalOnly && showProjections) {
                    g.setStroke(Color.web("#7896a7"));
                    g.setLineWidth(1);
                    g.setLineDashes(4, 4);
                    g.strokeLine(px, py, px, y(0));
                    g.strokeLine(px, py, x(0), py);
                    g.setLineDashes();
                    g.setFill(Color.web("#7896a7"));
                    g.fillOval(px - 3, y(0) - 3, 6, 6);
                    g.fillOval(x(0) - 3, py - 3, 6, 6);
                }
                vector(g, px, py, state.vx(), state.vy(), Color.web("#246b99"));
                vector(g, px, py, state.ax(), state.ay(), Color.web("#b65a3d"));
            }
            int forceIndex = 0;
            for (Force force : track.body().forces().apply(time)) {
                if (force.x() == 0 && force.y() == 0) continue;
                double centerY = py - offset - sprite.getBoundsInLocal().getHeight() / 2;
                double anchorY = centerY + (force.y() == 0 ? 14 * (forceIndex++ % 2) : 0);
                drawForce(g, px, anchorY, force);
            }
        }
    }

    private void drawForce(GraphicsContext g, double px, double py, Force force) {
        Color color = Color.web("#7953a1");
        double magnitude = Math.hypot(force.x(), force.y());
        double length = 18 + 34 * magnitude / (1 + magnitude);
        double dx = force.x() / magnitude;
        double dy = -force.y() / magnitude;
        vector(g, px, py, force.x(), force.y(), color);
        g.setFill(color);
        double labelX = px + dx * (length + 5) - (dx < 0 ? 45 : 0);
        double labelY = py + dy * (length + 9) + (dy == 0 ? -5 : 0);
        g.fillText(force.label(), Math.max(18, Math.min(labelX, getWidth() - 8 - force.label().length() * 7)),
                Math.max(16, Math.min(labelY, getHeight() - 8)));
    }

    private void drawTrace(GraphicsContext g, Track track, List<Position> positions, double offset) {
        if (positions.isEmpty()) return;
        g.setStroke(track.body().color());
        g.setLineWidth(2);
        Position first = positions.getFirst();
        g.beginPath();
        g.moveTo(x(first.x()), y(first.y()) - offset);
        for (int i = 1; i < positions.size(); i++) {
            Position point = positions.get(i);
            g.lineTo(x(point.x()), y(point.y()) - offset);
        }
        g.stroke();
    }

    private void vector(GraphicsContext g, double px, double py, double dx, double dy, Color color) {
        double magnitude = Math.hypot(dx, dy);
        if (magnitude == 0) return;
        double length = 18 + 34 * magnitude / (1 + magnitude);
        if (topDown && !showProjections) length = Math.min(length, Math.max(12, Math.hypot(px - x(0), py - y(0)) * .6));
        double ux = dx / magnitude, uy = -dy / magnitude;
        double tx = px + ux * length, ty = py + uy * length;
        g.setStroke(color);
        g.setFill(color);
        g.setLineWidth(2);
        g.strokeLine(px, py, tx, ty);
        g.fillPolygon(new double[]{tx, tx - ux * 9 - uy * 4, tx - ux * 9 + uy * 4},
                new double[]{ty, ty - uy * 9 + ux * 4, ty - uy * 9 - ux * 4}, 3);
    }
}
