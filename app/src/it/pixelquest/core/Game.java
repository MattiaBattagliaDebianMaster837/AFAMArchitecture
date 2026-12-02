package it.pixelquest.core;

/** Top-level game: screens, flow between them and persistence. Platform independent. */
public final class Game {
    public static final int TITLE = 0, SELECT = 1, MAP = 2, PLAY = 3, PAUSE = 4, GAMEOVER = 5, ENDING = 6, MENU = 7, SHOP = 8, STORY = 9,
            BSETUP = 10, BRESULT = 11, COOP = 12, RSETUP = 13, RPG = 14, QUEST = 15;

    public int W, H;
    public Gfx gfx;
    public final Input input = new Input();
    public final TouchControls touch = new TouchControls();
    public final Audio audio;
    public final Save save;
    public int screen = TITLE, screenT;
    public Level level;
    public int frame;
    public volatile boolean wantsExit;
    private final java.util.concurrent.atomic.AtomicInteger backPresses = new java.util.concurrent.atomic.AtomicInteger();

    // transitions
    private int fade, fadeDir, nextScreen = -1, nextParam;
    // statistics of the current attempt (for the grade) and things carried between levels
    public int attemptFrames, attemptHits, attemptDeaths, attemptKills;
    public int carryPower;
    public float carryEnergy;
    private boolean restarting;
    // checkpoint memory
    public int checkpointLevel = -1;
    public float checkpointX, checkpointY;

    private int selCursor;
    private int pauseCursor;
    private final WorldMap map;
    private Theme titleTheme;
    private Sprite[][] titleHeroes;
    /** title screen: 0 = story mode, 1 = battle mode */
    private int titleChoice;
    /** battle mode screens and choices */
    final BattleMenu bmenu = new BattleMenu(this);
    /** story for two over Wi-Fi */
    final CoopMenu coop = new CoopMenu(this);
    /** the turn-based (RPG) battle: its menus and the battle being played */
    final RpgMenu rmenu = new RpgMenu(this);
    Rpg rpg;
    /** the RPG story (made the first time it is opened) */
    Quest quest;
    private Net.Coop coopHostStart;
    private boolean coopLeave;

    /** Things only the platform can do (Android: keep receiving the friend's broadcasts on Wi-Fi). */
    public interface Platform {
        void netLock(boolean on);
    }

    public Platform platform;

    void netLock(boolean on) {
        if (platform != null) platform.netLock(on);
    }

    // Wi-Fi battle in progress
    private boolean netLeave;
    private String netEnd;
    private int netEndT;
    private final Input[] netIn = {new Input(), new Input()};
    private static final Input NEUTRAL = new Input();

    public Game(int w, int h, Save.Storage storage) {
        Hero.init();
        Art.init();
        UniArt.init();
        audio = new Audio();
        save = new Save(storage);
        audio.musicOn = save.music;
        audio.sfxOn = save.sfx;
        touch.mode = save.controls;
        Music.prewarm();
        resize(w, h);
        map = new WorldMap(this);
        selCursor = save.hero;
        titleTheme = Theme.get(0);
        audio.music(Music.TITLE);
    }

    /** Physical screen size changed: pick a virtual resolution with fixed height 224. */
    public void resizePhysical(int pw, int ph) {
        int vh = 224;
        int vw = Math.round(vh * pw / (float) ph);
        vw = Math.max(360, Math.min(540, vw));
        resize(vw, vh);
    }

    public void resize(int w, int h) {
        if (gfx != null && w == W && h == H) return;
        W = w;
        H = h;
        gfx = new Gfx(w, h);
        touch.W = w;
        touch.H = h;
    }

    /** Tutorial hints adapt to the chosen control scheme. */
    public String hintText(String h) {
        if (save.controls == TouchControls.ARROWS && h.startsWith("LEVETTA"))
            return "FRECCE: CAMMINA. TIENILE PREMUTE PER CORRERE!";
        return h;
    }

    public Hero hero() {
        return Hero.ALL[save.hero];
    }

    // ------------------------------------------------------------------ flow
    void go(int scr, int param) {
        if (nextScreen >= 0) return;
        nextScreen = scr;
        nextParam = param;
        fadeDir = 1;
    }

    private int touchBeforeQuest = -1;

    private void doGo(int scr, int param) {
        // the RPG story walks in all directions: always the stick there, then back to the player's choice
        if (scr == QUEST && screen != QUEST) {
            touchBeforeQuest = touch.mode;
            touch.mode = TouchControls.STICK;
        } else if (scr != QUEST && screen == QUEST && touchBeforeQuest >= 0) touch.mode = touchBeforeQuest;
        screen = scr;
        screenT = 0;
        input.consume();
        switch (scr) {
            case TITLE:
                coop.closeNet();
                coop.pending = CoopMenu.NONE;
                audio.music(Music.TITLE);
                break;
            case COOP:
                level = null;
                coop.enter(param);
                audio.music(Music.TITLE);
                break;
            case SELECT:
                selCursor = save.hero;
                audio.music(Music.TITLE);
                break;
            case SHOP:
                shopHero = save.hero;
                shopRow = 0;
                break;
            case STORY:
                storyPage = 0;
                storyChapter = Math.max(0, Math.min(STORIES.length - 1, param));
                audio.music(storyChapter == 0 ? Music.W1 : storyChapter >= 2 ? Music.W8 : Music.W5);
                break;
            case MAP:
                if (!save.seenIntro) { // the very first time: the story of the journey before the map
                    save.seenIntro = true;
                    save.store();
                    doGo(STORY, 0);
                    return;
                }
                level = null;
                map.enter();
                audio.music(Music.MAP);
                break;
            case PLAY:
                if (param == -4 || param == -5) startCoop(param);
                else if (param < 0) startBattle(param);
                else startLevel(param);
                break;
            case BSETUP:
                level = null;
                bmenu.enterSetup(param);
                audio.music(Music.TITLE);
                break;
            case BRESULT:
                audio.music(Music.CLEAR);
                break;
            case RSETUP:
                level = null;
                rpg = null;
                rmenu.enter(param);
                audio.music(Music.TITLE);
                break;
            case QUEST:
                level = null;
                if (quest == null) quest = new Quest(this);
                quest.enter();
                break;
            case RPG: {
                level = null;
                rmenu.cfg.seed = rmenu.cfg.seed * 31 + 7919; // a rematch plays out differently
                rpg = new Rpg(this, rmenu.cfg);
                boolean boss = false;
                for (Rpg.Unit f : rpg.foes) if (f.foe.boss) boss = true;
                audio.music(boss ? Music.BOSS : Music.W2);
                break;
            }
            case GAMEOVER:
                level = null;
                audio.music(Music.GAMEOVER);
                break;
            case ENDING:
                level = null;
                audio.music(Music.ENDING);
                break;
        }
    }

    private void startLevel(int index) {
        LevelDef def = Levels.get(index);
        if (!restarting) {
            attemptFrames = attemptHits = attemptDeaths = attemptKills = 0;
        }
        restarting = false;
        boolean fromCk = checkpointLevel == index;
        if (checkpointLevel != index) checkpointLevel = -1;
        level = new Level(this, def, fromCk);
        audio.music(def.music);
        audio.restartMusic();
    }

    /**
     * Story for two: a level started by the host (-4) or received by the friend's phone (-5). Both phones build the
     * same level from the same data (heroes, upgrades, checkpoint) and then run it in lockstep.
     */
    private void startCoop(int param) {
        Net n = coop.net;
        Net.Coop c = param == -4 ? coopHostStart : n != null ? n.coopStart : null;
        if (n == null || c == null) {
            go(param == -4 ? MAP : COOP, param == -4 ? 0 : CoopMenu.S_MODE);
            return;
        }
        attemptFrames = attemptHits = attemptDeaths = attemptKills = 0;
        restarting = false;
        checkpointLevel = c.ck ? c.level : -1;
        checkpointX = c.ckX;
        checkpointY = c.ckY;
        LevelDef def = Levels.get(c.level);
        level = new Level(this, def, c.ck);
        level.makeCoop(new int[]{c.hostHero, c.guestHero}, new int[]{c.hostUpg, c.guestUpg}, n.host ? 0 : 1, c.simW);
        if (n.host) n.beginMatch();
        else n.beginCoop(c);
        netReset();
        coopLeave = false;
        touch.cancelAll();
        audio.music(def.music);
        audio.restartMusic();
    }

    /** Story for two: both heroes fell. The level starts again from the checkpoint, on both phones at once. */
    void onCoopFailed(Level l) {
        attemptDeaths++;
        Level nl = new Level(this, l.def, checkpointLevel == l.def.index);
        nl.makeCoop(l.coopHeroes, l.coopUpgs, l.localIdx, l.simW);
        level = nl;
        audio.music(l.def.music);
        audio.restartMusic();
    }

    public void onPlayerDied() {
        if (level == null || nextScreen >= 0) return;
        save.lives--;
        attemptDeaths++;
        carryPower = Combat.NONE;
        carryEnergy = level.player.energy * 0.5f;
        if (save.lives <= 0) {
            save.lives = 5;
            checkpointLevel = -1;
            save.store();
            go(GAMEOVER, 0);
        } else {
            save.store();
            restarting = true;
            go(PLAY, level.def.index);
        }
    }

    public void onLevelClear(Level l) {
        if (nextScreen >= 0) return;
        if (l.coopHeroes != null && coop.net != null) coop.net.linger();
        int idx = l.def.index;
        if (l.grade > save.grades[idx]) save.grades[idx] = l.grade;
        carryPower = l.player.power;
        carryEnergy = l.player.energy;
        boolean wasCleared = save.isCleared(idx);
        save.cleared |= 1L << idx;
        save.gems[idx] |= l.gems;
        boolean first = idx < Save.MAIN_LEVELS ? save.unlocked <= idx : !wasCleared;
        if (idx < Save.MAIN_LEVELS && save.unlocked < idx + 1 && idx + 1 < Save.MAIN_LEVELS) save.unlocked = idx + 1;
        checkpointLevel = -1;
        save.store();
        if (l.coopHeroes != null && coop.net != null && !coop.net.host) { // the friend's phone waits for the host's next level
            go(idx == Save.MAIN_LEVELS - 1 ? ENDING : COOP, CoopMenu.S_WAIT);
            return;
        }
        if (idx == Save.MAIN_LEVELS - 1) {
            go(ENDING, 0);
            return;
        }
        if (idx == LevelDef.PROLOGUE_LEVELS - 1 && first) {
            map.pendingAdvance = true;
            go(STORY, 1);
            return;
        }
        if (idx == Save.LEVELS - 1 && first) { // the special world is done: back towards Palermo
            go(STORY, 3);
            return;
        }
        map.pendingAdvance = first;
        go(MAP, 0);
    }

    /** Hardware back button. Returns true if handled. */
    public void onBack() {
        backPresses.incrementAndGet();
    }

    /** App went to background. */
    public void onPauseApp() {
        if (coop.net != null) { // the story for two can't wait in the background: leave it (the friend goes on alone)
            coop.closeNet();
            if (level != null && level.coop) level.dropPartner("COLLEGAMENTO CHIUSO");
            if (screen == COOP) {
                screen = COOP;
                coop.enter(CoopMenu.S_MODE);
            }
        }
        if (bmenu.net != null) { // a Wi-Fi battle can't wait in the background: leave it (the friend is told)
            bmenu.closeNet();
            if (screen == PLAY || screen == BSETUP || screen == BRESULT || screen == PAUSE) {
                screen = BSETUP;
                bmenu.enterSetup(BattleMenu.S_MODE);
                level = null;
            }
        }
        if (screen == PLAY && level != null && level.state == Level.PLAY) {
            screen = PAUSE;
            pauseCursor = 0;
        }
        touch.cancelAll();
        save.store();
    }

    // ------------------------------------------------------------------ tick
    public void tick() {
        frame++;
        screenT++;
        touch.enabled = screen == PLAY || screen == MAP || screen == RPG || screen == QUEST;
        touch.showS = screen == PLAY && level != null || screen == QUEST && quest != null
                && (quest.mode == Quest.M_FIELD || quest.mode == Quest.M_BATTLE && quest.rpg != null && quest.rpg.heroes.get(0).hasKid);
        if (screen == BSETUP || screen == BRESULT) bmenu.netTick();
        if (coop.net != null && screen != PLAY) coop.netTick();
        touch.sFill = level != null ? level.player.energy / Player.ENERGY_MAX : 0;
        touch.poll();
        input.latch(touch);
        input.backP = backPresses.getAndSet(0) > 0;

        if (fadeDir != 0) {
            fade += fadeDir * 34;
            if (fade >= 255) {
                fade = 255;
                fadeDir = -1;
                int s = nextScreen;
                nextScreen = -1;
                doGo(s, nextParam);
            } else if (fade <= 0) {
                fade = 0;
                fadeDir = 0;
            }
            if (fadeDir == 1) return;
        }

        switch (screen) {
            case TITLE: updateTitle(); break;
            case SELECT: updateSelect(); break;
            case MAP: map.update(); break;
            case PLAY: updatePlay(); break;
            case PAUSE: updatePause(); break;
            case MENU: updatePause(); break;
            case SHOP: updateShop(); break;
            case BSETUP: bmenu.updateSetup(); break;
            case BRESULT: bmenu.updateResults(); break;
            case RSETUP: rmenu.update(); break;
            case RPG: updateRpg(); break;
            case QUEST: if (quest != null) quest.update(input); break;
            case COOP: coop.update(); break;
            case STORY:
                if (screenT > 40 && (input.aP || input.bP || !touch.taps.isEmpty() || input.backP)) {
                    screenT = 0;
                    Sfx.play(Sfx.SELECT);
                    if (++storyPage >= STORIES[storyChapter].length) go(MAP, 0);
                }
                break;
            case GAMEOVER:
                if (screenT > 90 && (input.aP || !touch.taps.isEmpty() || input.backP)) go(MAP, 0);
                break;
            case ENDING:
                if (screenT > 240 && (input.aP || !touch.taps.isEmpty() || input.backP)) {
                    if (coop.net != null && !coop.net.host) go(COOP, CoopMenu.S_WAIT);
                    else go(MAP, 0);
                }
                break;
        }
    }

    private void updateRpg() {
        if (rpg == null) return;
        rpg.update(input);
        int c = rpg.exitChoice;
        if (c < 0) return;
        rpg.exitChoice = -1;
        if (c == 0) go(RPG, 0); // the same battle again
        else if (c == 1) go(RSETUP, RpgMenu.S_TEAM);
        else go(TITLE, 0);
    }

    private void updateTitle() {
        if (input.backP) {
            wantsExit = true;
            return;
        }
        if (screenT <= 20) return;
        if (input.leftP || input.rightP) {
            titleChoice = (titleChoice + (input.leftP ? 2 : 1)) % 3;
            Sfx.play(Sfx.SELECT);
        }
        int pick = -1;
        if (input.aP || input.cP) pick = titleChoice;
        for (float[] tp : touch.taps)
            for (int k = 0; k < 3; k++) {
                int[] r = titleButton(k);
                if (tp[0] >= r[0] && tp[0] < r[0] + r[2] && tp[1] >= r[1] && tp[1] < r[1] + r[3]) pick = k;
            }
        if (pick < 0) return;
        titleChoice = pick;
        Sfx.play(Sfx.CONFIRM);
        if (pick == 0) go(COOP, CoopMenu.S_MODE); // story mode: alone (everything as before) or for two
        else if (pick == 1) go(QUEST, 0); // the RPG story
        else go(BSETUP, BattleMenu.S_TYPE); // battle mode: smash (as before) or turn-based (RPG)
    }

    /** The STORIA / STORIA RPG / BATTAGLIA buttons on the title screen. */
    private int[] titleButton(int k) {
        int bw = W >= 440 ? 132 : (W - 32) / 3, bh = 24;
        return new int[]{W / 2 - (3 * bw + 16) / 2 + k * (bw + 8), 96, bw, bh};
    }

    private void updateSelect() {
        if (input.backP) {
            if (coop.net != null) coop.afterSelect(); // keep the hero, back to the game for two
            else if (coop.pending != CoopMenu.NONE) go(COOP, CoopMenu.S_MODE);
            else go(TITLE, 0);
            return;
        }
        int n = save.storyHeroes();
        if (input.leftP) {
            selCursor = (selCursor + n - 1) % n;
            Sfx.play(Sfx.SELECT);
        }
        if (input.rightP) {
            selCursor = (selCursor + 1) % n;
            Sfx.play(Sfx.SELECT);
        }
        boolean confirm = input.aP;
        for (float[] tp : touch.taps) {
            float x = tp[0], y = tp[1];
            if (y > 190) { // portrait strip
                int k = portraitAt(x);
                if (k >= 0) {
                    if (k == selCursor) confirm = true;
                    else {
                        selCursor = k;
                        Sfx.play(Sfx.SELECT);
                    }
                }
            } else if (x < W / 2f - 130) {
                selCursor = (selCursor + n - 1) % n;
                Sfx.play(Sfx.SELECT);
            } else if (x > W / 2f + 130) {
                selCursor = (selCursor + 1) % n;
                Sfx.play(Sfx.SELECT);
            } else if (y > 26) confirm = true;
        }
        if (confirm && screenT > 10) {
            save.hero = selCursor;
            save.store();
            Sfx.play(Sfx.CONFIRM);
            if (coop.pending != CoopMenu.NONE || coop.net != null) coop.afterSelect();
            else go(MAP, 0);
        }
    }

    private int portraitAt(float x) {
        int n = save.storyHeroes();
        int x0 = W / 2 - n * 24 / 2;
        int k = (int) Math.floor((x - x0) / 24);
        return k >= 0 && k < n ? k : -1;
    }

    private void updatePlay() {
        if (level.battle != null && level.battle.net != null) {
            updateNetPlay(level.battle);
            return;
        }
        if (level.coop) {
            updateCoopPlay();
            return;
        }
        if (level.coopHeroes != null && coop.net != null && !coop.net.host) { // going on alone: the host started another level
            coop.net.poll();
            if (coop.net.coopStart != null) {
                go(PLAY, -5);
                return;
            }
        }
        if (input.pauseP || input.backP) {
            if (level.state == Level.PLAY) {
                screen = PAUSE;
                pauseCursor = 0;
                Sfx.play(Sfx.PAUSE);
                input.consume();
                return;
            }
        }
        level.update(input);
        if (level.battle != null && level.battle.over && level.battle.overT > 140) {
            bmenu.last = level.battle;
            go(BRESULT, 0);
        }
    }

    /**
     * Battle mode: a new fight with the choices of the setup screens (also used for the rematch).
     * -1 against the phone, -2 Wi-Fi match created here, -3 Wi-Fi match of the friend's phone.
     */
    private void startBattle(int param) {
        Battle b;
        Net n = bmenu.net;
        Battle.Config c = param == -2 ? bmenu.netCfg : param == -3 && n != null ? n.startCfg : null;
        if (param == -1 || n == null || c == null) b = new Battle(this, bmenu.cfg);
        else {
            b = new Battle(this, c, param == -2 ? 0 : 1, n);
            n.beginMatch();
            netReset();
        }
        level = b.level;
        bmenu.last = b;
        netLeave = false;
        netEnd = null;
        netEndT = 0;
        touch.cancelAll();
    }

    /**
     * Story for two: lockstep, as in the Wi-Fi battle. If the friend leaves, the link breaks or the two games
     * differ, this phone goes on alone. Pausing asks whether to leave the level (the friend goes on alone).
     */
    private void updateCoopPlay() {
        Net n = coop.net;
        if (n == null) {
            level.dropPartner("COLLEGAMENTO CHIUSO: CONTINUI DA SOLO");
            return;
        }
        n.poll();
        if (!n.host && n.coopStart != null) { // the host already moved on to another level: join it
            go(PLAY, -5);
            return;
        }
        String why = n.error != null ? n.error : n.desync ? "LE DUE PARTITE NON SONO PIÙ UGUALI" : n.peerQuit == n.matchId ? "L'AMICO HA LASCIATO IL LIVELLO" : null;
        if (why != null) {
            if (n.error != null) coop.closeNet();
            else n.quitMatch();
            level.dropPartner(why + ": CONTINUI DA SOLO");
            netReset();
            return;
        }
        if (coopLeave) {
            boolean leave = input.aP, stay = input.bP || input.pauseP || input.backP;
            for (float[] tp : touch.taps) {
                if (inRect(leaveBtn(0), tp[0], tp[1])) leave = true;
                if (inRect(leaveBtn(1), tp[0], tp[1])) stay = true;
            }
            if (leave) {
                n.quitMatch();
                coopLeave = false;
                carryPower = level.player.power;
                carryEnergy = level.player.energy;
                checkpointLevel = -1;
                if (n.host) go(MAP, 0);
                else go(COOP, CoopMenu.S_WAIT);
                return;
            }
            if (stay) coopLeave = false;
        } else if (input.pauseP || input.backP) {
            coopLeave = true;
            Sfx.play(Sfx.PAUSE);
        }
        n.pushLocal(coopLeave ? NEUTRAL : input);
        int shown = netAdvance(n);
        n.waiting = shown == 0 ? n.waiting + 1 : 0;
        netCount(shown);
    }

    private void renderCoopOverlay(Gfx g, Net n) {
        if (n.rttMs >= 0) g.textO("PING " + Math.round(n.rttMs), W - 34 - Gfx.textW("PING " + Math.round(n.rttMs), 1), 36, 0xFFC0C0D8, 0xFF000000, 1);
        String box = null;
        if (coopLeave) box = "ESCI DAL LIVELLO? L'AMICO CONTINUA DA SOLO";
        else if (n.waiting > 20) box = "ATTENDO L'AMICO" + "...".substring(0, (frame / 20) % 4);
        if (box == null) return;
        int bw = Math.max(240, Gfx.textW(box, 1) + 30), bh = coopLeave ? 62 : 40;
        g.fillA(W / 2 - bw / 2, H / 2 - 24, bw, bh, 0xFF0A0A1A, 220);
        g.rect(W / 2 - bw / 2, H / 2 - 24, bw, bh, 0xFFFFE070);
        g.textC(box, W / 2, H / 2 - 14, 0xFFFFFFFF, 0xFF000000, 1);
        if (coopLeave) {
            String[] lb = {"ESCI", "CONTINUA"};
            for (int k = 0; k < 2; k++) {
                int[] r = leaveBtn(k);
                g.fillA(r[0], r[1], r[2], r[3], k == 0 ? 0xFF8A1A2A : 0xFF1A1A2A, 230);
                g.rect(r[0], r[1], r[2], r[3], 0xFFFFE070);
                g.textC(lb[k], r[0] + r[2] / 2, r[1] + 8, 0xFFFFFFFF, 0xFF000000, 1);
            }
        }
    }

    /** On the host's map: who is playing with you. */
    private void renderCoopBadge(Gfx g) {
        Net n = coop.net;
        if (n == null || !n.host) return;
        String s;
        int col;
        if (n.connected()) {
            String nm = n.peerHero >= 0 ? Hero.ALL[n.peerHero].name : "";
            s = "IN DUE CON " + (nm.indexOf(' ') > 0 ? nm.substring(0, nm.indexOf(' ')) : nm) + (n.rttMs >= 0 ? "  (PING " + Math.round(n.rttMs) + ")" : "");
            col = 0xFF7CFF7C;
        } else {
            s = n.error != null ? n.error + ": I LIVELLI SI GIOCANO DA SOLI" : "L'AMICO NON È COLLEGATO";
            col = 0xFFFF9A7A;
        }
        int tw = Gfx.textW(s, 1) + 16;
        g.fillA(W / 2 - tw / 2, H - 46, tw, 14, 0xFF0A0A1A, 200);
        g.textC(s, W / 2, H - 43, col, 0xFF000000, 1);
    }

    private int[] leaveBtn(int k) {
        return new int[]{W / 2 + (k == 0 ? -110 : 10), H / 2 + 6, 100, 22};
    }

    private static boolean inRect(int[] r, float x, float y) {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }

    /**
     * Wi-Fi battle: lockstep. Every frame this phone's buttons are recorded for a frame a little in the future and
     * sent; the battle advances only when the friend's buttons for that frame have arrived. Pausing does not stop
     * the match for the friend: it asks whether to leave.
     */
    private void updateNetPlay(Battle b) {
        Net n = b.net;
        n.poll();
        if (netEnd == null) {
            if (n.error != null) netEnd = n.error;
            else if (n.desync) netEnd = "LE DUE PARTITE NON SONO PIÙ UGUALI";
        }
        if (netEnd != null) {
            if (++netEndT > 60 && (input.aP || !touch.taps.isEmpty() || input.backP)) {
                bmenu.closeNet();
                netEnd = null;
                go(BSETUP, BattleMenu.S_MODE);
            }
            return;
        }
        if (netLeave) {
            boolean leave = input.aP, stay = input.bP || input.pauseP || input.backP;
            for (float[] tp : touch.taps) {
                if (inRect(leaveBtn(0), tp[0], tp[1])) leave = true;
                if (inRect(leaveBtn(1), tp[0], tp[1])) stay = true;
            }
            if (leave) {
                bmenu.closeNet();
                netLeave = false;
                go(BSETUP, BattleMenu.S_MODE);
                return;
            }
            if (stay) netLeave = false;
        } else if (input.pauseP || input.backP) {
            netLeave = true;
            Sfx.play(Sfx.PAUSE);
        }
        n.pushLocal(netLeave || b.over ? NEUTRAL : input);
        int shown = netAdvance(n);
        n.waiting = shown == 0 ? n.waiting + 1 : 0;
        netCount(shown);
    }

    /** Smoothness (tests): game ticks that showed no new frame, the longest run of them. */
    public int netStalls, netLongestStall;
    private int netStallRun;

    private void netCount(int shown) {
        if (shown == 0) {
            netStalls++;
            netLongestStall = Math.max(netLongestStall, ++netStallRun);
        } else netStallRun = 0;
    }

    // ------------------------------------------------------------------ Wi-Fi: sure frames, guessed frames
    /** the sure state of the match, saved before frames played on a guess of the friend's buttons */
    private final Rewind rewind = new Rewind();
    /** frames shown so far, sure or guessed (-1: only sure frames are shown) */
    private int guessedTo = -1;
    /** frames whose sounds have been played */
    private int soundsTo;
    /** frames played again after a wrong guess (tests) */
    public int netReplayed, netGuessed;

    private void netReset() {
        rewind.clear();
        guessedTo = -1;
        soundsTo = 0;
    }

    /**
     * Advance a Wi-Fi match (battle or story for two) to "now": first the frames whose buttons are all known (the
     * sure ones: they alone play music, change screens and count for the save), then, if the friend's buttons are
     * late, frames played on a guess, shown at once so the game never stops. When the late buttons arrive, the sure
     * state is put back and those frames are played again with them. Returns how many new frames are on screen.
     */
    private int netAdvance(Net n) {
        int before = guessedTo >= 0 ? guessedTo : n.simFrame;
        int target = n.target();
        if (rewind.saved() && n.peerKnown(n.simFrame)) { // the friend's buttons arrived: back to the sure state
            rewind.restore();
            rewind.clear();
            netReplayed += guessedTo - n.simFrame;
            guessedTo = -1;
        }
        if (guessedTo < 0) {
            while (n.simFrame < target && n.peerKnown(n.simFrame)) {
                int f = n.simFrame;
                n.fill(f, netIn[0], netIn[1]);
                Rewind.quiet = f < soundsTo; // sounds only the first time a frame is shown
                netStep();
                Rewind.quiet = false;
                soundsTo = Math.max(soundsTo, f + 1);
                n.stepped(f % 30 == 0 ? netChecksum() : 0);
                if (netEndOfSureFrame(n)) return 1;
            }
        }
        if (n.simFrame < target && nextScreen < 0) {
            int from = guessedTo >= 0 ? guessedTo : n.simFrame;
            if (guessedTo < 0) rewind.save(netRoot());
            Rewind.predicting = true;
            try {
                for (int f = from; f < target; f++) {
                    n.fill(f, netIn[0], netIn[1]);
                    Rewind.quiet = f < soundsTo;
                    netStep();
                    soundsTo = Math.max(soundsTo, f + 1);
                    netGuessed++;
                }
            } finally {
                Rewind.predicting = false;
                Rewind.quiet = false;
            }
            guessedTo = target;
        }
        int now = guessedTo >= 0 ? guessedTo : n.simFrame;
        return now - before;
    }

    private Object netRoot() {
        return level.battle != null ? level.battle : level;
    }

    private void netStep() {
        if (level.battle != null) level.battle.update(netIn);
        else level.updateCoop(netIn);
    }

    private int netChecksum() {
        return level.battle != null ? level.battle.checksum() : level.checksum();
    }

    /** After a sure frame: the end of a battle, a level cleared or failed by the two. True: stop playing frames. */
    private boolean netEndOfSureFrame(Net n) {
        Battle b = level.battle;
        if (b != null) {
            if (b.over && b.overT > 140) {
                bmenu.last = b;
                n.linger(); // the friend may be a frame or two behind: keep its last buttons coming
                go(BRESULT, 0);
                return true;
            }
            return false;
        }
        if (level.endNow == Level.END_FAILED) { // both fell: the level starts again from the checkpoint
            onCoopFailed(level);
            netReset();
            soundsTo = n.simFrame;
            return false;
        }
        if (level.endNow == Level.END_CLEAR) {
            onLevelClear(level);
            return true;
        }
        return false;
    }

    private void renderNetOverlay(Gfx g, Net n) {
        if (n.rttMs >= 0) g.textO("PING " + Math.round(n.rttMs), W - 34 - Gfx.textW("PING " + Math.round(n.rttMs), 1), 28, 0xFFC0C0D8, 0xFF000000, 1);
        String box = null, sub = null;
        if (netEnd != null) {
            box = netEnd;
            sub = netEndT > 60 ? "TOCCA PER CONTINUARE" : "";
        } else if (netLeave) box = "ESCI DALLA PARTITA?";
        else if (n.waiting > 20 && !level.battle.over) box = "ATTENDO L'AMICO" + "...".substring(0, (frame / 20) % 4);
        if (box == null) return;
        int bw = Math.max(240, Gfx.textW(box, 1) + 30), bh = netLeave ? 62 : 40;
        g.fillA(W / 2 - bw / 2, H / 2 - 24, bw, bh, 0xFF0A0A1A, 220);
        g.rect(W / 2 - bw / 2, H / 2 - 24, bw, bh, 0xFFFFE070);
        g.textC(box, W / 2, H / 2 - 14, 0xFFFFFFFF, 0xFF000000, 1);
        if (sub != null) g.textC(sub, W / 2, H / 2, 0xFFC0C0D8, 0xFF000000, 1);
        if (netLeave) {
            String[] lb = {"ESCI", "CONTINUA"};
            for (int k = 0; k < 2; k++) {
                int[] r = leaveBtn(k);
                g.fillA(r[0], r[1], r[2], r[3], k == 0 ? 0xFF8A1A2A : 0xFF1A1A2A, 230);
                g.rect(r[0], r[1], r[2], r[3], 0xFFFFE070);
                g.textC(lb[k], r[0] + r[2] / 2, r[1] + 8, 0xFFFFFFFF, 0xFF000000, 1);
            }
        }
    }

    // menu item ids
    private static final int I_CONTINUE = 0, I_CONTROLS = 1, I_VIBRATION = 2, I_MUSIC = 3, I_SFX = 4, I_EXIT_LEVEL = 5,
            I_HERO = 6, I_TITLE = 7, I_SHOP = 8;

    private int[] menuIds() {
        if (screen == MENU) return new int[]{I_CONTINUE, I_SHOP, I_HERO, I_CONTROLS, I_VIBRATION, I_MUSIC, I_SFX, I_TITLE};
        return new int[]{I_CONTINUE, I_CONTROLS, I_VIBRATION, I_MUSIC, I_SFX, I_EXIT_LEVEL};
    }

    private String menuLabel(int id) {
        switch (id) {
            case I_CONTINUE: return "CONTINUA";
            case I_CONTROLS: return "COMANDI: " + (save.controls == TouchControls.ARROWS ? "FRECCE" : "LEVETTA");
            case I_VIBRATION: return "VIBRAZIONE: " + (save.vibration ? "SI" : "NO");
            case I_MUSIC: return "MUSICA: " + (save.music ? "SI" : "NO");
            case I_SFX: return "EFFETTI: " + (save.sfx ? "SI" : "NO");
            case I_EXIT_LEVEL: return level != null && level.battle != null ? "ESCI DALLA BATTAGLIA" : "ESCI DAL LIVELLO";
            case I_HERO: return "CAMBIA PERSONAGGIO";
            case I_SHOP: return "POTENZIAMENTI (NEGOZIO)";
            default: return "SCHERMATA DEL TITOLO";
        }
    }

    /** Opens the map menu (options). */
    void openMapMenu() {
        screen = MENU;
        pauseCursor = 0;
        input.consume();
        Sfx.play(Sfx.PAUSE);
    }

    private void closeMenu() {
        screen = screen == MENU ? MAP : PLAY;
        input.consume();
        Sfx.play(Sfx.PAUSE);
    }

    private void updatePause() {
        int[] ids = menuIds();
        if (input.upP) {
            pauseCursor = (pauseCursor + ids.length - 1) % ids.length;
            Sfx.play(Sfx.SELECT);
        }
        if (input.downP) {
            pauseCursor = (pauseCursor + 1) % ids.length;
            Sfx.play(Sfx.SELECT);
        }
        int chosen = -1;
        if (input.aP) chosen = ids[pauseCursor];
        if (input.pauseP || input.backP || input.bP) chosen = I_CONTINUE;
        for (float[] tp : touch.taps) {
            for (int i = 0; i < ids.length; i++) {
                int y = pauseItemY(i);
                if (tp[1] >= y - 5 && tp[1] < y + 13 && Math.abs(tp[0] - W / 2f) < 100) {
                    pauseCursor = i;
                    chosen = ids[i];
                }
            }
        }
        if (chosen < 0) return;
        switch (chosen) {
            case I_CONTINUE:
                closeMenu();
                break;
            case I_CONTROLS:
                save.controls = save.controls == TouchControls.ARROWS ? TouchControls.STICK : TouchControls.ARROWS;
                touch.mode = save.controls;
                touch.cancelAll();
                save.store();
                Sfx.play(Sfx.SELECT);
                break;
            case I_VIBRATION:
                save.vibration = !save.vibration;
                save.store();
                Sfx.play(Sfx.SELECT);
                break;
            case I_MUSIC:
                save.music = !save.music;
                audio.musicOn = save.music;
                save.store();
                break;
            case I_SFX:
                save.sfx = !save.sfx;
                audio.sfxOn = save.sfx;
                save.store();
                Sfx.play(Sfx.SELECT);
                break;
            case I_EXIT_LEVEL:
                if (level.battle != null) {
                    go(BSETUP, 0);
                    break;
                }
                carryPower = level.player.power;
                carryEnergy = level.player.energy;
                checkpointLevel = -1;
                go(MAP, 0);
                break;
            case I_HERO:
                Sfx.play(Sfx.CONFIRM);
                go(SELECT, 0);
                break;
            case I_TITLE:
                go(TITLE, 0);
                break;
            case I_SHOP:
                Sfx.play(Sfx.CONFIRM);
                go(SHOP, 0);
                break;
        }
    }

    private int pauseItemY(int i) {
        return 56 + i * 18;
    }

    // ------------------------------------------------------------------ render
    public void render() {
        Gfx g = gfx;
        switch (screen) {
            case TITLE: renderTitle(g); break;
            case SELECT: renderSelect(g); break;
            case MAP:
                map.render(g);
                renderCoopBadge(g);
                break;
            case PLAY: renderPlay(g, true); break;
            case PAUSE: renderPause(g); break;
            case MENU: renderPause(g); break;
            case SHOP: renderShop(g); break;
            case BSETUP: bmenu.renderSetup(g); break;
            case BRESULT: bmenu.renderResults(g); break;
            case RSETUP: rmenu.render(g); break;
            case RPG: if (rpg != null) rpg.render(g); break;
            case QUEST: if (quest != null) quest.render(g); break;
            case COOP: coop.render(g); break;
            case STORY: renderStory(g); break;
            case GAMEOVER: renderGameOver(g); break;
            case ENDING: renderEnding(g); break;
        }
        if (fade > 0) g.fillA(0, 0, W, H, 0xFF000000, fade);
    }

    private void renderPlay(Gfx g, boolean controls) {
        level.render(g);
        level.renderHud(g);
        if (controls && level.state == Level.PLAY) {
            touch.visible = true;
            touch.draw(g, level.player.carrying != null ? "CALCIA" : level.player.tailHeld != null ? "LANCIA" : level.player.hero.cLabel(), true, true);
        }
        if (level.battle != null && level.battle.net != null) renderNetOverlay(g, level.battle.net);
        if (level.coop && coop.net != null) renderCoopOverlay(g, coop.net);
    }

    private void renderPause(Gfx g) {
        boolean mapMenu = screen == MENU;
        if (mapMenu) map.render(g);
        else renderPlay(g, false);
        g.dim(0xFF000010, 160);
        g.textC(mapMenu ? "MENU" : "PAUSA", W / 2, 24, 0xFFFFE070, 0xFF000000, 3);
        int[] ids = menuIds();
        for (int i = 0; i < ids.length; i++) {
            int y = pauseItemY(i);
            boolean sel = i == pauseCursor;
            if (sel) {
                g.fillA(W / 2 - 96, y - 5, 192, 17, 0xFFFFFFFF, 40);
                g.text("\u0004", W / 2 - 90, y, 0xFFFFE070);
            }
            g.textC(menuLabel(ids[i]), W / 2, y, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
        }
        String foot;
        if (ids[pauseCursor] == I_CONTROLS)
            foot = save.controls == TouchControls.ARROWS ? "FRECCE: TIENI PREMUTO PER CORRERE" : "LEVETTA: SPINGI AL BORDO PER CORRERE";
        else foot = mapMenu ? "B: CHIUDI" : level.def.code + " " + level.def.name;
        g.textC(foot, W / 2, H - 16, 0xFFAAB4D0, 0xFF000000, 1);
    }

    private void renderTitle(Gfx g) {
        float cam = frame * 0.6f;
        titleTheme.drawBackground(g, cam, 0, H, frame);
        // ground strip
        Theme th = titleTheme;
        int gy = H - 40;
        for (int x = -16; x < W + 16; x += 16) {
            int ox = x - ((int) cam % 16);
            g.blit(th.ground[2 | 8], ox, gy);
            g.blit(th.ground[1 | 2 | 8], ox, gy + 16);
            g.blit(th.ground[1 | 2 | 8], ox, gy + 32);
        }
        // confetti: it's a party
        int[] confetti = {0xFFFF4A6A, 0xFF4AE0FF, 0xFF7CFF5A, 0xFFFFE04A, 0xFFB07AFF, 0xFFFFA03A};
        for (int k = 0; k < 34; k++) {
            int sx = (int) ((k * 83 + frame * (0.4f + (k % 3) * 0.25f) + StrictMath.sin((frame + k * 19) * 0.04) * 8) % W);
            int sy = (int) ((k * 47 + frame * (0.7f + (k % 4) * 0.2f)) % (gy + 10));
            boolean flat = ((frame / 6 + k) % 2) == 0;
            g.fill(sx, sy, flat ? 3 : 1, flat ? 1 : 3, confetti[k % confetti.length]);
        }
        // logo: UNI in Unipa gold and red, PARTY with dancing coloured letters
        String logo = "UNIPARTY";
        int sc = W >= 440 ? 6 : 5;
        int adv = Font.ADV * sc;
        int lx = W / 2 - Gfx.textW(logo, sc) / 2, ly = 16 + (int) Math.round(StrictMath.sin(frame * 0.05) * 2);
        int[] lc = {0xFFFFD040, 0xFFFFD040, 0xFFFFD040, 0xFFFF5A8A, 0xFF4AD8FF, 0xFF7CF05A, 0xFFFFA03A, 0xFFC08AFF};
        for (int i = 0; i < logo.length(); i++) {
            String ch = logo.substring(i, i + 1);
            boolean party = i >= 3;
            int dy = party ? (int) Math.round(StrictMath.sin(frame * 0.12 + i * 0.9) * 3) : 0;
            g.text(ch, lx + i * adv + 3, ly + dy + 4, 0xFF2A0A14, sc, 255);
            g.textO(ch, lx + i * adv, ly + dy, lc[i], party ? 0xFF1A1440 : 0xFF8A1A2A, sc);
        }
        // graduation cap on the I of UNI
        int capX = lx + 2 * adv + 2 * sc, capY = ly - 6;
        g.fill(capX - 9, capY, 20, 3, 0xFF1A1A22);
        g.fill(capX - 4, capY + 3, 10, 4, 0xFF1A1A22);
        g.fill(capX + 9, capY + 1, 1, 7, 0xFFFFD040);
        g.textC("MATTIA, GIUSEPPE, FRANCESCO, ANDREA E PAOLO", W / 2, ly + 7 * sc + 12, 0xFFFFFFFF, 0xFF1A1A3A, 1);
        g.textC("DA CAPO D'ORLANDO ALLA LAUREA", W / 2, ly + 7 * sc + 26, 0xFFFFE070, 0xFF1A1A3A, 1);
        // all the heroes running together, each one hopping now and then
        int n = Hero.ALL.length, gap = Math.min(64, (W - 80) / n);
        if (titleHeroes == null) titleHeroes = new Sprite[n][HeroArt.FRAMES];
        for (int i = 0; i < n; i++) {
            int phase = (frame + i * 29) % 150;
            float hop = phase < 28 ? (float) StrictMath.sin(phase / 28.0 * Math.PI) * 22 : 0;
            int f = hop > 0 ? (phase < 14 ? HeroArt.JUMP : HeroArt.FALL) : HeroArt.RUN0 + (frame / 5 + i * 2) % 4;
            if (titleHeroes[i][f] == null) titleHeroes[i][f] = Hero.ALL[i].frames[f].scaled(2);
            Sprite s = titleHeroes[i][f];
            int hx = W / 2 - (n * gap) / 2 + i * gap + (gap - s.w) / 2;
            g.fillA(hx + 8, gy - 2, s.w - 16, 3, 0xFF000000, 60);
            g.blit(s, hx, gy - s.h + 1 - (int) hop);
        }
        // a slime chasing them, for fun
        g.blit(Art.slime[0][(frame / 12) % 2].scaled(2), W / 2 - (n * gap) / 2 - 44, gy - 22);
        // mode choice
        String[] modes = {"STORIA", "STORIA RPG", "BATTAGLIA"};
        int[] modeCol = {0xFF2A5AB0, 0xFF2A8A3A, 0xFF8A1A2A};
        for (int k = 0; k < 3; k++) {
            int[] r = titleButton(k);
            boolean sel = k == titleChoice;
            int pulse = sel ? (int) Math.round(StrictMath.sin(frame * 0.15) * 1) : 0;
            g.fillA(r[0] + 2, r[1] + 3, r[2], r[3], 0xFF000000, 90);
            g.fillA(r[0], r[1] - pulse, r[2], r[3], modeCol[k], sel ? 240 : 170);
            g.rect(r[0], r[1] - pulse, r[2], r[3], sel ? 0xFFFFE070 : 0xFFFFFFFF);
            if (sel) g.rect(r[0] + 1, r[1] + 1 - pulse, r[2] - 2, r[3] - 2, 0xFFFFE070);
            int ts = Gfx.textW(modes[k], 2) <= r[2] - 6 ? 2 : 1;
            g.textC(modes[k], r[0] + r[2] / 2, r[1] + (ts == 2 ? 5 : 8) - pulse, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, ts);
        }
        g.text("V3.0.1", W - 40, H - 10, 0xFFFFFFFF, 1, 160);
    }

    private void renderSelect(Gfx g) {
        for (int y = 0; y < H; y++) g.fill(0, y, W, 1, Gfx.mix(0xFF1A1440, 0xFF3A2A6A, y / (float) H));
        for (int k = 0; k < 40; k++) {
            int sx = (k * 97 + frame / 3) % W, sy = (k * 53) % H;
            g.pset(sx, sy, (k + frame / 10) % 5 == 0 ? 0xFFFFFFFF : 0xFF8A80C0);
        }
        g.textC("SCEGLI IL PERSONAGGIO", W / 2, 6, 0xFFFFE070, 0xFF000000, 2);
        Hero h = Hero.ALL[selCursor];
        int cw = 260, ch = 160, cx = W / 2 - cw / 2, cy = 26;
        g.fillA(cx, cy, cw, ch, 0xFF2A2A5A, 225);
        g.rect(cx, cy, cw, ch, 0xFFFFD040);
        g.rect(cx + 1, cy + 1, cw - 2, ch - 2, 0xFFFFD040);
        // arrows
        int bob = (frame / 15) % 2;
        g.textC("<", cx - 16 - bob, cy + ch / 2 - 10, 0xFFFFE070, 0xFF000000, 3);
        g.textC(">", cx + cw + 16 + bob, cy + ch / 2 - 10, 0xFFFFE070, 0xFF000000, 3);
        // animated preview
        Sprite s = h.frames[(screenT / 40) % 3 == 2 ? HeroArt.ACT1 : HeroArt.RUN0 + (frame / 5) % 4];
        Sprite big = s.scaled(2);
        g.fillA(cx + 6, cy + 6, 50, 62, 0xFF000000, 60);
        g.blit(big, cx + 31 - big.w / 2, cy + 8);
        int tx = cx + 62;
        String[] nm = h.name.split(" ");
        g.textO(nm[0], tx, cy + 8, 0xFFFFFFFF, 0xFF000000, 1);
        g.textO(nm.length > 1 ? nm[1] : "", tx, cy + 18, 0xFFFFFFFF, 0xFF000000, 1);
        int u = save.upgrade(h.id);
        g.textO("LV " + (u + 1), cx + cw - 30, cy + 8, 0xFF7CFF7C, 0xFF000000, 1);
        stat(g, tx, cy + 32, "VELOCIT\u00c0", h.statSpeed, cw - 66);
        stat(g, tx, cy + 43, "SALTO", h.statJump, cw - 66);
        stat(g, tx, cy + 54, "POTENZA", h.statPower, cw - 66);
        g.textO("C: " + h.ability, cx + 6, cy + 74, 0xFFFF9A5A, 0xFF000000, 1);
        g.text(h.abilityDesc, cx + 6, cy + 86, 0xFFE0E0F0);
        g.textO("\u0006 SPECIALE: " + h.special, cx + 6, cy + 112, 0xFFFFE070, 0xFF000000, 1);
        g.text(h.specialDesc, cx + 6, cy + 124, 0xFFE0E0F0);
        // portraits
        int n = save.storyHeroes(), x0 = W / 2 - n * 24 / 2;
        for (int i = 0; i < n; i++) {
            int px = x0 + i * 24;
            if (i == selCursor) g.fillA(px, 190, 22, 20, 0xFFFFE070, 120);
            g.blit(Hero.ALL[i].icon, px + 3, 192);
        }
        if ((frame / 25) % 2 == 0) g.textC("A / TOCCA LA SCHEDA: CONFERMA", W / 2, H - 11, 0xFFFFFFFF, 0xFF000000, 1);
    }

    private void stat(Gfx g, int x, int y, String label, int v, int width) {
        g.text(label, x, y, 0xFFB0B0D0);
        int px = x + Math.max(50, width - 42);
        for (int i = 0; i < 5; i++) {
            g.fill(px + i * 8, y, 6, 6, i < v ? 0xFFFFD040 : 0xFF3A3A5A);
            if (i < v) g.fill(px + i * 8, y, 6, 1, 0xFFFFF0A0);
        }
    }

    // ------------------------------------------------------------------ shop
    private int shopHero, shopRow;
    private String shopMsg;
    private int shopMsgT;

    private static final int LIFE_COST = 60;

    private void updateShop() {
        if (shopMsgT > 0) shopMsgT--;
        if (input.backP || input.bP) {
            Sfx.play(Sfx.PAUSE);
            go(MAP, 0);
            return;
        }
        int n = save.storyHeroes();
        if (input.leftP) {
            shopHero = (shopHero + n - 1) % n;
            Sfx.play(Sfx.SELECT);
        }
        if (input.rightP) {
            shopHero = (shopHero + 1) % n;
            Sfx.play(Sfx.SELECT);
        }
        if (input.upP) shopRow = (shopRow + 3) % 4;
        if (input.downP) shopRow = (shopRow + 1) % 4;
        int chosen = input.aP ? shopRow : -1;
        for (float[] tp : touch.taps) {
            float x = tp[0], y = tp[1];
            if (y < 96 && x < W / 2f - 100) {
                shopHero = (shopHero + n - 1) % n;
                Sfx.play(Sfx.SELECT);
            } else if (y < 96 && x > W / 2f + 100) {
                shopHero = (shopHero + 1) % n;
                Sfx.play(Sfx.SELECT);
            }
            for (int r = 0; r < 4; r++) {
                int ry = shopRowY(r);
                if (y >= ry - 3 && y < ry + 17 && Math.abs(x - W / 2f) < 150) {
                    shopRow = r;
                    chosen = r;
                }
            }
        }
        if (chosen < 0) return;
        Hero h = Hero.ALL[shopHero];
        int u = save.upgrade(h.id);
        if (chosen == 0 || chosen == 1) {
            int lv = chosen; // 0 -> buy level 1, 1 -> buy level 2
            if (u > lv) msg("GI\u00c0 ACQUISTATO");
            else if (u < lv) msg("PRIMA COMPRA IL LIVELLO PRECEDENTE");
            else if (save.totalCoins < Hero.UPGRADE_COST[lv]) msg("MONETE INSUFFICIENTI");
            else {
                save.totalCoins -= Hero.UPGRADE_COST[lv];
                save.upgrades[h.id] = lv + 1;
                save.store();
                Sfx.play(Sfx.POWER);
                msg(h.upgrades[lv] + " SBLOCCATO!");
            }
        } else if (chosen == 2) {
            if (save.totalCoins < LIFE_COST) msg("MONETE INSUFFICIENTI");
            else if (save.lives >= 99) msg("VITE AL MASSIMO");
            else {
                save.totalCoins -= LIFE_COST;
                save.lives++;
                save.store();
                Sfx.play(Sfx.LIFE);
                msg("+1 VITA!");
            }
        } else {
            Sfx.play(Sfx.PAUSE);
            go(MAP, 0);
        }
    }

    private void msg(String m) {
        shopMsg = m;
        shopMsgT = 120;
        if (!m.endsWith("!")) Sfx.play(Sfx.EMPTY);
    }

    private int shopRowY(int r) {
        return 104 + r * 24;
    }

    private void renderShop(Gfx g) {
        for (int y = 0; y < H; y++) g.fill(0, y, W, 1, Gfx.mix(0xFF142A30, 0xFF2A4A3A, y / (float) H));
        g.textC("POTENZIAMENTI", W / 2, 6, 0xFFFFE070, 0xFF000000, 2);
        g.blit(Art.hudCoin, W - 70, 6);
        g.textO("" + save.totalCoins, W - 56, 10, 0xFFFFE070, 0xFF000000, 1);
        Hero h = Hero.ALL[shopHero];
        int u = save.upgrade(h.id);
        // hero header
        int bob = (frame / 15) % 2;
        g.textC("<", W / 2 - 120 - bob, 44, 0xFFFFE070, 0xFF000000, 3);
        g.textC(">", W / 2 + 120 + bob, 44, 0xFFFFE070, 0xFF000000, 3);
        Sprite big = h.frames[HeroArt.IDLE0 + (frame / 30) % 2].scaled(2);
        g.blit(big, W / 2 - 90, 26);
        g.textO(h.name, W / 2 - 40, 34, 0xFFFFFFFF, 0xFF000000, 1);
        g.textO("ABILIT\u00c0: " + h.ability, W / 2 - 40, 48, 0xFFFF9A5A, 0xFF000000, 1);
        g.textO("LIVELLO " + (u + 1) + "/3", W / 2 - 40, 62, 0xFF7CFF7C, 0xFF000000, 1);
        String[] labels = new String[4];
        for (int lv = 0; lv < 2; lv++) {
            String state = u > lv ? "OK" : Hero.UPGRADE_COST[lv] + "";
            labels[lv] = "LV" + (lv + 2) + " " + h.upgrades[lv] + "   [" + (u > lv ? "ACQUISTATO" : state + " MONETE") + "]";
        }
        labels[2] = "VITA EXTRA  [" + LIFE_COST + "]   (VITE: " + save.lives + ")";
        labels[3] = "TORNA ALLA MAPPA";
        for (int r = 0; r < 4; r++) {
            int y = shopRowY(r);
            boolean sel = r == shopRow;
            boolean owned = r < 2 && u > r;
            g.fillA(W / 2 - 150, y - 4, 300, 18, sel ? 0xFFFFFFFF : 0xFF000000, sel ? 50 : 90);
            if (sel) g.rect(W / 2 - 150, y - 4, 300, 18, 0xFFFFE070);
            int col = owned ? 0xFF7CFF7C : sel ? 0xFFFFE070 : 0xFFFFFFFF;
            g.textO(labels[r], W / 2 - 144, y + 1, col, 0xFF000000, 1);
        }
        if (shopRow < 2) g.textC(h.upgradeDesc[shopRow], W / 2, 200, 0xFFB0F0C0, 0xFF000000, 1);
        if (shopMsgT > 0 && shopMsg != null) g.textC(shopMsg, W / 2, 84, 0xFFFFE070, 0xFF000000, 1);
        g.textC("A: COMPRA   B: ESCI", W / 2, H - 12, 0xFFC0C0D8, 0xFF000000, 1);
    }

    private void renderGameOver(Gfx g) {
        g.clear(0xFF0A0610);
        g.textC("GAME OVER", W / 2, H / 2 - 30, 0xFFE83A3A, 0xFF3A0A0A, 4);
        Sprite s = hero().frames[HeroArt.DEAD].scaled(2);
        g.blit(s, W / 2 - s.w / 2, H / 2 + 6);
        if (screenT > 90 && (frame / 25) % 2 == 0) g.textC("TOCCA PER RIPROVARE", W / 2, H - 22, 0xFFFFFFFF, 0xFF000000, 1);
    }

    private int storyPage, storyChapter;
    /** Chapter 0: the journey through the four towns before university. Chapter 1: off to Palermo, to Unipa. */
    private static final String[][][] STORIES = {
            {
                    {"ESTATE IN SICILIA", "\u00c8 ARRIVATA LA LETTERA:", "SEI STATO AMMESSO ALL'UNIVERSIT\u00c0 DI PALERMO!"},
                    {"MA C'\u00c8 UN PROBLEMA...", "IL PROF. GIOVANNI GARBO NON VUOLE NUOVE MATRICOLE:", "CON I SUOI SEGNALI ALEATORI",
                            "HA MESSO SOTTOSOPRA MEZZA SICILIA."},
                    {"LA SICILIA \u00c8 IN PERICOLO", "UN CINGHIALONE GIGANTE SCORRAZZA A CAPO D'ORLANDO,",
                            "UNO SCARABEO HA INVASO LE SALINE DI PACECO,", "BARCELLONA POZZO DI GOTTO \u00c8 SOTTO IL GHIACCIO",
                            "E A NASO LO STROMBOLI HA SVEGLIATO LORD MAGMUS."},
                    {"IL VIAGGIO", "LIBERA LE QUATTRO CITT\u00c0", "E RAGGIUNGI PALERMO PER IMMATRICOLARTI.", "",
                            "IN BOCCA AL LUPO, MATRICOLA!"}},
            {
                    {"HAI SCONFITTO LORD MAGMUS!", "CAPO D'ORLANDO, PACECO, BARCELLONA E NASO", "SONO DI NUOVO LIBERE."},
                    {"SI PARTE PER PALERMO", "ORA INIZIA IL VERO GIOCO:", "L'UNIVERSIT\u00c0 DI PALERMO.", "",
                            "PRIMO ANNO, SECONDO ANNO, ULTIMO ANNO."},
                    {"IL PROF. GIOVANNI GARBO", "TI ASPETTA: HA BLOCCATO L'USCITA DI UNIPA", "CON I SUOI SEGNALI ALEATORI."},
                    {"SUPERA GLI ESAMI...", "E CONQUISTA LA LAUREA!", "", "IN BOCCA AL LUPO!"}},
            // chapter 2: down the road after Naso, the special world of Andrea Giorgio
            {
                    {"INTANTO, A TRAPANI...", "I SEGNALI ALEATORI DEL PROF. GARBO", "SONO ARRIVATI FINO A TRAPANI."},
                    {"ANDREA GIORGIO", "VIVE A TRAPANI E LAVORA AL KFC.", "UN SEGNALE LO HA COLPITO IN PIENO...",
                            "E GLI \u00c8 SPUNTATA UNA CODA DA SCIMMIA!"},
                    {"TRAPANI \u00c8 IN SUBBUGLIO", "IL RE TONNO \u00c8 USCITO DAL MARE ALLA TORRE DI LIGNY",
                            "E NELLA CELLA FRIGORIFERA DEL KFC", "UNA GALLINA \u00c8 DIVENTATA GIGANTE!"},
                    {"LA CODA DA SCIMMIA", "FRUSTA I NEMICI E SI AGGANCIA A GANCI E SBARRE.", "IN QUESTO MONDO SI GIOCA SOLO CON ANDREA:",
                            "CERTI PASSAGGI LI SUPERA SOLO LA SUA CODA.", "", "FORZA, ANDREA!"}},
            // chapter 3: the special world is free
            {
                    {"LA GALLINA GIGANTE \u00c8 SCONFITTA!", "IL KFC PU\u00d2 RIAPRIRE", "E TRAPANI \u00c8 DI NUOVO TRANQUILLA."},
                    {"ANDREA GIORGIO", "SALUTA TRAPANI E RAGGIUNGE GLI ALTRI:", "LA STRADA PER UNIPA TI ASPETTA!"},
                    {"ANDREA \u00c8 DEI VOSTRI!", "ORA PUOI SCEGLIERLO IN TUTTA LA STORIA", "E POTENZIARLO NEL NEGOZIO.", "",
                            "E OCCHIO AI GANCI NASCOSTI NEI LIVELLI:", "SOLO LA SUA CODA ARRIVA AI TESORI SEGRETI!"}}};
    /** Background of every page: {theme, stage, show Garbo}. */
    private static final int[][][] STORY_BG = {
            {{0, 0, 0}, {6, 4, 1}, {2, 1, 0}, {3, 0, 0}},
            {{3, 3, 0}, {4, 1, 0}, {6, 4, 1}, {4, 3, 0}},
            {{Theme.TRAPANI, 0, 1}, {Theme.TRAPANI, 1, 2}, {Theme.TRAPANI, 2, 0}, {Theme.KFC, 4, 2}},
            {{Theme.KFC, 3, 2}, {Theme.TRAPANI, 2, 2}, {0, 0, 2}}};

    private void renderStory(Gfx g) {
        String[][] pages = STORIES[storyChapter];
        int page = Math.min(storyPage, pages.length - 1);
        int[] bg = STORY_BG[storyChapter][page];
        Theme th = Theme.get(bg[0]);
        th.stage = bg[1];
        th.drawBackground(g, frame * 0.4f, 0, H, frame);
        g.dim(0xFF000000, 120);
        String[] lines = pages[page];
        int y0 = H / 2 - lines.length * 9 - 4;
        for (int i = 0; i < lines.length; i++)
            g.textC(lines[i], W / 2, y0 + i * 16 + (i > 0 ? 10 : 0), i == 0 ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, i == 0 ? 2 : 1);
        if (bg[2] == 1) {
            Sprite gb = UniArt.garbo[(frame / 30) % 2];
            g.blit(gb, W - 70, H - 80, false);
        } else if (bg[2] == 2) { // Andrea Giorgio, with his tail
            Sprite s = Hero.GIORGIO.frames[(frame / 30) % 2 == 0 ? HeroArt.IDLE0 : HeroArt.IDLE1].scaled(2);
            g.blit(s, W - 64, H - 74 - s.h / 2, true);
        }
        if (screenT > 40 && (frame / 25) % 2 == 0) g.textC("TOCCA PER CONTINUARE", W / 2, H - 14, 0xFFC0C0D8, 0xFF000000, 1);
    }

    private void renderEnding(Gfx g) {
        Theme th = Theme.get(4);
        th.stage = 0;
        th.drawBackground(g, frame * 0.3f, 0, H, frame);
        g.dim(0xFF000000, 90);
        g.textC("CONGRATULAZIONI, DOTTORE!", W / 2, 10, 0xFFFFD040, 0xFF3A1A08, 2);
        // the five, and Andrea Giorgio too if his world was played
        int n = save.storyHeroes();
        for (int i = 0; i < n; i++) {
            Hero hh = i < Hero.STORY ? Hero.ALL[i] : Hero.GIORGIO;
            Sprite s = hh.frames[(frame / 20 + i) % 2 == 0 ? HeroArt.VICTORY : HeroArt.FRONT].scaled(2);
            int hx = W / 2 - n * 30 + i * 60 + 6, hy = 40 + (int) Math.abs(StrictMath.sin((frame + i * 20) * 0.08) * 6);
            g.blit(s, hx, hy);
            // graduation cap
            g.fill(hx + 4, hy - 4, 32, 4, 0xFF1A1A22);
            g.fill(hx + 12, hy - 1, 16, 4, 0xFF1A1A22);
            g.fill(hx + 34, hy - 2, 2, 8, 0xFFE03A3A);
        }
        String[] lines = {"HAI SCONFITTO IL PROF. GIOVANNI GARBO", "E SEI USCITO DA UNIPA... CON LA LAUREA!",
                "CAPO D'ORLANDO, PACECO, BARCELLONA E NASO FESTEGGIANO!", "",
                "GEMME TROVATE: " + save.totalGems() + "/" + WorldMap.totalGems(), "GRAZIE PER AVER GIOCATO A UNIPARTY!"};
        for (int i = 0; i < lines.length; i++) g.textC(lines[i], W / 2, 120 + i * 13, 0xFFFFFFFF, 0xFF000000, 1);
        for (int k = 0; k < 10; k++) { // confetti
            int sx = (int) ((k * 83 + frame * (1 + k % 3)) % W), sy = (int) ((k * 47 + frame * 2) % H);
            g.fill(sx, sy, 3, 3, (new int[]{0xFFFF4A4A, 0xFF4AFF6A, 0xFF4A8AFF, 0xFFFFE04A})[k % 4]);
        }
        if (screenT > 240 && (frame / 25) % 2 == 0) g.textC("TOCCA PER TORNARE ALLA MAPPA", W / 2, H - 12, 0xFFFFE070, 0xFF000000, 1);
    }

    // used by map
    void playLevel(int idx) {
        save.lastNode = idx;
        save.store();
        Sfx.play(Sfx.CONFIRM);
        if (coop.hosting() && coop.linked()) { // story for two: the friend's phone plays this level too
            coop.net.myHero = save.hero;
            coop.net.myUpg = save.upgrade(save.hero);
            coopHostStart = coop.net.startCoop(idx, checkpointLevel == idx, checkpointX, checkpointY);
            go(PLAY, -4);
            return;
        }
        go(PLAY, idx);
    }

    void openSelect() {
        go(SELECT, 0);
    }

    void openTitle() {
        go(TITLE, 0);
    }
}
