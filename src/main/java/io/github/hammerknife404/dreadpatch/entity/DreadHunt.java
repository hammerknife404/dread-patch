package io.github.hammerknife404.dreadpatch.entity;

import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.item.DreadArmorItem;
import io.github.hammerknife404.dreadpatch.item.DreadRegalia;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import io.github.hammerknife404.dreadpatch.magic.RegaliaBonuses;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * The hidden set bonus (1.0.11, the owner: "Hidden bonus set dread dreagonsteel armor and queens ragailia - dread summons of
 * the players will now target other hostile dread mobs - including the queens. Thoughts - Feels bad not getting to use arguably
 * some of the stronger summons that youve just gotten against enemies that can be a menace."; asked: the spells' summons and
 * the player's Rimefrost dragon, joining the player's fights). A player wearing four pieces of dread dragonsteel or her
 * regalia, mixed as they like, is a {@link #hunts hunter}: their Summon Court, Dread Phantoms, Dread Fish and Dread Beasts and
 * their own Rimefrost dragon fight the wild Dread ({@link #wild}: anything of the Dread no player answers for, the queen, her
 * court and Syndrigossa included) as they fight hostile mobs, and the wild Dread fight back. Never another player's summons,
 * pets or risen. Not on any tooltip.
 * <p>Ice and Fire's dread mobs are allied to every {@code IDreadMob} (their {@code isAlliedTo}), which vanilla's targeting
 * ({@code TargetingConditions}) refuses, so neither Iron's summon goals nor their own revenge would ever pick one. So a hunter's
 * summons get {@link HuntGoal}, which sets the target itself, and a wild one hit by them turns on its attacker
 * ({@link #onDamaged}). Our own Dread (phantom, fish, Rimefrost dragon) drop the alliance and the refusal for a pair
 * {@link #atOdds}.
 */
public final class DreadHunt {
    /** How long after a blow the caster's fight still counts, in ticks. */
    static final int FIGHT_MEMORY = 100;
    /** How far from their caster summons look for wild Dread going for them. */
    static final double GUARD_RANGE = 16.0;
    /** How far a summons goes after a wild one. */
    static final double HUNT_RANGE = 32.0;
    /** "Dread Sovereign's Pact", the hunt's advancement (1.0.12). */
    static final ResourceLocation PACT = DreadPatch.id("regalia/sovereigns_pact");

    private DreadHunt() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadHunt::onJoin);
        gameBus.addListener(DreadHunt::onDamaged);
        gameBus.addListener(DreadHunt::onDeath);
    }

    /**
     * Whether {@code entity} wears four pieces of dread dragonsteel or regalia, mixed or not. A player, in play; anyone in the
     * smoke test, whose casters are villagers (their summons are bound by a player's terms all the same).
     */
    public static boolean hunts(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity wearer)) {
            return false;
        }
        int pieces = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (wearer.getItemBySlot(slot).getItem() instanceof DreadArmorItem armor
                    && (armor.kind() == DreadArmorItem.Kind.STEEL || armor.kind() == DreadArmorItem.Kind.QUEEN)) {
                pieces++;
            }
        }
        return RegaliaBonuses.fullSet(pieces);
    }

    /** Who a hunter-to-be answers to: a player's court member's caster, a tamed dragon's owner, a risen one's raiser. */
    @Nullable
    static Entity master(Entity entity) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return null;
        }
        UUID id = null;
        if (SummonedCourt.isMember(entity)) {
            id = SummonedCourt.unbound(entity) ? null : SummonedCourt.commanderId(entity);
        } else if (entity instanceof OwnableEntity pet) {
            id = pet.getOwnerUUID();
        }
        if (id == null && entity instanceof Mob mob && RisenDread.is(mob)) {
            id = RisenDread.raiserId(mob);
        }
        if (id == null) {
            return null;
        }
        Player player = level.getPlayerByUUID(id);
        return player != null ? player : level.getEntity(id);
    }

    /** Whether {@code entity} answers to a player, online or not: their court, their pet, their risen. */
    private static boolean players(Entity entity) {
        if (SummonedCourt.isMember(entity)) {
            return !SummonedCourt.unbound(entity);
        }
        if (entity instanceof OwnableEntity pet && pet.getOwnerUUID() != null) {
            return true;
        }
        return entity instanceof Mob mob && RisenDread.is(mob) && RisenDread.raiserId(mob) != null
                && mob.level() instanceof ServerLevel level && level.getPlayerByUUID(RisenDread.raiserId(mob)) != null;
    }

    /** Whether {@code entity} is of the Dread and no player's. */
    public static boolean wild(@Nullable Entity entity) {
        return entity != null && RisenDread.dread(entity) && !players(entity);
    }

    /** Whether {@code entity} is a hunter's summons or Rimefrost dragon. */
    public static boolean hunter(@Nullable Entity entity) {
        if (entity == null || entity.level().isClientSide()
                || !(SummonedCourt.playersOwn(entity) || entity instanceof RimefrostDragon dragon && dragon.getOwnerUUID() != null)) {
            return false;
        }
        return hunts(master(entity));
    }

    /** Whether {@code a} and {@code b} may fight across the Dread's alliance: one a hunter's, the other wild. */
    public static boolean atOdds(@Nullable Entity a, @Nullable Entity b) {
        return a != null && b != null && (hunter(a) && wild(b) || hunter(b) && wild(a));
    }

    /** Goals aren't saved: a Rimefrost dragon gets its {@link HuntGoal} as it joins. */
    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        // A court member's comes with the rest of its goals (SummonedCourt.onJoin, which clears them first).
        if (event.getEntity() instanceof RimefrostDragon dragon) {
            // Ice and Fire's owner goals sit at 1-3; with them.
            dragon.targetSelector.addGoal(3, new HuntGoal(dragon, dragon::getOwner));
        }
    }

    /** A wild one hurt by a hunter's turns on it, unless it's busy with something near. */
    private static void onDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Mob victim) || victim.level().isClientSide() || !victim.isAlive()
                || !(event.getSource().getEntity() instanceof LivingEntity attacker) || !wild(victim) || !hunter(attacker)) {
            return;
        }
        LivingEntity current = victim.getTarget();
        if (current == null || !current.isAlive() || victim.distanceToSqr(current) > 12.0 * 12.0) {
            victim.setTarget(attacker);
        }
    }

    /**
     * "Dread Sovereign's Pact" (1.0.12, the owner: "The first time the player that has all the queens regailia euqiped kills a
     * wild dread mob it completes the advancement"): a player in all four pieces of her regalia (the winged bodice counts), whose
     * own blow, or whose summons' or Rimefrost dragon's, kills one of the wild Dread. Hidden until earned.
     */
    private static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        Entity killer = event.getSource().getEntity();
        if (victim.level().isClientSide() || killer == null || !wild(victim)) {
            return;
        }
        Entity owner = killer instanceof ServerPlayer ? killer : hunter(killer) ? master(killer) : null;
        if (!(owner instanceof ServerPlayer player) || !RegaliaBonuses.fullSet(DreadRegalia.pieces(player))) {
            return;
        }
        AdvancementHolder pact = player.server.getAdvancements().get(PACT);
        if (pact != null && !player.getAdvancements().getOrStartProgress(pact).isDone()) {
            player.getAdvancements().award(pact, "pact");
        }
    }

    /**
     * A hunter's summons (or dragon) joining its master's fight with the wild Dread: the one its master last hit or was hit by
     * (in the last {@link #FIGHT_MEMORY} ticks), the one that last hit it, or one going for its master. Sets the target itself
     * (see the class's note).
     */
    public static final class HuntGoal extends TargetGoal {
        private final Supplier<Entity> master;
        @Nullable
        private LivingEntity quarry;

        public HuntGoal(Mob mob, Supplier<Entity> master) {
            super(mob, false);
            this.master = master;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (this.mob.getRandom().nextInt(5) != 0) {
                return false;
            }
            Entity master = this.master.get();
            if (!(master instanceof LivingEntity owner) || !hunter(this.mob)
                    || this.mob instanceof TamableAnimal pet && pet.isOrderedToSit()) {
                return false;
            }
            LivingEntity current = this.mob.getTarget();
            if (current != null && current.isAlive()) {
                return false;
            }
            this.quarry = this.pick(owner);
            return this.quarry != null;
        }

        @Nullable
        private LivingEntity pick(LivingEntity owner) {
            if (owner.tickCount - owner.getLastHurtByMobTimestamp() < FIGHT_MEMORY && this.fair(owner.getLastHurtByMob())) {
                return owner.getLastHurtByMob();
            }
            if (owner.tickCount - owner.getLastHurtMobTimestamp() < FIGHT_MEMORY && this.fair(owner.getLastHurtMob())) {
                return owner.getLastHurtMob();
            }
            if (this.mob.tickCount - this.mob.getLastHurtByMobTimestamp() < FIGHT_MEMORY && this.fair(this.mob.getLastHurtByMob())) {
                return this.mob.getLastHurtByMob();
            }
            AABB around = owner.getBoundingBox().inflate(GUARD_RANGE);
            LivingEntity nearest = null;
            double best = Double.MAX_VALUE;
            for (Mob wild : owner.level().getEntitiesOfClass(Mob.class, around, m -> m.getTarget() == owner && this.fair(m))) {
                double distance = wild.distanceToSqr(this.mob);
                if (distance < best) {
                    best = distance;
                    nearest = wild;
                }
            }
            return nearest;
        }

        private boolean fair(@Nullable LivingEntity target) {
            return target != null && target.isAlive() && target != this.mob && target.level() == this.mob.level()
                    && wild(target) && this.mob.distanceToSqr(target) <= HUNT_RANGE * HUNT_RANGE;
        }

        @Override
        public void start() {
            this.mob.setTarget(this.quarry);
            this.targetMob = this.quarry;
            super.start();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.mob.getTarget();
            return target != null && target.isAlive() && target.level() == this.mob.level() && wild(target) && hunter(this.mob)
                    && this.mob.distanceToSqr(target) <= HUNT_RANGE * HUNT_RANGE * 2.25;
        }

        @Override
        public void stop() {
            super.stop();
            this.quarry = null;
        }
    }
}
