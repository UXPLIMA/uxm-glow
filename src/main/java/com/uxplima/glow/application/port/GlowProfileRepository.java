package com.uxplima.glow.application.port;

import java.util.Optional;
import java.util.UUID;

import com.uxplima.glow.domain.GlowProfile;

public interface GlowProfileRepository {

    Optional<GlowProfile> find(UUID owner);

    void save(GlowProfile profile);

    void delete(UUID owner);
}
