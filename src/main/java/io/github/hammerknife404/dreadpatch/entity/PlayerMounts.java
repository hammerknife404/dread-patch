package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadBeastEntity;
import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.magic.JockeyRules;
import io.github.hammerknife404.dreadpatch.magic.RideRules;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Players riding their own large Dread (1.0.23, {@link RideRules}): a scuttler, a dread beast or a Rime Wyrm of their
 * court (Summon Court, Summon Dread Beast, Summon Dread Fish, or Syndrigossa's), large enough. Used with an empty hand,
 * not sneaking, the player climbs on (one of their court riding it gets off first); sneaking gets them off, as any mount.
 * <p>Steering: the mount keeps its own mind (Ice and Fire's classes, and a mob ridden by a player is driven by its own
 * AI), and a goal of ours ({@link SteerGoal}, first, holding its moving, looking and jumping) carries out the player's
 * move keys, which a client sends its server every tick it rides. {@link RideRules#TAKEOVER_TICKS} after the last key
 * the goal stands aside and its own goals have it again (its court's: fighting with its caster, following them).
 * Attacking, using items and casting press no move key, so leave it as it is.
 * <p>The jump key (1.0.25, the owner: "allow jumping for scuttle jockeys and when player mounted") counts as a move key,
 * and jumps it, from the ground: a client sends its server that with its move keys too. Not a Rime Wyrm's: it swims.
 */
public final class PlayerMounts {
    /** Each riding player's last move key, game time (server). */
    private static final Map<Player, Long> LAST_KEY = Collections.synchronizedMap(new WeakHashMap<>());
    /** Minecraft's {@code LivingEntity.jumping}, protected: a riding player's jump key, on the server. */
    @Nullable
    private static final Field JUMPING = jumpingField();

    private PlayerMounts() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(PlayerMounts::onInteract);
        gameBus.addListener(PlayerMounts::onJoin);
        gameBus.addListener(PlayerMounts::onPlayerTick);
    }

    @Nullable
    private static Field jumpingField() {
        try {
            return ObfuscationReflectionHelper.findField(LivingEntity.class, "jumping");
        } catch (RuntimeException e) {
            DreadPatch.LOGGER.warn("Dread Patch: a player can't make their Dread mount jump: {}", e.toString());
            return null;
        }
    }

    /** Whether {@code player} holds their jump key (as their client last told the server, riding). */
    static boolean jumping(Player player) {
        try {
            return JUMPING != null && JUMPING.getBoolean(player);
        } catch (IllegalAccessException e) {
            return false;
        }
    }

    /** Whether {@code mob} is large enough to carry a player, or a rider of the Dread. */
    public static boolean large(Entity mob) {
        if (mob instanceof DreadScuttlerEntity scuttler) {
            return JockeyRules.carries(scuttler.getSize());
        }
        if (mob instanceof DreadBeastEntity beast) {
            return RideRules.beastCarries(beast.getSize());
        }
        return mob instanceof DreadFish fish && fish.isAlpha();
    }

    private static void onInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || event.getHand() != InteractionHand.MAIN_HAND || player.isShiftKeyDown() || player.isPassenger()
                || !player.getMainHandItem().isEmpty() || !(event.getTarget() instanceof Mob mount) || !large(mount)
                || !SummonedCourt.serves(mount, player) || mount.isPassenger()) {
            return;
        }
        // One of their own court riding it makes room.
        Entity rider = mount.getFirstPassenger();
        if (rider != null) {
            if (!SummonedCourt.serves(rider, player)) {
                return;
            }
            rider.stopRiding();
        }
        if (player.startRiding(mount)) {
            mount.getNavigation().stop();
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && (event.getEntity() instanceof DreadScuttlerEntity || event.getEntity() instanceof DreadBeastEntity
                || event.getEntity() instanceof DreadFish) && event.getEntity() instanceof Mob mob
                && mob.goalSelector.getAvailableGoals().stream().noneMatch(wrapped -> wrapped.getGoal() instanceof SteerGoal)) {
            mob.goalSelector.addGoal(0, new SteerGoal(mob));
        }
    }

    /** A riding player's move keys noted: the server has them (Minecraft's {@code xxa}, {@code zza}) from their client. */
    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide && player.getVehicle() instanceof Mob mount && large(mount)
                && (RideRules.moving(player.xxa, player.zza) || jumping(player))) {
            LAST_KEY.put(player, player.level().getGameTime());
        }
    }

    /** The player riding {@code mount} and steering it, if one is. */
    @Nullable
    static Player steerer(Mob mount) {
        if (mount.getFirstPassenger() instanceof Player player && SummonedCourt.serves(mount, player)) {
            Long last = LAST_KEY.get(player);
            return last != null && RideRules.steering(mount.level().getGameTime(), last) ? player : null;
        }
        return null;
    }

    /** Carries out a riding player's move keys while they steer. */
    static final class SteerGoal extends Goal {
        private final Mob mob;

        SteerGoal(Mob mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return steerer(this.mob) != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.mob.getNavigation().stop();
        }

        @Override
        public void stop() {
            this.hold();
        }

        @Override
        public void tick() {
            Player player = steerer(this.mob);
            if (player == null) {
                return;
            }
            boolean swims = this.mob instanceof DreadFish && this.mob.isInWater();
            double[] way = RideRules.steer(player.getYRot(), player.getXRot(), player.xxa, player.zza, swims);
            this.mob.getNavigation().stop();
            if (jumping(player) && this.mob.onGround() && !(this.mob instanceof DreadFish)) {
                this.mob.getJumpControl().jump();
            }
            if (way == null) {
                this.hold();
                return;
            }
            Vec3 to = this.mob.position().add(way[0] * RideRules.LEAD, swims ? way[1] * RideRules.LEAD : 0.0, way[2] * RideRules.LEAD);
            this.mob.getMoveControl().setWantedPosition(to.x, to.y, to.z, 1.0);
            this.mob.getLookControl().setLookAt(to.x, this.mob.getEyeY() + (swims ? way[1] * RideRules.LEAD : 0.0), to.z);
        }

        /** Standing where it is. */
        private void hold() {
            this.mob.getMoveControl().setWantedPosition(this.mob.getX(), this.mob.getY(), this.mob.getZ(), 0.0);
            this.mob.setZza(0.0F);
        }
    }
}
