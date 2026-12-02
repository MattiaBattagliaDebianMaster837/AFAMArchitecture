package it.pixelquest.core;

/**
 * Drawings of the turn-based (RPG) battle: the hammer, the command blocks and their icons, the snacks used as items,
 * the Ape (the three-wheeler of the combined attack), the floor and the little HUD icons.
 */
final class RpgArt {
    static Sprite hammer, hammerIcon, arancino, bigArancino, cannolo, granita, caffe, cassata, flower, fist, tail, flee, combo;
    static Sprite[] items;
    /** the colours of the command blocks: attack, hammer, items, special, combined, flee */
    static final int[] BLOCK_COL = {0xFFD83A3A, 0xFFC8782A, 0xFF3AA84A, 0xFF8A4AD8, 0xFF2A7AE0, 0xFF8A8A9A};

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
        int c = b == 0 ? 0xFF3AB04A : b == 1 ? 0xFF3A7AE0 : 0xFFE0503A;
        g.circle(cx, cy, 6, 0xFF101018, 255);
        g.circle(cx, cy, 5, c, 255);
        g.text(b == 0 ? "A" : b == 1 ? "B" : "C", cx - 2, cy - 3, 0xFFFFFFFF);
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
}
