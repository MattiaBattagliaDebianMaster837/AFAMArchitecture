package it.pixelquest.core;

/**
 * The screens before a turn-based (RPG) battle: 1) your team (one or two heroes, with their RPG level),
 * 2) the opponents (one to four, from the enemies and bosses of the story and the heroes) and the difficulty,
 * 3) the place, with a preview of the line-up. Touch and keys, like the other battle menus.
 */
final class RpgMenu {
    static final int S_TEAM = 0, S_FOES = 1, S_ARENA = 2;
    final Game g;
    final Rpg.Config cfg = new Rpg.Config();
    int step = S_TEAM, cursor;
    private String note;
    private int noteT;
    private Sprite[] thumbs;
    static final int COLS = 9, CELL = 30;

    RpgMenu(Game g) {
        this.g = g;
    }

    void enter(int st) {
        RpgFoe.init();
        RpgArt.init();
        step = st;
        cursor = 0;
        if (st == S_FOES) cursor = Math.min(cfg.foes[0], RpgFoe.ROSTER.length - 1);
    }

    private void say(String s) {
        note = s;
        noteT = 120;
    }

    // ------------------------------------------------------------------ layout
    private int cardW() {
        return Math.min(80, (g.W - 16) / Hero.ALL.length);
    }

    private int[] card(int i) {
        int cw = cardW(), x0 = g.W / 2 - cw * Hero.ALL.length / 2;
        return new int[]{x0 + i * cw + 2, 38, cw - 4, 124};
    }

    private int[] backBtn() {
        return new int[]{6, g.H - 26, 92, 20};
    }

    private int[] nextBtn() {
        return new int[]{g.W - 98, g.H - 26, 92, 20};
    }

    private int[] diffBtn() {
        return new int[]{g.W / 2 - 70, g.H - 26, 140, 20};
    }

    private int[] cell(int i) {
        int x0 = g.W / 2 - COLS * CELL / 2;
        return new int[]{x0 + (i % COLS) * CELL, 34 + (i / COLS) * CELL, CELL - 2, CELL - 2};
    }

    private int[] slot(int k) {
        int w = 34, x0 = g.W / 2 - 2 * w - 50;
        return new int[]{x0 + k * w, 34 + 4 * CELL + 6, w - 3, 30};
    }

    private int[] arrow(int d) {
        return new int[]{d < 0 ? 6 : g.W - 40, 70, 34, 40};
    }

    private static boolean in(int[] r, float x, float y) {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }

    /** a small picture of an opponent, at most m pixels on a side */
    private static Sprite thumb(Sprite s, int m) {
        float k = Math.min(1f, Math.min(m / (float) s.w, m / (float) s.h));
        if (k >= 1f) return s;
        int w = Math.max(1, Math.round(s.w * k)), h = Math.max(1, Math.round(s.h * k));
        Sprite o = new Sprite(w, h);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) o.set(x, y, s.get(Math.min(s.w - 1, (int) (x / k)), Math.min(s.h - 1, (int) (y / k))));
        return o;
    }

    private Sprite foeThumb(int i) {
        if (thumbs == null) {
            thumbs = new Sprite[RpgFoe.ROSTER.length];
            for (int k = 0; k < thumbs.length; k++) {
                RpgFoe f = RpgFoe.ROSTER[k];
                Sprite s = thumb(f.icon(), CELL - 6);
                thumbs[k] = f.hero >= 0 || f.faceR ? s.flipped() : s;
            }
        }
        return thumbs[i];
    }

    // ------------------------------------------------------------------ update
    void update() {
        Input in = g.input;
        if (noteT > 0) noteT--;
        if (in.backP || in.bP) {
            Sfx.play(Sfx.SELECT);
            back();
            return;
        }
        if (g.screenT < 8) return;
        switch (step) {
            case S_TEAM: {
                int n = Hero.ALL.length;
                if (in.leftP) cursor = (cursor + n) % (n + 1);
                if (in.rightP) cursor = (cursor + 1) % (n + 1);
                if (in.leftP || in.rightP) Sfx.play(Sfx.SELECT);
                if (in.aP) {
                    if (cursor < n) toggleHero(cursor);
                    else next();
                }
                if (in.cP || in.sP) next();
                for (float[] tp : g.touch.taps) {
                    for (int i = 0; i < n; i++)
                        if (in(card(i), tp[0], tp[1])) {
                            cursor = i;
                            toggleHero(i);
                        }
                    if (in(nextBtn(), tp[0], tp[1])) next();
                    if (in(backBtn(), tp[0], tp[1])) back();
                }
                break;
            }
            case S_FOES: {
                int n = RpgFoe.ROSTER.length;
                if (in.leftP) cursor = (cursor + n - 1) % n;
                if (in.rightP) cursor = (cursor + 1) % n;
                if (in.upP && cursor >= COLS) cursor -= COLS;
                if (in.downP && cursor + COLS < n) cursor += COLS;
                if (in.leftP || in.rightP || in.upP || in.downP) Sfx.play(Sfx.SELECT);
                if (in.aP) addFoe(cursor);
                if (in.sP) removeFoe(cfg.foes.length - 1);
                if (in.cP) next();
                for (float[] tp : g.touch.taps) {
                    for (int i = 0; i < n; i++)
                        if (in(cell(i), tp[0], tp[1])) {
                            cursor = i;
                            addFoe(i);
                        }
                    for (int k = 0; k < cfg.foes.length; k++) if (in(slot(k), tp[0], tp[1])) removeFoe(k);
                    if (in(diffBtn(), tp[0], tp[1])) {
                        cfg.diff = (cfg.diff + 1) % 3;
                        Sfx.play(Sfx.SELECT);
                    }
                    if (in(nextBtn(), tp[0], tp[1])) next();
                    if (in(backBtn(), tp[0], tp[1])) back();
                }
                break;
            }
            default: {
                int n = Rpg.ARENAS.length;
                if (in.leftP) cfg.arena = (cfg.arena + n - 1) % n;
                if (in.rightP) cfg.arena = (cfg.arena + 1) % n;
                if (in.leftP || in.rightP) Sfx.play(Sfx.SELECT);
                if (in.aP || in.cP) next();
                for (float[] tp : g.touch.taps) {
                    if (in(arrow(-1), tp[0], tp[1])) {
                        cfg.arena = (cfg.arena + n - 1) % n;
                        Sfx.play(Sfx.SELECT);
                    }
                    if (in(arrow(1), tp[0], tp[1])) {
                        cfg.arena = (cfg.arena + 1) % n;
                        Sfx.play(Sfx.SELECT);
                    }
                    if (in(nextBtn(), tp[0], tp[1])) next();
                    if (in(backBtn(), tp[0], tp[1])) back();
                }
                break;
            }
        }
    }

    private void toggleHero(int h) {
        int[] t = cfg.team;
        if (t.length == 2 && (t[0] == h || t[1] == h)) {
            cfg.team = new int[]{t[0] == h ? t[1] : t[0]};
            Sfx.play(Sfx.SELECT);
            return;
        }
        if (t.length == 1 && t[0] == h) { // tapped again: the same hero twice (the second in other clothes)
            cfg.team = new int[]{h, h};
            Sfx.play(Sfx.SELECT);
            return;
        }
        if (t.length == 1) {
            cfg.team = new int[]{t[0], h};
            Sfx.play(Sfx.SELECT);
            return;
        }
        if (t[0] == t[1] && t[0] == h) {
            cfg.team = new int[]{h};
            Sfx.play(Sfx.SELECT);
            return;
        }
        Sfx.play(Sfx.EMPTY);
        say("AL MASSIMO 2 EROI: TOCCANE UNO PER TOGLIERLO");
    }

    private void addFoe(int i) {
        if (cfg.foes.length >= 4) {
            Sfx.play(Sfx.EMPTY);
            say("AL MASSIMO 4 AVVERSARI: TOCCANE UNO SOTTO PER TOGLIERLO");
            return;
        }
        int[] f = new int[cfg.foes.length + 1];
        System.arraycopy(cfg.foes, 0, f, 0, cfg.foes.length);
        f[f.length - 1] = i;
        cfg.foes = f;
        Sfx.play(Sfx.SELECT);
    }

    private void removeFoe(int k) {
        if (cfg.foes.length <= 1) {
            Sfx.play(Sfx.EMPTY);
            say("ALMENO UN AVVERSARIO");
            return;
        }
        int[] f = new int[cfg.foes.length - 1];
        for (int i = 0, j = 0; i < cfg.foes.length; i++) if (i != k) f[j++] = cfg.foes[i];
        cfg.foes = f;
        Sfx.play(Sfx.SELECT);
    }

    void back() {
        switch (step) {
            case S_TEAM: g.go(Game.BSETUP, BattleMenu.S_TYPE); break;
            case S_FOES: step = S_TEAM; cursor = 0; break;
            default: step = S_FOES; cursor = cfg.foes[0]; break;
        }
    }

    void next() {
        Sfx.play(Sfx.CONFIRM);
        switch (step) {
            case S_TEAM: step = S_FOES; cursor = Math.min(cfg.foes[0], RpgFoe.ROSTER.length - 1); break;
            case S_FOES: step = S_ARENA; break;
            default:
                cfg.seed = g.frame * 31L + System.nanoTime() % 1000;
                g.go(Game.RPG, 0);
                break;
        }
    }

    // ------------------------------------------------------------------ render
    private void button(Gfx gx, int[] r, String label, boolean hot) {
        gx.fillA(r[0], r[1], r[2], r[3], hot ? 0xFF8A1A2A : 0xFF1A1A2A, 220);
        gx.rect(r[0], r[1], r[2], r[3], hot ? 0xFFFFE070 : 0xFF8A8AA8);
        gx.textC(label, r[0] + r[2] / 2, r[1] + r[3] / 2 - 3, hot ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
    }

    private void backdrop(Gfx gx, String sub) {
        for (int y = 0; y < g.H; y++) gx.fill(0, y, g.W, 1, Gfx.mix(0xFF0E1A3A, 0xFF2A3A6A, y / (float) g.H));
        for (int k = 0; k < 24; k++) {
            int sx = (k * 97 + g.frame / 3) % g.W, sy = (k * 53 + g.frame / 2) % g.H;
            gx.fill(sx, sy, 2, 2, RpgArt.BLOCK_COL[k % RpgArt.BLOCK_COL.length]);
        }
        gx.textC("COMBATTIMENTO RPG", g.W / 2, 4, 0xFFFFE070, 0xFF000000, 2);
        if (noteT > 0 && note != null) gx.textC(note, g.W / 2, 24, 0xFFFFE070, 0xFF000000, 1);
        else gx.textC(sub, g.W / 2, 24, 0xFFFFFFFF, 0xFF000000, 1);
    }

    void render(Gfx gx) {
        switch (step) {
            case S_TEAM: renderTeam(gx); break;
            case S_FOES: renderFoes(gx); break;
            default: renderArena(gx); break;
        }
    }

    private void renderTeam(Gfx gx) {
        backdrop(gx, "1/3  LA TUA SQUADRA: UNO O DUE EROI (A E B)");
        for (int i = 0; i < Hero.ALL.length; i++) {
            Hero h = Hero.ALL[i];
            int[] r = card(i);
            int slotA = cfg.team[0] == i ? 0 : -1, slotB = cfg.team.length > 1 && cfg.team[1] == i ? 1 : -1;
            boolean lit = slotA >= 0 || slotB >= 0;
            gx.fillA(r[0], r[1], r[2], r[3], lit ? 0xFF2A2A5A : 0xFF14142A, 225);
            gx.rect(r[0], r[1], r[2], r[3], lit ? 0xFFFFE070 : 0xFF5A5A7A);
            if (cursor == i) gx.rect(r[0] + 1, r[1] + 1, r[2] - 2, r[3] - 2, 0xFFFFFFFF);
            int bob = lit ? (int) Math.round(StrictMath.sin((g.frame + i * 13) * 0.12) * 2) : 0;
            Sprite s = h.frames[lit ? HeroArt.IDLE0 + (g.frame / 30) % 2 : HeroArt.IDLE0].scaled(2);
            gx.blit(s, r[0] + r[2] / 2 - s.w / 2, r[1] + 6 + bob, false, lit ? 255 : 170, 0);
            if (slotA >= 0 && slotB >= 0) { // twice: the second in other clothes
                Sprite cs = h.frames(1)[HeroArt.IDLE0];
                gx.blit(cs, r[0] + r[2] - cs.w - 2, r[1] + 40, true);
            }
            gx.textC(h.first(), r[0] + r[2] / 2, r[1] + 66, 0xFFFFFFFF, 0xFF000000, 1);
            int exp = g.save.rpgExp[i], lv = Rpg.levelOf(exp);
            gx.textC("LV " + lv, r[0] + r[2] / 2, r[1] + 77, 0xFFFFE070, 0xFF000000, 1);
            gx.textC("PV " + Rpg.stat(i, 0, lv) + " PA " + Rpg.stat(i, 1, lv), r[0] + r[2] / 2, r[1] + 88, 0xFFB0B0C8, 0xFF000000, 1);
            gx.textC("POT " + Rpg.stat(i, 2, lv) + " VEL " + Rpg.stat(i, 4, lv), r[0] + r[2] / 2, r[1] + 97, 0xFFB0B0C8, 0xFF000000, 1);
            if (slotA >= 0) RpgArt.btn(gx, r[0] + r[2] / 2 - (slotB >= 0 ? 8 : 0), r[1] + 112, 0);
            if (slotB >= 0) RpgArt.btn(gx, r[0] + r[2] / 2 + (slotA >= 0 ? 8 : 0), r[1] + 112, 1);
        }
        gx.textC("TOCCA UN EROE PER METTERLO O TOGLIERLO. IL PRIMO USA A, IL SECONDO B.", g.W / 2, card(0)[1] + 128, 0xFFC0C0D8, 0xFF000000, 1);
        button(gx, backBtn(), "INDIETRO", false);
        button(gx, nextBtn(), "AVANTI", cursor == Hero.ALL.length);
    }

    private void renderFoes(Gfx gx) {
        backdrop(gx, "2/3  GLI AVVERSARI: DA 1 A 4");
        int n = RpgFoe.ROSTER.length;
        for (int i = 0; i < n; i++) {
            int[] r = cell(i);
            RpgFoe f = RpgFoe.ROSTER[i];
            int bg = f.hero >= 0 ? 0xFF1A2A3A : f.boss ? 0xFF3A1A2A : 0xFF14142A;
            gx.fillA(r[0], r[1], r[2], r[3], bg, 225);
            gx.rect(r[0], r[1], r[2], r[3], cursor == i ? 0xFFFFFFFF : f.boss ? 0xFFB04A5A : 0xFF4A4A6A);
            Sprite s = foeThumb(i);
            gx.blit(s, r[0] + r[2] / 2 - s.w / 2, r[1] + r[3] / 2 - s.h / 2);
            int cnt = 0;
            for (int x : cfg.foes) if (x == i) cnt++;
            if (cnt > 0) gx.textO("" + cnt, r[0] + 2, r[1] + 2, 0xFFFFE070, 0xFF000000, 1);
        }
        // the line-up
        for (int k = 0; k < 4; k++) {
            int[] r = slot(k);
            gx.fillA(r[0], r[1], r[2], r[3], 0xFF101020, 220);
            gx.rect(r[0], r[1], r[2], r[3], k < cfg.foes.length ? 0xFFFFE070 : 0xFF3A3A50);
            if (k < cfg.foes.length) {
                Sprite s = foeThumb(cfg.foes[k]);
                gx.blit(s, r[0] + r[2] / 2 - s.w / 2, r[1] + r[3] / 2 - s.h / 2);
                gx.text("X", r[0] + r[2] - 6, r[1] + 1, 0xFFFF8A7A);
            }
        }
        RpgFoe f = RpgFoe.ROSTER[cursor];
        int[] s0 = slot(3);
        int ix = s0[0] + s0[2] + 10, iy = s0[1];
        gx.textO(f.name, ix, iy, f.boss ? 0xFFFF9A8A : 0xFFFFFFFF, 0xFF000000, 1);
        gx.textO("PV " + f.hp + "  POT " + f.pow + "  DIF " + f.def + "  VEL " + f.spd, ix, iy + 10, 0xFFB0B0C8, 0xFF000000, 1);
        String tr = f.traits();
        if (tr.length() > 0) gx.textO(tr.length() > 34 ? tr.substring(0, tr.indexOf(':') > 0 ? tr.indexOf(':') : 34) : tr, ix, iy + 20, 0xFFFFE070, 0xFF000000, 1);
        button(gx, backBtn(), "INDIETRO", false);
        button(gx, diffBtn(), "DIFFICOLTÀ: " + Rpg.DIFF_NAMES[cfg.diff], false);
        button(gx, nextBtn(), "AVANTI", false);
    }

    private void renderArena(Gfx gx) {
        int[] a = Rpg.ARENAS[cfg.arena];
        Theme th = Theme.get(a[0]);
        th.stage = a[1];
        th.drawBackground(gx, 40 + g.frame * 0.2f, 0, g.H, g.frame);
        RpgArt.floor(gx, th, 128, 176, g.frame);
        // the line-up, as in the battle
        int nt = cfg.team.length;
        for (int i = 0; i < nt; i++) {
            Hero h = Hero.ALL[cfg.team[i]];
            Sprite s = h.frames(i == 1 && cfg.team[0] == cfg.team[1] ? 1 : 0)[HeroArt.IDLE0 + (g.frame / 30 + i) % 2];
            int x = Math.round(nt == 1 ? Math.max(64, g.W * 0.2f) : Math.max(78, g.W * 0.23f) - i * 40), y = nt == 1 ? 154 : i == 0 ? 162 : 146;
            gx.blit(s, x - s.w / 2, y - s.h);
        }
        int nf = cfg.foes.length;
        float[][][] pos = {{{0.5f, 154}}, {{0.22f, 160}, {0.8f, 145}}, {{0.1f, 162}, {0.5f, 144}, {0.92f, 160}},
                {{0.04f, 162}, {0.36f, 144}, {0.66f, 162}, {0.98f, 145}}};
        float hx0 = nt == 1 ? Math.max(64, g.W * 0.2f) : Math.max(78, g.W * 0.23f);
        float xl = Math.max(g.W * 0.44f, hx0 + 84), xr = Math.max(xl + 110, g.W - 150);
        for (int i = 0; i < nf; i++) {
            RpgFoe f = RpgFoe.ROSTER[cfg.foes[i]];
            Sprite s = f.icon();
            float[] p = pos[nf - 1][i];
            int x = Math.round(xl + (xr - xl) * p[0]), y = Math.round(p[1]) - f.hover;
            gx.blit(s, x - s.w / 2, y - s.h, f.hero >= 0 || f.faceR);
        }
        gx.fillA(0, 0, g.W, 38, 0xFF000000, 140);
        gx.textC("3/3  DOVE SI COMBATTE?", g.W / 2, 4, 0xFFFFFFFF, 0xFF000000, 1);
        gx.textC(Rpg.ARENA_NAMES[cfg.arena], g.W / 2, 18, 0xFFFFE070, 0xFF000000, 2);
        for (int d = -1; d <= 1; d += 2) {
            int[] r = arrow(d);
            gx.fillA(r[0], r[1], r[2], r[3], 0xFF101020, 160);
            gx.rect(r[0], r[1], r[2], r[3], 0xFFFFFFFF);
            gx.textC(d < 0 ? "<" : ">", r[0] + r[2] / 2, r[1] + r[3] / 2 - 7, 0xFFFFFFFF, 0xFF000000, 2);
        }
        button(gx, backBtn(), "INDIETRO", false);
        button(gx, nextBtn(), "COMBATTI!", true);
    }
}
