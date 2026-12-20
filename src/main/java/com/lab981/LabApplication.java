package com.lab981;

import com.lab981.experiments.MeasureExperiment;
import com.lab981.experiments.WalkExperiment;
import com.lab981.experiments.UniformExperiment;
import com.lab981.experiments.AccelerationExperiment;
import com.lab981.experiments.VerticalExperiment;
import com.lab981.experiments.ProjectileExperiment;
import com.lab981.experiments.CircularExperiment;
import com.lab981.ui.Controls;
import com.lab981.ui.Text;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class LabApplication extends Application {
    private final BorderPane shell = new BorderPane();
    private final Button back = Controls.button("nav.back", "secondary", this::catalog);

    @Override
    public void start(Stage stage) {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox nav = new HBox(18, Controls.label(Text.get("app.title"), "brand"), spacer,
                back, Controls.button("nav.catalog", "nav-button", this::catalog));
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPadding(new Insets(12, 30, 12, 30));
        nav.getStyleClass().add("top-bar");
        shell.setTop(nav);
        catalog();
        Scene scene = new Scene(shell, 1240, 800);
        scene.getStylesheets().add(getClass().getResource("/com/lab981/theme.css").toExternalForm());
        stage.setTitle(Text.get("app.title"));
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    private void catalog() {
        back.setVisible(false);
        back.setManaged(false);
        VBox content = new VBox(18,
                Controls.label(Text.get("catalog.title"), "page-title"),
                Controls.label(Text.get("catalog.subtitle"), "muted"),
                Controls.label(Text.get("catalog.year"), "eyebrow"),
                Controls.label(Text.get("catalog.area"), "section-title"));
        content.setPadding(new Insets(34, 48, 34, 48));
        FlowPane cards = new FlowPane(22, 22,
                card("measure", "marker-blue.png", () -> open(new MeasureExperiment().view())),
                card("walk", "student.png", () -> open(new WalkExperiment().view())),
                card("uniform", "student.png", () -> open(new UniformExperiment().view())),
                card("accelerated", "student-b.png", () -> open(new AccelerationExperiment().view())),
                card("vertical", "basketball.png", () -> open(new VerticalExperiment().view())),
                card("projectile", "soccer-ball.png", () -> open(new ProjectileExperiment().view())),
                card("circular", "basketball.png", () -> open(new CircularExperiment().view())));
        content.getChildren().add(cards);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        shell.setCenter(scroll);
    }

    private VBox card(String prefix, String asset, Runnable action) {
        ImageView image = new ImageView(Text.image(asset));
        image.setFitWidth(86);
        image.setFitHeight(100);
        image.setPreserveRatio(true);
        HBox illustration = new HBox(image);
        illustration.setAlignment(Pos.CENTER);
        illustration.getStyleClass().add("card-art");
        VBox card = new VBox(12, illustration,
                Controls.label(Text.get(prefix + ".topic"), "eyebrow"),
                Controls.label(Text.get(prefix + ".title"), "card-title"),
                Controls.label(Text.get(prefix + ".description"), "muted"),
                Controls.button("catalog.open", "primary", action));
        card.getStyleClass().add("catalog-card");
        card.setPadding(new Insets(22));
        card.setMaxWidth(480);
        card.setPrefWidth(460);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private void open(Node experiment) {
        back.setVisible(true);
        back.setManaged(true);
        shell.setCenter(experiment);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
