package com.uxplima.glow.adapter.outbound;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

import com.uxplima.glow.application.port.GlowDisplay;
import com.uxplima.glow.application.port.GlowPainter;
import com.uxplima.glow.domain.GlowColour;
import com.uxplima.glow.domain.GlowMode;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.scheduler.TaskHandle;

public final class CyclingGlowDisplay implements GlowDisplay, AutoCloseable {

    private static final class Cycling {

        private final GlowMode.Cycle mode;
        private final java.util.concurrent.atomic.AtomicLong step = new java.util.concurrent.atomic.AtomicLong();
        private long nextPaintAtMillis;

        private Cycling(GlowMode.Cycle mode) {
            this.mode = mode;
            this.nextPaintAtMillis = 0L;
        }

        private boolean isDue(long nowMillis) {
            return nowMillis >= nextPaintAtMillis;
        }

        private GlowColour advance(long nowMillis) {
            GlowColour colour = mode.colourAt(step.getAndIncrement());
            nextPaintAtMillis = nowMillis + mode.interval().toMillis();
            return colour;
        }
    }

    private final GlowPainter painter;
    private final LongSupplier clock;
    private final Map<UUID, Cycling> cycling = new ConcurrentHashMap<>();
    private final TaskHandle task;

    public Optional<GlowColour> showing(UUID player) {
        Cycling held = cycling.get(Objects.requireNonNull(player, "player"));
        if (held == null) {
            return Optional.empty();
        }
        return Optional.of(held.mode.colourAt(Math.max(0L, held.step.get() - 1L)));
    }

    public CyclingGlowDisplay(GlowPainter painter, Scheduler scheduler, Duration tick) {
        this(painter, scheduler, tick, System::currentTimeMillis);
    }

    CyclingGlowDisplay(GlowPainter painter, Scheduler scheduler, Duration tick, LongSupplier clock) {
        this.painter = Objects.requireNonNull(painter, "painter");
        this.clock = Objects.requireNonNull(clock, "clock");
        Objects.requireNonNull(scheduler, "scheduler");
        Objects.requireNonNull(tick, "tick");
        if (tick.isZero() || tick.isNegative()) {
            throw new IllegalArgumentException("tick must be positive, got: " + tick);
        }
        this.task = scheduler.globalTimer(tick, tick, handle -> paintDue());
    }

    @Override
    public void show(UUID player, GlowMode mode) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(mode, "mode");

        switch (mode) {
            case GlowMode.Off ignored -> hide(player);
            case GlowMode.Solid solid -> {
                cycling.remove(player);
                painter.paint(player, solid.colour());
            }
            case GlowMode.Cycle cycle -> cycling.put(player, new Cycling(cycle));
        }
    }

    @Override
    public void hide(UUID player) {
        Objects.requireNonNull(player, "player");
        cycling.remove(player);
        painter.unpaint(player);
    }

    @Override
    public void close() {
        task.cancel();
        cycling.clear();
    }

    private void paintDue() {
        if (cycling.isEmpty()) {
            return;
        }
        long now = clock.getAsLong();
        cycling.forEach((player, state) -> {
            if (state.isDue(now)) {
                painter.paint(player, state.advance(now));
            }
        });
    }
}
