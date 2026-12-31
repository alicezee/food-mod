# Food Mod

Private friends-only Minecraft Java Edition **1.21.1 NeoForge** food and nutrition mod for Alice's server. No redistribution, no commercial use, and no telemetry.

This repository currently contains **Phase 1**: project scaffold, core player systems, plants, and processing machines.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.269 (Cooking Craft currently lists 21.1.252; this build pins the latest 1.21.1 patch from NeoForge Maven)
- Java 21 (64-bit)
- Windows, macOS, or Linux

## Windows setup and `runClient`

1. Install a 64-bit Java 21 JDK and make sure `java -version` reports 21.
2. Open Command Prompt or PowerShell in this folder.
3. Run:

```bat
gradlew runClient
```

or:

```bat
.\gradlew runClient
```

The first launch downloads Minecraft and NeoForge and can take several minutes. Later launches are faster.

Other useful commands:

```bat
gradlew build
gradlew runData
gradlew runServer
```

`runData` regenerates models, recipes, loot tables, tags, lang, and worldgen into `src/generated/resources`.

## Playing

- Press **N** to open the nutrition stats screen (rebindable in Options → Controls).
- The HUD shows only hydration, drawn as 10 droplets above the hunger bar.
- Dirty water comes from natural water. Purify it by boiling or with a water filter next to water.
- Process ingredients in machines. Crafting-grid shortcuts are intentionally absent.

## Later phases

Stations, seasoning precision, recipe cards, restaurants, drinks, mythical content, and mobs are reserved for later pull requests. Packages are split so those systems can drop in without rewriting Phase 1.

## Credits

See [CREDITS.md](CREDITS.md).
