package it.pixelquest.core;

/**
 * Backgrounds of the battle arenas added in 2.0, all original procedural pixel art:
 * <ul>
 * <li>ETNA: night on the volcano. The cone erupts, lava rivers run down to the lights of Catania, the ash plume
 * drifts over the sea; when the arena erupts (rain of lapilli) the whole sky flares.</li>
 * <li>SCALA DEI TURCHI: sunset on the white marl staircase, the turquoise sea, the sun sinking into the water and the
 * seagulls; gusts of scirocco carry sand and spray across the screen.</li>
 * <li>VALLE DEI TEMPLI: a starry night with the full moon, the floodlit Temple of Concordia on the ridge, almond trees
 * in bloom and fireflies.</li>
 * <li>CERERE: Giuseppe Piazzi's dream. The asteroid discovered from the observatory of Palermo in 1801: nebulae, the
 * Milky Way, the Sun, the Earth with Sicily lit up, drifting asteroids, the bright spots of the crater Occator.</li>
 * <li>FESTINO: the night of Santa Rosalia in Palermo. Fireworks over the sea, Monte Pellegrino with the sanctuary,
 * the domes of the city, the luminarie, the crowd, and the statue of the saint on her carro.</li>
 * </ul>
 * The static parts are painted once into layers (640 px wide, parallax), the moving parts are drawn every frame.
 * Nothing here touches the game state: both phones of a Wi-Fi battle may draw different things.
 */
final class ArenaArt {
    static final int ETNA = 7, TURCHI = 8, TEMPLI = 9, CERERE = 10, FESTINO = 11;
    static final int LW = 640, H = 224, OFF = 40;
    private static final ArenaArt[] cache = new ArenaArt[16];

    final int id;
    private final int[] sky = new int[H];
    /** static layers, parallax 0.12 / 0.3 / 0.55 */
    private Sprite back, mid, near;
    private Sprite statue;
    private Sprite[] rocks;
    private int[] bulbs;

    static ArenaArt get(int id) {
        if (cache[id] == null) cache[id] = new ArenaArt(id);
        return cache[id];
    }

    private ArenaArt(int id) {
        this.id = id;
        back = new Sprite(LW, H);
        mid = new Sprite(LW, H);
        near = new Sprite(LW, H);
        switch (id) {
            case ETNA: buildEtna(); break;
            case TURCHI: buildTurchi(); break;
            case TEMPLI: buildTempli(); break;
            case CERERE: buildCerere(); break;
            default: buildFestino(); break;
        }
    }

    private static Sprite slab;
    private static Sprite[] drum;

    /** A marble slab of a fallen temple (crumbling platform of the Valle dei Templi), 48 x 8. */
    static Sprite slab() {
        if (slab == null) {
            Sprite s = new Sprite(48, 8);
            for (int y = 0; y < 8; y++)
                for (int x = 0; x < 48; x++) {
                    int c = y == 0 ? 0xFFFFF0D0 : y >= 6 ? 0xFFA88A5A : 0xFFE6CC98;
                    if (y > 0 && y < 6 && (x % 6 == 0)) c = 0xFFC8A870; // triglyphs
                    if ((hash(x, y, 401) & 15) == 0 && y > 0) c = Gfx.shade(c, 0.85f); // worn
                    s.set(x, y, c);
                }
            s.set(9, 3, 0);
            s.set(10, 4, 0);
            s.set(33, 5, 0);
            slab = s.outlined(Art.OUT);
        }
        return slab;
    }

    /** A drum of the festival band (bouncing pad of the Festino arena): normal and squashed. */
    static Sprite[] drum() {
        if (drum == null) {
            drum = new Sprite[2];
            for (int k = 0; k < 2; k++) {
                int top = k == 0 ? 2 : 6;
                Sprite s = new Sprite(16, 16);
                for (int y = top; y < 16; y++)
                    for (int x = 1; x < 15; x++) {
                        int c;
                        if (y <= top + 1) c = y == top ? 0xFFF8F0DC : 0xFFE0D2B4; // the drum head
                        else if (y == top + 2 || y == 15) c = 0xFFE8B840; // gold rims
                        else {
                            int span = 15 - top - 3, zig = Math.abs(((x * 2) % 8) - 4) * span / 4;
                            c = Math.abs((y - top - 3) - zig) < 1 ? 0xFFFFFFFF : x > 11 ? 0xFF8E1424 : 0xFFC8283A;
                        }
                        s.set(x, y, c);
                    }
                drum[k] = s.outlined(Art.OUT);
            }
        }
        return drum;
    }

    private static Sprite rock;

    /** A floating rock (moving platform of the asteroid), 48 x 8. */
    static Sprite rock() {
        if (rock == null) {
            Sprite s = new Sprite(48, 8);
            for (int y = 0; y < 8; y++)
                for (int x = 0; x < 48; x++) {
                    int inset = y < 5 ? 0 : (y - 4) * 3;
                    if (x < inset || x >= 48 - inset) continue;
                    int c = y == 0 ? 0xFFB8B2C4 : Gfx.mix(0xFF7A7484, 0xFF4A4654, y / 8f);
                    if ((hash(x, y, 409) & 7) == 0) c = Gfx.shade(c, 0.8f);
                    s.set(x, y, c);
                }
            for (int x = 6; x < 44; x += 9) s.set(x, 6, 0xFF8AE8FF); // glowing ice in the cracks
            rock = s.outlined(Art.OUT);
        }
        return rock;
    }

    // =================================================================== helpers
    static int hash(int x, int y, int s) {
        return Theme.hash(x, y, s);
    }

    static float rnd(int x, int y, int s) {
        return Theme.rnd(x, y, s);
    }

    /** Smooth value noise in 0..1. */
    static float vnoise(float x, float y, int s) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y);
        float fx = x - xi, fy = y - yi;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        float a = rnd(xi, yi, s), b = rnd(xi + 1, yi, s), c = rnd(xi, yi + 1, s), d = rnd(xi + 1, yi + 1, s);
        return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
    }

    static float fbm(float x, float y, int s) {
        float v = 0, amp = 0.5f, f = 1;
        for (int o = 0; o < 4; o++) {
            v += vnoise(x * f, y * f, s + o * 17) * amp;
            amp *= 0.5f;
            f *= 2.03f;
        }
        return v / 0.9375f;
    }

    private void skyStops(int[] ys, int[] cols) {
        for (int y = 0; y < H; y++) {
            int k = 0;
            while (k < ys.length - 2 && y > ys[k + 1]) k++;
            float t = Math.max(0, Math.min(1, (y - ys[k]) / (float) Math.max(1, ys[k + 1] - ys[k])));
            sky[y] = Gfx.mix(cols[k], cols[k + 1], t);
        }
    }

    /** Blend a colour onto a layer pixel; on an empty pixel it becomes a translucent pixel. */
    static void bl(Sprite s, int x, int y, int c, int a) {
        if (x < 0 || y < 0 || x >= s.w || y >= s.h || a <= 0) return;
        int o = s.get(x, y);
        int oa = o >>> 24;
        if (oa == 0) s.set(x, y, (Math.min(255, a) << 24) | (c & 0xFFFFFF));
        else if (oa == 255) s.set(x, y, Gfx.blend(o, c, a));
        else s.set(x, y, (Math.min(255, oa + a * (255 - oa) / 255) << 24) | (Gfx.blend(o, c, a * 255 / Math.max(1, oa + a)) & 0xFFFFFF));
    }

    static void box(Sprite s, int x, int y, int w, int h, int c) {
        for (int yy = y; yy < y + h; yy++)
            for (int xx = x; xx < x + w; xx++) s.set(xx, yy, c);
    }

    static void disc(Sprite s, int cx, int cy, int r, int c) {
        for (int y = -r; y <= r; y++)
            for (int x = -r; x <= r; x++) if (x * x + y * y <= r * r + r) s.set(cx + x, cy + y, c);
    }

    static void glow(Sprite s, int cx, int cy, int r, int c, int a) {
        for (int y = -r; y <= r; y++)
            for (int x = -r; x <= r; x++) {
                float d = (float) Math.sqrt(x * x + y * y) / r;
                if (d < 1) bl(s, cx + x, cy + y, c, (int) (a * (1 - d) * (1 - d)));
            }
    }

    static void ellipse(Sprite s, int cx, int cy, int rx, int ry, int c) {
        for (int y = -ry; y <= ry; y++)
            for (int x = -rx; x <= rx; x++)
                if ((x * x) / (float) (rx * rx + 0.01f) + (y * y) / (float) (ry * ry + 0.01f) <= 1.0f) s.set(cx + x, cy + y, c);
    }

    static void line(Sprite s, int x0, int y0, int x1, int y1, int c) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        while (true) {
            s.set(x0, y0, c);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) {
                err += dy;
                x0 += sx;
            }
            if (e2 <= dx) {
                err += dx;
                y0 += sy;
            }
        }
    }

    static void stars(Sprite s, int n, int maxY, int seed, boolean colored) {
        for (int k = 0; k < n; k++) {
            int x = hash(k, 1, seed) & 1023, y = (hash(k, 2, seed) & 1023) % Math.max(1, maxY);
            if (x >= s.w) x = x % s.w;
            float b = rnd(k, 3, seed);
            int c = !colored ? 0xFFFFFFFF : b < 0.15f ? 0xFFAFC8FF : b < 0.25f ? 0xFFFFE0B0 : 0xFFFFFFFF;
            int a = 70 + (int) (rnd(k, 4, seed) * 185);
            bl(s, x, y, c, a);
            if (b > 0.94f) { // a few bright ones with a cross
                bl(s, x - 1, y, c, a / 3);
                bl(s, x + 1, y, c, a / 3);
                bl(s, x, y - 1, c, a / 3);
                bl(s, x, y + 1, c, a / 3);
            }
        }
    }

    private static void layer(Gfx g, Sprite s, float camX, float p) {
        g.blit(s, (int) (-OFF - camX * p), 0);
    }

    // =================================================================== drawing
    void draw(Gfx g, float camX, float camY, int levelH, int frame, Battle b) {
        int W = g.w;
        for (int y = 0; y < g.h; y++) {
            int c = sky[Math.max(0, Math.min(H - 1, y))];
            int o = y * W;
            for (int x = 0; x < W; x++) g.px[o + x] = c;
        }
        switch (id) {
            case ETNA: drawEtna(g, camX, frame, b); break;
            case TURCHI: drawTurchi(g, camX, frame, b); break;
            case TEMPLI: drawTempli(g, camX, frame); break;
            case CERERE: drawCerere(g, camX, frame); break;
            default: drawFestino(g, camX, camY, levelH, frame); break;
        }
    }

    // =================================================================== ETNA
    static final int ETNA_X = 330, ETNA_TOP = 30;

    private static int etnaTop(int x) {
        int dx = x - ETNA_X, ax = Math.abs(dx);
        float top;
        if (ax < 9) top = ETNA_TOP + 4; // the crater
        else if (ax < 16) top = ETNA_TOP;
        else top = ETNA_TOP + 98 * (float) Math.pow((ax - 16) / 300f, 0.78);
        top -= 7 * Math.max(0, 1 - ((dx + 120) / 16f) * ((dx + 120) / 16f)); // secondary cones on the flanks
        top -= 9 * Math.max(0, 1 - ((dx - 150) / 22f) * ((dx - 150) / 22f));
        top += (fbm(x * 0.05f, 0, 3) - 0.5f) * 4;
        return (int) Math.min(140, top);
    }

    private void buildEtna() {
        skyStops(new int[]{0, 60, 100, 128, 224}, new int[]{0xFF06030C, 0xFF160818, 0xFF3C0E18, 0xFF6E1C16, 0xFF2A0A0A});
        stars(back, 110, 80, 5, false);
        // the volcano
        for (int x = 0; x < LW; x++) {
            int top = etnaTop(x);
            for (int y = Math.max(0, top); y < H; y++) {
                float k = Math.min(1, (y - ETNA_TOP) / 110f);
                int c = Gfx.mix(0xFF34161E, 0xFF120910, k);
                float n = fbm(x * 0.09f, y * 0.12f, 11);
                if (n > 0.62f) c = Gfx.shade(c, 1.25f);
                else if (n < 0.36f) c = Gfx.shade(c, 0.8f);
                if (y < top + 2) c = Gfx.mix(c, 0xFF6A2A26, 0.5f); // rim lit by the fire
                back.set(x, y, c);
            }
        }
        // gullies down the slopes
        for (int k = 0; k < 14; k++) {
            int sx = ETNA_X - 150 + k * 22;
            float x = sx;
            for (int y = etnaTop(sx) + 3; y < 132; y++) {
                x += (sx < ETNA_X ? -0.9f : 0.9f) + (rnd(k, y, 7) - 0.5f) * 0.8f;
                if (y > etnaTop((int) x) + 1) bl(back, (int) x, y, 0xFF0A0408, 110);
            }
        }
        // lava rivers from the crater
        int[] starts = {-8, -3, 4, 10, -12};
        int[] ends = {118, 86, 112, 70, 98};
        for (int r = 0; r < starts.length; r++) {
            float x = ETNA_X + starts[r];
            int dir = starts[r] < 0 ? -1 : 1;
            for (int y = ETNA_TOP + 2; y < ends[r]; y++) {
                float k = (y - ETNA_TOP) / 90f;
                x += dir * (0.5f + 2.0f * k) * 0.55f + (float) StrictMath.sin(y * 0.21 + r * 2) * 0.45f;
                int xi = (int) x;
                if (y < etnaTop(xi)) continue;
                int core = Gfx.mix(0xFFFFD050, 0xFFE0481A, Math.min(1, k * 1.3f));
                back.set(xi, y, core);
                if (k > 0.3f) back.set(xi + dir, y, Gfx.mix(core, 0xFF8A1E10, 0.5f));
                bl(back, xi - dir, y, 0xFF8A1E10, 180);
                bl(back, xi - 2 * dir, y, 0xFFFF5A1A, 40);
                bl(back, xi + 2 * dir, y, 0xFFFF5A1A, 40);
            }
        }
        // Catania and the villages at the foot of the volcano, the sea on the right
        for (int k = 0; k < 260; k++) {
            int x = hash(k, 9, 13) % LW;
            if (x < 0) x += LW;
            int y = 124 + (int) (rnd(k, 10, 13) * 14 * rnd(k, 11, 13));
            if (x > 470) y = Math.min(y, 128);
            bl(back, x, y, rnd(k, 12, 13) < 0.5f ? 0xFFFFD27A : 0xFFFFA048, 200);
        }
        for (int y = 130; y < H; y++)
            for (int x = 480 + (int) ((y - 130) * 0.6f); x < LW; x++) {
                int c = Gfx.mix(0xFF1A0A16, 0xFF0C060C, (y - 130) / 94f);
                if ((hash(x / 6, y, 17) & 7) == 0) c = 0xFF2E1420;
                back.set(x, y, c);
            }
        for (int y = 132; y < 200; y += 2) // the volcano mirrored in the sea
            for (int k = 0; k < 6; k++) {
                int x = 500 + (hash(y, k, 19) & 127);
                if (x < LW) bl(back, x, y, 0xFFFF6A2A, 40 + (hash(k, y, 21) & 40));
            }
        // the lava field in the middle distance, with broom bushes in bloom
        for (int x = 0; x < LW; x++) {
            int top = 150 + (int) ((fbm(x * 0.03f, 1, 23) - 0.5f) * 22);
            for (int y = top; y < H; y++) {
                int c = y < top + 1 ? 0xFF3A2026 : Gfx.mix(0xFF140A10, 0xFF0A0508, (y - top) / 60f);
                mid.set(x, y, c);
            }
            if (fbm(x * 0.08f, 5, 29) > 0.7f) mid.set(x, top + 6 + (hash(x, 0, 31) & 7), 0xFFFF6A1A);
        }
        for (int k = 0; k < 26; k++) { // glowing cracks
            float x = (hash(k, 1, 37) & 1023) % LW, y = 160 + (hash(k, 2, 37) & 31);
            for (int s = 0; s < 18; s++) {
                x += rnd(k, s, 39) * 2 - 0.6f;
                y += rnd(k, s, 41) * 1.4f - 0.7f;
                if (mid.get((int) x, (int) y) != 0) mid.set((int) x, (int) y, s % 5 == 0 ? 0xFFFFB040 : 0xFFE0501A);
            }
        }
        for (int k = 0; k < 22; k++) { // ginestra
            int x = (hash(k, 3, 43) & 1023) % LW, base = 150 + (int) ((fbm(x * 0.03f, 1, 23) - 0.5f) * 22) + 1;
            for (int y = -5; y <= 0; y++)
                for (int dx = -4; dx <= 4; dx++) if (dx * dx + y * y * 3 < 20) mid.set(x + dx, base + y, 0xFF1E2416);
            for (int f = 0; f < 6; f++) mid.set(x - 3 + (hash(k, f, 47) % 7 + 7) % 7, base - 4 + (hash(f, k, 49) & 3), 0xFFE8C020);
        }
        // foreground: black boulders and a river of lava at the bottom
        for (int x = 0; x < LW; x++) {
            int top = 192 + (int) ((fbm(x * 0.045f, 7, 53) - 0.5f) * 26);
            for (int y = top; y < H; y++) near.set(x, y, y == top ? 0xFF3A262C : 0xFF0C0608);
        }
        for (int y = 208; y < H; y++)
            for (int x = 0; x < LW; x++) {
                if (near.get(x, y) == 0) continue;
                float n = fbm(x * 0.06f, y * 0.25f, 59);
                if (n > 0.55f) near.set(x, y, n > 0.68f ? 0xFFFFC050 : n > 0.6f ? 0xFFFF7A2A : 0xFFB0301A);
            }
    }

    private void drawEtna(Gfx g, float camX, int frame, Battle b) {
        int W = g.w;
        boolean erupting = b != null && b.hazardT > 0;
        int flash = b != null ? b.flashT : 0;
        int cx = (int) (ETNA_X - OFF - camX * 0.12f);
        // the glow of the crater on the clouds of ash
        int fl = (int) (StrictMath.sin(frame * 0.21) * 4 + StrictMath.sin(frame * 0.07) * 3);
        g.circle(cx, ETNA_TOP + 2, 70 + fl, 0xFFFF3A12, erupting ? 40 : 22);
        g.circle(cx, ETNA_TOP + 2, 40 + fl / 2, 0xFFFF5A1A, erupting ? 60 : 34);
        g.circle(cx, ETNA_TOP + 2, 18, 0xFFFFA040, erupting ? 90 : 50);
        layer(g, back, camX, 0.12f);
        // ash plume, drifting towards the sea
        for (int k = 0; k < 14; k++) {
            float age = (frame * 0.25f + k * 23) % 320;
            int px = (int) (cx + age * 0.42f + StrictMath.sin(k * 1.7 + age * 0.02) * 7);
            int py = (int) (ETNA_TOP - 4 - age * 0.26f);
            int r = 5 + (int) (age * 0.07f);
            int a = (int) (170 * (1 - age / 320));
            g.circle(px, py, r, 0xFF2A1A22, a);
            g.circle(px - 1, py + r / 2, r / 2, 0xFF8A2A1A, a / 3);
        }
        // lava fountain
        int n = erupting ? 70 : 36;
        for (int k = 0; k < n; k++) {
            int per = 60 + (k % 3) * 9;
            int tt = (frame + k * 13) % per;
            float v0 = (1.3f + rnd(k, 1, 61) * 1.4f) * (erupting ? 1.7f : 1f);
            float vx = (rnd(k, 2, 61) - 0.5f) * (erupting ? 2.2f : 1.3f);
            float x = cx + vx * tt, y = ETNA_TOP + 1 - (v0 * tt - 0.045f * tt * tt);
            if (y > ETNA_TOP + 3) continue;
            int c = tt < per / 3 ? 0xFFFFF0A0 : tt < per * 2 / 3 ? 0xFFFFB040 : 0xFFE0481A;
            g.pset((int) x, (int) y, c);
            if (erupting && k % 2 == 0) g.psetA((int) x, (int) y + 1, 0xFFFF6A1A, 160);
        }
        layer(g, mid, camX, 0.3f);
        layer(g, near, camX, 0.55f);
        // the lava river moving
        for (int k = 0; k < 40; k++) {
            int x = (int) ((k * 53 + frame * (0.3f + (k % 3) * 0.15f) - camX * 0.55f) % (W + 20));
            if (x < 0) x += W + 20;
            int y = 210 + (k * 7) % 13;
            g.fillA(x - 10, y, 3 + k % 4, 1, 0xFFFFE080, 150);
        }
        // embers rising, ash falling
        for (int k = 0; k < 34; k++) {
            float life = (frame * (0.5f + (k % 4) * 0.15f) + k * 37) % (H + 30);
            int x = (int) (((k * 67) % W) + StrictMath.sin(frame * 0.02 + k) * 14);
            int y = (int) (H + 10 - life);
            g.psetA(x, y, k % 3 == 0 ? 0xFFFFE070 : 0xFFFF7A2A, (int) (230 * (1 - life / (H + 30))));
        }
        for (int k = 0; k < 18; k++) {
            int x = (int) ((k * 89 + frame * 0.2f) % W), y = (int) ((k * 41 + frame * 0.35f) % H);
            g.psetA(x, y, 0xFF8A7A80, 120);
        }
        if (flash > 0) g.fillA(0, 0, W, g.h, 0xFFFF6A2A, Math.min(110, flash * 5));
    }

    // =================================================================== SCALA DEI TURCHI
    static final int TURCHI_HOR = 122, SUN_X = 470;

    private static int cliffTop(int x) {
        int seg = x / 22;
        float frac = (x % 22) / 22f;
        float base = 58 + (float) Math.pow(Math.min(1, seg * 22 / 330f), 1.3) * 66;
        float next = 58 + (float) Math.pow(Math.min(1, (seg + 1) * 22 / 330f), 1.3) * 66;
        float t = frac < 0.55f ? 0 : (frac - 0.55f) / 0.45f;
        t = t * t * (3 - 2 * t);
        return (int) (base + (next - base) * t + (fbm(x * 0.2f, 2, 71) - 0.5f) * 2);
    }

    private void buildTurchi() {
        skyStops(new int[]{0, 40, 75, 100, 122, 224}, new int[]{0xFF2C3880, 0xFF6A4E9E, 0xFFD8708C, 0xFFFFA068, 0xFFFFD890, 0xFFFFD890});
        // long thin clouds lit by the sunset
        for (int k = 0; k < 7; k++) {
            int cx = (hash(k, 1, 73) & 1023) % LW, cy = 28 + (hash(k, 2, 73) & 63);
            int len = 50 + (hash(k, 3, 73) & 63), th = 2 + (hash(k, 4, 73) & 3);
            for (int x = -len; x <= len; x++) {
                float e = 1 - Math.abs(x) / (float) len;
                int hh = Math.max(1, (int) (th * e * 1.6f));
                for (int y = 0; y < hh; y++) bl(back, cx + x, cy + y, y == hh - 1 ? 0xFFFFC8A0 : 0xFFE89AAA, (int) (200 * Math.min(1, e * 2)));
            }
        }
        // distant headland
        for (int x = 500; x < LW; x++) {
            int top = 112 + (int) ((fbm(x * 0.04f, 3, 79) - 0.3f) * 12) + Math.max(0, 540 - x) / 6;
            for (int y = top; y < TURCHI_HOR; y++) back.set(x, y, Gfx.mix(0xFF9A6A98, 0xFFB88AA0, (y - top) / 12f));
        }
        // the sea
        for (int y = TURCHI_HOR; y < H; y++) {
            float k = (y - TURCHI_HOR) / (float) (H - TURCHI_HOR);
            int c = k < 0.2f ? Gfx.mix(0xFFC89AB0, 0xFF5AA8C8, k / 0.2f) : k < 0.6f ? Gfx.mix(0xFF5AA8C8, 0xFF2AB8C0, (k - 0.2f) / 0.4f)
                    : Gfx.mix(0xFF2AB8C0, 0xFF1A86A6, (k - 0.6f) / 0.4f);
            for (int x = 0; x < LW; x++) {
                int cc = c;
                float n = vnoise(x * 0.08f, y * 0.9f, 83);
                if (n > 0.72f) cc = Gfx.shade(c, 1.12f);
                else if (n < 0.22f) cc = Gfx.shade(c, 0.9f);
                back.set(x, y, cc);
            }
        }
        // the path of the sun on the water
        for (int y = TURCHI_HOR + 1; y < 210; y++) {
            int hw = 3 + (y - TURCHI_HOR) / 4;
            for (int x = -hw; x <= hw; x++)
                if ((hash(x / 3, y, 89) & 3) == 0) bl(back, SUN_X + x, y, 0xFFFFE6A8, (int) (200 * (1 - Math.abs(x) / (float) (hw + 1))));
        }
        // the white cliff, in steps
        for (int x = 0; x < 345; x++) {
            int top = cliffTop(x);
            int foot = TURCHI_HOR + 6 + (x > 300 ? (x - 300) / 6 : 0);
            for (int y = top; y < foot; y++) {
                int c = 0xFFFFF4EA;
                int depth = y - top;
                if (depth < 2) c = 0xFFFFFCF6;
                else if (cliffTop(x - 3) > top + 2 && depth > 3) c = 0xFFE8CCC4; // under the lip of a step: shade
                if (((y + (int) (StrictMath.sin(x * 0.1) * 2)) % 5) == 0) c = Gfx.shade(c, 0.94f); // strata
                if (fbm(x * 0.15f, y * 0.05f, 97) > 0.66f) c = Gfx.mix(c, 0xFFE8B8A8, 0.4f); // sunset glow on the grooves
                if (x > 250) c = Gfx.mix(c, 0xFFFFD8B8, 0.35f); // warmer towards the sun
                back.set(x, y, c);
            }
            if (x < 150) { // the macchia on top
                int vh = 2 + (int) (fbm(x * 0.12f, 1, 101) * 5);
                for (int y = top - vh; y < top + 1; y++) back.set(x, y, y == top - vh ? 0xFF5A7A44 : 0xFF3A5A30);
            }
        }
        for (int x = 0; x < 360; x++) { // beach and foam at the waterline
            int y0 = TURCHI_HOR + 4 + (x > 300 ? (x - 300) / 6 : 0);
            for (int y = y0; y < y0 + 4; y++) back.set(x, y, 0xFFEAC898);
            if ((hash(x / 4, 1, 103) & 1) == 0) back.set(x, y0 + 4, 0xFFFFFFFF);
        }
        // rocks in the water (mid)
        int[][] rk = {{90, 168, 18, 9}, {600, 150, 14, 7}, {380, 190, 10, 5}};
        for (int[] r : rk) {
            ellipse(mid, r[0], r[1], r[2], r[3], 0xFFF2E4D8);
            ellipse(mid, r[0] + 3, r[1] + 2, r[2] - 3, r[3] - 3, 0xFFD8C2B4);
            for (int x = -r[2] - 3; x <= r[2] + 3; x += 2) mid.set(r[0] + x, r[1] + r[3] - 1, 0xFFFFFFFF);
        }
        // foreground boulders of marl at the corners
        for (int x = 0; x < LW; x++) {
            float e = x < 150 ? (150 - x) / 150f : x > 500 ? (x - 500) / 140f : 0;
            if (e <= 0) continue;
            int top = H - (int) (e * 46) - (int) (fbm(x * 0.1f, 4, 107) * 8);
            for (int y = top; y < H; y++) {
                int c = y == top ? 0xFFFFFFFF : Gfx.mix(0xFFF8ECE2, 0xFFD2B8AC, (y - top) / 40f);
                if ((y + x / 9) % 6 == 0) c = Gfx.shade(c, 0.95f);
                near.set(x, y, c);
            }
        }
    }

    private void drawTurchi(Gfx g, float camX, int frame, Battle b) {
        int W = g.w;
        int sx = (int) (SUN_X - OFF - camX * 0.12f), sy = 110;
        g.circle(sx, sy, 42, 0xFFFFC070, 40);
        g.circle(sx, sy, 28, 0xFFFFD890, 70);
        g.circle(sx, sy, 17, 0xFFFFE0A0, 255);
        g.circle(sx - 2, sy - 2, 12, 0xFFFFF4D0, 255);
        layer(g, back, camX, 0.12f);
        // glitter on the sun path
        for (int k = 0; k < 40; k++) {
            int y = TURCHI_HOR + 2 + (hash(k, frame / 6, 109) & 63);
            int hw = 3 + (y - TURCHI_HOR) / 4;
            int x = sx + (hash(k, frame / 6, 113) % (hw + 1));
            g.fillA(x, y, 2, 1, 0xFFFFFFF0, 220);
        }
        layer(g, mid, camX, 0.3f);
        // little waves below the arena
        for (int k = 0; k < 26; k++) {
            int y = 150 + (k * 29) % 74;
            int x = (int) ((k * 71 + frame * (0.15f + (k % 3) * 0.1f) - camX * 0.4f) % (W + 30));
            if (x < 0) x += W + 30;
            int len = 4 + k % 5;
            g.fillA(x - 15, y, len, 1, 0xFFFFFFFF, 120 + (int) (StrictMath.sin(frame * 0.05 + k) * 60));
        }
        layer(g, near, camX, 0.55f);
        // seagulls
        for (int k = 0; k < 4; k++) {
            int x = (int) ((k * 173 + frame * (0.25f + k * 0.05f)) % (W + 40)) - 20;
            int y = 36 + k * 13 + (int) (StrictMath.sin(frame * 0.04 + k) * 5);
            boolean up = ((frame / 12) + k) % 2 == 0;
            int c = 0xFF3A2A40;
            g.pset(x, y, c);
            g.pset(x - 1, y - (up ? 1 : 0), c);
            g.pset(x + 1, y - (up ? 1 : 0), c);
            g.pset(x - 2, y - (up ? 2 : 0), c);
            g.pset(x + 2, y - (up ? 2 : 0), c);
        }
        // scirocco: sand and spray flying across
        if (b != null && b.windT > 0) {
            int dir = b.windDir;
            float k0 = Math.min(1, Math.min(b.windT, Battle.GUST - b.windT) / 30f);
            g.fillA(0, 0, W, g.h, 0xFFE8B070, (int) (45 * k0)); // the air turns hazy and warm
            for (int k = 0; k < 70; k++) {
                int len = 10 + (k * 7) % 22;
                int y = (k * 37 + (k % 5) * 11) % g.h;
                int x = (int) ((k * 97 + frame * (7 + k % 5) * dir) % (W + 60));
                if (x < 0) x += W + 60;
                int c = k % 3 == 0 ? 0xFFFFFFFF : k % 3 == 1 ? 0xFFC89A5A : 0xFFE8C890;
                g.fillA(x - 30, y, len, k % 4 == 0 ? 2 : 1, c, (int) (215 * k0));
                g.fillA(x - 30 - dir * 6, y, 4, 1, c, (int) (90 * k0));
            }
        }
    }

    // =================================================================== VALLE DEI TEMPLI
    private static int ridge(int x) {
        return 104 + (int) ((fbm(x * 0.012f, 1, 121) - 0.5f) * 16) + (int) (Math.max(0, 260 - x) * 0.04f);
    }

    private void temple(Sprite s, int x0, int base, float sc, boolean ruined, int bright) {
        int hi = Gfx.shade(0xFFFFE2A0, bright / 255f), md = Gfx.shade(0xFFF0B460, bright / 255f), sh = Gfx.shade(0xFFB0702E, bright / 255f),
                dk = Gfx.shade(0xFF5A3418, bright / 255f);
        int cols = 6, cw = Math.max(3, (int) (9 * sc)), gap = Math.max(2, (int) (8 * sc));
        int width = cols * cw + (cols - 1) * gap;
        int steps = Math.max(3, (int) (6 * sc)), colH = (int) (27 * sc), ent = Math.max(4, (int) (8 * sc)), ped = Math.max(4, (int) (10 * sc));
        // glow around
        glow(s, x0 + width / 2, base - colH / 2, (int) (width * 0.9f), 0xFFFFC870, ruined ? 30 : 60);
        // stylobate
        for (int k = 0; k < steps; k++) box(s, x0 - steps + k, base - k - 1, width + 2 * (steps - k), 1, k % 2 == 0 ? md : hi);
        int top = base - steps - colH;
        // cella in shadow behind the columns
        box(s, x0 + 2, top, width - 4, colH, dk);
        for (int c = 0; c < cols; c++) {
            if (ruined && (c == 1 || c == 4)) continue;
            int cx = x0 + c * (cw + gap);
            int h = ruined && c == 5 ? colH * 2 / 3 : colH;
            for (int y = base - steps - h; y < base - steps; y++)
                for (int x = 0; x < cw; x++) s.set(cx + x, y, x < cw / 4 ? hi : x >= cw - cw / 4 ? sh : (x % 2 == 0 ? md : Gfx.mix(md, hi, 0.4f)));
            box(s, cx - 1, top, cw + 2, 2, hi); // capital
        }
        if (ruined) {
            box(s, x0 - 1, top - ent, width * 2 / 3, ent, md);
            box(s, x0 - 1, top - ent, width * 2 / 3, 1, hi);
            return;
        }
        // entablature with triglyphs
        box(s, x0 - 2, top - ent, width + 4, ent, md);
        box(s, x0 - 2, top - ent, width + 4, 1, hi);
        box(s, x0 - 2, top - 1, width + 4, 1, sh);
        for (int x = x0; x < x0 + width; x += Math.max(3, (int) (6 * sc))) box(s, x, top - ent + 2, 1, ent - 4, sh);
        // pediment
        int pb = top - ent;
        for (int y = 0; y < ped; y++) {
            int hw = (width / 2 + 3) * (y + 1) / ped;
            for (int x = -hw; x <= hw; x++) s.set(x0 + width / 2 + x, pb - ped + y, Math.abs(x) >= hw - 1 ? hi : y > 1 ? sh : md);
        }
    }

    private void buildTempli() {
        skyStops(new int[]{0, 70, 112, 124, 224}, new int[]{0xFF040820, 0xFF0C1646, 0xFF22326C, 0xFF3A4A80, 0xFF10183A});
        // the Milky Way
        for (int x = 0; x < LW; x++)
            for (int y = 0; y < 110; y++) {
                float d = Math.abs(y - (100 - x * 0.16f)) / 26f;
                if (d >= 1) continue;
                float n = fbm(x * 0.05f, y * 0.05f, 127);
                int a = (int) ((1 - d) * (1 - d) * 70 * n);
                if (a > 4) bl(back, x, y, n > 0.6f ? 0xFF7A8AC8 : 0xFF3A4A8A, a);
                if (rnd(x, y, 131) < 0.04f * (1 - d)) bl(back, x, y, 0xFFE0E8FF, 120 + (hash(x, y, 137) & 120));
            }
        stars(back, 230, 112, 139, true);
        // full moon
        int mx = 150, my = 44;
        glow(back, mx, my, 46, 0xFF8A9AD8, 70);
        disc(back, mx, my, 13, 0xFFF6F2DE);
        for (int k = 0; k < 7; k++) { // maria
            int ex = mx - 8 + (hash(k, 1, 149) & 15), ey = my - 7 + (hash(k, 2, 149) & 15), r = 1 + (hash(k, 3, 149) & 3);
            for (int y = -r; y <= r; y++)
                for (int x = -r; x <= r; x++)
                    if (x * x + y * y <= r * r && (ex + x - mx) * (ex + x - mx) + (ey + y - my) * (ey + y - my) <= 150) back.set(ex + x, ey + y, 0xFFDCD6C0);
        }
        // the sea at the horizon with the moon on it
        for (int y = 112; y < 126; y++)
            for (int x = 0; x < LW; x++) back.set(x, y, Gfx.mix(0xFF1E2A5A, 0xFF16204A, (y - 112) / 14f));
        for (int y = 113; y < 126; y++)
            for (int x = -6; x <= 6; x++) if ((hash(x, y, 151) & 1) == 0) bl(back, mx + x, y, 0xFFC8D0F0, 140 - Math.abs(x) * 18);
        // the ridge with the temples
        for (int x = 0; x < LW; x++)
            for (int y = ridge(x); y < H; y++) back.set(x, y, y == ridge(x) ? 0xFF2A3260 : 0xFF101634);
        temple(back, 60, ridge(90) + 1, 0.55f, true, 200); // Temple of Juno, in ruins
        temple(back, 345, ridge(390) + 2, 1f, false, 255); // Temple of Concordia
        // hills with almond trees in bloom and olive trees
        for (int x = 0; x < LW; x++) {
            int top = 146 + (int) ((fbm(x * 0.02f, 2, 157) - 0.5f) * 30);
            for (int y = top; y < H; y++) mid.set(x, y, y == top ? 0xFF1C2448 : 0xFF0A0F28);
        }
        for (int k = 0; k < 16; k++) {
            int x = (hash(k, 1, 163) & 1023) % LW, base = 146 + (int) ((fbm(x * 0.02f, 2, 157) - 0.5f) * 30) + 2;
            boolean almond = k % 3 != 0;
            line(mid, x, base, x - 2, base - 9, 0xFF1A1420);
            line(mid, x, base - 5, x + 4, base - 11, 0xFF1A1420);
            for (int f = 0; f < (almond ? 46 : 30); f++) {
                int dx = (int) ((rnd(k, f, 167) - 0.5f) * 22), dy = (int) ((rnd(f, k, 169) - 0.5f) * 12);
                if (dx * dx + dy * dy * 3 > 130) continue;
                int c = almond ? (rnd(k, f + 99, 171) < 0.5f ? 0xFFF4D4E2 : 0xFFE0A8C4) : (rnd(k, f, 173) < 0.5f ? 0xFF2A3A44 : 0xFF1E2C36);
                mid.set(x + dx, base - 13 + dy, c);
                if (!almond) mid.set(x + dx + 1, base - 13 + dy, c);
            }
        }
        // foreground: fallen column drums and agaves
        for (int x = 0; x < LW; x++) {
            int top = 194 + (int) ((fbm(x * 0.03f, 5, 179) - 0.5f) * 20);
            for (int y = top; y < H; y++) near.set(x, y, 0xFF070A1A);
        }
        int[][] drums = {{60, 192, 11}, {84, 196, 9}, {560, 190, 12}};
        for (int[] d : drums) {
            box(near, d[0] - d[2], d[1] - d[2], d[2] * 2, d[2] * 2, 0xFF2A2C44);
            for (int y = -d[2]; y < d[2]; y += 3) box(near, d[0] - d[2], d[1] + y, d[2] * 2, 1, 0xFF3A3C58);
            ellipse(near, d[0] + d[2], d[1], 4, d[2], 0xFF5A5C7C);
            ellipse(near, d[0] + d[2], d[1], 2, d[2] - 2, 0xFF4A4C68);
        }
        for (int k = 0; k < 7; k++) {
            int x = 120 + k * 70 + (hash(k, 1, 181) & 31), base = 200 + (hash(k, 2, 181) & 7);
            for (int l = -4; l <= 4; l++) line(near, x, base, x + l * 3, base - 10 + Math.abs(l) * 2, 0xFF0E1426);
        }
    }

    private void drawTempli(Gfx g, float camX, int frame) {
        int W = g.w;
        layer(g, back, camX, 0.12f);
        // twinkling stars
        for (int k = 0; k < 40; k++) {
            if ((frame / 9 + k) % 6 != 0) continue;
            int x = (hash(k, 7, 191) & 1023) % W, y = (hash(k, 8, 191) & 127) % 100;
            g.pset(x, y, 0xFFFFFFFF);
            g.psetA(x - 1, y, 0xFFFFFFFF, 90);
            g.psetA(x + 1, y, 0xFFFFFFFF, 90);
        }
        // a shooting star now and then
        int st = frame % 520;
        if (st < 26) {
            int x0 = (hash(frame / 520, 1, 193) & 255) + 60, y0 = 12 + (hash(frame / 520, 2, 193) & 31);
            for (int k = 0; k < 12; k++) g.psetA(x0 + st * 5 - k * 2, y0 + st * 2 - k, 0xFFFFFFFF, 220 - k * 18);
        }
        layer(g, mid, camX, 0.3f);
        layer(g, near, camX, 0.55f);
        // fireflies
        for (int k = 0; k < 30; k++) {
            float x = ((k * 61) % (W + 40)) - 20 + (float) StrictMath.sin(frame * 0.011 * (1 + k % 3) + k) * 34;
            float y = 140 + (k * 13) % 76 + (float) StrictMath.sin(frame * 0.023 + k * 2) * 9;
            int a = (int) (127 + 127 * StrictMath.sin(frame * 0.09 + k * 1.3));
            if (a < 40) continue;
            g.circle((int) x, (int) y, 2, 0xFFD8FF6A, a / 4);
            g.psetA((int) x, (int) y, 0xFFF4FFB0, a);
        }
    }

    // =================================================================== CERERE
    private void buildCerere() {
        skyStops(new int[]{0, 120, 224}, new int[]{0xFF04020A, 0xFF0A0618, 0xFF0E0A1E});
        // nebulae
        for (int y = 0; y < 170; y++)
            for (int x = 0; x < LW; x++) {
                float n = fbm(x * 0.012f, y * 0.02f, 211);
                if (n < 0.52f) continue;
                float m = fbm(x * 0.02f + 5, y * 0.02f, 223);
                int a = (int) Math.min(150, (n - 0.52f) / 0.4f * 170);
                bl(back, x, y, Gfx.mix(0xFF7A1A7A, 0xFF2A4ABA, m), a);
            }
        // the Milky Way
        for (int x = 0; x < LW; x++)
            for (int y = 0; y < 180; y++) {
                float d = Math.abs(y - (30 + x * 0.17f)) / 24f;
                if (d >= 1) continue;
                float n = fbm(x * 0.06f, y * 0.06f, 227);
                bl(back, x, y, 0xFFB8B0E0, (int) ((1 - d) * 60 * n));
                if (rnd(x, y, 229) < 0.06f * (1 - d)) bl(back, x, y, 0xFFFFFFFF, 100 + (hash(x, y, 233) & 140));
            }
        stars(back, 320, 200, 239, true);
        // the Sun, far away
        int sx = 70, sy = 26;
        glow(back, sx, sy, 34, 0xFFFFE8B0, 120);
        for (int k = -34; k <= 34; k++) {
            bl(back, sx + k, sy, 0xFFFFF4D0, 200 - Math.abs(k) * 5);
            if (Math.abs(k) < 18) bl(back, sx, sy + k, 0xFFFFF4D0, 180 - Math.abs(k) * 9);
        }
        disc(back, sx, sy, 3, 0xFFFFFFFF);
        // the Earth, with Sicily lit by the Sun
        int ex = 520, ey = 54, er = 24;
        glow(back, ex, ey, er + 8, 0xFF6AB0FF, 90);
        for (int y = -er; y <= er; y++)
            for (int x = -er; x <= er; x++) {
                float d2 = x * x + y * y;
                if (d2 > er * er) continue;
                float nz = (float) Math.sqrt(er * er - d2) / er;
                float light = (-x * 0.75f - y * 0.35f) / er * 0.8f + nz * 0.55f; // the Sun is up on the left
                float land = fbm((x + 40) * 0.09f, (y + 40) * 0.09f, 241);
                float cloud = fbm((x + 10) * 0.12f, (y + 70) * 0.2f, 251);
                int c = land > 0.56f ? (land > 0.64f ? 0xFFB49A5E : 0xFF4E9A48) : Gfx.mix(0xFF1E4EB8, 0xFF2E6EE0, nz);
                if (cloud > 0.6f) c = Gfx.mix(c, 0xFFF4F8FF, Math.min(1, (cloud - 0.6f) * 4));
                c = Gfx.shade(c, Math.max(0.12f, Math.min(1.15f, light + 0.25f)));
                back.set(ex + x, ey + y, c);
            }
        // Sicily: a small triangle with Palermo shining
        int[][] sic = {{-9, -6}, {-8, -6}, {-7, -6}, {-6, -6}, {-5, -6}, {-4, -6}, {-8, -5}, {-7, -5}, {-6, -5}, {-5, -5}, {-4, -5},
                {-7, -4}, {-6, -4}, {-5, -4}, {-4, -4}, {-6, -3}, {-5, -3}};
        for (int[] p : sic) back.set(ex + p[0], ey + p[1], 0xFFD8B46A);
        back.set(ex - 8, ey - 7, 0xFFFFF4A0);
        // drifting asteroids (drawn every frame)
        rocks = new Sprite[5];
        for (int k = 0; k < rocks.length; k++) {
            int r = 4 + k * 3;
            Sprite s = new Sprite(r * 2 + 3, r * 2 + 3);
            for (int y = -r; y <= r; y++)
                for (int x = -r; x <= r; x++) {
                    float d = (float) Math.sqrt(x * x + y * y) / r;
                    float edge = 0.75f + fbm((float) Math.atan2(y, x) * 2 + k, k, 257) * 0.4f;
                    if (d > edge) continue;
                    float light = (-x - y) / (float) r * 0.4f + 0.6f;
                    int c = Gfx.shade(0xFF6A6470, Math.max(0.35f, Math.min(1.25f, light)));
                    if (fbm(x * 0.4f + k, y * 0.4f, 263) > 0.66f) c = Gfx.shade(c, 0.75f);
                    s.set(x + r + 1, y + r + 1, c);
                }
            rocks[k] = s.outlined(0xFF141018);
        }
        // the surface of Ceres, curving away
        for (int x = 0; x < LW; x++) {
            double dx = x - 320;
            int top = (int) (1100 - Math.sqrt(960.0 * 960.0 - dx * dx));
            for (int y = Math.max(0, top); y < H; y++) {
                float n = fbm(x * 0.05f, y * 0.12f, 269);
                int c = Gfx.mix(0xFF5E5864, 0xFF3A3640, Math.min(1, (y - top) / 70f));
                if (n > 0.62f) c = Gfx.shade(c, 1.15f);
                else if (n < 0.38f) c = Gfx.shade(c, 0.85f);
                if (y <= top + 1) c = 0xFF9A94AC; // the sharp horizon, no air
                near.set(x, y, c);
            }
        }
        int[][] craters = {{110, 196, 16}, {250, 168, 10}, {470, 176, 22}, {590, 204, 12}, {40, 214, 9}};
        for (int[] c : craters) {
            int rx = c[2], ry = Math.max(3, c[2] / 3);
            ellipse(near, c[0], c[1], rx, ry, 0xFF7A7488);
            ellipse(near, c[0], c[1] + 1, rx - 2, ry - 1, 0xFF34303C);
            ellipse(near, c[0] + 2, c[1] + 1, rx - 5, Math.max(1, ry - 2), 0xFF2A2632);
        }
        // the bright spots of Occator
        glow(near, 470, 177, 12, 0xFFBFF4FF, 160);
        disc(near, 468, 177, 2, 0xFFF0FCFF);
        near.set(474, 178, 0xFFE0F8FF);
        near.set(475, 178, 0xFFE0F8FF);
    }

    private void drawCerere(Gfx g, float camX, int frame) {
        int W = g.w;
        layer(g, back, camX, 0.08f);
        for (int k = 0; k < 50; k++) {
            if ((frame / 7 + k) % 5 != 0) continue;
            int x = (hash(k, 7, 271) & 1023) % W, y = (hash(k, 8, 271) & 255) % 170;
            g.pset(x, y, 0xFFFFFFFF);
        }
        // a comet crossing now and then
        int ct = frame % 700;
        if (ct < 160) {
            float x = W + 20 - ct * 3.4f, y = 20 + ct * 0.5f;
            for (int k = 0; k < 30; k++) g.psetA((int) (x + k * 2.6f), (int) (y - k * 0.4f), k < 3 ? 0xFFFFFFFF : 0xFF9AE0FF, 230 - k * 7);
            g.circle((int) x, (int) y, 2, 0xFFE0FAFF, 200);
        }
        // asteroids drifting slowly
        for (int k = 0; k < rocks.length; k++) {
            Sprite s = rocks[k];
            float p = 0.15f + k * 0.07f;
            int x = (int) (((k * 151 + frame * (0.06f + k * 0.015f)) % (W + 80)) - 40 - camX * p);
            int y = 70 + (k * 31) % 60 + (int) (StrictMath.sin(frame * 0.01 + k) * 4);
            g.blit(s, x, y, k % 2 == 0);
        }
        layer(g, near, camX, 0.5f);
        // dust floating in the low gravity
        for (int k = 0; k < 20; k++) {
            float x = (k * 83 + frame * 0.1f) % W, y = 120 + (k * 17) % 90 - (float) ((frame * 0.08 + k * 9) % 40);
            g.psetA((int) x, (int) y, 0xFFC8C4D8, 120);
        }
    }

    // =================================================================== FESTINO
    static final int FEST_HOR = 120;
    /** row of the deck of the carro in the arena (the statue stands on it) */
    static final int DECK_ROW = 10;

    private static int pellegrino(int x) {
        float t;
        if (x < 160) t = 44 - (float) StrictMath.sin(x / 160.0 * Math.PI) * 6;
        else if (x < 260) {
            float k = (x - 160) / 100f;
            t = 44 + k * k * 76;
        } else return FEST_HOR + 1;
        return (int) (t + (fbm(x * 0.06f, 1, 281) - 0.5f) * 5);
    }

    private void buildFestino() {
        skyStops(new int[]{0, 80, 112, 122, 224}, new int[]{0xFF06061C, 0xFF141236, 0xFF30204E, 0xFF4A2A50, 0xFF080616});
        stars(back, 60, 70, 283, false);
        // Monte Pellegrino with the sanctuary and the old road
        for (int x = 0; x < 270; x++) {
            int top = pellegrino(x);
            for (int y = top; y < FEST_HOR + 2; y++) back.set(x, y, y < top + 1 ? 0xFF34284E : Gfx.mix(0xFF1C1432, 0xFF120C24, (y - top) / 80f));
        }
        for (int k = 0; k < 7; k++) back.set(112 + (hash(k, 1, 293) & 7), 64 + (hash(k, 2, 293) & 3), 0xFFFFD890);
        for (int y = 70; y < 116; y += 3) back.set(130 + (int) (StrictMath.sin(y * 0.45) * 8) + (y - 70) / 3, y, 0xFFFFC870);
        // the city on the right: palazzi, the domes of the Cathedral and of the Teatro Massimo, palms on the seafront
        for (int x = 280; x < LW; x++) {
            int hgt = 6 + (int) (vnoise(x / 9f, 1, 307) * 22);
            for (int y = FEST_HOR - hgt; y < FEST_HOR + 1; y++) back.set(x, y, 0xFF120E26);
        }
        dome(back, 468, FEST_HOR - 24, 13, 18); // cathedral
        dome(back, 562, FEST_HOR - 18, 18, 8); // teatro massimo
        box(back, 440, FEST_HOR - 44, 5, 22, 0xFF120E26); // bell towers
        box(back, 498, FEST_HOR - 40, 5, 18, 0xFF120E26);
        for (int k = 0; k < 160; k++) { // windows
            int x = 282 + (hash(k, 1, 311) & 511) % 356, y = FEST_HOR - 3 - (hash(k, 2, 311) & 31);
            if (back.get(x, y) == 0xFF120E26 && back.get(x, y - 2) != 0) back.set(x, y, rnd(k, 3, 311) < 0.5f ? 0xFFFFC870 : 0xFFFFE8B0);
        }
        for (int k = 0; k < 9; k++) { // palms
            int x = 296 + k * 38, base = FEST_HOR + 1;
            line(back, x, base, x + 1, base - 16, 0xFF0C0A1C);
            for (int f = 0; f < 6; f++) {
                double a = Math.PI + f * Math.PI / 5;
                line(back, x + 1, base - 16, x + 1 + (int) (StrictMath.cos(a) * 7), base - 16 + (int) (StrictMath.sin(a) * 3) + (f == 0 || f == 5 ? 3 : 0), 0xFF0C0A1C);
            }
        }
        // the sea, with the lights mirrored in it
        for (int y = FEST_HOR + 2; y < H; y++)
            for (int x = 0; x < LW; x++) {
                int c = Gfx.mix(0xFF141030, 0xFF06040E, (y - FEST_HOR) / 104f);
                if ((hash(x / 7, y, 313) & 7) == 0) c = Gfx.shade(c, 1.4f);
                back.set(x, y, c);
            }
        for (int x = 280; x < LW; x += 2)
            for (int y = FEST_HOR + 3; y < FEST_HOR + 30; y++)
                if ((hash(x, y, 317) & 7) == 0) bl(back, x, y, 0xFFFFC870, 90 - (y - FEST_HOR) * 3);
        // luminarie: two lit gateways (bulbs drawn every frame)
        java.util.ArrayList<int[]> b = new java.util.ArrayList<>();
        int[] gx = {70, 570};
        for (int gi = 0; gi < 2; gi++) {
            int cx = gx[gi];
            for (int y = 70; y < 220; y += 5) {
                b.add(new int[]{cx - 50, y, 0});
                b.add(new int[]{cx + 50, y, 0});
            }
            for (int k = 0; k <= 24; k++) {
                double a = Math.PI + k * Math.PI / 24;
                b.add(new int[]{cx + (int) (StrictMath.cos(a) * 50), 70 + (int) (StrictMath.sin(a) * 36), 1});
                b.add(new int[]{cx + (int) (StrictMath.cos(a) * 36), 72 + (int) (StrictMath.sin(a) * 24), 2});
            }
            for (int k = 0; k < 12; k++) { // a rose window in the middle
                double a = k * Math.PI / 6;
                b.add(new int[]{cx + (int) (StrictMath.cos(a) * 12), 62 + (int) (StrictMath.sin(a) * 12), 3});
            }
        }
        bulbs = new int[b.size() * 3];
        for (int i = 0; i < b.size(); i++) System.arraycopy(b.get(i), 0, bulbs, i * 3, 3);
        // the crowd watching, with a few phones up
        for (int x = 0; x < LW; x++) {
            int top = 204 + (int) (StrictMath.abs(StrictMath.sin(x * 0.55)) * -6) + (hash(x / 7, 1, 331) & 3);
            for (int y = top; y < H; y++) near.set(x, y, 0xFF0A0818);
        }
        for (int k = 0; k < 10; k++) { // raised arms
            int x = 30 + k * 63 + (hash(k, 1, 337) & 15);
            line(near, x, 204, x + 2, 192, 0xFF0A0818);
        }
        // the statue of Santa Rosalia on the carro (drawn in the arena, behind the heroes)
        statue = new Sprite(44, 74);
        int robe = 0xFFF2E6C8, robeSh = 0xFFC4B08A, robeDk = 0xFFA08A64, gold = 0xFFE8B840, skin = 0xFFF0D2B0;
        for (int y = 26; y < 68; y++) { // the robe: shoulders, waist, then flaring with folds
            int hw = y < 30 ? 5 + (y - 26) : y < 42 ? 8 - (y - 30) / 6 : 6 + (y - 42) * 9 / 26;
            for (int x = -hw; x <= hw; x++) {
                int c = x > hw / 2 ? robeSh : robe;
                if (y > 44 && (x + 40) % 5 == 0) c = robeDk; // folds
                statue.set(22 + x, y, c);
            }
        }
        box(statue, 16, 41, 13, 2, gold); // girdle
        for (int k = 0; k < 9; k++) statue.set(16 + (k * 7) % 13, 48 + k * 2, 0xFFFF7A90); // roses on the robe
        ellipse(statue, 22, 20, 4, 5, skin); // head and hair
        for (int y = 15; y < 30; y++) {
            statue.set(17, y, 0xFF7A4A2A);
            statue.set(27, y, 0xFF7A4A2A);
        }
        for (int x = 18; x <= 26; x++) statue.set(x, 15, 0xFF7A4A2A);
        statue.set(20, 20, 0xFF4A2A1A);
        statue.set(24, 20, 0xFF4A2A1A);
        for (int x = -5; x <= 5; x++) statue.set(22 + x, 13 - (Math.abs(x) % 3 == 0 ? 1 : 0), 0xFFFF5A7A); // crown of roses
        line(statue, 16, 30, 7, 20, robe); // arms raised, blessing the city
        line(statue, 16, 31, 7, 21, robeSh);
        line(statue, 28, 30, 37, 20, robe);
        line(statue, 28, 31, 37, 21, robeSh);
        disc(statue, 7, 19, 1, skin);
        disc(statue, 37, 19, 1, skin);
        for (int k = 0; k < 24; k++) { // halo of light
            double a = k * Math.PI * 2 / 24;
            statue.set(22 + (int) Math.round(StrictMath.cos(a) * 10), 19 + (int) Math.round(StrictMath.sin(a) * 10), gold);
        }
        box(statue, 8, 68, 28, 3, gold); // pedestal with garlands
        box(statue, 10, 71, 24, 3, 0xFFA8761E);
        for (int x = 9; x < 36; x += 4) statue.set(x, 69, 0xFFFF5A7A);
        statue = statue.outlined(0xFF3A1A10);
    }

    private static void dome(Sprite s, int cx, int base, int r, int drum) {
        box(s, cx - r, base, r * 2, drum, 0xFF120E26);
        for (int y = -r; y <= 0; y++)
            for (int x = -r; x <= r; x++) if (x * x + y * y <= r * r) s.set(cx + x, base + y, 0xFF161030);
        box(s, cx - 1, base - r - 6, 3, 6, 0xFF120E26);
        s.set(cx, base - r - 7, 0xFFFFE070);
        for (int x = -r + 2; x < r; x += 4) s.set(cx + x, base + drum / 2, 0xFFFFC870);
    }

    private static final int[] FW_COL = {0xFFFF5A6A, 0xFFFFE070, 0xFF7AE0FF, 0xFF9AFF7A, 0xFFE08AFF, 0xFFFFFFFF};

    private void drawFestino(Gfx g, float camX, float camY, int levelH, int frame) {
        int W = g.w;
        // fireworks (behind the mountain and the city)
        for (int k = 0; k < 5; k++) {
            int per = 150 + k * 23;
            int cyc = (frame + k * 61) / per, tt = (frame + k * 61) % per;
            int bx = 50 + (hash(k, cyc, 347) & 1023) % Math.max(1, W - 100), by = 24 + (hash(k, cyc, 349) & 63);
            int col = FW_COL[(hash(k, cyc, 353) & 1023) % FW_COL.length], col2 = FW_COL[(k + cyc) % FW_COL.length];
            if (tt < 30) { // the rocket going up
                int y = FEST_HOR + 10 - (FEST_HOR + 10 - by) * tt / 30;
                for (int q = 0; q < 5; q++) g.psetA(bx, y + q * 2, 0xFFFFE0A0, 220 - q * 40);
                continue;
            }
            int e = tt - 30;
            if (e > 80) continue;
            float fade = 1 - e / 80f;
            if (e < 6) g.circle(bx, by, 8 + e * 2, 0xFFFFFFFF, (int) (120 * (1 - e / 6f)));
            for (int p = 0; p < 30; p++) {
                double a = p * Math.PI * 2 / 30 + k;
                float v = 1.0f + rnd(p, cyc, 359) * 0.6f;
                float x = bx + (float) StrictMath.cos(a) * v * e * 0.9f, y = by + (float) StrictMath.sin(a) * v * e * 0.9f + 0.012f * e * e;
                int c = p % 2 == 0 ? col : col2;
                g.psetA((int) x, (int) y, c, (int) (255 * fade));
                if (e < 40) g.psetA((int) (x - StrictMath.cos(a) * 2), (int) (y - StrictMath.sin(a) * 2), c, (int) (110 * fade));
            }
            // mirrored in the sea
            for (int y = FEST_HOR + 4; y < FEST_HOR + 60; y += 2) g.psetA(bx + (int) (StrictMath.sin(y * 0.5 + frame * 0.2) * 3), y, col, (int) (90 * fade * (1 - (y - FEST_HOR) / 60f)));
        }
        layer(g, back, camX, 0.12f);
        // the saint on her carro, in the middle of the arena
        int sx = Math.round(240 - camX - statue.w / 2f), sy = Math.round(DECK_ROW * Level.T - camY) - statue.h + 2;
        g.circle(sx + statue.w / 2, sy + 22, 18 + (int) (StrictMath.sin(frame * 0.05) * 2), 0xFFFFE8A0, 50);
        g.blit(statue, sx, sy, false, 235, 0);
        // luminarie
        int[] cols = {0xFFFFF0B0, 0xFFFF7A5A, 0xFF8AE0FF, 0xFFFFD040};
        for (int i = 0; i < bulbs.length; i += 3) {
            int x = (int) (bulbs[i] - OFF - camX * 0.3f), y = bulbs[i + 1], kind = bulbs[i + 2];
            if (x < -2 || x > W + 2) continue;
            boolean on = ((i / 3 + frame / 6) % 4) != 0;
            int c = cols[(kind + i / 9) % cols.length];
            g.psetA(x, y, c, on ? 255 : 110);
            if (on) {
                g.psetA(x - 1, y, c, 70);
                g.psetA(x + 1, y, c, 70);
                g.psetA(x, y - 1, c, 70);
                g.psetA(x, y + 1, c, 70);
            }
        }
        layer(g, near, camX, 0.55f);
        for (int k = 0; k < 14; k++) { // phones in the crowd
            if ((frame / 11 + k) % 3 == 0) continue;
            int x = (int) ((k * 47 + 13) % (W + 10) - camX * 0.1f), y = 200 + (k * 5) % 10;
            g.fill(x, y, 2, 3, 0xFFCFE8FF);
        }
    }
}
