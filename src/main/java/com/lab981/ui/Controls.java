package com.lab981.ui;

import java.math.BigDecimal;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import com.lab981.model.Numbers;

public final class Controls {
    private Controls() {}

    public static Label label(String value, String style) {
        Label label = new Label(value);
        label.getStyleClass().add(style);
        label.setWrapText(true);
        return label;
    }

    public static Button button(String key, String style, Runnable action) {
        Button button = new Button(Text.get(key));
        button.getStyleClass().add(style);
        button.setOnAction(event -> action.run());
        return button;
    }

    public static final class NumberField extends VBox {
        private final TextField input = new TextField();
        private final Label error = label("", "error");
        private final BigDecimal min;
        private final BigDecimal max;

        public NumberField(String title, String action, BigDecimal min, BigDecimal max,
                           Consumer<BigDecimal> consumer) {
            super(5);
            this.min = min;
            this.max = max;
            Runnable commit = () -> {
                try {
                    BigDecimal value = Numbers.parse(Text.canonicalInput(input.getText()), min, max);
                    consumer.accept(value);
                    error.setText("");
                } catch (IllegalArgumentException ex) {
                    error.setText(switch (ex.getMessage()) {
                        case "range" -> Text.get("error.range", Text.number(min), Text.number(max));
                        case "move" -> Text.get("error.move");
                        case "integer" -> Text.get("error.integer");
                        case "wholeNumber" -> Text.get("error.wholeNumber");
                        default -> Text.get("error.number");
                    });
                }
            };
            Button apply = button(action, "secondary", commit);
            apply.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
            input.setOnAction(event -> commit.run());
            HBox row = new HBox(7, input, apply);
            row.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(input, Priority.ALWAYS);
            input.setMinWidth(60);
            Label fieldLabel = label(Text.get(title), "field-label");
            fieldLabel.setLabelFor(input);
            error.managedProperty().bind(error.visibleProperty());
            error.visibleProperty().bind(error.textProperty().isNotEmpty());
            getChildren().addAll(fieldLabel, row, error);
        }

        public void setValue(BigDecimal value) {
            BigDecimal normalized = value.stripTrailingZeros();
            BigDecimal absolute = normalized.abs();
            boolean scientific = absolute.signum() != 0 && (absolute.compareTo(new BigDecimal("0.001")) < 0
                    || absolute.compareTo(new BigDecimal("1000000")) >= 0);
            input.setText(Text.decimalInput(scientific ? normalized.toString() : normalized.toPlainString()));
            error.setText("");
        }

        public void clear() {
            input.clear();
            error.setText("");
        }
    }
}
