package it.pixelquest.core;

/** Battle: Andrea Di Giorgio's tail grabs a rival, punches him, throws him; a rival pressing buttons gets free sooner. */
public final class GrabCheck {
    public interface Shot {
        void save(String name);
    }

    static void keys(Input in, float ax, boolean a, boolean b, boolean c) {
        in.keyAx = ax;
        in.keyA = a;
        in.keyB = b;
        in.keyC = c;
        in.latch(null);
    }

    /** One grab: the victim presses a button every {@code mashEvery} frames (0 = never); Andrea punches, then throws. */
    static void once(Game g, Shot shot, int mashEvery, boolean doThrow, String name) {
        Battle.Config c = new Battle.Config();
        c.hero = Hero.DIGIORGIO_ID;
        c.rivals[0] = true;
        c.arena = 6;
        c.seed = 5;
        Battle b = new Battle(g, c);
        g.level = b.level;
        Player me = b.fighters.get(0), foe = b.fighters.get(1);
        Input in = new Input(), none = new Input();
        for (int i = 0; i < Battle.COUNTDOWN + 20; i++) b.update(new Input[]{in, none});
        me.x = 200;
        me.facing = 1;
        foe.x = 222;
        foe.y = me.y;
        foe.frozenT = 2; // stands still
        float dmg0 = foe.dmg;
        keys(in, 0, false, false, true); // the whip
        int heldFrames = 0, punches = 0;
        boolean grabbed = false, shotTaken = false;
        float flew = 0;
        Input vin = new Input();
        for (int f = 1; f < 400; f++) {
            if (f > 1) keys(in, 0, false, doThrow && me.holding != null && heldFrames > 24, me.holding != null && f % 2 == 0);
            keys(vin, 0, mashEvery > 0 && f % mashEvery == 0, false, false);
            // the rival is a CPU in the battle: drive him from here (struggle input), and keep him from wandering off
            foe.cpu = false;
            b.update(new Input[]{in, vin});
            if (foe.heldBy == me) {
                grabbed = true;
                heldFrames++;
                if (heldFrames == 30 && !shotTaken) {
                    b.level.render(g.gfx);
                    b.level.renderHud(g.gfx);
                    shot.save(name);
                    shotTaken = true;
                }
            }
            if (me.actT == 10 && me.holding != null) punches++;
            if (grabbed && foe.heldBy == null) flew = Math.max(flew, Math.abs(foe.x - 222));
            if (grabbed && foe.heldBy == null && f > heldFrames + 60) break;
        }
        System.out.println(String.format("%s: grabbed %b, held %d frames, damage %.0f%%, pushed %.0f px%s", name, grabbed, heldFrames, foe.dmg - dmg0, flew,
                foe.falls > 0 ? ", KO" : ""));
    }

    public static void run(Game g, Shot shot) {
        once(g, shot, 0, false, "grab_no_struggle");
        once(g, shot, 6, false, "grab_struggle");
        once(g, shot, 0, true, "grab_throw");
    }
}
