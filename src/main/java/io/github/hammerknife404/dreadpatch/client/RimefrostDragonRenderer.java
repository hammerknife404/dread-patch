package io.github.hammerknife404.dreadpatch.client;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.registry.IafRenderers;
import com.iafenvoy.iceandfire.render.entity.DragonBaseEntityRenderer;
import com.iafenvoy.iceandfire.render.model.animator.IceDragonTabulaModelAnimator;
import com.iafenvoy.uranus.client.model.ITabulaModelAnimator;
import com.iafenvoy.uranus.client.model.TabulaModel;
import com.iafenvoy.uranus.client.model.util.TabulaModelHandlerHelper;
import com.iafenvoy.uranus.util.function.MemorizeSupplier;
import io.github.hammerknife404.dreadpatch.entity.RimefrostDragon;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * A Rimefrost dragon: Ice and Fire's own dragon renderer (since its 2.2 the ice dragon's Tabula model, posed by its own
 * animator from the dragon's state: flight, breath, bites and the rest blended, so ours needs no animations of its own),
 * wearing its rotted skin ({@link UndeadDragonSkins}) made from its own ice dragon colour instead of that colour's. Dead,
 * its body keeps it (eyes shut) until it's down to the bone, which Ice and Fire draws with its ice dragon skeleton.
 */
public class RimefrostDragonRenderer<T extends RimefrostDragon> extends DragonBaseEntityRenderer<T> {
    public RimefrostDragonRenderer(EntityRendererProvider.Context context) {
        super(context, iceDragonModel());
    }

    /** Ice and Fire's ice dragon model with its animator, as it makes its own renderer's; the animator is for any ice dragon, ours included. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T extends RimefrostDragon> TabulaModel<T> iceDragonModel() {
        return TabulaModelHandlerHelper.getModel(IafRenderers.ICE_DRAGON,
                new MemorizeSupplier<ITabulaModelAnimator<T>>(() -> (ITabulaModelAnimator) new IceDragonTabulaModelAnimator()));
    }

    @Override
    public ResourceLocation getTextureLocation(DragonBaseEntity entity) {
        if (!(entity instanceof RimefrostDragon dragon) || dragon.isModelDead() && dragon.isSkeletal()) {
            return super.getTextureLocation(entity);
        }
        boolean shut = dragon.isModelDead() || dragon.isSleeping() || dragon.isBlinking();
        return UndeadDragonSkins.get(dragon.getVariant(), dragon.getDragonStage(), shut);
    }
}
