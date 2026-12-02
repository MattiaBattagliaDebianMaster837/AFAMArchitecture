package it.pixelquest.core;

/**
 * The RPG story from the beginning to the end, played by a test driver: it goes to each place of the story
 * (teleporting: that every place can be walked to is checked by tools/genquest.py), talks, opens, hits the levers,
 * shoots the targets, fights every enemy of every room with the battle bot, and says how it went: the levels at each
 * boss, the battles lost, the pieces of the Arancina, the ending. Then screenshots of the main moments.
 */
public final class QuestCheck {
    public interface Shot {
        void save(String name);
    }

    static Game g;
    static Quest q;
    static final Input none = new Input();
    static int lost, battles;
    static float skill = 0.7f;

    static void tick(int n) {
        for (int i = 0; i < n; i++) {
            if (q.mode == Quest.M_BATTLE && q.rpg != null && q.rpg.bot == null) q.rpg.bot = new Rpg.Bot(skill, skill, battles * 31L + 7);
            if (q.mode == Quest.M_GAMEOVER) { // lost: the same battle again
                lost++;
                q.party = q.snapshot.copy();
                q.mode = Quest.M_FIELD;
                q.battle(q.battleEnt, q.battleGrp, q.battleFirst);
            }
            q.update(none);
        }
    }

    /** until the story stops: no dialogue, no script, back on the map */
    static void settle() {
        for (int i = 0; i < 200000; i++) {
            if (q.mode == Quest.M_FIELD && !q.busy() && q.fadeDir == 0) return;
            if (q.mode == Quest.M_ENDING) return;
            int m = q.mode;
            tick(1);
            if (m == Quest.M_BATTLE_IN) battles++;
        }
        throw new IllegalStateException("stuck in mode " + q.mode + " script " + (q.scr != null ? q.scr[Math.max(0, q.pc - 1)] : null) + " room " + q.room.id);
    }

    static void at(int tx, int ty, int dir) {
        q.lead.x = q.part.x = tx * 16 + 8;
        q.lead.y = q.part.y = ty * 16 + 12;
        q.lead.dir = dir;
        q.trN = 0;
        q.snapCam();
    }

    static void walk(int tx, int ty) {
        char c = q.at(tx, ty);
        if (QuestArt.solid(c) || c == '_') System.out.println("  FAIL " + q.room.id + ": the place at " + tx + "," + ty + " can't be walked on (" + c + ")");
        at(tx, ty, q.lead.dir);
        tick(3);
        settle();
    }

    static void press(int dir, int tx, int ty, boolean a) {
        at(tx, ty, dir);
        tick(1);
        none.keyA = a;
        none.latch(null);
        q.update(none);
        none.keyA = false;
        none.latch(null);
        settle();
    }

    static void talk(int tx, int ty) { // from below, facing up
        press(1, tx, ty + 1, true);
    }

    static void action(int act, int dir, int tx, int ty) {
        at(tx, ty, dir);
        q.action = act;
        tick(2);
        settle();
        for (int i = 0; i < 40 && q.waterCd > 0; i++) q.update(none);
        at(tx, ty, dir);
        q.useAction();
        if (Boolean.getBoolean("questDebug")) System.out.println("    action " + act + " at " + tx + "," + ty + " drops " + q.drops.size() + " cd " + q.waterCd + " mode " + q.mode + " busy " + q.busy() + " part " + q.part.x + "," + q.part.y + " lead " + q.lead.x + "," + q.lead.y);
        for (int i = 0; i < 80 && (!q.drops.isEmpty() || q.swingT < 20 || q.superT >= 0); i++) {
            q.update(none);
            if (Boolean.getBoolean("questDebug") && !q.drops.isEmpty()) { float[] d = q.drops.get(0); System.out.println("      drop " + d[0] + "," + d[1] + " mode " + q.mode + " busy " + q.busy()); }
        }
        settle();
    }

    static void fightAll() {
        for (Quest.Ent e : new java.util.ArrayList<>(q.ents)) {
            if (e.kind != Quest.K_FOE || !e.on()) continue;
            q.battle(e, e.grp, (battles % 3 == 0) ? 1 : 0);
            settle();
        }
    }

    static void expect(boolean ok, String what) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what);
    }

    static String levels() {
        return "Mattia LV " + q.party.lvl[0] + ", Giuseppe LV " + q.party.lvl[1] + ", " + q.party.coins + " coins";
    }

    static void boss(String name, int tx, int ty) {
        // a player drinks at the fountain before a boss, if there is one
        for (String row : q.room.rows) if (row.indexOf('h') >= 0) q.party.full();
        int before = lost;
        String lv = levels();
        walk(tx, ty);
        System.out.println("  boss " + name + " with " + lv + ": " + (lost == before ? "won at once" : "lost " + (lost - before) + " times before winning"));
    }

    public static void run(Game game, Shot shot) {
        g = game;
        String sk = System.getProperty("questSkill");
        if (sk != null) skill = Float.parseFloat(sk);
        // from the title, with taps: STORIA RPG (the middle button), then a new adventure
        g.go(Game.TITLE, 0);
        for (int i = 0; i < 80; i++) g.tick();
        g.touch.down(1, g.W / 2f, 108);
        g.touch.up(1);
        for (int i = 0; i < 40; i++) g.tick();
        expect(g.screen == Game.QUEST && g.quest != null && g.quest.mode == Quest.M_TITLE, "the title's STORIA RPG button opens the RPG story");
        q = g.quest;
        int[] nb = q.titleBtn(0);
        g.touch.down(1, nb[0] + nb[2] / 2f, nb[1] + 8);
        g.touch.up(1);
        for (int i = 0; i < 20; i++) g.tick();
        expect(q.mode == Quest.M_PAGE, "NUOVA AVVENTURA starts the story (the first page)");
        // on the map: A makes Mattia jump, B Giuseppe, S changes the action, the pause opens the menu
        q.fast = true;
        settle();
        q.fast = false;
        g.input.keyA = true;
        g.tick();
        g.input.keyA = false;
        boolean jumpA = q.lead.air;
        g.input.keyB = true;
        g.tick();
        g.input.keyB = false;
        boolean jumpB = q.part.air;
        for (int i = 0; i < 40; i++) g.tick();
        q.abilities = 3;
        q.action = 0;
        g.input.keyS = true;
        g.tick();
        g.input.keyS = false;
        boolean act = q.action == 1;
        g.input.keyPause = true;
        g.tick();
        g.input.keyPause = false;
        g.tick();
        expect(jumpA && jumpB && act && q.mode == Quest.M_MENU, "A jumps Mattia, B jumps Giuseppe, S changes the action, pause opens the menu");
        q.mode = Quest.M_FIELD;
        physics();
        q.room = null;
        q.enter();
        if (shot != null) shots(shot);
        q.fast = true;
        q.newGame();
        settle();
        System.out.println("prologue: " + levels());
        expect(q.flags[3] && q.flags[QuestData.F_GUIDE], "the theft, Polverino beaten, Orlandino with us");
        talk(4, 7);
        expect(q.party.items[0] >= 2, "nonna Pina's arancini");
        walk(31, 11);
        expect(q.room.id.equals("capo_lungomare"), "to the seafront");
        fightAll();
        talk(31, 2);
        expect((q.abilities & Quest.AB_HAMMER) != 0, "the hammer from the chest");
        action(0, 3, 37, 7);
        action(0, 3, 37, 8);
        expect(q.at(38, 7) == '.' && q.at(38, 8) == '.', "the cracked boulders broken");
        walk(43, 7);
        expect(q.room.id.equals("capo_molo"), "to the pier");
        talk(11, 5);
        fightAll();
        boss("Re Cinghialone", 24, 7);
        expect(q.room.id.equals("paceco_strada"), "the bus to Paceco");
        talk(13, 5);
        expect((q.abilities & Quest.AB_SUPER) != 0, "Paolo's big jump");
        at(18, 3, 1);
        q.lead.z = 40;
        q.apex(q.lead);
        settle();
        expect(q.party.owned[7], "the high block in the fence: football boots");
        fightAll();
        walk(45, 7);
        expect(q.room.id.equals("paceco_borgo"), "to the village");
        walk(33, 7);
        expect(q.room.id.equals("saline"), "to the salt pans");
        fightAll();
        action(0, 1, 11, 4);
        action(0, 0, 28, 14);
        action(0, 1, 41, 5);
        expect(q.flags[23] && q.flags[24] && q.flags[25], "three levers, three sluices open");
        talk(28, 2);
        boss("Scarabeo delle Saline", 46, 8);
        expect(q.pieces == 1, "the first piece");
        walk(1, 8);
        walk(0, 8);
        expect(q.room.id.equals("paceco_borgo"), "out of the salt pans, back to the village");
        walk(21, 13);
        expect(q.room.id.equals("naso_bosco"), "the bus to Naso");
        talk(7, 6);
        expect((q.abilities & Quest.AB_WATER) != 0, "the water pistol from Andrea");
        fightAll();
        action(2, 3, 19, 8);
        action(2, 3, 19, 9);
        expect(q.at(21, 8) == '.' && q.at(21, 9) == '.', "the burning bushes put out");
        walk(43, 8);
        expect(q.room.id.equals("etna_pendici"), "up the Etna");
        fightAll();
        action(2, 1, 26, 6);
        action(2, 0, 41, 10);
        expect(q.flags[31] && q.flags[32], "both targets hit, both gates open");
        boss("Polverino (2)", 30, 8);
        walk(45, 8);
        boss("Lord Magmus", 13, 6);
        expect(q.pieces == 2 && q.room.id.equals("palermo_ballaro"), "the second piece, the train to Palermo");
        talk(10, 7);
        walk(18, 2);
        expect(q.room.id.equals("unipa_corridoi"), "into Unipa");
        fightAll();
        action(0, 2, 4, 8);
        action(2, 1, 37, 5);
        expect(q.flags[42] && q.flags[43], "the lever and the target: the way to the library");
        walk(19, 2);
        boss("Prof. Principato", 13, 9);
        expect(q.pieces == 3 && q.room.id.equals("trapani_mura"), "the third piece, Garbo, to Trapani");
        fightAll();
        action(2, 1, 35, 8);
        expect(q.flags[50], "the target over the sea");
        boss("Re Tonno", 42, 7);
        expect(q.pieces == 0 && q.flags[52] && q.room.id.equals("torre"), "the fourth piece... stolen by the Conte; the cable car to the tower");
        fightAll();
        action(0, 1, 32, 4);
        action(2, 0, 31, 12);
        expect(q.flags[60] && q.flags[61], "the tower's two gates open");
        boss("Polverino (3)", 16, 8);
        walk(19, 1);
        expect(q.room.id.equals("torre_cima"), "to the top of the tower");
        boss("Conte Scirocco (two forms)", 12, 10);
        expect(q.mode == Quest.M_ENDING && q.flags[Quest.F_DONE], "the ending");
        System.out.println("story: " + battles + " battles, " + lost + " lost, " + levels() + ", play time on the frames counter " + q.frames / 60 + " s");
        // the save, and loading it back
        String s = q.serialize();
        Quest q2 = new Quest(g);
        expect(q2.load(s) && q2.party.lvl[0] == q.party.lvl[0] && q2.flags[52] && q2.party.coins == q.party.coins, "saved and loaded back (" + s.length() + " characters)");
    }

    /** walk right holding the stick, jump (A, or C for the big jump) at x, keep walking; where does Mattia end up? */
    static float run(String room, int tx, int ty, float jumpAt, boolean big, boolean partnerB) {
        q.scr = null;
        q.talking = false;
        q.enterRoom(room, tx, ty, false);
        q.mode = Quest.M_FIELD;
        q.graceT = 9999;
        q.abilities = 7;
        q.action = 1;
        Input in = new Input();
        boolean jumped = false, bJ = false;
        for (int f = 0; f < 160; f++) {
            in.keyAx = 1;
            in.keyA = !big && !jumped && q.lead.x >= jumpAt;
            in.keyC = big && !jumped && q.lead.x >= jumpAt;
            if (in.keyA || in.keyC) jumped = true;
            in.keyB = partnerB && !bJ && q.stuck;
            if (in.keyB) bJ = true;
            in.latch(null);
            q.update(in);
            for (Quest.Ent e : q.ents) if (e.kind == Quest.K_FOE) e.stun = 99;
        }
        return q.lead.x;
    }

    static void physics() {
        // the seafront: the stream at column 10; Giuseppe is left behind until B
        float x = run("capo_lungomare", 7, 8, 9 * 16 + 4, false, false);
        boolean partLeft = q.part.x < 10 * 16;
        float x2 = run("capo_lungomare", 7, 8, 9 * 16 + 4, false, true);
        expect(x > 11 * 16 && x2 > 11 * 16 && partLeft && q.part.x > 11 * 16, "a jump (A) crosses the stream; Giuseppe waits at the edge until B, then jumps it too");
        // the canal two tiles wide on the road to Paceco (columns 23-24)
        float n = run("paceco_strada", 19, 8, 22 * 16 + 2, false, false);
        float b = run("paceco_strada", 19, 8, 22 * 16 + 2, true, false);
        expect(n < 25 * 16 && b > 25 * 16, "the wide canal: a normal jump falls short (x " + (int) n + "), the big jump gets over (x " + (int) b + ")");
    }

    // ------------------------------------------------------------------ pictures
    static void snap(Shot shot, String name) {
        g.render();
        shot.save(name);
    }

    static void shots(Shot shot) {
        q.fast = false;
        for (int i = 0; i < 60; i++) g.tick();
        snap(shot, "q_00_title");
        q.newGame();
        // through the pages, to the Conte
        for (int i = 0; i < 3000; i++) {
            if (q.mode == Quest.M_PAGE && q.modeT > 40) {
                none.keyA = true;
                none.latch(null);
                q.update(none);
                none.keyA = false;
                none.latch(null);
            }
            q.update(none);
            if (i == 20) snap(shot, "q_01_page");
            if (q.talking && q.talkWho != null && q.talkWho.equals("C")) break;
            if (q.talking && q.modeT > 4) {
                none.keyA = true;
                none.latch(null);
                q.update(none);
                none.keyA = false;
                none.latch(null);
            }
        }
        for (int i = 0; i < 90; i++) q.update(none);
        snap(shot, "q_02_conte");
        q.fast = true;
        settle();
        q.fast = false;
        for (int i = 0; i < 20; i++) q.update(none);
        snap(shot, "q_03_piazza");
        q.enterRoom("capo_lungomare", 8, 8, false);
        for (int i = 0; i < 30; i++) q.update(none);
        q.lead.dir = 3;
        snap(shot, "q_04_lungomare");
        q.abilities = 7;
        q.action = 0;
        q.swingT = 4;
        q.lead.dir = 3;
        snap(shot, "q_05_hammer");
        q.swingT = 99;
        // a battle against the crab on the seafront
        Quest.Ent foe = null;
        for (Quest.Ent e : q.ents) if (e.kind == Quest.K_FOE) foe = e;
        q.battle(foe, foe.grp, 1);
        for (int i = 0; i < 200; i++) q.update(none);
        snap(shot, "q_06_battle");
        q.rpg.bot = new Rpg.Bot(1, 1, 3);
        for (int i = 0; i < 20000 && q.mode == Quest.M_BATTLE; i++) q.update(none);
        for (int i = 0; i < 50; i++) q.update(none);
        snap(shot, "q_07_victory");
        q.mode = Quest.M_MENU;
        q.menuTab = 0;
        snap(shot, "q_08_menu");
        q.menuTab = 2;
        q.party.owned[2] = q.party.owned[6] = true;
        q.party.gear[0][0] = 2;
        snap(shot, "q_09_clothes");
        q.mode = Quest.M_FIELD;
        q.shopId = "palermo";
        q.mode = Quest.M_SHOP;
        q.party.coins = 300;
        snap(shot, "q_10_shop");
        q.mode = Quest.M_FIELD;
        q.lvlQueue.clear();
        q.lvlQueue.add(5);
        q.mode = Quest.M_LEVELUP;
        q.lvlStage = 1;
        q.lvlSel = 2;
        snap(shot, "q_11_levelup");
        q.lvlQueue.clear();
        q.mode = Quest.M_FIELD;
        String[][] places = {{"saline", "12", "9"}, {"etna_pendici", "24", "9"}, {"palermo_ballaro", "19", "12"}, {"unipa_corridoi", "20", "7"},
                {"trapani_mura", "17", "8"}, {"torre", "18", "9"}, {"naso_bosco", "10", "8"}, {"paceco_borgo", "16", "9"}};
        for (String[] p : places) {
            q.scr = null;
            q.enterRoom(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2]), false);
            q.abilities = 7;
            for (int i = 0; i < 30; i++) q.update(none);
            q.scr = null;
            q.talking = false;
            snap(shot, "q_20_" + p[0]);
        }
        // a dialogue in the field
        q.enterRoom("paceco_strada", 13, 7, false);
        q.runScript("paolo1", -1);
        for (int i = 0; i < 80; i++) q.update(none);
        snap(shot, "q_30_talk");
        q.scr = null;
        q.talking = false;
        q.enterRoom("torre_cima", 14, 12, false);
        q.runScript("ev_finale", -1);
        for (int i = 0; i < 80; i++) q.update(none);
        snap(shot, "q_31_finale");
        q.scr = null;
        q.talking = false;
        q.mode = Quest.M_ENDING;
        q.endingT = 300;
        snap(shot, "q_32_ending");
        q.mode = Quest.M_FIELD;
        q.room = null;
        q.enter();
        for (int i = 0; i < 5; i++) q.update(none);
    }
}
