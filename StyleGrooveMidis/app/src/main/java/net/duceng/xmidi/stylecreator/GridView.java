package net.duceng.xmidi.stylecreator;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

/**
 * Rejilla comun del piano roll y de la caja de ritmos. Columnas = pasos; filas = teclas. Se mueve con los
 * botones (compas, octava/sonidos) para que el dedo solo edite.
 */
final class GridView extends View {
    static final int DRAW = 0, ERASE = 1, SELECT = 2;

    interface Listener {
        /** Toque en una casilla (caja de ritmos). */
        void toggle(int key, int step);
        /** El piano roll cambio las notas. */
        void edited(List<StyleProject.Note> notes);
        void preview(int key);
    }

    private final Listener out;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    boolean stepMode;
    int mode = DRAW, channel = 11, stepTicks = 120, columns = 16, firstTick, len = 1920, bar = 1920, velocity = 100;
    int[] keys = {60};
    List<StyleProject.Note> notes = new ArrayList<>();
    final List<StyleProject.Note> selected = new ArrayList<>();
    int playTick = -1;

    private int downStep, downRow;
    private boolean moved;
    private StyleProject.Note hit;
    private List<StyleProject.Note> before;
    private int[][] origin;
    private boolean stretching;

    GridView(Context c, Listener out) { super(c); this.out = out; }

    private float left() { return getWidth() * 0.11f; }
    private float cellW() { return (getWidth() - left()) / columns; }
    private float cellH() { return (float) getHeight() / keys.length; }

    private StyleProject.Note noteAt(int key, int tick) {
        for (StyleProject.Note n : notes) if (n.key == key && tick + stepTicks > n.tick && tick < n.tick + n.dur) return n;
        return null;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int step = Math.max(0, Math.min(columns - 1, (int) ((e.getX() - left()) / cellW())));
        int row = Math.max(0, Math.min(keys.length - 1, (int) (e.getY() / cellH())));
        int tick = firstTick + step * stepTicks, key = keys[row];
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN) {
            getParent().requestDisallowInterceptTouchEvent(true);
            downStep = step; downRow = row; moved = false;
            if (e.getX() < left()) { out.preview(key); hit = null; downStep = -1; return true; }
            if (tick >= len) { downStep = -1; return true; }
            if (stepMode) { out.toggle(key, tick / stepTicks); return true; }
            before = NoteTools.copyAll(notes);
            hit = noteAt(key, tick);
            stretching = false;
            if (mode == ERASE) {
                if (hit != null) notes.remove(hit);
            } else if (mode == SELECT) {
                if (hit != null && !selected.contains(hit)) selected.add(hit);
                else if (hit != null) selected.remove(hit);
            } else if (hit == null) {
                hit = new StyleProject.Note(tick, stepTicks, key, velocity);
                notes.add(hit);
                stretching = true; // al arrastrar una nota nueva se alarga
                out.preview(key);
            } else {
                // arrastrar la mitad derecha alarga; la izquierda mueve
                stretching = hit.dur > stepTicks && tick >= hit.tick + hit.dur - stepTicks;
                out.preview(key);
            }
            if (hit != null) {
                List<StyleProject.Note> g = selected.contains(hit) ? selected : java.util.Collections.singletonList(hit);
                origin = new int[g.size()][];
                for (int i = 0; i < g.size(); i++) origin[i] = new int[]{g.get(i).tick, g.get(i).key};
            }
        } else if (a == MotionEvent.ACTION_MOVE && !stepMode && downStep >= 0 && mode != SELECT) {
            if (mode == ERASE) {
                StyleProject.Note n = noteAt(key, tick);
                if (n != null) notes.remove(n);
            } else if (hit != null && (step != downStep || row != downRow)) {
                moved = true;
                if (stretching) {
                    hit.dur = Math.max(stepTicks, Math.min(len - hit.tick, tick + stepTicks - hit.tick));
                } else {
                    List<StyleProject.Note> g = selected.contains(hit) ? selected : java.util.Collections.singletonList(hit);
                    int dt = (step - downStep) * stepTicks, dk = key - keys[downRow];
                    for (int i = 0; i < g.size() && i < origin.length; i++) {
                        g.get(i).tick = Math.max(0, Math.min(len - 1, origin[i][0] + dt));
                        g.get(i).key = Math.max(0, Math.min(127, origin[i][1] + dk));
                    }
                }
            }
        } else if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) && !stepMode && downStep >= 0) {
            if (mode != SELECT && !same(before, notes)) out.edited(NoteTools.copyAll(notes));
        }
        invalidate();
        return true;
    }

    private static boolean same(List<StyleProject.Note> a, List<StyleProject.Note> b) {
        if (a == null || a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            StyleProject.Note x = a.get(i), y = b.get(i);
            if (x.tick != y.tick || x.key != y.key || x.dur != y.dur || x.vel != y.vel) return false;
        }
        return true;
    }

    @Override protected void onDraw(Canvas cv) {
        float l = left(), cw = cellW(), ch = cellH(), w = getWidth(), h = getHeight();
        boolean drums = channel == 8 || channel == 9;
        p.setTextSize(Math.min(ch * 0.7f, w * 0.022f));
        for (int r = 0; r < keys.length; r++) {
            int k = keys[r];
            p.setColor(NoteTools.isSafe(channel, k) && !drums ? 0xFF1F2A1F : r % 2 == 0 ? 0xFF1C1C1C : 0xFF181818);
            cv.drawRect(0, r * ch, w, (r + 1) * ch - 1, p);
            p.setColor(0xFFBBBBBB);
            String[] nn = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};
            cv.drawText(drums ? PianoKeysView.drumName(k) : nn[k % 12] + (k / 12 - 2), 4, r * ch + ch * 0.7f, p);
        }
        for (int s = 0; s <= columns; s++) {
            int t = firstTick + s * stepTicks;
            p.setColor(t % bar == 0 ? 0xFF888888 : 0xFF333333);
            cv.drawRect(l + s * cw, 0, l + s * cw + (t % bar == 0 ? 3 : 1), h, p);
        }
        float end = l + (len - firstTick) * cw / stepTicks;
        if (end < w) { p.setColor(0xCC000000); cv.drawRect(end, 0, w, h, p); }
        for (StyleProject.Note n : notes) {
            for (int r = 0; r < keys.length; r++) {
                if (keys[r] != n.key) continue;
                float x0 = l + (n.tick - firstTick) * cw / stepTicks;
                float x1 = x0 + Math.max(6, (stepMode ? stepTicks : n.dur) * cw / stepTicks);
                if (x1 <= l || x0 >= w) continue;
                p.setColor(selected.contains(n) ? 0xFFFFEB3B : 0xFFE53935);
                p.setAlpha(80 + n.vel * 175 / 127);
                cv.drawRect(Math.max(l, x0 + 1), r * ch + 2, x1 - 1, (r + 1) * ch - 2, p);
                p.setAlpha(255);
            }
        }
        if (playTick >= firstTick && playTick < firstTick + columns * stepTicks) {
            float x = l + (playTick - firstTick) * cw / stepTicks;
            p.setColor(0xFFFFFFFF);
            cv.drawRect(x, 0, x + 2, h, p);
        }
    }
}
