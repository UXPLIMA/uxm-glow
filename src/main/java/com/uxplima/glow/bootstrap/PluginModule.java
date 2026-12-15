package com.uxplima.glow.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.glow.adapter.inbound.ColourText;
import com.uxplima.glow.adapter.inbound.GlowMoments;
import com.uxplima.glow.adapter.inbound.command.AdminCommand;
import com.uxplima.glow.adapter.inbound.command.GlowCommand;
import com.uxplima.glow.adapter.inbound.command.LanguageSuggestions;
import com.uxplima.glow.adapter.inbound.command.PermittedColourSuggestions;
import com.uxplima.glow.adapter.inbound.gui.GlowMenu;
import com.uxplima.glow.adapter.inbound.gui.TintedIcons;
import com.uxplima.glow.adapter.inbound.gui.Windows;
import com.uxplima.glow.adapter.inbound.listener.GlowSessionListener;
import com.uxplima.glow.adapter.inbound.listener.LanguageListener;
import com.uxplima.glow.adapter.outbound.BukkitGlowPermissions;
import com.uxplima.glow.adapter.outbound.CyclingGlowDisplay;
import com.uxplima.glow.adapter.outbound.GlowPlaceholders;
import com.uxplima.glow.adapter.outbound.NametagGlowPainter;
import com.uxplima.glow.adapter.outbound.PluginHealth;
import com.uxplima.glow.adapter.outbound.PluginSettings;
import com.uxplima.glow.adapter.outbound.SqlGlowProfileRepository;
import com.uxplima.glow.application.ClearGlow;
import com.uxplima.glow.application.RestoreGlow;
import com.uxplima.glow.application.SetGlow;
import com.uxplima.glow.application.message.Keys;
import com.uxplima.glow.application.port.GlowDisplay;
import com.uxplima.glow.application.port.GlowPermissions;
import com.uxplima.glow.application.port.GlowProfileRepository;
import com.uxplima.uxmlib.bedrock.BedrockDetector;
import com.uxplima.uxmlib.bedrock.BedrockScreen;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandLine;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.config.ClasspathFiles;
import com.uxplima.uxmlib.content.ContentHooks;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.gui.CatalogueWords;
import com.uxplima.uxmlib.gui.Guis;
import com.uxplima.uxmlib.gui.style.MenuSoundsFile;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderExpansions;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderRegistry;
import com.uxplima.uxmlib.hud.nametag.NametagListener;
import com.uxplima.uxmlib.hud.nametag.NametagRegistry;
import com.uxplima.uxmlib.hud.nametag.Nametags;
import com.uxplima.uxmlib.hud.nametag.ScoreboardNametagSink;
import com.uxplima.uxmlib.hud.nametag.SharedNametags;
import com.uxplima.uxmlib.menu.MenuBasics;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.binding.MenuPlaceholders;
import com.uxplima.uxmlib.menu.providers.IconProviderRegistry;
import com.uxplima.uxmlib.menu.providers.IconProviders;
import com.uxplima.uxmlib.menu.render.ItemRenderer;
import com.uxplima.uxmlib.menu.render.MenuRenderer;
import com.uxplima.uxmlib.menu.runtime.MenuListener;
import com.uxplima.uxmlib.menu.spec.MenuSpec;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.migration.MigrationResources;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StorageCopy;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.FilePlayerLanguages;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageResolver;
import com.uxplima.uxmlib.text.language.LanguageServices;
import com.uxplima.uxmlib.text.language.Languages;
import com.uxplima.uxmlib.text.message.LocaleSource;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;

final class PluginModule {

    private static final String THEME_FOLDER = "uxmTheme";

    private static final String MENUS = "menus";

    private static final int PICKER_ROWS = 5;

    private static final String MESSAGES = "messages";

    private static final String MIGRATIONS = "db/migration";
    private static final String PROFILE = "profile";

    private final JavaPlugin plugin;
    private final PluginSettings settings;

    private @Nullable Styler styler;

    private @Nullable Runnable unpublish;

    private @Nullable NametagGlowPainter painter;

    private @Nullable Messages messages;

    private @Nullable FilePlayerLanguages store;

    private @Nullable LanguageResolver resolver;

    private @Nullable Languages languages;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle saveTask;

    private static final java.time.Duration SAVE_PERIOD = java.time.Duration.ofMinutes(5L);

    private @Nullable Menus menus;
    private @Nullable MenuListener menuClicks;
    private @Nullable Windows windows;

    private @org.jspecify.annotations.Nullable Database database;
    private com.uxplima.uxmlib.storage.sql.@org.jspecify.annotations.Nullable StorageSettings storageOpened;

    private @org.jspecify.annotations.Nullable DataSynchronizer sync;

    private boolean placeholdersPublished;
    private @org.jspecify.annotations.Nullable CyclingGlowDisplay display;
    private @org.jspecify.annotations.Nullable Nametags nametags;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Path dataFolder = plugin.getDataFolder().toPath();
        extractDefaults(dataFolder);
        this.settings = new PluginSettings(dataFolder.resolve("config.conf"));
    }

    void wire() {
        Operands.readingSkills(ContentHooks.skillLevels(plugin.getServer()));
        Path dataFolder = plugin.getDataFolder().toPath();
        Scheduler scheduler = new PaperScheduler(plugin);
        this.languages = readLanguages();
        reportLanguageProblems();

        FilePlayerLanguages chosen =
                FilePlayerLanguages.loadedFrom(plugin.getDataFolder().toPath().resolve("languages.conf"));
        this.store = chosen;

        LanguageResolver languageResolver =
                new LanguageResolver(() -> settings.current().language(), chosen, LanguageServices::registered);
        this.resolver = languageResolver;
        LanguageChoices choices = new LanguageChoices(
                this::foundLocales, languageResolver, settings.current().language());

        Messages messages = buildMessages(languageResolver);
        this.messages = messages;
        settings.afterReload(this::reloadMessages);
        Guis.install(plugin, scheduler);

        Database openDatabase = openDatabase();
        this.database = openDatabase;
        DataSynchronizer sync = DataSynchronizers.forStore(
                settings.current().storage(),
                openDatabase,
                scheduler,
                settings.current().syncEvery());
        this.sync = sync;

        GlowPermissions permissions = new BukkitGlowPermissions(plugin.getServer());
        Nametags nametags = buildNametagRegistry(scheduler);
        this.nametags = nametags;
        NametagGlowPainter painter = new NametagGlowPainter(plugin.getServer(), scheduler, nametags);
        this.painter = painter;
        CyclingGlowDisplay cyclingDisplay = new CyclingGlowDisplay(
                painter, scheduler, settings.current().cycle().tick());
        this.display = cyclingDisplay;
        GlowDisplay glowDisplay = cyclingDisplay;

        SqlGlowProfileRepository repository = new SqlGlowProfileRepository(
                openDatabase, settings.current().storage().table(PROFILE), scheduler, plugin.getSLF4JLogger(), sync);
        GlowProfileRepository profiles = repository;

        SetGlow setGlow = new SetGlow(profiles, glowDisplay, permissions);
        ClearGlow clearGlow = new ClearGlow(profiles, glowDisplay);
        RestoreGlow restoreGlow = new RestoreGlow(profiles, glowDisplay, permissions);
        repository.whenChangedElsewhere(changed -> {
            org.bukkit.entity.Player player = plugin.getServer().getPlayer(changed);
            if (player != null) {
                scheduler.entity(player, () -> {
                    if (restoreGlow.run(changed) instanceof RestoreGlow.Nothing) {
                        glowDisplay.hide(changed);
                    }
                });
            }
        });

        ColourText colours = new ColourText(styler(), messages);

        MenuBindings bindings = new MenuBindings();
        IconProviderRegistry icons = new IconProviderRegistry();
        icons.register(new TintedIcons());
        MenuRenderer renderer = new MenuRenderer(
                new ItemRenderer(
                        new CatalogueWords(messages, styler()),
                        () -> styler().theme(),
                        bindings.placeholders(),
                        IconProviders.defaults().withRuntime(icons)),
                bindings.conditions());
        Menus engine = Menus.builder(renderer, scheduler, bindings.lists())
                .openRegistries(bindings.actions(), bindings.conditions())
                // pair every open falls through to a chest and a Bedrock player is left with a
                .bedrock(BedrockDetector.forServer(plugin.getServer()), BedrockScreen.forServer(plugin.getServer()))
                .build();
        this.menus = engine;
        MenuBasics.register(bindings, engine);
        MenuPlaceholders.registerPaging(bindings.placeholders());
        MenuSoundsFile menuSounds =
                MenuSoundsFile.read(plugin.getDataFolder().toPath().resolve("config.conf"), "menu.sounds");
        settings.afterReload(menuSounds::reload);
        MenuListener clicks = MenuListener.builder(
                        renderer, bindings.actions(), bindings.conditions(), scheduler, plugin)
                .feedback(menuSounds)
                .build();
        clicks.install();
        this.menuClicks = clicks;
        Windows openWindows = new Windows(engine, messages, dataFolder, Log.of(plugin.getLogger()));
        this.windows = openWindows;

        GlowMoments moments = new GlowMoments(plugin.getServer(), scheduler, messages, styler());
        GlowMenu menu = new GlowMenu(
                bindings, openWindows, messages, colours, permissions, profiles, setGlow, clearGlow, settings, moments);
        readWindows();
        for (String unanswered : bindings.validate(openWindows.specs())) {
            plugin.getSLF4JLogger().warn("A window file names '{}', and nothing answers it.", unanswered);
        }
        for (MenuSpec spec : openWindows.specs()) {
            for (String button : Windows.overwritten(spec)) {
                plugin.getSLF4JLogger()
                        .warn("'{}' sits in a slot the list is paged through, so a page turn writes over it.", button);
            }
        }

        plugin.getServer().getPluginManager().registerEvents(repository, plugin);
        plugin.getServer().getPluginManager().registerEvents(new NametagListener(nametags), plugin);
        plugin.getServer()
                .getPluginManager()
                .registerEvents(
                        new GlowSessionListener(restoreGlow, glowDisplay, scheduler, settings, moments), plugin);

        registerCommands(
                dataFolder, scheduler, permissions, messages, setGlow, clearGlow, colours, menu, moments, choices);
        plugin.getServer().getPluginManager().registerEvents(new LanguageListener(languageResolver), plugin);
        this.saveTask = scheduler.asyncTimer(SAVE_PERIOD, SAVE_PERIOD, handle -> saveChoices());
        registerPlaceholders(profiles);
    }

    private Nametags buildNametagRegistry(Scheduler scheduler) {
        return SharedNametags.claim(
                plugin,
                () -> new NametagRegistry(
                        new ScoreboardNametagSink(
                                plugin.getServer().getScoreboardManager().getMainScoreboard(), plugin.getLogger()),
                        plugin.getLogger(),
                        NametagRegistry.DEFAULT_SEPARATOR,
                        scheduler));
    }

    private void registerPlaceholders(GlowProfileRepository profiles) {
        this.unpublish = PlaceholderExpansions.registered(
                        GlowPlaceholders.IDENTIFIER,
                        new PlaceholderRegistry()
                                .fallback(new GlowPlaceholders(
                                        profiles,
                                        player -> display == null
                                                ? java.util.Optional.empty()
                                                : display.showing(player))),
                        "UXPLIMA",
                        plugin.getPluginMeta().getVersion())
                .orElse(null);
        this.placeholdersPublished = unpublish != null;
    }

    private java.util.List<com.uxplima.uxmlib.health.HealthCheck> healthChecks() {
        Database opened = this.database;
        com.uxplima.uxmlib.storage.sql.StorageSettings openedWith = this.storageOpened;
        Windows open = this.windows;
        return java.util.List.of(
                PluginHealth.storage(
                        () -> opened != null && opened.ping(),
                        () -> opened == null || openedWith == null ? "not open" : openedWith.describe(opened)),
                PluginHealth.windows(() -> open == null ? 0 : open.specs().size()),
                PluginHealth.placeholders(() -> placeholdersPublished));
    }

    private void takeThePlaceholdersDown() {
        if (unpublish != null) {
            unpublish.run();
            unpublish = null;
        }
    }

    void shutdown() {
        Operands.forgetEverything();
        takeThePlaceholdersDown();
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        saveChoices();
        if (menuClicks != null) {
            menuClicks.uninstall();
            menuClicks = null;
        }
        if (menus != null) {
            menus.shutdown();
            menus = null;
        }
        if (display != null) {
            display.close();
        }
        if (painter != null) {
            painter.close();
            painter = null;
        }
        if (nametags != null) {
            nametags.close();
        }
        Guis.uninstall();
        if (sync != null) {
            sync.close();
            sync = null;
        }
        if (database != null) {
            database.close();
        }
    }

    private void registerCommands(
            Path dataFolder,
            Scheduler scheduler,
            GlowPermissions permissions,
            Messages messages,
            SetGlow setGlow,
            ClearGlow clearGlow,
            ColourText colours,
            GlowMenu menu,
            GlowMoments moments,
            LanguageChoices choices) {
        ConfiguredCommands commands = ConfiguredCommands.load(dataFolder.resolve("commands.conf"));
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(messages))
                .replacer(FromConfig.class, commands.replacer())
                .suggestions(LanguageSuggestions.KEY, new LanguageSuggestions(choices))
                .suggestions(PermittedColourSuggestions.KEY, new PermittedColourSuggestions(permissions));

        if (commands.isEnabled(GlowCommand.KEY, "glow")) {
            AnnotatedCommands.register(
                    plugin,
                    new GlowCommand(
                            setGlow,
                            clearGlow,
                            permissions,
                            menu,
                            messages,
                            colours,
                            settings,
                            moments,
                            choices,
                            () -> settings.current().language()),
                    resolvers,
                    scheduler);
        }
        if (commands.isEnabled(AdminCommand.KEY, "uxmglow")) {
            AnnotatedCommands.register(
                    plugin,
                    new AdminCommand(
                            settings, messages, plugin.getPluginMeta().getVersion(), scheduler, this::healthChecks),
                    resolvers,
                    scheduler);
        }
    }

    private Database openDatabase() {
        StorageSettings storage = settings.current().storage();
        Database opened = storage.open(plugin.getDataFolder().toPath(), plugin.getName());
        this.storageOpened = storage;
        Consumer<Database> migrate = into -> storage.migrate(
                into, MigrationResources.loadRequired(getClass().getClassLoader(), MIGRATIONS), PROFILE);
        StorageCopy.atStart(storage, plugin.getDataFolder().toPath(), migrate, opened);
        return opened;
    }

    private Styler styler() {
        if (styler == null) {
            styler = new Styler(loadTheme());
        }
        return styler;
    }

    private Theme loadTheme() {
        Path dataFolder = plugin.getDataFolder().toPath();
        try {
            return ThemeFiles.load(ThemeFiles.shared(dataFolder, THEME_FOLDER), ThemeFiles.own(dataFolder));
        } catch (ConfigurateException | IllegalArgumentException unreadableTheme) {
            plugin.getSLF4JLogger().warn("Cannot read theme.conf. The shipped palette is used.", unreadableTheme);
            return Theme.defaults();
        }
    }

    private Messages buildMessages(LocaleSource locales) {
        return new Messages(loadCatalog(), locales);
    }

    private Locale defaultLocale() {
        return settings.current().language().defaultLocale();
    }

    private void reloadMessages() {
        if (messages == null) {
            return;
        }
        styler().reload(loadTheme());
        this.languages = readLanguages();
        reportLanguageProblems();
        LanguageResolver current = resolver;
        messages.reload(
                loadCatalog(),
                current == null ? LocaleSource.ofDefault(defaultLocale()) : current,
                Map.of(),
                TagResolver.empty());
        readWindows();
    }

    private void readWindows() {
        Windows open = windows;
        if (open != null) {
            open.read(GlowMenu.MENU, PICKER_ROWS);
        }
    }

    private Languages readLanguages() {
        return Languages.load(
                plugin.getDataFolder().toPath().resolve(MESSAGES),
                defaultLocale(),
                getClass().getClassLoader(),
                MESSAGES);
    }

    private void reportLanguageProblems() {
        Languages read = languages;
        if (read == null) {
            return;
        }
        for (String problem : read.problems()) {
            plugin.getSLF4JLogger().warn(problem);
        }
    }

    private MessageCatalog loadCatalog() {
        Languages read = languages;
        if (read == null) {
            read = readLanguages();
            this.languages = read;
        }
        return styler().style(read.catalog(), everyKey(), read.entries(), defaultLocale());
    }

    private java.util.Set<Locale> foundLocales() {
        Languages read = languages;
        return read == null ? java.util.Set.of(defaultLocale()) : read.locales();
    }

    private void saveChoices() {
        FilePlayerLanguages open = store;
        if (open == null || !open.dirty()) {
            return;
        }
        try {
            open.save();
        } catch (RuntimeException unwritable) {
            plugin.getSLF4JLogger().warn("Cannot write the language store.", unwritable);
        }
    }

    private static List<MessageKey> everyKey() {
        List<MessageKey> keys = new ArrayList<>(List.of(Keys.values()));
        keys.addAll(List.of(CommandLine.values()));
        return keys;
    }

    private void mergeShippedConfig(Path dataFolder) {
        Path file = dataFolder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            plugin.getSLF4JLogger().warn("config.conf could not be brought up to date: {}", unreadable.getMessage());
        }
    }

    private void extractDefaults(Path dataFolder) {
        saveIfAbsent(dataFolder, "config.conf");
        mergeShippedConfig(dataFolder);
        saveIfAbsent(dataFolder, "commands.conf");
        saveSharedTheme(dataFolder);
        reportCorrectedLines(
                LanguageFileUpdates.bringUpToDate(getClass().getClassLoader(), MESSAGES, dataFolder.resolve(MESSAGES)));
        for (String window : ClasspathFiles.list(getClass().getClassLoader(), MENUS)) {
            saveIfAbsent(dataFolder, MENUS + "/" + window);
        }
    }

    private void saveSharedTheme(Path dataFolder) {
        Path shared = ThemeFiles.shared(dataFolder, THEME_FOLDER);
        if (Files.isRegularFile(shared)) {
            return;
        }
        try (InputStream shipped = plugin.getResource("theme.conf")) {
            if (shipped == null) {
                return;
            }
            Path folder = shared.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.copy(shipped, shared);
        } catch (IOException unwritable) {
            plugin.getSLF4JLogger()
                    .warn("Cannot write the theme to {}. The shipped palette is used.", shared, unwritable);
        }
    }

    private void saveIfAbsent(Path dataFolder, String resource) {
        if (Files.isRegularFile(dataFolder.resolve(resource))) {
            return;
        }
        plugin.saveResource(resource, false);
    }

    private void reportCorrectedLines(LanguageFileUpdates.Report report) {
        if (!report.updated().isEmpty()) {
            plugin.getSLF4JLogger()
                    .info(
                            "Corrected {} language lines nobody had changed: {}",
                            report.updated().size(),
                            report.updated());
        }
    }
}
