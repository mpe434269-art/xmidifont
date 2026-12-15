package net.duceng.midi;

/**
 * Analizador de bytes MIDI de ENTRADA (teclado conectado). Java puro (sin Android).
 * Soporta running status, varios mensajes por paquete, mensajes partidos entre paquetes,
 * mensajes de tiempo real intercalados (se ignoran), SysEx (se ignora) y
 * note-on con velocidad 0 = note-off.
 */
public final class MidiInParser {
    public interface Listener {
        void noteOn(int ch, int note, int vel);

        void noteOff(int ch, int note);

        void controller(int ch, int cc, int val);

        /** value14: 0..16383, centro 8192. */
        void pitchBend(int ch, int value14);

        void program(int ch, int prog);
    }

    private final Listener l;
    private int status = 0;
    private int d1 = -1;
    private boolean inSysex = false;

    public MidiInParser(Listener l) {
        this.l = l;
    }

    public void reset() {
        this.status = 0;
        this.d1 = -1;
        this.inSysex = false;
    }

    public void feed(byte[] data, int off, int count) {
        if (data == null) {
            return;
        }
        int end = Math.min(data.length, off + count);
        for (int i = Math.max(0, off); i < end; i++) {
            feedByte(data[i] & 0xFF);
        }
    }

    private void feedByte(int b) {
        if (b >= 0xF8) {
            return; // tiempo real: no altera el running status
        }
        if (b >= 0x80) {
            if (b == 0xF0) {
                this.inSysex = true;
                this.status = 0;
            } else if (b == 0xF7) {
                this.inSysex = false;
                this.status = 0;
            } else if (b >= 0xF1) {
                this.inSysex = false;
                this.status = 0; // sistema comun: se ignoran sus datos
            } else {
                this.inSysex = false;
                this.status = b;
            }
            this.d1 = -1;
            return;
        }
        if (this.inSysex || this.status == 0) {
            return;
        }
        int kind = this.status & 0xF0;
        int ch = this.status & 0x0F;
        if (kind == 0xC0 || kind == 0xD0) {
            if (kind == 0xC0) {
                this.l.program(ch, b);
            }
            return;
        }
        if (this.d1 < 0) {
            this.d1 = b;
            return;
        }
        int a = this.d1;
        this.d1 = -1;
        switch (kind) {
            case 0x80:
                this.l.noteOff(ch, a);
                break;
            case 0x90:
                if (b == 0) {
                    this.l.noteOff(ch, a);
                } else {
                    this.l.noteOn(ch, a, b);
                }
                break;
            case 0xB0:
                this.l.controller(ch, a, b);
                break;
            case 0xE0:
                this.l.pitchBend(ch, (b << 7) | a);
                break;
            default:
                break; // 0xA0 aftertouch polifonico: ignorado
        }
    }
}
