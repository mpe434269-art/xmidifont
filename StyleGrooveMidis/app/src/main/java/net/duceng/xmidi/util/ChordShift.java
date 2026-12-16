package net.duceng.xmidi.util;

/**
 * Turno 1: transporte de acordes y de notas del piano (Java puro, sin Android).
 * - shift(): mueve un acorde N semitonos conservando tipo y bajo (C/E +2 = D/F#).
 * - signed(): el valor de TRANSPOSE (0..11 guardado) como -5..+6, para el piano.
 * - NoteMap: el piano transpuesto; recuerda la nota con la que sono cada tecla para soltarla igual.
 */
public final class ChordShift {
    private ChordShift() {
    }

    public static int mod12(int v) {
        return ((v % 12) + 12) % 12;
    }

    /** Acorde igual pero n semitonos mas arriba (n negativo = abajo). Nunca modifica el original. */
    public static Chords.Chord shift(Chords g, Chords.Chord c, int n) {
        if (c == null) {
            return null;
        }
        int root = mod12(c.root + n);
        Chords.Chord out;
        if (c.type >= 0) {
            out = g.getChordTyped(root, c.type);
        } else {
            out = g.getChord((c.id / 12) * 12 + root);
        }
        out.tonality = (byte) mod12(c.tonality + n);
        if (c.bass >= 0) {
            out.bass = mod12(c.bass + n);
            out.name = out.name + "/" + Chords.TONALITIES[out.bass];
        }
        return out;
    }

    /** Copia del acorde con otro bajo (-1 = sin bajo distinto). El nombre pasa a ser C/E. */
    public static Chords.Chord withBass(Chords g, Chords.Chord c, int bass) {
        Chords.Chord out = shift(g, c, 0);
        out.bass = -1;
        out.name = c.type >= 0
                ? Chords.TONALITIES[out.root] + Chords.CNAMES[c.type]
                : g.getChord(c.id).name;
        if (bass >= 0) {
            out.bass = mod12(bass);
            out.name = out.name + "/" + Chords.TONALITIES[out.bass];
        }
        return out;
    }

    /** TRANSPOSE guardado 0..11 -> semitonos con signo (-5..+6), como el rango corto de un Yamaha. */
    public static int signed(int tonalityIndex) {
        int t = mod12(tonalityIndex);
        return t > 6 ? t - 12 : t;
    }

    /** Piano transpuesto: noteOn devuelve la nota que debe sonar, noteOff la misma con la que sono. */
    public static final class NoteMap {
        private final int[] played = new int[128];

        public NoteMap() {
            java.util.Arrays.fill(this.played, -1);
        }

        public synchronized int on(int note, int shift) {
            int out = Math.max(0, Math.min(127, note + shift));
            if (note >= 0 && note < 128) {
                this.played[note] = out;
            }
            return out;
        }

        public synchronized int off(int note) {
            if (note < 0 || note > 127 || this.played[note] < 0) {
                return note;
            }
            int out = this.played[note];
            this.played[note] = -1;
            return out;
        }
    }
}
