package com.uxplima.glow.domain;

import java.util.Objects;
import java.util.UUID;

public record GlowProfile(UUID owner, GlowMode mode) {

    public GlowProfile {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(mode, "mode");
    }

    public static GlowProfile off(UUID owner) {
        return new GlowProfile(owner, GlowMode.Off.instance());
    }

    public boolean isGlowing() {
        return !(mode instanceof GlowMode.Off);
    }

    public GlowProfile with(GlowMode newMode) {
        return new GlowProfile(owner, newMode);
    }
}
