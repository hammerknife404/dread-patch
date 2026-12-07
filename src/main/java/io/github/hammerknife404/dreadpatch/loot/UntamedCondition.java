package io.github.hammerknife404.dreadpatch.loot;

import com.mojang.serialization.MapCodec;
import io.github.hammerknife404.dreadpatch.registry.DreadGear;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.Set;

/**
 * {@code dreadpatch:untamed} (1.0.19): passes unless the entity looted is tame, so a dragon raised or hatched by a
 * player can't be killed for what only wild ones give (the Shatter-Spine scroll in a Rimefrost heart).
 */
public final class UntamedCondition implements LootItemCondition {
    public static final UntamedCondition INSTANCE = new UntamedCondition();
    public static final MapCodec<UntamedCondition> CODEC = MapCodec.unit(INSTANCE);

    private UntamedCondition() {
    }

    @Override
    public LootItemConditionType getType() {
        return DreadGear.UNTAMED_CONDITION.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public boolean test(LootContext context) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        return !(entity instanceof TamableAnimal tame && tame.isTame());
    }
}
