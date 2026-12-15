package com.uxplima.glow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.uxplima.glow.application.port.GlowDisplay;
import com.uxplima.glow.application.port.GlowPermissions;
import com.uxplima.glow.application.port.GlowProfileRepository;
import com.uxplima.glow.domain.GlowColour;
import com.uxplima.glow.domain.GlowMode;
import com.uxplima.glow.domain.GlowProfile;
import com.uxplima.glow.domain.event.GlowEvent;
import org.junit.jupiter.api.Test;

class GlowFlowTest {

    private static final Duration SECOND = Duration.ofSeconds(1);

    private final UUID alex = UUID.randomUUID();
    private final Map<UUID, GlowProfile> stored = new HashMap<>();
    private final Map<UUID, GlowMode> shown = new HashMap<>();
    private final Set<GlowColour> allowed = new HashSet<>();
    private boolean mayCycle;

    private final GlowProfileRepository repository = new GlowProfileRepository() {
        @Override
        public Optional<GlowProfile> find(UUID owner) {
            return Optional.ofNullable(stored.get(owner));
        }

        @Override
        public void save(GlowProfile profile) {
            stored.put(profile.owner(), profile);
        }

        @Override
        public void delete(UUID owner) {
            stored.remove(owner);
        }
    };
    private final GlowDisplay display = new GlowDisplay() {
        @Override
        public void show(UUID player, GlowMode mode) {
            shown.put(player, mode);
        }

        @Override
        public void hide(UUID player) {
            shown.remove(player);
        }
    };
    private final GlowPermissions permissions = new GlowPermissions() {
        @Override
        public boolean mayUse(UUID player, GlowColour colour) {
            return allowed.contains(colour);
        }

        @Override
        public boolean mayCycle(UUID player) {
            return mayCycle;
        }
    };

    private SetGlow set() {
        return new SetGlow(repository, display, permissions);
    }

    @Test
    void aPermittedColourIsSavedAndShown() {
        allowed.add(GlowColour.GOLD);

        SetGlow.Outcome outcome = set().solid(alex, GlowColour.GOLD);

        assertThat(outcome)
                .isEqualTo(new SetGlow.Outcome.Applied(
                        new GlowEvent.GlowChanged(alex, GlowMode.Off.instance(), new GlowMode.Solid(GlowColour.GOLD))));
        assertThat(shown).containsEntry(alex, new GlowMode.Solid(GlowColour.GOLD));
        assertThat(repository.find(alex))
                .hasValueSatisfying(profile -> assertThat(profile.isGlowing()).isTrue());
    }

    @Test
    void aColourThePlayerLacksIsRefused() {
        assertThat(set().solid(alex, GlowColour.RED)).isEqualTo(new SetGlow.Outcome.NotPermitted(GlowColour.RED));
        assertThat(stored).isEmpty();
        assertThat(shown).isEmpty();
    }

    @Test
    void aCycleNeedsTheCyclePermissionAndEveryColourInIt() {
        allowed.add(GlowColour.RED);
        List<GlowColour> colours = List.of(GlowColour.RED, GlowColour.BLUE);

        assertThat(set().cycle(alex, colours, SECOND)).isEqualTo(new SetGlow.Outcome.CycleNotPermitted());
        mayCycle = true;
        assertThat(set().cycle(alex, colours, SECOND)).isEqualTo(new SetGlow.Outcome.NotPermitted(GlowColour.BLUE));
        allowed.add(GlowColour.BLUE);
        assertThat(set().cycle(alex, colours, SECOND)).isInstanceOf(SetGlow.Outcome.Applied.class);
    }

    @Test
    void clearingHidesTheGlowAndSaysWhatItWas() {
        allowed.add(GlowColour.GOLD);
        set().solid(alex, GlowColour.GOLD);
        ClearGlow clear = new ClearGlow(repository, display);

        assertThat(clear.run(alex)).contains(new GlowEvent.GlowCleared(alex, new GlowMode.Solid(GlowColour.GOLD)));
        assertThat(shown).isEmpty();
        assertThat(clear.run(alex)).isEmpty();
    }

    @Test
    void onJoinAGlowThePlayerStillHoldsComesBack() {
        allowed.add(GlowColour.GOLD);
        set().solid(alex, GlowColour.GOLD);
        shown.clear();

        assertThat(new RestoreGlow(repository, display, permissions).run(alex))
                .isEqualTo(new RestoreGlow.Restored(new GlowMode.Solid(GlowColour.GOLD)));
        assertThat(shown).containsKey(alex);
    }

    @Test
    void onJoinAGlowThePlayerLostIsForgotten() {
        mayCycle = true;
        allowed.addAll(List.of(GlowColour.RED, GlowColour.BLUE));
        set().cycle(alex, List.of(GlowColour.RED, GlowColour.BLUE), SECOND);
        allowed.remove(GlowColour.BLUE);
        shown.clear();

        assertThat(new RestoreGlow(repository, display, permissions).run(alex)).isEqualTo(new RestoreGlow.Lapsed());
        assertThat(stored).isEmpty();
        assertThat(shown).isEmpty();
        assertThat(new RestoreGlow(repository, display, permissions).run(alex)).isEqualTo(new RestoreGlow.Nothing());
    }

    @Test
    void aCycleStepsThroughItsColoursAndWrapsAround() {
        GlowMode.Cycle cycle = new GlowMode.Cycle(List.of(GlowColour.RED, GlowColour.GOLD, GlowColour.BLUE), SECOND);

        assertThat(List.of(0L, 1L, 2L, 3L, -1L).stream().map(cycle::colourAt).toList())
                .containsExactly(GlowColour.RED, GlowColour.GOLD, GlowColour.BLUE, GlowColour.RED, GlowColour.BLUE);
        assertThatThrownBy(() -> new GlowMode.Cycle(List.of(GlowColour.RED), SECOND))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GlowMode.Cycle(List.of(GlowColour.RED, GlowColour.BLUE), Duration.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aColourIsReadByItsVanillaName() {
        assertThat(GlowColour.byId(" Dark_Aqua ")).contains(GlowColour.DARK_AQUA);
        assertThat(GlowColour.byId("pink")).isEmpty();
    }
}
