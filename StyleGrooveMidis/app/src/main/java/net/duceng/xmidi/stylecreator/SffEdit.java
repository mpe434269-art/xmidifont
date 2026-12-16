package net.duceng.xmidi.stylecreator;

import java.util.Arrays;

/**
 * Turno 4: edicion de la tabla CASM de un canal (Source, NTR, NTT, High Key, Note Limit, RTR). Java puro.
 * Trabaja sobre los bytes de una tabla Ctab (SFF1, 26 bytes o mas) o Ctb2 (SFF2, 40 bytes o mas) y devuelve
 * siempre una copia nueva; los bytes que no se editan (nombre, mute de notas y acordes, rasgos especiales, bytes
 * desconocidos del final de Ctb2) quedan tal cual. Formato segun "Style Files - Introduction and Details v2.1".
 *
 * En Ctb2 el teclado se parte en 3 tramos (bajo / medio / alto) y cada tramo tiene sus propios NTR, NTT, High Key,
 * limites y RTR. Aqui "tramo" es 0, 1 o 2; en Ctab solo existe el tramo 0.
 */
public final class SffEdit {
    private SffEdit() {}

    // NTR
    public static final int ROOT_TRANS = 0, ROOT_FIXED = 1, GUITAR = 2;
    // NTT (sin el bit de bajo)
    public static final int BYPASS = 0, MELODY = 1, CHORD = 2;
    // SFF1: 3 = Bass, 4 = Melodic minor, 5 = Harmonic minor
    public static final int V1_BASS = 3, V1_MELMIN = 4, V1_HARMIN = 5;
    // SFF2
    public static final int MELMIN = 3, MELMIN5 = 4, HARMIN = 5, HARMIN5 = 6, NATMIN = 7, NATMIN5 = 8, DORIAN = 9, DORIAN5 = 10;
    // Guitarra (NTR = Guitar)
    public static final int ALL_PURPOSE = 0, STROKE = 1, ARPEGGIO = 2;
    // RTR
    public static final int RTR_STOP = 0, RTR_PITCH = 1, RTR_PITCH_ROOT = 2, RTR_RETRIGGER = 3, RTR_RETRIGGER_ROOT = 4, RTR_GENERATOR = 5;

    public static final String[] NOTE_NAMES = {"Do", "Do#", "Re", "Mib", "Mi", "Fa", "Fa#", "Sol", "Sol#", "La", "Sib", "Si"};
    public static final String[] NTR_NAMES = {"Root Trans", "Root Fixed", "Guitar"};
    public static final String[] RTR_NAMES = {"Stop", "Pitch Shift", "Pitch Shift to Root", "Retrigger", "Retrigger to Root", "Note Generator"};
    public static final String[] NTT_NAMES_V2 = {"Bypass", "Melody", "Chord", "Melodic Minor", "Melodic Minor 5th", "Harmonic Minor",
            "Harmonic Minor 5th", "Natural Minor", "Natural Minor 5th", "Dorian", "Dorian 5th"};
    public static final String[] NTT_NAMES_V1 = {"Bypass", "Melody", "Chord", "Bass", "Melodic Minor", "Harmonic Minor"};
    public static final String[] NTT_NAMES_GUITAR = {"All Purpose", "Stroke", "Arpeggio"};

    /** Un tramo de teclado (o la tabla entera en SFF1) como valores sueltos. */
    public static final class Part {
        public int ntr, ntt, highKey, low, high, rtr;
        public boolean bass;
    }

    public static boolean isV2(byte[] t) { return t != null && t.length >= 40; }

    public static int parts(byte[] t) { return isV2(t) ? 3 : 1; }

    private static int off(byte[] t, int part) { return isV2(t) ? 22 + 6 * part : 20; }

    // ----- lectura -----
    public static int sourceChannel(byte[] t) { return t[0] & 255; }
    public static int destination(byte[] t) { return t[9] & 255; }
    public static int sourceRoot(byte[] t) { return Math.min(11, t[18] & 255); }
    public static int sourceChordType(byte[] t) { return t[19] & 255; }
    /** Primer y ultimo nota del tramo medio (solo Ctb2). 0 y 127 = no hay partes extra. */
    public static int splitLow(byte[] t) { return isV2(t) ? t[20] & 255 : 0; }
    public static int splitHigh(byte[] t) { return isV2(t) ? t[21] & 255 : 127; }

    public static Part part(byte[] t, int part) {
        Part p = new Part();
        int o = off(t, isV2(t) ? part : 0);
        p.ntr = t[o] & 255;
        if (isV2(t)) {
            p.ntt = t[o + 1] & 0x7F;
            p.bass = (t[o + 1] & 0x80) != 0;
        } else {
            p.ntt = t[o + 1] & 255;
            p.bass = p.ntt == V1_BASS;
        }
        p.highKey = t[o + 2] & 255;
        p.low = t[o + 3] & 255;
        p.high = t[o + 4] & 255;
        p.rtr = t[o + 5] & 255;
        return p;
    }

    // ----- escritura (devuelve copias) -----
    public static byte[] setSource(byte[] t, int root, int chordType) {
        byte[] r = t.clone();
        r[18] = (byte) Math.max(0, Math.min(11, root));
        r[19] = (byte) Math.max(0, Math.min(0x21, chordType));
        return r;
    }

    public static byte[] setPart(byte[] t, int part, Part p) {
        byte[] r = t.clone();
        int o = off(r, isV2(r) ? part : 0);
        r[o] = (byte) Math.max(0, Math.min(isV2(r) ? 2 : 1, p.ntr));
        if (isV2(r)) {
            int ntt = Math.max(0, Math.min(p.ntr == GUITAR ? 2 : 10, p.ntt));
            r[o + 1] = (byte) (ntt | (p.bass ? 0x80 : 0));
        } else {
            r[o + 1] = (byte) Math.max(0, Math.min(5, p.bass ? V1_BASS : p.ntt));
        }
        r[o + 2] = (byte) Math.max(0, Math.min(11, p.highKey));
        int lo = Math.max(0, Math.min(127, p.low)), hi = Math.max(0, Math.min(127, p.high));
        if (hi < lo + 11) hi = Math.min(127, lo + 11); // el rango debe tener al menos una octava
        if (hi < lo + 11) lo = Math.max(0, hi - 11);
        r[o + 3] = (byte) lo;
        r[o + 4] = (byte) hi;
        r[o + 5] = (byte) Math.max(0, Math.min(5, p.rtr));
        return r;
    }

    /** Aplica la misma configuracion a todos los tramos (Ctb2) o al unico (Ctab). */
    public static byte[] setAllParts(byte[] t, Part p) {
        byte[] r = t;
        for (int i = 0; i < parts(t); i++) r = setPart(r, i, p);
        return r;
    }

    /** Convierte una tabla Ctab de 26 bytes en Ctb2 de 47 (3 tramos iguales) para poder usar Guitar y las escalas nuevas. */
    public static byte[] toV2(byte[] t) {
        if (isV2(t)) return t.clone();
        Part p = part(t, 0);
        if (p.bass) { p.ntt = MELODY; }
        else if (p.ntt == V1_MELMIN) p.ntt = MELMIN;
        else if (p.ntt == V1_HARMIN) p.ntt = HARMIN;
        byte[] r = new byte[47];
        System.arraycopy(t, 0, r, 0, 20);
        r[20] = 0;
        r[21] = 127;
        r[44] = (byte) 0x80; // los 7 bytes finales que usan casi todos los estilos: 00 00 00 00 80 00 00
        byte[] base = r;
        for (int k = 0; k < 3; k++) base = setPart(base, k, p);
        return base;
    }

    // ----- modo facil -----
    public static final String[] EASY = {"Ritmo", "Bajo", "Acordes", "Pad", "Melodia"};

    /** Valores correctos para cada papel. El resto de la tabla (fuente, mutes, nombre) no se toca. */
    public static byte[] easy(byte[] t, int role) {
        Part p = new Part();
        switch (role) {
            case 0: p.ntr = ROOT_FIXED; p.ntt = BYPASS; p.bass = false; p.highKey = 0; p.low = 0; p.high = 127; p.rtr = RTR_RETRIGGER; break;
            case 1: p.ntr = ROOT_TRANS; p.ntt = MELODY; p.bass = true; p.highKey = 7; p.low = 28; p.high = 127; p.rtr = RTR_PITCH_ROOT; break;
            case 2: p.ntr = ROOT_FIXED; p.ntt = CHORD; p.bass = false; p.highKey = 5; p.low = 0; p.high = 127; p.rtr = RTR_PITCH; break;
            case 3: p.ntr = ROOT_FIXED; p.ntt = CHORD; p.bass = false; p.highKey = 5; p.low = 0; p.high = 127; p.rtr = RTR_PITCH; break;
            default: p.ntr = ROOT_TRANS; p.ntt = MELODY; p.bass = false; p.highKey = 7; p.low = 0; p.high = 127; p.rtr = RTR_PITCH; break;
        }
        return setAllParts(t, p);
    }

    /** Un resumen corto para mostrar en pantalla. */
    public static String describe(byte[] t) {
        Part p = part(t, isV2(t) ? 1 : 0);
        String[] names = p.ntr == GUITAR ? NTT_NAMES_GUITAR : isV2(t) ? NTT_NAMES_V2 : NTT_NAMES_V1;
        String ntt = p.ntt < names.length ? names[p.ntt] : "NTT " + p.ntt;
        return "Fuente " + NOTE_NAMES[sourceRoot(t)] + " | " + NTR_NAMES[Math.min(2, p.ntr)] + " | " + ntt + (p.bass && isV2(t) ? " +Bass" : "")
                + " | RTR " + RTR_NAMES[Math.min(5, p.rtr)];
    }

    /** true si dos tablas son iguales byte por byte. */
    public static boolean same(byte[] a, byte[] b) { return Arrays.equals(a, b); }

    /** Regla de Yamaha para canales de ritmo: Root Fixed + Bypass + Bass Off. */
    public static boolean isRhythmLike(byte[] t) {
        Part p = part(t, isV2(t) ? 1 : 0);
        return p.ntr == ROOT_FIXED && p.ntt == BYPASS && !p.bass;
    }
}
