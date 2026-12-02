package it.pixelquest.core;

/**
 * Drawings of the RPG story "Il Segnale del Tempo": the Brumanti (aliens made of fog and frost) and their bosses, the
 * creatures of the sleepy wood and of the inside of Andrea, Dott. Rumore and his last form, the guardian of time.
 * Each one: {idle, idle (breathing), attack}. The grids are made by the drawing script of the scratchpad
 * (one letter = one colour of PAL).
 */
final class BrumArt {
    static final Object[] PAL = {'W', 0xFFDCE6F6, 'L', 0xFFFFFFFF, 's', 0xFFA8B6D4, 'd', 0xFF7A88B0, 'e', 0xFF7AE8FF, 'E', 0xFFE8FFFF,
            'k', 0xFF141428, 'p', 0xFF7A4AC8, 'P', 0xFFB08AF0, 'q', 0xFF3A1A6A, 'i', 0xFF8AC8F0, 'I', 0xFFC8ECFF, 'j', 0xFF4A90C8,
            'r', 0xFFE83A5A, 'R', 0xFF9A1A3A, 'y', 0xFFFFE070, 'Y', 0xFFC89A20, 'o', 0xFFFF9A3A, 'g', 0xFF6AC84A, 'G', 0xFF3A8A2A,
            'h', 0xFFB8F08A, 'b', 0xFF8A5A2A, 'B', 0xFF5A3A1A, 'n', 0xFFE8C8A0, 'N', 0xFFC89870, 'm', 0xFF9A9AAA, 'M', 0xFF5A5A6A,
            't', 0xFFC8C8D8, 'c', 0xFFF4B0C0, 'C', 0xFFE86A8A, 'x', 0xFFF4ECD8, 'u', 0xFF3A6AE8, 'U', 0xFF2A3A8A};

    /** BRUMINO */
    static final String[] BRUMINO = {
            "......P......",
            ".....pPp.....",
            "......p......",
            "...sWWWWWs...",
            "..sWWLLWWWs..",
            ".sWWkkkWWWWs.",
            ".sWkeEekWWWs.",
            ".sWWkkkWWWWs.",
            ".sWWWWWWWWWs.",
            "..sWsWWsWWs..",
            "...s..s..s...",
    };
    /** GHIACCIOLO */
    static final String[] GHIACCIOLO = {
            "..I.....I...",
            "..Ii...iI...",
            "..iIIIIIi...",
            ".iIIIIIIIi..",
            ".iIkkIIkkIi.",
            ".iIkeIIekIi.",
            ".iiIIIIIIii.",
            "..iIIkkIIi..",
            "..iiIIIIii..",
            "...iiIIii...",
            "...jiIIij...",
            "....jiij....",
            "....jiij....",
            ".....jj.....",
            ".....j......",
    };
    /** NEBBIOLO */
    static final String[] NEBBIOLO = {
            "....sWWWWs....",
            "...sWWLLWWs...",
            "..sWWWWWWWWs..",
            "..sWkkWWkkWs..",
            "..sWeEWWeEWs..",
            "..sWWWWWWWWs..",
            "..sWWWppWWWs..",
            "..sWWWWWWWWs..",
            ".sWWWWWWWWWWs.",
            ".sWsWWsWWsWWs.",
            "..s..s..s..s..",
    };
    /** SOLDATO BRUMANTE */
    static final String[] SOLDATO_BRUMANTE = {
            "....tttttt....",
            "...tIIIIIIt...",
            "..tIWWWWWWIt..",
            "..tIWkeWkeIt..",
            "..tIWWWWWWIt..",
            "..tIIWWWWIIt..",
            "...tttttttt...",
            "....pPPPPp....",
            "..qpPPyyPPpq..",
            ".qqpPPPPPPpqq.",
            "mmmmpPPPPpqWq.",
            "mMMmmmmPPpqWq.",
            ".mm..pPPPp.s..",
            ".....pPPPp....",
            ".....pp.pp....",
            ".....qq.qq....",
            "....qqq.qqq...",
    };
    /** GENERALE GRANDINE */
    static final String[] GENERALE_GRANDINE = {
            "......UUUUUUUUU.......",
            ".....UUUUUyUUUUU......",
            "....UUUUUyyyUUUUU.....",
            "...kkkkkkkkkkkkkkk....",
            "....sWWWWWWWWWWWs.....",
            "...sWWWWWWWWWWWWWs....",
            "...sWWkkkWWWWkkkWs....",
            "...sWWkeEWWWWkeEWs....",
            "...sWWkkkWWWWkkkWs....",
            "...sWWWWWWWWWWWWWs....",
            "...sWIIIIIWWWIIIIIs...",
            "....sWIIIWWWWWIIIs....",
            ".....sWWWWkkWWWWs.....",
            "..yyyUUUUUUUUUUUyyy...",
            ".yyyUUUUUyUUUUUUUyyy..",
            ".sWUUUUUUrUyUUUUUUWs..",
            ".sWUUUUUUUUUUUUUUUWs..",
            ".sWUUUUUUUUUUUUUUUWs..",
            "..sUUUUUUyyUUUUUUUs...",
            "...UUUUUUUUUUUUUUU....",
            "...UUUUU....UUUUUU....",
            "...kkkkk....kkkkkk....",
    };
    /** MAGO SBADIGLIO */
    static final String[] MAGO_SBADIGLIO = {
            "..........ppp.........",
            ".........pPPp.........",
            "........pPyPp.........",
            ".......pPPPPp.........",
            "......pPPPPPPp........",
            ".....pPPPyPPPPp.......",
            "....pPPPPPPPPPPp...y..",
            "...ppppppppppppppp.Y..",
            "....sWWWWWWWWWWs...b..",
            "....sWkkkWWkkkWs...b..",
            "....sWWWWWWWWWWs...b..",
            "....sWWWWrrWWWWs...b..",
            "...sWLLLLLLLLLLWs..b..",
            "...sLLLLLLLLLLLLs.nb..",
            "..pPLLLLLLLLLLLLPpnn..",
            ".pPPPLLLLLLLLLLPPPp...",
            ".pPPPPLLLLLLLLPPPPp...",
            ".pPPyPPPLLLLPPPPyPp...",
            ".pPPPPPPPLLPPPPPPPp...",
            ".pPPPPPPPPPPPPPPPPp...",
            "..ppppppppppppppppp...",
    };
    /** FUNGO DORMIGLIONE */
    static final String[] FUNGO_DORMIGLIONE = {
            "....pppppp....",
            "..ppPPLPPPpp..",
            ".pPLPPPPPLPPp.",
            "pPPPPPLPPPPPPp",
            "pPLPPPPPPPLPPp",
            ".pppppppppppp.",
            "....xxxxxx....",
            "...xkkxxkkx...",
            "...xxxxxxxx...",
            "...xxxrrxxx...",
            "....xxxxxx....",
            "....xxxxxx....",
            "...bb....bb...",
    };
    /** PECORA SONNAMBULA */
    static final String[] PECORA_SONNAMBULA = {
            "...ppp..........",
            "...pPPp.........",
            "..pPPPpLLLLLL...",
            "yppppLLLLLLLLL..",
            ".nnnnLLLLLLLLLL.",
            ".nkknLLLLLLLLLL.",
            ".nnnnLLLLLLLLLL.",
            ".rnnLLLLLLLLLLL.",
            "....LLLLLLLLLL..",
            "....k.k...k.k...",
            "....k.k...k.k...",
    };
    /** LUCCIOLA DEL SONNO */
    static final String[] LUCCIOLA_DEL_SONNO = {
            "..LL..LL....",
            ".LsLLLLsL...",
            "..LLssLL....",
            "...kbbk.....",
            "..kbkkbk....",
            "..bbbbbbyy..",
            "...bbbbyyyy.",
            "....bbyyyyy.",
            "......yyyy..",
    };
    /** GERMINO */
    static final String[] GERMINO = {
            ".G...G...G..",
            "..G..G..G...",
            "..ggggggg...",
            ".gghhggggg..",
            "gghgkkggkkg.",
            "ggggekggekg.",
            "gggggggggggg",
            "gggGrrrrGgg.",
            ".ggGrLLrGgg.",
            "..ggggggg...",
            ".G..G..G..G.",
    };
    /** VIRUSINO */
    static final String[] VIRUSINO = {
            ".....r......",
            "..r..p..r...",
            "...pppppp...",
            "..pPPPPPPp..",
            "rpPPkPPkPPpr",
            ".pPPePPePPp.",
            ".pPPPPPPPPp.",
            "rpPPPrrPPPpr",
            "..pPPPPPPp..",
            "...pppppp...",
            "..r..p..r...",
            ".....r......",
    };
    /** RE DEI GERMI */
    static final String[] RE_DEI_GERMI = {
            ".....y.y.y.y.....",
            ".....yyyyyyy.....",
            ".....yryyyry.....",
            "..G..ggggggg..G..",
            "...GgghhggggggG..",
            "..ggghhgggggggg..",
            ".gghggkkkggkkkgg.",
            ".ggggkeEkggkeEkg.",
            "gggggkkkggggkkkgg",
            "ggggggggggggggggg",
            "gggggGrrrrrrrGggg",
            "ggggGrLrLrLrLrGgg",
            ".gggGrrrrrrrrrGg.",
            ".gggggggggggggggg",
            "..ggggggggggggg..",
            ".G..G..G..G..G...",
            "G..G..G..G..G..G.",
    };
    /** LUPO DI BRINA */
    static final String[] LUPO_DI_BRINA = {
            "..I...............",
            ".IiI..............",
            ".iIIi.............",
            "iiIIIi............",
            "IkIIIiiiiiiiii....",
            "IeIIIIIIIIIIIIi...",
            "IIIIIIIIIIIIIIIi..",
            "jjjIIIIIIIIIIIIiI.",
            ".rjjIIIIIIIIIIIi.I",
            "...jIIIIIIIIIIi...",
            "...jIi.iIi..iIi...",
            "...jI..jI...jI....",
            "...jj..jj...jj....",
    };
    /** CRISTALLINO */
    static final String[] CRISTALLINO = {
            "......IiI.......",
            ".....IiIiI......",
            "....iIIIIIi.....",
            "...iIIkIkIIi....",
            "...iIIeIeIIi....",
            "..j.iIIIIIi.j...",
            ".j..jjiiijj..j..",
            "j..j.j...j.j..j.",
            "..j..j...j..j...",
            ".j...j...j...j..",
    };
    /** CAPITANO NEVISCHIO */
    static final String[] CAPITANO_NEVISCHIO = {
            "...kkkkkkkkkkk......",
            "..kUUUUUUUUUUUk.....",
            ".kUUUUULLLUUUUUk....",
            "kkkkkkkkkkkkkkkkk...",
            "....sWWWWWWWWs......",
            "...sWWkkkWWWWWs.....",
            "...sWkeEkWWkkWs.....",
            "...sWWkkkWWkkWs.....",
            "...sWWWWWWWWWWs.....",
            "....sWWrrrrWWs......",
            ".....sWWWWWWs.......",
            "...iiiuuuuuuiii.....",
            "..iiuuuuuuuuuuii.I..",
            "..iuuuyuuuuyuuui.I..",
            "..iuuuuuuuuuuuui.I..",
            "..iuuuyuuuuyuuuimMm.",
            "..iuuuuuuuuuuuui.m..",
            "...uuuuu..uuuuu.....",
            "...kkkkk..kkkkk.....",
    };
    /** ROBO-BRUMANTE */
    static final String[] ROBO_BRUMANTE = {
            "....tttttt....",
            "...tIWWWWIt...",
            "...tIWLWWIt...",
            "...tttttttt...",
            "..MmmmmmmmmM..",
            "..MmeemmeemM..",
            "..MmmmmmmmmM..",
            "..MmmrrrrmmM..",
            "..MMMMMMMMMM..",
            ".tMmmmmmmmmMt.",
            "tt.MmmmmmmM.tt",
            "t..MmmyymmM..t",
            "...MMMMMMMM...",
            "...Mm....mM...",
            "...Mm....mM...",
            "..MMM....MMM..",
    };
    /** REGINA BRUMA */
    static final String[] REGINA_BRUMA = {
            "......I.I.I.I......",
            "......IiIiIiI......",
            "......iiiiiii......",
            ".......iRrRi.......",
            "......sWWWWWs......",
            ".....sWWkWWkWs.....",
            ".....sWWeWWeWs.....",
            ".....sWWWWWWWs.....",
            "......sWWppWs......",
            ".......sWWWs.......",
            ".....PPpWWWpPP.....",
            "....PPpppPpppPP....",
            "...PPppPPPPPppPP...",
            "...Pp.pPPPPPp.pP...",
            "...W..pPPPPPp..W...",
            "......pPPPPPPp.....",
            ".....pPPPPPPPPp....",
            "....pPPPsPPsPPPp...",
            "...pPPPsWPPWsPPPp..",
            "..pPPPsWWsPsWWsPPp.",
            ".sWWsWWWWWsWWWWWsWs",
            "sWWWWsWWWWWWsWWWWWs",
    };
    /** DOTT. RUMORE */
    static final String[] DOTT_RUMORE = {
            "....mmmmmmm.....",
            "...mmLmmmmmmm...",
            "..mmLLmmmmmmmm..",
            "..mmnnnnnnnmmm..",
            "..mnnkknnkknnm..",
            "..mntIttntIttn..",
            "..mnttttnttttn..",
            "...nnnnNnnnnn...",
            "...nnnkkkknnn...",
            "....nnnnnnnn....",
            "..LLLLLuuLLLLL..",
            ".LLLLLLuuLLLLLL.",
            ".LLsLLLuuLLLsLL.",
            ".LLsLLLLLLLLsLLn",
            ".LLsLLLLLLLLsLRr",
            ".nLsLLLLLLLLsL.R",
            ".nLLLLLLLLLLLL..",
            "..LLLLLLLLLLLL..",
            "..LLLLL..LLLLL..",
            "...UUU....UUU...",
            "...UUU....UUU...",
            "...kkkk...kkkk..",
    };
    /** GUARDIANO DEL TEMPO */
    static final String[] GUARDIANO_DEL_TEMPO = {
            ".....yyyyyyy.....",
            "....yYYYYYYYy....",
            "...yYxxxxxxxYy...",
            "...yYxkxxxkxYy...",
            "...yYxxxkxxxYy...",
            "...yYxxxkxxxYy...",
            "....yYxxxxxYy....",
            ".....yyyyyyy.....",
            "..yyyyyyyyyyyyy..",
            "...uIIIIIIIIIu...",
            "....uIIoooIIu....",
            ".....uIIoIIu.....",
            "......uIoIu......",
            ".......uou.......",
            "......uIoIu......",
            ".....uIIoIIu.....",
            "....uIIIoIIIu....",
            "...uIIooooooIu...",
            "...uIooooooooIu..",
            "..yyyyyyyyyyyyy..",
            "..yYYYYYYYYYYYy..",
    };
    /** OMBRA DI NEBBIA */
    static final String[] OMBRA_DI_NEBBIA = {
            ".....qqqq.....",
            "...qqppppqq...",
            "..qpppppppqq..",
            ".qppprpprrppq.",
            ".qppprrpprrpq.",
            ".qpppppppppq..",
            ".qpppqqqqppq..",
            ".qppppppppppq.",
            "..qpppppppppq.",
            "..qppqpppqppq.",
            "...qpqqpqqpq..",
            "...q..q..q....",
    };

    private static java.util.HashMap<String, Sprite[]> cache = new java.util.HashMap<>();

    /** the frames of a foe by its name: {idle, idle 2, attack} */
    static Sprite[] foe(String name) {
        Sprite[] f = cache.get(name);
        if (f != null) return f;
        if (name.equals("RUMORE BIANCO")) f = new Sprite[]{whiteNoise(0, false), whiteNoise(1, false), whiteNoise(2, true)};
        else {
            String[] g = grid(name);
            int k = scale(name);
            Sprite a = Art.spr(g, PAL);
            f = new Sprite[]{a.scaled(k), breathe(a).scaled(k), attack(a).scaled(k)};
        }
        cache.put(name, f);
        return f;
    }

    static String[] grid(String name) {
        switch (name) {

            case "BRUMINO": return BRUMINO;
            case "GHIACCIOLO": return GHIACCIOLO;
            case "NEBBIOLO": return NEBBIOLO;
            case "SOLDATO BRUMANTE": return SOLDATO_BRUMANTE;
            case "GENERALE GRANDINE": return GENERALE_GRANDINE;
            case "MAGO SBADIGLIO": return MAGO_SBADIGLIO;
            case "FUNGO DORMIGLIONE": return FUNGO_DORMIGLIONE;
            case "PECORA SONNAMBULA": return PECORA_SONNAMBULA;
            case "LUCCIOLA DEL SONNO": return LUCCIOLA_DEL_SONNO;
            case "GERMINO": return GERMINO;
            case "VIRUSINO": return VIRUSINO;
            case "RE DEI GERMI": return RE_DEI_GERMI;
            case "LUPO DI BRINA": return LUPO_DI_BRINA;
            case "CRISTALLINO": return CRISTALLINO;
            case "CAPITANO NEVISCHIO": return CAPITANO_NEVISCHIO;
            case "ROBO-BRUMANTE": return ROBO_BRUMANTE;
            case "REGINA BRUMA": return REGINA_BRUMA;
            case "DOTT. RUMORE": return DOTT_RUMORE;
            case "GUARDIANO DEL TEMPO": return GUARDIANO_DEL_TEMPO;
            case "OMBRA DI NEBBIA": return OMBRA_DI_NEBBIA;
            default: throw new IllegalArgumentException(name);
        }
    }

    static int scale(String name) {
        switch (name) {

            case "GENERALE GRANDINE":
            case "MAGO SBADIGLIO":
            case "RE DEI GERMI":
            case "CAPITANO NEVISCHIO":
            case "REGINA BRUMA":
            case "DOTT. RUMORE":
            case "GUARDIANO DEL TEMPO":
                return 2;
            default:
                return 1;
        }
    }

    /** breathing: the top half one pixel lower */
    static Sprite breathe(Sprite s) {
        Sprite o = new Sprite(s.w, s.h);
        int half = s.h / 2;
        for (int y = 0; y < s.h; y++)
            for (int x = 0; x < s.w; x++) {
                int sy = y < half ? y - 1 : y;
                if (y == half) sy = y - 1; // the middle row is drawn twice: no gap
                if (sy >= 0) o.set(x, y, s.get(x, sy));
            }
        return o;
    }

    /** attacking: leaning forward (to the left, towards the heroes), the glowing eyes go red */
    static Sprite attack(Sprite s) {
        Sprite o = new Sprite(s.w, s.h);
        for (int y = 0; y < s.h; y++)
            for (int x = 0; x < s.w; x++) {
                int sx = y < s.h / 2 ? x + 1 : x;
                if (sx >= s.w) continue;
                int c = s.get(sx, y);
                if (c == 0xFF7AE8FF || c == 0xFFE8FFFF) c = c == 0xFF7AE8FF ? 0xFFFF3A3A : 0xFFFFC0C0;
                o.set(x, y, c);
            }
        return o;
    }

    /** Rumore Bianco: Dott. Rumore become white noise. A ghost of static with many arms and the crystal for a heart. */
    static Sprite whiteNoise(int f, boolean att) {
        int W = 48, H = 54;
        Gfx g = new Gfx(W, H);
        int seed = f * 977 + 13;
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++) {
                float dx = (x - W / 2f) / 15f, dy = (y - 22f) / 20f;
                boolean body = dx * dx + dy * dy < 1;
                boolean tail = y > 30 && Math.abs(x - W / 2f + (float) Math.sin(y * 0.3 + f) * 3) < (H - y) * 0.6f;
                boolean arm = false;
                for (int a = 0; a < 3; a++) { // three arms on each side, waving
                    float ay = 16 + a * 8 + (float) Math.sin(f * 1.7 + a) * 2 + (att && a == 1 ? -4 : 0);
                    float ex = a == 1 && att ? 2 : 6;
                    if (Math.abs(y - ay - Math.abs(x - W / 2f) * 0.25f) < 2 && (x < W / 2f - 12 && x > ex || x > W / 2f + 12 && x < W - ex)) arm = true;
                }
                if (!(body || tail || arm)) continue;
                int n = Theme.hash(x, y, seed) & 255;
                int c = n < 70 ? 0xFFFFFFFF : n < 150 ? 0xFFD8D8E8 : n < 215 ? 0xFFA0A0B8 : 0xFF6A6A88;
                g.pset(x, y, c);
            }
        // the face: two holes and a mouth of static
        g.fill(17, 15, 5, 4, 0xFF101020);
        g.fill(27, 15, 5, 4, 0xFF101020);
        g.fill(19, 16, 2, 2, att ? 0xFFFF3A3A : 0xFF7AE8FF);
        g.fill(29, 16, 2, 2, att ? 0xFFFF3A3A : 0xFF7AE8FF);
        g.fill(20, 24, 9, att ? 5 : 2, 0xFF101020);
        // the Cristallo del Silenzio, the heart
        g.fill(22, 31, 5, 7, 0xFF9A1A3A);
        g.fill(23, 32, 3, 5, 0xFFE83A5A);
        g.pset(23, 32, 0xFFFFC0C0);
        return new Sprite(W, H, g.px.clone()).outlined(0xFF101020);
    }

    // ------------------------------------------------------------------ what they throw
    static Sprite hail, spore, frostBolt, zzz;

    static void initShots() {
        if (hail != null) return;
        hail = Art.spr(new String[]{".II.", "IiIi", "iIii", ".ij."}, PAL);
        spore = Art.spr(new String[]{".pP.", "pPPp", "pPpP", ".pp."}, PAL);
        frostBolt = Art.spr(new String[]{"..eE", ".eEe", "eEe.", "Ee.."}, PAL);
        zzz = Art.spr(new String[]{"PPPP", "..P.", ".P..", "PPPP"}, PAL);
    }

    // ------------------------------------------------------------------ people
    private static Sprite[] rumoreField, garboYoung;

    /** Dott. Rumore on the map: the boss drawing at its own size */
    static Sprite[] rumore() {
        if (rumoreField == null) {
            Sprite a = Art.spr(DOTT_RUMORE, PAL);
            rumoreField = new Sprite[]{a, breathe(a)};
        }
        return rumoreField;
    }

    /** the Prof. Garbo of 2012: the same face, the hair still dark */
    static Sprite[] garboYoung() {
        if (garboYoung == null) {
            Sprite[] o = UniArt.garbo;
            garboYoung = new Sprite[2];
            for (int i = 0; i < 2; i++) {
                Sprite s = o[i];
                Sprite c = new Sprite(s.w, s.h);
                for (int y = 0; y < s.h; y++)
                    for (int x = 0; x < s.w; x++) {
                        int p = s.get(x, y);
                        int r = (p >> 16) & 255, gg = (p >> 8) & 255, b = p & 255;
                        boolean grey = (p >>> 24) != 0 && Math.abs(r - gg) < 18 && Math.abs(gg - b) < 18 && r > 120;
                        if (grey && y < s.h / 3) p = r > 200 ? 0xFF5A3A22 : 0xFF3A2414;
                        c.set(x, y, p);
                    }
                garboYoung[i] = c;
            }
        }
        return garboYoung;
    }
}
