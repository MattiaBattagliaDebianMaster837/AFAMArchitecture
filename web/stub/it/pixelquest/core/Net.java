package it.pixelquest.core;

import java.util.ArrayList;

/**
 * Web version (iPhone, browsers): a web page can't open a local network socket, so the games between two phones
 * are not available here. Same members as the Android {@code Net}; opening a link fails with a message the menus show.
 */
public final class Net {
    public static final int PORT = 47322, VERSION = 2;

    public static final class Found {
        public final Object addr = null;
        public final int hero = 0;
        public final boolean busy = false, coop = false;

        public String ip() {
            return "";
        }
    }

    public static final class Coop {
        public int level, hostHero, hostUpg, guestHero, guestUpg, simW;
        public boolean ck;
        public float ckX, ckY;
        int id;
    }

    public final boolean host, coop;
    public String error;
    public boolean peerLeft, welcomed, desync;
    public int myHero, peerHero = -1, myUpg, peerUpg, myW = 400, peerW = 400;
    public final ArrayList<Found> found = new ArrayList<>();
    public float rttMs = -1;
    public final ArrayList<Object> extraSeek = new ArrayList<>();
    public int matchId, peerQuit, delay = 2, waiting, syncWaits, jitterForTests;
    public static int MAX_GUESS = 10;
    int inFrame, simFrame;
    public volatile Battle.Config startCfg;
    public volatile Coop coopStart;
    public float lossForTests;

    private Net(boolean host, int hero, boolean coop) {
        this.host = host;
        this.myHero = hero;
        this.coop = coop;
    }

    public static String unsupported() {
        return "IL GIOCO IN DUE C'È SOLO TRA DUE TELEFONI ANDROID";
    }

    public static Net host(int hero) throws Exception {
        throw new Exception(unsupported());
    }

    public static Net host(int hero, boolean coop) throws Exception {
        throw new Exception(unsupported());
    }

    public static Net join(int hero) throws Exception {
        throw new Exception(unsupported());
    }

    public static Net join(int hero, boolean coop) throws Exception {
        throw new Exception(unsupported());
    }

    public int localPort() {
        return -1;
    }

    public void close() {
    }

    public static ArrayList<String> myAddresses() {
        return new ArrayList<>();
    }

    public void connect(Found f) {
    }

    public void connectIp(String ip) throws Exception {
        throw new Exception(unsupported());
    }

    public boolean connected() {
        return false;
    }

    public void poll() {
    }

    public Battle.Config startMatch(Battle.Config base) {
        return base.copy();
    }

    public Coop startCoop(int level, boolean ck, float ckX, float ckY) {
        return new Coop();
    }

    public void quitMatch() {
    }

    public void linger() {
    }

    void resend() {
    }

    public void beginCoop(Coop c) {
    }

    public void beginMatch() {
    }

    public boolean pushLocal(Input in) {
        return false;
    }

    public int target() {
        return 0;
    }

    public boolean peerKnown(int f) {
        return false;
    }

    public void fill(int f, Input hostIn, Input guestIn) {
    }

    public void stepped(int checksum) {
    }
}
