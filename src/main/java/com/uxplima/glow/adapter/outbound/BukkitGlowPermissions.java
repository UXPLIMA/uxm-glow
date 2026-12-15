package com.uxplima.glow.adapter.outbound;

import java.util.Objects;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.glow.application.port.GlowPermissions;
import com.uxplima.glow.domain.GlowColour;

public final class BukkitGlowPermissions implements GlowPermissions {

    private static final String COLOUR_NODE = "uxmglow.colour.";
    private static final String CYCLE_NODE = "uxmglow.cycle";

    private final Server server;

    public BukkitGlowPermissions(Server server) {
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    public boolean mayUse(UUID playerId, GlowColour colour) {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(colour, "colour");

        Player player = server.getPlayer(playerId);
        return player != null && player.hasPermission(COLOUR_NODE + colour.id());
    }

    @Override
    public boolean mayCycle(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        Player player = server.getPlayer(playerId);
        return player != null && player.hasPermission(CYCLE_NODE);
    }
}
