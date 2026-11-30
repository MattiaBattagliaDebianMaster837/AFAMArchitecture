package it.pixelquest.core;

/**
 * The game's own random numbers (same algorithm as java.util.Random). A plain object with one field, so the state of
 * a match can be saved and put back (Wi-Fi play guesses the friend's buttons and rewinds when they differ).
 */
final class Rng {
    private long seed;

    Rng(long seed) {
        this.seed = (seed ^ 0x5DEECE66DL) & ((1L << 48) - 1);
    }

    private int next(int bits) {
        seed = (seed * 0x5DEECE66DL + 0xBL) & ((1L << 48) - 1);
        return (int) (seed >>> (48 - bits));
    }

    int nextInt() {
        return next(32);
    }

    int nextInt(int bound) {
        if (bound <= 0) throw new IllegalArgumentException("bound must be positive");
        if ((bound & -bound) == bound) return (int) ((bound * (long) next(31)) >> 31);
        int bits, val;
        do {
            bits = next(31);
            val = bits % bound;
        } while (bits - val + (bound - 1) < 0);
        return val;
    }

    boolean nextBoolean() {
        return next(1) != 0;
    }

    float nextFloat() {
        return next(24) / ((float) (1 << 24));
    }
}
