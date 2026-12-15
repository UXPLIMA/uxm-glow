<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmGlow: players glow in the colour they pick" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-glow/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-glow%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-glow/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-glow/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.2+" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.2%2B-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmGlow** lets players glow in one of the 16 vanilla team colours, or cycle through several. The choice is kept,
comes back when the player joins, and is dropped when the player no longer holds the colour. Every window and line
a player reads is a plain file, in seven languages.

One jar, nothing else required.

**[Download](https://github.com/UXPLIMA/uxm-glow/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmglow)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-glow/issues)**

## What it does

### An outline everybody sees

<img src="docs/images/world.jpg" alt="Three players glowing aqua, gold and light purple on a hillside" width="100%">

A glowing player's outline shows through walls to everybody near. `/glow cycle` steps through up to eight colours
at a speed the player picks.

### Pick a colour

<img src="docs/images/menu.jpg" alt="The glow window with the sixteen colours as dyed chestplates and yellow hovered" width="100%">

`/glow` opens the picker; `/glow set <colour>` and `/glow off` do the same from chat. Each colour needs
`uxmglow.colour.<colour>`, so a rank can hold a few and a store package the rest. A player who loses a colour keeps
it until they leave and is told on their next join.

### Shown anywhere

`%uxmglow_glowing%`, `%uxmglow_mode%`, `%uxmglow_colour%` and `%uxmglow_colour_id%` reach scoreboards, tab and chat
through PlaceholderAPI. Glows are kept in SQLite, MySQL, MariaDB or PostgreSQL.

## Install

Download `uxmGlow-<version>.jar` from the [latest release](https://github.com/UXPLIMA/uxm-glow/releases/latest),
check it against `SHA256SUMS`, put it in `plugins/` and start the server. Paper or Folia 26.2 or later, Java 25.
More in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmglow).

## Build

```sh
./gradlew build       # format check, static analysis, the shaded jar and its check
./gradlew runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
