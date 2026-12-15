package com.uxplima.glow.application.port;

import java.util.UUID;

import com.uxplima.glow.domain.GlowColour;

public interface GlowPainter {

    void paint(UUID player, GlowColour colour);

    void unpaint(UUID player);
}
