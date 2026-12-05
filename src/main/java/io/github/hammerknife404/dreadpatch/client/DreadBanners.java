package io.github.hammerknife404.dreadpatch.client;

import com.iafenvoy.iceandfire.registry.IafEntities;
import com.iafenvoy.iceandfire.render.model.BipedBaseModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.hammerknife404.dreadpatch.entity.Syndrigossa;
import io.github.hammerknife404.dreadpatch.item.DreadBanner;
import io.github.hammerknife404.dreadpatch.registry.ModRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * The Dread Banner drawn where the Dread carry it (0.99.0): on the back of a dread knight or lich whose body slot holds a
 * banner ({@code entity/DreadGear}), and standing behind Syndrigossa's saddle when she bears it ({@link Syndrigossa#hasBanner}).
 * Drawn with vanilla's banner model (its pole, crossbar and flag, the flag stirring as a standing banner's does) and its
 * pattern drawing, so it looks as the banner block does.
 */
public final class DreadBanners {
    /** Vanilla's banner model, baked as the renderers are. */
    private static ModelPart flag;
    private static ModelPart pole;
    private static ModelPart bar;

    /** A banner on a back: its pole's foot at the waist, just off the back, this fraction of a standing banner's size. */
    static final float BACK_SCALE = 0.75F;
    static final float BACK_OFF = 3.5F / 16.0F;
    static final float WAIST = 12.0F / 16.0F;
    /** Behind Syndrigossa's saddle, on her upper body's top, this many times a standing banner's size (at her rider's scale). */
    static final float DRAGON_Z = -2.0F / 16.0F;
    static final float DRAGON_SCALE = 1.6F;

    private DreadBanners() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        ModelPart root = event.getContext().bakeLayer(ModelLayers.BANNER);
        flag = root.getChild("flag");
        pole = root.getChild("pole");
        bar = root.getChild("bar");
        for (EntityType<?> type : new EntityType<?>[] {
                IafEntities.DREAD_KNIGHT.get(), IafEntities.DREAD_LICH.get()}) {
            EntityRenderer<?> renderer = event.getRenderer(type);
            if (renderer instanceof LivingEntityRenderer living) {
                living.addLayer(new BackLayer(living));
            }
        }
        EntityRenderer<?> syndrigossa = event.getRenderer(ModRegistries.SYNDRIGOSSA.get());
        if (syndrigossa instanceof SyndrigossaRenderer renderer) {
            renderer.addRenderLayer(new DragonLayer(renderer));
        }
    }

    /**
     * A standing banner, its pole's foot at the origin, up +y: vanilla's {@code BannerRenderer.render} for a banner block,
     * from the block's middle-bottom. {@code time} (ticks) stirs the flag.
     */
    static void draw(PoseStack pose, MultiBufferSource buffers, int light, DyeColor base, BannerPatternLayers patterns, float time, int seed) {
        if (flag == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.0F, 0.5F, 0.0F);
        pose.scale(2.0F / 3.0F, -2.0F / 3.0F, -2.0F / 3.0F);
        VertexConsumer wood = ModelBakery.BANNER_BASE.buffer(buffers, RenderType::entitySolid);
        pole.render(pose, wood, light, OverlayTexture.NO_OVERLAY);
        bar.render(pose, wood, light, OverlayTexture.NO_OVERLAY);
        float wave = ((Math.floorMod(seed, 100) + time) % 100.0F) / 100.0F;
        flag.xRot = (-0.0125F + 0.01F * Mth.cos(Mth.TWO_PI * wave)) * Mth.PI;
        flag.y = -32.0F;
        BannerRenderer.renderPatterns(pose, buffers, light, OverlayTexture.NO_OVERLAY, flag, ModelBakery.BANNER_BASE, true, base, patterns);
        pose.popPose();
    }

    /** A banner in a dread knight's or lich's body slot, on its back. */
    static final class BackLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
        BackLayer(RenderLayerParent<T, M> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            ItemStack stack = entity.getItemBySlot(EquipmentSlot.BODY);
            if (!(stack.getItem() instanceof BannerItem banner) || !(this.getParentModel() instanceof BipedBaseModel<?> model) || entity.isInvisible()) {
                return;
            }
            pose.pushPose();
            model.body.translateAndRotate(pose);
            // The model's y runs down and its back is +z: to the waist, off the back, then turned upright.
            pose.translate(0.0F, WAIST, BACK_OFF);
            pose.mulPose(Axis.XP.rotationDegrees(180.0F));
            pose.scale(BACK_SCALE, BACK_SCALE, BACK_SCALE);
            draw(pose, buffers, light, banner.getColor(), stack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY),
                    ageInTicks, entity.getId() * 7);
            pose.popPose();
        }
    }

    /** The Dread Banner behind Syndrigossa's saddle, with her upper body. */
    static final class DragonLayer extends GeoRenderLayer<Syndrigossa> {
        DragonLayer(GeoRenderer<Syndrigossa> renderer) {
            super(renderer);
        }

        @Override
        public void renderForBone(PoseStack pose, Syndrigossa dragon, GeoBone bone, RenderType renderType, MultiBufferSource buffers,
                VertexConsumer buffer, float partialTick, int light, int overlay) {
            if (!bone.getName().equals("BodyUpper") || !dragon.hasBanner() || dragon.isModelDead()) {
                return;
            }
            float scale = DRAGON_SCALE / (dragon.getRenderSize() / 3.0F);
            pose.pushPose();
            // As SaddleLayer seats her rider: the pose is the model's origin, turned with the bone.
            pose.translate(SaddleSeat.X, SaddleSeat.Y, DRAGON_Z);
            pose.scale(scale, scale, scale);
            draw(pose, buffers, light, DreadBanner.BASE, DreadBanner.patterns(dragon.level().registryAccess()), dragon.tickCount + partialTick, dragon.getId());
            pose.popPose();
        }
    }
}
