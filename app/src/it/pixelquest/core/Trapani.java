package it.pixelquest.core;

/**
 * The special world of Andrea Giorgio (Trapani, where he lives, and the fried chicken restaurant where he works):
 * the hooks and bars his tail holds, the fried chicken of his special move, the enemies and the two bosses.
 */
public final class Trapani {
    static final int T = Level.T, OUT = Art.OUT;

    /** a hook to swing from, and a bar (pieces: middle, left end, right end, both ends) to hang from */
    public static Sprite hook;
    public static final Sprite[] bar = new Sprite[4];
    /** Andrea Giorgio's special: a drumstick of fried chicken, and the bucket it comes out of */
    public static Sprite drumstick, bucket;

    static {
        hook = makeHook();
        for (int k = 0; k < 4; k++) bar[k] = makeBar((k & 1) != 0, (k & 2) != 0);
        drumstick = Art.spr(new String[]{
                "......FFF...",
                "....FFfFFF..",
                "..FFfFFFFFF.",
                "WWFFFFFFFFF.",
                "WWWFFFFFFFD.",
                "WW..FFFFDD..",
                "......DD....",
        }, 'F', 0xFFD8902E, 'f', 0xFFF4C060, 'D', 0xFF9A5A1A, 'W', 0xFFF6F0E0);
        bucket = makeBucket();
    }

    // =================================================================== the secret treasures
    /** a chest, closed and open (with the gold in it) */
    public static Sprite chest, chestOpen;
    public static final int TREASURE = 50;

    static {
        Object[] cp = {'W', 0xFF8A5A2A, 'w', 0xFF5E3A1A, 'G', 0xFFF2C830, 'g', 0xFFB08A1A, 'k', 0xFF1A1018, 'Y', 0xFFFFF0A0};
        chest = Art.spr(new String[]{
                "..WWWWWWWWWW..",
                ".WwwwwwwwwwwW.",
                "WGGGGGGGGGGGGW",
                "WwwwwwGGwwwwwW",
                "WWWWWGkkGWWWWW",
                "WwwwwwGGwwwwwW",
                "WWWWWWWWWWWWWW",
                "WGGGGGGGGGGGGW",
                "WwwwwwwwwwwwwW",
                ".wwwwwwwwwwww.",
        }, cp);
        chestOpen = Art.spr(new String[]{
                ".WWWWWWWWWWWW.",
                "WwwwwwwwwwwwwW",
                "WGGGGGGGGGGGGW",
                "..............",
                ".YGYGGYGGYGYG.",
                "WGGYGGGYGGGYGW",
                "WWWWWWWWWWWWWW",
                "WGGGGGGGGGGGGW",
                "WwwwwwwwwwwwwW",
                ".wwwwwwwwwwww.",
        }, cp);
    }

    /**
     * A secret treasure, up the hooks hidden in the levels of the story: only Andrea Giorgio's tail gets there. Opening
     * it gives {@link #TREASURE} coins (for the shop) the first time, and it stays marked on the map.
     */
    static final class Chest extends Entity {
        final boolean had;
        boolean open;
        int openT;

        Chest(float tx, float ty, boolean had) {
            x = tx + 1;
            y = ty + 4;
            w = 14;
            h = 12;
            this.had = had;
            open = had;
            gravity = false;
            solidTiles = false;
        }

        @Override
        public void update() {
            if (open) {
                openT++;
                if (openT < 40 && openT % 4 == 0) L.spawn(new Ents.Sparkle(x + (openT * 5) % w, y - 2));
                return;
            }
            for (Player p : L.heroes()) {
                if (p.dying || !p.overlaps(this)) continue;
                open = true;
                openT = 0;
                L.secretFound = true;
                L.addCoin(TREASURE);
                if (!Rewind.predicting) L.game.save.secrets |= 1L << L.def.index;
                L.spawn(new Ents.FloatText(cx(), y - 10, "TESORO SEGRETO! +" + TREASURE + " MONETE", 0xFFFFE070));
                for (int k = 0; k < 8; k++) L.spawn(new Ents.Sparkle(x + k * 2, y + (k % 3) * 3));
                Sfx.play(Sfx.LIFE);
                break;
            }
        }

        @Override
        public void render(Gfx g, int cx, int cy) {
            int px = Math.round(x) - cx - 1, py = Math.round(y) - cy - 1;
            if (!open) g.circle(px + 8, py + 6, 11 + (L.frame / 6) % 3, 0xFFFFE070, 60);
            g.blit(open ? chestOpen : chest, px, py, false, had ? 140 : 255, 0);
        }
    }

    // =================================================================== enemies
    static final Sprite[] gull = new Sprite[3], crab = new Sprite[3], hen = new Sprite[3];

    static {
        Object[] gp = {'W', 0xFFF4F4F2, 'w', 0xFFC8CCD2, 'g', 0xFF8A929E, 'k', 0xFF2A2A30, 'O', 0xFFF2B830, 'e', 0xFF1A1018};
        gull[0] = Art.spr(new String[]{
                ".....kg.......",
                "......gg......",
                "......ggg.....",
                "..e...ggg.....",
                ".OWWWWWWWWWww.",
                "OOWWWWWWWWWWkk",
                "...wwwwwwww...",
                "..............",
        }, gp);
        gull[1] = Art.spr(new String[]{
                "..............",
                "..............",
                "..e...........",
                ".OWWWWWWWWWww.",
                "OOWWWWWggWWWkk",
                "...wwwwgggww..",
                ".......ggg....",
                "........gk....",
        }, gp);
        gull[2] = Art.spr(new String[]{ // diving
                "..........gk..",
                "........ggg...",
                ".e....ggWW....",
                "OOWWWWWWWWw...",
                ".OOWWWWWWWWkk.",
                "...wwwwww.....",
                "..............",
                "..............",
        }, gp);
        Object[] cp = {'R', 0xFFE0502A, 'r', 0xFFA8341A, 'L', 0xFFF08A5A, 'e', 0xFFFFFFFF, 'k', 0xFF1A1018};
        crab[0] = Art.spr(new String[]{
                "..rr......rr..",
                ".rLr.e..e.rLr.",
                "..r..k..k..r..",
                "..r.RRRRRR.r..",
                ".RRRRLRRLRRRR.",
                "RRRRRRRRRRRRRR",
                ".rRRRRRRRRRRr.",
                ".r.r.r..r.r.r.",
                "r..r.r..r.r..r",
        }, cp);
        crab[1] = Art.spr(new String[]{
                "..rr......rr..",
                ".rLr.e..e.rLr.",
                "..r..k..k..r..",
                "..r.RRRRRR.r..",
                ".RRRRLRRLRRRR.",
                "RRRRRRRRRRRRRR",
                ".rRRRRRRRRRRr.",
                "..r.r.rr.r.r..",
                ".r.r..rr..r.r.",
        }, cp);
        crab[2] = Art.spr(new String[]{ // claws up, snapping
                "rr..........rr",
                "rLr..e..e..rLr",
                ".rr..k..k..rr.",
                "..rrRRRRRRrr..",
                ".RRRRLRRLRRRR.",
                "RRRRRRRRRRRRRR",
                ".rRRRRRRRRRRr.",
                ".r.r.r..r.r.r.",
                "r..r.r..r.r..r",
        }, cp);
        Object[] hp = {'R', 0xFFE02A2A, 'W', 0xFFF8F6F0, 'w', 0xFFD6D2C8, 'O', 0xFFF2A030, 'e', 0xFF1A1018, 'y', 0xFFE8B030};
        hen[0] = Art.spr(new String[]{
                "...RR.......",
                "..RRR.......",
                "..WWWW......",
                ".OWeWW......",
                "OOWWWW......",
                "..RWWWW.....",
                "...WWWWWWW.W",
                "..WWWWWWWWWW",
                "..WWWwwWWWW.",
                "...WWwwwWW..",
                "....WWWWW...",
                ".....y.y....",
                "....yy.yy...",
        }, hp);
        hen[1] = Art.spr(new String[]{
                "...RR.......",
                "..RRR.......",
                "..WWWW......",
                ".OWeWW......",
                "OOWWWW......",
                "..RWWWW.....",
                "...WWWWWWW.W",
                "..WWWWWWWWWW",
                "..WWWwwWWWW.",
                "...WWwwwWW..",
                "....WWWWW...",
                "....y..y....",
                "...yy..yy...",
        }, hp);
        hen[2] = Art.spr(new String[]{ // flapping in a hop
                "...RR.......",
                "..RRR....ww.",
                "..WWWW..www.",
                ".OWeWW.www..",
                "OOWWWWwww...",
                "..RWWWWW....",
                "...WWWWWWW.W",
                "..WWWWWWWWWW",
                "..WWWWWWWWW.",
                "...WWWWWWW..",
                "....WWWWW...",
                ".....y.y....",
                ".....y.y....",
        }, hp);
    }

    /** Seagull: glides toward the hero and dives at him, then climbs back. */
    static final class Gull extends Ents.Enemy {
        float baseY;
        int dive, rest = 40;
        boolean awake;

        Gull(float tx, float ty) {
            x = tx + 1;
            y = ty + 4;
            w = 14;
            h = 8;
            gravity = false;
            solidTiles = false;
            baseY = y;
        }

        @Override
        void act() {
            Player p = L.player;
            if (!awake) {
                if (Math.abs(p.cx() - cx()) < 210) awake = true;
                return;
            }
            if (dive > 0) {
                dive--;
                vx = facing * 2.2f * speedK();
                vy = dive > 22 ? 2.4f : -2.0f;
                if (dive <= 22 && y <= baseY) dive = 0;
            } else {
                facing = p.cx() < cx() ? -1 : 1;
                vx = facing * 1.0f * speedK();
                vy = (baseY - y) * 0.08f + (float) StrictMath.sin(t * 0.08) * 0.4f;
                if (--rest <= 0 && Math.abs(p.cx() - cx()) < 70 && p.cy() > cy() + 10 && !p.dying) {
                    dive = 52;
                    rest = 110;
                }
            }
            x += vx;
            y += vy;
        }

        @Override
        Sprite frame() {
            return dive > 22 ? gull[2] : gull[(t / 8) % 2];
        }
    }

    /** Crab: scuttles sideways in bursts, stops and snaps its claws. */
    static final class Crab extends Ents.Enemy {
        int burst = 50, snap;

        Crab(float tx, float ty) {
            x = tx + 1;
            y = ty + 7;
            w = 14;
            h = 9;
            energy = 14;
        }

        @Override
        boolean canSquash() {
            return true;
        }

        @Override
        void act() {
            if (snap > 0) {
                snap--;
                walk(0, false);
                if (snap == 0) burst = 40 + (int) (Math.abs(x) % 30);
                return;
            }
            walk(burst > 20 ? 1.5f : 0.4f, true);
            if (--burst <= 0) {
                snap = 34;
                facing = L.player.cx() < cx() ? -1 : 1;
            }
        }

        @Override
        Sprite frame() {
            return snap > 0 ? crab[2] : crab[(t / 5) % 2];
        }
    }

    /** Hen loose in the restaurant: runs around and hops at the hero, flapping. */
    static final class Hen extends Ents.Enemy {
        int hop = 60;

        Hen(float tx, float ty) {
            x = tx + 2;
            y = ty + 3;
            w = 12;
            h = 13;
        }

        @Override
        boolean canSquash() {
            return true;
        }

        @Override
        void act() {
            Player p = L.player;
            if (onGround && --hop <= 0 && Math.abs(p.cx() - cx()) < 110 && !p.dying) {
                facing = p.cx() < cx() ? -1 : 1;
                vy = -4.6f;
                hop = 70 + (int) (Math.abs(x) % 40);
                Sfx.play(Sfx.SELECT);
            }
            float ovx = vx;
            walk(onGround ? 1.1f : 1.6f, onGround);
            if (!onGround && (hitL || hitR)) vx = -ovx;
            if (!onGround && t % 6 == 0) L.spawn(new Ents.Sparkle(cx(), cy()));
        }

        @Override
        Sprite frame() {
            return !onGround ? hen[2] : hen[(t / 6) % 2];
        }
    }

    // =================================================================== bosses
    public static Bosses.Boss createBoss(int id, float x, float y) {
        return id == 10 ? new Tuna(x, y) : new GiantHen(x, y);
    }

    static final Sprite[] tuna = new Sprite[3], bigHen = new Sprite[5];
    static Sprite fin, water, egg, chick0, chick1, frost, feather;

    static {
        for (int k = 0; k < 3; k++) tuna[k] = makeTuna(k);
        fin = Art.spr(new String[]{
                "....d...",
                "...dd...",
                "..dDd...",
                ".dDDd...",
                "dDDDDd..",
                "wwwwwwww",
        }, 'd', 0xFF1E3A66, 'D', 0xFF3A6A9A, 'w', 0xFFE8F6FF);
        water = Art.spr(new String[]{".bb.", "bWWb", "bWbb", ".bb."}, 'b', 0xFF4A9AE0, 'W', 0xFFE8F6FF);
        for (int k = 0; k < 5; k++) bigHen[k] = makeHen(k);
        egg = Art.spr(new String[]{"..ee..", ".eEEe.", "eEEEEe", "eEEEEe", "eEEEsE", ".eEEe."}, 'e', 0xFFE8DCC8, 'E', 0xFFFAF4E8, 's', 0xFFD8CCB4);
        Object[] cp = {'Y', 0xFFFFE04A, 'y', 0xFFE0B020, 'O', 0xFFF2A030, 'e', 0xFF1A1018};
        chick0 = Art.spr(new String[]{".YY...", "YeYY..", "OYYYYY", ".YYyY.", "..O.O."}, cp);
        chick1 = Art.spr(new String[]{".YY...", "YeYY..", "OYYYYY", ".YyYY.", ".O..O."}, cp);
        frost = Art.spr(new String[]{
                "....W.......",
                "...WCW..W...",
                "..WCCW.WCW..",
                ".WCCCCWCCCW.",
                "WCCCCCCCCCCW",
        }, 'W', 0xFFFFFFFF, 'C', 0xFF9AE0FF);
        feather = Art.raw(new String[]{".W.", "WWW", ".W."}, 'W', 0xFFF8F6F0);
    }

    /** The king of the tuna of Trapani: 0 swimming / leaping, 1 mouth open (spitting), 2 flopping on the shore. */
    private static Sprite makeTuna(int k) {
        Sprite s = new Sprite(66, 32);
        int back = 0xFF1E3A66, mid = 0xFF3A6A9A, belly = 0xFFD0DAE4, gold = 0xFFF2C830, dark = 0xFF14284A;
        int tilt = k == 2 ? 3 : 0;
        // tail (forked), bent up when it flops
        Bosses.tri(s, 50, 18, 64, 4 - tilt * 2, 58, 18, back);
        Bosses.tri(s, 50, 18, 64, 31 - tilt, 58, 18, back);
        Bosses.ell(s, 30, 18, 25, 10, mid);
        for (int y = 8; y < 29; y++) // dark back, silver belly
            for (int x = 5; x < 56; x++) {
                if (s.get(x, y) == 0) continue;
                if (y < 15) s.set(x, y, back);
                else if (y > 20) s.set(x, y, belly);
            }
        Bosses.tri(s, 24, 9, 34, 9, 29, 1, back); // dorsal fin
        Bosses.tri(s, 22, 22, 30, 22, 26, 28, dark); // pectoral fin
        for (int i = 0; i < 5; i++) { // yellow finlets near the tail
            Bosses.tri(s, 38 + i * 3, 9, 40 + i * 3, 9, 39 + i * 3, 6, gold);
            Bosses.tri(s, 38 + i * 3, 27, 40 + i * 3, 27, 39 + i * 3, 30, gold);
        }
        // the eye, and a little golden crown: he is the king
        Bosses.box(s, 11, 13, 5, 5, 0xFFFFFFFF);
        Bosses.box(s, 12, 14, 3, 3, 0xFF1A1018);
        s.set(12, 14, 0xFFFFFFFF);
        Bosses.box(s, 9, 11, 8, 1, dark); // angry brow
        Bosses.box(s, 12, 4, 10, 3, gold);
        for (int i = 0; i < 3; i++) Bosses.tri(s, 12 + i * 4, 4, 14 + i * 4, 4, 13 + i * 4, 1, gold);
        s.set(14, 5, 0xFFE83A3A);
        s.set(18, 5, 0xFF3AA0E8);
        if (k == 1) { // mouth wide open
            Bosses.tri(s, 4, 16, 14, 18, 4, 24, 0xFF6A1A2A);
            Bosses.box(s, 5, 19, 3, 2, 0xFFE8F6FF);
        } else Bosses.box(s, 5, 20, 9, 1, dark);
        return s.outlined(OUT);
    }

    /** The giant hen: 0/1 walking, 2 pecking (head down), 3 in the air (wings up), 4 dizzy. */
    private static Sprite makeHen(int k) {
        Sprite s = new Sprite(56, 60);
        int white = 0xFFF8F6F0, shade = 0xFFD8D2C6, red = 0xFFE02A2A, beak = 0xFFF2A030, leg = 0xFFE8B030;
        int head = k == 2 ? 10 : 0; // lowered to peck
        // legs and feet
        if (k != 3) {
            int a = k == 1 ? 2 : 0;
            Bosses.box(s, 22 - a, 46, 4, 10, leg);
            Bosses.box(s, 32 + a, 46, 4, 10, leg);
            Bosses.box(s, 17 - a, 55, 10, 3, leg);
            Bosses.box(s, 30 + a, 55, 10, 3, leg);
        } else {
            Bosses.box(s, 24, 46, 3, 6, leg);
            Bosses.box(s, 31, 46, 3, 6, leg);
        }
        // tail feathers
        Bosses.tri(s, 40, 30, 55, 10, 50, 34, shade);
        Bosses.tri(s, 42, 34, 55, 18, 52, 38, white);
        Bosses.ell(s, 30, 34, 20, 15, white); // body
        if (k == 3) { // wings spread up
            Bosses.tri(s, 20, 26, 8, 4, 30, 22, shade);
            Bosses.tri(s, 36, 26, 50, 2, 40, 24, shade);
        } else Bosses.ell(s, 33, 33, 12, 8, shade); // folded wing
        // neck and head
        int hx = 15, hy = 17 + head;
        Bosses.ell(s, hx + 3, hy + 6, 7, 10, white);
        Bosses.ell(s, hx, hy, 9, 9, white);
        for (int i = 0; i < 4; i++) Bosses.ell(s, hx - 4 + i * 3, hy - 9 + (i % 2), 2, 3, red); // comb
        Bosses.tri(s, hx - 9, hy + 1, hx - 3, hy - 2, hx - 3, hy + 4, beak);
        Bosses.ell(s, hx - 5, hy + 7, 2, 3, red); // wattle
        if (k == 4) { // dizzy eyes
            Bosses.box(s, hx - 3, hy - 2, 4, 1, 0xFF1A1018);
            Bosses.box(s, hx - 2, hy - 3, 1, 3, 0xFF1A1018);
        } else {
            Bosses.box(s, hx - 3, hy - 3, 3, 3, 0xFF1A1018);
            s.set(hx - 3, hy - 3, 0xFFFFFFFF);
            Bosses.box(s, hx - 5, hy - 5, 6, 1, 0xFF8A1A1A); // angry brow
        }
        return s.outlined(OUT);
    }

    /** A chick hatched from an egg of the giant hen: tiny and fast. */
    static final class Chick extends Ents.Enemy {
        Chick(float x, float y) {
            this.x = x;
            this.y = y;
            w = 6;
            h = 5;
            energy = 6;
        }

        @Override
        boolean canSquash() {
            return true;
        }

        @Override
        void act() {
            if (t % 40 == 0) facing = L.player.cx() < cx() ? -1 : 1;
            walk(1.3f, false);
        }

        @Override
        Sprite frame() {
            return (t / 5) % 2 == 0 ? chick0 : chick1;
        }
    }

    /** An egg of the giant hen: rolls toward the hero and hatches a chick. */
    static final class Egg extends Ents.Enemy {
        int hatch = 150;

        Egg(float x, float y, float vx) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            w = 6;
            h = 6;
            energy = 4;
        }

        @Override
        void act() {
            vx *= 0.985f;
            facing = vx < 0 ? -1 : 1;
            float ovx = vx;
            physics(0.35f, 6);
            vx = (hitL || hitR) ? -ovx * 0.6f : ovx;
            if (--hatch <= 0) {
                dead = true;
                L.spawn(new Ents.Puff(cx(), cy()));
                L.spawn(new Chick(x, y + 1));
            }
        }

        @Override
        Sprite frame() {
            return egg;
        }
    }

    /**
     * RE TONNO, at the Torre di Ligny. He swims in the sea in the middle of the arena (only his fin shows), leaps out
     * at the hero and lands on the shore, where he flops about: that is when he can be hit. From the water he also
     * spits arcs of water. To reach the other shore the hero swings from the hooks over the sea.
     */
    static final class Tuna extends UniBosses.Prof {
        static final int SWIM = 0, LEAP = 1, FLOP = 2, BACK = 3, SPIT = 4;
        float seaL, seaR, surf;
        int shots;

        Tuna(float x, float y) {
            super(x, y, 52, 22, 12, "RE TONNO");
            gravity = false;
            solidTiles = false;
            surf = this.y + h;
        }

        @Override
        public void wake() {
            super.wake();
            // the sea of the arena: the run of water tiles on the floor row
            int r = L.floorRow, c0 = L.arenaCol, c1 = L.tw - 1, a = -1, b = -1;
            for (int c = c0; c <= c1; c++)
                if (L.tile(c, r) == Level.LAVA) {
                    if (a < 0) a = c;
                    b = c;
                }
            if (a < 0) { // no sea: the middle of the arena
                a = c0 + 12;
                b = c0 + 21;
            }
            seaL = a * T;
            seaR = (b + 1) * T;
            surf = r * T;
            x = (seaL + seaR) / 2 - w / 2f;
            y = surf + 4;
            state = SWIM;
            timer = 70;
        }

        boolean under() {
            return state == SWIM || (state == BACK && y > surf);
        }

        @Override
        public boolean stompableNow() {
            return super.stompableNow() && (state == FLOP || state == SPIT);
        }

        @Override
        public boolean harmful() {
            return super.harmful() && state != SWIM;
        }

        @Override
        public boolean hit(int dmg, float fromX, boolean force) {
            if (under()) return false;
            return super.hit(dmg, fromX, force);
        }

        private boolean landAt(float px) {
            return Level.solid(L.tile((int) Math.floor(px / T), L.floorRow));
        }

        private void splash() {
            for (int k = 0; k < 8; k++)
                L.spawn(new Combat.Ember(cx() - 16 + k * 4, surf - 2 - (k % 3) * 3, k % 2 == 0 ? 0xFFE8F6FF : 0xFF6AB8F0));
            Sfx.play(Sfx.BUMP);
        }

        @Override
        void think() {
            Player p = p();
            switch (state) {
                case SWIM: { // under the surface, toward the hero
                    y = surf + 4;
                    float tx = Math.max(seaL + 4, Math.min(seaR - w - 4, p.cx() - w / 2f));
                    vx = Math.signum(tx - x) * Math.min(Math.abs(tx - x), 1.4f + rage());
                    x += vx;
                    if (vx != 0) facing = vx < 0 ? -1 : 1;
                    if (--timer <= 0) {
                        if ((t / 7) % 3 == 0 || Math.abs(p.cx() - cx()) > 150) {
                            state = SPIT;
                            timer = 26;
                            shots = 3 + (int) (rage() * 3);
                            y = surf - 12;
                            splash();
                        } else { // leap at the shore where the hero is (or over him)
                            state = LEAP;
                            face();
                            float dx = p.cx() - cx();
                            vx = Math.max(-3.6f, Math.min(3.6f, dx / 42f));
                            if (Math.abs(vx) < 1.2f) vx = facing * 1.2f;
                            vy = -7.2f - rage();
                            y = surf - 8;
                            splash();
                            say("SPLASH!");
                        }
                    }
                    break;
                }
                case LEAP:
                case BACK: {
                    vy = Math.min(vy + 0.3f, 7);
                    x += vx;
                    y += vy;
                    x = Math.max(L.arenaCol * T + 2, Math.min(L.tw * T - w - 2, x));
                    if (vy > 0 && bottom() >= surf) {
                        if (landAt(cx()) && state == LEAP) {
                            y = surf - h;
                            state = FLOP;
                            timer = (int) (150 - rage() * 50);
                            vx = 0;
                            L.shake = 8;
                            Sfx.play(Sfx.THUD);
                        } else if (!landAt(cx())) {
                            state = SWIM;
                            timer = (int) (90 - rage() * 40);
                            splash();
                        } else { // went back but came down on land again: try again
                            y = surf - h;
                            vy = -6f;
                            vx = (seaL + seaR) / 2 < cx() ? -2.4f : 2.4f;
                        }
                    }
                    break;
                }
                case FLOP: // out of the water, flopping about: hit him now!
                    if (t % 16 == 0) {
                        L.spawn(new Ents.Dust(cx(), bottom()));
                        facing = -facing;
                    }
                    if (--timer <= 0) {
                        state = BACK;
                        vy = -6.5f;
                        float mid = (seaL + seaR) / 2;
                        vx = Math.max(-3f, Math.min(3f, (mid - cx()) / 40f));
                    }
                    break;
                default: // SPIT: head out of the water, arcs of water at the hero
                    y = surf - 12;
                    face();
                    if (--timer <= 0) {
                        float dx = p.cx() - cx();
                        Uni.UShot w2 = shot(cx() + facing * 20, y + 4, Math.max(-4f, Math.min(4f, dx / 40f + (shots % 2) * 0.5f)), -5.2f, water);
                        w2.grv = 0.22f;
                        Sfx.play(Sfx.SPIN);
                        timer = 18;
                        if (--shots <= 0) {
                            state = SWIM;
                            timer = (int) (80 - rage() * 30);
                        }
                    }
                    break;
            }
        }

        @Override
        Sprite frame() {
            return state == SPIT ? tuna[1] : state == FLOP ? tuna[2] : tuna[0];
        }

        @Override
        public void render(Gfx g, int cx, int cy) {
            if (under() && !defeated) { // only the fin over the water
                int fx = Math.round(cx()) - cx - 4, fy = Math.round(surf) - cy - 7 + (int) (StrictMath.sin(t * 0.2) * 1.5);
                g.blit(fin, fx, fy, facing > 0, 255, 0);
                return;
            }
            super.render(g, cx, cy);
            if (state == SPIT) { // the water around his head
                int wy = Math.round(surf) - cy;
                g.fillA(Math.round(x) - cx - 4, wy - 2, w + 8, 4, 0xFF6AB8F0, 200);
            }
        }
    }

    /**
     * LA GALLINA GIGANTE, loose in the cold room of the restaurant. She charges pecking, lays eggs that roll and hatch
     * chicks, and jumps up to slam the floor: waves of frost run along the ground both ways (jump over them, or hang
     * from the bars under the ceiling). After a charge into the wall she is dizzy: that is the moment to hit her.
     */
    static final class GiantHen extends UniBosses.Prof {
        static final int WALK = 0, PECK = 1, EGGS = 2, SLAM = 3, DIZZY = 4;
        int n;

        GiantHen(float x, float y) {
            super(x, y, 40, 48, 16, "GALLINA GIGANTE");
        }

        @Override
        public void wake() {
            super.wake();
            state = WALK;
            timer = 60;
        }

        @Override
        void think() {
            Player p = p();
            switch (state) {
                case WALK:
                    face();
                    vx = facing * (0.7f + rage() * 0.6f);
                    if (--timer <= 0) {
                        int pick = (t / 11) % 3;
                        if (pick == 0) {
                            state = PECK;
                            timer = 34;
                            say("COCCODÈ!");
                            Sfx.play(Sfx.ROAR);
                        } else if (pick == 1) {
                            state = EGGS;
                            n = 2 + (int) (rage() * 2);
                            timer = 20;
                        } else {
                            state = SLAM;
                            timer = 0;
                            vy = -9f;
                            vx = Math.max(-2.5f, Math.min(2.5f, (p.cx() - cx()) / 50f));
                            say("BRRR!");
                        }
                    }
                    break;
                case PECK: // a short wind-up, then a charge with the head down
                    if (timer > 0) {
                        timer--;
                        vx = 0;
                        if (t % 5 == 0) L.spawn(new Ents.Dust(cx() - facing * 14, bottom()));
                    } else {
                        vx = facing * (4.2f + rage() * 1.2f);
                        if (hitL || hitR) {
                            state = DIZZY;
                            timer = (int) (110 - rage() * 30);
                            vx = -facing * 1.5f;
                            vy = -3;
                            L.shake = 12;
                            Sfx.play(Sfx.THUD);
                            for (int k = 0; k < 6; k++) L.spawn(new Combat.Ember(cx() - 10 + k * 4, y + 6, 0xFFF8F6F0));
                        }
                    }
                    break;
                case EGGS: // lays eggs that roll toward the hero
                    vx = 0;
                    face();
                    if (--timer <= 0) {
                        Egg e = new Egg(cx() - 3, bottom() - 8, facing * (2.2f + (n % 2) * 0.8f));
                        L.spawn(e);
                        Sfx.play(Sfx.SELECT);
                        timer = 26;
                        if (--n <= 0) {
                            state = WALK;
                            timer = 70;
                        }
                    }
                    break;
                case SLAM: // up... and down on the floor: frost runs along the ground both ways
                    if (onGround && vy >= 0 && t > 0 && timer == 0 && y > floorY() - h - 2) {
                        timer = 1;
                        vx = 0;
                        L.shake = 14;
                        Sfx.play(Sfx.THUD);
                        for (int d = -1; d <= 1; d += 2) {
                            Uni.UShot w2 = shot(cx() + d * 22, floorY() - 5, d * (2.6f + rage()), 0, frost);
                            w2.life = 200;
                        }
                        for (int k = 0; k < 6; k++) L.spawn(new Ents.Dust(cx() - 20 + k * 8, bottom()));
                    } else if (timer > 0 && ++timer > 40) {
                        state = WALK;
                        timer = (int) (80 - rage() * 30);
                    }
                    if (!onGround && t % 4 == 0) L.spawn(new Combat.Ember(cx(), y + 20, 0xFFF8F6F0));
                    break;
                default: // DIZZY after the charge into the wall
                    vx *= 0.9f;
                    if (t % 12 == 0) L.spawn(new Ents.Sparkle(cx() - 8 + (t % 3) * 8, y - 4));
                    if (--timer <= 0) {
                        state = WALK;
                        timer = 40;
                    }
                    break;
            }
            physics(0.42f, 8);
        }

        @Override
        public boolean stompableNow() {
            return super.stompableNow() && state != SLAM;
        }

        /** Her back is a safe place to land on: jumping on her never hurts. */
        @Override
        public boolean safeTop() {
            return true;
        }

        @Override
        void onHurt() {
            if (state == DIZZY) timer = Math.min(timer, 30);
        }

        @Override
        Sprite frame() {
            switch (state) {
                case PECK: return timer > 0 ? bigHen[0] : bigHen[2];
                case SLAM: return onGround ? bigHen[0] : bigHen[3];
                case DIZZY: return bigHen[4];
                default: return bigHen[(t / 10) % 2];
            }
        }
    }

    private static Sprite makeHook() {
        Sprite s = new Sprite(T, T);
        int steel = 0xFF9AA2B2, dark = 0xFF4A505E, lite = 0xFFE4E8F0;
        // the plate it is screwed to, and the stem
        Bosses.box(s, 5, 0, 6, 2, dark);
        Bosses.box(s, 6, 0, 4, 1, steel);
        Bosses.box(s, 7, 2, 2, 2, dark);
        // the ring (the tail holds it at its centre)
        for (int y = 0; y < T; y++)
            for (int x = 0; x < T; x++) {
                float dx = x + 0.5f - 8, dy = y + 0.5f - 8.5f, d = (float) Math.sqrt(dx * dx + dy * dy);
                if (d > 3.2f && d < 5.4f) s.set(x, y, dy < -1 && dx < 1 ? lite : dy > 1.5f ? dark : steel);
            }
        return s.outlined(OUT).sub(1, 1, T, T);
    }

    private static Sprite makeBar(boolean leftEnd, boolean rightEnd) {
        Sprite s = new Sprite(T, T);
        int wood = 0xFFB07A44, woodD = 0xFF7A4E26, woodL = 0xFFD8A468, rope = 0xFFCDB890, ropeD = 0xFF8A7650;
        for (int x = 0; x < T; x++) {
            s.set(x, 3, OUT);
            s.set(x, 4, (x % 5 == 0) ? woodD : woodL);
            s.set(x, 5, wood);
            s.set(x, 6, woodD);
            s.set(x, 7, OUT);
        }
        if (leftEnd) {
            for (int y = 3; y <= 7; y++) s.set(0, y, OUT);
            for (int y = 0; y < 4; y++) { // rope up to the ceiling
                s.set(2, y, rope);
                s.set(3, y, ropeD);
            }
        }
        if (rightEnd) {
            for (int y = 3; y <= 7; y++) s.set(T - 1, y, OUT);
            for (int y = 0; y < 4; y++) {
                s.set(T - 4, y, rope);
                s.set(T - 3, y, ropeD);
            }
        }
        return s;
    }

    private static Sprite makeBucket() {
        Sprite s = new Sprite(16, 15);
        int red = 0xFFD42A2A, redD = 0xFF9A1A1E, white = 0xFFF8F4EE, whiteD = 0xFFD6D0C8;
        for (int y = 5; y < 15; y++) {
            int inset = (y - 5) / 4; // a bit narrower at the bottom
            for (int x = 1 + inset; x < 15 - inset; x++) {
                boolean stripe = ((x - 1) / 2) % 2 == 0;
                boolean shade = x > 11 - inset;
                s.set(x, y, stripe ? (shade ? redD : red) : (shade ? whiteD : white));
            }
        }
        for (int x = 0; x < 16; x++) s.set(x, 5, whiteD); // rim
        // fried chicken piled on top
        Bosses.ell(s, 4.5f, 3.5f, 3.2f, 2.6f, 0xFFD8902E);
        Bosses.ell(s, 9f, 2.8f, 3.4f, 2.8f, 0xFFC9822A);
        Bosses.ell(s, 12.5f, 3.8f, 2.6f, 2.2f, 0xFFD8902E);
        s.set(10, 0, 0xFFF6F0E0);
        s.set(11, 0, 0xFFF6F0E0);
        return s.outlined(OUT);
    }
}
