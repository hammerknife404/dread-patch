# Dread Patch: notes for the next agent

NeoForge 1.21.1 mod (Java 21, ModDevGradle) that adds Ice and Fire CE's unfinished Dread Queen to the game, with the Rimefrost (undead frost dragons of the Dread) and her own, Syndrigossa, for the owner's modpack. Hard dependencies on Ice and Fire CE and Iron's Spells 'n Spellbooks. It's the owner's largest mod so far.

This file holds the rules and the shape of the code. How each part works, what Ice and Fire already does, the owner's decisions and the test notes are in `docs/dev/` (index below): open the page for what you're changing before you change it.

## Where things stand

- **Version:** `mod_version` in `gradle.properties`.
- **Done:** the big drop (finished with 0.48.0) and the second (finished with 0.54.0; 0.54.1 paced its ice cracks). Paused there on 2026-11-22 at the owner's word; 0.55.0–0.59.0 came after, at the owner's requests. The Rimefrost dragonforge shipped in 0.59.0.
- **The owner's feature dump of 2026-11-23** (`Feature_Dump_11-23.md`, local, written by another assistant against 0.57.0), being built on `beta` (below, PRs) in the owner's order: 0.60.0 the music and quick fixes; 0.61.0 the Dreadlands basics (random arrival, dreadwood saplings, stray undead); 0.62.0 the post-defeat escalation; 0.63.0 risen Dread (miniature phantoms, water creatures; also stirring in caves); 0.64.0 the owner's notes from the dev client (sound filters, dread lights at 6, her fire, the crown); 0.65.0 dreadwood's block set and dread lights' cold; 0.66.0 the terrain's land (three biomes, caves, trenches); 0.66.1 her storm putting fire out every tick; 0.67.0 the sky (sunlight at most 6, a dim cyan sun) and the plains' grave patches; 0.68.0 the Rime Chasma's flat floor from the owner's two pictures (ridged ice plates, deep cracks, heaved slabs, water pockets with Dread water). 0.69.0 the owner's notes from the dev client on the land (hexagonal plates, bedrock never holed, the chasma's haze, the wastes' gale, music and jukeboxes muffled). 0.70.0 the rest of those notes (a thrall's armour drawn as itself, liches in abandoned villages, keyed gates staying open with no queen and drifting snow); the beta went into `main` as 0.70.0 on 2026-11-25 (#101), and work after it goes back into `beta`, held (the owner, asked that day). 0.71.0 the Rime Eel (the owner's pasted spec and picture: a dread anglerfish of the Dreadlands' dark water, rising from water creatures in her storm); 0.71.1 its model rebuilt to match the picture (the first, which the owner liked, kept on the branch `angler-model` for later), with rare alphas; 0.71.2 its body uncurling as it moves. The owner checked it in the dev client ("everything works except" the curl, fixed in 0.71.2) and had the beta released as 0.71.2 the same night. Then the owner's `Feature_Dump_11-24.md` (local), on a fresh `beta` (the owner: "go" to that), in this order: 0.72.0 her boss theme and its disc; 0.73.0 the Dread's debuffs and a one-source cap on players; 0.74.0 the Sublimate spell; 0.73.1 and 0.74.1 the owner's tweaks (5% odds, Sublimate's Whiteout); 0.75.0 Dread Knights (bigger, crouching into low spaces) and webs (their terms in `decisions.md`), which finished that dump. 0.90.1 the Dread Fish swimming and breaching like dolphins, leaping from land too (the owner's video). The owner had the beta released as 0.90.1 on 2026-11-27 ("push a new beta once everything is green"; the smoke test 505/505 first). Work after it goes into a fresh `beta`, held, as before: 0.91.0 her court spreading over what's near instead of all on one mob, and following her when idle; the lantern fish's pulse 5 blocks. Then the owner's list of 2026-11-27 (pasted), in three steps on `beta`: 0.92.0 the summit chest's scrolls at 50%, the dread lantern on walls, and mobs the Dreadlands' whiteout freezes to death rising wild one time in four; 0.92.1 the Dread Fish's curl and twitching (the owner: "Tripple check the Dread fish, they curl up or spazz out still"); 0.93.0 Summon Dread Fish (1-5 a level, craftable) and Syndrigossa's fish and beasts (about every 30 s, 25 s each), and the fish no longer shuttling by its prey on land; 0.94.0 the wild Dread swarming (idle ones within 24 join a fight, all spread over the field by her court's caps), which finished that list. 0.94.1 dread dragonsteel dragon armour drawn at last (the owner: it "breaks the rimefrost dragons textures"; its textures were never made, Ice and Fire's renderer firing no `RenderLivingEvent`). 0.95.0 potions of Rimefrost and Withering Rime, thralls shooting their tipped arrows (and their bows kept: Ice and Fire swapped them for bones), a Dread Fish in Summon Court near water. 0.96.0 the Dread breaking wooden doors as zombies do (on Hard by default; `dread_break_doors`, `dread_break_doors_from`). 0.97.0 pools in the Rime Chasma's ridged plates, freezing in from their edges, Dread Fish in them. 0.97.1 the Dreadlands' ambient sounds twice as far apart. 0.97.2 villagers fearing the Dread (running, hiding at home) and her Rimewalk ice melting behind her at any light. 0.97.3 ghouls, beasts and knights leaping gaps 1-2 wide; 0.97.4 scuttlers and (on land) Dread Fish too. 0.97.5 the smoke test's fixes (and Summon Court's fish finding small pools); the beta released as 0.97.5. Then the owner's pasted handoff ("v1.0 Feature Pass", 2026-11-27; asked: sockets as Iron's imbue slot, all Dread leaping, versions on from 0.9x), on a fresh `beta`: 0.98.0 every walking Dread leaping gaps (thralls too), the queen hopping in a fight, liches and the queen breaking doors, iron doors on Hard (`dread_break_iron_doors`); 0.98.1 iron doors Dread Knights' alone (the owner), the regalia's imbue slot and mage buffs, smoke from her eyes and crown; 0.98.2 Summon Dread Beast (small beasts, 2 at 1); 0.98.3 the Rimebound and Dread Sovereign's Tomes (smithing, then the forge); 0.98.4 campfires fading to the Dread Campfire (food to ash), which finished the handoff; 0.98.5 the owner's notes on it (the regalia's powers in a Shift tooltip, the Sovereign's Tome straight from the forge, Dread Campfires burning until put out, the lich staff's skull a spell: Lich Skull); 0.98.6 the Dreadlands' biomes cold ones (Iron's spider dens there), ice spiders near villages, ponds in the wastes' holes; 0.98.7 the regalia's look a client choice (classic armour, sword and staff by default; dragon or elytra wings), the wings stirring at rest; 0.98.8 a wild stage 3-4 Rimefrost dragon roosting on about one spire in 16 (nothing else there) and ice spiders on a third of the rest; 0.98.9 the regalia weapons' switch fixed (0.98.7's stopped the client loading); 0.98.10 the owner's notes from the client (classic icons, the wings steady in the inventory, pools to 4 deep, the fish straight on land); 0.98.11 the Dread Fish's animation smoothed throughout (phases, eased states, its pitch from its movement, slowed turns); 0.98.12 the bedrock covered by dreadstone and ice, Iron's spider dens out again, Ice and Fire's graveyards near villages; 0.98.13 a review pass's fixes (`docs/dev/v1.md`); 0.98.14 pools shelving to the ground under them, and the smoke test's own faults fixed. 0.98.15 dread knights hard to shove (a snowball not at all), and Ice and Fire's knights, thralls and liches swinging their arms under Better Mob Combat Reimagined. 0.98.16 the floor over the bedrock in low mounds, with flat stretches. 0.98.17 dread horses grown with the knights, knights seated in the saddle and riding only Dread Horses. 0.98.18 thralls and liches riding large scuttlers like skeleton jockeys; 0.98.19 dread jockeys spawning so, rarely (thralls only); 0.98.20 the owner's notes on them (mounted knights striking small mobs, its seat lower, ridden scuttlers eating, scuttlers taking no fall damage); 0.98.21 scuttlers drawn up walls 4+ tall, riders with them; 0.98.22 knights' horses quicker ridden, climbing scuttlers' legs going; 0.98.23 the whiteout's rising dead no longer hang the server (found by the release's smoke run); the beta released as 0.98.23. Then on a fresh `beta`: 0.98.24 Lich Skull's skulls each striking one foe, Dread Liches casting it from their staff, beds in the Dreadlands leaving rimefire, and more patrols by spires. 0.98.25 wild stage-5 Rimefrost dragons rarer (and Create Rimefrost Dragon from its scroll, taken out again in 0.98.26: Iron's own limit, so the owner let it be). 0.98.27-0.98.30 the cleanup toward 1.0 (release text and logo, Ice and Fire capped below 2.2, narrower sweeps, dreadwood leaves by loot modifier, an advancement trail to her, the knight's iron door, the smoke test on our log; `v1.md`). 0.98.31 the owner's notes: dread phantoms quieter as vanilla's usually are made, fire out in the Dreadlands' whiteout, the Dread Campfire leaving no ash, the queen's Sublimate. 0.98.32 thralls carrying crossbows, never bows; the beta released as 0.98.32 (#204). Then on a fresh `beta`: 0.99.0 the owner's list (shields and Dread Banners, Syndrigossa's banner, beasts' and scuttlers' health and damage with size, the lure's light eased, and two review agents' fixes to knights and iron doors: villagers noticed unseen, paths into iron doors, mounted knights getting down). 0.99.1 the banners off for now, the bolt healing its shooter half its health bonus, Jade and Neat in the dev runs. 0.99.2 wither immunity for the Dread and every mob in the Dreadlands. 0.99.3 the bolt healing its share of the shooter's own health (at most 20). Its section 4 ("existing systems") was all built before. 0.75.1 the owner's notes from the dev client (the Rime Eel's pulse glows; scuttlers spit from 24, every 5-8 s, 10% faster). The owner tried 0.74.1 and 0.75.x in the dev client ("everything works so far") and had the beta released as 0.75.1 on 2026-11-25. Work after it goes back into a fresh `beta`, held (the owner, asked 2026-11-25): 0.76.0 the Dread out of an open gate (twice the Nether portal's piglins), ice dragon bones in the Dreadlands, the gate's smaller flames, and the Rime Eel rebuilt after the owner's new picture (one in six with a lantern, reaching out and drawn in, hanging plumb; Glowing prey frenzies it). 0.77.0 the Dreadlands 2.3 times as wide and taller (hills, deeper wastes, taller dunes, crags), the deeps flooded to y −52. 0.78.0 partly built Rimefrost dragonforges on about one spire in seven (until then left for later), the core there 60% of the time, and the Dreadlands' moon dimmed pale cyan like its sun. 0.79.0 her storm raises 12 places (the small dead half each) and her court is 4/6/8 by difficulty. 0.80.0 alpha Rime Eels, named Rime Wyrms, heavily armoured, biting slowly after a plain wind-up, hard and with knockback. 0.81.0 her regalia, sword and staff redrawn after the owner's pictures (the queen wearing it), and the winged bodice that glides. 0.82.0 the winged bodice's wings rebuilt after the owner's spec and videos (their own render layer, four states, the cape hidden), the armour and staff closer to the videos. 0.82.1 the owner's notes from the client: the wings' fingers fanning down, the helm's eye slit, the staff upright, the icons redrawn. 0.82.2 the wings folded like a perched dragon's at rest, and gliding by speed and tilt. 0.82.3-0.82.7 the owner's notes from the client (the wings' spread, strokes, thresholds, lift; the regalia's overlaps and a muted trim). 0.83.0 Dread Beasts eat most organic things dropped, as Rime Eels do (an item tag), only food healing. The owner had the beta released as 0.83.0 on 2026-11-26. Work after it goes into a fresh `beta`, held, as before: 0.84.0 the Glacial Plains (an ice sheet to about y 200 over 40% of the land, after the owner's picture), wild Rimefrost dragons' nests on it (hoard piles, our iron and blacksteel among them), blacksteel dragon armour (Cataclysm's blacksteel, optional; more blacksteel shelved), the dragon skeletons six times rarer, and scuttlers eating as Dread Beasts do; 0.84.1 Rime Eels coming up on the Rime Chasma's open floor too (water preferred). 0.84.2 the blacksteel items taken out (the owner: they assume Cataclysm, and there are enough dragon armours) and the nests rarer (one glacier chunk in 400). 0.84.3 the sun brighter (80% of its light, was 42%). 0.84.4 the Dreadlands' music in creative too, wild Rimefrost dragons hunting what the Dread hunt, and dread thralls never unarmed (bows and crossbows that shoot), the queen and Syndrigossa never drowning or choking in walls, dread dragonsteel dragon armour (and its block), and nests keeping their whole hoard. Then the owner's `Feature_Dump_11-27.md` (local, pasted 2026-11-27), on `beta` in five steps: 0.85.0 combat (unarmed thralls clawing like ghouls, Dread arrows through the Dread, a 5% Rimefrost floor, every Dread mob fed by its Withering Rime, knight reach under Better Mob Combat, beasts eating whole, phantom shields, knockback and boxes, infection mods' effects refused); 0.86.0 the Rime Eel renamed the Dread Fish (its id too, the old aliased; a truer box, cruising, a Sea Serpent's leap; phantoms slowed in water, giving up past 8 deep, and eating); 0.87.0 Ice and Fire's lich staff given Whiteout Dominion I and Summon Dread Phantoms I, and Withering Rime feeding only its layer, one stack a target (the dump's lich spawning built, then undone at the owner's word); 0.88.0 a key home in Dreadlands village chests (20%) and from Dread Liches (5%), at the owner's word; 0.89.0 the Dread's weather in the overworld (off by default: two switches; Dreadlands-like storms, Rime Lightning, melting snow, the Dread rising, a warning); 0.90.0 the terrain flattened (plains and wastes nearly flat, the wastes' far-apart dips, the glacier capped at 187 with broken edges), which finished that dump. Since 2026-11-26 the smoke test runs only before a beta release (Working here). Guard Villagers rising in her storm with their gear (the owner: "we also need to test against guard villagers") has a smoke check since 2026-11-24, the pack's Guard Villagers a test-only `localRuntime`. Still to do: all of 0.60.0-0.68.0 in a client (`testing.md`). The owner's answers and notes for each are in `decisions.md`. Already done, so not to build: its forge gating (0.59.0), ghost villages (0.53.0), the shelter rule (any roof already shelters).
- **Owed:** the owner's own look at 0.52.0–0.54.1, 0.59.0, 0.60.0's music, 0.71.2's uncurling Rime Eel, 0.72.0's boss theme, 0.73.0's one-source cap 0.75.0's webs, and 0.76.0's gate spawns and rebuilt Rime Eel in a client ([testing.md](docs/dev/testing.md), Client).
- The queen's only natural spawning is her encounter atop the Dreadlands' spires (0.47.0). Player riders sit properly on Ice and Fire's dragons since 0.49.0 (wanted for a public release).

## Keep in step

- **README (since 2026-11-27, the owner: "cleanup the readme, its far too long as a single document"):** a short overview: one line for each wiki page, linked, plus trying her out, settings, building and credits. The detail goes on the wiki, not here; touch the README only when a new part (a new wiki page) or a headline feature arrives.
- **Release notes (since 0.98.27):** `.github/release-notes.md` goes above every release's generated notes: what the mod is, what it needs, its known issues. Keep its requirements and known issues true as they change.
- **Wiki (since 2026-11-22):** `docs/wiki/` (one page per part of the mod, plus Home, `_Sidebar`, Commands and a Settings table of every server config value), mirrored to the GitHub wiki by `.github/workflows/wiki.yml` (the owner's shared copy, catspells-nosumagro's) on each push to `main` that touches it. Edit pages there, never on github.com (the sync overwrites the wiki). It's the full player guide (what the README described in full until 2026-11-27): change its page with each user-visible change, and add any new config value to Settings.
- **`docs/dev/`:** change a part's page with its code. A new decision of the owner's goes in `decisions.md`, with its version. Keep feature detail out of this file. These pages aren't in `docs/wiki/`, so they never reach the wiki.

## The notes (`docs/dev/`)

| Page | What's in it |
|---|---|
| [decisions.md](docs/dev/decisions.md) | The owner's decisions, by topic and version, quoted where they gave words. **Read the entry before changing how something behaves.** |
| [ice-and-fire.md](docs/dev/ice-and-fire.md) | What Ice and Fire CE 2.1-beta.1 already has: its unregistered queen, its dragons (stats, age, sleep, targeting, riding, breath, attacks, corpses), its dragonforge, the Dread Lich, the Mausoleum and key, necromancy. |
| [queen.md](docs/dev/queen.md) | `DreadQueen`: casting, movement and Barrow-Step's spot, Withering Rime and the siphon, Rimewalk, her court, decree and lich, scuttler climbing and bolts, her model, her staff and sword (Better Combat), mounting Syndrigossa and getting down, her loot table. |
| [spells.md](docs/dev/spells.md) | The Rimefrost school and her spells: Rimefire Blast, the bolt, the crown, Barrow-Step and its husk, Summon Court, Create Rimefrost Dragon, Whiteout Dominion (its storm, raising the dead, its ice, how it's drawn). |
| [dragons.md](docs/dev/dragons.md) | Rimefrost dragons and Syndrigossa (skin, age, health, undeath, corpse, breath, Shatter-Spine, Sovereign's Eclipse, animation), riders (`SaddleLayer`), her egg, dragon corpses, the Rimefrost dragonforge. |
| [phantom.md](docs/dev/phantom.md) | The dread phantom: its flight, targets, bite, calling, Summon Dread Phantoms, drops, sounds, skin, trail. Risen Dread, and the Dread Fish (the Rime Eel until 0.86.0). |
| [gear.md](docs/dev/gear.md) | Rimefrost dragonscale and dread dragonsteel, her regalia (model, drops, advancements, powers, crown sight), armour trims. |
| [dreadlands.md](docs/dev/dreadlands.md) | The Dread Gate and key; the Dreadlands: dimension, terrain, spires, arrival and home, flames, villages, Lootr, spawning and patrols, the summit encounter, storms and rimefire, the whiteout weather, ambience; `/dreadpatch` commands. |
| [v1.md](docs/dev/v1.md) | The review pass toward 1.0 (2026-11-28): what was fixed, and what's left for a 1.0 release. |
| [testing.md](docs/dev/testing.md) | The unit tests, what the smoke test covers and what it learned, what needs a player, the owner's client checks. |

Design proposals: the owner's two chats with another assistant, `proposed_stuff_1.txt` and `proposed_stuff_2.txt` (local only). Their numbers are that assistant's, and some of their "facts" about the game are invented. Only what `decisions.md` records holds.

## How the code is built

**Layout:** everything is under `io.github.hammerknife404.dreadpatch`: `block`, `client`, `command`, `compat/jei`, `effect`, `entity`, `item`, `loot`, `registry`, `spell`, `world`, plus `DreadPatch` (attributes, setup) and `DreadPatchConfig`. `magic/` holds the rules that don't need a running game, each with a unit test; put new game-free logic there.

**Changing other mods from outside:** no mixins. Ice and Fire's and Iron's behaviour is changed through events, subclasses where their classes allow, and default components (`ModifyDefaultComponentsEvent`, so stacks already made get them too: a stack stores only changes). Code that has to run on Ice and Fire's own entities hangs off `EntityTickEvent` / `EntityJoinLevelEvent` (goals aren't saved, so they're re-set on every join).

**Ice and Fire:**
- Read its source on the `1.21.1` branch of [IAFEnvoy/IceAndFire-CE](https://github.com/IAFEnvoy/IceAndFire-CE) (`master` is the 26.1 port). That branch is ahead of the pack's 2.1-beta.1 (its `mod_version` is 2.2, unreleased), so when exact behaviour matters, check the jar: `~/.gradle` caches it after a build; use `javap` from the JDK at `~/.jdks/java21`.
- Its `instanceof` checks count our subclasses: our `DreadQueen` is its `DreadQueenEntity`, our `RimefrostDragon` its `IceDragonEntity` (so its ice forge drew ours).
- Its tags don't carry to a subclass's own entity type: tag ours ourselves.
- Its dread mobs' models can't be reused: `DreadBaseModel` and an abstract method of its parent are package-private, and NeoForge won't load two mods that share a package.
- Don't add a `DragonColor`: its constructor adds it to every dragon of its type, and armour gets made for it.
- An attribute it adds only to its own dragon types (`dragon_forge_speed`) must be added to ours in `DreadPatch`: reading one an entity lacks throws, and once crashed the dev server's tick.

**Dread lights:** none brighter than 6 (`registry/DreadLights.LIGHT`, the owner's); give a new one that.

**Dev only:** `DevKit` gives a player joining a dev run enchanted dread dragonsteel, an enchanted diamond sword and a hydra heart, once; it registers only when `FMLEnvironment.production` is false, so never in a built jar.

**Spawning:** mobs we raise go through `EventHooks.finalizeMobSpawn`, so they get their own rise and gear and other mods see the spawn.

**Network:** a few play-to-client payloads (the first `world/DreadlandsMusic.FirstArrival`, 0.60.0; `world/BossMusic.Start`, 0.72.0), each registered in common code on `RegisterPayloadHandlersEvent`, its handler a lambda that calls into a client class (only a client ever runs it, so a dedicated server never loads that class). Do the same for another.

**Assets:** nothing of Ice and Fire's, Iron's or vanilla's ships.
- Item and block sprites are recoloured as they load by our sprite source `dreadpatch:dread_recolor` (listed in `assets/minecraft/atlases/blocks.json`; the colours in the game-free `magic/DreadRecolor`). Entity, armour and screen textures are `DynamicTexture`s made the first time they're drawn and remade on a resource reload.
- Every sound event points at vanilla's or Ice and Fire's files, but the Dreadlands' music: the owner's own track, made by `tools/music/make_music.py` (edit and re-run it as the icons' script).
- Block JSON copied from vanilla's (dreadwood's set) comes from `tools/datagen/make_dreadwood.py`: edit and re-run it.
- The Dread Fish's model (the Rime Eel's until 0.86.0) (`client/DreadFishGeometry`, generated) and its textures come from `tools/models/make_dread_fish.py`; `--preview DIR` renders it, to check its look without a client. Edit and re-run it.
- The hoard's iron pile (0.84.0) comes from `tools/datagen/make_hoard.py`, and dread dragonsteel's block and dragon armour (0.84.4) from `tools/datagen/make_dread_dragonsteel.py`: edit and re-run them.
- Her regalia (armour, wings, sword and staff; 0.81.0) comes from `tools/models/make_regalia.py` (with `regalia_armour.py` and, since 0.82.0, `regalia_wings.py`); `--preview DIR` renders it. Edit and re-run it.
- Spell icons, effect icons, Syndrigossa's egg, the dread fire and the gate's texture come from `tools/sprites/make_icons.py` (deterministic; needs Pillow). Edit and re-run it rather than editing the PNGs.

**Config** (`DreadPatchConfig`, a NeoForge server config, `config/dreadpatch-server.toml`):
- It shows in NeoForge's `ConfigurationScreen` from the mods list (registered by `DreadPatchClient`; editable in singleplayer, refused while online or open to LAN) and through `/dreadpatch config`.
- Every value is read where it's used, never cached, so a change applies at once. Give a new value the same treatment, a comment (the screen's tooltip), lang `dreadpatch.configuration.<key>` (sections too; the file's title is `dreadpatch.configuration.section.dreadpatch.server.toml[.title]`), and a row on the wiki's Settings page.

**Her spells** (details in `spells.md`):
- They're of our **Rimefrost** school, a subtype of Ice. Iron's per-world spell config stores each spell's school, so each spell of hers overrides `getSchoolType`.
- They stay out of random loot (`allowLooting()` false) and, but for Rimefire Blast, the Scroll Forge. **Add each new one to her loot table's `spell_filter` list** (`data/dreadpatch/loot_table/entities/dread_queen.json`), and a lesser one (not a storm, court or dragon) to the spire summit chest's (`chests/spire_summit`).
- A spell that deals damage under its own id needs a death message: lang `death.attack.<spell id>`, plus the `.item` form Iron's own spells carry.
- Iron's wants item models for every school (`<ns>:item/scroll_<school>`, `affinity_ring_<school>`); after a client run, grep its log for `Unable to load model: 'dreadpatch:`.

**Damage and effects:**
- Withering Rime is always applied with a source: `RimeSiphon` records the last to lay it, and only a queen's feeds her.
- Any share-of-max-health hit is capped at 20, against everything (`magic/DreadDamage`).
- `#dreadpatch:rimefrost` is what counts as Rimefrost damage, for her regalia both ways. Put a new Rimefrost damage type in it.
- The Dread (`IDreadMob`) refuse Withering Rime, Whiteout and Rimefrost (`MobEffectEvent.Applicable`).

**Rimefrost dragons:** every Rimefrost trait goes in `RimefrostDragon`; only what the owner gave Syndrigossa alone goes in `Syndrigossa` (the split: `decisions.md`, 0.37.0).

## Testing

- **Unit tests:** `./gradlew test`, part of `build`. Game classes are on the test classpath, but there's no running game.
- **The smoke test:** `tools/devserver/queen_smoke.py` (Python 3, stdlib) drives `./gradlew runServer` over RCON and stops the server when done (`--keep` leaves it up). It needs `enable-rcon=true`, `rcon.password=<anything>` and `server-ip=127.0.0.1` in `run/server.properties` (gitignored; already set on the owner's machine). Give each new feature a check. Before writing one, read `testing.md`'s "What it learned": `/reload` first, a summon is a check too, entity UUIDs must differ, and the clock and weather drift during a run.
- **Client: ask first.** Rendering has no automated check, and on the owner's machine `./gradlew runClient` opens a window on their desktop (there's no Xvfb). **Ask before launching it.**
- **Creative mode:** Iron's spends no mana and sets no cooldowns in creative (`CREATIVE_MANA_COST` / `CREATIVE_COOLDOWN`), so check those in survival.

## Working here

### Building and dependencies

**Build**
- `./gradlew build`.
- CI (`build.yml`) runs the same on every PR and every push to `main`, and uploads the jar, versioned `<mod_version>-dev.<commit>` (`-dev` locally).
- Only the Release workflow builds a plain `<mod_version>` jar.

**Dependencies**
- **Sources:** Ice and Fire, Uranus, Jupiter and GeckoLib come from Modrinth's maven (`maven.modrinth:<slug>:<version id>`).
  - They're pinned in `gradle.properties` to the exact files the pack ships.
  - Use version ids, not version numbers: Uranus 2.4.1 names both a NeoForge and a Fabric file.
- **As mods:** they're `implementation`, so the dev runs load them as mods, along with the jars bundled inside them (Architectury from Uranus, Integration from Ice and Fire).
- **Iron's Spells:** it and its required libraries (Iron's Lib, playerAnimator, Curios) come the same way.
- **NeoForge:** `neo_version` is the pack's, which the dev runs use; `neo_version_range` is the floor the jar declares (0.60.0: `[21.1.230,)`, Ice and Fire CE's own; 0.59.0 and before declared the pack's build).
- **JEI** (0.59.0): the pack's file (19.76.1.483 since 1.3.6d, `jei_version`, Modrinth version id `bePda9En`), `compileOnly` for our plugin and `localRuntime` for the dev runs; since 19.76 it needs MezzConfig as its own mod (0.7.1, `mezz_config_version`, by project id `7tEfOcA7`, `localRuntime` too; until then bundled inside it). Never required: JEI finds the plugin itself, and nothing else of ours touches JEI's classes.
- **Test-only mods** go in `localRuntime`: Better Combat 2.4.0, Better Mob Combat Reimagined 1.1.22, Cloth Config 15.0.140, (0.53.0) Lootr 1.11.38.127, the pack's file (`lootr_version`, its Modrinth version id from the pack export), (2026-11-24) Guard Villagers 2.4.12, the pack's file (`guardvillagers_version`), Dummmmmmy 1.21-2.1.2 with the Moonlight 1.21.1-3.8.5 it needs (`dummy_version`, `moonlight_version`; its target dummy and damage numbers show the owner real damage and healing in a client; Modrinth's maven knows it only by its project id, `Adega8YN`, its slug being `mmmmmmmmmmmm`). The owner's copies are in the untracked `custom_mods/`. And (0.99.1, the owner: "Include neat and Jade so i can see health bars and view mob stats in-game") the pack's Jade 15.10.6 and Neat 1.21.1-47 (`jade_version`, `neat_version`, by Modrinth project id). And (2026-11-25, "for now") a dev build of the owner's Friendly Beacons 1.5.0, straight from `custom_mods/friendlybeacons-1.5.0.jar` as a file dependency, loaded only where that file is (CI builds without it).
  - They're the owner's files, from the untracked `compat_mods_testing_better_combat/`, pinned by the Modrinth version ids their SHA-1s resolve to.
  - The owner's pack export lists Reimagined 1.1.21.
  - The compat jars there for Cataclysm, Cataclysm: Spellbooks and Entity Model Features need mods the dev runs don't have, so they're left out.

### Dev runs and network

**Dev runs**
- **Server:** `./gradlew runServer` boots to `Done`, its mod list 25 long with Friendly Beacons (Minecraft and NeoForge among them; Lootr made it 18 in 0.53.0, JEI and its bundled MezzConfig 20 in 0.59.0 (MezzConfig its own jar since 1.3.6d's JEI), Guard Villagers 21, Dummmmmmy and Moonlight 23, Friendly Beacons 25 with what it brings); the dev environment skips the EULA check.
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
- `maven.parchmentmc.org`;
- the foojay JDK download.

### Pull requests and releases

**PRs**
- Into `main`, based on `main`. A PR based on another PR's branch merges into that branch, not `main` (#2 did).
- Bump `mod_version` with user-visible changes; merging the bump releases it. Keep the wiki in step (and the README's overview, for a new part).
- **Before committing (the owner's checklist, pasted 2026-11-22 for the second drop, followed since):**
  - one branch for each group of work;
  - stage files by name (never `git add .` or `-A`; `compat_mods_testing_better_combat/`, `custom_mods/`, the `.mrpack`s and the pack's `.zip` exports stay untracked), after checking the diff for debug leftovers;
  - `./gradlew build` (unit tests included) passes before the merge; **the smoke test runs only before `beta` merges into `main` or a release** (the owner, 2026-11-26: "can we skip smoke test until a full beta release or actual release. Id like to speed up these iterative sessions"), its failures fixed or understood and flagged then. Still give each new feature its smoke check as it's built;
  - the PR says what changed, what was assumed, and what still needs testing by hand;
  - no commit or PR until all that's done, or a blocker is resolved or clearly flagged.
- **Merging (since 2026-11-14):**
  - the owner wants each PR merged as soon as its CI passes, without waiting for their review;
  - with merge commits, as they merged #1 and #2.
- **The beta (since 2026-11-23,** the owner: "hold for the beta", then "Create a beta branch and follow your recommendations"**):** `main` stays at the last release. Beta work branches from `beta` and its PRs go into `beta`, merged there (merge commits) once CI passes; each still bumps `mod_version`. `beta` merges into `main` once, when the owner says the beta's ready, which releases the version it's at. Pushes to `beta` release nothing and don't sync the wiki (`release.yml` and `wiki.yml` run on `main` only); PR builds still run.
- **One release at a time:** merge PRs that each bump the version one at a time, letting each Release run finish first. `release.yml`'s concurrency group cancels a pending run when another queues behind it, which would skip that version's release.

**Release**
- **Trigger:** every push to `main` runs `release.yml`.
- **What it does:** if `v<mod_version>` isn't released yet, it:
  - builds with `RELEASE=true`;
  - creates the tag on that commit;
  - publishes the jar, with notes GitHub generates from the merged PRs (`.github/release-notes.md`, if present, goes above them).
- **Otherwise** it stops after the check.
- **Retrying a failed release:** run it by hand on `main` (GitHub MCP `actions_run_trigger`, `release.yml`, ref `main`).
- **Safety:** it never replaces an existing release.
- **Tags:** sessions here can't push tags.

### The owner's other rules

**Shared CI**
- These files are identical in all the owner's mod repos (phantom_storage, golemarmor, friendlybeacons, catspells-nosumagro, gvs-noatk-players, dread-patch):
  - `.github/workflows/`: `build.yml`, `release.yml`, and `wiki.yml` where there's a wiki;
  - `.github/dependabot.yml`;
  - `.gitattributes`.
- phantom_storage's `CLAUDE.md` has the fullest notes.
- Change them in every repo at once, and keep repo-specific text out of them.

**Modrinth:** never publish anything there (a version, the description, gallery images) without the owner's consent, and no emoji in Modrinth text.

## The owner's pack

"The Living World" (1.3.6d, about 220 mods), on NeoForge 21.1.267 (the owner, 2026-11-28). The owner drops exports of it in the repo root for reference (gitignored): until 1.3.6c `.mrpack`s, whose `modrinth.index.json` lists every mod with its Modrinth version id; 1.3.6d came as an instance `.zip` (`minecraft/mods`, `minecraft/config`; no loader version in it), its jars matched to Modrinth version ids by their SHA-1s (`api.modrinth.com/v2/version_files`). The pins in `gradle.properties` follow it.

- **Ice and Fire** CE 2.1-beta.1, plus `iceandfire_create`, on Uranus 2.4.1, Jupiter 2.3.7, GeckoLib 4.9.5 and Architectury 13.0.12. Its `config/iceandfire/iaf-common.json` (in the export; the same in 1.3.6d): dragon `maxHealth` 1,000 and `attackDamage` 20; breath 1.8 / 2.1 / 3.5; **`neutralToPlayer` true** and `griefing` false. So a stage-5 ice dragon at 100 days has 808 health, 17 bite and 16.2 armor. The dev run keeps the defaults: `maxHealth` 500, `attackDamage` 17, breath 2.0 / 2.5 / 3.5.
- **Iron's Spells 'n Spellbooks** 1.21.1-3.16.4, with Iron's Lib 2.4.0, playerAnimator 2.0.4, Curios 9.6.1, and addons such as Cataclysm: Spellbooks.
- **Others:** JEI and Jade; L_Ender's Cataclysm 3.33; Better Combat 2.4.0 with `better_mob_combat_reimagined` (which gives mobs its attacks) and Cloth Config; AttributeFix (it raises attribute caps, but vanilla's armor math still caps the cut at 80%).
- **Graphics:** Iris 1.8.14-beta.1, Sodium 0.8.14-beta.2 and ImmediatelyFast 1.6.15. Per phantom_storage's `CLAUDE.md`, the owner plays with Complementary shaders and with ImmediatelyFast's screen batching on, which broke screen overlays there.
- **Debugging pack-only reports:** read a mod's code rather than running downloaded jars when a report only happens in the pack.
