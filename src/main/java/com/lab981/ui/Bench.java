package com.lab981.ui;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class Bench extends BorderPane {
    public Bench(String prefix, Node court, VBox tools) {
        super();
        setPadding(new Insets(24, 30, 24, 30));
        VBox heading = new VBox(5,
                Controls.label(Text.get(prefix + ".topic"), "eyebrow"),
                Controls.label(Text.get(prefix + ".title"), "page-title"),
                Controls.label(Text.get(prefix + ".instruction"), "muted"));
        heading.setPadding(new Insets(0, 0, 18, 0));
        setTop(heading);

        ScrollPane sidebar = new ScrollPane(tools);
        sidebar.setFitToWidth(true);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setMinWidth(285);
        sidebar.setPrefWidth(350);
        sidebar.maxWidthProperty().bind(widthProperty().multiply(0.33).add(10));
        tools.setPadding(new Insets(20));
        HBox workbench = new HBox(18, court, sidebar);
        HBox.setHgrow(court, Priority.ALWAYS);
        setCenter(workbench);
    }
}
