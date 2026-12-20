package com.lab981.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class ReadingPanel {
    private ReadingPanel() {}

    public static VBox tile(String key, Label value) {
        value.getStyleClass().add("reading-value");
        value.setMinHeight(Label.USE_PREF_SIZE);
        Label name = Controls.label(Text.get(key), "reading-name");
        name.setMinHeight(Label.USE_PREF_SIZE);
        name.setMaxHeight(Double.MAX_VALUE);
        name.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(name, Priority.ALWAYS);
        VBox tile = new VBox(3, name, value);
        tile.setMinWidth(0);
        tile.setMaxWidth(Double.MAX_VALUE);
        tile.getStyleClass().add("reading-tile");
        HBox.setHgrow(tile, Priority.ALWAYS);
        return tile;
    }

    public static HBox highlights(VBox... tiles) {
        HBox row = new HBox(6, tiles);
        row.setAlignment(Pos.TOP_LEFT);
        for (VBox tile : tiles) tile.prefWidthProperty().bind(
                row.widthProperty().subtract((tiles.length - 1) * row.getSpacing()).divide(tiles.length));
        return row;
    }

    public static TitledPane details(String key, Node content) {
        TitledPane pane = new TitledPane(Text.get(key), content);
        pane.setExpanded(false);
        pane.setAnimated(false);
        pane.getStyleClass().add("reading-details");
        return pane;
    }

    public static GridPane table() {
        GridPane table = new GridPane();
        table.setHgap(10);
        table.setVgap(7);
        return table;
    }

    public static void row(GridPane table, int row, String key, Label value) {
        Label name = Controls.label(Text.get(key), "reading-name");
        name.setMinHeight(Label.USE_PREF_SIZE);
        GridPane.setHgrow(name, Priority.ALWAYS);
        value.setWrapText(false);
        value.setMinWidth(Label.USE_PREF_SIZE);
        table.addRow(row, name, value);
    }
}
