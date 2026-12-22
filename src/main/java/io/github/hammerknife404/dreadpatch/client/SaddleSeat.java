package io.github.hammerknife404.dreadpatch.client;

/**
 * Game-free: where a rider sits on a dragon, in Ice and Fire's dragon models' own units (blocks at the model's scale; Ice
 * and Fire draws a dragon at its render size / 3, so 10x full-grown). The middle of the top of the {@code BodyUpper} box,
 * a little toward the neck, measured from that box's pivot (since Ice and Fire 2.2's Tabula models): in a model's space y
 * runs down and the head is toward -z; the box runs y -1.8 to 5.2 px and z 0 to 7 px. {@code SaddleSeatTest} checks it
 * against the models.
 */
public final class SaddleSeat {
    public static final float X = 0.0F;
    public static final float Y = -1.8F / 16.0F;
    public static final float Z = 3.0F / 16.0F;
    /** From the seat down to a sitting rider's feet, at her own scale: vanilla seats a player 0.6 below what it rides on. */
    public static final float HIPS = 0.6F;

    /** From the seat down to the feet of a rider drawn {@code riderScale} times a player's size (the queen since 1.0.8). */
    public static float hips(float riderScale) {
        return HIPS * riderScale;
    }

    private SaddleSeat() {
    }
}
