package it.pixelquest.core;

/**
 * Backgrounds of the special world (stage = level position 0..5):
 * <ul>
 * <li>0 the walls of Trapani on the sea (Mura di Tramontana), the old town with its domes and bell towers, the Egadi
 * islands on the horizon;</li>
 * <li>1 the cable car up to Erice, in the golden afternoon: Monte Erice with the medieval town and the castle on top,
 * the red cabins going up and down;</li>
 * <li>2 the Torre di Ligny at the tip of the town, at sunset;</li>
 * <li>3 the fried chicken restaurant where Andrea Di Giorgio works: the dining room;</li>
 * <li>4 its kitchen, with the fryers, the hoods and the heat lamps;</li>
 * <li>5 the cold room, where the giant hen got loose.</li>
 * </ul>
 * Everything is drawn procedurally (original pixel art, places simplified, no brand logos).
 */
final class TrapaniArt {
    static final int FW = 512, FH = 140, NW = 512, NH = 110, HOR = 50;
    private static final Sprite[] far = new Sprite[6], near = new Sprite[6];
    private static final int[][] sky = new int[6][];
    private static final int[][] SKY = {
            {0xFF3A92E4, 0xFFD2EEFF}, {0xFF5AA8E4, 0xFFFFE2A8}, {0xFF34306E, 0xFFFF9050},
            {0xFF8E1E22, 0xFFB8302E}, {0xFFD8D8D2, 0xFFBFC0C2}, {0xFF2A4A6A, 0xFF7AA8C8}};

    // shortcuts to the drawing kit of the towns
    private static void rect(Sprite s, int x, int y, int w, int h, int c) {
        TownArt.rect(s, x, y, w, h, c);
    }

    private static void px(Sprite s, int x, int y, int c) {
        TownArt.ws(s, x, y, c);
    }

    private static int rnd(int x, int y, int k) {
        return Theme.hash(x, y, k) & 0xFFFF;
    }

    static void draw(Theme th, Gfx g, float camX, float camY, int levelH, int frame, int stage) {
        int st = Math.max(0, Math.min(5, stage));
        if (far[st] == null) {
            far[st] = makeFar(st);
            near[st] = makeNear(st);
            sky[st] = new int[256];
            for (int y = 0; y < 256; y++) sky[st][y] = Gfx.mix(SKY[st][0], SKY[st][1], Math.min(1f, y / 190f));
        }
        int H = g.h, W = g.w;
        float bottom = levelH - camY - H;
        int[] rows = sky[st];
        for (int y = 0; y < H; y++) {
            int c = rows[Math.max(0, Math.min(255, (int) (y - bottom * 0.1f)))];
            int o = y * W;
            for (int x = 0; x < W; x++) g.px[o + x] = c;
        }
        int farY = H - FH + (int) (bottom * 0.25f) - 20;
        if (st <= 2) {
            sun(g, st, farY, frame);
            clouds(g, st, camX, frame, bottom);
        }
        layer(g, far[st], camX * 0.2f, farY);
        if (st <= 2) sea(g, st, farY, camX, frame);
        if (st == 1) cableCars(g, camX * 0.2f, farY, frame);
        if (st <= 2) gulls(g, camX, frame, farY);
        int nearY = H - NH + (int) (bottom * 0.45f) - 36; // a bit higher than in the towns: the houses show over the ground
        layer(g, near[st], camX * 0.45f, nearY);
        if (st >= 3) indoorLights(g, st, frame);
    }

    private static void layer(Gfx g, Sprite s, float off, int y0) {
        int o = ((int) off) % s.w;
        if (o < 0) o += s.w;
        for (int x = -o; x < g.w; x += s.w) g.blit(s, x, y0);
    }

    // =================================================================== the sky over Trapani
    private static void sun(Gfx g, int st, int farY, int frame) {
        if (st == 2) { // setting into the sea
            int sx = g.w * 2 / 3, sy = farY + HOR - 10;
            g.circle(sx, sy, 22, 0xFFFFB060, 60);
            g.circle(sx, sy, 13, 0xFFFFD890, 255);
            g.circle(sx, sy, 10, 0xFFFFF0C0, 255);
        } else {
            int sx = st == 0 ? g.w - 70 : 60, sy = st == 0 ? 30 : 40;
            g.circle(sx, sy, 16, 0xFFFFF6D0, 90);
            g.circle(sx, sy, 10, 0xFFFFFCE8, 255);
        }
    }

    private static void clouds(Gfx g, int st, float camX, int frame, float bottom) {
        int col = st == 2 ? 0xFFFFB890 : 0xFFFFFFFF, sh = st == 2 ? 0xFFC87A80 : 0xFFDCEAF8;
        for (int k = 0; k < 5; k++) {
            float cx = (k * 151 + frame * 0.04f * (1 + k % 3) - camX * 0.06f) % (g.w + 120);
            if (cx < 0) cx += g.w + 120;
            int cy = 12 + (k * 29) % 50 + (int) (bottom * 0.05f);
            int x0 = (int) cx - 60;
            g.fillA(x0 + 6, cy + 4, 46, 6, sh, 230);
            g.fillA(x0, cy + 2, 40, 6, col, 240);
            g.fillA(x0 + 10, cy - 2, 30, 6, col, 240);
            g.fillA(x0 + 22, cy - 5, 14, 5, col, 240);
        }
    }

    /** Glints on the sea (it moves). */
    private static void sea(Gfx g, int st, int farY, float camX, int frame) {
        int hy = farY + HOR;
        int glint = st == 2 ? 0xFFFFD890 : 0xFFE8F6FF;
        for (int k = 0; k < 40; k++) {
            int y = hy + 3 + (k * 7) % 40;
            int x = (int) ((k * 53 + frame * (0.2f + (k % 3) * 0.1f) - camX * 0.2f) % (g.w + 20));
            if (x < 0) x += g.w + 20;
            if ((frame / 10 + k) % 4 == 0) continue;
            g.fillA(x - 10, y, 3 + k % 4, 1, glint, 180);
        }
        if (st == 2) for (int y = hy + 1; y < hy + 40; y += 2) g.fillA(g.w * 2 / 3 - 8 + (y * 5 + frame / 4) % 7 - 3, y, 16 - (y - hy) / 4, 1, 0xFFFFD890, 160);
    }

    /** Seagulls gliding over the town. */
    private static void gulls(Gfx g, float camX, int frame, int farY) {
        for (int k = 0; k < 4; k++) {
            float x = (k * 197 + frame * (0.5f + k * 0.15f) - camX * 0.3f) % (g.w + 80);
            if (x < 0) x += g.w + 80;
            int y = 30 + k * 17 + (int) (StrictMath.sin(frame * 0.03 + k) * 6);
            int wing = (frame / 8 + k) % 2 == 0 ? -1 : 0;
            int gx = (int) x - 40, c = 0xFFF4F4F4, d = 0xFF5A5A66;
            g.pset(gx, y, d);
            g.pset(gx - 1, y + wing, c);
            g.pset(gx - 2, y + wing, c);
            g.pset(gx - 3, y + 1 + wing, d);
            g.pset(gx + 1, y + wing, c);
            g.pset(gx + 2, y + wing, c);
            g.pset(gx + 3, y + 1 + wing, d);
        }
    }

    /** The red cabins of the cable car to Erice, going up and coming down. */
    private static void cableCars(Gfx g, float off, int farY, int frame) {
        int o = ((int) off) % FW;
        if (o < 0) o += FW;
        for (int rep = -1; rep <= 1; rep++) {
            int bx = rep * FW - o;
            for (int k = 0; k < 3; k++) {
                float u = ((frame * 0.0012f + k / 3f) % 1f);
                boolean up = k != 1;
                if (!up) u = 1 - u;
                float x = bx + 40 + u * 300, y = farY + 128 - u * 92 + (up ? 0 : 6);
                int cx = Math.round(x), cy = Math.round(y);
                if (cx < -10 || cx > g.w + 10) continue;
                g.fill(cx, cy - 6, 1, 6, 0xFF3A3A44);
                g.fill(cx - 4, cy, 9, 7, 0xFF1A1018);
                g.fill(cx - 3, cy + 1, 7, 5, 0xFFD83030);
                g.fill(cx - 2, cy + 2, 5, 2, 0xFFBFE6FF);
            }
        }
    }

    private static void indoorLights(Gfx g, int st, int frame) {
        if (st == 4) { // heat lamps over the pass: warm glow that flickers a little
            for (int k = 0; k < 4; k++) {
                int x = 40 + k * 130, a = 40 + (frame / 6 + k) % 3 * 6;
                g.fillA(x - 20, 0, 40, g.h, 0xFFFFA040, a / 3);
            }
        } else if (st == 5) { // breath of cold
            for (int k = 0; k < 12; k++) {
                int x = (k * 61 + frame / 2) % (g.w + 40) - 20, y = g.h - 30 - (k * 13 + frame / 3) % 90;
                g.fillA(x, y, 10, 3, 0xFFE8F6FF, 50);
            }
        }
    }

    // =================================================================== far layers
    private static Sprite makeFar(int st) {
        Sprite s = new Sprite(FW, FH);
        switch (st) {
            case 0: seaFar(s, false); egadi(s, 0xFF8AA6C8, 0xFFA8C0DA); break;
            case 1: seaFar(s, false); erice(s); break;
            case 2: seaFar(s, true); egadi(s, 0xFF4A3E6A, 0xFF6A5480); break;
            case 3: dining(s); break;
            case 4: kitchenWall(s); break;
            default: coldRoom(s); break;
        }
        return s;
    }

    private static void seaFar(Sprite s, boolean dusk) {
        int top = dusk ? 0xFF6A5A9A : 0xFF4A8ACC, bot = dusk ? 0xFF2A2A5A : 0xFF1E5A9A;
        for (int y = HOR; y < FH; y++) {
            int c = Gfx.mix(top, bot, (y - HOR) / (float) (FH - HOR));
            for (int x = 0; x < FW; x++) s.set(x, y, c);
        }
        for (int x = 0; x < FW; x++) s.set(x, HOR, dusk ? 0xFFFFB890 : 0xFFBFE2FF);
    }

    /** Favignana (flat with a hill), Levanzo, Marettimo (tall) on the horizon. */
    private static void egadi(Sprite s, int c, int light) {
        int[][] isl = {{40, 70, 7}, {140, 40, 12}, {270, 90, 6}, {300, 30, 10}, {420, 60, 18}};
        for (int[] k : isl) {
            int cx = k[0], hw = k[1], h = k[2];
            for (int x = -hw; x <= hw; x++) {
                float f = 1 - (x * x) / (float) (hw * hw);
                int hh = Math.round(h * f * (0.8f + 0.2f * (float) StrictMath.sin(x * 0.3)));
                for (int y = 0; y < hh; y++) px(s, cx + x, HOR - y, y == hh - 1 ? light : c);
            }
        }
    }

    /** Monte Erice with the medieval town and the castle on top, and the line of the cable car. */
    private static void erice(Sprite s) {
        int rock = 0xFF7E8A6A, rockD = 0xFF5E6A52, green = 0xFF6A8A4E;
        for (int x = 0; x < FW; x++) {
            float d = Math.abs(x - 340) / 200f;
            int h = (int) (118 * Math.max(0, 1 - d * d) + 6 * StrictMath.sin(x * 0.11));
            for (int y = FH - h; y < FH; y++) {
                if (y < 0) continue;
                int c = (rnd(x / 2, y / 2, 5) & 7) == 0 ? rockD : y > FH - h + 10 && (rnd(x / 3, y / 3, 7) & 3) == 0 ? green : rock;
                s.set(x, y, c);
            }
        }
        // the town on top: towers, the castle with its battlements
        int baseY = FH - 118 + 6;
        for (int k = 0; k < 9; k++) {
            int hx = 290 + k * 12, hh = 6 + (k * 5) % 7;
            rect(s, hx, baseY - hh, 10, hh + 2, 0xFFC8B08A);
            rect(s, hx + 3, baseY - hh + 2, 2, 2, 0xFF6A5A4A);
        }
        rect(s, 380, baseY - 20, 18, 22, 0xFFB89A72); // castle
        for (int k = 0; k < 5; k++) rect(s, 380 + k * 4, baseY - 23, 2, 3, 0xFFB89A72);
        rect(s, 386, baseY - 14, 3, 5, 0xFF4A3A2E);
        rect(s, 300, baseY - 18, 6, 20, 0xFFB89A72); // a bell tower
        rect(s, 301, baseY - 21, 4, 3, 0xFF9A7A58);
        // cable line from the station below up to the top
        TownArt.line(s, 40, FH - 8, 340, FH - 100, 0xFF3A3A44);
        TownArt.line(s, 40, FH - 2, 340, FH - 94, 0xFF3A3A44);
        for (int k = 0; k < 4; k++) { // pylons
            int x = 90 + k * 70, y = FH - 8 - (x - 40) * 92 / 300;
            rect(s, x, y, 2, FH - y, 0xFF5A5A66);
            rect(s, x - 3, y, 8, 1, 0xFF5A5A66);
        }
    }

    // ---- the restaurant
    private static void dining(Sprite s) {
        int red = 0xFFB0262A, redD = 0xFF8A1A1E, white = 0xFFF2EEE6, whiteD = 0xFFD8D2C8;
        for (int y = 0; y < FH; y++)
            for (int x = 0; x < FW; x++) {
                int c = y < 70 ? ((x / 12) % 2 == 0 ? white : whiteD) : y < 74 ? redD : red;
                s.set(x, y, c);
            }
        // big windows on the street at night, menu boards between them
        for (int k = 0; k < 2; k++) {
            int wx = 20 + k * 256;
            rect(s, wx, 14, 110, 70, 0xFF3A3A44);
            for (int y = 16; y < 82; y++)
                for (int x = wx + 2; x < wx + 108; x++) s.set(x, y, Gfx.mix(0xFF141E3E, 0xFF3A2A4E, (y - 16) / 66f));
            for (int q = 0; q < 6; q++) { // street lamps and windows across the road
                int lx = wx + 10 + q * 17;
                rect(s, lx, 56, 10, 26, 0xFF2A2436);
                rect(s, lx + 2, 60, 2, 3, 0xFFFFD880);
                rect(s, lx + 6, 66, 2, 3, 0xFFFFD880);
            }
            rect(s, wx + 54, 14, 2, 70, 0xFF3A3A44);
            int mx = wx + 140;
            rect(s, mx, 18, 90, 44, 0xFF1E1A1A);
            rect(s, mx + 2, 20, 86, 40, 0xFF2E2826);
            for (int q = 0; q < 3; q++) { // pictures of the food: a bucket, a burger, fries
                int ix = mx + 8 + q * 28;
                if (q == 0) {
                    rect(s, ix, 32, 16, 14, 0xFFF4F0EA);
                    for (int x = 0; x < 16; x += 4) rect(s, ix + x, 32, 2, 14, 0xFFC8282C);
                    TownArt.ellipse(s, ix + 8, 30, 8, 3, 0xFFD8902E);
                } else if (q == 1) {
                    TownArt.ellipse(s, ix + 8, 34, 9, 4, 0xFFE0A050);
                    rect(s, ix, 37, 17, 2, 0xFF5A3020);
                    rect(s, ix, 39, 17, 1, 0xFF4AA048);
                    TownArt.ellipse(s, ix + 8, 42, 9, 2, 0xFFD89040);
                } else {
                    rect(s, ix + 2, 36, 12, 10, 0xFFC8282C);
                    for (int x = 0; x < 10; x += 2) rect(s, ix + 3 + x, 28 + (x % 4), 1, 9, 0xFFF4D060);
                }
                rect(s, ix + 2, 50, 12, 3, 0xFFF4F0EA);
            }
        }
        // stripes of the counter at the bottom
        for (int x = 0; x < FW; x++) for (int y = 118; y < FH; y++) s.set(x, y, (x / 8) % 2 == 0 ? red : white);
    }

    private static void kitchenWall(Sprite s) {
        int tile = 0xFFE6E6E2, grout = 0xFFB8B8BE;
        for (int y = 0; y < FH; y++)
            for (int x = 0; x < FW; x++) s.set(x, y, x % 10 == 9 || y % 10 == 9 ? grout : tile);
        for (int k = 0; k < 4; k++) {
            int hx = k * 128 + 10;
            // the hood, its pipe going up
            rect(s, hx + 40, 0, 16, 22, 0xFF8A909A);
            rect(s, hx + 42, 0, 3, 22, 0xFFB8BEC8);
            for (int y = 22; y < 40; y++) {
                int inset = (40 - y) * 2 / 3;
                rect(s, hx + 8 + inset, y, 80 - inset * 2, 1, y == 39 ? 0xFF5A606A : 0xFFA8AEB8);
            }
            // shelves with buckets and boxes
            rect(s, hx + 4, 62, 50, 3, 0xFF8A909A);
            for (int q = 0; q < 3; q++) {
                int bx = hx + 8 + q * 15;
                rect(s, bx, 50, 10, 12, 0xFFF4F0EA);
                for (int x = 0; x < 10; x += 4) rect(s, bx + x, 50, 2, 12, 0xFFC8282C);
            }
            rect(s, hx + 70, 52, 30, 10, 0xFFB08A5A); // cardboard boxes
            rect(s, hx + 74, 44, 22, 8, 0xFFC8A070);
            // the ticket rail with orders
            rect(s, hx + 60, 74, 60, 2, 0xFF6A707A);
            for (int q = 0; q < 4; q++) rect(s, hx + 64 + q * 14, 76, 8, 10, 0xFFFFFCF0);
        }
        // fryers along the bottom: steel with golden oil
        for (int k = 0; k < 8; k++) {
            int fx = k * 64 + 6;
            rect(s, fx, 100, 52, 40, 0xFFA8AEB8);
            rect(s, fx + 2, 102, 48, 6, 0xFFD8962A);
            rect(s, fx + 4, 103, 44, 1, 0xFFF2BE48);
            rect(s, fx + 2, 112, 48, 1, 0xFF7A808A);
            rect(s, fx + 22, 118, 8, 4, 0xFF3A3A44); // knob
        }
    }

    private static void coldRoom(Sprite s) {
        int panel = 0xFF9AB4C8, panelD = 0xFF7A94AA, frost = 0xFFE8F4FF;
        for (int y = 0; y < FH; y++)
            for (int x = 0; x < FW; x++) {
                int c = x % 32 == 0 ? panelD : panel;
                if (y < 6 + (rnd(x, 0, 9) & 3)) c = frost; // frost along the ceiling
                s.set(x, y, c);
            }
        for (int k = 0; k < 4; k++) { // racks of boxes
            int rx = k * 128 + 14;
            for (int sh = 0; sh < 3; sh++) {
                int y = 40 + sh * 32;
                rect(s, rx, y, 90, 2, 0xFF5A6A7A);
                for (int q = 0; q < 4; q++) {
                    int bx = rx + 4 + q * 22;
                    rect(s, bx, y - 14, 18, 14, (q + sh) % 2 == 0 ? 0xFFD8C8A8 : 0xFFC8B490);
                    rect(s, bx + 3, y - 10, 12, 4, 0xFFC8282C);
                    rect(s, bx, y - 15, 18, 1, frost);
                }
            }
            rect(s, rx, 30, 2, 110, 0xFF5A6A7A);
            rect(s, rx + 88, 30, 2, 110, 0xFF5A6A7A);
        }
        for (int x = 0; x < FW; x += 7) { // icicles
            int len = 2 + rnd(x, 3, 11) % 6;
            for (int y = 0; y < len; y++) s.set(x, 6 + y, frost);
        }
    }

    // =================================================================== near layers
    private static Sprite makeNear(int st) {
        Sprite s = new Sprite(NW, NH);
        switch (st) {
            case 0: oldTown(s, false); break;
            case 1: rooftops(s); break;
            case 2: ligny(s); break;
            case 3: tables(s); break;
            case 4: counters(s); break;
            default: crates(s); break;
        }
        return s;
    }

    /** The old town along the sea walls: tufa houses with green shutters, domes and bell towers. */
    private static void oldTown(Sprite s, boolean dusk) {
        int[] walls = {0xFFE4C89A, 0xFFD8B888, 0xFFEAD6B0, 0xFFD0A878, 0xFFE8CCA0};
        int x = 0, k = 0;
        while (x < NW) {
            int w = 22 + rnd(k, 1, 3) % 20, h = 58 + rnd(k, 2, 3) % 30;
            int c = walls[k % walls.length];
            rect(s, x, NH - h, w, h, c);
            rect(s, x, NH - h, w, 2, Gfx.shade(c, 0.85f));
            for (int wy = NH - h + 6; wy < NH - 12; wy += 9)
                for (int wx = x + 3; wx < x + w - 4; wx += 7) {
                    rect(s, wx, wy, 3, 5, 0xFF3E6A4A); // green shutters
                    rect(s, wx + 1, wy + 1, 1, 3, 0xFF2A4A34);
                    if ((wx + wy) % 3 == 0) rect(s, wx - 1, wy + 5, 5, 1, 0xFF3A3A44); // balcony
                }
            if (k % 5 == 2) { // a dome with majolica tiles
                int cx = x + w / 2;
                TownArt.ellipse(s, cx, NH - h - 2, 9, 9, 0xFF3A7AA8);
                for (int yy = -8; yy < 0; yy++)
                    for (int xx = -8; xx <= 8; xx++) if ((xx + yy) % 3 == 0) px(s, cx + xx, NH - h - 2 + yy, 0xFFE8C850);
                rect(s, cx - 1, NH - h - 15, 2, 5, 0xFFE8D8B0);
                rect(s, x, NH - h - 2, w, 3, c);
            } else if (k % 5 == 4) { // a bell tower
                int bx = x + w / 2 - 5;
                rect(s, bx, NH - h - 26, 10, 26, Gfx.shade(c, 0.95f));
                rect(s, bx + 3, NH - h - 20, 4, 6, 0xFF3A3030);
                rect(s, bx - 1, NH - h - 28, 12, 2, Gfx.shade(c, 0.8f));
                TownArt.tri(s, bx + 5, NH - h - 36, NH - h - 28, 5, 0xFFB86A4A);
            }
            x += w;
            k++;
        }
        // the sea walls in front: big stone blocks and battlements
        for (int xx = 0; xx < NW; xx++) {
            for (int y = NH - 18; y < NH; y++) {
                int c = (y - (NH - 18)) % 6 == 0 || (xx + (y / 6) * 8) % 16 == 0 ? 0xFFA88A60 : 0xFFC8AA7A;
                s.set(xx, y, c);
            }
            if ((xx / 6) % 2 == 0) for (int y = NH - 22; y < NH - 18; y++) s.set(xx, y, 0xFFC8AA7A);
        }
    }

    private static void rooftops(Sprite s) {
        for (int x = 0, k = 0; x < NW; k++) {
            int w = 18 + rnd(k, 5, 3) % 16, h = 52 + rnd(k, 6, 3) % 26;
            int c = (k % 3 == 0) ? 0xFFE4C89A : (k % 3 == 1) ? 0xFFEED8B4 : 0xFFD4B080;
            rect(s, x, NH - h, w, h, c);
            rect(s, x - 1, NH - h - 2, w + 2, 2, 0xFFB86A4A); // tiled roof edge
            for (int wx = x + 3; wx < x + w - 3; wx += 6) rect(s, wx, NH - h + 6, 2, 4, 0xFF3E6A4A);
            x += w;
        }
        for (int k = 0; k < 6; k++) { // palms
            int px0 = k * 88 + 30, base = NH - 52;
            for (int y = base - 26; y < base; y++) rect(s, px0 + (y - base) / 9, y, 2, 1, 0xFF8A6A3A);
            for (int a = 0; a < 7; a++)
                for (int d = 0; d < 9; d++) {
                    double an = a * 0.9 - 0.4;
                    px(s, px0 - 3 + (int) (StrictMath.cos(an) * d), base - 27 + (int) (StrictMath.sin(an) * d * 0.5 + d * 0.25), 0xFF2E7A3A);
                }
        }
    }

    /** The Torre di Ligny on its rocks at the tip of the town, at sunset. */
    private static void ligny(Sprite s) {
        for (int x = 0; x < NW; x++) {
            int h = 44 + (int) (StrictMath.sin(x * 0.07) * 6 + StrictMath.sin(x * 0.21) * 3);
            for (int y = NH - h; y < NH; y++) s.set(x, y, (rnd(x / 2, y / 2, 13) & 7) == 0 ? 0xFF4A3A3E : 0xFF6A5254);
        }
        int tx = 300, top = 4;
        rect(s, tx, top + 6, 56, NH - top - 46, 0xFFB08A6A);
        rect(s, tx, top + 6, 6, NH - top - 46, 0xFF8A6A50);
        for (int k = 0; k < 7; k++) rect(s, tx - 2 + k * 9, top, 6, 6, 0xFFB08A6A); // battlements
        rect(s, tx - 2, top + 4, 60, 2, 0xFF8A6A50);
        rect(s, tx + 22, NH - 66, 12, 20, 0xFF3A2A2A); // door
        for (int k = 0; k < 2; k++) rect(s, tx + 12 + k * 26, top + 22, 5, 8, 0xFFFFC070); // lit windows
        for (int y = top + 6; y < NH - 46; y += 7) rect(s, tx + 6, y, 50, 1, 0xFFA07A5A);
    }

    private static void tables(Sprite s) {
        int B = NH - 34; // the floor line behind the level's ground
        for (int k = 0; k < 6; k++) {
            int tx = k * 86 + 8;
            rect(s, tx, B - 40, 44, 4, 0xFFE8E2D6); // table top
            rect(s, tx + 20, B - 36, 4, 70, 0xFF6A6A72);
            rect(s, tx + 6, B - 46, 12, 6, 0xFFC8282C); // a tray with a box of chicken
            rect(s, tx + 8, B - 52, 8, 6, 0xFFF4F0EA);
            rect(s, tx + 9, B - 52, 2, 6, 0xFFC8282C);
            rect(s, tx + 30, B - 50, 5, 10, 0xFFE8E2D6); // a drink
            rect(s, tx + 32, B - 54, 1, 4, 0xFFC8282C);
            for (int side = 0; side < 2; side++) { // red chairs
                int cx = side == 0 ? tx - 12 : tx + 48;
                rect(s, cx, B - 26, 12, 3, 0xFFC8282C);
                rect(s, side == 0 ? cx : cx + 9, B - 44, 3, 18, 0xFFC8282C);
                rect(s, cx + 1, B - 23, 2, 60, 0xFF5A5A62);
                rect(s, cx + 9, B - 23, 2, 60, 0xFF5A5A62);
            }
        }
    }

    private static void counters(Sprite s) {
        int B = NH - 30;
        for (int x = 0; x < NW; x++)
            for (int y = B - 34; y < NH; y++) {
                int c = y < B - 31 ? 0xFFD2D8E0 : (x % 64 < 2) ? 0xFF6A707A : 0xFF9AA0AA;
                s.set(x, y, c);
            }
        for (int k = 0; k < 8; k++) { // fry baskets hanging, sauce bottles
            int bx = k * 64 + 20;
            rect(s, bx, B - 46, 14, 8, 0xFF5A606A);
            for (int x = 1; x < 14; x += 3) rect(s, bx + x, B - 45, 1, 6, 0xFF8A909A);
            rect(s, bx + 13, B - 52, 2, 8, 0xFF3A3A44);
            rect(s, bx + 34, B - 44, 4, 10, 0xFFC8282C);
            rect(s, bx + 40, B - 42, 4, 8, 0xFFF0D040);
        }
    }

    private static void crates(Sprite s) {
        for (int k = 0; k < 7; k++) {
            int cx = k * 74 + 6, h = 50 + (k % 3) * 16;
            for (int y = NH - h; y < NH; y++)
                for (int x = cx; x < cx + 30; x++) {
                    int c = (y - (NH - h)) % 12 == 0 || x == cx || x == cx + 29 ? 0xFF8A6A40 : 0xFFB08A5A;
                    s.set(x, y, c);
                }
            rect(s, cx, NH - h - 2, 30, 2, 0xFFE8F4FF); // frost on top
            rect(s, cx + 8, NH - h + 4, 14, 5, 0xFFC8282C);
        }
    }
}
