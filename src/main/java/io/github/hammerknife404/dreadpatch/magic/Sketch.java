package io.github.hammerknife404.dreadpatch.magic;

import java.util.List;

/**
 * A model drawn as a small picture, in software: textured quads seen from straight ahead (turned and tipped a little),
 * shrunk to pixel art and outlined in black, as Ice and Fire's bestiary drawings are. Made at runtime because what it
 * draws is Ice and Fire's (the queen's Bestiary drawing, 1.0.37: her default look, its textures), which we never ship.
 * Pixels are ints with alpha in the top byte; the other three bytes are only ever averaged channel by channel, so
 * either byte order works.
 */
public final class Sketch {
    private Sketch() {
    }

    /** Pixels, row by row. */
    public record Image(int[] pixels, int width, int height) {
        public int at(int x, int y) {
            return this.pixels[y * this.width + x];
        }
    }

    /** A corner of a quad: where it is (y down, as in a model), and where on its texture (0-1). */
    public record Vertex(float x, float y, float z, float u, float v) {
    }

    /** Four corners in order, on one texture. */
    public record Quad(Vertex[] corners, Image texture) {
    }

    /** Below this a pixel is clear: textures are cut out, not blended. */
    private static final int CUTOUT = 0x80;
    private static final int BLACK = 0xFF000000;

    /**
     * The quads seen from the front (the model's -z side), turned {@code yaw} about the vertical and tipped {@code pitch},
     * orthographic, {@code scale} pixels to a unit; nearest texel, a depth buffer. Cropped to what's drawn.
     */
    public static Image render(List<Quad> quads, float yaw, float pitch, float scale) {
        float cy = (float) Math.cos(yaw), sy = (float) Math.sin(yaw);
        float cp = (float) Math.cos(pitch), sp = (float) Math.sin(pitch);
        int n = quads.size();
        float[][] sx = new float[n][4], syy = new float[n][4], sz = new float[n][4];
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int q = 0; q < n; q++) {
            Vertex[] c = quads.get(q).corners();
            for (int i = 0; i < 4; i++) {
                float x = c[i].x() * cy + c[i].z() * sy;
                float z = -c[i].x() * sy + c[i].z() * cy;
                float y = c[i].y() * cp - z * sp;
                z = c[i].y() * sp + z * cp;
                sx[q][i] = x * scale;
                syy[q][i] = y * scale;
                sz[q][i] = z;
                minX = Math.min(minX, sx[q][i]);
                maxX = Math.max(maxX, sx[q][i]);
                minY = Math.min(minY, syy[q][i]);
                maxY = Math.max(maxY, syy[q][i]);
            }
        }
        if (n == 0) {
            return new Image(new int[0], 0, 0);
        }
        int width = (int) Math.ceil(maxX - minX) + 1, height = (int) Math.ceil(maxY - minY) + 1;
        int[] out = new int[width * height];
        float[] depth = new float[width * height];
        java.util.Arrays.fill(depth, Float.MAX_VALUE);
        for (int q = 0; q < n; q++) {
            for (int i = 0; i < 4; i++) {
                sx[q][i] -= minX;
                syy[q][i] -= minY;
            }
            Quad quad = quads.get(q);
            triangle(quad, sx[q], syy[q], sz[q], 0, 1, 2, out, depth, width, height);
            triangle(quad, sx[q], syy[q], sz[q], 0, 2, 3, out, depth, width, height);
        }
        return crop(new Image(out, width, height));
    }

    private static void triangle(Quad quad, float[] x, float[] y, float[] z, int a, int b, int c,
                                 int[] out, float[] depth, int width, int height) {
        float area = (x[b] - x[a]) * (y[c] - y[a]) - (x[c] - x[a]) * (y[b] - y[a]);
        if (Math.abs(area) < 1e-6F) {
            return;
        }
        Vertex[] v = quad.corners();
        Image texture = quad.texture();
        int x0 = Math.max(0, (int) Math.floor(Math.min(x[a], Math.min(x[b], x[c]))));
        int x1 = Math.min(width - 1, (int) Math.ceil(Math.max(x[a], Math.max(x[b], x[c]))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(y[a], Math.min(y[b], y[c]))));
        int y1 = Math.min(height - 1, (int) Math.ceil(Math.max(y[a], Math.max(y[b], y[c]))));
        for (int py = y0; py <= y1; py++) {
            for (int px = x0; px <= x1; px++) {
                float fx = px + 0.5F, fy = py + 0.5F;
                float wa = ((x[b] - fx) * (y[c] - fy) - (x[c] - fx) * (y[b] - fy)) / area;
                float wb = ((x[c] - fx) * (y[a] - fy) - (x[a] - fx) * (y[c] - fy)) / area;
                float wc = 1.0F - wa - wb;
                if (wa < -1e-4F || wb < -1e-4F || wc < -1e-4F) {
                    continue;
                }
                float d = wa * z[a] + wb * z[b] + wc * z[c];
                int at = py * width + px;
                if (d >= depth[at]) {
                    continue;
                }
                float u = wa * v[a].u() + wb * v[b].u() + wc * v[c].u();
                float t = wa * v[a].v() + wb * v[b].v() + wc * v[c].v();
                int tx = Math.min(texture.width() - 1, Math.max(0, (int) Math.floor(u * texture.width())));
                int ty = Math.min(texture.height() - 1, Math.max(0, (int) Math.floor(t * texture.height())));
                int texel = texture.at(tx, ty);
                if ((texel >>> 24) < CUTOUT) {
                    continue;
                }
                out[at] = texel | BLACK;
                depth[at] = d;
            }
        }
    }

    /** Down to what's drawn. */
    public static Image crop(Image image) {
        int minX = image.width(), minY = image.height(), maxX = -1, maxY = -1;
        for (int y = 0; y < image.height(); y++) {
            for (int x = 0; x < image.width(); x++) {
                if (image.at(x, y) >>> 24 != 0) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < 0) {
            return new Image(new int[0], 0, 0);
        }
        int w = maxX - minX + 1, h = maxY - minY + 1;
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            System.arraycopy(image.pixels(), (y + minY) * image.width() + minX, out, y * w, w);
        }
        return new Image(out, w, h);
    }

    /**
     * Shrunk to fit {@code maxWidth} by {@code maxHeight}, keeping its shape: each pixel the average of the block it
     * covers (its colour weighted by how much of the block is drawn), then wholly drawn or clear, as pixel art is.
     */
    public static Image shrink(Image image, int maxWidth, int maxHeight) {
        double factor = Math.min((double) maxWidth / image.width(), (double) maxHeight / image.height());
        int w = Math.max(1, (int) Math.round(image.width() * factor));
        int h = Math.max(1, (int) Math.round(image.height() * factor));
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            int sy0 = y * image.height() / h, sy1 = Math.max(sy0 + 1, (y + 1) * image.height() / h);
            for (int x = 0; x < w; x++) {
                int sx0 = x * image.width() / w, sx1 = Math.max(sx0 + 1, (x + 1) * image.width() / w);
                long r = 0, g = 0, b = 0, drawn = 0, all = 0;
                for (int j = sy0; j < sy1; j++) {
                    for (int i = sx0; i < sx1; i++) {
                        int p = image.at(i, j);
                        all++;
                        if (p >>> 24 >= CUTOUT) {
                            drawn++;
                            r += (p >> 16) & 0xFF;
                            g += (p >> 8) & 0xFF;
                            b += p & 0xFF;
                        }
                    }
                }
                if (drawn * 2 >= all && drawn > 0) {
                    out[y * w + x] = BLACK | (int) (r / drawn) << 16 | (int) (g / drawn) << 8 | (int) (b / drawn);
                }
            }
        }
        return new Image(out, w, h);
    }

    /** A one-pixel black line round everything drawn, on a canvas a pixel larger each way. */
    public static Image outline(Image image) {
        int w = image.width() + 2, h = image.height() + 2;
        int[] out = new int[w * h];
        for (int y = 0; y < image.height(); y++) {
            System.arraycopy(image.pixels(), y * image.width(), out, (y + 1) * w + 1, image.width());
        }
        int[] lined = out.clone();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (out[y * w + x] != 0) {
                    continue;
                }
                if (x > 0 && out[y * w + x - 1] != 0 || x < w - 1 && out[y * w + x + 1] != 0
                        || y > 0 && out[(y - 1) * w + x] != 0 || y < h - 1 && out[(y + 1) * w + x] != 0) {
                    lined[y * w + x] = BLACK;
                }
            }
        }
        return new Image(lined, w, h);
    }

    /** Set in a clear {@code width} by {@code height} frame, centred across and standing on its foot. */
    public static Image framed(Image image, int width, int height) {
        int[] out = new int[width * height];
        int left = (width - image.width()) / 2, top = height - image.height();
        for (int y = 0; y < image.height(); y++) {
            for (int x = 0; x < image.width(); x++) {
                int fx = left + x, fy = top + y;
                if (fx >= 0 && fx < width && fy >= 0 && fy < height) {
                    out[fy * width + fx] = image.at(x, y);
                }
            }
        }
        return new Image(out, width, height);
    }

    /** {@code over} laid on {@code under} wherever it's drawn (the queen's glowing eyes on her skin). */
    public static Image overlay(Image under, Image over) {
        int[] out = under.pixels().clone();
        if (over.width() == under.width() && over.height() == under.height()) {
            for (int i = 0; i < out.length; i++) {
                if (over.pixels()[i] >>> 24 >= CUTOUT) {
                    out[i] = over.pixels()[i];
                }
            }
        }
        return new Image(out, under.width(), under.height());
    }

    /**
     * A flat sprite as one quad, held: its pixel {@code grip} at {@code hand}, turned {@code angle} (radians, the
     * sprite's own up to the model's), {@code size} units to its pixel, in the plane facing the front.
     */
    public static Quad held(Image sprite, float gripX, float gripY, float handX, float handY, float handZ,
                            float angle, float size) {
        float c = (float) Math.cos(angle), s = (float) Math.sin(angle);
        float[][] corners = {{0, 0}, {sprite.width(), 0}, {sprite.width(), sprite.height()}, {0, sprite.height()}};
        Vertex[] v = new Vertex[4];
        for (int i = 0; i < 4; i++) {
            float dx = (corners[i][0] - gripX) * size, dy = (corners[i][1] - gripY) * size;
            v[i] = new Vertex(handX + dx * c - dy * s, handY + dx * s + dy * c, handZ,
                    corners[i][0] / sprite.width(), corners[i][1] / sprite.height());
        }
        return new Quad(v, sprite);
    }
}
