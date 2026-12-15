# Settings

Dread Patch's server settings (how a summoned court behaves, how long until a spire's queen comes back for you, how often the Dread rise, patrol and fly in the Dreadlands, how often its storms are whiteouts) are in the mods list: select Dread Patch and press **Config**. In singleplayer you can change them there as you play, and they apply at once. On a server they're in `config/dreadpatch-server.toml` (a copy in the world's `serverconfig` folder overrides it).

In the **Config** screen the settings are grouped as below, with the longer groups split into sub-sections; in the file, each sub-section is a table of its own (`[dreadlands.dread_fish]` and so on). The "one in" values are chances: 0 turns that thing off. Any server setting can also be read or set by its name alone with `/dreadpatch config`.

## The Dread Queen: `[queen]`

| Option | Default | What it does |
|---|---|---|
| `encounter_reset_hours` | `6.0` | Real hours before a spire's Queen and Syndrigossa encounter comes again to a player who's met it (each player, each spire). 0: every time, once she's gone. |

### Her regalia, worn by players: `[queen.her_regalia]`

| Option | Default | What it does |
|---|---|---|
| `crown_storm_sight` | `true` | Her crown keeps the Dreadlands' storm fog off its wearer. |
| `crown_whiteout_sight` | `0.75` | How much further her crown lets its wearer see in any whiteout (0.75 is 75%). |
| `regalia_eases_weather` | `true` | Her full set eases the Dreadlands' weather slow a step. |

## Withering Rime's siphon: `[siphon]`

How Withering Rime heals whoever laid it (the Dread Queen, every other Dread mob, a Withering Rime-Bolt's shooter) each time it withers someone. Each heal is a scale of a base heal: 0, 0.25, 0.5, 0.75 or 1 (anything else rounds to the nearest quarter); 0 for none. In the in-game config screen each is a slider that steps by a quarter.

| Option | Default | What it does |
|---|---|---|
| `siphon_max_targets` | `5` | How many of those the Dread Queen or any other Dread mob is withering feed it at once, the nearest first. 0 for every one. |

### The Dread Queen's heal: `[siphon.queen_siphon]`

| Option | Default | What it does |
|---|---|---|
| `queen_siphon_scale_easy` | `0.5` | How much of her base heal the Dread Queen's Withering Rime heals her on Easy (and Peaceful): her base is 1 a withering tick for each target. 0, 0.25, 0.5, 0.75 or 1 (anything else rounds to the nearest quarter); 0 for none. |
| `queen_siphon_scale_normal` | `0.5` | The same on Normal, of a base of 2. |
| `queen_siphon_scale_hard` | `0.5` | The same on Hard, of a base of 3. |
| `siphon_split` | `false` | The Dread Queen's heal is shared among those feeding her, so all of them heal her what one would. |

### Other Dread's heal: `[siphon.dread_siphon]`

| Option | Default | What it does |
|---|---|---|
| `dread_siphon_scale_easy` | `0.5` | How much of its base heal (1 a withering tick, for each target) any other Dread mob's Withering Rime heals it on Easy (and Peaceful). 0, 0.25, 0.5, 0.75 or 1. |
| `dread_siphon_scale_normal` | `0.5` | The same on Normal. |
| `dread_siphon_scale_hard` | `0.5` | The same on Hard. |

### Your Withering Rime-Bolt's heal: `[siphon.bolt_siphon]`

| Option | Default | What it does |
|---|---|---|
| `bolt_siphon_scale` | `0.5` | How much of your base heal (1 a withering tick, for each target) your Withering Rime-Bolt heals you, on any difficulty. 0, 0.25, 0.5, 0.75 or 1. |
| `bolt_heal_targets` | `3` | How many of those a player's Withering Rime-Bolts are withering feed them at once, the nearest first. 0 for every one. |

## Your summoned court: `[summoned_court]`

How a court raised by the Summon Court spell behaves. It always fights hostile mobs that fight its caster, and never the Dread or its caster's side.

| Option | Default | What it does |
|---|---|---|
| `attack_friendly_mobs` | `false` | Joins its caster's fights with mobs that aren't hostile (animals, villagers, golems, other players' pets). Off, friendly mobs leave it be too. |
| `retaliate` | `false` | Fights back against friendly mobs and players that hurt it. |
| `attack_players` | `false` | Joins its caster's fights with other players. |

## The Dreadlands: `[dreadlands]`

### Spawn rate by difficulty: `[dreadlands.spawn_rate]`

How much more comes on its own in the Dreadlands on each difficulty: every Dreadlands chance below (the Dread rising, patrols, dread phantoms, undead, ice spiders, Dread Fish, the risen in its caves) comes up this many times as often as its "one in" says, and every cap there is this many times as high (rounded, never below 1). New in 1.0.30, so a world whose config file already holds the old "one in" values spawns more too.

| Option | Default | What it does |
|---|---|---|
| `spawn_rate_easy` | `1.25` | The Dreadlands' spawn rate on Easy. 1 is the chances and caps as set below; 0, nothing spawns there on its own. |
| `spawn_rate_normal` | `1.5` | The same on Normal. |
| `spawn_rate_hard` | `1.75` | The same on Hard. |

### The Dread rising and patrolling: `[dreadlands.dread_spawning]`

| Option | Default | What it does |
|---|---|---|
| `dread_spawns_clear` | `12` | One in this chance, per player every 10 s, of 1-3 Dread rising 24-48 blocks off in clear weather, day or night. |
| `dread_spawns_snow` | `6` | The same while it snows. |
| `dread_spawns_storm` | `5` | The same in a heavy snowstorm (thunder). |
| `dread_cap` | `8` | No more rise while this many of the Dread are within 64 blocks of the player. |
| `patrols` | `3` | One in this chance, per player every 2 minutes, of a Dread patrol (a dread knight leading 2-4 more). |
| `patrols_near_spires` | `1` | The same within 96 blocks of a spire, where a new patrol needs only 64 blocks clear of another (128 elsewhere). |
| `village_liches` | `3` | One abandoned village in this many has a Dread Lich at its heart, from when the village is made (villages already made keep what they had). 0 for none. |

### Dread phantoms: `[dreadlands.dread_phantoms]`

| Option | Default | What it does |
|---|---|---|
| `phantoms` | `8` | One in this chance, every 30 s, of dread phantoms coming down on a player under the open sky. |
| `phantoms_near_spires` | `3` | The same within 96 blocks of a spire. |

### Undead and ice spiders: `[dreadlands.undead_and_spiders]`

| Option | Default | What it does |
|---|---|---|
| `undead_spawns` | `16` | One in this chance, per player every 10 seconds, of 1-2 of vanilla's undead (strays, zombies, skeletons, zombie villagers) rising 24-48 blocks off in the Dreadlands, day or night. 0 for never. |
| `undead_cap` | `4` | No more of them rise while this many of vanilla's undead are within 64 blocks of the player. |
| `cave_undead_spawns` | `8` | Vanilla's undead underground: each player's one-in-this chance every 10 seconds of 1-2 on a dark cave floor near them. 0 for never. |
| `cave_undead_cap` | `4` | No more of them rise while this many of vanilla's undead out of the sky are within 64 blocks of the player. |
| `ice_spider_spawns` | `20` | One in this chance, per player within 96 blocks of a Dreadlands village every 10 seconds, of 1-2 of Iron's ice spiders rising 24-48 blocks off. 0 for never. |
| `ice_spider_cap` | `2` | No more of them rise while this many ice spiders are within 64 blocks of the player. |
| `cave_ice_spiders` | `60` | Iron's ice spiders underground, anywhere in the Dreadlands: each player's one-in-this chance every 10 seconds of one on a dark cave floor near them, under `ice_spider_cap`. 0 for never. |

### Dread Fish: `[dreadlands.dread_fish]`

| Option | Default | What it does |
|---|---|---|
| `dreadlands_dread_fish` | `10` | In the Dreadlands, one in this chance per player every 10 seconds of a Dread Fish in any dark water near them (two deep, light 6 or less), on top of `cave_dread_water`; never more than 4 fish near. 0 for never. |
| `chasma_dread_water` | `8` | In the Dreadlands' Rime Chasma, one in this chance per player every 10 seconds of a Dread Fish in one of the pockets of water sealed in its ice near them (on top of `cave_dread_water` and the rest here). 0 for never. |
| `chasma_surface_fish` | `20` | In the Rime Chasma, each player's one-in-this chance every 10 seconds of a Dread Fish near them: in dark water if there's any near, else out on the chasma's open floor, from where it makes for water. On top of the rest here; never more than 4 fish near. 0 for never. |
| `deep_dread_fish` | `3` | In the deeps (the lakes over the bedrock), each player within 48 blocks over their water has a one-in-this chance every 10 seconds of a Dread Fish in it, on top of the above. 0 for never. |
| `deep_dread_fish_cap` | `8` | The deeps' own cap: no more rise there while this many Dread Fish are within 64 blocks of the player. |

### Whiteouts and flames: `[dreadlands.weather_and_flames]`

| Option | Default | What it does |
|---|---|---|
| `whiteout_storms` | `6` | About one storm in this many is a Whiteout Dominion. Never two in a row (so 2 or less is every other storm), never starting while a Dread Queen is about, breaking into a thunderstorm when her fight starts. |
| `storm_powder_snow` | `20` | While it snows, each player's one-in-this chance every second of a patch of powder snow drifting in on open snow 8-40 blocks off, a block deep; twice as often in thunder, and never within 8 blocks of other powder snow. 0 for never. |
| `flame_fade_min_seconds` / `flame_fade_max_seconds` | `30` / `45` | How long a placed lantern or torch waits for each step toward the Dread's. |

## The overworld: `[overworld]`

| Option | Default | What it does |
|---|---|---|
| `mausoleum_dread` | `12` | Once a Dread Queen has been defeated in the world, one in this chance per player every 10 seconds of 1-3 Dread rising round a Mausoleum within 128 blocks (cold biomes, on snow, ice or dreadstone, never in a village); patrols cross there too. 0 for never, patrols included. |

### The defeat storm: `[overworld.defeat_storm]`

The dry storm the Dread Queen's defeat brings over the cold lands.

| Option | Default | What it does |
|---|---|---|
| `defeat_storm_hours` | `6.0` | Real hours after a defeat storm before her defeat brings another. 0 for one every defeat. |
| `defeat_storm_cold_only` | `true` | Whether the defeat storm reaches only players in cold and snowy biomes (off: everyone in the overworld under the sky). |

### Dread weather: `[overworld.dread_weather]`

Some of the overworld's rains turned dread storms. Both switches are off by default. Never in the Nether or the End.

| Option | Default | What it does |
|---|---|---|
| `dread_weather_cold` | `false` | Dread storms over the overworld's cold and snowy biomes. |
| `dread_weather_anywhere` | `false` | Dread storms over any overworld biome, the hot lands only one storm in three: the cold get the Dread as the Dreadlands do, the rest one or two of the lesser Dread now and then. |
| `dread_weather_one_in` | `3` | With either on, one overworld rain in this many is a dread storm, for as long as it rains. |

## Risen Dread in caves: `[risen]`

Bats, parrots and water creatures risen Dread, stirring on their own, in the overworld and the Dreadlands.

| Option | Default | What it does |
|---|---|---|
| `cave_dread_phantoms` | `40` | In the overworld and the Dreadlands, one in this chance per player every 10 seconds of a miniature dread phantom stirring in dark cave air near them. 0 for never. |
| `cave_dread_water` | `40` | The same for a Dread water creature (glow squid mostly, squid, cod, salmon) in underground water near them; in the Dreadlands, a Dread Fish in dark underground water. 0 for never. |

## Doors and dread lights: `[blocks]`

| Option | Default | What it does |
|---|---|---|
| `dread_break_doors` | `true` | Whether the walking Dread (thralls, ghouls, knights, beasts, scuttlers, liches, the queen) break wooden doors and fence gates in their way, as zombies do doors, where mob griefing is on. Off: they never do, and don't path through them. |
| `dread_break_doors_from` | `HARD` | The least difficulty they break doors at: `HARD` as zombies, `NORMAL` or `EASY` for more. |
| `dread_break_iron_doors` | `true` | Whether Dread Knights (only they) also break iron doors (more slowly), on Hard only, where mob griefing is on. Apart from `dread_break_doors`: either can be on without the other. |
| `dread_light_freeze_minutes` | `20.0` | Dread torches and lanterns are sources of cold: water within 2 blocks across (2 below, 1 above) turns to ice, packed ice, then blue ice, a third of this many minutes of game time each (sleeping doesn't skip it; 20 is a Minecraft day). 0 for never. |

## Holidays: `[holidays]`

| Option | Default | What it does |
|---|---|---|
| `christmas_hats` | `false` | Christmas: about a third of the Dread (thralls, ghouls, knights, liches, scuttlers, beasts) and of the Rimefrost dragons wear a red or green santa hat, and the Dread Queen and Syndrigossa always. Only drawn: nothing drops or changes. |

## Other mods: `[compat]`

| Option | Default | What it does |
|---|---|---|
| `irons_spell_vfx` | `false` | **Experimental.** Her spells drawn with Iron's Spells 'n Spellbooks' own spell effects too, recoloured cyan: the Withering Rime-Bolt's spiral of sparks (as Iron's firebolt's), sparks in Rimefire Blast, and a ring where the bolt strikes and a Rimefire Crown shatters, as wide as what they hit. Off (the default): only Dread Patch's own particles. |
| `infection_mods` | `["spore", "flesh_that_hates"]` | Mods (by mod id) whose effects the Dread, the Rimefrost dragons, the queen and the risen never take: infection and body-conversion mods, so they're never infected or converted. |

## Client settings: her regalia's look, `[regalia]`

How the Dread Queen's regalia looks, on you, on her and in hand. Each player's own, in `config/dreadpatch-client.toml` or the same **Config** screen; changes show at once.

| Option | Default | What it does |
|---|---|---|
| `classic_regalia_armor` | `true` | The regalia's armour in its classic look: her own outfit in Ice and Fire's texture, bust and all, as she wears it. Off: the redrawn dark steel and cyan regalia. |
| `classic_regalia_sword` | `true` | Her sword as Ice and Fire draws it. Off: the redrawn glowing blade. |
| `classic_regalia_staff` | `true` | Her staff as Ice and Fire draws it. Off: the redrawn glowing staff. |
| `regalia_wings` | `DRAGON` | The winged bodice's wings: `DRAGON`, its ice-bone dragon wings; `ELYTRA`, a vanilla elytra's. |

## Client settings: sound, `[sound]`

How the Dread's weather and Dread Patch's own sounds are heard. Each player's own, in the same file and screen; changes are heard at once.

| Option | Default | What it does |
|---|---|---|
| `storm_muffling` | `true` | The Dread's storms (the Dreadlands' snow, a whiteout, Whiteout Dominion, the storm after her defeat) muffle sounds around you, the more the further off they are and the worse the weather. Off: never. |
| `storm_muffling_strength` | `1.0` | How hard they muffle, 0 to 1: at 1, in a whiteout a sound 8 blocks off is at half and 16 off at a fifth; at 0.5, half as hard (16 off at a third); 0, not at all. |
| `muffle_music` | `true` | Music, jukeboxes and note blocks are muffled by the storms too, as though at least 8 blocks off. Off: they never are. |
| `soften_dread_sounds` | `true` | Dread Patch's own sounds (its music, discs, ambience, the dread phantoms' extra layer) have their highs cut a little. Off: played as they are. |

---
*Kept in step with the mod's [README](https://github.com/hammerknife404/dread-patch#readme); edits go in `docs/wiki/` in the repository.*
