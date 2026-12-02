package it.pixelquest.core;

/**
 * The things of the map of "Il Segnale del Tempo": the time machine and the passages through time, the lighthouse of
 * Capo, the crashed ship, the trees planted in 2012 and grown in 2026, the cocoon of the sleepy wood, the brain's
 * driving seat, the ice throne of the mother ship, the transmitter of silence; and the people frozen or asleep.
 */
final class QuestProps {
    private QuestProps() {
    }

    static Gfx c(int w, int h) {
        return new Gfx(w, h);
    }

    static Sprite s(Gfx g) {
        return new Sprite(g.w, g.h, g.px.clone()).outlined(0xFF101018);
    }

    /** a passage through time: rings of light (two frames); col = the colour of the light */
    static Sprite[] portal(int col, int col2) {
        Sprite[] o = new Sprite[2];
        for (int f = 0; f < 2; f++) {
            Gfx g = c(24, 30);
            g.circle(12, 15, 11, Gfx.shade(col, 0.5f), 255);
            g.circle(12, 15, 10, col, 255);
            g.circle(12, 15, 7, col2, 255);
            g.circle(12, 15, 4, 0xFFFFFFFF, 255);
            for (int k = 0; k < 6; k++) {
                double a = k * Math.PI / 3 + f * 0.5;
                g.fill(12 + (int) Math.round(Math.cos(a) * 9) - 1, 15 + (int) Math.round(Math.sin(a) * 9) - 1, 2, 2, 0xFFFFFFFF);
            }
            o[f] = new Sprite(g.w, g.h, g.px.clone());
        }
        return o;
    }

    /** a circle of light on the floor, seen from above: step on it to pass through time (three frames, pulsing) */
    static Sprite[] floorPortal(int col, int col2) {
        Sprite[] o = new Sprite[3];
        for (int f = 0; f < 3; f++) {
            Gfx g = c(34, 20);
            for (int y = 0; y < 20; y++)
                for (int x = 0; x < 34; x++) {
                    float dx = (x - 16.5f) / 16.5f, dy = (y - 9.5f) / 9.5f, d = (float) Math.sqrt(dx * dx + dy * dy);
                    if (d > 1) continue;
                    float ring = Math.abs(d - (0.35f + f * 0.25f));
                    int c = d > 0.86f ? Gfx.shade(col, 0.7f) : ring < 0.09f ? 0xFFFFFFFF : d < 0.3f ? col2 : Gfx.mix(col, col2, 1 - d);
                    g.pset(x, y, c);
                }
            o[f] = new Sprite(g.w, g.h, g.px.clone());
        }
        return o;
    }

    /** the Trasformatore di Fourier Temporale: a ring on a base, with cables and a screen showing a wave */
    static Sprite machine() {
        Gfx g = c(48, 40);
        g.fill(4, 30, 40, 10, 0xFF4A4A5A);
        g.fill(4, 30, 40, 2, 0xFF8A8A9A);
        g.circle(24, 17, 16, 0xFF5A5A6A, 255);
        g.circle(24, 17, 13, 0xFF2A2A3A, 255);
        g.circle(24, 17, 10, 0xFF3A6AE8, 255);
        g.circle(24, 17, 7, 0xFF7AE8FF, 255);
        g.circle(24, 17, 3, 0xFFFFFFFF, 255);
        g.fill(0, 24, 8, 12, 0xFF3A3A4A); // the screen with a sine
        g.fill(1, 25, 6, 6, 0xFF0A2A1A);
        for (int x = 0; x < 6; x++) g.pset(1 + x, 28 + (int) Math.round(Math.sin(x * 1.2) * 2), 0xFF5AE87A);
        g.fill(40, 24, 8, 12, 0xFF3A3A4A);
        g.fill(41, 25, 2, 2, 0xFFE83A3A);
        g.fill(44, 25, 2, 2, 0xFFFFE070);
        g.fill(41, 29, 5, 1, 0xFF7AE8FF);
        return s(g);
    }

    static Sprite lighthouse(boolean on) {
        Gfx g = c(20, 56);
        g.fill(5, 12, 10, 40, 0xFFF4F0E8);
        for (int y = 16; y < 50; y += 12) g.fill(5, y, 10, 5, 0xFFC83A3A);
        g.fill(3, 50, 14, 6, 0xFF8A8A8A);
        g.fill(4, 6, 12, 7, 0xFF2A2A34);
        g.fill(5, 7, 10, 5, on ? 0xFFFFE070 : 0xFF6A7A8A);
        g.fill(3, 3, 14, 3, 0xFFC83A3A);
        g.fill(8, 0, 4, 3, 0xFF2A2A34);
        g.fill(8, 30, 4, 6, 0xFF5A3A2A);
        if (!on) g.fill(5, 3, 10, 1, 0xFFFFFFFF); // snow on the roof
        return s(g);
    }

    /** the scout ship of the Brumanti, crashed on the rocks: a cracked silver disc with cold lights */
    static Sprite ship() {
        Gfx g = c(48, 28);
        g.circle(24, 18, 9, 0xFF3A3A4A, 255);
        g.fill(2, 14, 44, 8, 0xFFA8B0C0);
        g.fill(0, 17, 48, 3, 0xFF7A8090);
        g.circle(24, 12, 9, 0xFF8AC8F0, 255);
        g.circle(22, 10, 4, 0xFFE8F8FF, 255);
        for (int k = 0; k < 5; k++) g.fill(6 + k * 9, 18, 3, 2, k % 2 == 0 ? 0xFF7AE8FF : 0xFFB07AFF);
        g.fill(30, 14, 1, 5, 0xFF2A2A34); // the crack
        g.fill(31, 18, 3, 1, 0xFF2A2A34);
        g.fill(6, 23, 36, 4, 0xFF6A6A6A);
        return s(g);
    }

    /** a carob tree: the seedling of 2012, the giant of 2026 */
    static Sprite carob(boolean big) {
        if (!big) {
            Gfx g = c(12, 16);
            g.fill(5, 6, 2, 10, 0xFF6A4A2A);
            g.circle(4, 6, 3, 0xFF3AA84A, 255);
            g.circle(8, 4, 3, 0xFF5AC86A, 255);
            g.fill(2, 14, 8, 2, 0xFF8A5A2A);
            return s(g);
        }
        Gfx g = c(40, 48);
        g.fill(16, 24, 8, 24, 0xFF5A3A1A);
        g.fill(18, 24, 2, 24, 0xFF7A5A3A);
        g.fill(8, 42, 24, 6, 0xFF5A3A1A);
        g.circle(20, 16, 16, 0xFF2A6A2A, 255);
        g.circle(12, 14, 10, 0xFF3A8A3A, 255);
        g.circle(27, 12, 10, 0xFF3A8A3A, 255);
        g.circle(20, 8, 8, 0xFF4A9A4A, 255);
        for (int i = 0; i < 14; i++) g.fill(6 + Theme.hash(i, 1, 9) % 28, 4 + Theme.hash(i, 2, 9) % 22, 2, 2, 0xFFFFFFFF); // snow
        for (int i = 0; i < 5; i++) g.fill(8 + i * 6, 20 + (i % 2) * 3, 1, 4, 0xFF5A2A1A); // the pods
        return s(g);
    }

    static Sprite mulberry(boolean stump) {
        if (stump) {
            Gfx g = c(16, 12);
            g.fill(3, 4, 10, 8, 0xFF6A4A2A);
            g.fill(3, 3, 10, 2, 0xFFFFFFFF);
            g.fill(5, 6, 6, 1, 0xFF4A2A1A);
            return s(g);
        }
        Gfx g = c(24, 30);
        g.fill(10, 18, 4, 12, 0xFF6A4A2A);
        g.circle(12, 11, 11, 0xFF2A7A3A, 255);
        g.circle(11, 10, 9, 0xFF3A9A4A, 255);
        for (int i = 0; i < 12; i++) g.fill(3 + Theme.hash(i, 3, 4) % 18, 3 + Theme.hash(i, 4, 4) % 15, 2, 2, 0xFF3A1A3A);
        return s(g);
    }

    static Sprite umbrella() {
        Gfx g = c(28, 30);
        for (int x = 0; x < 28; x++) {
            int h = 6 - Math.abs(x - 14) / 3;
            g.fill(x, 8 - h, 1, h + 2, (x / 4) % 2 == 0 ? 0xFFE83A3A : 0xFFF4F0E0);
        }
        g.fill(13, 10, 2, 20, 0xFF8A8A8A);
        return s(g);
    }

    /** the purple cocoon of fog where the little Paolo sleeps */
    static Sprite cocoon() {
        Gfx g = c(20, 28);
        g.circle(10, 15, 9, 0xFF6A3AA8, 255);
        g.fill(1, 10, 18, 12, 0xFF6A3AA8);
        g.circle(10, 14, 7, 0xFFB08AF0, 255);
        for (int y = 6; y < 26; y += 4) g.fill(3, y, 14, 1, 0xFF8A5AD8);
        g.fill(8, 10, 4, 3, 0xFFF0C8A0); // a little face, sleeping
        g.fill(8, 11, 1, 1, 0xFF2A1A10);
        g.fill(11, 11, 1, 1, 0xFF2A1A10);
        g.fill(8, 4, 4, 3, 0xFF6A3AA8);
        return s(g);
    }

    static Sprite totem() {
        Gfx g = c(18, 34);
        g.fill(4, 8, 10, 26, 0xFF8A5A2A);
        g.fill(4, 8, 10, 3, 0xFFC8843A);
        g.fill(6, 13, 2, 2, 0xFF101018);
        g.fill(10, 13, 2, 2, 0xFF101018);
        g.fill(6, 18, 6, 2, 0xFFE83A3A);
        g.fill(2, 22, 14, 3, 0xFF6A3A1A);
        g.fill(6, 27, 6, 2, 0xFF3A2A1A);
        g.circle(9, 4, 4, 0xFFFF7A1A, 255);
        g.circle(9, 3, 2, 0xFFFFE070, 255);
        return s(g);
    }

    /** the brain's driving seat: a soft armchair with a steering wheel made of nerves */
    static Sprite seat() {
        Gfx g = c(24, 22);
        g.fill(2, 6, 20, 14, 0xFFC84A6A);
        g.fill(4, 8, 16, 8, 0xFFE86A8A);
        g.circle(12, 6, 6, 0xFFE8C040, 255);
        g.circle(12, 6, 4, 0xFFE86A8A, 255);
        g.fill(11, 6, 2, 8, 0xFFE8C040);
        g.fill(2, 20, 4, 2, 0xFF8A2A42);
        g.fill(18, 20, 4, 2, 0xFF8A2A42);
        return s(g);
    }

    static Sprite throne() {
        Gfx g = c(28, 36);
        g.fill(4, 6, 20, 30, 0xFF8AC8F0);
        g.fill(6, 8, 16, 20, 0xFFC8ECFF);
        for (int k = 0; k < 5; k++) g.fill(4 + k * 5, 0, 3, 8, 0xFFE8F8FF);
        g.fill(0, 24, 28, 6, 0xFF4A90C8);
        g.fill(12, 12, 4, 4, 0xFFB07AFF);
        return s(g);
    }

    /** the Trasmettitore del Silenzio: an antenna of black crystal; and the dark crystal of the courtyard */
    static Sprite transmitter() {
        Gfx g = c(32, 44);
        g.fill(6, 36, 20, 8, 0xFF2A2A34);
        g.fill(14, 6, 4, 32, 0xFF4A4A5A);
        g.fill(8, 14, 16, 2, 0xFF4A4A5A);
        g.fill(10, 22, 12, 2, 0xFF4A4A5A);
        g.circle(16, 5, 5, 0xFF9A1A3A, 255);
        g.circle(16, 5, 3, 0xFFE83A5A, 255);
        for (int k = 0; k < 3; k++) g.ring(16, 5, 7 + k * 3, 1, 0xFFB07AFF, 160 - k * 40);
        return s(g);
    }

    static Sprite darkCrystal() {
        Gfx g = c(18, 30);
        for (int y = 0; y < 26; y++) {
            int w = y < 13 ? y / 2 + 1 : (26 - y) / 2 + 1;
            g.fill(9 - w, y, w * 2, 1, y % 5 == 0 ? 0xFF6A3AC8 : 0xFF2A1A4A);
        }
        g.fill(8, 4, 2, 14, 0xFFB07AFF);
        g.fill(3, 26, 12, 4, 0xFF2A2A34);
        return s(g);
    }

    /** a person closed in a block of ice (the Brumanti's work) */
    static Sprite[] frozen(Sprite[] p) {
        Sprite a = p[0];
        Gfx g = c(a.w + 4, a.h + 4);
        g.blit(a, 2, 4);
        Sprite o = new Sprite(g.w, g.h, g.px.clone());
        for (int y = 0; y < o.h; y++)
            for (int x = 0; x < o.w; x++) {
                int c = o.get(x, y);
                int ice = x == 0 || y == 0 || x == o.w - 1 || y == o.h - 1 ? 0xFF4A90C8 : (x + y) % 7 == 0 ? 0xFFE8F8FF : 0xFF8AC8F0;
                o.set(x, y, (c >>> 24) == 0 ? ice : Gfx.mix(c, 0xFFB8E4FF, 0.45f));
            }
        return new Sprite[]{o};
    }

    /** someone asleep on their feet, with a bubble of Z */
    static Sprite[] asleep(Sprite[] p) {
        Sprite[] o = new Sprite[2];
        for (int f = 0; f < 2; f++) {
            Sprite a = p[0];
            Gfx g = c(a.w + 8, a.h + 8);
            g.blit(a, 0, 8);
            g.text(f == 0 ? "Z" : "z", a.w - 2, f == 0 ? 0 : 2, 0xFFFFFFFF);
            o[f] = new Sprite(g.w, g.h, g.px.clone());
        }
        return o;
    }

    /** Prof. Garbo fading away: one pixel in two */
    static Sprite[] fading(Sprite[] p) {
        Sprite[] o = new Sprite[p.length];
        for (int i = 0; i < p.length; i++) {
            Sprite a = p[i];
            Sprite b = new Sprite(a.w, a.h);
            for (int y = 0; y < a.h; y++)
                for (int x = 0; x < a.w; x++) if ((x + y + i) % 2 == 0) b.set(x, y, Gfx.mix(a.get(x, y), 0xFFFFFFFF, 0.3f));
            o[i] = b;
        }
        return o;
    }

    /** a red blood cell, with a cap; a neuron, a little yellow star with eyes */
    static Sprite[] bloodCell() {
        Gfx g = c(16, 16);
        g.circle(8, 9, 7, 0xFFC82A3A, 255);
        g.circle(8, 9, 4, 0xFF9A1A2A, 255);
        g.fill(5, 7, 2, 2, 0xFFFFFFFF);
        g.fill(9, 7, 2, 2, 0xFFFFFFFF);
        g.pset(6, 8, 0xFF101018);
        g.pset(10, 8, 0xFF101018);
        g.fill(4, 1, 8, 3, 0xFF3A6AE8);
        Sprite a = s(g);
        return new Sprite[]{a, a};
    }

    static Sprite[] neuron() {
        Gfx g = c(18, 18);
        for (int k = 0; k < 6; k++) {
            double an = k * Math.PI / 3;
            for (int r = 4; r < 9; r++) g.pset(9 + (int) Math.round(Math.cos(an) * r), 9 + (int) Math.round(Math.sin(an) * r), 0xFFE8C040);
        }
        g.circle(9, 9, 5, 0xFFFFE070, 255);
        g.fill(7, 8, 1, 2, 0xFF101018);
        g.fill(11, 8, 1, 2, 0xFF101018);
        Sprite a = s(g);
        return new Sprite[]{a, a};
    }
}
