package net.duceng.midi;

import android.util.Log;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* JADX INFO: loaded from: classes7.dex */
public abstract class MidiEvent implements Comparable<MidiEvent> {
    private static int lastId = -1;
    private static final java.util.concurrent.atomic.AtomicLong SEQ = new java.util.concurrent.atomic.AtomicLong();
    protected int delta;
    protected int tick;
    protected final long seq = SEQ.incrementAndGet();

    public MidiEvent(int t, int d) {
        this.tick = t;
        this.delta = d;
    }

    /** Orden total y consistente: por tick y, en empate, por orden de creacion/lectura (no se pierden ni se desordenan eventos). */
    protected static int order(MidiEvent a, MidiEvent b) {
        if (a.tick != b.tick) {
            return a.tick < b.tick ? -1 : 1;
        }
        return a.seq < b.seq ? -1 : (a.seq == b.seq ? 0 : 1);
    }

    public int getTick() {
        return this.tick;
    }

    public void setTick(int t) {
        this.tick = t;
    }

    public int getDelta() {
        return this.delta;
    }

    public void setDelta(int d) {
        this.delta = d;
    }

    protected int getSize() {
        return MidiUtil.vintToBytes(this.delta).length;
    }

    public void write(OutputStream out) throws IOException {
        out.write(MidiUtil.vintToBytes(this.delta));
    }

    public static final MidiEvent parse(int tick, int delta, InputStream in) throws IOException {
        int[] run = {lastId};
        MidiEvent e = parse(tick, delta, in, run);
        lastId = run[0];
        return e;
    }

    /** Lector tolerante: running status local, sin bucles infinitos en fin de datos. */
    public static final MidiEvent parse(int tick, int delta, InputStream in, int[] run) throws IOException {
        int id = in.read();
        if (id < 0) {
            return null;
        }
        int first = -1;
        if (id < 128) {
            if (run[0] < 128 || run[0] > 239) {
                return null;
            }
            first = id;
            id = run[0];
        }
        if (id >= 128 && id <= 239) {
            byte type = (byte) (id >> 4);
            byte channel = (byte) (id & 15);
            int d1 = first >= 0 ? first : in.read();
            if (d1 < 0) {
                return null;
            }
            int d2 = 0;
            if (type != 12 && type != 13) {
                d2 = in.read();
                if (d2 < 0) {
                    return null;
                }
            }
            run[0] = id;
            return new EventChannel(tick, delta, type, channel, (byte) d1, (byte) d2);
        }
        if (id == 255) {
            int type2 = in.read();
            if (type2 < 0) {
                return null;
            }
            int size = MidiUtil.readVInt(in);
            if (size < 0 || size > 1 << 24) {
                return null;
            }
            if (in instanceof java.io.ByteArrayInputStream && size > in.available()) {
                size = in.available();
            }
            byte[] buff = new byte[size];
            MidiUtil.readFully(in, buff);
            if (type2 == 81) {
                return new MetaTempo(tick, delta, buff);
            }
            if (type2 == 89) {
                return new MetaKeySignature(tick, delta, buff);
            }
            if (type2 == 88) {
                return new MetaTimeSignature(tick, delta, buff);
            }
            return new EventMeta(tick, delta, (short) type2, buff);
        }
        if (id == 240 || id == 247) {
            int size2 = MidiUtil.readVInt(in);
            if (size2 < 0 || size2 > 1 << 24) {
                return null;
            }
            if (in instanceof java.io.ByteArrayInputStream && size2 > in.available()) {
                size2 = in.available();
            }
            byte[] buff2 = new byte[size2];
            MidiUtil.readFully(in, buff2);
            return new EventSystemExecusive(tick, delta, (short) id, buff2);
        }
        return null;
    }

    public String toString() {
        return this.tick + " (" + this.delta + "): " + getClass().getSimpleName();
    }
}
