package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SketchTest {
    private static final int RED = 0xFFFF0000, BLUE = 0xFF0000FF, BLACK = 0xFF000000;

    private static Sketch.Quad square(float z, int colour, float size) {
        Sketch.Image texture = new Sketch.Image(new int[]{colour}, 1, 1);
        return new Sketch.Quad(new Sketch.Vertex[]{new Sketch.Vertex(0, 0, z, 0, 0), new Sketch.Vertex(size, 0, z, 1, 0),
                new Sketch.Vertex(size, size, z, 1, 1), new Sketch.Vertex(0, size, z, 0, 1)}, texture);
    }

    @Test
    void theNearerQuadShows() {
        Sketch.Image image = Sketch.render(List.of(square(1, BLUE, 4), square(-1, RED, 4)), 0, 0, 2);
        assertEquals(8, image.width());
        assertEquals(8, image.height());
        for (int p : image.pixels()) {
            assertEquals(RED, p);
        }
    }

    @Test
    void cutOutTexelsAreClear() {
        Sketch.Image texture = new Sketch.Image(new int[]{RED, 0x10FFFFFF}, 2, 1);
        Sketch.Quad quad = new Sketch.Quad(new Sketch.Vertex[]{new Sketch.Vertex(0, 0, 0, 0, 0), new Sketch.Vertex(4, 0, 0, 1, 0),
                new Sketch.Vertex(4, 2, 0, 1, 1), new Sketch.Vertex(0, 2, 0, 0, 1)}, texture);
        Sketch.Image image = Sketch.render(List.of(quad), 0, 0, 1);
        assertEquals(2, image.width(), "cropped to the drawn half");
    }

    @Test
    void shrinkAveragesAndOutlineRings() {
        Sketch.Image image = new Sketch.Image(new int[]{RED, RED, RED, RED}, 2, 2);
        Sketch.Image small = Sketch.shrink(image, 1, 1);
        assertEquals(1, small.width());
        assertEquals(RED, small.at(0, 0));
        Sketch.Image lined = Sketch.outline(small);
        assertEquals(3, lined.width());
        assertEquals(BLACK, lined.at(1, 0));
        assertEquals(0, lined.at(0, 0), "corners stay clear");
        assertEquals(RED, lined.at(1, 1));
    }

    @Test
    void framedStandsOnItsFoot() {
        Sketch.Image framed = Sketch.framed(new Sketch.Image(new int[]{RED}, 1, 1), 3, 3);
        assertEquals(RED, framed.at(1, 2));
        assertEquals(0, framed.at(1, 0));
    }
}
