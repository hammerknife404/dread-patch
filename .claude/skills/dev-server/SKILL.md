---
name: dev-server
description: Running Dread Patch's dev server (./gradlew runServer) - what a good boot looks like, how to stop it, which log errors are expected noise, the log check after changes, and the network hosts a build needs. Use before starting, stopping or reading the log of a dev run, or when a build fails on the network.
---

# Dev runs and network

**Dev runs**
- **Server:** `./gradlew runServer` boots to `Done`, its mod list 25 long with Friendly Beacons; the dev environment skips the EULA check.
- **Stopping:** `stop` over RCON, or SIGTERM to the java process. Both save the world.
- **Expected noise:**
  - after a `mod_version` change, a warning that the world's `dreadpatch` version changed;
  - Ice and Fire's `iceandfire:delight/*` recipes failing to parse (they need Farmer's Delight);
  - missing Jupiter config files on a fresh `run/`;
  - refmap warnings from GeckoLib, Iron's Spells, Iron's Lib and Curios;
  - Lootr's mixin looking for Create's `SchematicPrinter`;
  - `Not a list: null` whenever an ice dragon is summoned;
  - Moonlight's `Detected config change` lines.
- **After changes:** grep the log for `FAILED during APPLY|was not applied`.

**Network:** a build needs:
- `maven.neoforged.net` and the Mojang hosts;
- `api.modrinth.com` and `cdn.modrinth.com`;
- `cursemaven.com` (and the CurseForge CDN it redirects to);
- `maven.parchmentmc.org`;
- the foojay JDK download.
