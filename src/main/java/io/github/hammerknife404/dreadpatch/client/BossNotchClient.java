package io.github.hammerknife404.dreadpatch.client;

import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Draws the notch at half on the queen's and Syndrigossa's boss bars ({@code world/BossNotch}, 1.0.12). NeoForge's
 * {@code BossEventProgress} comes before each bar is drawn, so it only notes where ours are; once the boss bar layer is
 * drawn, a thin dark tick goes across each at its middle, a pixel past the bar above and below.
 */
public final class BossNotchClient {
    /** Bar width, vanilla's. */
    static final int BAR_WIDTH = 182;
    static final int BAR_HEIGHT = 5;
    /** Charcoal, a little see-through: plain on her white bar and on a dark one, without shouting. */
    static final int COLOR = 0xB0141820;

    private static final Set<UUID> NOTCHED = new HashSet<>();
    /** Where our bars were drawn this frame: x, y pairs. */
    private static final List<int[]> SPOTS = new ArrayList<>();

    private BossNotchClient() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(BossNotchClient::onBar);
        gameBus.addListener(BossNotchClient::onLayerPre);
        gameBus.addListener(BossNotchClient::onLayerPost);
        gameBus.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> NOTCHED.clear());
    }

    /** From the server: notch this bar. */
    public static void notch(UUID bar) {
        NOTCHED.add(bar);
    }

    private static void onLayerPre(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.BOSS_OVERLAY)) {
            SPOTS.clear();
        }
    }

    private static void onBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (NOTCHED.contains(event.getBossEvent().getId())) {
            SPOTS.add(new int[]{event.getX(), event.getY()});
        }
    }

    private static void onLayerPost(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.BOSS_OVERLAY) || SPOTS.isEmpty()) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        for (int[] spot : SPOTS) {
            int x = spot[0] + BAR_WIDTH / 2;
            graphics.fill(x, spot[1] - 1, x + 1, spot[1] + BAR_HEIGHT + 1, COLOR);
        }
        SPOTS.clear();
    }
}
