package com.lab981.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import javafx.scene.control.MenuButton;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;

/** Shared display preference for playable workbenches. */
public enum TrajectoryDisplay {
    ANIMATED("trajectory.animated"), STATIC("trajectory.static");

    private final String key;
    private static TrajectoryDisplay selected = load();

    TrajectoryDisplay(String key) { this.key = key; }

    public static TrajectoryDisplay selected() { return selected; }

    private static Path preferenceFile() {
        return Path.of(System.getProperty("lab981.trajectoryFile",
                Path.of(System.getProperty("user.home"), ".lab981", "trajectory").toString())).toAbsolutePath();
    }

    static TrajectoryDisplay load() {
        try {
            return valueOf(Files.readString(preferenceFile()).strip());
        } catch (IOException | SecurityException | IllegalArgumentException ex) {
            return ANIMATED;
        }
    }

    private static void save(TrajectoryDisplay mode) {
        selected = mode;
        try {
            Path file = preferenceFile();
            Files.createDirectories(file.getParent());
            Files.writeString(file, mode.name());
        } catch (IOException | SecurityException ex) {
            // The selection remains available in this session.
        }
    }

    public static MenuButton control(Consumer<TrajectoryDisplay> onChange) {
        MenuButton menu = new MenuButton(label(selected));
        menu.setId("trajectory-display");
        menu.setAccessibleText(menu.getText());
        menu.setMinWidth(MenuButton.USE_PREF_SIZE);
        menu.getStyleClass().add("secondary");
        ToggleGroup group = new ToggleGroup();
        for (TrajectoryDisplay mode : values()) {
            RadioMenuItem item = new RadioMenuItem(Text.get(mode.key));
            item.setToggleGroup(group);
            item.setSelected(mode == selected);
            item.setOnAction(event -> {
                item.setSelected(true);
                save(mode);
                menu.setText(label(mode));
                menu.setAccessibleText(menu.getText());
                onChange.accept(mode);
            });
            menu.getItems().add(item);
        }
        return menu;
    }

    private static String label(TrajectoryDisplay mode) {
        return Text.get("trajectory.label", Text.get(mode.key));
    }
}
