package net.duceng.xmidi.stylecreator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Modelo de un estilo (.STY) editable. Logica pura, sin Android.
 *
 * Estructura: una pista MIDI (formato 0) dividida en segmentos por marcador: preludio (antes del primer marcador),
 * SFF1/SFF2, SInt y las secciones (Intro A, Main A, Fill In AA, Break, Ending A...). Mas los bloques posteriores
 * (CASM, OTSc, MDB y cualquier otro). Lo que no se edita se conserva tal cual.
 * Ticks de los eventos: relativos al marcador de su seccion. 8 canales de estilo: 8..15.
 */
public final class StyleProject {
    public static final String[] CANON = {"Intro A", "Intro B", "Intro C", "Main A", "Main B", "Main C", "Main D",
            "Fill In AA", "Fill In BB", "Fill In CC", "Fill In DD", "Fill In BA", "Break", "Ending A", "Ending B", "Ending C"};
    public static final String[] CHANNEL_NAMES = {"Rhythm 1 (Sub)", "Rhythm 2", "Bass", "Chord 1", "Chord 2", "Pad", "Phrase 1", "Phrase 2"};
    public static final int FIRST_CH = 8, LAST_CH = 15, MAX_UNDO = 50;

    // ---------- tipos ----------
    public static final class Segment {
        public String name;          // null = preludio
        public byte[] markerText;    // texto del marcador (null en preludio)
        public int length;           // ticks hasta el siguiente marcador
        public final List<RawEvent> events = new ArrayList<>();
        byte[] raw;                  // marcador + eventos originales (null = reescribir)

        public boolean isSection() {
            return name != null && !name.startsWith("SFF") && !name.equals("SInt");
        }

        public int lastTick() {
            int t = 0;
            for (RawEvent e : events) if (e.tick > t) t = e.tick;
            return t;
        }

        Segment copy() {
            Segment s = new Segment();
            s.name = name; s.markerText = markerText == null ? null : markerText.clone();
            s.length = length; s.raw = raw == null ? null : raw.clone();
            for (RawEvent e : events) s.events.add(e.copy());
            return s;
        }
    }

    public static final class Note {
        public int tick, dur, key, vel;
        public Note(int tick, int dur, int key, int vel) { this.tick = tick; this.dur = dur; this.key = key; this.vel = vel; }
    }

    public static final class ChannelSetup {
        public int bankMsb, bankLsb, program, volume = 100, pan = 64, reverb = 40, chorus = 0;
    }

    private static final class State {
        int resolution;
        List<Segment> segs = new ArrayList<>();
        List<Casm.Chunk> trailer = new ArrayList<>();
        Casm casm;
        java.util.TreeMap<String, String> info;
    }

    /** Datos solo de la app: "seccion|canal" = origen, "n|canal" = nombre propio. Con deshacer. */
    final java.util.TreeMap<String, String> info = new java.util.TreeMap<>();

    /** Junta los ultimos n pasos de deshacer en uno. */
    void mergeUndo(int n) { while (n-- > 1 && !undo.isEmpty()) undo.remove(undo.size() - 1); }

    // ---------- datos ----------
    int resolution = 480;
    final List<Segment> segs = new ArrayList<>();
    /** Bloques despues de la pista (el CASM, si existe, va como chunk con tag CASM y data = casm.build()). */
    final List<Casm.Chunk> trailer = new ArrayList<>();
    Casm casm;
    private final List<State> undo = new ArrayList<>();
    private final List<State> redo = new ArrayList<>();

    public int getResolution() { return resolution; }
    public List<Segment> segments() { return segs; }
    public List<Casm.Chunk> trailerChunks() { return trailer; }
    public Casm getCasm() { return casm; }

    // ---------- lectura ----------
    private static int u32(byte[] b, int p) { return Casm.u32(b, p); }
    private static int u16(byte[] b, int p) { return ((b[p] & 255) << 8) | (b[p + 1] & 255); }
    private static String clean(String s) { return s.replace("\u0000", "").trim(); }

    static boolean isStructural(String m) {
        return m.matches("SFF.*") || m.equals("SInt") || m.matches("Main.*") || m.matches("Intro.*")
                || m.matches("Fill In.*") || m.matches("Ending.*") || m.matches("Break.*");
    }

    public static StyleProject parse(byte[] all) throws IOException {
        if (all.length < 22 || !new String(all, 0, 4, StandardCharsets.ISO_8859_1).equals("MThd"))
            throw new IOException("No es un archivo MIDI/STY (falta MThd)");
        int headLen = Math.max(6, u32(all, 4));
        int fmt = u16(all, 8), div = u16(all, 12);
        if (fmt > 1 || (div & 0x8000) != 0 || div == 0) throw new IOException("Formato de tiempo no compatible");
        int trackPos = headLen + 8;
        if (trackPos + 8 > all.length || !new String(all, trackPos, 4, StandardCharsets.ISO_8859_1).equals("MTrk"))
            throw new IOException("Falta la pista MTrk");
        int declared = u32(all, trackPos + 4);
        int start = trackPos + 8;

        StyleProject p = new StyleProject();
        p.resolution = div;
        Segment cur = new Segment();
        int curStartAbs = 0, curRawStart = start, abs = 0, pos = start, run = -1;
        boolean endFound = false, segRun = false;
        boolean inheritedUsed = false;
        p.segs.add(cur);
        while (pos < all.length) {
            int evStart = pos;
            int delta = 0, n = 0, b;
            do {
                if (pos >= all.length) throw new IOException("Pista MIDI cortada");
                b = all[pos++] & 255;
                delta = (delta << 7) | (b & 127);
            } while ((b & 128) != 0 && ++n < 4);
            int bodyStart = pos;
            if (pos >= all.length) throw new IOException("Pista MIDI cortada");
            abs += delta;
            int st = all[pos] & 255;
            boolean explicitStatus = st >= 128;
            RawEvent e = new RawEvent();
            if (st < 128) {
                if (run < 128 || run > 239) throw new IOException("Evento MIDI no valido");
                if (!segRun) inheritedUsed = true;
                st = run;
            } else {
                pos++;
            }
            if (st >= 0x80 && st <= 0xEF) {
                e.status = st;
                int need = (st >> 4 == 12 || st >> 4 == 13) ? 1 : 2;
                if (pos + need > all.length) throw new IOException("Pista MIDI cortada");
                e.d1 = all[pos++] & 127;
                if (need == 2) e.d2 = all[pos++] & 127;
                run = st;
                if (explicitStatus) segRun = true;
            } else if (st == 0xFF) {
                if (pos >= all.length) throw new IOException("Pista MIDI cortada");
                e.status = 0xFF;
                e.type = all[pos++] & 255;
                int len = 0; n = 0;
                do {
                    if (pos >= all.length) throw new IOException("Pista MIDI cortada");
                    b = all[pos++] & 255;
                    len = (len << 7) | (b & 127);
                } while ((b & 128) != 0 && ++n < 4);
                if (len < 0 || pos + len > all.length) throw new IOException("Pista MIDI cortada");
                e.data = Arrays.copyOfRange(all, pos, pos + len);
                pos += len;
                if (e.type == 0x2F) {
                    cur.length = abs - curStartAbs;
                    cur.raw = Arrays.copyOfRange(all, curRawStart, evStart);
                    if (inheritedUsed) cur.raw = null;
                    endFound = true;
                    break;
                }
            } else if (st == 0xF0 || st == 0xF7) {
                e.status = st;
                int len = 0; n = 0;
                do {
                    if (pos >= all.length) throw new IOException("Pista MIDI cortada");
                    b = all[pos++] & 255;
                    len = (len << 7) | (b & 127);
                } while ((b & 128) != 0 && ++n < 4);
                if (len < 0 || pos + len > all.length) throw new IOException("Pista MIDI cortada");
                e.data = Arrays.copyOfRange(all, pos, pos + len);
                pos += len;
            } else {
                throw new IOException("Evento MIDI no valido");
            }
            if (e.status == 0xFF && e.type == 6) {
                String name = clean(new String(e.data, StandardCharsets.ISO_8859_1));
                if (isStructural(name)) {
                    cur.length = abs - curStartAbs;
                    cur.raw = Arrays.copyOfRange(all, curRawStart, evStart);
                    if (inheritedUsed) cur.raw = null;
                    Segment s = new Segment();
                    s.name = name;
                    s.markerText = e.data;
                    p.segs.add(s);
                    cur = s;
                    curStartAbs = abs;
                    curRawStart = bodyStart;
                    segRun = false;
                    inheritedUsed = false;
                    continue;
                }
            }
            e.tick = abs - curStartAbs;
            cur.events.add(e);
        }
        if (!endFound) {
            cur.length = abs - curStartAbs;
            cur.raw = null;
        }
        // bloques posteriores
        int parsedEnd = pos;
        int declaredEnd = start + declared;
        int cp = parsedEnd;
        if (declaredEnd >= parsedEnd && declaredEnd + 8 <= all.length
                && new String(all, declaredEnd, 4, StandardCharsets.ISO_8859_1).matches("[A-Za-z0-9 ]{4}")) cp = declaredEnd;
        while (cp + 8 <= all.length) {
            int size = u32(all, cp + 4);
            if (size < 0) break;
            int end = ((long) cp + 8 + size > all.length) ? all.length : cp + 8 + size;
            Casm.Chunk c = new Casm.Chunk(Casm.tag(all, cp), Arrays.copyOfRange(all, cp + 8, end));
            if (c.tag.equals("CASM") && p.casm == null) p.casm = Casm.parse(c.data);
            p.trailer.add(c);
            cp = end;
        }
        return p;
    }

    public byte[] toBytes() { return StyWriter.write(this); }

    // ---------- crear ----------
    public static StyleProject createEmpty(String firstSection, int bpm, int num, int den, int bars) {
        StyleProject p = new StyleProject();
        Segment pre = new Segment();
        p.segs.add(pre);
        Segment head = new Segment();
        head.name = "SFF1";
        head.markerText = "SFF1".getBytes(StandardCharsets.ISO_8859_1);
        p.segs.add(head);
        Segment sint = new Segment();
        sint.name = "SInt";
        sint.markerText = "SInt".getBytes(StandardCharsets.ISO_8859_1);
        p.segs.add(sint);
        p.setTempoRaw(bpm);
        p.setTimeSigRaw(num, den);
        int[] prog = {0, 0, 33, 4, 24, 89, 56, 40};
        for (int ch = FIRST_CH; ch <= LAST_CH; ch++) {
            ChannelSetup cs = new ChannelSetup();
            boolean drums = ch == 8 || ch == 9;
            cs.bankMsb = drums ? 127 : 0;
            cs.program = prog[ch - FIRST_CH];
            cs.volume = drums ? 100 : 90;
            p.writeSetup(ch, cs);
        }
        p.addSectionRaw(firstSection, Math.max(1, bars));
        p.ensureDefaultControls(firstSection);
        return p;
    }

    // ---------- secciones ----------
    public int barTicks() {
        int[] ts = getTimeSig();
        return Math.max(1, resolution * 4 * ts[0] / ts[1]);
    }

    private Segment find(String name) {
        for (Segment s : segs) if (name.equals(s.name)) return s;
        return null;
    }

    public List<String> sectionNames() {
        List<String> out = new ArrayList<>();
        for (Segment s : segs) if (s.isSection()) out.add(s.name);
        return out;
    }

    public boolean hasSection(String name) { return find(name) != null && find(name).isSection(); }

    public int getSectionBars(String name) {
        Segment s = find(name);
        return s == null ? 0 : Math.max(1, (s.length + barTicks() - 1) / barTicks());
    }

    public static int canonIndex(String name) {
        for (int i = 0; i < CANON.length; i++) if (CANON[i].equals(name)) return i;
        return 1000;
    }

    void addSectionRaw(String name, int bars) {
        Segment s = new Segment();
        s.name = name;
        s.markerText = name.getBytes(StandardCharsets.ISO_8859_1);
        s.length = bars * barTicks();
        int pos = segs.size();
        int ci = canonIndex(name);
        // despues de la ultima seccion con indice canonico menor; las demas se mantienen
        int lastLess = -1;
        for (int i = 0; i < segs.size(); i++) {
            Segment o = segs.get(i);
            if (o.isSection() && canonIndex(o.name) <= ci) lastLess = i;
        }
        if (lastLess >= 0) pos = lastLess + 1;
        else {
            pos = 0;
            for (int i = 0; i < segs.size(); i++) if (!segs.get(i).isSection()) pos = i + 1;
        }
        segs.add(pos, s);
    }

    private int batchDepth = 0;

    /** Turno 4: agrupa varios cambios en un solo paso de deshacer (por ejemplo "todos los canales"). */
    public void batch(Runnable r) {
        if (batchDepth == 0) edit();
        batchDepth++;
        try { r.run(); } finally { batchDepth--; }
    }

    void edit() {
        if (batchDepth > 0) return;
        undo.add(snapshot());
        if (undo.size() > MAX_UNDO) undo.remove(0);
        redo.clear();
    }

    public void addSection(String name, int bars) {
        if (hasSection(name)) return;
        edit();
        addSectionRaw(name, Math.max(1, bars));
        if (casm != null) ensureDefaultControls(name);
    }

    public void removeSection(String name) {
        Segment s = find(name);
        if (s == null || !s.isSection()) return;
        edit();
        segs.remove(s);
        if (casm != null) { casm.removeSection(name); syncCasm(); }
    }

    /** Copia notas, controles y CASM de una seccion a otra (la crea si no existe). */
    public void copySection(String from, String to) {
        Segment src = find(from);
        if (src == null || !src.isSection() || from.equals(to)) return;
        edit();
        Segment dst = find(to);
        if (dst == null) { addSectionRaw(to, 1); dst = find(to); }
        dst.events.clear();
        for (RawEvent e : src.events) dst.events.add(e.copy());
        dst.length = src.length;
        dst.raw = null;
        if (casm != null) { casm.copySection(from, to); ensureDefaultControls(to); }
    }

    /** Borra las notas de la seccion (deja controles de voz/CC). */
    public void clearSection(String name) {
        Segment s = find(name);
        if (s == null) return;
        edit();
        s.events.removeIf(RawEvent::isNote);
        s.raw = null;
    }

    public void setSectionBars(String name, int bars) {
        Segment s = find(name);
        if (s == null || !s.isSection()) return;
        edit();
        s.length = Math.max(1, bars) * barTicks();
        s.events.removeIf(e -> e.isNoteOn() && e.tick >= s.length);
        for (RawEvent e : s.events) if (e.tick > s.length) e.tick = s.length;
        s.raw = null;
    }

    // ---------- tempo y compas ----------
    private RawEvent findMeta(int type) {
        for (Segment s : segs) for (RawEvent e : s.events) if (e.isMeta() && e.type == type) return e;
        return null;
    }

    public int getTempo() {
        RawEvent e = findMeta(0x51);
        if (e == null || e.data.length < 3) return 120;
        int mpqn = ((e.data[0] & 255) << 16) | ((e.data[1] & 255) << 8) | (e.data[2] & 255);
        return mpqn <= 0 ? 120 : Math.round(60000000f / mpqn);
    }

    private void setTempoRaw(int bpm) {
        int mpqn = 60000000 / Math.max(20, Math.min(300, bpm));
        byte[] d = {(byte) (mpqn >> 16), (byte) (mpqn >> 8), (byte) mpqn};
        RawEvent e = findMeta(0x51);
        if (e == null) { segs.get(0).events.add(0, RawEvent.meta(0, 0x51, d)); segs.get(0).raw = null; }
        else { e.data = d; markAllDirtyWith(0x51); }
    }

    public void setTempo(int bpm) { edit(); setTempoRaw(bpm); }

    private void markAllDirtyWith(int metaType) {
        for (Segment s : segs) for (RawEvent e : s.events) if (e.isMeta() && e.type == metaType) s.raw = null;
    }

    /** {numerador, denominador}. */
    public int[] getTimeSig() {
        RawEvent e = findMeta(0x58);
        if (e == null || e.data.length < 2) return new int[]{4, 4};
        return new int[]{Math.max(1, e.data[0] & 255), 1 << Math.min(6, e.data[1] & 255)};
    }

    private void setTimeSigRaw(int num, int den) {
        int dd = Integer.numberOfTrailingZeros(Math.max(1, Math.min(64, den)));
        byte[] d = {(byte) Math.max(1, num), (byte) dd, 24, 8};
        RawEvent e = findMeta(0x58);
        if (e == null) { segs.get(0).events.add(RawEvent.meta(0, 0x58, d)); segs.get(0).raw = null; }
        else { e.data = d; markAllDirtyWith(0x58); }
    }

    public void setTimeSig(int num, int den) { edit(); setTimeSigRaw(num, den); }

    // ---------- notas ----------
    public List<Note> getNotes(String section, int ch) {
        Segment s = find(section);
        List<Note> out = new ArrayList<>();
        if (s == null) return out;
        List<Note>[] open = new List[128];
        for (RawEvent e : s.events) {
            if (!e.isNote() || e.ch() != ch) continue;
            if (e.isNoteOn()) {
                Note n = new Note(e.tick, -1, e.d1, e.d2);
                if (open[e.d1] == null) open[e.d1] = new ArrayList<>();
                open[e.d1].add(n);
                out.add(n);
            } else if (open[e.d1] != null && !open[e.d1].isEmpty()) {
                Note n = open[e.d1].remove(0);
                n.dur = Math.max(1, e.tick - n.tick);
            }
        }
        for (Note n : out) if (n.dur < 0) n.dur = Math.max(1, s.length - n.tick);
        Collections.sort(out, Comparator.comparingInt((Note n) -> n.tick).thenComparingInt(n -> n.key));
        return out;
    }

    public void setNotes(String section, int ch, List<Note> notes) {
        Segment s = find(section);
        if (s == null) return;
        edit();
        s.events.removeIf(e -> e.isNote() && e.ch() == ch);
        for (Note n : notes) {
            if (n.tick < 0 || n.tick >= s.length) continue;
            int end = Math.max(n.tick + 1, Math.min(s.length, n.tick + n.dur));
            s.events.add(RawEvent.channel(n.tick, 9, ch, n.key, Math.max(1, Math.min(127, n.vel))));
            s.events.add(RawEvent.channel(end, 8, ch, n.key, 0));
        }
        sortEvents(s);
        s.raw = null;
    }

    static void sortEvents(Segment s) {
        // estable: por tick; en empate, apagados antes y encendidos despues del resto
        Collections.sort(s.events, Comparator.comparingInt((RawEvent e) -> e.tick).thenComparingInt(e -> e.isNoteOff() ? 0 : e.isNoteOn() ? 2 : 1));
    }

    // ---------- voz / volumen / paneo / envios (SInt) ----------
    private RawEvent findCc(Segment s, int ch, int cc) {
        for (RawEvent e : s.events) if (e.isCc(cc) && e.ch() == ch) return e;
        return null;
    }

    private RawEvent findProg(Segment s, int ch) {
        for (RawEvent e : s.events) if (e.isProgram() && e.ch() == ch) return e;
        return null;
    }

    Segment setupSegment() {
        Segment s = find("SInt");
        if (s != null) return s;
        s = new Segment();
        s.name = "SInt";
        s.markerText = "SInt".getBytes(StandardCharsets.ISO_8859_1);
        int pos = 1;
        for (int i = 0; i < segs.size(); i++) if (segs.get(i).name != null && segs.get(i).name.startsWith("SFF")) pos = i + 1;
        segs.add(Math.min(pos, segs.size()), s);
        return s;
    }

    public ChannelSetup getSetup(int ch) {
        ChannelSetup cs = new ChannelSetup();
        for (Segment s : segs) {
            if (s.isSection()) continue;
            RawEvent e;
            if ((e = findCc(s, ch, 0)) != null) cs.bankMsb = e.d2;
            if ((e = findCc(s, ch, 32)) != null) cs.bankLsb = e.d2;
            if ((e = findProg(s, ch)) != null) cs.program = e.d1;
            if ((e = findCc(s, ch, 7)) != null) cs.volume = e.d2;
            if ((e = findCc(s, ch, 10)) != null) cs.pan = e.d2;
            if ((e = findCc(s, ch, 91)) != null) cs.reverb = e.d2;
            if ((e = findCc(s, ch, 93)) != null) cs.chorus = e.d2;
        }
        return cs;
    }

    private void put(int ch, int cc, int val) {
        for (Segment s : segs) {
            if (s.isSection()) continue;
            RawEvent e = findCc(s, ch, cc);
            if (e != null) { e.d2 = val & 127; s.raw = null; return; }
        }
        Segment s = setupSegment();
        s.events.add(RawEvent.channel(0, 11, ch, cc, val));
        s.raw = null;
    }

    private void writeSetup(int ch, ChannelSetup cs) {
        // orden recomendado: banco, programa y luego volumen, paneo, envios
        put(ch, 0, cs.bankMsb);
        put(ch, 32, cs.bankLsb);
        boolean prog = false;
        for (Segment s : segs) {
            if (s.isSection()) continue;
            RawEvent e = findProg(s, ch);
            if (e != null) { e.d1 = cs.program & 127; s.raw = null; prog = true; break; }
        }
        if (!prog) { Segment s = setupSegment(); s.events.add(RawEvent.channel(0, 12, ch, cs.program, 0)); s.raw = null; }
        put(ch, 7, cs.volume);
        put(ch, 10, cs.pan);
        put(ch, 91, cs.reverb);
        put(ch, 93, cs.chorus);
    }

    public void setSetup(int ch, ChannelSetup cs) { edit(); writeSetup(ch, cs); }

    // ---------- CASM por canal ----------
    public byte[] getControl(String section, int ch) {
        return casm == null ? null : casm.controlFor(section, ch);
    }

    public void setControl(String section, int ch, byte[] ctab) {
        edit();
        ensureCasm();
        casm.setControl(section, ch, ctab);
        syncCasm();
    }

    /** Crea la tabla por defecto de los 8 canales de una seccion que aun no tiene CASM. */
    public void ensureDefaultControls(String section) {
        ensureCasm();
        for (int ch = FIRST_CH; ch <= LAST_CH; ch++) {
            if (casm.controlFor(section, ch) == null) casm.setControl(section, ch, Casm.defaultCtab(ch));
        }
        syncCasm();
    }

    private void ensureCasm() {
        if (casm == null) {
            casm = new Casm();
            trailer.add(new Casm.Chunk("CASM", new byte[0]));
        }
    }

    /** Deja el bloque CASM del trailer igual al modelo (se llama tras cada cambio del CASM). */
    void syncCasm() {
        if (casm == null) return;
        for (Casm.Chunk c : trailer) if (c.tag.equals("CASM")) { c.data = casm.build(); return; }
        trailer.add(new Casm.Chunk("CASM", casm.build()));
    }

    // ---------- deshacer / rehacer ----------
    private State snapshot() {
        State st = new State();
        st.resolution = resolution;
        st.info = new java.util.TreeMap<>(info);
        for (Segment s : segs) st.segs.add(s.copy());
        for (Casm.Chunk c : trailer) st.trailer.add(c.copy());
        st.casm = casm == null ? null : casm.copy();
        return st;
    }

    private void restore(State st) {
        resolution = st.resolution;
        segs.clear(); segs.addAll(st.segs);
        trailer.clear(); trailer.addAll(st.trailer);
        casm = st.casm;
        info.clear(); info.putAll(st.info);
    }

    public boolean canUndo() { return !undo.isEmpty(); }
    public boolean canRedo() { return !redo.isEmpty(); }

    public void undo() {
        if (undo.isEmpty()) return;
        redo.add(snapshot());
        restore(undo.remove(undo.size() - 1));
    }

    public void redo() {
        if (redo.isEmpty()) return;
        undo.add(snapshot());
        restore(redo.remove(redo.size() - 1));
    }

    // ---------- One Touch Settings (Turno 4) ----------
    /** Cuerpo del bloque OTSc, o null si el estilo no tiene. */
    public byte[] getOtsBody() {
        for (Casm.Chunk c : trailer) if (c.tag.equals("OTSc")) return c.data.clone();
        return null;
    }

    /** Guarda el cuerpo de OTSc (un paso de deshacer). Lo demas del trailer no se toca. */
    public void setOtsBody(byte[] body) {
        edit();
        for (Casm.Chunk c : trailer) if (c.tag.equals("OTSc")) { c.data = body.clone(); return; }
        int pos = trailer.size();
        for (int i = 0; i < trailer.size(); i++) if (trailer.get(i).tag.equals("CASM")) pos = i + 1;
        trailer.add(pos, new Casm.Chunk("OTSc", body.clone()));
    }

    public java.util.List<net.duceng.midi.OtsReader.Ots> getOts() {
        byte[] b = getOtsBody();
        return b == null ? new ArrayList<>() : net.duceng.midi.OtsReader.parse(b, 0, b.length);
    }
}
