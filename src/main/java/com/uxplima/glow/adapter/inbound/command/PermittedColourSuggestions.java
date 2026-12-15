package com.uxplima.glow.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import org.bukkit.entity.Player;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.glow.application.port.GlowPermissions;
import com.uxplima.glow.domain.GlowColour;

public final class PermittedColourSuggestions implements com.uxplima.uxmlib.command.annotation.SuggestionSource {

    public static final String KEY = "glow-colours";

    private final GlowPermissions permissions;

    public PermittedColourSuggestions(GlowPermissions permissions) {
        this.permissions = Objects.requireNonNull(permissions, "permissions");
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        if (!(context.getSource().getSender() instanceof Player player)) {
            return builder.buildFuture();
        }

        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        int lastComma = typed.lastIndexOf(',');
        String prefix = lastComma < 0 ? "" : typed.substring(0, lastComma + 1);
        String partial = typed.substring(lastComma + 1);

        for (GlowColour colour : GlowColour.values()) {
            if (colour.id().startsWith(partial) && permissions.mayUse(player.getUniqueId(), colour)) {
                builder.suggest(prefix + colour.id());
            }
        }
        return builder.buildFuture();
    }
}
