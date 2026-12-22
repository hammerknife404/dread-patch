---
name: dependencies
description: Dread Patch's dependency pins (Ice and Fire, Uranus, Jupiter, GeckoLib, Iron's Spells, the NeoForge range, JEI and MezzConfig, the test-only mods). Use before adding, bumping or pinning a dependency in gradle.properties or build.gradle, matching a pin to the owner's pack, or when the dev run's mod list changes.
---

# Dependencies

The pins follow the owner's pack (CLAUDE.md, "The owner's pack"). Keep this page in step with `gradle.properties` and `build.gradle`.

- **Ice and Fire** (1.1.0): 2.2.3 from CurseForge through CurseMaven (`curse.maven:iceandfire-ce-1040076:<file id>`), as Modrinth has nothing newer than 2.1-beta.1; the same file as the owner's jar in `compat_mods_testing_better_combat/` (SHA-1 1f534ee9…). A build needs `cursemaven.com` too. It no longer needs GeckoLib; Iron's Spells does.
- **Sources:** Uranus, Jupiter and GeckoLib come from Modrinth's maven (`maven.modrinth:<slug>:<version id>`).
  - They're pinned in `gradle.properties` to the exact files the pack ships.
  - Use version ids, not version numbers: Uranus 2.4.1 names both a NeoForge and a Fabric file.
- **NeoForge:** `neo_version` is the pack's, which the dev runs use; `neo_version_range` is the floor the jar declares (0.60.0: `[21.1.230,)`, Ice and Fire CE's own; `[21.1.248,)` since 1.1.0, 2.2.3's; 0.59.0 and before declared the pack's build).
- **JEI** (0.59.0): the pack's file (19.76.1.483 since 1.3.6d, `jei_version`, Modrinth version id `bePda9En`), `compileOnly` for our plugin and `localRuntime` for the dev runs; since 19.76 it needs MezzConfig as its own mod (0.7.1, `mezz_config_version`, by project id `7tEfOcA7`, `localRuntime` too; until then bundled inside it). Never required: JEI finds the plugin itself, and nothing else of ours touches JEI's classes.
- **Test-only mods** go in `localRuntime`: Better Combat 2.4.0, Better Mob Combat Reimagined 1.1.22, Cloth Config 15.0.140, (0.53.0) Lootr 1.11.38.127, the pack's file (`lootr_version`, its Modrinth version id from the pack export), (2026-11-24) Guard Villagers 2.4.12, the pack's file (`guardvillagers_version`), Dummmmmmy 1.21-2.1.2 with the Moonlight 1.21.1-3.8.5 it needs (`dummy_version`, `moonlight_version`; its target dummy and damage numbers show the owner real damage and healing in a client; Modrinth's maven knows it only by its project id, `Adega8YN`, its slug being `mmmmmmmmmmmm`). The owner's copies are in the untracked `custom_mods/`. And (0.99.1, the owner: "Include neat and Jade so i can see health bars and view mob stats in-game") the pack's Jade 15.10.6 and Neat 1.21.1-47 (`jade_version`, `neat_version`, by Modrinth project id). And (2026-11-25, "for now") a dev build of the owner's Friendly Beacons (1.6.0 since 2026-12-05, which replaced 1.5.0 there), straight from `custom_mods/friendlybeacons-1.6.0.jar` as a file dependency, loaded only where that file is (CI builds without it).
  - They're the owner's files, from the untracked `compat_mods_testing_better_combat/`, pinned by the Modrinth version ids their SHA-1s resolve to.
  - The owner's pack export lists Reimagined 1.1.21.
  - The compat jars there for Cataclysm, Cataclysm: Spellbooks and Entity Model Features need mods the dev runs don't have, so they're left out.
