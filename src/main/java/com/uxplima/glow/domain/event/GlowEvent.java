package com.uxplima.glow.domain.event;

import java.util.UUID;

import com.uxplima.glow.domain.GlowMode;

public sealed interface GlowEvent {

    record GlowChanged(UUID owner, GlowMode previous, GlowMode mode) implements GlowEvent {}

    record GlowCleared(UUID owner, GlowMode previous) implements GlowEvent {}
}
