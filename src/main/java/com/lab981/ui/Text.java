package com.lab981.ui;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.scene.image.Image;

public final class Text {
    private static final Locale LOCALE = selectLocale(System.getProperty("lab981.locale",
            System.getenv().getOrDefault("LAB981_LOCALE", "pt-BR")));

    static Locale selectLocale(String tag) {
        return Locale.forLanguageTag(tag).getLanguage().equals("pt") ? Locale.forLanguageTag("pt-BR") : Locale.ENGLISH;
    }

    public static String decimalInput(String value) {
        return value.replace('.', DecimalFormatSymbols.getInstance(LOCALE).getDecimalSeparator());
    }

    public static String canonicalInput(String value) {
        if (DecimalFormatSymbols.getInstance(LOCALE).getDecimalSeparator() == ',') {
            if (value.contains(".")) throw new IllegalArgumentException("number");
            return value.replace(',', '.');
        }
        return value;
    }
    private static final ResourceBundle BUNDLE = ResourceBundle.getBundle("com.lab981.messages", LOCALE);

    private static final java.util.Map<String, Image> IMAGES = new java.util.concurrent.ConcurrentHashMap<>();

    private Text() {}

    public static String get(String key, Object... args) {
        return new MessageFormat(BUNDLE.getString(key), LOCALE).format(args);
    }

    public static String number(BigDecimal value) {
        BigDecimal absolute = value.abs();
        String pattern = (absolute.signum() != 0 && absolute.compareTo(new BigDecimal("0.001")) < 0)
                || absolute.compareTo(new BigDecimal("1000000")) >= 0
                ? "0.######E0" : "0.######";
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(LOCALE)).format(value);
    }

    public static String number(double value) {
        return number(BigDecimal.valueOf(value));
    }

    public static String axis(double value) {
        return number(BigDecimal.valueOf(value).round(new java.math.MathContext(4)));
    }

    public static String meters(BigDecimal value) {
        return number(value) + " m";
    }

    public static Image image(String filename) {
        return IMAGES.computeIfAbsent(filename, name -> new Image(java.util.Objects.requireNonNull(
                Text.class.getResourceAsStream("/com/lab981/images/" + name))));
    }
}
