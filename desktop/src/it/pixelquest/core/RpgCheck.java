package it.pixelquest.core;

/**
 * The turn-based (RPG) battle: the screens, every enemy attack against a hero who does nothing and against one who
 * defends at the right moment, and many battles played by a bot (they must all end; how often the heroes win).
 */
public final class RpgCheck {
    public interface Shot {
        void save(String name);
    }

    static Rpg battle(Game g, int[] team, int[] foes, int diff, long seed) {
        Rpg.Config c = new Rpg.Config();
        c.team = team;
        c.foes = foes;
        c.diff = diff;
        c.seed = seed;
        c.arena = (int) (seed % Rpg.ARENAS.length);
        Rpg r = new Rpg(g, c);
        g.rpg = r;
        g.screen = Game.RPG;
        return r;
    }

    static void frames(Rpg r, int n) {
        Input none = new Input();
        for (int i = 0; i < n; i++) r.update(none);
    }

    static void untilMenu(Rpg r) {
        Input none = new Input();
        for (int i = 0; i < 3000 && !(r.phase == Rpg.P_MENU && r.cur != null && r.cur.hero && r.phaseT > 10); i++) {
            if (r.phase == Rpg.P_ACT && r.act instanceof Rpg.FoeAttack) r.bot = new Rpg.Bot(1, 1, 3);
            r.update(none);
            r.bot = null;
        }
    }

    static void shot(Game g, Shot s, String name) {
        g.render();
        s.save(name);
    }

    public static void run(Game g, Shot shot) {
        RpgFoe.init();
        String only = System.getProperty("rpgOnly", "");
        if (only.isEmpty() || only.contains("flow")) flow(g);
        if (only.isEmpty() || only.contains("screens")) screens(g, shot);
        if (only.isEmpty() || only.contains("defence")) defence(g);
        if (only.isEmpty() || only.contains("bots")) bots(g);
    }

    static void tap(Game g, float x, float y) {
        g.touch.down(1, x, y);
        g.touch.up(1);
        for (int i = 0; i < 30; i++) g.tick();
    }

    static void key(Game g, int k) {
        if (k == 0) g.input.keyA = true;
        else if (k == 1) g.input.keyB = true;
        else g.input.keyC = true;
        g.tick();
        g.input.keyA = g.input.keyB = g.input.keyC = false;
        for (int i = 0; i < 8; i++) g.tick();
    }

    /** The real way in: taps and keys through the game, from the title to a battle and back. */
    static void flow(Game g) {
        g.go(Game.TITLE, 0);
        for (int i = 0; i < 80; i++) g.tick();
        tap(g, g.W / 2f + 140, 108); // BATTAGLIA, the third button
        tap(g, g.W / 2f, 40 + 52 + 20); // COMBATTIMENTO RPG
        System.out.println("flow: after RPG screen " + g.screen + " (13 = rpg setup), step " + g.rmenu.step);
        tap(g, 2 + 40 + (g.W / 2f - 40 * 6) + 80 * 4, 80); // Paolo's card: the team is Mattia + Paolo
        int[] team = g.rmenu.cfg.team;
        tap(g, g.W - 50, g.H - 16); // AVANTI
        tap(g, g.W / 2f - 9 * 15 + 30 * 6 + 14, 34 + 14); // the fire spirit
        tap(g, g.W - 50, g.H - 16); // AVANTI
        tap(g, g.W - 50, g.H - 16); // COMBATTI
        for (int i = 0; i < 60; i++) g.tick();
        System.out.println("flow: team " + java.util.Arrays.toString(team) + ", foes " + java.util.Arrays.toString(g.rmenu.cfg.foes) + ", screen " + g.screen
                + " (14 = rpg battle), rpg " + (g.rpg != null));
        Rpg r = g.rpg;
        for (int i = 0; i < 2000 && !(r.phase == Rpg.P_MENU && r.cur.hero && r.phaseT > 10); i++) {
            if (r.phase == Rpg.P_ACT) r.bot = new Rpg.Bot(1, 1, 1);
            g.tick();
            r.bot = null;
        }
        Rpg.Unit me = r.cur;
        int foeHp = 0;
        for (Rpg.Unit f : r.foes) foeHp += f.hp;
        key(g, me.btn()); // ATTACCO
        System.out.println("flow: " + me.name + " chose a block: phase " + r.phase + " (2 = target)");
        key(g, 2); // back
        System.out.println("flow: C goes back: phase " + r.phase + " (1 = menu)");
        // tap the block on the right of the chosen one twice: it turns, then it is chosen
        int n = r.blocks(me).length;
        int[] rr = r.blockRect((r.block + 2) % n, n);
        tap(g, rr[0] + 9, rr[1] + 9);
        int sel = r.block;
        rr = r.blockRect(sel, n);
        tap(g, rr[0] + 9, rr[1] + 9);
        System.out.println("flow: tapped block " + Rpg.BLOCK_NAME[r.blocks(me)[sel]] + ": phase " + r.phase + " (3 = items)");
        key(g, 2);
        r.block = 0;
        key(g, me.btn());
        key(g, me.btn()); // the target
        for (int i = 0; i < 400 && r.phase == Rpg.P_ACT && r.act != null && r.act.cues.isEmpty(); i++) g.tick();
        // press right on the first cue
        if (r.act != null && !r.act.cues.isEmpty()) {
            Rpg.Cue c = r.act.cues.get(0);
            while (r.act != null && r.act.t + 1 < c.at) g.tick();
            key(g, c.btn);
            System.out.println("flow: timed press graded " + c.grade + " (2 = excellent)");
        }
        for (int i = 0; i < 300 && r.phase == Rpg.P_ACT; i++) g.tick();
        int foeHp2 = 0;
        for (Rpg.Unit f : r.foes) foeHp2 += f.hp;
        System.out.println("flow: the opponents went from " + foeHp + " to " + foeHp2 + " PV");
        // pause and give up
        g.input.keyPause = true;
        g.tick();
        g.input.keyPause = false;
        for (int i = 0; i < 5; i++) g.tick();
        System.out.println("flow: paused " + r.paused);
        g.input.keyAy = 1;
        g.tick();
        g.input.keyAy = 0;
        g.tick();
        key(g, 0);
        for (int i = 0; i < 60; i++) g.tick();
        System.out.println("flow: gave up: screen " + g.screen + " (13 = rpg setup)");
    }

    static void screens(Game g, Shot shot) {
        // the menus
        g.go(Game.BSETUP, BattleMenu.S_TYPE);
        for (int i = 0; i < 40; i++) g.tick();
        shot(g, shot, "rpg_0_type");
        g.go(Game.RSETUP, RpgMenu.S_TEAM);
        for (int i = 0; i < 40; i++) g.tick();
        g.rmenu.cfg.team = new int[]{0, 4};
        shot(g, shot, "rpg_1_team");
        g.rmenu.step = RpgMenu.S_FOES;
        g.rmenu.cfg.foes = new int[]{0, 2, RpgFoe.FIRST_BOSS};
        g.rmenu.cursor = 2;
        shot(g, shot, "rpg_2_foes");
        g.rmenu.step = RpgMenu.S_ARENA;
        shot(g, shot, "rpg_3_arena");
        // a battle: two heroes against three
        Rpg r = battle(g, new int[]{0, 4}, new int[]{0, 2, 6}, 1, 7);
        frames(r, 20);
        shot(g, shot, "rpg_4_intro");
        untilMenu(r);
        shot(g, shot, "rpg_5_menu");
        r.block = 1;
        shot(g, shot, "rpg_5b_menu_hammer");
        r.openTarget(Rpg.HAM);
        shot(g, shot, "rpg_6_target");
        r.phase = Rpg.P_ITEMS;
        shot(g, shot, "rpg_7_items");
        r.phase = Rpg.P_COMBOS;
        shot(g, shot, "rpg_8_combos");
        // the hammer, raised
        r.phase = Rpg.P_MENU;
        Rpg.Unit tg = r.foes.get(2);
        r.start(r.new ActHammer(r.cur, tg));
        Input none = new Input();
        for (int i = 0; i < 200 && !(((Rpg.ActHammer) r.act).st == 1 && r.act.t > ((Rpg.ActHammer) r.act).t1 + 30); i++) r.update(none);
        shot(g, shot, "rpg_9_hammer");
        while (r.act != null) r.update(none);
        // an enemy attack coming
        r.phase = Rpg.P_ACT;
        r.act = r.new FoeAttack(r.foes.get(0), RpgFoe.CHARGE, r.heroes.get(0));
        for (int i = 0; i < 300 && r.threats.isEmpty(); i++) r.update(none);
        frames(r, 12);
        shot(g, shot, "rpg_10_charge");
        while (r.act != null) r.update(none);
        // specials and combined attacks, half way
        String[] nm = {"ssj", "henchmen", "midas", "totem", "supershot", "bucket"};
        for (int h = 0; h < 6; h++) {
            Rpg q = battle(g, new int[]{h, (h + 1) % 6}, new int[]{0, 3, 9}, 1, 11 + h);
            untilMenu(q);
            q.cur.pa = 99;
            q.start(q.special(q.cur, q.foes.get(1)));
            for (int i = 0; i < 70; i++) q.update(none);
            if (h == 3) { // hold the button for the totem bar
                Input hold = new Input();
                hold.keyA = hold.keyB = true;
                hold.latch(null);
                for (int i = 0; i < 30; i++) q.update(hold);
            }
            shot(g, shot, "rpg_11_" + nm[h]);
        }
        String[] cn = {"arancino", "toss", "ape"};
        for (int k = 0; k < 3; k++) {
            Rpg q = battle(g, new int[]{2, 3}, new int[]{1, 4, 7}, 1, 31 + k);
            untilMenu(q);
            q.heroes.get(0).pa = q.heroes.get(1).pa = 30;
            q.start(q.combo(k, q.cur, q.partner(q.cur), q.foes.get(0)));
            for (int i = 0; i < (k == 2 ? 80 : 60); i++) q.update(none);
            shot(g, shot, "rpg_12_" + cn[k]);
        }
        // bosses and heroes as opponents
        Rpg b = battle(g, new int[]{5}, new int[]{RpgFoe.FIRST_BOSS + 3, RpgFoe.FIRST_HERO + 1}, 2, 41);
        untilMenu(b);
        shot(g, shot, "rpg_13_boss");
        Rpg all = battle(g, new int[]{1, 3}, new int[]{RpgFoe.FIRST_BOSS + 11, RpgFoe.FIRST_BOSS + 10, RpgFoe.FIRST_BOSS + 5, RpgFoe.FIRST_BOSS + 9}, 1, 42);
        untilMenu(all);
        shot(g, shot, "rpg_14_bosses");
        // the end of a battle
        Rpg w = battle(g, new int[]{0, 1}, new int[]{0}, 0, 50);
        w.bot = new Rpg.Bot(1, 1, 5);
        for (int i = 0; i < 20000 && !(w.phase >= Rpg.P_WIN && w.phaseT > 80); i++) w.update(none);
        w.bot = null;
        shot(g, shot, "rpg_15_win");
    }

    /** Every attack: a hero who does nothing is hit; one who jumps or swings at the right time is not. */
    static void defence(Game g) {
        int[] foeFor = {0, 1, 3, 3, 5, 4, 2, 6, 7, RpgFoe.FIRST_BOSS + 5};
        int ok = 0, n = 0;
        for (int pat = 0; pat <= RpgFoe.BOOMER; pat++) {
            int[] res = new int[2];
            int[] how = new int[2];
            for (int mode = 0; mode < 2; mode++) {
                Rpg r = battle(g, new int[]{3, 1}, new int[]{foeFor[pat]}, 1, 100 + pat);
                untilMenu(r);
                Rpg.Unit h = r.heroes.get(0);
                h.hp = h.maxHp = 999;
                Rpg.Unit f = r.foes.get(0);
                f.hp = f.maxHp = 999;
                int hp0 = h.hp + r.heroes.get(1).hp;
                r.phase = Rpg.P_ACT;
                r.act = r.new FoeAttack(f, pat, h);
                if (mode == 1) r.bot = new Rpg.Bot(1, 1, 9);
                int c0 = r.countered, d0 = r.dodged;
                Input none = new Input();
                for (int i = 0; i < 1200 && r.act != null; i++) r.update(none);
                res[mode] = hp0 - h.hp - r.heroes.get(1).hp;
                how[mode] = (r.countered - c0) * 100 + (r.dodged - d0);
            }
            n++;
            boolean good = res[0] > 0 && res[1] == 0;
            if (good) ok++;
            System.out.println(String.format("%-18s doing nothing: -%d PV; defending well: -%d PV (%d counters, %d dodges)%s", RpgFoe.PAT_NAME[pat], res[0], res[1],
                    how[1] / 100, how[1] % 100, good ? "" : "   <-- CHECK"));
        }
        System.out.println("defence: " + ok + "/" + n + " attacks can be fully avoided and hurt when ignored");
    }

    static void bots(Game g) {
        int[][][] cases = {
                {{0}, {0, 0}}, {{1}, {2, 3}}, {{2}, {4, 5, 0}}, {{3}, {6}}, {{4}, {7, 8}}, {{5}, {9, 10, 11}},
                {{0, 1}, {12, 13, 14, 15}}, {{2, 3}, {RpgFoe.FIRST_BOSS}}, {{4, 5}, {RpgFoe.FIRST_BOSS + 3}},
                {{0, 4}, {RpgFoe.FIRST_BOSS + 9}}, {{1, 2}, {RpgFoe.FIRST_HERO, RpgFoe.FIRST_HERO + 3}}, {{3, 5}, {RpgFoe.FIRST_BOSS + 11, 1}},
        };
        float[] skills = {1f, 0.6f, 0.2f};
        long totalFrames = 0;
        int battles = 0, stuck = 0;
        for (int[][] c : cases) {
            StringBuilder line = new StringBuilder();
            for (float sk : skills) {
                int wins = 0, rounds = 0, runs = 6;
                for (int s = 0; s < runs; s++) {
                    Rpg r = battle(g, c[0], c[1], 1, 1000 + s * 17 + c[1][0]);
                    r.bot = new Rpg.Bot(sk, sk, 77 + s);
                    Input none = new Input();
                    int f = 0;
                    for (; f < 60 * 60 * 15 && r.phase < Rpg.P_WIN; f++) r.update(none);
                    battles++;
                    totalFrames += f;
                    if (r.phase < Rpg.P_WIN) {
                        stuck++;
                        System.out.println("STUCK: phase " + r.phase + " act " + (r.act == null ? null : r.act.getClass().getSimpleName()) + " cur " + (r.cur == null ? null : r.cur.name));
                    }
                    if (r.outcome == 1) wins++;
                    rounds += r.round;
                }
                line.append(String.format("  skill %.1f: won %d/%d, %.1f rounds", sk, wins, runs, rounds / (float) runs));
            }
            StringBuilder who = new StringBuilder();
            for (int h : c[0]) who.append(Hero.ALL[h].first()).append(' ');
            who.append("vs");
            for (int f : c[1]) who.append(' ').append(RpgFoe.ROSTER[f].name);
            System.out.println(who + "\n   " + line);
        }
        System.out.println(String.format("bots: %d battles, %d stuck, %.0f s of play on average", battles, stuck, totalFrames / 60f / battles));
    }
}
