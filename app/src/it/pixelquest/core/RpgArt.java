package it.pixelquest.core;

/**
 * Drawings of the turn-based (RPG) battle: the hammer, the command blocks and their icons, the snacks used as items,
 * the Ape (the three-wheeler of the combined attack), the floor and the little HUD icons.
 */
final class RpgArt {
    static Sprite hammer, hammerIcon, arancino, bigArancino, cannolo, granita, caffe, cassata, flower, fist, tail, flee, combo;
    static Sprite[] items;
    /** the colours of the command blocks: attack, hammer, items, special, combined, flee */
    static final int[] BLOCK_COL = {0xFFD83A3A, 0xFFC8782A, 0xFF3AA84A, 0xFF8A4AD8, 0xFF2A7AE0, 0xFF8A8A9A, 0xFFE86AA8, 0xFFE83A5A};

    private static boolean done;

    static void init() {
        if (done) return;
        done = true;
        hammer = Art.spr(new String[]{
                ".hhhhhhhhhh.",
                "hHHHHHHHHHHh",
                "hHmHHHHHHmHh",
                "hHmHLLLLHmHh",
                "hHmHHHHHHmHh",
                "hHHHHHHHHHHh",
                ".hhhhhhhhhh.",
                ".....ww.....",
                ".....wW.....",
                ".....wW.....",
                ".....wW.....",
                ".....wW.....",
                ".....wW.....",
                ".....gg.....",
                ".....gg.....",
                ".....gg.....",
        }, 'h', 0xFF6A3A1A, 'H', 0xFFA8642E, 'L', 0xFFD08A4A, 'm', 0xFFB8C0C8, 'w', 0xFF8A5A2A, 'W', 0xFFB8844A, 'g', 0xFFC83A3A);
        hammerIcon = Art.spr(new String[]{
                "hhhhhhhh",
                "hHHHHHHh",
                "hmHLLHmh",
                "hhhhhhhh",
                "...wW...",
                "...wW...",
                "...wW...",
                "...gg...",
        }, 'h', 0xFF6A3A1A, 'H', 0xFFA8642E, 'L', 0xFFD08A4A, 'm', 0xFFB8C0C8, 'w', 0xFF8A5A2A, 'W', 0xFFB8844A, 'g', 0xFFC83A3A);
        arancino = Art.spr(new String[]{
                "....oo....",
                "...oOOo...",
                "..oOOyOo..",
                "..oOOOOo..",
                ".oOyOOOOo.",
                ".oOOOOyOo.",
                "oOOOyOOOOo",
                "oOyOOOOyOo",
                "oOOOOOOOOo",
                ".oOOyOOOo.",
                "..oooooo..",
        }, 'o', 0xFFB0601A, 'O', 0xFFE8982E, 'y', 0xFFFFD070);
        bigArancino = arancino.scaled(2);
        cannolo = Art.spr(new String[]{
                "WW.........WW",
                "WWbbbbbbbbbWW",
                "WbBBBBBBBBBbW",
                ".bBBsBBBsBBb.",
                "WbBBBBBBBBBbW",
                "WWbbbbbbbbbWW",
                "WW.........WW",
        }, 'W', 0xFFFFF4E0, 'b', 0xFF8A5020, 'B', 0xFFC8843A, 's', 0xFFFFFFFF);
        granita = Art.spr(new String[]{
                "...yyy...",
                ".yYYYYy..",
                "yYYwYYYy.",
                "yYYYYYwYy",
                "ccccccccc",
                ".cCCCCCc.",
                ".cCCCCCc.",
                ".cCCCCCc.",
                "..cCCCc..",
                "..cCCCc..",
                "...ccc...",
        }, 'y', 0xFFE8D040, 'Y', 0xFFFFF080, 'w', 0xFFFFFFFF, 'c', 0xFF8AB0D0, 'C', 0xFFE0F0FF);
        caffe = Art.spr(new String[]{
                "..........",
                ".WWWWWW...",
                "WccccccW..",
                "WWWWWWWWWW",
                "WWWWWWWW.W",
                "WWWWWWWWWW",
                ".WWWWWW...",
                "SSSSSSSSS.",
        }, 'W', 0xFFF4F4F0, 'c', 0xFF4A2A14, 'S', 0xFFB8B8C0);
        cassata = Art.spr(new String[]{
                "....gGgg....",
                "..gGrGGgGg..",
                "gGGGGGGGGGGg",
                "WWWWWWWWWWWW",
                "WpWWWrWWWpWW",
                "yyyyyyyyyyyy",
                "WWWWWWWWWWWW",
                "yyyyyyyyyyyy",
                "gggggggggggg",
        }, 'g', 0xFF4AA04A, 'G', 0xFF8AD87A, 'W', 0xFFFFF8EE, 'y', 0xFFE8C060, 'r', 0xFFE02A3A, 'p', 0xFFF08A2A);
        Sprite panelle = Art.spr(new String[]{
                "..bbbbbbbb..",
                ".bBBBBBBBBb.",
                "bBBBwBBBBBBb",
                "yyyyyyyyyyyy",
                "pPpPpPpPpPpP",
                "bBBBBBBBBBBb",
                ".bbbbbbbbbb.",
        }, 'b', 0xFFB0702A, 'B', 0xFFE0A050, 'w', 0xFFF8E0A0, 'y', 0xFFE8C040, 'p', 0xFFD8B030, 'P', 0xFFF0D060);
        Sprite brioche = Art.spr(new String[]{
                "...bbbb...",
                "..bBBBBb..",
                ".bBBwBBBb.",
                "ppPPpPPpp.",
                "pwPPpPPwPp",
                "bBBBBBBBBb",
                ".bbbbbbbb.",
        }, 'b', 0xFFB0702A, 'B', 0xFFE0A050, 'w', 0xFFFFFFFF, 'p', 0xFFE87AA0, 'P', 0xFFFFC0D0);
        Sprite marzapane = Art.spr(new String[]{
                "....rr....",
                "...rRRr...",
                "..rRwRRr..",
                ".rRRRRRRr.",
                ".rRRRRRRr.",
                "..rRRRRr..",
                "...gGGg...",
                "....gg....",
        }, 'r', 0xFFC83A2A, 'R', 0xFFFF7A4A, 'w', 0xFFFFE0C0, 'g', 0xFF2A8A2A, 'G', 0xFF6AD05A);
        items = new Sprite[]{arancino, cannolo, granita, caffe, cassata, panelle, brioche, marzapane};
        stone = Art.spr(new String[]{".ss.", "sSSs", "sSSs", ".ss."}, 's', 0xFF6A6A74, 'S', 0xFFB0B0BA);
        flower = Art.raw(new String[]{
                "..g...g..",
                ".gGg.gGg.",
                "..gGgGg..",
                "...gyg...",
                "..gGgGg..",
                ".gGg.gGg.",
                "..g...g..",
        }, 'g', 0xFF2A8A3A, 'G', 0xFF7CE06A, 'y', 0xFFFFE070);
        fist = Art.spr(new String[]{
                "..ssssss..",
                ".sSSsSSss.",
                "sSSSsSSSSs",
                "sSSSSSSSSs",
                "sSSSSSSSSs",
                ".sSSSSSSs.",
                "..ssssss..",
        }, 's', 0xFFB8784A, 'S', 0xFFF0C08A);
        tail = Art.spr(new String[]{
                "...tttt...",
                "..tTTTTt..",
                ".tT....Tt.",
                ".tT..tTt..",
                ".tT..tT...",
                "..tT......",
                "...tTT....",
                ".....tTTt.",
                ".......tt.",
        }, 't', 0xFF5A3418, 'T', 0xFF9A6234);
        flee = Art.spr(new String[]{
                "f.........",
                "fWWWWW....",
                "fWWWWWW...",
                "fWWWWW....",
                "f.........",
                "f.........",
                "f.........",
                "f.........",
        }, 'f', 0xFF6A4A2A, 'W', 0xFFFFFFFF);
        combo = Art.spr(new String[]{
                ".gg....bb.",
                "gGGg..bBBb",
                "gGGg..bBBb",
                ".gg.yy.bb.",
                "...yYYy...",
                "...yYYy...",
                "....yy....",
        }, 'g', 0xFF2A8A3A, 'G', 0xFF7CE06A, 'b', 0xFF2A5AB0, 'B', 0xFF8AC0FF, 'y', 0xFFC89A20, 'Y', 0xFFFFE070);
    }

    /** One command block (18x18), its icon in the middle. */
    static void block(Gfx g, int x, int y, int kind, Sprite icon, boolean off, boolean sel, int frame) {
        int c = off ? 0xFF5A5A66 : BLOCK_COL[kind];
        int dark = Gfx.shade(c, 0.55f), light = Gfx.mix(c, 0xFFFFFFFF, 0.45f);
        g.fillA(x + 1, y + 2, 18, 18, 0xFF000000, 90);
        g.fill(x, y, 18, 18, 0xFF101018);
        g.fill(x + 1, y + 1, 16, 16, dark);
        g.fill(x + 1, y + 1, 15, 15, c);
        g.fill(x + 1, y + 1, 15, 1, light);
        g.fill(x + 1, y + 1, 1, 15, light);
        g.pset(x + 3, y + 3, light);
        g.pset(x + 14, y + 3, dark);
        g.pset(x + 3, y + 14, dark);
        g.pset(x + 14, y + 14, dark);
        if (icon != null) g.blit(icon, x + 9 - icon.w / 2, y + 9 - icon.h / 2, false, off ? 130 : 255, 0);
        if (sel && (frame / 8) % 2 == 0) g.rect(x - 1, y - 1, 20, 20, 0xFFFFFFFF);
    }

    /** A round button letter like the ones on screen: A green, B blue, C red. */
    static void btn(Gfx g, int cx, int cy, int b) {
        int c = b == 0 ? 0xFF3AB04A : b == 1 ? 0xFF3A7AE0 : b == 2 ? 0xFFE0503A : 0xFF8A5AD8;
        g.circle(cx, cy, 6, 0xFF101018, 255);
        g.circle(cx, cy, 5, c, 255);
        g.text(b == 0 ? "A" : b == 1 ? "B" : b == 2 ? "C" : "S", cx - 2, cy - 3, 0xFFFFFFFF);
    }

    static Sprite stone;

    /** a child version of a hero frame: the same head (the first 12 rows) on a body squeezed to a little more than half */
    static Sprite kid(Sprite s) {
        int head = 12, body = s.h - head, kb = Math.max(6, body * 9 / 16);
        Sprite o = new Sprite(s.w, head + kb);
        for (int y = 0; y < head; y++)
            for (int x = 0; x < s.w; x++) o.set(x, y, s.get(x, y));
        for (int y = 0; y < kb; y++) {
            int sy = head + Math.min(body - 1, Math.round(y * (body - 1) / (float) Math.max(1, kb - 1)));
            for (int x = 0; x < s.w; x++) o.set(x, head + y, s.get(x, sy));
        }
        return o;
    }

    /** The Ape (the little three-wheeler of every Sicilian village), facing right; x = its back, y = the ground. */
    static void ape(Gfx g, int x, int y, int frame) {
        int body = 0xFF6AAED8, bodyD = 0xFF3A78A8, bodyL = 0xFFB8E0F8;
        // load bed
        g.fill(x, y - 22, 28, 12, 0xFF101018);
        g.fill(x + 1, y - 21, 26, 10, 0xFF8A5A2A);
        for (int k = 0; k < 4; k++) g.fill(x + 2 + k * 7, y - 21, 1, 10, 0xFF6A4018);
        g.fill(x + 1, y - 21, 26, 2, 0xFFB8844A);
        // cab
        g.fill(x + 26, y - 34, 20, 26, 0xFF101018);
        g.fill(x + 27, y - 33, 18, 24, body);
        g.fill(x + 27, y - 33, 18, 3, bodyL);
        g.fill(x + 30, y - 29, 13, 8, 0xFFD8F0FF); // windscreen
        g.fill(x + 30, y - 29, 13, 2, 0xFFFFFFFF);
        g.fill(x + 27, y - 12, 18, 3, bodyD);
        g.fill(x + 44, y - 16, 3, 3, 0xFFFFE070); // headlight
        // chassis and wheels
        g.fill(x - 1, y - 10, 47, 3, 0xFF2A2A34);
        int spin = (frame / 3) % 2;
        for (int k = 0; k < 2; k++) {
            int wx = k == 0 ? x + 6 : x + 38;
            g.circle(wx, y - 4, 5, 0xFF101018, 255);
            g.circle(wx, y - 4, 2, 0xFFB8B8C0, 255);
            g.pset(wx + (spin == 0 ? 3 : -3), y - 4, 0xFF6A6A74);
        }
    }

    /** A pointing arrow (down), bouncing, above a target. */
    static void pointer(Gfx g, int cx, int y, int frame, int col) {
        int b = (int) Math.round(StrictMath.sin(frame * 0.2) * 2);
        for (int i = 0; i < 6; i++) g.fill(cx - 5 + i, y + b + i, 11 - 2 * i, 1, col);
        g.fill(cx - 2, y + b - 4, 5, 4, col);
        for (int i = 0; i < 6; i++) {
            g.pset(cx - 6 + i, y + b + i, 0xFF101018);
            g.pset(cx + 6 - i, y + b + i, 0xFF101018);
        }
    }

    /**
     * The floor of the battle: a broad strip of the land in perspective under the fighters, between {@code top} and
     * {@code bottom}, coloured after the tiles of the theme.
     */
    static void floor(Gfx g, Theme th, int top, int bottom, int frame) {
        Sprite tile = th.ground[2 | 8];
        int cap = tile.get(8, 1), dirt = th.ground[1 | 2 | 8].get(8, 8);
        if ((cap >>> 24) == 0) cap = 0xFF6A9A4A;
        if ((dirt >>> 24) == 0) dirt = 0xFF8A6A4A;
        int base = Gfx.mix(cap, dirt, 0.35f);
        for (int y = top; y < bottom; y++) {
            float u = (y - top) / (float) (bottom - top);
            g.fill(0, y, g.w, 1, Gfx.mix(Gfx.shade(base, 0.82f), base, u));
        }
        // perspective lines: rows getting wider towards the viewer, and slanting seams
        int line = Gfx.shade(base, 0.7f), hi = Gfx.mix(base, 0xFFFFFFFF, 0.18f);
        for (int k = 1, y = top + 4; y < bottom; k++, y += 3 + k * 2) g.fillA(0, y, g.w, 1, line, 120);
        int cx = g.w / 2;
        for (int k = -14; k <= 14; k++) {
            float x0 = cx + k * 30, x1 = cx + k * 52;
            for (int y = top; y < bottom; y += 2) {
                float u = (y - top) / (float) (bottom - top);
                g.psetA(Math.round(x0 + (x1 - x0) * u), y, line, 90);
            }
        }
        g.fill(0, top, g.w, 1, hi);
        // the edge where the land drops: the theme's ground tiles
        for (int x = 0; x < g.w; x += 16) {
            g.blit(th.ground[2 | 8], x, bottom);
            for (int yy = bottom + 16; yy < g.h; yy += 16) g.blit(th.ground[1 | 2 | 8], x, yy);
        }
    }

    /**
     * The ground of a battle, seen from above like the map: the land of the place (its tiles), an open clearing in the
     * middle where they fight, at the back what closes the place (the sea, a row of trees, the walls of Unipa...).
     */
    static Sprite scene(int th, int w, int h, long seed) {
        Gfx g = new Gfx(w, h);
        for (int y = 0; y < h; y += 16)
            for (int x = 0; x < w; x += 16) g.blit(QuestArt.tile(th, '.', 0), x, y);
        // the clearing: the path / paving under the fighters
        Sprite path = QuestArt.tile(th, th == QuestArt.UNIPA ? 'c' : ',', 0);
        float cx = w / 2f, cy = h * 0.74f, rx = w * 0.47f, ry = h * 0.2f;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                float dx = (x - cx) / rx, dy = (y - cy) / ry;
                float d = dx * dx + dy * dy + ((Theme.hash(x / 3, y / 3, 7) & 15) - 8) / 60f;
                if (d < 1) g.pset(x, y, path.get(x % 16, y % 16));
            }
        // the back of the place
        char back, obj;
        switch (th) {
            case QuestArt.CAPO: case QuestArt.TRAPANI: back = '~'; obj = 'P'; break;
            case QuestArt.SALINE: back = '~'; obj = 'w'; break;
            case QuestArt.BOSCO: back = '.'; obj = 'T'; break;
            case QuestArt.ETNA: back = '~'; obj = 'R'; break;
            case QuestArt.PALERMO: back = 'H'; obj = 'S'; break;
            case QuestArt.UNIPA: back = '#'; obj = 'B'; break;
            case QuestArt.TORRE: back = '_'; obj = 'T'; break;
            case QuestArt.CORPO: back = '#'; obj = 'T'; break;
            case QuestArt.NAVE: back = '#'; obj = 'k'; break;
            default: back = '#'; obj = 'T'; break;
        }
        int bandH = th == QuestArt.BOSCO ? 0 : 24;
        for (int y = 0; y < bandH; y += 16)
            for (int x = 0; x < w; x += 16) g.blit(QuestArt.tile(th, back == 'H' && y == 0 ? '^' : back, 0), x, y - (y == 0 ? 8 : 0));
        if (back == '~' || back == '_') // the shore
            for (int x = 0; x < w; x += 16) g.blit(QuestArt.tile(th, th == QuestArt.TORRE ? ',' : 's', 0), x, bandH);
        // a row of things at the back, and a few at the sides
        Sprite o = QuestArt.object(th, obj);
        int step = Math.max(18, o.w + 6);
        for (int x = (int) (seed % 9); x < w; x += step + (Theme.hash(x, 3, (int) seed) & 7)) {
            int by = bandH + 14 + (Theme.hash(x, 5, 2) & 3);
            if (obj == 'P' && (Theme.hash(x, 9, 4) & 1) == 0) continue;
            g.blit(o, x, by - o.h);
        }
        Sprite side = QuestArt.object(th, th == QuestArt.UNIPA ? 'k' : th == QuestArt.PALERMO ? 'L' : 'b');
        int[][] at = {{4, 54}, {w - side.w - 4, 50}, {14, h - 10}, {w - side.w - 14, h - 8}};
        for (int[] p : at) g.blit(side, p[0], p[1] - side.h);
        // flowers here and there
        for (int k = 0; k < 10; k++) {
            int x = Theme.hash(k, 11, (int) seed) & 0xFFFF, y = Theme.hash(k, 13, (int) seed) & 0xFFFF;
            int px = x % w, py = bandH + 20 + y % Math.max(1, h - bandH - 24);
            float dx = (px - cx) / rx, dy = (py - cy) / ry;
            if (dx * dx + dy * dy < 1.1f) continue;
            if (th != QuestArt.UNIPA && th != QuestArt.ETNA && th != QuestArt.TORRE) {
                g.pset(px, py, 0xFFFFE070);
                g.pset(px - 1, py + 1, 0xFF3A9A3A);
            }
        }
        // a soft shadow around the edges: the eye goes to the middle
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                float dx = (x - w / 2f) / (w / 2f), dy = (y - h * 0.6f) / (h * 0.6f);
                float v = dx * dx * 0.5f + dy * dy * 0.4f;
                if (v > 0.35f) g.psetA(x, y, 0xFF000010, Math.min(110, Math.round((v - 0.35f) * 200)));
            }
        return new Sprite(w, h, g.px.clone());
    }

    /** the land seen from high up, for a battle of giants: sky, far hills, little houses and trees at their feet */
    static Sprite giantScene(int th, int w, int h, long seed) {
        Gfx g = new Gfx(w, h);
        boolean fog = th == QuestArt.TORRE || th == QuestArt.UNIPA;
        int top = fog ? 0xFF4A4A6A : 0xFF5AA8E8, bottom = fog ? 0xFFB8B8D0 : 0xFFCFE8F8;
        for (int y = 0; y < h; y++) g.fill(0, y, w, 1, Gfx.mix(top, bottom, y / (float) h));
        // far hills
        for (int x = 0; x < w; x++) {
            int hy = 58 + (int) (Math.sin(x * 0.045 + seed) * 7 + Math.sin(x * 0.11) * 3);
            g.fill(x, hy, 1, h - hy, fog ? 0xFF6A6A88 : 0xFF6A9A6A);
        }
        for (int x = 0; x < w; x++) {
            int hy = 74 + (int) (Math.sin(x * 0.07 + 2) * 4);
            g.fill(x, hy, 1, h - hy, fog ? 0xFF7A7A90 : 0xFF5AAA4A);
        }
        // the ground they stand on
        int[] p = QuestArt.PAL[th];
        g.fill(0, 88, w, h - 88, p[0]);
        g.fill(0, 88, w, 1, Gfx.shade(p[0], 0.8f));
        // a little town: houses and trees as small as toys
        for (int k = 0; k < 18; k++) {
            int x = (int) ((k * 37 + seed * 13) % w), y = 84 + (k * 7) % 22;
            if (k % 3 == 0) {
                g.fill(x, y - 5, 2, 5, 0xFF6A4A2A);
                g.circle(x + 1, y - 7, 3, p[9], 255);
            } else {
                int wall = k % 2 == 0 ? 0xFFF2E8D8 : 0xFFE8C080;
                g.fill(x, y - 6, 8, 6, wall);
                g.fill(x - 1, y - 9, 10, 3, 0xFFC0603A);
                g.fill(x + 3, y - 3, 2, 3, 0xFF6A3A1A);
            }
        }
        if (fog) for (int k = 0; k < 14; k++) g.fillA((k * 53) % w, 40 + (k * 17) % 50, 40, 6, 0xFFE8EEF4, 70);
        return new Sprite(w, h, g.px.clone());
    }
}
