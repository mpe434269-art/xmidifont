package net.duceng.xmidi.stylecreator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.duceng.xmidi.stylecreator.StyleProject.Note;

/**
 * Turno 4: Drum Setup. Dos cosas distintas:
 *  1) Cambios sobre las notas (cambiar instrumento = pasar las notas de una tecla a otra; volumen = escalar velocidad).
 *     Se oyen en cualquier lugar, tambien en la vista previa de la app.
 *  2) Parametros por sonido de bateria XG (paneo, tono, filtro, reverb, chorus) como sysex "F0 43 10 4C 30 nn pp dd F7"
 *     dentro de SInt. Los lee un teclado Yamaha; el motor de la app NO los aplica (solo hay un kit y un nivel por canal).
 */
public final class DrumSetup {
    private DrumSetup() {}

    public static final int P_PITCH = 0, P_LEVEL = 2, P_PAN = 4, P_REVERB = 5, P_CHORUS = 6, P_VARIATION = 7, P_CUTOFF = 11, P_RESONANCE = 12;

    /** Pasa todas las notas de una tecla a otra (si la nueva ya tenia notas en el mismo tick, gana la que ya estaba). */
    public static List<Note> changeInstrument(List<Note> in, int fromKey, int toKey, int len) {
        List<Note> out = NoteTools.copyAll(in);
        if (fromKey == toKey) return out;
        List<Note> keep = new ArrayList<>();
        List<Note> moved = new ArrayList<>();
        for (Note n : out) { if (n.key == fromKey) { n.key = toKey; moved.add(n); } else keep.add(n); }
        for (Note m : moved) {
            boolean clash = false;
            for (Note k : keep) if (k.key == toKey && k.tick == m.tick) { clash = true; break; }
            if (!clash) keep.add(m);
        }
        return NoteTools.clean(keep, len);
    }

    /** Volumen de un sonido: escala la velocidad de sus notas (percent 0..200, 100 = igual). */
    public static List<Note> level(List<Note> in, int key, int percent) {
        return ChannelEdit.velocity(in, 2, Math.max(0, Math.min(200, percent)), key, 0, Integer.MAX_VALUE);
    }

    /** Teclas distintas usadas en las notas, de menor a mayor. */
    public static List<Integer> keysUsed(List<Note> in) {
        TreeMap<Integer, Integer> m = new TreeMap<>();
        for (Note n : in) m.merge(n.key, 1, Integer::sum);
        return new ArrayList<>(m.keySet());
    }

    // ---------- sysex XG por sonido ----------
    /** Parametro del sonido `key` guardado en el proyecto, o -1 si no hay. Se mira en todos los segmentos que no son seccion. */
    public static int get(StyleProject p, int key, int param) {
        for (StyleProject.Segment s : p.segments()) {
            if (s.isSection()) continue;
            for (RawEvent e : s.events) if (isDrum(e, key, param)) return e.data[6] & 127;
        }
        return -1;
    }

    public static Map<Integer, Integer> all(StyleProject p, int key) {
        TreeMap<Integer, Integer> out = new TreeMap<>();
        for (StyleProject.Segment s : p.segments()) {
            if (s.isSection()) continue;
            for (RawEvent e : s.events) if (isDrum(e, key, -1)) out.put(e.data[5] & 127, e.data[6] & 127);
        }
        return out;
    }

    public static void set(StyleProject p, int key, int param, int value) {
        p.batch(() -> {
            for (StyleProject.Segment s : p.segments()) {
                if (s.isSection()) continue;
                for (RawEvent e : s.events) if (isDrum(e, key, param)) { e.data[6] = (byte) (value & 127); s.raw = null; return; }
            }
            StyleProject.Segment s = p.setupSegment();
            RawEvent e = new RawEvent();
            e.tick = 0; e.status = 0xF0;
            e.data = new byte[] {0x43, 0x10, 0x4C, 0x30, (byte) (key & 127), (byte) (param & 127), (byte) (value & 127), (byte) 0xF7};
            s.events.add(e);
            s.raw = null;
        });
    }

    public static void clear(StyleProject p, int key, int param) {
        p.batch(() -> {
            for (StyleProject.Segment s : p.segments()) {
                if (s.isSection()) continue;
                if (s.events.removeIf(e -> isDrum(e, key, param))) s.raw = null;
            }
        });
    }

    private static boolean isDrum(RawEvent e, int key, int param) {
        return e.status == 0xF0 && e.data != null && e.data.length == 8 && (e.data[0] & 255) == 0x43 && (e.data[1] & 0xF0) == 0x10
                && (e.data[2] & 255) == 0x4C && (e.data[3] & 255) == 0x30 && (e.data[4] & 127) == key
                && (param < 0 || (e.data[5] & 127) == param) && (e.data[7] & 255) == 0xF7;
    }
}
