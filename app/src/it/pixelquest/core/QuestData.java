package it.pixelquest.core;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * The data of the RPG story: the rooms, the people, the enemy groups, the scripts and the shops (from
 * levels/quest.txt, turned into QuestSrc.java by tools/genquest.py), the clothes, the names and faces of who speaks.
 */
final class QuestData {
    static final String FIRST_ROOM = "capo_piazza", START_SCRIPT = "start";
    /** Orlandino goes around with the heroes */
    static final int F_GUIDE = 2;

    static final class Room {
        String id, name;
        int theme, music, arena;
        String[] rows;
        final ArrayList<String> ents = new ArrayList<>();
    }

    static final class Group {
        String id;
        int level, music;
        boolean boss;
        int[] foes;
    }

    static final HashMap<String, Room> ROOMS = new HashMap<>();
    static final HashMap<String, Group> GROUPS = new HashMap<>();
    static final HashMap<String, String[]> SCRIPTS = new HashMap<>();
    static final HashMap<String, String[]> SHOPS = new HashMap<>();
    static final ArrayList<String> ROOM_ORDER = new ArrayList<>();
    private static boolean done;

    // ------------------------------------------------------------------ clothes: PV, PA, POT, DIF, VEL
    static final String[] GEAR_NAME = {"MAGLIETTA DELLA FESTA", "FELPA DI UNIPA", "GIUBBOTTO DA PESCATORE", "TUTA ANTIFIAMMA", "ARMATURA DA PUPO",
            "BRACCIALE DI CORALLO", "COPPOLA", "SCARPE DA CALCETTO", "CIONDOLO DI CERAMICA", "GUANTI DA PANETTIERE", "OCCHIALI DA SOLE"};
    static final int[] GEAR_SLOT = {0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1};
    static final int[][] GEAR_STATS = {{2, 0, 0, 1, 0}, {4, 0, 0, 3, 0}, {0, 0, 0, 2, 2}, {0, 0, 0, 5, 0}, {10, 2, 0, 8, 0},
            {0, 0, 2, 0, 0}, {6, 0, 0, 1, 0}, {0, 0, 0, 0, 3}, {0, 5, 0, 0, 0}, {0, 0, 4, 0, 0}, {0, 0, 2, 0, 2}};

    static String gearDesc(int k) {
        StringBuilder b = new StringBuilder(GEAR_SLOT[k] == 0 ? "MAGLIA" : "ACCESSORIO");
        for (int s = 0; s < 5; s++) if (GEAR_STATS[k][s] != 0) b.append(' ').append(Rpg.STAT_NAME[s]).append(" +").append(GEAR_STATS[k][s]);
        return b.toString();
    }

    static final String[] CREDITS = {"UNIPARTY RPG", "", "LA LEGGENDA DELL'ARANCINA D'ORO", "", "MATTIA BATTAGLIA", "GIUSEPPE MANDANICI", "",
            "CON", "ORLANDINO, PALADINO DEI PUPI", "FRANCESCO INZERILLO", "ANDREA SAPIENZA", "PAOLO ZINGALES", "ANDREA GIORGIO",
            "IL PROF. GIOVANNI GARBO", "", "E IL CONTE SCIROCCO", "(CHE ORA FA IL VENTILATORE AL KFC)", "", "GRAZIE PER AVER GIOCATO!", "",
            "L'ARANCINA... O L'ARANCINO?", "LA SICILIA NON HA ANCORA DECISO.", "", "", "FINE"};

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
                case "@group": { // @group id level field|boss|final FOE,FOE
                    Group gr = new Group();
                    gr.id = p[1];
                    gr.level = Integer.parseInt(p[2]);
                    gr.boss = !p[3].equals("field");
                    gr.music = p[3].equals("final") ? Music.Q_FINAL : gr.boss ? Music.Q_BOSS : Music.Q_BATTLE;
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
        String[] t = {"CAPO", "SALINE", "BOSCO", "ETNA", "PALERMO", "UNIPA", "TRAPANI", "TORRE"};
        for (int i = 0; i < t.length; i++) if (t[i].equals(s)) return i;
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
        switch (key) {
            case "orlandino": s = new Sprite[]{QuestArt.orlandino0, QuestArt.orlandino1}; break;
            case "conte": s = new Sprite[]{QuestArt.conte0.scaled(2), QuestArt.conte1.scaled(2)}; break;
            case "polverino": s = new Sprite[]{QuestArt.polverino0, QuestArt.polverino1}; break;
            case "arancina": s = new Sprite[]{QuestArt.arancina}; break;
            case "spicchio": s = new Sprite[]{QuestArt.spicchio}; break;
            case "bus": s = new Sprite[]{QuestArt.bus}; break;
            case "piedistallo": s = new Sprite[]{pedestal(false)}; break;
            case "piedistallo_pieno": s = new Sprite[]{pedestal(true)}; break;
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
            case "nonna": s = QuestArt.person(0xFFE8C0A0, 0xFF3A3A44, 3, 0xFF2A2A34, 0xFF2A2A34, 0); break;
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

    /** the stone pedestal of the festa, with or without the Arancina d'Oro on it */
    static Sprite pedestal(boolean full) {
        Gfx g = QuestArt.canvas(18, 30);
        g.fill(3, 16, 12, 14, 0xFFD8D0C0);
        g.fill(3, 16, 3, 14, 0xFFF0E8D8);
        g.fill(12, 16, 3, 14, 0xFFB0A898);
        g.fill(1, 13, 16, 4, 0xFFC0B8A8);
        g.fill(1, 27, 16, 3, 0xFFA8A090);
        g.fill(5, 20, 8, 2, 0xFFC83A3A);
        if (full) g.blit(QuestArt.arancina, 3, 1);
        return QuestArt.toSprite(g);
    }

    static Sprite[] heroFront(int h) {
        return new Sprite[]{Hero.ALL[h].frames[HeroArt.FRONT], Hero.ALL[h].frames[HeroArt.FRONT]};
    }

    static boolean facesRight(String key) {
        return key.equals("garbo") || key.equals("tuna");
    }

    static String speakerName(String key) {
        switch (key) {
            case "M": return "MATTIA";
            case "G": return "GIUSEPPE";
            case "O": return "ORLANDINO";
            case "C": return "CONTE SCIROCCO";
            case "P": return "POLVERINO";
            case "turi": return "ZIO TURI";
            case "nonna": return "NONNA PINA";
            case "andreas": return "ANDREA S.";
            case "andreag": return "ANDREA G.";
            case "garbo": return "PROF. GARBO";
            case "principato": return "PROF. PRINCIPATO";
            default: return key.toUpperCase();
        }
    }

    private static final HashMap<String, Sprite> FACES = new HashMap<>();

    static Sprite face(String key) {
        Sprite f = FACES.get(key);
        if (f != null || FACES.containsKey(key)) return f;
        switch (key) {
            case "M": f = Hero.ALL[0].icon; break;
            case "G": f = Hero.ALL[1].icon; break;
            case "francesco": f = Hero.ALL[2].icon; break;
            case "andreas": f = Hero.ALL[3].icon; break;
            case "paolo": f = Hero.ALL[4].icon; break;
            case "andreag": f = Hero.ALL[5].icon; break;
            case "O": f = QuestArt.orlandino0.sub(1, 0, 10, 10); break;
            case "C": f = QuestArt.conte0.sub(2, 0, 14, 12); break;
            case "P": f = QuestArt.polverino0.sub(0, 0, 14, 10); break;
            default: {
                Sprite[] s = sprite(key);
                Sprite a = s[0];
                f = a.sub(0, 0, Math.min(16, a.w), Math.min(14, a.h));
                break;
            }
        }
        FACES.put(key, f);
        return f;
    }
}
