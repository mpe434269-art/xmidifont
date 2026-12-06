package net.duceng.midi;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.atomic.AtomicLong;

/* JADX INFO: loaded from: classes9.dex */
public abstract class MidiEvent implements Comparable<MidiEvent> {
    protected int delta;
    protected final long seq = SEQ.incrementAndGet();
    protected int tick;
    private static int lastId = -1;
    private static final AtomicLong SEQ = new AtomicLong();

    public MidiEvent(int t, int d) {
        this.tick = t;
        this.delta = d;
    }

    protected static int order(MidiEvent a, MidiEvent b) {
        if (a.tick != b.tick) {
            return a.tick < b.tick ? -1 : 1;
        }
        if (a.seq < b.seq) {
            return -1;
        }
        return a.seq == b.seq ? 0 : 1;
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

    public static final MidiEvent parse(int tick, int delta, InputStream in, int[] run) throws IOException {
        int id;
        int first;
        int size2;
        int size;
        int d2;
        int id2 = in.read();
        if (id2 < 0) {
            return null;
        }
        if (id2 >= 128) {
            id = id2;
            first = -1;
        } else {
            if (run[0] < 128 || run[0] > 239) {
                return null;
            }
            id = run[0];
            first = id2;
        }
        if (id >= 128 && id <= 239) {
            byte type = (byte) (id >> 4);
            byte channel = (byte) (id & 15);
            int d1 = first >= 0 ? first : in.read();
            if (d1 < 0) {
                return null;
            }
            if (type != 12 && type != 13) {
                int d3 = in.read();
                if (d3 < 0) {
                    return null;
                }
                d2 = d3;
            } else {
                d2 = 0;
            }
            run[0] = id;
            return new EventChannel(tick, delta, type, channel, (byte) d1, (byte) d2);
        }
        if (id == 255) {
            int type2 = in.read();
            if (type2 < 0 || (size = MidiUtil.readVInt(in)) < 0 || size > 16777216) {
                return null;
            }
            if ((in instanceof ByteArrayInputStream) && size > in.available()) {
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
            return type2 == 88 ? new MetaTimeSignature(tick, delta, buff) : new EventMeta(tick, delta, (short) type2, buff);
        }
        if ((id != 240 && id != 247) || (size2 = MidiUtil.readVInt(in)) < 0 || size2 > 16777216) {
            return null;
        }
        if ((in instanceof ByteArrayInputStream) && size2 > in.available()) {
            size2 = in.available();
        }
        byte[] buff2 = new byte[size2];
        MidiUtil.readFully(in, buff2);
        return new EventSystemExecusive(tick, delta, (short) id, buff2);
    }

    public String toString() {
        return this.tick + " (" + this.delta + "): " + getClass().getSimpleName();
    }
}
