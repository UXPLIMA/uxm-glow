package com.uxplima.glow.adapter.outbound;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.format.NamedTextColor;

import com.uxplima.glow.application.port.GlowPainter;
import com.uxplima.glow.domain.GlowColour;
import com.uxplima.uxmlib.hud.nametag.NametagContribution;
import com.uxplima.uxmlib.hud.nametag.Nametags;
import com.uxplima.uxmlib.scheduler.Scheduler;

public final class NametagGlowPainter implements GlowPainter {

    public static final String PLUGIN = "uxmGlow";

    private final Server server;
    private final Scheduler scheduler;
    private final Nametags nametags;

    private final java.util.Set<UUID> painted = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public NametagGlowPainter(Server server, Scheduler scheduler, Nametags nametags) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.nametags = Objects.requireNonNull(nametags, "nametags");
    }

    @Override
    public void paint(UUID playerId, GlowColour colour) {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(colour, "colour");

        NamedTextColor named = NamedTextColor.NAMES.value(colour.id());
        if (named == null) {
            return;
        }
        withPlayer(playerId, player -> {
            nametags.contribute(player, NametagContribution.color(PLUGIN, NametagContribution.DEFAULT_PRIORITY, named));
            player.setGlowing(true);
            painted.add(playerId);
        });
    }

    @Override
    public void unpaint(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");

        painted.remove(playerId);
        withPlayer(playerId, player -> {
            nametags.withdraw(player, PLUGIN);
            player.setGlowing(false);
        });
    }

    public void close() {
        for (UUID id : java.util.Set.copyOf(painted)) {
            org.bukkit.entity.@org.jspecify.annotations.Nullable Player player = server.getPlayer(id);
            if (player != null) {
                nametags.withdraw(player, PLUGIN);
                player.setGlowing(false);
            }
        }
        painted.clear();
    }

    private void withPlayer(UUID playerId, Consumer<Player> action) {
        Player player = server.getPlayer(playerId);
        if (player == null) {
            return;
        }
        scheduler.entity(player, () -> {
            Player current = server.getPlayer(playerId);
            if (current != null) {
                action.accept(current);
            }
        });
    }
}
