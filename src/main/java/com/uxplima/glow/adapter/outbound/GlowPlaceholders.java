package com.uxplima.glow.adapter.outbound;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import org.bukkit.OfflinePlayer;

import com.uxplima.glow.adapter.inbound.ColourText;
import com.uxplima.glow.application.port.GlowProfileRepository;
import com.uxplima.glow.domain.GlowColour;
import com.uxplima.glow.domain.GlowMode;
import com.uxplima.glow.domain.GlowProfile;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderProvider;
import org.jspecify.annotations.Nullable;

public final class GlowPlaceholders implements PlaceholderProvider {

    public static final String IDENTIFIER = "uxmglow";

    private static final String NOTHING = "";

    private final GlowProfileRepository repository;
    private final Function<UUID, Optional<GlowColour>> showing;

    public GlowPlaceholders(GlowProfileRepository repository, Function<UUID, Optional<GlowColour>> showing) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.showing = Objects.requireNonNull(showing, "showing");
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String parameter) {
        if (player == null) {
            return null;
        }
        Optional<GlowProfile> profile = repository.find(player.getUniqueId());
        GlowMode mode = profile.map(GlowProfile::mode).orElseGet(GlowMode.Off::instance);

        return switch (parameter.toLowerCase(Locale.ROOT)) {
            case "glowing" -> String.valueOf(!(mode instanceof GlowMode.Off));
            case "mode" -> modeOf(mode);
            case "colour", "color" ->
                colourOf(player.getUniqueId(), mode).map(ColourText::name).orElse(NOTHING);
            case "colour_id", "color_id" ->
                colourOf(player.getUniqueId(), mode).map(GlowColour::id).orElse(NOTHING);
            case "tag" ->
                colourOf(player.getUniqueId(), mode)
                        .map(colour -> "<" + colour.id() + ">")
                        .orElse(NOTHING);
            default -> null;
        };
    }

    private static String modeOf(GlowMode mode) {
        return switch (mode) {
            case GlowMode.Off ignored -> NOTHING;
            case GlowMode.Solid ignored -> "solid";
            case GlowMode.Cycle ignored -> "cycle";
        };
    }

    private Optional<GlowColour> colourOf(UUID player, GlowMode mode) {
        return switch (mode) {
            case GlowMode.Off ignored -> Optional.empty();
            case GlowMode.Solid solid -> Optional.of(solid.colour());
            case GlowMode.Cycle cycle -> showing.apply(player).or(() -> Optional.of(cycle.colourAt(0)));
        };
    }
}
