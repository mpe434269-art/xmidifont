package net.duceng.xmidi.stylecreator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.duceng.xmidi.stylecreator.StyleProject.Note;

/** Turno 2: operaciones sobre notas. Java puro, sin Android. Nunca modifica las listas de entrada. */
public final class NoteTools {
    private NoteTools() {}

    public static Note copy(Note n) { return new Note(n.tick, n.dur, n.key, n.vel); }

    public static List<Note> copyAll(List<Note> in) {
        List<Note> out = new ArrayList<>();
        for (Note n : in) out.add(copy(n));
        return out;
    }

    /** Ordena, recorta al patron y evita que dos notas de la misma tecla se solapen. */
    public static List<Note> clean(List<Note> in, int len) {
        List<Note> s = copyAll(in);
        Collections.sort(s, Comparator.comparingInt((Note n) -> n.tick).thenComparingInt(n -> n.key));
        List<Note> out = new ArrayList<>();
        Note[] last = new Note[128];
        for (Note n : s) {
            if (n.tick < 0 || n.tick >= len || n.key < 0 || n.key > 127) continue;
            n.dur = Math.max(1, Math.min(n.dur, len - n.tick));
            Note p = last[n.key];
            if (p != null && p.tick == n.tick) { p.dur = n.dur; p.vel = n.vel; continue; }
            if (p != null && p.tick + p.dur > n.tick) p.dur = n.tick - p.tick;
            last[n.key] = n;
            out.add(n);
        }
        return out;
    }

    /** Rejilla: 0 = sin cuantizar, 8 = 1/8, 12 = 1/8T, 16 = 1/16, 24 = 1/16T. */
    public static int gridTicks(int division, int resolution) {
        return division <= 0 ? 0 : Math.max(1, resolution * 4 / division);
    }

    /** Mueve el inicio de cada nota hacia la rejilla (strength 0..100). El final del bucle cuenta como el inicio. */
    public static List<Note> quantize(List<Note> in, int grid, int strength, int len) {
        List<Note> out = copyAll(in);
        if (grid > 0) {
            int s = Math.max(0, Math.min(100, strength));
            for (Note n : out) {
                int target = (n.tick + grid / 2) / grid * grid;
                int t = n.tick + Math.round((target - n.tick) * s / 100f);
                n.tick = t >= len ? 0 : t;
            }
        }
        return clean(out, len);
    }

    /** Quita todas las notas de una tecla ("Borrar instrumento" en bateria). */
    public static List<Note> removeKey(List<Note> in, int key) {
        List<Note> out = new ArrayList<>();
        for (Note n : in) if (n.key != key) out.add(copy(n));
        return out;
    }

    /** Caja de ritmos: si la casilla tiene notas de esa tecla las quita; si no, pone una. */
    public static List<Note> toggleStep(List<Note> in, int key, int step, int stepTicks, int vel, int len) {
        List<Note> out = new ArrayList<>();
        int from = step * stepTicks, to = from + stepTicks;
        boolean found = false;
        for (Note n : in) {
            if (n.key == key && n.tick >= from && n.tick < to) found = true;
            else out.add(copy(n));
        }
        if (!found) out.add(new Note(from, stepTicks, key, vel));
        return clean(out, len);
    }

    /** Nota segura con fuente CM7. Bateria: todas. Bajo y frases: Do Re Mi Sol La Si. Acordes y pad: Do Mi Sol Si. */
    public static boolean isSafe(int ch, int key) {
        if (ch == 8 || ch == 9) return true;
        int pc = key % 12;
        if (ch == 11 || ch == 12 || ch == 13) return pc == 0 || pc == 4 || pc == 7 || pc == 11;
        return pc == 0 || pc == 2 || pc == 4 || pc == 7 || pc == 9 || pc == 11;
    }

    /** Grabacion en bucle: recibe teclas con su tick y arma las notas. */
    public static final class Take {
        private final int len;
        private final Note[] open = new Note[128];
        private final List<Note> done = new ArrayList<>();

        public Take(int len) { this.len = Math.max(1, len); }

        public void on(int tick, int key, int vel) {
            if (key < 0 || key > 127) return;
            off(tick, key);
            open[key] = new Note(Math.floorMod(tick, len), 0, key, Math.max(1, Math.min(127, vel)));
        }

        public void off(int tick, int key) {
            if (key < 0 || key > 127 || open[key] == null) return;
            Note n = open[key];
            open[key] = null;
            int t = Math.floorMod(tick, len);
            n.dur = t > n.tick ? t - n.tick : len - n.tick; // si cruzo el final del bucle, llega hasta el final
            done.add(n);
        }

        public void finish(int tick) {
            for (int k = 0; k < 128; k++) off(tick, k);
        }

        public boolean isEmpty() { return done.isEmpty(); }

        /** Notas grabadas sumadas a las anteriores. */
        public List<Note> mergedWith(List<Note> base) {
            List<Note> all = copyAll(base);
            all.addAll(copyAll(done));
            return clean(all, len);
        }
    }
}
