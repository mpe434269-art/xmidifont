package net.duceng.xmidi.stylecreator;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.SparseIntArray;
import android.view.MotionEvent;
import android.view.View;

/** Piano multitactil de dos octavas, o 12 pads de bateria. */
final class PianoKeysView extends View {
    interface Listener { void on(int key, int vel); void off(int key); }

    static final int[] DRUM_KEYS = {36, 38, 37, 39, 42, 46, 44, 49, 51, 45, 48, 54};
    static final String[] DRUM_NAMES = {"Bombo", "Caja", "Aro", "Palmas", "Hat cerr.", "Hat abto.", "Hat pedal", "Crash", "Ride", "Tom bajo", "Tom alto", "Pandereta"};
    private static final int[] WHITE = {0, 2, 4, 5, 7, 9, 11};

    private final Listener out;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SparseIntArray down = new SparseIntArray();
    private boolean drums;
    private int base = 48, channel = 11;

    PianoKeysView(Context c, Listener out) { super(c); this.out = out; }

    void setup(int channel, int base) {
        releaseAll();
        this.channel = channel;
        this.drums = channel == 8 || channel == 9;
        this.base = base;
        invalidate();
    }

    static String drumName(int key) {
        for (int i = 0; i < DRUM_KEYS.length; i++) if (DRUM_KEYS[i] == key) return DRUM_NAMES[i];
        return "Nota " + key;
    }

    private int keyAt(float x, float y) {
        int w = getWidth(), h = getHeight();
        if (x < 0 || y < 0 || x >= w || y >= h) return -1;
        if (drums) return DRUM_KEYS[(int) (y * 2 / h) * 6 + (int) (x * 6 / w)];
        float ww = w / 14f;
        if (y < h * 0.6f) {
            int edge = Math.round(x / ww); // borde entre teclas blancas
            if (Math.abs(x - edge * ww) < ww * 0.32f && edge > 0 && edge < 14) {
                int left = edge - 1;
                int d = left % 7;
                if (d != 2 && d != 6) return base + left / 7 * 12 + WHITE[d] + 1;
            }
        }
        int i = (int) (x / ww);
        return base + i / 7 * 12 + WHITE[i % 7];
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked(), idx = e.getActionIndex();
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
            press(e.getPointerId(idx), keyAt(e.getX(idx), e.getY(idx)));
        } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_POINTER_UP) {
            release(e.getPointerId(idx));
        } else if (a == MotionEvent.ACTION_CANCEL) {
            releaseAll();
        } else if (a == MotionEvent.ACTION_MOVE && !drums) {
            for (int i = 0; i < e.getPointerCount(); i++) {
                int id = e.getPointerId(i), k = keyAt(e.getX(i), e.getY(i));
                if (down.get(id, -1) != k) { release(id); press(id, k); }
            }
        }
        invalidate();
        return true;
    }

    private void press(int id, int key) {
        if (key < 0) return;
        down.put(id, key);
        out.on(key, 100);
    }

    private void release(int id) {
        int k = down.get(id, -1);
        if (k < 0) return;
        down.delete(id);
        out.off(k);
    }

    void releaseAll() {
        while (down.size() > 0) release(down.keyAt(0));
    }

    private boolean isDown(int key) { return down.indexOfValue(key) >= 0; }

    @Override protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        p.setTextSize(h * 0.09f);
        p.setTextAlign(Paint.Align.CENTER);
        if (drums) {
            for (int i = 0; i < 12; i++) {
                float x = (i % 6) * w / 6, y = (i / 6) * h / 2;
                p.setColor(isDown(DRUM_KEYS[i]) ? 0xFFE53935 : 0xFF333333);
                cv.drawRect(x + 3, y + 3, x + w / 6 - 3, y + h / 2 - 3, p);
                p.setColor(0xFFEEEEEE);
                cv.drawText(DRUM_NAMES[i], x + w / 12, y + h / 4, p);
            }
            return;
        }
        float ww = w / 14f;
        for (int i = 0; i < 14; i++) {
            int key = base + i / 7 * 12 + WHITE[i % 7];
            p.setColor(isDown(key) ? 0xFFE53935 : NoteTools.isSafe(channel, key) ? 0xFFC8E6C9 : 0xFFEEEEEE);
            cv.drawRect(i * ww + 1, 0, (i + 1) * ww - 1, h, p);
            if (i % 7 == 0) { p.setColor(0xFF333333); cv.drawText("C" + (key / 12 - 2), i * ww + ww / 2, h - 8, p); }
        }
        for (int i = 0; i < 13; i++) {
            int d = i % 7;
            if (d == 2 || d == 6) continue;
            int key = base + i / 7 * 12 + WHITE[d] + 1;
            p.setColor(isDown(key) ? 0xFFE53935 : NoteTools.isSafe(channel, key) ? 0xFF2E7D32 : 0xFF111111);
            cv.drawRect((i + 1) * ww - ww * 0.32f, 0, (i + 1) * ww + ww * 0.32f, h * 0.6f, p);
        }
    }
}
