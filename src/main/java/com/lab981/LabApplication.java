package com.lab981;

import com.lab981.experiments.MeasureExperiment;
import com.lab981.experiments.WalkExperiment;
import com.lab981.experiments.UniformExperiment;
import com.lab981.experiments.AccelerationExperiment;
import com.lab981.experiments.VerticalExperiment;
import com.lab981.experiments.ProjectileExperiment;
import com.lab981.experiments.CircularExperiment;
import com.lab981.experiments.ReviewExperiment;
import com.lab981.experiments.ForceExperiment;
import com.lab981.experiments.RampExperiment;
import com.lab981.experiments.LeverExperiment;
import com.lab981.experiments.EnergyExperiment;
import com.lab981.experiments.ImpulseExperiment;
import com.lab981.experiments.CollisionExperiment;
import com.lab981.experiments.GravitationExperiment;
import com.lab981.experiments.FloatExperiment;
import com.lab981.experiments.ElectricChargeExperiment;
import com.lab981.experiments.BulbExperiment;
import com.lab981.experiments.CircuitExperiment;
import com.lab981.experiments.CompassExperiment;
import com.lab981.experiments.InductionExperiment;
import com.lab981.experiments.GeneratorExperiment;
import com.lab981.experiments.PhotoelectricExperiment;
import com.lab981.experiments.SpectrumExperiment;
import com.lab981.experiments.RelativityExperiment;
import com.lab981.experiments.DecayExperiment;
import com.lab981.experiments.CalorimetryExperiment;
import com.lab981.experiments.HeatingExperiment;
import com.lab981.experiments.GasExperiment;
import com.lab981.experiments.OscillationExperiment;
import com.lab981.experiments.WaveExperiment;
import com.lab981.experiments.LightExperiment;
import com.lab981.experiments.ImageExperiment;
import com.lab981.ui.Controls;
import com.lab981.ui.Text;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;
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
    private final Button explore = Controls.button("nav.catalog", "nav-button", this::catalog);
    private final MenuButton language = new MenuButton();

    @Override
    public void start(Stage stage) {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        ToggleGroup languages = new ToggleGroup();
        RadioMenuItem portuguese = languageOption("Português (Brasil)", "pt-BR", languages);
        RadioMenuItem english = languageOption("English", "en", languages);
        language.getItems().addAll(portuguese, english);
        language.getStyleClass().add("secondary");
        HBox nav = new HBox(18, Controls.label(Text.get("app.title"), "brand"), spacer,
                language, back, explore);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPadding(new Insets(12, 30, 12, 30));
        nav.getStyleClass().add("top-bar");
        shell.setTop(nav);
        catalog();
        Scene scene = new Scene(shell, 1240, 800);
        scene.getStylesheets().add(getClass().getResource("/com/lab981/theme.css").toExternalForm());
        stage.setTitle(Text.get("app.title"));
        stage.getIcons().add(brandImage("lab-981-icon.png"));
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    private void catalog() {
        back.setVisible(false);
        back.setManaged(false);
        language.setVisible(true);
        language.setManaged(true);
        back.setText(Text.get("nav.back"));
        explore.setText(Text.get("nav.catalog"));
        language.setText(Text.get("nav.language"));
        language.setAccessibleText(Text.get("nav.language"));
        ImageView logo = new ImageView(brandImage("lab-981-logo.png"));
        logo.setFitHeight(96);
        logo.setPreserveRatio(true);
        logo.setAccessibleText(Text.get("app.title"));
        VBox introduction = new VBox(6,
                Controls.label(Text.get("catalog.title"), "page-title"),
                Controls.label(Text.get("catalog.subtitle"), "muted"));
        HBox header = new HBox(20, logo, introduction);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(12, header,
                Controls.label(Text.get("catalog.year"), "eyebrow"),
                Controls.label(Text.get("catalog.area"), "section-title"));
        content.setPadding(new Insets(22, 40, 22, 40));
        FlowPane cards = new FlowPane(18, 16,
                card("measure", "marker-blue.png", () -> open(new MeasureExperiment().view())),
                card("walk", "student.png", () -> open(new WalkExperiment().view())),
                card("uniform", "student.png", () -> open(new UniformExperiment().view())),
                card("accelerated", "student-b.png", () -> open(new AccelerationExperiment().view())),
                card("vertical", "basketball.png", () -> open(new VerticalExperiment().view())),
                card("projectile", "soccer-ball.png", () -> open(new ProjectileExperiment().view())),
                card("circular", "basketball.png", () -> open(new CircularExperiment().view())),
                card("review", "marker-blue.png", () -> open(new ReviewExperiment().view())));
        content.getChildren().add(cards);
        FlowPane mechanics = new FlowPane(18, 16,
                card("force", "cart-blue.png", () -> open(new ForceExperiment().view())));
        mechanics.getChildren().addAll(card("ramp", "wood-block.png", () -> open(new RampExperiment().view())),
                card("lever", "wood-block.png", () -> open(new LeverExperiment().view())));
        mechanics.getChildren().add(card("energy", "wood-block.png", () -> open(new EnergyExperiment().view())));
        mechanics.getChildren().addAll(card("impulse", "cart-blue.png", () -> open(new ImpulseExperiment().view())),
                card("collision", "cart-orange.png", () -> open(new CollisionExperiment().view())));
        mechanics.getChildren().add(card("gravity", "earth.png", () -> open(new GravitationExperiment().view())));
        mechanics.getChildren().add(card("fluid", "wood-block.png", () -> open(new FloatExperiment().view())));
        mechanics.getChildren().add(card("mechanicsReview", "cart-blue.png", () -> open(ReviewExperiment.mechanics().view())));
        content.getChildren().addAll(Controls.label(Text.get("catalog.module2"), "section-title"), mechanics);
        FlowPane thermal = new FlowPane(18, 16,
                card("calorimetry", "science-room.png", () -> open(new CalorimetryExperiment().view())));
        thermal.getChildren().add(card("heating", "science-room.png", () -> open(new HeatingExperiment().view())));
        thermal.getChildren().add(card("gas", "science-room.png", () -> open(new GasExperiment().view())));
        thermal.getChildren().add(card("oscillation", "basketball.png", () -> open(new OscillationExperiment().view())));
        thermal.getChildren().add(card("wave", "science-room.png", () -> open(new WaveExperiment().view())));
        thermal.getChildren().add(card("light", "science-room.png", () -> open(new LightExperiment().view())));
        thermal.getChildren().add(card("imaging", "science-room.png", () -> open(new ImageExperiment().view())));
        thermal.getChildren().add(card("thermalReview", "science-room.png", () -> open(ReviewExperiment.thermal().view())));
        content.getChildren().addAll(Controls.label(Text.get("catalog.module3"), "section-title"), thermal);
        FlowPane electrical = new FlowPane(18,16,card("charges","science-room.png",() -> open(new ElectricChargeExperiment().view())));
        electrical.getChildren().add(card("bulb","science-room.png",() -> open(new BulbExperiment().view())));
        electrical.getChildren().add(card("network","science-room.png",() -> open(new CircuitExperiment().view())));
        electrical.getChildren().add(card("magnet","science-room.png",() -> open(new CompassExperiment().view())));
        electrical.getChildren().add(card("induction","science-room.png",() -> open(new InductionExperiment().view())));
        electrical.getChildren().add(card("generator","science-room.png",() -> open(new GeneratorExperiment().view())));
        electrical.getChildren().add(card("electricReview","science-room.png",() -> open(ReviewExperiment.electromagnetism().view())));
        content.getChildren().addAll(Controls.label(Text.get("catalog.module4"),"section-title"),electrical);
        FlowPane modern = new FlowPane(18,16,card("photoelectric","science-room.png",() -> open(new PhotoelectricExperiment().view())));
        modern.getChildren().add(card("spectrum","science-room.png",() -> open(new SpectrumExperiment().view())));
        modern.getChildren().add(card("relativity","science-room.png",() -> open(new RelativityExperiment().view())));
        modern.getChildren().add(card("decay","science-room.png",() -> open(new DecayExperiment().view())));
        modern.getChildren().add(card("modernReview","science-room.png",() -> open(ReviewExperiment.modern().view())));
        content.getChildren().addAll(Controls.label(Text.get("catalog.module5"),"section-title"),modern);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("catalog-scroll");
        shell.setCenter(scroll);
    }

    private RadioMenuItem languageOption(String name, String tag, ToggleGroup group) {
        RadioMenuItem item = new RadioMenuItem(name);
        item.setToggleGroup(group);
        item.setSelected(Text.locale().toLanguageTag().equals(tag));
        item.setOnAction(event -> {
            Text.changeLanguage(tag);
            item.setSelected(true);
            catalog();
        });
        return item;
    }

    private javafx.scene.image.Image brandImage(String file) {
        return new javafx.scene.image.Image(getClass().getResource("/com/lab981/branding/" + file).toExternalForm());
    }

    private VBox card(String prefix, String asset, Runnable action) {
        ImageView image = new ImageView(Text.image(asset));
        image.setFitWidth(58);
        image.setFitHeight(58);
        image.setPreserveRatio(true);
        HBox illustration = new HBox(image);
        illustration.setAlignment(Pos.CENTER);
        illustration.getStyleClass().add("card-art");
        illustration.setMinWidth(74);
        illustration.setPrefWidth(74);
        VBox titles = new VBox(3,
                Controls.label(Text.get(prefix + ".topic"), "eyebrow"),
                Controls.label(Text.get(prefix + ".title"), "card-title"));
        HBox.setHgrow(titles, Priority.ALWAYS);
        HBox header = new HBox(12, illustration, titles);
        header.setAlignment(Pos.CENTER_LEFT);
        Label description = Controls.label(Text.get(prefix + ".description"), "muted");
        description.setMinHeight(36);
        VBox card = new VBox(8, header, description, Controls.button("catalog.open", "primary", action));
        card.getStyleClass().add("catalog-card");
        card.setPadding(new Insets(14));
        card.setMaxWidth(345);
        card.setPrefWidth(345);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private void open(Node experiment) {
        language.setVisible(false);
        language.setManaged(false);
        back.setVisible(true);
        back.setManaged(true);
        shell.setCenter(experiment);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
