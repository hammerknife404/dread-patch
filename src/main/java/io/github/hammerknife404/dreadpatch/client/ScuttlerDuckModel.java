package io.github.hammerknife404.dreadpatch.client;

import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import com.iafenvoy.iceandfire.registry.IafEntities;
import com.iafenvoy.iceandfire.render.model.DreadScuttlerModel;
import com.iafenvoy.uranus.client.model.AdvancedModelBox;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.magic.DuckRules;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Pose;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * A dread scuttler ducking (1.0.20, {@code entity/Ducking}; the owner: "scuttlers can duck showing their tail/back segment
 * lay flatter too during ducks"): Ice and Fire's model, swapped on its renderer for this subclass, which after Ice and
 * Fire's pose lays its rear segments and tail ({@code Body3} to {@code Tail2}, a chain off {@code Body2}) toward level, to
 * {@link DuckRules#SCUTTLER_BACK_KEPT} of their pitch, easing in and out over four ticks. The whole of it is squashed to
 * its ducked box by {@link DreadKnightCrouch}.
 * <p>It also notes where its abdomen ({@code Tail1}) was drawn, as drawn (its walk, its duck, a wall or a ceiling), for a
 * Christmas hat on it ({@link SantaHats}; 1.0.25, the owner: "maybe put the hats on top of their 'butts'lol?").
 */
public class ScuttlerDuckModel extends DreadScuttlerModel {
    /** Each scuttler's duck as drawn, 0 to 1, and the age it was last eased at. */
    private static final Map<DreadScuttlerEntity, float[]> DUCKED = new WeakHashMap<>();
    /** Each scuttler's abdomen's frame as last drawn, for its hat; taken by {@link #abdomen}. */
    private static final Map<DreadScuttlerEntity, PoseStack.Pose> ABDOMEN = new WeakHashMap<>();

    /** The one being drawn (set up just before), and whether its abdomen's been noted this time. */
    private DreadScuttlerEntity drawing;
    private boolean noted;

    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        EntityRenderer<?> found = event.getRenderer(IafEntities.DREAD_SCUTTLER.get());
        if (found instanceof LivingEntityRenderer<?, ?> renderer && !(renderer.getModel() instanceof ScuttlerDuckModel)) {
            try {
                ObfuscationReflectionHelper.setPrivateValue(LivingEntityRenderer.class, renderer, new ScuttlerDuckModel(), "model");
            } catch (RuntimeException e) {
                DreadPatch.LOGGER.warn("Dread Patch: dread scuttlers duck without laying their backs flat: {}", e.toString());
            }
        }
    }

    @Override
    public void setupAnim(DreadScuttlerEntity scuttler, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(scuttler, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.drawing = scuttler;
        this.noted = false;
        float ducked = eased(scuttler, ageInTicks);
        if (ducked <= 0.0F) {
            return;
        }
        for (AdvancedModelBox part : new AdvancedModelBox[]{this.Body3, this.Body4, this.Body5, this.Tail1, this.Tail2}) {
            part.rotateAngleX = DuckRules.flattened(part.rotateAngleX, ducked);
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        super.renderToBuffer(pose, buffer, light, overlay, color);
        // Once (its glow layer draws it again), and only for one wearing a hat.
        if (!this.noted && this.drawing != null && SantaHats.wearing(this.drawing)) {
            this.noted = true;
            pose.pushPose();
            for (AdvancedModelBox part : new AdvancedModelBox[]{this.Body2, this.Body3, this.Body4, this.Body5, this.Tail1}) {
                part.translateAndRotate(pose);
            }
            ABDOMEN.put(this.drawing, pose.last().copy());
            pose.popPose();
        }
    }

    /** Where {@code scuttler}'s abdomen was just drawn (its frame: model units over 16, y down, z back), once; null if it wasn't. */
    static PoseStack.Pose abdomen(DreadScuttlerEntity scuttler) {
        return ABDOMEN.remove(scuttler);
    }

    /** Its drawn duck, stepped toward its pose by {@link DuckRules#SCUTTLER_DUCK_STEP} a tick. */
    private static float eased(DreadScuttlerEntity scuttler, float age) {
        float[] state = DUCKED.computeIfAbsent(scuttler, s -> new float[]{s.getPose() == Pose.CROUCHING ? 1.0F : 0.0F, age});
        float goal = scuttler.getPose() == Pose.CROUCHING ? 1.0F : 0.0F;
        float step = Math.max(0.0F, age - state[1]) * DuckRules.SCUTTLER_DUCK_STEP;
        state[0] = state[0] < goal ? Math.min(goal, state[0] + step) : Math.max(goal, state[0] - step);
        state[1] = age;
        return state[0];
    }
}
