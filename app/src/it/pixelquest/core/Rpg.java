package it.pixelquest.core;

import java.util.ArrayList;

/**
 * The turn-based battle (the "RPG" battle): your one or two heroes on the left, one to four opponents on the right.
 * <p>
 * Every round each fighter acts once, the fastest first. On a hero's turn the command blocks float over his head:
 * ATTACCO (his own move), MARTELLO, OGGETTI (Sicilian snacks for PV and PA), SPECIALE (his special move, for PA),
 * COMBINATO (an attack of the two heroes together, PA from both) and FUGA. Every attack has a timed press: the
 * first hero uses A, the second B. On the opponents' turn their attacks can be dodged by jumping (the hero's own
 * button) and countered with the hammer (C), and a good dodge or counter hurts them back.
 */
final class Rpg {
    static final int ATT = 0, HAM = 1, ITEM = 2, SPEC = 3, COMBO = 4, FLEE = 5, KID = 6, INSIDE = 7;
    static final String[] BLOCK_NAME = {"ATTACCO", "MARTELLO", "OGGETTI", "SPECIALE", "COMBINATO", "FUGA", "PICCOLO", "DA DENTRO"};
    static final String[] KID_NAME = {"PICCOLO MATTIA", "PICCOLO GIUSEPPE"};
    static final String[] KID_MOVE = {"MARTELLO GIOCATTOLO", "FIONDA"};
    static final String[] DIFF_NAMES = {"FACILE", "NORMALE", "DIFFICILE"};
    /** arenas: {theme, stage} */
    static final int[][] ARENAS = {{0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 3}, {5, 1}, {6, 3}, {Theme.TRAPANI, 0}, {Theme.TRAPANI, 1}, {Theme.KFC, 3}};
    static final String[] ARENA_NAMES = {"IL LUNGOMARE DI CAPO D'ORLANDO", "LE SALINE DI PACECO", "BARCELLONA SOTTO LA NEVE",
            "IL VULCANO DI NASO", "VIALE DELLE SCIENZE", "UN'AULA DI UNIPA", "I TETTI DI UNIPA DI NOTTE", "LE MURA DI TRAPANI",
            "LA FUNIVIA DI ERICE", "LA SALA DEL KFC"};

    // the snacks
    static final String[] ITEM_NAME = {"ARANCINO", "CANNOLO", "GRANITA AL LIMONE", "CAFFÈ", "CASSATA", "PANE E PANELLE",
            "BRIOCHE COL GELATO", "MARZAPANE"};
    static final String[] ITEM_DESC = {"+20 PV A UN EROE", "+45 PV A UN EROE", "+8 PA A UN EROE", "+20 PA A UN EROE",
            "RIMETTE IN PIEDI UN EROE KO (METÀ PV)", "+25 PV A TUTTI E DUE", "PV E PA AL MASSIMO A UN EROE", "+10 PA A TUTTI E DUE"};
    static final int[] ITEM_START = {4, 2, 3, 1, 1};

    // the combined attacks
    static final String[] COMBO_NAME = {"ARANCINO GIGANTE", "LANCIO DELL'AMICO", "APE CALESSINO"};
    static final int[] COMBO_COST = {4, 5, 8};
    static final String[] COMBO_DESC = {"PASSATEVI L'ARANCINO: PREME CHI LO RICEVE, QUANDO GLI ARRIVA.",
            "UNO LANCIA L'ALTRO SUL NEMICO: PREME CHI ATTERRA, A TURNO.",
            "IN APE CONTRO TUTTI: PREMETE A E B ALTERNATI, PIÙ VELOCI CHE POTETE!"};

    // the specials
    static final int[] SPEC_COST = {6, 7, 6, 7, 6, 6};
    static final String[] SPEC_DESC = {"5 PUGNI A RITMO (% A OGNI ANELLO), POI PIÙ FORTE PER 3 TURNI.",
            "6 COLPI SUI NEMICI: PREMI % A OGNI ANELLO.", "3 FONTANE DI MONETE SU TUTTI: % QUANDO LA MONETA È IN ALTO.",
            "TIENI PREMUTO % E LASCIA QUANDO LA BARRA È NEL ROSSO.", "PREMI % PIÙ VOLTE CHE PUOI: IL PALLONE TRAVOLGE TUTTI.",
            "5 COSCE DI POLLO PIOVONO SUI NEMICI: % QUANDO ATTERRANO."};
    static final String[] ATT_NAME = {"PUGNO", "PISTOLA", "MONETA", "MAZZA", "PALLONE", "CODA"};
    static final String[] ATT_DESC = {"CORRE E COLPISCE: % QUANDO IL PUGNO ARRIVA, PER UN MONTANTE. NON TOCCARE GLI SPINOSI!",
            "PREMI % QUANDO IL MIRINO SI CHIUDE SUL BERSAGLIO.", "PREMI % QUANDO LA MONETA ATTERRA: ESPLODE IN BANCONOTE.",
            "PREMI % NEL MOMENTO DEL COLPO PER UN FUORICAMPO.", "PREMI % OGNI VOLTA CHE TI TORNA IL PALLONE (FINO A 4 TIRI).",
            "PREMI % ALLO SCHIOCCO: LA CODA LO AFFERRA E LO SBATTE A TERRA."};

    // hero stats (level 1) and growth per level: PV, PA, POT, DIF, VEL
    static final int[][] BASE = {{30, 10, 8, 4, 7}, {26, 14, 7, 3, 9}, {24, 18, 6, 3, 8}, {34, 10, 9, 5, 4}, {28, 12, 7, 4, 10}, {28, 13, 7, 4, 8}};
    static final float[][] GROW = {{4f, 1.2f, 1.3f, 0.8f, 0.8f}, {3.5f, 1.6f, 1.1f, 0.6f, 1f}, {3.2f, 2f, 1f, 0.6f, 0.9f},
            {4.5f, 1.1f, 1.4f, 1f, 0.5f}, {3.8f, 1.4f, 1.1f, 0.7f, 1.1f}, {3.8f, 1.5f, 1.2f, 0.7f, 0.9f}};
    static final String[] STAT_NAME = {"PV", "PA", "POT", "DIF", "VEL"};
    static final int MAX_LV = 30;

    static int stat(int hero, int k, int lv) {
        return BASE[hero][k] + (int) Math.floor((lv - 1) * GROW[hero][k]);
    }

    static int expFor(int lv) {
        return 10 * (lv - 1) * (lv - 1) + 10 * (lv - 1);
    }

    static int levelOf(int exp) {
        int l = 1;
        while (l < MAX_LV && exp >= expFor(l + 1)) l++;
        return l;
    }

    // physics of a dodge
    static final float JUMP_V = 4.2f, GRAV = 0.26f;
    static final int HAM_ON0 = 3, HAM_ON1 = 10, HAM_CD = 26;

    static final class Config {
        int[] team = {0};
        int[] foes = {0};
        int diff = 1, arena;
        long seed = 1;
        /** the ground of the battle (a theme of the RPG story's map), -1 = from the arena */
        int scene = -1;
        /** the RPG story in 2012: the little Mattia and Giuseppe ride on the big ones' backs (buttons C and S) */
        boolean kids;
        /** a giant battle: Andrea Gigante alone against a giant (his stats: PV, PA, POT, DIF, VEL) */
        boolean giant;
        int[] giantStats = {120, 24, 16, 8, 7};
        /** the RPG story: the opponents' level (0 = the party's), a boss (no running away), a first blow (1 jump, 2 hammer, 3 water) */
        int foeLevel, first;
        boolean boss;

        Config copy() {
            Config c = new Config();
            c.team = team.clone();
            c.foes = foes.clone();
            c.diff = diff;
            c.arena = arena;
            c.seed = seed;
            c.foeLevel = foeLevel;
            c.scene = scene;
            c.kids = kids;
            c.giant = giant;
            c.giantStats = giantStats.clone();
            c.first = first;
            c.boss = boss;
            return c;
        }
    }

    /** One fighter. */
    final class Unit {
        boolean hero;
        int id, slot, alt;
        RpgFoe foe;
        String name;
        int hp, maxHp, pa, maxPa, pow, def, spd, lvl;
        float hx, hy, x, y, z, vz, px;
        boolean air;
        int face;
        int pose = -1;
        boolean ko;
        int dying, flash, hurtT, shake, hammerT = 99, ssj, stun;
        /** a hammer in the hands: its angle (radians, 0 = up) */
        boolean holdHammer;
        float hamAng;
        boolean gold, hidden;
        /** the little one of 2012 on the back (slot 0: the little Mattia, slot 1: the little Giuseppe) */
        boolean hasKid, kidOff, kidOnHead;
        float kx, ky, kz;
        int kidPose = -1;

        boolean gone() {
            return !hero && hp <= 0 && dying > 40;
        }

        boolean alive() {
            return hero ? !ko : hp > 0;
        }

        boolean flying() {
            return foe != null && foe.flying();
        }

        boolean spiky() {
            return foe != null && foe.spiky;
        }

        Sprite sprite() {
            if (hero && cfg.giant) {
                Sprite[] f = giantFrames();
                if (ko) return f[HeroArt.DEAD];
                if (hurtT > 0) return f[HeroArt.HURT];
                if (duckT > 0) return f[HeroArt.CROUCH];
                if (hammerT < 12) return f[HeroArt.ACT1];
                if (pose >= 0) return f[pose];
                if (Math.abs(x - px) > 0.3f) return f[HeroArt.RUN0 + (t / 5) % 4];
                return f[HeroArt.IDLE0 + (t / 30) % 2];
            }
            if (hero || foe.hero >= 0) {
                Hero h = Hero.ALL[hero ? id : foe.hero];
                Sprite[] f = ssj > 0 && h.id == 0 ? h.ssjFrames(alt) : h.frames(alt);
                int fr;
                if (hero && ko) fr = HeroArt.DEAD;
                else if (hurtT > 0) fr = HeroArt.HURT;
                else if (pose >= 0) fr = !hero && pose == 2 ? HeroArt.ACT0 : pose;
                else if (air || z > 2 && hero) fr = vz > 0 ? HeroArt.JUMP : HeroArt.FALL;
                else if (Math.abs(x - px) > 0.3f) fr = HeroArt.RUN0 + (t / 4) % 4;
                else if (phase == P_WIN && hero) fr = (t / 20) % 2 == 0 ? HeroArt.VICTORY : HeroArt.IDLE0;
                else fr = HeroArt.IDLE0 + (t / 30 + slot) % 2;
                return f[fr];
            }
            Sprite[] s = foe.spr;
            if (pose >= 0 && s.length > 2) return s[Math.min(s.length - 1, 2)];
            return s[(t / (flying() ? 8 : 16) + slot) % 2];
        }

        /** body size, for the hits */
        int bw() {
            return hero || foe.hero >= 0 ? Math.round(12 * K) : Math.max(8, foe.spr[0].w - 4);
        }

        int bh() {
            return hero || foe.hero >= 0 ? Math.round(24 * K) : Math.max(8, foe.spr[0].h - 2);
        }

        /** ducking (Andrea Gigante, B): the body is half as tall */
        int duckT;

        float top() {
            return y - z - bh();
        }

        int btn() {
            return slot;
        }
    }

    /** Something an opponent sends at the heroes: a shot, or the opponent itself (a charge, a leap, a dive). */
    final class Threat {
        Unit owner, target;
        boolean body;
        float x, y, z, vx, vz, grav;
        int w, h;
        boolean stomp, hammer, reflect, spiky, alive = true, back, boomer, turned, lob, wave;
        float mult = 1f, turnX, rot;
        Sprite spr;
        final boolean[] done = new boolean[2];
        int countered;
    }

    /** A timed press. */
    static final class Cue {
        int at, btn, grade = -1, pressT = -999;
        float x, y;
        boolean early() {
            return grade == 0 && pressT >= 0 && pressT < at;
        }
    }

    /** A thing flying from A to B (a bullet, a coin, a fireball...), hitting on arrival. */
    final class Missile {
        Sprite s;
        float x0, y0, x1, y1, arc;
        int n, k;
        Unit src, tg;
        float mult, pow;
        boolean spin, flip;
        Missile(Sprite s, float x0, float y0, float x1, float y1, int n, float arc) {
            this.s = s;
            this.x0 = x0;
            this.y0 = y0;
            this.x1 = x1;
            this.y1 = y1;
            this.n = Math.max(1, n);
            this.arc = arc;
        }
        float x() {
            return x0 + (x1 - x0) * k / (float) n;
        }
        float y() {
            float u = k / (float) n;
            return y0 + (y1 - y0) * u - arc * 4 * u * (1 - u);
        }
    }

    static final class Pop {
        String s;
        float x, y;
        int col, t, life = 50, scale = 1;
    }

    static final class Fx {
        Sprite s;
        float x, y, vx, vy, g;
        int t, life;
        boolean ring;
        int col;
    }

    // ------------------------------------------------------------------ state
    static final int P_INTRO = 0, P_MENU = 1, P_TARGET = 2, P_ITEMS = 3, P_ALLY = 4, P_COMBOS = 5, P_ACT = 6, P_NEXT = 7,
            P_WIN = 8, P_LOSE = 9, P_FLED = 10;
    final Game g;
    final Config cfg;
    final Rng rng;
    final ArrayList<Unit> heroes = new ArrayList<>(), foes = new ArrayList<>(), order = new ArrayList<>();
    final ArrayList<Threat> threats = new ArrayList<>();
    final ArrayList<Missile> missiles = new ArrayList<>();
    final ArrayList<Pop> pops = new ArrayList<>();
    final ArrayList<Fx> fx = new ArrayList<>();
    int[] items = ITEM_START.clone();
    /** the RPG story: the party (levels, PV and PA that stay from one battle to the next, the snacks), else null */
    Quest.Party party;
    int coinGain;
    int t, phase = P_INTRO, phaseT, turn, round;
    Unit cur;
    Act act;
    int block, tsel, isel, csel, asel, targetMode, chosenItem, chosenCombo;
    final int[] lastBlock = new int[2];
    String note;
    int noteT;
    final int theme, stage;
    int partyLv;
    // results
    int expGain, outcome; // 0 none, 1 won, 2 lost, 3 fled
    final int[][] lvBefore = new int[2][], lvAfter = new int[2][];
    final int[] levelBefore = new int[2], levelAfter = new int[2];
    int resultSel, exitChoice = -1;
    boolean paused;
    int pauseSel;
    // statistics
    int excellent, good, missed, dodged, countered, hitsTaken;
    // input of this frame
    final boolean[] pressed = new boolean[4], held = new boolean[4], released = new boolean[4];
    private final boolean[] heldBefore = new boolean[4];
    /** test driver: plays by itself (null = a person plays) */
    Bot bot;

    /** the battle is drawn at half the screen size and then doubled: everybody looks closer */
    int ww() {
        return g.W / 2;
    }

    int wh() {
        return g.H / 2;
    }

    /** the size of things: 2 in a giant battle */
    float K = 1f;
    int insideUses;
    Gfx zg;
    Sprite sceneSpr;
    int sceneTheme;
    /** the command blocks turning in a circle: where each one is on the screen (for the taps), the turning angle */
    float[][] blockPos = new float[0][];
    float carousel;

    int exc() {
        return cfg.diff == 0 ? 3 : 2;
    }

    int goodW() {
        return cfg.diff == 0 ? 9 : cfg.diff == 1 ? 6 : 5;
    }

    float speedK() {
        return cfg.diff == 0 ? 0.85f : cfg.diff == 1 ? 1f : 1.15f;
    }

    Rpg(Game g, Config cfg) {
        this(g, cfg, null);
    }

    Rpg(Game g, Config cfg, Quest.Party party) {
        this.g = g;
        this.party = party;
        if (party != null) items = party.items;
        this.cfg = cfg.copy();
        RpgArt.init();
        RpgFoe.init();
        rng = new Rng(cfg.seed);
        int[] a = ARENAS[Math.max(0, Math.min(ARENAS.length - 1, cfg.arena))];
        theme = a[0];
        stage = a[1];
        int[] arenaScene = {QuestArt.CAPO, QuestArt.SALINE, QuestArt.BOSCO, QuestArt.ETNA, QuestArt.PALERMO, QuestArt.UNIPA, QuestArt.UNIPA,
                QuestArt.TRAPANI, QuestArt.TORRE, QuestArt.PALERMO};
        sceneTheme = cfg.scene >= 0 ? cfg.scene : arenaScene[Math.max(0, Math.min(arenaScene.length - 1, cfg.arena))];
        QuestArt.init();
        // the heroes, with their level from the save
        int lvSum = 0;
        for (int i = 0; i < cfg.team.length; i++) {
            Unit u = new Unit();
            u.hero = true;
            u.id = cfg.team[i];
            u.slot = i;
            u.alt = i == 1 && cfg.team[0] == cfg.team[1] ? 1 : 0;
            u.name = Hero.ALL[u.id].first();
            if (party != null) {
                u.lvl = party.lvl[i];
                u.maxHp = party.stat(i, 0);
                u.maxPa = party.stat(i, 1);
                u.pow = party.stat(i, 2);
                u.def = party.stat(i, 3);
                u.spd = party.stat(i, 4);
                u.hp = Math.max(1, Math.min(u.maxHp, party.hp[i]));
                u.pa = Math.max(0, Math.min(u.maxPa, party.pa[i]));
            } else {
                u.lvl = levelOf(g.save.rpgExp[u.id]);
                u.maxHp = u.hp = stat(u.id, 0, u.lvl);
                u.maxPa = u.pa = stat(u.id, 1, u.lvl);
                u.pow = stat(u.id, 2, u.lvl);
                u.def = stat(u.id, 3, u.lvl);
                u.spd = stat(u.id, 4, u.lvl);
            }
            u.face = 1;
            u.hasKid = cfg.kids && (u.id == 0 || u.id == 1);
            lvSum += u.lvl;
            heroes.add(u);
        }
        partyLv = Math.max(1, Math.round(lvSum / (float) cfg.team.length));
        if (cfg.giant) { // one fighter: Andrea Gigante
            K = 2f;
            heroes.clear();
            Unit u = new Unit();
            u.hero = true;
            u.id = 3;
            u.slot = 0;
            u.name = "ANDREA GIGANTE";
            u.lvl = partyLv;
            int[] gs = cfg.giantStats;
            u.maxHp = u.hp = gs[0];
            u.maxPa = u.pa = gs[1];
            u.pow = gs[2];
            u.def = gs[3];
            u.spd = gs[4];
            u.face = 1;
            heroes.add(u);
            items = new int[0];
        }
        float hpK = cfg.diff == 0 ? 0.75f : cfg.diff == 1 ? 1f : 1.35f, powK = cfg.diff == 0 ? 0.8f : cfg.diff == 1 ? 1f : 1.2f;
        for (int i = 0; i < cfg.foes.length; i++) {
            RpgFoe f = RpgFoe.ROSTER[Math.max(0, Math.min(RpgFoe.ROSTER.length - 1, cfg.foes[i]))];
            Unit u = new Unit();
            u.foe = f;
            u.slot = i;
            u.name = f.name;
            u.lvl = cfg.foeLevel > 0 ? cfg.foeLevel : partyLv;
            int L = u.lvl - 1;
            u.maxHp = u.hp = Math.max(1, Math.round(f.hp * (1 + 0.15f * L) * hpK));
            u.pow = Math.max(1, Math.round((f.pow + 0.9f * L) * powK));
            u.def = Math.round(f.def + 0.35f * L);
            u.spd = f.spd + L / 3;
            u.face = -1;
            if (f.hero >= 0) {
                boolean mine = false;
                for (int h : cfg.team) if (h == f.hero) mine = true;
                int same = 0;
                for (int j = 0; j < i; j++) if (cfg.foes[j] == cfg.foes[i]) same++;
                u.alt = Math.min(3, (mine ? 1 : 0) + same + (mine && same > 0 ? 1 : 0));
                u.name = Hero.ALL[f.hero].first();
            } else {
                int same = 0;
                for (int j = 0; j < i; j++) if (cfg.foes[j] == cfg.foes[i]) same++;
                if (same > 0) u.name = f.name + " " + (char) ('A' + same);
            }
            foes.add(u);
        }
        layout();
        for (Unit h : heroes) {
            h.x = h.px = h.hx - 90 - h.slot * 20;
            h.y = h.hy;
        }
        for (Unit f : foes) {
            f.x = f.px = f.hx;
            f.y = f.hy;
            f.z = f.flying() ? f.foe.hover : 0;
            f.flash = 0;
        }
    }

    /** Where everyone stands. */
    void layout() {
        int W = ww();
        if (cfg.giant) {
            heroes.get(0).hx = W * 0.24f;
            heroes.get(0).hy = 102;
            for (int i = 0; i < foes.size(); i++) {
                foes.get(i).hx = W * (0.7f + 0.14f * i);
                foes.get(i).hy = 102 - 8 * i;
            }
            return;
        }
        if (heroes.size() == 1) {
            Unit h = heroes.get(0);
            h.hx = W * 0.22f;
            h.hy = 86;
        } else {
            Unit a = heroes.get(0), b = heroes.get(1);
            a.hx = W * 0.27f;
            a.hy = 92;
            b.hx = a.hx - 28;
            b.hy = 78;
        }
        float[][][] pos = {{{0.5f, 86}}, {{0.2f, 92}, {0.8f, 78}}, {{0.08f, 93}, {0.5f, 77}, {0.92f, 92}},
                {{0.02f, 93}, {0.36f, 77}, {0.66f, 93}, {0.98f, 78}}};
        float xl = Math.max(W * 0.47f, heroes.get(0).hx + 48), xr = W - 44;
        float[][] p = pos[foes.size() - 1];
        for (int i = 0; i < foes.size(); i++) {
            Unit f = foes.get(i);
            f.hx = xl + (xr - xl) * p[i][0];
            f.hy = p[i][1];
        }
    }

    // ------------------------------------------------------------------ flow
    void update(Input in) {
        // the buttons of this frame
        pressed[0] = in.aP;
        pressed[1] = in.bP;
        pressed[2] = in.cP;
        pressed[3] = in.sP;
        held[0] = in.a;
        held[1] = in.b;
        held[2] = in.c;
        held[3] = in.s;
        if (bot != null) bot.input(this);
        for (int k = 0; k < 4; k++) {
            released[k] = heldBefore[k] && !held[k];
            heldBefore[k] = held[k];
        }
        if (paused) {
            updatePause(in);
            return;
        }
        if ((in.pauseP || in.backP) && phase != P_WIN && phase != P_LOSE && phase != P_FLED) {
            paused = true;
            pauseSel = 0;
            Sfx.play(Sfx.PAUSE);
            return;
        }
        t++;
        phaseT++;
        if (noteT > 0) noteT--;
        for (Unit u : all()) u.px = u.x;
        switch (phase) {
            case P_INTRO:
                boolean in0 = true;
                for (Unit h : heroes) if (!runTo(h, h.hx, h.hy, 3.2f)) in0 = false;
                if (phaseT == 1) for (Unit f : foes) puff(f.x, f.y - f.z - f.bh() / 2f);
                if (in0 && phaseT > 50) {
                    for (Unit h : heroes) h.face = 1;
                    firstBlow();
                    startRound();
                }
                break;
            case P_MENU:
                updateMenu(in);
                break;
            case P_TARGET:
                updateTarget(in);
                break;
            case P_ITEMS:
                updateItems(in);
                break;
            case P_ALLY:
                updateAlly(in);
                break;
            case P_COMBOS:
                updateCombos(in);
                break;
            case P_ACT:
                if (act != null) {
                    for (int k = 0; k < 4; k++) if (pressed[k]) act.press(k);
                    for (int k = 0; k < 4; k++) if (released[k]) act.release(k);
                    act.expire();
                    if (act.step()) {
                        act.end();
                        act = null;
                        phase = P_NEXT;
                        phaseT = 0;
                    }
                }
                break;
            case P_NEXT:
                if (phaseT > 14 && threats.isEmpty() && missiles.isEmpty() && !anyDying()) nextTurn();
                break;
            default: // the end
                if (party != null) {
                    if (phaseT > (bot != null ? 2 : 80)) exitChoice = 9;
                } else if (phaseT > 70) updateResults(in);
                break;
        }
        updateUnits();
        updateThreats();
        updateMissiles();
        updateFx();
    }

    ArrayList<Unit> all() {
        ArrayList<Unit> a = new ArrayList<>(heroes);
        a.addAll(foes);
        return a;
    }

    boolean anyDying() {
        for (Unit f : foes) if (f.hp <= 0 && f.dying > 0 && f.dying <= 40) return true;
        return false;
    }

    /** the RPG story: the enemy was hit on the map before the battle */
    void firstBlow() {
        if (cfg.first <= 0) return;
        Unit f = foes.get(0), h = heroes.get(0);
        if (cfg.first == 3) {
            f.stun = 1;
            pop("BAGNATO: SALTA UN TURNO", f.x, f.top() - 16, 0xFF8AC8FF);
            return;
        }
        pop(cfg.first == 1 ? "SALTO A SORPRESA!" : "MARTELLATA A SORPRESA!", f.x, f.top() - 16, 0xFFFFE070);
        hit(h, f, cfg.first == 1 ? 1f : 1.3f);
        if (cfg.first == 2 && f.hp > 0) f.stun = 1;
    }

    void startRound() {
        round++;
        order.clear();
        order.addAll(heroes);
        order.addAll(foes);
        // the fastest first; heroes win the ties
        for (int i = 1; i < order.size(); i++)
            for (int j = i; j > 0; j--) {
                Unit a = order.get(j - 1), b = order.get(j);
                int sa = a.spd * 2 + (a.hero ? 1 : 0), sb = b.spd * 2 + (b.hero ? 1 : 0);
                if (sb > sa) {
                    order.set(j - 1, b);
                    order.set(j, a);
                }
            }
        turn = -1;
        nextTurn();
    }

    void nextTurn() {
        if (checkEnd()) return;
        while (true) {
            turn++;
            if (turn >= order.size()) {
                startRound();
                return;
            }
            Unit u = order.get(turn);
            if (!u.alive()) continue;
            cur = u;
            break;
        }
        phaseT = 0;
        if (cur.hero) {
            if (cur.ssj > 0) cur.ssj--;
            phase = P_MENU;
            block = Math.min(lastBlock[cur.slot], blocks(cur).length - 1);
            carousel = block;
        } else if (cur.stun > 0) {
            cur.stun--;
            pop("STORDITO", cur.x, cur.top() - 8, 0xFFFFE070);
            phase = P_NEXT;
            phaseT = -20;
        } else {
            act = new FoeAttack(cur);
            phase = P_ACT;
        }
    }

    boolean checkEnd() {
        boolean foesLeft = false, heroesLeft = false;
        for (Unit f : foes) if (f.hp > 0) foesLeft = true;
        for (Unit h : heroes) if (!h.ko) heroesLeft = true;
        if (!foesLeft) {
            win();
            return true;
        }
        if (!heroesLeft) {
            phase = P_LOSE;
            phaseT = 0;
            outcome = 2;
            g.audio.music(Music.GAMEOVER);
            return true;
        }
        return false;
    }

    void win() {
        phase = P_WIN;
        phaseT = 0;
        outcome = 1;
        float k = cfg.diff == 0 ? 0.7f : cfg.diff == 1 ? 1f : 1.5f;
        int sum = 0;
        for (Unit f : foes) sum += f.foe.exp;
        expGain = Math.max(1, Math.round(sum * k * (1 + 0.1f * (partyLv - 1))));
        if (party != null) { // the story: the experience and the coins go to the party
            int fl = Math.max(1, cfg.foeLevel > 0 ? cfg.foeLevel : partyLv);
            expGain = Math.max(1, Math.round(sum * (1 + 0.12f * (fl - 1))));
            coinGain = 0;
            for (Unit f : foes) coinGain += 2 + f.foe.exp / 2 + fl;
            g.audio.music(Music.Q_WIN);
            Sfx.play(Sfx.LIFE);
            return;
        }
        for (Unit h : heroes) {
            int gain = h.ko ? expGain / 2 : expGain;
            int before = g.save.rpgExp[h.id];
            levelBefore[h.slot] = levelOf(before);
            boolean twice = h.slot == 1 && heroes.get(0).id == h.id; // the same hero twice: one share of experience
            if ((bot == null || bot.saveExp) && !twice) g.save.rpgExp[h.id] = Math.min(expFor(MAX_LV), before + gain);
            levelAfter[h.slot] = levelOf(g.save.rpgExp[h.id]);
            lvBefore[h.slot] = stats(h.id, levelBefore[h.slot]);
            lvAfter[h.slot] = stats(h.id, levelAfter[h.slot]);
        }
        g.save.store();
        g.audio.music(Music.CLEAR);
        Sfx.play(Sfx.LIFE);
    }

    static int[] stats(int hero, int lv) {
        int[] s = new int[5];
        for (int k = 0; k < 5; k++) s[k] = stat(hero, k, lv);
        return s;
    }

    // ------------------------------------------------------------------ the hero's menus
    int[] blocks(Unit h) {
        if (cfg.giant) return new int[]{ATT, HAM, SPEC, INSIDE};
        if (h.hasKid) return heroes.size() > 1 ? new int[]{ATT, HAM, KID, ITEM, SPEC, COMBO, FLEE} : new int[]{ATT, HAM, KID, ITEM, SPEC, FLEE};
        return heroes.size() > 1 ? new int[]{ATT, HAM, ITEM, SPEC, COMBO, FLEE} : new int[]{ATT, HAM, ITEM, SPEC, FLEE};
    }

    Unit partner(Unit h) {
        for (Unit o : heroes) if (o != h) return o;
        return null;
    }

    boolean comboOk(int k) {
        Unit o = partner(cur);
        return o != null && !o.ko && cur.pa >= COMBO_COST[k] && o.pa >= COMBO_COST[k];
    }

    boolean blockOk(int b) {
        switch (b) {
            case SPEC: return cur.pa >= SPEC_COST[cur.id];
            case COMBO: return comboOk(0) || comboOk(1) || comboOk(2);
            case ITEM: {
                for (int i = 0; i < items.length; i++) if (items[i] > 0 && itemUsable(i)) return true;
                return false;
            }
            case FLEE: return !cfg.boss;
            case INSIDE: return insideUses < 2;
            default: return true;
        }
    }

    boolean itemUsable(int i) {
        if (i == 4) {
            for (Unit h : heroes) if (h.ko) return true;
            return false;
        }
        return true;
    }

    boolean confirmPressed() {
        return pressed[cur.btn()];
    }

    boolean backPressed() {
        return pressed[2] || heroes.size() == 1 && pressed[1];
    }

    ArrayList<float[]> taps() {
        ArrayList<float[]> out = new ArrayList<>();
        if (bot != null) return out;
        for (float[] tp : g.touch.taps) if (tp.length < 3 || tp[2] == 0) out.add(tp);
        return out;
    }

    /** the taps, in the coordinates of the battle (half the screen) */
    ArrayList<float[]> worldTaps() {
        ArrayList<float[]> out = new ArrayList<>();
        for (float[] tp : taps()) out.add(new float[]{tp[0] / 2f, tp[1] / 2f});
        return out;
    }

    /** where block i is on the screen: on a circle around the hero's head, the chosen one in front */
    int[] blockRect(int i, int n) {
        float[] p = carouselPos(i, n);
        int sz = Math.round(18 * p[2]);
        return new int[]{Math.round(p[0]) - sz / 2, Math.round(p[1]) - sz / 2, sz, sz};
    }

    /** x, y on the screen, scale, depth (1 front, -1 back) of block i */
    float[] carouselPos(int i, int n) {
        float a = (float) ((i - carousel) * 2 * Math.PI / n);
        float depth = (float) Math.cos(a);
        float cx = cur.x * 2, cy = (cur.y - cur.z - (cur.ssj > 0 ? 39 : 28)) * 2 - 24;
        float rx = 40 + n * 4, ry = 12;
        return new float[]{cx + (float) Math.sin(a) * rx, cy + depth * ry, 0.72f + 0.5f * (depth + 1) / 2f, depth};
    }

    void updateMenu(Input in) {
        int[] bl = blocks(cur);
        int n = bl.length;
        if (in.leftP) {
            block = (block + n - 1) % n;
            Sfx.play(Sfx.SELECT);
        }
        if (in.rightP) {
            block = (block + 1) % n;
            Sfx.play(Sfx.SELECT);
        }
        if (bot != null && bot.menuPick >= 0) {
            for (int i = 0; i < n; i++) if (bl[i] == bot.menuPick) block = i;
            bot.menuPick = -1;
            chooseBlock(bl[block]);
            return;
        }
        for (float[] tp : taps())
            for (int i = 0; i < n; i++) {
                int[] r = blockRect(i, n);
                if (tp[0] >= r[0] - 2 && tp[0] < r[0] + r[2] + 2 && tp[1] >= r[1] - 2 && tp[1] < r[1] + r[3] + 2) {
                    if (i == block) chooseBlock(bl[block]);
                    else {
                        block = i;
                        Sfx.play(Sfx.SELECT);
                    }
                    return;
                }
            }
        if (phaseT > 6 && confirmPressed()) chooseBlock(bl[block]);
    }

    void chooseBlock(int b) {
        lastBlock[cur.slot] = block;
        if (!blockOk(b)) {
            Sfx.play(Sfx.EMPTY);
            say(b == SPEC ? "PA INSUFFICIENTI: SERVONO " + SPEC_COST[cur.id] + " PA" : b == COMBO ? (partner(cur).ko ? "L'AMICO È KO" : "PA INSUFFICIENTI")
                    : b == FLEE ? "DA UN BOSS NON SI SCAPPA!" : b == INSIDE ? "MATTIA E GIUSEPPE SONO STANCHI: DUE AIUTI A BATTAGLIA"
                    : "NESSUN OGGETTO UTILIZZABILE");
            return;
        }
        Sfx.play(Sfx.CONFIRM);
        switch (b) {
            case ATT:
            case HAM:
            case KID:
                openTarget(b);
                break;
            case ITEM:
                phase = P_ITEMS;
                isel = firstItem();
                break;
            case SPEC:
                if (cur.id == 0) openTarget(SPEC);
                else start(special(cur, null));
                break;
            case INSIDE:
                insideUses++;
                start(new ActInside(cur));
                break;
            case COMBO:
                phase = P_COMBOS;
                csel = comboOk(0) ? 0 : comboOk(1) ? 1 : 2;
                break;
            default:
                start(new ActFlee());
                break;
        }
        phaseT = 0;
    }

    int firstItem() {
        for (int i = 0; i < items.length; i++) if (items[i] > 0 && itemUsable(i)) return i;
        return 0;
    }

    void say(String s) {
        note = s;
        noteT = 110;
    }

    void start(Act a) {
        act = a;
        phase = P_ACT;
        phaseT = 0;
    }

    ArrayList<Unit> targets(int mode) {
        ArrayList<Unit> out = new ArrayList<>();
        for (Unit f : foes) if (f.hp > 0 && !(mode == HAM && f.flying() && !cfg.giant)) out.add(f);
        return out;
    }

    void openTarget(int mode) {
        ArrayList<Unit> ts = targets(mode);
        if (ts.isEmpty()) {
            Sfx.play(Sfx.EMPTY);
            say("NESSUN NEMICO A TERRA: IL MARTELLO NON ARRIVA");
            phase = P_MENU;
            return;
        }
        targetMode = mode;
        tsel = Math.min(tsel, ts.size() - 1);
        if (bot != null) tsel = bot.pickTarget(this, ts);
        phase = P_TARGET;
        phaseT = 0;
    }

    void updateTarget(Input in) {
        ArrayList<Unit> ts = targets(targetMode);
        if (ts.isEmpty()) {
            phase = P_MENU;
            return;
        }
        tsel = Math.min(tsel, ts.size() - 1);
        if (in.leftP || in.upP) tsel = (tsel + ts.size() - 1) % ts.size();
        if (in.rightP || in.downP) tsel = (tsel + 1) % ts.size();
        if (in.leftP || in.rightP || in.upP || in.downP) Sfx.play(Sfx.SELECT);
        if (backPressed() && bot == null) {
            Sfx.play(Sfx.SELECT);
            phase = targetMode == COMBO ? P_COMBOS : P_MENU;
            return;
        }
        for (float[] tp : worldTaps())
            for (int i = 0; i < ts.size(); i++) {
                Unit f = ts.get(i);
                if (Math.abs(tp[0] - f.x) < f.bw() / 2f + 6 && tp[1] > f.top() - 8 && tp[1] < f.y - f.z + 6) {
                    if (i == tsel) pickTarget(ts.get(i));
                    else {
                        tsel = i;
                        Sfx.play(Sfx.SELECT);
                    }
                    return;
                }
            }
        if (phaseT > 4 && (confirmPressed() || bot != null)) pickTarget(ts.get(tsel));
    }

    void pickTarget(Unit tg) {
        Sfx.play(Sfx.CONFIRM);
        switch (targetMode) {
            case ATT: start(cfg.giant ? new ActPunch(cur, tg) : attack(cur, tg)); break;
            case KID: start(cur.slot == 0 ? new ActKidHammer(cur, tg) : new ActKidSling(cur, tg)); break;
            case HAM: start(cfg.giant ? new ActBat(cur, tg) : new ActHammer(cur, tg)); break;
            case SPEC: start(special(cur, tg)); break;
            default: start(combo(chosenCombo, cur, partner(cur), tg)); break;
        }
    }

    int[] listRect(int i, int n) {
        int w = 250, h = n > 5 ? 16 : 17, x = g.W / 2 - w / 2, y = (n > 5 ? 26 : 30) + i * (h + 2);
        return new int[]{x, y, w, h};
    }

    void updateItems(Input in) {
        int n = items.length;
        if (in.upP) isel = (isel + n - 1) % n;
        if (in.downP) isel = (isel + 1) % n;
        if (in.upP || in.downP) Sfx.play(Sfx.SELECT);
        if (bot != null) isel = bot.item;
        if (backPressed() && bot == null) {
            Sfx.play(Sfx.SELECT);
            phase = P_MENU;
            return;
        }
        for (float[] tp : taps())
            for (int i = 0; i < n; i++) {
                int[] r = listRect(i, n);
                if (tp[0] >= r[0] && tp[0] < r[0] + r[2] && tp[1] >= r[1] && tp[1] < r[1] + r[3]) {
                    if (i == isel) pickItem();
                    else {
                        isel = i;
                        Sfx.play(Sfx.SELECT);
                    }
                    return;
                }
            }
        if (phaseT > 4 && (confirmPressed() || bot != null)) pickItem();
    }

    void pickItem() {
        if (items[isel] <= 0 || !itemUsable(isel)) {
            Sfx.play(Sfx.EMPTY);
            say(items[isel] <= 0 ? "NON NE HAI PIÙ" : "NESSUN EROE KO DA RIANIMARE");
            return;
        }
        Sfx.play(Sfx.CONFIRM);
        chosenItem = isel;
        if (heroes.size() == 1 || isel == 5 || isel == 7) {
            start(new ActItem(cur, cur, isel));
            return;
        }
        phase = P_ALLY;
        phaseT = 0;
        asel = isel == 4 ? (heroes.get(0).ko ? 0 : 1) : cur.slot;
        if (bot != null) asel = bot.ally(this);
    }

    boolean allyOk(Unit h) {
        return chosenItem == 4 ? h.ko : !h.ko;
    }

    void updateAlly(Input in) {
        if (in.leftP || in.rightP || in.upP || in.downP) {
            asel = 1 - asel;
            Sfx.play(Sfx.SELECT);
        }
        if (backPressed() && bot == null) {
            Sfx.play(Sfx.SELECT);
            phase = P_ITEMS;
            return;
        }
        for (float[] tp : worldTaps())
            for (Unit h : heroes)
                if (Math.abs(tp[0] - h.x) < 14 && tp[1] > h.top() - 10 && tp[1] < h.y + 4) {
                    if (asel == h.slot) pickAlly();
                    else asel = h.slot;
                    return;
                }
        if (phaseT > 4 && (confirmPressed() || bot != null)) pickAlly();
    }

    void pickAlly() {
        if (bot != null && !allyOk(heroes.get(asel))) asel = 1 - asel;
        Unit h = heroes.get(asel);
        if (!allyOk(h)) {
            Sfx.play(Sfx.EMPTY);
            return;
        }
        Sfx.play(Sfx.CONFIRM);
        start(new ActItem(cur, h, chosenItem));
    }

    void updateCombos(Input in) {
        int n = COMBO_NAME.length;
        if (in.upP) csel = (csel + n - 1) % n;
        if (in.downP) csel = (csel + 1) % n;
        if (in.upP || in.downP) Sfx.play(Sfx.SELECT);
        if (bot != null) csel = bot.combo;
        if (backPressed() && bot == null) {
            Sfx.play(Sfx.SELECT);
            phase = P_MENU;
            return;
        }
        for (float[] tp : taps())
            for (int i = 0; i < n; i++) {
                int[] r = listRect(i, n);
                if (tp[0] >= r[0] && tp[0] < r[0] + r[2] && tp[1] >= r[1] && tp[1] < r[1] + r[3] + 9) {
                    if (i == csel) pickCombo();
                    else {
                        csel = i;
                        Sfx.play(Sfx.SELECT);
                    }
                    return;
                }
            }
        if (phaseT > 4 && (confirmPressed() || bot != null)) pickCombo();
    }

    void pickCombo() {
        if (!comboOk(csel)) {
            Sfx.play(Sfx.EMPTY);
            say("SERVONO " + COMBO_COST[csel] + " PA A TUTTI E DUE");
            return;
        }
        chosenCombo = csel;
        if (csel == 2) {
            Sfx.play(Sfx.CONFIRM);
            start(combo(2, cur, partner(cur), null));
        } else openTarget(COMBO);
    }

    // ------------------------------------------------------------------ results and pause
    int[] resultBtn(int k) {
        return new int[]{g.W / 2 - 160 + k * 110, g.H - 26, 100, 20};
    }

    void updateResults(Input in) {
        if (bot != null) return;
        if (in.leftP) resultSel = (resultSel + 2) % 3;
        if (in.rightP) resultSel = (resultSel + 1) % 3;
        if (in.leftP || in.rightP) Sfx.play(Sfx.SELECT);
        if (in.aP || in.cP) exitChoice = resultSel;
        if (in.backP) exitChoice = 2;
        for (float[] tp : taps())
            for (int k = 0; k < 3; k++) {
                int[] r = resultBtn(k);
                if (tp[0] >= r[0] && tp[0] < r[0] + r[2] && tp[1] >= r[1] && tp[1] < r[1] + r[3]) exitChoice = k;
            }
        if (exitChoice >= 0) Sfx.play(Sfx.CONFIRM);
    }

    int[] pauseBtn(int k) {
        return new int[]{g.W / 2 - 70, 90 + k * 28, 140, 22};
    }

    void updatePause(Input in) {
        if (in.upP || in.downP) {
            pauseSel = 1 - pauseSel;
            Sfx.play(Sfx.SELECT);
        }
        int pick = -1;
        if (in.aP) pick = pauseSel;
        if (in.pauseP || in.backP || in.bP) pick = 0;
        for (float[] tp : taps())
            for (int k = 0; k < 2; k++) {
                int[] r = pauseBtn(k);
                if (tp[0] >= r[0] && tp[0] < r[0] + r[2] && tp[1] >= r[1] && tp[1] < r[1] + r[3]) pick = k;
            }
        if (pick == 0) {
            paused = false;
            Sfx.play(Sfx.SELECT);
        } else if (pick == 1) {
            paused = false;
            exitChoice = 1;
            Sfx.play(Sfx.CONFIRM);
        }
    }

    // ------------------------------------------------------------------ helpers
    boolean runTo(Unit u, float tx, float ty, float sp) {
        float dx = tx - u.x, dy = ty - u.y;
        float d = (float) Math.sqrt(dx * dx + dy * dy);
        if (d <= sp) {
            u.x = tx;
            u.y = ty;
            return true;
        }
        u.x += dx / d * sp;
        u.y += dy / d * sp;
        if (Math.abs(dx) > 0.5f) u.face = dx > 0 ? 1 : -1;
        return false;
    }

    boolean goHome(Unit u) {
        u.pose = -1;
        u.z = Math.max(0, u.z - 3);
        boolean b = runTo(u, u.hx, u.hy, 4.5f);
        if (b) {
            u.face = u.hero ? 1 : -1;
            if (u.flying()) u.z = u.foe.hover;
            else u.z = 0;
        }
        return b && (u.flying() || u.z == 0);
    }

    float jit() {
        return 0.9f + 0.2f * rng.nextFloat();
    }

    /** A hero (or the heroes together, pow) hits an opponent. */
    int hitPow(float pow, Unit dst, float mult) {
        if (dst.hp <= 0) return 0;
        int d = Math.max(1, Math.round(pow * mult * jit() - dst.def * 0.5f));
        dst.hp = Math.max(0, dst.hp - d);
        dst.flash = 10;
        dst.shake = 8;
        pop("" + d, dst.x, dst.top() - 6, 0xFFFFFFFF, 2);
        Sfx.play(dst.foe.boss ? Sfx.BOSSHIT : Sfx.HIT);
        for (int k = 0; k < 4; k++) spark(dst.x + (k - 2) * 3, dst.y - dst.z - dst.bh() / 2f);
        if (dst.hp <= 0) {
            dst.dying = 1;
            Sfx.play(dst.foe.boss ? Sfx.BOSSDIE : Sfx.SPINKILL);
        }
        return d;
    }

    int hit(Unit src, Unit dst, float mult) {
        return hitPow(src.pow * (src.ssj > 0 ? 1.3f : 1f), dst, mult);
    }

    /** An opponent hits a hero. */
    void hurtHero(Unit h, Unit src, float mult) {
        if (h.ko) return;
        int d = Math.max(1, Math.round(src.pow * mult * jit() - h.def * 0.6f));
        h.hp = Math.max(0, h.hp - d);
        h.hurtT = 26;
        h.flash = 10;
        h.shake = 6;
        hitsTaken++;
        pop("" + d, h.x, h.top() - 6, 0xFFFF6A5A, 2);
        Sfx.play(Sfx.HURT);
        if (h.hp <= 0) {
            h.ko = true;
            h.air = false;
            h.z = 0;
            h.holdHammer = false;
            pop("KO!", h.x, h.top() - 18, 0xFFFF6A5A, 1);
            Sfx.play(Sfx.DIE);
        }
    }

    void pop(String s, float x, float y, int col) {
        pop(s, x, y, col, 1);
    }

    void pop(String s, float x, float y, int col, int scale) {
        Pop p = new Pop();
        p.s = s;
        p.x = x;
        p.y = y;
        p.col = col;
        p.scale = scale;
        pops.add(p);
    }

    void gradePop(int grade, float x, float y) {
        if (grade == 2) {
            pop("ECCELLENTE!", x, y, 0xFFFFE070);
            excellent++;
            Sfx.play(Sfx.COIN);
        } else if (grade == 1) {
            pop("BENE!", x, y, 0xFF7CFF7C);
            good++;
            Sfx.play(Sfx.SELECT);
        } else {
            pop("MANCATO", x, y, 0xFFB0B0C0);
            missed++;
        }
    }

    void puff(float x, float y) {
        for (int k = 0; k < 3; k++) {
            Fx f = new Fx();
            f.s = Art.puff[k % Art.puff.length];
            f.x = x + (k - 1) * 6;
            f.y = y;
            f.vx = (k - 1) * 0.4f;
            f.vy = -0.4f;
            f.life = 22;
            fx.add(f);
        }
    }

    void spark(float x, float y) {
        Fx f = new Fx();
        f.s = Art.sparkle[rng.nextInt(Art.sparkle.length)];
        f.x = x;
        f.y = y;
        f.vx = (rng.nextFloat() - 0.5f) * 2.4f;
        f.vy = -1 - rng.nextFloat() * 1.6f;
        f.g = 0.12f;
        f.life = 22;
        fx.add(f);
    }

    Missile shoot(Sprite s, float x0, float y0, Unit tg, int n, float arc, Unit src, float mult) {
        Missile m = new Missile(s, x0, y0, tg.x, tg.y - tg.z - tg.bh() / 2f, n, arc);
        m.src = src;
        m.tg = tg;
        m.mult = mult;
        missiles.add(m);
        return m;
    }

    Unit randomFoe() {
        ArrayList<Unit> a = targets(ATT);
        return a.isEmpty() ? null : a.get(rng.nextInt(a.size()));
    }

    // ------------------------------------------------------------------ world update
    void updateUnits() {
        for (Unit u : all()) {
            if (u.flash > 0) u.flash--;
            if (u.hurtT > 0) u.hurtT--;
            if (u.shake > 0) u.shake--;
            if (u.hammerT < 99) u.hammerT++;
            if (!u.hero && u.hp <= 0 && u.dying > 0) {
                u.dying++;
                if (u.dying == 30) {
                    puff(u.x, u.y - u.z - u.bh() / 2f);
                    for (int k = 0; k < 6; k++) spark(u.x, u.y - u.z - u.bh() / 2f);
                }
            }
            if (u.hero && u.air) {
                u.z += u.vz;
                u.vz -= GRAV;
                if (u.z <= 0) {
                    u.z = 0;
                    u.vz = 0;
                    u.air = false;
                }
            }
        }
        for (Unit h : heroes) if (h.duckT > 0) h.duckT--;
        // the giant: A a punch against what comes, B down
        if (cfg.giant && phase == P_ACT && act instanceof FoeAttack) {
            Unit h = heroes.get(0);
            if (pressed[0] && !h.ko && h.hammerT >= HAM_CD && h.duckT == 0) {
                h.hammerT = 0;
                Sfx.play(Sfx.PUNCH);
            }
            if (pressed[1] && !h.ko && h.duckT == 0 && h.hammerT >= HAM_CD) {
                h.duckT = 26;
                Sfx.play(Sfx.SKID);
            }
            return;
        }
        // defence: on the opponents' turn, jump (each hero his button) and hammer (C)
        if (phase == P_ACT && act instanceof FoeAttack) {
            for (Unit h : heroes)
                if (pressed[h.btn()] && !h.ko && !h.air && h.hammerT >= HAM_CD) {
                    h.air = true;
                    h.vz = JUMP_V;
                    Sfx.play(Sfx.JUMP);
                }
            if (heroes.size() == 1 && pressed[1]) {
                Unit h = heroes.get(0);
                if (!h.ko && !h.air && h.hammerT >= HAM_CD) {
                    h.air = true;
                    h.vz = JUMP_V;
                    Sfx.play(Sfx.JUMP);
                }
            }
            boolean kids = heroes.get(0).hasKid;
            if (kids) { // C: the little Mattia's hammer over Mattia, S: the little Giuseppe's over Giuseppe
                for (Unit h : heroes)
                    if (pressed[2 + h.slot] && !h.ko && !h.air && h.hammerT >= HAM_CD) {
                        h.hammerT = 0;
                        Sfx.play(Sfx.SPIN);
                    }
            } else if (pressed[2]) {
                Unit h = threatened();
                if (h != null && !h.air && h.hammerT >= HAM_CD) {
                    h.hammerT = 0;
                    Sfx.play(Sfx.SPIN);
                }
            }
        }
    }

    /** The hero the hammer button is for: the one the nearest danger is going for. */
    Unit threatened() {
        Unit best = null;
        float bt = 1e9f;
        for (Threat th : threats) {
            if (!th.alive || th.back) continue;
            for (Unit h : heroes) {
                if (h.ko || th.done[h.slot] || Math.abs(th.y - h.y) > 8) continue;
                float d = Math.abs(th.x - h.x) + Math.max(0, th.z - 30);
                if (d < bt) {
                    bt = d;
                    best = h;
                }
            }
        }
        if (best == null && act instanceof FoeAttack) best = ((FoeAttack) act).tg;
        if (best == null || best.ko) for (Unit h : heroes) if (!h.ko) return h;
        return best;
    }

    static boolean hamActive(int ht) {
        return ht >= HAM_ON0 && ht <= HAM_ON1;
    }

    // the boxes: x0, x1, z0, z1
    static boolean overlap(float ax0, float ax1, float az0, float az1, float bx0, float bx1, float bz0, float bz1) {
        return ax0 < bx1 && bx0 < ax1 && az0 < bz1 && bz0 < az1;
    }

    boolean inHammer(float hx, float hz, float x, float z, int w, int h) {
        return overlap(hx + 2 * K, hx + 28 * K, hz + 12 * K, hz + 44 * K, x - w / 2f, x + w / 2f, z, z + h);
    }

    boolean inBody(float hx, float hz, float x, float z, int w, int h) {
        return inBody(hx, hz, x, z, w, h, false);
    }

    boolean inBody(float hx, float hz, float x, float z, int w, int h, boolean duck) {
        return overlap(hx - 6 * K, hx + 6 * K, hz, hz + 24 * K * (duck ? 0.45f : 1f), x - w / 2f, x + w / 2f, z, z + h);
    }

    void updateThreats() {
        for (int i = 0; i < threats.size(); i++) {
            Threat th = threats.get(i);
            if (!th.alive) continue;
            th.x += th.vx;
            th.z += th.vz;
            th.vz -= th.grav;
            th.rot += 0.25f;
            if (th.body) {
                th.owner.x = th.x;
                th.owner.y = th.y;
                th.owner.z = Math.max(0, th.z);
            }
            if (th.back) { // sent back at whoever threw it
                Unit o = th.owner;
                if (o.hp > 0 && th.x >= o.x - o.bw() / 2f) {
                    th.alive = false;
                    Unit h = th.target;
                    hitPow(h.pow, o, 0.7f);
                    puff(th.x, th.y - th.z);
                } else if (th.x > ww() + 40) th.alive = false;
                continue;
            }
            if (th.boomer && !th.turned && th.x < th.turnX) { // a boomerang: back from behind, low
                th.turned = true;
                th.vx = Math.abs(th.vx) * 1.05f;
                th.z = 3;
                th.done[0] = th.done[1] = false;
            }
            for (Unit h : heroes) {
                if (h.ko || th.done[h.slot] || Math.abs(th.y - h.y) > 8) continue;
                boolean ham = !h.air && hamActive(h.hammerT) && th.hammer && !(th.boomer && th.turned)
                        && inHammer(h.x, h.z, th.x, th.z, th.w, th.h);
                if (ham) {
                    th.done[h.slot] = true;
                    countered++;
                    Sfx.play(Sfx.KICK);
                    if (th.body) {
                        th.countered = 1;
                        pop("CONTRATTACCO!", h.x + 10, h.top() - 14, 0xFFFFE070);
                        hit(h, th.owner, 1f);
                    } else {
                        th.back = true;
                        th.target = h;
                        th.vx = 4.6f;
                        th.vz = 0;
                        th.grav = 0;
                        th.z = Math.max(th.z, 14);
                        pop("RESPINTO!", h.x + 10, h.top() - 14, 0xFFFFE070);
                    }
                    continue;
                }
                if (inBody(h.x, h.z, th.x, th.z, th.w, th.h, h.duckT > 0)) {
                    th.done[h.slot] = true;
                    if (th.body && th.stomp && h.air && h.vz < 0 && h.z >= th.z + th.h - 10) {
                        if (th.spiky) {
                            hurtHero(h, th.owner, 0.6f);
                            pop("AHI, SPINE!", h.x, h.top() - 14, 0xFFFF8A7A);
                        } else {
                            th.countered = 2;
                            countered++;
                            h.vz = 3.6f;
                            pop("SCHIACCIATO!", h.x, h.top() - 14, 0xFFFFE070);
                            Sfx.play(Sfx.STOMP);
                            hit(h, th.owner, 0.8f);
                        }
                        continue;
                    }
                    hurtHero(h, th.owner, th.mult);
                    if (!th.body) {
                        th.alive = false;
                        puff(th.x, th.y - th.z);
                    }
                    continue;
                }
                // gone past (or fallen to the ground): dodged
                boolean past = th.vx < -0.01f ? th.x + th.w / 2f < h.x - 7 : th.vx > 0.01f ? th.x - th.w / 2f > h.x + 7 && th.turned
                        : th.z + th.h < h.z - 2 || th.z < 0;
                if (past && (th.target == h || th.wave)) {
                    th.done[h.slot] = true;
                    if (h.air || th.lob) {
                        dodged++;
                        pop("SCHIVATO!", h.x, h.top() - 14, 0xFF8AD0FF);
                    }
                }
            }
            if (!th.body) {
                if (th.lob && th.z <= 0) {
                    th.alive = false;
                    puff(th.x, th.y);
                }
                if (th.x < -60 || th.x > ww() + 60 || th.z < -30) th.alive = false;
            }
        }
        for (int i = threats.size() - 1; i >= 0; i--) if (!threats.get(i).alive) threats.remove(i);
    }

    void updateMissiles() {
        for (int i = missiles.size() - 1; i >= 0; i--) {
            Missile m = missiles.get(i);
            m.k++;
            if (m.k >= m.n) {
                missiles.remove(i);
                if (m.tg != null && m.tg.hp > 0 && (m.mult > 0)) {
                    if (m.pow > 0) hitPow(m.pow, m.tg, m.mult);
                    else hit(m.src, m.tg, m.mult);
                }
            }
        }
    }

    void updateFx() {
        for (int i = fx.size() - 1; i >= 0; i--) {
            Fx f = fx.get(i);
            f.t++;
            f.x += f.vx;
            f.y += f.vy;
            f.vy += f.g;
            if (f.t >= f.life) fx.remove(i);
        }
        for (int i = pops.size() - 1; i >= 0; i--) {
            Pop p = pops.get(i);
            p.t++;
            p.y -= p.t < 12 ? 1.2f : 0.25f;
            if (p.t >= p.life) pops.remove(i);
        }
    }

    // =================================================================== actions
    abstract class Act {
        int t;
        final ArrayList<Cue> cues = new ArrayList<>();

        /** one frame; true when finished */
        abstract boolean step();

        void end() {
        }

        void press(int b) {
            for (Cue c : cues) {
                if (c.grade >= 0 || c.btn != b) continue;
                if (t < c.at - 16) return; // too early to count
                int d = t - c.at;
                c.pressT = t;
                c.grade = d < -goodW() ? 0 : Math.abs(d) <= exc() ? 2 : Math.abs(d) <= goodW() ? 1 : 0;
                gradePop(c.grade, c.x, c.y - 14);
                return;
            }
        }

        void release(int b) {
        }

        void expire() {
            for (Cue c : cues)
                if (c.grade < 0 && t > c.at + goodW()) {
                    c.grade = 0;
                    gradePop(0, c.x, c.y - 14);
                }
        }

        Cue cue(int at, int btn, float x, float y) {
            Cue c = new Cue();
            c.at = at;
            c.btn = btn;
            c.x = x;
            c.y = y;
            cues.add(c);
            return c;
        }

        void draw(Gfx gx) {
            for (Cue c : cues) {
                if (c.grade >= 0 || t < c.at - 24) continue;
                int d = c.at - t;
                int cx = Math.round(c.x), cy = Math.round(c.y);
                if (cfg.diff < 2) {
                    int r = Math.max(5, 6 + d);
                    boolean now = Math.abs(d) <= exc();
                    gx.ring(cx, cy, r, now ? 2 : 1, now ? 0xFFFFFFFF : 0xFFFFE070, now ? 255 : 190);
                }
                if (d <= 14) RpgArt.btn(gx, cx, cy, c.btn);
            }
        }
    }

    Act attack(Unit u, Unit tg) {
        switch (u.id) {
            case 1: return new ActGun(u, tg);
            case 2: return new ActCoin(u, tg);
            case 3: return new ActBat(u, tg);
            case 4: return new ActBall(u, tg);
            case 5: return new ActWhip(u, tg);
            default: return new ActPunch(u, tg);
        }
    }

    Act special(Unit u, Unit tg) {
        u.pa -= SPEC_COST[u.id];
        switch (u.id) {
            case 1: return new ActHenchmen(u);
            case 2: return new ActMidas(u);
            case 3: return new ActTotem(u);
            case 4: return new ActSuperShot(u);
            case 5: return new ActBucket(u);
            default: return new ActSsj(u, tg);
        }
    }

    Act combo(int k, Unit a, Unit b, Unit tg) {
        a.pa -= COMBO_COST[k];
        b.pa -= COMBO_COST[k];
        switch (k) {
            case 1: return new ActToss(a, b, tg);
            case 2: return new ActApe(a, b);
            default: return new ActArancino(a, b, tg);
        }
    }

    float front(Unit tg, float gap) {
        return tg.x - tg.bw() / 2f - gap;
    }

    /** Mattia: runs up and punches; on time, an uppercut too. Spiky opponents prick him. */
    final class ActPunch extends Act {
        final Unit u, tg;
        int st, t1, t2;
        Cue c;

        ActPunch(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            switch (st) {
                case 0:
                    if (runTo(u, front(tg, 9), tg.y, 4.5f)) {
                        st = 1;
                        t1 = t;
                        c = cue(t1 + 16, u.btn(), tg.x - tg.bw() / 2f, tg.top() + 6);
                    }
                    break;
                case 1:
                    if (tg.flying()) u.z += (tg.z - u.z) * 0.25f;
                    u.pose = t - t1 < 14 ? HeroArt.ACT0 : HeroArt.ACT1;
                    if (t == t1 + 16) {
                        Sfx.play(Sfx.PUNCH);
                        if (tg.spiky()) {
                            hurtHero(u, tg, 0.5f);
                            pop("AHI! È SPINOSO!", u.x, u.top() - 16, 0xFFFF8A7A);
                            c.grade = 0;
                            st = 3;
                            break;
                        }
                        hit(u, tg, 1f);
                    }
                    if (t >= t1 + 16 && c.grade >= 0) {
                        st = c.grade > 0 && tg.hp > 0 ? 2 : 3;
                        t2 = t;
                    }
                    break;
                case 2:
                    u.pose = HeroArt.ACT1;
                    u.z = (tg.flying() ? tg.z : 0) + (float) Math.sin(Math.min(1, (t - t2) / 16f) * Math.PI) * 14;
                    if (t == t2 + 6) {
                        Sfx.play(Sfx.PUNCH);
                        hit(u, tg, c.grade == 2 ? 0.9f : 0.6f);
                    }
                    if (t > t2 + 16) st = 3;
                    break;
                default:
                    return goHome(u);
            }
            return false;
        }
    }

    /** Giuseppe: aims (the sight closes on the target) and shoots; perfect, a second shot. */
    final class ActGun extends Act {
        final Unit u, tg;
        int st, tf;
        Cue c1, c2;

        ActGun(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            u.pose = HeroArt.ACT0;
            if (st == 0) {
                c1 = cue(40, u.btn(), tg.x, tg.y - tg.z - tg.bh() / 2f);
                st = 1;
            }
            if (st == 1 && c1.grade >= 0) {
                fire(c1.grade == 2 ? 1.25f : c1.grade == 1 ? 1f : 0.6f);
                if (c1.grade == 2) c2 = cue(t + 20, u.btn(), tg.x, tg.y - tg.z - tg.bh() / 2f);
                st = 2;
                tf = t;
            }
            if (st == 2) {
                if (c2 != null && c2.grade >= 0) {
                    if (c2.grade > 0 && tg.hp > 0) fire(0.5f);
                    c2 = null;
                    tf = t;
                }
                if (c2 == null && t > tf + 18) {
                    u.pose = -1;
                    return true;
                }
            }
            return false;
        }

        void fire(float mult) {
            Sfx.play(Sfx.SHOOT);
            Missile m = shoot(Art.bulletP, u.x + 12, u.y - u.z - 15, tg, 8, 0, u, mult);
            if (mult < 0.7f) { // off target: it hits the edge
                m.y1 -= 6;
            }
        }

        void draw(Gfx gx) {
            if (st == 1 && c1 != null && c1.grade < 0) { // the sight
                int cx = Math.round(tg.x), cy = Math.round(tg.y - tg.z - tg.bh() / 2f);
                int r = Math.max(3, (c1.at - t) / 2 + 3);
                gx.ring(cx, cy, r, 1, 0xFFFF4A4A, 230);
                gx.fill(cx - r - 3, cy, 4, 1, 0xFFFF4A4A);
                gx.fill(cx + r, cy, 4, 1, 0xFFFF4A4A);
                gx.fill(cx, cy - r - 3, 1, 4, 0xFFFF4A4A);
                gx.fill(cx, cy + r, 1, 4, 0xFFFF4A4A);
            }
            super.draw(gx);
        }
    }

    /** Francesco: throws the gold coin; on landing, on time, it bursts into banknotes on everybody. */
    final class ActCoin extends Act {
        final Unit u, tg;
        int st, tb;
        Cue c;
        Missile coin;

        ActCoin(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            if (st == 0) {
                u.pose = HeroArt.ACT0;
                coin = shoot(Art.coinShot, u.x + 8, u.y - 20, tg, 34, 46, u, 0);
                coin.spin = true;
                c = cue(34, u.btn(), tg.x, tg.y - tg.z - tg.bh() / 2f);
                Sfx.play(Sfx.SPIN);
                st = 1;
            }
            if (st == 1 && t > 10) u.pose = -1;
            if (st == 1 && c.grade >= 0 && t >= 34) {
                missiles.remove(coin);
                if (c.grade > 0) {
                    Sfx.play(Sfx.COIN);
                    hit(u, tg, c.grade == 2 ? 1.2f : 1f);
                    for (Unit o : foes)
                        if (o != tg && o.hp > 0) shoot(Art.banknote, tg.x, tg.y - tg.z - 10, o, 12, 12, u, c.grade == 2 ? 0.5f : 0.35f);
                    for (int k = 0; k < 8; k++) {
                        Fx f = new Fx();
                        f.s = Art.banknote;
                        f.x = tg.x;
                        f.y = tg.y - tg.z - 10;
                        f.vx = (k - 3.5f) * 0.6f;
                        f.vy = -2 - (k % 3);
                        f.g = 0.15f;
                        f.life = 30;
                        fx.add(f);
                    }
                } else hit(u, tg, 0.7f);
                st = 2;
                tb = t;
            }
            return st == 2 && t > tb + 20;
        }
    }

    /** Andrea Sapienza: the totem bat; on time, a home run that knocks the target into another one. */
    final class ActBat extends Act {
        final Unit u, tg;
        int st, t1, ts;
        Cue c;

        ActBat(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            switch (st) {
                case 0:
                    if (runTo(u, front(tg, 14), tg.y, 3.8f)) {
                        st = 1;
                        t1 = t;
                        c = cue(t1 + 20, u.btn(), tg.x - tg.bw() / 2f, tg.top() + 8);
                    }
                    break;
                case 1:
                    if (tg.flying()) u.z += (tg.z - 4 - u.z) * 0.25f;
                    u.pose = HeroArt.ACT0;
                    if (c.grade >= 0 && t >= t1 + 12) {
                        u.pose = HeroArt.ACT1;
                        Sfx.play(Sfx.KICK);
                        float m = c.grade == 2 ? 1.5f : c.grade == 1 ? 1.2f : 0.8f;
                        hit(u, tg, m);
                        if (c.grade == 2) {
                            pop("FUORICAMPO!", tg.x, tg.top() - 20, 0xFFFFE070);
                            Unit o = null;
                            for (Unit f : foes) if (f != tg && f.hp > 0 && (o == null || Math.abs(f.x - tg.x) < Math.abs(o.x - tg.x))) o = f;
                            if (o != null) hit(u, o, 0.5f);
                        }
                        st = 2;
                        ts = t;
                    }
                    break;
                case 2:
                    u.pose = HeroArt.ACT1;
                    if (t > ts + 14) st = 3;
                    break;
                default:
                    return goHome(u);
            }
            return false;
        }
    }

    /** Paolo: kicks the ball at the target; each time it comes back, on time, he kicks it again (4 at most). */
    final class ActBall extends Act {
        final Unit u, tg;
        int st, kicks, n = 18;
        float bx, by, x0, y0, x1, y1;
        int k;
        Cue c;
        boolean out;

        ActBall(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            float fx0 = u.x + 9, fy0 = u.y - 5, tx = tg.x - tg.bw() / 4f, ty = tg.y - tg.z - tg.bh() / 2f;
            switch (st) {
                case 0: // kick
                    u.pose = HeroArt.ACT1;
                    Sfx.play(Sfx.KICK);
                    kicks++;
                    x0 = fx0;
                    y0 = fy0;
                    x1 = tx;
                    y1 = ty;
                    k = 0;
                    st = 1;
                    break;
                case 1: // to the target
                    k++;
                    if (k > 6) u.pose = -1;
                    if (k >= n) {
                        hit(u, tg, c != null && c.grade == 2 ? 0.75f : 0.6f);
                        if (tg.hp <= 0 || kicks >= 4) {
                            out = true;
                            st = 3;
                            k = 0;
                            x0 = x1;
                            y0 = y1;
                            break;
                        }
                        x0 = x1;
                        y0 = y1;
                        x1 = fx0;
                        y1 = fy0;
                        k = 0;
                        st = 2;
                        c = cue(t + n, u.btn(), fx0, fy0 - 6);
                    }
                    break;
                case 2: // back to Paolo
                    k++;
                    if (c.grade > 0 && k >= n - goodW() - 2) {
                        n = Math.max(10, n - 2);
                        st = 0;
                    } else if (c.grade == 0 || k > n + goodW() + 2) {
                        out = true;
                        st = 3;
                        x0 = bx;
                        y0 = by;
                        k = 0;
                    }
                    break;
                default: // rolls away
                    k++;
                    if (k > 30) return true;
                    break;
            }
            if (st == 1 || st == 2) {
                float uu = Math.min(1, k / (float) n);
                bx = x0 + (x1 - x0) * uu;
                by = y0 + (y1 - y0) * uu - 14 * 4 * uu * (1 - uu);
            } else if (st == 3) {
                bx = x0 - k * 2.5f;
                by = Math.min(u.y - 5, y0 + k * 1.5f);
            }
            return false;
        }

        void draw(Gfx gx) {
            gx.blitEx(Art.soccer, bx, by, 1, 1, t * 0.3f, false, 255, 0);
            super.draw(gx);
        }
    }

    /** Andrea Giorgio: a whip of the tail; on time, the tail grabs the target and slams it down. */
    final class ActWhip extends Act {
        final Unit u, tg;
        int st, t1, t2;
        Cue c;
        float tz0;

        ActWhip(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            switch (st) {
                case 0:
                    if (runTo(u, front(tg, 22), tg.y, 4.2f)) {
                        st = 1;
                        t1 = t;
                        c = cue(t1 + 14, u.btn(), tg.x - tg.bw() / 2f, tg.top() + 8);
                        tz0 = tg.z;
                    }
                    break;
                case 1:
                    u.pose = t - t1 < 12 ? HeroArt.ACT0 : HeroArt.ACT1;
                    if (t == t1 + 14) {
                        Sfx.play(Sfx.SPIN);
                        hit(u, tg, 0.9f);
                    }
                    if (t >= t1 + 14 && c.grade >= 0) {
                        st = c.grade > 0 && tg.hp > 0 ? 2 : 3;
                        t2 = t;
                    }
                    break;
                case 2: // up and down
                    u.pose = HeroArt.ACT1;
                    float k = (t - t2) / 18f;
                    tg.z = tz0 + (float) Math.sin(Math.min(1, k) * Math.PI) * 26;
                    if (t == t2 + 18) {
                        tg.z = tz0;
                        Sfx.play(Sfx.THUD);
                        hit(u, tg, c.grade == 2 ? 1f : 0.7f);
                    }
                    if (t > t2 + 26) st = 3;
                    break;
                default:
                    if (tg.hp > 0) tg.z = tz0;
                    return goHome(u);
            }
            return false;
        }

        void draw(Gfx gx) {
            if (st == 1 && t - t1 >= 10 || st == 2) { // the tail stretched out
                float x0 = u.x - 2, y0 = u.y - u.z - 10, x1 = tg.x - tg.bw() / 4f, y1 = tg.y - tg.z - tg.bh() / 2f;
                for (int i = 0; i <= 12; i++) {
                    float k = i / 12f;
                    int px = Math.round(x0 + (x1 - x0) * k), py = Math.round(y0 + (y1 - y0) * k - (float) Math.sin(k * Math.PI) * 6);
                    gx.fill(px - 1, py - 1, 3, 3, 0xFF5A3418);
                    gx.pset(px, py - 1, 0xFF9A6234);
                }
            }
            super.draw(gx);
        }
    }

    /** The little Mattia: jumps off the back, runs, and from up high a blow with his toy hammer (C at the top). */
    final class ActKidHammer extends Act {
        final Unit u, tg;
        int st, t1, ts;
        Cue c;

        ActKidHammer(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            switch (st) {
                case 0: // off the back
                    u.kidOff = true;
                    u.kx = u.x - 5;
                    u.ky = u.y;
                    u.kz = 8;
                    st = 1;
                    Sfx.play(Sfx.JUMP);
                    break;
                case 1: { // to the target
                    float tx = tg.x - tg.bw() / 2f - 6, dx = tx - u.kx, dy = tg.y - u.ky;
                    float d = (float) Math.sqrt(dx * dx + dy * dy);
                    u.kz = Math.max(0, u.kz - 1);
                    u.kidPose = HeroArt.RUN0 + (t / 3) % 4;
                    if (d < 3.5f) {
                        st = 2;
                        t1 = t;
                        c = cue(t1 + 22, 2 + u.slot, tg.x, tg.top() - 4);
                        Sfx.play(Sfx.JUMP2);
                    } else {
                        u.kx += dx / d * 3.5f;
                        u.ky += dy / d * 3.5f;
                    }
                    break;
                }
                case 2: { // the big jump: up to the top, the hammer over the head
                    float k = Math.min(1, (t - t1) / 22f);
                    u.kz = (tg.z + tg.bh() + 8) * (float) Math.sin(k * Math.PI / 2);
                    u.kx += (tg.x - 2 - u.kx) * 0.12f;
                    u.kidPose = HeroArt.JUMP;
                    if (c.grade >= 0) {
                        float m = c.grade == 2 ? 1.6f : c.grade == 1 ? 1.25f : 0.6f;
                        Sfx.play(Sfx.THUD);
                        hit(u, tg, m);
                        if (c.grade == 2 && tg.hp > 0 && rng.nextInt(3) == 0) tg.stun = 1;
                        st = 3;
                        ts = t;
                    }
                    break;
                }
                case 3: // down
                    u.kz = Math.max(0, u.kz - 3);
                    u.kidPose = HeroArt.FALL;
                    if (t > ts + 16) st = 4;
                    break;
                default: { // back on the back
                    float dx = u.x - 5 - u.kx, dy = u.y - u.ky;
                    float d = (float) Math.sqrt(dx * dx + dy * dy);
                    u.kidPose = HeroArt.RUN0 + (t / 3) % 4;
                    if (d < 4) {
                        u.kidOff = false;
                        u.kidPose = -1;
                        return true;
                    }
                    u.kx += dx / d * 4;
                    u.ky += dy / d * 4;
                    break;
                }
            }
            return false;
        }

        void end() {
            u.kidOff = false;
            u.kidPose = -1;
        }

        void draw(Gfx gx) {
            if (st == 2) hammerAt(gx, u.kx + 2, u.ky - u.kz - 18, c.grade < 0 ? -0.6f : 1.4f);
            super.draw(gx);
        }
    }

    /** The little Giuseppe: off the back with his slingshot, aims (S when the sight closes); perfect, a second stone. */
    final class ActKidSling extends Act {
        final Unit u, tg;
        int st, tf;
        Cue c1, c2;

        ActKidSling(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            if (st == 0) {
                u.kidOff = true;
                u.kx = u.x + 12;
                u.ky = u.y + 2;
                u.kz = 0;
                u.kidPose = HeroArt.ACT0;
                c1 = cue(36, 2 + u.slot, tg.x, tg.y - tg.z - tg.bh() / 2f);
                st = 1;
            }
            if (st == 1 && c1.grade >= 0) {
                fire(c1.grade == 2 ? 1.3f : c1.grade == 1 ? 1f : 0.55f);
                if (c1.grade == 2) c2 = cue(t + 18, 2 + u.slot, tg.x, tg.y - tg.z - tg.bh() / 2f);
                st = 2;
                tf = t;
            }
            if (st == 2) {
                u.kidPose = HeroArt.ACT1;
                if (c2 != null && c2.grade >= 0) {
                    if (c2.grade > 0 && tg.hp > 0) {
                        fire(0.6f);
                        if (tg.hp > 0 && rng.nextInt(2) == 0) {
                            tg.stun = 1;
                            pop("STORDITO!", tg.x, tg.top() - 16, 0xFFFFE070);
                        }
                    }
                    c2 = null;
                    tf = t;
                }
                if (c2 == null && t > tf + 16) {
                    u.kidOff = false;
                    u.kidPose = -1;
                    return true;
                }
            }
            return false;
        }

        void fire(float mult) {
            Sfx.play(Sfx.SHOOT);
            Missile m = shoot(RpgArt.stone, u.kx + 6, u.ky - 14, tg, 10, 6, u, mult);
            if (mult < 0.6f) m.y1 -= 8;
        }

        void end() {
            u.kidOff = false;
            u.kidPose = -1;
        }

        void draw(Gfx gx) {
            if (st == 1 && c1 != null && c1.grade < 0) {
                int cx = Math.round(tg.x), cy = Math.round(tg.y - tg.z - tg.bh() / 2f);
                int r = Math.max(3, (c1.at - t) / 2 + 3);
                gx.ring(cx, cy, r, 1, 0xFFFFA03A, 230);
                gx.fill(cx - r - 3, cy, 4, 1, 0xFFFFA03A);
                gx.fill(cx + r, cy, 4, 1, 0xFFFFA03A);
            }
            super.draw(gx);
        }
    }

    /** Mattia and Giuseppe, inside Andrea Gigante: press A and B in turn, they pump his heart: PV back and stronger blows. */
    final class ActInside extends Act {
        final Unit u;
        int count, last = -1;

        ActInside(Unit u) {
            this.u = u;
        }

        boolean step() {
            t++;
            if (t == 1) Sfx.play(Sfx.POWER);
            u.pose = HeroArt.FRONT;
            if (t > 110) {
                float p = Math.min(1, count / 26f);
                gradePop(p >= 0.95f ? 2 : p >= 0.6f ? 1 : 0, u.x, u.top() - 10);
                int heal = Math.round(u.maxHp * (0.12f + 0.28f * p));
                u.hp = Math.min(u.maxHp, u.hp + heal);
                pop("+" + heal + " PV", u.x, u.top() - 20, 0xFF7CFF7C);
                if (p >= 0.6f) {
                    u.ssj = 3;
                    pop("PI\u00d9 FORTE PER 2 TURNI!", u.x, u.top() - 30, 0xFFFFE070);
                }
                Sfx.play(Sfx.LIFE);
                u.pose = -1;
                return true;
            }
            return false;
        }

        void press(int k) {
            if (k > 1 || t < 6) return;
            if (k != last) {
                count++;
                last = k;
                if (count % 3 == 0) Sfx.play(Sfx.SELECT);
            }
        }

        void draw(Gfx gx) { // a window inside: the heart and the two of them
            int bx = 8, by = 10, w = 70, h = 44;
            gx.fillA(bx, by, w, h, 0xFF3A0A14, 230);
            gx.rect(bx, by, w, h, 0xFFFF8AA0);
            float beat = 1 + 0.15f * (float) Math.abs(Math.sin(count * 0.9 + t * 0.05));
            gx.circle(bx + w / 2, by + h / 2 - 2, Math.round(9 * beat), 0xFFE83A5A, 255);
            gx.circle(bx + w / 2 - 3, by + h / 2 - 5, 3, 0xFFFF9AB0, 255);
            Sprite m = Hero.ALL[0].frames[last == 0 ? HeroArt.ACT1 : HeroArt.ACT0], g2 = Hero.ALL[1].frames[last == 1 ? HeroArt.ACT1 : HeroArt.ACT0];
            gx.blit(m, bx + 4, by + h - m.h - 2, false);
            gx.blit(g2, bx + w - g2.w - 4, by + h - g2.h - 2, true);
            int fill = Math.round((w - 8) * Math.min(1, count / 26f));
            gx.fill(bx + 4, by + h + 2, w - 8, 4, 0xFF101018);
            gx.fill(bx + 4, by + h + 2, fill, 4, count >= 25 ? 0xFFFFE070 : 0xFF7CFF7C);
            RpgArt.btn(gx, bx + w + 8, by + 12, last != 0 ? 0 : 1);
        }
    }

    /** The hammer: raised and trembling; press when it flashes. Too early or too late: a feeble blow. */
    final class ActHammer extends Act {
        final Unit u, tg;
        int st, t1, at, ts;
        Cue c;

        ActHammer(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            switch (st) {
                case 0:
                    if (runTo(u, front(tg, 16), tg.y, 4.2f)) {
                        st = 1;
                        t1 = t;
                        at = t1 + 34 + rng.nextInt(22);
                        c = cue(at, u.hasKid ? 2 + u.slot : u.btn(), u.x - 2, u.top() - (u.hasKid ? 40 : 26));
                        u.holdHammer = true;
                        u.kidOnHead = u.hasKid;
                        Sfx.play(Sfx.SELECT);
                    }
                    break;
                case 1:
                    u.pose = HeroArt.ACT0;
                    u.hamAng = -0.4f - Math.min(1, (t - t1) / 10f) * 0.4f + (t - t1 > 10 ? (float) Math.sin(t * 1.7f) * 0.07f : 0);
                    if (c.grade >= 0) {
                        st = 2;
                        ts = t;
                        Sfx.play(Sfx.SPIN);
                    }
                    break;
                case 2:
                    u.pose = HeroArt.ACT1;
                    u.hamAng = -0.8f + Math.min(1, (t - ts) / 6f) * 2.5f;
                    if (t == ts + 6) {
                        float m = c.grade == 2 ? 1.6f : c.grade == 1 ? 1.25f : c.early() ? 0.6f : 0.5f;
                        if (c.grade == 0) pop(c.early() ? "TROPPO PRESTO" : "TROPPO TARDI", u.x, u.top() - 30, 0xFFB0B0C0);
                        Sfx.play(Sfx.THUD);
                        hit(u, tg, m);
                        if (c.grade == 2) tg.stun = Math.max(tg.stun, rng.nextInt(3) == 0 ? 1 : 0);
                    }
                    if (t > ts + 18) {
                        st = 3;
                        u.holdHammer = false;
                        u.kidOnHead = false;
                    }
                    break;
                default:
                    return goHome(u);
            }
            return false;
        }

        void end() {
            u.holdHammer = false;
            u.kidOnHead = false;
        }

        void draw(Gfx gx) {
            if (st == 1 && Math.abs(t - at) <= 2) { // the flash
                gx.circle(Math.round(u.x - 2), Math.round(u.top() - 18), 9, 0xFFFFFFFF, 150);
            }
            super.draw(gx);
        }
    }

    // ------------------------------------------------------------------ specials
    /** Mattia Super Saiyan: a golden aura, five punches to the rhythm, and stronger for three turns. */
    final class ActSsj extends Act {
        final Unit u, tg;
        int st, t1, next;

        ActSsj(Unit u, Unit tg) {
            this.u = u;
            this.tg = tg;
        }

        boolean step() {
            t++;
            switch (st) {
                case 0:
                    u.pose = HeroArt.FRONT;
                    if (t == 1) Sfx.play(Sfx.POWER);
                    if (t == 24) {
                        u.ssj = 4;
                        Sfx.play(Sfx.ROAR);
                    }
                    if (t > 40) st = 1;
                    break;
                case 1:
                    u.pose = -1;
                    if (runTo(u, front(tg, 9), tg.y, 5.5f)) {
                        st = 2;
                        t1 = t;
                        for (int k = 0; k < 5; k++) cue(t1 + 18 + k * 13, u.btn(), tg.x - tg.bw() / 2f, tg.top() + 4 - (k % 2) * 6);
                    }
                    break;
                case 2:
                    if (tg.flying()) u.z += (tg.z - u.z) * 0.25f;
                    u.pose = (t / 3) % 2 == 0 ? HeroArt.ACT0 : HeroArt.ACT1;
                    while (next < cues.size() && cues.get(next).grade >= 0) {
                        Cue c = cues.get(next++);
                        if (c.grade > 0 && tg.hp > 0) {
                            Sfx.play(Sfx.PUNCH);
                            hit(u, tg, c.grade == 2 ? 0.6f : 0.45f);
                        }
                    }
                    if (next >= cues.size()) {
                        st = 3;
                        if (tg.spiky() && tg.hp > 0) pop("LE SPINE NON FANNO MALE A UN SAIYAN", tg.x, tg.top() - 24, 0xFFFFE070);
                    }
                    break;
                default:
                    return goHome(u);
            }
            return false;
        }

        void draw(Gfx gx) {
            if (st == 0 && t > 8) {
                Sprite a = Hero.aura()[(t / 3) % Hero.aura().length];
                gx.blit(a, Math.round(u.x) - a.w / 2, Math.round(u.y - u.z) - a.h + 6, false, 170, 0);
            }
            super.draw(gx);
        }
    }

    /** Giuseppe: two henchmen; each ring on time is a shot at an opponent. */
    final class ActHenchmen extends Act {
        final Unit u;
        int next;
        final float[][] hp = new float[2][];

        ActHenchmen(Unit u) {
            this.u = u;
            hp[0] = new float[]{u.x + 22, u.y - 9};
            hp[1] = new float[]{u.x + 30, u.y + 6};
            if (hp[1][1] > 168) hp[1][1] = u.y - 22;
        }

        boolean step() {
            t++;
            u.pose = HeroArt.ACT0;
            if (t == 1) {
                Sfx.play(Sfx.POWER);
                puff(hp[0][0], hp[0][1] - 8);
                puff(hp[1][0], hp[1][1] - 8);
                for (int k = 0; k < 6; k++) cue(34 + k * 17, u.btn(), hp[k % 2][0] + 4, hp[k % 2][1] - 22);
            }
            while (next < cues.size() && cues.get(next).grade >= 0) {
                Cue c = cues.get(next);
                float[] h = hp[next % 2];
                next++;
                Unit tg = randomFoe();
                Sfx.play(Sfx.SHOOT);
                if (tg == null) continue;
                Missile m = shoot(Art.bulletP, h[0] + 8, h[1] - 10, tg, 9, 0, u, c.grade == 2 ? 0.7f : c.grade == 1 ? 0.55f : 0);
                if (c.grade == 0) m.y1 -= 26; // over the head
            }
            if (next >= 6 && t > cues.get(5).at + 24) {
                puff(hp[0][0], hp[0][1] - 8);
                puff(hp[1][0], hp[1][1] - 8);
                u.pose = -1;
                return true;
            }
            return false;
        }

        void draw(Gfx gx) {
            if (t > 0 && (next < 6 || t <= cues.get(5).at + 24)) {
                Sprite s = Art.henchman[0];
                for (float[] h : hp) gx.blit(s, Math.round(h[0]) - s.w / 2, Math.round(h[1]) - s.h, false);
            }
            super.draw(gx);
        }
    }

    /** Francesco, the Midas touch: he turns gold; three coins fly up; on time at the top, a rain of coins on all. */
    final class ActMidas extends Act {
        final Unit u;
        int next;

        ActMidas(Unit u) {
            this.u = u;
        }

        boolean step() {
            t++;
            u.gold = true;
            u.pose = HeroArt.FRONT;
            if (t == 1) {
                Sfx.play(Sfx.POWER);
                for (int k = 0; k < 3; k++) cue(40 + k * 30, u.btn(), u.x, u.top() - 54);
            }
            while (next < cues.size() && cues.get(next).grade >= 0) {
                Cue c = cues.get(next++);
                float m = c.grade == 2 ? 0.55f : c.grade == 1 ? 0.4f : 0.15f;
                Sfx.play(Sfx.COIN);
                for (Unit f : foes)
                    if (f.hp > 0) {
                        Missile mm = new Missile(Art.coin[0], f.x + (rng.nextFloat() - 0.5f) * 10, -10, f.x, f.y - f.z - f.bh() / 2f, 16, 0);
                        mm.src = u;
                        mm.tg = f;
                        mm.mult = m;
                        missiles.add(mm);
                    }
            }
            if (next >= 3 && t > cues.get(2).at + 26) {
                u.gold = false;
                u.pose = -1;
                return true;
            }
            return false;
        }

        void end() {
            u.gold = false;
        }

        void draw(Gfx gx) {
            for (int k = 0; k < cues.size(); k++) { // the coins going up
                Cue c = cues.get(k);
                int dt = c.at - t;
                if (dt < 0 || dt > 30 || c.grade >= 0) continue;
                float y = c.y + dt * dt * 0.06f;
                gx.blit(Art.coin[(t / 4) % Art.coin.length], Math.round(c.x) - 6, Math.round(y) - 8);
            }
            super.draw(gx);
        }
    }

    /** Andrea Sapienza: the fire totem. Hold the button, let go when the bar is in the red: more fireballs. */
    final class ActTotem extends Act {
        final Unit u;
        int st, hold, fired, shots, tr;
        float m;

        ActTotem(Unit u) {
            this.u = u;
        }

        boolean step() {
            t++;
            if (t == 1) {
                Sfx.play(Sfx.POWER);
                puff(u.x - 18, u.y - 18);
            }
            u.pose = HeroArt.ACT0;
            if (st == 0) {
                if (held[u.btn()] && t > 6) {
                    hold++;
                    m = (float) Math.abs(Math.sin(hold * 0.06f));
                }
                if (t > 200) release(u.btn());
            } else if (st == 1) {
                if ((t - tr) % 9 == 0 && fired < shots) {
                    Unit tg = randomFoe();
                    if (tg != null) {
                        Missile mm = shoot(Art.orbFire[0], u.x - 18, u.y - 30, tg, 16, 18, u, 0.5f);
                        mm.spin = true;
                        Sfx.play(Sfx.SHOOT);
                    }
                    fired++;
                }
                if (fired >= shots && t > tr + shots * 9 + 20) {
                    puff(u.x - 18, u.y - 18);
                    u.pose = -1;
                    return true;
                }
            }
            return false;
        }

        void release(int b) {
            if (st != 0 || b != u.btn() || hold == 0 && t <= 200) return;
            int grade = m >= 0.9f ? 2 : m >= 0.7f ? 1 : 0;
            gradePop(grade, u.x, u.top() - 30);
            shots = grade == 2 ? 6 : grade == 1 ? 4 : 2;
            st = 1;
            tr = t;
        }

        void draw(Gfx gx) {
            Sprite s = Art.bigTotem;
            gx.blit(s, Math.round(u.x) - 18 - s.w / 2, Math.round(u.y) - s.h, false);
            if (st == 0) { // the bar
                int bx = Math.round(u.x) + 12, by = Math.round(u.y) - 46, bh = 40;
                gx.fill(bx - 1, by - 1, 8, bh + 2, 0xFF101018);
                gx.fill(bx, by, 6, Math.round(bh * 0.1f), 0xFFE03A3A);
                gx.fill(bx, by + Math.round(bh * 0.1f), 6, Math.round(bh * 0.2f), 0xFFE0A03A);
                gx.fill(bx, by + Math.round(bh * 0.3f), 6, bh - Math.round(bh * 0.3f), 0xFF3A4A6A);
                int my = by + Math.round(bh * (1 - m));
                gx.fill(bx - 3, my, 12, 2, 0xFFFFFFFF);
                if (hold == 0 && (t / 15) % 2 == 0) {
                    RpgArt.btn(gx, bx + 3, by - 10, u.btn());
                    gx.textO("TIENI", bx + 12, by - 13, 0xFFFFFFFF, 0xFF000000, 1);
                }
            }
            super.draw(gx);
        }
    }

    /** Paolo's super shot: press as fast as you can, then the giant ball rolls through all of them. */
    final class ActSuperShot extends Act {
        final Unit u;
        int st, presses, tr;
        float bx;
        final boolean[] hitDone = new boolean[4];

        ActSuperShot(Unit u) {
            this.u = u;
        }

        boolean step() {
            t++;
            if (t == 1) Sfx.play(Sfx.POWER);
            if (st == 0) {
                u.pose = (t / 6) % 2 == 0 ? HeroArt.ACT0 : HeroArt.IDLE0;
                bx = u.x + 26;
                if (t > 110) {
                    st = 1;
                    tr = t;
                    float p = Math.min(1, presses / 22f);
                    gradePop(p >= 0.95f ? 2 : p >= 0.6f ? 1 : 0, u.x, u.top() - 30);
                    Sfx.play(Sfx.KICK);
                }
            } else {
                u.pose = t - tr < 10 ? HeroArt.ACT1 : -1;
                bx += 5;
                float p = Math.min(1, presses / 22f);
                for (int i = 0; i < foes.size(); i++) {
                    Unit f = foes.get(i);
                    if (!hitDone[i] && f.hp > 0 && bx >= f.x - f.bw() / 2f) {
                        hitDone[i] = true;
                        hit(u, f, 0.5f + 0.9f * p);
                    }
                }
                if (bx > ww() + 40) return true;
            }
            return false;
        }

        void press(int b) {
            if (st == 0 && b == u.btn() && t > 8) {
                presses++;
                if (presses % 3 == 0) Sfx.play(Sfx.SELECT);
            }
        }

        void draw(Gfx gx) {
            Sprite s = Art.giantBall;
            float spin = st == 0 ? presses * 0.4f : t * 0.4f;
            gx.blitEx(s, bx, u.y - s.h / 2f, 1, 1, spin, false, 255, 0);
            if (st == 0) {
                int w = 60, x = Math.round(u.x) - 10, y = Math.round(u.top()) - 30;
                gx.fill(x - 1, y - 1, w + 2, 7, 0xFF101018);
                gx.fill(x, y, Math.round(w * Math.min(1, presses / 22f)), 5, presses >= 21 ? 0xFFFFE070 : 0xFF3AB04A);
                if ((t / 8) % 2 == 0) RpgArt.btn(gx, x + w + 9, y + 2, u.btn());
                gx.textO("PREMI!", x, y - 10, 0xFFFFFFFF, 0xFF000000, 1);
            }
        }
    }

    /** Andrea Giorgio's bucket of chicken: five drumsticks fall on the opponents; press as each one lands. */
    final class ActBucket extends Act {
        final Unit u;
        final Unit[] tgs = new Unit[5];
        int next;

        ActBucket(Unit u) {
            this.u = u;
        }

        boolean step() {
            t++;
            u.pose = HeroArt.FRONT;
            if (t == 1) {
                Sfx.play(Sfx.POWER);
                for (int k = 0; k < 5; k++) {
                    tgs[k] = randomFoe();
                    if (tgs[k] == null) tgs[k] = foes.get(0);
                    Unit f = tgs[k];
                    cue(46 + k * 16, u.btn(), f.x, f.y - f.z - f.bh() / 2f);
                }
            }
            while (next < cues.size() && cues.get(next).grade >= 0) {
                Cue c = cues.get(next);
                Unit f = tgs[next++];
                if (f.hp > 0) {
                    Sfx.play(Sfx.STOMP);
                    hit(u, f, c.grade == 2 ? 0.65f : c.grade == 1 ? 0.5f : 0.2f);
                }
            }
            if (next >= 5 && t > cues.get(4).at + 22) {
                u.pose = -1;
                return true;
            }
            return false;
        }

        void draw(Gfx gx) {
            Sprite b = Trapani.bucket;
            gx.blit(b, Math.round(u.x) - b.w / 2, Math.round(u.top()) - b.h - 4 + (int) Math.round(Math.sin(t * 0.2) * 2));
            for (int k = 0; k < cues.size(); k++) { // the drumsticks: up out of the bucket, then down on their target
                Cue c = cues.get(k);
                int dt = c.at - t;
                if (dt < 0 || dt > 40 || c.grade >= 0) continue;
                float x, y;
                if (dt > 20) {
                    float uu = (40 - dt) / 20f;
                    x = u.x;
                    y = u.top() - 20 - uu * 90;
                } else {
                    float uu = (20 - dt) / 20f;
                    x = c.x;
                    y = -10 + (c.y + 10) * uu * uu;
                }
                gx.blitEx(Trapani.drumstick, x, y, 1, 1, t * 0.3f + k, false, 255, 0);
            }
            super.draw(gx);
        }
    }

    // ------------------------------------------------------------------ combined attacks
    /** The giant arancino, passed between the two: each one presses his button when it comes to him. */
    final class ActArancino extends Act {
        final Unit a, b, tg;
        Unit kicker, receiver;
        int st, k, n = 26, hits;
        float x0, y0, x1, y1, bx, by;
        Cue c;
        float pow;

        ActArancino(Unit a, Unit b, Unit tg) {
            this.a = a;
            this.b = b;
            this.tg = tg;
            kicker = a;
            receiver = b;
            pow = (a.pow + b.pow) / 2f;
        }

        boolean step() {
            t++;
            float tx = tg.x - tg.bw() / 4f, ty = tg.y - tg.z - tg.bh() / 2f;
            switch (st) {
                case 0: // a kick
                    kicker.pose = HeroArt.ACT1;
                    Sfx.play(Sfx.KICK);
                    x0 = kicker.x + 10;
                    y0 = kicker.y - 10;
                    x1 = tx;
                    y1 = ty;
                    k = 0;
                    st = 1;
                    break;
                case 1:
                    k++;
                    if (k > 8) kicker.pose = -1;
                    if (k >= n) {
                        hits++;
                        hitPow(pow, tg, c != null && c.grade == 2 ? 0.5f : 0.4f);
                        if (tg.hp <= 0 || hits >= 10) {
                            st = 3;
                            k = 0;
                            x0 = x1;
                            y0 = y1;
                            break;
                        }
                        Unit tmp = kicker;
                        kicker = receiver;
                        receiver = tmp;
                        x0 = x1;
                        y0 = y1;
                        x1 = kicker.x + 10;
                        y1 = kicker.y - 10;
                        k = 0;
                        st = 2;
                        c = cue(t + n, kicker.btn(), x1, y1 - 8);
                    }
                    break;
                case 2:
                    k++;
                    if (c.grade > 0 && k >= n - goodW() - 2) {
                        n = Math.max(14, n - 2);
                        st = 0;
                    } else if (c.grade == 0 || k > n + goodW() + 2) {
                        st = 3;
                        x0 = bx;
                        y0 = by;
                        k = 0;
                        Sfx.play(Sfx.BREAK);
                    }
                    break;
                default:
                    k++;
                    if (k > 26) {
                        a.pose = b.pose = -1;
                        return true;
                    }
                    break;
            }
            if (st == 1 || st == 2) {
                float uu = Math.min(1, k / (float) n);
                bx = x0 + (x1 - x0) * uu;
                by = y0 + (y1 - y0) * uu - 22 * 4 * uu * (1 - uu);
            } else if (st == 3) {
                bx = x0;
                by = Math.min(heroes.get(0).hy - 4, y0 + k * k * 0.15f);
            }
            return false;
        }

        void draw(Gfx gx) {
            gx.blitEx(RpgArt.bigArancino, bx, by, 1, 1, t * 0.2f, false, st == 3 && by > heroes.get(0).hy - 6 ? 80 : 255, 0);
            super.draw(gx);
        }
    }

    /** One throws the other onto the target; whoever lands presses his button; then the other, up to four times. */
    final class ActToss extends Act {
        final Unit a, b, tg;
        Unit flier;
        int st, k, hits, n;
        float x0, y0, z0;
        Cue c;

        ActToss(Unit a, Unit b, Unit tg) {
            this.a = a;
            this.b = b;
            this.tg = tg;
        }

        boolean step() {
            t++;
            float topZ = tg.z + tg.bh();
            switch (st) {
                case 0: // b climbs on a's shoulders
                    b.x += (a.x - b.x) * 0.2f;
                    b.y += (a.y - b.y) * 0.2f - 0.01f;
                    b.z = Math.min(24, b.z + 2.4f);
                    b.pose = HeroArt.TUCK;
                    if (t > 16) {
                        a.pose = HeroArt.ACT1;
                        Sfx.play(Sfx.JUMP2);
                        launch(b);
                    }
                    break;
                case 1: // flying onto the target
                    k++;
                    float uu = Math.min(1, k / (float) n);
                    flier.x = x0 + (tg.x - x0) * uu;
                    flier.y = y0 + (tg.y + 1 - y0) * uu;
                    flier.z = z0 + (topZ - z0) * uu + 70 * 4 * uu * (1 - uu);
                    flier.pose = uu < 0.5f ? HeroArt.JUMP : HeroArt.FALL;
                    if (k == 8 && flier != a) a.pose = -1;
                    if (k >= n && c.grade >= 0) {
                        hits++;
                        Sfx.play(Sfx.STOMP);
                        boolean ok = c.grade > 0;
                        hitPow((a.pow + b.pow) / 2f, tg, c.grade == 2 ? 1.3f : ok ? 1f : 0.5f);
                        if (!ok || tg.hp <= 0 || hits >= 4) {
                            st = 2;
                            k = 0;
                            break;
                        }
                        // the other one takes off from home
                        Unit other = flier == a ? b : a;
                        flier.vz = 0;
                        launch(other);
                    }
                    break;
                default: // everyone home
                    k++;
                    boolean h1 = goHome(a), h2 = goHome(b);
                    return h1 && h2 && k > 10;
            }
            return false;
        }

        void launch(Unit u) {
            if (flier != null && flier != u) { // the one who landed bounces back home
                flier.z = 0;
                flier.x = flier.hx;
                flier.y = flier.hy;
                puff(flier.x, flier.y - 10);
            }
            flier = u;
            x0 = u.x;
            y0 = u.y;
            z0 = u.z;
            k = 0;
            n = 30;
            st = 1;
            c = cue(t + n, u.btn(), tg.x, tg.top() - 4);
        }

        void end() {
            a.z = b.z = 0;
            a.pose = b.pose = -1;
        }
    }

    /** The two in the Ape: press A and B in turn as fast as you can; then the Ape runs over all of them. */
    final class ActApe extends Act {
        final Unit a, b;
        int st, count, last = -1, tr;
        float ax = -70;
        final boolean[] hitDone = new boolean[4];

        ActApe(Unit a, Unit b) {
            this.a = a;
            this.b = b;
        }

        boolean step() {
            t++;
            switch (st) {
                case 0: // the Ape comes in, they jump on
                    ax += 3;
                    if (ax > 8) {
                        a.hidden = b.hidden = true;
                        st = 1;
                        tr = t;
                        Sfx.play(Sfx.POWER);
                    }
                    break;
                case 1: // revving up
                    ax = 8 + (float) Math.sin(t * 1.3f) * (count > 0 ? 1.2f : 0.3f);
                    if (t - tr > 130) {
                        st = 2;
                        float p = Math.min(1, count / 30f);
                        gradePop(p >= 0.95f ? 2 : p >= 0.6f ? 1 : 0, 40, 100);
                        Sfx.play(Sfx.CANNON);
                    }
                    break;
                case 2: { // full speed
                    ax += 6;
                    float p = Math.min(1, count / 30f);
                    for (int i = 0; i < foes.size(); i++) {
                        Unit f = foes.get(i);
                        if (!hitDone[i] && f.hp > 0 && ax + 46 >= f.x - f.bw() / 2f) {
                            hitDone[i] = true;
                            hitPow((a.pow + b.pow) / 2f, f, 0.6f + 1.4f * p);
                        }
                    }
                    if (ax > ww() + 20) {
                        st = 3;
                        a.hidden = b.hidden = false;
                        a.x = -30;
                        b.x = -60;
                        a.y = a.hy;
                        b.y = b.hy;
                    }
                    break;
                }
                default: {
                    boolean h1 = goHome(a), h2 = goHome(b);
                    return h1 && h2;
                }
            }
            return false;
        }

        void press(int k) {
            if (st != 1 || k > 1) return;
            if (k != last) {
                count++;
                last = k;
                if (count % 4 == 0) Sfx.play(Sfx.SELECT);
            }
        }

        void end() {
            a.hidden = b.hidden = false;
        }

        void draw(Gfx gx) {
            if (st >= 3) return;
            int x = Math.round(ax), y = Math.round(heroes.get(0).hy) + 4;
            // the two riders
            Sprite sa = Hero.ALL[a.id].frames(a.alt)[HeroArt.IDLE0], sb = Hero.ALL[b.id].frames(b.alt)[HeroArt.IDLE0];
            gx.blit(sb, x + 4, y - 22 - sb.h + 8, false);
            RpgArt.ape(gx, x, y, t);
            gx.blit(Hero.ALL[a.id].icon(a.alt), x + 30, y - 30, false);
            if (st == 1) {
                int w = 70, bx = x + 4, by = y - 64;
                gx.fill(bx - 1, by - 1, w + 2, 7, 0xFF101018);
                gx.fill(bx, by, Math.round(w * Math.min(1, count / 30f)), 5, count >= 29 ? 0xFFFFE070 : 0xFF3AB04A);
                boolean nextA = last != 0;
                RpgArt.btn(gx, bx + w + 10, by + 2, nextA ? 0 : 1);
                gx.textO("A E B ALTERNATI!", bx, by - 10, 0xFFFFFFFF, 0xFF000000, 1);
            }
        }
    }

    // ------------------------------------------------------------------ items and running away
    final class ActItem extends Act {
        final Unit u, to;
        final int item;

        ActItem(Unit u, Unit to, int item) {
            this.u = u;
            this.to = to;
            this.item = item;
        }

        boolean step() {
            t++;
            u.pose = HeroArt.FRONT;
            if (t == 1) items[item]--;
            if (t == 26) {
                Sfx.play(Sfx.LIFE);
                switch (item) {
                    case 0: heal(to, 20, 0); break;
                    case 1: heal(to, 45, 0); break;
                    case 2: heal(to, 0, 8); break;
                    case 3: heal(to, 0, 20); break;
                    case 5: for (Unit h : heroes) if (!h.ko) heal(h, 25, 0); break;
                    case 6: heal(to, to.maxHp, to.maxPa); break;
                    case 7: for (Unit h : heroes) if (!h.ko) heal(h, 0, 10); break;
                    default:
                        to.ko = false;
                        to.hp = Math.max(1, to.maxHp / 2);
                        pop("IN PIEDI!", to.x, to.top() - 14, 0xFF7CFF7C);
                        break;
                }
                for (int k = 0; k < 6; k++) spark(to.x, to.y - 14);
            }
            if (t > 44) {
                u.pose = -1;
                return true;
            }
            return false;
        }

        void heal(Unit h, int hp, int pa) {
            if (hp > 0) {
                int d = Math.min(hp, h.maxHp - h.hp);
                h.hp += d;
                pop("+" + d + " PV", h.x, h.top() - 10, 0xFF7CFF7C);
            }
            if (pa > 0) {
                int d = Math.min(pa, h.maxPa - h.pa);
                h.pa += d;
                pop("+" + d + " PA", h.x, h.top() - 10, 0xFF8AE0FF);
            }
        }

        void draw(Gfx gx) {
            if (t < 26) {
                Sprite s = RpgArt.items[item];
                gx.blit(s, Math.round(u.x) - s.w / 2, Math.round(u.top()) - s.h - 4 - t / 4);
            }
        }
    }

    final class ActFlee extends Act {
        boolean step() {
            t++;
            for (Unit h : heroes) {
                if (h.ko) {
                    h.ko = false;
                    h.hp = 1;
                }
                h.x -= 4.5f;
                h.face = -1;
            }
            if (t == 2) Sfx.play(Sfx.SKID);
            if (t > 50) {
                phase = P_FLED;
                outcome = 3;
                g.audio.music(Music.MAP);
                return true;
            }
            return false;
        }
    }

    // ------------------------------------------------------------------ the opponents' attacks
    final class FoeAttack extends Act {
        final Unit u;
        Unit tg;
        final int pat;
        int st, wait, shots, gap, t1, feint;
        Threat th;
        float sx, sz;
        final ArrayList<Threat> mine = new ArrayList<>();

        FoeAttack(Unit u) {
            this(u, -1, null);
        }

        /** (tests: a given attack on a given hero) */
        FoeAttack(Unit u, int force, Unit forceTg) {
            this.u = u;
            int[] ps = u.foe.pats;
            int p = force >= 0 ? force : ps[rng.nextInt(ps.length)];
            // a flyer can't stomp the ground, nor pounce
            if (u.flying() && (p == QUAKE_ || p == POUNCE_ || p == RpgFoe.CHARGE || p == RpgFoe.FEINT)) p = RpgFoe.DIVE;
            if (!u.flying() && p == RpgFoe.DIVE) p = RpgFoe.POUNCE;
            if (cfg.giant && (p == QUAKE_ || p == RpgFoe.BOOMER)) p = RpgFoe.SHOT; // a giant can't jump
            pat = p;
            ArrayList<Unit> hs = new ArrayList<>();
            for (Unit h : heroes) if (!h.ko) hs.add(h);
            tg = forceTg != null ? forceTg : hs.get(rng.nextInt(hs.size()));
            wait = (cfg.diff == 0 ? 46 : 30) + rng.nextInt(cfg.diff == 0 ? 30 : 34);
            if (u.foe.boss) wait = Math.max(22, wait - 8);
        }

        float sp(float v) {
            return v * speedK() * (u.foe.boss ? 1.1f : 1f);
        }

        Threat body() {
            Threat h = new Threat();
            h.owner = u;
            h.target = tg;
            h.body = true;
            h.x = u.x;
            h.y = tg.y;
            h.z = u.z;
            h.w = u.bw();
            h.h = u.bh();
            h.stomp = !u.flying();
            h.spiky = u.spiky();
            h.hammer = true;
            threats.add(h);
            mine.add(h);
            return h;
        }

        Threat shot(float z, float vx) {
            Threat h = new Threat();
            h.owner = u;
            h.target = tg;
            h.spr = u.foe.shot != null ? u.foe.shot : Art.rock;
            if (cfg.giant) {
                h.spr = h.spr.scaled(2);
                if (z < 20) z = 26;
            }
            h.x = u.x - u.bw() / 2f - 2;
            h.y = tg.y;
            h.z = z;
            h.vx = vx;
            h.w = Math.max(5, h.spr.w - 2);
            h.h = Math.max(5, Math.min(Math.round((z < 6 ? 8 : 12) * K), h.spr.h - 2));
            h.hammer = true;
            h.reflect = true;
            h.mult = 0.8f;
            threats.add(h);
            mine.add(h);
            return h;
        }

        boolean mineAlive() {
            for (Threat h : mine) if (h.alive) return true;
            return false;
        }

        boolean step() {
            t++;
            if (u.hp <= 0) { // knocked out by a counter
                for (Threat h : mine) h.alive = false;
                return true;
            }
            switch (pat) {
                case RpgFoe.CHARGE:
                case RpgFoe.FEINT:
                    return charge();
                case RpgFoe.POUNCE:
                    return pounce();
                case RpgFoe.SHOT:
                case RpgFoe.MULTI:
                    return shoot();
                case RpgFoe.LOB:
                    return lob();
                case RpgFoe.DIVE:
                    return dive();
                case RpgFoe.QUAKE:
                    return quake();
                case RpgFoe.RAIN:
                    return rain();
                default:
                    return boomer();
            }
        }

        /** wait for the go, wiggling */
        boolean ready() {
            if (st == 0) {
                if (runTo(u, u.hx, tg.y + 0.01f, 2.6f)) {
                    st = 1;
                    t1 = t;
                }
                return false;
            }
            if (st == 1) {
                u.pose = 2;
                if (t - t1 >= wait) {
                    st = 2;
                    t1 = t;
                    return true;
                }
            }
            return st >= 2;
        }

        boolean charge() {
            if (st < 2) {
                ready();
                if (st == 2) {
                    th = body();
                    th.vx = -sp(pat == RpgFoe.FEINT ? 3.6f : 3.4f + rng.nextFloat() * 0.8f);
                    th.mult = 1f;
                    th.hammer = u.bh() >= 15;
                    if (pat == RpgFoe.FEINT) feint = 18 + rng.nextInt(26);
                    Sfx.play(Sfx.SKID);
                }
                return false;
            }
            if (st == 2) {
                if (pat == RpgFoe.FEINT && feint > 0 && th.x < tg.x + 64) { // stops... and goes again
                    th.vx = 0;
                    feint--;
                    if (feint == 0) th.vx = -sp(4.4f);
                }
                if (th.countered > 0 || th.x < tg.x - 70) {
                    th.alive = false;
                    st = 3;
                    sx = u.x;
                    sz = u.z;
                    t1 = t;
                    if (th.countered > 0) {
                        u.stun = 0;
                        u.flash = 10;
                    }
                }
                return false;
            }
            return hopHome();
        }

        /** back home in a jump over everybody */
        boolean hopHome() {
            int n = 34;
            float k = Math.min(1, (t - t1) / (float) n);
            u.pose = -1;
            u.x = sx + (u.hx - sx) * k;
            u.y = u.y + (u.hy - u.y) * 0.2f;
            float base = u.flying() ? u.foe.hover : 0;
            u.z = sz + (base - sz) * k + 48 * 4 * k * (1 - k);
            if (k >= 1) {
                u.x = u.hx;
                u.y = u.hy;
                u.z = base;
                u.face = -1;
                return true;
            }
            return false;
        }

        boolean pounce() {
            if (st < 2) {
                ready();
                if (st == 2) {
                    th = body();
                    float D = 40 / speedK(), H = 58;
                    th.vz = 4 * H / D;
                    th.grav = 8 * H / (D * D);
                    th.vx = (tg.x + 2 - u.x) / D;
                    th.mult = 1.2f;
                    th.z = 0;
                    Sfx.play(Sfx.JUMP);
                }
                return false;
            }
            if (st == 2) {
                if (th.countered > 0 || th.z <= 0 && th.vz < 0) {
                    if (th.countered == 0) {
                        Sfx.play(Sfx.THUD);
                        puff(u.x, u.y);
                    }
                    th.alive = false;
                    u.z = 0;
                    st = 3;
                    sx = u.x;
                    sz = 0;
                    t1 = t + 10;
                }
                return false;
            }
            if (t < t1) return false;
            return hopHome();
        }

        boolean shoot() {
            if (st < 2) {
                ready();
                if (st == 2) {
                    shots = pat == RpgFoe.MULTI ? (u.foe.boss ? 4 : 3) : 1;
                    gap = 0;
                }
                return false;
            }
            if (st == 2) {
                u.pose = 2;
                if (gap-- <= 0 && shots > 0) {
                    shot(3, -sp(3f + rng.nextFloat() * 0.8f));
                    Sfx.play(Sfx.SHOOT);
                    shots--;
                    int[] gaps = {12, 36, 42, 46};
                    gap = gaps[rng.nextInt(gaps.length)];
                }
                if (shots == 0 && !mineAlive()) {
                    st = 3;
                    u.pose = -1;
                }
                return false;
            }
            return goHome(u);
        }

        boolean lob() {
            if (st < 2) {
                ready();
                if (st == 2) shots = u.foe.boss ? 2 : 1;
                return false;
            }
            if (st == 2) {
                u.pose = 2;
                if ((t - t1) % 40 == 1 && shots > 0) {
                    Threat h = shot(20, 0);
                    h.lob = true;
                    h.grav = 0.2f * speedK() * speedK();
                    h.vz = (float) Math.sqrt(2 * h.grav * 50);
                    float tt = (h.vz + (float) Math.sqrt(h.vz * h.vz + 2 * h.grav * 20)) / h.grav;
                    h.vx = (tg.x + 3 - h.x) / tt;
                    h.mult = 0.9f;
                    h.h = Math.max(5, h.spr.h - 2);
                    Sfx.play(Sfx.SPIN);
                    shots--;
                }
                if (shots == 0 && !mineAlive()) {
                    st = 3;
                    u.pose = -1;
                }
                return false;
            }
            return goHome(u);
        }

        boolean dive() {
            if (st < 2) {
                if (st == 0) {
                    if (runTo(u, u.hx, tg.y + 0.01f, 2.6f)) {
                        st = 1;
                        t1 = t;
                    }
                    return false;
                }
                u.z += ((u.foe.hover + 18) - u.z) * 0.1f + (float) Math.sin(t * 0.5f) * 0.6f;
                if (t - t1 >= wait) {
                    st = 2;
                    th = body();
                    th.z = u.z;
                    float tx = tg.x, tz = 14;
                    float d = (float) Math.sqrt((tx - u.x) * (tx - u.x) + (tz - u.z) * (tz - u.z));
                    float T = d / sp(3.8f);
                    th.vx = (tx - u.x) / T;
                    th.vz = (tz - u.z) / T;
                    th.mult = 1f;
                    th.stomp = false;
                    Sfx.play(Sfx.SPIN);
                }
                return false;
            }
            if (st == 2) {
                if (th.x < tg.x - 4 && th.vz < 1) th.vz = 1.8f; // pulls up
                if (th.countered > 0 || th.x < tg.x - 80) {
                    th.alive = false;
                    st = 3;
                    sx = u.x;
                    sz = u.z;
                    t1 = t;
                }
                return false;
            }
            return hopHome();
        }

        boolean quake() {
            if (st == 0) {
                if (runTo(u, u.hx, u.hy, 2.6f)) {
                    st = 1;
                    t1 = t;
                }
                return false;
            }
            if (st == 1) {
                u.pose = 2;
                if (t - t1 >= wait) {
                    st = 2;
                    t1 = t;
                    Sfx.play(Sfx.JUMP);
                }
                return false;
            }
            if (st == 2) { // up and down
                float k = (t - t1) / 30f;
                u.z = (float) Math.sin(Math.min(1, k) * Math.PI) * 46;
                if (k >= 1) {
                    u.z = 0;
                    Sfx.play(Sfx.THUD);
                    shake = 14;
                    for (Unit h : heroes) {
                        if (h.ko) continue;
                        Threat w = new Threat();
                        w.owner = u;
                        w.target = h;
                        w.wave = true;
                        w.x = u.x - u.bw() / 2f - 4;
                        w.y = h.y;
                        w.z = 0;
                        w.w = 14;
                        w.h = 10;
                        w.vx = -sp(3.1f);
                        w.mult = 1.1f;
                        threats.add(w);
                        mine.add(w);
                    }
                    st = 3;
                }
                return false;
            }
            if (st == 3) {
                u.pose = -1;
                if (!mineAlive()) st = 4;
                return false;
            }
            return goHome(u);
        }

        boolean rain() {
            if (st < 2) {
                ready();
                if (st == 2) {
                    shots = u.foe.boss ? 5 : 3;
                    gap = 6;
                }
                return false;
            }
            if (st == 2) {
                u.pose = 2;
                if (gap-- <= 0 && shots > 0) {
                    Threat h = shot(150, 0);
                    h.x = tg.x + 3 + rng.nextInt(4);
                    h.vz = -1.4f;
                    h.grav = 0.17f * speedK();
                    h.lob = true;
                    h.mult = 0.7f;
                    h.h = Math.max(5, h.spr.h - 2);
                    Sfx.play(Sfx.SPIN);
                    shots--;
                    gap = 20 + rng.nextInt(18);
                }
                if (shots == 0 && !mineAlive()) {
                    st = 3;
                    u.pose = -1;
                }
                return false;
            }
            return goHome(u);
        }

        boolean boomer() {
            if (st < 2) {
                ready();
                if (st == 2) {
                    Threat h = shot(12, -sp(3.6f));
                    h.boomer = true;
                    h.turnX = tg.x - 70;
                    h.h = 10;
                    h.mult = 0.8f;
                    Sfx.play(Sfx.SPIN);
                }
                return false;
            }
            if (st == 2) {
                u.pose = 2;
                for (Threat h : mine)
                    if (h.alive && h.turned && !h.back && h.x > u.x - 10) h.alive = false;
                if (!mineAlive()) {
                    st = 3;
                    u.pose = -1;
                }
                return false;
            }
            return goHome(u);
        }

        void end() {
            u.pose = -1;
            for (Threat h : mine) if (h.body) h.alive = false;
            if (u.hp > 0) {
                u.x = u.hx;
                u.y = u.hy;
                u.z = u.flying() ? u.foe.hover : 0;
            }
        }

        /** the target hero: his button over his head */
        void draw(Gfx gx) {
            if (st <= 1 && tg != null && !tg.ko && (t / 6) % 2 == 0) {
                int cx = Math.round(tg.x), cy = Math.round(tg.top()) - 10;
                if (pat == RpgFoe.QUAKE) {
                    for (Unit h : heroes) if (!h.ko) RpgArt.btn(gx, Math.round(h.x), Math.round(h.top()) - 10, h.btn());
                } else RpgArt.btn(gx, cx, cy, tg.btn());
            }
        }
    }

    static final int QUAKE_ = RpgFoe.QUAKE, POUNCE_ = RpgFoe.POUNCE;
    int shake;

    // =================================================================== drawing
    void render(Gfx screen) {
        if (zg == null || zg.w != ww() || zg.h != wh()) {
            zg = new Gfx(ww(), wh());
            sceneSpr = null;
        }
        if (sceneSpr == null) sceneSpr = cfg.giant ? RpgArt.giantScene(sceneTheme, ww(), wh(), cfg.seed) : RpgArt.scene(sceneTheme, ww(), wh(), cfg.seed);
        Gfx gx = zg;
        int ox = shake > 0 ? (shake % 2 == 0 ? 1 : -1) : 0;
        if (shake > 0) shake--;
        gx.blit(sceneSpr, 0, 0);
        gx.ox = ox;
        // everybody, the far ones first
        ArrayList<Unit> us = all();
        for (int i = 1; i < us.size(); i++)
            for (int j = i; j > 0 && us.get(j).y < us.get(j - 1).y; j--) {
                Unit a = us.get(j - 1);
                us.set(j - 1, us.get(j));
                us.set(j, a);
            }
        for (Unit u : us) shadow(gx, u);
        for (Unit u : us) drawUnit(gx, u);
        for (Threat h : threats) drawThreat(gx, h);
        for (Missile m : missiles) {
            float a = m.spin ? m.k * 0.4f : 0;
            gx.blitEx(m.s, m.x(), m.y(), 1, 1, a, m.flip, 255, 0);
        }
        for (Fx f : fx) {
            if (f.s != null) gx.blit(f.s, Math.round(f.x) - f.s.w / 2, Math.round(f.y) - f.s.h / 2, false, f.t > f.life - 8 ? 140 : 255, 0);
        }
        if (act != null) act.draw(gx);
        gx.ox = 0;
        // twice as big on the screen
        int[] src = zg.px, dst = screen.px;
        int sw = zg.w, sh = zg.h, W = screen.w;
        for (int y = 0; y < sh; y++) {
            int r0 = (2 * y) * W, r1 = r0 + W, si = y * sw;
            for (int x = 0; x < sw; x++) {
                int c = src[si + x];
                int d = r0 + 2 * x;
                dst[d] = dst[d + 1] = dst[r1 + 2 * x] = dst[r1 + 2 * x + 1] = c;
            }
        }
        if (screen.w > 2 * sw) screen.fill(2 * sw, 0, screen.w - 2 * sw, screen.h, src[sw - 1]);
        gx = screen;
        // the menus over the hero
        if (phase == P_MENU) drawBlocks(gx);
        if (phase == P_TARGET) drawTarget(gx);
        if (phase == P_ALLY) {
            Unit h = heroes.get(asel);
            RpgArt.pointer(gx, Math.round(h.x * 2), Math.round(h.top() * 2) - 18, t, allyOk(h) ? 0xFF7CFF7C : 0xFF8A8A9A);
        }
        for (Pop p : pops) {
            int a = p.t > p.life - 10 ? (p.life - p.t) * 25 : 255;
            int px = Math.round(p.x * 2), py = Math.round(p.y * 2);
            gx.text(p.s, px - Gfx.textW(p.s, p.scale) / 2 + 1, py + 1, 0xFF000000, p.scale, a);
            gx.text(p.s, px - Gfx.textW(p.s, p.scale) / 2, py, p.col, p.scale, a);
        }
        boolean results = phase >= P_WIN && phaseT > 70;
        if (!results) {
            drawHud(gx);
            drawTop(gx);
        }
        if (phase == P_ITEMS) drawItems(gx);
        if (phase == P_COMBOS) drawCombos(gx);
        if (!results) drawControls(gx);
        else if (party == null) drawResults(gx);
        if (paused) drawPause(gx);
    }

    void shadow(Gfx gx, Unit u) {
        if (u.gone() || u.hidden) return;
        int w = u.hero ? 14 : Math.min(40, u.bw() + 2);
        float k = 1 / (1 + u.z * 0.02f);
        int ww = Math.max(4, Math.round(w * k));
        int cx = Math.round(u.x), cy = Math.round(u.y);
        gx.fillA(cx - ww / 2, cy - 1, ww, 2, 0xFF000000, 90);
        gx.fillA(cx - ww / 2 + 2, cy - 2, ww - 4, 4, 0xFF000000, 60);
    }

    void drawUnit(Gfx gx, Unit u) {
        if (u.gone() || u.hidden) return;
        Sprite s = u.sprite();
        int sh = u.shake > 0 ? (u.shake % 2 == 0 ? 1 : -1) : 0;
        int x = Math.round(u.x) - s.w / 2 + sh, y = Math.round(u.y - u.z) - s.h;
        boolean faceR = u.hero || u.foe.hero >= 0 || u.foe.faceR;
        boolean flip = faceR ? u.face < 0 : u.face > 0;
        int alpha = 255;
        if (!u.hero && u.hp <= 0) alpha = Math.max(0, 255 - u.dying * 7);
        int flashC = u.flash > 0 && (u.flash / 2) % 2 == 0 ? 0xFFFFFFFF : 0;
        if (u.gold && flashC == 0) flashC = (t / 4) % 3 == 0 ? 0xFFFFE070 : 0;
        if (u.holdHammer && u.hamAng < 0) drawHammer(gx, u);
        boolean kidUp = u.hasKid && (u.kidOnHead || u.hammerT < 16);
        if (u.hasKid && !u.kidOff && !kidUp && !u.ko) drawKid(gx, u, u.x - 5 * u.face, u.y - u.z - 9, u.face, HeroArt.IDLE0 + (t / 30 + u.slot) % 2);
        if (!u.hero && u.hp <= 0) gx.blitEx(s, x + s.w / 2f, y + s.h / 2f, 1, 1, u.dying * 0.25f, flip, alpha, flashC);
        else gx.blit(s, x, y, flip, alpha, flashC);
        if (u.hasKid && kidUp && !u.ko) drawKid(gx, u, u.x - 1, u.y - u.z - 26, u.face, HeroArt.ACT0);
        if (u.hasKid && u.kidOff) drawKid(gx, u, u.kx, u.ky - u.kz, u.face, u.kidPose >= 0 ? u.kidPose : HeroArt.IDLE0 + (t / 30) % 2);
        if (u.holdHammer && u.hamAng >= 0) drawHammer(gx, u);
        if (u.hammerT < 16 && u.hero) { // the defending swing (by the little one on the head, in 2012)
            float a = -0.8f + Math.min(1, u.hammerT / 6f) * 2.5f;
            hammerAt(gx, u.x + 3, u.y - u.z - (u.hasKid ? 30 : 14), a);
        }
        if (u.ssj > 0 && u.hero && (t / 3) % 2 == 0) {
            for (int k = 0; k < 2; k++)
                gx.psetA(Math.round(u.x) - 8 + (t * 7 + k * 11) % 17, Math.round(u.y) - 10 - (t * 3 + k * 9) % 30, 0xFFFFE070, 200);
        }
        if (u.stun > 0 && u.hp > 0) gx.textO("@", Math.round(u.x) - 3, Math.round(u.top()) - 10, 0xFFFFE070, 0xFF000000, 1);
        // the opponents' health
        if (!u.hero && u.hp > 0) {
            int w = Math.max(18, Math.min(34, u.bw())), bx = Math.round(u.x) - w / 2, by = Math.round(u.y) + 3;
            gx.fill(bx - 1, by - 1, w + 2, 4, 0xFF101018);
            gx.fill(bx, by, Math.max(1, w * u.hp / u.maxHp), 2, u.hp * 3 < u.maxHp ? 0xFFFF5A4A : 0xFF6AE05A);
        }
    }

    // ------------------------------------------------------------------ the little ones
    static final java.util.HashMap<Integer, Sprite[]> KID_FRAMES = new java.util.HashMap<>();

    /** the little Mattia / Giuseppe of 2012: the big one's frames, the same head on a short body, a child's clothes */
    static Sprite[] kidFrames(int id) {
        Sprite[] f = KID_FRAMES.get(id);
        if (f == null) {
            Sprite[] big = Hero.ALL[id].frames(2);
            f = new Sprite[big.length];
            for (int i = 0; i < big.length; i++) f[i] = RpgArt.kid(big[i]);
            KID_FRAMES.put(id, f);
        }
        return f;
    }

    static Sprite[] GIANT;

    /** Andrea Gigante: Andrea Sapienza twice as big */
    static Sprite[] giantFrames() {
        if (GIANT == null) {
            Sprite[] f = Hero.ALL[3].frames;
            GIANT = new Sprite[f.length];
            for (int i = 0; i < f.length; i++) GIANT[i] = f[i].scaled(2);
        }
        return GIANT;
    }

    static Sprite kidIcon(int id) {
        Sprite k = kidFrames(id)[HeroArt.FRONT];
        return k.sub(2, 0, 16, 13);
    }

    void drawKid(Gfx gx, Unit u, float x, float feetY, int face, int frame) {
        Sprite k = kidFrames(u.id)[frame];
        gx.blit(k, Math.round(x) - k.w / 2, Math.round(feetY) - k.h, face < 0, 255, 0);
    }

    void drawHammer(Gfx gx, Unit u) {
        // raised over the head while waiting; the hands come down with the blow (the little one's, on the big one's head)
        float k = Math.max(0, Math.min(1, (u.hamAng + 0.8f) / 2.5f));
        float up = u.kidOnHead ? 14 : 0;
        hammerAt(gx, u.x + 1 + k * 3, u.y - u.z - 27 - up + k * 13, u.hamAng);
    }

    /** the hammer with its grip at (hx, hy), turned by a (0 = head up) */
    void hammerAt(Gfx gx, float hx, float hy, float a) {
        Sprite s = RpgArt.hammer;
        float off = s.h / 2f - 2;
        float cx = hx + (float) Math.sin(a) * off, cy = hy - (float) Math.cos(a) * off;
        gx.blitEx(s, cx, cy, 1, 1, a, false, 255, 0);
    }

    void drawThreat(Gfx gx, Threat h) {
        if (h.body) return;
        float sy = h.y - h.z - h.h / 2f;
        if (h.wave) {
            int x = Math.round(h.x), y = Math.round(h.y);
            for (int k = 0; k < 3; k++) {
                int hh = 10 - k * 3;
                gx.fillA(x - 7 + k * 5, y - hh, 5, hh, k == 1 ? 0xFFE8D8B0 : 0xFFB89A6A, 230);
            }
            gx.fillA(x - 9, y - 2, 18, 2, 0xFF8A6A4A, 200);
            return;
        }
        if (h.spr == null) return;
        gx.fillA(Math.round(h.x) - 3, Math.round(h.y) - 1, 6, 2, 0xFF000000, 70);
        boolean rot = h.boomer || h.lob || h.back;
        gx.blitEx(h.spr, h.x, sy, 1, 1, rot ? h.rot : 0, h.back || h.turned, 255, 0);
    }

    final java.util.HashMap<Integer, Sprite> blockSprites = new java.util.HashMap<>();

    Sprite blockSprite(int kind, boolean off) {
        int key = kind * 2 + (off ? 1 : 0) + (cur != null ? cur.id * 64 : 0);
        Sprite s = blockSprites.get(key);
        if (s == null) {
            Gfx b = new Gfx(20, 20);
            RpgArt.block(b, 0, 0, kind, blockIcon(kind), off, false, 0);
            s = new Sprite(20, 20, b.px.clone());
            blockSprites.put(key, s);
        }
        return s;
    }

    void drawBlocks(Gfx gx) {
        int[] bl = blocks(cur);
        int n = bl.length;
        // turn smoothly towards the chosen block (the short way round)
        float d = block - carousel;
        while (d > n / 2f) d -= n;
        while (d < -n / 2f) d += n;
        carousel += d * 0.3f;
        if (Math.abs(d) < 0.01f) carousel = block;
        // the far ones first
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        for (int i = 1; i < n; i++)
            for (int j = i; j > 0 && carouselPos(order[j], n)[3] < carouselPos(order[j - 1], n)[3]; j--) {
                Integer tmp = order[j];
                order[j] = order[j - 1];
                order[j - 1] = tmp;
            }
        for (int i : order) {
            float[] p = carouselPos(i, n);
            Sprite s = blockSprite(bl[i], !blockOkSafe(bl[i]));
            boolean front = i == block;
            int shade = Math.round(255 * (0.55f + 0.45f * (p[3] + 1) / 2));
            int bob = front ? (int) Math.round(Math.sin(t * 0.15) * 2) : 0;
            if (front) { // the chosen block turns like a cube: two faces, each as wide as it faces us
                float ang = (float) ((t * 0.05) % (Math.PI / 2));
                float fa = (float) Math.cos(ang), fb = (float) Math.sin(ang);
                float size = 18 * p[2], wa = size * fa, wb = size * fb, left = p[0] - (wa + wb) / 2f;
                gx.blitEx(s, left + wa / 2f, p[1] + bob, p[2] * fa, p[2], 0, false, 255, 0);
                if (wb >= 1) {
                    gx.blitEx(s, left + wa + wb / 2f, p[1] + bob, p[2] * fb, p[2], 0, false, 255, 0);
                    gx.fillA(Math.round(left + wa), Math.round(p[1] + bob - size / 2f), Math.max(1, Math.round(wb)), Math.round(size), 0xFF000000, 70);
                }
                continue;
            }
            gx.blitEx(s, p[0], p[1] + bob, p[2], p[2], 0, false, shade, 0);
            if (!front && shade < 200) gx.fillA(Math.round(p[0] - 9 * p[2]), Math.round(p[1] - 9 * p[2]), Math.round(18 * p[2]), Math.round(18 * p[2]), 0xFF000000, 255 - shade);
        }
        int[] r = blockRect(block, n);
        String lab = BLOCK_NAME[bl[block]];
        int w = Gfx.textW(lab, 1) + 18, x = r[0] + r[2] / 2 - w / 2, y = r[1] - 16;
        x = Math.max(2, Math.min(g.W - w - 2, x));
        gx.fillA(x, y, w, 11, 0xFF101018, 210);
        gx.rect(x, y, w, 11, 0xFFFFE070);
        RpgArt.btn(gx, x + 7, y + 5, cur.btn());
        gx.text(lab, x + 15, y + 2, 0xFFFFFFFF);
    }

    boolean blockOkSafe(int b) {
        return cur != null && blockOk(b);
    }

    Sprite blockIcon(int b) {
        switch (b) {
            case ATT:
                if (cfg.giant) return RpgArt.fist;
                switch (cur.id) {
                    case 1: return Art.bulletP;
                    case 2: return Art.coin[0];
                    case 3: return Art.batTotem;
                    case 4: return Art.soccer;
                    case 5: return RpgArt.tail;
                    default: return RpgArt.fist;
                }
            case HAM: return cfg.giant ? Art.batTotem : RpgArt.hammerIcon;
            case KID: return kidIcon(cur.id);
            case INSIDE: return RpgArt.combo;
            case ITEM: return RpgArt.arancino;
            case SPEC: return Art.hudEnergy;
            case COMBO: return RpgArt.combo;
            default: return RpgArt.flee;
        }
    }

    void drawTarget(Gfx gx) {
        ArrayList<Unit> ts = targets(targetMode);
        if (ts.isEmpty()) return;
        Unit f = ts.get(Math.min(tsel, ts.size() - 1));
        RpgArt.pointer(gx, Math.round(f.x * 2), Math.round(f.top() * 2) - 18, t, 0xFFFFE070);
    }

    void drawTop(Gfx gx) {
        String s = null, s2 = null;
        int col = 0xFFFFFFFF;
        if (noteT > 0 && note != null) {
            s = note;
            col = 0xFFFF9A8A;
        } else if (phase == P_INTRO) s = "IN GUARDIA!";
        else if (phase == P_MENU && cur != null) {
            int b = blocks(cur)[block];
            String k = cur.btn() == 0 ? "A" : "B";
            switch (b) {
                case ATT: s = cfg.giant ? "PUGNO GIGANTE: CORRE E COLPISCE. PREMI A QUANDO IL PUGNO ARRIVA PER UN MONTANTE."
                        : ATT_NAME[cur.id] + ": " + ATT_DESC[cur.id].replace("%", k); break;
                case INSIDE: s = "DA DENTRO: MATTIA E GIUSEPPE POMPANO IL CUORE DI ANDREA. A E B ALTERNATI: PV E PI\u00d9 FORZA (2 VOLTE A BATTAGLIA)."; break;
                case HAM: s = cfg.giant ? "MAZZATA: PREMI A NEL MOMENTO DEL COLPO PER UN FUORICAMPO GIGANTE." : cur.hasKid ? "MARTELLO: IL " + KID_NAME[cur.slot] + " SALE SULLA TESTA E COLPISCE: PREMI " + (cur.slot == 0 ? "C" : "S") + " QUANDO LAMPEGGIA."
                        : "MARTELLO: PREMI " + k + " QUANDO IL MARTELLO LAMPEGGIA. NON ARRIVA A CHI VOLA."; break;
                case KID: s = KID_NAME[cur.slot] + ", " + KID_MOVE[cur.slot] + ": " + (cur.slot == 0 ? "SALTA DALLE SPALLE E COLPISCE DALL'ALTO: PREMI C IN CIMA AL SALTO. ARRIVA ANCHE A CHI VOLA."
                        : "MIRA CON LA FIONDA: PREMI S QUANDO IL MIRINO SI CHIUDE. PERFETTO: UN SECONDO SASSO CHE STORDISCE."); break;
                case ITEM: s = "OGGETTI: CURANO I PV O RIDANNO I PA."; break;
                case SPEC: s = Hero.ALL[cur.id].special + " (" + SPEC_COST[cur.id] + " PA): " + SPEC_DESC[cur.id].replace("%", k); break;
                case COMBO: s = "ATTACCHI COMBINATI CON " + partner(cur).name + ": COSTANO PA A TUTTI E DUE."; break;
                default: s = "FUGA: SCAPPATE DALLA BATTAGLIA (SENZA ESPERIENZA)."; break;
            }
            s2 = "TURNO DI " + cur.name + ": SCEGLI CON " + k + " (O TOCCA IL BLOCCO), FRECCE PER CAMBIARE";
        } else if (phase == P_TARGET) {
            ArrayList<Unit> ts = targets(targetMode);
            if (!ts.isEmpty()) {
                Unit f = ts.get(Math.min(tsel, ts.size() - 1));
                s = f.name + "  LV " + f.lvl + "  PV " + f.hp + "/" + f.maxHp;
                String tr = f.foe.traits();
                s2 = tr.isEmpty() ? "SCEGLI IL BERSAGLIO (C: INDIETRO)" : tr;
                col = 0xFFFFE070;
            }
        } else if (phase == P_ALLY) s = "A CHI LO DAI? (C: INDIETRO)";
        else if (phase == P_ACT && act instanceof FoeAttack) {
            FoeAttack fa = (FoeAttack) act;
            s = fa.u.name + ": " + RpgFoe.PAT_NAME[fa.pat];
            if (cfg.diff == 0) s2 = RpgFoe.HINT[fa.pat];
            col = 0xFFFF9A8A;
        }
        if (s == null) return;
        int lines = 1;
        java.util.List<String> ls = wrap(s, g.W - 40);
        if (s2 != null) ls.add(s2);
        lines = ls.size();
        gx.fillA(0, 0, g.W, 4 + lines * 10, 0xFF000000, 150);
        for (int i = 0; i < lines; i++)
            gx.textO(ls.get(i), 6, 3 + i * 10, i == lines - 1 && s2 != null ? 0xFFC0C0D8 : col, 0xFF000000, 1);
    }

    static java.util.List<String> wrap(String s, int w) {
        ArrayList<String> out = new ArrayList<>();
        String[] ws = s.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : ws) {
            String tryS = line.length() == 0 ? word : line + " " + word;
            if (Gfx.textW(tryS, 1) > w && line.length() > 0) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(tryS);
            }
        }
        if (line.length() > 0) out.add(line.toString());
        return out;
    }

    void drawHud(Gfx gx) {
        int pw = 114, ph = 22, y = g.H - ph - 3;
        for (int i = 0; i < heroes.size(); i++) {
            Unit h = heroes.get(i);
            int x = 6 + i * (pw + 4);
            boolean on = cur == h && (phase == P_MENU || phase == P_TARGET || phase == P_ITEMS || phase == P_ALLY || phase == P_COMBOS);
            gx.fillA(x, y, pw, ph, 0xFF101028, 200);
            gx.rect(x, y, pw, ph, on ? 0xFFFFE070 : 0xFF6A6A8A);
            Sprite ic = h.ssj > 0 && h.id == 0 ? Hero.ALL[0].ssjIcon(0) : Hero.ALL[h.id].icon(h.alt);
            gx.blit(ic, x + 3, y + ph / 2 - ic.h / 2, false, h.ko ? 110 : 255, 0);
            RpgArt.btn(gx, x + 4, y + 4, h.btn());
            gx.blit(Art.hudHeart, x + 22, y + 2);
            gx.textO(h.ko ? "KO" : h.hp + "/" + h.maxHp, x + 35, y + 3, h.ko ? 0xFFFF6A5A : h.hp * 4 <= h.maxHp ? 0xFFFF9A5A : 0xFFFFFFFF, 0xFF000000, 1);
            gx.blit(RpgArt.flower, x + 23, y + 13);
            gx.textO(h.pa + "/" + h.maxPa, x + 35, y + 13, 0xFF8AE0FF, 0xFF000000, 1);
            gx.textO("LV" + h.lvl, x + pw - 26, y + 3, 0xFFFFE070, 0xFF000000, 1);
            // PV bar
            gx.fill(x + 80, y + 15, 30, 3, 0xFF2A2A3A);
            gx.fill(x + 80, y + 15, Math.max(0, 30 * h.hp / h.maxHp), 3, h.hp * 4 <= h.maxHp ? 0xFFFF6A5A : 0xFF6AE05A);
        }
    }

    void drawControls(Gfx gx) {
        TouchControls tc = g.touch;
        tc.visible = true;
        String a = "", b = "", c = "";
        if (phase == P_ACT && act instanceof FoeAttack) {
            a = heroes.get(0).name.split(" ")[0];
            b = heroes.size() > 1 ? heroes.get(1).name.split(" ")[0] : "SALTA";
            if (heroes.size() == 1) a = "SALTA";
            c = "MARTELLO";
        } else if (phase >= P_MENU && phase <= P_COMBOS && cur != null) {
            if (cur.btn() == 0) a = "OK";
            else b = "OK";
            c = phase == P_MENU ? "" : "INDIETRO";
            if (heroes.size() == 1 && phase != P_MENU) b = "INDIETRO";
        }
        String sl = null;
        if (heroes.get(0).hasKid) { // the little ones' buttons: C the little Mattia, S the little Giuseppe
            boolean fight = phase == P_ACT;
            if (fight) {
                c = "PICC. MATTIA";
                sl = heroes.size() > 1 ? "PICC. GIUSEPPE" : null;
            } else sl = "";
        }
        if (cfg.giant) {
            boolean fight = phase == P_ACT && act instanceof FoeAttack;
            tc.drawButtons(gx, fight ? "PUGNO" : a, fight ? "GI\u00d9" : "", "", null);
            return;
        }
        tc.drawButtons(gx, a, b, c, sl);
    }

    void drawItems(Gfx gx) {
        int n = items.length;
        int[] r0 = listRect(0, n);
        gx.fillA(r0[0] - 6, r0[1] - 18, r0[2] + 12, n * 19 + 24, 0xFF101028, 225);
        gx.rect(r0[0] - 6, r0[1] - 18, r0[2] + 12, n * 19 + 24, 0xFF8AE07A);
        gx.textC("OGGETTI  (C: INDIETRO)", g.W / 2, r0[1] - 13, 0xFF8AE07A, 0xFF000000, 1);
        for (int i = 0; i < n; i++) {
            int[] r = listRect(i, n);
            boolean sel = i == isel, ok = items[i] > 0 && itemUsable(i);
            if (sel) gx.fillA(r[0], r[1], r[2], r[3], 0xFFFFFFFF, 40);
            Sprite s = RpgArt.items[i];
            gx.blit(s, r[0] + 10 - s.w / 2, r[1] + r[3] / 2 - s.h / 2, false, ok ? 255 : 110, 0);
            gx.textO(ITEM_NAME[i] + "  X" + items[i], r[0] + 22, r[1] + 1, ok ? (sel ? 0xFFFFE070 : 0xFFFFFFFF) : 0xFF8A8A9A, 0xFF000000, 1);
            gx.textO(ITEM_DESC[i], r[0] + 22, r[1] + 9, 0xFFB0B0C8, 0xFF000000, 1);
        }
    }

    void drawCombos(Gfx gx) {
        int n = COMBO_NAME.length;
        int[] r0 = listRect(0, n);
        int ph = n * 28 + 22;
        gx.fillA(r0[0] - 30, r0[1] - 18, r0[2] + 60, ph, 0xFF101028, 225);
        gx.rect(r0[0] - 30, r0[1] - 18, r0[2] + 60, ph, 0xFF8AB0FF);
        gx.textC("ATTACCHI COMBINATI  (C: INDIETRO)", g.W / 2, r0[1] - 13, 0xFF8AB0FF, 0xFF000000, 1);
        for (int i = 0; i < n; i++) {
            int x = r0[0] - 24, y = r0[1] + i * 28, w = r0[2] + 48;
            boolean sel = i == csel, ok = comboOk(i);
            if (sel) gx.fillA(x, y - 1, w, 27, 0xFFFFFFFF, 40);
            gx.textO(COMBO_NAME[i] + "   " + COMBO_COST[i] + " PA + " + COMBO_COST[i] + " PA", x + 4, y + 1, ok ? (sel ? 0xFFFFE070 : 0xFFFFFFFF) : 0xFF8A8A9A, 0xFF000000, 1);
            java.util.List<String> ls = wrap(COMBO_DESC[i], w - 8);
            for (int k = 0; k < Math.min(2, ls.size()); k++) gx.textO(ls.get(k), x + 4, y + 10 + k * 8, 0xFFB0B0C8, 0xFF000000, 1);
        }
    }

    void drawPause(Gfx gx) {
        gx.dim(0xFF000010, 170);
        gx.textC("PAUSA", g.W / 2, 40, 0xFFFFE070, 0xFF000000, 3);
        String[] l = {"RIPRENDI", "ARRENDITI"};
        for (int k = 0; k < 2; k++) {
            int[] r = pauseBtn(k);
            boolean sel = k == pauseSel;
            gx.fillA(r[0], r[1], r[2], r[3], sel ? 0xFF8A1A2A : 0xFF1A1A2A, 225);
            gx.rect(r[0], r[1], r[2], r[3], sel ? 0xFFFFE070 : 0xFF8A8AA8);
            gx.textC(l[k], g.W / 2, r[1] + 7, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
        }
    }

    void drawResults(Gfx gx) {
        gx.dim(0xFF000010, 150);
        String title = outcome == 1 ? "VITTORIA!" : outcome == 2 ? "SCONFITTA..." : "SIETE SCAPPATI!";
        gx.textC(title, g.W / 2, 12, outcome == 1 ? 0xFFFFE070 : 0xFFFF8A7A, 0xFF000000, 3);
        int y = 44;
        if (outcome == 1) {
            gx.textC("ESPERIENZA: +" + expGain + "   ECCELLENTI " + excellent + "   SCHIVATE " + dodged + "   CONTRATTACCHI " + countered,
                    g.W / 2, y, 0xFFFFFFFF, 0xFF000000, 1);
            y += 16;
            for (Unit h : heroes) {
                int s = h.slot;
                gx.blit(Hero.ALL[h.id].icon(h.alt), g.W / 2 - 150, y - 3);
                boolean up = levelAfter[s] > levelBefore[s];
                String l = h.name + "  LV " + levelBefore[s] + (up ? " \u0004 " + levelAfter[s] + "  SALE DI LIVELLO!" : "");
                gx.textO(l, g.W / 2 - 128, y, up ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
                int ex = g.save.rpgExp[h.id], nx = expFor(Math.min(MAX_LV, levelAfter[s] + 1));
                String l2 = levelAfter[s] >= MAX_LV ? "LIVELLO MASSIMO" : "EXP " + ex + "  (AL PROSSIMO: " + Math.max(0, nx - ex) + ")";
                if (up) {
                    StringBuilder b = new StringBuilder();
                    for (int k = 0; k < 5; k++) {
                        int d = lvAfter[s][k] - lvBefore[s][k];
                        if (d > 0) b.append(STAT_NAME[k]).append(" +").append(d).append("  ");
                    }
                    l2 = b.toString().trim();
                }
                gx.textO(l2, g.W / 2 - 128, y + 10, up ? 0xFF7CFF7C : 0xFFB0B0C8, 0xFF000000, 1);
                y += 28;
            }
        } else if (outcome == 2) {
            gx.textC("SIETE TUTTI KO. RIPROVA, MAGARI CON PIÙ SCHIVATE!", g.W / 2, y, 0xFFFFFFFF, 0xFF000000, 1);
            gx.textC("CONSIGLIO: SALTA COL TASTO DELL'EROE, MARTELLO CON C.", g.W / 2, y + 14, 0xFFB0B0C8, 0xFF000000, 1);
        } else gx.textC("NIENTE ESPERIENZA QUESTA VOLTA.", g.W / 2, y, 0xFFFFFFFF, 0xFF000000, 1);
        String[] l = {outcome == 1 ? "RIVINCITA" : "RIPROVA", "CAMBIA", "MENU"};
        for (int k = 0; k < 3; k++) {
            int[] r = resultBtn(k);
            boolean sel = k == resultSel;
            gx.fillA(r[0], r[1], r[2], r[3], sel ? 0xFF8A1A2A : 0xFF1A1A2A, 225);
            gx.rect(r[0], r[1], r[2], r[3], sel ? 0xFFFFE070 : 0xFF8A8AA8);
            gx.textC(l[k], r[0] + r[2] / 2, r[1] + 7, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
        }
    }

    // =================================================================== the test player
    /** Plays the battle by itself (for the desktop checks). skill: 0..1, how well it presses on time. */
    static final class Bot {
        final float skill, defend;
        final Rng r;
        boolean saveExp;
        int menuPick = -1, item, combo;
        private final java.util.HashMap<Cue, Integer> plan = new java.util.HashMap<>();
        private final java.util.HashMap<Threat, Boolean> will = new java.util.HashMap<>();
        int holdUntil = -1;

        Bot(float skill, float defend, long seed) {
            this.skill = skill;
            this.defend = defend;
            r = new Rng(seed);
        }

        int offset() {
            if (r.nextFloat() < skill) return 0;
            int o = 3 + r.nextInt(10);
            return r.nextBoolean() ? o : -o;
        }

        void input(Rpg b) {
            boolean[] p = b.pressed, h = b.held;
            for (int k = 0; k < 4; k++) p[k] = false;
            if (b.phase == P_MENU && b.phaseT > 10 && menuPick < 0) {
                menuPick = choose(b);
                if (!b.blockOk(menuPick)) menuPick = ATT;
            }
            if (b.phase != P_ACT || b.act == null) return;
            Act a = b.act;
            if (a instanceof FoeAttack) {
                defend(b);
                return;
            }
            for (Cue c : a.cues) {
                if (c.grade >= 0) continue;
                Integer o = plan.get(c);
                if (o == null) {
                    o = offset();
                    plan.put(c, o);
                }
                if (a.t + 1 == c.at + o) p[c.btn] = true;
            }
            // mashing and holding
            if (a instanceof ActSuperShot || a instanceof ActApe || a instanceof ActInside) {
                int t = a.t;
                if (a instanceof ActApe || a instanceof ActInside) {
                    if (t % 3 == 0) p[(t / 3) % 2] = true;
                } else if (t % 3 == 0) p[((ActSuperShot) a).u.btn()] = true;
            }
            if (a instanceof ActTotem) {
                ActTotem at = (ActTotem) a;
                int bt = at.u.btn();
                if (at.st == 0) {
                    h[bt] = at.t > 8;
                    float want = 0.9f + (r.nextFloat() < skill ? 0.05f : -0.3f);
                    if (at.hold > 5 && at.m >= want) h[bt] = false;
                    if (at.hold > 100) h[bt] = false;
                } else h[bt] = false;
            }
        }

        int choose(Rpg b) {
            Unit u = b.cur;
            if (b.cfg.giant) {
                if (u.hp * 3 < u.maxHp && b.insideUses < 2) return INSIDE;
                if (u.pa >= SPEC_COST[3] && r.nextFloat() < 0.4f) return SPEC;
                return r.nextBoolean() ? ATT : HAM;
            }
            // heal when low
            Unit low = null;
            for (Unit x : b.heroes) if (x.ko && b.items[4] > 0) low = x;
            if (low != null) {
                item = 4;
                return ITEM;
            }
            for (Unit x : b.heroes)
                if (!x.ko && x.hp * 3 < x.maxHp && (b.items[0] > 0 || b.items[1] > 0)) {
                    item = b.items[1] > 0 ? 1 : 0;
                    return ITEM;
                }
            if (u.pa < 4 && (b.items[2] > 0 || b.items[3] > 0) && r.nextFloat() < 0.4f) {
                item = b.items[2] > 0 ? 2 : 3;
                return ITEM;
            }
            if (b.heroes.size() > 1 && r.nextFloat() < 0.3f) {
                for (int k = 2; k >= 0; k--)
                    if (b.comboOk(k) && r.nextFloat() < 0.6f) {
                        combo = k;
                        return COMBO;
                    }
            }
            if (u.pa >= SPEC_COST[u.id] && r.nextFloat() < 0.35f) return SPEC;
            if (u.hasKid && r.nextFloat() < 0.3f) return KID;

            boolean ground = !b.targets(HAM).isEmpty();
            if (ground && r.nextFloat() < 0.45f) return HAM;
            return ATT;
        }

        int pickTarget(Rpg b, ArrayList<Unit> ts) {
            int best = 0;
            for (int i = 1; i < ts.size(); i++) if (ts.get(i).hp < ts.get(best).hp) best = i;
            if (b.targetMode == ATT && b.cur.id == 0)
                for (int i = 0; i < ts.size(); i++) if (!ts.get(i).spiky()) return i;
            return best;
        }

        int ally(Rpg b) {
            if (b.chosenItem == 4) return b.heroes.get(0).ko ? 0 : 1;
            Unit a = b.heroes.get(0), c = b.heroes.get(1);
            if (a.ko) return 1;
            if (c.ko) return 0;
            if (b.chosenItem >= 2) return a.pa * c.maxPa <= c.pa * a.maxPa ? 0 : 1;
            return a.hp * c.maxHp <= c.hp * a.maxHp ? 0 : 1;
        }

        void defend(Rpg b) {
            for (Threat th : b.threats) {
                if (!th.alive || th.back) continue;
                for (Unit h : b.heroes) {
                    if (h.ko || th.done[h.slot] || Math.abs(th.y - h.y) > 8) continue;
                    if (!b.wouldHit(th, h, -1, -1)) continue;
                    Boolean w = will.get(th);
                    if (w == null) {
                        w = r.nextFloat() < defend;
                        will.put(th, w);
                    }
                    if (!w) continue;
                    if (!b.wouldHit(th, h, 0, -1) && b.wouldHit(th, h, 3, -1)) b.pressed[b.cfg.giant ? 1 : h.btn()] = true;
                    else if (!b.wouldHit(th, h, -1, 0) && b.wouldHit(th, h, -1, 3) && !b.wouldHit(th, h, -1, 0))
                        b.pressed[b.cfg.giant ? 0 : h.hasKid ? 2 + h.slot : 2] = true;
                }
            }
        }
    }

    /** Would this danger hit the hero, if he jumps in {@code jumpIn} frames and/or swings the hammer in {@code hamIn}? */
    boolean wouldHit(Threat th, Unit h, int jumpIn, int hamIn) {
        float x = th.x, z = th.z, vx = th.vx, vz = th.vz;
        float hz = h.z, hvz = h.vz;
        boolean air = h.air;
        int ham = h.hammerT, duck = h.duckT;
        boolean turned = th.turned;
        for (int f = 0; f < 90; f++) {
            if (f == jumpIn && cfg.giant && duck == 0 && ham >= HAM_CD) duck = 26;
            else if (f == jumpIn && !air && ham >= HAM_CD && !cfg.giant) {
                air = true;
                hvz = JUMP_V;
            }
            if (duck > 0) duck--;
            if (f == hamIn && !air && ham >= HAM_CD) ham = 0;
            if (air) {
                hz += hvz;
                hvz -= GRAV;
                if (hz <= 0) {
                    hz = 0;
                    hvz = 0;
                    air = false;
                }
            }
            if (ham < 99) ham++;
            x += vx;
            z += vz;
            vz -= th.grav;
            if (th.boomer && !turned && x < th.turnX) {
                turned = true;
                vx = Math.abs(vx) * 1.05f;
                z = 3;
            }
            if (!air && hamActive(ham) && th.hammer && !(th.boomer && turned) && inHammer(h.x, hz, x, z, th.w, th.h)) return false;
            if (inBody(h.x, hz, x, z, th.w, th.h, duck > 0)) {
                if (th.body && th.stomp && !th.spiky && air && hvz < 0 && hz >= z + th.h - 10) return false;
                return true;
            }
            if (th.lob && z <= 0) return false;
            if (vx < -0.01f && x + th.w / 2f < h.x - 7 && !(th.boomer && !turned)) return false;
            if (x < -60 || x > ww() + 60) return false;
        }
        return false;
    }
}
