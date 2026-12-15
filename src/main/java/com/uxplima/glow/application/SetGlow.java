package com.uxplima.glow.application;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.uxplima.glow.application.port.GlowDisplay;
import com.uxplima.glow.application.port.GlowPermissions;
import com.uxplima.glow.application.port.GlowProfileRepository;
import com.uxplima.glow.domain.GlowColour;
import com.uxplima.glow.domain.GlowMode;
import com.uxplima.glow.domain.GlowProfile;
import com.uxplima.glow.domain.event.GlowEvent;

public final class SetGlow {

    private final GlowProfileRepository repository;
    private final GlowDisplay display;
    private final GlowPermissions permissions;

    public SetGlow(GlowProfileRepository repository, GlowDisplay display, GlowPermissions permissions) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.display = Objects.requireNonNull(display, "display");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
    }

    public sealed interface Outcome {

        record Applied(GlowEvent.GlowChanged fact) implements Outcome {}

        record NotPermitted(GlowColour colour) implements Outcome {}

        record CycleNotPermitted() implements Outcome {}
    }

    public Outcome solid(UUID player, GlowColour colour) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(colour, "colour");

        if (!permissions.mayUse(player, colour)) {
            return new Outcome.NotPermitted(colour);
        }
        return store(player, new GlowMode.Solid(colour));
    }

    public Outcome cycle(UUID player, List<GlowColour> colours, java.time.Duration interval) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(colours, "colours");
        Objects.requireNonNull(interval, "interval");

        if (!permissions.mayCycle(player)) {
            return new Outcome.CycleNotPermitted();
        }
        for (GlowColour colour : colours) {
            if (!permissions.mayUse(player, colour)) {
                return new Outcome.NotPermitted(colour);
            }
        }
        return store(player, new GlowMode.Cycle(colours, interval));
    }

    private Outcome store(UUID player, GlowMode mode) {
        GlowProfile existing = repository.find(player).orElseGet(() -> GlowProfile.off(player));
        GlowMode previous = existing.mode();

        repository.save(existing.with(mode));
        display.show(player, mode);

        return new Outcome.Applied(new GlowEvent.GlowChanged(player, previous, mode));
    }
}
