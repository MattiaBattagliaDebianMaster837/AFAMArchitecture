package it.pixelquest.core;

/**
 * The secret treasures: the way up (a hook within reach of a jump, a higher hook, the ledge with the chest) must be
 * done by Andrea Giorgio's tail, and must be out of reach for the others (also Mattia as a Super Saiyan, with the
 * double jump). A simple scripted run on each level with a secret: from the ground under the first hook.
 */
public final class SecretCheck {
    public interface Shot {
        void save(String name);
    }

    static void keys(Input in, float ax, boolean a, boolean c) {
        in.keyAx = ax;
        in.keyA = a;
        in.keyC = c;
        in.latch(null);
    }

    /** Hook positions and the chest of a level (tile coordinates), or null. */
    static int[][] secret(LevelDef d) {
        int[] chest = null;
        java.util.ArrayList<int[]> hooks = new java.util.ArrayList<>();
        for (int r = 0; r < d.rows.length; r++)
            for (int c = 0; c < d.rows[r].length(); c++) {
                char ch = d.rows[r].charAt(c);
                if (ch == 'Q') chest = new int[]{c, r};
                if (ch == '@') hooks.add(new int[]{c, r});
            }
        if (chest == null) return null;
        int[][] out = new int[hooks.size() + 1][];
        out[0] = chest;
        for (int i = 0; i < hooks.size(); i++) out[i + 1] = hooks.get(i);
        return out;
    }

    /** Andrea Giorgio from the ground under the first hook: up the hooks to the chest. */
    static boolean climb(Game g, LevelDef d, int[][] s, Shot shot, boolean save) {
        g.save.hero = Hero.GIORGIO_ID;
        g.save.secrets = 0;
        Level L = new Level(g, d, false);
        g.level = L;
        g.screen = Game.PLAY;
        // the nearest hook to the chest on the left that is lowest: the first one
        int[] first = null;
        for (int i = 1; i < s.length; i++) if (first == null || s[i][1] > first[1]) first = s[i];
        Player p = L.player;
        p.x = (first[0] - 1) * Level.T;
        p.y = 4;
        // fall to the ground below
        Input in = new Input();
        for (int f = 0; f < 120 && !p.onGround; f++) {
            keys(in, 0, false, false);
            L.update(in);
        }
        p.x = (first[0] - 2) * Level.T;
        L.camX = Math.max(0, p.cx() - g.W / 2f);
        int stage = 0;
        Trapani.Chest chest = null;
        for (Entity e : L.ents) if (e instanceof Trapani.Chest) chest = (Trapani.Chest) e;
        for (int f = 0; f < 900; f++) {
            float ax = 0;
            boolean a = false, c = false;
            if (p.hang == 2) {
                ax = p.swW >= 0 ? 1 : -1; // pump
                if (p.swA > 0.5f && p.swW > 0.05f) a = true; // let go forward and up
            } else if (p.onGround) {
                boolean onLedge = p.bottom() <= (s[0][1] + 1) * Level.T + 1;
                ax = onLedge ? (chest.cx() > p.cx() ? 0.6f : -0.6f) : 0.6f;
                if (!onLedge && p.cx() > first[0] * Level.T) a = true; // jump under the first hook
            } else {
                a = p.vy < 0;
                c = f % 5 == 0; // throw the tail at whatever hook is near
                ax = 0.5f;
            }
            keys(in, ax, a, c);
            L.update(in);
            if (p.dying || f == 899) {
                if (shot != null) {
                    L.render(g.gfx);
                    shot.save("secret_fail_" + d.index);
                }
                System.out.println("   stopped at x " + (int) p.x + " y " + (int) p.y + " hang " + p.hang + " dying " + p.dying);
                break;
            }
            if (chest.open) {
                if (shot != null) {
                    L.render(g.gfx);
                    L.renderHud(g.gfx);
                    shot.save("secret_" + d.index);
                }
                return true;
            }
        }
        return false;
    }

    /** Every other hero, with every trick, from the ground under the first hook: can they reach the ledge? */
    static boolean others(Game g, LevelDef d, int[][] s) {
        int ledgeTop = (s[0][1] + 1) * Level.T;
        for (int h = 0; h < Hero.STORY; h++) {
            g.save.hero = h;
            g.save.secrets = 0; // a closed chest, as the first time
            Level L = new Level(g, d, false);
            g.level = L;
            Player p = L.player;
            int[] first = s[1];
            p.x = (first[0] - 3) * Level.T;
            p.y = 4;
            Input in = new Input();
            for (int f = 0; f < 120 && !p.onGround; f++) {
                keys(in, 0, false, false);
                L.update(in);
            }
            if (h == 0) p.specialT = Player.SSJ_T; // Mattia as a Super Saiyan
            float l0 = (s[0][0] - 4) * Level.T, l1 = (s[0][0] + 2) * Level.T;
            Trapani.Chest chest = null;
            for (Entity e : L.ents) if (e instanceof Trapani.Chest) chest = (Trapani.Chest) e;
            for (int f = 0; f < 900; f++) {
                // back and forth around the hooks, jumping as high as possible (with the double jump)
                float ax = (f / 60) % 2 == 0 ? 1 : -1;
                boolean a = (f % 40) < 30 && !(f % 40 == 14);
                keys(in, ax, a, false);
                L.update(in);
                if (chest.open || p.bottom() <= ledgeTop + 2 && p.cx() > l0 && p.cx() < l1) {
                    System.out.println("   " + p.hero.name + " got up there at x " + p.x + " y " + p.y);
                    return true;
                }
                if (p.dying) break;
            }
        }
        return false;
    }

    public static void run(Game g, Shot shot) {
        int n = 0, ok = 0;
        for (int i = 0; i < Save.MAIN_LEVELS; i++) {
            LevelDef d = Levels.get(i);
            int[][] s = secret(d);
            if (s == null) continue;
            n++;
            boolean up = climb(g, d, s, shot, true);
            boolean cheat = others(g, d, s);
            if (up && !cheat) ok++;
            System.out.println(String.format("%-4s %-26s chest at col %d row %d: Andrea Giorgio gets there %b, others %s", d.code, d.name, s[0][0], s[0][1],
                    up, cheat ? "CAN REACH IT" : "can't"));
        }
        System.out.println("secrets " + n + ", fine " + ok);
    }
}
