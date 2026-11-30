package it.pixelquest.core;

/** A playable character: shared platforming moves + a unique ability (C) + a special move (S). */
public final class Hero {
    public static final int PUNCH = 0, GUN = 1, COIN = 2, BAT = 3, BALL = 4, TAIL = 5;
    /** id of Andrea Giorgio: in the story only in the special world, in the battles like the others */
    public static final int GIORGIO_ID = 5;
    /** the heroes that can be picked for the story (the first ones of {@link #ALL}) */
    public static final int STORY = 5;
    /** Upgrade prices in coins (level 1, level 2). */
    public static final int[] UPGRADE_COST = {120, 280};

    public final int id;
    public final String name, ability, abilityDesc, special, specialDesc;
    public final String[] upgrades, upgradeDesc;
    public final float walk, run, jump;
    public final int statSpeed, statJump, statPower;
    public final int ability_;
    public Sprite[] frames;
    public Sprite icon;
    public final HeroArt.Look look;

    private Hero(int id, String name, int ab, String ability, String desc, String special, String specialDesc,
                 String[] upgrades, String[] upgradeDesc, float walk, float run, float jump,
                 int sSpeed, int sJump, int sPower, HeroArt.Look look) {
        this.id = id;
        this.name = name;
        this.ability_ = ab;
        this.ability = ability;
        this.abilityDesc = desc;
        this.special = special;
        this.specialDesc = specialDesc;
        this.upgrades = upgrades;
        this.upgradeDesc = upgradeDesc;
        this.walk = walk;
        this.run = run;
        this.jump = jump;
        this.statSpeed = sSpeed;
        this.statJump = sJump;
        this.statPower = sPower;
        this.look = look;
        this.frames = HeroArt.frames(look);
        this.icon = HeroArt.icon(look);
    }

    private final Sprite[][] altFrames = new Sprite[3][];
    private final Sprite[] altIcon = new Sprite[3];

    /** Frames of outfit {@code alt} (0 = the usual clothes). */
    public Sprite[] frames(int alt) {
        if (alt <= 0) return frames;
        if (altFrames[alt] == null) altFrames[alt] = HeroArt.frames(HeroArt.alt(look, alt));
        return altFrames[alt];
    }

    /** Super Saiyan frames (Mattia's special): extra pixels on top and at the sides for the big hair. */
    public static final int SSJ_UP = HeroArt.SSJ_TOP;
    private final Sprite[][] ssjFrames = new Sprite[3][];
    private final Sprite[] ssjIcon = new Sprite[3];
    private static Sprite[] aura;

    public Sprite[] ssjFrames(int alt) {
        if (ssjFrames[alt] == null) {
            HeroArt.Look gl = HeroArt.superSaiyanLook(alt > 0 ? HeroArt.alt(look, alt) : look);
            Sprite[] f = HeroArt.framesRaw(gl), o = new Sprite[f.length];
            for (int i = 0; i < f.length; i++) {
                boolean front = i == HeroArt.FRONT || i == HeroArt.VICTORY || i == HeroArt.DEAD;
                o[i] = HeroArt.superSaiyan(f[i], front, i == HeroArt.BACK, gl.outline);
            }
            ssjFrames[alt] = o;
        }
        return ssjFrames[alt];
    }

    public Sprite ssjIcon(int alt) {
        if (ssjIcon[alt] == null) ssjIcon[alt] = HeroArt.superSaiyanIcon(look);
        return ssjIcon[alt];
    }

    /** The flaming aura around Mattia as he becomes a Super Saiyan. */
    public static Sprite[] aura() {
        if (aura == null) aura = HeroArt.aura(60, 84, 4);
        return aura;
    }

    public Sprite icon(int alt) {
        if (alt <= 0) return icon;
        if (altIcon[alt] == null) altIcon[alt] = HeroArt.icon(HeroArt.alt(look, alt));
        return altIcon[alt];
    }

    /** every fighter of the battles: the five heroes of the story ({@link #STORY}), then Andrea Giorgio */
    public static Hero[] ALL;
    /** Andrea Giorgio: in the story only in the special world (Trapani and the KFC), where everyone plays as him */
    public static Hero GIORGIO;

    /** A hero by id. */
    public static Hero get(int id) {
        return ALL[Math.max(0, Math.min(ALL.length - 1, id))];
    }

    public static void init() {
        if (ALL != null) return;
        ALL = new Hero[]{
                new Hero(0, "MATTIA BATTAGLIA", PUNCH, "PUGNO",
                        "STENDE I NEMICI, SPACCA I\nMATTONI, RESPINGE I COLPI.",
                        "SUPER SAIYAN", "8 SECONDI PI\u00d9 FORTE E VELOCE:\nSALTA PI\u00d9 IN ALTO E DUE VOLTE.",
                        new String[]{"DOPPIO PUGNO", "PUGNO RAPIDO"},
                        new String[]{"DUE PUGNI DI FILA", "RICARICA RAPIDA, PIÙ LUNGO"},
                        1.6f, 3.05f, 5.15f, 5, 3, 4, HeroArt.mattia()),
                new Hero(1, "GIUSEPPE MANDANICI", GUN, "PISTOLA",
                        "SPARA A DISTANZA: 2 COLPI\nOGNI 10 SECONDI. DANNO 2.",
                        "SCAGNOZZI", "DUE SCAGNOZZI SPARANO\nAI NEMICI PER 5 SECONDI.",
                        new String[]{"3 COLPI", "4 COLPI"},
                        new String[]{"3 COLPI OGNI 10 SECONDI", "4 COLPI OGNI 10 SECONDI"},
                        1.55f, 2.8f, 5.45f, 4, 5, 3, HeroArt.giuseppe()),
                new Hero(2, "FRANCESCO INZERILLO", COIN, "MONETA D'ORO",
                        "BANCONOTE TAGLIENTI E UNA\nMONETA CHE RIMBALZA. 2,5S.",
                        "TOCCO DI RE MIDA", "DIVENTA D'ORO: UNA FONTANA\nDI MONETE COLPISCE TUTTO.",
                        new String[]{"DUE MONETE", "MONETA RAPIDA"},
                        new String[]{"2 MONETE PRONTE", "RICARICA 1,7S + BANCONOTE"},
                        1.6f, 2.95f, 5.3f, 4, 4, 3, HeroArt.francesco()),
                new Hero(3, "ANDREA SAPIENZA", BAT, "MAZZA TOTEM",
                        "SWING POTENTE: RISPEDISCE\nPROIETTILI E NEMICI. 1S.",
                        "TOTEM DI FUOCO", "IL TOTEM APPARE E LANCIA\nPALLE DI FUOCO PER 4S.",
                        new String[]{"MAZZA PESANTE", "SWING RAPIDO"},
                        new String[]{"PIÙ GRANDE, 2 DANNI AI BOSS", "SWING OGNI 0,6 SECONDI"},
                        1.5f, 2.75f, 5.2f, 3, 3, 5, HeroArt.andrea()),
                new Hero(4, "PAOLO ZINGALES", BALL, "PALLONE",
                        "CALCIA UN PALLONE CHE FA\n3 GRANDI RIMBALZI. DANNO 2.",
                        "SUPER TIRO", "UN PALLONE GIGANTE VA\nDRITTO E TRAVOLGE TUTTO.",
                        new String[]{"DUE PALLONI", "TIRO POTENTE"},
                        new String[]{"2 PALLONI PRONTI", "5 RIMBALZI, PIÙ VELOCE"},
                        1.65f, 3.1f, 5.25f, 5, 4, 3, HeroArt.paolo()),
        };
        GIORGIO = new Hero(GIORGIO_ID, "ANDREA GIORGIO", TAIL, "CODA DA SCIMMIA",
                "FRUSTA I NEMICI E SI APPENDE\nA GANCI E SBARRE.",
                "SECCHIELLO DI POLLO", "UNA PIOGGIA DI POLLO FRITTO\nCOLPISCE TUTTI I NEMICI.",
                new String[]{"CODA LUNGA", "CODA RAPIDA"},
                new String[]{"FRUSTA E GANCI PI\u00d9 LONTANI", "FRUSTA RAPIDA, LANCI PI\u00d9 FORTI"},
                1.6f, 3.0f, 5.25f, 4, 4, 4, HeroArt.giorgio());
        Hero[] all = new Hero[ALL.length + 1];
        System.arraycopy(ALL, 0, all, 0, ALL.length);
        all[GIORGIO_ID] = GIORGIO;
        ALL = all;
    }

    /** The short name of the screens (the two Andreas told apart). */
    public String first() {
        if (ability_ == BAT) return "ANDREA S.";
        if (id == GIORGIO_ID) return "ANDREA G.";
        return name.substring(0, name.indexOf(' '));
    }

    /** Three letters, where there is no room for more. */
    public String tag() {
        return id == GIORGIO_ID ? "AGI" : name.substring(0, 3);
    }

    public boolean punch() {
        return ability_ == PUNCH;
    }

    public boolean gun() {
        return ability_ == GUN;
    }

    /** Short label shown above the C button. */
    public String cLabel() {
        switch (ability_) {
            case PUNCH: return "PUGNO";
            case GUN: return "SPARO";
            case COIN: return "MONETA";
            case BAT: return "MAZZA";
            case TAIL: return "CODA";
            default: return "CALCIO";
        }
    }
}
