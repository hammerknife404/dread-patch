package io.github.hammerknife404.dreadpatch.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Hearthblood (1.0.11, the owner: "Potion/curios/food - some kind of buff to reduce or negate the negation of healing debuff
 * frome withering rime status"; asked: a potion): fire dragon's blood in the veins, warm enough that Withering Rime can't shut
 * all healing out. Hearthblood I lets half of each heal through it, II and up all of it ({@code DreadDebuffs.healThrough},
 * applied in {@code DreadEvents}). Nothing else: it's no help where there's no Withering Rime.
 */
public class HearthbloodEffect extends MobEffect {
    /** Ember red. */
    public static final int COLOR = 0xE0602A;

    public HearthbloodEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }
}
