package com.uxplima.glow.domain;

import java.util.Locale;
import java.util.Optional;

public enum GlowColour {
    BLACK("black"),
    DARK_BLUE("dark_blue"),
    DARK_GREEN("dark_green"),
    DARK_AQUA("dark_aqua"),
    DARK_RED("dark_red"),
    DARK_PURPLE("dark_purple"),
    GOLD("gold"),
    GRAY("gray"),
    DARK_GRAY("dark_gray"),
    BLUE("blue"),
    GREEN("green"),
    AQUA("aqua"),
    RED("red"),
    LIGHT_PURPLE("light_purple"),
    YELLOW("yellow"),
    WHITE("white");

    private final String id;

    GlowColour(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<GlowColour> byId(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String normalised = value.trim().toLowerCase(Locale.ROOT);
        for (GlowColour colour : values()) {
            if (colour.id.equals(normalised)) {
                return Optional.of(colour);
            }
        }
        return Optional.empty();
    }
}
