package it.pixelquest.core;

/** Mattia's special: Super Saiyan + Kamehameha, in battle and in the story (screenshots and what it hits). */
public final class KameCheck {
    public interface Shot {
        void save(String name);
    }

    static void press(Input in, boolean s) {
        in.keyS = s;
        in.latch(null);
    }

    public static void run(Game g, Shot shot) {
        // ---- battle: Mattia vs Giuseppe, the rival far away on the same floor
        Battle.Config c = new Battle.Config();
        c.hero = 0;
        c.rivals[1] = true;
        c.arena = 6;
        c.seed = 3;
        Battle b = new Battle(g, c);
        g.level = b.level;
        Player me = b.fighters.get(0), foe = b.fighters.get(1);
        Input in = new Input();
        for (int i = 0; i < Battle.COUNTDOWN + 30; i++) b.update(in);
        foe.frozenT = 9999;
        me.x = 120;
        me.facing = 1;
        foe.x = 320;
        foe.y = me.y;
        me.energy = Player.ENERGY_MAX;
        float before = foe.dmg;
        press(in, true);
        b.update(in);
        press(in, false);
        int[] at = {18, 44, 60, 130, 400};
        int k = 0;
        float hitPct = 0, flew = 0, x0 = me.x, walkedCharging = 0, walkedFiring = 0, handGap = 99;
        boolean facedBeam = true, goldAfter = false;
        for (int f = 1; f <= 400; f++) {
            foe.frozenT = f < 40 ? 9999 : 0; // still while Mattia charges, then free to fight back
            // he walks forward while charging, then backs off while firing (still facing the beam)
            in.keyAx = f < 25 ? 1 : f >= 45 && f < 80 ? -1 : 0;
            in.latch(null);
            float bx = me.x;
            b.update(in);
            if (f < 36) walkedCharging += me.x - bx;
            else if (f < 90) walkedFiring += me.x - bx;
            if (f >= 45 && f < 80) {
                facedBeam &= me.facing == 1;
                for (Entity e : b.level.ents)
                    if (e instanceof Combat.Kamehameha && !e.dead) handGap = Math.min(handGap, Math.abs(((Combat.Kamehameha) e).ox - (me.cx() + 9)));
            }
            if (f == 95) goldAfter = me.superSaiyan();
            if (System.getenv("KDBG") != null && f % 20 == 0) System.out.println(f + " me spT=" + me.specialT + " ssj=" + me.ssjT + " x=" + me.x + " facing=" + me.facing + " foe x=" + foe.x + " dmg=" + foe.dmg);
            if (foe.koT == 0 && !foe.out) {
                hitPct = Math.max(hitPct, foe.dmg - before);
                flew = Math.max(flew, foe.x - 320);
            }
            if (k < at.length && f == at[k]) {
                b.level.render(g.gfx);
                b.level.renderHud(g.gfx);
                shot.save("kame_battle_" + k);
                k++;
            }
        }
        System.out.println(String.format("battle: rival hit for %.0f%%, pushed %.0f px, KO: %b; walked %.0f px charging, %.0f px firing (facing the beam: %b, beam %s his hands); golden after the beam: %b",
                hitPct, flew, foe.falls > 0, walkedCharging, walkedFiring, facedBeam, handGap < 0.5f ? "in" : "NOT in (" + handGap + ")", goldAfter));
        in.keyAx = 0;
        in.latch(null);
        me.x = x0;
        me.vx = 0;
        System.out.println("golden 10 s later: " + afterTen(b, me, in));
        // ---- story: level 1-1, Mattia facing a row of enemies and bricks
        g.save.hero = 0;
        Level L = new Level(g, Levels.get(0), false);
        g.level = L;
        g.screen = Game.PLAY;
        Player p = L.player;
        Input none = new Input();
        for (int i = 0; i < 30; i++) L.update(none);
        int enemies0 = 0;
        for (Entity e : L.ents) if (e instanceof Ents.Enemy && !e.dead) enemies0++;
        // stand at the start, enemies of the first screen ahead
        p.energy = Player.ENERGY_MAX;
        p.facing = 1;
        press(none, true);
        L.update(none);
        press(none, false);
        int kills = 0;
        for (int f = 0; f < 120; f++) {
            L.update(none);
            if (f == 50) {
                L.render(g.gfx);
                L.renderHud(g.gfx);
                shot.save("kame_story");
            }
        }
        int enemies1 = 0;
        for (Entity e : L.ents) if (e instanceof Ents.Enemy && !e.dead) enemies1++;
        System.out.println("story: enemies on the level before " + enemies0 + ", after the Kamehameha " + enemies1);
        // ---- boss: damage
        Level B = new Level(g, Levels.get(3), false);
        g.level = B;
        Player q = B.player;
        q.x = (B.arenaCol + 4) * Level.T;
        for (int i = 0; i < 200; i++) B.update(none);
        q.facing = B.bossEnt.cx() > q.cx() ? 1 : -1;
        q.y = B.bossEnt.y + B.bossEnt.h - q.h;
        int hp0 = B.bossEnt.hp;
        q.energy = Player.ENERGY_MAX;
        press(none, true);
        B.update(none);
        press(none, false);
        for (int i = 0; i < 100; i++) B.update(none);
        System.out.println("boss " + B.bossEnt.name + ": hp " + hp0 + " -> " + B.bossEnt.hp);
    }

    static boolean afterTen(Battle b, Player me, Input in) {
        for (int f = 0; f < 600; f++) b.update(in);
        return me.superSaiyan();
    }
}
