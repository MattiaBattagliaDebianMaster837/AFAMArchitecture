package it.pixelquest.core;

/**
 * An opponent of the turn-based (RPG) battle: the enemies and bosses of the story, and the heroes themselves. Stats
 * are for the NORMALE difficulty with a party at level 1; the battle scales them to the party's level.
 */
final class RpgFoe {
    // enemy attacks: how to get out of them is in HINT
    static final int CHARGE = 0, FEINT = 1, POUNCE = 2, SHOT = 3, MULTI = 4, LOB = 5, DIVE = 6, QUAKE = 7, RAIN = 8, BOOMER = 9;
    static final String[] PAT_NAME = {"CARICA", "CARICA A SORPRESA", "BALZO", "COLPO", "RAFFICA", "LANCIO", "PICCHIATA",
            "TERREMOTO", "PIOGGIA", "BOOMERANG"};
    static final String[] HINT = {"SALTA! (SE È ALTO: MARTELLO CON C)", "SALTA... OCCHIO, SI FERMA E RIPARTE!",
            "MARTELLO CON C QUANDO TI CADE ADDOSSO!", "SALTA IL COLPO!", "SALTA OGNI COLPO!", "MARTELLO CON C: LO RISPEDISCI!",
            "MARTELLO CON C QUANDO ARRIVA!", "SALTATE L'ONDA, OGNUNO COL SUO TASTO!", "MARTELLO CON C SU OGNI COLPO!",
            "SALTA, E SALTA DI NUOVO AL RITORNO!"};

    final int id;
    final String name;
    /** monsters: their animation frames (idle, idle, attack); heroes: null (they use the hero's frames) */
    final Sprite[] spr;
    /** the drawing looks to the right (it gets mirrored to face the heroes) */
    final boolean faceR;
    /** height above the floor while flying (0 = on the ground) */
    final int hover;
    final boolean spiky, boss;
    final int hp, pow, def, spd, exp;
    final int[] pats;
    /** what it throws or shoots */
    final Sprite shot;
    /** a hero as opponent: its id, else -1 */
    final int hero;

    RpgFoe(int id, String name, Sprite[] spr, boolean faceR, int hover, boolean spiky, boolean boss, int hp, int pow, int def,
           int spd, int exp, int[] pats, Sprite shot, int hero) {
        this.id = id;
        this.name = name;
        this.spr = spr;
        this.faceR = faceR;
        this.hover = hover;
        this.spiky = spiky;
        this.boss = boss;
        this.hp = hp;
        this.pow = pow;
        this.def = def;
        this.spd = spd;
        this.exp = exp;
        this.pats = pats;
        this.shot = shot;
        this.hero = hero;
    }

    boolean flying() {
        return hover > 0;
    }

    /** The picture of the card in the menu. */
    Sprite icon() {
        if (hero >= 0) return Hero.ALL[hero].frames[HeroArt.IDLE0];
        return spr[0];
    }

    String traits() {
        StringBuilder b = new StringBuilder();
        if (boss) b.append("BOSS  ");
        if (hover > 0) b.append("IN VOLO: IL MARTELLO NON LO PRENDE  ");
        if (spiky) b.append("SPINOSO: NON PRENDERLO A PUGNI  ");
        return b.toString().trim();
    }

    static RpgFoe[] ROSTER;
    /** where the bosses start in the roster, and the heroes; the ones after ARENA_COUNT belong to the RPG story only */
    static int FIRST_BOSS, FIRST_HERO, ARENA_COUNT;

    private static int[] p(int... a) {
        return a;
    }

    static void init() {
        if (ROSTER != null) return;
        QuestArt.init();
        java.util.ArrayList<RpgFoe> r = new java.util.ArrayList<>();
        Sprite[] boar = {Bosses.boar(0, false, false), Bosses.boar(1, false, false), Bosses.boar(1, true, false)};
        Sprite[] scarab = {Bosses.scarab(0, false), Bosses.scarab(1, false), Bosses.scarab(0, true)};
        Sprite[] yeti = {Bosses.yeti(0), Bosses.yeti(2), Bosses.yeti(1)};
        Sprite[] magmus = {Bosses.magmus(false), Bosses.magmus(false), Bosses.magmus(true)};
        // the enemies of the story
        add(r, "GELATINA", Art.slime[0], false, 0, false, false, 16, 5, 1, 4, 5, p(CHARGE, POUNCE), null);
        add(r, "RICCIO", Art.hedgehog[0], true, 0, true, false, 18, 6, 3, 5, 6, p(CHARGE, FEINT), null);
        add(r, "PIPISTRELLO", Art.bat, false, 30, false, false, 14, 5, 1, 9, 6, p(DIVE, DIVE, FEINT), null);
        add(r, "RANA", Art.frog, false, 0, false, false, 20, 6, 2, 6, 7, p(POUNCE, SHOT), Trapani.water);
        add(r, "PINGUINO", Art.penguin, false, 0, false, false, 20, 6, 3, 5, 7, p(CHARGE, LOB), Art.snowBall);
        add(r, "SPIRITO DI FUOCO", Art.fire, false, 16, false, false, 18, 7, 2, 7, 8, p(MULTI, DIVE), Art.fireball[0]);
        add(r, "GOLEM DI PIETRA", Art.golem, false, 0, false, false, 44, 9, 6, 2, 14, p(QUAKE, LOB, POUNCE), Art.rock);
        add(r, "CACTUS", Art.cactus, false, 0, true, false, 24, 7, 4, 3, 9, p(MULTI, RAIN), Art.spine);
        add(r, "LUCERTOLA", Art.lizard, true, 0, false, false, 20, 7, 2, 12, 8, p(CHARGE, FEINT), null);
        add(r, "TARTARUGA", UniArt.turtle, true, 0, false, false, 24, 6, 6, 3, 8, p(CHARGE, POUNCE), null);
        add(r, "LIBRO VOLANTE", UniArt.book, false, 28, false, false, 16, 6, 2, 7, 7, p(DIVE, RAIN), UniArt.bookShot);
        add(r, "DISTRIBUTORE", UniArt.vending, false, 0, false, false, 36, 7, 5, 2, 11, p(MULTI, LOB), UniArt.can);
        add(r, "DRONE", UniArt.drone, false, 40, false, false, 18, 7, 3, 8, 8, p(RAIN, DIVE), UniArt.bomb);
        add(r, "GABBIANO", Trapani.gull, true, 30, false, false, 16, 6, 2, 10, 7, p(DIVE, DIVE, RAIN), Trapani.feather);
        add(r, "GRANCHIO", Trapani.crab, false, 0, false, false, 22, 7, 5, 6, 8, p(CHARGE, FEINT), null);
        add(r, "GALLINA", Trapani.hen, false, 0, false, false, 18, 6, 2, 7, 7, p(CHARGE, SHOT), Trapani.egg);
        FIRST_BOSS = r.size();
        // the bosses
        add(r, "RE CINGHIALONE", boar, false, 0, false, true, 110, 10, 5, 5, 50, p(CHARGE, QUAKE, FEINT), null);
        add(r, "SCARABEO DELLE SALINE", scarab, false, 24, false, true, 100, 10, 6, 6, 50, p(DIVE, MULTI, RAIN), Art.sandBall);
        add(r, "YETI GLACIALE", yeti, false, 0, false, true, 130, 11, 6, 3, 55, p(QUAKE, LOB, RAIN), Art.snowBall);
        add(r, "LORD MAGMUS", magmus, false, 0, false, true, 125, 12, 5, 6, 60, p(MULTI, RAIN, LOB), Art.fireball[0]);
        add(r, "MARTINO", UniArt.martino, true, 0, false, true, 120, 11, 5, 7, 60, p(RAIN, CHARGE, LOB), UniArt.bookShot);
        add(r, "ANGELA VALENTI", UniArt.valenti, true, 0, false, true, 125, 12, 5, 8, 65, p(MULTI, RAIN, BOOMER), UniArt.chalk);
        add(r, "PROF. PRINCIPATO", UniArt.principato, false, 0, false, true, 145, 12, 6, 4, 70, p(RAIN, QUAKE, LOB), UniArt.apple);
        add(r, "LILY, IL BLOB", UniArt.lily, false, 0, false, true, 135, 12, 4, 6, 70, p(POUNCE, QUAKE, CHARGE), null);
        add(r, "LUCA CRUCIATA", UniArt.cruciata, true, 0, false, true, 135, 13, 5, 10, 75, p(BOOMER, FEINT, MULTI), UniArt.disc);
        add(r, "PROF. GARBO", UniArt.garbo, true, 0, false, true, 170, 14, 6, 8, 90, p(MULTI, RAIN, BOOMER, LOB), UniArt.sineOrb);
        add(r, "RE TONNO", Trapani.tuna, true, 0, false, true, 145, 13, 6, 5, 75, p(POUNCE, LOB, QUAKE), Trapani.water);
        add(r, "GALLINA GIGANTE", Trapani.bigHen, false, 0, false, true, 160, 13, 6, 6, 80, p(CHARGE, SHOT, QUAKE), Trapani.egg);
        FIRST_HERO = r.size();
        // the heroes, as opponents (in other clothes when they are also in your team)
        int[][] hp = {p(CHARGE, FEINT, POUNCE), p(MULTI, SHOT), p(LOB, RAIN), p(CHARGE, QUAKE), p(MULTI, BOOMER), p(POUNCE, FEINT, RAIN)};
        Sprite[] hs = {null, Art.bulletP, Art.coinShot, null, Art.soccer, Trapani.drumstick};
        int[] spd = {7, 9, 8, 4, 10, 8};
        for (int h = 0; h < Hero.ALL.length; h++)
            r.add(new RpgFoe(r.size(), Hero.ALL[h].name, null, true, 0, false, false, 60, 9, 4, spd[h], 30, hp[h], hs[h], h));
        ARENA_COUNT = r.size();
        // the RPG story "Il Segnale del Tempo": the Brumanti, the sleepy wood, inside Andrea, the Etna, the mother ship, Unipa conquered
        BrumArt.initShots();
        add(r, "BRUMINO", BrumArt.foe("BRUMINO"), false, 0, false, false, 16, 5, 1, 5, 6, p(CHARGE, POUNCE), null);
        add(r, "GHIACCIOLO", BrumArt.foe("GHIACCIOLO"), false, 0, true, false, 18, 6, 3, 4, 7, p(SHOT, CHARGE), Art.icicle);
        add(r, "NEBBIOLO", BrumArt.foe("NEBBIOLO"), false, 26, false, false, 15, 6, 1, 8, 7, p(DIVE, RAIN), BrumArt.hail);
        add(r, "SOLDATO BRUMANTE", BrumArt.foe("SOLDATO BRUMANTE"), false, 0, false, false, 26, 7, 4, 6, 10, p(SHOT, MULTI, FEINT), BrumArt.frostBolt);
        add(r, "FUNGO DORMIGLIONE", BrumArt.foe("FUNGO DORMIGLIONE"), false, 0, false, false, 22, 7, 3, 4, 9, p(POUNCE, LOB), BrumArt.spore);
        add(r, "PECORA SONNAMBULA", BrumArt.foe("PECORA SONNAMBULA"), false, 0, false, false, 26, 7, 3, 6, 9, p(CHARGE, FEINT), null);
        add(r, "LUCCIOLA DEL SONNO", BrumArt.foe("LUCCIOLA DEL SONNO"), false, 28, false, false, 16, 7, 2, 10, 9, p(DIVE, MULTI), BrumArt.zzz);
        add(r, "GERMINO", BrumArt.foe("GERMINO"), false, 0, false, false, 22, 8, 3, 6, 10, p(CHARGE, POUNCE), null);
        add(r, "VIRUSINO", BrumArt.foe("VIRUSINO"), false, 22, true, false, 18, 8, 2, 9, 10, p(DIVE, RAIN), BrumArt.spore);
        add(r, "LUPO DI BRINA", BrumArt.foe("LUPO DI BRINA"), false, 0, false, false, 30, 9, 4, 10, 12, p(CHARGE, FEINT, POUNCE), null);
        add(r, "CRISTALLINO", BrumArt.foe("CRISTALLINO"), false, 0, true, false, 26, 9, 6, 5, 12, p(MULTI, POUNCE), Art.icicle);
        add(r, "ROBO-BRUMANTE", BrumArt.foe("ROBO-BRUMANTE"), false, 0, false, false, 34, 10, 6, 5, 14, p(SHOT, MULTI, BOOMER), BrumArt.frostBolt);
        add(r, "OMBRA DI NEBBIA", BrumArt.foe("OMBRA DI NEBBIA"), false, 0, false, false, 30, 11, 4, 8, 14, p(FEINT, CHARGE, RAIN), BrumArt.spore);
        add(r, "GENERALE GRANDINE", BrumArt.foe("GENERALE GRANDINE"), false, 0, false, true, 120, 10, 5, 5, 60, p(RAIN, CHARGE, LOB), BrumArt.hail);
        add(r, "MAGO SBADIGLIO", BrumArt.foe("MAGO SBADIGLIO"), false, 0, false, true, 140, 11, 5, 7, 70, p(BOOMER, RAIN, MULTI), BrumArt.zzz);
        add(r, "RE DEI GERMI", BrumArt.foe("RE DEI GERMI"), false, 0, false, true, 150, 12, 6, 5, 80, p(QUAKE, LOB, POUNCE), BrumArt.spore);
        add(r, "CAPITANO NEVISCHIO", BrumArt.foe("CAPITANO NEVISCHIO"), false, 0, false, true, 170, 13, 7, 9, 100, p(MULTI, BOOMER, FEINT, RAIN), Art.snowBall);
        add(r, "REGINA BRUMA", BrumArt.foe("REGINA BRUMA"), false, 16, false, true, 200, 14, 8, 9, 130, p(RAIN, DIVE, MULTI, BOOMER), Art.icicle);
        add(r, "DOTT. RUMORE", BrumArt.foe("DOTT. RUMORE"), false, 0, false, true, 190, 15, 8, 8, 140, p(BOOMER, MULTI, LOB, RAIN), BrumArt.frostBolt);
        add(r, "RUMORE BIANCO", BrumArt.foe("RUMORE BIANCO"), false, 14, false, true, 260, 16, 9, 10, 250, p(RAIN, MULTI, DIVE, BOOMER), BrumArt.frostBolt);
        add(r, "GUARDIANO DEL TEMPO", BrumArt.foe("GUARDIANO DEL TEMPO"), false, 0, false, true, 300, 18, 10, 10, 300, p(QUAKE, RAIN, BOOMER, MULTI, LOB), Art.sandBall);
        // the giants, for the battles of Andrea Gigante
        add(r, "TRIVELLA BRUMANTE", new Sprite[]{QuestArt.giantDrill(0), QuestArt.giantDrill(1), QuestArt.giantDrill(2)}, false, 0, false, true,
                150, 12, 6, 6, 80, p(CHARGE, SHOT, LOB), Art.icicle);
        add(r, "GOLEM DI BRINA", new Sprite[]{QuestArt.giantGolem(0), QuestArt.giantGolem(1), QuestArt.giantGolem(1)}, false, 0, false, true,
                180, 14, 8, 4, 100, p(POUNCE, RAIN, SHOT), Art.icicle);
        add(r, "CASTELLO DI NEBBIA", new Sprite[]{QuestArt.fogCastle(0), QuestArt.fogCastle(1), QuestArt.fogCastle(2)}, false, 0, false, true,
                230, 16, 9, 6, 150, p(RAIN, MULTI, LOB, CHARGE), Art.snowBall);
        ROSTER = r.toArray(new RpgFoe[0]);
    }

    private static void add(java.util.ArrayList<RpgFoe> r, String name, Sprite[] spr, boolean faceR, int hover, boolean spiky,
                            boolean boss, int hp, int pow, int def, int spd, int exp, int[] pats, Sprite shot) {
        r.add(new RpgFoe(r.size(), name, spr, faceR, hover, spiky, boss, hp, pow, def, spd, exp, pats, shot, -1));
    }
}
