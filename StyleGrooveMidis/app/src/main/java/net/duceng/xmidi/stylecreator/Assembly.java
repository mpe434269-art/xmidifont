package net.duceng.xmidi.stylecreator;

import java.util.*;

/** Assembly y mezcla por seccion. Java puro. "Canal" = destino 8..15; puede tener varias pistas fuente (capas). */
public final class Assembly {
    private static final int[] MIX = {0, 32, 7, 10, 91, 93};
    private Assembly() {}

    static boolean drums(int c) { return c == 8 || c == 9; }

    static StyleProject.Segment seg(StyleProject p, String n) {
        for (StyleProject.Segment s : p.segs) if (n.equals(s.name)) return s;
        return null;
    }

    private static boolean has(StyleProject.Segment s, int ch) {
        for (RawEvent e : s.events) if (e.isChannel() && e.ch() == ch) return true;
        return false;
    }

    private static List<Casm.Chunk> tables(StyleProject p, String sec, int src) {
        return p.casm == null ? new ArrayList<Casm.Chunk>() : p.casm.tables(sec, src);
    }

    /** Pistas fuente que suenan en el canal destino, en orden ascendente (como las mira el motor). */
    public static List<Integer> sources(StyleProject p, String sec, int dest) {
        List<Integer> out = new ArrayList<>();
        StyleProject.Segment s = seg(p, sec);
        if (s == null) return out;
        for (int c = 0; c < 16; c++) {
            List<Casm.Chunk> t = tables(p, sec, c);
            int d = c;
            if (!t.isEmpty() && !t.get(0).tag.equals("Cntt") && t.get(0).data.length > 9) {
                d = t.get(0).data[9] & 255;
                if (drums(c) && !drums(d)) d = c;
            } else if (!has(s, c)) continue;
            if (d == dest) out.add(c);
        }
        return out;
    }

    public static boolean hasNotes(StyleProject p, String sec, int dest) {
        for (int c : sources(p, sec, dest)) if (!p.getNotes(sec, c).isEmpty()) return true;
        return false;
    }

    /** Valor de un CC (o programa con cc = -1) tal como suena en la seccion. */
    public static int value(StyleProject p, String sec, int src, int cc, int def) {
        int v = def;
        for (StyleProject.Segment s : p.segs) if (!s.isSection()) for (RawEvent e : s.events) if (match(e, src, cc)) v = cc < 0 ? e.d1 : e.d2;
        StyleProject.Segment s = seg(p, sec);
        if (s != null) for (RawEvent e : s.events) if (e.tick == 0 && match(e, src, cc)) v = cc < 0 ? e.d1 : e.d2;
        return v;
    }

    private static boolean match(RawEvent e, int ch, int cc) {
        return e.isChannel() && e.ch() == ch && (cc < 0 ? e.isProgram() : e.isCc(cc));
    }

    private static void set(StyleProject.Segment s, int ch, int cc, int v) {
        boolean found = false;
        for (RawEvent e : s.events) if (e.tick == 0 && match(e, ch, cc)) { if (cc < 0) e.d1 = v; else e.d2 = v; found = true; }
        if (!found) s.events.add(cc < 0 ? RawEvent.channel(0, 12, ch, v, 0) : RawEvent.channel(0, 11, ch, cc, v));
        s.raw = null;
    }

    /** Cambia un CC del canal en la seccion (un solo paso de deshacer). Rhythm 2 (10) vale para todo el estilo. */
    public static void mix(StyleProject p, String sec, int dest, int cc, int v) {
        p.edit();
        List<Integer> src = sources(p, sec, dest);
        if (src.isEmpty()) src.add(dest);
        StyleProject.Segment s = seg(p, sec);
        for (int c : src) {
            boolean own = false;
            if (s != null && (dest != 9 || cc < 0)) for (RawEvent e : s.events) if (e.tick == 0 && match(e, c, cc)) own = true;
            set(own ? s : p.setupSegment(), c, cc, v);
        }
    }

    public static void clear(StyleProject p, String sec, int dest) {
        StyleProject.Segment s = seg(p, sec);
        if (s == null) return;
        p.edit();
        for (int c : sources(p, sec, dest)) {
            final int ch = c;
            s.events.removeIf(e -> e.isNote() && e.ch() == ch);
        }
        s.raw = null;
        p.info.remove(sec + "|" + dest);
    }

    /** Notas de todas las capas del canal (los .STY de Yamaha usan pistas fuente distintas de 8..15). */
    public static List<StyleProject.Note> notes(StyleProject p, String sec, int dest) {
        List<StyleProject.Note> out = new ArrayList<>();
        for (int c : sources(p, sec, dest)) out.addAll(p.getNotes(sec, c));
        return out;
    }

    public static void voice(StyleProject p, String sec, int dest, int msb, int lsb, int prog) {
        mix(p, sec, dest, 0, msb);
        mix(p, sec, dest, 32, lsb);
        mix(p, sec, dest, -1, prog);
        p.mergeUndo(3);
    }

    /** Copia de src las secciones que en dst no tienen notas. Un solo paso de deshacer. */
    public static List<String> fill(StyleProject dst, StyleProject src) {
        List<String> out = new ArrayList<>();
        for (String sec : src.sectionNames()) {
            boolean used = false;
            List<int[]> pairs = new ArrayList<>();
            for (int d = 8; d < 16; d++) {
                used |= hasNotes(dst, sec, d);
                if (hasNotes(src, sec, d)) pairs.add(new int[]{d, d});
            }
            if (used || pairs.isEmpty()) continue;
            copy(dst, src, sec, sec, pairs.toArray(new int[0][]));
            out.add(sec);
        }
        dst.mergeUndo(out.size());
        return out;
    }

    /**
     * Copia canales de src/from a dst/to. pairs = {canalOrigen, canalDestino}. src y dst deben ser objetos distintos.
     * El patron se repite o recorta al largo de la seccion destino. Devuelve cuantos canales copio.
     */
    public static int copy(StyleProject dst, StyleProject src, String from, String to, int[][] pairs) {
        StyleProject.Segment a = seg(src, from);
        if (a == null) return 0;
        dst.edit();
        long dr = dst.getResolution(), sr = src.getResolution();
        int alen = (int) Math.max(1, a.length * dr / sr);
        if (seg(dst, to) == null) dst.addSectionRaw(to, Math.max(1, (alen + dst.barTicks() - 1) / dst.barTicks()));
        StyleProject.Segment b = seg(dst, to);
        boolean any = false;
        for (int c = 0; c < 16; c++) any |= !tables(dst, to, c).isEmpty();
        if (!any) dst.ensureDefaultControls(to);
        int done = 0;
        for (int[] pair : pairs) {
            int f = pair[0], t = pair[1];
            List<Integer> in = sources(src, from, f);
            if (drums(f) != drums(t) || in.isEmpty()) continue;
            for (int c : sources(dst, to, t)) {
                final int ch = c;
                b.events.removeIf(e -> e.isChannel() && e.ch() == ch);
                dst.casm.removeTables(to, c);
            }
            int voice = in.get(0);
            for (int c : in) if (!src.getNotes(from, c).isEmpty()) { voice = c; break; }
            int[] order = {t, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
            for (int c : in) {
                int n = -1;
                for (int k : order) if (!has(b, k) && tables(dst, to, k).isEmpty()) { n = k; break; }
                if (n < 0) break;
                List<Casm.Chunk> tb = tables(src, from, c);
                if (tb.isEmpty() || tb.get(0).tag.equals("Cntt")) tb.add(0, new Casm.Chunk("Ctab", Casm.defaultCtab(t)));
                for (Casm.Chunk k : tb) {
                    k.data[0] = (byte) n;
                    if (!k.tag.equals("Cntt")) k.data[9] = (byte) t;
                    if (k.tag.equals("Ctb2")) sff2(dst);
                }
                dst.casm.addTables(to, tb);
                boolean elsewhere = false;
                for (StyleProject.Segment s : dst.segs) if (s.isSection() && s != b) elsewhere |= has(s, n);
                for (int cc : new int[]{0, 32, -1, 7, 10, 91, 93}) {
                    int v = value(src, from, voice, cc, -1);
                    if (v < 0) continue;
                    set(b, n, cc, v);
                    if (!elsewhere || t == 9) set(dst.setupSegment(), n, cc, v);
                }
                for (int off = 0; off < b.length; off += alen) {
                    for (StyleProject.Note x : src.getNotes(from, c)) {
                        long on = off + x.tick * dr / sr;
                        if (on >= b.length) continue;
                        int end = (int) Math.min(b.length, on + Math.max(1, x.dur * dr / sr));
                        b.events.add(RawEvent.channel((int) on, 9, n, x.key, x.vel));
                        b.events.add(RawEvent.channel(end, 8, n, x.key, 0));
                    }
                    for (RawEvent e : a.events) {
                        if (!e.isChannel() || e.ch() != c || e.isNote()) continue;
                        boolean setup = e.isProgram();
                        for (int cc : MIX) setup |= e.isCc(cc);
                        long at = off + e.tick * dr / sr;
                        if ((setup && e.tick == 0) || at >= b.length) continue;
                        RawEvent y = e.copy();
                        y.tick = (int) at;
                        y.status = (y.status & 0xF0) | n;
                        b.events.add(y);
                    }
                }
            }
            done++;
        }
        StyleProject.sortEvents(b);
        b.raw = null;
        dst.syncCasm();
        return done;
    }

    private static void sff2(StyleProject p) {
        for (StyleProject.Segment s : p.segs) if ("SFF1".equals(s.name)) {
            s.name = "SFF2";
            s.markerText = new byte[]{'S', 'F', 'F', '2'};
            s.raw = null;
        }
    }
}
