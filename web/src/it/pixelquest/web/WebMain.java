package it.pixelquest.web;

import it.pixelquest.core.Game;
import it.pixelquest.core.Music;
import it.pixelquest.core.Save;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSByRef;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/**
 * Web version of Uniparty (iPhone / iPad Safari, any browser): the same game core as the Android app, compiled to
 * JavaScript with TeaVM. The page (web/index.html) does the browser work: canvas, touch and keyboard events, audio,
 * orientation; this class connects it to the game: 60 fixed ticks per second, the frame to draw, the sound to play,
 * the save in the browser's storage.
 */
public final class WebMain {
    private static Game g;
    private static final short[] pcm = new short[4096];
    private static double last = -1, acc;
    private static final boolean[] keys = new boolean[10];
    private static final double STEP = 1000.0 / 60.0;

    @JSFunctor
    public interface Touch extends JSObject {
        /** kind: 0 down, 1 move, 2 up, 3 cancel all; x, y in game pixels */
        void on(int kind, int id, float x, float y);
    }

    @JSFunctor
    public interface Key extends JSObject {
        /** k: 0 left, 1 right, 2 up, 3 down, 4 A, 5 B, 6 C, 7 S, 8 pause, 9 back */
        void on(int k, boolean down);
    }

    @JSFunctor
    public interface Frame extends JSObject {
        void on(double now);
    }

    @JSFunctor
    public interface Fill extends JSObject {
        /** render n samples (22050 Hz, mono) into the shared buffer */
        void on(int n);
    }

    @JSFunctor
    public interface Size extends JSObject {
        /** the page's size changed: kind 0 resize (w, h in CSS pixels), 1 the page went to the background */
        void on(int kind, int w, int h);
    }

    @JSBody(params = {"touch", "key", "frame", "fill", "size", "pcm"}, script =
            "window.UP = {touch: touch, key: key, frame: frame, fill: fill, size: size, pcm: pcm};"
                    + "if (window.UPready) window.UPready();")
    private static native void register(Touch touch, Key key, Frame frame, Fill fill, Size size, @JSByRef short[] pcm);

    @JSBody(params = {"px", "w", "h"}, script = "window.UPdraw(px, w, h);")
    private static native void draw(@JSByRef int[] px, int w, int h);

    @JSBody(params = {"k"}, script = "try { return window.localStorage.getItem('uniparty.' + k); } catch (e) { return null; }")
    private static native String storageGet(String k);

    @JSBody(params = {"k", "v"}, script = "try { window.localStorage.setItem('uniparty.' + k, v); } catch (e) {}")
    private static native void storagePut(String k, String v);

    @JSBody(script = "return Math.round(window.UParea ? window.UParea().w : window.innerWidth);")
    private static native int pageW();

    @JSBody(script = "return Math.round(window.UParea ? window.UParea().h : window.innerHeight);")
    private static native int pageH();

    public static void main(String[] args) {
        Music.threads = false; // no background threads in a browser: tracks are rendered when first needed
        g = new Game(498, 224, new Save.Storage() {
            public String get(String k) {
                return storageGet(k);
            }

            public void put(String k, String v) {
                storagePut(k, v);
            }
        });
        g.platform = new Game.Platform() {
            public void netLock(boolean on) {
            }
        };
        int pw = pageW(), ph = pageH();
        if (pw > 0 && ph > 0) g.resizePhysical(Math.max(pw, ph), Math.min(pw, ph));
        register(new Touch() {
            public void on(int kind, int id, float x, float y) {
                if (kind == 0) g.touch.down(id, x, y);
                else if (kind == 1) g.touch.move(id, x, y);
                else if (kind == 2) g.touch.up(id);
                else g.touch.cancelAll();
            }
        }, new Key() {
            public void on(int k, boolean down) {
                if (k == 9) {
                    if (down) g.onBack();
                    return;
                }
                if (k >= 0 && k < keys.length) keys[k] = down;
                applyKeys();
            }
        }, new Frame() {
            public void on(double now) {
                frame(now);
            }
        }, new Fill() {
            public void on(int n) {
                g.audio.render(pcm, Math.min(n, pcm.length));
            }
        }, new Size() {
            public void on(int kind, int w, int h) {
                if (kind == 0 && w > 0 && h > 0) g.resizePhysical(Math.max(w, h), Math.min(w, h));
                else if (kind == 1) {
                    g.onPauseApp();
                    for (int i = 0; i < keys.length; i++) keys[i] = false;
                    applyKeys();
                }
            }
        }, pcm);
    }

    private static void applyKeys() {
        g.input.keyAx = (keys[0] ? -1 : 0) + (keys[1] ? 1 : 0);
        g.input.keyAy = (keys[2] ? -1 : 0) + (keys[3] ? 1 : 0);
        g.input.keyA = keys[4];
        g.input.keyB = keys[5];
        g.input.keyC = keys[6];
        g.input.keyS = keys[7];
        g.input.keyPause = keys[8];
    }

    /** Called by the page on every display refresh (60 or 120 times a second): the game always ticks at 60. */
    private static void frame(double now) {
        if (last < 0) last = now;
        double dt = now - last;
        last = now;
        if (dt > 250) dt = STEP; // back from the background: don't fast-forward
        acc += dt;
        int steps = 0;
        while (acc >= STEP && steps < 4) {
            g.tick();
            acc -= STEP;
            steps++;
        }
        if (steps >= 4) acc = 0;
        if (steps > 0) {
            g.render();
            draw(g.gfx.px, g.W, g.H);
        }
    }
}
