# ProjectE-Integration (PEI)
This mod will be the bridge between [ProjectE] and all ~~my~~ your favourite mods!

[![Build](https://github.com/WJXhhh/ProjectE-Integration-Extensio/actions/workflows/build.yml/badge.svg?branch=1.20.x)](https://github.com/WJXhhh/ProjectE-Integration-Extensio/actions/workflows/build.yml)
[![Downloads](http://cf.way2muchnoise.eu/projecte-integration.svg)](https://www.curseforge.com/minecraft/mc-mods/projecte-integration)

PEI will be adding [ProjectE] conversion mapping support to these mods crafting mechanics.
This means you will not have to manually set EMC for these mods recipes, instead, this mod will tell [ProjectE] about
these recipes and what they mean. This means you can use [ProjectE] built-in commands to setEMC and reloadEMC on the
fly without having to worry about having to manually set the EMC for all items affected.

## Lore:
This mod was inspired by [Expanded Equivalence] and was started because I tried to work on [Expanded Equivalence] by
decided it would be better to make a separate mod that does everything without Core Modding.

## Build

This branch targets Minecraft 1.20.1 and uses the NeoForge 47.1.96 development environment. Use JDK 17 and the Gradle Wrapper. Run the following command on Windows.

```powershell
.\gradlew.bat clean build
```

On Linux or macOS, run `./gradlew clean build`. The installable mod JAR is written to `build/libs/`. The GitHub Actions workflow runs the same build for branch pushes and pull requests.

## Recipe mappings and tests

ProjectE is required. Integrations for other mods load when their corresponding mods are installed. The adapters and their recipe types are listed in the [addon sources](src/main/java/com/wjx/neoforge/projecteintegration_ext/addons).

Run `./gradlew runGameTestServer` (`.\gradlew.bat runGameTestServer` on Windows) to verify the audited recipe mappings and reload ProjectE's EMC map in a development server. Test files and the test world are isolated from the mod JAR and normal development world.

Use `./gradlew runData` (`.\gradlew.bat runData` on Windows) to regenerate server data in `src/generated/resources`. Commit generated JSON alongside changes to the corresponding providers in `src/main/java/com/wjx/neoforge/projecteintegration_ext/datagen` or `addons`. Handwritten data lives in `src/main/resources/data`.

## Permissions:

You may include this in a private or public modpack as long as you give credit.
You don't need to ask for permission.

[wiki]: https://github.com/TagnumElite/ProjectE-Integration/wiki
[ProjectE]: https://www.curseforge.com/minecraft/mc-mods/projecte
[Expanded Equivalence]: https://www.curseforge.com/minecraft/mc-mods/expanded-equivalence
