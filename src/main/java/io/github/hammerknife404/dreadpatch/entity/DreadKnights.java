package io.github.hammerknife404.dreadpatch.entity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import com.iafenvoy.iceandfire.entity.DreadKnightEntity;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.magic.KnightRules;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.lang.reflect.Field;

/**
 * Ice and Fire's dread knights, grown (0.75.0, {@link KnightRules}): half again as large (vanilla's scale
 * attribute, so its box, reach, model and gear all grow), an eighth faster, stepping a full block, and
 * crouching like a player into a 2-block passage.
 * <ul>
 * <li>The modifiers are transient, set as it joins a level (so a knight saved before this grows too).</li>
 * <li>Its navigation plans for its crouched height (a {@link WalkNodeEvaluator} that sees it 2 blocks tall),
 * so it paths into 2-block passages; a server tick crouches it ({@link Pose#CROUCHING}) whenever its standing
 * box, here or a step ahead, would reach into a block above its crouched height, and stands it when there's
 * room. Crouched, {@link EntityEvent.Size} gives it a box {@link KnightRules#CROUCH_HEIGHT} tall: honest, so
 * its own box is what fits. Vanilla's melee goal (Ice and Fire's) already needs a line of sight from its eyes,
 * which crouch with it.</li>
 * <li>Drawn crouched by {@code client/DreadKnightCrouch}.</li>
 * </ul>
 */
public final class DreadKnights {
    private static final Field NAVIGATION = ObfuscationReflectionHelper.findField(Mob.class, "navigation");

    private DreadKnights() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadKnights::onJoin);
        gameBus.addListener(DreadKnights::onHorseJoin);
        gameBus.addListener(DreadKnights::onHorseTick);
        gameBus.addListener(DreadKnights::onSize);
        gameBus.addListener(DreadKnights::onTick);
        gameBus.addListener(DreadKnights::onIncoming);
        gameBus.addListener(DreadKnights::onKnockBack);
        if (ModList.get().isLoaded("better_mob_combat_reimagined")) {
            gameBus.addListener(DreadKnights::onEquipment);
            gameBus.addListener(DreadKnights::onDrops);
        }
    }

    private static void modifier(DreadKnightEntity knight, Holder<Attribute> attribute, String name, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = knight.getAttribute(attribute);
        if (instance != null) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(DreadPatch.id(name), amount, operation));
        }
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof DreadKnightEntity knight)) {
            return;
        }
        modifier(knight, Attributes.SCALE, "knight_scale", KnightRules.SCALE_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        modifier(knight, Attributes.MOVEMENT_SPEED, "knight_speed", KnightRules.SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        modifier(knight, Attributes.STEP_HEIGHT, "knight_step", KnightRules.STEP_BONUS, AttributeModifier.Operation.ADD_VALUE);
        modifier(knight, Attributes.KNOCKBACK_RESISTANCE, "knight_heft", KnightRules.KNOCKBACK_RESISTANCE, AttributeModifier.Operation.ADD_VALUE);
        knight.refreshDimensions();
        if (!event.getLevel().isClientSide) {
            knight.goalSelector.removeAllGoals(goal -> goal instanceof com.iafenvoy.iceandfire.entity.ai.DreadAIRideHorseGoal);
            if (knight.goalSelector.getAvailableGoals().stream().noneMatch(wrapped -> wrapped.getGoal() instanceof RideDreadHorseGoal)) {
                knight.goalSelector.addGoal(0, new RideDreadHorseGoal(knight));
            }
        }
        if (!event.getLevel().isClientSide && ModList.get().isLoaded("better_mob_combat_reimagined")) {
            reach(knight.getMainHandItem());
        }
        if (!event.getLevel().isClientSide && !(knight.getNavigation() instanceof CrouchingNavigation)) {
            try {
                NAVIGATION.set(knight, new CrouchingNavigation(knight, event.getLevel()));
            } catch (IllegalAccessException e) {
                DreadPatch.LOGGER.warn("Couldn't give a dread knight its crouching navigation", e);
            }
        }
    }

    /**
     * Its reach, grown with it (0.85.0), under Better Mob Combat Reimagined: that mod swings a mob's weapon 2.5 blocks
     * however large the mob, unless the weapon itself carries entity interaction range, which it adds. So a knight's
     * weapon carries {@link KnightRules#reachBonus} of it, while the knight holds it ({@link #REACH}); taken off its
     * drops ({@link #onDrops}). Without that mod a knight's reach grows with its box already (vanilla's melee check).
     */
    static final ResourceLocation REACH = DreadPatch.id("knight_reach");

    static void reach(ItemStack weapon) {
        if (weapon.isEmpty()) {
            return;
        }
        ItemAttributeModifiers modifiers = weapon.getAttributeModifiers();
        if (modifiers.modifiers().stream().anyMatch(entry -> entry.modifier().id().equals(REACH))) {
            return;
        }
        weapon.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers.withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                new AttributeModifier(REACH, KnightRules.reachBonus(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND));
    }

    static void unreach(ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (modifiers == null || modifiers.modifiers().stream().noneMatch(entry -> entry.modifier().id().equals(REACH))) {
            return;
        }
        ItemAttributeModifiers.Builder kept = ItemAttributeModifiers.builder();
        modifiers.modifiers().stream().filter(entry -> !entry.modifier().id().equals(REACH))
                .forEach(entry -> kept.add(entry.attribute(), entry.modifier(), entry.slot()));
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, kept.build().withTooltip(modifiers.showInTooltip()));
    }

    private static void onEquipment(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof DreadKnightEntity knight && !knight.level().isClientSide && event.getSlot() == EquipmentSlot.MAINHAND) {
            unreach(event.getFrom());
            reach(knight.getMainHandItem());
        }
    }

    private static void onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof DreadKnightEntity) {
            event.getDrops().forEach(item -> unreach(item.getItem()));
        }
    }

    /** Knights a harmless hit struck this tick (0.98.15), so its knockback that follows is dropped. */
    private static final java.util.Map<DreadKnightEntity, Long> UNHARMED = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private static void onIncoming(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof DreadKnightEntity knight && !knight.level().isClientSide) {
            if (KnightRules.shoved(event.getAmount())) {
                UNHARMED.remove(knight);
            } else {
                UNHARMED.put(knight, knight.level().getGameTime());
            }
        }
    }

    /** A snowball or an egg moves a knight not at all; the rest a fifth as far, by its resistance (0.98.15). */
    private static void onKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof DreadKnightEntity knight) {
            Long struck = UNHARMED.remove(knight);
            if (struck != null && struck == knight.level().getGameTime()) {
                event.setCanceled(true);
            }
        }
    }

    private static void onSize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof DreadKnightEntity knight)) {
            return;
        }
        EntityDimensions size = event.getNewSize();
        if (event.getPose() == Pose.CROUCHING) {
            float height = KnightRules.crouchedHeight(size.height());
            size = EntityDimensions.scalable(size.width(), height).withEyeHeight(height * KnightRules.CROUCH_EYES);
        }
        // In the saddle, not standing on the horse's back (0.98.17): a zombie's riding offset, grown with it. The size
        // given here is already scaled, so the offset is too.
        float scale = knight.getScale();
        event.setNewSize(size.withAttachments(net.minecraft.world.entity.EntityAttachments.builder()
                .attach(net.minecraft.world.entity.EntityAttachment.VEHICLE, 0.0F, -KnightRules.RIDING_OFFSET * scale, 0.0F)));
    }

    /**
     * Dread horses grown as knights are (0.98.17), and knights riding only them: Ice and Fire's goal mounts any horse
     * not ridden within 16 (a player's too, taming it), and a knight's grown and seated in a horse's saddle sinks into
     * any but a Dread Horse's.
     */
    private static void onHorseJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof com.iafenvoy.iceandfire.entity.DreadHorseEntity horse) {
            AttributeInstance scale = horse.getAttribute(Attributes.SCALE);
            if (scale != null) {
                scale.addOrUpdateTransientModifier(new AttributeModifier(DreadPatch.id("horse_scale"), KnightRules.HORSE_SCALE_BONUS,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                horse.refreshDimensions();
            }
        }
    }

    /** A Dread Horse ridden by a knight a quarter quicker (0.98.22), looked at once a second. */
    private static void onHorseTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof com.iafenvoy.iceandfire.entity.DreadHorseEntity horse) || horse.level().isClientSide || horse.tickCount % 20 != 0) {
            return;
        }
        AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        ResourceLocation id = DreadPatch.id("ridden_horse_speed");
        if (horse.getFirstPassenger() instanceof DreadKnightEntity) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(id, KnightRules.RIDDEN_HORSE_SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        } else {
            speed.removeModifier(id);
        }
    }

    /** Ice and Fire's {@code DreadAIRideHorseGoal}, but for Dread Horses alone. */
    static final class RideDreadHorseGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private final DreadKnightEntity knight;
        private com.iafenvoy.iceandfire.entity.DreadHorseEntity horse;
        private java.util.List<com.iafenvoy.iceandfire.entity.DreadHorseEntity> near = java.util.List.of();
        private int scanIn;

        RideDreadHorseGoal(DreadKnightEntity knight) {
            this.knight = knight;
            this.setFlags(java.util.EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            Long down = GOT_DOWN.get(this.knight);
            if (this.knight.isPassenger() || down != null && this.knight.level().getGameTime() - down < STAY_DOWN) {
                this.near = java.util.List.of();
                return false;
            }
            // Every other try, on its own count: goals are tried every other tick, on a parity of the server's clock and
            // the mob's id, so Ice and Fire's world clock (% 4) never lined up for half the knights, which never looked.
            if (--this.scanIn <= 0) {
                this.scanIn = 2;
                this.near = this.knight.level().getEntitiesOfClass(com.iafenvoy.iceandfire.entity.DreadHorseEntity.class,
                        this.knight.getBoundingBox().inflate(16.0, 7.0, 16.0), horse -> !horse.isVehicle() && horse.isAlive());
            }
            if (this.near.isEmpty()) {
                return false;
            }
            this.horse = this.near.stream().filter(h -> h.isAlive() && !h.isVehicle() && this.worth(h))
                    .min(java.util.Comparator.comparingDouble(this.knight::distanceToSqr)).orElse(null);
            return this.horse != null;
        }

        /**
         * Worth going for (0.99.0, the reviews: a free horse it couldn't reach froze a fighting knight, this goal over all;
         * 1.0.0: not mounting at all mid-fight left a knight that lost its horse on foot): any, at peace; fighting, only one
         * within {@link #FIGHTING_REACH} and nearer than what it fights.
         */
        private boolean worth(com.iafenvoy.iceandfire.entity.DreadHorseEntity horse) {
            net.minecraft.world.entity.LivingEntity target = this.knight.getTarget();
            if (target == null || !target.isAlive()) {
                return true;
            }
            double d = this.knight.distanceToSqr(horse);
            return d <= FIGHTING_REACH * FIGHTING_REACH && d < this.knight.distanceToSqr(target);
        }

        static final double FIGHTING_REACH = 6.0;
        /** Given up on after this long without reaching it. */
        static final int GIVE_UP = 100;
        private int going;

        @Override
        public boolean canContinueToUse() {
            return !this.knight.isPassenger() && this.horse != null && this.horse.isAlive() && !this.horse.isVehicle()
                    && this.going < GIVE_UP;
        }

        @Override
        public void start() {
            this.going = 0;
            this.horse.getNavigation().stop();
        }

        @Override
        public void stop() {
            this.horse = null;
            this.knight.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.going++;
            this.knight.getLookControl().setLookAt(this.horse, 30.0F, 30.0F);
            this.knight.getNavigation().moveTo(this.horse, 1.2);
            // Ice and Fire's 2 blocks, grown with the two of them.
            if (this.knight.distanceToSqr(this.horse) < 9.0) {
                this.horse.setTamed(true);
                this.knight.getNavigation().stop();
                this.knight.startRiding(this.horse);
            }
        }
    }

    /** Its standing box's height, whatever its pose. */
    static float standingHeight(DreadKnightEntity knight) {
        return knight.getType().getDimensions().scale(knight.getScale()).height();
    }

    /** Whether the part of its standing box above its crouched height, set at {@code at}, would be in a block. */
    static boolean lowCeiling(DreadKnightEntity knight, Vec3 at) {
        float standing = standingHeight(knight);
        float crouched = KnightRules.crouchedHeight(standing);
        double half = knight.getBbWidth() / 2.0;
        AABB upper = new AABB(at.x - half, at.y + crouched, at.z - half, at.x + half, at.y + standing, at.z + half);
        return knight.level().getBlockCollisions(knight, upper).iterator().hasNext();
    }

    private static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof DreadKnightEntity knight) || knight.level().isClientSide || !knight.isAlive()) {
            return;
        }
        aimFromSaddle(knight);
        dismountIfStuck(knight);
        Pose pose = knight.getPose();
        if (pose != Pose.STANDING && pose != Pose.CROUCHING) {
            return;
        }
        boolean low = !knight.isPassenger() && (lowCeiling(knight, knight.position()) || lowCeiling(knight, ahead(knight)));
        if (low && pose != Pose.CROUCHING) {
            knight.setPose(Pose.CROUCHING);
        } else if (!low && pose == Pose.CROUCHING) {
            knight.setPose(Pose.STANDING);
        }
    }

    /** How long each mounted knight's path hasn't reached its target. */
    private static final java.util.Map<DreadKnightEntity, Integer> SHORT = new java.util.WeakHashMap<>();
    /** A mounted knight whose way to its target falls short this long gets down. */
    static final int DISMOUNT_AFTER = 60;
    /** When each got down to go on foot: it stays off for {@link #STAY_DOWN} (1.0.0: it was back up at once). */
    static final java.util.Map<DreadKnightEntity, Long> GOT_DOWN = new java.util.WeakHashMap<>();
    static final int STAY_DOWN = 600;

    /**
     * Down from its horse to go on foot (0.99.0, the reviews): riding, it paths as the horse (too big for a doorway, and
     * no door breaker), so a villager behind a door it could break was out of reach for good. Its path (the horse's)
     * falling short of its target for {@link #DISMOUNT_AFTER} ticks, it gets off; it won't mount again while it fights.
     */
    private static void dismountIfStuck(DreadKnightEntity knight) {
        net.minecraft.world.entity.LivingEntity target = knight.getTarget();
        if (!(knight.getVehicle() instanceof com.iafenvoy.iceandfire.entity.DreadHorseEntity) || target == null || !target.isAlive()) {
            SHORT.remove(knight);
            return;
        }
        Path path = knight.getNavigation().getPath();
        if (path != null && path.canReach() || knight.distanceToSqr(target) < 16.0) {
            SHORT.remove(knight);
            return;
        }
        int ticks = SHORT.merge(knight, 1, Integer::sum);
        if (ticks >= DISMOUNT_AFTER) {
            SHORT.remove(knight);
            knight.stopRiding();
            GOT_DOWN.put(knight, knight.level().getGameTime());
        }
    }

    /**
     * A mounted knight facing what it fights (0.98.20): a mob riding a mob is handed its mount's look control, so it's
     * the horse that turns its head, and the knight's own pitch stayed where it was (30 degrees, measured), while Better
     * Mob Combat swings along the rider's own facing. Anything small at the horse's side was under the swing.
     */
    static void aimFromSaddle(Mob rider) {
        net.minecraft.world.entity.LivingEntity target = rider.getTarget();
        if (!rider.isPassenger() || target == null || !target.isAlive() || rider.distanceToSqr(target) > 12.0 * 12.0) {
            return;
        }
        {
            Vec3 from = rider.getEyePosition();
            Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
            double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
            double flat = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            float pitch = (float) -Math.toDegrees(Math.atan2(dy, flat));
            rider.setYRot(yaw);
            rider.setYHeadRot(yaw);
            rider.setXRot(net.minecraft.util.Mth.clamp(pitch, -90.0F, 90.0F));
        }
    }

    /** Where it's about to be: its path's next node, else a little along its motion. */
    private static Vec3 ahead(DreadKnightEntity knight) {
        Path path = knight.getNavigation().getPath();
        if (path != null && !path.isDone()) {
            Node next = path.getNextNode();
            return new Vec3(next.x + 0.5, next.y, next.z + 0.5);
        }
        Vec3 motion = knight.getDeltaMovement().multiply(1.0, 0.0, 1.0);
        return motion.lengthSqr() < 1e-6 ? knight.position() : knight.position().add(motion.normalize().scale(0.6));
    }

    /** A ground navigation that plans for its crouched height. */
    static final class CrouchingNavigation extends GroundPathNavigation {
        CrouchingNavigation(Mob mob, Level level) {
            super(mob, level);
        }

        @Override
        protected PathFinder createPathFinder(int maxVisitedNodes) {
            this.nodeEvaluator = new WalkNodeEvaluator() {
                /** Whether it may break iron doors now: then a closed one is a way through, to plan into (0.99.0). */
                private boolean ironDoors;

                @Override
                public void prepare(PathNavigationRegion region, Mob mob) {
                    super.prepare(region, mob);
                    this.entityHeight = (int) Math.floor(KnightRules.crouchedHeight(mob.getBbHeight()) + 1.0F);
                    this.ironDoors = DreadDoors.mayBreakIron(mob);
                }

                /**
                 * A closed iron door read as a door it can pass, as vanilla reads a wooden one for a zombie (0.99.0, two
                 * reviews of the owner's "They still have issues targetting the villagers i used for testing behind iron
                 * doors"): with only its malus at 0, vanilla's pathfinder still never stepped on past one (from a closed
                 * door's node it sweeps the mob's box from where it stands now, through the panel), so a path to a
                 * villager in a house ended at the bit of wall nearest it, and the knight pushed at the wall, the door
                 * never in its way.
                 */
                @Override
                public java.util.Set<net.minecraft.world.level.pathfinder.PathType> getPathTypeWithinMobBB(
                        net.minecraft.world.level.pathfinder.PathfindingContext context, int x, int y, int z) {
                    java.util.Set<net.minecraft.world.level.pathfinder.PathType> types = super.getPathTypeWithinMobBB(context, x, y, z);
                    if (this.ironDoors && types.remove(net.minecraft.world.level.pathfinder.PathType.DOOR_IRON_CLOSED)) {
                        types.add(net.minecraft.world.level.pathfinder.PathType.WALKABLE_DOOR);
                    }
                    return types;
                }
            };
            this.nodeEvaluator.setCanPassDoors(true);
            return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
        }
    }
}
