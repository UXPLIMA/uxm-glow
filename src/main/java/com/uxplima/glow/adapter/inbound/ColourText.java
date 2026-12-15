package com.uxplima.glow.adapter.inbound;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;

import com.uxplima.glow.domain.GlowColour;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Typography;

public final class ColourText {

    private final Styler styler;
    private final Messages messages;

    public ColourText(Styler styler, Messages messages) {
        this.styler = Objects.requireNonNull(styler, "styler");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    public Component of(Audience viewer, GlowColour colour) {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(colour, "colour");
        return Component.text(letters(viewer, name(colour)), textColour(colour));
    }

    public String plain(Audience viewer, GlowColour colour) {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(colour, "colour");
        return letters(viewer, name(colour));
    }

    public Component list(Audience viewer, List<GlowColour> colours) {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(colours, "colours");
        return Component.join(
                JoinConfiguration.commas(true),
                colours.stream().map(colour -> of(viewer, colour)).collect(Collectors.toList()));
    }

    private String letters(Audience viewer, String text) {
        return Typography.apply(text, styler.theme().smallCaps(messages.localeOf(viewer)));
    }

    public static NamedTextColor textColour(GlowColour colour) {
        Objects.requireNonNull(colour, "colour");
        NamedTextColor named = NamedTextColor.NAMES.value(colour.id());
        if (named == null) {
            throw new IllegalStateException("no named colour for " + colour.id());
        }
        return named;
    }

    public static String name(GlowColour colour) {
        Objects.requireNonNull(colour, "colour");
        StringBuilder out = new StringBuilder(colour.id().length());
        boolean startOfWord = true;
        for (char character : colour.id().toCharArray()) {
            if (character == '_') {
                out.append(' ');
                startOfWord = true;
                continue;
            }
            out.append(startOfWord ? Character.toUpperCase(character) : character);
            startOfWord = false;
        }
        return out.toString();
    }

    public static String id(GlowColour colour) {
        Objects.requireNonNull(colour, "colour");
        return colour.id().toLowerCase(Locale.ROOT);
    }
}
