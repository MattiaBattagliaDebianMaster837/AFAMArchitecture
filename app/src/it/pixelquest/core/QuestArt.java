package it.pixelquest.core;

/**
 * Drawings of the RPG story: the map seen from above (one set of tiles for each land: Capo d'Orlando, the salt pans,
 * the woods of Naso, the Etna, the market of Palermo, inside Unipa, Trapani, the tower in the sky, inside Andrea, the
 * mother ship of the Brumanti), the ice and the fog, the little tunnels, the blocks, the chests, the people of the
 * villages, Bip the drone, Garbo's hairdryer, the crystals of time and the stickers, the giants of the Brumanti.
 */
final class QuestArt {
    static final int T = 16;
    static final int CAPO = 0, SALINE = 1, BOSCO = 2, ETNA = 3, PALERMO = 4, UNIPA = 5, TRAPANI = 6, TORRE = 7, CORPO = 8, NAVE = 9, THEMES = 10;
    static final String[] THEME_NAME = {"CAPO D'ORLANDO", "LE SALINE", "IL BOSCO DI NASO", "L'ETNA", "PALERMO", "UNIPA", "TRAPANI",
            "LA TORRE DI SCIROCCO", "DENTRO ANDREA", "LA NAVE MADRE"};
    /** per theme: ground, ground2, path, wall, wallTop, water, waterLt, gap, gapDeep, leaf, leafDk, trunk */
    static final int[][] PAL = {
            {0xFF6AB84A, 0xFF5AA83E, 0xFFE2CC94, 0xFFB89A74, 0xFFD8BE96, 0xFF3A8AD8, 0xFF8AC8F8, 0xFF4A9AE0, 0xFF2A6AB0, 0xFF3A9A3A, 0xFF2A6A2A, 0xFF7A4A2A},
            {0xFFE6DCC6, 0xFFDAD0B8, 0xFFCDB894, 0xFFB8A488, 0xFFD8C8A8, 0xFFE0A0B8, 0xFFF4D0DC, 0xFFD890A8, 0xFFB86A88, 0xFF7AA84A, 0xFF4A7A2A, 0xFF8A6A4A},
            {0xFF4A9A3A, 0xFF3E8A32, 0xFFA07A4A, 0xFF6A6A5A, 0xFF8A8A72, 0xFF3A7AB8, 0xFF7AB0E0, 0xFF4A8AC8, 0xFF2A5A90, 0xFF2A7A2A, 0xFF1A4A1A, 0xFF5A3A1A},
            {0xFF5A5058, 0xFF4E4650, 0xFF7A6A6A, 0xFF3A3238, 0xFF5A4E56, 0xFFE8601A, 0xFFFFC040, 0xFF6A1E14, 0xFF3A0E0A, 0xFF5A6A3A, 0xFF3A4A2A, 0xFF2A2228},
            {0xFFB8A890, 0xFFAC9C84, 0xFFD6C6A4, 0xFFD8A860, 0xFFEACA8A, 0xFF4A8AC8, 0xFF9AC8F0, 0xFF6A9AD0, 0xFF3A6AA0, 0xFF4A9A3A, 0xFF2A6A2A, 0xFF7A4A2A},
            {0xFFD8D8E2, 0xFFC4C4D2, 0xFFB8A27A, 0xFF8A5A4A, 0xFFAA7A62, 0xFF4A6AB0, 0xFF8AA8E0, 0xFF2A2A3A, 0xFF101018, 0xFF4A9A3A, 0xFF2A6A2A, 0xFF6A3A20},
            {0xFFCAB898, 0xFFBEAC8C, 0xFFE0D0B0, 0xFFA8946E, 0xFFC8B48A, 0xFF2A7AC8, 0xFF7AB8F0, 0xFF3A8AD8, 0xFF1A5AA0, 0xFF5A9A4A, 0xFF3A6A2A, 0xFF7A4A2A},
            {0xFFD8B070, 0xFFCCA464, 0xFFE8C890, 0xFFB08850, 0xFFD0A870, 0xFF8AC8F0, 0xFFE8F6FF, 0xFF9AD0F4, 0xFF6AA8E0, 0xFFC89A5A, 0xFF8A6A3A, 0xFF6A4A2A},
            // inside Andrea: flesh, a vein, the walls of the body, the acid of the stomach
            {0xFFE88A9A, 0xFFDA7A8C, 0xFFC84A62, 0xFFA83A52, 0xFFD86A80, 0xFF8AD83A, 0xFFD8FF8A, 0xFF6AB82A, 0xFF3A7A1A, 0xFFF4B0C0, 0xFFC86A80, 0xFF8A2A42},
            // the mother ship of the Brumanti: cold metal, lines of light, the void of space
            {0xFF5A6478, 0xFF4E586C, 0xFF7AE8FF, 0xFF2A3044, 0xFF4A5470, 0xFF0A0A1E, 0xFF8A7AFF, 0xFF1A1A3A, 0xFF06060E, 0xFFB07AFF, 0xFF6A3AC8, 0xFF3A3A5A},
    };

    private static Sprite[][][] cache = new Sprite[THEMES][128][];
    static Sprite coin0, coin1, notebook, block, blockHigh,
            blockUsed, chest, chestOpen, fountain, leverOff, leverOn, target, targetHit, gate, drop, bus, drone0, drone1, phon, crystal,
            nerveOff, nerveOn, sticker;
    private static boolean done;

    static Gfx canvas(int w, int h) {
        return new Gfx(w, h);
    }

    static Sprite toSprite(Gfx g) {
        return new Sprite(g.w, g.h, g.px.clone());
    }

    static int rnd(int x, int y, int s) {
        return Theme.hash(x, y, s) & 0xFFFF;
    }

    // ================================================================== tiles
    /** Which tiles are drawn on the floor (everything else is an object drawn with the people, nearest last). */
    static boolean floorTile(char c) {
        return ".,*_~=cs#HW^Du".indexOf(c) >= 0;
    }

    static Sprite lever(int th, boolean on) {
        return th == CORPO ? on ? nerveOn : nerveOff : on ? leverOn : leverOff;
    }

    /** The picture of a tile; water and lava move (frames). */
    static Sprite tile(int th, char c, int frame) {
        Sprite[] fr = cache[th][c & 127];
        if (fr == null) {
            int n = c == '~' || c == '_' || c == 'f' || c == 'h' ? 4 : 1;
            fr = new Sprite[n];
            for (int k = 0; k < n; k++) fr[k] = makeTile(th, c, k);
            cache[th][c & 127] = fr;
        }
        return fr[(frame / 12) % fr.length];
    }

    private static Sprite makeTile(int th, char c, int k) {
        int[] p = PAL[th];
        Gfx g;
        if (c == 'u') { // a little tunnel in the wall: only the little ones get through
            g = canvas(T, T);
            Sprite w = makeTile(th, '#', 0);
            g.blit(w, 0, 0);
            g.fill(3, 6, 10, 10, 0xFF0A0608);
            g.fill(4, 4, 8, 2, 0xFF0A0608);
            g.fill(3, 6, 1, 10, Gfx.shade(p[3], 0.5f));
            g.fill(12, 6, 1, 10, Gfx.shade(p[3], 0.5f));
            g.fill(5, 3, 6, 1, Gfx.shade(p[3], 0.5f));
            return toSprite(g);
        }
        if (th == CORPO && (c == '.' || c == '*' || c == ',' || c == '#')) {
            g = canvas(T, T);
            if (c == '#') { // folds of the stomach wall
                g.fill(0, 0, T, T, p[3]);
                for (int y = 1; y < T; y += 5) {
                    g.fill(0, y, T, 2, p[4]);
                    g.fill(0, y + 2, T, 1, Gfx.shade(p[3], 0.75f));
                }
                return toSprite(g);
            }
            g.fill(0, 0, T, T, c == ',' ? p[2] : p[0]);
            if (c == ',') { // a vein: the road
                g.fill(0, 6, T, 4, Gfx.mix(p[2], 0xFFFFFFFF, 0.15f));
                g.fill(0, 7, T, 1, Gfx.mix(p[2], 0xFFFFFFFF, 0.4f));
            } else {
                for (int i = 0; i < 3; i++) { // little veins in the flesh
                    int x = rnd(i, 3, 8) % 12, y = rnd(i, 4, 8) % 14;
                    g.fill(x, y, 4, 1, p[1]);
                    g.fill(x + 3, y + 1, 2, 1, p[1]);
                }
                if (c == '*') for (int i = 0; i < 3; i++) g.circle(3 + rnd(i, 7, 8) % 10, 3 + rnd(i, 8, 8) % 10, 1, p[9], 255);
            }
            return toSprite(g);
        }
        if (th == NAVE && (c == '.' || c == '*' || c == ',' || c == '#' || c == 'c')) {
            g = canvas(T, T);
            if (c == '#') { // the hull: panels with lights
                g.fill(0, 0, T, T, p[3]);
                g.fill(1, 1, 14, 6, p[4]);
                g.fill(1, 9, 14, 6, p[4]);
                g.fill(2, 3, 2, 2, (k + rnd(1, 2, 3)) % 2 == 0 ? 0xFF7AE8FF : 0xFFB07AFF);
                return toSprite(g);
            }
            g.fill(0, 0, T, T, p[0]);
            g.fill(0, 0, T, 1, p[1]);
            g.fill(0, 0, 1, T, p[1]);
            g.fill(T - 1, 0, 1, T, Gfx.shade(p[0], 0.8f));
            g.pset(2, 2, 0xFF8A94A8);
            g.pset(13, 13, 0xFF8A94A8);
            if (c == ',' || c == 'c') { // a line of light: the way
                g.fill(0, 7, T, 2, c == 'c' ? p[9] : p[2]);
                g.fill(0, 6, T, 1, Gfx.shade(c == 'c' ? p[9] : p[2], 0.6f));
                g.fill(0, 9, T, 1, Gfx.shade(c == 'c' ? p[9] : p[2], 0.6f));
            }
            return toSprite(g);
        }
        switch (c) {
            case '.': case '*': case 's': {
                g = canvas(T, T);
                ground(g, th, c == 's' ? Gfx.mix(p[0], p[2], 0.6f) : p[0], c == 's' ? Gfx.mix(p[1], p[2], 0.6f) : p[1], 11);
                if (c == '*') { // flowers or tufts
                    int[] fc = {0xFFFF6A8A, 0xFFFFE070, 0xFFFFFFFF, 0xFF8AB0FF};
                    for (int i = 0; i < 3; i++) {
                        int x = 3 + rnd(i, 1, 7) % 10, y = 3 + rnd(i, 2, 7) % 10;
                        if (th == ETNA || th == UNIPA || th == TORRE) {
                            g.fill(x, y, 2, 1, Gfx.shade(p[0], 0.7f));
                        } else {
                            g.fill(x, y + 1, 1, 2, p[9]);
                            g.fill(x - 1, y, 3, 1, fc[(i + th) % 4]);
                            g.pset(x, y - 1, fc[(i + th) % 4]);
                        }
                    }
                }
                break;
            }
            case ',': {
                g = canvas(T, T);
                if (th == PALERMO || th == TRAPANI || th == TORRE) { // paving stones
                    g.fill(0, 0, T, T, p[2]);
                    for (int y = 0; y < T; y += 8)
                        for (int x = (y / 8) % 2 * 4; x < T + 8; x += 8) {
                            g.fill(x, y, 1, 8, Gfx.shade(p[2], 0.85f));
                            g.fill(x - 8, y, 8, 1, Gfx.shade(p[2], 0.85f));
                        }
                } else if (th == UNIPA) { // a corridor runner
                    g.fill(0, 0, T, T, 0xFFA8323A);
                    g.fill(0, 1, T, 1, 0xFFE0B040);
                    g.fill(0, T - 2, T, 1, 0xFFE0B040);
                } else ground(g, th, p[2], Gfx.shade(p[2], 0.92f), 5);
                break;
            }
            case 'c': { // carpet / mosaic
                g = canvas(T, T);
                g.fill(0, 0, T, T, th == UNIPA || th == TORRE ? 0xFF7A2A3A : 0xFF3A6AA8);
                for (int i = 0; i < 4; i++) g.fill(2 + i * 4, 7, 2, 2, 0xFFE0B040);
                break;
            }
            case '~': case '_': { // water / lava / sky / a hole
                g = canvas(T, T);
                boolean deep = c == '~';
                int base = deep ? p[5] : p[7], lt = deep ? p[6] : Gfx.mix(p[7], 0xFFFFFFFF, 0.3f);
                if (th == ETNA && !deep) lt = 0xFFFF7A1A; // a crust of cooling lava with glowing cracks: a jump
                if (th == UNIPA && !deep) { // a hole in the floor
                    g.fill(0, 0, T, T, p[8]);
                    g.fill(0, 0, T, 3, Gfx.shade(p[0], 0.6f));
                    break;
                }
                if (th == SALINE && !deep) { // a canal of the salt pans
                    base = 0xFF6AA8D8;
                    lt = 0xFFC8E8FF;
                }
                g.fill(0, 0, T, T, base);
                for (int i = 0; i < 5; i++) {
                    int x = (rnd(i, 3, th) % T + k * 4) % T, y = (rnd(i, 4, th) % 14 + (i % 2) * k) % 14;
                    g.fill(x, y + 1, 4, 1, lt);
                }
                if (th == TORRE) { // clouds in the sky far below
                    for (int i = 0; i < 2; i++) g.fill((rnd(i, 9, 2) % 12 + k * 2) % T, 4 + i * 6, 6, 2, 0xFFFFFFFF);
                }
                if (!deep) { // the banks
                    g.fill(0, 0, T, 2, Gfx.shade(p[0], 0.75f));
                    g.fill(0, T - 1, T, 1, Gfx.shade(p[0], 0.85f));
                }
                break;
            }
            case '=': { // a little bridge of planks
                g = canvas(T, T);
                g.fill(0, 0, T, T, p[5]);
                g.fill(0, 1, T, 14, 0xFFA8743A);
                for (int x = 0; x < T; x += 4) g.fill(x, 1, 1, 14, 0xFF7A4A1A);
                g.fill(0, 1, T, 1, 0xFF5A3410);
                g.fill(0, 14, T, 1, 0xFF5A3410);
                break;
            }
            case '#': { // a wall, a cliff, a building
                g = canvas(T, T);
                g.fill(0, 0, T, T, p[3]);
                for (int y = 0; y < T; y += 4)
                    for (int x = (y / 4) % 2 * 4; x < T; x += 8) g.fill(x, y, 7, 3, Gfx.mix(p[3], p[4], 0.35f));
                g.fill(0, 0, T, 1, Gfx.shade(p[3], 0.7f));
                break;
            }
            case 'H': case 'W': case 'D': { // house front: plaster, a window, a door
                g = canvas(T, T);
                int wall = th == PALERMO ? 0xFFE8C080 : th == TRAPANI ? 0xFFF0E4C8 : th == UNIPA ? 0xFFC8B8A0 : 0xFFF2E8D8;
                g.fill(0, 0, T, T, wall);
                g.fill(0, T - 2, T, 2, Gfx.shade(wall, 0.8f));
                if (c == 'W') {
                    g.fill(3, 3, 10, 9, 0xFF3A2A20);
                    g.fill(4, 4, 8, 7, 0xFF8AC0E8);
                    g.fill(7, 4, 1, 7, 0xFF3A2A20);
                    g.fill(2, 12, 12, 1, 0xFF7A5A3A);
                    g.fill(3, 2, 2, 2, 0xFF3A8A3A);
                    g.fill(11, 2, 2, 2, 0xFF3A8A3A);
                }
                if (c == 'D') {
                    g.fill(3, 2, 10, 14, 0xFF6A3A1A);
                    g.fill(4, 3, 8, 13, 0xFF9A5A2A);
                    g.fill(7, 3, 1, 13, 0xFF6A3A1A);
                    g.pset(10, 9, 0xFFFFE070);
                }
                break;
            }
            case '^': { // roof tiles
                g = canvas(T, T);
                g.fill(0, 0, T, T, 0xFFC0603A);
                for (int y = 0; y < T; y += 4) {
                    g.fill(0, y + 3, T, 1, 0xFF8A3A20);
                    for (int x = (y / 4) % 2 * 3; x < T; x += 6) g.fill(x, y, 1, 3, 0xFF9A4A28);
                }
                break;
            }
            default:
                g = canvas(T, T);
                ground(g, th, p[0], p[1], 11);
                break;
        }
        return toSprite(g);
    }

    private static void ground(Gfx g, int th, int a, int b, int seed) {
        g.fill(0, 0, T, T, a);
        if (th == UNIPA && seed == 11) { // tiled floor
            g.fill(0, 0, 8, 8, b);
            g.fill(8, 8, 8, 8, b);
            return;
        }
        if (th == PALERMO && seed == 11) { // basole of the old town
            g.fill(0, 7, T, 1, Gfx.shade(a, 0.88f));
            g.fill(7, 0, 1, 7, Gfx.shade(a, 0.88f));
            g.fill(3, 8, 1, 8, Gfx.shade(a, 0.88f));
            return;
        }
        for (int i = 0; i < 9; i++) {
            int x = rnd(i, seed, th) % T, y = rnd(i, seed + 1, th) % T;
            g.fill(x, y, 2, 1, b);
        }
    }

    // ================================================================== objects (drawn with the people)
    private static Sprite[][] objCache = new Sprite[THEMES][128];

    /** An object on a tile, its bottom on the bottom of the tile; it may be taller than the tile. */
    static Sprite object(int th, char c) {
        Sprite s = objCache[th][c & 127];
        if (s == null) {
            s = makeObject(th, c);
            objCache[th][c & 127] = s;
        }
        return s;
    }

    private static Sprite makeObject(int th, char c) {
        int[] p = PAL[th];
        Gfx g;
        if (c == 'i') { // a block of ice of the Brumanti: hot air melts it
            g = canvas(16, 20);
            g.fill(1, 4, 14, 16, 0xFF6AB8E8);
            g.fill(1, 4, 14, 4, 0xFFC8ECFF);
            g.fill(2, 8, 3, 10, 0xFFA8DCFF);
            g.fill(11, 9, 2, 9, 0xFF4A98D0);
            g.fill(1, 4, 1, 16, 0xFF3A78B0);
            g.fill(14, 4, 1, 16, 0xFF3A78B0);
            g.fill(1, 19, 14, 1, 0xFF3A78B0);
            g.pset(4, 5, 0xFFFFFFFF);
            g.pset(9, 12, 0xFFFFFFFF);
            return toSprite(g);
        }
        if (c == 'n') { // a wall of thick fog: hot air blows it away
            g = canvas(16, 24);
            g.circle(8, 16, 8, 0xFFB8C0D0, 255);
            g.circle(4, 11, 5, 0xFFD0D8E4, 255);
            g.circle(11, 9, 6, 0xFFE0E6EE, 255);
            g.circle(7, 6, 5, 0xFFF0F4F8, 255);
            g.fill(0, 16, 16, 8, 0xFFB8C0D0);
            g.pset(5, 4, 0xFFFFFFFF);
            g.pset(12, 7, 0xFFFFFFFF);
            return toSprite(g);
        }
        if (th == CORPO && (c == 'T' || c == 'b' || c == 'R' || c == 'r')) {
            if (c == 'T') { // a villus: a soft finger of flesh
                g = canvas(14, 26);
                g.fill(4, 6, 6, 20, p[4]);
                g.circle(7, 6, 4, p[9], 255);
                g.fill(5, 6, 2, 18, p[9]);
                g.fill(9, 8, 1, 18, p[3]);
                return toSprite(g);
            }
            if (c == 'b') { // a bubble of gas
                g = canvas(16, 16);
                g.circle(8, 9, 6, 0xFFB8E8C8, 255);
                g.circle(8, 9, 5, 0xFF8AD8A8, 255);
                g.fill(5, 6, 2, 2, 0xFFFFFFFF);
                return toSprite(g);
            }
            g = canvas(16, 16); // a bone / a clot (the hammer breaks it)
            if (c == 'R') {
                g.fill(3, 6, 10, 5, 0xFFF4ECD8);
                g.circle(3, 6, 3, 0xFFF4ECD8, 255);
                g.circle(3, 11, 3, 0xFFF4ECD8, 255);
                g.circle(13, 6, 3, 0xFFF4ECD8, 255);
                g.circle(13, 11, 3, 0xFFF4ECD8, 255);
                g.fill(3, 10, 10, 1, 0xFFC8BCA0);
            } else {
                g.circle(8, 9, 7, 0xFF8A1A2A, 255);
                g.circle(7, 8, 6, 0xFFB82A3A, 255);
                g.fill(4, 5, 3, 2, 0xFFE86A7A);
                g.fill(8, 4, 1, 4, 0xFF5A0A1A);
                g.fill(7, 8, 3, 1, 0xFF5A0A1A);
            }
            return toSprite(g);
        }
        if (th == NAVE && (c == 'T' || c == 'b' || c == 'k' || c == 'L')) {
            if (c == 'T') { // a pillar of crystal
                g = canvas(14, 30);
                g.fill(3, 4, 8, 26, p[10]);
                g.fill(4, 4, 3, 26, p[9]);
                g.fill(5, 0, 4, 4, p[9]);
                g.fill(2, 26, 10, 4, p[3]);
                return toSprite(g);
            }
            if (c == 'b') { // a frozen alien plant
                g = canvas(16, 16);
                for (int i = 0; i < 4; i++) g.fill(3 + i * 3, 4 + (i % 2) * 3, 2, 12 - (i % 2) * 3, 0xFF8AE8FF);
                g.fill(2, 13, 12, 3, 0xFF3A4A6A);
                return toSprite(g);
            }
            if (c == 'k') { // a console with screens
                g = canvas(16, 18);
                g.fill(0, 6, 16, 12, p[3]);
                g.fill(1, 2, 14, 7, p[4]);
                g.fill(2, 3, 12, 5, 0xFF1A2A4A);
                g.fill(3, 4, 4, 1, 0xFF7AE8FF);
                g.fill(3, 6, 7, 1, 0xFFB07AFF);
                g.fill(2, 11, 3, 2, 0xFFFF5A7A);
                g.fill(7, 11, 3, 2, 0xFF7AFF8A);
                return toSprite(g);
            }
            g = canvas(10, 30); // a pylon of light
            g.fill(3, 6, 4, 24, p[3]);
            g.fill(1, 0, 8, 7, p[10]);
            g.fill(2, 1, 6, 5, p[2]);
            return toSprite(g);
        }
        switch (c) {
            case 'T': { // a tree: an olive tree, a pine, a palm on the coast, a column inside
                if (th == UNIPA || th == TORRE) {
                    g = canvas(16, 30);
                    int col = th == UNIPA ? 0xFFE8E0D0 : 0xFFE0C088;
                    g.fill(3, 0, 10, 4, Gfx.shade(col, 0.85f));
                    g.fill(4, 4, 8, 22, col);
                    g.fill(5, 4, 2, 22, Gfx.mix(col, 0xFFFFFFFF, 0.4f));
                    g.fill(10, 4, 2, 22, Gfx.shade(col, 0.82f));
                    g.fill(2, 26, 12, 4, Gfx.shade(col, 0.8f));
                    break;
                }
                g = canvas(22, 30);
                g.fill(9, 18, 4, 12, p[11]);
                g.fill(10, 18, 1, 12, Gfx.mix(p[11], 0xFFFFFFFF, 0.25f));
                if (th == CAPO || th == TRAPANI) { // a palm
                    for (int i = 0; i < 5; i++) {
                        double a = -Math.PI * 0.9 + i * Math.PI * 0.45;
                        for (int r = 0; r < 10; r++)
                            g.fill(11 + (int) (Math.cos(a) * r), 8 + (int) (Math.sin(a) * r * 0.6) + r / 4, 2, 2, r > 6 ? p[10] : p[9]);
                    }
                    g.fill(9, 6, 4, 4, 0xFF8A5A2A);
                } else {
                    g.circle(11, 10, 10, p[10], 255);
                    g.circle(10, 9, 9, p[9], 255);
                    for (int i = 0; i < 8; i++) g.fill(4 + rnd(i, 5, th) % 14, 3 + rnd(i, 6, th) % 12, 2, 2, Gfx.mix(p[9], 0xFFFFFFFF, 0.25f));
                    if (th == SALINE) g.circle(14, 8, 2, 0xFF6A7A3A, 255);
                }
                break;
            }
            case 'b': { // a bush / a prickly pear / a lava stone / a pot plant
                g = canvas(16, 16);
                if (th == SALINE || th == ETNA) { // fico d'india
                    int pc = th == ETNA ? 0xFF4A5A3A : 0xFF5A9A4A;
                    g.fill(5, 6, 6, 10, pc);
                    g.circle(4, 6, 3, pc, 255);
                    g.circle(11, 4, 3, pc, 255);
                    g.pset(3, 3, 0xFFE84A6A);
                    g.pset(12, 1, 0xFFE84A6A);
                    for (int i = 0; i < 6; i++) g.pset(5 + rnd(i, 1, 4) % 6, 7 + rnd(i, 2, 4) % 8, 0xFFE8E8C0);
                } else if (th == UNIPA) { // a pot plant
                    g.fill(4, 10, 8, 6, 0xFFB86A3A);
                    g.circle(8, 7, 6, p[9], 255);
                } else {
                    g.circle(8, 9, 7, p[10], 255);
                    g.circle(7, 8, 6, p[9], 255);
                    g.pset(5, 6, Gfx.mix(p[9], 0xFFFFFFFF, 0.3f));
                }
                break;
            }
            case 'R': case 'r': { // a boulder; cracked: the hammer breaks it (salt in the salt pans)
                g = canvas(16, 16);
                int rc = th == SALINE ? 0xFFF4F0E8 : th == ETNA ? 0xFF2A2428 : 0xFF9A9088;
                g.circle(8, 9, 7, Gfx.shade(rc, 0.7f), 255);
                g.circle(7, 8, 6, rc, 255);
                g.fill(4, 4, 3, 2, Gfx.mix(rc, 0xFFFFFFFF, 0.4f));
                if (c == 'r') {
                    int cr = Gfx.shade(rc, 0.45f);
                    g.fill(8, 3, 1, 3, cr);
                    g.fill(7, 6, 1, 3, cr);
                    g.fill(8, 9, 1, 2, cr);
                    g.fill(9, 11, 1, 3, cr);
                    g.fill(5, 8, 2, 1, cr);
                    g.fill(10, 7, 2, 1, cr);
                }
                break;
            }
            case 'F': { // a fence: only the high jump goes over it
                g = canvas(16, 16);
                int wc = th == ETNA ? 0xFF3A2A2A : 0xFFB0804A;
                for (int x = 1; x < 16; x += 5) {
                    g.fill(x, 2, 3, 14, wc);
                    g.fill(x, 2, 1, 14, Gfx.mix(wc, 0xFFFFFFFF, 0.3f));
                }
                g.fill(0, 5, 16, 2, Gfx.shade(wc, 0.8f));
                g.fill(0, 11, 16, 2, Gfx.shade(wc, 0.8f));
                break;
            }
            case 'f': { // a burning bush: water puts it out
                g = canvas(16, 18);
                g.circle(8, 12, 6, 0xFF5A3A1A, 255);
                for (int i = 0; i < 4; i++) g.circle(4 + i * 3, 8 - (i % 2) * 2, 3, i % 2 == 0 ? 0xFFFF7A1A : 0xFFFFC040, 255);
                g.circle(8, 4, 2, 0xFFFFE8A0, 255);
                break;
            }
            case 'x': return lever(th, false);
            case 'X': return target;
            case 'S': { // a market stall with a striped awning
                g = canvas(16, 26);
                g.fill(0, 14, 16, 12, 0xFF8A5A2A);
                g.fill(1, 15, 14, 3, 0xFFFFA040);
                g.fill(3, 15, 3, 2, 0xFFE83A2A);
                g.fill(9, 15, 3, 2, 0xFF5AB04A);
                for (int x = 0; x < 16; x += 4) {
                    g.fill(x, 0, 2, 10, 0xFFE83A3A);
                    g.fill(x + 2, 0, 2, 10, 0xFFF8F0E0);
                }
                g.fill(0, 10, 16, 2, 0xFFB82A2A);
                g.fill(1, 12, 1, 3, 0xFF5A3A1A);
                g.fill(14, 12, 1, 3, 0xFF5A3A1A);
                break;
            }
            case 'B': { // a bookshelf
                g = canvas(16, 26);
                g.fill(0, 0, 16, 26, 0xFF5A3418);
                int[] bc = {0xFFC83A3A, 0xFF3A6AC8, 0xFF3AA84A, 0xFFE0B040, 0xFF8A4AC8};
                for (int r = 0; r < 3; r++) {
                    g.fill(1, 2 + r * 8, 14, 6, 0xFF2A1A0A);
                    for (int i = 0; i < 6; i++) g.fill(2 + i * 2, 3 + r * 8 + (i % 3 == 0 ? 1 : 0), 2, 5 - (i % 3 == 0 ? 1 : 0), bc[(i + r * 2) % 5]);
                }
                break;
            }
            case 'k': { // a desk
                g = canvas(16, 16);
                g.fill(0, 4, 16, 8, 0xFF9A6A3A);
                g.fill(0, 4, 16, 2, 0xFFC08A4A);
                g.fill(1, 12, 2, 4, 0xFF6A3A1A);
                g.fill(13, 12, 2, 4, 0xFF6A3A1A);
                g.fill(4, 2, 6, 3, 0xFFF4F4F0);
                break;
            }
            case 'L': { // a street lamp
                g = canvas(10, 32);
                g.fill(4, 6, 2, 26, 0xFF2A2A34);
                g.fill(1, 0, 8, 6, 0xFF2A2A34);
                g.fill(2, 1, 6, 4, 0xFFFFE8A0);
                g.fill(2, 30, 6, 2, 0xFF2A2A34);
                break;
            }
            case 'w': { // a windmill of the salt pans
                g = canvas(24, 40);
                g.fill(6, 14, 12, 26, 0xFFF0E8D8);
                g.fill(6, 14, 3, 26, 0xFFD8CCB8);
                g.fill(5, 10, 14, 5, 0xFFB0603A);
                g.fill(10, 30, 4, 10, 0xFF6A3A1A);
                for (int i = 0; i < 4; i++) {
                    double a = Math.PI / 4 + i * Math.PI / 2;
                    for (int r = 2; r < 12; r++) g.fill(12 + (int) (Math.cos(a) * r), 12 + (int) (Math.sin(a) * r), 2, 2, 0xFFE8E0D0);
                }
                g.circle(12, 12, 2, 0xFF5A3A1A, 255);
                break;
            }
            case 'h': return fountain;
            case 'C': return chest;
            case 'g': return gate;
            case 'P': { // a boat pulled up on the beach / a barrel
                g = canvas(16, 16);
                g.fill(2, 3, 12, 12, 0xFF8A5A2A);
                g.fill(2, 3, 12, 2, 0xFFB0804A);
                g.fill(2, 8, 12, 1, 0xFF5A3A1A);
                g.fill(2, 12, 12, 1, 0xFF5A3A1A);
                break;
            }
            default:
                g = canvas(16, 16);
                g.fill(2, 2, 12, 12, 0xFFFF00FF);
        }
        return toSprite(g);
    }

    /** Can't be walked on. */
    static boolean solid(char c) {
        return "#~HW^TbRrFfxXSBkLwhCgPinu".indexOf(c) >= 0;
    }

    // ================================================================== sprites
    static void init() {
        if (done) return;
        done = true;
        coin0 = Art.spr(new String[]{".yyy.", "yYwYy", "yYYYy", "yYYYy", ".yyy."}, 'y', 0xFFC88A10, 'Y', 0xFFFFD040, 'w', 0xFFFFFFFF);
        coin1 = Art.spr(new String[]{".y.", "yYy", "yYy", "yYy", ".y."}, 'y', 0xFFC88A10, 'Y', 0xFFFFD040);
        // the blocks: "?" (hit it jumping), a high one (only with the high jump), used, and the student record book (save)
        block = blockSprite(0xFFE8A82A, 0xFFFFD860, 0xFF9A6A10, "?");
        blockHigh = blockSprite(0xFF8A4AD8, 0xFFC08AFF, 0xFF4A2A8A, "!");
        blockUsed = blockSprite(0xFF8A6A4A, 0xFFA88A6A, 0xFF5A4030, null);
        Gfx g = canvas(16, 16);
        g.fill(1, 1, 14, 14, 0xFF101018);
        g.fill(2, 2, 12, 12, 0xFFB82A3A);
        g.fill(2, 2, 2, 12, 0xFF8A1A2A);
        g.fill(5, 4, 7, 1, 0xFFFFD040);
        g.fill(5, 6, 7, 1, 0xFFFFD040);
        g.text("U", 6, 7, 0xFFFFE070);
        g.fill(13, 3, 1, 10, 0xFFF4F0E0);
        notebook = toSprite(g);
        g = canvas(16, 14);
        g.fill(1, 3, 14, 11, 0xFF5A3418);
        g.fill(2, 4, 12, 9, 0xFFA8642E);
        g.fill(1, 0, 14, 5, 0xFF7A4418);
        g.fill(2, 1, 12, 3, 0xFFC08040);
        g.fill(1, 6, 14, 2, 0xFFE0B040);
        g.fill(7, 6, 2, 4, 0xFFFFE070);
        chest = toSprite(g);
        g = canvas(16, 14);
        g.fill(1, 3, 14, 11, 0xFF5A3418);
        g.fill(2, 4, 12, 9, 0xFF3A2410);
        g.fill(1, 0, 14, 3, 0xFF7A4418);
        g.fill(4, 6, 8, 3, 0xFFFFD040);
        chestOpen = toSprite(g);
        g = canvas(16, 18);
        g.fill(1, 8, 14, 10, 0xFFB8B0A8);
        g.fill(2, 9, 12, 5, 0xFF4A9AE0);
        g.fill(3, 10, 4, 1, 0xFFC8E8FF);
        g.fill(7, 2, 2, 8, 0xFFB8B0A8);
        g.fill(6, 0, 4, 3, 0xFF8AC8F8);
        g.fill(1, 16, 14, 2, 0xFF8A8078);
        fountain = toSprite(g);
        g = canvas(12, 14);
        g.fill(2, 10, 8, 4, 0xFF5A5A66);
        g.fill(5, 2, 2, 9, 0xFF8A8A9A);
        g.circle(4, 3, 2, 0xFFE83A3A, 255);
        leverOff = toSprite(g);
        g = canvas(12, 14);
        g.fill(2, 10, 8, 4, 0xFF5A5A66);
        g.fill(5, 2, 2, 9, 0xFF8A8A9A);
        g.circle(8, 3, 2, 0xFF3AE05A, 255);
        leverOn = toSprite(g);
        g = canvas(14, 16);
        g.fill(6, 10, 2, 6, 0xFF6A4A2A);
        g.circle(7, 6, 6, 0xFFF4F0E0, 255);
        g.circle(7, 6, 4, 0xFFE83A3A, 255);
        g.circle(7, 6, 2, 0xFFF4F0E0, 255);
        target = toSprite(g);
        g = canvas(14, 16);
        g.fill(6, 10, 2, 6, 0xFF6A4A2A);
        g.circle(7, 6, 6, 0xFFF4F0E0, 255);
        g.circle(7, 6, 4, 0xFF3AE05A, 255);
        g.circle(7, 6, 2, 0xFFF4F0E0, 255);
        targetHit = toSprite(g);
        g = canvas(16, 20);
        g.fill(0, 0, 16, 3, 0xFF4A4A56);
        for (int x = 1; x < 16; x += 4) g.fill(x, 0, 2, 20, 0xFF6A6A7A);
        g.fill(0, 10, 16, 2, 0xFF4A4A56);
        gate = toSprite(g);
        drop = Art.raw(new String[]{".b.", "bBb", "bBb", ".b."}, 'b', 0xFF3A8AE8, 'B', 0xFFC8E8FF);
        // the blue bus to the next town
        g = canvas(48, 26);
        g.fill(0, 2, 48, 18, 0xFF2A5AB0);
        g.fill(0, 2, 48, 3, 0xFF5A8AE0);
        for (int x = 4; x < 44; x += 9) g.fill(x, 6, 7, 6, 0xFFC8E8FF);
        g.fill(0, 14, 48, 2, 0xFFF4F0E0);
        g.circle(10, 21, 4, 0xFF101018, 255);
        g.circle(38, 21, 4, 0xFF101018, 255);
        g.circle(10, 21, 1, 0xFFB8B8C0, 255);
        g.circle(38, 21, 1, 0xFFB8B8C0, 255);
        bus = toSprite(g);
        // Bip, the little drone of Garbo's lab: a round body, one eye, two spinning rotors
        Object[] dp = {'w', 0xFFE8ECF4, 'W', 0xFFB0B8C8, 'k', 0xFF1A1A2A, 'e', 0xFF7AE8FF, 'E', 0xFFFFFFFF, 'r', 0xFF8A94A8, 'y', 0xFFFFC040};
        drone0 = Art.spr(new String[]{
                "rrrr....rrrr",
                "...k....k...",
                "..kwwwwwwk..",
                ".kwwwwwwwWk.",
                ".kwweeeEwWk.",
                ".kwwekkewWk.",
                ".kwweeeewWk.",
                "..kWWWWWWk..",
                "...ky..yk...",
                "....k..k....",
        }, dp);
        drone1 = Art.spr(new String[]{
                ".rr......rr.",
                "...k....k...",
                "..kwwwwwwk..",
                ".kwwwwwwwWk.",
                ".kwweeeEwWk.",
                ".kwwekkewWk.",
                ".kwweeeewWk.",
                "..kWWWWWWk..",
                "...ky..yk...",
                "....k..k....",
        }, dp);
        // Garbo's hairdryer (the "soffio caldo")
        phon = Art.spr(new String[]{
                "..........",
                ".kkkkkk...",
                "kppppppkoo",
                "kpPpppppko",
                "kppppppkoo",
                ".kkkpkk...",
                "...kpk....",
                "...kpk....",
                "...kkk....",
        }, 'k', 0xFF1A1A2A, 'p', 0xFFE86AA8, 'P', 0xFFFFB0D8, 'o', 0xFFFFA040);
        crystal = Art.spr(new String[]{
                "..c..",
                ".cCc.",
                "cCwCc",
                "cCCCc",
                "cCCCc",
                ".cCc.",
                "..c..",
        }, 'c', 0xFF3A7AE8, 'C', 0xFF8AE8FF, 'w', 0xFFFFFFFF);
        sticker = Art.spr(new String[]{
                "wwwwwww",
                "wbbbbbw",
                "wbyyybw",
                "wbykybw",
                "wbyyybw",
                "wbrrrbw",
                "wwwwwww",
        }, 'w', 0xFFFFFFFF, 'b', 0xFF3A6AE8, 'y', 0xFFFFD8A0, 'k', 0xFF2A1A10, 'r', 0xFFE83A3A);
        // a nerve knot inside Andrea: hit it (hammer) and the giant moves
        g = canvas(14, 16);
        g.fill(6, 8, 2, 8, 0xFFE8C040);
        g.fill(2, 12, 10, 2, 0xFFE8C040);
        g.circle(7, 6, 5, 0xFFC89A20, 255);
        g.circle(7, 6, 3, 0xFFFFE070, 255);
        nerveOff = toSprite(g);
        g = canvas(14, 16);
        g.fill(6, 8, 2, 8, 0xFFFFF0A0);
        g.fill(2, 12, 10, 2, 0xFFFFF0A0);
        g.circle(7, 6, 6, 0xFFFFFFFF, 255);
        g.circle(7, 6, 4, 0xFF7AE8FF, 255);
        nerveOn = toSprite(g);
        // a switch closed in the ice (hot air frees it) / free
        g = canvas(14, 18);
        g.fill(5, 12, 4, 6, 0xFF5A5A66);
        g.circle(7, 9, 4, 0xFFE83A3A, 255);
        g.fill(0, 2, 14, 16, 0xFF8AC8F0);
        g.fill(1, 3, 12, 14, 0xFFB8E4FF);
        g.circle(7, 10, 3, 0xFFC86A8A, 255);
        g.fill(2, 4, 3, 2, 0xFFFFFFFF);
        target = toSprite(g);
        g = canvas(14, 18);
        g.fill(5, 12, 4, 6, 0xFF5A5A66);
        g.circle(7, 9, 4, 0xFF3AE05A, 255);
        g.circle(6, 8, 1, 0xFFC8FFD0, 255);
        g.fill(1, 16, 12, 2, 0xFF8AC8F0);
        targetHit = toSprite(g);
    }

    private static Sprite blockSprite(int c, int lt, int dk, String mark) {
        Gfx g = canvas(16, 16);
        g.fill(0, 0, 16, 16, 0xFF101018);
        g.fill(1, 1, 14, 14, dk);
        g.fill(1, 1, 13, 13, c);
        g.fill(1, 1, 13, 1, lt);
        g.fill(1, 1, 1, 13, lt);
        g.pset(3, 3, lt);
        g.pset(12, 3, dk);
        g.pset(3, 12, dk);
        g.pset(12, 12, dk);
        if (mark != null) {
            g.text(mark, 6, 5, dk);
            g.text(mark, 5, 4, 0xFFFFFFFF);
        }
        return toSprite(g);
    }

    // ================================================================== the people of the villages
    /** skin, hair, style (0 short, 1 long, 2 bald, 3 headscarf, 4 cap, 5 curly), top, bottom, extra (0 none, 1 apron, 2 beard, 3 glasses, 4 moustache) */
    static Sprite[] person(int skin, int hair, int style, int top, int bottom, int extra) {
        Sprite[] out = new Sprite[2];
        for (int f = 0; f < 2; f++) {
            Gfx g = canvas(14, 24);
            int ol = 0xFF1A1014, sk = skin, skS = Gfx.shade(skin, 0.85f);
            int by = f == 1 ? 1 : 0;
            // legs and shoes
            g.fill(4, 18, 2, 5, bottom);
            g.fill(8, 18, 2, 5, bottom);
            g.fill(3, 22, 3, 2, ol);
            g.fill(8, 22, 3, 2, ol);
            // body
            g.fill(3, 11 + by, 8, 8 - by, top);
            g.fill(3, 11 + by, 8, 1, Gfx.mix(top, 0xFFFFFFFF, 0.25f));
            g.fill(1, 12 + by, 2, 5, top);
            g.fill(11, 12 + by, 2, 5, top);
            g.fill(1, 17 + by, 2, 2, sk);
            g.fill(11, 17 + by, 2, 2, sk);
            if (extra == 1) g.fill(4, 13 + by, 6, 6, 0xFFF4F0E8);
            // head
            g.fill(3, 2 + by, 8, 9, sk);
            g.fill(3, 9 + by, 8, 2, skS);
            g.pset(5, 6 + by, ol);
            g.pset(8, 6 + by, ol);
            if (f == 0) {
                g.pset(5, 5 + by, ol);
                g.pset(8, 5 + by, ol);
            }
            g.fill(6, 9 + by, 2, 1, Gfx.shade(skin, 0.6f));
            if (extra == 2) g.fill(3, 8 + by, 8, 4, hair);
            if (extra == 3) {
                g.fill(4, 6 + by, 3, 1, ol);
                g.fill(7, 6 + by, 3, 1, ol);
            }
            if (extra == 4) g.fill(4, 8 + by, 6, 1, hair);
            switch (style) {
                case 1: g.fill(2, 1 + by, 10, 3, hair); g.fill(2, 3 + by, 2, 9, hair); g.fill(10, 3 + by, 2, 9, hair); break;
                case 2: g.fill(2, 4 + by, 1, 3, hair); g.fill(11, 4 + by, 1, 3, hair); break;
                case 3: g.fill(2, 1 + by, 10, 4, hair); g.fill(2, 4 + by, 2, 6, hair); g.fill(10, 4 + by, 2, 6, hair); g.fill(5, 10 + by, 4, 2, hair); break;
                case 4: g.fill(2, 1 + by, 10, 3, hair); g.fill(1, 3 + by, 7, 1, hair); break;
                case 5: for (int i = 0; i < 5; i++) g.circle(3 + i * 2, 2 + by + (i % 2), 2, hair, 255); break;
                default: g.fill(2, 1 + by, 10, 3, hair); g.fill(2, 3 + by, 1, 3, hair); g.fill(11, 3 + by, 1, 3, hair); break;
            }
            out[f] = toSprite(g).outlined(ol);
        }
        return out;
    }

    // ================================================================== the giants (battles of Andrea Gigante)
    /** the Brumanti's drill: an icy machine on tracks with a drill in front (facing left) */
    static Sprite giantDrill(int f) {
        Gfx g = canvas(64, 46);
        int body = 0xFF6A8AB0, dark = 0xFF3A5070, lt = 0xFFB8D8F0, ice = 0xFFE0F4FF;
        // tracks
        g.fill(10, 36, 50, 10, 0xFF22262E);
        for (int x = 12 + (f % 2) * 3; x < 58; x += 6) g.fill(x, 38, 3, 6, 0xFF4A505A);
        g.circle(14, 41, 5, 0xFF3A3E48, 255);
        g.circle(55, 41, 5, 0xFF3A3E48, 255);
        // body and cabin
        g.fill(14, 14, 46, 23, dark);
        g.fill(15, 15, 44, 20, body);
        g.fill(15, 15, 44, 3, lt);
        g.fill(36, 4, 18, 12, dark);
        g.fill(37, 5, 16, 10, body);
        g.fill(40, 7, 10, 6, 0xFF8AF0FF);
        g.fill(42, 8, 3, 2, 0xFFFFFFFF);
        // the chimney of fog
        g.fill(52, 0, 5, 6, dark);
        for (int k = 0; k < 3; k++) g.circle(54 + k * 2 - f % 2, -2 - k * 2, 3, 0xFFE8EEF4, 200);
        // rivets, the eye of the machine
        for (int x = 18; x < 58; x += 8) g.pset(x, 24, lt);
        g.circle(24, 24, 4, 0xFF101018, 255);
        g.circle(24, 24, 2, 0xFF5AF0FF, 255);
        // the drill, turning
        for (int k = 0; k < 14; k++) {
            int hgt = 18 - k;
            int col = ((k + f) % 3 == 0) ? ice : ((k + f) % 3 == 1 ? lt : body);
            g.fill(1 + k, 26 - hgt / 2, 1, Math.max(1, hgt), col);
        }
        return toSprite(g).outlined(0xFF101018);
    }

    /** the Golem of hoarfrost: a heap of ice blocks with glowing eyes */
    static Sprite giantGolem(int f) {
        Gfx g = canvas(52, 60);
        int a = 0xFFA8D8F0, b = 0xFF6AA8D0, c = 0xFFE8F8FF, d = 0xFF3A6A90;
        int arm = f % 2 == 0 ? 0 : 3;
        g.fill(12, 40, 11, 20, b);
        g.fill(29, 40, 11, 20, b);
        g.fill(10, 16, 32, 28, a);
        g.fill(10, 16, 32, 4, c);
        g.fill(12, 2, 28, 18, a);
        g.fill(12, 2, 28, 3, c);
        g.fill(0, 18 + arm, 10, 26, b);
        g.fill(42, 18 - arm, 10, 26, b);
        g.fill(0, 40 + arm, 12, 8, d);
        g.fill(40, 40 - arm, 12, 8, d);
        g.fill(18, 9, 5, 4, 0xFF101018);
        g.fill(29, 9, 5, 4, 0xFF101018);
        g.fill(19, 10, 3, 2, 0xFF5AF0FF);
        g.fill(30, 10, 3, 2, 0xFF5AF0FF);
        g.fill(20, 16, 12, 2, d);
        for (int k = 0; k < 6; k++) g.fill(14 + k * 4, 24 + (k % 2) * 6, 2, 6, c);
        g.fill(16, 0, 4, 3, c);
        g.fill(32, 0, 4, 3, c);
        return toSprite(g).outlined(0xFF101018);
    }

    /** the Castle of fog: a fortress of the Brumanti walking on fog, with a face */
    static Sprite fogCastle(int f) {
        Gfx g = canvas(72, 72);
        int st = 0xFF8A8AB0, dk = 0xFF5A5A80, lt = 0xFFC8C8E8, win = 0xFF8AF0FF;
        // the fog under it
        for (int k = 0; k < 9; k++) g.circle(6 + k * 8, 66 - (k + f) % 2 * 2, 7, 0xFFE8EEF4, 220);
        g.fill(8, 22, 56, 42, dk);
        g.fill(10, 24, 52, 38, st);
        g.fill(10, 24, 52, 3, lt);
        for (int x = 8; x < 64; x += 8) g.fill(x, 18, 5, 6, st);
        // towers
        g.fill(0, 10, 14, 54, dk);
        g.fill(58, 10, 14, 54, dk);
        g.fill(1, 11, 12, 52, st);
        g.fill(59, 11, 12, 52, st);
        g.fill(0, 4, 14, 7, 0xFF4A3A7A);
        g.fill(58, 4, 14, 7, 0xFF4A3A7A);
        g.fill(5, 0, 4, 5, 0xFF4A3A7A);
        g.fill(63, 0, 4, 5, 0xFF4A3A7A);
        // the face: two windows for eyes, a gate for a mouth
        boolean blink = f % 6 == 5;
        g.fill(20, 32, 10, blink ? 2 : 8, win);
        g.fill(42, 32, 10, blink ? 2 : 8, win);
        g.fill(22, 34, 3, 3, 0xFFFFFFFF);
        g.fill(44, 34, 3, 3, 0xFFFFFFFF);
        g.fill(28, 46, 16, 16, 0xFF1A1428);
        for (int x = 29; x < 44; x += 3) g.fill(x, 46, 1, 14 - (f % 2) * 3, 0xFF8A8AA0);
        g.fill(4, 20, 4, 6, win);
        g.fill(64, 20, 4, 6, win);
        return toSprite(g).outlined(0xFF101018);
    }
}
