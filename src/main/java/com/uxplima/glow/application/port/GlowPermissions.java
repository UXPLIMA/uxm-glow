package com.uxplima.glow.application.port;

import java.util.UUID;

import com.uxplima.glow.domain.GlowColour;

public interface GlowPermissions {

    boolean mayUse(UUID player, GlowColour colour);

    boolean mayCycle(UUID player);
}
