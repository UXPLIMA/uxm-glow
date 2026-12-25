package com.uxplima.glow.application.message;

import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    LANGUAGE_CURRENT("language.current", "<tag:'GLOW'> <body>You read this in <value><language><body>."),
    LANGUAGE_CHOICES("language.choices", "<tag:'GLOW'> <body>You may read it in <value><languages><body>."),
    LANGUAGE_CHANGED("language.changed", "<tag:'GLOW'> <body>You now read this in <value><language><body>."),
    LANGUAGE_ALREADY("language.already", "<tag:'GLOW'> <body>You already read this in <value><language><body>."),
    LANGUAGE_RESET("language.reset", "<tag:'GLOW'> <body>You no longer have a language of your own."),
    LANGUAGE_SEPARATOR("language.separator", "<dim>, "),
    LANGUAGE_UNKNOWN(
            "language.unknown",
            "<etag:'ERROR'> <body>This server has no <value><input><body>. It has <value><languages><body>."),
    LANGUAGE_FORCED(
            "language.forced",
            "<etag:'ERROR'> <body>This server reads one language, and it is <value><language><body>."),
    LANGUAGE_SET_PLAYER("language.set-player", "<tag:'GLOW'> <value><player><body> now reads <value><language><body>."),
    LANGUAGE_SET_PLAYER_AWAY(
            "language.set-player-away",
            "<tag:'GLOW'> <value><player><body> is away and reads <value><language><body> from their next join."),
    LANGUAGE_RESET_PLAYER(
            "language.reset-player", "<tag:'GLOW'> <value><player><body> no longer has a language of their own."),
    LANGUAGE_RESET_PLAYER_AWAY(
            "language.reset-player-away",
            "<tag:'GLOW'> <value><player><body> is away, and their language is cleared at their next join."),
    LANGUAGE_FORCED_ANYWAY(
            "language.forced-anyway",
            "<tag:'GLOW'> <body>It is kept, and everyone reads <value><language><body> while that is forced."),
    LANGUAGE_UNKNOWN_PLAYER(
            "language.unknown-player", "<etag:'ERROR'> <body>Nobody called <value><input><body> has played here."),

    USAGE("admin.usage", "<tag:'GLOW'> <body>Add <value>help<body> after this command to see everything it does."),
    VERSION("admin.version", "<tag:'GLOW'> <body>uxmGlow <value><version>"),
    RELOADED("admin.reloaded", "<tag:'GLOW'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),

    GLOW_SET("glow.set", "<tag:'GLOW'> <body>Your glow is now <colour><body>."),
    GLOW_CYCLING("glow.cycling", "<tag:'GLOW'> <body>Your glow steps through <colours><body>."),
    GLOW_CLEARED("glow.cleared", "<tag:'GLOW'> <body>Your glow is off."),
    GLOW_ALREADY_OFF("glow.already-off", "<tag:'GLOW'> <body>You are not glowing."),
    GLOW_RESTORED("glow.restored", "<tag:'GLOW'> <body>Your glow is on again."),
    GLOW_LAPSED("glow.lapsed", "<tag:'GLOW'> <body>Your glow is off, because you no longer have that colour."),

    COLOURS_AVAILABLE("colours.available", "<tag:'GLOW'> <body>You can use <colours><body>."),
    COLOURS_NONE("colours.none", "<tag:'GLOW'> <body>You cannot use a colour yet."),

    COLOUR_UNKNOWN("error.colour-unknown", "<etag:'ERROR'> <body>There is no colour named <value><name><body>."),
    COLOUR_NOT_PERMITTED("error.colour-not-permitted", "<etag:'ERROR'> <body>You cannot glow in <colour><body>."),
    CYCLE_NOT_PERMITTED("error.cycle-not-permitted", "<etag:'ERROR'> <body>You cannot use a colour cycle."),
    CYCLE_TOO_FEW("error.cycle-too-few", "<etag:'ERROR'> <body>A cycle needs two colours at least."),
    CYCLE_TOO_MANY("error.cycle-too-many", "<etag:'ERROR'> <body>A cycle takes <value><limit><body> colours at most."),
    CYCLE_INTERVAL_TOO_SHORT(
            "error.cycle-interval-too-short", "<etag:'ERROR'> <body>The shortest step is <value><min><body> ms."),

    MENU_TITLE("menu.title", "Glow"),
    MENU_MISSING("menu.missing", "<etag:'ERROR'> <body>The window <value><menu><body> has no file."),
    MENU_LORE_DESCRIPTION("menu.lore.description", "Description"),
    MENU_LORE_DETAILS("menu.lore.details", "Details"),
    MENU_BUTTON_PREVIOUS("menu.button.previous", "<accent>← Previous page"),
    MENU_BUTTON_NEXT("menu.button.next", "<accent>→ Next page"),

    MENU_COLOUR_FREE_TITLE("menu.colour.free.title", "<name>"),
    MENU_COLOUR_FREE_CRUMB("menu.colour.free.crumb", "Glow colour"),
    MENU_COLOUR_FREE_DESCRIPTION(
            "menu.colour.free.description", "Your outline glows in this colour.\nEverybody near you sees it."),
    MENU_COLOUR_FREE_STATE_LABEL("menu.colour.free.state.label", "State"),
    MENU_COLOUR_FREE_STATE_VALUE("menu.colour.free.state.value", "<value>Ready"),
    MENU_COLOUR_FREE_ACTION("menu.colour.free.action", "<cta>Click<subtext> to glow in this colour"),

    MENU_COLOUR_WORN_TITLE("menu.colour.worn.title", "<name>"),
    MENU_COLOUR_WORN_CRUMB("menu.colour.worn.crumb", "Glow colour"),
    MENU_COLOUR_WORN_DESCRIPTION(
            "menu.colour.worn.description", "Your outline glows in this colour.\nEverybody near you sees it."),
    MENU_COLOUR_WORN_STATE_LABEL("menu.colour.worn.state.label", "State"),
    MENU_COLOUR_WORN_STATE_VALUE("menu.colour.worn.state.value", "<good>Worn now"),
    MENU_COLOUR_WORN_ACTION("menu.colour.worn.action", "<subtext>This is the colour you glow in"),

    MENU_COLOUR_LOCKED_TITLE("menu.colour.locked.title", "<name>"),
    MENU_COLOUR_LOCKED_CRUMB("menu.colour.locked.crumb", "Glow colour"),
    MENU_COLOUR_LOCKED_DESCRIPTION(
            "menu.colour.locked.description", "Your outline glows in this colour.\nEverybody near you sees it."),
    MENU_COLOUR_LOCKED_STATE_LABEL("menu.colour.locked.state.label", "State"),
    MENU_COLOUR_LOCKED_STATE_VALUE("menu.colour.locked.state.value", "<bad>Locked"),
    MENU_COLOUR_LOCKED_ACTION("menu.colour.locked.action", "<subtext>You do not have this colour yet"),

    MENU_OFF_ON_TITLE("menu.off.on.title", "Turn the glow off"),
    MENU_OFF_ON_CRUMB("menu.off.on.crumb", "Glow"),
    MENU_OFF_ON_DESCRIPTION("menu.off.on.description", "Stop glowing.\nThe colour stays yours for later."),
    MENU_OFF_ON_STATE_LABEL("menu.off.on.state.label", "Glow"),
    MENU_OFF_ON_STATE_VALUE("menu.off.on.state.value", "<good>On"),
    MENU_OFF_ON_ACTION("menu.off.on.action", "<cta>Click<subtext> to stop glowing"),

    MENU_OFF_OFF_TITLE("menu.off.off.title", "Turn the glow off"),
    MENU_OFF_OFF_CRUMB("menu.off.off.crumb", "Glow"),
    MENU_OFF_OFF_DESCRIPTION("menu.off.off.description", "Stop glowing.\nThe colour stays yours for later."),
    MENU_OFF_OFF_STATE_LABEL("menu.off.off.state.label", "Glow"),
    MENU_OFF_OFF_STATE_VALUE("menu.off.off.state.value", "<bad>Off"),
    MENU_OFF_OFF_ACTION("menu.off.off.action", "<subtext>You are not glowing"),

    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'GLOW'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_STORAGE("admin.doctor.check.storage", "storage"),
    DOCTOR_CHECK_WINDOWS("admin.doctor.check.windows", "menus"),
    DOCTOR_CHECK_PLACEHOLDERS("admin.doctor.check.placeholders", "placeholders"),
    DOCTOR_STORAGE_ANSWERED("admin.doctor.storage.answered", "the database answered: <where>"),
    DOCTOR_STORAGE_SILENT("admin.doctor.storage.silent", "the storage did not answer, so glows are not saved"),
    DOCTOR_WINDOWS_NONE("admin.doctor.windows.none", "no menu file was read, so the colour picker cannot open"),
    DOCTOR_WINDOWS_READ("admin.doctor.windows.read", "<count> read"),
    DOCTOR_PLACEHOLDERS_PUBLISHED("admin.doctor.placeholders.published", "published"),
    DOCTOR_PLACEHOLDERS_ABSENT(
            "admin.doctor.placeholders.absent",
            "PlaceholderAPI is not on this server, so our placeholders show nothing; the rest works");

    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
