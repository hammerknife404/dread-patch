package io.github.hammerknife404.dreadpatch.item;

import com.iafenvoy.iceandfire.registry.IafBannerPatterns;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;

/**
 * The Dread Banner (0.99.0, the owner: "Dread banner is carried on Syndragossa as a boss", "Dread Knights And Dread Lichs
 * will carry a dread banner on their backs", thralls and liches "sometimes spawn with shields"): a vanilla black banner
 * in the Dread's colours, a cyan glow rising from its foot, a pale blue skull, a grey border and base; and a shield bearing
 * the same (until 1.0.8; since, the dread knight's). Not an item of ours: vanilla's banner and shield with their pattern components, named.
 */
public final class DreadBanner {
    public static final DyeColor BASE = DyeColor.BLACK;

    private DreadBanner() {
    }

    public static BannerPatternLayers patterns(HolderLookup.Provider registries) {
        HolderGetter<BannerPattern> patterns = registries.lookupOrThrow(Registries.BANNER_PATTERN);
        return new BannerPatternLayers.Builder()
                .add(patterns.getOrThrow(BannerPatterns.GRADIENT_UP), DyeColor.CYAN)
                .add(patterns.getOrThrow(BannerPatterns.SKULL), DyeColor.LIGHT_BLUE)
                .add(patterns.getOrThrow(BannerPatterns.BORDER), DyeColor.GRAY)
                .add(patterns.getOrThrow(BannerPatterns.STRIPE_BOTTOM), DyeColor.GRAY)
                .build();
    }

    public static ItemStack banner(HolderLookup.Provider registries) {
        ItemStack banner = new ItemStack(Items.BLACK_BANNER);
        banner.set(DataComponents.BANNER_PATTERNS, patterns(registries));
        banner.set(DataComponents.ITEM_NAME, Component.translatable("item.dreadpatch.dread_banner"));
        return banner;
    }

    /**
     * Since 1.0.8 (the owner: "All shields that dread mobs spawn with mimic the dread knights, spicifically the banner pattern
     * on it"): Ice and Fire's dread knight's shield, a cyan field and its white dread pattern, no longer the banner's.
     */
    public static BannerPatternLayers shieldPatterns(HolderLookup.Provider registries) {
        HolderGetter<BannerPattern> patterns = registries.lookupOrThrow(Registries.BANNER_PATTERN);
        return new BannerPatternLayers.Builder()
                .add(patterns.getOrThrow(BannerPatterns.BASE), DyeColor.CYAN)
                .add(patterns.getOrThrow(IafBannerPatterns.PATTERN_DREAD), DyeColor.WHITE)
                .build();
    }

    public static ItemStack shield(HolderLookup.Provider registries) {
        ItemStack shield = new ItemStack(Items.SHIELD);
        shield.set(DataComponents.BANNER_PATTERNS, shieldPatterns(registries));
        shield.set(DataComponents.ITEM_NAME, Component.translatable("item.dreadpatch.dread_shield"));
        return shield;
    }
}
