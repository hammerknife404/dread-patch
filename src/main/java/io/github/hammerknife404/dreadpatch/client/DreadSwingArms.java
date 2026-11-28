package io.github.hammerknife404.dreadpatch.client;

import com.iafenvoy.iceandfire.entity.DreadKnightEntity;
import com.iafenvoy.iceandfire.entity.DreadLichEntity;
import com.iafenvoy.iceandfire.entity.DreadThrallEntity;
import com.iafenvoy.iceandfire.render.model.DreadKnightModel;
import com.iafenvoy.iceandfire.render.model.DreadLichModel;
import com.iafenvoy.iceandfire.render.model.DreadThrallModel;
import com.iafenvoy.uranus.client.model.AdvancedModelBox;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.MathHelper;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.impl.IAnimatedPlayer;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.ModList;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.function.Supplier;

/**
 * Ice and Fire's armed dread mobs (knights, thralls, liches) swinging their arms under Better Mob Combat Reimagined
 * (0.98.15, the owner: "Double check dread mobs attack animations with the animation mod included, they more kind of
 * flick their wrist and sword sideways than truely swinging their arms").
 * <p>
 * That mod cancels a mob's vanilla swing and plays one of Better Combat's attacks on it instead, through playerAnimator
 * (every mob is an {@link IAnimatedPlayer} under it). It poses a model's arms only where it finds vanilla
 * {@code ModelPart}s, and Ice and Fire's models are Uranus boxes, so their arms stayed still. playerAnimator still
 * turned the held item, so the sword twisted in a still hand. Here those models are swapped for subclasses that, after
 * Ice and Fire's own pose, set each arm from the same animation, as playerAnimator would set a vanilla arm. Without that
 * mod, nothing plays, and Ice and Fire's own swing stands.
 * <p>
 * Only the arms: the body is the parent of the arms, head and legs in Ice and Fire's models, so turning it with the
 * animation's torso would turn all of them.
 */
public final class DreadSwingArms {
    private DreadSwingArms() {
    }

    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        if (!ModList.get().isLoaded("playeranimator")) {
            return;
        }
        swap(event, com.iafenvoy.iceandfire.registry.IafEntities.DREAD_KNIGHT.get(), Knight::new);
        swap(event, com.iafenvoy.iceandfire.registry.IafEntities.DREAD_THRALL.get(), Thrall::new);
        swap(event, com.iafenvoy.iceandfire.registry.IafEntities.DREAD_LICH.get(), Lich::new);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void swap(EntityRenderersEvent.AddLayers event, EntityType<?> type, Supplier<EntityModel<?>> make) {
        EntityRenderer<?> found = event.getRenderer(type);
        if (!(found instanceof LivingEntityRenderer renderer)) {
            return;
        }
        if (renderer.getModel() instanceof Swinging) {
            return;
        }
        try {
            ObfuscationReflectionHelper.setPrivateValue(LivingEntityRenderer.class, renderer, make.get(), "model");
        } catch (RuntimeException e) {
            DreadPatch.LOGGER.warn("Dread Patch: {} keeps its still arms under Better Mob Combat: {}", type, e.toString());
        }
    }

    /** One of ours, so a renderer isn't swapped twice. */
    interface Swinging {
    }

    /** Each arm set from the attack playerAnimator plays on {@code entity}, if any. */
    static void pose(LivingEntity entity, float ageInTicks, AdvancedModelBox rightArm, AdvancedModelBox leftArm) {
        if (!(entity instanceof IAnimatedPlayer animated)) {
            return;
        }
        AnimationApplier animation = animated.playerAnimator_getAnimation();
        if (animation == null || !animation.isActive()) {
            return;
        }
        animation.setTickDelta(Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F));
        if (!animation.isActive()) {
            return;
        }
        arm(animation, "rightArm", rightArm);
        arm(animation, "leftArm", leftArm);
    }

    /** As playerAnimator's {@code AnimationApplier.updatePart} sets a vanilla part: its position, then its rotation. */
    private static void arm(AnimationApplier animation, String name, AdvancedModelBox part) {
        if (part == null) {
            return;
        }
        Vec3f pos = animation.get3DTransform(name, TransformType.POSITION, new Vec3f(part.rotationPointX, part.rotationPointY, part.rotationPointZ));
        part.rotationPointX = pos.getX();
        part.rotationPointY = pos.getY();
        part.rotationPointZ = pos.getZ();
        Vec3f rot = animation.get3DTransform(name, TransformType.ROTATION, new Vec3f(MathHelper.clampToRadian(part.rotateAngleX),
                MathHelper.clampToRadian(part.rotateAngleY), MathHelper.clampToRadian(part.rotateAngleZ)));
        part.rotateAngleX = rot.getX();
        part.rotateAngleY = rot.getY();
        part.rotateAngleZ = rot.getZ();
    }

    static final class Knight extends DreadKnightModel implements Swinging {
        Knight() {
            super(0.0F);
        }

        @Override
        public void setupAnim(DreadKnightEntity entity, float limbAngle, float limbDistance, float ageInTicks, float headYaw, float headPitch) {
            super.setupAnim(entity, limbAngle, limbDistance, ageInTicks, headYaw, headPitch);
            pose(entity, ageInTicks, this.armRight, this.armLeft);
        }
    }

    static final class Thrall extends DreadThrallModel implements Swinging {
        Thrall() {
            super(0.0F, false);
        }

        @Override
        public void setupAnim(DreadThrallEntity entity, float limbAngle, float limbDistance, float ageInTicks, float headYaw, float headPitch) {
            super.setupAnim(entity, limbAngle, limbDistance, ageInTicks, headYaw, headPitch);
            pose(entity, ageInTicks, this.armRight, this.armLeft);
        }
    }

    static final class Lich extends DreadLichModel implements Swinging {
        Lich() {
            super(0.0F);
        }

        @Override
        public void setupAnim(DreadLichEntity entity, float limbAngle, float limbDistance, float ageInTicks, float headYaw, float headPitch) {
            super.setupAnim(entity, limbAngle, limbDistance, ageInTicks, headYaw, headPitch);
            pose(entity, ageInTicks, this.armRight, this.armLeft);
        }
    }
}
