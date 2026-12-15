package io.github.hammerknife404.dreadpatch;

import io.github.hammerknife404.dreadpatch.magic.DreadDebuffs;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.mojang.logging.LogUtils;
import io.github.hammerknife404.dreadpatch.magic.ColdRules;
import io.github.hammerknife404.dreadpatch.magic.CourtRules;
import io.github.hammerknife404.dreadpatch.magic.DreadFishRules;
import io.github.hammerknife404.dreadpatch.magic.DreadWeatherRules;
import io.github.hammerknife404.dreadpatch.magic.DreadlandsSpawning;
import io.github.hammerknife404.dreadpatch.magic.EscalationRules;
import io.github.hammerknife404.dreadpatch.magic.RisenRules;
import io.github.hammerknife404.dreadpatch.magic.StormRules;
import io.github.hammerknife404.dreadpatch.magic.WeatherRules;
import net.minecraft.world.Difficulty;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The server config ({@code config/dreadpatch-server.toml}): how a court raised by
 * Summon Court behaves (by default it fights only hostile mobs: never friendly mobs or players, not
 * even when they hit it); and how long until a Dreadlands spire's encounter comes again to a player
 * who's met it (0.47.0); how often the Dread rise there (0.52.0); how often its storms are whiteouts (0.54.0).
 */
public final class DreadPatchConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ATTACK_FRIENDLY_MOBS;
    private static final ModConfigSpec.BooleanValue RETALIATE;
    private static final ModConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static final ModConfigSpec.DoubleValue ENCOUNTER_RESET_HOURS;
    private static final ModConfigSpec.IntValue DREAD_CLEAR;
    private static final ModConfigSpec.IntValue DREAD_SNOW;
    private static final ModConfigSpec.IntValue DREAD_STORM;
    private static final ModConfigSpec.IntValue DREAD_CAP;
    private static final ModConfigSpec.IntValue PATROLS;
    private static final ModConfigSpec.IntValue PATROLS_NEAR_SPIRES;
    private static final ModConfigSpec.IntValue UNDEAD;
    private static final ModConfigSpec.IntValue UNDEAD_CAP;
    private static final ModConfigSpec.IntValue ICE_SPIDERS;
    private static final ModConfigSpec.IntValue ICE_SPIDER_CAP;
    private static final ModConfigSpec.IntValue CAVE_UNDEAD;
    private static final ModConfigSpec.IntValue CAVE_UNDEAD_CAP;
    private static final ModConfigSpec.IntValue CAVE_ICE_SPIDERS;
    private static final ModConfigSpec.IntValue DEEP_FISH;
    private static final ModConfigSpec.IntValue DEEP_FISH_CAP;
    private static final ModConfigSpec.IntValue VILLAGE_LICHES;
    private static final ModConfigSpec.IntValue MAUSOLEUM_DREAD;
    private static final ModConfigSpec.IntValue CAVE_PHANTOMS;
    private static final ModConfigSpec.IntValue CAVE_WATER;
    private static final ModConfigSpec.IntValue CHASMA_WATER;
    private static final ModConfigSpec.IntValue DARK_WATER_EELS;
    private static final ModConfigSpec.IntValue CHASMA_SURFACE_EELS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> INFECTION_MODS;
    private static final ModConfigSpec.DoubleValue DEFEAT_STORM_HOURS;
    private static final ModConfigSpec.BooleanValue DEFEAT_STORM_COLD_ONLY;
    private static final ModConfigSpec.BooleanValue DREAD_WEATHER_COLD;
    private static final ModConfigSpec.BooleanValue DREAD_WEATHER_ANYWHERE;
    private static final ModConfigSpec.BooleanValue BREAK_DOORS;
    private static final ModConfigSpec.BooleanValue CHRISTMAS_HATS;
    /** The Dreadlands' spawn rate, Easy (and Peaceful), Normal, Hard (1.0.30). */
    private static final ModConfigSpec.DoubleValue[] SPAWN_RATE = new ModConfigSpec.DoubleValue[3];
    private static final ModConfigSpec.BooleanValue IRONS_SPELL_VFX;
    private static final ModConfigSpec.EnumValue<Difficulty> BREAK_DOORS_FROM;
    private static final ModConfigSpec.BooleanValue BREAK_IRON_DOORS;
    private static final ModConfigSpec.IntValue DREAD_WEATHER_ONE_IN;
    private static final ModConfigSpec.IntValue PHANTOMS;
    private static final ModConfigSpec.IntValue PHANTOMS_NEAR_SPIRES;
    private static final ModConfigSpec.IntValue WHITEOUT_STORMS;
    private static final ModConfigSpec.IntValue STORM_POWDER_SNOW;
    private static final ModConfigSpec.IntValue FLAME_FADE_MIN;
    private static final ModConfigSpec.IntValue FLAME_FADE_MAX;
    private static final ModConfigSpec.DoubleValue DREAD_LIGHT_FREEZE;
    private static final ModConfigSpec.BooleanValue CROWN_STORM_SIGHT;
    private static final ModConfigSpec.DoubleValue CROWN_WHITEOUT_SIGHT;
    private static final ModConfigSpec.BooleanValue REGALIA_EASES_WEATHER;
    private static final ModConfigSpec.IntValue SIPHON_TARGETS;
    private static final ModConfigSpec.BooleanValue SIPHON_SPLIT;
    /** By difficulty, Easy (and Peaceful), Normal, Hard (1.0.12). */
    private static final ModConfigSpec.DoubleValue[] QUEEN_SIPHON = new ModConfigSpec.DoubleValue[3];
    private static final ModConfigSpec.DoubleValue[] DREAD_SIPHON = new ModConfigSpec.DoubleValue[3];
    private static final ModConfigSpec.DoubleValue BOLT_SIPHON;
    private static final ModConfigSpec.IntValue BOLT_HEAL_TARGETS;
    /** 1.0.11 (the owner: "Cap healing from withering rime sources to 5 max and reduce its heal by half"): the defaults. */
    public static final int DEFAULT_SIPHON_TARGETS = 5;
    /**
     * 1.0.12 (the owner: "Change the Siphon scales into .25's, allowing two values per difficultly basically. The tunning on this
     * needs the fine adjusters for now"): what each withering tick heals, set apart for the queen and the rest of the Dread on
     * each difficulty and for a bolt's shooter, in quarters. Since 1.0.13 (the owner: "I was not clear - The scale is 0, .25, .5,
     * .75, 1") each is a scale of its base (the queen's 1 / 2 / 3 by difficulty, the rest's 1, a bolt's shooter's 1), 0 to 1 in
     * quarters; the defaults are 1.0.11's half.
     */
    public static final double[] DEFAULT_QUEEN_SIPHON = {0.5, 0.5, 0.5};
    public static final double[] DEFAULT_DREAD_SIPHON = {0.5, 0.5, 0.5};
    public static final double DEFAULT_BOLT_SIPHON = 0.5;
    private static final String[] DIFFICULTIES = {"easy", "normal", "hard"};
    public static final int DEFAULT_BOLT_HEAL_TARGETS = 3;
    /** The default: the owner's "after a lengthy time like several IRL hours"; ours, 6. */
    public static final double DEFAULT_ENCOUNTER_RESET_HOURS = 6.0;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        // 1.0.15 (the owner: "Cleanup the in game mod config ui orginize it"): grouped by what they cover, long groups in sub-sections.
        // Each value is found by its own name (the command, the smoke test), so moving one changes only where the file keeps it.
        builder.comment("The Dread Queen: her spire encounter, and her regalia as players wear it.").push("queen");
        ENCOUNTER_RESET_HOURS = builder.comment("Real hours before a spire's Queen and Syndrigossa encounter comes again to a player who's met it",
                "(each player, each spire). 0: every time they climb back up, once she's gone.")
                .defineInRange("encounter_reset_hours", DEFAULT_ENCOUNTER_RESET_HOURS, 0.0, 8760.0);
            builder.comment("Her regalia, worn by a player.").push("her_regalia");
            CROWN_STORM_SIGHT = builder.comment("Whether her crown keeps the Dreadlands' storm fog (snow and heavy snowstorms) off its wearer: near clear sight.")
                    .define("crown_storm_sight", true);
            CROWN_WHITEOUT_SIGHT = builder.comment("How much further her crown lets its wearer see in any whiteout (the weather, or a Whiteout Dominion's):",
                    "0.75 is 75% further. 0: no further.").defineInRange("crown_whiteout_sight", 0.75, 0.0, 10.0);
            REGALIA_EASES_WEATHER = builder.comment("Whether her full regalia eases the Dreadlands' weather slow a step: a heavy snowstorm slows as plain snow,",
                    "and plain snow not at all.").define("regalia_eases_weather", true);
            builder.pop();
        builder.pop();
        builder.comment("The siphon: how Withering Rime heals whoever laid it (the Dread Queen, every other Dread mob, a Withering Rime-Bolt's",
                "shooter) each time it withers someone. Heals are scales of a base heal: 0, 0.25, 0.5, 0.75 or 1.").push("siphon");
        SIPHON_TARGETS = builder.comment("How many of those the Dread Queen or any other Dread mob is withering feed it at once, the nearest first.",
                "0: every one.").defineInRange("siphon_max_targets", DEFAULT_SIPHON_TARGETS, 0, 64);
            builder.comment("The Dread Queen's heal: her base is 1 / 2 / 3 a withering tick, per target, on Easy / Normal / Hard.").push("queen_siphon");
            for (int i = 0; i < 3; i++) {
                QUEEN_SIPHON[i] = builder.comment("How much of her base heal (" + (i + 1) + " a withering tick, per target) the Dread Queen's Withering"
                                + " Rime heals her on " + DIFFICULTIES[i] + (i == 0 ? " (and Peaceful)" : "") + ": 0, 0.25, 0.5, 0.75 or 1"
                                + " (anything else rounds to the nearest quarter).")
                        .defineInRange("queen_siphon_scale_" + DIFFICULTIES[i], DEFAULT_QUEEN_SIPHON[i], 0.0, 1.0);
            }
            SIPHON_SPLIT = builder.comment("Whether the Dread Queen's heal is shared among those feeding her, so all of them heal her what one would.")
                    .define("siphon_split", false);
            builder.pop();
            builder.comment("Every other Dread mob's heal: its base is 1 a withering tick, per target.").push("dread_siphon");
            for (int i = 0; i < 3; i++) {
                DREAD_SIPHON[i] = builder.comment("How much of its base heal (1 a withering tick, per target) any other Dread mob's Withering Rime"
                                + " heals it on " + DIFFICULTIES[i] + (i == 0 ? " (and Peaceful)" : "") + ": 0, 0.25, 0.5, 0.75 or 1.")
                        .defineInRange("dread_siphon_scale_" + DIFFICULTIES[i], DEFAULT_DREAD_SIPHON[i], 0.0, 1.0);
            }
            builder.pop();
            builder.comment("A player's Withering Rime-Bolt: its base heal is 1 a withering tick, per target.").push("bolt_siphon");
            BOLT_SIPHON = builder.comment("How much of their base heal (1 a withering tick, per target) a player's Withering Rime-Bolt heals them,"
                            + " on any difficulty: 0, 0.25, 0.5, 0.75 or 1.")
                    .defineInRange("bolt_siphon_scale", DEFAULT_BOLT_SIPHON, 0.0, 1.0);
            BOLT_HEAL_TARGETS = builder.comment("How many of those a player's Withering Rime-Bolts are withering feed them at once, the nearest first. 0: every one.")
                    .defineInRange("bolt_heal_targets", DEFAULT_BOLT_HEAL_TARGETS, 0, 64);
            builder.pop();
        builder.pop();
        builder.comment("A court raised by the Summon Court spell: Ice and Fire's dread mobs fighting for whoever cast it.",
                "It fights hostile mobs that fight its caster (or that its caster fights) and never the Dread, nor its caster's side.").push("summoned_court");
        ATTACK_FRIENDLY_MOBS = builder.comment("Whether it joins its caster's fights with mobs that aren't hostile (animals, villagers, golems, other players' pets).",
                "Off, friendly mobs leave it be too: an iron golem won't go for it.").define("attack_friendly_mobs", false);
        RETALIATE = builder.comment("Whether it fights back against friendly mobs and players that hurt it.").define("retaliate", false);
        ATTACK_PLAYERS = builder.comment("Whether it joins its caster's fights with other players.").define("attack_players", false);
        builder.pop();
        builder.comment("The Dreadlands. The \"one in\" values are chances: 0 turns that thing off.").push("dreadlands");
            builder.comment("How much more the Dreadlands spawn on each difficulty: every Dreadlands chance below (the Dread, patrols, phantoms,",
                    "undead, ice spiders, Dread Fish) comes up this many times as often, and every cap there is this many times as high.").push("spawn_rate");
            for (int i = 0; i < 3; i++) {
                SPAWN_RATE[i] = builder.comment("The Dreadlands' spawn rate on " + DIFFICULTIES[i] + ": 1 is the chances and caps as set below, 1.5 half as many again,",
                                "0 nothing spawns there on its own.")
                        .defineInRange("spawn_rate_" + DIFFICULTIES[i], DreadlandsSpawning.DEFAULT_RATES[i], 0.0, 10.0);
            }
            builder.pop();
            builder.comment("The Dread rising, patrolling and holding villages.").push("dread_spawning");
            DREAD_CLEAR = builder.comment("Dread mobs rising in the Dreadlands in clear weather: each player has a one-in-this chance every 10 s",
                    "of 1-3 rising 24-48 blocks off, day or night. 0: never.").defineInRange("dread_spawns_clear", DreadlandsSpawning.CLEAR_ONE_IN, 0, 10000);
            DREAD_SNOW = builder.comment("The same while it snows there.").defineInRange("dread_spawns_snow", DreadlandsSpawning.SNOW_ONE_IN, 0, 10000);
            DREAD_STORM = builder.comment("The same in a heavy snowstorm (thunder).").defineInRange("dread_spawns_storm", DreadlandsSpawning.STORM_ONE_IN, 0, 10000);
            DREAD_CAP = builder.comment("No more rise while this many of the Dread are within 64 blocks of the player.")
                    .defineInRange("dread_cap", DreadlandsSpawning.CAP, 0, 100);
            PATROLS = builder.comment("Dread patrols (a dread knight leading 2-4 more): each player has a one-in-this chance every 2 minutes. 0: never.")
                    .defineInRange("patrols", DreadlandsSpawning.PATROL_ONE_IN, 0, 10000);
            PATROLS_NEAR_SPIRES = builder.comment("The same within 96 blocks of a spire, where a patrol needs only 64 blocks clear of another (128 elsewhere).")
                    .defineInRange("patrols_near_spires", DreadlandsSpawning.PATROL_NEAR_SPIRE_ONE_IN, 0, 10000);
            VILLAGE_LICHES = builder.comment("One abandoned village in this many has a Dread Lich at its heart, from when it's made (villages already made",
                    "keep what they had). 0: none.").defineInRange("village_liches", DreadlandsSpawning.VILLAGE_LICH_ONE_IN, 0, 10000);
            builder.pop();
            builder.comment("Dread phantoms coming down out of the sky.").push("dread_phantoms");
            PHANTOMS = builder.comment("Dread phantoms coming down on a player under the open sky: a one-in-this chance every 30 s. 0: never.")
                    .defineInRange("phantoms", DreadlandsSpawning.PHANTOM_ONE_IN, 0, 10000);
            PHANTOMS_NEAR_SPIRES = builder.comment("The same within 96 blocks of a spire.")
                    .defineInRange("phantoms_near_spires", DreadlandsSpawning.PHANTOM_NEAR_SPIRE_ONE_IN, 0, 10000);
            builder.pop();
            builder.comment("Vanilla's undead and Iron's ice spiders, on the surface and underground.").push("undead_and_spiders");
            UNDEAD = builder.comment("Vanilla's undead (strays, zombies, skeletons, zombie villagers) strayed into the Dreadlands: each player has a",
                    "one-in-this chance every 10 s of 1-2 rising 24-48 blocks off, day or night (the sun there doesn't burn them). 0: never.")
                    .defineInRange("undead_spawns", DreadlandsSpawning.UNDEAD_ONE_IN, 0, 10000);
            UNDEAD_CAP = builder.comment("No more of them rise while this many of vanilla's undead are within 64 blocks of the player.")
                    .defineInRange("undead_cap", DreadlandsSpawning.UNDEAD_CAP, 0, 100);
            CAVE_UNDEAD = builder.comment("Vanilla's undead underground in the Dreadlands: each player has a one-in-this chance every 10 s of 1-2",
                    "rising on a dark cave floor near them. 0: never.").defineInRange("cave_undead_spawns", DreadlandsSpawning.CAVE_UNDEAD_ONE_IN, 0, 10000);
            CAVE_UNDEAD_CAP = builder.comment("No more of them rise while this many of vanilla's undead out of the sky are within 64 blocks of the player.")
                    .defineInRange("cave_undead_cap", DreadlandsSpawning.CAVE_UNDEAD_CAP, 0, 100);
            ICE_SPIDERS = builder.comment("Iron's ice spiders near the Dreadlands' villages: each player within 96 blocks of one has a one-in-this chance",
                    "every 10 s of 1-2 rising 24-48 blocks off. 0: never.")
                    .defineInRange("ice_spider_spawns", DreadlandsSpawning.ICE_SPIDER_ONE_IN, 0, 10000);
            ICE_SPIDER_CAP = builder.comment("No more of them rise while this many ice spiders are within 64 blocks of the player.")
                    .defineInRange("ice_spider_cap", DreadlandsSpawning.ICE_SPIDER_CAP, 0, 100);
            CAVE_ICE_SPIDERS = builder.comment("Iron's ice spiders underground in the Dreadlands, anywhere: each player's one-in-this chance every 10 s of one",
                    "on a dark cave floor near them, under ice_spider_cap. 0: never.").defineInRange("cave_ice_spiders", DreadlandsSpawning.CAVE_ICE_SPIDER_ONE_IN, 0, 10000);
            builder.pop();
            builder.comment("Dread Fish in the Dreadlands' waters.").push("dread_fish");
            DARK_WATER_EELS = builder.comment("In the Dreadlands, each player's one-in-this chance every 10 s of a Dread Fish in any dark water near them",
                    "(two deep, light 6 or less), on top of cave_dread_water; never past 4 fish near. 0: never.")
                    .defineInRange("dreadlands_dread_fish", DreadFishRules.DARK_WATER_ONE_IN, 0, 10000);
            CHASMA_WATER = builder.comment("In the Dreadlands' Rime Chasma, each player's one-in-this chance every 10 s of a Dread Fish in one of",
                    "the pockets of water sealed in its ice near them (on top of cave_dread_water and the rest here). 0: never.")
                    .defineInRange("chasma_dread_water", RisenRules.CHASMA_WATER_ONE_IN, 0, 10000);
            CHASMA_SURFACE_EELS = builder.comment("In the Rime Chasma, each player's one-in-this chance every 10 s of a Dread Fish near them: in dark water",
                    "if there's any near, else out on the chasma's open floor; on top of the rest here, never past 4 fish near. 0: never.")
                    .defineInRange("chasma_surface_fish", DreadFishRules.CHASMA_SURFACE_ONE_IN, 0, 10000);
            DEEP_FISH = builder.comment("In the Dreadlands' deeps (the lakes over the bedrock), each player within 48 blocks over their water has a",
                    "one-in-this chance every 10 s of a Dread Fish in it, on top of the rest here. 0: never.")
                    .defineInRange("deep_dread_fish", DreadFishRules.DEEP_ONE_IN, 0, 10000);
            DEEP_FISH_CAP = builder.comment("The deeps' own cap: no more rise there while this many Dread Fish are within 64 blocks of the player.")
                    .defineInRange("deep_dread_fish_cap", DreadFishRules.DEEP_CAP, 0, 100);
            builder.pop();
            builder.comment("Its whiteouts, and the lights placed there turning the Dread's.").push("weather_and_flames");
            WHITEOUT_STORMS = builder.comment("About one storm in this many in the Dreadlands is a Whiteout Dominion: fog to 10 blocks, slowed,",
                    "and a point of freezing damage every 3 s under the open sky. Never two in a row (so 2 or less: every other storm),",
                    "never starting while a Dread Queen is about there, and it breaks into a thunderstorm when her fight starts. 0: never.")
                    .defineInRange("whiteout_storms", WeatherRules.WHITEOUT_ONE_IN, 0, 10000);
            STORM_POWDER_SNOW = builder.comment("While it snows in the Dreadlands, each player's one-in-this chance every second of a patch of powder snow",
                    "drifting in on open snow 8-40 blocks off, a block deep (twice as often in thunder); never within 8 blocks of",
                    "other powder snow. 0: never.")
                    .defineInRange("storm_powder_snow", StormRules.DRIFT_ONE_IN, 0, 10000);
            FLAME_FADE_MIN = builder.comment("A lantern or torch placed in the Dreadlands steps toward the Dread's (soul, then dread) after this many seconds at least...")
                    .defineInRange("flame_fade_min_seconds", 30, 1, 3600);
            FLAME_FADE_MAX = builder.comment("...and at most (if less than the least, the least).").defineInRange("flame_fade_max_seconds", 45, 1, 3600);
            builder.pop();
        builder.pop();
        builder.comment("The overworld: what her defeat stirs there, and the Dread's weather.").push("overworld");
        MAUSOLEUM_DREAD = builder.comment("Once a Dread Queen has been defeated in this world, the Dread rise round its Mausoleums for good: each",
                "player within 128 blocks of one, in a cold biome, has a one-in-this chance every 10 s of 1-3 rising 24-48 blocks off on",
                "snow, ice or dreadstone (never in a village), and patrols cross there as in the Dreadlands. 0: never, nor the patrols.")
                .defineInRange("mausoleum_dread", EscalationRules.MAUSOLEUM_ONE_IN, 0, 10000);
            builder.comment("The dry storm her defeat brings over the cold lands.").push("defeat_storm");
            DEFEAT_STORM_HOURS = builder.comment("Her defeat brings a dry storm over the cold lands for 30-60 s, then none for this many real hours,",
                    "whoever defeats her again. 0: one every defeat.")
                    .defineInRange("defeat_storm_hours", EscalationRules.DEFAULT_STORM_HOURS, 0.0, 8760.0);
            DEFEAT_STORM_COLD_ONLY = builder.comment("Whether it reaches only players in cold and snowy biomes (off: everyone in the overworld under the sky).")
                    .define("defeat_storm_cold_only", true);
            builder.pop();
            builder.comment("Some of its rains turned dread storms (the Dreadlands' fog and snow, Rime Lightning, snow layers that melt after,",
                    "the Dread rising; no damage). Both off by default. Never in the Nether or the End.").push("dread_weather");
            DREAD_WEATHER_COLD = builder.comment("Dread storms over the overworld's cold and snowy biomes.")
                    .define("dread_weather_cold", false);
            DREAD_WEATHER_ANYWHERE = builder.comment("Dread storms over any overworld biome (the hot lands only one storm in three): the cold get the Dread",
                    "as the Dreadlands do, the rest one or two of the lesser Dread now and then.")
                    .define("dread_weather_anywhere", false);
            DREAD_WEATHER_ONE_IN = builder.comment("With either on, one overworld rain in this many is a dread storm, for as long as it rains.")
                    .defineInRange("dread_weather_one_in", DreadWeatherRules.STORM_ONE_IN, 1, 1000);
            builder.pop();
        builder.pop();
        builder.comment("Risen Dread stirring on their own in caves, in the overworld and the Dreadlands.").push("risen");
        CAVE_PHANTOMS = builder.comment("Risen Dread stirring on their own, in the overworld and the Dreadlands: each player has a one-in-this chance",
                "every 10 s of a miniature dread phantom in dark cave air near them. 0: never.")
                .defineInRange("cave_dread_phantoms", RisenRules.CAVE_PHANTOM_ONE_IN, 0, 10000);
        CAVE_WATER = builder.comment("The same for a Dread water creature (glow squid mostly, squid, cod, salmon) in underground water near them;",
                "in the Dreadlands, a Dread Fish in dark underground water. 0: never.")
                .defineInRange("cave_dread_water", RisenRules.CAVE_WATER_ONE_IN, 0, 10000);
        builder.pop();
        builder.comment("Doors the Dread break, and dread lights' cold.").push("blocks");
        BREAK_DOORS = builder.comment("Whether the walking Dread (thralls, ghouls, knights, beasts, scuttlers, liches, the queen) break wooden",
                "doors and fence gates in their way, as zombies do doors, where mob griefing is on. Off: they never do, and don't path through them.")
                .define("dread_break_doors", true);
        BREAK_DOORS_FROM = builder.comment("The least difficulty they break doors at: HARD as zombies, NORMAL or EASY for more.")
                .defineEnum("dread_break_doors_from", Difficulty.HARD);
        BREAK_IRON_DOORS = builder.comment("Whether Dread Knights (only they) also break iron doors (more slowly), on Hard only, where mob griefing is on.",
                "Apart from dread_break_doors: either can be on without the other.")
                .define("dread_break_iron_doors", true);
        DREAD_LIGHT_FREEZE = builder.comment("Dread torches and lanterns are sources of cold, anywhere: water within 2 blocks across (2 below, 1 above) turns",
                "to ice, packed ice, then blue ice, a third of this many minutes of game time each (sleeping doesn't skip it). 20: a day. 0: never.")
                .defineInRange("dread_light_freeze_minutes", ColdRules.DEFAULT_MINUTES, 0.0, 100000.0);
        builder.pop();
        builder.comment("Seasonal touches.").push("holidays");
        CHRISTMAS_HATS = builder.comment("Christmas: about a third of the Dread (thralls, ghouls, knights, liches, scuttlers, beasts) and of the Rimefrost",
                "dragons wear a red or green santa hat, and the Dread Queen and Syndrigossa always. Only drawn: nothing drops or changes.")
                .define("christmas_hats", false);
        builder.pop();
        builder.comment("Other mods.").push("compat");
        IRONS_SPELL_VFX = builder.comment("Experimental. Her spells drawn with Iron's Spells 'n Spellbooks' own spell effects, recoloured (the Withering Rime-Bolt's",
                "spiral of sparks, as its firebolt's, and the rings where her spells burst). Off by default (experimental, benched for now): only",
                "Dread Patch's own particles.")
                .define("irons_spell_vfx", false);
        INFECTION_MODS = builder.comment("Mods whose effects the Dread (and the Rimefrost dragons, the queen and the risen) never take, by mod id:",
                        "infection and body-conversion mods, which convert what they infect. Their effects simply don't land.")
                .defineListAllowEmpty("infection_mods", List.of("spore", "flesh_that_hates"), () -> "modid",
                        value -> value instanceof String id && !id.isBlank());
        builder.pop();
        SPEC = builder.build();
    }

    private DreadPatchConfig() {
    }

    /** The summoned court's terms, or the defaults before a world's config has loaded. */
    public static CourtRules.Terms courtTerms() {
        if (!SPEC.isLoaded()) {
            return CourtRules.Terms.DEFAULT;
        }
        return new CourtRules.Terms(ATTACK_FRIENDLY_MOBS.get(), RETALIATE.get(), ATTACK_PLAYERS.get());
    }

    /** One in how many for a rising of the Dread, by the weather (0.52.0). */
    public static int dreadSpawnOneIn(DreadlandsSpawning.Weather weather) {
        if (!SPEC.isLoaded()) {
            return DreadlandsSpawning.oneIn(weather, DreadlandsSpawning.CLEAR_ONE_IN, DreadlandsSpawning.SNOW_ONE_IN, DreadlandsSpawning.STORM_ONE_IN);
        }
        return DreadlandsSpawning.oneIn(weather, DREAD_CLEAR.get(), DREAD_SNOW.get(), DREAD_STORM.get());
    }

    public static int dreadCap() {
        return SPEC.isLoaded() ? DREAD_CAP.get() : DreadlandsSpawning.CAP;
    }

    public static int undeadOneIn() {
        return SPEC.isLoaded() ? UNDEAD.get() : DreadlandsSpawning.UNDEAD_ONE_IN;
    }

    public static int iceSpiderOneIn() {
        return SPEC.isLoaded() ? ICE_SPIDERS.get() : DreadlandsSpawning.ICE_SPIDER_ONE_IN;
    }

    public static int iceSpiderCap() {
        return SPEC.isLoaded() ? ICE_SPIDER_CAP.get() : DreadlandsSpawning.ICE_SPIDER_CAP;
    }

    public static int caveUndeadOneIn() {
        return SPEC.isLoaded() ? CAVE_UNDEAD.get() : DreadlandsSpawning.CAVE_UNDEAD_ONE_IN;
    }

    public static int caveUndeadCap() {
        return SPEC.isLoaded() ? CAVE_UNDEAD_CAP.get() : DreadlandsSpawning.CAVE_UNDEAD_CAP;
    }

    public static int caveIceSpiderOneIn() {
        return SPEC.isLoaded() ? CAVE_ICE_SPIDERS.get() : DreadlandsSpawning.CAVE_ICE_SPIDER_ONE_IN;
    }

    public static int deepFishOneIn() {
        return SPEC.isLoaded() ? DEEP_FISH.get() : DreadFishRules.DEEP_ONE_IN;
    }

    public static int deepFishCap() {
        return SPEC.isLoaded() ? DEEP_FISH_CAP.get() : DreadFishRules.DEEP_CAP;
    }

    public static int undeadCap() {
        return SPEC.isLoaded() ? UNDEAD_CAP.get() : DreadlandsSpawning.UNDEAD_CAP;
    }

    public static int villageLichOneIn() {
        return SPEC.isLoaded() ? VILLAGE_LICHES.get() : DreadlandsSpawning.VILLAGE_LICH_ONE_IN;
    }

    public static int mausoleumDreadOneIn() {
        return SPEC.isLoaded() ? MAUSOLEUM_DREAD.get() : EscalationRules.MAUSOLEUM_ONE_IN;
    }

    public static long defeatStormCooldownMillis() {
        return (long) ((SPEC.isLoaded() ? DEFEAT_STORM_HOURS.get() : EscalationRules.DEFAULT_STORM_HOURS) * 3_600_000.0);
    }

    public static boolean defeatStormColdOnly() {
        return !SPEC.isLoaded() || DEFEAT_STORM_COLD_ONLY.get();
    }

    public static int cavePhantomOneIn() {
        return SPEC.isLoaded() ? CAVE_PHANTOMS.get() : RisenRules.CAVE_PHANTOM_ONE_IN;
    }

    public static int caveWaterOneIn() {
        return SPEC.isLoaded() ? CAVE_WATER.get() : RisenRules.CAVE_WATER_ONE_IN;
    }

    public static int chasmaWaterOneIn() {
        return SPEC.isLoaded() ? CHASMA_WATER.get() : RisenRules.CHASMA_WATER_ONE_IN;
    }

    public static int darkWaterFishOneIn() {
        return SPEC.isLoaded() ? DARK_WATER_EELS.get() : DreadFishRules.DARK_WATER_ONE_IN;
    }

    public static boolean dreadWeatherCold() {
        return SPEC.isLoaded() && DREAD_WEATHER_COLD.get();
    }

    /**
     * The Dreadlands' spawn rate on {@code difficulty} (1.0.30, {@link DreadlandsSpawning#DEFAULT_RATES}): new values rather than
     * raised one-in defaults, so a world whose config file already holds the old ones spawns more too.
     */
    public static double dreadlandsSpawnRate(Difficulty difficulty) {
        if (difficulty == Difficulty.PEACEFUL) {
            return 0.0;
        }
        int i = Math.max(0, difficulty.getId() - 1);
        return SPEC.isLoaded() ? SPAWN_RATE[i].get() : DreadlandsSpawning.DEFAULT_RATES[i];
    }

    /** Whether her spells are drawn with Iron's own effects too (1.0.30): a server value, which NeoForge sends its clients. */
    public static boolean ironsSpellVfx() {
        return SPEC.isLoaded() && IRONS_SPELL_VFX.get();
    }

    /** Whether the Dread break wooden doors at {@code difficulty} (0.96.0). */
    /** Whether the Dread wear Christmas hats (1.0.24): a server value, which NeoForge sends its clients. */
    public static boolean christmasHats() {
        return SPEC.isLoaded() && CHRISTMAS_HATS.get();
    }

    public static boolean dreadBreakDoors(Difficulty difficulty) {
        boolean on = !SPEC.isLoaded() || BREAK_DOORS.get();
        Difficulty from = SPEC.isLoaded() ? BREAK_DOORS_FROM.get() : Difficulty.HARD;
        return on && difficulty != Difficulty.PEACEFUL && difficulty.getId() >= from.getId();
    }

    /** Iron doors: on Hard only, its own switch. */
    public static boolean dreadBreakIronDoors(Difficulty difficulty) {
        return (!SPEC.isLoaded() || BREAK_IRON_DOORS.get()) && difficulty == Difficulty.HARD;
    }

    public static boolean dreadWeatherAnywhere() {
        return SPEC.isLoaded() && DREAD_WEATHER_ANYWHERE.get();
    }

    public static int dreadWeatherOneIn() {
        return SPEC.isLoaded() ? DREAD_WEATHER_ONE_IN.get() : DreadWeatherRules.STORM_ONE_IN;
    }

    /** The mods (by id) whose effects the Dread refuse: infection mods. */
    public static List<? extends String> infectionMods() {
        return SPEC.isLoaded() ? INFECTION_MODS.get() : List.of("spore", "flesh_that_hates");
    }

    public static int chasmaSurfaceFishOneIn() {
        return SPEC.isLoaded() ? CHASMA_SURFACE_EELS.get() : DreadFishRules.CHASMA_SURFACE_ONE_IN;
    }

    public static int patrolOneIn() {
        return patrolOneIn(false);
    }

    public static int patrolOneIn(boolean nearSpire) {
        if (!SPEC.isLoaded()) {
            return nearSpire ? DreadlandsSpawning.PATROL_NEAR_SPIRE_ONE_IN : DreadlandsSpawning.PATROL_ONE_IN;
        }
        return nearSpire ? PATROLS_NEAR_SPIRES.get() : PATROLS.get();
    }

    public static int phantomOneIn(boolean nearSpire) {
        if (!SPEC.isLoaded()) {
            return nearSpire ? DreadlandsSpawning.PHANTOM_NEAR_SPIRE_ONE_IN : DreadlandsSpawning.PHANTOM_ONE_IN;
        }
        return nearSpire ? PHANTOMS_NEAR_SPIRES.get() : PHANTOMS.get();
    }

    /** About one Dreadlands storm in how many is a whiteout (0.54.0). */
    public static int whiteoutOneIn() {
        return SPEC.isLoaded() ? WHITEOUT_STORMS.get() : WeatherRules.WHITEOUT_ONE_IN;
    }

    /** Each player's one-in chance a second of a drift of powder snow in a Dreadlands storm (1.0.25). */
    public static int stormPowderSnowOneIn() {
        return SPEC.isLoaded() ? STORM_POWDER_SNOW.get() : StormRules.DRIFT_ONE_IN;
    }

    /** Ticks a fading lantern or torch waits at least, and at most, for its next step (0.58.0). */
    public static double dreadLightFreezeMinutes() {
        return SPEC.isLoaded() ? DREAD_LIGHT_FREEZE.get() : ColdRules.DEFAULT_MINUTES;
    }

    public static int flameFadeMinTicks() {
        return (SPEC.isLoaded() ? FLAME_FADE_MIN.get() : 30) * 20;
    }

    public static int flameFadeMaxTicks() {
        return Math.max(flameFadeMinTicks(), (SPEC.isLoaded() ? FLAME_FADE_MAX.get() : 45) * 20);
    }

    public static boolean crownStormSight() {
        return !SPEC.isLoaded() || CROWN_STORM_SIGHT.get();
    }

    public static double crownWhiteoutSight() {
        return SPEC.isLoaded() ? CROWN_WHITEOUT_SIGHT.get() : 0.75;
    }

    public static int siphonTargets() {
        return SPEC.isLoaded() ? SIPHON_TARGETS.get() : DEFAULT_SIPHON_TARGETS;
    }

    /** The queen's siphon scale on difficulty {@code id} (0 Peaceful to 3 Hard): 0 to 1 in quarters (1.0.13). */
    public static float queenSiphon(int id) {
        int i = Math.max(0, id - 1);
        return DreadDebuffs.siphonScale(SPEC.isLoaded() ? QUEEN_SIPHON[i].get() : DEFAULT_QUEEN_SIPHON[i]);
    }

    /** The same for any other Dread mob. */
    public static float dreadSiphon(int id) {
        int i = Math.max(0, id - 1);
        return DreadDebuffs.siphonScale(SPEC.isLoaded() ? DREAD_SIPHON[i].get() : DEFAULT_DREAD_SIPHON[i]);
    }

    /** The same for a bolt's shooter not of the Dread. */
    public static float boltSiphon() {
        return DreadDebuffs.siphonScale(SPEC.isLoaded() ? BOLT_SIPHON.get() : DEFAULT_BOLT_SIPHON);
    }

    public static int boltHealTargets() {
        return SPEC.isLoaded() ? BOLT_HEAL_TARGETS.get() : DEFAULT_BOLT_HEAL_TARGETS;
    }

    public static boolean siphonSplit() {
        return SPEC.isLoaded() && SIPHON_SPLIT.get();
    }

    public static boolean regaliaEasesWeather() {
        return !SPEC.isLoaded() || REGALIA_EASES_WEATHER.get();
    }

    /**
     * 1.0.15 moved settings between sections (the owner: "Cleanup the in game mod config ui orginize it"). NeoForge would drop a
     * value found where the spec no longer has it and give the default, so before it reads {@code file} each value we know by
     * name (names are unique) that sits elsewhere is moved to its place, unless that place already has one. Anything else is
     * left for NeoForge. Returns how many moved.
     */
    public static int migrate(Path file) {
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        Map<String, List<String>> places = new LinkedHashMap<>();
        paths(SPEC.getValues(), new ArrayList<>(), places);
        try (CommentedFileConfig config = CommentedFileConfig.builder(file).sync().preserveInsertionOrder().build()) {
            config.load();
            Map<List<String>, Object> found = new LinkedHashMap<>();
            leaves(config, new ArrayList<>(), found);
            int moved = 0;
            for (Map.Entry<List<String>, Object> entry : found.entrySet()) {
                List<String> from = entry.getKey();
                List<String> to = places.get(from.get(from.size() - 1));
                if (to != null && !to.equals(from) && !config.contains(to)) {
                    // A stale value where one of its sections now goes (1.0.12's bolt_siphon, a section since 1.0.15) is dropped.
                    for (int i = 1; i < to.size(); i++) {
                        List<String> part = to.subList(0, i);
                        if (config.contains(part) && !(config.get(part) instanceof Config)) {
                            config.remove(part);
                        }
                    }
                    config.set(to, entry.getValue());
                    config.remove(from);
                    moved++;
                }
            }
            if (moved > 0) {
                prune(config);
                config.save();
                LogUtils.getLogger().info("Dread Patch moved {} settings to their new sections in {}", moved, file.getFileName());
            }
            return moved;
        } catch (Exception e) {
            LogUtils.getLogger().warn("Dread Patch couldn't move its settings to their new sections in {}: {}", file, e.toString());
            return 0;
        }
    }

    private static void paths(UnmodifiableConfig config, List<String> at, Map<String, List<String>> out) {
        for (UnmodifiableConfig.Entry entry : config.entrySet()) {
            List<String> path = new ArrayList<>(at);
            path.add(entry.getKey());
            if (entry.getValue() instanceof UnmodifiableConfig section) {
                paths(section, path, out);
            } else {
                out.put(entry.getKey(), path);
            }
        }
    }

    /** Sections the moves left empty, gone. */
    private static void prune(Config config) {
        for (UnmodifiableConfig.Entry entry : new ArrayList<UnmodifiableConfig.Entry>(config.entrySet())) {
            if (entry.getValue() instanceof Config section) {
                prune(section);
                if (section.isEmpty()) {
                    config.remove(List.of(entry.getKey()));
                }
            }
        }
    }

    private static void leaves(UnmodifiableConfig config, List<String> at, Map<List<String>, Object> out) {
        for (UnmodifiableConfig.Entry entry : config.entrySet()) {
            List<String> path = new ArrayList<>(at);
            path.add(entry.getKey());
            if (entry.getValue() instanceof Config section) {
                leaves(section, path, out);
            } else {
                out.put(path, entry.getValue());
            }
        }
    }

    /** Every setting by its name (the last part of its path; they're unique), in the file's order (0.58.0, for {@code /dreadpatch config}). */
    public static Map<String, ModConfigSpec.ConfigValue<?>> values() {
        Map<String, ModConfigSpec.ConfigValue<?>> out = new LinkedHashMap<>();
        collect(SPEC.getValues(), out);
        return out;
    }

    private static void collect(UnmodifiableConfig config, Map<String, ModConfigSpec.ConfigValue<?>> out) {
        for (UnmodifiableConfig.Entry entry : config.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof ModConfigSpec.ConfigValue<?> setting) {
                out.put(entry.getKey(), setting);
            } else if (value instanceof UnmodifiableConfig section) {
                collect(section, out);
            }
        }
    }

    /**
     * Sets {@code setting} from text, if it parses as its kind and is in its range, and saves the file (NeoForge
     * reloads it, so it applies at once). Whether it took.
     */
    @SuppressWarnings("unchecked")
    public static boolean set(ModConfigSpec.ConfigValue<?> setting, String text) {
        Object current = setting.get();
        Object parsed;
        try {
            if (current instanceof Boolean) {
                if (!text.equalsIgnoreCase("true") && !text.equalsIgnoreCase("false")) {
                    return false;
                }
                parsed = Boolean.parseBoolean(text);
            } else if (current instanceof Integer) {
                parsed = Integer.parseInt(text);
            } else if (current instanceof Double) {
                parsed = Double.parseDouble(text);
            } else if (current instanceof Enum<?> value) {
                // A name of its kind, any case (0.96.0: the doors' difficulty).
                parsed = null;
                for (Object constant : value.getDeclaringClass().getEnumConstants()) {
                    if (((Enum<?>) constant).name().equalsIgnoreCase(text)) {
                        parsed = constant;
                    }
                }
                if (parsed == null) {
                    return false;
                }
            } else {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        ModConfigSpec.ValueSpec spec = SPEC.getSpec().get(setting.getPath());
        if (spec == null || !spec.test(parsed)) {
            return false;
        }
        ((ModConfigSpec.ConfigValue<Object>) setting).set(parsed);
        setting.save();
        return true;
    }

    /** How long until a spire's encounter comes again to a player, in milliseconds. */
    public static long encounterResetMillis() {
        double hours = SPEC.isLoaded() ? ENCOUNTER_RESET_HOURS.get() : DEFAULT_ENCOUNTER_RESET_HOURS;
        return (long) (hours * 3_600_000L);
    }
}
