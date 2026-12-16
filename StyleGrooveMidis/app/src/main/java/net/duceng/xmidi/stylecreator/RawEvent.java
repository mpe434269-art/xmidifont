package net.duceng.xmidi.stylecreator;

import java.io.ByteArrayOutputStream;

/** Evento MIDI crudo (sin Android). tick es relativo al marcador de su seccion. */
public final class RawEvent {
    public int tick;
    /** 0x80-0xEF canal (con canal), 0xFF meta, 0xF0/0xF7 sysex. */
    public int status;
    public int d1, d2;
    /** Tipo de meta (solo si status == 0xFF). */
    public int type;
    public byte[] data;

    public static RawEvent channel(int tick, int kind, int ch, int d1, int d2) {
        RawEvent e = new RawEvent();
        e.tick = tick; e.status = (kind << 4) | (ch & 15); e.d1 = d1 & 127; e.d2 = d2 & 127;
        return e;
    }

    public static RawEvent meta(int tick, int type, byte[] data) {
        RawEvent e = new RawEvent();
        e.tick = tick; e.status = 0xFF; e.type = type; e.data = data;
        return e;
    }

    public boolean isChannel() { return status >= 0x80 && status <= 0xEF; }
    public boolean isMeta() { return status == 0xFF; }
    public int kind() { return status >> 4; }
    public int ch() { return status & 15; }
    public boolean isNoteOn() { return kind() == 9 && isChannel() && d2 > 0; }
    public boolean isNoteOff() { return isChannel() && (kind() == 8 || (kind() == 9 && d2 == 0)); }
    public boolean isNote() { return isChannel() && (kind() == 8 || kind() == 9); }
    public boolean isCc(int cc) { return isChannel() && kind() == 11 && d1 == cc; }
    public boolean isProgram() { return isChannel() && kind() == 12; }

    public RawEvent copy() {
        RawEvent e = new RawEvent();
        e.tick = tick; e.status = status; e.d1 = d1; e.d2 = d2; e.type = type;
        e.data = data == null ? null : data.clone();
        return e;
    }

    /** Escribe el evento (sin running status) con el delta dado. */
    public void write(ByteArrayOutputStream out, int delta) {
        writeVint(out, delta);
        if (isChannel()) {
            out.write(status);
            out.write(d1);
            if (kind() != 12 && kind() != 13) out.write(d2);
        } else if (status == 0xFF) {
            out.write(0xFF);
            out.write(type);
            writeVint(out, data.length);
            out.write(data, 0, data.length);
        } else {
            out.write(status);
            writeVint(out, data.length);
            out.write(data, 0, data.length);
        }
    }

    public static void writeVint(ByteArrayOutputStream out, int v) {
        if (v < 0) v = 0;
        int[] b = new int[5];
        int n = 0;
        b[n++] = v & 127;
        v >>>= 7;
        while (v > 0) { b[n++] = (v & 127) | 128; v >>>= 7; }
        for (int i = n - 1; i >= 0; i--) out.write(b[i]);
    }
}
