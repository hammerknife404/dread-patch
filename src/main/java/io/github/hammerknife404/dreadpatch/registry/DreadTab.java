package io.github.hammerknife404.dreadpatch.registry;

import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.item.DreadBanner;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Dread Patch's own creative tab (1.0.8, the owner: "A proper creative mode tab"), after the spawn eggs: everything of
 * ours in one place, grouped (the Dread and their eggs; materials; armour and her regalia; her weapons and tools; dragon
 * armour; tomes; blocks; potions; music), plus her sword and staff (Ice and Fire's items, made hers) and the Dread
 * Banner and Shield. Anything of ours left out of those groups still comes last, so a new item is never missing. The
 * same items stay in vanilla's tabs too ({@code DreadPatch#onCreativeTabs}).
 */
public final class DreadTab {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DreadPatch.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("dreadpatch", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.dreadpatch"))
            .icon(() -> new ItemStack(DreadGear.DREAD_QUEEN_CROWN.get()))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .displayItems((parameters, output) -> contents(parameters.holders()).forEach(output::accept))
            .build());

    private DreadTab() {
    }

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }

    private static List<ItemStack> contents(HolderLookup.Provider registries) {
        Set<Item> listed = new HashSet<>();
        List<ItemStack> stacks = new ArrayList<>();
        Consumer<ItemStack> add = stack -> {
            if (!stack.isEmpty()) {
                listed.add(stack.getItem());
                stacks.add(stack);
            }
        };
        Consumer<ItemLike> item = like -> add.accept(new ItemStack(like));

        // The Dread.
        item.accept(ModRegistries.DREAD_QUEEN_SPAWN_EGG.get());
        add.accept(DreadPatch.queenWithSyndrigossaEgg());
        item.accept(ModRegistries.SYNDRIGOSSA_SPAWN_EGG.get());
        add.accept(DreadPatch.ancientSyndrigossaEgg());
        item.accept(ModRegistries.RIMEFROST_DRAGON_SPAWN_EGG.get());
        item.accept(ModRegistries.DREAD_PHANTOM_SPAWN_EGG.get());
        item.accept(ModRegistries.MINIATURE_DREAD_PHANTOM_SPAWN_EGG.get());
        item.accept(ModRegistries.DREAD_FISH_SPAWN_EGG.get());
        item.accept(ModRegistries.SYNDRIGOSSA_EGG.get());
        // Materials.
        item.accept(DreadGear.RIMEFROST_DRAGON_SCALE.get());
        item.accept(DreadGear.RIMEFROST_DRAGON_BLOOD.get());
        item.accept(DreadGear.DREAD_DRAGONSTEEL_INGOT.get());
        // Her regalia, her sword and staff, her banner and shield.
        DreadGear.regalia().forEach(piece -> item.accept(piece.get()));
        iceAndFire("dread_queen_sword").ifPresent(item);
        iceAndFire("dread_queen_staff").ifPresent(item);
        add.accept(DreadBanner.banner(registries));
        add.accept(DreadBanner.shield(registries));
        // Armour, weapons and tools.
        DreadGear.armor().forEach(piece -> item.accept(piece.get()));
        item.accept(DreadGear.DREAD_DRAGONSTEEL_SWORD.get());
        item.accept(DreadGear.DREAD_DRAGONSTEEL_PICKAXE.get());
        item.accept(DreadGear.DREAD_DRAGONSTEEL_AXE.get());
        item.accept(DreadGear.DREAD_DRAGONSTEEL_SHOVEL.get());
        item.accept(DreadGear.DREAD_DRAGONSTEEL_HOE.get());
        DreadDragonArmor.ARMOR.forEach(piece -> item.accept(piece.get()));
        DreadTomes.items().forEach(tome -> item.accept(tome.get()));
        // Blocks.
        Dreadwood.items().forEach(block -> item.accept(block.get()));
        item.accept(DreadDragonArmor.DREAD_DRAGONSTEEL_BLOCK_ITEM.get());
        item.accept(DreadForge.SCALE_BLOCK_ITEM.get());
        DreadForge.forgeItems().forEach(block -> item.accept(block.get()));
        item.accept(ModRegistries.DREAD_LANTERN_ITEM.get());
        item.accept(DreadCampfire.ITEM.get());
        item.accept(Hoard.IRON_PILE_ITEM.get());
        // Potions, in each form vanilla brews.
        List<Holder<Potion>> potions = List.of(DreadPotions.RIMEFROST, DreadPotions.LONG_RIMEFROST, DreadPotions.STRONG_RIMEFROST,
                DreadPotions.WITHERING_RIME, DreadPotions.LONG_WITHERING_RIME, DreadPotions.STRONG_WITHERING_RIME,
                DreadPotions.HEARTHBLOOD, DreadPotions.LONG_HEARTHBLOOD, DreadPotions.STRONG_HEARTHBLOOD);
        for (Item form : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.TIPPED_ARROW)) {
            for (Holder<Potion> potion : potions) {
                ItemStack stack = new ItemStack(form);
                stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));
                stacks.add(stack);
            }
        }
        // Music.
        item.accept(ModRegistries.MUSIC_DISC_ENTOMBED_IN_RIMEFROST.get());
        item.accept(ModRegistries.MUSIC_DISC_BENEATH_THE_RIMEFROST.get());
        item.accept(ModRegistries.MUSIC_DISC_BENEATH_THE_PERMAFROST.get());
        // Anything of ours not above.
        for (Item other : BuiltInRegistries.ITEM) {
            if (BuiltInRegistries.ITEM.getKey(other).getNamespace().equals(DreadPatch.MODID) && !listed.contains(other)) {
                item.accept(other);
            }
        }
        return stacks;
    }

    private static Optional<Item> iceAndFire(String path) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("iceandfire", path));
    }
}
