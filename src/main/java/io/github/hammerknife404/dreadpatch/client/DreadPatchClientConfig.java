package io.github.hammerknife404.dreadpatch.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * How her regalia looks (0.98.7, a client config, {@code config/dreadpatch-client.toml}; on the mods list's config
 * screen too). The owner: "include toggles to enable the classic dread regalia armor, sword and staff"; "classic
 * textures are the default, but use the armor variant with the bodice bust"; then of the winged bodice's wings, "Toggle
 * for both elytra wing types, with new model the default". Classic is the look before 0.81.0: the armour her own
 * outfit's boxes (bust and all) in her Ice and Fire texture, on her as her own outfit; the sword and staff Ice and
 * Fire's models. Read each time something's drawn, so a change shows at once.
 * <p>Since 1.0.14 (the owner, asked whether the Dread storms' muffling has settings: "yes add it") the sound filters
 * ({@link SoundFilters}) too: the storms' muffling on or off and how strong, whether music, jukeboxes and note blocks are
 * muffled, and our own sounds' high cut. Read as each sound starts and every half second, so a change is heard at once.
 */
public final class DreadPatchClientConfig {
    public enum Wings { DRAGON, ELYTRA }

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue CLASSIC_ARMOR;
    private static final ModConfigSpec.BooleanValue CLASSIC_SWORD;
    private static final ModConfigSpec.BooleanValue CLASSIC_STAFF;
    private static final ModConfigSpec.EnumValue<Wings> WINGS;
    private static final ModConfigSpec.BooleanValue STORM_MUFFLING;
    private static final ModConfigSpec.DoubleValue MUFFLING_STRENGTH;
    private static final ModConfigSpec.BooleanValue MUFFLE_MUSIC;
    private static final ModConfigSpec.BooleanValue SOFTEN_HIGHS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("How the Dread Queen's regalia looks (on you, on her, in hand).").push("regalia");
        CLASSIC_ARMOR = builder.comment("Her regalia's armour in its classic look: her own outfit in Ice and Fire's texture, bust and all, as she wears it.",
                "Off: the redrawn dark steel and cyan regalia.").define("classic_regalia_armor", true);
        CLASSIC_SWORD = builder.comment("Her sword as Ice and Fire draws it. Off: the redrawn glowing blade.").define("classic_regalia_sword", true);
        CLASSIC_STAFF = builder.comment("Her staff as Ice and Fire draws it. Off: the redrawn glowing staff.").define("classic_regalia_staff", true);
        WINGS = builder.comment("The winged bodice's wings: DRAGON, its ice-bone dragon wings; ELYTRA, a vanilla elytra's.")
                .defineEnum("regalia_wings", Wings.DRAGON);
        builder.pop();
        builder.comment("How the Dread's weather and Dread Patch's own sounds are heard.").push("sound");
        STORM_MUFFLING = builder.comment("The Dread's storms (the Dreadlands' snow, a whiteout, Whiteout Dominion, the storm after her defeat) muffle",
                "sounds around you, the more the further off they are and the worse the weather. Off: never.").define("storm_muffling", true);
        MUFFLING_STRENGTH = builder.comment("How hard they muffle: 1 as it was made (in a whiteout, a sound 8 blocks off at half, 16 off at a fifth),",
                "0.5 half as hard, 0 not at all.").defineInRange("storm_muffling_strength", 1.0, 0.0, 1.0);
        MUFFLE_MUSIC = builder.comment("Music, jukeboxes and note blocks are muffled by the storms too, as though at least 8 blocks off.",
                "Off: they're never muffled.").define("muffle_music", true);
        SOFTEN_HIGHS = builder.comment("Dread Patch's own sounds (its music, discs, ambience, the dread phantoms' extra layer) have their highs cut a little.",
                "Off: played as they are.").define("soften_dread_sounds", true);
        builder.pop();
        SPEC = builder.build();
    }

    private DreadPatchClientConfig() {
    }

    public static boolean classicArmor() {
        return !SPEC.isLoaded() || CLASSIC_ARMOR.get();
    }

    public static boolean classicSword() {
        return !SPEC.isLoaded() || CLASSIC_SWORD.get();
    }

    public static boolean classicStaff() {
        return !SPEC.isLoaded() || CLASSIC_STAFF.get();
    }

    /** How strong the storms' muffling is: 0 (off) to 1 (1.0.14). */
    public static float stormMuffling() {
        return !SPEC.isLoaded() ? 1.0F : STORM_MUFFLING.get() ? MUFFLING_STRENGTH.get().floatValue() : 0.0F;
    }

    public static boolean muffleMusic() {
        return !SPEC.isLoaded() || MUFFLE_MUSIC.get();
    }

    public static boolean softenHighs() {
        return !SPEC.isLoaded() || SOFTEN_HIGHS.get();
    }

    public static Wings wings() {
        return SPEC.isLoaded() ? WINGS.get() : Wings.DRAGON;
    }
}
