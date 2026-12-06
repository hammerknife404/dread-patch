package io.github.hammerknife404.dreadpatch.client;

import com.iafenvoy.iceandfire.entity.DreadGhoulEntity;
import com.iafenvoy.iceandfire.entity.DreadHorseEntity;
import com.iafenvoy.iceandfire.entity.DreadKnightEntity;
import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import com.iafenvoy.iceandfire.entity.DreadThrallEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.hammerknife404.dreadpatch.entity.Ducking;
import io.github.hammerknife404.dreadpatch.magic.DuckRules;
import io.github.hammerknife404.dreadpatch.magic.KnightRules;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Quaternionf;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * A dread knight crouched (0.75.0, {@code entity/DreadKnights}) is drawn ducking: Ice and Fire's model,
 * whose parts we can't reach, leans forward {@link KnightRules#LEAN_DEGREES} from its feet and is squashed
 * so it stands no taller than its crouched box. Pushed on {@link RenderLivingEvent.Pre} (lowest priority, so
 * no later listener cancels it after the push) and popped on Post.
 * <p>1.0.20: dread thralls and ghouls the same; a Dread Horse crouched is drawn squashed to its crouched height, and a
 * scuttler likewise (its back flattened by {@link ScuttlerDuckModel}); a knight ducking in its saddle leans {@link DuckRules#RIDER_LEAN_DEGREES} forward from its hips, unsquashed.
 */
public final class DreadKnightCrouch {
    /** The knights pushed this frame, so a Post pops only what a Pre pushed. */
    private static final Set<LivingEntity> PUSHED = Collections.newSetFromMap(new WeakHashMap<>());

    private DreadKnightCrouch() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.LOWEST, DreadKnightCrouch::onPre);
        gameBus.addListener(DreadKnightCrouch::onPost);
    }

    private static void onPre(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity mob = event.getEntity();
        boolean humanoid = mob instanceof DreadKnightEntity || mob instanceof DreadThrallEntity || mob instanceof DreadGhoulEntity;
        if (mob.getPose() != Pose.CROUCHING || !(humanoid || mob instanceof DreadHorseEntity || mob instanceof DreadScuttlerEntity)) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        float standing = mob instanceof Mob m ? Ducking.standingHeight(m) : mob.getBbHeight();
        if (mob instanceof DreadHorseEntity || mob instanceof DreadScuttlerEntity) {
            // Hunched down to its ducked box (a scuttler's back laid flatter besides, ScuttlerDuckModel).
            pose.pushPose();
            pose.scale(1.0F, Math.min(1.0F, mob.getBbHeight() / standing), 1.0F);
            PUSHED.add(mob);
            return;
        }
        float yaw = Mth.rotLerp(event.getPartialTick(), mob.yBodyRotO, mob.yBodyRot) * Mth.DEG_TO_RAD;
        // Its facing, and the axis that tips up toward it: up x forward.
        float fx = -Mth.sin(yaw);
        float fz = Mth.cos(yaw);
        pose.pushPose();
        if (mob.isPassenger()) {
            // Ducking in the saddle: leaning over its horse's neck from its hips, where it sits.
            float hips = Ducking.riderHips(mob);
            pose.translate(0.0F, hips, 0.0F);
            pose.mulPose(new Quaternionf().rotateAxis(DuckRules.RIDER_LEAN_DEGREES * Mth.DEG_TO_RAD, fz, 0.0F, -fx));
            pose.translate(0.0F, -hips, 0.0F);
        } else {
            pose.mulPose(new Quaternionf().rotateAxis(KnightRules.LEAN_DEGREES * Mth.DEG_TO_RAD, fz, 0.0F, -fx));
            pose.scale(1.0F, KnightRules.drawnSquash(standing, mob.getBbHeight()), 1.0F);
        }
        PUSHED.add(mob);
    }

    private static void onPost(RenderLivingEvent.Post<?, ?> event) {
        if (PUSHED.remove(event.getEntity())) {
            event.getPoseStack().popPose();
        }
    }
}
