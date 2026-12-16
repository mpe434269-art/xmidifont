package net.duceng.xmidi.stylecreator;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.duceng.midi.OtsReader;

/**
 * Turno 4: escribe las 4 voces del teclado (Right1, Right2, Left, Right3) en los One Touch Settings del estilo.
 * Java puro. Trabaja sobre el cuerpo del bloque "OTSc" (pistas MTrk seguidas). Las pistas que no se editan se copian
 * tal cual; en la pista editada solo se cambian o agregan los eventos de voz (banco, programa, volumen, paneo, reverb,
 * chorus) y el ON/OFF de la parte (sysex 43 73 01 50 08 pp 00 vv); el resto de eventos queda igual.
 */
public final class OtsWriter {
    private OtsWriter() {}

    public static final String[] PART_NAMES = {"Right 1", "Right 2", "Left", "Right 3"};

    private static final class Ev {
        long tick;
        byte[] b;
        boolean eot() { return b.length >= 2 && (b[0] & 255) == 0xFF && (b[1] & 255) == 0x2F; }
        boolean isMeta() { return (b[0] & 255) == 0xFF; }
        boolean isSysex() { return (b[0] & 255) == 0xF0; }
        int status() { return b[0] & 255; }
    }

    /** Cuerpo de un OTSc con n pistas vacias (solo nombre). */
    public static byte[] create(int n) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int i = 0; i < n; i++) {
            List<Ev> evs = new ArrayList<>();
            evs.add(meta(0, 3, ("OTS " + (i + 1)).getBytes(StandardCharsets.ISO_8859_1)));
            writeTrack(o, evs);
        }
        return o.toByteArray();
    }

    /** Cuantas pistas trae el cuerpo del OTSc. */
    public static int trackCount(byte[] body) {
        int c = 0, p = 0;
        while (p + 8 <= body.length) {
            int size = u32(body, p + 4);
            if (size < 0 || (long) p + 8 + size > body.length) break;
            if (body[p] == 'M' && body[p + 1] == 'T' && body[p + 2] == 'r' && body[p + 3] == 'k') c++;
            p += 8 + size;
        }
        return c;
    }

    /** Cambia los campos definidos (>= 0) de una parte del teclado en la pista otsIndex (0 = Main A). Devuelve el cuerpo nuevo. */
    public static byte[] setPart(byte[] body, int otsIndex, int part, OtsReader.Part v) {
        if (body == null || trackCount(body) == 0) body = create(4);
        while (trackCount(body) <= otsIndex) body = append(body, create(1));
        List<byte[]> tracks = split(body);
        List<Ev> evs = parse(tracks.get(otsIndex));
        int ch = part & 15;
        putCc(evs, ch, 0, v.msb);
        putCc(evs, ch, 32, v.lsb);
        if (v.prog >= 0) putProgram(evs, ch, v.prog);
        putCc(evs, ch, 7, v.vol);
        putCc(evs, ch, 10, v.pan);
        putCc(evs, ch, 91, v.reverb);
        putCc(evs, ch, 93, v.chorus);
        if (v.on >= 0) putOnOff(evs, ch, v.on != 0);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int i = 0; i < tracks.size(); i++) {
            if (i == otsIndex) writeTrack(o, evs);
            else writeRaw(o, tracks.get(i));
        }
        return o.toByteArray();
    }

    private static byte[] append(byte[] a, byte[] b) {
        byte[] r = new byte[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }

    // ---------- edicion de eventos ----------
    private static void putCc(List<Ev> evs, int ch, int cc, int value) {
        if (value < 0) return;
        for (Ev e : evs) {
            if ((e.status() & 0xF0) == 0xB0 && (e.status() & 15) == ch && e.b.length == 3 && (e.b[1] & 255) == cc) { e.b[2] = (byte) (value & 127); return; }
        }
        insertEarly(evs, new byte[] {(byte) (0xB0 | ch), (byte) cc, (byte) (value & 127)}, cc == 0 ? 0 : cc == 32 ? 1 : 3);
    }

    private static void putProgram(List<Ev> evs, int ch, int prog) {
        for (Ev e : evs) {
            if ((e.status() & 0xF0) == 0xC0 && (e.status() & 15) == ch && e.b.length == 2) { e.b[1] = (byte) (prog & 127); return; }
        }
        insertEarly(evs, new byte[] {(byte) (0xC0 | ch), (byte) (prog & 127)}, 2);
    }

    private static void putOnOff(List<Ev> evs, int ch, boolean on) {
        for (Ev e : evs) {
            if (e.isSysex() && e.b.length >= 11 && (e.b[1] & 255) == 0x09 && sysexMatches(e.b, ch)) { e.b[9] = (byte) (on ? 0x7F : 0x00); return; }
        }
        // F0 len 43 73 01 50 08 pp 00 vv F7
        byte[] x = {(byte) 0xF0, 0x09, 0x43, 0x73, 0x01, 0x50, 0x08, (byte) ch, 0x00, (byte) (on ? 0x7F : 0x00), (byte) 0xF7};
        insertEarly(evs, x, 4);
    }

    private static boolean sysexMatches(byte[] b, int ch) {
        return (b[2] & 255) == 0x43 && (b[3] & 255) == 0x73 && (b[4] & 255) == 1 && (b[5] & 255) == 0x50 && (b[6] & 255) == 8
                && (b[7] & 255) == ch && (b[8] & 255) == 0;
    }

    /** Inserta en el tick 0, despues de los meta iniciales; `order` mantiene banco, programa, controles en ese orden. */
    private static void insertEarly(List<Ev> evs, byte[] bytes, int order) {
        Ev n = new Ev();
        n.tick = 0;
        n.b = bytes;
        int pos = 0;
        while (pos < evs.size() && evs.get(pos).isMeta() && !evs.get(pos).eot()) pos++;
        evs.add(pos, n);
    }

    private static Ev meta(long tick, int type, byte[] data) {
        Ev e = new Ev();
        e.tick = tick;
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        o.write(0xFF); o.write(type);
        vlq(o, data.length);
        o.write(data, 0, data.length);
        e.b = o.toByteArray();
        return e;
    }

    // ---------- pistas MTrk ----------
    private static List<byte[]> split(byte[] body) {
        List<byte[]> out = new ArrayList<>();
        int p = 0;
        while (p + 8 <= body.length) {
            int size = u32(body, p + 4);
            if (size < 0 || (long) p + 8 + size > body.length) break;
            byte[] t = new byte[8 + size];
            System.arraycopy(body, p, t, 0, t.length);
            out.add(t);
            p += 8 + size;
        }
        return out;
    }

    private static void writeRaw(ByteArrayOutputStream o, byte[] t) { o.write(t, 0, t.length); }

    private static List<Ev> parse(byte[] trk) {
        List<Ev> evs = new ArrayList<>();
        int p = 8, end = trk.length, running = 0;
        long tick = 0;
        while (p < end) {
            int v = 0, n = 0, c;
            do { c = trk[p++] & 255; v = (v << 7) | (c & 127); } while ((c & 128) != 0 && ++n < 4 && p < end);
            tick += v;
            if (p >= end) break;
            int st = trk[p] & 255;
            Ev e = new Ev();
            e.tick = tick;
            if (st == 0xFF) {
                int type = trk[p + 1] & 255;
                int q = p + 2, len = 0, k = 0;
                do { c = trk[q++] & 255; len = (len << 7) | (c & 127); } while ((c & 128) != 0 && ++k < 4);
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                o.write(0xFF); o.write(type); vlq(o, len);
                o.write(trk, q, len);
                e.b = o.toByteArray();
                p = q + len;
            } else if (st == 0xF0 || st == 0xF7) {
                int q = p + 1, len = 0, k = 0;
                do { c = trk[q++] & 255; len = (len << 7) | (c & 127); } while ((c & 128) != 0 && ++k < 4);
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                o.write(st); vlq(o, len);
                o.write(trk, q, len);
                e.b = o.toByteArray();
                p = q + len;
            } else {
                if ((st & 0x80) != 0) { running = st; p++; } else st = running;
                int k = ((st & 0xF0) == 0xC0 || (st & 0xF0) == 0xD0) ? 1 : 2;
                e.b = new byte[1 + k];
                e.b[0] = (byte) st;
                for (int i = 0; i < k; i++) e.b[1 + i] = trk[p++];
            }
            evs.add(e);
        }
        return evs;
    }

    private static void writeTrack(ByteArrayOutputStream out, List<Ev> evs) {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        long last = 0, maxTick = 0;
        for (Ev e : evs) {
            if (e.eot()) { maxTick = Math.max(maxTick, e.tick); continue; }
            vlq(body, (int) Math.max(0, e.tick - last));
            last = Math.max(last, e.tick);
            body.write(e.b, 0, e.b.length);
        }
        vlq(body, (int) Math.max(0, maxTick - last));
        body.write(0xFF); body.write(0x2F); body.write(0);
        byte[] d = body.toByteArray();
        out.write('M'); out.write('T'); out.write('r'); out.write('k');
        out.write(d.length >>> 24); out.write(d.length >>> 16); out.write(d.length >>> 8); out.write(d.length);
        out.write(d, 0, d.length);
    }

    private static void vlq(ByteArrayOutputStream o, int v) {
        int[] t = new int[5];
        int n = 0;
        t[n++] = v & 127;
        while ((v >>>= 7) > 0) t[n++] = (v & 127) | 128;
        while (n > 0) o.write(t[--n]);
    }

    private static int u32(byte[] b, int p) {
        return ((b[p] & 255) << 24) | ((b[p + 1] & 255) << 16) | ((b[p + 2] & 255) << 8) | (b[p + 3] & 255);
    }
}
