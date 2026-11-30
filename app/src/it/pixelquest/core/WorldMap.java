package it.pixelquest.core;

/** The overworld map: the four towns of the prologue, then the University of Palermo. */
public final class WorldMap {
    static final int MW = 2340, MH = 224, UNI_X = 1220, UNI_W = 370;
    static final int[][] NODES = {
            {40, 150}, {100, 104}, {165, 146}, {238, 98},
            {335, 140}, {398, 172}, {462, 124}, {540, 96},
            {636, 150}, {696, 110}, {758, 154}, {838, 100},
            {936, 146}, {998, 104}, {1066, 150}, {1150, 96},
            // the real game: University of Palermo
            {1262, 152}, {1314, 108}, {1372, 140}, {1428, 100}, {1488, 150}, {1556, 96},
            {1632, 150}, {1688, 106}, {1748, 146}, {1806, 100}, {1866, 152}, {1930, 98},
            {2004, 148}, {2060, 104}, {2120, 150}, {2178, 100}, {2238, 148}, {2300, 96}};

    /**
     * The special world (Trapani and the KFC), under the map: the road splits after Naso, going down. Its nodes are
     * levels 34..39; the area is drawn {@link #MH} pixels below the main strip.
     */
    static final int SP = Save.SPECIAL_FIRST, SP_X = 1100, SP_W = 660;
    static final int[][] SP_NODES = {
            {1200, MH + 92}, {1270, MH + 150}, {1340, MH + 96},
            {1450, MH + 150}, {1530, MH + 100}, {1620, MH + 150}};
    /** the road down from Naso: from node 15 to the first node of the special world */
    static final int[][] FORK = {{1150, 96}, {1172, 140}, {1188, 196}, {1194, MH + 6}, {1198, MH + 50}, {1200, MH + 92}};
    /** the signposts (tap them to take the road): on the main map, and in the special world back up */
    static final int SIGN_X = 1200, SIGN_Y = 150, BACK_X = 1160, BACK_Y = MH + 52;

    static int totalGems() {
        int n = 0;
        for (int i = 0; i < Levels.count(); i++) if (!Levels.get(i).boss) n += 3;
        return n;
    }

    static int nx(int i) {
        return i < SP ? NODES[i][0] : SP_NODES[i - SP][0];
    }

    static int ny(int i) {
        return i < SP ? NODES[i][1] : SP_NODES[i - SP][1];
    }

    static int regionOf(float bx) {
        if (bx < UNI_X) return Math.max(0, Math.min(3, (int) (bx / 300)));
        return Math.min(6, 4 + (int) ((bx - UNI_X) / UNI_W));
    }

    private final Game game;
    private Sprite bg, bgSp;
    int cur, target;
    float iconX, iconY;
    int moveFrom = -1, moveT, moveLen;
    boolean pendingAdvance;
    float cam, camY;
    int t;

    WorldMap(Game g) {
        this.game = g;
        cur = target = startNode();
        iconX = nx(cur);
        iconY = ny(cur);
    }

    private int startNode() {
        int n = game.save.lastNode;
        if (game.save.open(n)) return n;
        return Math.max(0, Math.min(game.save.unlocked, NODES.length - 1));
    }

    void enter() {
        if (bg == null) bg = buildBackground();
        if (bgSp == null) bgSp = buildSpecial();
        cur = target = startNode();
        iconX = nx(cur);
        iconY = ny(cur);
        moveFrom = -1;
        if (pendingAdvance) {
            int nxt = cur < SP ? cur + 1 : cur + 1;
            if ((cur < SP && nxt < SP || cur >= SP && nxt < Save.LEVELS) && game.save.open(nxt)) target = nxt;
        }
        pendingAdvance = false;
        snapCamera();
    }

    private void snapCamera() {
        cam = camTargetX();
        camY = camTargetY();
    }

    private float camTargetY() {
        return Math.max(0, Math.min(MH, (iconY - 176) * MH / 96f));
    }

    private float camTargetX() {
        if (iconY > MH - 30) return Math.max(SP_X, Math.min(SP_X + SP_W - game.W, iconX - game.W / 2f));
        return Math.max(0, Math.min(MW - game.W, iconX - game.W / 2f));
    }

    /** The next node on the way from {@code from} to {@code to} (the map is a line with one branch at Naso). */
    private static int step(int from, int to) {
        boolean fs = from >= SP, ts = to >= SP;
        int fork = LevelDef.PROLOGUE_LEVELS - 1;
        if (fs == ts) return from + (to > from ? 1 : -1);
        if (!fs) return from == fork ? SP : from + (fork > from ? 1 : -1); // down the branch
        return from == SP ? fork : from - 1; // back up to Naso
    }

    /** Points of the road between two neighbouring nodes. */
    private static int[][] road(int a, int b) {
        int fork = LevelDef.PROLOGUE_LEVELS - 1;
        if (a == fork && b == SP) return FORK;
        if (a == SP && b == fork) {
            int[][] r = new int[FORK.length][];
            for (int i = 0; i < FORK.length; i++) r[i] = FORK[FORK.length - 1 - i];
            return r;
        }
        return new int[][]{{nx(a), ny(a)}, {nx(b), ny(b)}};
    }

    private static float roadLen(int[][] r) {
        float len = 0;
        for (int i = 1; i < r.length; i++) len += (float) StrictMath.hypot(r[i][0] - r[i - 1][0], r[i][1] - r[i - 1][1]);
        return len;
    }

    /** A point at distance d along the road. */
    private static float[] along(int[][] r, float d) {
        for (int i = 1; i < r.length; i++) {
            float l = (float) StrictMath.hypot(r[i][0] - r[i - 1][0], r[i][1] - r[i - 1][1]);
            if (d <= l || i == r.length - 1) {
                float k = l == 0 ? 1 : Math.min(1, d / l);
                return new float[]{r[i - 1][0] + (r[i][0] - r[i - 1][0]) * k, r[i - 1][1] + (r[i][1] - r[i - 1][1]) * k};
            }
            d -= l;
        }
        return new float[]{r[r.length - 1][0], r[r.length - 1][1]};
    }

    private boolean forkOpen() {
        return game.save.open(SP);
    }

    // ------------------------------------------------------------------ update
    void update() {
        t++;
        Input in = game.input;
        TouchControls tc = game.touch;
        Save sv = game.save;
        int fork = LevelDef.PROLOGUE_LEVELS - 1;
        if (moveFrom < 0) {
            if (in.backP || in.bP) {
                game.openMapMenu();
                return;
            }
            if (cur < SP) {
                if (in.rightP && cur < sv.unlocked && cur < NODES.length - 1) target = cur + 1;
                if (in.leftP && cur > 0) target = cur - 1;
                if (in.downP && cur == fork && forkOpen()) target = SP;
            } else {
                if (in.rightP && cur < Save.LEVELS - 1 && sv.open(cur + 1)) target = cur + 1;
                if (in.leftP) target = cur > SP ? cur - 1 : fork;
                if (in.upP && cur == SP) target = fork;
            }
            if (in.aP) {
                game.playLevel(cur);
                return;
            }
            if (in.cP) {
                Sfx.play(Sfx.CONFIRM);
                game.openSelect();
                return;
            }
            for (float[] tp : tc.releaseTaps) {
                // only real taps (no drag) count, and a finger on the arrows / pad / buttons is not a tap on the map
                if (tp.length > 2 && tp[2] != 0) continue;
                float mx = tp[0] + cam, my = tp[1] + camY;
                for (int i = 0; i < Save.LEVELS; i++) {
                    if (!sv.open(i)) continue;
                    float dx = mx - nx(i), dy = my - ny(i);
                    if (dx * dx + dy * dy < 16 * 16) {
                        if (i == cur) {
                            game.playLevel(cur);
                            return;
                        }
                        target = i;
                    }
                }
                if (forkOpen() && Math.abs(mx - SIGN_X) < 16 && Math.abs(my - (SIGN_Y - 8)) < 14 && cur < SP) target = SP;
                if (Math.abs(mx - BACK_X) < 16 && Math.abs(my - (BACK_Y - 8)) < 14 && cur >= SP) target = fork;
            }
            if (target != cur) {
                moveFrom = cur;
                cur = step(cur, target);
                moveT = 0;
                moveLen = Math.max(18, Math.round(roadLen(road(moveFrom, cur)) / 4f));
                Sfx.play(Sfx.SELECT);
            }
        } else {
            moveT++;
            float k = Math.min(1, moveT / (float) moveLen);
            float sk = k * k * (3 - 2 * k);
            int[][] r = road(moveFrom, cur);
            float[] p = along(r, sk * roadLen(r));
            iconX = p[0];
            iconY = p[1] - (float) StrictMath.sin(k * Math.PI) * (moveLen > 18 ? 3 : 6);
            if (k >= 1) {
                moveFrom = -1;
                iconX = nx(cur);
                iconY = ny(cur);
                sv.lastNode = cur;
                if (cur == SP && !sv.seenSpecial) { // the first time down the road: the story of Andrea Giorgio
                    sv.seenSpecial = true;
                    sv.store();
                    game.go(Game.STORY, 2);
                }
            }
        }
        if (cur == fork && moveFrom < 0 && forkOpen() && !sv.seenFork) {
            sv.seenFork = true;
            sv.store();
        }
        cam += (camTargetX() - cam) * 0.1f;
        camY += (camTargetY() - camY) * 0.15f;
    }

    // ------------------------------------------------------------------ render
    void render(Gfx g) {
        int c = Math.round(cam), cy = Math.round(camY);
        g.blit(bg, -c, -cy);
        if (cy > 0) {
            g.fill(0, MH - cy, g.w, g.h, 0xFF3A8AD0);
            g.blit(bgSp, SP_X - c, MH - cy);
        }
        // animated lava glow over Naso
        for (int k = 0; k < 14; k++) {
            int sx = (k * 89 + t / 2) % MW, sy = 30 + (k * 61) % 170;
            int region = sx / 300;
            if (region == 3 && (t / 8 + k) % 3 == 0) g.pset(sx - c, sy - cy, 0xFFFF9A3A);
        }
        Save s = game.save;
        // roads
        for (int i = 0; i < NODES.length - 1; i++) dots(g, road(i, i + 1), i + 1 <= s.unlocked, c, cy);
        dots(g, FORK, forkOpen(), c, cy);
        for (int i = SP; i < Save.LEVELS - 1; i++) dots(g, road(i, i + 1), s.open(i + 1), c, cy);
        // signposts of the branch
        sign(g, SIGN_X - c, SIGN_Y - cy, "TRAPANI", true, forkOpen());
        sign(g, BACK_X - c, BACK_Y - cy, "NASO", false, true);
        // nodes (with the secret treasures, once Andrea Giorgio can look for them)
        boolean treasures = s.giorgioUnlocked();
        for (int i = 0; i < Save.LEVELS; i++) {
            int x = nx(i) - c, y = ny(i) - cy;
            if (x < -20 || x > g.w + 20 || y < -20 || y > g.h + 20) continue;
            boolean boss = Levels.get(i).boss, done = s.isCleared(i), open = s.open(i);
            Sprite sp = boss ? (done ? Art.castleDone : Art.castle) : (done ? Art.nodeDone : Art.node);
            g.blit(sp, x - sp.w / 2, y - sp.h / 2 + (boss ? -4 : 0), false, open ? 255 : 120, 0);
            if (!open) g.blit(Art.lock, x - 3, y - 4);
            int gr = s.grades[i];
            if (gr > 0) {
                int[] gc = {0xFFFFFFFF, 0xFFB0B0C0, 0xFF8AD0FF, 0xFF7CFF7C, 0xFFFFB040, 0xFFFFE040};
                g.textO(Save.GRADE_NAMES[gr], x + 7, y - 12, gc[gr], 0xFF000000, 1);
            }
            int gm = s.gems(i);
            if (open && !boss)
                for (int k = 0; k < 3; k++) g.fill(x - 5 + k * 4, y + 6, 3, 3, (gm & (1 << k)) != 0 ? 0xFF6AC8FF : 0xFF2A2A3A);
            if (open && treasures && Levels.get(i).hasSecret()) miniChest(g, x + 7, y - 1, (s.secrets & (1L << i)) != 0);
        }
        if (UNI_X - c > -260 && UNI_X - c < game.W && cy < MH)
            g.textO("IL VERO GIOCO: UNIPA", UNI_X - c + 10, 40 - cy, 0xFFFFE070, 0xFF5A1A2A, 1);
        int[] townCol = {0xFFFFFFFF, 0xFFFFF0C0, 0xFFE8F4FF, 0xFFFFC080};
        for (int r = 0; r < 4; r++) { // the four towns of the journey
            int tx = r * 300 + 8 - c;
            if (tx > -200 && tx < game.W && cy < MH) g.textO(Theme.get(r).name, tx, 40 - cy, townCol[r], 0xFF1A1A2A, 1);
        }
        if (cy > 0) {
            g.textO("TRAPANI", SP_X + 30 - c, MH + 190 - cy, 0xFFFFFFFF, 0xFF1A1A2A, 1);
            g.textO("KFC", SP_X + 500 - c, MH + 190 - cy, 0xFFFFFFFF, 0xFF6A1A1A, 1);
        }
        // hero icon: Andrea Giorgio in the special world
        Hero hero = cur >= SP && (moveFrom < 0 || moveFrom >= SP || iconY > MH) ? Hero.GIORGIO : game.hero();
        Sprite icon = hero.icon;
        int bob = moveFrom < 0 ? (int) Math.round(StrictMath.sin(t * 0.12) * 2) : 0;
        g.fillA((int) iconX - c - 6, (int) iconY - cy + 1, 12, 3, 0xFF000000, 90);
        g.blit(icon, (int) iconX - c - icon.w / 2, (int) iconY - cy - icon.h - 2 + bob);

        // top info bar
        LevelDef d = Levels.get(cur);
        g.fillA(0, 0, game.W, 36, 0xFF000000, 150);
        String world = d.special() ? "MONDO SPECIALE: " + Theme.get(d.themeId()).name : "MONDO " + (d.world + 1) + ": " + Theme.get(d.world).name;
        g.textO(world, 6, 5, 0xFFFFE070, 0xFF000000, 1);
        g.textO(d.code + "  " + d.name, 6, 19, 0xFFFFFFFF, 0xFF000000, 1);
        int nx = 6 + Gfx.textW(d.code + "  " + d.name, 1) + 8;
        if (!d.boss) for (int k = 0; k < 3; k++) g.blit((s.gems(cur) & (1 << k)) != 0 ? Art.hudGem : Art.hudGemEmpty, nx + k * 14, 15);
        else if (s.isCleared(cur)) g.textO("\u0006 SCONFITTO", nx, 19, 0xFF7CFF7C, 0xFF000000, 1);
        if (s.grades[cur] > 0) g.textO("GRADO " + Save.GRADE_NAMES[s.grades[cur]], nx + 48, 19, 0xFFFFE070, 0xFF000000, 1);
        if (treasures && d.hasSecret()) {
            boolean found = (s.secrets & (1L << cur)) != 0;
            int tx = 6 + Gfx.textW(world, 1) + 10;
            miniChest(g, tx, 5, found);
            g.textO(found ? "TESORO TROVATO" : "TESORO NASCOSTO", tx + 10, 5, found ? 0xFFFFE070 : 0xFFB0B0C0, 0xFF000000, 1);
        }
        // right: lives / coins / gems
        int rx = game.W - 120;
        g.blit(hero.icon, rx, 3);
        g.textO("x" + s.lives, rx + 17, 8, 0xFFFFFFFF, 0xFF000000, 1);
        g.blit(Art.hudCoin, rx + 40, 3);
        g.textO("" + s.totalCoins, rx + 53, 7, 0xFFFFE070, 0xFF000000, 1);
        g.blit(Art.hudGem, rx + 78, 2);
        g.textO(s.totalGems() + "/" + totalGems(), rx + 92, 7, 0xFF8AD0FF, 0xFF000000, 1);
        g.textO(hero.name, rx - 30 + 10, 21, 0xFFC0C0E0, 0xFF000000, 1);
        // the fork: how to take the other road
        int fork = LevelDef.PROLOGUE_LEVELS - 1;
        if (moveFrom < 0 && forkOpen() && cur == fork && (t / 30) % 4 != 3)
            g.textC("GI\u00d9 O TOCCA IL CARTELLO: IL MONDO SPECIALE DI ANDREA GIORGIO", game.W / 2, 40, 0xFFFFE070, 0xFF000000, 1);
        if (moveFrom < 0 && cur == SP)
            g.textC("SINISTRA O TOCCA IL CARTELLO: TORNI A NASO", game.W / 2, 40, 0xFFC0E0FF, 0xFF000000, 1);

        // controls
        TouchControls tc = game.touch;
        tc.visible = true;
        tc.draw(g, "EROE", true, false);
        float[] A = tc.btnA(), B = tc.btnB();
        g.textC("GIOCA", (int) A[0], (int) (A[1] - A[2] - 10), 0xFFFFFFFF, 0xFF000000, 1);
        g.textC("MENU", (int) B[0], (int) (B[1] - B[2] - 10), 0xFFFFFFFF, 0xFF000000, 1);
    }

    private static void dots(Gfx g, int[][] r, boolean open, int c, int cy) {
        for (int i = 1; i < r.length; i++) {
            int x0 = r[i - 1][0], y0 = r[i - 1][1], x1 = r[i][0], y1 = r[i][1];
            float len = (float) StrictMath.hypot(x1 - x0, y1 - y0);
            for (float d = 6; d < len - 5 || (d < len && i < r.length - 1); d += 6) {
                int px = (int) (x0 + (x1 - x0) * d / len) - c, py = (int) (y0 + (y1 - y0) * d / len) - cy;
                if (px < -4 || px > g.w + 4 || py < -4 || py > g.h + 4) continue;
                g.fill(px - 1, py - 1, 3, 3, Art.OUT);
                g.pset(px, py, open ? 0xFFFFF0C8 : 0xFF6A6A7A);
            }
        }
    }

    /** A wooden signpost with an arrow (down to the special world, or up back to Naso). */
    private static void sign(Gfx g, int x, int y, String label, boolean down, boolean open) {
        if (x < -40 || x > g.w + 40 || y < -30 || y > g.h + 10) return;
        g.fill(x - 1, y - 12, 3, 13, 0xFF6A4424);
        int w = Gfx.textW(label, 1) + 12;
        g.fill(x - w / 2 - 1, y - 22, w + 2, 12, Art.OUT);
        g.fill(x - w / 2, y - 21, w, 10, open ? 0xFFC08A50 : 0xFF8A7A6A);
        g.textC(label + (down ? " \u0019" : " \u0018"), x, y - 19, open ? 0xFFFFFFFF : 0xFFB0B0B0, 0xFF3A2414, 1);
    }

    // --------------------------------------------------------------- background
    /** The special world under the map: Trapani (the old town, the Torre di Ligny, Erice up the mountain) and the KFC. */
    private Sprite buildSpecial() {
        int W = SP_W, H = MH;
        Sprite s = new Sprite(W, H);
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++) {
                boolean city = x > 300;
                float n = Theme.rnd(x / 3, y / 3, 177);
                int base = city ? 0xFFC8C4BC : 0xFFE2CC9A;
                int col = n < 0.18f ? Gfx.shade(base, 0.92f) : n > 0.9f ? Gfx.shade(base, 1.06f) : base;
                s.set(x, y, col);
            }
        // the sea all around Trapani: on the left, at the top (the road comes down from Naso) and at the bottom
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++) {
                int coast = 40 + (int) (StrictMath.sin(y * 0.05) * 8 + StrictMath.sin(y * 0.13) * 3);
                boolean sea = x < coast || y > H - 16 - (int) (StrictMath.sin(x * 0.04) * 3) || (y < 14 && (x < 80 || x > 120));
                if (sea) s.set(x, y, (x * 3 + y * 7) % 29 == 0 ? 0xFF6ABEEA : 0xFF3A8AD0);
            }
        // the peninsula of the old town reaching out to the Torre di Ligny, the houses with domes
        for (int k = 0; k < 40; k++) {
            int hx = 60 + (k * 37) % 220, hy = 30 + (k * 53) % 150;
            if (Math.abs(hx - 100) < 18 && Math.abs(hy - 92) < 18) continue;
            if (Math.abs(hx - 170) < 18 && Math.abs(hy - 150) < 18) continue;
            if (Math.abs(hx - 240) < 18 && Math.abs(hy - 96) < 18) continue;
            int wall = k % 3 == 0 ? 0xFFF0E0C0 : 0xFFE8D0A8;
            for (int yy = -4; yy <= 0; yy++) for (int xx = 0; xx < 6; xx++) s.set(hx + xx, hy + yy, wall);
            for (int xx = -1; xx < 7; xx++) s.set(hx + xx, hy - 5, k % 4 == 0 ? 0xFF3A7AA8 : 0xFFC0603A);
            s.set(hx + 2, hy - 1, 0xFF3E6A4A);
        }
        // Monte Erice up at the top, with its castle and the cable car coming down
        for (int y = 14; y < 70; y++)
            for (int x = 140; x < 230; x++) {
                float d = Math.abs(x - 185) / 45f + (70 - y) / 56f;
                if (d < 1.15f) s.set(x, y, d > 1.0f ? 0xFF5E6A52 : (x + y) % 7 == 0 ? 0xFF6A8A4E : 0xFF7E8A6A);
            }
        for (int xx = 178; xx < 192; xx++) for (int yy = 18; yy < 24; yy++) s.set(xx, yy, 0xFFB89A72);
        for (int xx = 178; xx < 192; xx += 3) s.set(xx, 17, 0xFFB89A72);
        for (int k = 0; k < 40; k++) s.set(200 + k, 26 + k * 2 / 3, 0xFF3A3A44);
        s.set(214, 34, 0xFFD83030);
        s.set(215, 34, 0xFFD83030);
        // salt pans and a windmill by the sea
        for (int k = 0; k < 6; k++)
            for (int yy = 0; yy < 6; yy++)
                for (int xx = 0; xx < 12; xx++) s.set(56 + (k % 3) * 14 + xx, 170 + (k / 3) * 8 + yy, yy == 0 || xx == 0 ? 0xFFB89A6A : 0xFFF0C8D4);
        for (int yy = -8; yy <= 0; yy++) for (int xx = -1; xx <= 1; xx++) s.set(110 + xx, 182 + yy, 0xFFF0E6D0);
        // the Torre di Ligny, at the tip
        for (int yy = 76; yy < 92; yy++) for (int xx = 232; xx < 246; xx++) s.set(xx, yy, xx < 235 ? 0xFF8A6A50 : 0xFFB08A6A);
        for (int xx = 232; xx < 246; xx += 3) s.set(xx, 75, 0xFFB08A6A);
        // the KFC: the newer town, with roads and the restaurant (red and white)
        for (int y = 20; y < H - 16; y++) {
            s.set(330, y, 0xFF6A6A72);
            s.set(331, y, 0xFF6A6A72);
        }
        for (int x = 300; x < W; x++) {
            s.set(x, 124, 0xFF6A6A72);
            s.set(x, 125, 0xFF6A6A72);
        }
        for (int k = 0; k < 24; k++) { // blocks of flats
            int bx = 345 + (k * 41) % 300, by = 30 + (k * 29) % 160;
            if (Math.abs(bx - 350) < 20 && Math.abs(by - 150) < 18 || Math.abs(bx - 430) < 20 && Math.abs(by - 100) < 18
                    || Math.abs(bx - 520) < 26 && Math.abs(by - 150) < 22) continue;
            for (int yy = -6; yy <= 0; yy++) for (int xx = 0; xx < 8; xx++) s.set(bx + xx, by + yy, yy == -6 ? 0xFF9A9AA6 : 0xFFDCD8D0);
            s.set(bx + 2, by - 3, 0xFF4A6A9A);
            s.set(bx + 5, by - 3, 0xFF4A6A9A);
        }
        int kx = 452, ky = 52; // the restaurant: red and white stripes, a bucket on a pole
        for (int yy = 0; yy < 18; yy++)
            for (int xx = 0; xx < 34; xx++) s.set(kx + xx, ky + yy, yy < 6 ? ((xx / 3) % 2 == 0 ? 0xFFD42A2A : 0xFFF8F4EE) : 0xFFF0ECE4);
        for (int xx = 4; xx < 30; xx += 6) for (int yy = 9; yy < 14; yy++) s.set(kx + xx, ky + yy, 0xFF6A8ABA);
        for (int yy = 0; yy < 12; yy++) s.set(kx + 40, ky + 6 + yy, 0xFF5A5A62);
        for (int yy = 0; yy < 6; yy++) for (int xx = 0; xx < 6; xx++) s.set(kx + 37 + xx, ky - 2 + yy, (xx / 2) % 2 == 0 ? 0xFFD42A2A : 0xFFF8F4EE);
        for (int k = 0; k < 6; k++) for (int yy = 0; yy < 4; yy++) s.set(kx + 2 + k * 6, ky + 24 + yy, 0xFFF8F8F8); // parking
        return s;
    }

    private Sprite buildBackground() {
        Sprite s = new Sprite(MW, MH);
        int[][] cols = {
                {0xFF58B048, 0xFF4A9A3E, 0xFF6CC45A},
                {0xFFE8C078, 0xFFD8AA62, 0xFFF4D494},
                {0xFFE4EEF8, 0xFFC4D6EA, 0xFFFFFFFF},
                {0xFF4A3442, 0xFF3A2834, 0xFF5A4252},
                {0xFFD4CCB8, 0xFFBEB6A2, 0xFF7AB86A},
                {0xFFE2D6BA, 0xFFC8BC9E, 0xFFF0E6CC},
                {0xFF2A2A46, 0xFF20203A, 0xFF34345A}};
        for (int y = 0; y < MH; y++)
            for (int x = 0; x < MW; x++) {
                // wavy region borders
                float bx = x + (float) StrictMath.sin(y * 0.07) * 10;
                int r = regionOf(bx);
                int[] c = cols[r];
                float n = Theme.rnd(x / 3, y / 3, 99 + r);
                int col = n < 0.18f ? c[1] : n > 0.9f ? c[2] : c[0];
                s.set(x, y, col);
            }
        // sea at top & bottom edges (frames the map)
        for (int x = 0; x < MW; x++) {
            int top = 22 + (int) (StrictMath.sin(x * 0.05) * 4 + StrictMath.sin(x * 0.013) * 5);
            int bot = MH - 14 - (int) (StrictMath.sin(x * 0.04 + 1) * 4);
            for (int y = 0; y < top; y++) s.set(x, y, y > top - 3 ? 0xFF8AD0F0 : ((x + y * 3) % 23 == 0 ? 0xFF6ABEEA : 0xFF3A8AD0));
            for (int y = bot; y < MH; y++) s.set(x, y, y < bot + 2 ? 0xFF8AD0F0 : ((x * 2 + y) % 19 == 0 ? 0xFF6ABEEA : 0xFF3A8AD0));
        }
        // the University of Palermo: tiled floor grid inside, the building itself as a landmark
        for (int y = 30; y < MH - 16; y++)
            for (int x = UNI_X + UNI_W; x < UNI_X + 2 * UNI_W; x++)
                if (x % 12 == 0 || y % 12 == 0) s.set(x, y, 0xFFCFC2A4);
        Sprite b = Theme.get(4).building, bn = Theme.get(6).buildingNight;
        stampScaled(s, b, UNI_X + UNI_W - 52, 30, 0.6f);
        stampScaled(s, bn, UNI_X + 2 * UNI_W + 120, 30, 0.6f);
        // landmarks of the four towns
        TownArt capo = Theme.get(0).town();
        Sprite cape = capo.capo().sub(0, 0, 150, TownArt.CAPO_HY + 14);
        stampScaled(s, cape, 176, MH - 14 - (int) (TownArt.CAPO_HY * 0.3f), 0.3f); // the cape on the coast at the bottom
        stampScaled(s, Theme.get(1).town().erice(), 330, 46, 0.2f);
        stampScaled(s, Theme.get(2).town().basilica(), 772, 46, 0.3f);
        stampScaled(s, Theme.get(3).town().nasoTown(), 1060, 120, 0.28f);
        // lava from Stromboli flowing through Naso
        for (int y = 30; y < MH - 16; y++) {
            int rx = 1010 + (int) (StrictMath.sin(y * 0.06) * 30);
            for (int x = rx; x < rx + 5; x++) s.set(x, y, (x + y) % 5 == 0 ? 0xFFFFD050 : 0xFFE8501A);
        }
        // decorations
        java.util.Random rnd = new java.util.Random(42);
        for (int k = 0; k < 220; k++) {
            int x = rnd.nextInt(MW), y = 34 + rnd.nextInt(MH - 56);
            boolean nearPath = false;
            for (int[] nd : NODES) if (Math.abs(nd[0] - x) < 22 && Math.abs(nd[1] - y) < 22) nearPath = true;
            for (int i = 0; i < NODES.length - 1 && !nearPath; i++) {
                float d = distSeg(x, y, NODES[i][0], NODES[i][1], NODES[i + 1][0], NODES[i + 1][1]);
                if (d < 12) nearPath = true;
            }
            if (nearPath) continue;
            drawDeco(s, x, y, regionOf(x), rnd.nextInt(3));
        }
        return s;
    }

    private static void house(Sprite s, int x, int y, int wall) {
        for (int yy = -4; yy <= 0; yy++) for (int xx = 0; xx < 6; xx++) s.set(x + xx, y + yy, wall);
        for (int xx = -1; xx < 7; xx++) s.set(x + xx, y - 5, 0xFFC0603A);
        s.set(x + 2, y - 1, 0xFF5A4A3A);
        s.set(x + 2, y, 0xFF5A4A3A);
    }

    private static float distSeg(float px, float py, float x0, float y0, float x1, float y1) {
        float dx = x1 - x0, dy = y1 - y0;
        float k = Math.max(0, Math.min(1, ((px - x0) * dx + (py - y0) * dy) / (dx * dx + dy * dy)));
        float qx = x0 + dx * k - px, qy = y0 + dy * k - py;
        return (float) Math.sqrt(qx * qx + qy * qy);
    }

    private static void stampScaled(Sprite dst, Sprite src, int ox, int oy, float k) {
        int w = (int) (src.w * k), h = (int) (src.h * k);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int c = src.get((int) (x / k), (int) (y / k));
                if ((c >>> 24) != 0) dst.set(ox + x, oy + y, c);
            }
    }

    private void drawDeco(Sprite s, int x, int y, int region, int v) {
        switch (region) {
            case 4: // campus: palms and benches
                if (v < 2) {
                    for (int yy = -8; yy <= 0; yy++) s.set(x, y + yy, 0xFF8A6A3A);
                    for (int a = 0; a < 5; a++)
                        for (int d = 0; d < 5; d++) s.set(x + (int) (StrictMath.cos(a * 1.25) * d), y - 9 + (int) (StrictMath.sin(a * 1.25) * d * 0.5 + d * 0.3), 0xFF2E8A3A);
                } else for (int xx = -3; xx <= 3; xx++) { s.set(x + xx, y, 0xFF8A5A30); s.set(x + xx, y - 2, 0xFF8A5A30); }
                return;
            case 5: // inside: desks and books
                for (int xx = -4; xx <= 4; xx++) s.set(x + xx, y, 0xFFA87A48);
                s.set(x - 3, y + 1, 0xFF5A5A66);
                s.set(x + 3, y + 1, 0xFF5A5A66);
                if (v == 0) { s.set(x - 1, y - 1, 0xFFC03A3A); s.set(x, y - 1, 0xFF3A6AC0); }
                return;
            case 6: // night: lamp posts and dark trees
                if (v == 0) {
                    for (int yy = -9; yy <= 0; yy++) s.set(x, y + yy, 0xFF5A5A6A);
                    s.set(x - 1, y - 10, 0xFFFFE070);
                    s.set(x, y - 10, 0xFFFFE070);
                    s.set(x + 1, y - 10, 0xFFFFE070);
                } else for (int yy = -6; yy <= 0; yy++) for (int xx = -(6 + yy) / 2; xx <= (6 + yy) / 2; xx++) s.set(x + xx, y + yy, 0xFF14142A);
                return;
            case 0: // Capo d'Orlando: trees, houses with red roofs, palms
                if (v == 0) { // tree
                    for (int yy = -9; yy <= 0; yy++)
                        for (int xx = -5; xx <= 5; xx++)
                            if (xx * xx + (yy + 5) * (yy + 5) < 22) s.set(x + xx, y + yy, xx + yy < -4 ? 0xFF7ACF6A : 0xFF2E7A34);
                    s.set(x, y + 1, 0xFF5A3A24);
                    s.set(x, y + 2, 0xFF5A3A24);
                } else if (v == 1) house(s, x, y, 0xFFF4EEE0);
                else { // palm
                    for (int yy = -8; yy <= 0; yy++) s.set(x, y + yy, 0xFF8A6A3A);
                    for (int a = 0; a < 5; a++)
                        for (int d = 0; d < 5; d++) s.set(x + (int) (StrictMath.cos(a * 1.25) * d), y - 9 + (int) (StrictMath.sin(a * 1.25) * d * 0.5 + d * 0.3), 0xFF2E8A3A);
                }
                break;
            case 1: // Paceco: salt pans, salt heaps, windmills
                if (v == 0) { // salt pan
                    for (int yy = 0; yy < 5; yy++) for (int xx = 0; xx < 12; xx++) s.set(x + xx, y + yy, (yy == 0 || xx == 0) ? 0xFFB89A6A : 0xFFF0B8C8);
                } else if (v == 1) { // salt heap
                    for (int yy = 0; yy < 6; yy++) for (int xx = -yy; xx <= yy; xx++) s.set(x + xx, y - 6 + yy, xx > 1 ? 0xFFD8DCE4 : 0xFFFFFFFF);
                } else { // windmill
                    for (int yy = -8; yy <= 0; yy++) for (int xx = -1; xx <= 1; xx++) s.set(x + xx, y + yy, 0xFFF0E6D0);
                    s.set(x, y - 9, 0xFF6A4A32);
                    for (int d = 1; d < 5; d++) { s.set(x - d, y - 9 - d, 0xFF8A7A60); s.set(x + d, y - 9 - d, 0xFF8A7A60); s.set(x - d, y - 9 + d, 0xFF8A7A60); s.set(x + d, y - 9 + d, 0xFF8A7A60); }
                }
                break;
            case 2: // Barcellona under the ice: snowy pines and snowy houses
                if (v < 2) {
                    for (int yy = 0; yy < 10; yy++) { // snowy pine
                        int hw = yy / 2;
                        for (int xx = -hw; xx <= hw; xx++) s.set(x + xx, y - 10 + yy, yy % 4 < 1 ? 0xFFFFFFFF : 0xFF2A5A6A);
                    }
                    s.set(x, y, 0xFF4A3A2A);
                } else {
                    house(s, x, y, 0xFFE8D8C4);
                    for (int xx = -1; xx < 7; xx++) s.set(x + xx, y - 6, 0xFFFFFFFF); // snow on the roof
                }
                break;
            default: // Naso: olive trees, small castles; the lava comes from Stromboli
                if (v == 0) { // olive tree
                    for (int yy = -6; yy <= 0; yy++) s.set(x, y + yy, 0xFF4A3A30);
                    for (int yy = -10; yy <= -5; yy++) for (int xx = -4; xx <= 4; xx++) if (xx * xx + (yy + 7) * (yy + 7) * 2 < 18) s.set(x + xx, y + yy, 0xFF6A7A4A);
                } else if (v == 1) { // castle tower
                    for (int yy = -9; yy <= 0; yy++) for (int xx = -2; xx <= 2; xx++) s.set(x + xx, y + yy, 0xFF4A3A40);
                    s.set(x - 2, y - 10, 0xFF4A3A40);
                    s.set(x + 2, y - 10, 0xFF4A3A40);
                    s.set(x, y - 6, 0xFFFF9A3A);
                } else { // spikes of rock
                    for (int yy = 0; yy < 6; yy++) s.set(x, y - yy, 0xFF2A1A22);
                    s.set(x + 1, y, 0xFF2A1A22);
                    s.set(x + 1, y - 1, 0xFF2A1A22);
                }
                break;
        }
    }

    /** A tiny chest next to a node: gold once found, dark until then. */
    static void miniChest(Gfx g, int x, int y, boolean found) {
        g.fill(x, y + 2, 8, 6, 0xFF1A0E08);
        g.fill(x + 1, y + 3, 6, 4, found ? 0xFFB06A2A : 0xFF4A3A30);
        g.fill(x, y + 1, 8, 2, found ? 0xFF8A4A1A : 0xFF3A2E26);
        g.fill(x + 3, y + 3, 2, 2, found ? 0xFFFFE070 : 0xFF707070);
        if (found) g.fill(x + 1, y, 6, 1, 0xFFFFE070);
    }
}
