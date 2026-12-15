package com.uxplima.glow.domain;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

public sealed interface GlowMode {

    record Off() implements GlowMode {

        private static final Off INSTANCE = new Off();

        public static Off instance() {
            return INSTANCE;
        }
    }

    record Solid(GlowColour colour) implements GlowMode {

        public Solid {
            Objects.requireNonNull(colour, "colour");
        }
    }

    record Cycle(List<GlowColour> colours, Duration interval) implements GlowMode {

        public Cycle {
            Objects.requireNonNull(colours, "colours");
            Objects.requireNonNull(interval, "interval");
            if (colours.size() < 2) {
                throw new IllegalArgumentException("a cycle needs at least two colours, got: " + colours.size());
            }
            if (interval.isZero() || interval.isNegative()) {
                throw new IllegalArgumentException("interval must be positive, got: " + interval);
            }
            colours = List.copyOf(colours);
        }

        public GlowColour colourAt(long step) {
            int index = Math.floorMod(step, colours.size());
            return colours.get(index);
        }
    }
}
