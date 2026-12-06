package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.DreadKnightEntity;
import com.iafenvoy.iceandfire.entity.util.IDreadMob;
import io.github.hammerknife404.dreadpatch.DreadPatchConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.EnumSet;

/**
 * The Dread break doors as zombies do (0.96.0, the owner: "Dread mobs can break wooden doors like vanilla zombies on
 * hard difficulty (by default and a toggle for it at all and for other difficulties)"; the server config's
 * {@code dread_break_doors} and {@code dread_break_doors_from}). Since 0.98.0 (the owner's handoff: "Give all Dread
 * mobs wooden door breaking as a server config option, plus a separate Hard-difficulty config toggle for breaking iron
 * doors") every walking one of the Dread ({@link RisenDread#dread}: liches and the queen too; not dragons, horses or
 * anything that flies or swims), and iron doors on Hard ({@code dread_break_iron_doors}), twice as slowly: Dread Knights
 * alone (0.98.1, the owner: "Only Dread Knights can break iron level doors").
 * <p>Each gets vanilla's {@link BreakDoorGoal}, at a zombie's priority, its difficulty test the config's (read each time;
 * vanilla's goal also asks for mob griefing), and {@link IronDoorGoal} beside it. As a zombie's, their pathfinding goes
 * through wooden doors only while they may break them, and through iron ones likewise (vanilla never paths through a
 * closed iron door: its malus is set to a wooden door's then), checked once a second, so a change applies at once:
 * otherwise they'd stand at a door they can't open.
 */
public final class DreadDoors {
    /** An iron door takes this many times a wooden door's 240 ticks (Hard). */
    static final int IRON_TIMES = 2;

    private DreadDoors() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadDoors::onJoin);
        gameBus.addListener(DreadDoors::onTick);
    }

    /**
     * Whether it breaks doors. Not a player's summons (1.0.3, the owner: "Player summoned dread court mobs should not break
     * doors pathing. Use pet teleporting logic instead?"): they neither break nor path through a door, and catch up with
     * their caster as a pet does ({@link SummonedCourt}).
     */
    static boolean breaker(Object entity) {
        return entity instanceof Mob mob && RisenDread.dread(mob) && !SummonedCourt.playersOwn(mob) && !(mob instanceof DragonBaseEntity)
                && !(mob instanceof AbstractHorse) && mob.getNavigation() instanceof GroundPathNavigation;
    }

    /** Goals aren't saved: given on every join. */
    private static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && breaker(event.getEntity())) {
            Mob mob = (Mob) event.getEntity();
            if (mob instanceof IDreadMob && mob.getNavigation().getClass() == GroundPathNavigation.class) {
                // Ours, to plan through fence gates (1.0.8); a knight's and the queen's are ours already, one that climbs its own.
                Ducking.install(mob, Ducking.ducks(mob));
            }
            mob.goalSelector.addGoal(1, new BreakDoorGoal(mob, DreadPatchConfig::dreadBreakDoors));
            mob.goalSelector.addGoal(1, new GateGoal(mob));
            if (mob instanceof DreadKnightEntity) {
                mob.goalSelector.addGoal(1, new IronDoorGoal(mob));
            }
            mob.targetSelector.addGoal(3, new ShutInGoal(mob));
            update(mob);
        }
    }

    private static void onTick(EntityTickEvent.Post event) {
        if (event.getEntity().tickCount % 20 == 0 && !event.getEntity().level().isClientSide() && breaker(event.getEntity())) {
            update((Mob) event.getEntity());
        }
    }

    /**
     * Its pathing through doors as its breaking allows: by difficulty, config and mob griefing (0.98.13, a review: with
     * griefing off they planned through doors they'd never break, and pushed at them forever). Only the Dread's own: a
     * risen villager or guard keeps its own door opening.
     */
    private static void update(Mob mob) {
        if (!(mob instanceof IDreadMob)) {
            return;
        }
        // Its own, not its mount's (0.99.0, a review: riding, getNavigation is the horse's).
        if (mob.isPassenger()) {
            return;
        }
        boolean griefing = EventHooks.canEntityGrief(mob.level(), mob);
        ((GroundPathNavigation) mob.getNavigation()).setCanOpenDoors(griefing && DreadPatchConfig.dreadBreakDoors(mob.level().getDifficulty()));
        boolean iron = griefing && mob instanceof DreadKnightEntity && DreadPatchConfig.dreadBreakIronDoors(mob.level().getDifficulty());
        mob.setPathfindingMalus(PathType.DOOR_IRON_CLOSED, iron ? 0.0F : -1.0F);
    }

    /** Whether {@code mob} may break wooden doors, and fence gates (1.0.8), now: on the config's difficulties, with mob griefing. */
    public static boolean mayBreakWooden(Mob mob) {
        return breaker(mob) && DreadPatchConfig.dreadBreakDoors(mob.level().getDifficulty()) && EventHooks.canEntityGrief(mob.level(), mob);
    }

    /** Whether {@code mob} may break iron doors now: a Dread Knight, on the config's difficulties, with mob griefing. */
    public static boolean mayBreakIron(Mob mob) {
        return mob instanceof DreadKnightEntity && DreadPatchConfig.dreadBreakIronDoors(mob.level().getDifficulty())
                && EventHooks.canEntityGrief(mob.level(), mob);
    }

    /** Whether {@code mob} may break any door now (wooden ones, or a knight's iron ones). */
    static boolean mayBreakDoors(Mob mob) {
        return mayBreakIron(mob) || DreadPatchConfig.dreadBreakDoors(mob.level().getDifficulty()) && EventHooks.canEntityGrief(mob.level(), mob);
    }

    static boolean iron(BlockState state) {
        return state.getBlock() instanceof DoorBlock && !DoorBlock.isWoodenDoor(state);
    }

    /**
     * Vanilla's {@link BreakDoorGoal}, at an iron door: it looks along its path as vanilla's does, for an iron door where
     * vanilla's looks for a wooden one, and takes {@link #IRON_TIMES} as long.
     */
    static final class IronDoorGoal extends BreakDoorGoal {
        IronDoorGoal(Mob mob) {
            super(mob, IRON_TIMES * 240, DreadPatchConfig::dreadBreakIronDoors);
            // Its feet held while it works (0.98.30): 24 s at a door it can't see through, it forgot what it was after,
            // and wandering walked it off before the door gave (the smoke test's flaky door, the rest of the time).
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!(this.mob.getNavigation() instanceof GroundPathNavigation navigation)
                    || !DreadPatchConfig.dreadBreakIronDoors(this.mob.level().getDifficulty())
                    || !EventHooks.canEntityGrief(this.mob.level(), this.mob)) {
                return false;
            }
            this.hasDoor = false;
            Path path = navigation.getPath();
            // Pushing into it along its path, as vanilla's.
            if (this.mob.horizontalCollision && path != null && !path.isDone()) {
                for (int i = 0; i < Math.min(path.getNextNodeIndex() + 2, path.getNodeCount()) && !this.hasDoor; i++) {
                    Node node = path.getNode(i);
                    BlockPos pos = new BlockPos(node.x, node.y + 1, node.z);
                    double reach = 1.0 + this.mob.getBbWidth() * 0.5 + 0.25;
                    if (this.mob.distanceToSqr(pos.getX() + 0.5, this.mob.getY(), pos.getZ() + 0.5) <= reach * reach && iron(this.mob.level().getBlockState(pos))) {
                        this.doorPos = pos;
                        this.hasDoor = true;
                    }
                }
            }
            if (!this.hasDoor) {
                // Or standing at it with what it fights beyond (0.98.30): a knight 1.5 times a man's size stands with its
                // middle a block short of the door, not in it, and its path was often dropped as it stood stuck there, so
                // vanilla's look (its path, else the block it stands in) found no door and it waited (the smoke test's
                // flaky door: half its runs).
                BlockPos ahead = this.ahead();
                if (ahead != null) {
                    this.doorPos = ahead;
                    this.hasDoor = true;
                }
            }
            return this.hasDoor && !this.isOpen();
        }

        /**
         * Kept at it within 2 blocks of the door plus its own width (0.98.30): vanilla's 2 is a zombie's, and a knight
         * 1.5 times a man's size, shoved back half a block as it worked, lost the door and started over, 24 s each time.
         */
        @Override
        public boolean canContinueToUse() {
            return this.breakTime <= this.getDoorBreakTime() && !this.isOpen()
                    && this.doorPos.closerToCenterThan(this.mob.position(), 2.0 + this.mob.getBbWidth())
                    && DreadPatchConfig.dreadBreakIronDoors(this.mob.level().getDifficulty())
                    && this.mob.level().getBlockState(this.doorPos).getBlock() instanceof DoorBlock;
        }

        /**
         * An iron door it stands at (0.99.0, a review: one point straight toward its target found the wall beside a door
         * when its target was off to one side): the nearest in or round its box, at its feet or a block up, the one it
         * stands in among them (vanilla's look); only with a target, so it doesn't break doors it merely brushes.
         */
        private BlockPos ahead() {
            if (this.mob.getTarget() == null || !this.mob.getTarget().isAlive()) {
                return null;
            }
            AABB box = this.mob.getBoundingBox().inflate(0.6, 0.0, 0.6);
            BlockPos best = null;
            double nearest = Double.MAX_VALUE;
            for (BlockPos at : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(this.mob.getY()),
                    Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(this.mob.getY()) + 1,
                    Mth.floor(box.maxZ))) {
                BlockState state = this.mob.level().getBlockState(at);
                if (!iron(state)) {
                    continue;
                }
                double d = this.mob.distanceToSqr(at.getX() + 0.5, this.mob.getY(), at.getZ() + 0.5);
                if (d < nearest) {
                    nearest = d;
                    // Its upper half, as vanilla's goal holds a door by.
                    best = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? at.above().immutable() : at.immutable();
                }
            }
            return best;
        }

        @Override
        public void tick() {
            // Vanilla's knock is a wooden door's; at an iron one, a zombie's on iron.
            if (this.mob.getRandom().nextInt(20) == 0) {
                this.mob.level().levelEvent(1020, this.doorPos, 0);
            }
            super.tick();
        }
    }

    /**
     * A closed fence gate in its way, broken as a wooden door (1.0.8, the owner: "fence gates can be opened or broken"): vanilla's
     * {@link BreakDoorGoal} (its time, knocking and crumbling; the config's difficulty, mob griefing), at a gate. Its
     * navigation plans through one while it may ({@link Ducking.DreadNavigation}); it finds it along its path, or in or round
     * its box at its feet while it has a target, as {@link IronDoorGoal} finds an iron door.
     */
    static final class GateGoal extends BreakDoorGoal {
        GateGoal(Mob mob) {
            super(mob, DreadPatchConfig::dreadBreakDoors);
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!mayBreakWooden(this.mob) || !(this.mob.getNavigation() instanceof GroundPathNavigation navigation)) {
                return false;
            }
            this.hasDoor = false;
            Path path = navigation.getPath();
            if (this.mob.horizontalCollision && path != null && !path.isDone()) {
                for (int i = 0; i < Math.min(path.getNextNodeIndex() + 2, path.getNodeCount()) && !this.hasDoor; i++) {
                    Node node = path.getNode(i);
                    BlockPos pos = new BlockPos(node.x, node.y, node.z);
                    double reach = 1.0 + this.mob.getBbWidth() * 0.5 + 0.25;
                    if (this.mob.distanceToSqr(pos.getX() + 0.5, this.mob.getY(), pos.getZ() + 0.5) <= reach * reach
                            && Ducking.closedGate(this.mob.level().getBlockState(pos))) {
                        this.doorPos = pos;
                        this.hasDoor = true;
                    }
                }
            }
            if (!this.hasDoor && this.mob.getTarget() != null && this.mob.getTarget().isAlive()) {
                AABB box = this.mob.getBoundingBox().inflate(0.6, 0.0, 0.6);
                double nearest = Double.MAX_VALUE;
                int y = Mth.floor(this.mob.getY());
                for (BlockPos at : BlockPos.betweenClosed(Mth.floor(box.minX), y, Mth.floor(box.minZ), Mth.floor(box.maxX), y, Mth.floor(box.maxZ))) {
                    if (Ducking.closedGate(this.mob.level().getBlockState(at))) {
                        double d = this.mob.distanceToSqr(at.getX() + 0.5, this.mob.getY(), at.getZ() + 0.5);
                        if (d < nearest) {
                            nearest = d;
                            this.doorPos = at.immutable();
                            this.hasDoor = true;
                        }
                    }
                }
            }
            return this.hasDoor && !this.isOpen();
        }

        /** Open once it isn't a closed gate any more (opened, broken, or gone). */
        @Override
        protected boolean isOpen() {
            return !Ducking.closedGate(this.mob.level().getBlockState(this.doorPos));
        }

        @Override
        public boolean canContinueToUse() {
            return this.breakTime <= this.getDoorBreakTime() && !this.isOpen()
                    && this.doorPos.closerToCenterThan(this.mob.position(), 2.0 + this.mob.getBbWidth()) && mayBreakWooden(this.mob);
        }
    }

    /**
     * A villager shut in where it can't be seen, noticed all the same (0.99.0, two reviews of the owner's "They still have
     * issues targetting the villagers i used for testing behind iron doors"): Ice and Fire's targeting picks only what a
     * mob sees, whatever its goals' "must see" says (vanilla's combat targeting tests sight unless told not to), and a
     * closed door, a wall or glass hides a villager; one that fled home (it fears the Dread) was never picked. While it may
     * break doors, a Dread mob notices a villager within {@link #RANGE} (8 up or down) unseen, and keeps it unseen.
     */
    static final class ShutInGoal extends NearestAttackableTargetGoal<AbstractVillager> {
        static final double RANGE = 20.0;

        ShutInGoal(Mob mob) {
            // Never one of the Dread (a risen villager), nor its own summoner (1.0.0, the smoke test: a villager's summoned
            // beast went after the villager).
            super(mob, AbstractVillager.class, 10, false, false,
                    villager -> !RisenDread.dread(villager) && !SummonedCourt.serves(mob, villager));
            this.targetConditions = TargetingConditions.forCombat().range(RANGE).ignoreLineOfSight()
                    .selector(villager -> !RisenDread.dread(villager) && !SummonedCourt.serves(mob, villager));
        }

        @Override
        public boolean canUse() {
            // Not for a summoned or raised one: it fights for its caster or raiser.
            return (this.mob.getTarget() == null || !this.mob.getTarget().isAlive()) && !SummonedCourt.isMember(this.mob)
                    && RisenDread.raiserId(this.mob) == null && mayBreakDoors(this.mob) && super.canUse();
        }

        @Override
        protected AABB getTargetSearchArea(double distance) {
            return this.mob.getBoundingBox().inflate(RANGE, 8.0, RANGE);
        }

        @Override
        protected double getFollowDistance() {
            return RANGE;
        }
    }
}
