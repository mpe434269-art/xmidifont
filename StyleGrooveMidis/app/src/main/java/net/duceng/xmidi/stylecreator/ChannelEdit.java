package net.duceng.xmidi.stylecreator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.duceng.xmidi.stylecreator.StyleProject.Note;

/**
 * Turno 4: Channel Edit (Groove, Dynamics, Velocity, Bar Copy, Bar Clear, Remove Event). Java puro, sin Android.
 * Todas las funciones devuelven listas nuevas y no modifican la de entrada, asi la pantalla puede dar vista previa
 * y solo aplicar al confirmar. Los ticks dependen de la resolucion (res = ticks por negra) del estilo.
 */
public final class ChannelEdit {
    private ChannelEdit() {}

    // ---------- Groove: Original Beat y Beat Converter ----------
    /** Pasos por negra de cada tipo de pulso: 8 beat = 2, 12 beat = 3, 16 beat = 4. */
    public static int stepsPerBeat(int beat) {
        switch (beat) {
            case 8: return 2;
            case 12: return 3;
            case 16: return 4;
            default: throw new IllegalArgumentException("beat debe ser 8, 12 o 16");
        }
    }

    /** Adivina el pulso original: el que deja mas notas sobre su rejilla (en empate gana el mas simple). */
    public static int detectBeat(List<Note> in, int res) {
        int best = 8, bestHits = -1;
        for (int beat : new int[] {8, 16, 12}) {
            int step = Math.max(1, res / stepsPerBeat(beat));
            int tol = Math.max(1, step / 8);
            int hits = 0;
            for (Note n : in) {
                int r = n.tick % step;
                if (r <= tol || step - r <= tol) hits++;
            }
            if (hits > bestHits) { bestHits = hits; best = beat; }
        }
        return best;
    }

    /**
     * Cambia el pulso: dentro de cada negra, la posicion se reescala (8 -> 12 manda las dos corcheas a 0 y 1/3 de negra...).
     * Las notas que estaban sobre la rejilla vieja quedan sobre la nueva; las que no, conservan su desvio relativo.
     */
    public static List<Note> beatConvert(List<Note> in, int fromBeat, int toBeat, int res, int len) {
        int from = stepsPerBeat(fromBeat), to = stepsPerBeat(toBeat);
        List<Note> out = NoteTools.copyAll(in);
        if (from == to) return NoteTools.clean(out, len);
        int oldStep = Math.max(1, res / from), newStep = Math.max(1, res / to);
        int tol = Math.max(1, oldStep / 8);
        for (Note n : out) {
            int beatStart = n.tick / res * res;
            int inBeat = n.tick - beatStart;
            int idx = Math.round((float) inBeat / oldStep);
            boolean onGrid = Math.abs(inBeat - idx * oldStep) <= tol;
            int target;
            if (onGrid) {
                int newIdx = Math.round(idx * (float) to / from);
                if (newIdx >= to) newIdx = to - 1;
                target = beatStart + newIdx * newStep;
            } else {
                target = beatStart + Math.round(inBeat * (float) newStep / oldStep);
            }
            int end = n.tick + n.dur;
            int endBeatStart = end / res * res;
            int endIn = end - endBeatStart;
            int newEnd = onGrid ? endBeatStart + Math.round(endIn * (float) newStep / oldStep) : end;
            n.tick = Math.max(0, target);
            n.dur = Math.max(1, newEnd - n.tick);
        }
        return NoteTools.clean(out, len);
    }

    // ---------- Groove: Swing A-E ----------
    public static final String[] SWING_NAMES = {"A", "B", "C", "D", "E"};
    /** Cuanto se retrasa la segunda corchea de cada negra, como fraccion de media negra. D = tresillo (1/3). */
    private static final float[] SWING_AMOUNT = {0.10f, 0.18f, 0.26f, 0.3333f, 0.42f};

    public static List<Note> swing(List<Note> in, int type, int res, int len) {
        type = Math.max(0, Math.min(4, type));
        List<Note> out = NoteTools.copyAll(in);
        int half = Math.max(1, res / 2);
        int tol = Math.max(1, res / 8);
        int shift = Math.round(half * SWING_AMOUNT[type]);
        for (Note n : out) {
            int inBeat = n.tick % res;
            if (Math.abs(inBeat - half) <= tol) n.tick += shift + (half - inBeat);
        }
        return NoteTools.clean(out, len);
    }

    // ---------- Groove: plantillas Fine (Push / Heavy) ----------
    public static final int FINE_PUSH = 0, FINE_HEAVY = 1;

    /** Push adelanta las notas, Heavy las atrasa. level 1..5, cada nivel = 1/48 de negra. Las notas del tiempo 1 no se mueven. */
    public static List<Note> fine(List<Note> in, int type, int level, int res, int barTicks, int len) {
        int amount = Math.max(1, Math.min(5, level)) * Math.max(1, res / 48);
        int sign = type == FINE_PUSH ? -1 : 1;
        List<Note> out = NoteTools.copyAll(in);
        for (Note n : out) {
            if (n.tick % barTicks == 0) continue;
            n.tick = Math.max(0, n.tick + sign * amount);
        }
        return NoteTools.clean(out, len);
    }

    // ---------- Dynamics ----------
    public static final int ACCENT_BEAT = 0, ACCENT_BACKBEAT = 1, ACCENT_OFFBEAT = 2, ACCENT_DOWNBEAT = 3;
    public static final String[] ACCENT_NAMES = {"Tiempos fuertes (1 y 3)", "Contratiempos (2 y 4)", "Corcheas de fuera", "Solo el 1"};

    /** Sube la velocidad en los puntos del acento y baja un poco el resto. strength 0..100. */
    public static List<Note> accent(List<Note> in, int type, int strength, int res, int barTicks, int num) {
        int s = Math.max(0, Math.min(100, strength));
        List<Note> out = NoteTools.copyAll(in);
        int tol = Math.max(1, res / 8);
        for (Note n : out) {
            int inBar = n.tick % barTicks;
            int beat = Math.round((float) inBar / res);
            boolean on = Math.abs(inBar - beat * res) <= tol;
            boolean hit;
            switch (type) {
                case ACCENT_BEAT: hit = on && beat % 2 == 0; break;
                case ACCENT_BACKBEAT: hit = on && beat % 2 == 1; break;
                case ACCENT_OFFBEAT: hit = Math.abs((inBar % res) - res / 2) <= tol; break;
                default: hit = inBar <= tol; break;
            }
            int delta = hit ? s * 40 / 100 : -(s * 15 / 100);
            n.vel = clampVel(n.vel + delta);
        }
        return out;
    }

    /** Expandir (percent > 100) o comprimir (< 100) la distancia de cada velocidad respecto de 64. */
    public static List<Note> expandCompress(List<Note> in, int percent) {
        int p = Math.max(0, Math.min(300, percent));
        List<Note> out = NoteTools.copyAll(in);
        for (Note n : out) n.vel = clampVel(64 + Math.round((n.vel - 64) * p / 100f));
        return out;
    }

    /** Subir o bajar todas las velocidades (delta -100..100). */
    public static List<Note> boostCut(List<Note> in, int delta) {
        List<Note> out = NoteTools.copyAll(in);
        for (Note n : out) n.vel = clampVel(n.vel + delta);
        return out;
    }

    // ---------- Velocity ----------
    /** Velocidad de todas las notas de la tecla key (o de todas si key < 0) dentro de [fromTick, toTick). mode 0 = fijar, 1 = sumar, 2 = porcentaje. */
    public static List<Note> velocity(List<Note> in, int mode, int value, int key, int fromTick, int toTick) {
        List<Note> out = NoteTools.copyAll(in);
        for (Note n : out) {
            if ((key >= 0 && n.key != key) || n.tick < fromTick || n.tick >= toTick) continue;
            if (mode == 0) n.vel = clampVel(value);
            else if (mode == 1) n.vel = clampVel(n.vel + value);
            else n.vel = clampVel(Math.round(n.vel * value / 100f));
        }
        return out;
    }

    /** Variacion al azar de la velocidad (+-amount) para que suene menos mecanico. Con la misma semilla da lo mismo. */
    public static List<Note> humanize(List<Note> in, int amount, long seed) {
        Random r = new Random(seed);
        List<Note> out = NoteTools.copyAll(in);
        for (Note n : out) n.vel = clampVel(n.vel + r.nextInt(2 * Math.max(0, amount) + 1) - Math.max(0, amount));
        return out;
    }

    static int clampVel(int v) { return Math.max(1, Math.min(127, v)); }

    // ---------- Bar Copy / Bar Clear / Remove Event ----------
    /** Copia el compas from (0 = primero) sobre el compas to, reemplazando lo que hubiera. */
    public static List<Note> barCopy(List<Note> in, int from, int to, int barTicks, int len) {
        List<Note> out = new ArrayList<>();
        int a = to * barTicks, b = a + barTicks;
        for (Note n : in) if (n.tick < a || n.tick >= b) out.add(NoteTools.copy(n));
        int fa = from * barTicks, fb = fa + barTicks;
        for (Note n : in) {
            if (n.tick >= fa && n.tick < fb) {
                Note c = NoteTools.copy(n);
                c.tick = n.tick - fa + a;
                out.add(c);
            }
        }
        return NoteTools.clean(out, len);
    }

    /** Copia un compas sobre un rango de compases (to1..to2, ambos incluidos). */
    public static List<Note> barCopyRange(List<Note> in, int from, int to1, int to2, int barTicks, int len) {
        List<Note> cur = in;
        for (int b = to1; b <= to2; b++) if (b != from) cur = barCopy(cur, from, b, barTicks, len);
        return cur;
    }

    /** Borra los compases from..to (ambos incluidos, 0 = primero). */
    public static List<Note> barClear(List<Note> in, int from, int to, int barTicks) {
        List<Note> out = new ArrayList<>();
        int a = from * barTicks, b = (to + 1) * barTicks;
        for (Note n : in) if (n.tick < a || n.tick >= b) out.add(NoteTools.copy(n));
        return out;
    }

    /** Quita todas las notas de una tecla (por ejemplo un sonido de bateria) en un rango de compases. */
    public static List<Note> removeEvent(List<Note> in, int key, int fromBar, int toBar, int barTicks) {
        List<Note> out = new ArrayList<>();
        int a = fromBar * barTicks, b = (toBar + 1) * barTicks;
        for (Note n : in) if (!(n.key == key && n.tick >= a && n.tick < b)) out.add(NoteTools.copy(n));
        return out;
    }
}
