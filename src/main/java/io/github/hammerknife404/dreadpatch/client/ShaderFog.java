package io.github.hammerknife404.dreadpatch.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import io.github.hammerknife404.dreadpatch.magic.FogShells;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;
import org.slf4j.Logger;

import java.lang.reflect.Method;

/**
 * Our fogs under a shader pack (1.0.10, the owner: "make dreadlands more compatible with the complimentary unbound
 * shaders ... while still keeping the vanilla visuals as they currently are"). Shader packs (Complementary among them)
 * draw their own fog and never read vanilla's distances, so the Dreadlands' storm fog and the Rime Chasma's haze
 * ({@link DreadlandsClient}), Whiteout's ({@link WhiteoutClient}) and the dread weather's and her defeat's
 * ({@link DefeatStormClient}) thinned to nothing there. While Iris has a shader pack on, and only while one of those
 * set the fog this frame, the fog they asked for is drawn as see-through spheres round the camera
 * ({@link FogShells}), in the fog's own colour: past its far plane, nothing shows.
 * <p>
 * Without a shader pack this does nothing: vanilla's own fog is as it was. Iris is optional; it's found by
 * reflection, so nothing here needs it.
 */
public final class ShaderFog {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SHELLS = 16;
    private static final int SEGMENTS = 24;
    private static final int RINGS = 12;
    private static final RenderType SHELL = RenderType.create("dreadpatch_shader_fog", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 1 << 16, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .createCompositeState(false));

    /** How thick our fogs asked this frame's fog to get, 0 for none of ours (cleared as the terrain's fog is read). */
    private static float marked;
    private static float cover;
    /** The terrain fog to draw this frame, if any: the last word on it, after every other mod's. */
    private static boolean active;
    private static float near;
    private static float far;
    private static float red;
    private static float green;
    private static float blue;

    private static Method irisInstance;
    private static Method irisInUse;
    private static Method irisShadowPass;
    private static boolean irisLooked;

    private ShaderFog() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.LOWEST, true, ViewportEvent.RenderFog.class, ShaderFog::onRenderFog);
        gameBus.addListener(EventPriority.LOWEST, true, ViewportEvent.ComputeFogColor.class, ShaderFog::onFogColor);
        gameBus.addListener(ShaderFog::onRenderStage);
    }

    /**
     * Called by our fogs when they close it in: under a shader pack, it's drawn. {@code cover}: how thick it gets past
     * its far plane, 1 for solid (vanilla's fog), less for a haze the sky still shows through.
     */
    static void mark(float cover) {
        marked = Math.max(marked, cover);
    }

    private static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        active = marked > 0.0F && event.getType() == FogType.NONE;
        cover = marked;
        marked = 0.0F;
        near = Math.max(0.0F, event.getNearPlaneDistance());
        far = event.getFarPlaneDistance();
    }

    private static void onFogColor(ViewportEvent.ComputeFogColor event) {
        red = event.getRed();
        green = event.getGreen();
        blue = event.getBlue();
    }

    private static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER || !active || far <= near || !shadersOn()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer out = buffers.getBuffer(SHELL);
        // The camera's turn is in the model-view matrix: the shells stand round the origin, where the camera is.
        Matrix4f pose = new PoseStack().last().pose();
        // Far to near, so each blends over those behind it.
        for (int i = SHELLS - 1; i >= 0; i--) {
            sphere(out, pose, FogShells.radius(i, SHELLS, near, far), FogShells.alpha(i, SHELLS, cover));
        }
        buffers.endBatch(SHELL);
    }

    private static void sphere(VertexConsumer out, Matrix4f pose, float radius, float alpha) {
        for (int ring = 0; ring < RINGS; ring++) {
            float lat0 = Mth.PI * ring / RINGS - Mth.HALF_PI;
            float lat1 = Mth.PI * (ring + 1) / RINGS - Mth.HALF_PI;
            for (int segment = 0; segment < SEGMENTS; segment++) {
                float lon0 = Mth.TWO_PI * segment / SEGMENTS;
                float lon1 = Mth.TWO_PI * (segment + 1) / SEGMENTS;
                vertex(out, pose, radius, lat0, lon0, alpha);
                vertex(out, pose, radius, lat0, lon1, alpha);
                vertex(out, pose, radius, lat1, lon1, alpha);
                vertex(out, pose, radius, lat1, lon0, alpha);
            }
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f pose, float radius, float lat, float lon, float alpha) {
        float flat = Mth.cos(lat) * radius;
        out.addVertex(pose, flat * Mth.cos(lon), Mth.sin(lat) * radius, flat * Mth.sin(lon)).setColor(red, green, blue, alpha);
    }

    /** Whether Iris (or Oculus) is drawing with a shader pack now, and not its shadow pass. */
    static boolean shadersOn() {
        if (!irisLooked) {
            irisLooked = true;
            try {
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                irisInstance = api.getMethod("getInstance");
                irisInUse = api.getMethod("isShaderPackInUse");
                irisShadowPass = api.getMethod("isRenderingShadowPass");
            } catch (ReflectiveOperationException | LinkageError e) {
                irisInstance = null;
            }
        }
        if (irisInstance == null) {
            return false;
        }
        try {
            Object iris = irisInstance.invoke(null);
            return (Boolean) irisInUse.invoke(iris) && !(Boolean) irisShadowPass.invoke(iris);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("Couldn't ask Iris whether a shader pack is on; drawing no shader fog: {}", e.toString());
            irisInstance = null;
            return false;
        }
    }
}
