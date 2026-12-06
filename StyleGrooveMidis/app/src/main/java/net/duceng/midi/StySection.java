package net.duceng.midi;

import android.util.Log;
import android.util.SparseArray;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeSet;
import net.duceng.xmidi.util.Chords;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes9.dex */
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
    private static final byte[] SCALE_AEOLIAN = {0, 2, 3, 5, 7, 8, 10};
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
        byte[] bArr2 = styControl.chordMute;
        long mask = 0;
        for (int k = 0; k < 5; k++) {
            mask = (mask << 8) | ((long) (bArr2[k] & 255));
        }
        long mask2 = mask & 17179869183L;
        if (mask2 == 0 || mask2 == 17179869183L) {
            return true;
        }
        int[] yamahaType = {0, 8, 19, 10};
        int yt = chord.type >= 0 ? chord.type : yamahaType[Math.max(0, Math.min(3, chord.id / 12))];
        return ((mask2 >> yt) & 1) != 0;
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
        int maxTick;
        byte b3;
        int res = sf.getResolution();
        int barTick = sf.getBarTicks();
        int maxTick2 = 0;
        for (MidiEvent e : this.events) {
            if ((e instanceof EventChannel) && e.tick > maxTick2) {
                maxTick2 = e.tick;
            }
        }
        int i = 1;
        int nBars = Math.max(1, ((maxTick2 + barTick) - 1) / barTick);
        ArrayList<ArrayList<EventChannel>> i_bars = new ArrayList<>();
        for (int i2 = 0; i2 < nBars; i2++) {
            i_bars.add(new ArrayList<>());
        }
        Iterator<MidiEvent> it = this.events.iterator();
        while (true) {
            b = 9;
            b2 = 8;
            if (!it.hasNext()) {
                break;
            }
            int maxTick3 = maxTick2;
            MidiEvent e2 = it.next();
            if (e2 instanceof EventChannel) {
                EventChannel ec = (EventChannel) e2;
                boolean isOff = ec.type == 8 || (ec.type == 9 && ec.value2 == 0);
                int i3 = ec.tick;
                int bi = isOff ? Math.max(0, (i3 - 1) / barTick) : i3 / barTick;
                if (bi > nBars - 1) {
                    bi = nBars - 1;
                }
                ec.tick = Math.max(0, Math.min(barTick - 1, ec.tick - (bi * barTick)));
                i_bars.get(bi).add(ec);
            }
            maxTick2 = maxTick3;
            i = 1;
        }
        int idxBar = 0;
        while (idxBar < i_bars.size()) {
            ArrayList<EventChannel> barNow = i_bars.get(idxBar);
            TreeSet<EventChannel> nbar = new TreeSet<>();
            int idxNow = 0;
            while (idxNow < barNow.size()) {
                EventChannel on = barNow.get(idxNow);
                if (on.type != b) {
                    maxTick = maxTick2;
                } else if (on.value2 <= 0) {
                    maxTick = maxTick2;
                } else {
                    boolean find = false;
                    int idxFind = idxNow + 1;
                    while (true) {
                        maxTick = maxTick2;
                        int maxTick4 = barNow.size();
                        if (idxFind >= maxTick4) {
                            break;
                        }
                        EventChannel off = barNow.get(idxFind);
                        boolean find2 = find;
                        if (off.type != b2) {
                            b3 = b;
                            if (off.type != 9 || off.value2 != 0) {
                            }
                            idxFind++;
                            b2 = 8;
                            maxTick2 = maxTick;
                            find = find2;
                            b = b3;
                        } else {
                            b3 = b;
                        }
                        if (off.channel != on.channel || off.value1 != on.value1) {
                            idxFind++;
                            b2 = 8;
                            maxTick2 = maxTick;
                            find = find2;
                            b = b3;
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
                    if (!find) {
                        EventChannel ecoff = new EventChannel(barTick - 1, (byte) 8, on.channel, on.value1, (byte) 0);
                        ecoff.carry = (byte) 1;
                        if (idxBar < i_bars.size() - 1 && on.channel != 8 && on.channel != 9 && offFollows(i_bars, idxBar + 1, on)) {
                            byte b4 = on.channel;
                            byte b5 = on.value1;
                            EventChannel econ = new EventChannel(0, (byte) 9, b4, b5, on.value2);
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
                b = 9;
                b2 = 8;
                i = 1;
                maxTick2 = maxTick;
            }
            int maxTick5 = maxTick2;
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
            maxTick2 = maxTick5;
            i = 1;
        }
        Log.i("XMidi", "Section:" + this.name + " bars: " + this.bars.size());
    }

    private static boolean offFollows(ArrayList<ArrayList<EventChannel>> bars, int from, EventChannel on) {
        for (int bi = from; bi < bars.size(); bi++) {
            for (EventChannel e : bars.get(bi)) {
                if (e.carry == 0 && e.channel == on.channel && e.value1 == on.value1) {
                    if (e.getType() == 8) {
                        return true;
                    }
                    if (e.getType() == 9 && e.value2 == 0) {
                        return true;
                    }
                    if (e.getType() == 9) {
                        return false;
                    }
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
        StyControl sc = this.controls.get(channel);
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

    private static byte[] scaleFor(int ntt, boolean minorFamily, boolean dominant) {
        return scaleFor(ntt, minorFamily, dominant, false);
    }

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

    /* JADX WARN: Code duplicated, block: B:100:0x015f */
    /* JADX WARN: Code duplicated, block: B:94:0x0152 */
    /* JADX WARN: Code duplicated, block: B:97:0x0158 */
    /* JADX WARN: Code duplicated, block: B:98:0x015a */
    static int transposeNote(int note, StyControl sc0, Chords.Chord chord) {
        int delta;
        int delta2 = 0;
        int out;
        int lo;
        int hi;
        int idx;
        StyControl sc = sc0.forNote(note);
        if (sc.noteRule == 2 && note >= 84) {
            return note;
        }
        if (sc.noteTable == 0 && sc.noteRule != 0) {
            return note;
        }
        int exact = NttTables.transpose(note, sc, chord);
        if (exact >= 0) {
            return exact; // tablas NTT exactas de Yamaha (ver NttTables)
        }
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
        int delta3 = 0;
        if (sc.noteTable == 0) {
            delta = 0;
        } else {
            int rel = (((note - srcRoot) % 12) + 12) % 12;
            int idx2 = -1;
            int i2 = 0;
            while (true) {
                if (i2 >= srcTones.length) {
                    idx = idx2;
                    break;
                }
                byte idx3 = srcTones[i2];
                if (idx3 % 12 == rel && (idx2 < 0 || srcTones[i2] < 12)) {
                    idx2 = i2;
                    if (srcTones[i2] < 12) {
                        idx = idx2;
                        break;
                    }
                }
                i2++;
                srcChordIdx2 = srcChordIdx2;
                delta3 = delta3;
                srcTones = srcTones;
            }
            if (idx >= 0) {
                int i = bArr[Math.min(idx, bArr.length - 1)];
                if (idx >= bArr.length) {
                    i += 12;
                }
                int delta4 = i - srcTones[idx];
                while (delta4 > 6) {
                    delta4 -= 12;
                }
                delta2 = delta4;
                while (delta2 < -6) {
                    delta2 += 12;
                }
            } else {
                byte[] srcScale = scaleFor(1, sourceIsMinor(srcChordIdx2), sourceIsDominant(srcChordIdx2));
                byte[] tgtScale = scaleFor(sc.noteTable, tgtMinor, tgtDominant, sc.v2);
                int deg = -1;
                delta = delta3;
                int delta5 = 0;
                while (true) {
                    byte[] srcTones2 = srcTones;
                    if (delta5 >= srcScale.length) {
                        break;
                    }
                    if (srcScale[delta5] <= rel) {
                        deg = delta5;
                    }
                    delta5++;
                    srcTones = srcTones2;
                }
                if (deg >= 0 && deg < tgtScale.length) {
                    delta2 = tgtScale[deg] - srcScale[deg];
                }
            }
            out = note + shift + delta2;
            lo = sc.lowLimit & 255;
            hi = sc.highLimit & 255;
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
        delta2 = delta;
        out = note + shift + delta2;
        lo = sc.lowLimit & 255;
        hi = sc.highLimit & 255;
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

    public ArrayList<EventChannel> getSetupEvents() {
        StyControl sc;
        ArrayList<EventChannel> banks = new ArrayList<>();
        ArrayList<EventChannel> progs = new ArrayList<>();
        ArrayList<EventChannel> ctrls = new ArrayList<>();
        if (this.bars.isEmpty()) {
            return banks;
        }
        for (EventChannel e : this.bars.get(0)) {
            if (isSetupEvent(e) && (sc = this.controls.get(e.channel)) != null) {
                if (isRhythmChannel(e.channel)) {
                    EventChannel d = e.clone();
                    d.channel = e.channel;
                    if (e.type == 12) {
                        progs.add(d);
                    } else if (e.value1 == 0 || e.value1 == 32) {
                        banks.add(d);
                    } else if (e.channel == 8) {
                        ctrls.add(d);
                    }
                } else if (sc.destination == 9) {
                    if (e.type == 12 && e.channel == 9) {
                        EventChannel d2 = e.clone();
                        d2.channel = (byte) 9;
                        progs.add(d2);
                    }
                } else {
                    EventChannel ec = e.clone();
                    ec.channel = sc.destination;
                    if (e.type == 12) {
                        progs.add(ec);
                    } else if (e.value1 == 0 || e.value1 == 32) {
                        if (e.value1 != 0 || e.value2 != 127) {
                            banks.add(ec);
                        }
                    } else {
                        ctrls.add(ec);
                    }
                }
            }
        }
        banks.addAll(progs);
        banks.addAll(ctrls);
        return banks;
    }

    static boolean usesChordFit(StyControl sc, int note) {
        StyControl c = sc.forNote(note);
        if (c.noteRule == 2) {
            return note < 84;
        }
        if (c.noteRule == 1) {
            return c.noteTable == 1 || c.noteTable == 2;
        }
        return false;
    }

    private static int[] chordFitMap(ArrayList<Integer> pitches, StyControl sc, Chords.Chord chord) {
        int[] map = new int[Synth.WAH_PROGRAM];
        for (int i = 0; i < 128; i++) {
            map[i] = -1;
        }
        int i2 = 12;
        int[] rep = new int[12];
        for (int i3 = 0; i3 < 12; i3++) {
            rep[i3] = -1;
        }
        Iterator<Integer> it = pitches.iterator();
        while (it.hasNext()) {
            int p = it.next().intValue();
            int pc = p % 12;
            if (rep[pc] < 0 || p < rep[pc]) {
                rep[pc] = p;
            }
        }
        ArrayList<Integer> reps = new ArrayList<>();
        for (int i4 = 0; i4 < 12; i4++) {
            if (rep[i4] >= 0) {
                reps.add(Integer.valueOf(rep[i4]));
            }
        }
        Collections.sort(reps);
        int n = reps.size();
        if (n == 0 || n > 6) {
            return map;
        }
        int[] src = new int[n];
        int[] destPc = new int[n];
        for (int i5 = 0; i5 < n; i5++) {
            src[i5] = reps.get(i5).intValue();
            destPc[i5] = ((transposeNote(src[i5], sc, chord) % 12) + 12) % 12;
        }
        int[] perm = new int[n];
        for (int i6 = 0; i6 < n; i6++) {
            perm[i6] = destPc[i6];
        }
        int[] bestScore = {Integer.MAX_VALUE};
        int[][] holder = {null};
        bestScore[0] = Integer.MAX_VALUE;
        permute(perm, 0, src, chord, bestScore, holder);
        int[] best = holder[0];
        if (best == null) {
            return map;
        }
        Iterator<Integer> it2 = pitches.iterator();
        while (it2.hasNext()) {
            int p2 = it2.next().intValue();
            int r = -1;
            int i7 = 0;
            while (i7 < n) {
                if (src[i7] % i2 != p2 % 12) {
                    i7++;
                    i2 = 12;
                } else {
                    r = i7;
                    break;
                }
            }
            if (r >= 0) {
                map[p2] = best[r] + (p2 - src[r]);
            }
            i2 = 12;
        }
        return map;
    }

    private static void permute(int[] a, int k, int[] src, Chords.Chord chord, int[] bestScore, int[][] holder) {
        int cur;
        if (k == a.length) {
            for (int dir = 0; dir < 2; dir++) {
                int[] d = new int[a.length];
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
                    int c = d[i - 1];
                    do {
                        c++;
                    } while (c % 12 != a[i]);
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
        for (int i2 = k; i2 < a.length; i2++) {
            int t = a[k];
            a[k] = a[i2];
            a[i2] = t;
            permute(a, k + 1, src, chord, bestScore, holder);
            int t2 = a[k];
            a[k] = a[i2];
            a[i2] = t2;
        }
    }

    private static int scoreChord(int[] s, int[] d, Chords.Chord chord) {
        int n = s.length;
        int score = 0;
        for (int i = 0; i < n; i++) {
            score += Math.abs(s[i] - d[i]);
        }
        int i2 = n - 1;
        int top = Math.abs(s[i2] - d[n - 1]);
        int low = Math.abs(s[0] - d[0]);
        int score2 = score + (top * 3) + low;
        if (n > 2) {
            if (d[n - 2] == d[n - 1] - 1) {
                score2 += n * 3;
            }
            if (d[n - 1] - d[0] == 13) {
                score2 += n * 4;
            }
            if (d[1] - d[0] >= 9 && d[0] % 12 != chord.root) {
                return score2 + (n * 2);
            }
            return score2;
        }
        return score2;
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
        HashMap<Integer, int[]> fitMaps = new HashMap<>();
        if (chord != null) {
            HashMap<Integer, ArrayList<Integer>> chans = new HashMap<>();
            for (EventChannel e : this.bars.get(idx)) {
                StyControl sc = this.controls.get(e.channel);
                if (sc != null && e.type == 9 && e.value2 > 0 && !isRhythmChannel(e.channel) && sc.destination != 9 && usesChordFit(sc, e.value1) && xmPlays(e, sc, chord)) {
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
            for (Map.Entry<Integer, ArrayList<Integer>> en : chans.entrySet()) {
                fitMaps.put(en.getKey(), chordFitMap(en.getValue(), this.controls.get(en.getKey().intValue()), chord));
            }
        }
        for (EventChannel e2 : this.bars.get(idx)) {
            StyControl sc2 = this.controls.get(e2.channel);
            if (sc2 != null && (idx != 0 || !isSetupEvent(e2))) {
                if (isRhythmChannel(e2.channel) || sc2.destination == 9) {
                    if (e2.type == 8 || e2.type == 9) {
                        EventChannel ec = e2.clone();
                        ec.channel = (byte) (e2.channel != 8 ? 9 : 8);
                        bar.add(ec);
                    }
                } else if (chord != null && xmPlays(e2, sc2, chord)) {
                    EventChannel ec2 = e2.clone();
                    ec2.channel = sc2.destination;
                    if (e2.type == 8 || e2.type == 9) {
                        int[] fm = fitMaps.get(Integer.valueOf(e2.channel));
                        int fitted = (fm == null || !usesChordFit(sc2, e2.value1)) ? -1 : fm[e2.value1];
                        byte b = e2.value1;
                        ec2.value1 = (byte) (fitted >= 0 ? limitFold(fitted, sc2.forNote(b)) : transposeNote(b, sc2, chord));
                    }
                    bar.add(ec2);
                }
            }
        }
        Collections.sort(bar, new Comparator<EventChannel>() { // from class: net.duceng.midi.StySection.1
            @Override // java.util.Comparator
            public int compare(EventChannel x, EventChannel y) {
                int i = 1;
                int i2 = 1;
                if (x.tick != y.tick) {
                    return x.tick < y.tick ? -1 : 1;
                }
                if (x.type == 8 || (x.type == 9 && x.value2 == 0)) {
                    i2 = 0;
                }
                int rx = i2;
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
