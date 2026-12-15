package com.uxplima.glow.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.glow.application.port.GlowDisplay;
import com.uxplima.glow.application.port.GlowProfileRepository;
import com.uxplima.glow.domain.GlowMode;
import com.uxplima.glow.domain.GlowProfile;
import com.uxplima.glow.domain.event.GlowEvent;

public final class ClearGlow {

    private final GlowProfileRepository repository;
    private final GlowDisplay display;

    public ClearGlow(GlowProfileRepository repository, GlowDisplay display) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.display = Objects.requireNonNull(display, "display");
    }

    public Optional<GlowEvent.GlowCleared> run(UUID player) {
        Objects.requireNonNull(player, "player");

        Optional<GlowProfile> stored = repository.find(player);
        if (stored.isEmpty() || !stored.get().isGlowing()) {
            return Optional.empty();
        }

        GlowMode previous = stored.get().mode();
        repository.delete(player);
        display.hide(player);
        return Optional.of(new GlowEvent.GlowCleared(player, previous));
    }
}
