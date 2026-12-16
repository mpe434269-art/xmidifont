package net.duceng.midi;

import android.util.Log;
import android.util.SparseArray;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.TreeSet;
import net.duceng.xmidi.util.Chords;

/* JADX INFO: loaded from: classes7.dex */
public class StySection {
    public static final byte Bass = 10;
    public static final byte Chord1 = 11;
    public static final byte Chord2 = 12;
    public static final byte Pad = 13;
    public static final byte Phrase1 = 14;
    public static final byte Phrase2 = 15;
    public static final byte RhythmMain = 9;
    public static final byte RhythmSub = 8;
    private String name;
    private static final byte[] SCALE_MAJOR = {0, 2, 4, 5, 7, 9, 11};
    private static final byte[] SCALE_DORIAN = {0, 2, 3, 5, 7, 9, 10};
    private static final byte[] SCALE_MIXO = {0, 2, 4, 5, 7, 9, 10};
    private static final byte[] SCALE_MELMIN = {0, 2, 3, 5, 7, 9, 11};
    private static final byte[] SCALE_HARMIN = {0, 2, 3, 5, 7, 8, 11};
    private ArrayList<MidiEvent> events = new ArrayList<>();
    private SparseArray<StyControl> controls = new SparseArray<>();
    private ArrayList<TreeSet<EventChannel>> bars = new ArrayList<>();

    static boolean xmPlays(EventChannel eventChannel, StyControl styControl, Chords.Chord chord) {
        if (eventChannel.type != 9 || eventChannel.value2 <= 0 || styControl == null || chord == null) {
            return true;
        }
        byte[] bArr = styControl.noteMute;
        int i2 = ((bArr[0] & Phrase2) << 8) | (bArr[1] & 255);
        if (i2 != 0 && i2 != 4095 && ((i2 >> chord.root) & 1) == 0) {
            return false;
        }
        // Mascara de tipos de acorde (34 bits, 5 bytes big-endian): bit n = el canal suena con el tipo n.
        byte[] bArr2 = styControl.chordMute;
        long mask = 0;
        for (int k = 0; k < 5; k++) {
            mask = (mask << 8) | ((long) (bArr2[k] & 255));
        }
        mask &= 0x3FFFFFFFFL;
        if (mask == 0 || mask == 0x3FFFFFFFFL) {
            return true;
        }
        // La app maneja 4 familias de acordes: mayor, menor, septima y m7.
        int[] yamahaType = {0, 8, 19, 10};
        int yt = chord.type >= 0 ? chord.type : yamahaType[Math.max(0, Math.min(3, chord.id / 12))];
        return ((mask >> yt) & 1) != 0;
    }

    protected StySection(String n) {
        this.name = n;
    }

    public String getName() {
        return this.name;
    }

    protected ArrayList<MidiEvent> getEvents() {
        return this.events;
    }

    protected SparseArray<StyControl> getControls() {
        return this.controls;
    }

    protected void setControls(SparseArray<StyControl> sc) {
        this.controls = sc;
    }

    public int getLastTick() {
        return this.events.get(this.events.size() - 1).tick;
    }

    protected void init(StyFile sf) {
        byte b;
        byte b2;
        int res = sf.getResolution();
        int barTick = sf.getBarTicks();
        int maxTick = 0;
        for (MidiEvent e : this.events) {
            if ((e instanceof EventChannel) && e.tick > maxTick) {
                maxTick = e.tick;
            }
        }
        int nBars = Math.max(1, ((maxTick + barTick) - 1) / barTick);
        ArrayList<ArrayList<EventChannel>> i_bars = new ArrayList<>();
        for (int i = 0; i < nBars; i++) {
            i_bars.add(new ArrayList<>());
        }
        Iterator<MidiEvent> it = this.events.iterator();
        while (true) {
            b = 9;
            b2 = 8;
            if (!it.hasNext()) {
                break;
            }
            MidiEvent e2 = it.next();
            if (e2 instanceof EventChannel) {
                EventChannel ec = (EventChannel) e2;
                boolean isOff = ec.type == 8 || (ec.type == 9 && ec.value2 == 0);
                int i2 = ec.tick;
                int bi = isOff ? Math.max(0, (i2 - 1) / barTick) : i2 / barTick;
                if (bi > nBars - 1) {
                    bi = nBars - 1;
                }
                ec.tick = Math.max(0, Math.min(barTick - 1, ec.tick - (bi * barTick)));
                i_bars.get(bi).add(ec);
            }
        }
        int idxBar = 0;
        while (idxBar < i_bars.size()) {
            ArrayList<EventChannel> barNow = i_bars.get(idxBar);
            TreeSet<EventChannel> nbar = new TreeSet<>();
            int idxNow = 0;
            while (idxNow < barNow.size()) {
                EventChannel on = barNow.get(idxNow);
                if (on.type != b || on.value2 <= 0) {
                    res = res;
                } else {
                    boolean find = false;
                    int idxFind = idxNow + 1;
                    while (idxFind < barNow.size()) {
                        EventChannel off = barNow.get(idxFind);
                        if ((off.type != b2 && (off.type != 9 || off.value2 != 0)) || off.channel != on.channel || off.value1 != on.value1) {
                            idxFind++;
                            b2 = 8;
                        } else {
                            if (off.tick - on.tick < res / 16) {
                                off.tick = Math.min(barTick - 1, (on.tick + (res / 8)) - 1);
                            }
                            find = true;
                            off.type = (byte) 8;
                            nbar.add(on);
                            nbar.add(off);
                            barNow.remove(idxFind);
                            barNow.remove(idxNow);
                            idxNow--;
                            break;
                        }
                    }
                    if (find) {
                        res = res;
                    } else {
                        EventChannel ecoff = new EventChannel(barTick - 1, (byte) 8, on.channel, on.value1, (byte) 0);
                        ecoff.carry = (byte) 1;
                        if (idxBar < i_bars.size() - 1 && on.channel != 8 && on.channel != 9 && offFollows(i_bars, idxBar + 1, on)) {
                            EventChannel econ = new EventChannel(0, (byte) 9, on.channel, on.value1, on.value2);
                            econ.carry = (byte) 2;
                            i_bars.get(idxBar + 1).add(0, econ);
                        }
                        nbar.add(on);
                        barNow.remove(idxNow);
                        idxNow--;
                        nbar.add(ecoff);
                    }
                }
                idxNow++;
                res = res;
                b = 9;
                b2 = 8;
            }
            int res2 = res;
            for (EventChannel rest : barNow) {
                if (rest.type != 9 && rest.type != 8) {
                    nbar.add(rest);
                }
            }
            this.bars.add(nbar);
            idxBar++;
            res = res2;
            b = 9;
            b2 = 8;
        }
        Log.i("XMidi", "Section:" + this.name + " bars: " + this.bars.size());
    }

    /** La nota solo continua en compases siguientes si su note-off llega en alguno de ellos antes de un nuevo note-on de la misma nota
     *  (notas largas de cuerdas/pads pueden durar varios compases). Sin note-off no se re-dispara: evitaba golpes dobles. */
    private static boolean offFollows(ArrayList<ArrayList<EventChannel>> bars, int from, EventChannel on) {
        for (int bi = from; bi < bars.size(); bi++) {
            for (EventChannel e : bars.get(bi)) {
                if (e.carry != 0 || e.channel != on.channel || e.value1 != on.value1) {
                    continue;
                }
                if (e.getType() == 8 || (e.getType() == 9 && e.value2 == 0)) {
                    return true;
                }
                if (e.getType() == 9) {
                    return false;
                }
            }
        }
        return false;
    }

    public int sizeBars() {
        return this.bars.size();
    }

    public ArrayList<EventChannel> getEvents(int idx) {
        return getEvents(idx, null);
    }

    public static boolean isRhythmChannel(int ch) {
        return ch == 8 || ch == 9;
    }

    public int getRetriggerRule(int channel) {
        StyControl sc = null;
        for (int i = 0; i < this.controls.size(); i++) {
            StyControl c = this.controls.valueAt(i);
            if (routeDest(this.controls.keyAt(i), c) == channel) {
                sc = c; // el canal que llega al sintetizador es el DESTINO de la tabla CASM
                break;
            }
        }
        if (sc == null) {
            sc = this.controls.get(channel);
        }
        if (sc == null) {
            return 1;
        }
        return sc.retriggerRule;
    }

    public int getBarTicks(StyFile sf) {
        return sf.getBarTicks();
    }

    private static boolean contains(byte[] a, int v) {
        for (byte b : a) {
            if (b == v) {
                return true;
            }
        }
        return false;
    }

    private static final byte[] SCALE_AEOLIAN = {0, 2, 3, 5, 7, 8, 10};

    /**
     * Turno 4: con NTR = Guitar y NTT = All Purpose (valor 0 en SFF2) las notas se llevan al acorde, como hace un teclado Yamaha.
     * Por defecto esta apagado para no cambiar el sonido de los estilos que ya suenan en la pantalla de ritmos;
     * el Style Creator lo enciende mientras esta abierto.
     */
    public static volatile boolean GUITAR_ALL_PURPOSE_FOLLOWS_CHORD = false;

    private static byte[] scaleFor(int ntt, boolean minorFamily, boolean dominant) {
        return scaleFor(ntt, minorFamily, dominant, false);
    }

    /** SFF2 (Ctb2): 3-4 menor melodica, 5-6 menor armonica, 7-8 menor natural, 9-10 dorica. SFF1 (Ctab): 4 melodica, 5 armonica. */
    private static byte[] scaleFor(int ntt, boolean minorFamily, boolean dominant, boolean sff2) {
        if (!minorFamily) {
            return dominant ? SCALE_MIXO : SCALE_MAJOR;
        }
        if (sff2) {
            if (ntt == 3 || ntt == 4) {
                return SCALE_MELMIN;
            }
            if (ntt == 5 || ntt == 6) {
                return SCALE_HARMIN;
            }
            if (ntt == 7 || ntt == 8) {
                return SCALE_AEOLIAN;
            }
            return SCALE_DORIAN;
        }
        if (ntt == 4) {
            return SCALE_MELMIN;
        }
        return ntt == 5 ? SCALE_HARMIN : SCALE_DORIAN;
    }

    private static boolean sourceIsMinor(int chordType) {
        return chordType >= 8 && chordType <= 18;
    }

    private static boolean sourceIsDominant(int chordType) {
        return chordType >= 19 && chordType <= 27;
    }

    /* JADX WARN: Code duplicated, block: B:102:0x00f1 */
    /* JADX WARN: Code duplicated, block: B:104:0x00ec */
    /* JADX WARN: Code duplicated, block: B:72:0x00c5 */
    /* JADX WARN: Code duplicated, block: B:75:0x00e6 */
    /* JADX WARN: Code duplicated, block: B:77:0x00ea */
    /* JADX WARN: Code duplicated, block: B:80:0x00f3 */
    static int transposeNote(int note, StyControl sc0, Chords.Chord chord) {
        StyControl sc = sc0.forNote(note);
        if (sc.noteRule == 2 && note >= 84) {
            return note; // MegaVoice guitarra: las teclas altas son articulaciones/efectos, no se transponen
        }
        boolean guitarChord = GUITAR_ALL_PURPOSE_FOLLOWS_CHORD && sc.noteRule == 2 && sc.noteTable == 0;
        if (sc.noteTable == 0 && sc.noteRule != 0 && !guitarChord) {
            return note; // Bypass + Root Fixed: el patron se usa tal cual (bateria, efectos). Bypass + Root Transposition (intros/endings) solo se desplaza por la tonica
        }
        int idx;
        byte srcChordIdx2 = (sc.chord < 0 || sc.chord >= Chords.CBASES.length) ? (byte) 2 : sc.chord;
        byte[] srcTones = Chords.CBASES[srcChordIdx2];
        byte[] bArr = chord.chords != null ? chord.chords : Chords.CBASES[0];
        boolean tgtMinor = chord.id / 12 == 1 || chord.id / 12 == 3;
        boolean tgtDominant = chord.id / 12 == 2;
        int srcRoot = sc.root & 255;
        if (srcRoot > 11) {
            srcRoot = 0;
        }
        byte tgtRoot = chord.root;
        int shift = (((tgtRoot - srcRoot) % 12) + 12) % 12;
        if (sc.noteRule == 1 || sc.noteRule == 2) {
            if (shift > 6) {
                shift -= 12;
            }
        } else if (shift > sc.highkey) {
            shift -= 12;
        }
        int delta = 0;
        if (sc.noteTable != 0 || guitarChord) {
            int rel = (((note - srcRoot) % 12) + 12) % 12;
            int idx2 = -1;
            int i2 = 0;
            while (true) {
                if (i2 >= srcTones.length) {
                    idx = idx2;
                    break;
                }
                if (srcTones[i2] % 12 == rel && (idx2 < 0 || srcTones[i2] < 12)) {
                    idx2 = i2;
                    if (srcTones[i2] < 12) {
                        idx = idx2;
                        break;
                    }
                }
                i2++;
            }
            if (idx >= 0) {
                int tgtTone = bArr[Math.min(idx, bArr.length - 1)];
                if (idx >= bArr.length) {
                    tgtTone += 12;
                }
                delta = tgtTone - srcTones[idx];
                while (delta > 6) {
                    delta -= 12;
                }
                while (delta < -6) {
                    delta += 12;
                }
            } else {
                byte[] srcScale = scaleFor(1, sourceIsMinor(srcChordIdx2), sourceIsDominant(srcChordIdx2));
                byte[] tgtScale = scaleFor(sc.noteTable, tgtMinor, tgtDominant, sc.v2);
                int deg = -1;
                for (int k = 0; k < srcScale.length; k++) {
                    if (srcScale[k] <= rel) {
                        deg = k;
                    }
                }
                if (deg >= 0 && deg < tgtScale.length) {
                    delta = tgtScale[deg] - srcScale[deg];
                }
            }
        }
        int out = note + shift + delta;
        if (sc.bassOn && chord.bass >= 0 && chord.bass != chord.root && ((((out - chord.root) % 12) + 12) % 12) == 0) {
            // Acorde con bajo distinto (C/E): la pista de bajo cambia la fundamental por la nota del bajo, la mas cercana.
            int d = ((((chord.bass - chord.root) % 12) + 12) % 12);
            out += d > 6 ? d - 12 : d;
        }
        int lo = sc.lowLimit & 255;
        int hi = sc.highLimit & 255;
        if (hi > 127) {
            hi = 127;
        }
        if (hi >= lo + 11) {
            while (out > hi) {
                out -= 12;
            }
            while (out < lo) {
                out += 12;
            }
        }
        return Math.max(0, Math.min(127, out));
    }

    private static boolean isSetupEvent(EventChannel e) {
        return (e.type == 11 || e.type == 12) && e.tick <= 2;
    }

    private ArrayList<EventChannel> initEvents = new ArrayList<>();
    private int[] srcNotes;

    protected void setInitEvents(ArrayList<EventChannel> l) {
        this.initEvents = l == null ? new ArrayList<EventChannel>() : l;
    }

    /** Canal destino (0-based) al que va una pista fuente segun la tabla CASM. Las fuentes 8/9 (ritmo) sin destino de ritmo conservan su canal. */
    static int routeDest(int src, StyControl sc) {
        int d = sc.destination;
        if (isRhythmChannel(src)) {
            return (d == 8 || d == 9) ? d : src;
        }
        return d;
    }

    /** true si la pista va a las partes de ritmo (Sub Rhythm 9 / Rhythm 10): suena sin acorde y sin transposicion. */
    static boolean isRhythmRoute(int src, StyControl sc) {
        int d = routeDest(src, sc);
        return d == 8 || d == 9;
    }

    /** Estado de voz de un canal fuente: banco, programa y controladores. */
    private static final class VoiceState {
        int msb = -1;
        int lsb = -1;
        int prog = -1;
        final java.util.TreeMap<Integer, Integer> cc = new java.util.TreeMap<>();

        void apply(EventChannel e) {
            if (e.type == 12) {
                this.prog = e.value1 & 127;
            } else if (e.type == 11) {
                int c = e.value1 & 127;
                int v = e.value2 & 127;
                if (c == 0) {
                    this.msb = v;
                } else if (c == 32) {
                    this.lsb = v;
                } else {
                    this.cc.put(Integer.valueOf(c), Integer.valueOf(v));
                }
            }
        }
    }

    private int[] sourceNoteCounts() {
        if (this.srcNotes == null) {
            int[] n = new int[16];
            for (TreeSet<EventChannel> bar : this.bars) {
                for (EventChannel e : bar) {
                    if (e.type == 9 && e.value2 > 0) {
                        n[e.channel & 15]++;
                    }
                }
            }
            this.srcNotes = n;
        }
        return this.srcNotes;
    }

    /**
     * Configuracion de voces de la seccion, ya traducida al canal DESTINO de la tabla CASM:
     * la configuracion inicial del estilo (SInt) de cada pista fuente + los cambios propios de la seccion,
     * y las voces propias de Yamaha (MegaVoice, etc.) traducidas a instrumentos GM.
     * Orden de salida: bancos, programas y controladores.
     */
    public ArrayList<EventChannel> getSetupEvents() {
        ArrayList<EventChannel> banks = new ArrayList<>();
        ArrayList<EventChannel> progs = new ArrayList<>();
        ArrayList<EventChannel> ctrls = new ArrayList<>();
        if (this.bars.isEmpty()) {
            return banks;
        }
        VoiceState[] v = new VoiceState[16];
        VoiceState[] base = new VoiceState[16];
        for (int i = 0; i < 16; i++) {
            v[i] = new VoiceState();
            base[i] = new VoiceState();
        }
        for (EventChannel e : this.initEvents) {
            v[e.channel & 15].apply(e);
            base[e.channel & 15].apply(e);
        }
        for (EventChannel e : this.bars.get(0)) {
            if (isSetupEvent(e)) {
                v[e.channel & 15].apply(e);
            }
        }
        int[] notes = sourceNoteCounts();
        int[] pick = new int[16];
        for (int i = 0; i < 16; i++) {
            pick[i] = -1;
        }
        for (int s = 0; s < 16; s++) {
            StyControl sc = this.controls.get(s);
            if (sc == null) {
                continue;
            }
            int d = routeDest(s, sc);
            if (d < 8 || d > 15) {
                continue;
            }
            if (pick[d] < 0 || (notes[s] > 0 && notes[pick[d]] == 0)) {
                pick[d] = s;
            }
        }
        for (int d = 8; d < 16; d++) {
            if (pick[d] < 0) {
                // sin pista fuente para este destino en la seccion: se conserva lo de siempre (la voz inicial del canal con el mismo numero)
                StyControl own = this.controls.get(d);
                if (own == null || routeDest(d, own) == d) {
                    pick[d] = d;
                }
            }
        }
        for (int d = 8; d < 16; d++) {
            int s = pick[d];
            if (s < 0) {
                continue;
            }
            VoiceState vs = v[s];
            StyControl sc = this.controls.get(s);
            boolean rhythm = d == 8 || d == 9;
            int msb = vs.msb;
            int lsb = vs.lsb;
            int prog = vs.prog;
            if (!rhythm) {
                if (msb == 127) {
                    msb = -1; // un kit de bateria en una parte melodica no se aplica (la parte conserva su instrumento)
                    lsb = -1;
                }
                if (prog >= 0) {
                    int[] r = YamahaVoices.toSynth(Math.max(0, msb), Math.max(0, lsb), prog, sc == null ? null : sc.name, d);
                    msb = r[0];
                    lsb = r[1];
                    prog = r[2];
                }
            }
            if (msb >= 0) {
                banks.add(new EventChannel(0, (byte) 11, (byte) d, (byte) 0, (byte) msb));
            }
            if (lsb >= 0) {
                banks.add(new EventChannel(0, (byte) 11, (byte) d, (byte) 32, (byte) lsb));
            }
            if (prog >= 0) {
                progs.add(new EventChannel(0, (byte) 12, (byte) d, (byte) prog, (byte) 0));
            }
            {
                // La bateria principal (parte 10) solo recibe los controladores iniciales del estilo (volumen, paneo, efectos);
                // los cambios de CC de la propia seccion en ese canal los maneja la mezcla de la app, como antes.
                VoiceState ccSrc = d == 9 ? base[s] : vs;
                for (java.util.Map.Entry<Integer, Integer> en : ccSrc.cc.entrySet()) {
                    ctrls.add(new EventChannel(0, (byte) 11, (byte) d, (byte) en.getKey().intValue(), (byte) en.getValue().intValue()));
                }
            }
        }
        banks.addAll(progs);
        banks.addAll(ctrls);
        return banks;
    }

    // ---- Voice-leading de acordes (adaptado de JJazzLab PhraseUtilities.fitChordPhrase2ChordSymbol) ----
    static boolean usesChordFit(StyControl sc, int note) {
        StyControl c = sc.forNote(note);
        if (c.noteRule == 2) {
            return note < 84;
        }
        // NTR Yamaha: 0 = Root Transposition (bajo, acordes que transponen), 1 = Root Fixed, 2 = Guitar. El voice-leading solo aplica a Root Fixed.
        return c.noteRule == 1 && (c.noteTable == 1 || c.noteTable == 2);
    }

    private static int[] chordFitMap(ArrayList<Integer> pitches, StyControl sc, Chords.Chord chord) {
        int[] map = new int[128];
        for (int i = 0; i < 128; i++) {
            map[i] = -1;
        }
        // representantes: nota mas grave de cada pitch class
        int[] rep = new int[12];
        for (int i = 0; i < 12; i++) {
            rep[i] = -1;
        }
        for (int p : pitches) {
            int pc = p % 12;
            if (rep[pc] < 0 || p < rep[pc]) {
                rep[pc] = p;
            }
        }
        ArrayList<Integer> reps = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            if (rep[i] >= 0) {
                reps.add(rep[i]);
            }
        }
        Collections.sort(reps);
        int n = reps.size();
        if (n == 0 || n > 6) {
            return map;
        }
        int[] src = new int[n];
        int[] destPc = new int[n];
        for (int i = 0; i < n; i++) {
            src[i] = reps.get(i);
            destPc[i] = ((transposeNote(src[i], sc, chord) % 12) + 12) % 12;
        }
        int[] perm = new int[n];
        for (int i = 0; i < n; i++) {
            perm[i] = destPc[i];
        }
        int[] best = null;
        int[] bestScore = {Integer.MAX_VALUE};
        int[][] holder = new int[][]{null};
        bestScore[0] = Integer.MAX_VALUE;
        permute(perm, 0, src, chord, bestScore, holder);
        best = holder[0];
        if (best == null) {
            return map;
        }
        for (int p : pitches) {
            int r = -1;
            for (int i = 0; i < n; i++) {
                if (src[i] % 12 == p % 12) {
                    r = i;
                    break;
                }
            }
            if (r >= 0) {
                map[p] = best[r] + (p - src[r]);
            }
        }
        return map;
    }

    private static void permute(int[] a, int k, int[] src, Chords.Chord chord, int[] bestScore, int[][] holder) {
        if (k == a.length) {
            for (int dir = 0; dir < 2; dir++) {
                int[] d = new int[a.length];
                int cur;
                if (dir == 0) {
                    cur = src[0];
                    while (cur % 12 != a[0]) {
                        cur--;
                    }
                } else {
                    cur = src[0];
                    while (cur % 12 != a[0]) {
                        cur++;
                    }
                }
                d[0] = cur;
                for (int i = 1; i < a.length; i++) {
                    int c = d[i - 1] + 1;
                    while (c % 12 != a[i]) {
                        c++;
                    }
                    d[i] = c;
                }
                int sc = scoreChord(src, d, chord);
                if (sc < bestScore[0]) {
                    bestScore[0] = sc;
                    holder[0] = d;
                }
            }
            return;
        }
        for (int i = k; i < a.length; i++) {
            int t = a[k];
            a[k] = a[i];
            a[i] = t;
            permute(a, k + 1, src, chord, bestScore, holder);
            t = a[k];
            a[k] = a[i];
            a[i] = t;
        }
    }

    private static int scoreChord(int[] s, int[] d, Chords.Chord chord) {
        int n = s.length;
        int score = 0;
        for (int i = 0; i < n; i++) {
            score += Math.abs(s[i] - d[i]);
        }
        int top = Math.abs(s[n - 1] - d[n - 1]);
        int low = Math.abs(s[0] - d[0]);
        score += 3 * top + low;
        if (n > 2) {
            if (d[n - 2] == d[n - 1] - 1) {
                score += 3 * n;
            }
            if (d[n - 1] - d[0] == 13) {
                score += 4 * n;
            }
            if (d[1] - d[0] >= 9 && d[0] % 12 != chord.root) {
                score += 2 * n;
            }
        }
        return score;
    }

    private static int limitFold(int out, StyControl sc) {
        int lo = sc.lowLimit & 255;
        int hi = sc.highLimit & 255;
        if (hi > 127) {
            hi = 127;
        }
        if (hi >= lo + 11) {
            while (out > hi) {
                out -= 12;
            }
            while (out < lo) {
                out += 12;
            }
        }
        return Math.max(0, Math.min(127, out));
    }

    public ArrayList<EventChannel> getEvents(int idx, Chords.Chord chord) {
        if (idx > this.bars.size() - 1 || idx < 0) {
            idx = 0;
        }
        ArrayList<EventChannel> bar = new ArrayList<>();
        if (this.bars.isEmpty()) {
            return bar;
        }
        java.util.HashMap<Integer, int[]> fitMaps = new java.util.HashMap<>();
        if (chord != null) {
            java.util.HashMap<Integer, ArrayList<Integer>> chans = new java.util.HashMap<>();
            for (EventChannel e : this.bars.get(idx)) {
                StyControl sc = this.controls.get(e.channel);
                if (sc != null && (e.type == 9 && e.value2 > 0) && !isRhythmRoute(e.channel, sc)
                        && usesChordFit(sc, e.value1) && xmPlays(e, sc, chord)) {
                    ArrayList<Integer> l = chans.get(Integer.valueOf(e.channel));
                    if (l == null) {
                        l = new ArrayList<>();
                        chans.put(Integer.valueOf(e.channel), l);
                    }
                    if (!l.contains(Integer.valueOf(e.value1))) {
                        l.add(Integer.valueOf(e.value1));
                    }
                }
            }
            for (java.util.Map.Entry<Integer, ArrayList<Integer>> en : chans.entrySet()) {
                fitMaps.put(en.getKey(), chordFitMap(en.getValue(), this.controls.get(en.getKey().intValue()), chord));
            }
        }
        for (EventChannel e : this.bars.get(idx)) {
            StyControl sc = this.controls.get(e.channel);
            if (sc != null && (idx != 0 || !isSetupEvent(e))) {
                if (isRhythmRoute(e.channel, sc)) {
                    if (e.type == 8 || e.type == 9) {
                        EventChannel ec = e.clone();
                        ec.channel = (byte) routeDest(e.channel, sc);
                        bar.add(ec);
                    }
                } else if (chord != null && xmPlays(e, sc, chord)) {
                    EventChannel ec2 = e.clone();
                    ec2.channel = sc.destination;
                    if (e.type == 8 || e.type == 9) {
                        int[] fm = fitMaps.get(Integer.valueOf(e.channel));
                        int fitted = (fm != null && usesChordFit(sc, e.value1)) ? fm[e.value1] : -1;
                        ec2.value1 = (byte) (fitted >= 0 ? limitFold(fitted, sc.forNote(e.value1)) : transposeNote(e.value1, sc, chord));
                    }
                    bar.add(ec2);
                }
            }
        }
        Collections.sort(bar, new Comparator<EventChannel>() { // from class: net.duceng.midi.StySection.1
            @Override // java.util.Comparator
            public int compare(EventChannel x, EventChannel y) {
                int i = 1;
                if (x.tick != y.tick) {
                    return x.tick < y.tick ? -1 : 1;
                }
                int rx = (x.type == 8 || (x.type == 9 && x.value2 == 0)) ? 0 : 1;
                if (y.type == 8 || (y.type == 9 && y.value2 == 0)) {
                    i = 0;
                }
                int ry = i;
                return rx - ry;
            }
        });
        return bar;
    }
}
