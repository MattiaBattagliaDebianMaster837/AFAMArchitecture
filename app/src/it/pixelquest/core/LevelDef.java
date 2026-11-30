package it.pixelquest.core;

/**
 * Static description of a level.
 * Worlds 1-4 (the prologue) have 4 levels each: 3 levels + boss.
 * Worlds 5-7 (the "real game" at the University of Palermo) have 6 levels each:
 * 2 levels, a mid-world boss castle, 2 levels, the end-of-world boss castle.
 */
public final class LevelDef {
    public static final int WORLDS = 7, PROLOGUE_LEVELS = 16;
    /** the special world (index 7): Trapani and the fried chicken restaurant, after Naso, only with Andrea Giorgio */
    public static final int SPECIAL = 7;

    public final int index, world, pos, music, bossId;
    public final String code, name;
    public final String[] rows;
    public final boolean boss;
    public String[] hints = new String[0];
    /** Camera auto-scroll speed in px/frame (0 = normal camera). */
    public float autoscroll;

    public static int worldOf(int index) {
        return index < PROLOGUE_LEVELS ? index / 4 : 4 + (index - PROLOGUE_LEVELS) / 6;
    }

    public static int posOf(int index) {
        return index < PROLOGUE_LEVELS ? index % 4 : (index - PROLOGUE_LEVELS) % 6;
    }

    public LevelDef(int index, String name, boolean boss, String[] rows) {
        this.index = index;
        this.world = worldOf(index);
        this.pos = posOf(index);
        this.code = world == SPECIAL ? "S-" + (pos + 1) : (world + 1) + "-" + (pos + 1);
        this.name = name;
        this.boss = boss;
        this.rows = rows;
        if (!boss) bossId = -1;
        else if (world < 4) bossId = world;
        else bossId = 4 + (world - 4) * 2 + (pos == 2 ? 0 : 1);
        this.music = world < 4 ? Music.W1 + world : world == SPECIAL ? Music.W8 : Music.W5 + (world - 4);
    }

    /** A level of the special world (Trapani and the KFC), played by Andrea Giorgio. */
    public boolean special() {
        return index >= 0 && world == SPECIAL;
    }

    private int secret = -1;

    /** A secret treasure ('Q', up the hidden hooks) is in this level of the story. */
    public boolean hasSecret() {
        if (secret < 0) {
            secret = 0;
            if (!special()) for (String r : rows) if (r.indexOf('Q') >= 0) secret = 1;
        }
        return secret == 1;
    }

    /** The tile set and backgrounds: the world's, Trapani or the KFC in the special world, the arena's in a battle. */
    public int themeId() {
        if (special()) return pos < 3 ? Theme.TRAPANI : Theme.KFC;
        return world;
    }

    /** A battle arena: tiles from {@code rows}, drawn with the theme of {@code world} at level position {@code pos}. */
    public LevelDef(String name, int world, int pos, int music, String[] rows) {
        this.index = -1;
        this.world = world;
        this.pos = pos;
        this.code = "ARENA";
        this.name = name;
        this.boss = false;
        this.rows = rows;
        this.bossId = -1;
        this.music = music;
    }

    /** True for the last boss of a world (mid-world castles of the Unipa worlds are not). */
    public boolean worldBoss() {
        return boss && (world < 4 || pos == 5);
    }
}
