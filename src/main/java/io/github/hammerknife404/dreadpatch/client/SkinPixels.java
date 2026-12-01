package io.github.hammerknife404.dreadpatch.client;

/**
 * Game-free: the pixel and noise helpers {@link UndeadSkin} and {@link DreadPhantomSkin} share. Pixels as
 * {@code NativeImage} keeps them: 0xAABBGGRR.
 */
final class SkinPixels {
    private SkinPixels() {
    }

    static int abgr(int a, int r, int g, int b) {
        return a << 24 | b << 16 | g << 8 | r;
    }

    /** Opaque. */
    static int abgr(int r, int g, int b) {
        return abgr(0xFF, r, g, b);
    }

    static int alpha(int c) {
        return c >>> 24;
    }

    static int withAlpha(int c, int a) {
        return c & 0x00FFFFFF | a << 24;
    }

    static double luminance(int c) {
        return (0.299 * (c & 0xFF) + 0.587 * (c >> 8 & 0xFF) + 0.114 * (c >> 16 & 0xFF)) / 255.0;
    }

    /** From {@code from} to {@code to} by {@code t} (held to 0-1), opaque. */
    static int lerp(int from, int to, double t) {
        double k = Math.max(0.0, Math.min(1.0, t));
        int r = (int) Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * k);
        int g = (int) Math.round((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * k);
        int b = (int) Math.round((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * k);
        return abgr(r, g, b);
    }

    /** Value noise in 0-1 over cells {@code cell} pixels wide, smoothly blended between their corners. */
    static double noise(int x, int y, int cell, long seed) {
        int cx = Math.floorDiv(x, cell);
        int cy = Math.floorDiv(y, cell);
        double fx = smooth((x - cx * cell) / (double) cell);
        double fy = smooth((y - cy * cell) / (double) cell);
        double top = hash(cx, cy, seed) + (hash(cx + 1, cy, seed) - hash(cx, cy, seed)) * fx;
        double bottom = hash(cx, cy + 1, seed) + (hash(cx + 1, cy + 1, seed) - hash(cx, cy + 1, seed)) * fx;
        return top + (bottom - top) * fy;
    }

    private static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double hash(int x, int y, long seed) {
        long h = seed ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return (h >>> 11) * 0x1.0p-53;
    }
}
