package it.pixelquest.core;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;

/**
 * Saves the state of a match and puts it back, for smooth Wi-Fi play.
 * <p>
 * When the friend's buttons for a frame are late, the game doesn't stop: it guesses them (the friend keeps doing what
 * they were doing), saving the last sure state first. When the real buttons arrive, the sure state is put back and
 * the frames are played again with them. Only the sure frames make sounds, change screens or touch the save.
 * <p>
 * The state is everything reachable from the match (fighters, entities, tiles, the CPUs and their random numbers):
 * {@link #save} records the fields of every such object and {@link #restore} writes them back into the same objects,
 * so all references stay valid. Things that never change during a match (sprites, the arena, the heroes, the game,
 * the network link) are shared, not saved.
 */
final class Rewind {
    /** true while frames are played on a guess: no music, no effects outside the match (save, screens) */
    static boolean predicting;
    /** true while frames already shown are played again: no sounds (each frame sounds once) */
    static boolean quiet;

    private static final int REF = 0, FINAL_REF = 1, INT = 2, FLOAT = 3, BOOL = 4, LONG = 5, DOUBLE = 6, BYTE = 7, SHORT = 8, CHAR = 9;
    private static final HashMap<Class<?>, Field[]> FIELDS = new HashMap<>();
    private static final HashMap<Class<?>, int[]> KINDS = new HashMap<>();
    private static final HashMap<Class<?>, Boolean> WALK = new HashMap<>();
    private static final String PKG = "it.pixelquest.core.";
    /** objects of the game that never change during a match, or are outside it */
    private static final Class<?>[] SHARED = {Game.class, Net.class, Net.Found.class, Net.Coop.class, Theme.class, Sprite.class, Hero.class,
            HeroArt.Look.class, LevelDef.class, Battle.Arena.class, Battle.Config.class, Audio.class, Save.class, TouchControls.class,
            BattleMenu.class, CoopMenu.class, Gfx.class};

    private Object[] objs = new Object[512];
    private int no;
    private long[] prim = new long[4096];
    private int np;
    private Object[] refs = new Object[4096];
    private int nr;
    private final IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
    private Object[] queue = new Object[512];
    private boolean saved;

    boolean saved() {
        return saved;
    }

    void clear() {
        saved = false;
        java.util.Arrays.fill(objs, 0, no, null);
        java.util.Arrays.fill(refs, 0, nr, null);
        no = np = nr = 0;
    }

    private static boolean walk(Class<?> c) {
        Boolean w = WALK.get(c);
        if (w != null) return w;
        boolean r;
        if (c == ArrayList.class) r = true;
        else if (c.isArray()) {
            Class<?> k = c.getComponentType();
            r = k.isPrimitive() || walk(k) || k == Object.class || k == Entity.class;
        } else if (!c.getName().startsWith(PKG)) r = false;
        else {
            r = true;
            for (Class<?> s : SHARED) if (s.isAssignableFrom(c)) r = false;
        }
        WALK.put(c, r);
        return r;
    }

    private static Field[] fields(Class<?> c) {
        Field[] fs = FIELDS.get(c);
        if (fs != null) return fs;
        ArrayList<Field> list = new ArrayList<>();
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass())
            for (Field f : k.getDeclaredFields()) {
                int m = f.getModifiers();
                if (Modifier.isStatic(m)) continue;
                Class<?> t = f.getType();
                if (Modifier.isFinal(m) && t.isPrimitive()) continue; // never changes
                f.setAccessible(true);
                list.add(f);
            }
        fs = list.toArray(new Field[0]);
        int[] kinds = new int[fs.length];
        for (int i = 0; i < fs.length; i++) {
            Class<?> t = fs[i].getType();
            if (!t.isPrimitive()) kinds[i] = Modifier.isFinal(fs[i].getModifiers()) ? FINAL_REF : REF;
            else if (t == int.class) kinds[i] = INT;
            else if (t == float.class) kinds[i] = FLOAT;
            else if (t == boolean.class) kinds[i] = BOOL;
            else if (t == long.class) kinds[i] = LONG;
            else if (t == double.class) kinds[i] = DOUBLE;
            else if (t == byte.class) kinds[i] = BYTE;
            else if (t == short.class) kinds[i] = SHORT;
            else kinds[i] = CHAR;
        }
        FIELDS.put(c, fs);
        KINDS.put(c, kinds);
        return fs;
    }

    private void prim(long v) {
        if (np == prim.length) prim = java.util.Arrays.copyOf(prim, np * 2);
        prim[np++] = v;
    }

    private void ref(Object v) {
        if (nr == refs.length) refs = java.util.Arrays.copyOf(refs, nr * 2);
        refs[nr++] = v;
    }

    /** Record the state of everything reachable from {@code root}. */
    void save(Object root) {
        clear();
        seen.clear();
        int head = 0, tail = 0;
        queue[tail++] = root;
        seen.put(root, Boolean.TRUE);
        try {
            while (head < tail) {
                Object o = queue[head];
                queue[head++] = null;
                if (no == objs.length) objs = java.util.Arrays.copyOf(objs, no * 2);
                objs[no++] = o;
                Class<?> c = o.getClass();
                Object[] next = null;
                int nn = 0;
                if (o instanceof ArrayList) {
                    Object[] items = ((ArrayList<?>) o).toArray();
                    ref(items);
                    next = items;
                    nn = items.length;
                } else if (c.isArray()) {
                    Class<?> k = c.getComponentType();
                    if (k == int.class) ref(((int[]) o).clone());
                    else if (k == byte.class) ref(((byte[]) o).clone());
                    else if (k == float.class) ref(((float[]) o).clone());
                    else if (k == boolean.class) ref(((boolean[]) o).clone());
                    else if (k == long.class) ref(((long[]) o).clone());
                    else if (k == short.class) ref(((short[]) o).clone());
                    else if (k == double.class) ref(((double[]) o).clone());
                    else if (k == char.class) ref(((char[]) o).clone());
                    else {
                        Object[] items = ((Object[]) o).clone();
                        ref(items);
                        next = items;
                        nn = items.length;
                    }
                } else {
                    Field[] fs = fields(c);
                    int[] kinds = KINDS.get(c);
                    for (int i = 0; i < fs.length; i++) {
                        Field f = fs[i];
                        switch (kinds[i]) {
                            case REF:
                            case FINAL_REF: {
                                Object v = f.get(o);
                                if (kinds[i] == REF) ref(v);
                                if (v != null && !seen.containsKey(v) && walk(v.getClass())) {
                                    seen.put(v, Boolean.TRUE);
                                    if (tail == queue.length) queue = java.util.Arrays.copyOf(queue, tail * 2);
                                    queue[tail++] = v;
                                }
                                break;
                            }
                            case INT: prim(f.getInt(o)); break;
                            case FLOAT: prim(Float.floatToRawIntBits(f.getFloat(o))); break;
                            case BOOL: prim(f.getBoolean(o) ? 1 : 0); break;
                            case LONG: prim(f.getLong(o)); break;
                            case DOUBLE: prim(Double.doubleToRawLongBits(f.getDouble(o))); break;
                            case BYTE: prim(f.getByte(o)); break;
                            case SHORT: prim(f.getShort(o)); break;
                            default: prim(f.getChar(o)); break;
                        }
                    }
                }
                for (int i = 0; i < nn; i++) {
                    Object v = next[i];
                    if (v != null && !seen.containsKey(v) && walk(v.getClass())) {
                        seen.put(v, Boolean.TRUE);
                        if (tail == queue.length) queue = java.util.Arrays.copyOf(queue, tail * 2);
                        queue[tail++] = v;
                    }
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        } finally {
            seen.clear();
        }
        saved = true;
    }

    /** Put the recorded state back into the same objects. */
    @SuppressWarnings("unchecked")
    void restore() {
        if (!saved) return;
        int ip = 0, ir = 0;
        try {
            for (int j = 0; j < no; j++) {
                Object o = objs[j];
                Class<?> c = o.getClass();
                if (o instanceof ArrayList) {
                    ArrayList<Object> l = (ArrayList<Object>) o;
                    Object[] items = (Object[]) refs[ir++];
                    l.clear();
                    for (Object it : items) l.add(it);
                } else if (c.isArray()) {
                    Object copy = refs[ir++];
                    System.arraycopy(copy, 0, o, 0, java.lang.reflect.Array.getLength(copy));
                } else {
                    Field[] fs = FIELDS.get(c);
                    int[] kinds = KINDS.get(c);
                    for (int i = 0; i < fs.length; i++) {
                        Field f = fs[i];
                        switch (kinds[i]) {
                            case REF: f.set(o, refs[ir++]); break;
                            case FINAL_REF: break;
                            case INT: f.setInt(o, (int) prim[ip++]); break;
                            case FLOAT: f.setFloat(o, Float.intBitsToFloat((int) prim[ip++])); break;
                            case BOOL: f.setBoolean(o, prim[ip++] != 0); break;
                            case LONG: f.setLong(o, prim[ip++]); break;
                            case DOUBLE: f.setDouble(o, Double.longBitsToDouble(prim[ip++])); break;
                            case BYTE: f.setByte(o, (byte) prim[ip++]); break;
                            case SHORT: f.setShort(o, (short) prim[ip++]); break;
                            default: f.setChar(o, (char) prim[ip++]); break;
                        }
                    }
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
