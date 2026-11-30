package it.pixelquest.core;

/**
 * Mattia's special: Super Saiyan for 8 seconds. Measures the punch in battle (normal and golden), the height of a jump,
 * the running speed, the double jump, how long it lasts, and the punches in the story (a stone golem, a boss).
 */
public final class KameCheck {
    public interface Shot {
        void save(String name);
    }

    static void keys(Input in, float ax, boolean a, boolean b, boolean c, boolean s) {
        in.keyAx = ax;
        in.keyA = a;
        in.keyB = b;
        in.keyC = c;
        in.keyS = s;
        in.latch(null);
    }

    static Battle battle(Game g) {
        Battle.Config c = new Battle.Config();
        c.hero = 0;
        c.rivals[1] = true;
        c.arena = 6;
        c.seed = 3;
        Battle b = new Battle(g, c);
        g.level = b.level;
        Input none = new Input();
        for (int i = 0; i < Battle.COUNTDOWN + 30; i++) b.update(new Input[]{none});
        return b;
    }

    /** Damage of one punch on a still rival right in front. */
    static float punch(Battle b, Player me, Player foe) {
        Input in = new Input();
        me.x = 200;
        me.facing = 1;
        foe.x = 214;
        foe.y = me.y;
        foe.invuln = 0;
        foe.frozenT = 999;
        float d0 = foe.dmg;
        keys(in, 0, false, false, true, false);
        b.update(new Input[]{in});
        for (int i = 0; i < 20; i++) {
            keys(in, 0, false, false, false, false);
            b.update(new Input[]{in});
        }
        return foe.dmg - d0;
    }

    /** Highest jump (pixels above the floor) holding A, and running speed. */
    static float[] moves(Battle b, Player me, boolean doubleJump) {
        Input in = new Input();
        me.x = 120;
        float floor = me.bottom(), top = floor, speed = 0;
        for (int i = 0; i < 90; i++) {
            boolean a = i < 30 || (doubleJump && i >= 34 && i < 60);
            if (doubleJump && i == 32) a = false; // let go, then A again in mid air
            keys(in, 0, a, false, false, false);
            b.update(new Input[]{in});
            top = Math.min(top, me.bottom());
        }
        for (int i = 0; i < 40; i++) {
            keys(in, 1, false, false, false, false);
            b.update(new Input[]{in});
            speed = Math.max(speed, Math.abs(me.vx));
        }
        return new float[]{floor - top, speed};
    }

    public static void run(Game g, Shot shot) {
        // ---- battle
        Battle b = battle(g);
        Player me = b.fighters.get(0), foe = b.fighters.get(1);
        float pNormal = punch(b, me, foe);
        float[] mNormal = moves(b, me, false);
        Input in = new Input();
        me.energy = Player.ENERGY_MAX;
        keys(in, 0, false, false, false, true);
        b.update(new Input[]{in});
        boolean gold = me.superSaiyan();
        b.level.render(g.gfx);
        b.level.renderHud(g.gfx);
        shot.save("ssj_battle");
        float pGold = punch(b, me, foe);
        float[] mGold = moves(b, me, false);
        float[] mDouble = moves(b, me, true);
        int left = me.specialT;
        for (int i = 0; i < left + 5; i++) {
            keys(in, 0, false, false, false, false);
            b.update(new Input[]{in});
        }
        System.out.println(String.format("battle punch: %.0f%% normal, %.0f%% Super Saiyan", pNormal, pGold));
        System.out.println(String.format("jump: %.0f px normal, %.0f px Super Saiyan, %.0f px with the double jump; run %.2f -> %.2f px/frame",
                mNormal[0], mGold[0], mDouble[0], mNormal[1], mGold[1]));
        System.out.println("golden at once: " + gold + ", still golden after 8 s: " + me.superSaiyan());
        // ---- story: a stone golem (3 hits) and a boss
        g.save.hero = 0;
        Level L = new Level(g, Levels.get(0), false);
        g.level = L;
        Player p = L.player;
        Input none = new Input();
        for (int i = 0; i < 20; i++) L.update(none);
        Ents.Golem gol = new Ents.Golem(p.x + 18, p.y + 6);
        L.spawn(gol);
        p.facing = 1;
        p.energy = Player.ENERGY_MAX;
        keys(none, 0, false, false, false, true);
        L.update(none);
        for (int i = 0; i < 5; i++) {
            keys(none, 0, false, false, false, false);
            L.update(none);
        }
        keys(none, 0, false, false, true, false);
        L.update(none);
        for (int i = 0; i < 20; i++) {
            keys(none, 0, false, false, false, false);
            L.update(none);
        }
        System.out.println("story: a stone golem after one golden punch: " + (gol.dead || gol.hp <= 0 ? "defeated" : "hp " + gol.hp));
        Level B = new Level(g, Levels.get(3), false);
        g.level = B;
        Player q = B.player;
        q.x = (B.arenaCol + 4) * Level.T;
        for (int i = 0; i < 200; i++) B.update(none);
        Bosses.Boss boss = B.bossEnt;
        q.energy = Player.ENERGY_MAX;
        keys(none, 0, false, false, false, true);
        B.update(none);
        keys(none, 0, false, false, false, false);
        q.x = boss.x - q.w - 4;
        q.y = boss.bottom() - q.h;
        q.facing = 1;
        boss.inv = 0;
        int hp0 = boss.hp;
        keys(none, 0, false, false, true, false);
        B.update(none);
        for (int i = 0; i < 20; i++) { // stay right next to it while the punch lands
            q.x = boss.facing > 0 ? boss.right() + 2 : boss.x - q.w - 2;
            q.facing = boss.facing > 0 ? -1 : 1;
            q.y = boss.bottom() - q.h;
            keys(none, 0, false, false, false, false);
            B.update(none);
        }
        System.out.println("boss " + boss.name + ": one golden punch " + hp0 + " -> " + boss.hp);
    }
}
