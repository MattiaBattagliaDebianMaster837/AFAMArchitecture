package it.pixelquest.core;

/** Andrea Giorgio's tail: swinging across a gap from hook to hook, hanging along a bar, the whip and the special. */
public final class TailCheck {
    public interface Shot {
        void save(String name);
    }

    static final String[] ROWS = {
            "..................................................................",
            "..................................................................",
            "..................................................................",
            "..................................................................",
            "..................................................................",
            "..................................................................",
            "..................@......@......@..........___________...........",
            "..................................................................",
            "..................................................................",
            "..................................................................",
            ".P...s......................................................G....",
            "##############~~~~~~~~~~~~~~~~~~~~~~~~#######^^^^^^^^^^^^##########",
            "##############%%%%%%%%%%%%%%%%%%%%%%%%############################",
            "##################################################################",
    };

    static void keys(Input in, float ax, boolean a, boolean b, boolean c) {
        in.keyAx = ax;
        in.keyA = a;
        in.keyB = b;
        in.keyC = c;
        in.latch(null);
    }

    public static void run(Game g, Shot shot) {
        LevelDef def = new LevelDef(34, "PROVA DELLA CODA", false, ROWS);
        Level L = new Level(g, def, false);
        g.level = L;
        g.screen = Game.PLAY;
        Player p = L.player;
        System.out.println("hero: " + p.hero.name + ", theme " + L.theme.name);
        Input in = new Input();
        int shots = 0, maxHang = 0, swings = 0;
        String log = "";
        for (int f = 0; f < 900; f++) {
            // run right, jump at the edge of the water, let the tail catch the hooks, pump, let go on the upswing
            float ax = 0;
            boolean a = false, b = false, c = false;
            if (p.hang == 0) {
                ax = 1f;
                if (p.onGround && p.x > 12 * 16 && p.x < 13.5f * 16) a = true;
                if (!p.onGround && p.vy < 0) a = true;
                if (!p.onGround && f % 6 == 0) c = true; // throw the tail at whatever is near
            } else if (p.hang == 2) {
                ax = p.swW >= 0 ? 1 : -1; // pump with the swing
                if (p.swA > 0.55f && p.swW > 0.06f) a = true; // let go going up forward
            } else ax = 1;
            if (f == 700) c = true;
            keys(in, ax, a, b, c);
            int before = p.hang;
            L.update(in);
            if (p.hang == 2 && before != 2) swings++;
            if (p.hang != 0) maxHang = Math.max(maxHang, p.hang);
            if (f % 30 == 0) log += String.format("%d:x%.0f y%.0f h%d %s ", f, p.x, p.y, p.hang, p.dying ? "DEAD" : "");
            if ((f % 45 == 0 && shots < 14) || (p.hang == 2 && shots < 14 && f % 9 == 0)) {
                L.render(g.gfx);
                L.renderHud(g.gfx);
                shot.save("tail_" + (shots < 10 ? "0" : "") + shots);
                shots++;
            }
            if (p.dying || L.state != Level.PLAY) break;
        }
        System.out.println(log);
        System.out.println("hooks caught " + swings + ", reached x=" + p.x + " (water ends at " + 38 * 16 + ", spikes end at " + 57 * 16 + "), dead " + p.dying + ", state " + L.state);
        // the special: the bucket of fried chicken
        Level L2 = new Level(g, def, false);
        g.level = L2;
        Player q = L2.player;
        q.energy = Player.ENERGY_MAX;
        keys(in, 0, false, false, false);
        in.keyS = true;
        in.latch(null);
        L2.update(in);
        in.keyS = false;
        int sticks = 0;
        for (int f = 0; f < 60; f++) {
            keys(in, 0, false, false, false);
            L2.update(in);
            if (f == 40) {
                for (Entity e : L2.ents) if (e instanceof Combat.PShot && !e.dead) sticks++;
                L2.render(g.gfx);
                L2.renderHud(g.gfx);
                shot.save("tail_special");
            }
        }
        System.out.println("special: " + q.hero.special + ", drumsticks in the air " + sticks);
        // two shells: one caught by the tail, one carried in the hands; C kicks the hand one, then throws the tail one
        Level L4 = new Level(g, def, false);
        g.level = L4;
        Player a = L4.player;
        Uni.Shell s1 = new Uni.Shell(a.x + 22, a.bottom() - 9), s2 = new Uni.Shell(a.x + 70, a.bottom() - 9);
        L4.spawn(s1);
        L4.spawn(s2);
        for (int f = 0; f < 20; f++) { keys(in, 0, false, false, false); L4.update(in); }
        keys(in, 0, false, false, true); // whip: the tail takes the first one
        L4.update(in);
        for (int f = 0; f < 20; f++) { keys(in, 0, false, false, false); L4.update(in); }
        boolean tailHas = a.tailHeld == s1;
        for (int f = 0; f < 60 && a.carrying == null; f++) { keys(in, 1, false, false, false); L4.update(in); } // walk into the second
        boolean both = a.tailHeld == s1 && a.carrying == s2;
        L4.render(g.gfx);
        L4.renderHud(g.gfx);
        shot.save("tail_two_shells");
        keys(in, 0, false, false, true);
        L4.update(in);
        boolean handKicked = a.carrying == null && s2.state == Uni.Shell.MOVING && a.tailHeld == s1;
        for (int f = 0; f < 20; f++) { keys(in, 0, false, false, false); L4.update(in); }
        keys(in, 0, false, false, true);
        L4.update(in);
        boolean tailThrown = a.tailHeld == null && s1.state == Uni.Shell.MOVING && !s1.dead;
        System.out.println("shells: tail took one " + tailHas + ", tail + hands " + both + ", C kicks the hand one first " + handKicked + ", then throws the tail one " + tailThrown);
        // an enemy caught by the tail and thrown at another one; an enemy shot caught and thrown back
        String[] flat = new String[ROWS.length];
        for (int r = 0; r < ROWS.length; r++) flat[r] = r >= 11 ? ROWS[r].replace('~', '#').replace('%', '#').replace('^', '#') : ROWS[r].replaceAll("[^P.]", ".");
        Level L5 = new Level(g, new LevelDef(34, "PROVA", false, flat), false);
        g.level = L5;
        Player d = L5.player;
        for (int f = 0; f < 10; f++) { keys(in, 0, false, false, false); L5.update(in); }
        d.facing = 1;
        Ents.Slime s1b = new Ents.Slime(d.x + 16, d.bottom() - 16, 7), s2b = new Ents.Slime(d.x + 110, d.bottom() - 16, 7);
        L5.spawn(s1b);
        L5.spawn(s2b);
        keys(in, 0, false, false, true);
        L5.update(in);
        for (int f = 0; f < 14; f++) { keys(in, 0, false, false, false); L5.update(in); }
        boolean caught = d.tailHeld == s1b;
        L5.render(g.gfx);
        shot.save("tail_holds_enemy");
        for (int f = 0; f < 10; f++) { keys(in, 0, false, false, false); L5.update(in); }
        keys(in, 0, false, false, true); // throw it
        L5.update(in);
        for (int f = 0; f < 50; f++) { keys(in, 0, false, false, false); L5.update(in); }
        System.out.println("enemy: caught by the tail " + caught + ", thrown " + (d.tailHeld == null) + ", the other one knocked down " + (s2b.dead || s2b.ko != 0));
        Ents.Shot spine = new Ents.Shot(d.right() + 20, d.y + 10, -1.2f, 0, Ents.Shot.SPINE);
        L5.spawn(spine);
        for (int f = 0; f < 3; f++) { keys(in, 0, false, false, false); L5.update(in); }
        keys(in, 0, false, false, true);
        L5.update(in);
        for (int f = 0; f < 14; f++) { keys(in, 0, false, false, false); L5.update(in); }
        boolean shotCaught = d.tailHeld == spine;
        keys(in, 0, false, false, true);
        L5.update(in);
        boolean thrownBack = false;
        for (Entity e : L5.ents) if (e instanceof Combat.PShot && !e.dead) thrownBack = true;
        System.out.println("shot: caught " + shotCaught + ", thrown back " + thrownBack + ", hero hp " + d.hp);
        // the map: Naso cleared, the fork, down to Trapani, the story, along the special world
        g.save.unlocked = 16;
        g.save.cleared = (1L << 16) - 1;
        g.save.lastNode = 15;
        g.save.seenSpecial = false;
        g.level = null;
        g.go(Game.MAP, 0);
        Input none = new Input();
        for (int i = 0; i < 40; i++) {
            g.input.keyAx = 0;
            g.tick();
        }
        g.render();
        shot.save("special_map_0");
        g.input.keyAy = 1; // down at the fork
        g.tick();
        g.input.keyAy = 0;
        for (int i = 0; i < 30; i++) g.tick();
        g.render();
        shot.save("special_map_1");
        for (int i = 0; i < 60; i++) g.tick();
        System.out.println("after the road down: screen " + g.screen + " (story = " + Game.STORY + ")");
        g.render();
        shot.save("special_map_story");
        for (int p2 = 0; p2 < 4; p2++) { // through the story pages
            for (int i = 0; i < 45; i++) g.tick();
            g.input.keyA = true;
            g.tick();
            g.input.keyA = false;
            g.tick();
            if (p2 == 1) {
                g.render();
                shot.save("special_map_story2");
            }
        }
        for (int i = 0; i < 60; i++) g.tick();
        g.render();
        shot.save("special_map_2");
        System.out.println("map: screen " + g.screen + ", node " + g.save.lastNode + ", open S-1 " + g.save.open(34) + ", S-2 " + g.save.open(35));
        // the six backgrounds of the special world
        for (int i = 0; i < 6; i++) {
            Level L3 = new Level(g, new LevelDef(34 + i, "SFONDO", false, ROWS), false);
            g.level = L3;
            L3.update(new Input());
            L3.bannerT = 0;
            L3.render(g.gfx);
            shot.save("special_bg_" + i);
        }
    }
}
