package io.github.hammerknife404.dreadpatch.magic;

/**
 * Vanilla's linear fog as nested see-through spheres round the camera, for when a shader pack draws its own fog and
 * ignores vanilla's (client/ShaderFog). Between {@code near} and {@code far}, {@code count} shells, each at the far
 * end of its slice: whatever lies past shell {@code i} is behind that shell and all before it, and so shows
 * {@code (i + 1) / count} fog, as vanilla's linear fog would at that distance. The last shell is opaque, as
 * vanilla's fog is past its far plane, unless the fog's capped ({@code cover} under 1: a haze the sky still shows
 * through): then every shell's share is scaled to it.
 */
public final class FogShells {
    private FogShells() {
    }

    /** Shell {@code i}'s radius (0 the nearest). */
    public static float radius(int i, int count, float near, float far) {
        return near + (far - near) * (i + 1) / count;
    }

    /** Shell {@code i}'s opacity, so that behind it and those before it the fog is {@code cover * (i + 1) / count}. */
    public static float alpha(int i, int count, float cover) {
        float before = cover * i / count;
        float after = cover * (i + 1) / count;
        return before >= 1.0F ? 1.0F : 1.0F - (1.0F - after) / (1.0F - before);
    }
}
