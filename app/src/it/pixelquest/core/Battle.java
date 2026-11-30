package it.pixelquest.core;

import java.util.ArrayList;

/**
 * Battle mode, Smash style: the five heroes fight on an arena with the same moves as in the story (walk, run,
 * jump, spin, wall jump, triple jump, the C ability and the special move). Hits raise the damage percentage, and
 * the higher it is the farther a hit sends you flying: fly past the edges of the arena and you lose a life (stock).
 * In mid air B gives one extra spin jump to get back on the arena. Power-ups drop from the sky now and then.
 * The last hero standing wins.
 */
public final class Battle {
    /** upgrade level used by every fighter in battle (same for all: it's fair) */
    public static final int UPG = 1;
    static final int T = Level.T;
    /** frames of "3, 2, 1, VIA!" */
    public static final int COUNTDOWN = 180;
    // damage (percent) and base knockback of the attacks
    static final float PUNCH_PCT = 9, PUNCH_KB = 3.2f, BAT_PCT = 9, BAT_KB = 3.2f;
    /** Mattia as a Super Saiyan: his punch (instead of 9%) */
    static final float SSJ_PCT = 16, SSJ_KB = 4.2f;
    /**
     * Andrea Di Giorgio's tail: a whip that can't grab hits like a light attack; a grab holds the rival for a
     * while: punches (C) and a throw (B) at the end. The held rival gets free sooner by pressing buttons.
     */
    static final float WHIP_PCT = 6, WHIP_KB = 2.6f, HOLD_PCT = 3, THROW_PCT = 7, THROW_KB = 3.8f;
    static final int HOLD_T = 100, HOLD_MASH = 8, HOLD_PUNCH = 10, GRAB_COOL = 100;
    public static final int[] SLOT_COLORS = {0xFFFF4A4A, 0xFF4A9AFF, 0xFF5AE06A, 0xFFFFD040, 0xFFC07AFF};

    // ------------------------------------------------------------------ arenas
    /** what makes an arena special */
    public static final int K_NONE = 0, K_LAPILLI = 1, K_WIND = 2, K_CRUMBLE = 3, K_LOWGRAV = 4, K_DRUMS = 5;
    /** frames of a gust of scirocco */
    public static final int GUST = 240;

    public static final class Arena {
        public final String name, label, desc;
        final int world, stage, music, kind;
        final String[] rows;
        final int[] spawns;
        /** a fighter flying higher than this (pixels) is KO */
        final int topKO;

        Arena(String name, String label, String desc, int world, int stage, int music, int kind, int[] spawns, String... rows) {
            this.name = name;
            this.label = label;
            this.desc = desc;
            this.world = world;
            this.stage = stage;
            this.music = music;
            this.kind = kind;
            this.spawns = spawns;
            this.rows = rows;
            this.topKO = kind == K_LOWGRAV ? -170 : -110;
        }
    }

    static final String E = "..............................";
    public static final Arena[] ARENAS = {
            new Arena("LUNGOMARE", "LUNGOMARE", "CAPO D'ORLANDO: PIATTAFORME", 0, 0, Music.W1, K_NONE, new int[]{7, 22, 11, 18, 14},
                    E, E, E, E, E,
                    "............------............",
                    E,
                    ".....-----..........-----.....",
                    E,
                    "....######################....",
                    "....######################....",
                    "....######################....",
                    "......##################......",
                    E),
            new Arena("SALINE DI PACECO", "SALINE", "PIATTAFORME MOBILI AI LATI", 1, 3, Music.W2, K_NONE, new int[]{8, 21, 11, 18, 14},
                    E, E, E, E, E,
                    "............------............",
                    E,
                    "..m.....................m.....",
                    E,
                    "......##################......",
                    "......##################......",
                    "......##################......",
                    "........##############........",
                    E),
            new Arena("BARCELLONA GHIACCIATA", "BARCELLONA", "PAVIMENTO DI GHIACCIO", 2, 1, Music.W3, K_NONE, new int[]{7, 22, 11, 18, 14},
                    E, E, E, E, E,
                    ".........---......---.........",
                    E,
                    "...............-..............",
                    E,
                    "....IIIIIIIIIIIIIIIIIIIIII....",
                    "....######################....",
                    "....######################....",
                    "......##################......",
                    E),
            new Arena("CASTELLO DI NASO", "NASO", "POZZA DI LAVA IN MEZZO", 3, 3, Music.W4, K_NONE, new int[]{6, 23, 9, 20, 11},
                    E, E, E, E, E, E,
                    "............------............", // jump-through: never a lid over the lava
                    E, E,
                    "...##########~~~~##########...",
                    "...##########%%%%##########...",
                    "...##########%%%%##########...",
                    "......##################......",
                    E),
            new Arena("AULA MAGNA", "AULA MAGNA", "NASTRI CHE SPINGONO VERSO IL VUOTO", 5, 0, Music.W6, K_NONE, new int[]{7, 22, 11, 18, 14},
                    E, E, E, E, E,
                    "............------............",
                    E,
                    ".....------........------.....",
                    E,
                    "....<<<<<<<<<<<>>>>>>>>>>>....",
                    "....######################....",
                    "....######################....",
                    "......##################......",
                    E),
            new Arena("TERRAZZA DI UNIPA", "TERRAZZA", "BLOCCHI A/B CHE SPARISCONO", 6, 4, Music.W7, K_NONE, new int[]{9, 20, 12, 17, 14},
                    E, E, E, E, E,
                    "...........AAAAAAAA...........",
                    E,
                    "...VVVVV..............VVVVV...",
                    E,
                    "...AAAA################VVVV...",
                    ".......################.......",
                    "........##############........",
                    E, E),
            new Arena("PIAZZALE DI UNIPA", "PIAZZALE", "ARENA PIATTA, SENZA AIUTI", 4, 5, Music.FINAL, K_NONE, new int[]{8, 21, 11, 18, 14},
                    E, E, E, E, E, E, E, E, E,
                    ".....####################.....",
                    ".....####################.....",
                    ".....####################.....",
                    ".......################.......",
                    E),
            // ---- 2.0
            new Arena("CRATERE DELL'ETNA", "ETNA", "L'ETNA ERUTTA: PIOVONO LAPILLI", ArenaArt.ETNA, 0, Music.BOSS, K_LAPILLI, new int[]{9, 20, 12, 17, 14},
                    E, E, E, E, E,
                    "...........--------...........",
                    E, E,
                    "...----..................----.",
                    "......##..............##......",
                    "....######################....",
                    "....######################....",
                    ".....####################.....",
                    ".......################.......",
                    E),
            new Arena("SCALA DEI TURCHI", "SCALA TURCHI", "VENTO DI SCIROCCO A FOLATE", ArenaArt.TURCHI, 0, Music.W2, K_WIND, new int[]{12, 23, 15, 20, 6},
                    E, E, E, E, E,
                    "..............-----...........",
                    E,
                    "....###.......................",
                    "....#####..........-----......",
                    "....#######...................",
                    "....######################....",
                    "....######################....",
                    ".....####################.....",
                    "........##############........",
                    E),
            new Arena("VALLE DEI TEMPLI", "TEMPLI", "LE ROVINE CROLLANO SOTTO I PIEDI", ArenaArt.TEMPLI, 0, Music.W5, K_CRUMBLE, new int[]{8, 21, 12, 17, 14},
                    E, E, E, E,
                    "..............F...............",
                    E,
                    ".....F..................F.....",
                    E,
                    ".....=....F.......F.....=.....",
                    ".....=..................=.....",
                    "....######################....",
                    "....######################....",
                    ".....####################.....",
                    ".......################.......",
                    E),
            new Arena("ASTEROIDE CERERE", "CERERE", "GRAVITÀ BASSA: SALTI ALTISSIMI", ArenaArt.CERERE, 0, Music.W7, K_LOWGRAV, new int[]{8, 21, 11, 18, 14},
                    E, E, E,
                    "............------............",
                    E, E,
                    "...---..................---...",
                    E,
                    ".............m................",
                    E,
                    ".....####################.....",
                    "......##################......",
                    "........##############........",
                    "...........########...........",
                    E),
            new Arena("FESTINO DI SANTA ROSALIA", "FESTINO", "I TAMBURI FANNO RIMBALZARE", ArenaArt.FESTINO, 0, Music.TITLE, K_DRUMS, new int[]{9, 20, 12, 17, 14},
                    E, E, E, E, E,
                    E,
                    "......------......------......",
                    E,
                    "...###..................###...",
                    "...###T................T###...",
                    "...########################...",
                    "....######################....",
                    "......##################......",
                    ".........############.........",
                    E),
    };
    /** the arena choice "random": a different arena every match (the same on both phones of a Wi-Fi battle) */
    public static final int RANDOM_ARENA = ARENAS.length;

    public static final String[] LEVEL_NAMES = {"FACILE", "NORMALE", "DIFFICILE"};

    /** Choices made in the battle setup screens. */
    public static final class Config {
        public int hero, level = 1, stocks = 3, arena;
        public final boolean[] rivals = new boolean[6];
        /** Wi-Fi battle: the friend's hero (fighter 1) and the random seed shared by both phones */
        public boolean net;
        public int guestHero = -1;
        public long seed;

        /** CPU rivals (a rival with the same hero as a player is a copy with another outfit) */
        public int rivalCount() {
            int n = 0;
            for (int i = 0; i < rivals.length; i++) if (rivals[i]) n++;
            return n;
        }

        public boolean randomArena() {
            return arena < 0 || arena >= ARENAS.length;
        }

        public Config copy() {
            Config c = new Config();
            c.hero = hero;
            c.level = level;
            c.stocks = stocks;
            c.arena = arena;
            System.arraycopy(rivals, 0, c.rivals, 0, rivals.length);
            c.net = net;
            c.guestHero = guestHero;
            c.seed = seed;
            return c;
        }
    }

    // ------------------------------------------------------------------ state
    final Game game;
    public final Level level;
    public final Config cfg;
    public final Arena arena;
    public final ArrayList<Player> fighters = new ArrayList<>();
    final ArrayList<Cpu> cpus = new ArrayList<>();
    final Input[] inputs;
    /** all the randomness of the match: seeded the same on both phones in a Wi-Fi battle */
    final Rng rnd;
    /** which fighter is played on this phone (0 = who created the match, 1 = the friend who joined) */
    public final int localIdx;
    /** Wi-Fi link, or null */
    public final Net net;
    private final Input[] oneHuman = new Input[1];
    public int t, overT;
    public boolean over, humanLost;
    int itemT = 360;
    /** index of the arena being played (resolved when the choice is "random") */
    public final int arenaIdx;
    /** Etna: frames left of the eruption, sky flash; Scala dei Turchi: frames left of the gust and its direction */
    public int hazardT, flashT, windT, windDir = 1;
    int calmT;
    /** Valle dei Templi: the crumbling slabs and the time since each one fell */
    private Ents.Platform[] slabs;
    private int[] slabT;
    /** main platform: left / right edge and top, in pixels */
    int stageL, stageR, stageTop;
    /** columns of the main floor that are safe to stand on (not lava) */
    boolean[] safeCol;

    public Battle(Game game, Config cfg) {
        this(game, cfg, 0, null);
    }

    public Battle(Game game, Config cfg, int localIdx, Net net) {
        this.game = game;
        this.cfg = cfg;
        this.net = net;
        this.rnd = new Rng(cfg.seed != 0 ? cfg.seed : System.nanoTime());
        arenaIdx = cfg.randomArena() ? rnd.nextInt(ARENAS.length) : cfg.arena;
        this.arena = ARENAS[arenaIdx];
        LevelDef def = new LevelDef(arena.name, arena.world, arena.stage, arena.music, arena.rows);
        level = new Level(game, def, false);
        level.battle = this;
        level.banner = null;
        level.bannerT = 0;
        if (arena.kind == K_LOWGRAV) level.gravMul = 0.62f;
        addFighter(cfg.hero, false, 0);
        int slot = 1;
        if (cfg.net && cfg.guestHero >= 0) addFighter(cfg.guestHero, false, slot++); // the friend on the other phone
        for (int i = 0; i < cfg.rivals.length; i++)
            if (cfg.rivals[i]) addFighter(i, true, slot++);
        if (fighters.size() < 2) addFighter((cfg.hero + 1) % Hero.ALL.length, true, 1);
        inputs = new Input[fighters.size()];
        this.localIdx = Math.max(0, Math.min(fighters.size() - 1, localIdx));
        level.player = fighters.get(this.localIdx);
        computeStage();
        // arena features
        calmT = arena.kind == K_LAPILLI ? 420 : 360;
        java.util.ArrayList<Ents.Platform> sl = new java.util.ArrayList<>();
        for (Entity e : level.ents) {
            if (e instanceof Ents.Platform && ((Ents.Platform) e).type == 3) {
                ((Ents.Platform) e).look = ArenaArt.slab();
                sl.add((Ents.Platform) e);
            }
            if (e instanceof Ents.Spring && arena.kind == K_DRUMS) ((Ents.Spring) e).drum = true;
            if (e instanceof Ents.Platform && arena.kind == K_LOWGRAV) ((Ents.Platform) e).look = ArenaArt.rock();
        }
        slabs = sl.toArray(new Ents.Platform[0]);
        slabT = new int[slabs.length];
        float W = game.W;
        level.camX = (level.tw * T - W) / 2f;
        level.camY = level.th * T - game.H;
        game.audio.music(arena.music);
    }

    private void addFighter(int heroIdx, boolean cpu, int slot) {
        int col = arena.spawns[slot % arena.spawns.length];
        Player p = new Player(level, Hero.ALL[heroIdx], col * T + 3, spawnY(col));
        p.cpu = cpu;
        p.slot = slot;
        p.stocks = Math.max(1, cfg.stocks);
        p.facing = col * T < level.tw * T / 2 ? 1 : -1;
        p.invuln = 0;
        for (Player o : fighters) if (o.hero == p.hero) p.alt = Math.min(2, Math.max(p.alt, o.alt + 1)); // same hero twice: another outfit
        fighters.add(p);
        cpus.add(cpu ? new Cpu(this, p, cfg.level, 1234L * (slot + 1) + rnd.nextInt(1000)) : null);
    }

    private float spawnY(int col) {
        for (int r = 0; r < level.th; r++)
            if (Level.solid(level.tile(col, r)) || level.tile(col, r) == Level.SEMI) return r * T - 22;
        return 40;
    }

    /** The main floor: the row with the most solid tiles; its first and last solid tile bound the stage. */
    private void computeStage() {
        int bestRow = 0, bestCount = -1;
        for (int r = 0; r < level.th; r++) {
            int n = 0;
            for (int c = 0; c < level.tw; c++) if (Level.solid(level.tile(c, r)) || level.tile(c, r) == Level.LAVA) n++;
            if (n > bestCount) {
                bestCount = n;
                bestRow = r;
            }
        }
        int l = level.tw, rr = 0;
        for (int c = 0; c < level.tw; c++) {
            byte tl = level.tiles[bestRow * level.tw + c];
            if (tl != Level.EMPTY) {
                l = Math.min(l, c);
                rr = Math.max(rr, c);
            }
        }
        stageL = l * T;
        stageR = (rr + 1) * T;
        stageTop = bestRow * T;
        safeCol = new boolean[level.tw];
        for (int c = 0; c < level.tw; c++) {
            byte tl = level.tiles[bestRow * level.tw + c];
            safeCol[c] = tl != Level.EMPTY && tl != Level.LAVA && tl != Level.LAVA_BODY;
        }
    }

    /** x of the safe floor nearest to {@code x} (where to come back to after a launch). */
    float safeX(float x) {
        int c0 = (int) Math.floor(x / T), best = -1;
        for (int d = 0; d < level.tw; d++) {
            if (c0 - d >= 0 && c0 - d < level.tw && safeCol[c0 - d]) { best = c0 - d; break; }
            if (c0 + d >= 0 && c0 + d < level.tw && safeCol[c0 + d]) { best = c0 + d; break; }
        }
        if (best < 0) return (stageL + stageR) / 2f;
        // aim one tile inside the safe floor, not at its very edge (towards the safe side, never the lava)
        boolean l = best - 1 >= 0 && safeCol[best - 1], r = best + 1 < level.tw && safeCol[best + 1];
        int inward = l && !r ? -1 : r && !l ? 1 : 0;
        return (best + inward) * T + T / 2f;
    }

    public boolean countdown() {
        return t < COUNTDOWN;
    }

    // ------------------------------------------------------------------ update
    /** The fighter played on this phone. */
    public Player local() {
        return fighters.get(localIdx);
    }

    void update(Input human) {
        oneHuman[0] = human;
        update(oneHuman);
    }

    /** One frame. {@code humans}: the input of each human fighter, in order (host, friend). */
    void update(Input[] humans) {
        Level L = level;
        Input human = humans[0];
        t++;
        L.frame++;
        if (L.bannerT > 0) L.bannerT--;
        if (L.shake > 0) L.shake--;
        for (int i = 0; i < L.bump.length; i++) if (L.bump[i] > 0) L.bump[i]--;
        if (t == 1 || t == 46 || t == 91) Sfx.play(Sfx.SELECT);
        if (t == 136) Sfx.play(Sfx.CONFIRM);
        L.updatePhase();
        for (Entity e : L.ents) if (e.platform && !e.dead) {
            float ox = e.x, oy = e.y;
            e.update();
            e.pdx = e.x - ox;
            e.pdy = e.y - oy;
            e.t++;
        }
        // fighters
        int hi = 0;
        for (int i = 0; i < fighters.size(); i++) {
            Player f = fighters.get(i);
            Input in = f.cpu ? cpus.get(i).think() : humans[Math.min(hi++, humans.length - 1)];
            if (countdown() || over) in = Player.NO_INPUT;
            inputs[i] = in;
            L.input = in;
            f.update(in);
        }
        L.input = human;
        for (Entity e : L.ents) {
            if (e.platform || e.dead) continue;
            e.update();
            e.t++;
        }
        // fighters vs shells, lava, each other, the edges of the arena
        for (int i = 0; i < fighters.size(); i++) {
            Player f = fighters.get(i);
            if (!alive(f)) continue;
            L.input = inputs[i] != null ? inputs[i] : Player.NO_INPUT;
            for (int k = 0; k < L.ents.size(); k++) {
                Entity e = L.ents.get(k);
                if (!e.dead && e instanceof Uni.Shell) f.interact(e);
            }
            lava(f);
            if (f.hurtT > 0 && Math.abs(f.vx) + Math.abs(f.vy) > 6 && t % 2 == 0) L.spawn(new Ents.Puff(f.cx(), f.cy()));
            for (int j = 0; j < fighters.size(); j++) {
                Player o = fighters.get(j);
                if (o == f || !alive(o)) continue;
                contact(f, o, i);
            }
            if (f.x < -56 || f.right() > L.tw * T + 56 || f.y > L.th * T + 16 || f.bottom() < arena.topKO) ko(f);
        }
        L.input = human;
        for (int i = L.ents.size() - 1; i >= 0; i--) if (L.ents.get(i).dead) L.ents.remove(i);
        L.flushAdds();
        items();
        hazards();
        camera();
        if (over) overT++;
    }

    static boolean alive(Player f) {
        return !f.out && f.koT == 0 && !f.dying;
    }

    /** Stomping on a rival's head, and the star that hurts on touch. */
    private void contact(Player a, Player b, int ai) {
        if (!a.overlaps(b)) return;
        if (a.starT > 0 && b.starT == 0) {
            b.battleHit(10, 3.4f, a.cx(), a, Combat.NONE);
            return;
        }
        boolean fromAbove = a.vy > 0 && a.prevBottom <= b.y + 6;
        if (fromAbove && b.invuln == 0) {
            float k = a.superSaiyan() ? 2 : 1; // the Super Saiyan stomps twice as hard
            b.battleHit((a.spinning ? 7 : 5) * k, 1.6f * (a.superSaiyan() ? 1.4f : 1), a.cx(), a, Combat.NONE);
            Input in = inputs[ai] != null ? inputs[ai] : Player.NO_INPUT;
            a.y = b.y - a.h;
            a.bounce(in.a || in.b);
            Sfx.play(a.spinning ? Sfx.SPINKILL : Sfx.STOMP);
        }
    }

    /** Lava throws you up in the air with a burn, instead of killing you. */
    private void lava(Player f) {
        int l = (int) Math.floor(f.x / T), r = (int) Math.floor((f.right() - 0.01f) / T);
        int row = (int) Math.floor((f.bottom() - 3) / T);
        for (int c = l; c <= r; c++) {
            byte tl = level.tile(c, row);
            if ((tl == Level.LAVA || tl == Level.LAVA_BODY) && f.vy >= 0) {
                f.dmg = Math.min(999, f.dmg + 10); // every dip burns
                f.vy = -Math.min(11f, 8f + f.dmg / 60f);
                float home = safeX(f.cx()); // up and towards the nearest bank
                f.vx = Math.signum(home - f.cx()) * 1.8f;
                f.hurtT = 8; // control comes back quickly: steer out of the pool
                f.invuln = Math.max(f.invuln, 30);
                f.onGround = false;
                Sfx.play(Sfx.HURT);
                for (int k = 0; k < 6; k++) level.spawn(new Combat.Ember(f.x + k * 2, f.bottom() - (k % 3) * 4, 0xFFFF9A2A));
                return;
            }
        }
    }

    // ------------------------------------------------------------------ hits
    /** A melee attack (punch, bat, super punch) on every rival inside the box. */
    void melee(Player by, float hx, float hy, float hw, float hh, int id, float pct, float kb, int element) {
        for (Player f : fighters) {
            if (f == by || !alive(f) || f.hitStamp == id || !f.overlaps(hx, hy, hw, hh)) continue;
            f.hitStamp = id;
            if (element == Combat.FIRE) pct += 3;
            f.battleHit(pct, kb, by.cx(), by, element);
            level.spawn(new Ents.Impact(f.cx(), f.cy()));
            level.shake = Math.max(level.shake, 4);
        }
    }

    /** The first fighter (not {@code skip}, not already in {@code done}) touching {@code e}. */
    Player touching(Entity e, Player skip, ArrayList<Entity> done) {
        for (Player f : fighters) {
            if (f == skip || !alive(f) || (done != null && done.contains(f))) continue;
            if (e.overlaps(f)) return f;
        }
        return null;
    }

    Player nearestRival(Player p, float x, float y, float max) {
        Player best = null;
        float bd = max * max;
        for (Player f : fighters) {
            if (f == p || !alive(f)) continue;
            float dx = f.cx() - x, dy = f.cy() - y, d = dx * dx + dy * dy;
            if (d < bd) {
                bd = d;
                best = f;
            }
        }
        return best;
    }

    /** Damage and knockback of each kind of shot. */
    void shotHit(Combat.PShot s, Player f) {
        float pct, kb;
        switch (s.kind) {
            case Combat.PShot.BULLET: pct = 9; kb = 2.9f; break;
            case Combat.PShot.COIN: pct = 6; kb = 2.2f; break;
            case Combat.PShot.CASH: pct = 3; kb = 1.4f; break;
            case Combat.PShot.BALL: pct = 8; kb = 2.9f; break;
            case Combat.PShot.ORB: pct = 4; kb = 1.8f; break;
            case Combat.PShot.HENCH: pct = 4; kb = 1.5f; break;
            case Combat.PShot.FOUNTAIN: pct = 4; kb = 1.7f; break;
            case Combat.PShot.GIANT: pct = 22; kb = 6.2f; break;
            case Combat.PShot.TOTEM: pct = 6; kb = 2.4f; break;
            case Combat.PShot.REFLECT: pct = 10; kb = 3.2f; break;
            case Combat.PShot.DRUMSTICK: pct = 3; kb = 1.6f; break;
            default: pct = 5; kb = 2f; break;
        }
        if (s.owner != null && s.owner.hero.ability_ == Hero.BAT && s.kind != Combat.PShot.TOTEM) { // batted back: stronger
            pct *= 1.3f;
            kb *= 1.2f;
        }
        float dir = s.vx != 0 ? Math.signum(s.vx) : (f.cx() < s.cx() ? -1 : 1);
        f.battleHit(pct, kb, f.cx() - dir * 10, s.owner, s.element);
    }

    void shellHit(Uni.Shell s, Player f) {
        float dir = s.vx != 0 ? Math.signum(s.vx) : (f.cx() < s.cx() ? -1 : 1);
        f.battleHit(10, 3.2f, f.cx() - dir * 10, s.kicker, Combat.NONE);
    }

    // ------------------------------------------------------------------ KO / respawn / end
    void ko(Player f) {
        if (f.koT > 0 || f.out || over) return; // once the battle is decided nobody loses a life any more (double KO on the last frame)
        f.stocks--;
        f.falls++;
        if (f.lastHitBy != null && f.lastHitBy != f) f.lastHitBy.kos++;
        // a burst where it left the screen
        float ex = Math.max(level.camX + 10, Math.min(level.camX + game.W - 10, f.cx()));
        float ey = Math.max(level.camY + 10, Math.min(level.camY + game.H - 10, f.cy()));
        level.spawn(new KoBurst(ex, ey, SLOT_COLORS[f.slot % SLOT_COLORS.length]));
        level.shake = 14;
        Sfx.play(Sfx.BOSSDIE);
        if (f.carrying != null) f.carrying = null;
        f.tailShell = null;
        f.tailHeld = null;
        if (f.holding != null) f.releaseHold();
        if (f.heldBy != null) f.heldBy.releaseHold();
        f.power = Combat.NONE;
        f.specialT = 0;
        f.starT = 0;
        f.frozenT = 0;
        f.hurtT = 0;
        f.vx = f.vy = 0;
        f.x = -9999;
        f.y = -9999;
        if (f.stocks <= 0) {
            f.out = true;
            int left = 0;
            for (Player p : fighters) if (!p.out) left++;
            f.place = left + 1;
            level.banner = f.hero.first() + " ELIMINATO!";
            level.bannerT = 110;
            checkEnd();
        } else f.koT = 100;
    }

    void respawn(Player f) {
        // drop in from the top, above the spawn point farthest from the others
        int best = arena.spawns[0];
        float bestD = -1;
        for (int col : arena.spawns) {
            float d = 9999;
            for (Player o : fighters) if (o != f && alive(o)) d = Math.min(d, Math.abs(o.cx() - col * T));
            if (d > bestD) {
                bestD = d;
                best = col;
            }
        }
        f.x = best * T + 3;
        f.y = -26;
        f.vx = 0;
        f.vy = 0;
        f.dmg = 0;
        f.invuln = 150;
        f.hurtT = 0;
        f.airSpins = 1;
        f.onGround = false;
        f.lastHitBy = null;
        Sfx.play(Sfx.SPROUT);
    }

    private void checkEnd() {
        int left = 0, humans = 0;
        for (Player p : fighters) {
            if (!p.out) left++;
            if (!p.out && !p.cpu) humans++;
        }
        if (left <= 1 || humans == 0) {
            over = true;
            humanLost = local().out;
            // places of those still in: more lives first, then less damage
            ArrayList<Player> in = new ArrayList<>();
            for (Player p : fighters) if (!p.out) in.add(p);
            java.util.Collections.sort(in, new java.util.Comparator<Player>() {
                public int compare(Player a, Player b) {
                    if (a.stocks != b.stocks) return b.stocks - a.stocks;
                    return Float.compare(a.dmg, b.dmg);
                }
            });
            for (int i = 0; i < in.size(); i++) in.get(i).place = i + 1;
            level.banner = null;
            level.bannerT = 0;
            game.audio.music(-1);
            Sfx.play(Sfx.GATE);
        }
    }

    /** State fingerprint, compared between the two phones in a Wi-Fi battle to detect a desync. */
    int checksum() {
        int h = 17;
        for (Player p : fighters) {
            h = h * 31 + Float.floatToIntBits(p.x);
            h = h * 31 + Float.floatToIntBits(p.y);
            h = h * 31 + Float.floatToIntBits(p.vx);
            h = h * 31 + Float.floatToIntBits(p.vy);
            h = h * 31 + Float.floatToIntBits(p.dmg);
            h = h * 31 + p.stocks * 7 + p.koT;
        }
        int shots = 0;
        for (Entity e : level.ents) if (!(e instanceof Ents.Particle)) shots++;
        return h * 31 + shots;
    }

    public Player winner() {
        for (Player p : fighters) if (p.place == 1) return p;
        return fighters.get(0);
    }

    /** Fighters sorted by final place. */
    public ArrayList<Player> ranking() {
        ArrayList<Player> r = new ArrayList<>(fighters);
        java.util.Collections.sort(r, new java.util.Comparator<Player>() {
            public int compare(Player a, Player b) {
                return a.place - b.place;
            }
        });
        return r;
    }

    // ------------------------------------------------------------------ power-ups
    private void items() {
        if (countdown() || over) return;
        if (--itemT > 0) return;
        itemT = 420 + rnd.nextInt(300);
        int onStage = 0;
        for (Entity e : level.ents) if (e instanceof Ents.Item || e instanceof Uni.Shell) onStage++;
        if (onStage >= 2) return;
        float x = stageL + 16 + rnd.nextInt(Math.max(1, stageR - stageL - 40));
        int roll = rnd.nextInt(100);
        if (roll < 20) {
            level.spawn(new Uni.Shell(x, -14));
        } else {
            int kind = roll < 40 ? Ents.Item.HEART : roll < 50 ? Ents.Item.STAR : roll < 66 ? Ents.Item.FIRE
                    : roll < 80 ? Ents.Item.ICE : Ents.Item.LIFE;
            Ents.Item it = new Ents.Item(x, -16, kind);
            it.rise = 0;
            it.facing = rnd.nextBoolean() ? 1 : -1;
            level.spawn(it);
        }
        level.spawn(new Ents.Sparkle(x + 6, 8));
        Sfx.play(Sfx.SPROUT);
    }

    // ------------------------------------------------------------------ arena features
    private void hazards() {
        if (flashT > 0) flashT--;
        if (countdown() || over) {
            windT = 0;
            return;
        }
        switch (arena.kind) {
            case K_LAPILLI:
                if (hazardT > 0) hazardT--;
                else if (--calmT <= 0) erupt();
                break;
            case K_WIND:
                if (windT > 0) {
                    windT--;
                    float k = Math.min(1f, Math.min(windT, GUST - windT) / 30f); // the gust rises and dies down
                    for (Player f : fighters) if (alive(f)) level.moveX(f, windDir * k * (f.onGround ? 0.55f : 0.85f));
                    for (Entity e : level.ents) if (e instanceof Ents.Item && !e.dead) level.moveX(e, windDir * k * 0.5f);
                } else if (--calmT <= 0) {
                    calmT = 420 + rnd.nextInt(240);
                    windT = GUST;
                    windDir = rnd.nextBoolean() ? 1 : -1;
                    level.banner = windDir > 0 ? "SCIROCCO!  >>>" : "<<<  SCIROCCO!";
                    level.bannerT = 80;
                    Sfx.play(Sfx.SPIN);
                }
                break;
            case K_CRUMBLE:
                for (int i = 0; i < slabs.length; i++) {
                    if (!slabs[i].dead) continue;
                    if (++slabT[i] < 300) continue;
                    Ents.Platform p = new Ents.Platform(slabs[i].x0, slabs[i].y0 - 4, 3, 0);
                    p.look = ArenaArt.slab();
                    level.spawn(p);
                    for (int k = 0; k < 5; k++) level.spawn(new Ents.Sparkle(p.x + k * 10 + 4, p.y + 2));
                    slabs[i] = p;
                    slabT[i] = 0;
                }
                break;
            default:
                break;
        }
    }

    /** Etna: the volcano erupts and glowing rocks rain on the arena (each marked on the ground before it lands). */
    private void erupt() {
        calmT = 540 + rnd.nextInt(300);
        hazardT = 150;
        flashT = 22;
        level.shake = 30;
        level.banner = "L'ETNA ERUTTA!";
        level.bannerT = 90;
        Sfx.play(Sfx.ROAR);
        int n = 4 + fighters.size() + rnd.nextInt(3);
        for (int i = 0; i < n; i++) {
            float x = stageL - 8 + rnd.nextInt(Math.max(1, stageR - stageL + 16));
            level.spawn(new Lapillo(x, 10 + i * 11 + rnd.nextInt(10)));
        }
        for (Player f : fighters) // and some right where the heroes are
            if (alive(f) && rnd.nextInt(3) > 0) level.spawn(new Lapillo(f.cx() + rnd.nextInt(41) - 20, 20 + rnd.nextInt(60)));
    }

    /** A glowing rock thrown by the Etna. */
    final class Lapillo extends Entity {
        int warn;
        final float groundY;

        Lapillo(float x, int delay) {
            this.x = x - 5;
            y = -9999;
            w = 10;
            h = 10;
            solidTiles = false;
            alwaysActive = true;
            warn = 55 + delay;
            int c = (int) Math.floor((x) / T);
            float gy = 9999;
            for (int r = 0; r < level.th; r++) {
                byte tl = level.tile(c, r);
                if (Level.solid(tl) || tl == Level.SEMI) {
                    gy = r * T;
                    break;
                }
            }
            groundY = gy;
        }

        @Override
        public void update() {
            if (warn > 0) {
                if (--warn == 0) {
                    y = -40;
                    vy = 4.5f;
                }
                return;
            }
            vy = Math.min(vy + 0.12f, 7.5f);
            y += vy;
            if (t % 2 == 0) level.spawn(new Combat.Ember(cx(), y, 0xFFFF8A2A));
            for (Player f : fighters)
                if (alive(f) && overlaps(f)) {
                    f.battleHit(12, 3.2f, cx(), null, Combat.NONE);
                    burst();
                    return;
                }
            if (bottom() >= groundY) {
                for (Player f : fighters) // a small splash of fire where it lands
                    if (alive(f) && Math.abs(f.cx() - cx()) < 18 && Math.abs(f.bottom() - groundY) < 10) f.battleHit(7, 2.2f, cx(), null, Combat.NONE);
                burst();
                return;
            }
            if (y > level.th * T + 20) dead = true;
        }

        private void burst() {
            dead = true;
            level.spawn(new Ents.Impact(cx(), cy()));
            for (int k = 0; k < 6; k++) level.spawn(new Combat.Ember(x + k * 2, y + 6 - (k % 3) * 3, k % 2 == 0 ? 0xFFFFD050 : 0xFFFF5A1A));
            level.shake = Math.max(level.shake, 4);
            Sfx.play(Sfx.THUD);
        }

        @Override
        public void render(Gfx g, int cx, int cy) {
            if (warn > 0) { // where it will land
                if (groundY > 2000) return;
                int px = Math.round(cx()) - cx, py = Math.round(groundY) - cy - 2;
                int a = warn < 40 && (warn / 4) % 2 == 0 ? 230 : 120;
                int r = 3 + Math.min(6, warn / 10);
                g.fillA(px - r, py, r * 2 + 1, 2, 0xFFFF3A1A, a);
                g.fillA(px - 1, py - 3, 3, 3, 0xFFFFC040, a);
                return;
            }
            int px = Math.round(cx()) - cx, py = Math.round(cy()) - cy;
            g.circle(px, py, 8, 0xFFFF5A1A, 70);
            g.circle(px, py, 5, 0xFF3A1A14, 255);
            g.circle(px - 1, py - 1, 3, 0xFFFF7A2A, 255);
            g.pset(px - 2, py - 2, 0xFFFFE080);
        }
    }

    // ------------------------------------------------------------------ camera
    private void camera() {
        Level L = level;
        float W = game.W, aw = L.tw * T;
        if (aw <= W) L.camX = (aw - W) / 2f;
        else {
            float sx = 0, n = 0;
            for (int i = 0; i < fighters.size(); i++) {
                Player f = fighters.get(i);
                if (!alive(f)) continue;
                float wgt = i == localIdx ? 2 : 1;
                sx += f.cx() * wgt;
                n += wgt;
            }
            float target = n > 0 ? sx / n - W / 2f : (aw - W) / 2f;
            target = Math.max(-24, Math.min(aw - W + 24, target));
            L.camX += (target - L.camX) * 0.08f;
        }
        L.camY = L.th * T - game.H;
    }

    // ------------------------------------------------------------------ render
    void renderFighters(Gfx g, int cx, int cy) {
        for (int i = fighters.size() - 1; i >= 0; i--) {
            Player f = fighters.get(i);
            if (!alive(f)) continue;
            f.render(g, cx, cy);
            int col = SLOT_COLORS[f.slot % SLOT_COLORS.length];
            int mx = Math.round(f.cx()) - cx, my = Math.round(f.y) - cy - 12 - (f.superSaiyan() ? Hero.SSJ_UP : 0); // above the golden hair
            String tag = f.cpu ? "CPU" : i == localIdx ? "TU" : "AMICO";
            g.textC(tag, mx, my - 8, col, 0xFF000000, 1);
            g.fill(mx - 2, my, 5, 1, col);
            g.fill(mx - 1, my + 1, 3, 1, col);
            g.pset(mx, my + 2, col);
            // off screen: a bubble on the edge with the hero's face
            boolean offL = f.right() < cx, offR = f.x > cx + g.w, offU = f.bottom() < cy;
            if (offL || offR || offU) {
                int bx = offL ? 12 : offR ? g.w - 12 : Math.max(12, Math.min(g.w - 12, mx));
                int by = offU ? 44 : Math.max(44, Math.min(g.h - 30, Math.round(f.cy()) - cy));
                g.circle(bx, by, 10, 0xFF101020, 200);
                g.ring(bx, by, 10, 1, col, 255);
                Sprite ic = f.icon();
                g.blit(ic, bx - ic.w / 2, by - ic.h / 2);
            }
        }
    }

    private static Sprite[] chargeOff = new Sprite[3];

    /**
     * Under this phone's slot, as in the story: the shots ready (Giuseppe's bullets, Francesco's coins, Paolo's balls)
     * and the bar of the reload (also for Andrea's bat and the other cooldowns): when it is gone, C is ready again.
     */
    private void abilityBar(Gfx g, Player f, int bx, int by) {
        if (f.maxCharges > 0) {
            int k = f.hero.ability_ == Hero.GUN ? 0 : f.hero.ability_ == Hero.COIN ? 1 : 2;
            Sprite on = k == 0 ? Art.hudBullet : k == 1 ? Art.coinShot : Art.soccer;
            if (chargeOff[k] == null) chargeOff[k] = on.silhouette(0xFF4A4A5A);
            for (int i = 0; i < f.maxCharges; i++) g.blit(i < f.charges ? on : chargeOff[k], bx + i * 11, by);
            bx += f.maxCharges * 11 + 2;
        }
        float rf = f.reloadFrac();
        if (rf > 0) {
            g.fill(bx, by + 2, 32, 6, 0xFF000000);
            g.fill(bx + 1, by + 3, 30, 4, 0xFF303048);
            g.fill(bx + 1, by + 3, (int) (30 * (1 - rf)), 4, 0xFFFFD040);
        }
    }

    void renderHud(Gfx g) {
        int n = fighters.size();
        int avail = g.w - 34;
        int sw = Math.min(96, avail / n), x0 = (avail - n * sw) / 2;
        for (int i = 0; i < n; i++) {
            Player f = fighters.get(i);
            int sx = x0 + i * sw, col = SLOT_COLORS[f.slot % SLOT_COLORS.length];
            g.fillA(sx + 1, 2, sw - 2, 30, 0xFF0A0A1A, f.out ? 90 : 150);
            g.fill(sx + 1, 2, sw - 2, 2, col);
            f.blitIcon(g, sx + 3, 7, f.out ? 90 : 255);
            if (f.out) {
                g.textO("FUORI", sx + 22, 11, 0xFF8A8A9A, 0xFF000000, 1);
            } else {
                int d = Math.round(f.dmg);
                int dc = d < 35 ? 0xFFFFFFFF : d < 70 ? 0xFFFFE070 : d < 110 ? 0xFFFFA040 : (t / 6) % 2 == 0 ? 0xFFFF4A3A : 0xFFFF8A6A;
                String ds = f.koT > 0 ? "KO" : d + "%";
                g.textO(ds, sx + 22, 6, dc, 0xFF000000, 2);
            }
            String nm = f.hero.first();
            if (Gfx.textW(nm, 1) > sw - 8 - Math.min(5, f.stocks) * 6) nm = f.hero.tag();
            g.textO(nm, sx + 3, 23, f.cpu ? 0xFFC0C0D8 : 0xFFFFFFFF, 0xFF000000, 1);
            for (int k = 0; k < Math.min(5, f.stocks); k++) g.circle(sx + sw - 8 - k * 6, 26, 2, col, 255);
            if (i == localIdx) { // the special bar of this phone's hero, under the slot
                int bw = sw - 6, fw = (int) (bw * Math.min(1f, f.energy / Player.ENERGY_MAX));
                g.fill(sx + 3, 33, bw, 2, 0xFF2A2440);
                g.fill(sx + 3, 33, fw, 2, f.energy >= Player.ENERGY_MAX && (t / 6) % 2 == 0 ? 0xFFFFFFFF : 0xFFFFC030);
                if (!f.out) abilityBar(g, f, sx + 3, 38);
            }
        }
        if (countdown()) {
            int k = t / 45;
            String s = k < 3 ? String.valueOf(3 - k) : "VIA!";
            int sc = k < 3 ? 6 : 5;
            g.textC(s, g.w / 2 + 2, g.h / 2 - 24 + 2, 0xFF000000, 0xFF000000, sc);
            g.textC(s, g.w / 2, g.h / 2 - 24, k < 3 ? 0xFFFFFFFF : 0xFFFFE070, 0xFF3A1A08, sc);
            if (k == 0) g.textC(arena.name, g.w / 2, g.h / 2 + 22, 0xFFFFE070, 0xFF000000, 1);
        }
        if (over) {
            String s = "GAME!";
            g.textC(s, g.w / 2 + 3, g.h / 2 - 24 + 3, 0xFF000000, 0xFF000000, 6);
            g.textC(s, g.w / 2, g.h / 2 - 24, 0xFFFFE070, 0xFF8A1A2A, 6);
        }
        if (level.bannerT > 0 && level.banner != null) {
            int a = Math.min(255, level.bannerT * 8);
            g.fillA(0, 52, g.w, 19, 0xFF000000, a / 2);
            g.textC(level.banner, g.w / 2, 58, 0xFFFFFFFF, 0xFF000000, 1);
        }
    }

    /** Flash and rays where a hero left the arena. */
    static final class KoBurst extends Ents.Particle {
        final int col;

        KoBurst(float x, float y, int col) {
            super(x, y, 40);
            this.col = col;
        }

        @Override
        public void render(Gfx g, int cx, int cy) {
            int px = (int) x - cx, py = (int) y - cy;
            float k = t / 40f;
            g.circle(px, py, (int) (8 + t * 2.2f), 0xFFFFFFFF, (int) (200 * (1 - k)));
            g.circle(px, py, (int) (5 + t * 1.4f), col, (int) (230 * (1 - k)));
            for (int r = 0; r < 8; r++) {
                double a = r * Math.PI / 4 + t * 0.05;
                for (int d = 6 + t; d < 14 + t * 3; d += 2)
                    g.psetA(px + (int) (StrictMath.cos(a) * d), py + (int) (StrictMath.sin(a) * d), 0xFFFFF4C0, (int) (220 * (1 - k)));
            }
            if (t < 30) g.textC("KO!", px, py - 6, 0xFFFFFFFF, 0xFF000000, 2);
        }
    }
}
