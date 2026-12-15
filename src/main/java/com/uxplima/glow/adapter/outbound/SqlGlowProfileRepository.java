package com.uxplima.glow.adapter.outbound;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.glow.application.port.GlowProfileRepository;
import com.uxplima.glow.domain.GlowColour;
import com.uxplima.glow.domain.GlowMode;
import com.uxplima.glow.domain.GlowProfile;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StatementBinder;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import org.slf4j.Logger;

public final class SqlGlowProfileRepository implements GlowProfileRepository, Listener {

    private static final List<String> COLUMNS = List.of("player_id", "mode", "colours", "interval_ms");

    private static final String MODE_SOLID = "SOLID";
    private static final String MODE_CYCLE = "CYCLE";

    private final Database database;
    private final String table;
    private final String select;
    private final String delete;
    private final Scheduler scheduler;
    private final Logger logger;
    private final Map<UUID, GlowProfile> loaded = new ConcurrentHashMap<>();
    private final Set<UUID> here = ConcurrentHashMap.newKeySet();

    private final DataSynchronizer sync;
    private volatile Consumer<UUID> changedElsewhere = player -> {};

    static final String CHANNEL = "uxmglow:profile";

    public SqlGlowProfileRepository(
            Database database, String table, Scheduler scheduler, Logger logger, DataSynchronizer sync) {
        this.sync = Objects.requireNonNull(sync, "sync");
        this.database = Objects.requireNonNull(database, "database");
        this.table = Objects.requireNonNull(table, "table");
        this.select = "SELECT mode, colours, interval_ms FROM " + table + " WHERE player_id = ?";
        this.delete = "DELETE FROM " + table + " WHERE player_id = ?";
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
        sync.subscribe(CHANNEL, this::heard);
    }

    public void whenChangedElsewhere(Consumer<UUID> changed) {
        this.changedElsewhere = Objects.requireNonNull(changed, "changed");
    }

    @Override
    public Optional<GlowProfile> find(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        return Optional.ofNullable(loaded.get(owner));
    }

    @Override
    public void save(GlowProfile profile) {
        Objects.requireNonNull(profile, "profile");
        if (!profile.isGlowing()) {
            delete(profile.owner());
            return;
        }
        loaded.put(profile.owner(), profile);
        scheduler.async(() -> write(profile));
    }

    @Override
    public void delete(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        loaded.remove(owner);
        scheduler.async(() -> {
            try {
                database.inTransaction(
                        sql -> sql.update(delete, statement -> statement.setString(1, owner.toString())));
                tell(owner);
            } catch (RuntimeException writeFailed) {
                logger.warn("Cannot delete the glow of {}", owner, writeFailed);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        UUID player = event.getUniqueId();
        here.add(player);
        try {
            read(player).ifPresent(profile -> loaded.put(player, profile));
        } catch (RuntimeException readFailed) {
            logger.warn("Cannot read the glow of {}; they start with none", player, readFailed);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        here.remove(event.getPlayer().getUniqueId());
        loaded.remove(event.getPlayer().getUniqueId());
    }

    private void tell(UUID owner) {
        try {
            sync.publish(CHANNEL, owner.toString());
        } catch (RuntimeException notTold) {
            logger.warn("Cannot tell the network that the glow of {} changed", owner, notTold);
        }
    }

    private void heard(String message) {
        UUID owner = UUID.fromString(message);
        if (!here.contains(owner)) {
            return;
        }
        Optional<GlowProfile> fresh = read(owner);
        loaded.compute(owner, (ignored, held) -> here.contains(owner) ? fresh.orElse(null) : null);
        changedElsewhere.accept(owner);
    }

    private Optional<GlowProfile> read(UUID owner) {
        return database.transaction(sql -> sql.queryFirst(
                select, statement -> statement.setString(1, owner.toString()), row -> toProfile(owner, row)));
    }

    private void write(GlowProfile profile) {
        String mode = profile.mode() instanceof GlowMode.Cycle ? MODE_CYCLE : MODE_SOLID;
        String colours = coloursOf(profile.mode()).stream().map(GlowColour::id).collect(Collectors.joining(","));
        long intervalMs = profile.mode() instanceof GlowMode.Cycle cycle
                ? cycle.interval().toMillis()
                : 0L;

        String upsert = database.dialect().upsert(table, "player_id", COLUMNS);
        StatementBinder binder = statement -> {
            statement.setString(1, profile.owner().toString());
            statement.setString(2, mode);
            statement.setString(3, colours);
            statement.setLong(4, intervalMs);
        };
        try {
            database.inTransaction(sql -> sql.update(upsert, binder));
            tell(profile.owner());
        } catch (RuntimeException writeFailed) {
            logger.warn("Cannot store the glow of {}", profile.owner(), writeFailed);
        }
    }

    private static List<GlowColour> coloursOf(GlowMode mode) {
        return switch (mode) {
            case GlowMode.Off ignored -> List.of();
            case GlowMode.Solid solid -> List.of(solid.colour());
            case GlowMode.Cycle cycle -> cycle.colours();
        };
    }

    private GlowProfile toProfile(UUID owner, ResultSet row) throws SQLException {
        String mode = row.getString("mode");
        List<GlowColour> colours = parseColours(row.getString("colours"));
        long intervalMs = row.getLong("interval_ms");

        if (MODE_CYCLE.equals(mode) && colours.size() >= 2 && intervalMs > 0L) {
            return new GlowProfile(owner, new GlowMode.Cycle(colours, Duration.ofMillis(intervalMs)));
        }
        if (MODE_SOLID.equals(mode) && colours.size() == 1) {
            return new GlowProfile(owner, new GlowMode.Solid(colours.get(0)));
        }
        logger.warn("Unreadable glow row for {}: mode={} colours={}", owner, mode, colours);
        return GlowProfile.off(owner);
    }

    private static List<GlowColour> parseColours(String stored) {
        List<GlowColour> colours = new ArrayList<>();
        for (String id : Arrays.asList(stored.split(","))) {
            GlowColour.byId(id.trim()).ifPresent(colours::add);
        }
        return List.copyOf(colours);
    }
}
