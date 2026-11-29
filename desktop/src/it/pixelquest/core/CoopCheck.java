package it.pixelquest.core;

import java.net.InetSocketAddress;

/**
 * Desktop check of the story for two: two complete games in one process (different screen widths), talking over
 * real UDP on localhost. The host creates the game, the friend finds it and joins, the host picks levels on the map
 * and both play them with scripted buttons. The fingerprints of the two games are compared all the time (a
 * mismatch would end the lockstep); falls, comebacks next to the friend, restarts from the checkpoint, leaving a
 * level and the friend going on alone are all exercised.
 */
public final class CoopCheck {
    static final class Bot {
        final long seed;
        int t;

        Bot(long seed) {
            this.seed = seed;
        }

        /** Mostly runs right jumping and attacking, sometimes turns back: enough to meet enemies, fall, die. */
        void drive(Game g) {
            t++;
            Input in = g.input;
            in.keyAx = 0;
            in.keyA = in.keyB = in.keyC = in.keyS = in.keyPause = false;
            if (g.screen != Game.PLAY || g.level == null) {
                in.keyA = t % 40 == 0; // skips the results
                return;
            }
            int ph = (int) ((t + seed * 37) % 300);
            in.keyAx = ph < 250 ? 1 : -1;
            int j = (int) ((t + seed * 11) % 55);
            in.keyA = j < 18;
            in.keyB = (t + seed) % 140 < 8;
            in.keyC = (t + seed * 3) % 45 == 0;
            in.keyS = (t + seed) % 600 == 0;
        }
    }

    private static void tick(Game a, Game b) throws InterruptedException {
        a.tick();
        b.tick();
        Thread.sleep(0, 200_000);
    }

    public static void run(float loss, int[] levels, int framesPerLevel) throws Exception {
        Game hg = new Game(498, 224, NetCheck.mem()), gg = new Game(400, 224, NetCheck.mem());
        for (Game g : new Game[]{hg, gg}) {
            g.save.seenIntro = true;
            g.save.unlocked = Save.LEVELS - 1;
            g.save.lives = 50;
        }
        hg.save.hero = 0;
        gg.save.hero = 2;
        // host: STORIA, IN DUE: CREA, hero chosen -> lobby
        hg.coop.pending = CoopMenu.HOST;
        hg.coop.afterSelect();
        gg.coop.pending = CoopMenu.JOIN;
        gg.coop.afterSelect();
        for (int i = 0; i < 40; i++) tick(hg, gg);
        System.out.println("screens: host " + hg.screen + " step " + hg.coop.step + ", friend " + gg.screen + " step " + gg.coop.step + " (12 = story for two)");
        gg.coop.net.extraSeek.add(new InetSocketAddress("127.0.0.1", hg.coop.net.localPort()));
        hg.coop.net.lossForTests = gg.coop.net.lossForTests = loss;
        int t = 0;
        long seekUntil = System.currentTimeMillis() + 10000;
        while (gg.coop.net.found.isEmpty() && System.currentTimeMillis() < seekUntil) {
            tick(hg, gg);
            Thread.sleep(1);
            t++;
        }
        System.out.println("discovery: " + gg.coop.net.found.size() + " game(s) for two found after " + t + " frames");
        gg.coop.joinHost(gg.coop.net.found.get(0).addr);
        t = 0;
        long until = System.currentTimeMillis() + 10000; // the join is repeated every 0.3 s: give lost packets time
        while (!(hg.coop.linked() && gg.coop.net.welcomed && hg.coop.net.peerHero >= 0 && gg.coop.net.peerHero >= 0) && System.currentTimeMillis() < until) {
            tick(hg, gg);
            Thread.sleep(1);
        }
        for (int i = 0; i < 60; i++) tick(hg, gg);
        System.out.println("joined: host sees " + Hero.ALL[hg.coop.net.peerHero].name + ", friend sees " + Hero.ALL[gg.coop.net.peerHero].name);
        hg.coop.next(); // ALLA MAPPA
        for (int i = 0; i < 60; i++) tick(hg, gg);
        System.out.println("host on the map: " + (hg.screen == Game.MAP) + ", friend waiting: " + (gg.screen == Game.COOP && gg.coop.step == CoopMenu.S_WAIT));
        Bot hb = new Bot(1), gb = new Bot(2);
        for (int li = 0; li < levels.length; li++) {
            int idx = levels[li];
            hg.playLevel(idx);
            int w = 0;
            while (!(hg.screen == Game.PLAY && gg.screen == Game.PLAY && hg.level != null && gg.level != null && hg.level.coop && gg.level.coop) && w++ < 400)
                tick(hg, gg);
            Level h0 = hg.level, g0 = gg.level;
            int restarts = 0, falls = 0, maxWait = 0, cleared = 0;
            boolean hDown = false;
            Level lastH = hg.level;
            for (int f = 0; f < framesPerLevel; f++) {
                hb.drive(hg);
                gb.drive(gg);
                tick(hg, gg);
                if (hg.level != lastH && hg.level != null && hg.screen == Game.PLAY) {
                    restarts++;
                    lastH = hg.level;
                }
                if (hg.level != null && hg.level.coop) {
                    boolean d = hg.level.players[0].dying || hg.level.players[1].dying;
                    if (d && !hDown) falls++;
                    hDown = d;
                }
                if (hg.coop.net != null) maxWait = Math.max(maxWait, hg.coop.net.waiting);
                if (hg.screen != Game.PLAY && gg.screen != Game.PLAY) {
                    cleared = 1;
                    break;
                }
                if (hg.coop.net == null || gg.coop.net == null || hg.coop.net.desync || gg.coop.net.desync) break;
            }
            Net hn = hg.coop.net, gn = gg.coop.net;
            boolean desync = hn == null || gn == null || hn.desync || gn.desync;
            String where = cleared == 1 ? "LEVEL CLEARED by the two" : "still playing";
            System.out.println(String.format("level %s %-24s (loss %.0f%%): %s; frames simulated host %d / friend %d, desync %b, falls %d, restarts from checkpoint %d, longest wait %d,"
                            + " enemies tougher %b, boss hp %s",
                    Levels.get(idx).code, Levels.get(idx).name, loss * 100, where, hn != null ? hn.simFrame : -1, gn != null ? gn.simFrame : -1, desync, falls,
                    restarts, maxWait, tougher(h0), h0.bossEnt != null ? h0.bossEnt.maxHp + " (single " + Math.round(h0.bossEnt.maxHp / 1.7f) + ")" : "-"));
            if (cleared == 0 && hg.screen == Game.PLAY && gg.screen == Game.PLAY && hg.level.coop && gg.level.coop) {
                // same frame on both? compare the fingerprints once both have simulated the same number of frames
                System.out.println("   same state now: " + sameState(hg, gg));
                // the host leaves the level: the friend goes on alone, then joins the next level
                hg.input.keyAx = 0;
                hg.input.keyA = hg.input.keyB = hg.input.keyC = hg.input.keyS = false;
                hg.tick();
                hg.input.keyPause = true;
                hg.tick();
                hg.input.keyPause = false;
                hg.input.keyA = true;
                hg.tick();
                hg.input.keyA = false;
                for (int i = 0; i < 60; i++) tick(hg, gg);
                System.out.println("   host left the level: host screen " + hg.screen + " (2 = map), friend alone: " + (gg.level != null && !gg.level.coop)
                        + " (" + (gg.level != null ? gg.level.partnerGone : "?") + ")");
            } else {
                for (int i = 0; i < 200 && !(hg.screen == Game.MAP && gg.screen == Game.COOP); i++) {
                    hb.drive(hg);
                    gb.drive(gg);
                    tick(hg, gg);
                }
                System.out.println("   after the level: host screen " + hg.screen + ", friend screen " + gg.screen + " step " + gg.coop.step);
            }
        }
        // a level finished together: both heroes put near the flag on the same frame of both games
        hg.playLevel(1);
        for (int w = 0; w < 400 && !(hg.screen == Game.PLAY && gg.screen == Game.PLAY && hg.level.coop && gg.level.coop); w++) tick(hg, gg);
        for (int i = 0; i < 120; i++) tick(hg, gg);
        sameState(hg, gg);
        float gx = -1;
        for (Entity e : hg.level.ents) if (e instanceof Ents.Goal) gx = e.x;
        for (Game g : new Game[]{hg, gg})
            for (Player p : g.level.players) {
                p.x = gx - 60 - (p == g.level.players[0] ? 0 : 14);
                p.y = 0;
                p.vy = 0;
            }
        int f = 0;
        for (; f < 2000 && !(hg.screen != Game.PLAY && gg.screen != Game.PLAY); f++) {
            hg.input.keyAx = gg.input.keyAx = 1;
            hg.input.keyA = gg.input.keyA = f % 300 > 280; // skip the results at the end
            tick(hg, gg);
        }
        for (int i = 0; i < 80; i++) tick(hg, gg);
        System.out.println("level 1-2 finished together after " + f + " frames: host screen " + hg.screen + " (2 = map), friend screen " + gg.screen + " step "
                + gg.coop.step + " (12/4 = waiting for the next level); cleared in both saves: " + ((hg.save.cleared & 2) != 0) + "/" + ((gg.save.cleared & 2) != 0));
        // the friend closes the game: the host's map says so
        gg.coop.closeNet();
        for (int i = 0; i < 40; i++) tick(hg, gg);
        System.out.println("friend left: host link error = " + (hg.coop.net != null ? hg.coop.net.error : "closed"));
        hg.coop.closeNet();
    }

    private static boolean tougher(Level l) {
        for (Entity e : l.ents) if (e instanceof Ents.Enemy && ((Ents.Enemy) e).toughened) return true;
        return false;
    }

    /** Let the faster phone wait until both simulated the same frame, then compare the two levels. */
    private static boolean sameState(Game hg, Game gg) throws InterruptedException {
        Net hn = hg.coop.net, gn = gg.coop.net;
        for (int i = 0; i < 400; i++) {
            if (hn.simFrame == gn.simFrame) break;
            if (hn.simFrame < gn.simFrame) {
                gn.resend(); // the slower one may still miss some of the faster one's buttons
                hg.tick();
            } else {
                hn.resend();
                gg.tick();
            }
            Thread.sleep(0, 300_000);
        }
        boolean ok = hn.simFrame == gn.simFrame && hg.level.checksum() == gg.level.checksum();
        if (!ok) {
            System.out.println("   frames " + hn.simFrame + " / " + gn.simFrame + ", checksums " + hg.level.checksum() + " / " + gg.level.checksum()
                    + ", coop " + hg.level.coop + "/" + gg.level.coop + ", state " + hg.level.state + "/" + gg.level.state);
            for (int i = 0; i < 2; i++) {
                Player a = hg.level.players[i], b = gg.level.players[i];
                System.out.println(String.format("   hero %d: host sees %.2f,%.2f hp%d dying %b   friend sees %.2f,%.2f hp%d dying %b", i, a.x, a.y, a.hp, a.dying, b.x, b.y, b.hp, b.dying));
            }
            System.out.println("   entities " + hg.level.ents.size() + " / " + gg.level.ents.size());
        }
        return ok;
    }

    public interface Shot {
        void save(Game g, String name);
    }

    /** Screenshots of the screens for two and of a level played together. */
    public static void screens(Shot shot) throws Exception {
        Game hg = new Game(498, 224, NetCheck.mem()), gg = new Game(498, 224, NetCheck.mem());
        for (Game g : new Game[]{hg, gg}) {
            g.save.seenIntro = true;
            g.save.unlocked = Save.LEVELS - 1;
        }
        hg.save.hero = 1;
        gg.save.hero = 3;
        hg.go(Game.COOP, CoopMenu.S_MODE);
        for (int i = 0; i < 40; i++) hg.tick();
        shot.save(hg, "coop_0_mode");
        hg.coop.pending = CoopMenu.HOST;
        hg.coop.afterSelect();
        gg.coop.pending = CoopMenu.JOIN;
        gg.coop.afterSelect();
        for (int i = 0; i < 40; i++) tick(hg, gg);
        shot.save(hg, "coop_1_lobby");
        gg.coop.net.extraSeek.add(new InetSocketAddress("127.0.0.1", hg.coop.net.localPort()));
        for (int i = 0; i < 60; i++) tick(hg, gg);
        shot.save(gg, "coop_2_find");
        gg.coop.joinHost(gg.coop.net.found.get(0).addr);
        for (int i = 0; i < 90; i++) tick(hg, gg);
        shot.save(hg, "coop_3_lobby_ready");
        shot.save(gg, "coop_4_friend_waiting");
        hg.coop.next();
        for (int i = 0; i < 60; i++) tick(hg, gg);
        shot.save(hg, "coop_5_map");
        hg.playLevel(1);
        Bot hb = new Bot(1), gb = new Bot(5);
        for (int i = 0; i < 175; i++) {
            hb.drive(hg);
            gb.drive(gg);
            tick(hg, gg);
        }
        shot.save(hg, "coop_6_level_host");
        shot.save(gg, "coop_7_level_friend");
        hg.coop.closeNet();
        gg.coop.closeNet();
    }
}
