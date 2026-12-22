package com.lab981.experiments;

import com.lab981.model.CircularMotion;
import com.lab981.model.Measurement;
import com.lab981.model.Motion1D;
import com.lab981.model.ProjectileMotion;
import com.lab981.model.ReviewSession;
import com.lab981.model.ReviewSession.Question;
import com.lab981.model.QuizSession;
import com.lab981.model.MechanicsReviewSession;
import com.lab981.model.ThermalReviewSession;
import com.lab981.model.ElectromagnetismReviewSession;
import com.lab981.model.ModernReviewSession;
import com.lab981.model.Unit;
import com.lab981.model.VerticalMotion;
import com.lab981.model.WalkModel;
import com.lab981.ui.Bench;
import com.lab981.ui.Controls;
import com.lab981.ui.MotionGraph;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.Text;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.math.BigDecimal;
import java.util.List;

public final class ReviewExperiment {
    private final QuizSession<? extends QuizSession.Question> session;
    private final String prefix;
    private final ImageView background = new ImageView();
    private final ImageView object = new ImageView();
    private final Label context = Controls.label("", "muted");
    private final Label prompt = Controls.label("", "page-title");
    private final Label progress = Controls.label("", "section-title");
    private final Label score = Controls.label("", "muted");
    private final Label feedback = Controls.label("", "feedback");
    private final Label choose = Controls.label(Text.get("review.choose"), "field-label");
    private final ToggleGroup selection = new ToggleGroup();
    private final VBox options = new VBox(12);
    private final MotionGraph graph = new MotionGraph();
    private final Button check = Controls.button("action.check", "primary", this::check);
    private final Button next = Controls.button("review.next", "secondary", this::next);

    public ReviewExperiment() {
        this(new ReviewSession(), "review");
    }

    private ReviewExperiment(QuizSession<? extends QuizSession.Question> session, String prefix) {
        this.session = session;
        this.prefix = prefix;
    }

    public static ReviewExperiment mechanics() {
        return new ReviewExperiment(new MechanicsReviewSession(), "mechanicsReview");
    }

    public static ReviewExperiment thermal() {
        return new ReviewExperiment(new ThermalReviewSession(), "thermalReview");
    }

    public static ReviewExperiment electromagnetism() {
        return new ReviewExperiment(new ElectromagnetismReviewSession(), "electricReview");
    }

    public static ReviewExperiment modern() {
        return new ReviewExperiment(new ModernReviewSession(), "modernReview");
    }

    public Node view() {
        object.setFitHeight(84);
        object.setFitWidth(92);
        object.setPreserveRatio(true);
        object.managedProperty().bind(object.visibleProperty());
        prompt.setStyle("-fx-font-size: 23px;");
        VBox evidence = new VBox(10, object, context, prompt, graph);
        evidence.setPadding(new Insets(24));
        evidence.setMaxWidth(540);
        evidence.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        evidence.setAlignment(Pos.CENTER_LEFT);
        evidence.getStyleClass().add("review-card");
        StackPane scenario = new StackPane(background, evidence);
        scenario.setMinSize(400, 470);
        scenario.setPrefSize(760, 560);
        scenario.setPadding(new Insets(24));
        background.fitWidthProperty().bind(scenario.widthProperty());
        background.fitHeightProperty().bind(scenario.heightProperty());
        graph.managedProperty().bind(graph.visibleProperty());
        graph.setMaxHeight(190);
        selection.selectedToggleProperty().addListener((obs, oldValue, newValue) ->
                check.setDisable(newValue == null || session.answered()));
        VBox tools = new VBox(16, progress, score,
                choose, options, check, feedback, next,
                Controls.button("action.reset", "secondary", this::reset));
        showQuestion();
        ScrollPane workspace = new ScrollPane(scenario);
        workspace.setFitToWidth(true);
        workspace.setFitToHeight(true);
        workspace.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        workspace.setMinWidth(400);
        workspace.setPrefWidth(760);
        workspace.getStyleClass().add("motion-workspace");
        return new Bench(prefix, workspace, tools);
    }

    private void showQuestion() {
        QuizSession.Question question = session.current();
        String key = prefix + "." + question.key();
        progress.setText(Text.get("review.progress", session.index() + 1, session.size()));
        score.setText(Text.get("review.score", session.score(), session.size()));
        context.setText(Text.get(key + ".context"));
        prompt.setText(Text.get(key + ".question"));
        if (question instanceof Question kinematics) {
            object.setVisible(true);
            background.setImage(Text.image(kinematics == Question.CIRCULAR ? "court-top.png" : "court.png"));
            object.setImage(Text.image(switch (kinematics) {
                case MEASUREMENT -> "marker-blue.png";
                case WALK, REFERENCE, UNIFORM, ACCELERATION -> "student.png";
                case PROJECTILE -> "soccer-ball.png";
                case VERTICAL, CIRCULAR -> "basketball.png";
            }));
            configureGraph(kinematics);
        } else if (question instanceof MechanicsReviewSession.Question mechanics) {
            object.setVisible(true);
            background.setImage(Text.image(MechanicsReviewContent.background(mechanics)));
            object.setImage(Text.image(MechanicsReviewContent.asset(mechanics)));
            graph.setVisible(false);
        } else if (question instanceof ThermalReviewSession.Question thermal) {
            background.setImage(Text.image("science-room.png"));
            object.setVisible(thermal == ThermalReviewSession.Question.PENDULUM);
            if (object.isVisible()) object.setImage(Text.image("basketball.png"));
            graph.setVisible(false);
        } else if (question instanceof ElectromagnetismReviewSession.Question || question instanceof ModernReviewSession.Question) {
            background.setImage(Text.image("science-room.png"));
            object.setVisible(false);
            graph.setVisible(false);
        }
        selection.getToggles().clear();
        options.getChildren().clear();
        for (int index = 0; index < 3; index++) {
            RadioButton option = new RadioButton(Text.get(key + ".option" + index));
            option.setWrapText(true);
            option.setMaxWidth(Double.MAX_VALUE);
            option.setToggleGroup(selection);
            option.setUserData(index);
            options.getChildren().add(option);
        }
        feedback.setText("");
        choose.setVisible(true);
        choose.setManaged(true);
        options.setVisible(true);
        options.setManaged(true);
        score.setVisible(true);
        score.setManaged(true);
        check.setVisible(true);
        check.setManaged(true);
        check.setDisable(true);
        next.setVisible(true);
        next.setManaged(true);
        next.setDisable(true);
        next.setText(Text.get(session.index() == session.size() - 1 ? "review.finish" : "review.next"));
    }

    private void configureGraph(Question question) {
        graph.setVisible(question == Question.UNIFORM || question == Question.ACCELERATION);
        if (!graph.isVisible()) return;
        if (question == Question.UNIFORM) {
            Motion1D motion = new Motion1D(2, 3, 0, 4);
            graph.configure(new MotionGraph.Chart(Text.get("motion.positionChart"), List.of(
                    MotionWorkbench.series("accelerated.position", motion::position, MotionWorkbench.BLUE))), motion.duration());
            graph.setTime(motion.duration());
        } else {
            Motion1D motion = new Motion1D(0, 6, -2, 6);
            graph.configure(new MotionGraph.Chart(Text.get("motion.velocityChart"), List.of(
                    MotionWorkbench.series("accelerated.velocity", motion::velocity, MotionWorkbench.BLUE)), true), motion.duration());
            graph.setTime(motion.duration());
        }
    }

    private void check() {
        if (selection.getSelectedToggle() == null || session.answered()) return;
        QuizSession.Question question = session.current();
        boolean correct = session.answer((int) selection.getSelectedToggle().getUserData());
        String answer = Text.get(prefix + "." + question.key() + ".option" + question.correctOption());
        String reason = switch (question) {
            case Question kinematics -> explanation(kinematics);
            case MechanicsReviewSession.Question mechanics -> MechanicsReviewContent.explanation(mechanics);
            case ThermalReviewSession.Question thermal -> ThermalReviewContent.explanation(thermal);
            case ElectromagnetismReviewSession.Question electric -> ElectromagnetismReviewContent.explanation(electric);
            case ModernReviewSession.Question modern -> ModernReviewContent.explanation(modern);
            default -> throw new IllegalArgumentException("Unknown review question");
        };
        feedback.setText(Text.get(correct ? "review.correct" : "review.incorrect", answer, reason));
        score.setText(Text.get("review.score", session.score(), session.size()));
        options.getChildren().forEach(option -> option.setDisable(true));
        check.setDisable(true);
        next.setDisable(false);
    }

    private static String explanation(Question question) {
        String key = "review." + question.key() + ".explain";
        return switch (question) {
            case MEASUREMENT -> {
                BigDecimal length = new BigDecimal("2.537");
                BigDecimal resolution = new BigDecimal("0.01");
                yield Text.get(key, Text.number(Unit.CENTIMETERS.convert(length)),
                        Text.number(Measurement.reading(length, resolution)), Text.number(Measurement.uncertainty(resolution)));
            }
            case WALK -> {
                WalkModel walk = new WalkModel();
                walk.move(BigDecimal.valueOf(3));
                walk.move(BigDecimal.valueOf(-3));
                yield Text.get(key, Text.number(walk.distance()), Text.number(walk.displacement()));
            }
            case REFERENCE -> {
                Motion1D motion = new Motion1D(2, 3, 0, 4).relativeTo(0, 3);
                yield Text.get(key, Text.number(motion.velocity(0)));
            }
            case UNIFORM -> {
                Motion1D motion = new Motion1D(2, 3, 0, 4);
                yield Text.get(key, Text.number(motion.displacement(4)), Text.number(motion.averageVelocity(4)));
            }
            case ACCELERATION -> {
                Motion1D motion = new Motion1D(0, 6, -2, 6);
                yield Text.get(key, Text.number(motion.distance(6)), Text.number(motion.displacement(6)));
            }
            case VERTICAL -> {
                VerticalMotion motion = new VerticalMotion(0, 9.81, 9.81);
                yield Text.get(key, Text.number(motion.velocity(motion.apexTime())), Text.number(motion.acceleration()));
            }
            case PROJECTILE -> {
                ProjectileMotion first = new ProjectileMotion(5, 10, 0, 9.81);
                ProjectileMotion second = new ProjectileMotion(5, 20, 0, 9.81);
                yield Text.get(key, Text.number(first.duration()), Text.number(second.range() / first.range()));
            }
            case CIRCULAR -> {
                CircularMotion motion = new CircularMotion(4, Math.PI / 2, 8);
                yield Text.get(key, Text.number(motion.period()), Text.number(motion.frequency()));
            }
        };
    }

    private void next() {
        session.next();
        if (!session.completed()) {
            showQuestion();
            return;
        }
        progress.setText(Text.get("review.completed"));
        score.setText(Text.get("review.score", session.score(), session.size()));
        context.setText(Text.get(prefix + ".finishedContext"));
        prompt.setText(Text.get("review.finishedPrompt", session.score(), session.size()));
        graph.setVisible(false);
        options.getChildren().clear();
        choose.setVisible(false);
        choose.setManaged(false);
        options.setVisible(false);
        options.setManaged(false);
        score.setVisible(false);
        score.setManaged(false);
        feedback.setText(Text.get("review.finishedFeedback"));
        check.setVisible(false);
        check.setManaged(false);
        next.setVisible(false);
        next.setManaged(false);
    }

    private void reset() {
        session.reset();
        showQuestion();
    }
}
