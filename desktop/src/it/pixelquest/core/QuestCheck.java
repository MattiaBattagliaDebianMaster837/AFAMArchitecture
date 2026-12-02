package it.pixelquest.core;

/**
 * The RPG story "Il Segnale del Tempo" from the beginning to the end, played by a test driver: it goes to each place
 * of the story (teleporting: that every place can be walked to is checked by tools/genquest.py), talks, opens, hits
 * the levers, blows the hot air, sends the little ones through the tunnels, drives Andrea Gigante, travels between
 * 2012 and 2026, fights every enemy of every room with the battle bot, does the side quests and says how it went:
 * the levels at each boss, the battles lost, the ending. Then screenshots of the main moments.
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
                if (Boolean.getBoolean("questLosses")) System.out.println("    lost " + q.battleGrp.id + " in " + q.room.id + " at " + levels());
                q.party = q.snapshot.copy();
                q.party.full(); // as the game's "try again" does
                q.mode = Quest.M_FIELD;
                q.battle(q.battleEnt, q.battleGrp, q.battleFirst);
            }
            q.update(none);
        }
    }

    /** until the story stops: no dialogue, no script, back on the map */
    static void settle() {
        int calm = 0;
        for (int i = 0; i < 400000; i++) {
            if (q.mode == Quest.M_FIELD && !q.busy() && q.fadeDir == 0) {
                if (++calm > 3) return; // a few quiet frames: an event where the heroes arrived starts on the next one
            } else calm = 0;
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
        q.lead.z = q.part.z = 0;
        q.lead.air = q.part.air = false;
        q.lead.dir = dir;
        q.trN = 0;
        q.snapCam();
    }

    static void walk(int tx, int ty) {
        char c = q.at(tx, ty);
        if (!q.room.giant && (QuestArt.solid(c) && !(c == 'u' && q.split) || c == '_'))
            System.out.println("  FAIL " + q.room.id + ": the place at " + tx + "," + ty + " can't be walked on (" + c + ")");
        at(tx, ty, q.lead.dir);
        tick(3);
        settle();
    }

    static void key(char k) {
        none.keyA = k == 'A';
        none.keyB = k == 'B';
        none.keyC = k == 'C';
        none.keyS = k == 'S';
        none.latch(null);
        q.update(none);
        none.keyA = none.keyB = none.keyC = none.keyS = false;
        none.latch(null);
    }

    static void press(int dir, int tx, int ty) {
        at(tx, ty, dir);
        tick(1);
        key('A');
        settle();
    }

    static void talk(int tx, int ty) { // from below, facing up
        press(1, tx, ty + 1);
    }

    static void action(int act, int dir, int tx, int ty) {
        at(tx, ty, dir);
        q.action = act;
        tick(2);
        settle();
        for (int i = 0; i < 40 && q.waterCd > 0; i++) q.update(none);
        at(tx, ty, dir);
        q.action = act;
        q.useAction();
        for (int i = 0; i < 80 && (!q.drops.isEmpty() || q.swingT < 20 || q.superT >= 0); i++) q.update(none);
        settle();
    }

    /** the little ones get off (from where the big ones stand) */
    static void kidsOff(int tx, int ty, int dir) {
        action(Quest.A_KIDS, dir, tx, ty);
        expect(q.split, "the little ones get off in " + q.room.id);
    }

    static void kidsBack() {
        q.action = Quest.A_JOIN;
        q.useAction();
        settle();
    }

    /** Andrea Gigante: a punch (A) or a breath of fire (B) from a place, looking one way */
    static void giant(char k, int dir, int tx, int ty) {
        at(tx, ty, dir);
        tick(2);
        for (int i = 0; i < 40 && (q.waterCd > 0 || q.swingT < 22); i++) q.update(none);
        at(tx, ty, dir);
        key(k);
        for (int i = 0; i < 80 && (!q.drops.isEmpty() || q.swingT < 20); i++) q.update(none);
        settle();
    }

    static void inside() {
        key('S');
        settle();
    }

    static void fightAll() {
        for (Quest.Ent e : new java.util.ArrayList<>(q.ents)) {
            if (e.kind != Quest.K_FOE || !e.on()) continue;
            q.battle(e, e.grp, (battles % 3 == 0) ? 1 : 0);
            settle();
        }
    }

    static int fails;

    static void expect(boolean ok, String what) {
        if (!ok) fails++;
        System.out.println((ok ? "  ok   " : "  FAIL ") + what);
    }

    static String levels() {
        return "Mattia LV " + q.party.lvl[0] + ", Giuseppe LV " + q.party.lvl[1] + ", " + q.party.coins + " coins";
    }

    static void boss(String name, int tx, int ty) {
        q.party.full(); // a player gets ready before a boss: the fountain, the snacks, the save book
        int before = lost;
        String lv = levels();
        walk(tx, ty);
        System.out.println("  boss " + name + " with " + lv + ": " + (lost == before ? "won at once" : "lost " + (lost - before) + " times before winning"));
    }

    static void in(String room) {
        expect(q.room.id.equals(room), "now in " + room + (q.room.era > 0 ? " (" + q.room.era + ")" : "") + (q.room.id.equals(room) ? "" : " - but in " + q.room.id));
    }

    static void blockAbove(int tx, int ty) { // a jump under a block (the high ones need the big jump: z high enough)
        at(tx, ty + 1, 1);
        q.lead.x = tx * 16 + 8;
        q.lead.y = ty * 16 + 12;
        q.lead.z = 40;
        q.apex(q.lead);
        q.lead.z = 0;
        settle();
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
        story();
        String s = q.serialize();
        Quest q2 = new Quest(g);
        expect(q2.load(s) && q2.goal.equals(q.goal) && q2.party.lvl[0] == q.party.lvl[0] && q2.flags[52] && q2.party.coins == q.party.coins && q2.stickers == q.stickers,
                "saved and loaded back (" + s.length() + " characters)");
        System.out.println(fails == 0 ? "quest: all checks passed" : "quest: " + fails + " checks FAILED");
    }

    static void story() {
        q.fast = true;
        q.newGame();
        settle();
        System.out.println("prologo (Unipa, 2026): " + levels());
        expect(q.flags[10] && q.flags[QuestData.F_GUIDE], "the Brumanti come out of the machine, Rumore disappears, Bip comes with us");
        fightAll();
        walk(16, 2);
        in("corridoio26");
        talk(4, 8);
        expect((q.abilities & Quest.AB_HAMMER) != 0, "the hammer from the chest");
        action(Quest.A_HAMMER, 3, 9, 6);
        expect(q.at(10, 6) == '.', "the cracked plaster broken");
        blockAbove(22, 2);
        expect(q.stickers == 1, "a sticker in a block (1/6)");
        fightAll();
        walk(39, 6);
        in("lab26");
        talk(19, 4);
        walk(14, 6);
        in("faro12");
        expect(q.flags[11], "arrived in 2012 at the lighthouse");
        // ---------------------------------------------------------------- chapter 1: Capo d'Orlando 2012
        fightAll();
        walk(31, 11);
        in("spiaggia12");
        walk(15, 7);
        expect(q.flags[QuestData.F_KIDS] && q.flags[13], "the little Mattia and Giuseppe join (on the big ones' backs)");
        fightAll();
        kidsOff(26, 3, 3);
        walk(29, 2);
        action(Quest.A_KHAMMER, 3, 32, 2);
        expect(q.flags[100], "the little ones through the tunnel hit the lever with the toy hammer");
        talk(37, 1);
        expect(q.stickers == 2, "a sticker behind the tunnel (2/6)");
        kidsBack();
        expect(!q.split, "back on the big ones' backs");
        walk(39, 6);
        in("lido12");
        talk(14, 6);
        expect(q.flags[60], "the little Francesco's stickers");
        talk(6, 3);
        q.mode = Quest.M_FIELD;
        fightAll();
        walk(32, 0);
        in("paese12");
        expect(q.flags[14], "the little ones plant the carob seed by the canal");
        expect(q.goal.contains("FARO") && q.goal.contains("2026"), "the objective says where to go: back to the lighthouse, to 2026");
        blockAbove(8, 11);
        expect(q.stickers == 3, "a sticker in the square (3/6)");
        fightAll();
        // back to 2026 for the hairdryer: through the lighthouse's passage, the frozen Capo, the bus
        walk(12, 15);
        walk(0, 6);
        walk(0, 7);
        in("faro12");
        walk(12, 3);
        in("faro26");
        fightAll();
        walk(31, 11);
        in("paese26");
        expect(q.flags[17] && q.at(18, 2) == '=' && q.at(19, 3) == '=', "in 2026 the carob is huge: its branches are a bridge over the canal");
        talk(20, 11);
        expect(q.flags[62], "old Nonna Pina wants the mulberries of 2012");
        walk(19, 4);
        walk(0, 7);
        in("cortile26");
        walk(16, 2);
        walk(39, 6);
        in("lab26");
        walk(14, 5);
        expect((q.abilities & Quest.AB_BLOW) != 0, "Garbo's hairdryer: the hot air");
        walk(14, 6);
        in("faro12");
        walk(31, 11);
        walk(39, 6);
        walk(32, 0);
        in("paese12");
        talk(6, 12);
        expect(q.flags[63], "the mulberries of 2012 picked");
        action(Quest.A_BLOW, 3, 31, 7);
        action(Quest.A_BLOW, 3, 32, 7);
        expect(q.at(33, 7) == '.' && q.at(34, 7) == '.', "the hot air blows the fog wall away");
        walk(37, 7);
        in("molo12");
        fightAll();
        boss("Generale Grandine", 33, 11);
        expect(q.flags[15], "the scout ship stopped; Andrea Sapienza arrives from 2026");
        // the mulberries to the Nonna of 2026, and the crystal behind the ice of 2026
        walk(0, 2);
        walk(12, 15);
        walk(0, 6);
        walk(0, 7);
        walk(12, 3);
        walk(31, 11);
        in("paese26");
        talk(20, 11);
        expect(q.flags[64] && q.party.owned[9], "Nonna Pina's ice cream: the baker's gloves");
        action(Quest.A_BLOW, 3, 3, 4);
        talk(6, 4);
        expect(q.pieces == 1, "a crystal of time behind the ice (1/5)");
        walk(19, 4);
        walk(19, 1);
        walk(12, 0);
        in("faro26");
        walk(12, 3);
        walk(31, 11);
        walk(39, 6);
        walk(32, 0);
        // ---------------------------------------------------------------- chapter 2: the sleepy wood, inside Andrea
        walk(0, 7);
        in("bosco_ingresso12");
        expect(q.flags[20], "the little Paolo taken in a cocoon of fog");
        fightAll();
        talk(3, 6);
        expect((q.abilities & Quest.AB_SUPER) != 0, "the big jump from the chest");
        kidsOff(30, 6, 3);
        walk(34, 6);
        talk(38, 5);
        expect(q.stickers == 4, "a sticker in the little ones' corner (4/6)");
        kidsBack();
        walk(20, 1);
        walk(20, 0);
        in("bosco_cuore12");
        boss("Mago Sbadiglio", 16, 7);
        in("corpo_polmoni");
        expect(q.room.body, "Andrea Gigante breathed everyone in: inside his lungs");
        fightAll();
        action(Quest.A_HAMMER, 3, 12, 7);
        walk(35, 7);
        in("corpo_cervello");
        action(Quest.A_HAMMER, 1, 4, 4);
        action(Quest.A_HAMMER, 1, 28, 4);
        action(Quest.A_HAMMER, 1, 8, 12);
        expect(q.flags[101] && q.flags[102] && q.flags[103], "three nerves of the brain hit");
        walk(16, 2);
        in("gigante_bosco");
        expect(q.flags[QuestData.F_G_WALK], "Andrea Gigante walks: driven from inside");
        walk(17, 10);
        expect(q.flags[23], "a wall of boulders: Andrea can't move his arms");
        inside();
        in("corpo_cervello");
        walk(33, 7);
        in("corpo_braccio");
        fightAll();
        action(Quest.A_HAMMER, 3, 13, 6);
        kidsOff(19, 5, 1);
        walk(20, 3);
        walk(26, 3);
        walk(30, 4);
        walk(30, 7);
        action(Quest.A_KHAMMER, 2, 30, 9);
        expect(q.flags[105], "the little ones through two tunnels of muscle: the lever opens the gate");
        kidsBack();
        action(Quest.A_HAMMER, 3, 36, 6);
        walk(36, 5);
        in("gigante_bosco");
        expect(q.flags[QuestData.F_G_PUNCH], "Andrea Gigante punches");
        giant('A', 3, 18, 10);
        giant('A', 3, 19, 10);
        expect(q.at(20, 10) == '.' && q.at(21, 10) == '.', "the fist breaks the boulders");
        talk(27, 13);
        expect(q.pieces == 2, "Andrea Gigante opens a chest with two fingers: a crystal (2/5)");
        walk(31, 10);
        expect(q.flags[25], "the Trivella's wall of ice");
        inside();
        walk(16, 14);
        in("corpo_stomaco");
        fightAll();
        boss("Re dei Germi", 18, 9);
        in("gigante_bosco");
        expect(q.flags[QuestData.F_G_FIRE], "Andrea Gigante breathes fire");
        for (int y = 10; y <= 11; y++) {
            giant('B', 3, 32, y);
            giant('B', 3, 33, y);
        }
        expect(q.at(34, 10) == '.' && q.at(35, 10) == '.' && q.at(34, 11) == '.' && q.at(35, 11) == '.', "the fire melts the ice");
        boss("Trivella Brumante (giant)", 39, 10);
        in("bosco_cuore12");
        expect(q.flags[27], "the little Paolo is free");
        talk(17, 5);
        expect(q.flags[65], "Paolo lost his ball in the wood");
        walk(16, 15);
        kidsOff(30, 6, 3);
        walk(35, 7);
        expect(q.flags[66], "the little ones find Paolo's ball");
        kidsBack();
        walk(20, 1);
        walk(20, 0);
        talk(17, 5);
        expect(q.party.owned[7], "Paolo's football boots");
        // ---------------------------------------------------------------- chapter 3: the Etna, 2012 and 2026
        walk(16, 0);
        in("etna_pendici12");
        expect(q.flags[30], "the Brumanti drill the Etna; a river of lava in the way");
        fightAll();
        walk(33, 12);
        in("etna_pendici26");
        fightAll();
        action(Quest.A_BLOW, 1, 20, 6);
        expect(q.at(20, 5) == '.', "in 2026 the lava is frozen: the hot air opens the ice");
        kidsOff(28, 3, 3);
        walk(31, 3);
        talk(36, 2);
        expect(q.stickers == 5, "a sticker behind the frozen tunnel (5/6)");
        kidsBack();
        walk(20, 3);
        in("etna_cratere12");
        boss("Capitano Nevischio", 18, 8);
        in("gigante_etna");
        for (int x = 12; x <= 14; x++) giant('A', 3, x, 9);
        for (int x = 22; x <= 24; x++) {
            giant('B', 3, x, 9);
            giant('B', 3, x, 8);
        }
        expect(q.at(16, 9) == '.' && q.at(26, 9) == '.', "boulders and ice: the way to the Golem");
        boss("Golem di Brina (giant)", 32, 9);
        in("lab26");
        expect(!q.flags[QuestData.F_KIDS] && q.flags[34] && q.flags[35], "the twist: Rumore is the villain, the little ones taken; Garbo fades");
        // the crystal behind the fog of the corridor
        walk(0, 6);
        action(Quest.A_BLOW, 1, 17, 6);
        talk(16, 3);
        expect(q.pieces == 3, "the crystal behind the fog of the classroom (3/5)");
        walk(39, 6);
        // ---------------------------------------------------------------- chapter 4: the mother ship
        walk(22, 8);
        in("nave_hangar");
        fightAll();
        action(Quest.A_BLOW, 3, 12, 7);
        action(Quest.A_BLOW, 3, 25, 7);
        expect(q.at(14, 7) == '.' && q.at(27, 7) == '.', "ice and fog melted on the ship");
        talk(21, 3);
        expect(q.stickers == 6 && q.flags[QuestData.F_STICKERS], "the last sticker (6/6)");
        // the stickers to the little Francesco, in 2012, and back on the ship
        walk(1, 12);
        in("lab26");
        walk(14, 6);
        walk(31, 11);
        walk(39, 6);
        talk(14, 6);
        expect(q.flags[61] && q.party.owned[10], "the little Francesco's album is full: the sunglasses");
        walk(0, 6);
        walk(0, 7);
        walk(12, 3);
        walk(31, 11);
        walk(0, 7);
        walk(16, 2);
        walk(39, 6);
        walk(22, 8);
        in("nave_hangar");
        walk(41, 7);
        in("nave_prigioni");
        fightAll();
        action(Quest.A_HAMMER, 0, 9, 9);
        walk(7, 4);
        expect(q.flags[40] && q.flags[QuestData.F_KIDS], "the little ones are free and back on our backs");
        kidsOff(37, 8, 1);
        walk(35, 5);
        action(Quest.A_KHAMMER, 3, 35, 3);
        walk(31, 12);
        talk(34, 12);
        action(Quest.A_KHAMMER, 3, 35, 12);
        expect(q.flags[102] && q.flags[103] && q.pieces == 4, "the little ones in the vents: two levers and a crystal (4/5)");
        kidsBack();
        walk(17, 4);
        expect(q.flags[41], "the young Garbo is free");
        walk(39, 8);
        in("nave_ponte");
        boss("Regina Bruma", 17, 5);
        expect(q.flags[42], "the Regina is free of the crystal");
        // ---------------------------------------------------------------- the end: Unipa 2012, conquered
        in("gigante_unipa");
        for (int x = 15; x <= 17; x++) {
            giant('A', 3, x, 8);
            giant('A', 3, x, 9);
        }
        for (int x = 28; x <= 30; x++) {
            giant('B', 3, x, 8);
            giant('B', 3, x, 9);
        }
        boss("Castello di Nebbia (giant)", 37, 8);
        in("cortile12");
        fightAll();
        walk(16, 2);
        in("corridoio12");
        fightAll();
        walk(39, 6);
        in("lab12");
        boss("Dott. Rumore and Rumore Bianco", 14, 6);
        expect(q.mode == Quest.M_ENDING && q.flags[52], "the ending");
        System.out.println("story: " + battles + " battles, " + lost + " lost, " + levels() + ", stickers " + q.stickers + ", crystals " + q.pieces);
        // after the ending: back to 2026, the last crystal, the secret passage and its guardian
        q.mode = Quest.M_FIELD;
        q.enterRoom("cortile12", 18, 10, false);
        walk(33, 6);
        in("cortile26");
        walk(16, 2);
        walk(39, 6);
        in("lab26");
        q.party.lvl[0] = Math.max(q.party.lvl[0], 18); // a player who wants the superboss trains a little first
        q.party.lvl[1] = Math.max(q.party.lvl[1], 18);
        q.party.items[1] += 5;
        q.party.items[3] += 5;
        q.pieces = 4;
        q.give("crystal", 0, 0);
        settle();
        expect(q.flags[QuestData.F_CRYSTALS], "five crystals of time: the secret passage opens");
        walk(6, 8);
        in("segreto");
        boss("Guardiano del Tempo (secret)", 19, 7);
        expect(q.flags[69] && q.party.owned[4], "the guardian of time beaten: the paladin's armour");
    }

    /** walk holding the stick, a jump (A, or C for the big jump) at a place, keep walking: where does Mattia end up? */
    static float run(String room, int tx, int ty, float dx, float dy, float jumpAt, boolean big, boolean partnerB) {
        q.scr = null;
        q.talking = false;
        q.enterRoom(room, tx, ty, false);
        q.mode = Quest.M_FIELD;
        q.graceT = 9999;
        q.abilities = 7;
        q.action = Quest.A_SUPER;
        Input in = new Input();
        boolean jumped = false, bJ = false;
        for (int f = 0; f < 160; f++) {
            in.keyAx = dx;
            in.keyAy = dy;
            float p = dx != 0 ? q.lead.x * Math.signum(dx) : q.lead.y * Math.signum(dy);
            in.keyA = !big && !jumped && p >= jumpAt;
            in.keyC = big && !jumped && p >= jumpAt;
            if (in.keyA || in.keyC) jumped = true;
            in.keyB = partnerB && !bJ && q.stuck;
            if (in.keyB) bJ = true;
            in.latch(null);
            q.update(in);
            for (Quest.Ent e : q.ents) if (e.kind == Quest.K_FOE) e.stun = 99;
        }
        return dx != 0 ? q.lead.x : q.lead.y;
    }

    static void physics() {
        boolean[] keep = q.flags.clone();
        // the stream of the sleepy wood (row 10), walking up: A jumps it; Giuseppe waits at the edge until B
        float y = run("bosco_ingresso12", 8, 12, 0, -1, -(11 * 16 + 10), false, false);
        boolean partLeft = q.part.y > 10 * 16 + 12;
        float y2 = run("bosco_ingresso12", 8, 12, 0, -1, -(11 * 16 + 10), false, true);
        expect(y < 10 * 16 && y2 < 10 * 16 && partLeft && q.part.y < 10 * 16, "a jump (A) crosses the stream; Giuseppe waits at the edge until B, then jumps it too");
        // the two-tile gap on the ship: a normal jump falls short, the big jump gets over
        float n = run("nave_hangar", 15, 4, 1, 0, 16 * 16 + 2, false, false);
        float b = run("nave_hangar", 15, 4, 1, 0, 16 * 16 + 2, true, false);
        expect(n < 17 * 16 && b > 19 * 16, "the energy gap two tiles wide: a normal jump falls short (x " + (int) n + "), the big jump gets over (x " + (int) b + ")");
        // the little tunnel on the beach: the big ones stop at the wall, the little ones get through
        q.flags[QuestData.F_KIDS] = true;
        float big = run("spiaggia12", 25, 3, 1, 0, 9999, false, false);
        q.enterRoom("spiaggia12", 25, 3, false);
        q.action = Quest.A_KIDS;
        q.lead.dir = 3;
        q.useAction();
        boolean off = q.split;
        Input in = new Input();
        for (int f = 0; f < 120; f++) {
            in.keyAx = 1;
            in.latch(null);
            q.update(in);
        }
        expect(off && big < 28 * 16 && q.lead.x > 29 * 16, "the big ones stop at the wall (x " + (int) big + "), the little ones go through the tunnel (x " + (int) q.lead.x + ")");
        // Andrea Gigante: he walks (slowly), punches the boulders, breathes fire on the ice
        q.flags[QuestData.F_G_WALK] = q.flags[QuestData.F_G_PUNCH] = q.flags[QuestData.F_G_FIRE] = true;
        q.flags[23] = q.flags[25] = q.flags[27] = true; // the story's moments in that room already seen
        float gx = run("gigante_bosco", 6, 10, 1, 0, 9999, false, false);
        expect(gx > 12 * 16 && gx < 20 * 16, "Andrea Gigante walks to the boulders and stops there (x " + (int) gx + ")");
        at(18, 10, 3);
        key('A');
        for (int f = 0; f < 30; f++) q.update(none);
        at(32, 10, 3);
        key('B');
        for (int f = 0; f < 60; f++) q.update(none);
        expect(q.at(20, 10) == '.' && q.at(34, 10) == '.', "his fist breaks a boulder, his fire melts the ice");
        // through time: the passage of the lighthouse
        q.scr = null;
        q.talking = false;
        q.flags[11] = true;
        q.enterRoom("faro12", 12, 5, false);
        q.flags[13] = true;
        q.graceT = 9999;
        at(12, 3, 1);
        q.checkExitsAndEvents();
        boolean fx = q.timeFx && q.timeYear == 2026;
        for (int f = 0; f < 200 && (q.fadeDir != 0 || q.pendRoom != null); f++) q.update(none);
        expect(fx && q.room.id.equals("faro26") && q.room.tint == QuestData.TINT_SNOW, "the passage of the lighthouse: 2012 -> 2026, the same place under the snow");
        q.flags = keep;
        q.split = false;
    }

    // ------------------------------------------------------------------ pictures
    static void snap(Shot shot, String name) {
        g.render();
        shot.save(name);
    }

    static void place(String room, int tx, int ty, int dir) {
        q.scr = null;
        q.talking = false;
        q.enterRoom(room, tx, ty, false);
        q.mode = Quest.M_FIELD;
        q.lead.dir = dir;
        for (int i = 0; i < 30; i++) q.update(none);
        q.scr = null;
        q.talking = false;
        q.noticeT = 0;
    }

    static void battleShot(Shot shot, String name, String group, int frames) {
        q.battle(null, QuestData.group(group), 0);
        for (int i = 0; i < frames; i++) q.update(none);
        snap(shot, name);
        q.rpg.bot = new Rpg.Bot(1, 1, 3);
        for (int i = 0; i < 30000 && q.mode == Quest.M_BATTLE; i++) q.update(none);
        for (int i = 0; i < 400 && q.mode != Quest.M_FIELD; i++) {
            none.keyA = i % 2 == 0;
            none.latch(null);
            q.update(none);
        }
        none.keyA = false;
        none.latch(null);
        q.mode = Quest.M_FIELD;
    }

    static void shots(Shot shot) {
        q.fast = false;
        for (int i = 0; i < 60; i++) g.tick();
        snap(shot, "q_00_title");
        q.newGame();
        // through the pages, to the machine going wrong
        for (int i = 0; i < 4000; i++) {
            if (q.mode == Quest.M_PAGE && q.modeT > 40) key('A');
            q.update(none);
            if (i == 20) snap(shot, "q_01_page");
            if (q.talking && q.talkWho != null && q.talkWho.equals("garbo") && q.joinLines().contains("ALIENI")) break;
            if (q.talking && q.modeT > 4) key('A');
        }
        for (int i = 0; i < 90; i++) q.update(none);
        snap(shot, "q_02_prologo");
        q.fast = true;
        settle();
        q.fast = false;
        for (int f = 1; f < 60; f++) q.flags[f] = true;
        q.flags[34] = false;
        q.abilities = 7;
        q.party.lvl[0] = q.party.lvl[1] = 8;
        q.party.full();
        q.party.coins = 250;
        place("spiaggia12", 14, 7, 3);
        snap(shot, "q_03_piccoli");
        place("paese12", 15, 8, 0);
        q.action = Quest.A_KIDS;
        q.splitKids();
        for (int i = 0; i < 25; i++) q.update(none);
        snap(shot, "q_04_piccoli_soli");
        place("paese26", 19, 4, 1);
        snap(shot, "q_05_paese2026");
        place("paese12", 22, 4, 1);
        q.action = Quest.A_BLOW;
        q.useAction();
        for (int i = 0; i < 8; i++) q.update(none);
        snap(shot, "q_06_paese2012");
        place("faro12", 12, 5, 1);
        q.timeFx = true;
        q.timeYear = 2026;
        q.fade = 200;
        q.fadeDir = 1;
        q.pendRoom = null;
        snap(shot, "q_07_viaggio");
        q.timeFx = false;
        q.fade = 0;
        q.fadeDir = 0;
        place("spiaggia12", 14, 7, 3);
        battleShot(shot, "q_08_battaglia", "g_s12", 160);
        snap(shot, "q_09_vittoria");
        place("corpo_cervello", 16, 9, 1);
        snap(shot, "q_10_dentro_andrea");
        place("gigante_bosco", 14, 10, 3);
        q.swingT = 3;
        snap(shot, "q_11_andrea_gigante");
        q.swingT = 99;
        battleShot(shot, "q_12_battaglia_gigante", "g_trivella", 220);
        place("bosco_ingresso12", 20, 12, 1);
        snap(shot, "q_13_bosco");
        place("etna_pendici26", 20, 10, 1);
        snap(shot, "q_14_etna2026");
        place("nave_hangar", 8, 7, 3);
        snap(shot, "q_15_nave");
        place("cortile12", 18, 10, 1);
        snap(shot, "q_16_unipa_conquistata");
        place("nave_ponte", 17, 7, 1);
        battleShot(shot, "q_17_regina", "g_regina", 200);
        place("lab12", 14, 7, 1);
        battleShot(shot, "q_18_rumore_bianco", "g_bianco", 200);
        place("lido12", 14, 7, 1);
        q.runScript("pfra1", -1);
        for (int i = 0; i < 80; i++) q.update(none);
        snap(shot, "q_19_dialogo");
        q.scr = null;
        q.talking = false;
        q.mode = Quest.M_MENU;
        q.menuTab = 0;
        snap(shot, "q_20_menu");
        q.mode = Quest.M_ENDING;
        q.endingT = 300;
        snap(shot, "q_21_fine");
        q.mode = Quest.M_FIELD;
        q.room = null;
        q.enter();
        for (int i = 0; i < 5; i++) q.update(none);
    }
}
