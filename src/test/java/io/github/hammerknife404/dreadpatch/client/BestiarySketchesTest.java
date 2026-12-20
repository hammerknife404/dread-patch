package io.github.hammerknife404.dreadpatch.client;

import io.github.hammerknife404.dreadpatch.magic.Sketch;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The queen's Bestiary drawing, from her model and Ice and Fire's textures (its jar is on the test classpath). */
class BestiarySketchesTest {
    private static Sketch.Image read(String path) throws Exception {
        try (InputStream in = BestiarySketchesTest.class.getResourceAsStream("/assets/iceandfire/textures/" + path)) {
            assertNotNull(in, path);
            BufferedImage im = ImageIO.read(in);
            return new Sketch.Image(im.getRGB(0, 0, im.getWidth(), im.getHeight(), null, 0, im.getWidth()), im.getWidth(), im.getHeight());
        }
    }

    @Test
    void sheDrawsInHerFrame() throws Exception {
        Sketch.Image skin = Sketch.overlay(read("entity/dread/dread_queen.png"), read("entity/dread/dread_queen_eyes.png"));
        Sketch.Image queen = BestiarySketches.queen(DreadQueenModel.createBodyLayer().bakeRoot(), skin,
                read("item/dread_queen_sword.png"), read("item/dread_queen_staff.png"));
        assertEquals(BestiarySketches.QUEEN_WIDTH, queen.width());
        assertEquals(BestiarySketches.QUEEN_HEIGHT, queen.height());
        Sketch.Image drawn = Sketch.crop(queen);
        assertTrue(drawn.height() >= BestiarySketches.QUEEN_HEIGHT - 2, "she fills her frame's height: " + drawn.height());
        int solid = 0;
        for (int p : drawn.pixels()) {
            assertTrue(p == 0 || p >>> 24 == 0xFF, "pixel art: drawn or clear");
            if (p != 0) {
                solid++;
            }
        }
        assertTrue(solid > drawn.width() * drawn.height() / 4, "more than a sliver drawn: " + solid);
    }
}
