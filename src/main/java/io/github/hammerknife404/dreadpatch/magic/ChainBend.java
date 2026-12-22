package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: a body of joints chained behind a head, trailing through its turns (1.1.0, after how Ice and Fire 2.2 bends
 * its dragons' tails). As the head turns, the first joint takes up the turn the other way, so what's behind it stays where
 * it was pointing, then lets it go joint by joint toward the tail; when the head stops, the bend runs out of the tail and
 * the body is straight behind it again. In degrees; ticked once a tick and drawn between ticks.
 */
public final class ChainBend {
    private final float[] previous;
    private final float[] bend;
    private final float follow;
    private final float maxTurn;
    private final float maxBend;

    /**
     * @param joints  how many joints
     * @param follow  the share of its bend a joint passes on each tick (0 to 1): less trails longer
     * @param maxTurn the most of a turn taken up in a tick, so a snap round doesn't fold it
     * @param maxBend the most any joint bends
     */
    public ChainBend(int joints, float follow, float maxTurn, float maxBend) {
        this.previous = new float[joints];
        this.bend = new float[joints];
        this.follow = follow;
        this.maxTurn = maxTurn;
        this.maxBend = maxBend;
    }

    /** A tick in which the head turned {@code turned} degrees. */
    public void tick(float turned) {
        float passed = -clamp(turned, this.maxTurn);
        for (int i = 0; i < this.bend.length; i++) {
            this.previous[i] = this.bend[i];
            float lag = this.bend[i] + passed;
            this.bend[i] = clamp(lag * (1.0F - this.follow), this.maxBend);
            // What's over the most it bends goes on down with the rest.
            passed = lag - this.bend[i];
        }
    }

    /** How far {@code joint} is bent (degrees), {@code partialTick} of the way from last tick's to this one's. */
    public float at(int joint, float partialTick) {
        return this.previous[joint] + (this.bend[joint] - this.previous[joint]) * partialTick;
    }

    private static float clamp(float value, float most) {
        return Math.max(-most, Math.min(most, value));
    }
}
