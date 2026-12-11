package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.magic.DreadFishRules;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.function.BooleanSupplier;

/**
 * The Dread eating what's dropped (0.83.0, the owner: "Extend the food eating behavior of the dread fish to the dread
 * beasts. Plan for a list or method that allows the dread to consume most organic dropped items, but only food heals").
 * What they eat is {@link #EATS} ({@code #dreadpatch:dread_eats}: most organic things: food, seeds and crops, eggs,
 * mushrooms, meat and fish, bones, leather and hide, feathers, string, wool, slime, ink, spider eyes, saplings, leaves,
 * flowers) or anything edible, but never {@link #REFUSES} ({@code #dreadpatch:dread_refuses}: golden apples and carrots);
 * a pack can add to either. Only food heals ({@link DreadFishRules#heal}: an eighth of its nutrition, 0.25 to 1); the rest is
 * just eaten. Dread Fish (since 0.71.0, their own list until 0.83.0), Ice and Fire's Dread Beasts and (0.84.0, the owner:
 * "extend the beast eating to scuttlers too") its Dread Scuttlers eat, with nothing to fight: the nearest such item in
 * reach of their search, one at a time.
 * <p>Fed or not (0.85.0, the owner: "Enable eating trait by default even at full health/hunger (lower AI priority if
 * uninjured)"): a beast or scuttler eats whatever its health (and since 0.86.0 dread phantoms swoop on it: their own
 * {@code DreadPhantom.FeedGoal}), but a hurt one puts eating before wandering
 * ({@link #HURT_PRIORITY}) and a whole one after it ({@link #WHOLE_PRIORITY}), so it eats only when idle.
 */
public final class DreadFeeding {
    public static final TagKey<Item> EATS = TagKey.create(Registries.ITEM, DreadPatch.id("dread_eats"));
    public static final TagKey<Item> REFUSES = TagKey.create(Registries.ITEM, DreadPatch.id("dread_refuses"));
    /** How far a beast or a scuttler looks for something to eat. */
    static final double BEAST_SEARCH = 8.0;
    /** Its eating, hurt: over Ice and Fire's wandering (5); whole, under it (and its looking about, which don't share a flag). */
    static final int HURT_PRIORITY = 4;
    static final int WHOLE_PRIORITY = 6;
    /** A Rimefrost dragon's (1.0.30): over Ice and Fire's dragons' wandering (7) hurt, under it and their looking about (8) whole. */
    static final int DRAGON_HURT_PRIORITY = 6;
    static final int DRAGON_WHOLE_PRIORITY = 9;
    /** How far a Rimefrost dragon looks for something to eat, and how much hunger a point of nutrition fills (Ice and Fire's). */
    static final double DRAGON_SEARCH = 16.0;
    static final int DRAGON_HUNGER_PER_NUTRITION = 10;

    private DreadFeeding() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadFeeding::onJoin);
        gameBus.addListener(DreadFeeding::onRiddenTick);
    }

    /**
     * A ridden scuttler eats what it walks over (0.98.20, the owner: "The scuttlers should eat food they walk over when
     * ridden still"): its rider steers it, and a ridden mob's own moving goals stand aside (vanilla's control flags), so
     * it can't go after food; but what lies under or beside it, it takes a bite of in passing, at its usual pace, in a
     * fight too.
     */
    private static void onRiddenTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof DreadScuttlerEntity scuttler) || scuttler.level().isClientSide || !scuttler.isVehicle()
                || !scuttler.isAlive() || scuttler.tickCount % DreadFishRules.EAT_TICKS != 0) {
            return;
        }
        scuttler.level().getEntitiesOfClass(ItemEntity.class, scuttler.getBoundingBox().inflate(0.5, 0.25, 0.5),
                        item -> item.isAlive() && !item.hasPickUpDelay() && eats(item.getItem()))
                .stream().findFirst().ifPresent(item -> eat(scuttler, item));
    }

    /**
     * Goals aren't saved: a Dread mob's is added each time it joins a level. Beasts and scuttlers until 1.0.6; since then
     * (the owner: "all dread hunger can eat") every Dread mob on the ground, Ice and Fire's thralls, ghouls, knights, liches
     * and horses and the risen among them; the fish and phantoms have their own, dragons Ice and Fire's hunger, and the
     * queen her own after a rest ({@link DreadQueen}).
     */
    private static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob && eatsOnFoot(mob)) {
            mob.goalSelector.addGoal(HURT_PRIORITY, new EatDroppedGoal(mob, BEAST_SEARCH, Boolean.TRUE));
            mob.goalSelector.addGoal(WHOLE_PRIORITY, new EatDroppedGoal(mob, BEAST_SEARCH, Boolean.FALSE));
        }
    }

    /**
     * A Rimefrost dragon (Syndrigossa too) eats as the Dread do (1.0.30, the owner: "Rimefrost Dragons also Eat like the
     * dread"): anything the Dread eat, hungry or not, hurt before wandering and whole after it, healing only by food and
     * filling its hunger by it; only on the ground and free to move ({@code allowed}: not sitting, asleep, ridden or flying).
     * Ice and Fire's own hunger for meat stays beside it.
     */
    static void addDragonGoals(Mob dragon, BooleanSupplier allowed) {
        dragon.goalSelector.addGoal(DRAGON_HURT_PRIORITY, new EatDroppedGoal(dragon, DRAGON_SEARCH, Boolean.TRUE, allowed));
        dragon.goalSelector.addGoal(DRAGON_WHOLE_PRIORITY, new EatDroppedGoal(dragon, DRAGON_SEARCH, Boolean.FALSE, allowed));
    }

    /** Whether {@code mob} is one of the Dread that eats with {@link EatDroppedGoal}s added on joining. */
    static boolean eatsOnFoot(Mob mob) {
        return RisenDread.dread(mob) && !(mob instanceof DreadQueen || mob instanceof DragonBaseEntity || mob instanceof DreadFish
                || mob instanceof DreadPhantom || mob instanceof FlyingMob || mob instanceof WaterAnimal);
    }

    /** Whether the Dread eat it. */
    public static boolean eats(ItemStack stack) {
        return !stack.isEmpty() && !stack.is(REFUSES) && (stack.is(EATS) || stack.has(DataComponents.FOOD));
    }

    /** Eats one of the item's stack: healing by it if it's food, crumbs (or bubbles, in water) and a bite's sound either way. */
    public static void eat(Mob mob, ItemEntity item) {
        // Another may have eaten it, or it merged away, this same tick: an empty stack crashed the server's tick (0.83.0's
        // smoke test: crumbs drawn from an empty stack throw).
        if (!item.isAlive() || item.getItem().isEmpty()) {
            return;
        }
        ItemStack stack = item.getItem().copy();
        ItemStack bite = stack.copyWithCount(1);
        FoodProperties food = stack.get(DataComponents.FOOD);
        stack.shrink(1);
        if (stack.isEmpty()) {
            item.discard();
        } else {
            item.setItem(stack);
        }
        if (food != null) {
            mob.heal(DreadFishRules.heal(food.nutrition()));
            // A Rimefrost dragon's hunger fills as Ice and Fire's does from meat (its nutrition times 10), from any food (1.0.30).
            if (mob instanceof DragonBaseEntity dragon) {
                dragon.setHunger(Math.min(100, dragon.getHunger() + food.nutrition() * DRAGON_HUNGER_PER_NUTRITION));
            }
        }
        mob.playSound(SoundEvents.GENERIC_EAT, 0.6F, mob.getVoicePitch());
        if (mob.level() instanceof ServerLevel level) {
            if (mob.isInWater()) {
                level.sendParticles(ParticleTypes.BUBBLE, item.getX(), item.getY() + 0.1, item.getZ(), 4, 0.1, 0.1, 0.1, 0.02);
            } else {
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, bite), item.getX(), item.getY() + 0.15, item.getZ(), 6, 0.1, 0.05, 0.1, 0.05);
            }
        }
    }

    /**
     * With nothing to fight, now and then (a 1-in-5 roll: a goal's {@code canUse} runs only on alternate ticks, so a
     * tick-count step can miss every check) it makes for the nearest thing it eats within its search, not on pickup delay,
     * and eats it a mouthful at a time once in reach (within half its width and a block and a half across, a block and a half under to
     * its height and a block and a half over).
     */
    public static final class EatDroppedGoal extends Goal {
        private final Mob mob;
        private final double search;
        /** Only while hurt (true), only while whole (false), or either (null). */
        private final @Nullable Boolean hurt;
        /** Only while this holds (the queen's rest, 1.0.6); always if null. */
        private final @Nullable BooleanSupplier allowed;
        private @Nullable ItemEntity food;
        private int timer;

        public EatDroppedGoal(Mob mob, double search) {
            this(mob, search, null);
        }

        public EatDroppedGoal(Mob mob, double search, @Nullable Boolean hurt) {
            this(mob, search, hurt, null);
        }

        public EatDroppedGoal(Mob mob, double search, @Nullable Boolean hurt, @Nullable BooleanSupplier allowed) {
            this.mob = mob;
            this.search = search;
            this.hurt = hurt;
            this.allowed = allowed;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        private boolean wanted(ItemEntity item) {
            return item.isAlive() && !item.hasPickUpDelay() && eats(item.getItem());
        }

        @Override
        public boolean canUse() {
            if (this.mob.getTarget() != null || this.allowed != null && !this.allowed.getAsBoolean() || this.mob.getRandom().nextInt(5) != 0
                    || this.hurt != null && this.hurt != this.mob.getHealth() < this.mob.getMaxHealth()) {
                return false;
            }
            this.food = this.mob.level().getEntitiesOfClass(ItemEntity.class, this.mob.getBoundingBox().inflate(this.search), this::wanted)
                    .stream().min(Comparator.comparingDouble(this.mob::distanceToSqr)).orElse(null);
            return this.food != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.food != null && this.wanted(this.food) && this.mob.getTarget() == null && this.timer < 300
                    && (this.allowed == null || this.allowed.getAsBoolean())
                    && this.mob.distanceToSqr(this.food) < (this.search + 4) * (this.search + 4);
        }

        @Override
        public void start() {
            this.timer = 0;
        }

        @Override
        public void stop() {
            this.food = null;
            this.mob.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        private boolean inReach(ItemEntity item) {
            // Half its width and a block and a half (1.0.6; a block until then, which a thrall's path, done a block short,
            // left it just out of).
            double across = this.mob.getBbWidth() / 2.0 + 1.5;
            double dx = item.getX() - this.mob.getX();
            double dz = item.getZ() - this.mob.getZ();
            double dy = item.getY() - this.mob.getY();
            return dx * dx + dz * dz <= across * across && dy >= -1.5 && dy <= this.mob.getBbHeight() + 1.5;
        }

        @Override
        public void tick() {
            if (this.food == null) {
                return;
            }
            this.timer++;
            this.mob.getLookControl().setLookAt(this.food);
            if (this.inReach(this.food)) {
                this.mob.getNavigation().stop();
                if (this.timer % DreadFishRules.EAT_TICKS == 0 && this.wanted(this.food)) {
                    eat(this.mob, this.food);
                }
            } else if (this.timer % 10 == 1) {
                // To its own block (1.0.6): a path to an entity is done a block short.
                Path path = this.mob.getNavigation().createPath(this.food.blockPosition(), 0);
                if (path != null) {
                    this.mob.getNavigation().moveTo(path, 1.0);
                } else {
                    this.mob.getNavigation().moveTo(this.food, 1.0);
                }
            }
        }
    }
}
