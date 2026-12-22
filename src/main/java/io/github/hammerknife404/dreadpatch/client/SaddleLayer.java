package io.github.hammerknife404.dreadpatch.client;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.DreadQueenEntity;
import com.iafenvoy.iceandfire.render.entity.DragonBaseEntityRenderer;
import com.iafenvoy.iceandfire.render.entity.feature.DragonRiderFeatureRenderer;
import com.iafenvoy.uranus.client.model.AdvancedModelBox;
import com.iafenvoy.uranus.client.model.TabulaModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.hammerknife404.dreadpatch.entity.DreadQueen;
import io.github.hammerknife404.dreadpatch.entity.Syndrigossa;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * A dragon's rider in its saddle, drawn with the dragon's upper body bone so they move with it: seated
 * on its top ({@link SaddleSeat}), upright, facing along the dragon. Who: the player steering any Ice
 * and Fire dragon (0.49.0: fire, ice, lightning and the Rimefrost; the owner wanted it for a public
 * release), and a Dread Queen on Syndrigossa (0.24.1).
 * <p>
 * Ice and Fire's own rider layer ({@code DragonRiderFeatureRenderer}) sets the player steering a dragon at the base of its
 * neck, and takes a queen on Syndrigossa for prey, in the jaws. Ice and Fire also hides a player riding a dragon everywhere
 * but its layer (and in first person). So: this
 * layer is added to every dragon renderer ({@link #onAddLayers}); while it draws a rider it lists them
 * in Ice and Fire's {@code DragonRiderFeatureRenderer.RENDERING_RIDERS} (so Ice and Fire lets the draw through,
 * still hiding the local player in first person) and in its own {@link #DRAWING}; any other draw of
 * that rider, Ice and Fire's layer's or at their own position, is cancelled ({@link #onRenderLiving}).
 * Prey in the jaws (any other passenger) is left to Ice and Fire.
 * <p>
 * The rider's renderer turns their body by the dragon's body yaw, as it does for any rider, and that's
 * undone here, so they face where the bone does; their head turns to what they're looking at.
 */
public final class SaddleLayer<T extends DragonBaseEntity> extends RenderLayer<T, TabulaModel<T>> {
    /** Riders being drawn in a saddle right now: drawn anywhere else while they ride, they're skipped. */
    private static final Set<Entity> DRAWING = new HashSet<>();

    public SaddleLayer(RenderLayerParent<T, TabulaModel<T>> renderer) {
        super(renderer);
    }

    /** Whether {@code rider} is drawn in {@code dragon}'s saddle: the player steering it, or a queen on Syndrigossa. */
    static boolean seated(Entity rider, Entity dragon) {
        if (!(dragon instanceof DragonBaseEntity mount) || rider.getVehicle() != dragon) {
            return false;
        }
        if (rider instanceof DreadQueenEntity) {
            return dragon instanceof Syndrigossa;
        }
        return rider instanceof Player && mount.getControllingPassenger() == rider;
    }

    /**
     * Moves {@code pose}, in a dragon model's space, to {@code z} along the top of its upper body as it's posed now, and
     * turns it upright (y up, the head toward -z): the box's turn is kept, the model space's flip undone.
     */
    static void toBodyTop(PoseStack pose, AdvancedModelBox bodyUpper, float z) {
        bodyUpper.translateAndRotate(pose);
        pose.translate(SaddleSeat.X, SaddleSeat.Y, z);
        pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T dragon, float limbSwing, float limbSwingAmount,
            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        AdvancedModelBox bodyUpper = this.getParentModel().getCube("BodyUpper");
        if (bodyUpper == null) {
            return;
        }
        float dragonScale = dragon.getRenderSize() / 3.0F;
        for (Entity passenger : dragon.getPassengers()) {
            if (!seated(passenger, dragon)) {
                continue;
            }
            poseStack.pushPose();
            toBodyTop(poseStack, bodyUpper, SaddleSeat.Z);
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, dragon.yBodyRotO, dragon.yBodyRot) - 180.0F));
            poseStack.scale(1.0F / dragonScale, 1.0F / dragonScale, 1.0F / dragonScale);
            // A larger rider sits with longer legs: the queen a quarter larger (1.0.8).
            float riderScale = (passenger instanceof DreadQueen ? DreadQueen.SCALE : 1.0F)
                    * (passenger instanceof LivingEntity living ? living.getScale() : 1.0F);
            poseStack.translate(0.0F, -SaddleSeat.hips(riderScale), 0.0F);
            EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
            DRAWING.add(passenger);
            DragonRiderFeatureRenderer.RENDERING_RIDERS.add(passenger);
            // Their shadow would fall where their entity is, not under them here.
            dispatcher.setRenderShadow(false);
            try {
                dispatcher.render(passenger, 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack, bufferSource, packedLight);
            } finally {
                dispatcher.setRenderShadow(Minecraft.getInstance().options.entityShadows().get());
                DragonRiderFeatureRenderer.RENDERING_RIDERS.remove(passenger);
                DRAWING.remove(passenger);
                poseStack.popPose();
            }
        }
    }

    /** A seated rider is drawn only by this layer. */
    static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (entity.getVehicle() != null && seated(entity, entity.getVehicle()) && !DRAWING.contains(entity)) {
            event.setCanceled(true);
        }
    }

    /** Onto every dragon renderer (Ice and Fire's and ours), each time the renderers are built. */
    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : event.getEntityTypes()) {
            EntityRenderer<?> renderer = event.getRenderer(type);
            if (renderer instanceof DragonBaseEntityRenderer<?> dragon) {
                add(dragon);
            }
        }
    }

    private static <T extends DragonBaseEntity> void add(DragonBaseEntityRenderer<T> renderer) {
        renderer.addLayer(new SaddleLayer<>(renderer));
    }
}
