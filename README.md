# ProjectE Integration : Extensio

**English** · [简体中文](README.zh-CN.md)

[![Build](https://github.com/WJXhhh/ProjectE-Integration-Extensio/actions/workflows/build.yml/badge.svg?branch=1.20.x)](https://github.com/WJXhhh/ProjectE-Integration-Extensio/actions/workflows/build.yml)

Extensio extends ProjectE's EMC mapping to recipes and items from other Minecraft mods. It is a fork of [ProjectE Integration by TagnumElite][upstream], maintained by WJXhhh.

[CurseForge (pending approval)][curseforge] · [Report an issue][issues]

## Installation

Extensio targets **Minecraft 1.20.1**, **Forge 47.x**, and **Java 17**. Install [ProjectE][projecte] (PE1.0.1 or later for Minecraft 1.20.1) and place both mod JARs in your instance's `mods` folder. Integrations take effect when the corresponding mods are installed.

## EMC integrations

- Extensio maps recipes such as Create's mixing and pressing, Botania's Pure Daisy transformations, and Goety's rituals. ProjectE can use these recipes to derive EMC from ingredients that already have values.
- Built-in conversion data supplies EMC values and conversion rules for selected items and blocks.
- Rechiseled blocks can inherit EMC from the cheapest material with a known value in each chiseling recipe.
- A configurable fallback lets ProjectE look up EMC using a stack's persistent NBT when the exact stack has no EMC value.

See the [integration source code](src/main/java/com/wjx/neoforge/projecteintegration_ext/addons), [handwritten data](src/main/resources/data), and [generated data](src/generated/resources/data) for coverage.

### Per-mod switches

Extensio creates `config/projecteintegration_ext_enable_mod.toml` on startup. Set a mod ID under `[mods]`, for example `create = false`, then restart the game or server. All switches default to enabled.

Disabling a mod skips Extensio's bundled EMC values, recipe mappers, and NBT support for it. ProjectE, other mods, and external data packs can still assign EMC to those items. The `minecraft` switch controls Extensio's vanilla adjustments, and `projecteintegration_ext` controls its shared metal tag values.

ProjectE recalculates EMC and skips its pregenerated cache while any switch is off.

## Building from source

Use JDK 17 and the Gradle Wrapper. The development environment uses Forge 47.4.20.

- Windows — `.\gradlew.bat clean build -x test`
- Linux and macOS — `./gradlew clean build -x test`

The mod JAR is written to `build/libs/`. To regenerate data under `src/generated/resources`, run `.\gradlew.bat runData -x test` on Windows or `./gradlew runData -x test` on Linux and macOS. Include updated generated JSON with changes to the corresponding providers.

## License and modpacks

Extensio is released under the [MIT License](LICENSE). You may include it in public or private modpacks with credit.

[curseforge]: https://www.curseforge.com/minecraft/mc-mods/projecte-integration-extensio
[issues]: https://github.com/WJXhhh/ProjectE-Integration-Extensio/issues
[projecte]: https://www.curseforge.com/minecraft/mc-mods/projecte
[upstream]: https://github.com/TagnumElite/ProjectE-Integration
