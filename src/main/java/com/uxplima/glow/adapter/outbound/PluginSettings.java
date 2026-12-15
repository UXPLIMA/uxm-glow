package com.uxplima.glow.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import org.jspecify.annotations.Nullable;

public final class PluginSettings {

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        return HoconConfig.load(file).mergeDefaults("config.conf", resources);
    }

    public record Cycle(Duration tick, Duration minimumInterval, Duration defaultInterval, int maximumColours) {

        public Cycle {
            Objects.requireNonNull(tick, "tick");
            Objects.requireNonNull(minimumInterval, "minimumInterval");
            Objects.requireNonNull(defaultInterval, "defaultInterval");
            requirePositive("cycle.tick", tick);
            requirePositive("cycle.minimum-interval", minimumInterval);
            requirePositive("cycle.default-interval", defaultInterval);
            if (maximumColours < 2) {
                throw new IllegalArgumentException("cycle.maximum-colours must be at least 2, got: " + maximumColours);
            }
            if (defaultInterval.compareTo(minimumInterval) < 0) {
                throw new IllegalArgumentException(
                        "cycle.default-interval must not be shorter than cycle.minimum-interval");
            }
        }

        private static void requirePositive(String path, Duration value) {
            if (value.isZero() || value.isNegative()) {
                throw new IllegalArgumentException(path + " must be positive, got: " + value);
            }
        }
    }

    public record Effects(
            List<String> set, List<String> cycling, List<String> cleared, List<String> restored, List<String> lapsed) {

        public Effects {
            set = List.copyOf(Objects.requireNonNull(set, "set"));
            cycling = List.copyOf(Objects.requireNonNull(cycling, "cycling"));
            cleared = List.copyOf(Objects.requireNonNull(cleared, "cleared"));
            restored = List.copyOf(Objects.requireNonNull(restored, "restored"));
            lapsed = List.copyOf(Objects.requireNonNull(lapsed, "lapsed"));
        }
    }

    public record Snapshot(
            LanguageSettings language, StorageSettings storage, Duration syncEvery, Cycle cycle, Effects effects) {

        public Snapshot {
            Objects.requireNonNull(language, "language");
            Objects.requireNonNull(storage, "storage");
            Objects.requireNonNull(syncEvery, "syncEvery");
            Objects.requireNonNull(cycle, "cycle");
            Objects.requireNonNull(effects, "effects");
        }
    }

    private final Path file;

    private volatile Snapshot current;

    public PluginSettings(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.current = read();
    }

    public Snapshot current() {
        return current;
    }

    private final List<Runnable> afterReload = new ArrayList<>();

    public void afterReload(Runnable action) {
        afterReload.add(Objects.requireNonNull(action, "action"));
    }

    public void reload() {
        this.current = read();
        for (Runnable action : afterReload) {
            action.run();
        }
    }

    private Snapshot read() {
        HoconConfig config = HoconConfig.load(file);
        return new Snapshot(
                language(config),
                readStorage(config),
                DataSynchronizers.every(config, "storage"),
                readCycle(config),
                readEffects(config));
    }

    private static final String ON_SOUND = "[sound] block.amethyst_block_chime 0.6 1.4";

    private static final String OFF_SOUND = "[sound] block.amethyst_block_break 0.5 0.9";

    private static Effects readEffects(HoconConfig config) {
        return new Effects(
                readActions(config, "set", List.of("[message] @glow.set", ON_SOUND)),
                readActions(config, "cycling", List.of("[message] @glow.cycling", ON_SOUND)),
                readActions(config, "cleared", List.of("[message] @glow.cleared", OFF_SOUND)),
                readActions(config, "restored", List.of("[message] @glow.restored")),
                readActions(config, "lapsed", List.of("[message] @glow.lapsed")));
    }

    private static List<String> readActions(HoconConfig config, String name, List<String> shipped) {
        if (config.nodeAt("effects", name).virtual()) {
            return shipped;
        }
        return List.copyOf(config.getList("effects." + name, String.class));
    }

    private static StorageSettings readStorage(HoconConfig config) {
        return StorageSettings.read(config, "storage", "glow.db", "uxmglow_");
    }

    private Cycle readCycle(HoconConfig config) {
        return new Cycle(
                Duration.ofMillis(config.getLong("cycle.tick-ms", 250L)),
                Duration.ofMillis(config.getLong("cycle.minimum-interval-ms", 250L)),
                Duration.ofMillis(config.getLong("cycle.default-interval-ms", 1000L)),
                config.getInt("cycle.maximum-colours", 8));
    }

    private static LanguageSettings language(HoconConfig config) {
        return new LanguageSettings(
                localeOf(config.getString("language.default", "en"), Locale.ENGLISH),
                config.getBoolean("language.follow-client", true),
                forcedLocale(config.getString("language.force", "")));
    }

    private static @Nullable Locale forcedLocale(String tag) {
        return tag.isBlank() ? null : localeOf(tag, Locale.ENGLISH);
    }

    private static Locale localeOf(String tag, Locale fallback) {
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        return locale.getLanguage().isEmpty() ? fallback : locale;
    }
}
