package io.github.hammerknife404.dreadpatch.client;

import com.iafenvoy.iceandfire.entity.DreadBeastEntity;
import com.iafenvoy.iceandfire.entity.DreadGhoulEntity;
import com.iafenvoy.iceandfire.entity.DreadKnightEntity;
import com.iafenvoy.iceandfire.entity.DreadLichEntity;
import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import com.iafenvoy.iceandfire.entity.DreadThrallEntity;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.DreadPatchConfig;
import io.github.hammerknife404.dreadpatch.entity.DreadQueen;
import io.github.hammerknife404.dreadpatch.entity.RimefrostDragon;
import io.github.hammerknife404.dreadpatch.entity.Syndrigossa;
import io.github.hammerknife404.dreadpatch.magic.HatRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/**
 * Christmas hats (1.0.24, {@link HatRules}), drawn after each wearer on {@link RenderLivingEvent.Post} at highest
 * priority, so still inside our own poses (a ducking lean, a scuttler up a wall or on a ceiling), popped after. Not part
 * of anyone's model (Ice and Fire's are its own): set on the head by where its eyes are, turned with its head; a beast's
 * forward of that, a Rimefrost dragon's on Ice and Fire's head position, small. A scuttler's on the end of its abdomen,
 * where its model drew that ({@link ScuttlerDuckModel#abdomen}; 1.0.25), and a ghoul's smaller and cocked to one side.
 * <p>The hat is boxes: a white brim, a cone of five red or green tiers drooping back, a white pompom; drawn in vertex
 * colours on a plain white texture of ours.
 */
public final class SantaHats {
    private static final ResourceLocation WHITE = DreadPatch.id("dynamic/santa_hat");
    private static boolean made;

    private static final float[] RED = {0.78F, 0.08F, 0.1F};
    private static final float[] GREEN = {0.1F, 0.55F, 0.2F};
    private static final float[] FUR = {0.95F, 0.95F, 0.92F};

    /** Each box: half its width, its bottom and top, how far back (in units of the brim's width, 1). */
    private static final float[][] TIERS = {
            {0.42F, 0.16F, 0.42F, 0.0F},
            {0.34F, 0.42F, 0.64F, 0.06F},
            {0.26F, 0.62F, 0.8F, 0.17F},
            {0.18F, 0.76F, 0.9F, 0.31F},
            {0.12F, 0.8F, 0.94F, 0.46F},
    };

    private SantaHats() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.HIGHEST, SantaHats::onPost);
    }

    private static ResourceLocation texture() {
        if (!made) {
            NativeImage image = new NativeImage(2, 2, false);
            image.fillRect(0, 0, 2, 2, 0xFFFFFFFF);
            Minecraft.getInstance().getTextureManager().register(WHITE, new DynamicTexture(image));
            made = true;
        }
        return WHITE;
    }

    /** Whether {@code entity} wears a hat now. */
    static boolean wearing(LivingEntity entity) {
        Boolean always = kind(entity);
        return always != null && !entity.isInvisible() && DreadPatchConfig.christmasHats()
                && HatRules.wears(entity.getUUID().getMostSignificantBits(), entity.getUUID().getLeastSignificantBits(), always);
    }

    /** Whether it's one of those that may wear one, and whether it's always one of them (the queen, Syndrigossa). */
    private static Boolean kind(LivingEntity entity) {
        if (entity instanceof DreadQueen || entity instanceof Syndrigossa) {
            return true;
        }
        return entity instanceof DreadThrallEntity || entity instanceof DreadGhoulEntity || entity instanceof DreadKnightEntity
                || entity instanceof DreadLichEntity || entity instanceof DreadScuttlerEntity || entity instanceof DreadBeastEntity
                || entity instanceof RimefrostDragon ? Boolean.FALSE : null;
    }

    private static void onPost(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (!wearing(entity)) {
            return;
        }
        long most = entity.getUUID().getMostSignificantBits(), least = entity.getUUID().getLeastSignificantBits();
        float[] colour = HatRules.red(most, least) ? RED : GREEN;
        if (entity instanceof DreadScuttlerEntity scuttler) {
            PoseStack.Pose abdomen = ScuttlerDuckModel.abdomen(scuttler);
            if (abdomen != null) {
                PoseStack pose = event.getPoseStack();
                pose.pushPose();
                pose.last().pose().set(abdomen.pose());
                pose.last().normal().set(abdomen.normal());
                // Its abdomen's end (13 by 13, 14.9 back from its joint), a little above the middle, the hat standing out
                // of it and drooping off its back.
                pose.translate(0.0F, 0.5F / 16.0F, 14.6F / 16.0F);
                pose.mulPose(Axis.XP.rotationDegrees(90.0F));
                pose.scale(0.55F, 0.55F, 0.55F);
                hat(pose, event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(texture())), event.getPackedLight(), colour);
                pose.popPose();
                return;
            }
        }
        float partialTick = event.getPartialTick();
        float headYaw = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
        float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        float scale = entity.getScale();
        Vec3 at;
        float size0;
        float tilt = 0.0F;
        float roll = 0.0F;
        float side = 0.0F;
        if (entity instanceof RimefrostDragon dragon) {
            // Ice and Fire's head position, where its breath comes from; from where it's drawn.
            Vec3 drawn = new Vec3(Mth.lerp(partialTick, dragon.xo, dragon.getX()), Mth.lerp(partialTick, dragon.yo, dragon.getY()),
                    Mth.lerp(partialTick, dragon.zo, dragon.getZ()));
            at = dragon.getHeadPosition().subtract(drawn).add(0.0, 0.25 * dragon.getAgeScale(), 0.0);
            size0 = HatRules.DRAGON_SIZE;
            pitch = 0.0F;
        } else if (entity instanceof DreadScuttlerEntity scuttler) {
            // No abdomen noted (its model wasn't ours): where Ice and Fire's rests, behind and above, turned with its body.
            float bodyYaw = Mth.rotLerp(partialTick, scuttler.yBodyRotO, scuttler.yBodyRot) * Mth.DEG_TO_RAD;
            float big = scuttler.getSize();
            at = new Vec3(Mth.sin(bodyYaw) * big, 2.05 * big, -Mth.cos(bodyYaw) * big);
            headYaw = bodyYaw * Mth.RAD_TO_DEG;
            pitch = 0.0F;
            size0 = 0.55F * big;
            tilt = -40.0F;
        } else if (entity instanceof DreadBeastEntity) {
            // Low at the front: ahead of its eyes, by its width.
            float ahead = entity.getBbWidth() * 0.42F;
            float yawRad = headYaw * Mth.DEG_TO_RAD;
            at = new Vec3(-Mth.sin(yawRad) * ahead, entity.getEyeHeight() + entity.getBbHeight() * 0.08, Mth.cos(yawRad) * ahead);
            size0 = entity.getBbWidth() * 0.34F;
            tilt = -15.0F;
        } else if (entity instanceof DreadGhoulEntity) {
            // Smaller, cocked over to one side: always in a rush.
            at = new Vec3(0.0, entity.getEyeHeight() + 0.17 * scale, 0.0);
            size0 = HatRules.GHOUL_SIZE * scale;
            boolean left = HatRules.left(most, least);
            side = (left ? 0.13F : -0.13F) * scale;
            roll = left ? -HatRules.GHOUL_TILT : HatRules.GHOUL_TILT;
        } else {
            at = new Vec3(0.0, entity.getEyeHeight() + 0.2 * scale, 0.0);
            size0 = 0.56F * scale;
        }
        float size = size0;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(Axis.YP.rotationDegrees(-headYaw));
        pose.mulPose(Axis.XP.rotationDegrees(pitch + tilt));
        if (roll != 0.0F) {
            pose.translate(side, 0.0F, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(roll));
        }
        // Up from the brow: the hat sits on the head, not round the eyes.
        pose.translate(0.0F, -0.06F * size, 0.0F);
        pose.scale(size, size, size);
        hat(pose, event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(texture())), event.getPackedLight(), colour);
        pose.popPose();
    }

    /** The hat, its brim's middle at the pose's origin, a unit across, up +y, drooping toward -z. */
    private static void hat(PoseStack pose, VertexConsumer out, int light, float[] colour) {
        box(pose, out, light, FUR, 0.5F, 0.0F, 0.2F, 0.0F);
        for (float[] tier : TIERS) {
            box(pose, out, light, colour, tier[0], tier[1], tier[2], tier[3]);
        }
        // The pompom, at the drooping tip.
        box(pose, out, light, FUR, 0.13F, 0.76F, 1.02F, 0.62F);
    }

    /** A box {@code half} wide each way, from {@code bottom} to {@code top}, {@code back} toward the back of the head (-z). */
    private static void box(PoseStack pose, VertexConsumer out, int light, float[] c, float half, float bottom, float top, float back) {
        float x0 = -half, x1 = half, z0 = -back - half, z1 = -back + half;
        PoseStack.Pose p = pose.last();
        quad(p, out, light, c, 0, 1, 0, x0, top, z0, x0, top, z1, x1, top, z1, x1, top, z0);
        quad(p, out, light, c, 0, -1, 0, x0, bottom, z0, x1, bottom, z0, x1, bottom, z1, x0, bottom, z1);
        quad(p, out, light, c, 0, 0, 1, x0, bottom, z1, x1, bottom, z1, x1, top, z1, x0, top, z1);
        quad(p, out, light, c, 0, 0, -1, x0, bottom, z0, x0, top, z0, x1, top, z0, x1, bottom, z0);
        quad(p, out, light, c, 1, 0, 0, x1, bottom, z0, x1, top, z0, x1, top, z1, x1, bottom, z1);
        quad(p, out, light, c, -1, 0, 0, x0, bottom, z0, x0, bottom, z1, x0, top, z1, x0, top, z0);
    }

    private static void quad(PoseStack.Pose p, VertexConsumer out, int light, float[] c, float nx, float ny, float nz,
                             float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
        vertex(p, out, light, c, nx, ny, nz, ax, ay, az, 0, 0);
        vertex(p, out, light, c, nx, ny, nz, bx, by, bz, 0, 1);
        vertex(p, out, light, c, nx, ny, nz, cx, cy, cz, 1, 1);
        vertex(p, out, light, c, nx, ny, nz, dx, dy, dz, 1, 0);
    }

    private static void vertex(PoseStack.Pose p, VertexConsumer out, int light, float[] c, float nx, float ny, float nz,
                               float x, float y, float z, float u, float v) {
        out.addVertex(p, x, y, z).setColor(c[0], c[1], c[2], 1.0F).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, ny, nz);
    }
}
