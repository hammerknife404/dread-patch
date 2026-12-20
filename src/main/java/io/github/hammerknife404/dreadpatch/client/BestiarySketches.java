package io.github.hammerknife404.dreadpatch.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.magic.Sketch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The Dread Queen's drawing in our Bestiary entry (1.0.37, the owner: "the illustration on the queens armor should stay
 * the default textures only"): her default look, her own outfit in Ice and Fire's textures with its sword and staff,
 * drawn from her model ({@link DreadQueenModel}) as {@link Sketch} pixel art. Ice and Fire's art is never shipped, so
 * it's made here, on the first client tick with a world and again after a resource reload, as
 * {@code iceandfire:textures/gui/bestiary/dreadpatch_queen.png} (the page's {@code <image>} reads only there), a
 * 512 by 512 sheet as Ice and Fire cuts them, the drawing in its top left corner.
 */
public final class BestiarySketches {
    private BestiarySketches() {
    }

    public static final ResourceLocation QUEEN = iceAndFire("textures/gui/bestiary/dreadpatch_queen.png");
    /** The frame her drawing stands in; tools/sprites/make_bestiary.py places it by this (its RUNTIME). */
    public static final int QUEEN_WIDTH = 96;
    public static final int QUEEN_HEIGHT = 94;
    private static final int SHEET = 512;
    private static boolean made;

    static void onClientTick(ClientTickEvent.Post event) {
        if (made || Minecraft.getInstance().level == null) {
            return;
        }
        made = true;
        try {
            Sketch.Image queen = queen();
            int[] sheet = new int[SHEET * SHEET];
            for (int y = 0; y < queen.height(); y++) {
                System.arraycopy(queen.pixels(), y * queen.width(), sheet, y * SHEET, queen.width());
            }
            Minecraft.getInstance().getTextureManager().register(QUEEN, new DynamicTexture(TextureFiles.image(sheet, SHEET, SHEET)));
        } catch (IOException | RuntimeException e) {
            DreadPatch.LOGGER.warn("Couldn't draw the Dread Queen for the Bestiary", e);
        }
    }

    /** After a resource reload: drawn again from what's loaded now. */
    static void clear() {
        if (made) {
            Minecraft.getInstance().getTextureManager().release(QUEEN);
        }
        made = false;
    }

    // Not DreadQueenRenderer's: loading it loads RenderType, which a test can't.
    private static ResourceLocation iceAndFire(String path) {
        return ResourceLocation.fromNamespaceAndPath("iceandfire", path);
    }

    private static Sketch.Image read(ResourceLocation location) throws IOException {
        try (NativeImage image = TextureFiles.read(location)) {
            return new Sketch.Image(TextureFiles.pixels(image), image.getWidth(), image.getHeight());
        }
    }

    /** Her, from Ice and Fire's textures as loaded now. */
    static Sketch.Image queen() throws IOException {
        Sketch.Image skin = Sketch.overlay(read(iceAndFire("textures/entity/dread/dread_queen.png")),
                read(iceAndFire("textures/entity/dread/dread_queen_eyes.png")));
        return queen(Minecraft.getInstance().getEntityModels().bakeLayer(DreadQueenModel.LAYER), skin,
                read(iceAndFire("textures/item/dread_queen_sword.png")),
                read(iceAndFire("textures/item/dread_queen_staff.png")));
    }

    /** Her, from the front and a little turned, in her own outfit, her sword in her right hand and her staff in her left. */
    static Sketch.Image queen(ModelPart root, Sketch.Image skin, Sketch.Image sword, Sketch.Image staff) {
        DreadQueenModel<LivingEntity> model = new DreadQueenModel<>(root);
        model.showOutfit(true);
        Capture capture = new Capture(skin);
        model.renderToBuffer(new PoseStack(), capture, 0xF000F0, OverlayTexture.NO_OVERLAY, -1);
        List<Sketch.Quad> quads = capture.quads;
        // Her hands, at the foot of her flared arms (model pixels; y down, her front toward -z).
        quads.add(Sketch.held(sword, 0.18F * sword.width(), 0.84F * sword.height(), -7.0F, 11.0F, 0.0F, -0.87F, 0.24F));
        quads.add(Sketch.held(staff, 0.28F * staff.width(), 0.72F * staff.height(), 7.0F, 11.0F, 0.0F, -0.61F, 17.0F / staff.width()));
        Sketch.Image drawn = Sketch.render(quads, 0.35F, -0.08F, 8.0F);
        return Sketch.framed(Sketch.outline(Sketch.shrink(drawn, QUEEN_WIDTH - 2, QUEEN_HEIGHT - 2)), QUEEN_WIDTH, QUEEN_HEIGHT);
    }

    /** A model's quads as it hands them to a buffer: four vertices each, in model pixels. */
    private static final class Capture implements VertexConsumer {
        final List<Sketch.Quad> quads = new ArrayList<>();
        private final Sketch.Image texture;
        private final Sketch.Vertex[] corners = new Sketch.Vertex[4];
        private int count;
        private float x, y, z;

        Capture(Sketch.Image texture) {
            this.texture = texture;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.x = x * 16.0F;
            this.y = y * 16.0F;
            this.z = z * 16.0F;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.corners[this.count++] = new Sketch.Vertex(this.x, this.y, this.z, u, v);
            if (this.count == 4) {
                this.quads.add(new Sketch.Quad(this.corners.clone(), this.texture));
                this.count = 0;
            }
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }
}
