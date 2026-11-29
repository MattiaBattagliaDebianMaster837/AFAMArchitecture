package it.pixelquest.core;

import java.util.ArrayList;

/**
 * Story mode for two, each on their own phone (same Wi-Fi or a hotspot):
 * <ul>
 * <li>First: alone (everything as always), create a game for two, or join a friend's.</li>
 * <li>Host: picks the hero, the lobby shows this phone's address; once the friend is in, the host's world map
 * chooses the levels and both phones play them together.</li>
 * <li>Friend: picks the hero, finds the game on the network (or types the address), then waits for the host to pick
 * a level; after each level it comes back here.</li>
 * </ul>
 * Enemies and bosses are tougher with two heroes. A fallen hero comes back next to the friend; if both fall the level
 * starts again from the checkpoint. If one leaves, the other goes on alone.
 */
final class CoopMenu {
    static final int S_MODE = 0, S_LOBBY = 1, S_FIND = 2, S_KEYPAD = 3, S_WAIT = 4;
    static final int NONE = 0, HOST = 1, JOIN = 2;
    final Game g;
    int step = S_MODE, cursor;
    /** what the hero select screen leads to */
    int pending = NONE;
    Net net;
    String problem;
    private String note;
    private int noteT;
    final StringBuilder ip = new StringBuilder();

    CoopMenu(Game g) {
        this.g = g;
    }

    void enter(int st) {
        step = st;
        cursor = 0;
        if (st == S_MODE) {
            closeNet();
            pending = NONE;
        }
    }

    boolean hosting() {
        return net != null && net.host;
    }

    /** Host with the friend connected: levels are played by two. */
    boolean linked() {
        return net != null && net.connected();
    }

    void closeNet() {
        if (net != null) net.close();
        net = null;
        g.netLock(false);
    }

    private boolean openNet(boolean host) {
        closeNet();
        try {
            net = host ? Net.host(g.save.hero, true) : Net.join(g.save.hero, true);
            net.myUpg = g.save.upgrade(g.save.hero);
            net.myW = g.W;
            g.netLock(true);
            problem = null;
            return true;
        } catch (Exception e) {
            problem = Net.unsupported() != null ? Net.unsupported() : "RETE NON DISPONIBILE: ATTIVA IL WI-FI O L'HOTSPOT";
            net = null;
            return false;
        }
    }

    /** The hero was chosen on the select screen. */
    void afterSelect() {
        int p = pending;
        pending = NONE;
        if (net != null) { // changed hero while connected
            net.myHero = g.save.hero;
            net.myUpg = g.save.upgrade(g.save.hero);
            g.go(net.host ? Game.MAP : Game.COOP, net.host ? 0 : S_WAIT);
            return;
        }
        if (p == HOST && openNet(true)) g.go(Game.COOP, S_LOBBY);
        else if (p == JOIN && openNet(false)) g.go(Game.COOP, S_FIND);
        else g.go(Game.COOP, S_MODE);
    }

    /** Every frame outside a level: keep the link alive; the friend's phone starts when the host starts a level. */
    void netTick() {
        if (net == null) return;
        net.poll();
        net.myUpg = g.save.upgrade(net.myHero);
        if (!net.host && net.coopStart != null && g.screen == Game.COOP) g.go(Game.PLAY, -5);
    }

    // =================================================================== layout
    private int[] modeBtn(int k) {
        return new int[]{g.W / 2 - 150, 40 + k * 52, 300, 44};
    }

    private int[] backBtn() {
        return new int[]{6, g.H - 26, 92, 20};
    }

    private int[] nextBtn() {
        return new int[]{g.W - 112, g.H - 26, 106, 20};
    }

    private int[] foundBtn(int i) {
        return new int[]{g.W / 2 - 150, 44 + i * 30, 300, 26};
    }

    private int[] ipBtn() {
        return new int[]{g.W / 2 - 70, g.H - 56, 140, 22};
    }

    private static final String KEYS = "123456789.0<";

    private int[] key(int i) {
        int kw = 44, kh = 26, x0 = g.W / 2 - (kw * 3 + 8) / 2;
        return new int[]{x0 + (i % 3) * (kw + 4), 62 + (i / 3) * (kh + 4), kw, kh};
    }

    private static boolean in(int[] r, float x, float y) {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }

    // =================================================================== update
    void update() {
        Input in = g.input;
        if (in.backP || in.bP) {
            Sfx.play(Sfx.SELECT);
            back();
            return;
        }
        if (g.screenT < 8) return;
        switch (step) {
            case S_MODE:
                if (in.upP) cursor = (cursor + 2) % 3;
                if (in.downP) cursor = (cursor + 1) % 3;
                if (in.upP || in.downP) Sfx.play(Sfx.SELECT);
                if (in.aP || in.cP) pick(cursor);
                for (float[] tp : g.touch.taps) {
                    for (int k = 0; k < 3; k++) if (in(modeBtn(k), tp[0], tp[1])) pick(k);
                    if (in(backBtn(), tp[0], tp[1])) back();
                }
                break;
            case S_LOBBY:
                if (in.aP || in.cP) next();
                for (float[] tp : g.touch.taps) {
                    if (in(nextBtn(), tp[0], tp[1])) next();
                    if (in(backBtn(), tp[0], tp[1])) back();
                }
                break;
            case S_FIND: {
                ArrayList<Net.Found> f = net != null ? net.found : new ArrayList<Net.Found>();
                if (in.upP) cursor = Math.max(0, cursor - 1);
                if (in.downP) cursor = Math.min(Math.max(0, f.size() - 1), cursor + 1);
                if ((in.aP || in.cP) && cursor < f.size()) joinHost(f.get(cursor));
                for (float[] tp : g.touch.taps) {
                    for (int i = 0; i < Math.min(4, f.size()); i++) if (in(foundBtn(i), tp[0], tp[1])) joinHost(f.get(i));
                    if (in(ipBtn(), tp[0], tp[1])) openKeypad();
                    if (in(backBtn(), tp[0], tp[1])) back();
                }
                break;
            }
            case S_KEYPAD:
                for (float[] tp : g.touch.taps) {
                    for (int i = 0; i < KEYS.length(); i++) if (in(key(i), tp[0], tp[1])) typeKey(KEYS.charAt(i));
                    if (in(nextBtn(), tp[0], tp[1])) next();
                    if (in(backBtn(), tp[0], tp[1])) back();
                }
                if (in.aP) next();
                break;
            default: // S_WAIT: netTick starts the level the host chose
                for (float[] tp : g.touch.taps) if (in(backBtn(), tp[0], tp[1])) back();
                break;
        }
    }

    private void pick(int k) {
        if (k != 0 && Net.unsupported() != null) { // web version: no Wi-Fi between phones
            Sfx.play(Sfx.EMPTY);
            note = Net.unsupported();
            noteT = 150;
            return;
        }
        Sfx.play(Sfx.CONFIRM);
        problem = null;
        closeNet();
        pending = k == 0 ? NONE : k == 1 ? HOST : JOIN;
        g.go(Game.SELECT, 0);
    }

    private void back() {
        switch (step) {
            case S_MODE:
                g.go(Game.TITLE, 0);
                break;
            case S_KEYPAD:
                step = S_FIND;
                break;
            case S_WAIT:
                if (net != null && net.welcomed) { // leave this host: look again
                    if (openNet(false)) step = S_FIND;
                    else enter(S_MODE);
                    break;
                }
                closeNet();
                enter(S_MODE);
                break;
            default:
                closeNet();
                enter(S_MODE);
                break;
        }
    }

    void next() {
        switch (step) {
            case S_LOBBY:
                if (!linked()) {
                    Sfx.play(Sfx.EMPTY);
                    return;
                }
                Sfx.play(Sfx.CONFIRM);
                g.go(Game.MAP, 0); // the host chooses the levels on the world map
                break;
            case S_KEYPAD:
                try {
                    if (net == null) throw new IllegalStateException();
                    net.connectIp(ip.toString().trim());
                    Sfx.play(Sfx.CONFIRM);
                    problem = null;
                    step = S_WAIT;
                } catch (Exception e) {
                    Sfx.play(Sfx.EMPTY);
                    problem = "INDIRIZZO NON VALIDO";
                }
                break;
            default:
                break;
        }
    }

    void joinHost(Net.Found f) {
        if (net == null) return;
        Sfx.play(Sfx.CONFIRM);
        problem = null;
        net.connect(f);
        step = S_WAIT;
    }

    private void openKeypad() {
        Sfx.play(Sfx.SELECT);
        if (ip.length() == 0) {
            ArrayList<String> mine = Net.myAddresses();
            if (!mine.isEmpty()) ip.append(mine.get(0), 0, mine.get(0).lastIndexOf('.') + 1);
        }
        problem = null;
        step = S_KEYPAD;
    }

    private void typeKey(char c) {
        Sfx.play(Sfx.SELECT);
        if (c == '<') {
            if (ip.length() > 0) ip.setLength(ip.length() - 1);
        } else if (ip.length() < 15) ip.append(c);
    }

    // =================================================================== render
    private void backdrop(Gfx gx) {
        for (int y = 0; y < g.H; y++) gx.fill(0, y, g.W, 1, Gfx.mix(0xFF0E1A3A, 0xFF1E3A5A, y / (float) g.H));
        for (int k = 0; k < 40; k++) { // stars
            int sx = (k * 97 + g.frame / 3) % g.W, sy = (k * 53) % (g.H - 30);
            gx.pset(sx, sy, (k + g.frame / 20) % 7 == 0 ? 0xFFFFE070 : 0xFF8AA8D8);
        }
        gx.textC(step == S_MODE ? "STORIA" : "LA STORIA IN DUE", g.W / 2, 4, 0xFFFFE070, 0xFF000000, 2);
    }

    private void button(Gfx gx, int[] r, String label, boolean hot) {
        gx.fillA(r[0], r[1], r[2], r[3], hot ? 0xFF1A5A8A : 0xFF1A1A2A, 220);
        gx.rect(r[0], r[1], r[2], r[3], hot ? 0xFFFFE070 : 0xFF8A8AA8);
        gx.textC(label, r[0] + r[2] / 2, r[1] + r[3] / 2 - 3, hot ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
    }

    private void dots(Gfx gx, String s, int y, int col) {
        gx.textC(s + "...".substring(0, (g.frame / 20) % 4), g.W / 2, y, col, 0xFF000000, 1);
    }

    private void bigHero(Gfx gx, int hero, int cx, int y, String label, int col) {
        if (hero < 0 || hero >= Hero.ALL.length) return;
        Sprite s = Hero.ALL[hero].frames[HeroArt.IDLE0 + (g.frame / 30) % 2].scaled(2);
        gx.blit(s, cx - s.w / 2, y);
        String nm = Hero.ALL[hero].name;
        gx.textC(nm.substring(0, nm.indexOf(' ')), cx, y + s.h + 4, 0xFFFFFFFF, 0xFF000000, 1);
        gx.textC(label, cx, y + s.h + 15, col, 0xFF000000, 1);
    }

    void render(Gfx gx) {
        backdrop(gx);
        switch (step) {
            case S_MODE: {
                if (noteT > 0) noteT--;
                if (noteT > 0 && note != null) gx.textC(note, g.W / 2, 24, 0xFFFFE070, 0xFF000000, 1);
                else gx.textC("COME VUOI GIOCARE?", g.W / 2, 24, 0xFFFFFFFF, 0xFF000000, 1);
                boolean web = Net.unsupported() != null;
                String[] t = {"DA SOLO", "IN DUE: CREA LA PARTITA", "IN DUE: UNISCITI"};
                String[] d = {"LA STORIA COME SEMPRE", web ? "SOLO NELL'APP ANDROID" : "TU SCEGLI I LIVELLI, L'AMICO GIOCA DAL SUO TELEFONO",
                        web ? "SOLO NELL'APP ANDROID" : "ENTRA NELLA STORIA DI UN AMICO (STESSA WI-FI O HOTSPOT)"};
                for (int k = 0; k < 3; k++) {
                    int[] r = modeBtn(k);
                    boolean sel = cursor == k;
                    gx.fillA(r[0], r[1], r[2], r[3], sel ? 0xFF1A5A8A : 0xFF1A1A2A, 225);
                    gx.rect(r[0], r[1], r[2], r[3], sel ? 0xFFFFE070 : 0xFF8A8AA8);
                    gx.textC(t[k], g.W / 2, r[1] + 9, sel ? 0xFFFFE070 : 0xFFFFFFFF, 0xFF000000, 1);
                    gx.textC(d[k], g.W / 2, r[1] + 26, 0xFFC0C0D8, 0xFF000000, 1);
                }
                if (!web) gx.textC("IN DUE: NEMICI E BOSS PIÙ RESISTENTI", g.W / 2, 198, 0xFFFFC070, 0xFF000000, 1);
                button(gx, backBtn(), "MENU", false);
                break;
            }
            case S_LOBBY: {
                gx.textC("LA TUA PARTITA È APERTA", g.W / 2, 24, 0xFFFFFFFF, 0xFF000000, 1);
                bigHero(gx, g.save.hero, g.W / 2 - 110, 44, "TU", 0xFFFF4A4A);
                gx.textC("+", g.W / 2, 74, 0xFFFFE070, 0xFF000000, 3);
                boolean ok = linked();
                if (ok) {
                    bigHero(gx, net.peerHero, g.W / 2 + 110, 44, "AMICO", 0xFF4A9AFF);
                    gx.textC("L'AMICO È CONNESSO" + (net.rttMs >= 0 ? "  (PING " + Math.round(net.rttMs) + " MS)" : ""), g.W / 2, 132, 0xFF7CFF7C, 0xFF000000, 1);
                } else {
                    gx.textC("?", g.W / 2 + 110, 64, 0xFF8A8AA8, 0xFF000000, 4);
                    dots(gx, "IN ATTESA DELL'AMICO", 132, 0xFFFFFFFF);
                }
                ArrayList<String> ips = Net.myAddresses();
                gx.textC(ips.isEmpty() ? "NESSUNA RETE: ATTIVA WI-FI O HOTSPOT" : "INDIRIZZO DI QUESTO TELEFONO: " + ips.get(0), g.W / 2, 148, 0xFFFFE070, 0xFF000000, 1);
                gx.textC("SULL'ALTRO TELEFONO: STORIA, IN DUE: UNISCITI", g.W / 2, 162, 0xFFC0C0D8, 0xFF000000, 1);
                gx.textC("SCEGLI TU I LIVELLI SULLA MAPPA", g.W / 2, 176, 0xFFFFFFFF, 0xFF000000, 1);
                button(gx, backBtn(), "INDIETRO", false);
                button(gx, nextBtn(), "ALLA MAPPA", ok);
                break;
            }
            case S_FIND: {
                gx.textC("PARTITE TROVATE SULLA TUA RETE", g.W / 2, 24, 0xFFFFFFFF, 0xFF000000, 1);
                ArrayList<Net.Found> f = net != null ? net.found : new ArrayList<Net.Found>();
                if (f.isEmpty()) {
                    dots(gx, "CERCO", 70, 0xFFFFFFFF);
                    gx.textC("I DUE TELEFONI DEVONO ESSERE SULLA STESSA WI-FI,", g.W / 2, 92, 0xFFC0C0D8, 0xFF000000, 1);
                    gx.textC("OPPURE UNO COLLEGATO ALL'HOTSPOT DELL'ALTRO.", g.W / 2, 104, 0xFFC0C0D8, 0xFF000000, 1);
                    gx.textC("SE NON LA TROVA, INSERISCI L'INDIRIZZO SCRITTO SULL'ALTRO TELEFONO.", g.W / 2, 124, 0xFFC0C0D8, 0xFF000000, 1);
                }
                for (int i = 0; i < Math.min(4, f.size()); i++) {
                    Net.Found h = f.get(i);
                    int[] r = foundBtn(i);
                    boolean sel = cursor == i;
                    gx.fillA(r[0], r[1], r[2], r[3], sel ? 0xFF1A5A8A : 0xFF1A1A2A, 225);
                    gx.rect(r[0], r[1], r[2], r[3], sel ? 0xFFFFE070 : 0xFF8A8AA8);
                    Hero hh = Hero.ALL[Math.max(0, Math.min(Hero.ALL.length - 1, h.hero))];
                    gx.blit(hh.icon, r[0] + 6, r[1] + 5);
                    String nm = hh.name.substring(0, hh.name.indexOf(' '));
                    gx.textO("STORIA DI " + nm + (h.busy ? " (PIENA)" : ""), r[0] + 26, r[1] + 5, 0xFFFFFFFF, 0xFF000000, 1);
                    gx.textO(h.ip(), r[0] + 26, r[1] + 15, 0xFFC0C0D8, 0xFF000000, 1);
                }
                button(gx, ipBtn(), "INSERISCI INDIRIZZO", false);
                button(gx, backBtn(), "INDIETRO", false);
                break;
            }
            case S_KEYPAD: {
                gx.textC("INDIRIZZO DELL'ALTRO TELEFONO", g.W / 2, 24, 0xFFFFFFFF, 0xFF000000, 1);
                gx.fillA(g.W / 2 - 90, 38, 180, 18, 0xFF000000, 160);
                gx.textC(ip + ((g.frame / 20) % 2 == 0 ? "_" : " "), g.W / 2, 42, 0xFFFFE070, 0xFF000000, 1);
                for (int i = 0; i < KEYS.length(); i++) {
                    char c = KEYS.charAt(i);
                    button(gx, key(i), c == '<' ? "CANC" : String.valueOf(c), false);
                }
                button(gx, backBtn(), "INDIETRO", false);
                button(gx, nextBtn(), "COLLEGATI", true);
                break;
            }
            default: {
                boolean ok = net != null && net.welcomed && net.error == null;
                if (!ok) {
                    dots(gx, "COLLEGAMENTO", 70, 0xFFFFFFFF);
                    gx.textC("SE NON SI COLLEGA, CONTROLLA CHE I TELEFONI SIANO SULLA STESSA RETE", g.W / 2, 92, 0xFFC0C0D8, 0xFF000000, 1);
                } else {
                    gx.textC("CONNESSO!" + (net.rttMs >= 0 ? "  (PING " + Math.round(net.rttMs) + " MS)" : ""), g.W / 2, 24, 0xFF7CFF7C, 0xFF000000, 1);
                    bigHero(gx, net.peerHero, g.W / 2 - 110, 44, "HOST", 0xFFFF4A4A);
                    gx.textC("+", g.W / 2, 74, 0xFFFFE070, 0xFF000000, 3);
                    bigHero(gx, g.save.hero, g.W / 2 + 110, 44, "TU", 0xFF4A9AFF);
                    dots(gx, "L'HOST STA SCEGLIENDO IL LIVELLO", 140, 0xFFFFFFFF);
                    gx.textC("NEMICI E BOSS SONO PIÙ RESISTENTI IN DUE", g.W / 2, 156, 0xFFFFC070, 0xFF000000, 1);
                }
                button(gx, backBtn(), "INDIETRO", false);
                break;
            }
        }
        if (problem != null) gx.textC(problem, g.W / 2, g.H - 40, 0xFFFF8A7A, 0xFF000000, 1);
        else if (net != null && net.error != null) gx.textC(net.error, g.W / 2, g.H - 40, 0xFFFF8A7A, 0xFF000000, 1);
    }
}
