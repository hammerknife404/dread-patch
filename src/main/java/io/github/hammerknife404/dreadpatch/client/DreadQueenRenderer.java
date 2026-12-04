package io.github.hammerknife404.dreadpatch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.hammerknife404.dreadpatch.entity.DreadQueen;
import io.github.hammerknife404.dreadpatch.magic.KnightRules;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

/** Her model with Ice and Fire's textures, her regalia over it (0.81.0), glowing eyes, and her sword and staff in hand. */
public final class DreadQueenRenderer extends HumanoidMobRenderer<DreadQueen, DreadQueenModel<DreadQueen>> {
    static final ResourceLocation TEXTURE = iceAndFire("textures/entity/dread/dread_queen.png");
    static final RenderType EYES = RenderType.eyes(iceAndFire("textures/entity/dread/dread_queen_eyes.png"));

    public DreadQueenRenderer(EntityRendererProvider.Context context) {
        super(context, new DreadQueenModel<>(context.bakeLayer(DreadQueenModel.LAYER)), 0.5F * DreadQueen.SCALE);
        this.addLayer(new RegaliaLayer(this));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
            }
        });
    }

    /** Her classic look (her own outfit) or the redrawn regalia over her, as the client's config has it (0.98.7). */
    @Override
    public void render(DreadQueen queen, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int light) {
        this.getModel().showOutfit(DreadPatchClientConfig.classicArmor());
        // Ducking like a dread knight (1.0.8): her model crouches as a player's, squashed to her crouched box.
        this.getModel().crouching = queen.isCrouching() && !queen.isPassenger();
        super.render(queen, yaw, partialTick, poseStack, buffers, light);
    }

    /** A quarter larger than a player (1.0.8). */
    @Override
    protected void scale(DreadQueen queen, PoseStack poseStack, float partialTick) {
        float squash = 1.0F;
        if (queen.isCrouching() && !queen.isPassenger()) {
            float standing = queen.getType().getDimensions().scale(queen.getScale()).height();
            squash = KnightRules.crouchSquash(standing, queen.getBbHeight());
        }
        poseStack.scale(DreadQueen.SCALE, DreadQueen.SCALE * squash, DreadQueen.SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(DreadQueen entity) {
        return TEXTURE;
    }

    static ResourceLocation iceAndFire(String path) {
        return ResourceLocation.fromNamespaceAndPath("iceandfire", path);
    }

    /** Her regalia on her, each piece as a player's armour layer draws it, posed as she is. */
    static final class RegaliaLayer extends RenderLayer<DreadQueen, DreadQueenModel<DreadQueen>> {
        RegaliaLayer(RenderLayerParent<DreadQueen, DreadQueenModel<DreadQueen>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffers, int light, DreadQueen queen,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (queen.isInvisible() || DreadPatchClientConfig.classicArmor()) {
                return;
            }
            var buffer = buffers.getBuffer(RenderType.armorCutoutNoCull(QueenArmorModels.TEXTURE));
            int overlay = LivingEntityRenderer.getOverlayCoords(queen, 0.0F);
            for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                @SuppressWarnings("unchecked")
                var model = (HumanoidModel<DreadQueen>) (HumanoidModel<?>)
                        QueenArmorModels.plain(QueenArmorModels.layerFor(slot, false));
                this.getParentModel().copyPropertiesTo(model);
                model.renderToBuffer(poseStack, buffer, light, overlay, -1);
            }
        }
    }
}
