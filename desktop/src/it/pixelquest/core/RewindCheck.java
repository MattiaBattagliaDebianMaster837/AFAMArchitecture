package it.pixelquest.core;

/**
 * Desktop check of {@link Rewind}: a match played straight, and the same match played while constantly saving,
 * playing a few frames with wrong (random) buttons, putting the state back and going on with the right ones. Both
 * must be identical frame by frame, or a guess could leave traces and the two phones would drift apart.
 */
public final class RewindCheck {
    interface Sim {
        void step(Input[] in);

        int checksum();

        Object root();
    }

    /** Fresh inputs every frame (as the Wi-Fi play builds them: presses travel as such, no history). */
    static Input[] buttons(Input[] in, long seed, int f) {
        Rng r = new Rng(seed * 7919 + f * 104729L);
        for (int k = 0; k < in.length; k++) {
            Input i = in[k] = new Input();
            i.keyAx = (r.nextInt(5) - 2) / 2f;
            i.keyA = r.nextInt(4) == 0;
            i.keyB = r.nextInt(9) == 0;
            i.keyC = r.nextInt(7) == 0;
            i.keyS = r.nextInt(60) == 0;
            i.latch(null);
        }
        return in;
    }

    static int[] play(Sim sim, int frames, long seed, boolean rewinds) {
        int[] sums = new int[frames];
        Rewind rw = new Rewind();
        Input[] in = {new Input(), new Input()};
        Rng wrong = new Rng(seed + 1);
        long saveNs = 0, restoreNs = 0;
        int saves = 0;
        for (int f = 0; f < frames; f++) {
            if (rewinds && f % 5 == 0) {
                long t0 = System.nanoTime();
                rw.save(sim.root());
                saveNs += System.nanoTime() - t0;
                saves++;
                Rewind.predicting = true;
                int k = 1 + wrong.nextInt(8);
                for (int j = 0; j < k; j++) sim.step(buttons(in, seed + 99 + wrong.nextInt(1000), f + j));
                Rewind.predicting = false;
                t0 = System.nanoTime();
                rw.restore();
                restoreNs += System.nanoTime() - t0;
            }
            sim.step(buttons(in, seed, f));
            sums[f] = sim.checksum();
        }
        if (rewinds) System.out.println(String.format("   %d saves: save %.3f ms, restore %.3f ms on average", saves, saveNs / 1e6 / saves, restoreNs / 1e6 / saves));
        return sums;
    }

    static void compare(String what, int[] a, int[] b) {
        int bad = -1;
        for (int i = 0; i < a.length && bad < 0; i++) if (a[i] != b[i]) bad = i;
        System.out.println(what + ": " + (bad < 0 ? "identical over " + a.length + " frames" : "DIFFERENT from frame " + bad));
    }

    public static void run(Game g) {
        for (int arena : new int[]{0, 3, 7, 8, 9, 10, 11}) {
            int[][] r = new int[2][];
            for (int pass = 0; pass < 2; pass++) {
                Battle.Config c = new Battle.Config();
                c.hero = arena % 5;
                c.guestHero = arena == 0 || arena == 9 ? Hero.DIGIORGIO_ID : (arena + 2) % 5; // with Andrea Di Giorgio's tail too
                c.net = true;
                c.rivals[(arena + 1) % 5] = c.rivals[c.hero] = true;
                if (arena == 7 || arena == 11) c.rivals[Hero.DIGIORGIO_ID] = true;
                c.arena = arena;
                c.seed = 4242 + arena;
                c.stocks = 3;
                final Battle b = new Battle(g, c, 0, null);
                r[pass] = play(new Sim() {
                    public void step(Input[] in) {
                        b.update(in);
                    }

                    public int checksum() {
                        return b.checksum();
                    }

                    public Object root() {
                        return b;
                    }
                }, 2400, 77 + arena, pass == 1);
            }
            compare("battle on " + Battle.ARENAS[arena].name, r[0], r[1]);
        }
        for (int lv : new int[]{0, 3, 18, 33, 34, 36, 38, 39}) {
            int[][] r = new int[2][];
            for (int pass = 0; pass < 2; pass++) {
                final Level L = new Level(g, Levels.get(lv), false);
                L.makeCoop(new int[]{0, 2}, new int[]{1, 2}, 0, 400);
                r[pass] = play(new Sim() {
                    public void step(Input[] in) {
                        if (L.endNow == 0) L.updateCoop(in);
                    }

                    public int checksum() {
                        return L.checksum();
                    }

                    public Object root() {
                        return L;
                    }
                }, 2400, 5 + lv, pass == 1);
            }
            compare("story for two, level " + Levels.get(lv).code, r[0], r[1]);
        }
    }
}
