package com.uxplima.glow.application.port;

import java.util.UUID;

import com.uxplima.glow.domain.GlowMode;

public interface GlowDisplay {

    void show(UUID player, GlowMode mode);

    void hide(UUID player);
}
