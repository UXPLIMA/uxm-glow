package com.uxplima.glow.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.glow.application.port.GlowDisplay;
import com.uxplima.glow.application.port.GlowPermissions;
import com.uxplima.glow.application.port.GlowProfileRepository;
import com.uxplima.glow.domain.GlowMode;
import com.uxplima.glow.domain.GlowProfile;

public final class RestoreGlow {

    private final GlowProfileRepository repository;
    private final GlowDisplay display;
    private final GlowPermissions permissions;

    public RestoreGlow(GlowProfileRepository repository, GlowDisplay display, GlowPermissions permissions) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.display = Objects.requireNonNull(display, "display");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
    }

    public sealed interface Restore {}

    public record Restored(GlowMode mode) implements Restore {

        public Restored {
            Objects.requireNonNull(mode, "mode");
        }
    }

    public record Lapsed() implements Restore {}

    public record Nothing() implements Restore {}

    public Restore run(UUID player) {
        Objects.requireNonNull(player, "player");

        Optional<GlowProfile> stored = repository.find(player);
        if (stored.isEmpty() || !stored.get().isGlowing()) {
            return new Nothing();
        }

        GlowMode mode = stored.get().mode();
        if (!stillPermitted(player, mode)) {
            repository.delete(player);
            return new Lapsed();
        }

        display.show(player, mode);
        return new Restored(mode);
    }

    private boolean stillPermitted(UUID player, GlowMode mode) {
        return switch (mode) {
            case GlowMode.Off ignored -> false;
            case GlowMode.Solid solid -> permissions.mayUse(player, solid.colour());
            case GlowMode.Cycle cycle ->
                permissions.mayCycle(player)
                        && cycle.colours().stream().allMatch(colour -> permissions.mayUse(player, colour));
        };
    }
}
