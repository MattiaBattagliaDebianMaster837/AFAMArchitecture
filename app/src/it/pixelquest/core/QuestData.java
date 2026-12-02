package it.pixelquest.core;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * The data of the RPG story: the rooms, the people, the enemy groups, the scripts and the shops (from
 * levels/quest.txt, turned into QuestSrc.java by tools/genquest.py), the clothes, the names and faces of who speaks.
 */
final class QuestData {
    static final String FIRST_ROOM = "cortile26", START_SCRIPT = "start";
    /** Bip, the drone of Garbo's lab, flies with the heroes; the little Mattia and Giuseppe ride on the big ones' backs */
    static final int F_GUIDE = 1, F_KIDS = 2;
    /** Andrea Gigante: he walks (hit the nerves of his brain), he punches (the arm), he breathes fire (the stomach) */
    static final int F_G_WALK = 3, F_G_PUNCH = 4, F_G_FIRE = 5;
    /** the five crystals of time: the secret passage of the lab opens */
    static final int F_CRYSTALS = 68;
    /** the six stickers of the little Francesco */
    static final int F_STICKERS = 59;
    /** the themes of the map: the places, inside Andrea, the mother ship of the Brumanti */
    static final String[] THEMES = {"CAPO", "SALINE", "BOSCO", "ETNA", "PALERMO", "UNIPA", "TRAPANI", "TORRE", "CORPO", "NAVE"};
    static final int TH_CORPO = 8, TH_NAVE = 9;
    /** the look of a room: none, fog, snow, the dark (Unipa conquered), the warm light inside Andrea */
    static final String[] TINTS = {"none", "fog", "snow", "dark", "body", "dream"};
    static final int TINT_NONE = 0, TINT_FOG = 1, TINT_SNOW = 2, TINT_DARK = 3, TINT_BODY = 4, TINT_DREAM = 5;

    static final class Room {
        String id, name;
        int theme, music, arena;
        String[] rows;
        final ArrayList<String> ents = new ArrayList<>();
        /** 2012, 2026 or 0 (no year: inside Andrea, the mother ship) */
        int era;
        /** Andrea Gigante walks here; inside Andrea */
        boolean giant, body;
        int tint;
        /** where Andrea Gigante's room takes you when you go back inside him (S) */
        String inside;
        int insideX, insideY;
        /** tiles that change with the story: {flag (negative: while the flag is off), x, y} and the new tiles */
        final ArrayList<int[]> swapAt = new ArrayList<>();
        final ArrayList<String> swapTo = new ArrayList<>();
    }

    static final class Group {
        String id;
        int level, music;
        boolean boss, giant;
        int[] foes;
    }

    static final HashMap<String, Room> ROOMS = new HashMap<>();
    static final HashMap<String, Group> GROUPS = new HashMap<>();
    static final HashMap<String, String[]> SCRIPTS = new HashMap<>();
    static final HashMap<String, String[]> SHOPS = new HashMap<>();
    static final ArrayList<String> ROOM_ORDER = new ArrayList<>();
    private static boolean done;

    // ------------------------------------------------------------------ clothes: PV, PA, POT, DIF, VEL
    static final String[] GEAR_NAME = {"MAGLIA DELLA MATRICOLA", "FELPA DI UNIPA", "GIUBBOTTO DA PESCATORE", "TUTA TERMICA", "ARMATURA DEL PALADINO",
            "BRACCIALE DI CORALLO", "COPPOLA", "SCARPE DA CALCETTO", "OROLOGIO DEL TEMPO", "GUANTI DA PANETTIERE", "OCCHIALI DA SOLE"};
    static final int[] GEAR_SLOT = {0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1};
    static final int[][] GEAR_STATS = {{2, 0, 0, 1, 0}, {4, 0, 0, 3, 0}, {0, 0, 0, 2, 2}, {0, 0, 0, 5, 0}, {10, 2, 0, 8, 0},
            {0, 0, 2, 0, 0}, {6, 0, 0, 1, 0}, {0, 0, 0, 0, 3}, {0, 5, 0, 0, 0}, {0, 0, 4, 0, 0}, {0, 0, 2, 0, 2}};

    static String gearDesc(int k) {
        StringBuilder b = new StringBuilder(GEAR_SLOT[k] == 0 ? "MAGLIA" : "ACCESSORIO");
        for (int s = 0; s < 5; s++) if (GEAR_STATS[k][s] != 0) b.append(' ').append(Rpg.STAT_NAME[s]).append(" +").append(GEAR_STATS[k][s]);
        return b.toString();
    }

    static final String[] CREDITS = {"UNIPARTY RPG", "", "IL SEGNALE DEL TEMPO", "", "MATTIA BATTAGLIA", "GIUSEPPE MANDANICI", "",
            "E I LORO PICCOLI", "IL PICCOLO MATTIA", "IL PICCOLO GIUSEPPE", "", "CON", "ANDREA SAPIENZA (E ANDREA GIGANTE)", "FRANCESCO INZERILLO",
            "PAOLO ZINGALES", "IL PROF. GIOVANNI GARBO (DI OGGI E DI IERI)", "BIP, IL DRONE", "NONNA PINA (DI OGGI E DI IERI)", "",
            "LA REGINA BRUMA E IL SUO POPOLO", "(ORA AL CALDO, SU UN PIANETA LONTANO)", "", "E IL DOTT. RUMORE", "(ORA IN BIBLIOTECA. ZITTO.)", "",
            "GRAZIE PER AVER GIOCATO!", "", "UN CARRUBO VICINO AL CANALE DI CAPO D'ORLANDO", "HA QUATTORDICI ANNI", "E DUE PICCOLI PADRONI.", "", "", "FINE"};

    static void init() {
        if (done) return;
        done = true;
        RpgFoe.init();
        String[] src = QuestSrc.LINES;
        Room room = null;
        String scriptId = null;
        ArrayList<String> scriptLines = null;
        ArrayList<String> rows = null;
        for (String raw : src) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#!")) continue;
            if (scriptId != null) {
                if (line.equals("@end")) {
                    SCRIPTS.put(scriptId, scriptLines.toArray(new String[0]));
                    scriptId = null;
                } else scriptLines.add(line);
                continue;
            }
            if (room != null) {
                if (line.equals("@end")) {
                    room.rows = rows.toArray(new String[0]);
                    ROOMS.put(room.id, room);
                    ROOM_ORDER.add(room.id);
                    room = null;
                } else if (line.startsWith("@mod ")) {
                    for (String m : line.substring(5).trim().split("\\s+")) {
                        if (m.startsWith("era=")) room.era = Integer.parseInt(m.substring(4));
                        else if (m.equals("giant")) room.giant = true;
                        else if (m.startsWith("inside=")) {
                            String[] q = m.substring(7).split(",");
                            room.inside = q[0];
                            room.insideX = Integer.parseInt(q[1]);
                            room.insideY = Integer.parseInt(q[2]);
                        }
                        else if (m.equals("body")) room.body = true;
                        else if (m.startsWith("tint=")) room.tint = java.util.Arrays.asList(TINTS).indexOf(m.substring(5));
                    }
                } else if (line.startsWith("@swap ")) { // @swap FLAG X Y TILES (FLAG !N: while N is off)
                    String[] q = line.split("\\s+");
                    int f = q[1].startsWith("!") ? -1 - Integer.parseInt(q[1].substring(1)) : Integer.parseInt(q[1]);
                    room.swapAt.add(new int[]{f, Integer.parseInt(q[2]), Integer.parseInt(q[3])});
                    room.swapTo.add(q[4]);
                } else if (line.startsWith("@")) room.ents.add(line);
                else rows.add(raw.trim());
                continue;
            }
            String[] p = line.split("\\s+");
            switch (p[0]) {
                case "@room": { // @room id THEME MUSIC arena NAME...
                    room = new Room();
                    room.id = p[1];
                    room.theme = theme(p[2]);
                    room.music = music(p[3]);
                    room.arena = Integer.parseInt(p[4]);
                    StringBuilder nm = new StringBuilder();
                    for (int i = 5; i < p.length; i++) nm.append(i > 5 ? " " : "").append(p[i]);
                    room.name = nm.toString();
                    rows = new ArrayList<>();
                    break;
                }
                case "@script":
                    scriptId = p[1];
                    scriptLines = new ArrayList<>();
                    break;
                case "@group": { // @group id level field|boss|final|giant|giantboss|villain FOE,FOE
                    Group gr = new Group();
                    gr.id = p[1];
                    gr.level = Integer.parseInt(p[2]);
                    gr.boss = !p[3].equals("field") && !p[3].equals("giant");
                    gr.giant = p[3].startsWith("giant");
                    gr.music = p[3].equals("final") ? Music.Q_FINAL : gr.giant ? Music.Q_GIANT : p[3].equals("villain") ? Music.Q_VBOSS
                            : gr.boss ? Music.Q_BOSS : Music.Q_BATTLE;
                    String[] fs = p[4].split(",");
                    gr.foes = new int[fs.length];
                    for (int i = 0; i < fs.length; i++) gr.foes[i] = foe(fs[i].replace('_', ' '));
                    GROUPS.put(gr.id, gr);
                    break;
                }
                case "@shop": {
                    String[] goods = new String[p.length - 2];
                    System.arraycopy(p, 2, goods, 0, goods.length);
                    SHOPS.put(p[1], goods);
                    break;
                }
                default:
                    break;
            }
        }
    }

    static int foe(String name) {
        for (RpgFoe f : RpgFoe.ROSTER) if (f.name.equals(name)) return f.id;
        throw new IllegalArgumentException("no such opponent: " + name);
    }

    static int theme(String s) {
        for (int i = 0; i < THEMES.length; i++) if (THEMES[i].equals(s)) return i;
        return 0;
    }

    static int music(String s) {
        switch (s) {
            case "TOWN": return Music.Q_TOWN;
            case "BATTLE": return Music.Q_BATTLE;
            case "BOSS": return Music.Q_BOSS;
            case "VILLAIN": return Music.Q_VILLAIN;
            case "DUNGEON": return Music.Q_DUNGEON;
            case "FINAL": return Music.Q_FINAL;
            case "WIN": return Music.Q_WIN;
            case "ENDING": return Music.ENDING;
            case "TITLE": return Music.Q_TITLE;
            case "UNIPA": return Music.Q_UNIPA;
            case "BEACH": return Music.Q_BEACH;
            case "FROST": return Music.Q_FROST;
            case "DREAM": return Music.Q_DREAM;
            case "HILL": return Music.Q_HILL;
            case "MOUNT": return Music.Q_MOUNT;
            case "BODY": return Music.Q_BODY;
            case "GIANTW": return Music.Q_GIANTW;
            case "GIANT": return Music.Q_GIANT;
            case "ALIEN": return Music.Q_ALIEN;
            case "DARK": return Music.Q_DARK;
            case "VBOSS": return Music.Q_VBOSS;
            case "SAD": return Music.Q_SAD;
            default: return Music.Q_FIELD;
        }
    }

    static int sfx(String s) {
        switch (s) {
            case "ROAR": return Sfx.ROAR;
            case "THUD": return Sfx.THUD;
            case "COIN": return Sfx.COIN;
            case "BREAK": return Sfx.BREAK;
            case "LIFE": return Sfx.LIFE;
            case "SPIN": return Sfx.SPIN;
            case "CHECK": return Sfx.CHECK;
            case "GATE": return Sfx.GATE;
            case "HURT": return Sfx.HURT;
            default: return Sfx.POWER;
        }
    }

    static Room room(String id) {
        Room r = ROOMS.get(id);
        if (r == null) throw new IllegalArgumentException("no room " + id);
        return r;
    }

    static Group group(String id) {
        return GROUPS.get(id);
    }

    static String[] script(String id) {
        return SCRIPTS.get(id);
    }

    static String[] shop(String id) {
        String[] s = SHOPS.get(id);
        return s != null ? s : new String[0];
    }

    // ------------------------------------------------------------------ the people
    private static final HashMap<String, Sprite[]> PEOPLE = new HashMap<>();
    private static Sprite sign;

    static Sprite signSprite() {
        if (sign == null) {
            Gfx g = QuestArt.canvas(14, 16);
            g.fill(6, 8, 2, 8, 0xFF6A4A2A);
            g.fill(0, 1, 14, 8, 0xFF6A4A2A);
            g.fill(1, 2, 12, 6, 0xFFC8A06A);
            g.fill(3, 4, 8, 1, 0xFF6A4A2A);
            sign = QuestArt.toSprite(g);
        }
        return sign;
    }

    static Sprite[] sprite(String key) {
        Sprite[] s = PEOPLE.get(key);
        if (s != null) return s;
        if (key.startsWith("foe:")) { // an opponent on the map: the drawing at the size of the map
            String name = key.substring(4).replace('_', ' ');
            try {
                Sprite a = Art.spr(BrumArt.grid(name), BrumArt.PAL);
                s = new Sprite[]{a, BrumArt.breathe(a)};
            } catch (IllegalArgumentException e) {
                RpgFoe f = RpgFoe.ROSTER[foe(name)];
                s = new Sprite[]{f.spr[0], f.spr[Math.min(1, f.spr.length - 1)]};
            }
            PEOPLE.put(key, s);
            return s;
        }
        switch (key) {
            case "bip": s = new Sprite[]{QuestArt.drone0, QuestArt.drone1}; break;
            case "rumore": s = BrumArt.rumore(); break;
            case "garbo_giovane": s = BrumArt.garboYoung(); break;
            case "garbo_svanito": s = QuestProps.fading(UniArt.garbo); break;
            case "piccolo_mattia": s = kid(0); break;
            case "piccolo_giuseppe": s = kid(1); break;
            case "piccolo_francesco": s = kid(2); break;
            case "piccolo_paolo": s = kid(4); break;
            case "andrea_gigante": s = new Sprite[]{Rpg.giantFrames()[HeroArt.FRONT], Rpg.giantFrames()[HeroArt.IDLE0]}; break;
            case "brumante": s = sprite("foe:BRUMINO"); break;
            case "trivella": s = new Sprite[]{QuestArt.giantDrill(0), QuestArt.giantDrill(1)}; break;
            case "golem": s = new Sprite[]{QuestArt.giantGolem(0), QuestArt.giantGolem(1)}; break;
            case "castello": s = new Sprite[]{QuestArt.fogCastle(0), QuestArt.fogCastle(1)}; break;
            case "macchina": s = new Sprite[]{QuestProps.machine()}; break;
            case "varco": s = QuestProps.portal(0xFF8A5AE8, 0xFF7AE8FF); break;
            case "varco_celeste": s = QuestProps.portal(0xFF3A8AE8, 0xFFC8ECFF); break;
            case "varco_segreto": s = QuestProps.portal(0xFFC89A20, 0xFFFFE070); break;
            case "pedana": s = QuestProps.floorPortal(0xFF8A5AE8, 0xFF7AE8FF); break;
            case "pedana_celeste": s = QuestProps.floorPortal(0xFF3A8AE8, 0xFFC8ECFF); break;
            case "pedana_segreta": s = QuestProps.floorPortal(0xFFC89A20, 0xFFFFE070); break;
            case "faro": s = new Sprite[]{QuestProps.lighthouse(true)}; break;
            case "faro_spento": s = new Sprite[]{QuestProps.lighthouse(false)}; break;
            case "astronave": s = new Sprite[]{QuestProps.ship()}; break;
            case "alberello": s = new Sprite[]{QuestProps.carob(false)}; break;
            case "carrubo": s = new Sprite[]{QuestProps.carob(true)}; break;
            case "gelso": s = new Sprite[]{QuestProps.mulberry(false)}; break;
            case "ceppo": s = new Sprite[]{QuestProps.mulberry(true)}; break;
            case "ombrellone": s = new Sprite[]{QuestProps.umbrella()}; break;
            case "bozzolo": s = new Sprite[]{QuestProps.cocoon()}; break;
            case "totem": s = new Sprite[]{QuestProps.totem()}; break;
            case "guida": s = new Sprite[]{QuestProps.seat()}; break;
            case "trono": s = new Sprite[]{QuestProps.throne()}; break;
            case "trasmettitore": s = new Sprite[]{QuestProps.transmitter()}; break;
            case "cristallo_nero": s = new Sprite[]{QuestProps.darkCrystal()}; break;
            case "globulo": s = QuestProps.bloodCell(); break;
            case "neurone": s = QuestProps.neuron(); break;
            case "distributore": s = UniArt.vending; break;
            case "nonna": s = QuestArt.person(0xFFE8C0A0, 0xFF5A3A1A, 3, 0xFFE87AB0, 0xFF2A2A34, 0); break;
            case "nonna_vecchia": s = QuestArt.person(0xFFE0B8A0, 0xFFF0F0F0, 3, 0xFF6A4A8A, 0xFF2A2A34, 0); break;
            case "professore": s = QuestArt.person(0xFFE0B090, 0xFFB8B8C0, 2, 0xFF5A4A3A, 0xFF2A2A34, 4); break;
            case "autista": s = QuestArt.person(0xFFC89070, 0xFF2A1A10, 0, 0xFF2A5AB0, 0xFF2A2A34, 2); break;
            case "guardiano": s = QuestArt.person(0xFFD8A880, 0xFFE8E8E8, 4, 0xFF2A3A6A, 0xFF2A2A34, 0); break;
            case "vulcanologo": s = QuestArt.person(0xFFE0B090, 0xFF3A2A1A, 0, 0xFFE87A1A, 0xFF3A3A44, 3); break;
            case "vulcanologo_vecchio": s = QuestArt.person(0xFFE0B090, 0xFFE8E8E8, 0, 0xFF4A6A8A, 0xFF3A3A44, 3); break;
            case "contadino_dorme": s = QuestProps.asleep(sprite("contadino")); break;
            case "contadina_dorme": s = QuestProps.asleep(sprite("venditrice")); break;
            case "pescatore_ghiacciato": s = QuestProps.frozen(sprite("pescatore")); break;
            case "studente_ghiacciato": s = QuestProps.frozen(sprite("studente")); break;
            case "studentessa_ghiacciata": s = QuestProps.frozen(sprite("studentessa")); break;
            case "bus": s = new Sprite[]{QuestArt.bus}; break;
            case "mattia": s = heroFront(0); break;
            case "giuseppe": s = heroFront(1); break;
            case "francesco": s = heroFront(2); break;
            case "andreas": s = heroFront(3); break;
            case "paolo": s = heroFront(4); break;
            case "andreag": s = heroFront(5); break;
            case "garbo": s = new Sprite[]{UniArt.garbo[0], UniArt.garbo[1]}; break;
            case "principato": s = new Sprite[]{UniArt.principato[0], UniArt.principato[1]}; break;
            case "boar": s = new Sprite[]{Bosses.boar(0, false, false)}; break;
            case "scarab": s = new Sprite[]{Bosses.scarab(0, false)}; break;
            case "magmus": s = new Sprite[]{Bosses.magmus(false)}; break;
            case "tuna": s = new Sprite[]{Trapani.tuna[0]}; break;
            case "turi": s = QuestArt.person(0xFFC89070, 0xFFE8E8E8, 4, 0xFF2A5AA0, 0xFF3A3A44, 2); break;
            case "bimbo": s = QuestArt.person(0xFFF0C8A0, 0xFF5A3A1A, 5, 0xFFE83A3A, 0xFF3A5AA0, 0); break;
            case "bimba": s = QuestArt.person(0xFFF0C8A0, 0xFFE0B040, 1, 0xFFE87AB0, 0xFF8A4AC8, 0); break;
            case "venditore": s = QuestArt.person(0xFFD8A070, 0xFF2A1A10, 0, 0xFFF4F0E8, 0xFF3A3A44, 1); break;
            case "venditrice": s = QuestArt.person(0xFFE8B890, 0xFF6A2A1A, 1, 0xFF3AA84A, 0xFF5A3A2A, 1); break;
            case "contadino": s = QuestArt.person(0xFFC88A60, 0xFF6A6A6A, 4, 0xFF8A6A3A, 0xFF4A4A3A, 4); break;
            case "studente": s = QuestArt.person(0xFFE8B592, 0xFF2A1A10, 0, 0xFF3A6AC8, 0xFF2A2A34, 3); break;
            case "studentessa": s = QuestArt.person(0xFFE8C0A0, 0xFF1A1010, 1, 0xFFC83A6A, 0xFF2A2A44, 0); break;
            case "pescatore": s = QuestArt.person(0xFFC08060, 0xFF1A1A1A, 4, 0xFFE8E0C8, 0xFF2A3A6A, 2); break;
            case "bidello": s = QuestArt.person(0xFFD8A880, 0xFF8A8A8A, 2, 0xFF4A6A8A, 0xFF2A3A4A, 4); break;
            case "marinaio": s = QuestArt.person(0xFFC89070, 0xFF2A1A10, 4, 0xFFF4F4F4, 0xFF2A3A8A, 0); break;
            default: s = QuestArt.person(0xFFE0B090, 0xFF3A2A1A, 0, 0xFF8A8A9A, 0xFF3A3A44, 0); break;
        }
        PEOPLE.put(key, s);
        return s;
    }

    static Sprite[] kid(int h) {
        Sprite[] k = Rpg.kidFrames(h);
        return new Sprite[]{k[HeroArt.FRONT], k[HeroArt.FRONT]};
    }

    static Sprite[] heroFront(int h) {
        return new Sprite[]{Hero.ALL[h].frames[HeroArt.FRONT], Hero.ALL[h].frames[HeroArt.FRONT]};
    }

    static boolean facesRight(String key) {
        return key.equals("garbo") || key.equals("tuna") || key.equals("garbo_giovane") || key.equals("garbo_svanito");
    }

    static String speakerName(String key) {
        switch (key) {
            case "M": return "MATTIA";
            case "G": return "GIUSEPPE";
            case "m": return "PICCOLO MATTIA";
            case "g": return "PICCOLO GIUSEPPE";
            case "B": return "BIP";
            case "R": return "DOTT. RUMORE";
            case "nonna": case "nonnaV": return "NONNA PINA";
            case "pfra": return "PICCOLO FRANCESCO";
            case "paolo": return "PICCOLO PAOLO";
            case "papa": return "PAPA' DI PAOLO";
            case "andreas": return "ANDREA S.";
            case "garbo": return "PROF. GARBO";
            case "garbo_giovane": return "GIOVANNI GARBO";
            case "regina": return "REGINA BRUMA";
            case "generale": return "GENERALE GRANDINE";
            case "mago": return "MAGO SBADIGLIO";
            case "re_germi": return "RE DEI GERMI";
            case "nevischio": return "CAPITANO NEVISCHIO";
            case "guardiano_tempo": return "GUARDIANO DEL TEMPO";
            case "guardiano": return "GUARDIANO DEL FARO";
            case "vulcanologo_vecchio": return "VULCANOLOGO";
            case "brumante": return "BRUMANTE BUONO";
            default: return key.toUpperCase();
        }
    }

    /** who speaks -> the drawing their face is taken from */
    static String faceKey(String key) {
        switch (key) {
            case "nonnaV": return "nonna_vecchia";
            case "pfra": return "piccolo_francesco";
            case "paolo": return "piccolo_paolo";
            case "papa": return "contadino";
            case "regina": return "foe:REGINA_BRUMA";
            case "generale": return "foe:GENERALE_GRANDINE";
            case "mago": return "foe:MAGO_SBADIGLIO";
            case "re_germi": return "foe:RE_DEI_GERMI";
            case "nevischio": return "foe:CAPITANO_NEVISCHIO";
            case "guardiano_tempo": return "foe:GUARDIANO_DEL_TEMPO";
            case "contadina": return "venditrice";
            default: return key;
        }
    }

    private static final HashMap<String, Sprite> FACES = new HashMap<>();

    static Sprite face(String key) {
        Sprite f = FACES.get(key);
        if (f != null || FACES.containsKey(key)) return f;
        switch (key) {
            case "M": f = Hero.ALL[0].icon; break;
            case "G": f = Hero.ALL[1].icon; break;
            case "m": f = Rpg.kidIcon(0); break;
            case "g": f = Rpg.kidIcon(1); break;
            case "B": f = QuestArt.drone0; break;
            case "francesco": f = Hero.ALL[2].icon; break;
            case "andreas": f = Hero.ALL[3].icon; break;
            case "paolo": f = Hero.ALL[4].icon; break;
            case "andreag": f = Hero.ALL[5].icon; break;
            default: {
                Sprite[] s = sprite(faceKey(key));
                Sprite a = s[0];
                f = a.sub(0, 0, Math.min(16, a.w), Math.min(14, a.h));
                break;
            }
        }
        FACES.put(key, f);
        return f;
    }
}
