package it.pixelquest.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * The RPG story ("STORIA RPG"): Mattia and Giuseppe walk the map of Sicily seen from above, Mattia in front and
 * Giuseppe behind him. A makes Mattia jump, B makes Giuseppe jump (the "?" blocks are hit by jumping under them,
 * streams are jumped over, each one with his own button). The field actions are chosen with S and used with C: the
 * hammer (rocks, levers, a first blow on an enemy), the big jump on the shoulders (wide gaps, fences, high blocks)
 * and the water pistol (fires, far targets). Enemies walk on the map: touching one starts a turn battle (the same
 * battle as the RPG battle mode), jumping on it or hitting it first gives a free blow. People to talk to, shops,
 * the student record book to save, a pause menu with the party, the snacks and the clothes; at each new level a
 * bonus to choose and a little roulette. The story, the rooms and the dialogues are in levels/quest.txt.
 */
final class Quest {
    static final int AB_HAMMER = 1, AB_SUPER = 2, AB_BLOW = 4;
    /** the field actions: the three abilities, the little ones getting off, and (the little ones alone) their toy hammer and going back */
    static final int A_HAMMER = 0, A_SUPER = 1, A_BLOW = 2, A_KIDS = 3, A_KHAMMER = 4, A_JOIN = 5;
    static final String[] ACT_NAME = {"MARTELLO", "SALTONE", "SOFFIO CALDO", "PICCOLI", "MARTELLINO", "RIUNITEVI"};
    static final int M_TITLE = 0, M_FIELD = 1, M_BATTLE_IN = 2, M_BATTLE = 3, M_RESULT = 4, M_LEVELUP = 5, M_MENU = 6, M_SHOP = 7,
            M_SAVE = 8, M_GAMEOVER = 9, M_ENDING = 10, M_PAGE = 11;
    static final float SPEED = 1.7f, JUMP_V = 3.0f, JUMP_G = 0.24f, SUPER_V = 4.6f, SUPER_G = 0.22f;
    static final int F_DONE = 255;

    final Game g;
    int mode = M_TITLE, modeT, t;
    // ------------------------------------------------------------------ progress (saved)
    Party party = new Party();
    boolean[] flags = new boolean[256];
    final HashSet<String> used = new HashSet<>();
    /** pieces: the crystals of time; stickers: little Francesco's stickers */
    int abilities, pieces, action, stickers;
    /** what to do now (written by the story), shown for a moment in each new place and in the pause menu */
    String goal = "";
    int goalT;
    /** where Andrea Gigante stands outside while the heroes are inside him */
    String gRoom;
    int gX, gY;
    long frames;
    // ------------------------------------------------------------------ the room
    QuestData.Room room;
    int rw, rh;
    final ArrayList<Ent> ents = new ArrayList<>();
    final Walker lead = new Walker(), part = new Walker();
    /** the map as it is now (the tiles that the story changed included) */
    char[][] grid;
    /** the little ones on their own: lead and part are the little Mattia and Giuseppe, the big ones wait here */
    boolean split, splitAway;
    int splitT;
    final Walker bigL = new Walker(), bigP = new Walker();
    /** a passage through time: the spiral and the year */
    boolean timeFx;
    int timeYear;
    float camX, camY;
    boolean camFree;
    /** frames in which the enemies on the map don't come for you (a new room, just after a battle) */
    int graceT;
    float camTX, camTY;
    // the follower's path
    final float[] trX = new float[160], trY = new float[160];
    int trN;
    boolean stuck;
    int stuckT;
    // field actions
    int swingT = 99, superT = -1, waterCd;
    final ArrayList<float[]> drops = new ArrayList<>();
    final ArrayList<Pop> pops = new ArrayList<>();
    final HashMap<String, Integer> bump = new HashMap<>();
    // a dialogue, a notice, a page
    String talkWho;
    final ArrayList<String> talkLines = new ArrayList<>();
    int talkChars;
    boolean talking;
    String notice;
    int noticeT;
    String[] page;
    // the script being played
    String[] scr;
    int pc, waitT, onceFlag = -1;
    boolean scrBattle, scrShop, scrSave;
    final HashMap<String, Actor> actors = new HashMap<>();
    // transitions
    int fade, fadeDir;
    String pendRoom;
    int pendX, pendY;
    // battles
    Rpg rpg;
    Ent battleEnt;
    QuestData.Group battleGrp;
    int battleFirst;
    Party snapshot;
    int expWon, coinsWon, itemWon = -1;
    final ArrayList<Integer> lvlQueue = new ArrayList<>();
    int lvlStage, lvlSel, rouletteT, rouletteV, bonusStat;
    // menus
    int menuTab, menuSel, menuHero, shopSel, saveSel, overSel, titleSel;
    String shopId;
    int endingT;
    /** desktop checks: no fades, no waiting for people to read */
    boolean fast;

    Quest(Game g) {
        this.g = g;
        QuestArt.init();
        QuestData.init();
    }

    // ================================================================== saved data
    static final class Party {
        final int[] ids = {0, 1};
        final int[] lvl = {1, 1}, exp = {0, 0}, hp = new int[2], pa = new int[2];
        final int[][] bonus = new int[2][5];
        final int[][] gear = {{-1, -1}, {-1, -1}};
        final int[] items = new int[Rpg.ITEM_NAME.length];
        boolean[] owned = new boolean[QuestData.GEAR_NAME.length];
        int coins;

        int stat(int h, int k) {
            int v = Rpg.stat(ids[h], k, lvl[h]) + bonus[h][k];
            for (int s = 0; s < 2; s++) if (gear[h][s] >= 0) v += QuestData.GEAR_STATS[gear[h][s]][k];
            return Math.max(1, v);
        }

        void full() {
            for (int h = 0; h < 2; h++) {
                hp[h] = stat(h, 0);
                pa[h] = stat(h, 1);
            }
        }

        void clamp() {
            for (int h = 0; h < 2; h++) {
                hp[h] = Math.max(0, Math.min(stat(h, 0), hp[h]));
                pa[h] = Math.max(0, Math.min(stat(h, 1), pa[h]));
            }
        }

        Party copy() {
            Party p = new Party();
            System.arraycopy(lvl, 0, p.lvl, 0, 2);
            System.arraycopy(exp, 0, p.exp, 0, 2);
            System.arraycopy(hp, 0, p.hp, 0, 2);
            System.arraycopy(pa, 0, p.pa, 0, 2);
            for (int h = 0; h < 2; h++) {
                System.arraycopy(bonus[h], 0, p.bonus[h], 0, 5);
                System.arraycopy(gear[h], 0, p.gear[h], 0, 2);
            }
            System.arraycopy(items, 0, p.items, 0, items.length);
            p.owned = owned.clone();
            p.coins = coins;
            return p;
        }
    }

    String serialize() {
        StringBuilder b = new StringBuilder("q2/");
        b.append(room.id).append('/').append(Math.round(lead.x)).append('/').append(Math.round(lead.y)).append('/').append(lead.dir).append('/');
        b.append(abilities).append('/').append(pieces).append('/').append(party.coins).append('/').append(frames).append('/');
        b.append(join(party.lvl)).append('/').append(join(party.exp)).append('/').append(join(party.hp)).append('/').append(join(party.pa)).append('/');
        b.append(join(party.bonus[0])).append(',').append(join(party.bonus[1])).append('/');
        b.append(join(party.gear[0])).append(',').append(join(party.gear[1])).append('/');
        b.append(join(party.items)).append('/');
        StringBuilder o = new StringBuilder();
        for (int i = 0; i < party.owned.length; i++) o.append(party.owned[i] ? '1' : '0');
        b.append(o).append('/');
        StringBuilder f = new StringBuilder();
        for (boolean x : flags) f.append(x ? '1' : '0');
        b.append(f).append('/');
        StringBuilder u = new StringBuilder();
        for (String k : used) {
            if (u.length() > 0) u.append(',');
            u.append(k);
        }
        b.append(u).append('/').append(action).append('/').append(stickers).append('/');
        b.append(gRoom == null ? "-" : gRoom).append(',').append(gX).append(',').append(gY).append('/');
        b.append(goal.replace('/', ' '));
        return b.toString();
    }

    static String join(int[] a) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < a.length; i++) {
            if (i > 0) b.append(',');
            b.append(a[i]);
        }
        return b.toString();
    }

    static int[] ints(String s) {
        if (s.isEmpty()) return new int[0];
        String[] p = s.split(",");
        int[] o = new int[p.length];
        for (int i = 0; i < p.length; i++) o[i] = Integer.parseInt(p[i].trim());
        return o;
    }

    boolean load(String s) {
        try {
            String[] p = s.split("/", -1);
            if (p.length < 18 || !p[0].equals("q2")) return false;
            Party pa = new Party();
            abilities = Integer.parseInt(p[5]);
            pieces = Integer.parseInt(p[6]);
            pa.coins = Integer.parseInt(p[7]);
            frames = Long.parseLong(p[8]);
            int[] a = ints(p[9]), e = ints(p[10]), h = ints(p[11]), q = ints(p[12]), bo = ints(p[13]), ge = ints(p[14]), it = ints(p[15]);
            for (int i = 0; i < 2; i++) {
                pa.lvl[i] = a[i];
                pa.exp[i] = e[i];
                pa.hp[i] = h[i];
                pa.pa[i] = q[i];
                for (int k = 0; k < 5; k++) pa.bonus[i][k] = bo[i * 5 + k];
                pa.gear[i][0] = ge[i * 2];
                pa.gear[i][1] = ge[i * 2 + 1];
            }
            for (int i = 0; i < Math.min(it.length, pa.items.length); i++) pa.items[i] = it[i];
            for (int i = 0; i < Math.min(p[16].length(), pa.owned.length); i++) pa.owned[i] = p[16].charAt(i) == '1';
            flags = new boolean[256];
            for (int i = 0; i < Math.min(p[17].length(), 256); i++) flags[i] = p[17].charAt(i) == '1';
            used.clear();
            if (p.length > 18 && !p[18].isEmpty()) for (String k : p[18].split(",")) used.add(k);
            action = p.length > 19 ? Integer.parseInt(p[19]) : 0;
            stickers = p.length > 20 ? Integer.parseInt(p[20]) : 0;
            goal = p.length > 22 ? p[22] : "";
            if (goal.isEmpty()) goal = guessGoal();
            gRoom = null;
            if (p.length > 21) {
                String[] gg = p[21].split(",");
                if (!gg[0].equals("-")) {
                    gRoom = gg[0];
                    gX = Integer.parseInt(gg[1]);
                    gY = Integer.parseInt(gg[2]);
                }
            }
            party = pa;
            party.clamp();
            enterRoom(p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]), true);
            lead.dir = Integer.parseInt(p[4]);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    /** the story's steps, the last first: the flag of a step and the scene that gives what to do next */
    static final Object[][] STEPS = {{52, "finale"}, {51, "gigante_castello"}, {50, "cortile12_arrivo"}, {41, "prigione_garbo"},
            {40, "prigione_piccoli"}, {36, "nave_arrivo"}, {35, "lab_fading"}, {32, "cratere_boss"}, {30, "etna_arrivo"},
            {27, "gigante_trivella"}, {5, "stomaco_boss"}, {25, "gigante_ghiaccio"}, {4, "braccio_pugno"}, {23, "gigante_braccia"},
            {3, "cervello_cammina"}, {21, "bosco_boss"}, {20, "bosco_arrivo"}, {15, "molo_boss"}, {12, "lab_phon"},
            {17, "paese26_albero"}, {14, "paese_seme"}, {13, "spiaggia_piccoli"}, {11, "faro_arrivo"}, {10, "start"}};

    /** a save from before the objectives: what to do, from how far the story went */
    String guessGoal() {
        for (Object[] st : STEPS) {
            if (!flags[(Integer) st[0]]) continue;
            String[] s = QuestData.script((String) st[1]);
            if (s == null) continue;
            for (int i = s.length - 1; i >= 0; i--) if (s[i].startsWith("goal ")) return s[i].substring(5);
        }
        return "";
    }

    void saveGame() {
        g.save.quest = serialize();
        g.save.store();
    }

    boolean hasSave() {
        return g.save.quest != null && g.save.quest.startsWith("q2/");
    }

    // ================================================================== the people on the map
    static final class Walker {
        float x, y, z, vz, sx, sy;
        int dir, fall, anim;
        boolean air, moving, superJ;
    }

    static final class Actor {
        Sprite[] spr;
        float x, y, z, tx, ty, speed = 1.6f;
        int dir;
        boolean visible = true, moving, faceR, bob;
        String emote;
        int emoteT;
    }

    static final class Pop {
        String s;
        Sprite icon;
        float x, y;
        int t, col;
    }

    static final int K_NPC = 0, K_FOE = 1, K_EXIT = 2, K_SIGN = 3, K_EVENT = 4, K_CHEST = 5, K_GATE = 6, K_LEVER = 7, K_TARGET = 8,
            K_SHOP = 9, K_DECOR = 10, K_BLOCK = 11;

    final class Ent {
        int kind;
        String name, key, script, room2, content;
        float x, y, hx, hy, vx, vy;
        int tx, ty, w = 1, h = 1, ax, ay, need = -1, gone = -1, flag = -1, once = -1, stun, wait, anim, dir;
        String[] alt;
        Sprite[] spr;
        /** flat: drawn on the floor and walked over (the light circle of the time machine) */
        boolean faceR, dead, fly, time, flat;
        QuestData.Group grp;

        boolean on() {
            if (dead) return false;
            if (need >= 0 && !flags[need]) return false;
            if (gone >= 0 && flags[gone]) return false;
            return true;
        }

        boolean solidEnt() {
            if (!on()) return false;
            switch (kind) {
                case K_NPC: case K_SHOP: case K_CHEST: case K_LEVER: case K_TARGET: return true;
                case K_DECOR: return !flat;
                case K_GATE: return flag < 0 || !flags[flag];
                default: return false;
            }
        }
    }

    // ================================================================== rooms
    char at(int tx, int ty) {
        if (tx < 0 || ty < 0 || tx >= rw || ty >= rh) return '#';
        char c = grid[ty][tx];
        if ((c == 'r' || c == 'f' || c == 'i' || c == 'n' || c == 'R' && room.giant) && used.contains(room.id + ":" + tx + ":" + ty)) return '.';
        if (c == '?' || c == '!' || c == 'N') return '.';
        return c;
    }

    char raw(int tx, int ty) {
        if (tx < 0 || ty < 0 || tx >= rw || ty >= rh) return '#';
        return grid[ty][tx];
    }

    /** the room's tiles, with what the story changed: a seed planted in 2012 is a tree in 2026 */
    void refreshGrid() {
        grid = new char[rh][];
        for (int y = 0; y < rh; y++) grid[y] = room.rows[y].toCharArray();
        for (int i = 0; i < room.swapAt.size(); i++) {
            int[] sw = room.swapAt.get(i);
            if (sw[0] >= 0 ? !flags[sw[0]] : flags[-1 - sw[0]]) continue;
            String to = room.swapTo.get(i);
            int x = sw[1], y = sw[2];
            for (int k = 0; k < to.length(); k++) {
                char c = to.charAt(k);
                if (c == '/') {
                    y++;
                    x = sw[1];
                    continue;
                }
                if (c != '+' && x < rw && y < rh) grid[y][x] = c;
                x++;
            }
        }
    }

    void setFlag(int f, boolean v) {
        flags[f] = v;
        if (room != null) refreshGrid();
    }

    /** the little Mattia and Giuseppe are with the big ones (not where Andrea Gigante walks) */
    boolean kidsHere() {
        return flags[QuestData.F_KIDS] && !room.giant;
    }

    void enterRoom(String id, int px, int py, boolean pixels) {
        if (room != null && room.giant) { // Andrea Gigante waits outside where he is
            gRoom = room.id;
            gX = Math.round(lead.x);
            gY = Math.round(lead.y);
        }
        room = QuestData.room(id);
        rw = room.rows[0].length();
        rh = room.rows.length;
        refreshGrid();
        split = false;
        goalT = 200;
        ents.clear();
        for (String line : room.ents) ents.add(parseEnt(line));
        float x = pixels ? px : px * 16 + 8, y = pixels ? py : py * 16 + 12;
        lead.x = part.x = x;
        lead.y = part.y = y;
        lead.z = part.z = 0;
        lead.air = part.air = false;
        lead.sx = part.sx = x;
        lead.sy = part.sy = y;
        trN = 0;
        stuck = false;
        drops.clear();
        actors.clear();
        camFree = false;
        graceT = 90;
        snapCam();
        if (scr == null) g.audio.music(room.music);
    }

    Ent parseEnt(String line) {
        String[] p = line.trim().split("\\s+");
        Ent e = new Ent();
        String k = p[0];
        e.tx = Integer.parseInt(p[1]);
        e.ty = Integer.parseInt(p[2]);
        e.x = e.tx * 16 + 8;
        e.y = e.ty * 16 + 12;
        int i = 3;
        switch (k) {
            case "@npc":
            case "@shop":
                e.kind = k.equals("@npc") ? K_NPC : K_SHOP;
                e.name = p[3];
                e.spr = QuestData.sprite(p[3]);
                e.faceR = QuestData.facesRight(p[3]);
                e.script = p[4];
                if (e.kind == K_SHOP) {
                    e.key = p[5];
                    i = 6;
                } else i = 5;
                break;
            case "@foe":
                e.kind = K_FOE;
                e.grp = QuestData.group(p[3]);
                RpgFoe f = RpgFoe.ROSTER[e.grp.foes[0]];
                e.spr = f.hero >= 0 ? new Sprite[]{Hero.ALL[f.hero].frames[HeroArt.IDLE0], Hero.ALL[f.hero].frames[HeroArt.IDLE1]} : f.spr;
                e.faceR = f.hero >= 0 || f.faceR;
                e.fly = f.flying();
                e.hx = e.x;
                e.hy = e.y;
                i = 4;
                break;
            case "@exit":
                e.kind = K_EXIT;
                e.w = Integer.parseInt(p[3]);
                e.h = Integer.parseInt(p[4]);
                e.room2 = p[5];
                e.ax = Integer.parseInt(p[6]);
                e.ay = Integer.parseInt(p[7]);
                i = 8;
                break;
            case "@event":
                e.kind = K_EVENT;
                e.w = Integer.parseInt(p[3]);
                e.h = Integer.parseInt(p[4]);
                e.script = p[5];
                i = 6;
                break;
            case "@sign":
                e.kind = K_SIGN;
                e.script = p[3];
                e.spr = new Sprite[]{QuestData.signSprite()};
                i = 4;
                break;
            case "@chest":
                e.kind = K_CHEST;
                e.content = p[3];
                e.key = room.id + ":c" + e.tx + ":" + e.ty;
                i = 4;
                break;
            case "@blk":
                e.kind = K_BLOCK;
                e.content = p[3];
                i = 4;
                break;
            case "@gate":
            case "@lever":
            case "@target":
                e.kind = k.equals("@gate") ? K_GATE : k.equals("@lever") ? K_LEVER : K_TARGET;
                e.flag = Integer.parseInt(p[3]);
                i = 4;
                break;
            default: // @decor NAME
                e.kind = K_DECOR;
                e.name = p[3];
                e.spr = QuestData.sprite(p[3]);
                i = 4;
                break;
        }
        ArrayList<String> alts = new ArrayList<>();
        for (; i < p.length; i++) {
            String o = p[i];
            if (o.startsWith("need=")) e.need = Integer.parseInt(o.substring(5));
            else if (o.startsWith("gone=")) e.gone = Integer.parseInt(o.substring(5));
            else if (o.startsWith("once=")) e.once = Integer.parseInt(o.substring(5));
            else if (o.startsWith("alt=")) alts.add(o.substring(4));
            else if (o.startsWith("flag=")) e.flag = Integer.parseInt(o.substring(5));
            else if (o.equals("time")) e.time = true;
            else if (o.equals("flat")) e.flat = true;
        }
        e.alt = alts.toArray(new String[0]);
        if (e.kind == K_EVENT && e.once < 0) e.once = -1;
        return e;
    }

    Ent blockEnt(int tx, int ty) {
        for (Ent e : ents) if (e.kind == K_BLOCK && e.tx == tx && e.ty == ty) return e;
        return null;
    }

    // ================================================================== starting
    void enter() {
        mode = M_TITLE;
        modeT = 0;
        titleSel = hasSave() ? 1 : 0;
        if (room == null) enterRoom(QuestData.FIRST_ROOM, 18, 9, false);
        g.audio.music(Music.Q_TITLE);
    }

    void newGame() {
        party = new Party();
        party.full();
        party.items[0] = 3;
        party.items[2] = 1;
        flags = new boolean[256];
        used.clear();
        abilities = 0;
        pieces = 0;
        stickers = 0;
        gRoom = null;
        goal = "";
        action = 0;
        frames = 0;
        scr = null;
        enterRoom(QuestData.FIRST_ROOM, 18, 9, false);
        mode = M_FIELD;
        runScript(QuestData.START_SCRIPT, -1);
    }

    // ================================================================== update
    void update(Input in) {
        t++;
        modeT++;
        frames++;
        if (noticeT > 0) noticeT--;
        for (int i = pops.size() - 1; i >= 0; i--) if (++pops.get(i).t > 50) pops.remove(i);
        if (fadeDir != 0) {
            fade += fadeDir * (fast ? 255 : timeFx ? 7 : 28);
            if (fade >= 255) {
                fade = 255;
                fadeDir = -1;
                if (pendRoom != null) {
                    String r = pendRoom;
                    pendRoom = null;
                    enterRoom(r, pendX, pendY, false);
                }
            } else if (fade <= 0) {
                fade = 0;
                fadeDir = 0;
                timeFx = false;
            }
            if (fadeDir > 0) return;
        }
        switch (mode) {
            case M_TITLE: updateTitle(in); break;
            case M_FIELD: updateField(in); break;
            case M_PAGE:
                if (modeT > (fast ? 1 : 30) && (fast || in.aP || in.bP || in.cP || !g.touch.taps.isEmpty())) {
                    Sfx.play(Sfx.SELECT);
                    page = null;
                    mode = M_FIELD;
                    modeT = 0;
                }
                break;
            case M_BATTLE_IN:
                if (modeT > (fast ? 1 : 34)) startRpg();
                break;
            case M_BATTLE: updateBattle(in); break;
            case M_RESULT:
                if (modeT > (fast ? 1 : 40) && (fast || in.aP || in.bP || !g.touch.taps.isEmpty())) {
                    Sfx.play(Sfx.SELECT);
                    nextLevelUp();
                }
                break;
            case M_LEVELUP: updateLevelUp(in); break;
            case M_MENU: updateMenu(in); break;
            case M_SHOP: updateShop(in); break;
            case M_SAVE: updateSave(in); break;
            case M_GAMEOVER: updateGameOver(in); break;
            default: updateEnding(in); break;
        }
    }

    void updateTitle(Input in) {
        int n = 3;
        if (in.upP) titleSel = (titleSel + n - 1) % n;
        if (in.downP) titleSel = (titleSel + 1) % n;
        if (in.upP || in.downP) Sfx.play(Sfx.SELECT);
        int pick = -1;
        if (modeT > 15 && (in.aP || in.cP)) pick = titleSel;
        if (in.backP || in.bP) pick = 2;
        for (float[] tp : g.touch.taps)
            for (int k = 0; k < n; k++) if (in(titleBtn(k), tp[0], tp[1])) pick = k;
        if (pick < 0) return;
        if (pick == 1 && !hasSave()) {
            Sfx.play(Sfx.EMPTY);
            return;
        }
        Sfx.play(Sfx.CONFIRM);
        if (pick == 0) newGame();
        else if (pick == 1) {
            if (load(g.save.quest)) mode = M_FIELD;
        } else g.go(Game.TITLE, 0);
    }

    int[] titleBtn(int k) {
        return new int[]{g.W / 2 - 115, 112 + k * 26, 230, 20};
    }

    static boolean in(int[] r, float x, float y) {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }

    boolean busy() {
        return scr != null || talking || fadeDir != 0;
    }

    void updateField(Input in) {
        // a dialogue first
        if (talking) {
            boolean next = in.aP || in.bP || in.cP || !g.touch.taps.isEmpty() || fast;
            String all = joinLines();
            if (talkChars < all.length()) {
                talkChars += 2;
                if (next && modeT > 2) talkChars = all.length();
            } else if (next) {
                talking = false;
                Sfx.play(Sfx.SELECT);
            }
            updateActors();
            return;
        }
        if (scr != null) {
            stepScript();
            updateActors();
            if (room.giant) updateGiant(null, true);
            else updateWalkers(null, true);
            updateCam();
            return;
        }
        if (in.pauseP || in.backP) {
            mode = M_MENU;
            modeT = 0;
            menuTab = 0;
            menuSel = 0;
            Sfx.play(Sfx.PAUSE);
            return;
        }
        // the field action: S changes it, C uses it
        int[] acts = actions();
        boolean tapAct = false;
        for (float[] tp : g.touch.taps) if (acts.length > 0 && tp[0] < 110 && tp[1] < 30) tapAct = true;
        int ai = indexOf(acts, action);
        if (acts.length > 0 && ai < 0) action = acts[ai = 0];
        if ((in.sP || tapAct) && acts.length > 1) {
            action = acts[(ai + 1) % acts.length];
            Sfx.play(Sfx.SELECT);
        }
        if (room.giant && room.inside != null) { // S: back inside Andrea
            boolean tapIn = false;
            for (float[] tp : g.touch.taps) if (tp[0] < 118 && tp[1] < 30) tapIn = true;
            if (in.sP || tapIn) {
                Sfx.play(Sfx.SELECT);
                go(room.inside, room.insideX, room.insideY);
                return;
            }
        }
        if (room.giant) updateGiant(in, false);
        else updateWalkers(in, false);
        updateEnts();
        updateDrops();
        updateCam();
        checkExitsAndEvents();
    }

    int[] actions() {
        if (room.giant) return new int[0];
        if (split) return new int[]{A_KHAMMER, A_JOIN};
        int n = 0;
        int[] o = new int[4];
        for (int k = 0; k < 3; k++) if ((abilities & (1 << k)) != 0) o[n++] = k;
        if (kidsHere()) o[n++] = A_KIDS;
        int[] r = new int[n];
        System.arraycopy(o, 0, r, 0, n);
        return r;
    }

    static int indexOf(int[] a, int v) {
        for (int i = 0; i < a.length; i++) if (a[i] == v) return i;
        return -1;
    }

    // ------------------------------------------------------------------ walking and jumping
    static final float[][] DIRV = {{0, 1}, {0, -1}, {-1, 0}, {1, 0}};

    boolean blockedAt(float x, float y, float z, boolean superJ) {
        float hw = room.giant ? 11 : 5, top = room.giant ? 7 : 3;
        float[][] c = {{x - hw, y - top}, {x + hw, y - top}, {x - hw, y + 2}, {x + hw, y + 2}, {x, y - top}, {x, y + 2}};
        for (float[] p : c) {
            int tx = (int) Math.floor(p[0] / 16), ty = (int) Math.floor(p[1] / 16);
            char ch = at(tx, ty);
            if (ch == 'u') { // a little tunnel: only the little ones get through
                if (split) continue;
                return true;
            }
            if (room.giant && (ch == '_' || ch == 'F' || ch == 'b')) continue; // Andrea Gigante steps over
            if (ch == '_') {
                if (z <= 4) return true;
                continue;
            }
            if (ch == 'F') {
                if (z < 14) return true;
                continue;
            }
            if (QuestArt.solid(ch)) return true;
        }
        for (Ent e : ents) {
            if (!e.solidEnt()) continue;
            float ew = e.kind == K_NPC || e.kind == K_SHOP ? 6 : 7;
            if (Math.abs(x - e.x) < ew + hw && y > e.y - 7 && y < e.y + 5) return true;
        }
        return false;
    }

    void moveWalker(Walker w, float dx, float dy) {
        if (dx != 0 && !blockedAt(w.x + dx, w.y, w.z, w.superJ)) w.x += dx;
        if (dy != 0 && !blockedAt(w.x, w.y + dy, w.z, w.superJ)) w.y += dy;
    }

    void jump(Walker w, float v) {
        if (w.air || w.fall > 0) return;
        w.air = true;
        w.vz = v;
        Sfx.play(Sfx.JUMP);
    }

    void physics(Walker w, float grav) {
        if (!w.air) return;
        float before = w.vz;
        w.z += w.vz;
        w.vz -= grav;
        if (before > 0 && w.vz <= 0) apex(w);
        if (w.z <= 0) {
            w.z = 0;
            w.vz = 0;
            w.air = false;
            if (w.superJ) {
                w.superJ = false;
                Sfx.play(Sfx.THUD);
            }
        }
    }

    char under(Walker w) {
        return at((int) Math.floor(w.x / 16), (int) Math.floor((w.y - 1) / 16));
    }

    /** a jump at its top: a block over the head is hit */
    void apex(Walker w) {
        int tx = (int) Math.floor(w.x / 16), ty = (int) Math.floor((w.y - 1) / 16);
        char c = raw(tx, ty);
        if (c != '?' && c != '!' && c != 'N') return;
        if (c == '!' && w.z < 34) return;
        String key = room.id + ":" + tx + ":" + ty;
        bump.put(key, 8);
        if (c == 'N') {
            Sfx.play(Sfx.CONFIRM);
            mode = M_SAVE;
            modeT = 0;
            saveSel = 0;
            return;
        }
        if (used.contains(key)) {
            Sfx.play(Sfx.BUMP);
            return;
        }
        used.add(key);
        Ent b = blockEnt(tx, ty);
        give(b != null ? b.content : c == '!' ? "coins:8" : "coins:" + (1 + Math.abs(Theme.hash(tx, ty, 5)) % 3), tx * 16 + 8, ty * 16 - 24);
    }

    /** gives what's in a block or chest: coins:N item:K:N gear:G ability:A */
    void give(String what, float x, float y) {
        String[] p = what.split(":");
        Pop pop = new Pop();
        pop.x = x;
        pop.y = y;
        pop.col = 0xFFFFE070;
        switch (p[0]) {
            case "coins": {
                int n = Integer.parseInt(p[1]);
                party.coins += n;
                pop.s = "+" + n;
                pop.icon = QuestArt.coin0;
                Sfx.play(Sfx.COIN);
                break;
            }
            case "sticker":
                stickers++;
                pop.s = "FIGURINA " + stickers + "/6";
                pop.icon = QuestArt.sticker;
                say(null, "UNA FIGURINA DEL PICCOLO FRANCESCO! (" + stickers + " SU 6)" + (stickers >= 6 ? "\nCI SONO TUTTE: PORTALE AL PICCOLO FRANCESCO, AL LIDO DEL 2012!" : ""));
                if (stickers >= 6) setFlag(QuestData.F_STICKERS, true);
                Sfx.play(Sfx.GEM);
                break;
            case "crystal":
                pieces++;
                pop.s = "CRISTALLO " + pieces + "/5";
                pop.icon = QuestArt.crystal;
                say(null, "UN CRISTALLO DEL TEMPO! (" + pieces + " SU 5)\n" + (pieces >= 5 ? "TUTTI E CINQUE! NEL LABORATORIO DI GARBO SI APRIRÀ UN VARCO SEGRETO..."
                        : "VIBRA... COME SE VOLESSE APRIRE UN VARCO."));
                if (pieces >= 5) setFlag(QuestData.F_CRYSTALS, true);
                Sfx.play(Sfx.GEM);
                break;
            case "item": {
                int k = Integer.parseInt(p[1]), n = p.length > 2 ? Integer.parseInt(p[2]) : 1;
                party.items[k] += n;
                pop.s = Rpg.ITEM_NAME[k] + (n > 1 ? " X" + n : "");
                pop.icon = RpgArt.items[k];
                say(null, "HAI TROVATO: " + Rpg.ITEM_NAME[k] + (n > 1 ? " X" + n : "") + "!\n" + Rpg.ITEM_DESC[k]);
                Sfx.play(Sfx.LIFE);
                break;
            }
            case "gear": {
                int k = Integer.parseInt(p[1]);
                party.owned[k] = true;
                pop.s = QuestData.GEAR_NAME[k];
                say(null, "HAI TROVATO: " + QuestData.GEAR_NAME[k] + "!\n" + QuestData.gearDesc(k) + ". INDOSSALO DAL MENU (PAUSA).");
                Sfx.play(Sfx.LIFE);
                break;
            }
            default: {
                int a = Integer.parseInt(p[1]);
                learn(a);
                pop.s = ACT_NAME[a];
                break;
            }
        }
        pops.add(pop);
    }

    void learn(int a) {
        abilities |= 1 << a;
        action = a;
        Sfx.play(Sfx.POWER);
        String[] how = {"C: MATTIA TIRA UNA MARTELLATA. ROMPE I MASSI CREPATI, AZIONA LE LEVE\nE COLPISCE I NEMICI PRIMA DELLA BATTAGLIA.",
                "C: GIUSEPPE SALE SULLE SPALLE DI MATTIA E... SALTONE! SUPERA I FOSSI\nLARGHI E GLI STECCATI, E ARRIVA AI BLOCCHI VIOLA PIÙ ALTI.",
                "C: GIUSEPPE ACCENDE IL PHON DEL PROF. GARBO: L'ARIA CALDA SCIOGLIE\nIL GHIACCIO, SPAZZA VIA LA NEBBIA E STORDISCE I BRUMANTI."};
        say(null, "NUOVA AZIONE: " + ACT_NAME[a] + "!\n" + how[a] + "\nS (O IL RIQUADRO IN ALTO) CAMBIA AZIONE.");
    }

    void updateWalkers(Input in, boolean scripted) {
        Walker L = lead, P = part;
        // falling into a stream or a hole: back to the last safe place
        for (Walker w : new Walker[]{L, P}) {
            if (w.fall > 0) {
                if (++w.fall > 26) {
                    w.fall = 0;
                    w.x = w.sx;
                    w.y = w.sy;
                    if (w == L) {
                        P.x = L.x;
                        P.y = L.y;
                        trN = 0;
                    }
                }
                continue;
            }
            if (!w.air && under(w) == '_' && superT < 0) {
                w.fall = 1;
                Sfx.play(Sfx.SKID);
            }
            if (!w.air && under(w) != '_') {
                w.sx = w.x;
                w.sy = w.y;
            }
        }
        float ax = 0, ay = 0;
        if (!scripted && in != null) {
            ax = in.ax;
            ay = in.ay;
            float m = (float) Math.sqrt(ax * ax + ay * ay);
            if (m < 0.25f) ax = ay = 0;
            else {
                ax /= Math.max(1, m);
                ay /= Math.max(1, m);
            }
        }
        // the actions
        if (!scripted && in != null && L.fall == 0) {
            boolean talked = false;
            if (in.aP && !L.air) talked = interact();
            if (in.aP && !talked && superT < 0) jump(L, JUMP_V);
            if (in.bP && superT < 0) jump(P, JUMP_V);
            if (in.cP) useAction();
        }
        // the big jump: Giuseppe climbs on Mattia, then up
        if (superT >= 0) {
            superT++;
            if (superT < 12) {
                P.x += (L.x - P.x) * 0.35f;
                P.y += (L.y - P.y) * 0.35f;
                P.z = superT * 2;
                ax = ay = 0;
            } else if (superT == 12) {
                L.air = true;
                L.vz = SUPER_V;
                L.superJ = true;
                Sfx.play(Sfx.JUMP2);
            }
            if (superT > 12) {
                P.x = L.x;
                P.y = L.y - 1;
                P.z = L.z + 22;
                if (!L.air) { // down: Giuseppe gets off behind
                    superT = -1;
                    P.z = 0;
                    P.air = false;
                    float[] d = DIRV[L.dir];
                    P.x = L.x - d[0] * 12;
                    P.y = L.y - d[1] * 12;
                    if (blockedAt(P.x, P.y, 0, false)) {
                        P.x = L.x;
                        P.y = L.y;
                    }
                    trN = 0;
                }
            }
        }
        // Mattia
        float sp = L.superJ ? 2.0f : SPEED;
        float dx = ax * sp, dy = ay * sp;
        if (stuck && superT < 0) { // Giuseppe can't follow: Mattia can't go much farther
            float d0 = dist(L.x, L.y, P.x, P.y), d1 = dist(L.x + dx, L.y + dy, P.x, P.y);
            if (d0 > 44 && d1 > d0) dx = dy = 0;
        }
        L.moving = (dx != 0 || dy != 0) && L.fall == 0;
        if (L.moving) {
            if (Math.abs(ax) > Math.abs(ay) + 0.15f) L.dir = ax < 0 ? 2 : 3;
            else L.dir = ay < 0 ? 1 : 0;
            float ox = L.x, oy = L.y;
            moveWalker(L, dx, dy);
            if (L.x != ox || L.y != oy) push(L.x, L.y);
        }
        physics(L, L.superJ ? SUPER_G : JUMP_G);
        // Giuseppe follows the path
        if (superT < 0 && P.fall == 0) follow();
        else if (superT < 0) P.moving = false;
        if (superT < 0) physics(P, JUMP_G);
        L.anim++;
        P.anim++;
        if (split) {
            splitT++;
            float d = Math.min(dist(L.x, L.y, bigL.x, bigL.y), dist(L.x, L.y, bigP.x, bigP.y));
            if (d > 34) splitAway = true;
            if (splitAway && d < 13 && !L.air && !scripted) join(false);
        }
    }

    static void copyW(Walker from, Walker to) {
        to.x = from.x;
        to.y = from.y;
        to.z = 0;
        to.vz = 0;
        to.dir = from.dir;
        to.air = false;
        to.moving = false;
        to.fall = 0;
        to.sx = from.x;
        to.sy = from.y;
    }

    /** the little Mattia and Giuseppe get off the big ones' backs and go on alone */
    void splitKids() {
        if (lead.air || part.air || superT >= 0 || lead.fall > 0 || part.fall > 0) return;
        copyW(lead, bigL);
        copyW(part, bigP);
        split = true;
        splitAway = false;
        splitT = 0;
        float[] d = DIRV[lead.dir];
        float nx = lead.x + d[0] * 14, ny = lead.y + d[1] * 14;
        if (!blockedAt(nx, ny, 0, false)) {
            lead.x = nx;
            lead.y = ny;
        }
        part.x = lead.x;
        part.y = lead.y;
        lead.air = true;
        lead.vz = 2.2f;
        trN = 0;
        action = A_KHAMMER;
        Sfx.play(Sfx.JUMP);
        notice = "I PICCOLI VANNO DA SOLI! S: RIUNITEVI";
        noticeT = 150;
    }

    /** back on the big ones' backs: walking to them, or with the action (a puff, and they're there) */
    void join(boolean puff) {
        if (!split) return;
        if (puff) {
            puffAt(lead.x, lead.y - 10, null);
            puffAt(part.x, part.y - 10, null);
        }
        copyW(bigL, lead);
        copyW(bigP, part);
        split = false;
        trN = 0;
        swingT = 99;
        action = A_KIDS;
        Sfx.play(Sfx.COIN);
        puffAt(lead.x, lead.y - 40, "INSIEME!");
    }

    /** Andrea Gigante: he walks (slow, the ground shakes), A punches, B breathes fire; no jumps, no follower */
    void updateGiant(Input in, boolean scripted) {
        Walker L = lead;
        float ax = 0, ay = 0;
        if (!scripted && in != null) {
            ax = in.ax;
            ay = in.ay;
            float m = (float) Math.sqrt(ax * ax + ay * ay);
            if (m < 0.25f) ax = ay = 0;
            else {
                ax /= Math.max(1, m);
                ay /= Math.max(1, m);
            }
            if (in.aP && !interact()) {
                if (!flags[QuestData.F_G_PUNCH]) giantCant("ANDREA NON RIESCE ANCORA A MUOVERE LE BRACCIA...");
                else if (swingT >= 22) {
                    swingT = 0;
                    Sfx.play(Sfx.SPIN);
                }
            }
            if (in.bP) {
                if (!flags[QuestData.F_G_FIRE]) giantCant("ANDREA NON HA ANCORA IL FUOCO DEL TOTEM...");
                else if (waterCd == 0) {
                    waterCd = 7;
                    float[] d = DIRV[L.dir];
                    drops.add(new float[]{L.x + d[0] * 18, L.y - 4 + d[1] * 10, d[0] * 3.6f, d[1] * 3.6f, 0, 1});
                    Sfx.play(Sfx.CANNON);
                }
            }
            if (!flags[QuestData.F_G_WALK] && (ax != 0 || ay != 0)) {
                ax = ay = 0;
                giantCant("ANDREA È CONFUSO: NON SA DOVE ANDARE...");
            }
        }
        L.moving = (ax != 0 || ay != 0) && swingT > 12;
        if (L.moving) {
            if (Math.abs(ax) > Math.abs(ay) + 0.15f) L.dir = ax < 0 ? 2 : 3;
            else L.dir = ay < 0 ? 1 : 0;
            moveWalker(L, ax * 1.25f, ay * 1.25f);
            if (L.anim % 24 == 0) {
                Sfx.play(Sfx.THUD);
                shakeT = Math.max(shakeT, 3);
            }
        }
        part.x = L.x;
        part.y = L.y;
        part.dir = L.dir;
        L.anim++;
    }

    void giantCant(String why) {
        if (noticeT > 40) return;
        notice = why;
        noticeT = 90;
        Sfx.play(Sfx.EMPTY);
    }

    static float dist(float x0, float y0, float x1, float y1) {
        float dx = x1 - x0, dy = y1 - y0;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    void push(float x, float y) {
        if (trN > 0) {
            int i = (trN - 1) % trX.length;
            if (dist(trX[i], trY[i], x, y) < 1.2f) return;
        }
        trX[trN % trX.length] = x;
        trY[trN % trX.length] = y;
        trN++;
    }

    void follow() {
        Walker L = lead, P = part;
        // the point 18 pixels behind Mattia, along his path
        float tx = P.x, ty = P.y;
        float acc = 0, px = L.x, py = L.y;
        int n = Math.min(trN, trX.length);
        boolean found = false;
        for (int k = 1; k <= n; k++) {
            int i = (trN - k) % trX.length;
            acc += dist(px, py, trX[i], trY[i]);
            px = trX[i];
            py = trY[i];
            if (acc >= 18) {
                tx = px;
                ty = py;
                found = true;
                break;
            }
        }
        if (!found) {
            P.moving = false;
            stuck = false;
            return;
        }
        float d = dist(P.x, P.y, tx, ty);
        if (d > 90) { // far behind (a jump down, a new room): just come
            P.x = tx;
            P.y = ty;
            return;
        }
        float sp = Math.min(d, P.air ? 2.6f : 2.2f);
        if (d < 0.5f) {
            P.moving = false;
            stuck = false;
            return;
        }
        float nx = P.x + (tx - P.x) / d * sp, ny = P.y + (ty - P.y) / d * sp;
        char c = at((int) Math.floor(nx / 16), (int) Math.floor((ny - 1) / 16));
        if ((c == '_' || c == 'F') && P.z <= (c == 'F' ? 13 : 4)) {
            stuck = true;
            stuckT++;
            P.moving = false;
            return;
        }
        stuck = false;
        stuckT = 0;
        if (Math.abs(tx - P.x) > Math.abs(ty - P.y)) P.dir = tx < P.x ? 2 : 3;
        else P.dir = ty < P.y ? 1 : 0;
        P.x = nx;
        P.y = ny;
        P.moving = true;
    }

    boolean interact() {
        float[] d = DIRV[lead.dir];
        float reach = room.giant ? 24 : 14;
        float px = lead.x + d[0] * reach, py = lead.y - 4 + d[1] * reach;
        for (Ent e : ents) {
            if (!e.on()) continue;
            if (e.kind != K_NPC && e.kind != K_SHOP && e.kind != K_SIGN && e.kind != K_CHEST) continue;
            if (Math.abs(px - e.x) > reach || Math.abs(py - (e.y - 4)) > reach) continue;
            if (e.kind == K_CHEST) {
                if (used.contains(e.key)) return false;
                used.add(e.key);
                Sfx.play(Sfx.CONFIRM);
                give(e.content, e.x, e.y - 20);
                return true;
            }
            if (e.kind == K_NPC || e.kind == K_SHOP) { // they turn to you
                e.dir = lead.dir == 0 ? 1 : lead.dir == 1 ? 0 : lead.dir == 2 ? 3 : 2;
            }
            String s = e.script;
            for (String a : e.alt) {
                int c = a.indexOf(':');
                if (flags[Integer.parseInt(a.substring(0, c))]) s = a.substring(c + 1);
            }
            Sfx.play(Sfx.SELECT);
            runScript(s, -1);
            if (e.kind == K_SHOP) shopId = e.key;
            return true;
        }
        int tx = (int) Math.floor(px / 16), ty = (int) Math.floor(py / 16);
        if (raw(tx, ty) == 'h') { // a fountain: all well again
            party.full();
            Sfx.play(Sfx.LIFE);
            say(null, "UN SORSO D'ACQUA FRESCA DELLA FONTANA...\nPV E PA AL MASSIMO!");
            return true;
        }
        return false;
    }

    void useAction() {
        if (indexOf(actions(), action) < 0) return;
        switch (action) {
            case A_HAMMER:
            case A_KHAMMER:
                if (lead.air || swingT < 18) return;
                swingT = 0;
                Sfx.play(Sfx.SPIN);
                break;
            case A_SUPER:
                if (lead.air || part.air || superT >= 0 || stuck) return;
                superT = 0;
                Sfx.play(Sfx.SELECT);
                break;
            case A_BLOW: { // Garbo's hairdryer: a puff of hot air (melts the ice, blows the fog away)
                if (waterCd > 0 || part.air) return;
                waterCd = 9;
                float[] d = DIRV[lead.dir];
                drops.add(new float[]{part.x + d[0] * 6, part.y - 12 + d[1] * 4, d[0] * 3.3f, d[1] * 3.3f, 0, 0});
                Sfx.play(Sfx.SHOOT);
                break;
            }
            case A_KIDS: splitKids(); break;
            default: join(true); break;
        }
    }

    void updateDrops() {
        if (waterCd > 0) waterCd--;
        if (swingT < 99) {
            swingT++;
            if (swingT == 7) hammerHit();
        }
        for (int i = drops.size() - 1; i >= 0; i--) {
            float[] d = drops.get(i);
            boolean fire = d[5] > 0;
            d[0] += d[2];
            d[1] += d[3];
            d[4] += Math.abs(d[2]) + Math.abs(d[3]);
            int tx = (int) Math.floor(d[0] / 16), ty = (int) Math.floor((d[1] + (fire ? 4 : 12)) / 16);
            char c = at(tx, ty);
            boolean stop = d[4] > (fire ? 130 : 100);
            if (c == 'i' || c == 'n') { // ice melts, fog goes away
                used.add(room.id + ":" + tx + ":" + ty);
                puffAt(tx * 16 + 8, ty * 16 + 6, c == 'i' ? "SSSH!" : "FIUUU!");
                Sfx.play(c == 'i' ? Sfx.THUD : Sfx.SPIN);
                stop = true;
            } else if (QuestArt.solid(c) && c != '~' && c != 'F' && c != 'R' && c != 'b' && c != 'r' && c != 'u') stop = true;
            for (Ent e : ents) {
                if (!e.on()) continue;
                if (e.kind == K_TARGET && dist(d[0], d[1] + 8, e.x, e.y - 8) < (fire ? 16 : 10) && !flags[e.flag]) {
                    setFlag(e.flag, true);
                    Sfx.play(Sfx.CHECK);
                    puffAt(e.x, e.y - 12, "SCIOLTO!");
                    stop = true;
                }
                if (e.kind == K_FOE && dist(d[0], d[1] + 12, e.x, e.y) < (fire ? 24 : 12)) {
                    e.stun = 240;
                    Sfx.play(Sfx.HIT);
                    stop = true;
                }
            }
            if (stop) drops.remove(i);
        }
    }

    void hammerHit() {
        float[] d = DIRV[lead.dir];
        float reach = room.giant ? 24 : 14;
        float px = lead.x + d[0] * reach, py = lead.y - 3 + d[1] * (room.giant ? 18 : 12);
        int tx = (int) Math.floor(px / 16), ty = (int) Math.floor(py / 16);
        if (room.giant) { // Andrea Gigante's fist: the boulders, big and small, all around the blow
            boolean broke = false;
            for (int yy = (int) Math.floor((py - 10) / 16); yy <= (int) Math.floor((py + 10) / 16); yy++)
                for (int xx = (int) Math.floor((px - 10) / 16); xx <= (int) Math.floor((px + 10) / 16); xx++) {
                    char c = at(xx, yy);
                    if (c == 'r' || c == 'R') {
                        used.add(room.id + ":" + xx + ":" + yy);
                        puffAt(xx * 16 + 8, yy * 16 + 8, null);
                        broke = true;
                    }
                }
            if (broke) {
                Sfx.play(Sfx.BREAK);
                shakeT = 8;
                return;
            }
        } else if (at(tx, ty) == 'r') {
            if (split) { // the toy hammer: TOC
                puffAt(tx * 16 + 8, ty * 16 + 4, "TOC!");
                Sfx.play(Sfx.BUMP);
                notice = "TROPPO DURO PER UN MARTELLO GIOCATTOLO!";
                noticeT = 90;
                return;
            }
            used.add(room.id + ":" + tx + ":" + ty);
            puffAt(tx * 16 + 8, ty * 16 + 8, null);
            Sfx.play(Sfx.BREAK);
            g.touch.cancelAll();
            return;
        }
        for (Ent e : ents) {
            if (!e.on()) continue;
            if (e.kind == K_LEVER && Math.abs(px - e.x) < 12 && Math.abs(py - (e.y - 4)) < 12 && !flags[e.flag]) {
                setFlag(e.flag, true);
                Sfx.play(Sfx.CHECK);
                puffAt(e.x, e.y - 14, "CLAC!");
                return;
            }
            if (e.kind == K_FOE && dist(px, py + 3, e.x, e.y) < (room.giant ? 26 : 15)) {
                Sfx.play(Sfx.KICK);
                battle(e, e.grp, 2);
                return;
            }
        }
        Sfx.play(Sfx.BUMP);
    }

    void puffAt(float x, float y, String txt) {
        Pop p = new Pop();
        p.x = x;
        p.y = y;
        p.s = txt;
        p.col = 0xFFFFFFFF;
        p.icon = Art.puff[0];
        pops.add(p);
    }

    // ------------------------------------------------------------------ enemies on the map
    void updateEnts() {
        if (graceT > 0) graceT--;
        for (Ent e : ents) {
            if (!e.on()) continue;
            e.anim++;
            if (e.kind != K_FOE) continue;
            if (e.stun > 0) {
                e.stun--;
                continue;
            }
            float d = dist(e.x, e.y, lead.x, lead.y);
            float tx, ty, sp;
            if (d < 70 && !busy() && graceT == 0) { // it comes for you
                tx = lead.x;
                ty = lead.y;
                sp = 1.05f;
            } else {
                if (--e.wait <= 0) {
                    e.wait = 40 + (Theme.hash(e.tx, e.anim, 3) & 63);
                    int k = Theme.hash(e.tx, e.ty, e.anim) & 7;
                    e.vx = k < 6 ? (float) Math.cos(k) * 12 : 0;
                    e.vy = k < 6 ? (float) Math.sin(k) * 12 : 0;
                }
                tx = e.hx + e.vx;
                ty = e.hy + e.vy;
                sp = 0.45f;
            }
            float dd = dist(e.x, e.y, tx, ty);
            if (dd > 1) {
                float nx = e.x + (tx - e.x) / dd * sp, ny = e.y + (ty - e.y) / dd * sp;
                if (e.fly || !foeBlocked(nx, e.y)) e.x = nx;
                if (e.fly || !foeBlocked(e.x, ny)) e.y = ny;
                e.dir = tx < e.x ? 2 : 3;
            }
            // touching the heroes
            if (graceT > 0) continue;
            for (Walker w : new Walker[]{lead, part}) {
                if (w.fall > 0 || dist(e.x, e.y, w.x, w.y) > (room.giant ? 22 : 12)) continue;
                if (w == lead && lead.air && lead.vz < 0 && lead.z < 14) {
                    lead.vz = 2.5f;
                    Sfx.play(Sfx.STOMP);
                    battle(e, e.grp, 1);
                } else if (w.z < 10) battle(e, e.grp, e.stun > 0 ? 3 : 0);
                return;
            }
        }
    }

    boolean foeBlocked(float x, float y) {
        int tx = (int) Math.floor(x / 16), ty = (int) Math.floor((y - 1) / 16);
        char c = at(tx, ty);
        return c == '_' || QuestArt.solid(c);
    }

    void updateCam() {
        float tx = camFree ? camTX : lead.x - g.W / 2f, ty = camFree ? camTY : lead.y - 10 - g.H / 2f;
        tx = Math.max(0, Math.min(rw * 16 - g.W, tx));
        ty = Math.max(0, Math.min(rh * 16 - g.H, ty));
        if (rw * 16 < g.W) tx = (rw * 16 - g.W) / 2f;
        if (rh * 16 < g.H) ty = (rh * 16 - g.H) / 2f;
        camX += (tx - camX) * 0.2f;
        camY += (ty - camY) * 0.2f;
    }

    void snapCam() {
        camX = Math.max(0, Math.min(rw * 16 - g.W, lead.x - g.W / 2f));
        camY = Math.max(0, Math.min(rh * 16 - g.H, lead.y - 10 - g.H / 2f));
        if (rw * 16 < g.W) camX = (rw * 16 - g.W) / 2f;
        if (rh * 16 < g.H) camY = (rh * 16 - g.H) / 2f;
    }

    void checkExitsAndEvents() {
        if (busy()) return;
        int tx = (int) Math.floor(lead.x / 16), ty = (int) Math.floor((lead.y - 1) / 16);
        for (Ent e : ents) {
            if (!e.on()) continue;
            boolean inside = tx >= e.tx && tx < e.tx + e.w && ty >= e.ty && ty < e.ty + e.h;
            if (!inside) continue;
            if (e.kind == K_EXIT && !lead.air) {
                if (split) {
                    if (noticeT < 40) {
                        notice = "I PICCOLI NON VANNO VIA SENZA I GRANDI! S: RIUNITEVI";
                        noticeT = 100;
                    }
                    return;
                }
                if (e.time) {
                    timeFx = true;
                    timeYear = QuestData.room(e.room2).era;
                    Sfx.play(Sfx.POWER);
                }
                go(e.room2, e.ax, e.ay);
                return;
            }
            if (e.kind == K_EVENT && (e.once < 0 || !flags[e.once])) {
                runScript(e.script, e.once);
                return;
            }
        }
    }

    void go(String r, int x, int y) {
        pendRoom = r;
        pendX = x;
        pendY = y;
        fadeDir = 1;
        Sfx.play(Sfx.SELECT);
    }

    // ================================================================== scripts
    void runScript(String id, int once) {
        String[] s = QuestData.script(id);
        if (s == null) return;
        scr = s;
        pc = 0;
        waitT = 0;
        onceFlag = once;
        if (once >= 0) setFlag(once, true);
    }

    String joinLines() {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < talkLines.size(); i++) {
            if (i > 0) b.append('\n');
            b.append(talkLines.get(i));
        }
        return b.toString();
    }

    void say(String who, String text) {
        talkWho = who;
        talkLines.clear();
        for (String l : text.split("\n")) for (String w : Rpg.wrap(l, g.W - 64)) talkLines.add(w);
        talkChars = 0;
        talking = true;
        modeT = 0;
    }

    Actor actor(String name) {
        Actor a = actors.get(name);
        if (a == null) {
            a = new Actor();
            actors.put(name, a);
        }
        return a;
    }

    void stepScript() {
        for (int guard = 0; guard < 50 && scr != null; guard++) {
            if (talking || mode != M_FIELD || fadeDir != 0) return;
            if (waitT > 0) {
                waitT--;
                return;
            }
            // a movement going on
            for (Actor a : actors.values()) if (a.moving) return;
            if (heroTarget != null) {
                Walker w = heroTarget;
                float d = dist(w.x, w.y, heroTX, heroTY);
                if (d > 1.6f) {
                    w.x += (heroTX - w.x) / d * 1.6f;
                    w.y += (heroTY - w.y) / d * 1.6f;
                    w.moving = true;
                    if (Math.abs(heroTX - w.x) > Math.abs(heroTY - w.y)) w.dir = heroTX < w.x ? 2 : 3;
                    else w.dir = heroTY < w.y ? 1 : 0;
                    if (w == lead) push(w.x, w.y);
                    return;
                }
                w.x = heroTX;
                w.y = heroTY;
                w.moving = false;
                heroTarget = null;
            }
            if (pc >= scr.length) {
                scr = null;
                lead.moving = part.moving = false;
                return;
            }
            String line = scr[pc++];
            exec(line);
        }
    }

    Walker heroTarget;
    float heroTX, heroTY;

    void exec(String line) {
        String[] p = line.split(" ");
        String rest = line.indexOf(' ') > 0 ? line.substring(line.indexOf(' ') + 1) : "";
        switch (p[0]) {
            case "say": {
                String who = p[1], text = rest.substring(rest.indexOf(' ') + 1);
                say(who, text.replace("|", "\n"));
                break;
            }
            case "note": say(null, rest.replace("|", "\n")); break;
            case "goal":
                goal = rest;
                goalT = 240;
                break;
            case "page":
                page = rest.split("\\|");
                mode = M_PAGE;
                modeT = 0;
                break;
            case "wait": waitT = fast ? 0 : Integer.parseInt(p[1]); break;
            case "flag": setFlag(Integer.parseInt(p[1]), true); break;
            case "unflag": setFlag(Integer.parseInt(p[1]), false); break;
            case "give": give(p[1], lead.x, lead.y - 30); break;
            case "learn": learn(Integer.parseInt(p[1])); break;
            case "heal": party.full(); break;
            case "battle": battle(null, QuestData.group(p[1]), 0); break;
            case "actor": {
                Actor a = actor(p[1]);
                a.spr = QuestData.sprite(p[2]);
                a.faceR = QuestData.facesRight(p[2]);
                a.x = a.tx = Integer.parseInt(p[3]) * 16 + 8;
                a.y = a.ty = Integer.parseInt(p[4]) * 16 + 12;
                a.z = p.length > 5 ? Integer.parseInt(p[5]) : 0;
                a.visible = true;
                a.moving = false;
                a.bob = p[2].equals("bip") || p[2].equals("foe:REGINA_BRUMA") || p[2].equals("foe:MAGO_SBADIGLIO") || p[2].equals("foe:NEBBIOLO");
                break;
            }
            case "move": {
                float x = Integer.parseInt(p[2]) * 16 + 8, y = Integer.parseInt(p[3]) * 16 + 12;
                float sp = p.length > 4 ? Float.parseFloat(p[4]) : 1.6f;
                if (p[1].equals("LEAD") || p[1].equals("PART")) {
                    heroTarget = p[1].equals("LEAD") ? lead : part;
                    heroTX = x;
                    heroTY = y;
                    if (fast) {
                        heroTarget.x = x;
                        heroTarget.y = y;
                        heroTarget = null;
                    }
                } else {
                    Actor a = actor(p[1]);
                    a.tx = x;
                    a.ty = y;
                    a.speed = sp;
                    a.moving = !fast;
                    if (fast) {
                        a.x = x;
                        a.y = y;
                    }
                }
                break;
            }
            case "hide": actor(p[1]).visible = false; break;
            case "face": {
                int d = "durl".indexOf(p[2].charAt(0));
                if (p[1].equals("LEAD")) lead.dir = d;
                else if (p[1].equals("PART")) part.dir = d;
                else actor(p[1]).dir = d;
                break;
            }
            case "emote": {
                Actor a = actor(p[1]);
                a.emote = p[2];
                a.emoteT = 50;
                break;
            }
            case "music": g.audio.music(p[1].equals("ROOM") ? room.music : QuestData.music(p[1])); break;
            case "sfx": Sfx.play(QuestData.sfx(p[1])); break;
            case "shake": shakeT = Integer.parseInt(p[1]); break;
            case "outside": // back to Andrea Gigante, where he was
                if (gRoom == null) break;
                for (Actor a : actors.values()) a.visible = false;
                enterRoom(gRoom, gX, gY, true);
                if (!fast) {
                    fade = 255;
                    fadeDir = -1;
                }
                break;
            case "timewarp": // a warp through time: the rings and the year
            case "warp": {
                if (p[0].equals("timewarp")) {
                    timeFx = true;
                    timeYear = QuestData.room(p[1]).era;
                    Sfx.play(Sfx.POWER);
                }
                for (Actor a : actors.values()) a.visible = false;
                enterRoom(p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]), false);
                if (!fast) {
                    fade = 255;
                    fadeDir = -1;
                }
                break;
            }
            case "cam":
                if (p[1].equals("LEAD")) camFree = false;
                else {
                    camFree = true;
                    camTX = Integer.parseInt(p[1]) * 16 + 8 - g.W / 2f;
                    camTY = Integer.parseInt(p[2]) * 16 + 8 - g.H / 2f;
                }
                break;
            case "shop":
                mode = M_SHOP;
                modeT = 0;
                shopSel = 0;
                shopId = p[1];
                break;
            case "save":
                mode = M_SAVE;
                modeT = 0;
                saveSel = 0;
                break;
            case "ending":
                flags[F_DONE] = true;
                mode = M_ENDING;
                modeT = 0;
                endingT = 0;
                g.audio.music(Music.ENDING);
                saveGame();
                break;
            default:
                break;
        }
    }

    int shakeT;

    void updateActors() {
        for (Actor a : actors.values()) {
            if (a.emoteT > 0) a.emoteT--;
            if (!a.moving) continue;
            float d = dist(a.x, a.y, a.tx, a.ty);
            if (d <= a.speed) {
                a.x = a.tx;
                a.y = a.ty;
                a.moving = false;
            } else {
                a.x += (a.tx - a.x) / d * a.speed;
                a.y += (a.ty - a.y) / d * a.speed;
                if (Math.abs(a.tx - a.x) > 2) a.dir = a.tx < a.x ? 2 : 3;
            }
        }
    }

    // ================================================================== battles
    void battle(Ent e, QuestData.Group grp, int first) {
        if (mode != M_FIELD || grp == null) return;
        join(false); // the little ones run back to the big ones
        battleEnt = e;
        battleGrp = grp;
        battleFirst = first;
        snapshot = party.copy();
        mode = M_BATTLE_IN;
        modeT = 0;
        Sfx.play(Sfx.SPINKILL);
        g.touch.cancelAll();
    }

    void startRpg() {
        Rpg.Config c = new Rpg.Config();
        c.team = new int[]{0, 1};
        c.foes = battleGrp.foes.clone();
        c.foeLevel = battleGrp.level;
        c.boss = battleGrp.boss;
        c.first = battleFirst;
        c.arena = room.arena;
        c.scene = room.theme;
        c.kids = kidsHere();
        c.giant = room.giant || battleGrp.giant;
        c.giantStats = giantStats();
        c.seed = frames * 7919 + battleGrp.foes[0];
        party.clamp();
        for (int h = 0; h < 2; h++) if (party.hp[h] <= 0) party.hp[h] = 1;
        rpg = new Rpg(g, c, party);
        mode = M_BATTLE;
        modeT = 0;
        g.audio.music(battleGrp.music);
    }

    void updateBattle(Input in) {
        rpg.update(in);
        if (rpg.exitChoice != 9) return;
        int out = rpg.outcome;
        battleExp = rpg.expGain;
        battleCoins = rpg.coinGain;
        if (!rpg.cfg.giant) for (Rpg.Unit u : rpg.heroes) {
            party.hp[u.slot] = u.ko ? 0 : u.hp;
            party.pa[u.slot] = u.pa;
        }
        rpg = null;
        if (out == 2) {
            mode = M_GAMEOVER;
            modeT = 0;
            overSel = 0;
            g.audio.music(Music.GAMEOVER);
            return;
        }
        for (int h = 0; h < 2; h++) if (party.hp[h] <= 0) party.hp[h] = 1; // back on their feet after the battle
        if (out == 3) { // ran away: some coins fall out of the pockets
            int lost = party.coins / 10;
            party.coins -= lost;
            if (battleEnt != null) battleEnt.stun = 200;
            mode = M_FIELD;
            modeT = 0;
            g.audio.music(room.music);
            if (lost > 0) say(null, "SIETE SCAPPATI... E VI SONO CADUTE " + lost + " MONETE.");
            return;
        }
        if (battleEnt != null) battleEnt.dead = true;
        expWon = battleExp;
        coinsWon = battleCoins;
        party.coins += coinsWon;
        itemWon = (Theme.hash((int) frames, 3, 1) & 7) == 0 ? (Theme.hash((int) frames, 4, 1) & 1) == 0 ? 0 : 2 : -1;
        if (itemWon >= 0) party.items[itemWon]++;
        lvlQueue.clear();
        for (int h = 0; h < 2; h++) {
            int before = party.lvl[h];
            party.exp[h] += expWon;
            while (party.lvl[h] < Rpg.MAX_LV && party.exp[h] >= Rpg.expFor(party.lvl[h] + 1)) party.lvl[h]++;
            for (int l = before + 1; l <= party.lvl[h]; l++) lvlQueue.add(h * 100 + l);
        }
        mode = M_RESULT;
        modeT = 0;
        g.audio.music(Music.Q_WIN);
    }

    int battleExp, battleCoins;

    /** Andrea Gigante grows with the party: PV, PA, POT, DIF, VEL */
    int[] giantStats() {
        int L = (party.lvl[0] + party.lvl[1]) / 2;
        return new int[]{80 + L * 10, 16 + L * 2, 7 + L * 3 / 2, 4 + L * 3 / 4, 5 + L / 2};
    }

    /** the level-ups, one at a time, each with its bonus */
    void nextLevelUp() {
        if (lvlQueue.isEmpty()) {
            graceT = 60;
            mode = M_FIELD;
            modeT = 0;
            g.audio.music(room.music);
            if (scr != null) g.audio.music(room.music);
            return;
        }
        mode = M_LEVELUP;
        modeT = 0;
        lvlStage = 0;
        lvlSel = 0;
        Sfx.play(Sfx.LIFE);
    }

    static final int[] BONUS_MUL = {2, 1, 1, 1, 1};

    void updateLevelUp(Input in) {
        int code = lvlQueue.get(0), h = code / 100;
        if (lvlStage == 0) { // the new stats
            if (modeT > (fast ? 1 : 30) && (fast || in.aP || in.bP || !g.touch.taps.isEmpty())) {
                lvlStage = 1;
                modeT = 0;
                Sfx.play(Sfx.SELECT);
            }
        } else if (lvlStage == 1) { // choose the bonus
            if (in.upP || in.leftP) lvlSel = (lvlSel + 4) % 5;
            if (in.downP || in.rightP) lvlSel = (lvlSel + 1) % 5;
            if (in.upP || in.downP || in.leftP || in.rightP) Sfx.play(Sfx.SELECT);
            boolean go = modeT > 6 && in.aP;
            for (float[] tp : g.touch.taps)
                for (int k = 0; k < 5; k++)
                    if (in(bonusBtn(k), tp[0], tp[1])) {
                        lvlSel = k;
                        go = true;
                    }
            if (fast) go = true;
            if (go) {
                bonusStat = lvlSel;
                lvlStage = 2;
                modeT = 0;
                rouletteT = 0;
                Sfx.play(Sfx.CONFIRM);
            }
        } else if (lvlStage == 2) { // the roulette: stop it
            rouletteT++;
            rouletteV = 1 + (rouletteT / 3) % 3;
            boolean stop = modeT > 10 && (in.aP || !g.touch.taps.isEmpty()) || fast || modeT > 240;
            if (stop) {
                int add = rouletteV * BONUS_MUL[bonusStat];
                party.bonus[h][bonusStat] += add;
                if (bonusStat == 0) party.hp[h] += add;
                if (bonusStat == 1) party.pa[h] += add;
                lvlStage = 3;
                modeT = 0;
                Sfx.play(Sfx.COIN);
            }
        } else if (modeT > (fast ? 1 : 30) && (fast || in.aP || in.bP || !g.touch.taps.isEmpty())) {
            // the new level also refills a bit
            party.hp[h] = Math.min(party.stat(h, 0), party.hp[h] + 5);
            party.pa[h] = Math.min(party.stat(h, 1), party.pa[h] + 2);
            lvlQueue.remove(0);
            nextLevelUp();
        }
    }

    int[] bonusBtn(int k) {
        return new int[]{g.W / 2 - 150 + k * 61, 132, 57, 26};
    }

    void updateGameOver(Input in) {
        if (modeT < (fast ? 1 : 60)) return;
        if (in.upP) overSel = (overSel + 2) % 3;
        if (in.downP) overSel = (overSel + 1) % 3;
        if (in.upP || in.downP) Sfx.play(Sfx.SELECT);
        int pick = in.aP ? overSel : -1;
        for (float[] tp : g.touch.taps)
            for (int k = 0; k < 3; k++) if (in(overBtn(k), tp[0], tp[1])) pick = k;
        if (pick < 0) return;
        Sfx.play(Sfx.CONFIRM);
        if (pick == 0) { // the same battle again, rested: PV and PA full
            party = snapshot.copy();
            party.full();
            mode = M_FIELD;
            battle(battleEnt, battleGrp, battleFirst);
        } else if (pick == 1 && hasSave()) {
            scr = null;
            talking = false;
            if (load(g.save.quest)) mode = M_FIELD;
        } else {
            scr = null;
            talking = false;
            room = null;
            enter();
        }
    }

    int[] overBtn(int k) {
        return new int[]{g.W / 2 - 90, 104 + k * 26, 180, 20};
    }

    // ================================================================== menus
    static final String[] TABS = {"SQUADRA", "OGGETTI", "VESTITI", "ESCI"};

    void updateMenu(Input in) {
        if (in.pauseP || in.backP || in.bP) {
            mode = M_FIELD;
            Sfx.play(Sfx.SELECT);
            return;
        }
        boolean tabTap = false;
        for (float[] tp : g.touch.taps)
            for (int k = 0; k < 4; k++)
                if (in(tabRect(k), tp[0], tp[1])) {
                    menuTab = k;
                    menuSel = 0;
                    tabTap = true;
                    Sfx.play(Sfx.SELECT);
                }
        if (in.leftP || in.rightP) {
            if (menuTab == 2 && menuSel < 2) menuHero = 1 - menuHero;
            else {
                menuTab = (menuTab + (in.leftP ? 3 : 1)) % 4;
                menuSel = 0;
            }
            Sfx.play(Sfx.SELECT);
        }
        if (tabTap) return;
        int n = menuTab == 1 ? Rpg.ITEM_NAME.length : menuTab == 2 ? 2 : menuTab == 3 ? 1 : 2;
        if (in.upP) menuSel = (menuSel + n - 1) % n;
        if (in.downP) menuSel = (menuSel + 1) % n;
        boolean go = in.aP;
        for (float[] tp : g.touch.taps)
            for (int k = 0; k < n; k++)
                if (in(menuRow(k), tp[0], tp[1])) {
                    if (menuSel == k) go = true;
                    menuSel = k;
                }
        if (menuTab == 0 || menuTab == 2)
            for (float[] tp : g.touch.taps)
                for (int h = 0; h < 2; h++)
                    if (in(heroTab(h), tp[0], tp[1])) {
                        menuHero = h;
                        Sfx.play(Sfx.SELECT);
                    }
        if (!go) return;
        if (menuTab == 1) useItemField(menuSel);
        else if (menuTab == 2) cycleGear(menuHero, menuSel);
        else if (menuTab == 3) {
            Sfx.play(Sfx.CONFIRM);
            scr = null;
            room = null;
            g.go(Game.TITLE, 0);
        }
    }

    int[] tabRect(int k) {
        int w = 90;
        return new int[]{g.W / 2 - 2 * w + k * w + 2, 6, w - 4, 16};
    }

    int[] menuRow(int k) {
        return new int[]{g.W / 2 - 170, 60 + k * 18, 340, 16};
    }

    int[] heroTab(int h) {
        return new int[]{g.W / 2 - 170 + h * 172, 28, 168, 26};
    }

    void useItemField(int k) {
        if (party.items[k] <= 0) {
            Sfx.play(Sfx.EMPTY);
            return;
        }
        int h = menuHero;
        boolean ok = false;
        switch (k) {
            case 0: case 1: case 6:
                if (party.hp[h] < party.stat(h, 0) || k == 6 && party.pa[h] < party.stat(h, 1)) {
                    if (k == 6) {
                        party.hp[h] = party.stat(h, 0);
                        party.pa[h] = party.stat(h, 1);
                    } else party.hp[h] += k == 0 ? 20 : 45;
                    ok = true;
                }
                break;
            case 2: case 3:
                if (party.pa[h] < party.stat(h, 1)) {
                    party.pa[h] += k == 2 ? 8 : 20;
                    ok = true;
                }
                break;
            case 5:
                for (int i = 0; i < 2; i++) if (party.hp[i] < party.stat(i, 0)) ok = true;
                if (ok) for (int i = 0; i < 2; i++) party.hp[i] += 25;
                break;
            case 7:
                for (int i = 0; i < 2; i++) if (party.pa[i] < party.stat(i, 1)) ok = true;
                if (ok) for (int i = 0; i < 2; i++) party.pa[i] += 10;
                break;
            default: break;
        }
        if (!ok) {
            Sfx.play(Sfx.EMPTY);
            return;
        }
        party.items[k]--;
        party.clamp();
        Sfx.play(Sfx.LIFE);
    }

    void cycleGear(int h, int slot) {
        int cur = party.gear[h][slot], n = QuestData.GEAR_NAME.length;
        int other = party.gear[1 - h][slot];
        int next = -1;
        for (int k = 1; k <= n; k++) {
            int c = cur < 0 ? k - 1 : (cur + k) % n;
            if (c == cur) continue;
            if (party.owned[c] && QuestData.GEAR_SLOT[c] == slot && c != other) {
                next = c;
                break;
            }
            if (cur >= 0 && c == n - 1) break;
        }
        party.gear[h][slot] = next;
        party.clamp();
        Sfx.play(Sfx.SELECT);
    }

    void updateShop(Input in) {
        if (fast) {
            mode = M_FIELD;
            return;
        }
        String[] goods = QuestData.shop(shopId);
        int n = goods.length + 1;
        if (in.upP) shopSel = (shopSel + n - 1) % n;
        if (in.downP) shopSel = (shopSel + 1) % n;
        if (in.upP || in.downP) Sfx.play(Sfx.SELECT);
        boolean buy = modeT > 6 && in.aP;
        for (float[] tp : g.touch.taps)
            for (int k = 0; k < n; k++)
                if (in(shopRow(k), tp[0], tp[1])) {
                    if (shopSel == k) buy = true;
                    shopSel = k;
                }
        if (in.bP || in.backP || buy && shopSel == n - 1) {
            mode = M_FIELD;
            Sfx.play(Sfx.SELECT);
            return;
        }
        if (!buy) return;
        String[] gd = goods[shopSel].split(":");
        int price = Integer.parseInt(gd[1]);
        boolean gear = gd[0].charAt(0) == 'g';
        int id = Integer.parseInt(gd[0].substring(1));
        if (party.coins < price || gear && party.owned[id]) {
            Sfx.play(Sfx.EMPTY);
            return;
        }
        party.coins -= price;
        if (gear) party.owned[id] = true;
        else party.items[id]++;
        Sfx.play(Sfx.COIN);
    }

    int[] shopRow(int k) {
        return new int[]{g.W / 2 - 170, 40 + k * 15, 340, 14};
    }

    void updateSave(Input in) {
        if (in.leftP || in.rightP || in.upP || in.downP) {
            saveSel = 1 - saveSel;
            Sfx.play(Sfx.SELECT);
        }
        int pick = modeT > 6 && in.aP ? saveSel : -1;
        if (in.bP || in.backP) pick = 1;
        for (float[] tp : g.touch.taps)
            for (int k = 0; k < 2; k++) if (in(saveBtn(k), tp[0], tp[1])) pick = k;
        if (pick < 0) return;
        mode = M_FIELD;
        if (pick == 0) {
            saveGame();
            Sfx.play(Sfx.LIFE);
            notice = "PARTITA SALVATA NEL LIBRETTO!";
            noticeT = 100;
        } else Sfx.play(Sfx.SELECT);
    }

    int[] saveBtn(int k) {
        return new int[]{g.W / 2 - 100 + k * 110, 120, 90, 20};
    }

    void updateEnding(Input in) {
        endingT++;
        if (endingT > 60 * 4 && (in.aP || !g.touch.taps.isEmpty() || in.backP) || fast && endingT > 2) {
            room = null;
            scr = null;
            g.go(Game.TITLE, 0);
        }
    }

    // ================================================================== drawing
    void render(Gfx gx) {
        switch (mode) {
            case M_TITLE: renderTitle(gx); break;
            case M_BATTLE:
                if (rpg != null) rpg.render(gx);
                break;
            case M_RESULT: renderField(gx); renderResult(gx); break;
            case M_LEVELUP: renderField(gx); renderLevelUp(gx); break;
            case M_GAMEOVER: renderGameOver(gx); break;
            case M_ENDING: renderEnding(gx); break;
            default:
                renderField(gx);
                if (mode == M_BATTLE_IN) renderSwirl(gx);
                if (mode == M_PAGE) renderPage(gx);
                if (mode == M_MENU) renderMenu(gx);
                if (mode == M_SHOP) renderShop(gx);
                if (mode == M_SAVE) renderSave(gx);
                break;
        }
        if (fade > 0 && timeFx) renderTime(gx);
        else if (fade > 0) gx.fillA(0, 0, gx.w, gx.h, 0xFF000000, fade);
    }

    static final class Draw {
        float y;
        Sprite s;
        int x, sy, alpha = 255, flash;
        boolean flip;
        Draw(float y, Sprite s, int x, int sy, boolean flip) {
            this.y = y;
            this.s = s;
            this.x = x;
            this.sy = sy;
            this.flip = flip;
        }
    }

    void renderField(Gfx gx) {
        int th = room.theme;
        int cx = Math.round(camX) + (shakeT > 0 ? (shakeT-- % 2 == 0 ? 2 : -2) : 0), cy = Math.round(camY);
        gx.clear(QuestArt.PAL[th][3]);
        int x0 = Math.max(0, cx / 16), y0 = Math.max(0, cy / 16), x1 = Math.min(rw - 1, (cx + g.W) / 16 + 1), y1 = Math.min(rh - 1, (cy + g.H) / 16 + 1);
        ArrayList<Draw> ds = new ArrayList<>();
        for (int ty = y0; ty <= y1; ty++)
            for (int tx = x0; tx <= x1; tx++) {
                char c = at(tx, ty);
                char base = QuestArt.floorTile(c) ? c : floorUnder(tx, ty);
                gx.blit(QuestArt.tile(th, base, t), tx * 16 - cx, ty * 16 - cy);
                if (!QuestArt.floorTile(c)) {
                    Sprite s = c == 'x' ? QuestArt.leverOff : QuestArt.object(th, c);
                    if (c == 'f') s = QuestArt.object(th, 'f');
                    ds.add(new Draw(ty * 16 + 15.9f, s, tx * 16 + 8 - s.w / 2 - cx, ty * 16 + 16 - s.h - cy, false));
                }
                char r = raw(tx, ty);
                if (r == '?' || r == '!' || r == 'N') {
                    String key = room.id + ":" + tx + ":" + ty;
                    Sprite s = r == 'N' ? QuestArt.notebook : used.contains(key) ? QuestArt.blockUsed : r == '!' ? QuestArt.blockHigh : QuestArt.block;
                    Integer b = bump.get(key);
                    int off = b != null && b > 0 ? -3 : 0;
                    if (b != null) bump.put(key, b - 1);
                    int el = r == '!' ? 46 : 24;
                    gx.fillA(tx * 16 + 3 - cx, ty * 16 + 12 - cy, 10, 3, 0xFF000000, 60);
                    ds.add(new Draw(ty * 16 + 30, s, tx * 16 - cx, ty * 16 + 14 - el - 16 + off - cy + (r == 'N' ? (int) Math.round(Math.sin(t * 0.08) * 1.5) : 0), false));
                }
            }
        // the people and things
        for (Ent e : ents) {
            if (!e.on()) continue;
            if (e.kind == K_DECOR && e.flat) { // on the floor, under everyone
                Sprite f = e.spr[(t / 8) % e.spr.length];
                gx.blit(f, Math.round(e.x) - f.w / 2 - cx, Math.round(e.y) - 4 - f.h / 2 - cy);
                continue;
            }
            Sprite s = null;
            switch (e.kind) {
                case K_NPC: case K_SHOP: case K_DECOR:
                    s = e.spr[(e.anim / 30) % e.spr.length];
                    break;
                case K_FOE:
                    s = e.spr[(e.anim / (e.fly ? 8 : 14)) % Math.min(2, e.spr.length)];
                    break;
                case K_SIGN: s = e.spr[0]; break;
                case K_CHEST: s = used.contains(e.key) ? QuestArt.chestOpen : QuestArt.chest; break;
                case K_GATE: if (e.flag < 0 || !flags[e.flag]) s = QuestArt.gate; break;
                case K_LEVER: s = QuestArt.lever(room.theme, flags[e.flag]); break;
                case K_TARGET: s = flags[e.flag] ? QuestArt.targetHit : QuestArt.target; break;
                default: break;
            }
            if (s == null) continue;
            int fz = e.kind == K_FOE && e.fly ? 14 + (int) Math.round(Math.sin(e.anim * 0.1) * 2) : 0;
            if (e.kind == K_FOE) gx.fillA(Math.round(e.x) - 6 - cx, Math.round(e.y) - 2 - cy, 12, 3, 0xFF000000, 70);
            boolean flip = e.kind == K_FOE ? (e.faceR ? e.dir == 2 : e.dir == 3) : e.kind == K_NPC || e.kind == K_SHOP ? e.faceR && e.dir == 2 : false;
            Draw d = new Draw(e.y, s, Math.round(e.x) - s.w / 2 - cx, Math.round(e.y) - s.h - fz - cy + 2, flip);
            if (e.kind == K_FOE && e.stun > 0) d.flash = (e.stun / 4) % 2 == 0 ? 0xFF8AC8FF : 0;
            ds.add(d);
            if (e.kind == K_FOE && e.stun > 0) ds.add(new Draw(e.y + 0.1f, QuestArt.drop, Math.round(e.x) - 1 - cx, Math.round(e.y) - s.h - 6 - cy, false));
        }
        // the heroes: Andrea Gigante alone; or Mattia and Giuseppe (with the little ones on their backs, or the little ones alone)
        if (room.giant) {
            Walker w = lead;
            Sprite[] gf = Rpg.giantFrames();
            Sprite s = swingT < 14 ? gf[swingT < 5 ? HeroArt.ACT0 : HeroArt.ACT1] : waterCd > 2 ? gf[HeroArt.ACT0] : walkerSprite(gf, w, false);
            int bob = w.moving && (w.anim / 12) % 2 == 0 ? 1 : 0;
            gx.fillA(Math.round(w.x) - 14 - cx, Math.round(w.y) - 3 - cy, 28, 5, 0xFF000000, 80);
            ds.add(new Draw(w.y, s, Math.round(w.x) - s.w / 2 - cx, Math.round(w.y) - s.h - cy + 3 - bob, w.dir == 2));
        } else {
            if (split)
                for (Walker w : new Walker[]{bigP, bigL}) {
                    Sprite s = walkerSprite(Hero.ALL[w == bigL ? 0 : 1].frames, w, false);
                    gx.fillA(Math.round(w.x) - 6 - cx, Math.round(w.y) - 2 - cy, 12, 3, 0xFF000000, 80);
                    ds.add(new Draw(w.y, s, Math.round(w.x) - s.w / 2 - cx, Math.round(w.y) - s.h - cy + 2, w.dir == 2));
                }
            boolean ride = kidsHere() && !split;
            for (Walker w : new Walker[]{part, lead}) {
                if (w.fall > 12) continue;
                int id = w == lead ? 0 : 1;
                Sprite s = walkerSprite(split ? Rpg.kidFrames(id) : Hero.ALL[id].frames, w, w == part && superT >= 0);
                int bob = w.moving && !w.air && w.dir < 2 && (w.anim / 6) % 2 == 0 ? 1 : 0;
                gx.fillA(Math.round(w.x) - 6 - cx, Math.round(w.y) - 2 - cy, 12, 3, 0xFF000000, w.air ? 50 : 80);
                float depth = w.y + (w == lead ? 0.05f : 0) + (w == part && superT >= 0 ? 1 : 0);
                int sy = Math.round(w.y - w.z) - s.h - cy + 2 - bob;
                ds.add(new Draw(depth, s, Math.round(w.x) - s.w / 2 - cx, sy, w.dir == 2));
                if (ride) { // the little one on the back: behind, or in front when they walk away from us
                    Sprite k = walkerSprite(Rpg.kidFrames(id), w, false);
                    if (!w.air) k = Rpg.kidFrames(id)[w.dir == 0 ? HeroArt.FRONT : w.dir == 1 ? HeroArt.BACK : HeroArt.IDLE0 + (t / 30 + id) % 2];
                    int kx = Math.round(w.x) - k.w / 2 - cx + (w.dir == 2 ? 3 : w.dir == 3 ? -3 : 0);
                    ds.add(new Draw(depth + (w.dir == 1 ? 0.02f : -0.02f), k, kx, sy - (w.dir == 1 ? 7 : 11), w.dir == 2));
                }
            }
        }
        // Bip, the drone of Garbo's lab, flies near them once he's with them
        if (flags[QuestData.F_GUIDE] && actors.get("bip") == null) {
            Sprite s = (t / 6) % 2 == 0 ? QuestArt.drone0 : QuestArt.drone1;
            Walker w = room.giant ? lead : split ? lead : part;
            float ox = w.x - (room.giant ? 26 : 14), oy = w.y - 2;
            int z = (room.giant ? 56 : 24) + (int) Math.round(Math.sin(t * 0.07) * 3);
            gx.fillA(Math.round(ox) - 3 - cx, Math.round(oy) - 1 - cy, 6, 2, 0xFF000000, 50);
            ds.add(new Draw(oy, s, Math.round(ox) - s.w / 2 - cx, Math.round(oy) - s.h - z - cy, lead.dir == 2));
        }
        for (Actor a : actors.values()) {
            if (!a.visible || a.spr == null) continue;
            Sprite s = a.spr[(t / 20) % a.spr.length];
            int z = Math.round(a.z) + (a.bob ? (int) Math.round(Math.sin(t * 0.08) * 2) : 0);
            if (a.z <= 0) gx.fillA(Math.round(a.x) - 6 - cx, Math.round(a.y) - 2 - cy, 12, 3, 0xFF000000, 70);
            ds.add(new Draw(a.y, s, Math.round(a.x) - s.w / 2 - cx, Math.round(a.y) - s.h - z - cy + 2, a.faceR ? a.dir == 2 : a.dir == 3));
        }
        for (int i = 1; i < ds.size(); i++)
            for (int j = i; j > 0 && ds.get(j).y < ds.get(j - 1).y; j--) {
                Draw a = ds.get(j - 1);
                ds.set(j - 1, ds.get(j));
                ds.set(j, a);
            }
        for (Draw d : ds) {
            if (d.s == null) continue;
            gx.blit(d.s, d.x, d.sy, d.flip, d.alpha, d.flash);
        }
        // the hammer swing, the hot air, the fire
        if (swingT < 16 && !room.giant) {
            float[] dv = DIRV[lead.dir];
            float a = (lead.dir == 2 ? -1 : 1) * (-0.8f + Math.min(1, swingT / 7f) * 2.4f);
            if (lead.dir < 2) a = -0.8f + Math.min(1, swingT / 7f) * 2.4f;
            float k = split ? 0.7f : 1;
            gx.blitEx(RpgArt.hammer, lead.x - cx + dv[0] * 8 * k, lead.y - lead.z - cy - 18 * k + dv[1] * 4, k, k, a, lead.dir == 2, 255, 0);
        }
        if (swingT < 12 && room.giant) { // the fist's blow
            float[] dv = DIRV[lead.dir];
            int bx = Math.round(lead.x + dv[0] * 26) - cx, by = Math.round(lead.y - 22 + dv[1] * 16) - cy;
            gx.ring(bx, by, 4 + swingT * 2, 2, 0xFFFFFFFF, 200 - swingT * 15);
        }
        for (float[] d : drops) {
            int dx = Math.round(d[0]) - cx, dy = Math.round(d[1]) - cy;
            if (d[5] > 0) { // fire
                int r = 4 + (int) (d[4] / 30);
                gx.circle(dx, dy - 22, r + 1, 0xFFE83A1A, 200);
                gx.circle(dx, dy - 22, r - 1, 0xFFFFB030, 230);
                gx.circle(dx, dy - 23, Math.max(1, r - 3), 0xFFFFF0A0, 255);
            } else { // hot air: little warm swirls
                int r = 2 + (int) (d[4] / 25);
                gx.ring(dx, dy, r, 1, 0xFFFFC080, 220 - (int) d[4]);
                gx.psetA(dx - r, dy, 0xFFFFFFFF, 200);
                gx.psetA(dx + r - 1, dy - 1, 0xFFFFE0C0, 200);
            }
        }
        for (Actor a : actors.values())
            if (a.visible && a.emoteT > 0) gx.textO(a.emote, Math.round(a.x) - 2 - cx, Math.round(a.y - a.z) - 44 - cy, 0xFFFFE070, 0xFF000000, 2);
        for (Pop p : pops) {
            int px = Math.round(p.x) - cx, py = Math.round(p.y) - p.t / 2 - cy;
            if (p.icon != null && p.s == null) gx.blit(p.icon, px - p.icon.w / 2, py - p.icon.h / 2, false, Math.max(0, 255 - p.t * 5), 0);
            else if (p.s != null) {
                int w = Gfx.textW(p.s, 1) + (p.icon != null && p.icon.w < 12 ? 8 : 0);
                if (p.icon != null && p.icon.w < 12) gx.blit(p.icon, px - w / 2, py);
                gx.textO(p.s, px - w / 2 + (p.icon != null && p.icon.w < 12 ? 8 : 0), py, p.col, 0xFF000000, 1);
            }
        }
        renderTint(gx, cx, cy);
        renderFieldHud(gx);
        if (goalT > 0 && goal.length() > 0 && mode == M_FIELD && !busy()) {
            if (!fast) goalT--;
            java.util.List<String> ls = Rpg.wrap("OBIETTIVO: " + goal, g.W - 250);
            int bw = 0;
            for (String l : ls) bw = Math.max(bw, Gfx.textW(l, 1));
            int bx = g.W / 2 - bw / 2 - 6, by = 30, a = Math.min(220, goalT * 8);
            gx.fillA(bx, by, bw + 12, 6 + ls.size() * 10, 0xFF101028, a);
            gx.rect(bx, by, bw + 12, 6 + ls.size() * 10, 0xFF7AE8FF);
            for (int i = 0; i < ls.size(); i++) gx.textC(ls.get(i), g.W / 2, by + 4 + i * 10, 0xFF9AE8FF, 0xFF000000, 1);
        }
        if (talking) renderTalk(gx);
        if (noticeT > 0 && notice != null) {
            int w = Gfx.textW(notice, 1) + 16;
            gx.fillA(g.W / 2 - w / 2, 40, w, 16, 0xFF101028, 220);
            gx.rect(g.W / 2 - w / 2, 40, w, 16, 0xFFFFE070);
            gx.textC(notice, g.W / 2, 44, 0xFFFFE070, 0xFF000000, 1);
        }
    }

    /** the look of the room: the fog of the Brumanti, the snow of the frozen present, Unipa conquered, inside Andrea, the sleepy wood */
    void renderTint(Gfx gx, int cx, int cy) {
        int tint = room.tint, W = g.W, H = g.H;
        switch (tint) {
            case QuestData.TINT_FOG:
            case QuestData.TINT_DARK: {
                boolean dark = tint == QuestData.TINT_DARK;
                if (dark) gx.fillA(0, 0, W, H, 0xFF12061E, 120);
                else gx.fillA(0, 0, W, H, 0xFFE8F0FF, 34);
                for (int i = 0; i < 9; i++) { // big slow puffs of fog, drifting with the camera a bit
                    float sp = 0.15f + (i % 3) * 0.08f;
                    int x = (int) (((i * 131 + t * sp - cx * 0.5f) % (W + 160) + W + 160) % (W + 160)) - 80;
                    int y = (int) ((((i * 67 + (i % 2) * 40) - cy * 0.5f) % (H + 60) + H + 60) % (H + 60)) - 30;
                    int r = 34 + (i % 4) * 10;
                    gx.circle(x, y, r, dark ? 0xFF6A3A8A : 0xFFFFFFFF, dark ? 36 : 30);
                    gx.circle(x + r / 2, y + 6, r * 2 / 3, dark ? 0xFF8A4AAA : 0xFFF0F4FF, dark ? 30 : 26);
                }
                if (dark) for (int i = 0; i < 4; i++) { // eyes in the dark, blinking
                    int x = (i * 173 + 40) % W, y = 30 + (i * 59) % (H - 70);
                    if (((t / 40 + i * 3) % 7) < 5) {
                        gx.psetA(x, y, 0xFFFF3A3A, 200);
                        gx.psetA(x + 4, y, 0xFFFF3A3A, 200);
                    }
                }
                break;
            }
            case QuestData.TINT_SNOW:
                gx.fillA(0, 0, W, H, 0xFFC8E0FF, 36);
                for (int i = 0; i < 70; i++) {
                    float fx = i * 37.3f + t * (0.25f + (i % 3) * 0.15f) + (float) Math.sin((t + i * 20) * 0.03) * 6;
                    float fy = i * 71.7f + t * (0.6f + (i % 4) * 0.25f);
                    int x = (int) ((fx - cx * 0.3f) % W + W) % W, y = (int) ((fy - cy * 0.3f) % H + H) % H;
                    if (i % 5 == 0) gx.fillA(x, y, 2, 2, 0xFFFFFFFF, 230);
                    else gx.psetA(x, y, 0xFFFFFFFF, 210);
                }
                break;
            case QuestData.TINT_BODY: {
                int a = 22 + (int) Math.round(Math.sin(t * 0.06) * 10); // the heartbeat
                gx.fillA(0, 0, W, H, 0xFFE83A5A, a);
                for (int i = 0; i < 14; i++) { // bubbles going up
                    int x = (int) ((i * 89 - cx * 0.2f) % W + W) % W, y = H - (int) ((t * (0.4f + (i % 3) * 0.2f) + i * 47) % (H + 20));
                    gx.ring(x, y, 2 + i % 3, 1, 0xFFFFC0D0, 120);
                }
                break;
            }
            case QuestData.TINT_DREAM:
                gx.fillA(0, 0, W, H, 0xFF6A4AC8, 30);
                for (int i = 0; i < 22; i++) { // drifting lights, the wood's dream
                    float fx = i * 53 + (float) Math.sin((t + i * 37) * 0.012) * 30, fy = i * 31 + (float) Math.cos((t + i * 23) * 0.01) * 20 - t * 0.1f;
                    int x = (int) ((fx - cx * 0.6f) % W + W) % W, y = (int) ((fy - cy * 0.6f) % H + H) % H;
                    int a = 120 + (int) Math.round(Math.sin((t + i * 11) * 0.08) * 100);
                    gx.psetA(x, y, 0xFFFFF0A0, Math.max(0, a));
                    gx.psetA(x + 1, y, 0xFFFFF0A0, Math.max(0, a / 2));
                    gx.psetA(x, y + 1, 0xFFFFF0A0, Math.max(0, a / 2));
                }
                break;
            default:
                break;
        }
    }

    /** the passage through time: rings of light spinning, the year coming */
    void renderTime(Gfx gx) {
        int W = g.W, H = g.H, a = Math.min(255, fade);
        gx.fillA(0, 0, W, H, 0xFF0A0420, a);
        for (int k = 0; k < 9; k++) {
            int r = (int) ((t * 3 + k * 22) % 200);
            int col = k % 3 == 0 ? 0xFF7AE8FF : k % 3 == 1 ? 0xFFC87AFF : 0xFFFFE070;
            gx.ring(W / 2 + (int) Math.round(Math.sin((t + k * 30) * 0.05) * 8), H / 2, r, 2, col, Math.max(0, Math.min(a, 220 - r)));
        }
        for (int i = 0; i < 24; i++) { // the numbers of the years flying by
            double an = i * 0.7 + t * 0.03;
            int r = (int) ((t * 2 + i * 13) % 160);
            gx.textC("" + (1990 + (i * 7 + t / 3) % 45), W / 2 + (int) (Math.cos(an) * r), H / 2 + (int) (Math.sin(an) * r * 0.6), 0xFF8AA8FF, 0xFF000000, 1);
        }
        if (timeYear > 0 && fade > 120) gx.textC("" + timeYear, W / 2, H / 2 - 14, 0xFFFFFFFF, 0xFF3A1A8A, 4);
    }

    char floorUnder(int tx, int ty) {
        // the floor under an object: the same as a neighbour
        int[][] nb = {{0, 1}, {-1, 0}, {1, 0}, {0, -1}};
        for (int[] n : nb) {
            char c = at(tx + n[0], ty + n[1]);
            if (c == '.' || c == ',' || c == 's' || c == 'c' || c == '*') return c == '*' ? '.' : c;
        }
        return '.';
    }

    Sprite walkerSprite(Sprite[] f, Walker w, boolean tuck) {
        if (w.air) return f[w.vz > 0 ? HeroArt.JUMP : HeroArt.FALL];
        if (tuck) return f[HeroArt.TUCK];
        if (w.dir == 0) return f[HeroArt.FRONT];
        if (w.dir == 1) return f[HeroArt.BACK];
        if (w.moving) return f[HeroArt.WALK0 + (w.anim / 6) % 4];
        return f[HeroArt.IDLE0 + (w.anim / 30) % 2];
    }

    void renderFieldHud(Gfx gx) {
        boolean field = mode == M_FIELD && !talking && scr == null;
        // the action, top left
        int[] acts = actions();
        if (acts.length > 0 && mode == M_FIELD) {
            int kind = action == A_HAMMER ? 1 : action == A_SUPER ? 4 : action == A_BLOW ? 3 : 6;
            Sprite ic = action == A_HAMMER || action == A_KHAMMER ? RpgArt.hammerIcon : action == A_SUPER ? RpgArt.combo : action == A_BLOW ? QuestArt.phon
                    : Rpg.kidIcon(action == A_JOIN ? 1 : 0);
            gx.fillA(2, 2, 114, 24, 0xFF000000, 120);
            RpgArt.block(gx, 5, 5, kind, ic, false, false, t);
            gx.textO(ACT_NAME[action], 28, 6, 0xFFFFFFFF, 0xFF000000, 1);
            gx.textO(acts.length > 1 ? "C USA  S CAMBIA" : "C PER USARLA", 28, 16, 0xFFC0C0D8, 0xFF000000, 1);
        } else if (room.giant && mode == M_FIELD) {
            gx.fillA(2, 2, 114, 24, 0xFF000000, 120);
            gx.textO("ANDREA GIGANTE", 6, 6, 0xFFFFE070, 0xFF000000, 1);
            gx.textO((flags[QuestData.F_G_PUNCH] ? "A PUGNO " : "") + (flags[QuestData.F_G_FIRE] ? "B FUOCO " : "") + (room.inside != null ? "S DENTRO" : ""),
                    6, 16, 0xFFC0C0D8, 0xFF000000, 1);
        }
        // coins, the crystals of time and the year, top right
        int rx = g.W - 110;
        gx.fillA(rx, 2, 80, 14, 0xFF000000, 120);
        gx.blit(QuestArt.coin0, rx + 4, 6);
        gx.textO("" + party.coins, rx + 13, 5, 0xFFFFE070, 0xFF000000, 1);
        if (pieces > 0) {
            gx.blit(QuestArt.crystal, rx + 46, 4);
            gx.textO("" + pieces, rx + 56, 5, 0xFF9AE8FF, 0xFF000000, 1);
        }
        if (room.era > 0) {
            int ec = room.era == 2012 ? 0xFFFFC040 : 0xFF7AD8FF;
            gx.fillA(rx, 18, 36, 12, 0xFF000000, 140);
            gx.rect(rx, 18, 36, 12, ec);
            gx.textC("" + room.era, rx + 18, 20, ec, 0xFF000000, 1);
        }
        if (stuck && stuckT > 50 && field) {
            gx.fillA(g.W / 2 - 120, 30, 240, 14, 0xFF000000, 150);
            gx.textC(split ? "IL PICCOLO GIUSEPPE NON PASSA: PREMI B!" : "GIUSEPPE NON PASSA: PREMI B PER FARLO SALTARE!", g.W / 2, 33, 0xFFFFE070, 0xFF000000, 1);
        }
        if (field) {
            TouchControls tc = g.touch;
            tc.visible = true;
            String cl = acts.length > 0 ? ACT_NAME[action] : room.giant ? null : "";
            if (room.giant) {
                tc.drawButtons(gx, nearTalk() ? "PARLA" : flags[QuestData.F_G_PUNCH] ? "PUGNO" : "", flags[QuestData.F_G_FIRE] ? "FUOCO" : "", "");
                if (room.inside != null) {
                    float[] S = tc.btnS();
                    gx.circle((int) S[0], (int) S[1], (int) S[2], 0xFFE83A5A, tc.s ? 220 : 140);
                    gx.ring((int) S[0], (int) S[1], (int) S[2], 2, 0xFFFFFFFF, 140);
                    gx.text("S", (int) S[0] - 4, (int) S[1] - 6, 0xFFFFFFFF, 2, 200);
                    gx.textC("DENTRO", (int) S[0], (int) (S[1] - S[2] - 10), 0xFFFFFFFF, 0xFF000000, 1);
                }
            }
            else tc.drawButtons(gx, nearTalk() ? "PARLA" : split ? "PICC. M." : "MATTIA", split ? "PICC. G." : "GIUSEPPE", cl);
            if (acts.length > 1) {
                float[] S = tc.btnS();
                gx.circle((int) S[0], (int) S[1], (int) S[2], 0xFF6A4AA8, tc.s ? 220 : 140);
                gx.ring((int) S[0], (int) S[1], (int) S[2], 2, 0xFFFFFFFF, 140);
                gx.text("S", (int) S[0] - 4, (int) S[1] - 6, 0xFFFFFFFF, 2, 200);
                gx.textC("AZIONE", (int) S[0], (int) (S[1] - S[2] - 10), 0xFFFFFFFF, 0xFF000000, 1);
            }
        }
    }

    boolean nearTalk() {
        float[] d = DIRV[lead.dir];
        float reach = room.giant ? 24 : 14;
        float px = lead.x + d[0] * reach, py = lead.y - 4 + d[1] * reach;
        for (Ent e : ents)
            if (e.on() && (e.kind == K_NPC || e.kind == K_SHOP || e.kind == K_SIGN || e.kind == K_CHEST && !used.contains(e.key))
                    && Math.abs(px - e.x) <= reach && Math.abs(py - (e.y - 4)) <= reach) return true;
        return raw((int) Math.floor(px / 16), (int) Math.floor(py / 16)) == 'h';
    }

    void renderTalk(Gfx gx) {
        int n = talkLines.size();
        int h = 14 + n * 11, y = g.H - h - 6, x = 8, w = g.W - 16;
        gx.fillA(x, y, w, h, 0xFF101028, 230);
        gx.rect(x, y, w, h, 0xFFFFFFFF);
        gx.rect(x + 1, y + 1, w - 2, h - 2, 0xFF6A6A9A);
        int tx = x + 8;
        if (talkWho != null) {
            String nm = QuestData.speakerName(talkWho);
            Sprite face = QuestData.face(talkWho);
            int nw = Gfx.textW(nm, 1) + (face != null ? 26 : 10);
            gx.fillA(x + 6, y - 20, nw, 18, 0xFF2A2A5A, 240);
            gx.rect(x + 6, y - 20, nw, 18, 0xFFFFE070);
            if (face != null) gx.blit(face, x + 9, y - 19);
            gx.textO(nm, x + 6 + (face != null ? 22 : 5), y - 15, 0xFFFFE070, 0xFF000000, 1);
        }
        int left = talkChars;
        for (int i = 0; i < n && left > 0; i++) {
            String l = talkLines.get(i);
            String s = l.substring(0, Math.min(l.length(), left));
            left -= l.length() + 1;
            gx.textO(s, tx, y + 7 + i * 11, 0xFFFFFFFF, 0xFF000000, 1);
        }
        String all = joinLines();
        if (talkChars >= all.length() && (t / 15) % 2 == 0) RpgArt.pointer(gx, x + w - 12, y + h - 10, t, 0xFFFFE070);
    }

    void renderSwirl(Gfx gx) {
        int k = Math.min(34, modeT);
        for (int i = 0; i < 12; i++) {
            int w = (int) (g.W * k / 34f);
            if (i % 2 == 0) gx.fill(0, i * g.H / 12, w, g.H / 12 + 1, 0xFF000000);
            else gx.fill(g.W - w, i * g.H / 12, w, g.H / 12 + 1, 0xFF000000);
        }
        if (modeT > 6 && modeT < 30) gx.textC(battleFirst == 1 ? "SALTO A SORPRESA!" : battleFirst == 2 ? "MARTELLATA A SORPRESA!" : battleFirst == 3 ? "NEMICO STORDITO!" : battleGrp.boss ? "!!!" : "BATTAGLIA!",
                g.W / 2, g.H / 2 - 7, 0xFFFFE070, 0xFF000000, 2);
    }

    void renderPage(Gfx gx) {
        gx.dim(0xFF000010, 200);
        if (page == null) return;
        int y0 = g.H / 2 - page.length * 8 - 6;
        for (int i = 0; i < page.length; i++)
            gx.textC(page[i], g.W / 2, y0 + i * 15 + (i > 0 ? 8 : 0), i == 0 ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, i == 0 ? 2 : 1);
        if (modeT > 30 && (t / 25) % 2 == 0) gx.textC("TOCCA PER CONTINUARE", g.W / 2, g.H - 14, 0xFFC0C0D8, 0xFF000000, 1);
    }

    void panel(Gfx gx, int x, int y, int w, int h, int border) {
        gx.fillA(x, y, w, h, 0xFF101028, 230);
        gx.rect(x, y, w, h, border);
    }

    void renderResult(Gfx gx) {
        int w = 260, x = g.W / 2 - w / 2;
        panel(gx, x, 40, w, 100, 0xFFFFE070);
        gx.textC("VITTORIA!", g.W / 2, 48, 0xFFFFE070, 0xFF000000, 2);
        gx.textC("ESPERIENZA +" + expWon + "     MONETE +" + coinsWon, g.W / 2, 74, 0xFFFFFFFF, 0xFF000000, 1);
        if (itemWon >= 0) gx.textC("HAI TROVATO: " + Rpg.ITEM_NAME[itemWon], g.W / 2, 88, 0xFF7CFF7C, 0xFF000000, 1);
        for (int h = 0; h < 2; h++) {
            int nx = Rpg.expFor(Math.min(Rpg.MAX_LV, party.lvl[h] + 1));
            gx.textC(Hero.ALL[h].first() + " LV " + party.lvl[h] + "   AL PROSSIMO: " + Math.max(0, nx - party.exp[h]), g.W / 2, 104 + h * 12, 0xFFC0C0D8, 0xFF000000, 1);
        }
    }

    void renderLevelUp(Gfx gx) {
        if (lvlQueue.isEmpty()) return;
        int code = lvlQueue.get(0), h = code / 100, lv = code % 100;
        int w = 330, x = g.W / 2 - w / 2;
        panel(gx, x, 24, w, 160, 0xFFFFE070);
        Sprite s = Hero.ALL[h].frames[HeroArt.VICTORY].scaled(2);
        gx.blit(s, x + 8, 36);
        gx.textO(Hero.ALL[h].first() + " SALE AL LIVELLO " + lv + "!", x + 56, 32, 0xFFFFE070, 0xFF000000, 1);
        for (int k = 0; k < 5; k++) {
            int a = Rpg.stat(h, k, lv - 1), b = Rpg.stat(h, k, lv);
            int y = 46 + k * 11;
            gx.textO(Rpg.STAT_NAME[k], x + 56, y, 0xFFC0C0D8, 0xFF000000, 1);
            gx.textO(party.stat(h, k) + (b > a ? "  (+" + (b - a) + ")" : ""), x + 90, y, b > a ? 0xFF7CFF7C : 0xFFFFFFFF, 0xFF000000, 1);
        }
        if (lvlStage >= 1) {
            gx.textC(lvlStage == 1 ? "BONUS! SCEGLI COSA MIGLIORARE" : lvlStage == 2 ? "FERMA LA ROULETTE CON A!" : "BONUS: " + Rpg.STAT_NAME[bonusStat] + " +" + rouletteV * BONUS_MUL[bonusStat] + "!",
                    g.W / 2, 112, 0xFFFFE070, 0xFF000000, 1);
            for (int k = 0; k < 5; k++) {
                int[] r = bonusBtn(k);
                boolean sel = k == (lvlStage == 1 ? lvlSel : bonusStat);
                gx.fillA(r[0], r[1], r[2], r[3], sel ? 0xFF8A1A2A : 0xFF1A1A2A, 230);
                gx.rect(r[0], r[1], r[2], r[3], sel ? 0xFFFFE070 : 0xFF6A6A8A);
                gx.textC(Rpg.STAT_NAME[k], r[0] + r[2] / 2, r[1] + 4, 0xFFFFFFFF, 0xFF000000, 1);
                String v = lvlStage >= 2 && sel ? "+" + rouletteV * BONUS_MUL[k] : "+" + BONUS_MUL[k] + "..." + 3 * BONUS_MUL[k];
                gx.textC(v, r[0] + r[2] / 2, r[1] + 14, lvlStage >= 2 && sel ? 0xFFFFE070 : 0xFFB0B0C8, 0xFF000000, 1);
            }
        } else if ((t / 20) % 2 == 0) gx.textC("TOCCA PER CONTINUARE", g.W / 2, 166, 0xFFC0C0D8, 0xFF000000, 1);
    }

    void renderGameOver(Gfx gx) {
        gx.clear(0xFF0A0A18);
        gx.textC("SCONFITTI...", g.W / 2, 40, 0xFFFF8A7A, 0xFF000000, 3);
        Sprite a = Hero.ALL[0].frames[HeroArt.DEAD], b = Hero.ALL[1].frames[HeroArt.DEAD];
        gx.blit(a, g.W / 2 - 30, 70);
        gx.blit(b, g.W / 2 + 10, 70);
        String[] l = {"RIPROVA LA BATTAGLIA", hasSave() ? "DALL'ULTIMO SALVATAGGIO" : "(NESSUN SALVATAGGIO)", "TORNA AL TITOLO"};
        for (int k = 0; k < 3; k++) {
            int[] r = overBtn(k);
            boolean sel = k == overSel;
            gx.fillA(r[0], r[1], r[2], r[3], sel ? 0xFF8A1A2A : 0xFF1A1A2A, 225);
            gx.rect(r[0], r[1], r[2], r[3], sel ? 0xFFFFE070 : 0xFF8A8AA8);
            gx.textC(l[k], g.W / 2, r[1] + 7, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
        }
    }

    void renderTitle(Gfx gx) {
        // the square of Capo d'Orlando, slowly passing by
        camX = (float) (Math.sin(t * 0.004) * 0.5 + 0.5) * Math.max(0, rw * 16 - g.W);
        camY = Math.max(0, Math.min(rh * 16 - g.H, 30));
        boolean was = talking;
        talking = false;
        int m = mode;
        mode = M_TITLE;
        renderFieldTiles(gx);
        talking = was;
        mode = m;
        gx.dim(0xFF000010, 110);
        // the rings of time behind the title
        for (int k = 0; k < 6; k++) {
            int rr = (int) ((t * 1.5f + k * 26) % 160);
            gx.ring(g.W / 2, 40, rr, 2, k % 2 == 0 ? 0xFF7AE8FF : 0xFFC87AFF, Math.max(0, 150 - rr));
        }
        gx.textC("UNIPARTY RPG", g.W / 2, 14, 0xFFFFD040, 0xFF3A1A8A, 4);
        gx.textC("IL SEGNALE DEL TEMPO", g.W / 2, 50, 0xFF9AE8FF, 0xFF1A1A3A, 2);
        gx.textC("2012  -  2026", g.W / 2, 72, 0xFFFFE070, 0xFF000000, 1);
        Sprite[] portal = QuestData.sprite("varco");
        gx.blit(portal[(t / 12) % 2], g.W / 2 - 12, 84);
        String[] l = {"NUOVA AVVENTURA", hasSave() ? "CONTINUA" : "CONTINUA (NESSUN SALVATAGGIO)", "INDIETRO"};
        for (int k = 0; k < 3; k++) {
            int[] r = titleBtn(k);
            boolean sel = k == titleSel;
            gx.fillA(r[0], r[1], r[2], r[3], sel ? 0xFF8A1A2A : 0xFF1A1A2A, 225);
            gx.rect(r[0], r[1], r[2], r[3], sel ? 0xFFFFE070 : 0xFF8A8AA8);
            gx.textC(l[k], g.W / 2, r[1] + 7, sel ? 0xFFFFE070 : k == 1 && !hasSave() ? 0xFF8A8A9A : 0xFFFFFFFF, 0xFF000000, 1);
        }
        // the big ones with the little ones on their backs, and Bip
        for (int h = 0; h < 2; h++) {
            Sprite big = Hero.ALL[h].frames[HeroArt.IDLE0 + (t / 30 + h) % 2], kid = Rpg.kidFrames(h)[HeroArt.IDLE0 + (t / 30 + h) % 2];
            int x = g.W / 2 - 150 + h * 26, y = 124 + h * 4;
            gx.blit(kid, x + 2, y + big.h - 12 - kid.h);
            gx.blit(big, x, y);
        }
        gx.blit((t / 6) % 2 == 0 ? QuestArt.drone0 : QuestArt.drone1, g.W / 2 + 122, 118 + (int) Math.round(Math.sin(t * 0.07) * 3));
    }

    void renderFieldTiles(Gfx gx) {
        int th = room.theme, cx = Math.round(camX), cy = Math.round(camY);
        int x0 = Math.max(0, cx / 16), y0 = Math.max(0, cy / 16), x1 = Math.min(rw - 1, (cx + g.W) / 16 + 1), y1 = Math.min(rh - 1, (cy + g.H) / 16 + 1);
        gx.clear(QuestArt.PAL[th][3]);
        for (int ty = y0; ty <= y1; ty++)
            for (int tx = x0; tx <= x1; tx++) {
                char c = at(tx, ty);
                gx.blit(QuestArt.tile(th, QuestArt.floorTile(c) ? c : floorUnder(tx, ty), t), tx * 16 - cx, ty * 16 - cy);
            }
        for (int ty = y0; ty <= y1; ty++)
            for (int tx = x0; tx <= x1; tx++) {
                char c = at(tx, ty);
                if (QuestArt.floorTile(c)) continue;
                Sprite s = QuestArt.object(th, c);
                gx.blit(s, tx * 16 + 8 - s.w / 2 - cx, ty * 16 + 16 - s.h - cy);
            }
    }

    void renderMenu(Gfx gx) {
        gx.dim(0xFF000010, 190);
        for (int k = 0; k < 4; k++) {
            int[] r = tabRect(k);
            boolean sel = k == menuTab;
            gx.fillA(r[0], r[1], r[2], r[3], sel ? 0xFF8A1A2A : 0xFF1A1A2A, 230);
            gx.rect(r[0], r[1], r[2], r[3], sel ? 0xFFFFE070 : 0xFF6A6A8A);
            gx.textC(TABS[k], r[0] + r[2] / 2, r[1] + 5, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
        }
        switch (menuTab) {
            case 0: {
                for (int h = 0; h < 2; h++) {
                    int x = g.W / 2 - 170 + h * 172, y = 30;
                    panel(gx, x, y, 168, 118, 0xFF6A6A9A);
                    gx.blit(Hero.ALL[h].frames[HeroArt.FRONT], x + 6, y + 6);
                    gx.textO(Hero.ALL[h].name, x + 30, y + 6, 0xFFFFE070, 0xFF000000, 1);
                    int nx = Rpg.expFor(Math.min(Rpg.MAX_LV, party.lvl[h] + 1));
                    gx.textO("LV " + party.lvl[h] + "  EXP " + party.exp[h], x + 30, y + 17, 0xFFFFFFFF, 0xFF000000, 1);
                    gx.textO("AL PROSSIMO: " + Math.max(0, nx - party.exp[h]), x + 30, y + 27, 0xFFB0B0C8, 0xFF000000, 1);
                    gx.textO("PV " + party.hp[h] + "/" + party.stat(h, 0) + "   PA " + party.pa[h] + "/" + party.stat(h, 1), x + 8, y + 44, 0xFFFFFFFF, 0xFF000000, 1);
                    gx.textO("POT " + party.stat(h, 2) + "   DIF " + party.stat(h, 3) + "   VEL " + party.stat(h, 4), x + 8, y + 56, 0xFFFFFFFF, 0xFF000000, 1);
                    gx.textO("MAGLIA:", x + 8, y + 70, 0xFFB0B0C8, 0xFF000000, 1);
                    gx.textO(party.gear[h][0] >= 0 ? QuestData.GEAR_NAME[party.gear[h][0]] : "-", x + 8, y + 80, 0xFFFFFFFF, 0xFF000000, 1);
                    gx.textO("ACCESSORIO:", x + 8, y + 94, 0xFFB0B0C8, 0xFF000000, 1);
                    gx.textO(party.gear[h][1] >= 0 ? QuestData.GEAR_NAME[party.gear[h][1]] : "-", x + 8, y + 104, 0xFFFFFFFF, 0xFF000000, 1);
                }
                gx.textC("MONETE " + party.coins + "   CRISTALLI " + pieces + "/5   FIGURINE " + stickers + "/6   ORE " + frames / 216000 + ":" + ((frames / 3600) % 60 < 10 ? "0" : "") + (frames / 3600) % 60,
                        g.W / 2, 154, 0xFFFFE070, 0xFF000000, 1);
                if (goal.length() > 0) {
                    java.util.List<String> ls = Rpg.wrap("OBIETTIVO: " + goal, g.W - 40);
                    for (int i = 0; i < Math.min(4, ls.size()); i++) gx.textC(ls.get(i), g.W / 2, 168 + i * 10, 0xFF9AE8FF, 0xFF000000, 1);
                }
                break;
            }
            case 1: {
                gx.textC("A CHI: " + Hero.ALL[menuHero].first() + " (PV " + party.hp[menuHero] + "/" + party.stat(menuHero, 0) + ", PA " + party.pa[menuHero] + "/"
                        + party.stat(menuHero, 1) + ")  - TOCCA UN NOME PER CAMBIARE", g.W / 2, 30, 0xFFFFFFFF, 0xFF000000, 1);
                for (int h = 0; h < 2; h++) {
                    int[] r = heroTab(h);
                    r[1] = 40;
                    r[3] = 14;
                    gx.textC(Hero.ALL[h].first(), r[0] + r[2] / 2, 42, h == menuHero ? 0xFFFFE070 : 0xFF8A8A9A, 0xFF000000, 1);
                }
                for (int k = 0; k < Rpg.ITEM_NAME.length; k++) {
                    int[] r = menuRow(k);
                    boolean sel = k == menuSel;
                    if (sel) gx.fillA(r[0], r[1], r[2], r[3], 0xFFFFFFFF, 40);
                    gx.blit(RpgArt.items[k], r[0] + 2, r[1] + r[3] / 2 - RpgArt.items[k].h / 2, false, party.items[k] > 0 ? 255 : 90, 0);
                    gx.textO(Rpg.ITEM_NAME[k] + " X" + party.items[k], r[0] + 20, r[1] + 4, party.items[k] > 0 ? 0xFFFFFFFF : 0xFF8A8A9A, 0xFF000000, 1);
                    gx.textO(Rpg.ITEM_DESC[k], r[0] + 160, r[1] + 4, 0xFFB0B0C8, 0xFF000000, 1);
                }
                break;
            }
            case 2: {
                for (int h = 0; h < 2; h++) {
                    int[] r = heroTab(h);
                    gx.fillA(r[0], r[1], r[2], r[3], h == menuHero ? 0xFF2A2A5A : 0xFF14142A, 220);
                    gx.rect(r[0], r[1], r[2], r[3], h == menuHero ? 0xFFFFE070 : 0xFF5A5A7A);
                    gx.blit(Hero.ALL[h].icon, r[0] + 4, r[1] + 5);
                    gx.textO(Hero.ALL[h].first() + "  DIF " + party.stat(h, 3) + " POT " + party.stat(h, 2), r[0] + 24, r[1] + 9, 0xFFFFFFFF, 0xFF000000, 1);
                }
                String[] sl = {"MAGLIA", "ACCESSORIO"};
                for (int k = 0; k < 2; k++) {
                    int[] r = menuRow(k);
                    r[1] += 10;
                    boolean sel = k == menuSel;
                    if (sel) gx.fillA(r[0], r[1], r[2], r[3], 0xFFFFFFFF, 40);
                    int gid = party.gear[menuHero][k];
                    gx.textO(sl[k] + ": " + (gid >= 0 ? QuestData.GEAR_NAME[gid] + "  (" + QuestData.gearDesc(gid) + ")" : "NIENTE"), r[0] + 4, r[1] + 4, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
                }
                gx.textC("A: CAMBIA CON UN ALTRO DEI TUOI VESTITI", g.W / 2, 110, 0xFFB0B0C8, 0xFF000000, 1);
                int y = 124;
                gx.textC("I TUOI VESTITI:", g.W / 2, y, 0xFFFFE070, 0xFF000000, 1);
                StringBuilder b = new StringBuilder();
                for (int k = 0; k < party.owned.length; k++)
                    if (party.owned[k]) {
                        if (b.length() > 0) b.append(", ");
                        b.append(QuestData.GEAR_NAME[k]);
                    }
                java.util.List<String> ls = Rpg.wrap(b.length() == 0 ? "NESSUNO (SI COMPRANO NEI NEGOZI O SI TROVANO NEGLI SCRIGNI)" : b.toString(), 330);
                for (int i = 0; i < ls.size(); i++) gx.textC(ls.get(i), g.W / 2, y + 12 + i * 10, 0xFFFFFFFF, 0xFF000000, 1);
                break;
            }
            default:
                gx.textC("TORNARE AL TITOLO? QUELLO CHE NON HAI SALVATO SI PERDE.", g.W / 2, 50, 0xFFFFFFFF, 0xFF000000, 1);
                gx.textC("SI SALVA SALTANDO SUL LIBRETTO UNIVERSITARIO ROSSO.", g.W / 2, 64, 0xFFB0B0C8, 0xFF000000, 1);
                int[] r = menuRow(0);
                r[1] = 80;
                gx.fillA(r[0] + 100, r[1], 140, 18, 0xFF8A1A2A, 230);
                gx.rect(r[0] + 100, r[1], 140, 18, 0xFFFFE070);
                gx.textC("TORNA AL TITOLO (A)", g.W / 2, r[1] + 5, 0xFFFFE070, 0xFF000000, 1);
                break;
        }
        gx.textC("B O PAUSA: CHIUDI", g.W / 2, g.H - 12, 0xFFC0C0D8, 0xFF000000, 1);
    }

    void renderShop(Gfx gx) {
        String[] goods = QuestData.shop(shopId);
        gx.dim(0xFF000010, 180);
        panel(gx, g.W / 2 - 180, 14, 360, 196, 0xFFFFE070);
        gx.textC("NEGOZIO", g.W / 2, 20, 0xFFFFE070, 0xFF000000, 1);
        gx.blit(QuestArt.coin0, g.W / 2 + 120, 20);
        gx.textO("" + party.coins, g.W / 2 + 130, 19, 0xFFFFE070, 0xFF000000, 1);
        for (int k = 0; k <= goods.length; k++) {
            int[] r = shopRow(k);
            boolean sel = k == shopSel;
            if (sel) gx.fillA(r[0], r[1], r[2], r[3], 0xFFFFFFFF, 40);
            if (k == goods.length) {
                gx.textO("ESCI", r[0] + 6, r[1] + 3, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
                continue;
            }
            String[] gd = goods[k].split(":");
            boolean gear = gd[0].charAt(0) == 'g';
            int id = Integer.parseInt(gd[0].substring(1)), price = Integer.parseInt(gd[1]);
            String name = gear ? QuestData.GEAR_NAME[id] : Rpg.ITEM_NAME[id];
            String has = gear ? (party.owned[id] ? "GIÀ TUO" : QuestData.gearDesc(id)) : "HAI " + party.items[id] + "  " + Rpg.ITEM_DESC[id];
            boolean can = party.coins >= price && !(gear && party.owned[id]);
            gx.textO(name, r[0] + 6, r[1] + 3, can ? (sel ? 0xFFFFE070 : 0xFFFFFFFF) : 0xFF8A8A9A, 0xFF000000, 1);
            gx.textO(price + "", r[0] + 150, r[1] + 3, 0xFFFFE070, 0xFF000000, 1);
            int room = (r[0] + r[2] + 8 - (r[0] + 176)) / Font.ADV;
            gx.textO(has.length() > room ? has.substring(0, Math.max(1, room - 1)) + "." : has, r[0] + 176, r[1] + 3, 0xFFB0B0C8, 0xFF000000, 1);
        }
        gx.textC("A: COMPRA   B: ESCI", g.W / 2, 198, 0xFFC0C0D8, 0xFF000000, 1);
    }

    void renderSave(Gfx gx) {
        gx.dim(0xFF000010, 150);
        panel(gx, g.W / 2 - 130, 70, 260, 80, 0xFFFFE070);
        gx.textC("IL LIBRETTO UNIVERSITARIO", g.W / 2, 80, 0xFFFFE070, 0xFF000000, 1);
        gx.textC("SALVARE LA PARTITA QUI?", g.W / 2, 96, 0xFFFFFFFF, 0xFF000000, 1);
        String[] l = {"SI", "NO"};
        for (int k = 0; k < 2; k++) {
            int[] r = saveBtn(k);
            boolean sel = k == saveSel;
            gx.fillA(r[0], r[1], r[2], r[3], sel ? 0xFF8A1A2A : 0xFF1A1A2A, 225);
            gx.rect(r[0], r[1], r[2], r[3], sel ? 0xFFFFE070 : 0xFF8A8AA8);
            gx.textC(l[k], r[0] + r[2] / 2, r[1] + 7, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
        }
    }

    void renderEnding(Gfx gx) {
        Theme th = Theme.get(0);
        th.stage = 0;
        th.drawBackground(gx, endingT * 0.4f, 0, g.H, endingT);
        gx.dim(0xFF000000, 110);
        String[] lines = QuestData.CREDITS;
        int y0 = g.H - endingT / 2;
        for (int i = 0; i < lines.length; i++) {
            int y = y0 + i * 14;
            if (y < -10 || y > g.H - 64) continue;
            gx.textC(lines[i], g.W / 2, y, i == 0 ? 0xFFFFD040 : 0xFFFFFFFF, 0xFF000000, i == 0 ? 2 : 1);
        }
        int bx = g.W / 2 - 60;
        for (int h = 0; h < 2; h++) {
            Sprite big = Hero.ALL[h].frames[(endingT / 20 + h) % 2 == 0 ? HeroArt.VICTORY : HeroArt.FRONT];
            gx.blit(big, bx + h * 26, g.H - 44);
            Sprite kid = Rpg.kidFrames(h)[(endingT / 20 + h) % 2 == 1 ? HeroArt.VICTORY : HeroArt.FRONT];
            gx.blit(kid, bx + 60 + h * 22, g.H - 16 - kid.h);
        }
        gx.blit((endingT / 6) % 2 == 0 ? QuestArt.drone0 : QuestArt.drone1, bx + 112, g.H - 56 + (int) Math.round(Math.sin(endingT * 0.08) * 3));
    }
}
