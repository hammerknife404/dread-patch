package io.github.hammerknife404.dreadpatch.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * A block's drops from our table only while it has none of its own (0.98.29; the review: our {@code dreadwood_leaves}
 * table at Ice and Fire's id replaced theirs outright). Ice and Fire ships no loot for its dreadwood leaves, so they
 * dropped nothing; now ours ({@code dreadpatch:blocks/dreadwood_leaves}) is rolled when one breaks, only while the
 * block's own table is missing (the server holds the empty table for it). If Ice and Fire adds one, theirs stands and
 * this does nothing. The block is matched by the modifier's conditions; the table to roll is {@code table}.
 */
public class FallbackTableModifier extends LootModifier {
    public static final MapCodec<FallbackTableModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter(m -> m.table))
            .apply(instance, FallbackTableModifier::new));

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, DreadPatch.MODID);

    static {
        MODIFIERS.register("fallback_table", () -> CODEC);
    }

    private final ResourceKey<LootTable> table;

    public FallbackTableModifier(LootItemCondition[] conditions, ResourceKey<LootTable> table) {
        super(conditions);
        this.table = table;
    }

    public static void register(IEventBus modBus) {
        MODIFIERS.register(modBus);
    }

    @Override
    @SuppressWarnings("deprecation")
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state == null) {
            return generatedLoot;
        }
        var tables = context.getLevel().getServer().reloadableRegistries();
        if (tables.getLootTable(state.getBlock().getLootTable()) != LootTable.EMPTY) {
            // The block has a table of its own: it stands.
            return generatedLoot;
        }
        // Raw: no modifiers on ours, or this would run again inside it.
        tables.getLootTable(this.table).getRandomItemsRaw(context, generatedLoot::add);
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
