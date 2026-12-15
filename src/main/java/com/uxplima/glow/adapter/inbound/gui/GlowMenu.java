package com.uxplima.glow.adapter.inbound.gui;

import java.util.List;
import java.util.Objects;

import org.bukkit.entity.Player;

import com.uxplima.glow.adapter.inbound.ColourText;
import com.uxplima.glow.adapter.inbound.GlowMoments;
import com.uxplima.glow.adapter.outbound.PluginSettings;
import com.uxplima.glow.application.ClearGlow;
import com.uxplima.glow.application.SetGlow;
import com.uxplima.glow.application.message.Keys;
import com.uxplima.glow.application.port.GlowPermissions;
import com.uxplima.glow.application.port.GlowProfileRepository;
import com.uxplima.glow.domain.GlowColour;
import com.uxplima.glow.domain.GlowMode;
import com.uxplima.glow.domain.GlowProfile;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

public final class GlowMenu {

    public static final String MENU = "glow";

    private static final String SOURCE_COLOURS = "glow:colours";

    private static final String CONDITION_PERMITTED = "glow:permitted";

    private static final String ACTION_CHOOSE = "glow:choose";
    private static final String ACTION_REFUSE = "glow:refuse";
    private static final String ACTION_CLEAR = "glow:clear";

    private static final String PLACEHOLDER_ID = "colour";
    private static final String PLACEHOLDER_NAME = "colour_name";
    private static final String PLACEHOLDER_WORN = "colour_worn";
    private static final String PLACEHOLDER_STATE = "colour_state";
    private static final String PLACEHOLDER_GLOW_STATE = "glow_state";

    static final List<String> VALUES =
            List.of(PLACEHOLDER_ID, PLACEHOLDER_NAME, PLACEHOLDER_WORN, PLACEHOLDER_STATE, PLACEHOLDER_GLOW_STATE);

    private static final String STATE_FREE = "free";
    private static final String STATE_WORN = "worn";
    private static final String STATE_LOCKED = "locked";
    private static final String STATE_ON = "on";
    private static final String STATE_OFF = "off";

    private final Windows windows;
    private final Messages messages;
    private final ColourText colours;
    private final GlowPermissions permissions;
    private final GlowProfileRepository repository;
    private final SetGlow setGlow;
    private final ClearGlow clearGlow;
    private final PluginSettings settings;
    private final GlowMoments moments;

    public GlowMenu(
            MenuBindings bindings,
            Windows windows,
            Messages messages,
            ColourText colours,
            GlowPermissions permissions,
            GlowProfileRepository repository,
            SetGlow setGlow,
            ClearGlow clearGlow,
            PluginSettings settings,
            GlowMoments moments) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.colours = Objects.requireNonNull(colours, "colours");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
        this.repository = Objects.requireNonNull(repository, "repository");
        this.setGlow = Objects.requireNonNull(setGlow, "setGlow");
        this.clearGlow = Objects.requireNonNull(clearGlow, "clearGlow");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.moments = Objects.requireNonNull(moments, "moments");
        Objects.requireNonNull(bindings, "bindings");

        bindings.list(SOURCE_COLOURS, context -> List.of(GlowColour.values()));
        bindings.condition(CONDITION_PERMITTED, (context, args) -> permitted(context));
        bindings.action(ACTION_CHOOSE, this::choose);
        bindings.action(ACTION_REFUSE, this::refuse);
        bindings.action(ACTION_CLEAR, this::clear);
        bindings.placeholder(PLACEHOLDER_ID, context -> colour(context).id());
        bindings.placeholder(PLACEHOLDER_NAME, context -> colours.plain(context.viewer(), colour(context)));
        bindings.placeholder(PLACEHOLDER_WORN, context -> String.valueOf(worn(context)));
        bindings.placeholder(PLACEHOLDER_STATE, this::squareState);
        bindings.placeholder(PLACEHOLDER_GLOW_STATE, this::glowState);
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, MENU, null);
    }

    private void choose(MenuActionContext context) {
        Player player = context.player();
        GlowColour colour = colour(context.context());
        player.closeInventory();
        switch (setGlow.solid(player.getUniqueId(), colour)) {
            case SetGlow.Outcome.Applied ignored ->
                moments.fire(
                        player,
                        settings.current().effects().set(),
                        Text.component("colour", colours.of(player, colour)));
            case SetGlow.Outcome.NotPermitted refused ->
                messages.send(
                        player,
                        Keys.COLOUR_NOT_PERMITTED,
                        Text.component("colour", colours.of(player, refused.colour())));
            case SetGlow.Outcome.CycleNotPermitted ignored -> messages.send(player, Keys.CYCLE_NOT_PERMITTED);
        }
    }

    private void refuse(MenuActionContext context) {
        Player player = context.player();
        GlowColour colour = colour(context.context());
        messages.send(player, Keys.COLOUR_NOT_PERMITTED, Text.component("colour", colours.of(player, colour)));
    }

    private void clear(MenuActionContext context) {
        Player player = context.player();
        player.closeInventory();
        if (clearGlow.run(player.getUniqueId()).isPresent()) {
            moments.fire(player, settings.current().effects().cleared());
            return;
        }
        messages.send(player, Keys.GLOW_ALREADY_OFF);
    }

    private boolean permitted(MenuContext context) {
        return permissions.mayUse(context.viewer().getUniqueId(), colour(context));
    }

    private String squareState(MenuContext context) {
        if (!permitted(context)) {
            return STATE_LOCKED;
        }
        return worn(context) ? STATE_WORN : STATE_FREE;
    }

    private String glowState(MenuContext context) {
        return repository
                        .find(context.viewer().getUniqueId())
                        .map(profile -> !(profile.mode() instanceof GlowMode.Off))
                        .orElse(false)
                ? STATE_ON
                : STATE_OFF;
    }

    private boolean worn(MenuContext context) {
        return colour(context) == activeColourOf(context.viewer());
    }

    private @Nullable GlowColour activeColourOf(Player player) {
        GlowProfile profile = repository.find(player.getUniqueId()).orElse(null);
        if (profile == null) {
            return null;
        }
        return switch (profile.mode()) {
            case GlowMode.Off ignored -> null;
            case GlowMode.Solid solid -> solid.colour();
            case GlowMode.Cycle ignored -> null;
        };
    }

    private static GlowColour colour(MenuContext context) {
        return context.entry(GlowColour.class);
    }
}
