package com.uxplima.glow.adapter.inbound.command;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

import com.uxplima.glow.adapter.inbound.ColourText;
import com.uxplima.glow.adapter.inbound.GlowMoments;
import com.uxplima.glow.adapter.inbound.gui.GlowMenu;
import com.uxplima.glow.adapter.outbound.PluginSettings;
import com.uxplima.glow.application.ClearGlow;
import com.uxplima.glow.application.SetGlow;
import com.uxplima.glow.application.message.Keys;
import com.uxplima.glow.application.port.GlowPermissions;
import com.uxplima.glow.domain.GlowColour;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageNames;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import com.uxplima.uxmlib.text.message.Messages;

@FromConfig(value = GlowCommand.KEY, fallbackName = "glow", description = "Choose the colour you glow in")
@Permission("uxmglow.use")
public final class GlowCommand {

    public static final String KEY = "glow";

    private final SetGlow setGlow;
    private final ClearGlow clearGlow;
    private final GlowPermissions permissions;
    private final GlowMenu menu;
    private final Messages messages;
    private final ColourText colours;
    private final PluginSettings settings;
    private final GlowMoments moments;
    private final LanguageChoices choices;
    private final Supplier<LanguageSettings> languageSettings;

    public GlowCommand(
            SetGlow setGlow,
            ClearGlow clearGlow,
            GlowPermissions permissions,
            GlowMenu menu,
            Messages messages,
            ColourText colours,
            PluginSettings settings,
            GlowMoments moments,
            LanguageChoices choices,
            Supplier<LanguageSettings> languageSettings) {
        this.setGlow = Objects.requireNonNull(setGlow, "setGlow");
        this.clearGlow = Objects.requireNonNull(clearGlow, "clearGlow");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
        this.menu = Objects.requireNonNull(menu, "menu");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.colours = Objects.requireNonNull(colours, "colours");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.moments = Objects.requireNonNull(moments, "moments");
        this.choices = Objects.requireNonNull(choices, "choices");
        this.languageSettings = Objects.requireNonNull(languageSettings, "languageSettings");
    }

    @Subcommand("")
    @PlayerOnly
    public void open(Sender sender) {
        menu.open(player(sender));
    }

    @FromConfig(value = "set", fallbackName = "set", description = "Glow in one colour")
    @PlayerOnly
    public void set(Sender sender, @Arg("colour") @SuggestUsing(PermittedColourSuggestions.KEY) String colourName) {
        Player player = player(sender);
        Optional<GlowColour> colour = GlowColour.byId(colourName);
        if (colour.isEmpty()) {
            messages.send(player, Keys.COLOUR_UNKNOWN, Text.placeholder("name", colourName));
            return;
        }
        report(player, setGlow.solid(player.getUniqueId(), colour.get()));
    }

    @FromConfig(value = "cycle", fallbackName = "cycle", description = "Glow through several colours")
    @PlayerOnly
    public void cycle(
            Sender sender,
            @Arg("colours") @SuggestUsing(PermittedColourSuggestions.KEY) String colourNames,
            @Arg(value = "interval-ms", optional = true, def = "0", min = 0) int intervalMs) {
        Player player = player(sender);
        PluginSettings.Cycle limits = settings.current().cycle();

        List<GlowColour> colours = new ArrayList<>();
        for (String name : Arrays.asList(colourNames.split(","))) {
            Optional<GlowColour> colour = GlowColour.byId(name);
            if (colour.isEmpty()) {
                messages.send(player, Keys.COLOUR_UNKNOWN, Text.placeholder("name", name.trim()));
                return;
            }
            colours.add(colour.get());
        }

        if (colours.size() < 2) {
            messages.send(player, Keys.CYCLE_TOO_FEW);
            return;
        }
        if (colours.size() > limits.maximumColours()) {
            messages.send(
                    player, Keys.CYCLE_TOO_MANY, Text.placeholder("limit", String.valueOf(limits.maximumColours())));
            return;
        }
        Duration interval = intervalMs <= 0 ? limits.defaultInterval() : Duration.ofMillis(intervalMs);
        if (interval.compareTo(limits.minimumInterval()) < 0) {
            messages.send(
                    player,
                    Keys.CYCLE_INTERVAL_TOO_SHORT,
                    Text.placeholder(
                            "min", String.valueOf(limits.minimumInterval().toMillis())));
            return;
        }

        report(player, setGlow.cycle(player.getUniqueId(), colours, interval));
    }

    @FromConfig(value = "off", fallbackName = "off", description = "Stop glowing")
    @PlayerOnly
    public void off(Sender sender) {
        Player player = player(sender);
        if (clearGlow.run(player.getUniqueId()).isPresent()) {
            moments.fire(player, settings.current().effects().cleared());
            return;
        }
        messages.send(player, Keys.GLOW_ALREADY_OFF);
    }

    @FromConfig(value = "colours", fallbackName = "colours", description = "List the colours this player holds")
    @PlayerOnly
    public void colours(Sender sender) {
        Player player = player(sender);
        UUID id = player.getUniqueId();
        List<GlowColour> held = Arrays.stream(GlowColour.values())
                .filter(colour -> permissions.mayUse(id, colour))
                .collect(Collectors.toList());

        if (held.isEmpty()) {
            messages.send(player, Keys.COLOURS_NONE);
            return;
        }
        messages.send(player, Keys.COLOURS_AVAILABLE, Text.component("colours", colours.list(player, held)));
    }

    private void report(Player player, SetGlow.Outcome outcome) {
        switch (outcome) {
            case SetGlow.Outcome.Applied applied -> reportApplied(player, applied);
            case SetGlow.Outcome.NotPermitted refused ->
                messages.send(
                        player,
                        Keys.COLOUR_NOT_PERMITTED,
                        Text.component("colour", colours.of(player, refused.colour())));
            case SetGlow.Outcome.CycleNotPermitted ignored -> messages.send(player, Keys.CYCLE_NOT_PERMITTED);
        }
    }

    private void reportApplied(Player player, SetGlow.Outcome.Applied applied) {
        switch (applied.fact().mode()) {
            case com.uxplima.glow.domain.GlowMode.Solid solid ->
                moments.fire(
                        player,
                        settings.current().effects().set(),
                        Text.component("colour", colours.of(player, solid.colour())));
            case com.uxplima.glow.domain.GlowMode.Cycle cycle ->
                moments.fire(
                        player,
                        settings.current().effects().cycling(),
                        Text.component("colours", colours.list(player, cycle.colours())));
            case com.uxplima.glow.domain.GlowMode.Off ignored ->
                moments.fire(player, settings.current().effects().cleared());
        }
    }

    private Player player(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }

    @FromConfig(
            value = "lang",
            fallbackName = "lang",
            description = "Say what language this player reads, and what else this server has")
    @Permission("uxmglow.language")
    @PlayerOnly
    public void language(Sender sender) {
        Player player = languagePlayer(sender);
        messages.send(
                player,
                Keys.LANGUAGE_CURRENT,
                Text.placeholder("language", LanguageNames.of(messages.localeOf(player))));
        messages.send(player, Keys.LANGUAGE_CHOICES, Text.component("languages", availableLanguages(player)));
    }

    @FromConfig(
            value = "lang-set",
            fallbackName = "lang set",
            description = "Read this plugin in one language, whatever the client is set to")
    @Permission("uxmglow.language")
    @PlayerOnly
    public void setLanguage(Sender sender, @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        Optional<Locale> wanted = choices.parse(language);
        if (wanted.isEmpty()) {
            messages.send(
                    player,
                    Keys.LANGUAGE_UNKNOWN,
                    Text.placeholder("input", language),
                    Text.component("languages", availableLanguages(player)));
            return;
        }
        Locale locale = wanted.get();
        if (locale.equals(messages.localeOf(player))) {
            messages.send(player, Keys.LANGUAGE_ALREADY, Text.placeholder("language", LanguageNames.of(locale)));
            return;
        }
        choices.choose(player.getUniqueId(), locale);
        messages.send(player, Keys.LANGUAGE_CHANGED, Text.placeholder("language", LanguageNames.of(locale)));
    }

    @FromConfig(
            value = "lang-reset",
            fallbackName = "lang reset",
            description = "Follow the client again, as a player who never chose anything does")
    @Permission("uxmglow.language")
    @PlayerOnly
    public void resetLanguage(Sender sender) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        choices.reset(player.getUniqueId());
        messages.send(player, Keys.LANGUAGE_RESET);
    }

    @FromConfig(
            value = "lang-set-player",
            fallbackName = "lang set-player",
            description = "Set the language another player reads")
    @Permission("uxmglow.admin.language")
    public void setLanguageOf(
            Sender sender,
            @Arg("player") @SuggestUsing(PlayerNames.KEY) String name,
            @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        anotherPlayer().set(sender.bukkit(), name, language);
    }

    @FromConfig(
            value = "lang-reset-player",
            fallbackName = "lang reset-player",
            description = "Clear the language another player chose")
    @Permission("uxmglow.admin.language")
    public void resetLanguageOf(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        anotherPlayer().reset(sender.bukkit(), name);
    }

    private LanguageOfAnotherPlayer anotherPlayer() {
        return new LanguageOfAnotherPlayer(
                messages, choices, () -> languageSettings.get().forcedLocale());
    }

    private Component availableLanguages(Player player) {
        Component separator = messages.render(player, Keys.LANGUAGE_SEPARATOR);
        return Component.join(
                JoinConfiguration.separator(separator),
                choices.available().stream()
                        .map(locale -> Component.text(LanguageNames.of(locale)))
                        .toList());
    }

    private boolean refusedBecauseForced(Player player) {
        Optional<Locale> forced = languageSettings.get().forcedLocale();
        if (forced.isEmpty()) {
            return false;
        }
        messages.send(player, Keys.LANGUAGE_FORCED, Text.placeholder("language", LanguageNames.of(forced.get())));
        return true;
    }

    private Player languagePlayer(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }
}
