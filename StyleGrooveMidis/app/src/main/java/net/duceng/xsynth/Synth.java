package net.duceng.xsynth;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.duceng.midi.EventChannel;
import net.duceng.midi.MetaTempo;
import net.duceng.midi.MetaTimeSignature;
import net.duceng.midi.MidiEvent;
import net.duceng.midi.MidiFile;
import net.duceng.midi.MidiTrack;
import net.duceng.midi.StySection;
import net.duceng.xmidi.Settings;
import net.duceng.xmidi.util.MyArray;
import net.duceng.xmidi.widgets.MusicScore;
import net.sourceforge.lame.mp3.Encoder;
import net.sourceforge.lame.mp3.Lame;

/* JADX INFO: loaded from: classes2.dex */
public class Synth {
    private static final double DRUM_TRIM = 0.89d;
    static final float GAIN_BOOST = 2.0f;
    public static final int HAT_CHAN = 6;
    public static final String HAT_FILE = "OpenHat_v1.sf2";
    public static final int HAT_PRESET = 121;
    private static final double HAT_TRIM = 0.64d;
    public static final int HELPER_CHAN = 7;
    public static final String LATIN_FILE = "PopLatinKit_v2.sf2";
    public static final int LATIN_PRESET = 120;
    public static final int RHYTHM_SUB = 8;
    public static final int SINGLE_BANK = 121;
    public static final String SINGLE_FILE = "SingleCoilGuitar_v3.sf2";
    public static final int SINGLE_PROGRAM = 129;
    public static final int WAH_BANK = 120;
    public static final String WAH_FILE = "WahGuitar.sf2";
    private BeatListener beatListener;
    private ExecutorService mExecutor;
    private Runnable mRunnable;
    private StatusListener statusListener;
    public static String PATH_ROOT = Environment.getExternalStorageDirectory() + "/net.duceng/XMidi";
    public static String PATH_FONT = String.valueOf(PATH_ROOT) + "/sf2";
    public static String PATH_MIDI = String.valueOf(PATH_ROOT) + "/midi";
    public static String PATH_STY = String.valueOf(PATH_ROOT) + "/sty";
    public static String PATH_RECORDINGS = String.valueOf(PATH_ROOT) + "/recordings";
    public static String PATH_RECORD = String.valueOf(PATH_MIDI) + "/record";
    public static String DEFAULT_FONT = String.valueOf(PATH_FONT) + "/TimGM6mb.sf2";
    public static byte DRUMS_CHAN = (byte) 9;
    public static final int WAH_PROGRAM = 128;
    public static int DRUMS_BANK = WAH_PROGRAM;
    private static Synth instance = null;
    private static final double[] FAMILY_DB = {3.0d, 1.0d, -2.0d, 2.5d, 3.0d, -3.0d, -4.5d, -2.0d, -1.5d, -1.0d, -2.0d, -4.5d, -3.0d, 0.0d, 0.0d, -2.0d};
    private static final double[] ROLE_DB = {1.0d, 1.0d, -2.2d, 1.5d, 0.5d, -0.5d, -4.0d, -3.0d};
    public static boolean latinEnabled = true;
    private MyArray<File> sfonts = new MyArray<>();
    private boolean[] mutes = new boolean[16];
    private ArrayList<MyArray<Integer>> controls = new ArrayList<>();
    private boolean[] scores = null;
    private File file = null;
    private MidiFile midiFile = new MidiFile();
    private MidiTrack recordTrack = null;
    private byte recordChan = (byte) 0;
    private byte listenChan = (byte) 0;
    private volatile boolean playing = false;
    private volatile boolean pause = false;
    private volatile int runGen = 0;
    private boolean recording = false;
    private boolean beating = false;
    private byte beatVelocity = (byte) 75;
    private byte beatNote1 = (byte) 34;
    private byte beatNote2 = (byte) 33;
    private volatile long lastBeatMillis = 0L;
    private volatile int lastBeatTicks = 0;
    private boolean inited = false;
    private int bound = 0;
    private volatile boolean playLoopActive = false;
    private final int[] baseVolume = {100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100};
    private volatile boolean styleMix = false;
    private volatile float styleGain = 1.0f;
    private final HashMap<String, TreeSet<Integer>> drumScan = new HashMap<>();
    private final HashMap<String, TreeMap<Integer, String>> drumNameScan = new HashMap<>();
    private final HashSet<String> kitLogged = new HashSet<>();
    private final int[] drumProg = new int[16];
    private volatile boolean rhythmSub = false;
    private String secondName = "";
    private boolean helperReady = false;
    private int singleSf = -1;
    private final boolean[] singleChan = new boolean[16];
    private int wahSf = -1;
    private final boolean[] wahChan = new boolean[16];
    private int hatSf = -1;
    private boolean hatPrepared = false;
    private final boolean[] hatChan = new boolean[16];
    private int primarySf = -1;
    private int latinSf = -1;
    private final boolean[] latinChan = new boolean[16];
    private final int[] bankMsb = new int[16];
    private final int[] bankLsb = new int[16];
    private volatile float compAmount = 0.45f;
    private final float[] compTarget = new float[16];
    private final float[] compStrength = new float[16];
    private volatile int loadTicket = 0;

    public interface BeatListener {
        void onBeating(long j);
    }

    public interface StatusListener {
        void onStatusChanged(boolean z);
    }

    private int xmDefaultVolume(int i, int i2) {
        int preset;
        int i3 = 0;
        if (this.styleMix && i != DRUMS_CHAN && i >= 8 && getBank(i) != DRUMS_BANK && (preset = getPreset(i)) >= 0) {
            if (preset < 8) {
                i3 = -24;
            } else if (preset >= 32) {
                if (preset <= 39) {
                    i3 = 18;
                } else if (preset >= 40 && (preset <= 45 || (preset >= 48 && preset <= 51))) {
                    i3 = 12;
                }
            }
            int iRound = Math.round(i2 * ((i3 / 100.0f) + 1.0f));
            if (iRound > 127) {
                iRound = 127;
            }
            if (iRound < 0) {
                return 0;
            }
            return iRound;
        }
        return i2;
    }

    private TreeSet<Integer> drumPresetsOf(File f) {
        TreeSet<Integer> res = this.drumScan.get(f.getName());
        if (res != null) {
            return res;
        }
        TreeSet<Integer> res2 = new TreeSet<>();
        TreeMap<Integer, String> names = new TreeMap<>();
        try {
            RandomAccessFile raf = new RandomAccessFile(f, "r");
            int i = 12;
            try {
                byte[] hd = new byte[12];
                raf.readFully(hd);
                long pos = 12;
                long len = raf.length();
                while (pos + 12 <= len) {
                    raf.seek(pos);
                    byte[] ch = new byte[i];
                    raf.readFully(ch);
                    String id = new String(ch, 0, 4, "ISO-8859-1");
                    long j = ((long) ch[4]) & 255;
                    long len2 = len;
                    long len3 = ch[5];
                    long sz = j | ((len3 & 255) << 8) | ((((long) ch[6]) & 255) << 16) | ((((long) ch[7]) & 255) << 24);
                    String type = new String(ch, 8, 4, "ISO-8859-1");
                    if (id.equals("LIST") && type.equals("pdta")) {
                        long q = pos + 12;
                        long end = pos + 8 + sz;
                        String id2 = id;
                        long q2 = q;
                        while (q2 + 8 <= end) {
                            raf.seek(q2);
                            byte[] hd2 = hd;
                            byte[] sh = new byte[8];
                            raf.readFully(sh);
                            String type2 = type;
                            String id3 = id2;
                            String sid = new String(sh, 0, 4, "ISO-8859-1");
                            long q3 = q2;
                            long ssz = (((long) sh[4]) & 255) | ((((long) sh[5]) & 255) << 8) | ((((long) sh[6]) & 255) << 16) | ((((long) sh[7]) & 255) << 24);
                            if (sid.equals("phdr")) {
                                byte[] ph = new byte[(int) ssz];
                                raf.readFully(ph);
                                int i2 = 0;
                                while (true) {
                                    byte[] sh2 = sh;
                                    byte[] ch2 = ch;
                                    if (i2 + 38 > ph.length) {
                                        break;
                                    }
                                    int prog = (ph[i2 + 20] & 255) | ((ph[i2 + 21] & 255) << 8);
                                    String sid2 = sid;
                                    int bank = (ph[i2 + 22] & 255) | ((ph[i2 + 23] & 255) << 8);
                                    if (bank == DRUMS_BANK) {
                                        res2.add(Integer.valueOf(prog));
                                        int e = 0;
                                        while (true) {
                                            int bank2 = bank;
                                            if (e >= 20 || ph[i2 + e] == 0) {
                                                break;
                                            }
                                            e++;
                                            bank = bank2;
                                        }
                                        names.put(Integer.valueOf(prog), new String(ph, i2, e, "ISO-8859-1").trim());
                                    }
                                    i2 += 38;
                                    sh = sh2;
                                    ch = ch2;
                                    sid = sid2;
                                }
                                break;
                            }
                            q2 = q3 + ssz + 8 + (ssz & 1);
                            id2 = id3;
                            hd = hd2;
                            type = type2;
                            ch = ch;
                        }
                        break;
                    }
                    pos += sz + 8 + (sz & 1);
                    len = len2;
                    hd = hd;
                    i = 12;
                }
            } finally {
                raf.close();
            }
        } catch (Throwable th) {
        }
        this.drumScan.put(f.getName(), res2);
        this.drumNameScan.put(f.getName(), names);
        return res2;
    }

    private TreeMap<Integer, String> primaryKitNames() {
        File f = this.primarySf > 0 ? this.sfonts.get(this.primarySf) : null;
        if (f == null) {
            return new TreeMap<>();
        }
        drumPresetsOf(f);
        TreeMap<Integer, String> m = this.drumNameScan.get(f.getName());
        return m == null ? new TreeMap<>() : m;
    }

    private static int standardNumber(String raw) {
        String n = raw.toLowerCase(Locale.ROOT).replace(" ", "");
        if (n.startsWith("standard") && n.length() > 8 && Character.isDigit(n.charAt(8))) {
            return n.charAt(8) - '0';
        }
        return 0;
    }

    private int[] kitRoles() {
        int[] r = {-1, -1, -1};
        TreeMap<Integer, String> m = primaryKitNames();
        int has = 0;
        Iterator<Map.Entry<Integer, String>> it = m.entrySet().iterator();
        while (it.hasNext()) {
            int n = standardNumber(it.next().getValue());
            if (n >= 1 && n <= 3) {
                has |= 1 << (n - 1);
            }
        }
        boolean tri = has == 7;
        for (Map.Entry<Integer, String> e : m.entrySet()) {
            String low = e.getValue().toLowerCase(Locale.ROOT);
            int n2 = standardNumber(e.getValue());
            int prog = e.getKey().intValue();
            if (low.contains("real")) {
                if (r[0] < 0) {
                    r[0] = prog;
                }
            } else if (low.contains("studio")) {
                if (r[2] < 0) {
                    r[2] = prog;
                }
            } else if (tri && n2 == 1) {
                if (r[0] < 0) {
                    r[0] = prog;
                }
            } else if (tri && n2 == 3) {
                if (r[2] < 0) {
                    r[2] = prog;
                }
            } else if (low.contains("standard") && r[1] < 0) {
                r[1] = prog;
            }
        }
        return r;
    }

    public int classicKit() {
        int[] r = kitRoles();
        if (r[1] >= 0) {
            return r[1];
        }
        TreeMap<Integer, String> m = primaryKitNames();
        if (m.isEmpty()) {
            return 0;
        }
        return m.firstKey().intValue();
    }

    private String kitDisplayName(String raw) {
        int[] r = kitRoles();
        int prog = -1;
        for (Map.Entry<Integer, String> e : primaryKitNames().entrySet()) {
            if (e.getValue().equals(raw)) {
                prog = e.getKey().intValue();
                break;
            }
        }
        if (prog >= 0 && prog == r[0]) {
            return "Real Drum Kit";
        }
        if (prog >= 0 && prog == r[2]) {
            return "Studio Kit";
        }
        if (prog >= 0 && prog == r[1] && standardNumber(raw) > 0) {
            return "Standard Kit";
        }
        return raw;
    }

    public String[] drumKitNames(String[] fallback) {
        TreeMap<Integer, String> m = primaryKitNames();
        if (m.isEmpty()) {
            return fallback;
        }
        ArrayList<String> out = new ArrayList<>();
        for (Map.Entry<Integer, String> e : m.entrySet()) {
            out.add(kitDisplayName(e.getValue()));
        }
        if (this.latinSf > 0 && latinEnabled) {
            out.add("Pop Latin Kit");
        }
        return (String[]) out.toArray(new String[0]);
    }

    public int drumKitPreset(int pos, int dfix) {
        TreeMap<Integer, String> m = primaryKitNames();
        if (m.isEmpty()) {
            if (pos == 7) {
                return 120;
            }
            return dfix * pos;
        }
        if (pos >= m.size()) {
            return 120;
        }
        int i = 0;
        for (Integer k : m.keySet()) {
            int i2 = i + 1;
            if (i == pos) {
                return k.intValue();
            }
            i = i2;
        }
        return classicKit();
    }

    public String drumLabel(int preset, String[] fallback) {
        if (preset == 120) {
            return "Pop Latin Kit";
        }
        String raw = primaryKitNames().get(Integer.valueOf(preset));
        if (raw != null) {
            return kitDisplayName(raw);
        }
        return fallback[Math.max(0, Math.min(fallback.length - 1, drumIndex(preset)))];
    }

    public int resolveStyleKit(int msb, int lsb, int prog) {
        int[] r = kitRoles();
        int out = prog;
        if (msb == 127 && lsb != 0 && r[0] >= 0) {
            out = r[0];
        } else if (prog == 0 || prog == 1) {
            out = classicKit();
        } else if (prog == 2 && msb != 126 && r[2] >= 0) {
            out = r[2];
        }
        logKit(msb, lsb, prog, out);
        return out;
    }

    private void logKit(int msb, int lsb, int prog, int out) {
        String key = msb + "/" + lsb + "/" + prog;
        if (!this.kitLogged.add(key) || this.kitLogged.size() > 200) {
            return;
        }
        try {
            FileWriter w = new FileWriter(new File(new File(PATH_FONT).getParentFile(), "kits.log"), true);
            w.write("pide " + key + " -> kit " + out + " (" + primaryKitNames().get(Integer.valueOf(out)) + ")\n");
            w.close();
        } catch (Throwable th) {
        }
    }

    public void setDrumKit(int chan, int program) {
        if (chan < 0 || chan > 15) {
            return;
        }
        if (program == 120 && this.latinSf > 0 && latinEnabled) {
            selectLatinKit(chan);
            return;
        }
        leaveLatin(chan);
        selectDrumKit(chan, program);
        if (this.styleMix && chan >= 8) {
            refreshVolume(chan);
        }
    }

    public void selectDrumKit(int chan, int wanted) {
        if (chan < 0 || chan > 15) {
            return;
        }
        int[] tries = {wanted, wanted - (wanted % 8), classicKit()};
        ArrayList<Integer> ids = new ArrayList<>();
        if (this.primarySf > 0) {
            ids.add(Integer.valueOf(this.primarySf));
        }
        for (int i = 0; i < this.sfonts.size(); i++) {
            int id = this.sfonts.keyAt(i);
            if (id != this.primarySf && id != this.latinSf) {
                ids.add(Integer.valueOf(id));
            }
        }
        for (int want : tries) {
            for (Integer id2 : ids) {
                File f = this.sfonts.get(id2.intValue());
                if (f != null && drumPresetsOf(f).contains(Integer.valueOf(want))) {
                    XSynth.midiPlayerProgramSelect(chan, id2.intValue(), DRUMS_BANK, want);
                    this.drumProg[chan] = want;
                    updateHat(chan);
                    return;
                }
            }
        }
        if (this.primarySf > 0) {
            int c = classicKit();
            XSynth.midiPlayerProgramSelect(chan, this.primarySf, DRUMS_BANK, c);
            this.drumProg[chan] = c;
            updateHat(chan);
        }
    }

    public void enableRhythmSub(boolean on) {
        this.rhythmSub = on;
        if (on) {
            this.bankMsb[8] = 127;
            this.bankLsb[8] = 0;
            selectDrumKit(8, 0);
        }
    }

    private void rhythmProgram(int chan, int program) {
        if (this.bankMsb[chan] == 126 && this.bankLsb[chan] == 0 && ((program == 43 || program == 44) && this.latinSf > 0 && latinEnabled)) {
            selectLatinKit(chan);
        } else {
            leaveLatin(chan);
            selectDrumKit(chan, resolveStyleKit(this.bankMsb[chan], this.bankLsb[chan], program));
        }
    }

    private static int redirectKey(int key) {
        switch (key) {
            case 24:
                return 63;
            case 31:
                return 64;
            case 36:
                return 60;
            case 84:
                return 84;
            default:
                return -1;
        }
    }

    private static float redirectGain(int key) {
        if (key == 36) {
            return 1.1f;
        }
        return (key == 24 || key == 31) ? 1.3f : 1.0f;
    }

    private static int redirectStack(int key) {
        return key == 36 ? 2 : 1;
    }

    private void prepareHelper() {
        File f = null;
        if (this.secondName != null && this.secondName.length() > 0) {
            f = new File(PATH_FONT, this.secondName);
            if (this.sfonts.indexOfValue(f) < 0) {
                f = null;
            }
        }
        int id = -1;
        if (f != null) {
            id = this.sfonts.keyAt(this.sfonts.indexOfValue(f));
        } else if (this.primarySf > 0) {
            id = this.primarySf;
            f = this.sfonts.get(this.primarySf);
        }
        int want = 0;
        this.helperReady = false;
        if (id <= 0 || f == null) {
            return;
        }
        TreeSet<Integer> kits = drumPresetsOf(f);
        int cl = classicKit();
        if (f == this.sfonts.get(this.primarySf) && kits.contains(Integer.valueOf(cl))) {
            want = cl;
        } else if (!kits.contains(0)) {
            want = kits.isEmpty() ? -1 : kits.first().intValue();
        }
        if (want < 0) {
            return;
        }
        XSynth.midiPlayerProgramSelect(7, id, DRUMS_BANK, want);
        XSynth.midiPlayerCC(7, XSynth.VOLUME_MSB, 127);
        XSynth.midiPlayerCC(7, XSynth.PAN_MSB, 64);
        XSynth.midiPlayerCC(7, XSynth.EXPRESSION_MSB, 127);
        XSynth.midiPlayerCC(7, XSynth.EFFECTS_DEPTH1, 40);
        this.helperReady = true;
        syncAuxVolume();
    }

    private static boolean isSingleRequest(int msb, int lsb, int prog) {
        return msb == 8 && lsb == 3 && prog == 3;
    }

    public void selectSingle(int chan) {
        if (this.singleSf > 0 && chan >= 0 && chan < 16) {
            this.latinChan[chan] = false;
            this.wahChan[chan] = false;
            this.singleChan[chan] = true;
            XSynth.midiPlayerProgramSelect(chan, this.singleSf, 121, 0);
            if (this.styleMix && chan >= 8) {
                refreshVolume(chan);
            }
        }
    }

    private void leaveSingle(int chan) {
        if (chan >= 0 && chan < 16 && this.singleChan[chan]) {
            this.singleChan[chan] = false;
            if (this.primarySf > 0) {
                setSFont(chan, this.primarySf);
            }
            XSynth.midiPlayerBankSelect(chan, chan == DRUMS_CHAN ? DRUMS_BANK : 0);
        }
    }

    private void loadSingle(Context content) {
        try {
            new File(PATH_FONT, "SingleCoilGuitar.sf2").delete();
            new File(PATH_FONT, "SingleCoilGuitar_v2.sf2").delete();
        } catch (Throwable th) {
        }
        try {
            File f = new File(PATH_FONT, SINGLE_FILE);
            if (!f.exists()) {
                InputStream in = content.getAssets().open(SINGLE_FILE);
                OutputStream out = new FileOutputStream(f);
                byte[] buff = new byte[16384];
                while (true) {
                    int n = in.read(buff);
                    if (n <= 0) {
                        break;
                    } else {
                        out.write(buff, 0, n);
                    }
                }
                out.close();
                in.close();
            }
            if (this.sfonts.indexOfValue(f) < 0) {
                loadSFont(f);
            }
            int idx = this.sfonts.indexOfValue(f);
            if (idx >= 0) {
                this.singleSf = this.sfonts.keyAt(idx);
            }
        } catch (Throwable th2) {
            this.singleSf = -1;
        }
    }

    private static boolean isWahRequest(int msb, int lsb, int prog) {
        return false;
    }

    public void selectWah(int chan) {
        if (this.wahSf > 0 && chan >= 0 && chan < 16) {
            this.latinChan[chan] = false;
            this.singleChan[chan] = false;
            this.wahChan[chan] = true;
            XSynth.midiPlayerProgramSelect(chan, this.wahSf, 120, 0);
            if (this.styleMix && chan >= 8) {
                refreshVolume(chan);
            }
        }
    }

    private void leaveWah(int chan) {
        if (chan >= 0 && chan < 16 && this.wahChan[chan]) {
            this.wahChan[chan] = false;
            if (this.primarySf > 0) {
                setSFont(chan, this.primarySf);
            }
            XSynth.midiPlayerBankSelect(chan, chan == DRUMS_CHAN ? DRUMS_BANK : 0);
        }
    }

    private void loadWah(Context content) {
        try {
            File f = new File(PATH_FONT, WAH_FILE);
            if (!f.exists()) {
                InputStream in = content.getAssets().open(WAH_FILE);
                OutputStream out = new FileOutputStream(f);
                byte[] buff = new byte[16384];
                while (true) {
                    int n = in.read(buff);
                    if (n <= 0) {
                        break;
                    } else {
                        out.write(buff, 0, n);
                    }
                }
                out.close();
                in.close();
            }
            if (this.sfonts.indexOfValue(f) < 0) {
                loadSFont(f);
            }
            int idx = this.sfonts.indexOfValue(f);
            if (idx >= 0) {
                this.wahSf = this.sfonts.keyAt(idx);
            }
        } catch (Throwable th) {
            this.wahSf = -1;
        }
    }

    private void loadHat(Context content) {
        try {
            File f = new File(PATH_FONT, HAT_FILE);
            if (!f.exists()) {
                InputStream in = content.getAssets().open(HAT_FILE);
                OutputStream out = new FileOutputStream(f);
                byte[] buff = new byte[16384];
                while (true) {
                    int n = in.read(buff);
                    if (n <= 0) {
                        break;
                    } else {
                        out.write(buff, 0, n);
                    }
                }
                out.close();
                in.close();
            }
            if (this.sfonts.indexOfValue(f) < 0) {
                loadSFont(f);
            }
            int idx = this.sfonts.indexOfValue(f);
            if (idx >= 0) {
                this.hatSf = this.sfonts.keyAt(idx);
            }
        } catch (Throwable th) {
            this.hatSf = -1;
        }
    }

    private void updateHat(int chan) {
        if (chan < 0 || chan > 15) {
            return;
        }
        boolean on = this.hatSf > 0 && !this.latinChan[chan] && this.drumProg[chan] == classicKit();
        this.hatChan[chan] = on;
        if (on && !this.hatPrepared) {
            XSynth.midiPlayerProgramSelect(6, this.hatSf, DRUMS_BANK, 121);
            XSynth.midiPlayerCC(6, XSynth.VOLUME_MSB, 127);
            XSynth.midiPlayerCC(6, XSynth.EXPRESSION_MSB, 127);
            XSynth.midiPlayerCC(6, XSynth.PAN_MSB, 64);
            XSynth.midiPlayerCC(6, XSynth.EFFECTS_DEPTH1, 18);
            XSynth.midiPlayerCC(6, XSynth.EFFECTS_DEPTH3, 0);
            this.hatPrepared = true;
            syncAuxVolume();
        }
    }

    public static int drumIndex(int preset) {
        if (preset == 120) {
            return 7;
        }
        return preset / 8;
    }

    public boolean hasLatinKit() {
        return this.latinSf > 0 && latinEnabled;
    }

    public void selectLatinKit(int chan) {
        if (this.latinSf > 0 && latinEnabled && chan >= 0 && chan < 16) {
            this.latinChan[chan] = true;
            this.hatChan[chan] = false;
            XSynth.midiPlayerProgramSelect(chan, this.latinSf, DRUMS_BANK, 120);
            prepareHelper();
        }
    }

    private void leaveLatin(int chan) {
        if (chan >= 0 && chan < 16 && this.latinChan[chan]) {
            this.latinChan[chan] = false;
            if (this.primarySf > 0) {
                setSFont(chan, this.primarySf);
            }
        }
    }

    private void loadLatinKit(Context content) {
        try {
            new File(PATH_FONT, "PopLatinKit.sf2").delete();
            File f = new File(PATH_FONT, LATIN_FILE);
            if (!f.exists()) {
                InputStream in = content.getAssets().open(LATIN_FILE);
                OutputStream out = new FileOutputStream(f);
                byte[] buff = new byte[16384];
                while (true) {
                    int n = in.read(buff);
                    if (n <= 0) {
                        break;
                    } else {
                        out.write(buff, 0, n);
                    }
                }
                out.close();
                in.close();
            }
            if (this.sfonts.indexOfValue(f) < 0) {
                loadSFont(f);
            }
            int idx = this.sfonts.indexOfValue(f);
            if (idx >= 0) {
                this.latinSf = this.sfonts.keyAt(idx);
            }
        } catch (Throwable th) {
            this.latinSf = -1;
        }
    }

    public void setFallbackByName(String name) {
        this.secondName = name == null ? "" : name;
        this.helperReady = false;
        this.hatPrepared = false;
        if (name != null && name.length() != 0) {
            File file = new File(PATH_FONT + "/" + name);
            if (this.sfonts.indexOfValue(file) < 0 && file.exists()) {
                loadSFont(file);
            }
            XSynth.midiPlayerSetFallback(name);
            return;
        }
        XSynth.midiPlayerSetFallback("");
    }

    public static boolean isInitialized(Context c) {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(c);
        return pref.getBoolean(Settings.SYNTH_INIT, false) && PATH_ROOT.equals(pref.getString("synth_init_root", "")) && new File(DEFAULT_FONT).exists();
    }

    public static boolean hasSharedStorageAccess(Context c) {
        if (Build.VERSION.SDK_INT >= 30) {
            return Environment.isExternalStorageManager();
        }
        return c.checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    public static void configurePaths(Context c) {
        String root;
        if (hasSharedStorageAccess(c)) {
            root = Environment.getExternalStorageDirectory() + "/net.duceng/XMidi";
        } else {
            File base = c.getExternalFilesDir(null);
            if (base == null) {
                base = c.getFilesDir();
            }
            root = base.getAbsolutePath() + "/XMidi";
        }
        PATH_ROOT = root;
        PATH_FONT = String.valueOf(PATH_ROOT) + "/sf2";
        PATH_MIDI = String.valueOf(PATH_ROOT) + "/midi";
        PATH_STY = String.valueOf(PATH_ROOT) + "/sty";
        PATH_RECORD = String.valueOf(PATH_MIDI) + "/record";
        PATH_RECORDINGS = String.valueOf(PATH_ROOT) + "/recordings";
        DEFAULT_FONT = String.valueOf(PATH_FONT) + "/TimGM6mb.sf2";
    }

    private Synth() {
        for (int i = 0; i < 16; i++) {
            this.controls.add(new MyArray<>());
        }
    }

    public static Synth getInstance() {
        if (instance == null) {
            instance = new Synth();
            instance.create();
        }
        instance.bound++;
        return instance;
    }

    public void freeInstance() {
        stop();
        this.bound--;
        if (this.bound <= 0) {
            release();
            instance = null;
        }
    }

    public boolean isInited() {
        return this.inited;
    }

    public void init(Context content) {
        if (!this.inited) {
            SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(content);
            boolean synth_init = isInitialized(content);
            if (!synth_init) {
                try {
                    File font = new File(DEFAULT_FONT);
                    if (!font.getParentFile().exists()) {
                        font.getParentFile().mkdirs();
                    }
                    font.createNewFile();
                    InputStream inputStream = content.getAssets().open(font.getName());
                    OutputStream outputStream = new FileOutputStream(font);
                    byte[] buff = new byte[16384];
                    while (true) {
                        int nLen = inputStream.read(buff);
                        if (nLen <= 0) {
                            break;
                        } else {
                            outputStream.write(buff, 0, nLen);
                        }
                    }
                    outputStream.close();
                    inputStream.close();
                    File dir = new File(PATH_RECORD);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    init_dir(content, "midi", PATH_MIDI);
                    init_dir(content, "sty", PATH_STY);
                    SharedPreferences.Editor editor = pref.edit();
                    editor.putBoolean(Settings.SYNTH_INIT, true);
                    editor.putString("synth_init_root", PATH_ROOT);
                    editor.commit();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            try {
                new File(PATH_RECORDINGS).mkdirs();
            } catch (Throwable th) {
            }
            int gain = pref.getInt(Settings.SYNTH_GAIN, 4);
            setGain(gain / 10.0f);
            int polyphony = pref.getInt(Settings.SYNTH_POLYPHONY, WAH_PROGRAM);
            setPolyphony(polyphony);
            this.beatVelocity = (byte) pref.getInt(Settings.SYNTH_BEATVEL, 75);
            this.beatNote1 = (byte) pref.getInt(Settings.SYNTH_BEATNOTE1, 34);
            this.beatNote2 = (byte) pref.getInt(Settings.SYNTH_BEATNOTE2, 33);
            String sfont_default = pref.getString(Settings.SYNTH_SFONT_DEFAULT, Settings.SYNTH_SFONT_DEFAULT_VAL);
            int iLoadSFont = loadSFont(new File(String.valueOf(PATH_FONT) + File.separator + sfont_default));
            setFallbackByName(pref.getString("synth_sfont_second", ""));
            latinEnabled = pref.getBoolean("latin_kit_on", true);
            XSynth.nativeAdapt = pref.getBoolean("native_adapt", false);
            XMaster.setOn(pref.getBoolean("xmaster_on", false));
            this.primarySf = iLoadSFont;
            loadLatinKit(content);
            loadHat(content);
            loadWah(content);
            loadSingle(content);
            for (int i = 0; i < 16; i++) {
                if (iLoadSFont > 0) {
                    setSFont(i, iLoadSFont);
                }
                if (i == 9) {
                    selectDrumKit(i, classicKit());
                } else {
                    setPreset(i, getPreset(i));
                }
            }
            this.inited = true;
        }
    }

    private void init_dir(Context content, String src, String tag) throws IOException {
        File dir = new File(tag);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String[] files = content.getAssets().list(src);
        byte[] b = new byte[Encoder.BLKSIZE];
        for (String file : files) {
            File of = new File(String.valueOf(tag) + File.separator + file);
            InputStream i = content.getAssets().open(String.valueOf(src) + File.separator + file);
            OutputStream o = new FileOutputStream(of);
            while (true) {
                int n = i.read(b);
                if (n <= 0) {
                    break;
                } else {
                    o.write(b, 0, n);
                }
            }
            o.close();
            i.close();
        }
    }

    private void create() {
        XSynth.createEngine();
        XSynth.createMidiPlayer();
        XMaster.attach();
        try {
            XSynth.midiPlayerReverbOn(1);
            XSynth.midiPlayerReverb(0.28d, 0.6d, 0.75d, 0.15d);
            XSynth.midiPlayerChorusOn(1);
            XSynth.midiPlayerChorus(3, 0.9d, 0.3d, 5.0d, 0);
        } catch (Throwable th) {
        }
    }

    private void release() {
        for (int i = 0; i < 150 && this.playLoopActive; i++) {
            try {
                Thread.sleep(10L);
            } catch (InterruptedException e) {
            }
        }
        XSynth.releaseMidiPlayer();
        XSynth.releaseEngine();
    }

    public int loadSFont(File f) {
        int sfont_id = -1;
        if (f.exists()) {
            sfont_id = XSynth.midiPlayerSFLoad(f.getAbsolutePath(), 0);
            if (sfont_id > 0) {
                this.sfonts.put(sfont_id, f);
            }
            Log.i("Synth", "Load SoundFont " + f.getName() + " return: " + sfont_id + " Total: " + XSynth.midiPlayerSFCount());
        }
        return sfont_id;
    }

    public void unloadSFont(File f) {
        int index = this.sfonts.indexOfValue(f);
        if (index >= 0) {
            XSynth.midiPlayerSFUnload(this.sfonts.keyAt(index), 0);
            this.sfonts.removeAt(index);
            Log.i("Synth", "Unload SoundFont " + f.getName() + " Total: " + XSynth.midiPlayerSFCount());
        }
    }

    public MyArray<File> getSFonts() {
        return this.sfonts;
    }

    public File getFontFile(int chan) {
        int sfont_id = getSFont(chan);
        return (sfont_id <= 0 || this.sfonts.indexOfKey(sfont_id) < 0) ? this.sfonts.valueAt(0) : this.sfonts.get(sfont_id);
    }

    public float getGain() {
        return XSynth.midiPlayerGetGain();
    }

    public void setGain(float gain) {
        XSynth.midiPlayerSetGain(Math.min(10.0f, GAIN_BOOST * gain));
    }

    public float getPolyphony() {
        return XSynth.midiPlayerGetPolyphony();
    }

    public void setPolyphony(int polyphony) {
        XSynth.midiPlayerSetPolyphony(polyphony);
    }

    public void setSFont(int chan, int sfont_id) {
        XSynth.midiPlayerSFontSelect(chan, sfont_id);
    }

    public void setBank(int chan, int bank) {
        XSynth.midiPlayerBankSelect(chan, bank);
    }

    public void setPreset(int chan, int val) {
        if (val == 129 && this.singleSf > 0 && chan >= 0 && chan < 16 && chan != DRUMS_CHAN) {
            selectSingle(chan);
            return;
        }
        if (val == 128 && this.wahSf > 0 && chan >= 0 && chan < 16 && chan != DRUMS_CHAN) {
            selectWah(chan);
            return;
        }
        if (chan >= 0 && chan < 16) {
            leaveWah(chan);
            leaveSingle(chan);
            if (chan == DRUMS_CHAN && val == 120 && this.latinSf > 0 && latinEnabled) {
                selectLatinKit(chan);
                return;
            }
            leaveLatin(chan);
            if (chan == DRUMS_CHAN || getBank(chan) == DRUMS_BANK) {
                selectDrumKit(chan, resolveStyleKit(0, 0, val));
                if (this.styleMix && chan >= 8) {
                    refreshVolume(chan);
                    return;
                }
                return;
            }
        }
        XSynth.midiPlayerProgramChange(chan, val);
        if (this.styleMix && chan >= 8) {
            refreshVolume(chan);
        }
    }

    public void setProgram(int chan, int sfont_id, int bank_num, int preset_num) {
        XSynth.midiPlayerProgramSelect(chan, sfont_id, bank_num, preset_num);
        if (this.styleMix && chan >= 8) {
            refreshVolume(chan);
        }
    }

    public int getSFont(int chan) {
        return XSynth.midiPlayerGetSFont(chan);
    }

    public int getBank(int chan) {
        if (chan >= 0 && chan < 16 && (this.wahChan[chan] || this.singleChan[chan])) {
            return 0;
        }
        return XSynth.midiPlayerGetBank(chan);
    }

    public int getPreset(int chan) {
        if (chan >= 0 && chan < 16 && this.wahChan[chan]) {
            return WAH_PROGRAM;
        }
        if (chan >= 0 && chan < 16 && this.singleChan[chan]) {
            return 129;
        }
        return XSynth.midiPlayerGetPreset(chan);
    }

    public void setCC(int chan, int ctrl, int val) {
        XSynth.midiPlayerCC(chan, ctrl, val);
    }

    public int getCC(int chan, int ctrl) {
        return XSynth.midiPlayerGetCC(chan, ctrl);
    }

    public void setPitchBend(int chan, int val) {
        XSynth.midiPlayerPitchBend(chan, val);
    }

    public int getPitchBend(int chan) {
        return XSynth.midiPlayerGetPitchBend(chan);
    }

    public void setVolume(int chan, int val) {
        XSynth.midiPlayerCC(chan, XSynth.VOLUME_MSB, val);
    }

    public int getVolume(int chan) {
        return XSynth.midiPlayerGetCC(chan, XSynth.VOLUME_MSB);
    }

    public void setPan(int chan, int val) {
        XSynth.midiPlayerCC(chan, XSynth.PAN_MSB, val);
    }

    public int getPan(int chan) {
        return XSynth.midiPlayerGetCC(chan, XSynth.PAN_MSB);
    }

    public void setSustain(int chan, int val) {
        XSynth.midiPlayerCC(chan, XSynth.SUSTAIN_SWITCH, val);
    }

    public int getSustain(int chan) {
        return XSynth.midiPlayerGetCC(chan, XSynth.SUSTAIN_SWITCH);
    }

    public void setReverb(int chan, int val) {
        XSynth.midiPlayerCC(chan, XSynth.EFFECTS_DEPTH1, val);
    }

    public int getReverb(int chan) {
        return XSynth.midiPlayerGetCC(chan, XSynth.EFFECTS_DEPTH1);
    }

    public void setChorus(int chan, int val) {
        XSynth.midiPlayerCC(chan, XSynth.EFFECTS_DEPTH3, val);
    }

    public int getChorus(int chan) {
        return XSynth.midiPlayerGetCC(chan, XSynth.EFFECTS_DEPTH3);
    }

    public boolean isMute(int chan) {
        return this.mutes[chan];
    }

    public void setMute(int chan, boolean val) {
        this.mutes[chan] = val;
    }

    public MyArray<Integer> getControls(int chan) {
        return this.controls.get(chan);
    }

    public int getControl(int chan, int ctrl) {
        if (this.controls.get(chan).indexOfKey(ctrl) >= 0) {
            return this.controls.get(chan).get(ctrl).intValue();
        }
        return -1;
    }

    public void setControl(int chan, int ctrl, int val) {
        this.controls.get(chan).put(ctrl, Integer.valueOf(val));
    }

    public boolean isScore(int t) {
        return this.scores[t];
    }

    public void setScore(int t, boolean val) {
        this.scores[t] = val;
    }

    public boolean[] getScores() {
        return this.scores;
    }

    public void silenceChannels(int from, int to) {
        if (from <= 9 && to >= 8) {
            XSynth.midiPlayerCC(7, XSynth.ALL_NOTES_OFF, 0);
            XSynth.midiPlayerCC(6, XSynth.ALL_NOTES_OFF, 0);
        }
        for (int chan = from; chan <= to && chan < 16; chan++) {
            XSynth.midiPlayerCC(chan, XSynth.ALL_NOTES_OFF, 0);
        }
    }

    public void allNotesoff() {
        for (int chan = 0; chan < XSynth.midiPlayerMidiChannels(); chan++) {
            XSynth.midiPlayerCC(chan, XSynth.ALL_SOUND_OFF, 0);
        }
    }

    public void setCompressor(float amount) {
        this.compAmount = Math.max(0.0f, Math.min(1.0f, amount));
    }

    public float getCompressor() {
        return this.compAmount;
    }

    public void setCompressorTargets(float[] target, float[] strength) {
        for (int i = 0; i < 16; i++) {
            this.compTarget[i] = target[i];
            this.compStrength[i] = strength[i];
        }
    }

    private int compressVelocity(int chan, int vel) {
        if (!this.styleMix || chan < 8 || this.compAmount <= 0.0f || chan == DRUMS_CHAN || getBank(chan) == DRUMS_BANK) {
            return vel;
        }
        float t = this.compTarget[chan] > 0.0f ? this.compTarget[chan] : 92.0f;
        float k = Math.min(1.0f, this.compAmount * (this.compStrength[chan] > 0.0f ? this.compStrength[chan] : 1.0f)) * 0.65f;
        if (chan == 10) {
            k = Math.max(k, 0.8f);
            t = 100.0f;
        }
        int out = Math.round(((vel - t) * (1.0f - k)) + t);
        return Math.max(1, Math.min(127, out));
    }

    private void noteOn(int chan, int key, int vel) {
        if (vel == 0) {
            noteOff(chan, key);
            return;
        }
        if (chan >= 0 && chan < 16 && this.styleMix && this.hatChan[chan] && this.hatPrepared) {
            if (key == 46) {
                XSynth.midiPlayerNoteon(6, 46, Math.max(1, Math.min(127, vel)));
                return;
            } else if (key == 42 || key == 44) {
                XSynth.midiPlayerNoteoff(6, 46);
            }
        }
        if (chan >= 0 && chan < 16 && this.latinChan[chan] && this.helperReady && redirectKey(key) >= 0) {
            int hv = Math.max(1, Math.min(127, Math.round(compressVelocity(chan, vel) * redirectGain(key))));
            for (int n = 0; n < redirectStack(key); n++) {
                XSynth.midiPlayerNoteon(7, redirectKey(key), hv);
            }
            return;
        }
        int hv2 = compressVelocity(chan, vel);
        XSynth.midiPlayerNoteon(chan, key, drumVelocity(chan, key, hv2));
    }

    private int drumVelocity(int chan, int key, int vel) {
        if (!this.styleMix || chan < 8 || (chan != DRUMS_CHAN && getBank(chan) != DRUMS_BANK)) {
            return vel;
        }
        double f = 1.0d;
        if (key == 46) {
            f = 0.58d;
        } else if (key == 44 || key == 49 || key == 57 || key == 55 || key == 52) {
            f = 0.85d;
        }
        return Math.max(1, Math.min(127, (int) Math.round(((double) vel) * f)));
    }

    private void noteOff(int chan, int key) {
        if (chan >= 0 && chan < 16 && this.styleMix && this.hatChan[chan] && this.hatPrepared && key == 46) {
            return;
        }
        if (chan >= 0 && chan < 16 && this.latinChan[chan] && this.helperReady && redirectKey(key) >= 0) {
            XSynth.midiPlayerNoteoff(7, redirectKey(key));
        } else {
            XSynth.midiPlayerNoteoff(chan, key);
        }
    }

    private static int tune(int ctrl, int val) {
        if (ctrl == XSynth.EFFECTS_DEPTH1) {
            return (val * 6) / 10;
        }
        if (ctrl == XSynth.EFFECTS_DEPTH3) {
            return (val * 4) / 10;
        }
        if (ctrl == XSynth.SOUND_CTRL5) {
            return Math.max(val, 64);
        }
        if (ctrl == XSynth.SOUND_CTRL3) {
            return Math.max(val, 64);
        }
        return val;
    }

    public void refreshVolume(int chan) {
        if (chan >= 0 && chan < 16) {
            controlChange(chan, XSynth.VOLUME_MSB, this.baseVolume[chan]);
        }
    }

    public void setStyleMix(boolean on) {
        this.styleMix = on;
        if (on) {
            this.hatPrepared = false;
            updateHat(DRUMS_CHAN);
            updateHat(8);
        }
    }

    public float getStyleGain() {
        return this.styleGain;
    }

    public void setStyleGain(float gain) {
        this.styleGain = Math.max(0.0f, Math.min(1.5f, gain));
        for (int ch = 8; ch < 16; ch++) {
            refreshVolume(ch);
        }
    }

    private static double familyFactor(int chan, int program) {
        int fam = Math.max(0, Math.min(127, program)) / 8;
        double db = FAMILY_DB[fam];
        if (program >= 48 && program <= 55) {
            db = -6.0d;
        }
        if (chan >= 8 && chan <= 15) {
            db += ROLE_DB[chan - 8];
        }
        return Math.pow(10.0d, db / 40.0d);
    }

    private int trimVolume(int chan, int val) {
        if (chan == DRUMS_CHAN || getBank(chan) == DRUMS_BANK) {
            return Math.max(1, (int) Math.round(((double) val) * DRUM_TRIM));
        }
        int out = (int) Math.round(((double) val) * familyFactor(chan, getPreset(chan)));
        return Math.max(1, Math.min(127, out));
    }

    private void controlChange(int chan, int ctrl, int val) {
        if (chan >= 0 && chan < 16) {
            if (ctrl == XSynth.BANK_SELECT_MSB) {
                this.bankMsb[chan] = val;
            } else if (ctrl == XSynth.BANK_SELECT_LSB) {
                this.bankLsb[chan] = val;
            }
            if ((chan == 8 || chan == DRUMS_CHAN) && this.rhythmSub && (ctrl == XSynth.BANK_SELECT_MSB || ctrl == XSynth.BANK_SELECT_LSB)) {
                return;
            }
        }
        int val2 = tune(ctrl, val);
        int floor = 0;
        if (ctrl == XSynth.VOLUME_MSB && chan >= 0 && chan < 16) {
            this.baseVolume[chan] = val2;
            if (this.styleMix && chan >= 8) {
                val2 = trimVolume(chan, val2);
            }
            if (this.controls.get(chan).indexOfKey(ctrl) >= 0) {
                int pct = this.controls.get(chan).get(ctrl).intValue();
                val2 = Math.round(val2 * ((pct / 100.0f) + 1.0f));
                if (val2 > 127) {
                    val2 = 127;
                }
                if (val2 < 0) {
                    val2 = 0;
                }
            } else {
                val2 = xmDefaultVolume(chan, val2);
            }
            if (this.styleMix && chan >= 8) {
                val2 = Math.max(0, Math.min(127, Math.round(val2 * this.styleGain)));
            }
        } else {
            int v = getControl(chan, ctrl);
            if (v >= 0) {
                val2 = v;
            }
        }
        if (this.styleMix && chan >= 8 && ctrl == XSynth.EFFECTS_DEPTH3) {
            int prc = getPreset(chan);
            if (chan != DRUMS_CHAN && prc >= 48 && prc <= 55 && val2 < 36) {
                val2 = 36;
            }
            if (chan <= 10) {
                val2 = 0;
            }
        }
        if (this.styleMix && chan >= 8 && ctrl == XSynth.EFFECTS_DEPTH1) {
            if (chan > 9 && chan != 10) {
                floor = 44;
            }
            int pr = getPreset(chan);
            if (pr >= 0 && pr < 8 && chan != DRUMS_CHAN) {
                floor = 60;
            }
            if (val2 < floor) {
                val2 = floor;
            }
            if (chan <= 9) {
                val2 = (val2 * 6) / 10;
            } else if (chan == 10) {
                val2 = (val2 * 3) / 10;
            }
        }
        XSynth.midiPlayerCC(chan, ctrl, val2);
        if (ctrl == XSynth.VOLUME_MSB) {
            if (chan == DRUMS_CHAN || chan == 8) {
                syncAuxVolume();
            }
        }
    }

    private void syncAuxVolume() {
        int v = XSynth.midiPlayerGetCC(DRUMS_CHAN, XSynth.VOLUME_MSB);
        if (this.rhythmSub) {
            v = Math.max(v, XSynth.midiPlayerGetCC(8, XSynth.VOLUME_MSB));
        }
        int a = Math.max(0, Math.min(127, (int) Math.round(((double) v) * 1.27d)));
        if (this.hatPrepared) {
            XSynth.midiPlayerCC(6, XSynth.VOLUME_MSB, (int) Math.round(((double) a) * HAT_TRIM));
        }
        if (this.helperReady) {
            XSynth.midiPlayerCC(7, XSynth.VOLUME_MSB, a);
        }
    }

    private void programChange(int chan, int program) {
        if (chan == 8 && this.rhythmSub) {
            rhythmProgram(chan, program);
            refreshVolume(chan);
            return;
        }
        if (chan >= 0 && chan < 16 && chan != DRUMS_CHAN && chan != 8 && isSingleRequest(this.bankMsb[chan], this.bankLsb[chan], program) && this.singleSf > 0) {
            selectSingle(chan);
            return;
        }
        if (chan >= 0 && chan < 16 && chan != DRUMS_CHAN && chan != 8 && isWahRequest(this.bankMsb[chan], this.bankLsb[chan], program) && this.wahSf > 0) {
            selectWah(chan);
            return;
        }
        if (chan >= 0 && chan < 16) {
            leaveWah(chan);
            leaveSingle(chan);
            if (this.bankMsb[chan] == 126 && this.bankLsb[chan] == 0 && ((program == 43 || program == 44) && this.latinSf > 0 && latinEnabled)) {
                selectLatinKit(chan);
                return;
            }
            if (this.latinChan[chan]) {
                leaveLatin(chan);
            }
            if (chan == DRUMS_CHAN || this.bankMsb[chan] == 127) {
                selectDrumKit(chan, resolveStyleKit(this.bankMsb[chan], this.bankLsb[chan], program));
                if (this.styleMix && chan >= 8) {
                    refreshVolume(chan);
                    return;
                }
                return;
            }
        }
        XSynth.midiPlayerProgramChange(chan, program);
        if (this.styleMix && chan >= 8 && chan != DRUMS_CHAN && getBank(chan) != DRUMS_BANK) {
            if (getPreset(chan) != program) {
                XSynth.midiPlayerCC(chan, XSynth.BANK_SELECT_MSB, 0);
                XSynth.midiPlayerCC(chan, XSynth.BANK_SELECT_LSB, 0);
                XSynth.midiPlayerProgramChange(chan, program);
            }
            applyPianoReverb(chan);
            try {
                XSynth.midiPlayerSetGen(chan, 8, SoundStudio.toneFor(getPreset(chan), false));
            } catch (Throwable th) {
            }
        }
        if (this.styleMix && chan >= 8) {
            refreshVolume(chan);
        }
    }

    private void applyPianoReverb(int chan) {
        int pr = getPreset(chan);
        if (pr >= 0 && pr < 8 && XSynth.midiPlayerGetCC(chan, XSynth.EFFECTS_DEPTH1) < 76) {
            XSynth.midiPlayerCC(chan, XSynth.EFFECTS_DEPTH1, 76);
        }
    }

    private void pitchBend(int chan, int val) {
        XSynth.midiPlayerPitchBend(chan, val);
    }

    public int getRecordChan() {
        return this.recordChan;
    }

    public void setRecordChan(byte chan) {
        this.recordChan = chan;
    }

    public int getListenChan() {
        return this.listenChan;
    }

    public void setListenChan(byte chan) {
        this.listenChan = chan;
    }

    public void keyOn(int chan, int key, int vel) {
        if (chan < 0 || chan > 15 || key < 0 || key > 127) {
            return;
        }
        noteOn(chan, key, Math.max(1, Math.min(127, vel)));
    }

    public void keyOff(int chan, int key) {
        if (chan < 0 || chan > 15 || key < 0 || key > 127) {
            return;
        }
        noteOff(chan, key);
    }

    public void keysOff(int chan) {
        if (chan >= 0 && chan < 16) {
            XSynth.midiPlayerCC(chan, XSynth.ALL_NOTES_OFF, 0);
        }
    }

    public int getBaseVolume(int chan) {
        if (chan < 0 || chan >= 16) {
            return 100;
        }
        return this.baseVolume[chan];
    }

    public void setKeyVolume(int chan, int v) {
        if (chan >= 0 && chan < 16) {
            this.baseVolume[chan] = Math.max(0, Math.min(127, v));
            refreshVolume(chan);
        }
    }

    public void noteOn(byte key, byte vel) {
        if (vel == 0) {
            noteOff(key);
            return;
        }
        noteOn(this.recordChan, key, vel);
        if (this.recording && this.playing) {
            if (this.recordTrack == null) {
                this.recordTrack = new MidiTrack();
            }
            int millisecondsPerTick = (this.midiFile.getTempo().getMpqn() / Lame.R3MIX) / this.midiFile.getResolution();
            int tick = (int) ((System.currentTimeMillis() - this.lastBeatMillis) / ((long) millisecondsPerTick));
            MidiEvent e = new EventChannel(this.lastBeatTicks + tick, (byte) 9, this.recordChan, key, vel);
            this.recordTrack.insert(e);
        }
    }

    public void noteOff(byte key) {
        noteOff(this.recordChan, key);
        if (this.recording && this.playing) {
            if (this.recordTrack == null) {
                this.recordTrack = new MidiTrack();
            }
            int millisecondsPerTick = (this.midiFile.getTempo().getMpqn() / Lame.R3MIX) / this.midiFile.getResolution();
            int tick = (int) ((System.currentTimeMillis() - this.lastBeatMillis) / ((long) millisecondsPerTick));
            MidiEvent e = new EventChannel(this.lastBeatTicks + tick, (byte) 8, this.recordChan, key, (byte) 0);
            this.recordTrack.insert(e);
        }
    }

    public void execEvent(MidiEvent event) {
        if (event instanceof EventChannel) {
            EventChannel e = (EventChannel) event;
            switch (e.getType()) {
                case 8:
                    noteOff(e.getChannel(), e.getValue1());
                    break;
                case 9:
                    noteOn(e.getChannel(), e.getValue1(), e.getValue2());
                    break;
                case 11:
                    controlChange(e.getChannel(), e.getValue1(), e.getValue2());
                    break;
                case 12:
                    programChange(e.getChannel(), e.getValue1());
                    break;
                case MusicScore.TitleHeight /* 14 */:
                    pitchBend(e.getChannel(), ((e.getValue2() & 127) << 7) | (e.getValue1() & 127));
                    break;
            }
            if (this.recording && this.playing) {
                if (this.recordTrack == null) {
                    this.recordTrack = new MidiTrack();
                }
                int millisecondsPerTick = (this.midiFile.getTempo().getMpqn() / Lame.R3MIX) / this.midiFile.getResolution();
                int tick = (int) ((System.currentTimeMillis() - this.lastBeatMillis) / ((long) millisecondsPerTick));
                MidiEvent ne = new EventChannel(this.lastBeatTicks + tick, e.getType(), e.getChannel(), e.getValue1(), e.getValue2());
                this.recordTrack.insert(ne);
            }
        }
    }

    public int getNumerator() {
        return this.midiFile.getTimeSignature().getNumerator();
    }

    public int getResolution() {
        return this.midiFile.getResolution();
    }

    public MidiTrack getRecordTrack() {
        return this.recordTrack;
    }

    public MidiFile getMidiFile() {
        return this.midiFile;
    }

    public File getFile() {
        return this.file;
    }

    public void setFileAsync(final File f, final Runnable done) {
        stop();
        final int ticket = this.loadTicket + 1;
        this.loadTicket = ticket;
        final Handler h = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() { // from class: net.duceng.xsynth.Synth.1
            @Override // java.lang.Runnable
            public void run() {
                MidiFile mf = null;
                if (f != null) {
                    try {
                        FileInputStream in = new FileInputStream(f);
                        try {
                            mf = new MidiFile(in);
                            in.close();
                        } catch (Throwable th) {
                            in.close();
                            throw th;
                        }
                    } catch (Throwable t) {
                        t.printStackTrace();
                    }
                }
                final MidiFile loaded = mf;
                h.post(new Runnable() { // from class: net.duceng.xsynth.Synth.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (ticket == Synth.this.loadTicket) {
                            Synth.this.applyLoaded(f, loaded);
                            if (done != null) {
                                done.run();
                            }
                        }
                    }
                });
            }
        }, "midi-load").start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyLoaded(File f, MidiFile mf) {
        stop();
        this.file = f;
        if (f == null || mf == null) {
            this.midiFile = new MidiFile();
            this.scores = new boolean[0];
        } else {
            this.midiFile = mf;
            computeScores();
            this.styleMix = false;
            applyFileSetup();
        }
    }

    public void setFile(File f) {
        stop();
        this.file = f;
        if (this.file == null) {
            this.midiFile = new MidiFile();
            return;
        }
        try {
            this.midiFile = new MidiFile(new FileInputStream(this.file));
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        computeScores();
        this.styleMix = false;
        applyFileSetup();
    }

    private void computeScores() {
        this.scores = new boolean[this.midiFile.getCount()];
        int prog = -1;
        for (int c = 0; c < this.midiFile.getCount(); c++) {
            MidiTrack t = this.midiFile.getTracks().get(c);
            this.scores[c] = false;
            if (t.getChannel() >= 0) {
                if (prog == -1) {
                    this.scores[c] = true;
                    prog = t.getProgram();
                } else if (t.getProgram() == prog) {
                    this.scores[c] = true;
                }
            }
        }
    }

    public void clearOverrides(int from, int to) {
        for (int ch = from; ch <= to && ch < 16; ch++) {
            this.controls.get(ch).clear();
        }
    }

    public void resetChannels(int from, int to) {
        for (int ch = from; ch <= to && ch < 16; ch++) {
            leaveLatin(ch);
            leaveWah(ch);
            leaveSingle(ch);
            XSynth.midiPlayerCC(ch, XSynth.ALL_CTRL_OFF, 0);
            this.baseVolume[ch] = 100;
            XSynth.midiPlayerCC(ch, XSynth.VOLUME_MSB, 100);
            XSynth.midiPlayerCC(ch, XSynth.PAN_MSB, 64);
            XSynth.midiPlayerCC(ch, XSynth.EXPRESSION_MSB, 127);
            XSynth.midiPlayerCC(ch, XSynth.EFFECTS_DEPTH1, 40);
            XSynth.midiPlayerCC(ch, XSynth.EFFECTS_DEPTH3, 0);
            XSynth.midiPlayerPitchBend(ch, 8192);
            if (ch != DRUMS_CHAN) {
                XSynth.midiPlayerBankSelect(ch, 0);
            }
            XSynth.midiPlayerProgramChange(ch, 0);
            if (ch == 8) {
                this.latinChan[ch] = false;
            }
        }
    }

    private void applyFileSetup() {
        this.rhythmSub = false;
        resetChannels(0, 15);
        clearOverrides(0, 15);
        ArrayList<ArrayList<EventChannel>> perChan = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            perChan.add(new ArrayList<>());
        }
        boolean[] started = new boolean[16];
        TreeSet<MidiEvent> all = new TreeSet<>();
        for (MidiTrack t : this.midiFile.getTracks()) {
            all.addAll(t.getEvents());
        }
        for (MidiEvent ev : all) {
            if (ev instanceof EventChannel) {
                EventChannel e = (EventChannel) ev;
                int ch = e.getChannel() & StySection.Phrase2;
                if (e.getType() == 9 && e.getValue2() > 0) {
                    started[ch] = true;
                }
                if (!started[ch]) {
                    perChan.get(ch).add(e);
                }
            }
        }
        for (int ch2 = 0; ch2 < 16; ch2++) {
            ArrayList<EventChannel> l = perChan.get(ch2);
            for (EventChannel e2 : l) {
                if (e2.getType() == 11 && (e2.getValue1() == XSynth.BANK_SELECT_MSB || e2.getValue1() == XSynth.BANK_SELECT_LSB)) {
                    if (ch2 != DRUMS_CHAN) {
                        XSynth.midiPlayerCC(ch2, e2.getValue1(), e2.getValue2());
                    }
                }
            }
            for (EventChannel e3 : l) {
                if (e3.getType() == 12) {
                    if (ch2 == DRUMS_CHAN) {
                        XSynth.midiPlayerProgramChange(ch2, (e3.getValue1() / 8) * 8);
                    } else {
                        XSynth.midiPlayerProgramChange(ch2, e3.getValue1());
                    }
                }
            }
            for (EventChannel e4 : l) {
                if (e4.getType() == 11 && e4.getValue1() != XSynth.BANK_SELECT_MSB && e4.getValue1() != XSynth.BANK_SELECT_LSB) {
                    controlChange(ch2, e4.getValue1(), e4.getValue2());
                } else if (e4.getType() == 14) {
                    XSynth.midiPlayerPitchBend(ch2, ((e4.getValue2() & 127) << 7) | (e4.getValue1() & 127));
                }
            }
        }
    }

    public boolean isPlaying() {
        return this.playing;
    }

    public boolean isPause() {
        return this.pause;
    }

    public boolean isBeating() {
        return this.beating;
    }

    public boolean isRecording() {
        return this.recording;
    }

    public void play() {
        if (this.mExecutor == null) {
            this.mExecutor = Executors.newSingleThreadExecutor();
        }
        this.playing = true;
        this.pause = false;
        final int gen = this.runGen + 1;
        this.runGen = gen;
        this.mExecutor.execute(new Runnable() { // from class: net.duceng.xsynth.Synth.2
            @Override // java.lang.Runnable
            public void run() {
                Synth.this.playing(gen);
            }
        });
    }

    public void pause() {
        this.playing = false;
        this.pause = true;
    }

    public void stop() {
        this.playing = false;
        this.pause = false;
        this.lastBeatTicks = 0;
    }

    public void setBeating(boolean b) {
        this.beating = b;
    }

    public void setRecording(boolean r) {
        this.recording = r;
        if (this.recording) {
            this.recordTrack = new MidiTrack();
            this.recordTrack.setChannel(this.recordChan);
            this.recordTrack.setProgram((byte) getPreset(this.recordChan));
        }
    }

    public void playing() {
        playing(this.runGen);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playing(int gen) {
        this.playLoopActive = true;
        try {
            try {
                playingInner(gen);
            } catch (RuntimeException e) {
                Log.i("Synth", "Error reproduciendo: " + e);
            }
        } finally {
            this.playLoopActive = false;
        }
    }

    private boolean alive(int gen) {
        return this.playing && gen == this.runGen;
    }

    private boolean sleepUntil(long targetMs, int gen) {
        while (alive(gen)) {
            long d = targetMs - System.currentTimeMillis();
            if (d <= 0) {
                return true;
            }
            try {
                Thread.sleep(Math.min(d, 15L));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int eventPriority(MidiEvent e) {
        if (e instanceof EventChannel) {
            EventChannel c = (EventChannel) e;
            if (c.getType() == 8) {
                return 1;
            }
            if (c.getType() == 9 && c.getValue2() == 0) {
                return 1;
            }
            if (c.getType() == 9 && c.getValue2() > 0) {
                return 2;
            }
            return 0;
        }
        return 0;
    }

    /* JADX WARN: Code duplicated, block: B:160:0x03da */
    /* JADX WARN: Code duplicated, block: B:161:0x03dc */
    /* JADX WARN: Code duplicated, block: B:169:0x03ec */
    /* JADX WARN: Code duplicated, block: B:171:0x03f4 */
    /* JADX WARN: Code duplicated, block: B:206:? */
    /* JADX WARN: Code duplicated, block: B:207:? */
    private void playingInner(int gen) {
        int tick;
        int lastTick;
        int idx;
        boolean z;
        boolean current;
        int lastTick2;
        int beatTicks;
        boolean metronomeOnly;
        int beatTicks2;
        if (this.statusListener != null) {
            this.statusListener.onStatusChanged(true);
        }
        MetaTempo tempo = this.midiFile.getTempo();
        MetaTimeSignature ts = this.midiFile.getTimeSignature();
        int res = Math.max(1, this.midiFile.getResolution());
        int beatTicks3 = res * 4;
        for (int k = 0; k < ts.getDenominator() && beatTicks3 > 1; k++) {
            beatTicks3 /= 2;
        }
        int k2 = ts.getNumerator();
        int idx2 = Math.max(1, k2);
        ArrayList<MidiEvent> list = new ArrayList<>();
        for (MidiTrack t : this.midiFile.getTracks()) {
            list.addAll(t.getEvents());
        }
        if (this.recordTrack != null) {
            list.addAll(this.recordTrack.getEvents());
        }
        boolean metronomeOnly2 = list.isEmpty();
        int lastTick3 = 0;
        for (MidiEvent e : list) {
            lastTick3 = Math.max(lastTick3, e.getTick());
        }
        int idx3 = 0;
        if (metronomeOnly2) {
            int i = 0;
            while (i < idx2) {
                list.add(new EventChannel(i * beatTicks3, (byte) 9, DRUMS_CHAN, i == 0 ? this.beatNote1 : this.beatNote2, (byte) -1));
                i++;
            }
            tick = idx2 * beatTicks3;
        } else {
            int tick2 = 0;
            while (true) {
                list.add(new EventChannel(tick2, (byte) 9, DRUMS_CHAN, idx3 % idx2 == 0 ? this.beatNote1 : this.beatNote2, (byte) -1));
                idx3++;
                if (tick2 > lastTick3) {
                    break;
                }
                int beatTicks4 = beatTicks3;
                tick2 += beatTicks4;
                beatTicks3 = beatTicks4;
            }
            tick = tick2 + beatTicks3;
        }
        Collections.sort(list, new Comparator<MidiEvent>() { // from class: net.duceng.xsynth.Synth.3
            @Override // java.util.Comparator
            public int compare(MidiEvent a, MidiEvent b) {
                int ta = a.getTick();
                int tb = b.getTick();
                if (ta != tb) {
                    return ta < tb ? -1 : 1;
                }
                return Synth.eventPriority(a) - Synth.eventPriority(b);
            }
        });
        if (this.recording) {
            long beatMs = Math.max(1, tempo.getMpqn() / Lame.R3MIX);
            int i2 = 0;
            while (true) {
                if (i2 >= idx2 || !alive(gen)) {
                    lastTick = lastTick3;
                    idx = idx3;
                    break;
                }
                byte b = DRUMS_CHAN;
                MetaTimeSignature ts2 = ts;
                byte b2 = this.beatNote2;
                int perBar = idx2;
                int perBar2 = this.beatVelocity;
                noteOn(b, b2, perBar2);
                lastTick = lastTick3;
                idx = idx3;
                if (!sleepUntil(System.currentTimeMillis() + beatMs, gen)) {
                    break;
                }
                i2++;
                lastTick3 = lastTick;
                idx3 = idx;
                ts = ts2;
                idx2 = perBar;
            }
        } else {
            lastTick = lastTick3;
            idx = idx3;
        }
        int lastTick4 = tempo.getMpqn();
        int baseMpqn = Math.max(1, lastTick4);
        boolean first = true;
        while (alive(gen)) {
            int startTick = first ? this.lastBeatTicks : 0;
            boolean first2 = false;
            double curMpqn = baseMpqn;
            double curMpqn2 = curMpqn;
            double wall = System.currentTimeMillis();
            int prevTick = startTick;
            Iterator<MidiEvent> it = list.iterator();
            while (true) {
                if (it.hasNext()) {
                    lastTick2 = lastTick;
                    MidiEvent event = it.next();
                    if (!alive(gen)) {
                        beatTicks = beatTicks3;
                        metronomeOnly = metronomeOnly2;
                        break;
                    } else {
                        int tk = event.getTick();
                        if (tk >= startTick) {
                            beatTicks = beatTicks3;
                            if (tk <= prevTick) {
                                metronomeOnly = metronomeOnly2;
                            } else {
                                metronomeOnly = metronomeOnly2;
                                double factor = ((double) tempo.getMpqn()) / ((double) baseMpqn);
                                double d = ((((double) (tk - prevTick)) * curMpqn2) * factor) / 1000.0d;
                                double factor2 = res;
                                wall += d / factor2;
                                prevTick = tk;
                                long now = System.currentTimeMillis();
                                if (wall < now - 250) {
                                    wall = now;
                                }
                                if (!sleepUntil((long) wall, gen)) {
                                    break;
                                }
                            }
                            if (event instanceof MetaTempo) {
                                int m = ((MetaTempo) event).getMpqn();
                                if (m > 0) {
                                    metronomeOnly2 = metronomeOnly;
                                    curMpqn2 = m;
                                    beatTicks3 = beatTicks;
                                }
                            } else if (event instanceof EventChannel) {
                                EventChannel ec = (EventChannel) event;
                                int chan = ec.getChannel() & StySection.Phrase2;
                                if (!this.mutes[chan] || ec.getValue2() == -1) {
                                    switch (ec.getType()) {
                                        case 8:
                                            noteOff(chan, ec.getValue1());
                                            break;
                                        case 9:
                                            if (ec.getValue2() != -1) {
                                                noteOn(chan, ec.getValue1(), ec.getValue2());
                                            } else {
                                                if (this.beating) {
                                                    noteOn(chan, ec.getValue1(), this.beatVelocity);
                                                }
                                                this.lastBeatMillis = System.currentTimeMillis();
                                                this.lastBeatTicks = ec.getTick();
                                                BeatListener bl = this.beatListener;
                                                if (bl != null) {
                                                    bl.onBeating(ec.getTick());
                                                }
                                            }
                                            break;
                                        case 11:
                                            controlChange(chan, ec.getValue1(), ec.getValue2());
                                            break;
                                        case 12:
                                            programChange(chan, ec.getValue1());
                                            break;
                                        case MusicScore.TitleHeight /* 14 */:
                                            pitchBend(chan, ((ec.getValue2() & 127) << 7) | (ec.getValue1() & 127));
                                            break;
                                    }
                                }
                            }
                            metronomeOnly2 = metronomeOnly;
                            wall = wall;
                            beatTicks3 = beatTicks;
                        } else if (event instanceof MetaTempo) {
                            int m0 = ((MetaTempo) event).getMpqn();
                            if (m0 > 0) {
                                curMpqn2 = m0;
                            }
                        } else {
                            if (!(event instanceof EventChannel)) {
                                beatTicks2 = beatTicks3;
                            } else {
                                EventChannel c = (EventChannel) event;
                                int ch = c.getChannel() & StySection.Phrase2;
                                beatTicks2 = beatTicks3;
                                if (c.getType() == 12) {
                                    programChange(ch, c.getValue1());
                                } else if (c.getType() == 11) {
                                    controlChange(ch, c.getValue1(), c.getValue2());
                                } else if (c.getType() == 14) {
                                    pitchBend(ch, ((c.getValue2() & 127) << 7) | (c.getValue1() & 127));
                                }
                            }
                            beatTicks3 = beatTicks2;
                        }
                    }
                } else {
                    lastTick2 = lastTick;
                    beatTicks = beatTicks3;
                    metronomeOnly = metronomeOnly2;
                    break;
                }
            }
            if (alive(gen)) {
                double factor3 = ((double) tempo.getMpqn()) / ((double) baseMpqn);
                int endTick = tick;
                if (sleepUntil((long) (wall + ((((((double) Math.max(0, tick - prevTick)) * curMpqn2) * factor3) / 1000.0d) / ((double) res))), gen)) {
                    if (metronomeOnly) {
                        this.lastBeatTicks = 0;
                        tick = endTick;
                        idx = idx;
                        lastTick = lastTick2;
                        list = list;
                        first = first2;
                        metronomeOnly2 = metronomeOnly;
                        beatTicks3 = beatTicks;
                    } else if (!this.recording) {
                        if (gen == this.runGen) {
                            this.playing = false;
                            this.pause = false;
                        }
                    } else {
                        long beatMs2 = Math.max(1, tempo.getMpqn() / Lame.R3MIX);
                        long next = System.currentTimeMillis();
                        while (alive(gen)) {
                            if (this.beating) {
                                noteOn(DRUMS_CHAN, this.beatNote2, this.beatVelocity);
                            }
                            this.lastBeatMillis = System.currentTimeMillis();
                            this.lastBeatTicks += beatTicks;
                            long next2 = next + beatMs2;
                            if (sleepUntil(next2, gen)) {
                                next = next2;
                                tempo = tempo;
                            }
                        }
                    }
                }
            }
        }
        if (gen == this.runGen) {
            z = true;
        } else {
            z = false;
        }
        current = z;
        if (current) {
            this.lastBeatTicks = 0;
        }
        allNotesoff();
        if (current) {
            this.lastBeatMillis = 0L;
            if (this.statusListener != null) {
                this.statusListener.onStatusChanged(false);
            }
        }
    }

    public float getBeatPercent() {
        int interval = 60000 / this.midiFile.getTempo().getBpm();
        float elapsed = System.currentTimeMillis() - this.lastBeatMillis;
        return elapsed / interval;
    }

    public byte getBeatVelocity() {
        return this.beatVelocity;
    }

    public void setBeatVelocity(byte beatVelocity) {
        this.beatVelocity = beatVelocity;
    }

    public byte getBeatNote1() {
        return this.beatNote1;
    }

    public void setBeatNote1(byte beatNote1) {
        this.beatNote1 = beatNote1;
    }

    public byte getBeatNote2() {
        return this.beatNote2;
    }

    public void setBeatNote2(byte beatNote2) {
        this.beatNote2 = beatNote2;
    }

    public int getLastBeatTicks() {
        return this.lastBeatTicks;
    }

    public void setBeatListener(BeatListener l) {
        this.beatListener = l;
    }

    public void setStatusListener(StatusListener l) {
        this.statusListener = l;
    }
}
