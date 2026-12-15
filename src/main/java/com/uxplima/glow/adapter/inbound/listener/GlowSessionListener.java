package com.uxplima.glow.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.glow.adapter.inbound.GlowMoments;
import com.uxplima.glow.adapter.outbound.PluginSettings;
import com.uxplima.glow.application.RestoreGlow;
import com.uxplima.glow.application.port.GlowDisplay;
import com.uxplima.uxmlib.scheduler.Scheduler;

public final class GlowSessionListener implements Listener {

    private final RestoreGlow restoreGlow;
    private final GlowDisplay display;
    private final Scheduler scheduler;
    private final PluginSettings settings;
    private final GlowMoments moments;

    public GlowSessionListener(
            RestoreGlow restoreGlow,
            GlowDisplay display,
            Scheduler scheduler,
            PluginSettings settings,
            GlowMoments moments) {
        this.restoreGlow = Objects.requireNonNull(restoreGlow, "restoreGlow");
        this.display = Objects.requireNonNull(display, "display");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.moments = Objects.requireNonNull(moments, "moments");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        scheduler.entityLater(player, java.time.Duration.ofMillis(50L), () -> tell(player));
    }

    private void tell(Player player) {
        switch (restoreGlow.run(player.getUniqueId())) {
            case RestoreGlow.Restored ignored ->
                moments.fire(player, settings.current().effects().restored());
            case RestoreGlow.Lapsed ignored ->
                moments.fire(player, settings.current().effects().lapsed());
            case RestoreGlow.Nothing ignored -> {}
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        display.hide(event.getPlayer().getUniqueId());
    }
}
