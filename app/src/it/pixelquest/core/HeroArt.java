package it.pixelquest.core;

import java.util.HashMap;

/**
 * Pixel art for the playable heroes. Heads are hand drawn (from the reference photos),
 * bodies are composed procedurally from poses so every animation frame stays consistent.
 */
public final class HeroArt {
    // animation frame ids
    public static final int IDLE0 = 0, IDLE1 = 1, WALK0 = 2, RUN0 = 6, JUMP = 10, FALL = 11, SKID = 12, WALL = 13,
            ACT0 = 14, ACT1 = 15, HURT = 16, FRONT = 17, BACK = 18, VICTORY = 19, DEAD = 20, TUCK = 21, CROUCH = 22;
    public static final int FRAMES = 23;
    public static final int FW = 20, FH = 28;

    /** Visual description of one hero. */
    public static final class Look {
        int skin, skinSh, pants, pantsSh, shoe, sole, outline;
        int jacket, jacketSh, jacketLt, yoke, yokeSh, trim;
        int style; // 0 = Mattia fleece, 1 = Giuseppe hoodie
        Sprite headSide, headFront, headBack;
    }

    static HashMap<Character, Integer> pal(Object... kv) {
        HashMap<Character, Integer> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((Character) kv[i], (Integer) kv[i + 1]);
        return m;
    }

    // ------------------------------------------------------------------ Mattia
    public static Look mattia() {
        Look l = new Look();
        l.skin = 0xFFE8B592;
        l.skinSh = 0xFFC98F6C;
        l.pants = 0xFF3B4A6E;
        l.pantsSh = 0xFF2A3452;
        l.shoe = 0xFFF2F0EA;
        l.sole = 0xFF9A9AA6;
        l.outline = 0xFF1A0F10;
        l.jacket = 0xFFA8481F;   // rust sherpa
        l.jacketSh = 0xFF7C3014;
        l.jacketLt = 0xFFC2602F;
        l.yoke = 0xFFEDE2CB;     // cream panels
        l.yokeSh = 0xFFCDBD9E;
        l.trim = 0xFFF8F8F8;     // zipper
        l.style = 0;
        HashMap<Character, Integer> p = pal(
                'H', 0xFF2B1A12, 'h', 0xFF573829, 'k', 0xFF1C110B,
                'S', l.skin, 's', l.skinSh, 'E', 0xFF2A170E, 'W', 0xFFF6EEE8,
                'B', 0xFF1E110A, 'm', 0xFFB0644F, 'e', 0xFFD69E7C);
        l.headSide = Sprite.parse(new String[]{
                "...hH.hHH.h...",
                "..HHHhHHHhHH..",
                ".hHHHHHHhHHHHk",
                "HHHhHHHHHHHhHH",
                "HHHHHHhHHHHHHH",
                "HhHHHHHHHHhHHH",
                "HHHHHHHSHHHSHH",
                "HHHHHSSSSSSSSS",
                "HHHeeSBBBSSBBS",
                ".HHeeSWESSSWES",
                ".HHHsSSSSSSSsS",
                "..HHsSSSSSmmS.",
                "...ssSSSSSSS..",
        }, p);
        l.headFront = Sprite.parse(new String[]{
                "..hHH.hHH.Hh..",
                ".HHHHhHHHHHHH.",
                "hHHHHHHHhHHHHH",
                "HHhHHHHHHHHhHH",
                "HHHHHhHHHHHHHH",
                "HHHHHHHHHHHHHH",
                "HHHSHHHSHHSHHH",
                "HHSSSSSSSSSSHH",
                "HeSBBBSSSBBBeH",
                "HeSWESSSSSEWeH",
                ".eSSSSSsSSSSe.",
                "..SSSSmmmSSS..",
                "...sSSSSSSs...",
        }, p);
        l.headBack = Sprite.parse(new String[]{
                "..hHH.hHH.Hh..",
                ".HHHHhHHHHHHH.",
                "hHHHHHHHhHHHHH",
                "HHhHHHHHHHHhHH",
                "HHHHHhHHHHHHHH",
                "HHHHHHHHHHhHHH",
                "HHhHHHHHHHHHHH",
                "HHHHHHHhHHHHHH",
                "HeHHhHHHHHHHeH",
                "HeHHHHHHHhHHeH",
                ".HHHHHHHHHHHH.",
                "..HHHHHHHHHH..",
                "...sSSSSSSs...",
        }, p);
        return l;
    }

    // ---------------------------------------------------------------- Giuseppe
    public static Look giuseppe() {
        Look l = new Look();
        l.skin = 0xFFDDA27E;
        l.skinSh = 0xFFB97E5C;
        l.pants = 0xFF2C2C34;
        l.pantsSh = 0xFF1E1E24;
        l.shoe = 0xFFF2F0EA;
        l.sole = 0xFF8A8A96;
        l.outline = 0xFF1A0F10;
        l.jacket = 0xFFB9533B;   // terracotta hoodie
        l.jacketSh = 0xFF8C3A28;
        l.jacketLt = 0xFFD06C51;
        l.yoke = 0xFFB9533B;
        l.yokeSh = 0xFF8C3A28;
        l.trim = 0xFFEADBC9;     // drawstrings
        l.style = 1;
        HashMap<Character, Integer> p = pal(
                'H', 0xFF4A2E1D, 'h', 0xFF7A5234, 'k', 0xFF2E1B10,
                'S', l.skin, 's', l.skinSh, 'E', 0xFF2A170E, 'W', 0xFFF6EEE8,
                'G', 0xFF1C4A33, 'g', 0xFF8FD3B0, 'D', 0xFF5E3D28, 'd', 0xFF8A6046,
                'm', 0xFFB0644F, 'e', 0xFFCC9370);
        l.headSide = Sprite.parse(new String[]{
                "....hH.hHh....",
                "..hHHHhHHHHh..",
                ".HHHhHHHHhHHH.",
                "HHHHHHHHHHHHHH",
                "HHhHHHHhHHHhHH",
                "HHHHHHSHHHSHHH",
                "HHHHSSSSSSSSSS",
                "HHHeGGGGSGGGGS",
                "HHHeGgESGGgEGS",
                ".HHsGGGGSGGGGS",
                ".HHdDSSSSSSSsS",
                "..dDDDDSSmmDS.",
                "...dDDDDDDDD..",
        }, p);
        l.headFront = Sprite.parse(new String[]{
                "...hHH.hHHh...",
                ".hHHHHhHHHHHh.",
                "HHHhHHHHHhHHHH",
                "HHHHHHHHHHHHHH",
                "HHHHhHHHHHHhHH",
                "HHHSHHHSHHSHHH",
                "HHSSSSSSSSSSHH",
                "HeGGGGSSGGGGeH",
                "HeGgEGGGGEgGeH",
                ".eGGGGSSGGGGe.",
                ".dDSSSSsSSSDd.",
                "..dDDDmmDDDd..",
                "...dDDDDDDd...",
        }, p);
        l.headBack = Sprite.parse(new String[]{
                "...hHH.hHHh...",
                ".hHHHHhHHHHHh.",
                "HHHhHHHHHhHHHH",
                "HHHHHHHHHHHHHH",
                "HHHHhHHHHHHhHH",
                "HHHHHHHHHHHHHH",
                "HHhHHHHHHhHHHH",
                "HHHHHHHHHHHHHH",
                "HGHHHHhHHHHHGH",
                "HeHHHHHHHHHHeH",
                ".HHHHHHHHHHHH.",
                "..HHHHHHHHHH..",
                "...sSSSSSSs...",
        }, p);
        return l;
    }

    static Look tee(int skin, int skinSh, int shirt, int shirtSh, int shirtLt, int pants, int pantsSh, int shoe, int sole, int style) {
        Look l = new Look();
        l.skin = skin;
        l.skinSh = skinSh;
        l.jacket = shirt;
        l.jacketSh = shirtSh;
        l.jacketLt = shirtLt;
        l.yoke = shirt;
        l.yokeSh = shirtSh;
        l.trim = shirtLt;
        l.pants = pants;
        l.pantsSh = pantsSh;
        l.shoe = shoe;
        l.sole = sole;
        l.outline = 0xFF1A0F10;
        l.style = style;
        return l;
    }

    // -------------------------------------------------------------- Francesco
    public static Look francesco() {
        Look l = tee(0xFFE4B48E, 0xFFC48E6A, 0xFFEEE6D6, 0xFFCDC3AE, 0xFFFFFFFF, 0xFF34405E, 0xFF252E46, 0xFFF2F0EA, 0xFF9A9AA6, 2);
        HashMap<Character, Integer> p = pal(
                'H', 0xFF1C1210, 'h', 0xFF3E2C22, 'S', l.skin, 's', l.skinSh, 'E', 0xFF2A160E, 'W', 0xFFFFFFFF,
                'B', 0xFF160E0A, 'd', 0xFFB08A6E, 'm', 0xFF5A1A1E, 'r', 0xFFB8C0CC, 'T', 0xFFF4F0EA, 't', 0xFFE8909A,
                'e', 0xFFD29C7A);
        l.headSide = Sprite.parse(new String[]{
                "..hHH.HHh.Hh..",
                ".HHHhHHHHHHHH.",
                "HHhHHHHHhHHHHH",
                "HHHHHHhHHHHHHH",
                "HhHHHHHHHHHhHH",
                "HHHHHHHHHHHHHH",
                "HHHHHSHHHSSHHS",
                "HHHHSBBSSSBBSS",
                "HHHeSWESSSWESS",
                ".HHeSWESSSWESs",
                ".HHdSSSSSSSssS",
                "..ddmTrTrTmSS.",
                "...dmmttmmdd..",
        }, p);
        l.headFront = Sprite.parse(new String[]{
                "..hHH.hHHh.H..",
                ".HHHHhHHHHHHH.",
                "hHHHHHHHhHHHHH",
                "HHhHHHHHHHHhHH",
                "HHHHHhHHHHHHHH",
                "HHHHHHHHHHHHHH",
                "HHHSHHSSHHSHHH",
                "HHSBBSSSSBBSHH",
                "HeSWESSSSSWESe",
                "HeSWESSsSSWESe",
                ".dSSSSSSSSSSd.",
                "..dmTrTrTrTmd.",
                "...dmmttmmd...",
        }, p);
        l.headBack = Sprite.parse(new String[]{
                "..hHH.hHHh.H..",
                ".HHHHhHHHHHHH.",
                "hHHHHHHHhHHHHH",
                "HHhHHHHHHHHhHH",
                "HHHHHhHHHHHHHH",
                "HHHHHHHHHHhHHH",
                "HHhHHHHHHHHHHH",
                "HHHHHHHhHHHHHH",
                "HeHHhHHHHHHHeH",
                "HeHHHHHHHhHHeH",
                ".HHHHHHHHHHHH.",
                "..HHHHHHHHHH..",
                "...sSSSSSSs...",
        }, p);
        return l;
    }

    // ----------------------------------------------------------------- Andrea
    public static Look andrea() {
        Look l = tee(0xFFE8B898, 0xFFC8967A, 0xFF2C2C34, 0xFF18181E, 0xFF4A4A54, 0xFF6A6A78, 0xFF4E4E5A, 0xFF22222A, 0xFFE8E8E8, 3);
        HashMap<Character, Integer> p = pal(
                'H', 0xFF3A2218, 'h', 0xFF5C3A28, 'S', l.skin, 's', l.skinSh, 'E', 0xFF2A170E, 'W', 0xFFF6EEE8,
                'B', 0xFF2A1810, 'm', 0xFFB07060, 'e', 0xFFD8A688);
        l.headSide = Sprite.parse(new String[]{
                "...hHHHHh.....",
                "..HHHHHHHHH...",
                ".HHHHHHHHHHH..",
                "HHHHHHHHHHHHH.",
                "HHHHHHHHHHHHHH",
                "HHHHhHHHHHHHHH",
                "HHHHHHHHHHHHSS",
                "HHHeSBBBSSBBBS",
                "HHHeSWESSSSWES",
                ".HHsSSSSSSSSsS",
                ".HHSSSSSSSSSSS",
                "..sSSSSSmmmSS.",
                "...sSSSSSSSS..",
        }, p);
        l.headFront = Sprite.parse(new String[]{
                "...hHHHHHh....",
                ".hHHHHHHHHHHh.",
                "HHHHHHHHHHHHHH",
                "HHHHHHHHHHHHHH",
                "HHHHhHHHHHHHHH",
                "HHHHHHHHHHHSHH",
                "HHHHHHHHSSSSSH",
                "HeSBBBSSSBBBSe",
                "HeSSWESSSWESSe",
                ".eSSSSSsSSSSe.",
                ".SSSSSSSSSSSS.",
                "..SSSSmmmSSS..",
                "...sSSSSSSs...",
        }, p);
        l.headBack = Sprite.parse(new String[]{
                "...hHHHHHh....",
                ".hHHHHHHHHHHh.",
                "HHHHHHHHHHHHHH",
                "HHHHHHhHHHHHHH",
                "HHHHHHHHHHHHHH",
                "HHHHHHHHHHHHHH",
                "HHHHhHHHHHHHHH",
                "HHHHHHHHHHHHHH",
                "HeHHHHHHHHHHeH",
                "HeHHHHHHHHHHeH",
                ".HHHHHHHHHHHH.",
                "..sHHHHHHHHs..",
                "...sSSSSSSs...",
        }, p);
        return l;
    }

    // ------------------------------------------------------------------ Paolo
    public static Look paolo() {
        Look l = tee(0xFFE6B694, 0xFFC4906E, 0xFFC9C9CF, 0xFFA2A2AA, 0xFFE4E4EA, 0xFF3E5A8E, 0xFF2C4268, 0xFFF2F0EA, 0xFF8A8A96, 4);
        HashMap<Character, Integer> p = pal(
                'H', 0xFF4A2E1E, 'h', 0xFF7A5638, 'S', l.skin, 's', l.skinSh, 'E', 0xFF2A170E, 'W', 0xFFFFFFFF,
                'B', 0xFF2A1A10, 'D', 0xFF2E1C12, 'd', 0xFF4E3424, 'T', 0xFFF6F2EA, 'e', 0xFFD4A282);
        l.headSide = Sprite.parse(new String[]{
                "...hHHHh......",
                "..HHHHHHHH....",
                ".HHHHhHHHHH...",
                "HHHHHHHHHHHH..",
                "HHHHHHHHHHHHH.",
                "HHHHHHHhHHHHHH",
                "HHHHSSHHHHHHSS",
                "HHHeSBBSSSBBSS",
                "HHHeSWESSSWESS",
                ".HHdSSSSSSSSsS",
                ".HDDDSSSSSDDDS",
                "..DDDTTTTTTDD.",
                "...DDDDDDDDD..",
        }, p);
        l.headFront = Sprite.parse(new String[]{
                "...hHHHHh.....",
                "..HHHHHHHHHh..",
                ".HHHHHHHHHHHH.",
                "HHHHHHHHHHHHHH",
                "HHHHHHhHHHHHHH",
                "HHHHHHHHHHHHHH",
                "HHSSSHHHHHSSSH",
                "HeSBBBSSSBBBSe",
                "HeSSWESSSWESSe",
                ".dSSSSSsSSSSd.",
                ".DDDDSSSSDDDD.",
                ".DDDTTTTTTDDD.",
                "..DDDDDDDDDD..",
        }, p);
        l.headBack = Sprite.parse(new String[]{
                "...hHHHHh.....",
                "..HHHHHHHHHh..",
                ".HHHHHHHHHHHH.",
                "HHHHHHHHHHHHHH",
                "HHHHHhHHHHHHHH",
                "HHHHHHHHHHHHHH",
                "HHHHHHHHHhHHHH",
                "HHHHHHHHHHHHHH",
                "HeHHHHHHHHHHeH",
                "HeHHHHHHHHHHeH",
                ".DHHHHHHHHHHD.",
                "..DHHHHHHHHD..",
                "...DSSSSSSD...",
        }, p);
        return l;
    }

    // --------------------------------------------------------- Andrea Di Giorgio
    /** The hero of the special world (Trapani and the KFC): short brown hair, full beard, white t-shirt, a monkey's tail. */
    public static Look digiorgio() {
        Look l = tee(0xFFEBB89C, 0xFFCB927C, 0xFFF0F0EC, 0xFFC6C8CE, 0xFFFFFFFF, 0xFF2E3A58, 0xFF222A40, 0xFF2C2C32, 0xFFE4E4E4, 5);
        HashMap<Character, Integer> p = pal(
                'H', 0xFF4C3222, 'h', 0xFF76523A, 'S', l.skin, 's', l.skinSh, 'E', 0xFF2A170E, 'W', 0xFFF6EEE8,
                'B', 0xFF2E1C12, 'D', 0xFF3C2A1C, 'd', 0xFF5E4232, 'm', 0xFFC0746A, 'r', 0xFFE39E8E, 'e', 0xFFD8A08A);
        l.headSide = Sprite.parse(new String[]{
                "....hHh.hh....",
                "..hHHHHHHHHh..",
                ".HHHHhHHHHHHh.",
                "dHHHHHHHHHHHH.",
                "dHHHHHHHHHHHHh",
                "ddHHHHhSSSSSSS",
                "ddddSSSSSSSSSS",
                "dddeSSBBBSSBBS",
                ".ddeSSWESSSWES",
                ".DddSSSSSSSsSS",
                ".DDDSrSSSDDDDS",
                "..DDDDDDDmmmD.",
                "...DDDDDDDDD..",
        }, p);
        l.headFront = Sprite.parse(new String[]{
                "...h.HhH.hh...",
                "..hHHHHHHHHh..",
                ".hHHHHhHHHHHH.",
                ".HHHHHHHHHHHH.",
                "dHHHHHHHHHHHHd",
                "dHSSSSSSSSSSHd",
                "dSSSSSSSSSSSSd",
                "eSBBBSSSSBBBSe",
                "eSSWESSSSEWSSe",
                "edSSSSSssSSSde",
                ".DdrSDDDDSrdD.",
                ".DDDDDmmDDDDD.",
                "..DDDDDDDDDD..",
        }, p);
        l.headBack = Sprite.parse(new String[]{
                "...hHhHHh.h...",
                "..HHHHHHHHHH..",
                ".HHHHHHHhHHHH.",
                "HHHHHHHHHHHHHH",
                "dHhHHHHHHHHHHd",
                "dHHHHHHHHHHhHd",
                "ddHHHHHHHHHHdd",
                "eddHHHHHHHHdde",
                "edddddddddddde",
                "edddddddddddde",
                ".DssSSSSSSssD.",
                "..DSSSSSSSSD..",
                "...sSSSSSSs...",
        }, p);
        return l;
    }

    // ------------------------------------------------------------- composition
    private static final int CW = 18, CH = 26;

    private static void plot(Sprite s, int x, int y, int c) {
        if (x >= 0 && y >= 0 && x < s.w && y < s.h) s.px[y * s.w + x] = c;
    }

    private static void block(Sprite s, int x, int y, int w, int h, int c) {
        for (int yy = y; yy < y + h; yy++)
            for (int xx = x; xx < x + w; xx++) plot(s, xx, yy, c);
    }

    private static void thick(Sprite s, float x0, float y0, float x1, float y1, int t, int c) {
        int steps = (int) Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) * 2 + 1;
        for (int i = 0; i <= steps; i++) {
            float f = i / (float) steps;
            int x = Math.round(x0 + (x1 - x0) * f), y = Math.round(y0 + (y1 - y0) * f);
            block(s, x - t / 2, y - t / 2, t, t, c);
        }
    }

    private static void stamp(Sprite dst, Sprite src, int ox, int oy) {
        for (int y = 0; y < src.h; y++)
            for (int x = 0; x < src.w; x++) {
                int c = src.px[y * src.w + x];
                if ((c >>> 24) != 0) plot(dst, ox + x, oy + y, c);
            }
    }

    /** Leg from hip to foot, with shoe pointing right. */
    private static void leg(Sprite s, Look l, int hipX, int dx, int lift, boolean back) {
        int pc = back ? l.pantsSh : l.pants;
        int fx = hipX + dx, fy = 23 - lift;
        thick(s, hipX, 19, fx, fy, 3, pc);
        block(s, fx - 1, fy + 1, 4, 1, back ? Gfx.shade(l.shoe, 0.8f) : l.shoe);
        block(s, fx - 1, fy + 2, 4, 1, l.sole);
    }

    /** Arm from shoulder at an angle (degrees, 0 = down, 90 = forward, 180 = up). */
    private static void arm(Sprite s, Look l, int sx, int sy, float deg, int len, boolean back, boolean fist) {
        double a = Det.rad(deg);
        float dx = (float) StrictMath.sin(a), dy = (float) StrictMath.cos(a);
        float ex = sx + dx * len, ey = sy + dy * len;
        float mx = sx + dx * (len - 2), my = sy + dy * (len - 2);
        int sleeve = l.style == 0 ? (back ? l.yokeSh : l.yoke) : (back ? l.jacketSh : l.jacket);
        if (l.style >= 2) { // t-shirt: short sleeve, bare forearm
            float qx = sx + dx * 2, qy = sy + dy * 2;
            thick(s, sx, sy, ex, ey, 2, back ? l.skinSh : l.skin);
            thick(s, sx, sy, qx, qy, 2, sleeve);
            int hs = fist ? 3 : 2;
            block(s, Math.round(ex) - hs / 2, Math.round(ey) - hs / 2, hs, hs, back ? l.skinSh : l.skin);
            return;
        }
        thick(s, sx, sy, mx, my, 2, sleeve);
        int cuff = l.style == 0 ? (back ? l.jacketSh : l.jacket) : (back ? Gfx.shade(l.jacketSh, 0.9f) : l.jacketSh);
        block(s, Math.round(mx) - 1, Math.round(my) - 1, 2, 2, cuff);
        int hs = fist ? 3 : 2;
        block(s, Math.round(ex) - hs / 2, Math.round(ey) - hs / 2, hs, hs, back ? l.skinSh : l.skin);
    }

    private static void torsoSide(Sprite s, Look l, int bob) {
        int y0 = 12 + bob;
        block(s, 5, y0, 8, 7 - bob, l.jacket);
        block(s, 5, y0, 1, 7 - bob, l.jacketSh);
        if (l.style >= 2) { // t-shirt with round neckline
            block(s, 9, y0, 3, 1, l.skin);
            plot(s, 10, y0 + 1, l.skinSh);
            block(s, 5, 18, 8, 1, l.jacketSh);
            plot(s, 7, y0 + 3, l.jacketLt);
            if (l.style == 3) { // Andrea: small grey print
                plot(s, 10, y0 + 3, 0xFF8A8A96);
                plot(s, 11, y0 + 3, 0xFF8A8A96);
                plot(s, 10, y0 + 4, 0xFF8A8A96);
            }
            return;
        }
        if (l.style == 0) {
            block(s, 5, y0, 8, 3, l.yoke);
            block(s, 5, y0, 1, 3, l.yokeSh);
            block(s, 9, y0, 3, 1, l.jacket); // collar
            block(s, 8, y0, 1, 1, l.jacketSh);
            for (int y = y0; y < 19; y++) plot(s, 11, y, l.trim);
            block(s, 5, 18, 8, 1, l.jacketSh);
            plot(s, 7, y0 + 4, l.jacketLt);
            plot(s, 9, y0 + 5, l.jacketLt);
        } else {
            block(s, 5, y0, 6, 1, l.jacketSh); // hood folds
            plot(s, 6, y0 + 1, l.jacketSh);
            plot(s, 11, y0 + 1, l.trim);
            plot(s, 11, y0 + 2, l.trim);
            plot(s, 12, y0 + 1, l.trim);
            plot(s, 12, y0 + 3, l.trim);
            block(s, 8, 16, 5, 2, l.jacketSh); // pocket
            block(s, 9, 16, 3, 1, l.jacket);
            block(s, 5, 18, 8, 1, l.jacketSh);
            plot(s, 7, y0 + 2, l.jacketLt);
        }
    }

    private static void torsoFront(Sprite s, Look l, int bob, boolean back) {
        int y0 = 12 + bob;
        block(s, 5, y0, 8, 7 - bob, l.jacket);
        block(s, 5, y0, 1, 7 - bob, l.jacketSh);
        block(s, 12, y0, 1, 7 - bob, l.jacketSh);
        if (l.style >= 2) {
            if (!back) {
                block(s, 7, y0, 4, 1, l.skin);
                block(s, 8, y0 + 1, 2, 1, l.skinSh);
                if (l.style == 3) block(s, 8, y0 + 3, 2, 2, 0xFF8A8A96);
            }
            block(s, 5, 18, 8, 1, l.jacketSh);
            return;
        }
        if (l.style == 0) {
            block(s, 5, y0, 8, 3, l.yoke);
            if (!back) {
                block(s, 7, y0, 4, 1, l.jacket);
                for (int y = y0; y < 19; y++) plot(s, 9, y, l.trim);
            } else block(s, 6, y0, 6, 1, l.jacket);
            block(s, 5, 18, 8, 1, l.jacketSh);
        } else {
            block(s, 6, y0, 6, 1, l.jacketSh);
            if (!back) {
                plot(s, 7, y0 + 1, l.trim);
                plot(s, 7, y0 + 2, l.trim);
                plot(s, 10, y0 + 1, l.trim);
                plot(s, 10, y0 + 2, l.trim);
                plot(s, 10, y0 + 3, l.trim);
                block(s, 6, 16, 6, 2, l.jacketSh);
                block(s, 7, 16, 4, 1, l.jacket);
            } else block(s, 6, y0 + 1, 6, 2, l.jacketSh);
            block(s, 5, 18, 8, 1, l.jacketSh);
        }
    }

    private static Sprite side(Look l, int bob, int headDx, int flDx, int flLift, int blDx, int blLift,
                               float fa, float ba, int extra) {
        Sprite s = new Sprite(CW, CH);
        arm(s, l, 7, 13 + bob, ba, 6, true, false);
        leg(s, l, 7, blDx, blLift, true);
        torsoSide(s, l, bob);
        leg(s, l, 10, flDx, flLift, false);
        stamp(s, l.headSide, 3 + headDx, bob);
        boolean fist = extra == 1;
        int len = extra == 1 ? 8 : 6;
        arm(s, l, 10, 13 + bob, fa, len, false, fist);
        if (extra == 3) { // gold coin in the hand
            double a = Det.rad(fa);
            int hx = Math.round(10 + (float) StrictMath.sin(a) * 6), hy = Math.round(13 + bob + (float) StrictMath.cos(a) * 6);
            block(s, hx - 1, hy - 3, 3, 3, 0xFFFFC830);
            plot(s, hx - 1, hy - 3, 0xFFFFF0A0);
        }
        if (extra == 2) { // pistol held forward
            double a = Det.rad(fa);
            int hx = Math.round(10 + (float) StrictMath.sin(a) * 6), hy = Math.round(13 + bob + (float) StrictMath.cos(a) * 6);
            block(s, hx - 1, hy - 2, 5, 2, 0xFF3A3A46);
            block(s, hx, hy - 2, 3, 1, 0xFF7C7C8C);
            block(s, hx - 1, hy, 2, 2, 0xFF2A2A33);
        }
        return s;
    }

    private static Sprite front(Look l, boolean back, float armL, float armR, int lift, boolean surprised) {
        Sprite s = new Sprite(CW, CH);
        if (!back) {
            leg(s, l, 7, -1, lift, false);
            leg(s, l, 11, -1, lift, false);
        } else {
            leg(s, l, 7, -1, lift, true);
            leg(s, l, 11, -1, lift, true);
        }
        torsoFront(s, l, 0, back);
        arm(s, l, 5, 13, -armL, 6, back, false);
        arm(s, l, 12, 13, armR, 6, back, false);
        Sprite head = back ? l.headBack : l.headFront;
        if (surprised) {
            head = head.copy();
            // open mouth
            for (int x = 5; x <= 8; x++) head.set(x, 11, 0xFF5A1E1E);
        }
        stamp(s, head, 2, 0);
        return s;
    }

    /** Builds all animation frames (facing right) for a look. */
    /** Another outfit for the same hero (two players, or a CPU copy, with the same hero): colours of the clothes swapped. */
    public static Look alt(Look l, int k) {
        Look a = new Look();
        a.skin = l.skin;
        a.skinSh = l.skinSh;
        a.shoe = l.shoe;
        a.sole = l.sole;
        a.outline = l.outline;
        a.trim = l.trim;
        a.style = l.style;
        a.headSide = l.headSide;
        a.headFront = l.headFront;
        a.headBack = l.headBack;
        a.jacket = swap(l.jacket, k);
        a.jacketSh = swap(l.jacketSh, k);
        a.jacketLt = swap(l.jacketLt, k);
        a.yoke = swap(l.yoke, k);
        a.yokeSh = swap(l.yokeSh, k);
        a.pants = swap(l.pants, k);
        a.pantsSh = swap(l.pantsSh, k);
        return a;
    }

    private static int swap(int c, int k) {
        int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        int mx = Math.max(r, Math.max(g, b)), mn = Math.min(r, Math.min(g, b));
        if (mx - mn < 48) { // grey, black or white clothes: dye them (wine red or teal), keeping how light they are
            int lum = (r * 3 + g * 6 + b) / 10;
            int t = k == 1 ? 0xFFB83A5A : 0xFF2AA08E;
            float f = (lum + 40) / 150f;
            return Gfx.rgb((int) (((t >> 16) & 255) * f), (int) (((t >> 8) & 255) * f), (int) ((t & 255) * f));
        }
        return k == 1 ? (c & 0xFF000000) | b << 16 | r << 8 | g : (c & 0xFF000000) | g << 16 | b << 8 | r;
    }

    // ------------------------------------------------------------------ Super Saiyan (Mattia's special)
    /** space added above (and on both sides of) the golden frames for the big hair */
    static final int SSJ_TOP = 11, SSJ_SIDE = 7;
    /** the old hair in the golden look: a marker, taken away and replaced by the new hairdo */
    private static final int OLD_HAIR = 0xFFD8A424;
    static final int SSJ_EYES = 0xFF24B4A8;
    /**
     * Colours of the hairdo, as in the reference drawing: lemon yellow, olive and brown strands, dark brown at the back
     * of the neck, a reddish brown shadow where the fringe meets the forehead. '#' in the drawings = black lines.
     */
    private static final HashMap<Character, Integer> GOLD = pal('Y', 0xFFFBF15E, 'o', 0xFF886323, 'b', 0xFF644A1E,
            'd', 0xFF402709, 'm', 0xFF8A552E);
    /** in the hair drawings below, the column and row where the old head starts (its column 0 and row 0) */
    private static final int HX = 9, HY = 11;
    /**
     * Seen from the side (facing right), copied pixel by pixel from the reference: tall spikes on top leaning back, long
     * ones sweeping back, one pointing forward, the fringe down to the eyes, dark hair at the back down to the neck.
     */
    private static final String[] HAIR_SIDE = {
            ".....#.......#................",
            ".....#.......##....#..........",
            "....#Y#......#Y#..#Y#.........",
            "....#YY###...#YY#.#YY#........",
            "...#YYYYYY###oYY##YYo#........",
            "...#YYYYbYYYmbYYY#dYYo#.#.....",
            "...#YdYYYbbYYbYYYYoYYY#.#.....",
            "...#YdbYYYbbodYoYYoYoY##o#....",
            "#..#bdYbYYYoooYoYYoYoYddo#....",
            "##.#bdYYbbYYYoYoYYoYoYdbo#....",
            "#Y##bdYYYYbbYoYoYYoooYboo#....",
            "#YYdddYbYYYYooooYYmbbbboo##...",
            "#YYYbddYbYYYYoddYodYYYdddbo#..",
            "#YYbYbdbYbbbbdYYobYoooYYdooo##",
            ".#YYbYbbbYbddYYYYdYooYbYY####.",
            "..#YYbYYbbdYdmYYomoboYYbYo#...",
            ".#Y#YYbbbdYYdmYYommm###YYY#...",
            ".###dddbbdYYbbY#.mmm.##.#Y#...",
            ".#bbbbddddYYmm#...........#...",
            "..#bbbbbbdYdm.................",
            "...##ddddddd#.................",
            ".....#dbb#Yb#.................",
            "....#bbbb#bbb.................",
    };
    /** From the front: the same hairdo opened on both sides, the fringe over the forehead, locks beside the face. */
    private static final String[] HAIR_FRONT = {
            ".....#.........#..........#.....",
            ".....#.........##.........#.....",
            "....#Y#........#Y#.......#Y#....",
            "....#YY###....#YYY#....###YY#...",
            "...#YYYYYY###oYYYYo###YYYYYY#...",
            "...#YYYYbYYYmbYYoYbmYYYbYYYY#...",
            "...#YdYYYbbYYbYYoYbYYbbYYYdY#...",
            "...#YdbYYYbbodYooYdobbYYYbdY#...",
            "#..#bdYbYYYoooYooYoooYYYbYdb#..#",
            "##.#bdYYbbYYYoYooYoYYYbbYYdb#.##",
            "#Y##bdYYYYbbYoYooYoYbbYYYYdb##Y#",
            "#YYdddYbYYYYooooooooYYYYbYdddYY#",
            "#YYYbddYbYYYYoddddoYYYYbYddbYYY#",
            "#YYbYbdbYbbbbdYYYYdbbbbYbdbYbYY#",
            ".#YYbYbbbYbddYYYYYYddbYbbbYbYY#.",
            "..#YYbYYbdYYbYYoYYbYYdbbYYbYY#..",
            ".#Y#YYbbddYYmYYmmYYmYYdbbbYY#Y#.",
            ".###dddbbdYY.mYm.mY.mYdbbddd###.",
            ".#bbbbddddY..........Ydddbbbb#..",
            "..#bbbbbddY..........Ydbbbbb#...",
            "...##ddddd............ddddd##...",
            ".....#dbbd............dbbd#.....",
            "....#bbbbd............dbbbb#....",
    };
    /** From behind: the same outline, all hair, dark at the bottom down to the neck. */
    private static final String[] HAIR_BACK = {
            ".....#.........#..........#.....",
            ".....#.........##.........#.....",
            "....#Y#........#Y#.......#Y#....",
            "....#YY###....#YYY#....###YY#...",
            "...#YYYYYY###oYYYYo###YYYYYY#...",
            "...#YYYYbYYYobYYoYboYYYbYYYY#...",
            "...#YdYYYbbYYbYYoYbYYbbYYYdY#...",
            "...#YdbYYYbbodYooYdobbYYYbdY#...",
            "#..#bdYbYYYoooYooYoooYYYbYdb#..#",
            "##.#bdYYbbYYYoYooYoYYYbbYYdb#.##",
            "#Y##bdYYYYbbYoYooYoYbbYYYYdb##Y#",
            "#YYdddYbYYYYooooooooYYYYbYdddYY#",
            "#YYYbddYbYYYYoddddoYYYYbYddbYYY#",
            "#YYbYbdbYbbbbdYYYYdbbbbYbdbYbYY#",
            ".#YYbYbbbYbddYYYYYYddbYbbbYbYY#.",
            "..#YYbYYbdYYbYYoYYbYYdbbYYbYY#..",
            ".#Y#YYbbdYYoYYooYYoYYdbbbbYY#Y#.",
            ".###dddbdYYbbYobbYobYdbbddd###..",
            ".#bbbbdddYbbdbbdbbdbbYddbbbb#...",
            "..#bbbbbdbbddbbdbbddbbdbbbb#....",
            "...##ddddbdddbddbdddbdddd##.....",
            ".....#dbbddbddddddbddbbd#.......",
            "....#bbbbdddbddbbddbdbbbb#......",
    };
    /** The small face for the HUD (head column 0 = column 2, head row 0 = row 3). */
    private static final String[] HAIR_ICON = {
            "...#....#....#....",
            "..#Y#..#Y#..#Y#...",
            ".#YYY##YYY##YYY#..",
            "#YYYoYYYbYYYoYYYY#",
            "#YoYYYbYYYoYYYbYY#",
            "#YYbYoYYbYYoYbYYo#",
            ".#oYYbYoYYbYoYYb#.",
            ".#dYoYYbYYoYYbYd#.",
            ".#dYYmYYmmYYmYYd#.",
            ".#dYY.mYm.mY.mYd#.",
            "..dY..........Yd..",
            "..d............d..",
            "..d............d..",
    };
    /** how far the golden HUD face sticks out to the left and above the usual one (the face itself stays put) */
    static final int SSJ_ICON_DX = 2, SSJ_ICON_DY = 3;

    private static boolean isHair(int c) {
        return c == 0xFF2B1A12 || c == 0xFF573829 || c == 0xFF1C110B;
    }

    /** Mattia's look with the old hair marked (to be replaced by the new hairdo) and green-blue eyes. */
    static Look superSaiyanLook(Look l) {
        Look a = new Look();
        a.skin = l.skin;
        a.skinSh = l.skinSh;
        a.shoe = l.shoe;
        a.sole = l.sole;
        a.outline = l.outline;
        a.trim = l.trim;
        a.style = l.style;
        a.jacket = l.jacket;
        a.jacketSh = l.jacketSh;
        a.jacketLt = l.jacketLt;
        a.yoke = l.yoke;
        a.yokeSh = l.yokeSh;
        a.pants = l.pants;
        a.pantsSh = l.pantsSh;
        a.headSide = goldHead(l.headSide);
        a.headFront = goldHead(l.headFront);
        a.headBack = goldHead(l.headBack);
        return a;
    }

    private static Sprite goldHead(Sprite h) {
        Sprite o = new Sprite(h.w, h.h);
        for (int y = 0; y < h.h; y++)
            for (int x = 0; x < h.w; x++) {
                int c = h.get(x, y);
                if (isHair(c)) c = OLD_HAIR;
                else if (c == 0xFF2A170E) c = SSJ_EYES;
                o.set(x, y, c);
            }
        return o;
    }

    /**
     * Take the old hair away from {@code o} and draw the hairdo {@code grid} with its top left corner at (ox, oy);
     * {@code headRow} = the row of the drawing where the head starts. Down to the eyebrows the hair covers everything
     * (the fringe on the forehead); lower down it fills only the empty space, so the face, the ears and the arms stay in
     * front of the hair at the back. Then one outline around everything, and the black lines of the drawing.
     */
    private static Sprite hairdo(Sprite o, String[] grid, int ox, int oy, int headRow, int outline) {
        for (int y = 0; y < o.h; y++)
            for (int x = 0; x < o.w; x++) if (o.get(x, y) == OLD_HAIR) o.set(x, y, 0);
        boolean[] line = new boolean[o.w * o.h];
        for (int gy = 0; gy < grid.length; gy++)
            for (int gx = 0; gx < grid[gy].length(); gx++) {
                char ch = grid[gy].charAt(gx);
                int X = ox + gx, Y = oy + gy;
                if (ch == '.' || X < 0 || Y < 0 || X >= o.w || Y >= o.h) continue;
                if (gy - headRow >= 7 && o.get(X, Y) != 0) continue;
                if (ch == '#') {
                    o.set(X, Y, 0);
                    line[Y * o.w + X] = true;
                } else o.set(X, Y, GOLD.get(ch));
            }
        Sprite r = o.outlined(outline);
        for (int y = 0; y < o.h; y++)
            for (int x = 0; x < o.w; x++) if (line[y * o.w + x]) r.set(x + 1, y + 1, outline);
        return r;
    }

    /**
     * Mattia's transformation: a frame of the golden look (without its outline) on a bigger canvas with the new hairdo
     * in place of the old hair. {@code front}: seen from the front; {@code back}: from behind.
     */
    static Sprite superSaiyan(Sprite raw, boolean front, boolean back, int outline) {
        int W = raw.w + SSJ_SIDE * 2, H = raw.h + SSJ_TOP;
        Sprite o = new Sprite(W, H);
        int hx = Integer.MAX_VALUE, hy = Integer.MAX_VALUE;
        for (int y = 0; y < raw.h; y++)
            for (int x = 0; x < raw.w; x++) {
                int c = raw.get(x, y);
                if (c == OLD_HAIR) {
                    hx = Math.min(hx, x);
                    hy = Math.min(hy, y);
                }
                o.set(x + SSJ_SIDE, y + SSJ_TOP, c);
            }
        if (hx == Integer.MAX_VALUE) return o.outlined(outline);
        String[] grid = back ? HAIR_BACK : front ? HAIR_FRONT : HAIR_SIDE;
        return hairdo(o, grid, hx + SSJ_SIDE - HX, hy + SSJ_TOP - HY, HY, outline);
    }

    /** The small face for the HUD, with a smaller version of the hairdo. */
    static Sprite superSaiyanIcon(Look l) {
        Sprite h = goldHead(l.headFront);
        Sprite o = new Sprite(h.w + SSJ_ICON_DX * 2, h.h + SSJ_ICON_DY);
        for (int y = 0; y < h.h; y++)
            for (int x = 0; x < h.w; x++) o.set(x + SSJ_ICON_DX, y + SSJ_ICON_DY, h.get(x, y));
        return hairdo(o, HAIR_ICON, 0, 0, SSJ_ICON_DY, l.outline);
    }

    /** Flames of the aura: frames of a tall fire around the hero, white in the middle, orange at the edges. */
    static Sprite[] aura(int w, int h, int frames) {
        Sprite[] out = new Sprite[frames];
        for (int f = 0; f < frames; f++) {
            boolean[] m = new boolean[w * h];
            for (int x = 0; x < w; x++) {
                float dx = (x - w / 2f + 0.5f) / (w / 2f - 2);
                if (Math.abs(dx) >= 1) continue;
                float dome = (float) Math.sqrt(1 - dx * dx);
                float bodyTop = h - 5 - h * 0.5f * dome;
                int period = 7;
                float ph = ((x + f * 2 + (Math.abs(dx) < 0.5f ? 0 : f)) % period) / (float) period;
                float tri = 1 - Math.abs(2 * ph - 1);
                int tooth = (x + f * 2) / period;
                float jitter = 0.55f + 0.45f * Theme.rnd(tooth, f, 77);
                float amp = (7 + 16 * (1 - dx * dx)) * jitter;
                int top = (int) (bodyTop - tri * amp);
                int bottom = h - 3 - (int) (5 * dx * dx);
                for (int y = Math.max(0, top); y <= bottom && y < h; y++) m[y * w + x] = true;
            }
            // distance from the edge (to colour the layers of fire)
            int[] d = new int[w * h];
            for (int i = 0; i < w * h; i++) d[i] = m[i] ? 99 : 0;
            for (int pass = 0; pass < 2; pass++)
                for (int k = 0; k < w * h; k++) {
                    int i = pass == 0 ? k : w * h - 1 - k, x = i % w, y = i / w;
                    if (d[i] == 0) continue;
                    int best = d[i];
                    int[][] nb = pass == 0 ? new int[][]{{-1, 0}, {0, -1}} : new int[][]{{1, 0}, {0, 1}};
                    for (int[] n : nb) {
                        int xx = x + n[0], yy = y + n[1];
                        int v = xx < 0 || yy < 0 || xx >= w || yy >= h ? 0 : d[yy * w + xx];
                        best = Math.min(best, v + 1);
                    }
                    d[i] = best;
                }
            Sprite s = new Sprite(w, h);
            for (int i = 0; i < w * h; i++) {
                if (!m[i]) continue;
                int x = i % w, y = i / w, k = d[i];
                float cx = (x - w / 2f) / (w / 2f), cy = (y - (h - 14)) / (h * 0.45f);
                boolean core = cx * cx + cy * cy < 0.18f;
                int c, a;
                if (k <= 1) { c = 0xFFFF7A0A; a = 235; }
                else if (k <= 3) { c = 0xFFFFB21A; a = 225; }
                else if (k <= 6) { c = 0xFFFFE04A; a = 230; }
                else { c = core ? 0xFFFFFFFF : 0xFFFFF8DC; a = core ? 245 : 235; }
                s.set(x, y, (a << 24) | (c & 0xFFFFFF));
            }
            out[f] = s;
        }
        return out;
    }

    public static Sprite[] frames(Look l) {
        Sprite[] f = framesRaw(l);
        for (int i = 0; i < FRAMES; i++) f[i] = f[i].outlined(l.outline);
        return f;
    }

    /** The frames before the outline is drawn around them. */
    static Sprite[] framesRaw(Look l) {
        Sprite[] f = new Sprite[FRAMES];
        f[IDLE0] = side(l, 0, 0, 1, 0, -1, 0, 8, -8, 0);
        f[IDLE1] = side(l, 1, 0, 1, 0, -1, 0, 8, -8, 0);
        f[WALK0] = side(l, 0, 0, 3, 0, -3, 0, -35, 35, 0);
        f[WALK0 + 1] = side(l, 1, 0, 0, 0, 0, 2, 0, 0, 0);
        f[WALK0 + 2] = side(l, 0, 0, -3, 0, 3, 0, 35, -35, 0);
        f[WALK0 + 3] = side(l, 1, 0, 0, 2, 0, 0, 0, 0, 0);
        f[RUN0] = side(l, 0, 1, 4, 1, -4, 0, -60, 75, 0);
        f[RUN0 + 1] = side(l, 1, 1, 1, 0, -1, 3, 10, -10, 0);
        f[RUN0 + 2] = side(l, 0, 1, -4, 0, 4, 1, 75, -60, 0);
        f[RUN0 + 3] = side(l, 1, 1, -1, 3, 1, 0, -10, 10, 0);
        f[JUMP] = side(l, 0, 0, 2, 3, -2, 1, 150, -130, 0);
        f[FALL] = side(l, 0, 0, 1, 1, -2, 0, 115, -100, 0);
        f[SKID] = side(l, 0, -1, 4, 0, 1, 0, -40, -70, 0);
        f[WALL] = side(l, 0, 0, 2, 3, -1, 0, 95, 60, 0);
        switch (l.style) {
            case 0: // punch
                f[ACT0] = side(l, 0, 0, 2, 0, -3, 0, -70, 30, 1);
                f[ACT1] = side(l, 0, 1, 4, 0, -4, 0, 90, -40, 1);
                break;
            case 1: // pistol
                f[ACT0] = side(l, 0, 0, 2, 0, -2, 0, 90, 40, 2);
                f[ACT1] = side(l, 0, -1, 2, 0, -2, 0, 100, 40, 2);
                break;
            case 2: // coin throw: wind up behind the head, then release forward
                f[ACT0] = side(l, 0, -1, 2, 0, -3, 0, -150, 40, 3);
                f[ACT1] = side(l, 0, 1, 4, 0, -3, 0, 110, -40, 0);
                break;
            case 3: // bat: both hands up behind, then swung forward (bat drawn by the player)
                f[ACT0] = side(l, 0, -1, 2, 0, -3, 0, -140, -120, 0);
                f[ACT1] = side(l, 0, 1, 4, 0, -4, 0, 80, 70, 0);
                break;
            case 5: // tail whip: leaning in with the arms back, then the tail lashes forward (drawn by the player)
                f[ACT0] = side(l, 1, 0, 3, 0, -3, 0, -60, -45, 0);
                f[ACT1] = side(l, 0, 1, 4, 0, -4, 1, 35, -70, 0);
                break;
            default: // kick: leg back, then high kick forward
                f[ACT0] = side(l, 0, 0, -4, 3, 1, 0, 50, -50, 0);
                f[ACT1] = side(l, 0, -1, 7, 6, -1, 0, -60, 80, 0);
                break;
        }
        f[HURT] = side(l, 0, -1, 2, 2, -2, 1, 160, -160, 0);
        f[FRONT] = front(l, false, 15, 15, 0, false);
        f[BACK] = front(l, true, 15, 15, 0, false);
        f[VICTORY] = front(l, false, 165, 165, 0, false);
        f[DEAD] = front(l, false, 140, 140, 1, true);
        f[TUCK] = side(l, 1, 0, 3, 4, 0, 4, 110, 70, 0);
        f[CROUCH] = side(l, 3, 0, 3, 0, -2, 0, 40, -20, 0);
        return f;
    }

    /** Small head icon for HUD / map (front head with outline). */
    public static Sprite icon(Look l) {
        return l.headFront.outlined(l.outline);
    }
}
