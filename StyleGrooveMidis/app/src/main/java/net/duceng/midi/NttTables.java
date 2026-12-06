package net.duceng.midi;

import java.io.DataInputStream;
import java.io.InputStream;
import net.duceng.xmidi.util.Chords;

/**
 * Tablas NTT exactas de Yamaha (SFF1/SFF2): para cada tipo de acorde origen (34) y destino (34)
 * dan, por cada nota de la octava (12), la nota a la que se transporta. Datos y algoritmo portados
 * de libsracore (sra, AGPLv3, ZZ-Denis): sty_ntt_tb.h y sty_filter_note().
 * Tablas en ntt_tables.bin: melodia, acorde, bajo, menor melodica, menor armonica, menor natural.
 */
final class NttTables {
    private static final int N = 34;
    private static final int TBL = N * N * 12;
    private static byte[] data;

    static {
        try {
            InputStream in = NttTables.class.getResourceAsStream("/ntt_tables.bin");
            if (in != null) {
                byte[] b = new byte[TBL * 6];
                DataInputStream d = new DataInputStream(in);
                d.readFully(b);
                d.close();
                data = b;
            }
        } catch (Throwable t) {
            data = null;
        }
    }

    private NttTables() {
    }

    static boolean ready() {
        return data != null;
    }

    private static int targetType(Chords.Chord chord) {
        if (chord.type >= 0 && chord.type < N) {
            return chord.type;
        }
        switch (chord.id / 12) {
            case 0:
                return 0;
            case 1:
                return 8;
            case 2:
                return 19;
            case 3:
                return 10;
            default:
                return -1;
        }
    }

    /** Devuelve la nota transportada, o -1 si esta regla no se puede resolver con las tablas (se usa el metodo anterior). */
    static int transpose(int note0, StyControl sc, Chords.Chord chord) {
        if (data == null || chord == null) {
            return -1;
        }
        int ntr = sc.noteRule;
        int ntt = sc.noteTable & 127;
        // Solo Root Trans. Root Fixed no se resuelve con estas tablas (estan calculadas sobre la misma tonica:
        // dejarian el acorde siempre en Do) y el metodo anterior ya lo hace bien. El bajo tambien usa el
        // metodo anterior: la tabla de acorde dejaba sus notas repetidas y le quitaba el movimiento.
        if (ntr != 0 || ntt < 1 || ntt > 8 || sc.destination == 10) {
            return -1;
        }
        int src = sc.chord;
        int tgt = targetType(chord);
        if (src < 0 || src >= N || tgt < 0) {
            return -1;
        }
        int table;
        if (sc.ctb2Numbering) {
            // Ctb2 (SFF2): 1 Melody, 2 Chord, 3/4 Melodic Minor, 5/6 Harmonic Minor, 7/8 Natural Minor (09/0A Dorian: sin tabla)
            switch (ntt) {
                case 1:
                    table = 0;
                    break;
                case 2:
                    table = 1;
                    break;
                case 3:
                case 4:
                    table = 3;
                    break;
                case 5:
                case 6:
                    table = 4;
                    break;
                case 7:
                case 8:
                    table = 5;
                    break;
                default:
                    return -1;
            }
        } else {
            // Ctab (SFF1): 1 Melody, 2 Chord, 3 Bass, 4 Melodic Minor, 5 Harmonic Minor
            switch (ntt) {
                case 1:
                    table = 0;
                    break;
                case 2:
                    table = 1;
                    break;
                case 3:
                    table = 2;
                    break;
                case 4:
                    table = 3;
                    break;
                case 5:
                    table = 4;
                    break;
                default:
                    return -1;
            }
        }
        int srcRoot = sc.root & 255;
        if (srcRoot > 11) {
            srcRoot = 0;
        }
        int lo = sc.lowLimit & 255;
        int hi = sc.highLimit & 255;
        if (hi > 127) {
            hi = 127;
        }
        int rel = (((note0 - srcRoot) % 12) + 12) % 12;
        int relT = data[table * TBL + (src * N + tgt) * 12 + rel] & 255;
        int diff = relT - rel;
        if (diff > 6) {
            diff -= 12;
        }
        if (diff < -6) {
            diff += 12;
        }
        int note;
        if (ntr == 0) {
            note = note0 - srcRoot;
            if (note < lo) {
                note += 12;
            }
            int rs = chord.root;
            if (rs > sc.highkey) {
                rs -= 12;
            }
            note = note + rs + diff;
        } else {
            note = note0 + diff;
        }
        if (lo <= hi) {
            while (note < lo && note + 12 <= hi) {
                note += 12;
            }
            while (note > hi && note - 12 >= lo) {
                note -= 12;
            }
        }
        return Math.max(0, Math.min(127, note));
    }
}
