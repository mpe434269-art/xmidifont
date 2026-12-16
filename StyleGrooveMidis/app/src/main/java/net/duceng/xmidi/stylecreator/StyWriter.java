package net.duceng.xmidi.stylecreator;

import java.io.ByteArrayOutputStream;
import java.util.List;

/** Escribe un StyleProject como .STY (MIDI formato 0). Lo no editado sale igual que entro. */
public final class StyWriter {
    private StyWriter() {}

    public static byte[] write(StyleProject p) {
        ByteArrayOutputStream tr = new ByteArrayOutputStream();
        List<StyleProject.Segment> segs = p.segments();
        for (int i = 0; i < segs.size(); i++) {
            StyleProject.Segment s = segs.get(i);
            if (i > 0) {
                StyleProject.Segment prev = segs.get(i - 1);
                RawEvent.writeVint(tr, Math.max(0, prev.length - prev.lastTick()));
            }
            writeBody(tr, s);
        }
        StyleProject.Segment last = segs.get(segs.size() - 1);
        RawEvent.writeVint(tr, Math.max(0, last.length - last.lastTick()));
        tr.write(0xFF); tr.write(0x2F); tr.write(0);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write('M'); out.write('T'); out.write('h'); out.write('d');
        out.write(0); out.write(0); out.write(0); out.write(6);
        out.write(0); out.write(0);          // formato 0
        out.write(0); out.write(1);          // una pista
        out.write(p.getResolution() >> 8); out.write(p.getResolution());
        out.write('M'); out.write('T'); out.write('r'); out.write('k');
        int n = tr.size();
        out.write(n >>> 24); out.write(n >>> 16); out.write(n >>> 8); out.write(n);
        byte[] body = tr.toByteArray();
        out.write(body, 0, body.length);
        for (Casm.Chunk c : p.trailerChunks()) {
            byte[] data = c.data;
            if (c.tag.equals("CASM") && p.getCasm() != null) data = p.getCasm().build();
            Casm.writeChunk(out, c.tag, data);
        }
        return out.toByteArray();
    }

    private static void writeBody(ByteArrayOutputStream tr, StyleProject.Segment s) {
        if (s.raw != null) {
            tr.write(s.raw, 0, s.raw.length);
            return;
        }
        if (s.name != null) {
            byte[] t = s.markerText != null ? s.markerText : s.name.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
            tr.write(0xFF); tr.write(6);
            RawEvent.writeVint(tr, t.length);
            tr.write(t, 0, t.length);
        }
        StyleProject.sortEvents(s);
        int prev = 0;
        for (RawEvent e : s.events) {
            int t = Math.max(prev, Math.min(e.tick, Math.max(s.length, e.tick)));
            e.write(tr, t - prev);
            prev = t;
        }
    }
}
