package net.duceng.xsynth;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.duceng.midi.EventChannel;
import net.duceng.midi.MetaTempo;
import net.duceng.midi.MetaTimeSignature;
import net.duceng.midi.MidiEvent;
import net.duceng.midi.MidiFile;
import net.duceng.midi.MidiTrack;
import net.duceng.midi.MidiUtil;
import net.duceng.midi.StySection;
import net.duceng.xmidi.Settings;
import net.duceng.xmidi.util.MyArray;
import net.duceng.xmidi.widgets.MusicScore;

/* JADX INFO: loaded from: classes2.dex */
public class Synth {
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
    public static int DRUMS_BANK = 128;
    private static Synth instance = null;
    private static final double[] FAMILY_DB = {3.0d, 1.0d, -2.0d, 2.5d, 3.0d, -3.0d, -4.5d, -2.0d, -1.5d, -1.0d, -2.0d, -4.5d, -3.0d, 0.0d, 0.0d, -2.0d};
    private static final double[] ROLE_DB = {1.0d, 1.0d, -2.2d, 1.5d, 0.5d, -0.5d, -4.0d, -3.0d};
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
    /** Paneo que pidio el estilo para cada canal (-1 = ninguno: vale el paneo por defecto del perfil de escenario). */
    private final int[] stylePanVal = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1};
    private volatile float styleGain = 1.0f;
    /** Refuerzo general de volumen (la app sonaba baja). */
    static final float GAIN_BOOST = 2.0f;
    private static final double DRUM_TRIM = 0.89d;   // -2 dB
    private static final double HAT_TRIM = 0.74d;    // open hi-hat propio: antes 0.64 (quedaba flojo); ahora un poco mas fuerte, equilibrado con el resto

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

    // ---- kits de bateria disponibles por soundfont (banco 128) ----
    private final java.util.HashMap<String, java.util.TreeSet<Integer>> drumScan = new java.util.HashMap<>();
    private final java.util.HashMap<String, java.util.TreeMap<Integer, String>> drumNameScan = new java.util.HashMap<>();

    private java.util.TreeSet<Integer> drumPresetsOf(File f) {
        java.util.TreeSet<Integer> res = drumScan.get(f.getName());
        if (res != null) {
            return res;
        }
        res = new java.util.TreeSet<>();
        java.util.TreeMap<Integer, String> names = new java.util.TreeMap<>();
        try {
            java.io.RandomAccessFile raf = new java.io.RandomAccessFile(f, "r");
            try {
                byte[] hd = new byte[12];
                raf.readFully(hd);
                long pos = 12;
                long len = raf.length();
                while (pos + 12 <= len) {
                    raf.seek(pos);
                    byte[] ch = new byte[12];
                    raf.readFully(ch);
                    String id = new String(ch, 0, 4, "ISO-8859-1");
                    long sz = (ch[4] & 255L) | ((ch[5] & 255L) << 8) | ((ch[6] & 255L) << 16) | ((ch[7] & 255L) << 24);
                    String type = new String(ch, 8, 4, "ISO-8859-1");
                    if (id.equals("LIST") && type.equals("pdta")) {
                        long q = pos + 12;
                        long end = pos + 8 + sz;
                        while (q + 8 <= end) {
                            raf.seek(q);
                            byte[] sh = new byte[8];
                            raf.readFully(sh);
                            String sid = new String(sh, 0, 4, "ISO-8859-1");
                            long ssz = (sh[4] & 255L) | ((sh[5] & 255L) << 8) | ((sh[6] & 255L) << 16) | ((sh[7] & 255L) << 24);
                            if (sid.equals("phdr")) {
                                byte[] ph = new byte[(int) ssz];
                                raf.readFully(ph);
                                for (int i = 0; i + 38 <= ph.length; i += 38) {
                                    int prog = (ph[i + 20] & 255) | ((ph[i + 21] & 255) << 8);
                                    int bank = (ph[i + 22] & 255) | ((ph[i + 23] & 255) << 8);
                                    if (bank == DRUMS_BANK) {
                                        res.add(Integer.valueOf(prog));
                                        int e = 0;
                                        while (e < 20 && ph[i + e] != 0) {
                                            e++;
                                        }
                                        names.put(Integer.valueOf(prog), new String(ph, i, e, "ISO-8859-1").trim());
                                    }
                                }
                                break;
                            }
                            q += 8 + ssz + (ssz & 1);
                        }
                        break;
                    }
                    pos += 8 + sz + (sz & 1);
                }
            } finally {
                raf.close();
            }
        } catch (Throwable t) {
        }
        drumScan.put(f.getName(), res);
        drumNameScan.put(f.getName(), names);
        return res;
    }

    // ---- kits de bateria: nombres reales del soundfont y tres "Standard" separados ----
    // El Yamaha-SX700 GM trae 3 kits Standard: 1 = RealDrumKit, 2 = Standard Kit clasico, 3 = Studio Kit.
    private java.util.TreeMap<Integer, String> primaryKitNames() {
        File f = primarySf > 0 ? this.sfonts.get(primarySf) : null;
        if (f == null) {
            return new java.util.TreeMap<>();
        }
        drumPresetsOf(f);
        java.util.TreeMap<Integer, String> m = drumNameScan.get(f.getName());
        return m == null ? new java.util.TreeMap<Integer, String>() : m;
    }

    private static int standardNumber(String raw) {
        String n = raw.toLowerCase(java.util.Locale.ROOT).replace(" ", "");
        if (n.startsWith("standard") && n.length() > 8 && Character.isDigit(n.charAt(8))) {
            return n.charAt(8) - '0';
        }
        return 0;
    }

    /** {real, clasico, studio}: programa de cada kit en el soundfont principal (-1 si no existe). */
    private int[] kitRoles() {
        int[] r = {-1, -1, -1};
        java.util.TreeMap<Integer, String> m = primaryKitNames();
        boolean tri = false;
        int has = 0;
        for (java.util.Map.Entry<Integer, String> e : m.entrySet()) {
            int n = standardNumber(e.getValue());
            if (n >= 1 && n <= 3) {
                has |= 1 << (n - 1);
            }
        }
        tri = has == 7;
        for (java.util.Map.Entry<Integer, String> e : m.entrySet()) {
            String low = e.getValue().toLowerCase(java.util.Locale.ROOT);
            int n = standardNumber(e.getValue());
            int prog = e.getKey().intValue();
            if (low.contains("real")) {
                if (r[0] < 0) {
                    r[0] = prog;
                }
            } else if (low.contains("studio")) {
                if (r[2] < 0) {
                    r[2] = prog;
                }
            } else if (tri && n == 1) {
                if (r[0] < 0) {
                    r[0] = prog;
                }
            } else if (tri && n == 3) {
                if (r[2] < 0) {
                    r[2] = prog;
                }
            } else if (low.contains("standard") && r[1] < 0) {
                r[1] = prog;
            }
        }
        return r;
    }

    /** Kit clasico (el que usa la mayoria de ritmos). */
    public int classicKit() {
        int[] r = kitRoles();
        if (r[1] >= 0) {
            return r[1];
        }
        java.util.TreeMap<Integer, String> m = primaryKitNames();
        return m.isEmpty() ? 0 : m.firstKey().intValue();
    }

    private String kitDisplayName(String raw) {
        int[] r = kitRoles();
        int prog = -1;
        for (java.util.Map.Entry<Integer, String> e : primaryKitNames().entrySet()) {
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

    /** Lista de kits para los dialogos (nombres del soundfont principal + Pop Latin Kit); si no hay, devuelve la lista por defecto. */
    public String[] drumKitNames(String[] fallback) {
        java.util.TreeMap<Integer, String> m = primaryKitNames();
        if (m.isEmpty()) {
            return fallback;
        }
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        for (java.util.Map.Entry<Integer, String> e : m.entrySet()) {
            out.add(kitDisplayName(e.getValue()));
        }
        if (latinSf > 0 && latinEnabled) {
            out.add("Pop Latin Kit");
        }
        return out.toArray(new String[0]);
    }

    /** Programa del kit en la posicion `pos` de drumKitNames(). */
    public int drumKitPreset(int pos, int dfix) {
        java.util.TreeMap<Integer, String> m = primaryKitNames();
        if (m.isEmpty()) {
            return pos == 7 ? LATIN_PRESET : dfix * pos;
        }
        if (pos >= m.size()) {
            return LATIN_PRESET;
        }
        int i = 0;
        for (Integer k : m.keySet()) {
            if (i++ == pos) {
                return k.intValue();
            }
        }
        return classicKit();
    }

    /** Nombre del kit para un programa de bateria. */
    public String drumLabel(int preset, String[] fallback) {
        if (preset == LATIN_PRESET) {
            return "Pop Latin Kit";
        }
        String raw = primaryKitNames().get(Integer.valueOf(preset));
        if (raw != null) {
            return kitDisplayName(raw);
        }
        return fallback[Math.max(0, Math.min(fallback.length - 1, drumIndex(preset)))];
    }

    /**
     * Kit que corresponde a lo que pide un ritmo (banco MSB/LSB y programa Yamaha).
     * 127/0/0 y 127/0/1 (Standard Kit 1/2) -> kit clasico; 127/0/2 -> Studio Kit; 127/LSB>0 -> Real Drum Kit.
     * Cada peticion nueva se anota en kits.log para ajustar la tabla con ritmos reales.
     */
    public int resolveStyleKit(int msb, int lsb, int prog) {
        int[] r = kitRoles();
        int out = prog;
        if (msb == 127 && lsb != 0 && r[0] >= 0) {
            out = r[0];
        } else if (prog == 0 || prog == 1) {
            out = classicKit();
        } else if (prog == 2 && msb != 126 && r[2] >= 0) {
            out = r[2];
        } else if (msb == 127 && lsb == 0) {
            // Kits propios de Yamaha (127/0/n, n = numero de la lista de voces - 1) que no existen en un soundfont GM:
            // se acercan al kit mas parecido; los kits GM (8 Room, 16 Rock, 24 Electro, 25 Analog, 32 Jazz, 40 Brush, 48 Symphony)
            // se piden tal cual y, si el soundfont no los trae, selectDrumKit cae al Standard.
            switch (prog) {
                case 4: // Hit Kit
                case 80:
                    out = classicKit();
                    break;
                case 27: // Dance Kit
                case 56: // Hip Hop Kit
                case 57: // Break Kit
                    out = 24;
                    break;
                case 58: // Analog T8
                case 59: // Analog T9
                    out = 25;
                    break;
                case 86: // Studio Kit
                case 87: // Power Kit 1
                case 88: // Power Kit 2
                    out = r[2] >= 0 ? r[2] : classicKit();
                    break;
                default:
                    break;
            }
        }
        logKit(msb, lsb, prog, out);
        return out;
    }

    private final java.util.HashSet<String> kitLogged = new java.util.HashSet<>();

    private void logKit(int msb, int lsb, int prog, int out) {
        String key = msb + "/" + lsb + "/" + prog;
        if (!kitLogged.add(key) || kitLogged.size() > 200) {
            return;
        }
        try {
            java.io.FileWriter w = new java.io.FileWriter(new File(new File(PATH_FONT).getParentFile(), "kits.log"), true);
            w.write("pide " + key + " -> kit " + out + " (" + primaryKitNames().get(Integer.valueOf(out)) + ")\n");
            w.close();
        } catch (Throwable ignored) {
        }
    }

    /** Eleccion manual de kit (programa exacto del soundfont). */
    public void setDrumKit(int chan, int program) {
        if (chan < 0 || chan > 15) {
            return;
        }
        if (program == LATIN_PRESET && this.latinSf > 0 && latinEnabled) {
            selectLatinKit(chan);
            return;
        }
        leaveLatin(chan);
        selectDrumKit(chan, program);
        if (this.styleMix && chan >= 8) {
            refreshVolume(chan);
        }
    }

    /** Kit estandar de bateria en un canal que no es el 9 (la percusion del ritmo, canal 8). */
    public void selectDrumKit(int chan, int wanted) {
        if (chan < 0 || chan > 15) {
            return;
        }
        int[] tries = {wanted, wanted - (wanted % 8), classicKit()};
        java.util.ArrayList<Integer> ids = new java.util.ArrayList<>();
        if (primarySf > 0) {
            ids.add(Integer.valueOf(primarySf));
        }
        for (int i = 0; i < this.sfonts.size(); i++) {
            int id = this.sfonts.keyAt(i);
            if (id != primarySf && id != latinSf) {
                ids.add(Integer.valueOf(id));
            }
        }
        for (int want : tries) {
            for (Integer id : ids) {
                File f = this.sfonts.get(id.intValue());
                if (f != null && drumPresetsOf(f).contains(Integer.valueOf(want))) {
                    XSynth.midiPlayerProgramSelect(chan, id.intValue(), DRUMS_BANK, want);
                    drumProg[chan] = want;
                    updateHat(chan);
                    return;
                }
            }
        }
        if (primarySf > 0) {
            int c = classicKit();
            XSynth.midiPlayerProgramSelect(chan, primarySf, DRUMS_BANK, c);
            drumProg[chan] = c;
            updateHat(chan);
        }
    }

    private final int[] drumProg = new int[16];
    public static final int RHYTHM_SUB = 8;
    private volatile boolean rhythmSub = false;

    /** El canal 8 del ritmo es la percusion (segundo Standard Kit), independiente de la bateria del canal 9. */
    public void enableRhythmSub(boolean on) {
        this.rhythmSub = on;
        if (on) {
            this.bankMsb[RHYTHM_SUB] = 127;
            this.bankLsb[RHYTHM_SUB] = 0;
            selectDrumKit(RHYTHM_SUB, 0);
        }
    }


    /** Kits de percusion latina de Yamaha (banco 126/0): 40-41 = Cuban Kit, 43-44 = Pop Latin Kit -> se usa el Pop Latin Kit del soundfont. */
    static boolean isLatinKitRequest(int msb, int lsb, int program) {
        return msb == 126 && lsb == 0 && (program == 40 || program == 41 || program == 43 || program == 44);
    }

    /** Programa pedido por el ritmo para el canal de percusion/bateria (Yamaha 127/0/n o 126/0/43..44 = Pop Latin Kit). */
    private void rhythmProgram(int chan, int program) {
        if (isLatinKitRequest(this.bankMsb[chan], this.bankLsb[chan], program) && this.latinSf > 0 && latinEnabled) {
            selectLatinKit(chan);
            return;
        }
        leaveLatin(chan);
        selectDrumKit(chan, resolveStyleKit(this.bankMsb[chan], this.bankLsb[chan], program));
    }

    // ---- teclas del Pop Latin Kit que se toman del Standard Kit del soundfont elegido (2o con punto azul) ----
    public static final int HELPER_CHAN = 7;
    private String secondName = "";
    private boolean helperReady = false;

    private static int redirectKey(int key) {
        switch (key) {
            case 24:
                return 63; // C1: conga abierta aguda -> Standard Kit D#4
            case 31:
                return 64; // G1: conga abierta grave -> Standard Kit E4
            case 36:
                return 60; // C2: bongo -> Standard Kit C4
            case 84:
                return 84; // C6: brillo / campanitas del Standard Kit
            default:
                return -1;
        }
    }

    /** Ganancia de velocidad y numero de voces apiladas (+6 dB cada duplicado) para igualar al resto del kit. */
    private static float redirectGain(int key) {
        return key == 36 ? 1.1f : (key == 24 || key == 31 ? 1.3f : 1.0f);
    }

    private static int redirectStack(int key) {
        return key == 36 ? 2 : 1;
    }

    private void prepareHelper() {
        File f = null;
        if (secondName != null && secondName.length() > 0) {
            f = new File(PATH_FONT, secondName);
            if (this.sfonts.indexOfValue(f) < 0) {
                f = null;
            }
        }
        int id = -1;
        if (f != null) {
            id = this.sfonts.keyAt(this.sfonts.indexOfValue(f));
        } else if (primarySf > 0) {
            id = primarySf;
            f = this.sfonts.get(primarySf);
        }
        helperReady = false;
        if (id <= 0 || f == null) {
            return;
        }
        java.util.TreeSet<Integer> kits = drumPresetsOf(f);
        int cl = classicKit();
        int want = (f == this.sfonts.get(primarySf) && kits.contains(Integer.valueOf(cl))) ? cl : (kits.contains(Integer.valueOf(0)) ? 0 : (kits.isEmpty() ? -1 : kits.first().intValue()));
        if (want < 0) {
            return;
        }
        XSynth.midiPlayerProgramSelect(HELPER_CHAN, id, DRUMS_BANK, want);
        XSynth.midiPlayerCC(HELPER_CHAN, XSynth.VOLUME_MSB, 127);
        XSynth.midiPlayerCC(HELPER_CHAN, XSynth.PAN_MSB, 64);
        XSynth.midiPlayerCC(HELPER_CHAN, XSynth.EXPRESSION_MSB, 127);
        XSynth.midiPlayerCC(HELPER_CHAN, XSynth.EFFECTS_DEPTH1, 40);
        helperReady = true;
        syncAuxVolume();
    }

    // ---- SingleCoil Guitar (MegaVoice Yamaha 8/3/4) ----
    public static final int SINGLE_PROGRAM = 129;
    public static final int SINGLE_BANK = 121;
    public static final String SINGLE_FILE = "SingleCoilGuitar_v3.sf2";
    private int singleSf = -1;
    private final boolean[] singleChan = new boolean[16];

    private static boolean isSingleRequest(int msb, int lsb, int prog) {
        return msb == 8 && lsb == 3 && prog == 3;
    }

    public void selectSingle(int chan) {
        if (singleSf > 0 && chan >= 0 && chan < 16) {
            latinChan[chan] = false;
            wahChan[chan] = false;
            singleChan[chan] = true;
            XSynth.midiPlayerProgramSelect(chan, singleSf, SINGLE_BANK, 0);
            if (this.styleMix && chan >= 8) {
                refreshVolume(chan);
            }
        }
    }

    private void leaveSingle(int chan) {
        if (chan >= 0 && chan < 16 && singleChan[chan]) {
            singleChan[chan] = false;
            if (primarySf > 0) {
                setSFont(chan, primarySf);
            }
            XSynth.midiPlayerBankSelect(chan, chan == DRUMS_CHAN ? DRUMS_BANK : 0);
        }
    }

    private void loadSingle(Context content) {
        try {
            try {
                new File(PATH_FONT, "SingleCoilGuitar.sf2").delete();
                new File(PATH_FONT, "SingleCoilGuitar_v2.sf2").delete();
            } catch (Throwable ignored) {
            }
            File f = new File(PATH_FONT, SINGLE_FILE);
            if (!f.exists()) {
                InputStream in = content.getAssets().open(SINGLE_FILE);
                OutputStream out = new FileOutputStream(f);
                byte[] buff = new byte[16384];
                int n;
                while ((n = in.read(buff)) > 0) {
                    out.write(buff, 0, n);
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
        } catch (Throwable t) {
            this.singleSf = -1;
        }
    }

    // ---- Wah Guitar (voz de los Yamaha SX600+ que no existe en los soundfonts GM) ----
    public static final int WAH_PROGRAM = 128;
    public static final int WAH_BANK = 120;
    public static final String WAH_FILE = "WahGuitar.sf2";
    private int wahSf = -1;
    private final boolean[] wahChan = new boolean[16];

    /** Bancos Yamaha que piden la voz Wah Guitar. */
    private static boolean isWahRequest(int msb, int lsb, int prog) {
        // Sin deteccion automatica: los codigos anteriores eran suposiciones y reemplazaban otras guitarras.
        // La Wah Guitar sigue disponible eligiendola a mano (voz 128).
        return false;
    }

    public void selectWah(int chan) {
        if (wahSf > 0 && chan >= 0 && chan < 16) {
            latinChan[chan] = false;
            singleChan[chan] = false;
            wahChan[chan] = true;
            XSynth.midiPlayerProgramSelect(chan, wahSf, WAH_BANK, 0);
            if (this.styleMix && chan >= 8) {
                refreshVolume(chan);
            }
        }
    }

    private void leaveWah(int chan) {
        if (chan >= 0 && chan < 16 && wahChan[chan]) {
            wahChan[chan] = false;
            if (primarySf > 0) {
                setSFont(chan, primarySf);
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
                int n;
                while ((n = in.read(buff)) > 0) {
                    out.write(buff, 0, n);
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
        } catch (Throwable t) {
            this.wahSf = -1;
        }
    }

    // ---- Voces libres del SX700 Restoration Project (CC0): Vibraphone, Synth Strings 1 y 2, FX 2 Soundtrack, FX 6 Goblins ----
    public static final String REST_FILE_2 = "RestoLibre_P2.sf2"; // Parte 2: Vibraphone (GM 11)
    public static final String REST_FILE_8 = "RestoLibre_P8.sf2"; // Parte 8: GM 50, 51, 97 y 101
    public static boolean restEnabled = true;
    private int rest2Sf = -1;
    private int rest8Sf = -1;
    // Electric Bass (Finger), GM 33, extraido del SX700 GM: solo se usa si el soundfont principal es el SX700
    public static final String BASS_FILE = "RestoLibre_BajoFinger.sf2";
    public static boolean bassFixEnabled = true;
    private int bassSf = -1;

    /** true si el soundfont principal (el que esta activo) es el Yamaha SX700. */
    private boolean primaryIsSx700() {
        try {
            File f = this.sfonts.get(this.primarySf);
            if (f == null) {
                return false;
            }
            String n = f.getName().toLowerCase().replace(" ", "").replace("_", "").replace("-", "");
            return n.contains("sx700");
        } catch (Throwable t) {
            return false;
        }
    }

    /** Copia el soundfont desde los assets (si falta) y lo carga. Devuelve su id o -1. */
    private int loadRestFile(Context content, String name) {
        try {
            File f = new File(PATH_FONT, name);
            if (!f.exists()) {
                File tmp = new File(PATH_FONT, name + ".tmp");
                InputStream in = content.getAssets().open(name);
                OutputStream out = new FileOutputStream(tmp);
                byte[] buff = new byte[16384];
                int n;
                while ((n = in.read(buff)) > 0) {
                    out.write(buff, 0, n);
                }
                out.close();
                in.close();
                if (!tmp.renameTo(f)) {
                    return -1;
                }
            }
            if (this.sfonts.indexOfValue(f) < 0) {
                loadSFont(f);
            }
            int idx = this.sfonts.indexOfValue(f);
            return idx >= 0 ? this.sfonts.keyAt(idx) : -1;
        } catch (Throwable t) {
            return -1;
        }
    }

    private Context restCtx;

    private void loadRest(Context content) {
        this.restCtx = content.getApplicationContext();
        VoiceRouting.load(this.restCtx);
        FxEngine.load(this.restCtx);
        if (restEnabled) {
            if (rest2Sf <= 0) {
                rest2Sf = loadRestFile(content, REST_FILE_2);
            }
            if (rest8Sf <= 0) {
                rest8Sf = loadRestFile(content, REST_FILE_8);
            }
        }
        if (bassSf <= 0 && bassFixEnabled && primaryIsSx700()) {
            bassSf = loadRestFile(content, BASS_FILE);
        }
    }

    /**
     * Banco melodico: todo menos los kits de bateria (126/127/128) y los efectos (64). Un ritmo puede pedir un Finger Bass en cualquier
     * variacion (LSB distinto de 0, bancos GS/XG o de Yamaha); el soundfont SX700 no trae ninguna, asi que cuenta como el programa GM.
     */
    private static boolean melodicBank(int msb) {
        return msb != 64 && msb != 126 && msb != 127 && msb != DRUMS_BANK;
    }

    /** Id del soundfont libre que trae ese programa GM, o -1. */
    private int restSfFor(int prog) {
        switch (prog) {
            case 11:
                return restEnabled ? rest2Sf : -1;
            case 33:
                if (!bassFixEnabled || !primaryIsSx700()) {
                    return -1;
                }
                if (bassSf <= 0 && restCtx != null) {
                    bassSf = loadRestFile(restCtx, BASS_FILE); // el soundfont principal se cambio a SX700 despues del arranque
                }
                return bassSf > 0 ? bassSf : -1;
            case 50:
            case 51:
            case 97:
            case 101:
                return restEnabled ? rest8Sf : -1;
            default:
                return -1;
        }
    }

    private boolean onRestSf(int chan) {
        int sf = XSynth.midiPlayerGetSFont(chan);
        return sf > 0 && (sf == rest2Sf || sf == rest8Sf || sf == bassSf);
    }

    // ---- Ruteo de voces elegido por el usuario (Turno 3, VoiceRouting) ----
    /** Maximo de soundfonts extra que el ruteo del usuario mantiene cargados a la vez (cada uno ocupa RAM). */
    public static final int MAX_USER_SF = 4;
    private final ArrayList<Integer> userSfIds = new ArrayList<>(); // los que cargo el ruteo, el mas antiguo primero
    private final boolean[] userChan = new boolean[16];            // canal ruteado por una regla del usuario
    private final int[] reqProg = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1}; // programa GM pedido por canal

    private boolean sfInUse(int id) {
        for (int c = 0; c < 16; c++) {
            if (XSynth.midiPlayerGetSFont(c) == id) {
                return true;
            }
        }
        return false;
    }

    /** Id del soundfont (carpeta sf2) que pide una regla; lo carga si hace falta y descarta uno libre si se pasa del limite. -1 si no se puede. */
    private int userSfId(String name) {
        try {
            synchronized (userSfIds) {
                File f = new File(PATH_FONT, name);
                if (!f.exists()) {
                    return -1;
                }
                int idx = this.sfonts.indexOfValue(f);
                if (idx >= 0) {
                    return this.sfonts.keyAt(idx);
                }
                while (userSfIds.size() >= MAX_USER_SF) {
                    int victim = -1;
                    for (int i = 0; i < userSfIds.size(); i++) {
                        if (!sfInUse(userSfIds.get(i))) {
                            victim = userSfIds.get(i);
                            break;
                        }
                    }
                    if (victim < 0) {
                        return -1; // todos en uso: se queda con la voz de siempre
                    }
                    userSfIds.remove(Integer.valueOf(victim));
                    File vf = this.sfonts.get(victim);
                    if (vf != null) {
                        unloadSFont(vf);
                    }
                }
                int id = loadSFont(f);
                if (id > 0) {
                    userSfIds.add(id);
                }
                return id;
            }
        } catch (Throwable t) {
            return -1;
        }
    }

    /** Aplica la regla del usuario a un canal. true si la voz quedo seleccionada en el soundfont de la regla. */
    private boolean routeUser(int chan, int prog) {
        try {
            if (!VoiceRouting.isEnabled()) {
                return false;
            }
            VoiceRouting.Rule r = VoiceRouting.find(chan, prog);
            if (r == null) {
                return false;
            }
            int sf = userSfId(r.sf);
            if (sf <= 0) {
                return false;
            }
            XSynth.midiPlayerProgramSelect(chan, sf, r.bank, r.preset < 0 ? prog : r.preset);
            if (XSynth.midiPlayerGetSFont(chan) != sf) {
                return false;
            }
            userChan[chan] = true;
            if (this.styleMix && chan >= 8) {
                try {
                    XSynth.midiPlayerSetGen(chan, 8, 0);
                } catch (Throwable ignored) {
                }
                refreshVolume(chan);
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Un canal que salio de una regla del usuario vuelve al banco que se habia pedido y al soundfont principal. */
    private void leaveUser(int chan) {
        if (!userChan[chan]) {
            return;
        }
        userChan[chan] = false;
        try {
            XSynth.midiPlayerCC(chan, XSynth.BANK_SELECT_MSB, this.bankMsb[chan]);
            XSynth.midiPlayerCC(chan, XSynth.BANK_SELECT_LSB, this.bankLsb[chan]);
            if (primarySf > 0) {
                setSFont(chan, primarySf);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Soundfonts .sf2 instalados que el usuario puede elegir (sin los internos de la app). */
    public static ArrayList<String> userSoundfonts() {
        ArrayList<String> out = new ArrayList<>();
        try {
            String[] skip = {REST_FILE_2, REST_FILE_8, BASS_FILE, HAT_FILE, LATIN_FILE, SINGLE_FILE, WAH_FILE};
            File[] fs = new File(PATH_FONT).listFiles();
            if (fs != null) {
                for (File f : fs) {
                    String n = f.getName();
                    boolean internal = false;
                    for (String k : skip) {
                        if (k.equalsIgnoreCase(n)) {
                            internal = true;
                        }
                    }
                    if (f.isFile() && n.toLowerCase().endsWith(".sf2") && !internal && n.indexOf('|') < 0 && n.indexOf(';') < 0) {
                        out.add(n);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        Collections.sort(out, String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    /** Vuelve a aplicar la tabla a las voces que suenan ahora (despues de editarla). */
    public void refreshRouting(Context c) {
        try {
            VoiceRouting.load(c);
            loadRest(c);
            for (int chan = 0; chan < 16; chan++) {
                if (chan == DRUMS_CHAN || chan == RHYTHM_SUB || XSynth.midiPlayerGetBank(chan) == DRUMS_BANK) {
                    continue;
                }
                int prog = reqProg[chan] >= 0 ? reqProg[chan] : XSynth.midiPlayerGetPreset(chan);
                if (prog >= 0 && prog < 128) {
                    setPreset(chan, prog);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static final int TEST_CHAN = 2; // canal libre del teclado (0, 1, 3 y 4 son Right 1, Right 2, Left y Right 3)

    /** Toca una nota de prueba con la tabla actual y deja el canal como estaba. */
    public void playRouteTest(final int prog, final int note) {
        try {
            final int ch = TEST_CHAN;
            final int oSf = XSynth.midiPlayerGetSFont(ch);
            final int oBank = XSynth.midiPlayerGetBank(ch);
            final int oPre = XSynth.midiPlayerGetPreset(ch);
            final int oReq = reqProg[ch];
            setPreset(ch, prog);
            XSynth.midiPlayerCC(ch, XSynth.VOLUME_MSB, 110);
            keyOn(ch, note, 100);
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                public void run() {
                    try {
                        keyOff(ch, note);
                        if (oSf > 0) {
                            XSynth.midiPlayerProgramSelect(ch, oSf, oBank, oPre);
                        }
                        userChan[ch] = false;
                        reqProg[ch] = oReq;
                    } catch (Throwable ignored) {
                    }
                }
            }, 1100L);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Voces GM del banco 0 que trae el proyecto libre: el canal usa ese soundfont. Si el canal estaba en uno de ellos y
     * ahora pide otra cosa, vuelve al soundfont principal. Devuelve true si la voz ya quedo seleccionada.
     */
    private boolean routeRest(int chan, boolean gmBank, int prog) {
        if (chan < 0 || chan > 15 || chan == DRUMS_CHAN) {
            return false;
        }
        try {
            reqProg[chan] = gmBank ? prog : -1;
            if (gmBank && routeUser(chan, prog)) {
                return true;
            }
            leaveUser(chan);
            int want = gmBank ? restSfFor(prog) : -1;
            if (want > 0) {
                XSynth.midiPlayerProgramSelect(chan, want, 0, prog);
                if (this.styleMix && chan >= 8) {
                    try {
                        XSynth.midiPlayerSetGen(chan, 8, prog == 33 ? SoundStudio.toneFor(prog, false) : 0); // el bajo del SX700 conserva su ajuste de tono; las voces libres traen el suyo
                    } catch (Throwable ignored) {
                    }
                    refreshVolume(chan);
                }
                return true;
            }
            if (primarySf > 0 && onRestSf(chan)) {
                setSFont(chan, primarySf);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** Activa o apaga las voces libres (Ajustes). Se aplica enseguida a los canales que ya las usan. */
    public void setRestEnabled(Context c, boolean on) {
        restEnabled = on;
        refreshRest(c);
    }

    /** Activa o apaga el Finger Bass de respaldo (solo actua con el SX700 como soundfont principal). */
    public void setBassFixEnabled(Context c, boolean on) {
        bassFixEnabled = on;
        refreshRest(c);
    }

    private void refreshRest(Context c) {
        try {
            loadRest(c);
            for (int chan = 0; chan < 16; chan++) {
                if (chan == DRUMS_CHAN || XSynth.midiPlayerGetBank(chan) == DRUMS_BANK) {
                    continue;
                }
                int prog = XSynth.midiPlayerGetPreset(chan);
                int want = melodicBank(XSynth.midiPlayerGetBank(chan)) ? restSfFor(prog) : -1;
                int cur = XSynth.midiPlayerGetSFont(chan);
                if ((want > 0 && cur != want) || (want <= 0 && onRestSf(chan))) {
                    setPreset(chan, prog);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Open Hi-hat de reemplazo (tecla 46 del Standard Kit clasico) ----
    public static final int HAT_CHAN = 6;
    public static final int HAT_PRESET = 121;
    public static final String HAT_FILE = "OpenHat_v1.sf2";
    private int hatSf = -1;
    private boolean hatPrepared = false;
    private final boolean[] hatChan = new boolean[16];

    private void loadHat(Context content) {
        try {
            File f = new File(PATH_FONT, HAT_FILE);
            if (!f.exists()) {
                InputStream in = content.getAssets().open(HAT_FILE);
                OutputStream out = new FileOutputStream(f);
                byte[] buff = new byte[16384];
                int n;
                while ((n = in.read(buff)) > 0) {
                    out.write(buff, 0, n);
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
        } catch (Throwable t) {
            this.hatSf = -1;
        }
    }

    /** Activa el open hi-hat propio en canales cuyo kit es el Standard clasico. */
    private void updateHat(int chan) {
        if (chan < 0 || chan > 15) {
            return;
        }
        boolean on = hatSf > 0 && !latinChan[chan] && drumProg[chan] == classicKit();
        hatChan[chan] = on;
        if (on && !hatPrepared) {
            XSynth.midiPlayerProgramSelect(HAT_CHAN, hatSf, DRUMS_BANK, HAT_PRESET);
            XSynth.midiPlayerCC(HAT_CHAN, XSynth.VOLUME_MSB, 127);
            XSynth.midiPlayerCC(HAT_CHAN, XSynth.EXPRESSION_MSB, 127);
            XSynth.midiPlayerCC(HAT_CHAN, XSynth.PAN_MSB, 64);
            XSynth.midiPlayerCC(HAT_CHAN, XSynth.EFFECTS_DEPTH1, 18);
            XSynth.midiPlayerCC(HAT_CHAN, XSynth.EFFECTS_DEPTH3, 0);
            hatPrepared = true;
            syncAuxVolume();
        }
    }

    public static final int LATIN_PRESET = 120;
    public static final String LATIN_FILE = "PopLatinKit_v2.sf2";
    public static boolean latinEnabled = true;
    private int primarySf = -1;
    private int latinSf = -1;
    private final boolean[] latinChan = new boolean[16];
    private final int[] bankMsb = new int[16];
    private final int[] bankLsb = new int[16];

    /** Indice del kit en la lista de nombres de bateria (Pop Latin Kit = 7). */
    public static int drumIndex(int preset) {
        return preset == LATIN_PRESET ? 7 : preset / 8;
    }

    public boolean hasLatinKit() {
        return latinSf > 0 && latinEnabled;
    }

    public void selectLatinKit(int chan) {
        if (latinSf > 0 && latinEnabled && chan >= 0 && chan < 16) {
            latinChan[chan] = true;
            hatChan[chan] = false;
            XSynth.midiPlayerProgramSelect(chan, latinSf, DRUMS_BANK, LATIN_PRESET);
            prepareHelper();
        }
    }

    private void leaveLatin(int chan) {
        if (chan >= 0 && chan < 16 && latinChan[chan]) {
            latinChan[chan] = false;
            if (primarySf > 0) {
                setSFont(chan, primarySf);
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
                int n;
                while ((n = in.read(buff)) > 0) {
                    out.write(buff, 0, n);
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
        } catch (Throwable t) {
            this.latinSf = -1;
        }
    }

    public void setFallbackByName(String name) {
        this.secondName = name == null ? "" : name;
        this.helperReady = false;
        this.hatPrepared = false;
        if (name != null && name.length() != 0) {
            File file = new File(PATH_FONT + "/" + name);
            if (this.sfonts.indexOfValue(file) < 0) {
                if (file.exists()) {
                    loadSFont(file);
                }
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
        return Build.VERSION.SDK_INT < 23 || c.checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == 0;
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
            } catch (Throwable ignored) {
            }
            int gain = pref.getInt(Settings.SYNTH_GAIN, 3);
            setGain(gain / 10.0f);
            int polyphony = pref.getInt(Settings.SYNTH_POLYPHONY, 128);
            setPolyphony(polyphony);
            this.beatVelocity = (byte) pref.getInt(Settings.SYNTH_BEATVEL, 75);
            this.beatNote1 = (byte) pref.getInt(Settings.SYNTH_BEATNOTE1, 34);
            this.beatNote2 = (byte) pref.getInt(Settings.SYNTH_BEATNOTE2, 33);
            String sfont_default = pref.getString(Settings.SYNTH_SFONT_DEFAULT, Settings.SYNTH_SFONT_DEFAULT_VAL);
            int iLoadSFont = loadSFont(new File(String.valueOf(PATH_FONT) + File.separator + sfont_default));
            setFallbackByName(pref.getString("synth_sfont_second", ""));
            latinEnabled = pref.getBoolean("latin_kit_on", true);
            XSynth.nativeAdapt = pref.getBoolean("native_adapt", false);
            XMaster.setOn(pref.getBoolean("xmaster_on", true));
            YamahaMix.load(pref);
            YamahaMix.apply();
            this.primarySf = iLoadSFont;
            loadLatinKit(content);
            loadHat(content);
            loadWah(content);
            loadSingle(content);
            restEnabled = pref.getBoolean("rest_libre_on", true);
            bassFixEnabled = pref.getBoolean("bass_sx700_on", true);
            loadRest(content);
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
        byte[] b = new byte[1024];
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
            // Efectos maestros mas contenidos (el valor por defecto del motor es muy humedo): sala corta y chorus suave, tipo Yamaha
            XSynth.midiPlayerReverbOn(1);
            XSynth.midiPlayerReverb(0.28d, 0.6d, 0.75d, 0.15d);
            XSynth.midiPlayerChorusOn(1);
            XSynth.midiPlayerChorus(3, 0.9d, 0.3d, 5.0d, 0);
        } catch (Throwable ignored) {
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
        XSynth.midiPlayerSetGain(Math.min(10.0f, gain * GAIN_BOOST));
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
        setPreset0(chan, val);
        refreshPan(chan);
    }

    private void setPreset0(int chan, int val) {
        if (val == SINGLE_PROGRAM && singleSf > 0 && chan >= 0 && chan < 16 && chan != DRUMS_CHAN) {
            selectSingle(chan);
            return;
        }
        if (val == WAH_PROGRAM && wahSf > 0 && chan >= 0 && chan < 16 && chan != DRUMS_CHAN) {
            selectWah(chan);
            return;
        }
        if (chan >= 0 && chan < 16) {
            leaveWah(chan);
            leaveSingle(chan);
            if (chan == DRUMS_CHAN && val == LATIN_PRESET && this.latinSf > 0 && latinEnabled) {
                selectLatinKit(chan);
                return;
            }
            leaveLatin(chan);
            if (chan == DRUMS_CHAN || getBank(chan) == DRUMS_BANK) {
                selectDrumKit(chan, resolveStyleKit(0, 0, val)); // 0/1 = Standard clasico; el resto, el programa pedido
                if (this.styleMix && chan >= 8) {
                    refreshVolume(chan);
                }
                return;
            }
        }
        if (routeRest(chan, melodicBank(XSynth.midiPlayerGetBank(chan)), val)) {
            return;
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
        if (chan >= 0 && chan < 16 && (wahChan[chan] || singleChan[chan])) {
            return 0;
        }
        return XSynth.midiPlayerGetBank(chan);
    }

    public int getPreset(int chan) {
        if (chan >= 0 && chan < 16 && wahChan[chan]) {
            return WAH_PROGRAM;
        }
        if (chan >= 0 && chan < 16 && singleChan[chan]) {
            return SINGLE_PROGRAM;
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
            XSynth.midiPlayerCC(HELPER_CHAN, XSynth.ALL_NOTES_OFF, 0);
            XSynth.midiPlayerCC(HAT_CHAN, XSynth.ALL_NOTES_OFF, 0);
            XSynth.midiPlayerCC(RIDE_CHAN, XSynth.ALL_NOTES_OFF, 0);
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

    // ---- compresor de dinamica del ritmo (comprime las velocidades hacia un valor objetivo por canal) ----
    private volatile float compAmount = 0.45f;
    private final float[] compTarget = new float[16];
    private final float[] compStrength = new float[16];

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
            return vel; // la bateria conserva su dinamica original (como en un Yamaha)
        }
        float t = this.compTarget[chan] > 0 ? this.compTarget[chan] : 92.0f;
        float k = Math.min(1.0f, this.compAmount * (this.compStrength[chan] > 0 ? this.compStrength[chan] : 1.0f)) * 0.65f;
        if (chan == 10) {
            k = Math.max(k, 0.8f); // bajo Yamaha: velocidades casi planas (el de la app tenia el golpe 3 dB sobre la nota sostenida)
            t = 100.0f;
        }
        int out = Math.round(t + (vel - t) * (1.0f - k));
        return Math.max(1, Math.min(127, out));
    }

    private void noteOn(int chan, int key, int vel) {
        if (vel == 0) {
            noteOff(chan, key);
        } else {
            FxEngine.onNote(chan, key, vel);
            if (chan >= 0 && chan < 16 && this.styleMix && hatChan[chan] && hatPrepared) {
                if (key == 46) {
                    XSynth.midiPlayerNoteon(HAT_CHAN, 46, Math.max(1, Math.min(127, vel)));
                    return;
                }
                if (key == 42 || key == 44) {
                    XSynth.midiPlayerNoteoff(HAT_CHAN, 46); // el hi-hat cerrado/pedal corta al abierto
                }
            }
            if (chan >= 0 && chan < 16 && latinChan[chan] && helperReady && redirectKey(key) >= 0) {
                int hv = Math.max(1, Math.min(127, Math.round(compressVelocity(chan, vel) * redirectGain(key))));
                for (int n = 0; n < redirectStack(key); n++) {
                    XSynth.midiPlayerNoteon(HELPER_CHAN, redirectKey(key), hv);
                }
                return;
            }
            if (key == RIDE_BELL_KEY && playRideBellDry(chan, vel)) {
                return;
            }
            XSynth.midiPlayerNoteon(chan, key, drumVelocity(chan, key, compressVelocity(chan, vel)));
        }
    }

    // ---- Ride bell seco: su propio canal con el mismo kit y sin envio a reverb ni chorus ----
    public static final int RIDE_CHAN = 5;
    private static final int RIDE_BELL_KEY = 53;
    private int rideSig = -1;

    private boolean playRideBellDry(int chan, int vel) {
        if (!this.styleMix || chan < 8 || latinChan[chan] || !(chan == DRUMS_CHAN || getBank(chan) == DRUMS_BANK)) {
            return false;
        }
        try {
            int sf = XSynth.midiPlayerGetSFont(chan);
            int pr = XSynth.midiPlayerGetPreset(chan);
            if (sf <= 0 || pr < 0) {
                return false;
            }
            int sig = sf * 1000 + pr;
            if (sig != rideSig) {
                XSynth.midiPlayerProgramSelect(RIDE_CHAN, sf, DRUMS_BANK, pr);
                rideSig = sig;
            }
            XSynth.midiPlayerCC(RIDE_CHAN, XSynth.VOLUME_MSB, Math.max(1, XSynth.midiPlayerGetCC(chan, XSynth.VOLUME_MSB)));
            XSynth.midiPlayerCC(RIDE_CHAN, XSynth.EXPRESSION_MSB, Math.max(1, XSynth.midiPlayerGetCC(chan, XSynth.EXPRESSION_MSB)));
            XSynth.midiPlayerCC(RIDE_CHAN, XSynth.PAN_MSB, XSynth.midiPlayerGetCC(chan, XSynth.PAN_MSB));
            XSynth.midiPlayerCC(RIDE_CHAN, XSynth.EFFECTS_DEPTH1, 0);
            XSynth.midiPlayerCC(RIDE_CHAN, XSynth.EFFECTS_DEPTH3, 0);
            XSynth.midiPlayerNoteon(RIDE_CHAN, RIDE_BELL_KEY, drumVelocity(chan, RIDE_BELL_KEY, compressVelocity(chan, vel)));
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Mezcla de bateria tipo Yamaha: el open hi-hat y el pedal hi-hat mas atras, crashes algo contenidos. */
    private int drumVelocity(int chan, int key, int vel) {
        if (!this.styleMix || chan < 8 || !(chan == DRUMS_CHAN || getBank(chan) == DRUMS_BANK)) {
            return vel;
        }
        double f = 1.0d;
        if (key == 46) {
            f = 0.68d;
        } else if (key == 44) {
            f = 0.85d;
        } else if (key == 49 || key == 57 || key == 55 || key == 52) {
            f = 0.85d;
        }
        return Math.max(1, Math.min(127, (int) Math.round(vel * f)));
    }

    private void noteOff(int chan, int key) {
        if (chan >= 0 && chan < 16 && this.styleMix && hatChan[chan] && hatPrepared && key == 46) {
            return; // el open hi-hat suena entero (como en un Yamaha); solo lo corta el hi-hat cerrado o de pedal
        }
        if (chan >= 0 && chan < 16 && latinChan[chan] && helperReady && redirectKey(key) >= 0) {
            XSynth.midiPlayerNoteoff(HELPER_CHAN, redirectKey(key));
            return;
        }
        XSynth.midiPlayerNoteoff(chan, key);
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
            this.hatPrepared = false; // el canal del hi-hat se vuelve a preparar por si un MIDI lo uso
            this.rideSig = -1;
            updateHat(DRUMS_CHAN);
            updateHat(RHYTHM_SUB);
        }
    }

    /** Master volume of the automatic accompaniment (channels 8-15). 1.0 = unchanged. */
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
            db = -6.0d; // cuerdas: mas contenidas (en estilos con pad fuerte)
        }
        if (chan >= 8 && chan <= 15) {
            db += ROLE_DB[chan - 8];
        }
        return Math.pow(10.0d, db / 40.0d);
    }

    private int trimVolume(int chan, int val) {
        if (chan == DRUMS_CHAN || getBank(chan) == DRUMS_BANK) {
            return Math.max(1, (int) Math.round(val * DRUM_TRIM)); // medido contra el SX600: la bateria de la app salia ~2 dB mas fuerte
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
            if ((chan == RHYTHM_SUB || chan == DRUMS_CHAN) && this.rhythmSub && (ctrl == XSynth.BANK_SELECT_MSB || ctrl == XSynth.BANK_SELECT_LSB)) {
                return;
            }
        }
        int val2 = tune(ctrl, val);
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
            } else if (ctrl == XSynth.PAN_MSB && this.styleMix && chan >= 8 && chan < 16) {
                // perfil de escenario: el paneo del estilo se respeta, pero se ajusta por funcion y por familia de voz (YamahaMix)
                this.stylePanVal[chan] = val2;
                val2 = mixPan(chan, val2);
            }
        }
        if (this.styleMix && chan >= 8 && ctrl == XSynth.EFFECTS_DEPTH3) {
            // Las cuerdas de los teclados Yamaha llevan "ensemble": un poco de chorus para que se abran
            int prc = getPreset(chan);
            if (chan != DRUMS_CHAN && prc >= 48 && prc <= 55 && val2 < 36) {
                val2 = 36;
            }
            if (chan <= 10) {
                val2 = 0; // bateria, percusion y bajo sin chorus (el chorus los volvia "ondulados" y con efecto raro)
            }
        }
        if (this.styleMix && chan >= 8 && ctrl == XSynth.EFFECTS_DEPTH1) {
            // Ambiente tipo teclado Yamaha: baterias y bajo secos pero con algo de sala; armonia, pads y frases con mas cola
            int floor = (chan <= 9) ? 0 : (chan == 10 ? 0 : 44);
            int pr = getPreset(chan);
            if (pr >= 0 && pr < 8 && chan != DRUMS_CHAN) {
                floor = 60;
            }
            floor = Math.max(floor, YamahaMix.reverbFloor(chan));
            if (val2 < floor) {
                val2 = floor;
            }
            if (chan <= 9) {
                val2 = (val2 * 6) / 10; // bateria y percusion mas secas (la caja no debe llevar eco)
            } else if (chan == 10) {
                val2 = (val2 * 3) / 10; // bajo casi seco: sin cola cuando la nota queda sostenida
            }
        }
        XSynth.midiPlayerCC(chan, ctrl, val2);
        if (ctrl == XSynth.VOLUME_MSB && (chan == DRUMS_CHAN || chan == RHYTHM_SUB)) {
            syncAuxVolume();
        }
    }

    /** Los canales auxiliares (open hi-hat propio y kit latino) siguen el volumen de la bateria: fade, volumen de estilo, etc. */
    private void syncAuxVolume() {
        int v = XSynth.midiPlayerGetCC(DRUMS_CHAN, XSynth.VOLUME_MSB);
        if (this.rhythmSub) {
            v = Math.max(v, XSynth.midiPlayerGetCC(RHYTHM_SUB, XSynth.VOLUME_MSB));
        }
        int a = Math.max(0, Math.min(127, (int) Math.round(v * 1.27d)));
        if (hatPrepared) {
            XSynth.midiPlayerCC(HAT_CHAN, XSynth.VOLUME_MSB, (int) Math.round(a * HAT_TRIM));
        }
        if (helperReady) {
            XSynth.midiPlayerCC(HELPER_CHAN, XSynth.VOLUME_MSB, a);
        }
    }

    private void programChange(int chan, int program) {
        programChange0(chan, program);
        refreshPan(chan);
    }

    /** Paneo final del perfil de escenario para un canal de estilo (el paneo depende de la familia de la voz, que puede cambiar despues del CC10). */
    private int mixPan(int chan, int p) {
        return YamahaMix.stylePan(chan, getPreset(chan), chan == DRUMS_CHAN || getBank(chan) == DRUMS_BANK, p);
    }

    /** Vuelve a aplicar el perfil de escenario (paneo por canal) a los canales de estilo; se llama al cambiarlo en Ajustes. */
    public void refreshPanProfile() {
        if (!this.styleMix) {
            return;
        }
        for (int ch = 8; ch < 16; ch++) {
            if (getControl(ch, XSynth.PAN_MSB) >= 0) {
                continue;
            }
            if (this.stylePanVal[ch] >= 0) {
                refreshPan(ch);
            } else {
                XSynth.midiPlayerCC(ch, XSynth.PAN_MSB, YamahaMix.defaultPan(ch));
            }
        }
    }

    private void refreshPan(int chan) {
        if (this.styleMix && chan >= 8 && chan < 16 && this.stylePanVal[chan] >= 0 && getControl(chan, XSynth.PAN_MSB) < 0) {
            XSynth.midiPlayerCC(chan, XSynth.PAN_MSB, mixPan(chan, this.stylePanVal[chan]));
        }
    }

    private void programChange0(int chan, int program) {
        if (chan == RHYTHM_SUB && this.rhythmSub) {
            rhythmProgram(chan, program);
            refreshVolume(chan);
            return;
        }
        if (chan >= 0 && chan < 16 && chan != DRUMS_CHAN && chan != RHYTHM_SUB && isSingleRequest(this.bankMsb[chan], this.bankLsb[chan], program) && this.singleSf > 0) {
            selectSingle(chan);
            return;
        }
        if (chan >= 0 && chan < 16 && chan != DRUMS_CHAN && chan != RHYTHM_SUB && isWahRequest(this.bankMsb[chan], this.bankLsb[chan], program) && this.wahSf > 0) {
            selectWah(chan);
            return;
        }
        if (chan >= 0 && chan < 16) {
            leaveWah(chan);
            leaveSingle(chan);
            if (isLatinKitRequest(this.bankMsb[chan], this.bankLsb[chan], program) && this.latinSf > 0 && latinEnabled) {
                selectLatinKit(chan);
                return;
            }
            if (this.latinChan[chan]) {
                leaveLatin(chan);
            }
            if (chan == DRUMS_CHAN || this.bankMsb[chan] == 127) {
                // Peticion de kit de bateria: se elige por nombre (Real / Standard clasico / Studio) en el soundfont principal
                selectDrumKit(chan, resolveStyleKit(this.bankMsb[chan], this.bankLsb[chan], program));
                if (this.styleMix && chan >= 8) {
                    refreshVolume(chan);
                }
                return;
            }
        }
        if (chan >= 0 && chan < 16 && routeRest(chan, melodicBank(this.bankMsb[chan]), program)) {
            return;
        }
        XSynth.midiPlayerProgramChange(chan, program);
        if (this.styleMix && chan >= 8 && chan != DRUMS_CHAN && getBank(chan) != DRUMS_BANK) {
            // Si el banco pedido no existe en el soundfont, el canal conserva el instrumento anterior
            // (p.ej. un violin de otro ritmo). Reintentar con el banco GM 0 del mismo programa.
            if (getPreset(chan) != program) {
                XSynth.midiPlayerCC(chan, XSynth.BANK_SELECT_MSB, 0);
                XSynth.midiPlayerCC(chan, XSynth.BANK_SELECT_LSB, 0);
                XSynth.midiPlayerProgramChange(chan, program);
                if (getPreset(chan) != program && restSfFor(program) > 0) {
                    routeRest(chan, true, program); // el soundfont no trae esa voz: se usa la de respaldo
                }
            }
            applyPianoReverb(chan);
            try {
                XSynth.midiPlayerSetGen(chan, 8, SoundStudio.toneFor(getPreset(chan), false));
            } catch (Throwable ignored) {
            }
        }
        if (this.styleMix && chan >= 8) {
            refreshVolume(chan);
        }
    }

    /** Los pianos de los estilos llevan un poco de reverb para que no suenen secos. */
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
            int millisecondsPerTick = (this.midiFile.getTempo().getMpqn() / 1000) / this.midiFile.getResolution();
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
            int millisecondsPerTick = (this.midiFile.getTempo().getMpqn() / 1000) / this.midiFile.getResolution();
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
                int millisecondsPerTick = (this.midiFile.getTempo().getMpqn() / 1000) / this.midiFile.getResolution();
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

    private volatile int loadTicket = 0;

    /** Carga un MIDI en segundo plano (la interfaz no se congela) y avisa en el hilo principal al terminar. */
    public void setFileAsync(final File f, final Runnable done) {
        stop();
        final int ticket = ++this.loadTicket;
        final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                MidiFile mf = null;
                if (f != null) {
                    try {
                        java.io.FileInputStream in = new java.io.FileInputStream(f);
                        try {
                            mf = new MidiFile(in);
                        } finally {
                            in.close();
                        }
                    } catch (Throwable t) {
                        t.printStackTrace();
                    }
                }
                final MidiFile loaded = mf;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (ticket != Synth.this.loadTicket) {
                            return;
                        }
                        Synth.this.applyLoaded(f, loaded);
                        if (done != null) {
                            done.run();
                        }
                    }
                });
            }
        }, "midi-load").start();
    }

    private void applyLoaded(File f, MidiFile mf) {
        stop();
        this.file = f;
        if (f == null || mf == null) {
            this.midiFile = new MidiFile();
            this.scores = new boolean[0];
            return;
        }
        this.midiFile = mf;
        computeScores();
        this.styleMix = false;
        applyFileSetup();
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
            this.stylePanVal[ch] = -1;
            XSynth.midiPlayerCC(ch, XSynth.PAN_MSB, (this.styleMix && ch >= 8) ? YamahaMix.defaultPan(ch) : 64);
            XSynth.midiPlayerCC(ch, XSynth.EXPRESSION_MSB, 127);
            XSynth.midiPlayerCC(ch, XSynth.EFFECTS_DEPTH1, 40);
            XSynth.midiPlayerCC(ch, XSynth.EFFECTS_DEPTH3, 0);
            XSynth.midiPlayerPitchBend(ch, 8192);
            if (ch != DRUMS_CHAN) {
                XSynth.midiPlayerBankSelect(ch, 0);
            }
            XSynth.midiPlayerProgramChange(ch, 0);
            if (ch == RHYTHM_SUB) {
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
        this.mExecutor.execute(new Runnable() {
            @Override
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

    private void playing(int gen) {
        this.playLoopActive = true;
        try {
            playingInner(gen);
        } catch (RuntimeException e) {
            Log.i("Synth", "Error reproduciendo: " + e);
        } finally {
            this.playLoopActive = false;
        }
    }

    private boolean alive(int gen) {
        return this.playing && gen == this.runGen;
    }

    /** Espera (en trozos cortos para poder parar al instante). false si se detuvo la reproduccion. */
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

    private static int eventPriority(MidiEvent e) {
        if (e instanceof EventChannel) {
            EventChannel c = (EventChannel) e;
            if (c.getType() == 8 || (c.getType() == 9 && c.getValue2() == 0)) {
                return 1;
            }
            if (c.getType() == 9 && c.getValue2() > 0) {
                return 2;
            }
        }
        return 0;
    }

    private void playingInner(int gen) {
        if (this.statusListener != null) {
            this.statusListener.onStatusChanged(true);
        }
        MetaTempo tempo = this.midiFile.getTempo();
        MetaTimeSignature ts = this.midiFile.getTimeSignature();
        final int res = Math.max(1, this.midiFile.getResolution());
        int beatTicks = res * 4;
        for (int k = 0; k < ts.getDenominator() && beatTicks > 1; k++) {
            beatTicks /= 2;
        }
        final int perBar = Math.max(1, (int) ts.getNumerator());

        ArrayList<MidiEvent> list = new ArrayList<>();
        for (MidiTrack t : this.midiFile.getTracks()) {
            list.addAll(t.getEvents());
        }
        if (this.recordTrack != null) {
            list.addAll(this.recordTrack.getEvents());
        }
        boolean metronomeOnly = list.isEmpty();
        int lastTick = 0;
        for (MidiEvent e : list) {
            lastTick = Math.max(lastTick, e.getTick());
        }
        // marcas de pulso (metronomo y avance del cursor de la partitura)
        int idx = 0;
        int endTick;
        if (metronomeOnly) {
            for (int i = 0; i < perBar; i++) {
                list.add(new EventChannel(i * beatTicks, (byte) 9, DRUMS_CHAN, i == 0 ? this.beatNote1 : this.beatNote2, (byte) -1));
            }
            endTick = perBar * beatTicks;
        } else {
            int tick = 0;
            while (true) {
                list.add(new EventChannel(tick, (byte) 9, DRUMS_CHAN, idx % perBar == 0 ? this.beatNote1 : this.beatNote2, (byte) -1));
                idx++;
                if (tick > lastTick) {
                    break;
                }
                tick += beatTicks;
            }
            endTick = tick + beatTicks;
        }
        Collections.sort(list, new Comparator<MidiEvent>() {
            @Override
            public int compare(MidiEvent a, MidiEvent b) {
                int ta = a.getTick();
                int tb = b.getTick();
                if (ta != tb) {
                    return ta < tb ? -1 : 1;
                }
                return eventPriority(a) - eventPriority(b);
            }
        });

        if (this.recording) {
            long beatMs = Math.max(1, tempo.getMpqn() / 1000);
            for (int i = 0; i < perBar && alive(gen); i++) {
                noteOn(DRUMS_CHAN, this.beatNote2, this.beatVelocity);
                if (!sleepUntil(System.currentTimeMillis() + beatMs, gen)) {
                    break;
                }
            }
        }

        final int baseMpqn = Math.max(1, tempo.getMpqn());
        boolean first = true;
        while (alive(gen)) {
            final int startTick = first ? this.lastBeatTicks : 0;
            first = false;
            double curMpqn = baseMpqn;
            double wall = System.currentTimeMillis();
            int prevTick = startTick;
            for (MidiEvent event : list) {
                if (!alive(gen)) {
                    break;
                }
                int tk = event.getTick();
                if (tk < startTick) {
                    // al reanudar: solo se reaplica el estado (programas / controles), sin notas
                    if (event instanceof MetaTempo) {
                        int m0 = ((MetaTempo) event).getMpqn();
                        if (m0 > 0) {
                            curMpqn = m0;
                        }
                    } else if (event instanceof EventChannel) {
                        EventChannel c = (EventChannel) event;
                        int ch = c.getChannel() & 15;
                        if (c.getType() == 12) {
                            programChange(ch, c.getValue1());
                        } else if (c.getType() == 11) {
                            controlChange(ch, c.getValue1(), c.getValue2());
                        } else if (c.getType() == 14) {
                            pitchBend(ch, ((c.getValue2() & 127) << 7) | (c.getValue1() & 127));
                        }
                    }
                    continue;
                }
                if (tk > prevTick) {
                    double factor = ((double) tempo.getMpqn()) / ((double) baseMpqn);
                    wall += (((double) (tk - prevTick)) * curMpqn * factor) / 1000.0d / ((double) res);
                    prevTick = tk;
                    long now = System.currentTimeMillis();
                    if (wall < now - 250) {
                        wall = now; // nos quedamos atras: no intentar recuperar de golpe
                    }
                    if (!sleepUntil((long) wall, gen)) {
                        break;
                    }
                }
                if (event instanceof MetaTempo) {
                    int m = ((MetaTempo) event).getMpqn();
                    if (m > 0) {
                        curMpqn = m;
                    }
                    continue;
                }
                if (!(event instanceof EventChannel)) {
                    continue;
                }
                EventChannel ec = (EventChannel) event;
                int chan = ec.getChannel() & 15;
                if (this.mutes[chan] && ec.getValue2() != -1) {
                    continue;
                }
                switch (ec.getType()) {
                    case 8:
                        noteOff(chan, ec.getValue1());
                        break;
                    case 9:
                        if (ec.getValue2() == -1) {
                            if (this.beating) {
                                noteOn(chan, ec.getValue1(), this.beatVelocity);
                            }
                            this.lastBeatMillis = System.currentTimeMillis();
                            this.lastBeatTicks = ec.getTick();
                            BeatListener bl = this.beatListener;
                            if (bl != null) {
                                bl.onBeating(ec.getTick());
                            }
                        } else {
                            noteOn(chan, ec.getValue1(), ec.getValue2());
                        }
                        break;
                    case 11:
                        controlChange(chan, ec.getValue1(), ec.getValue2());
                        break;
                    case 12:
                        programChange(chan, ec.getValue1());
                        break;
                    case 14:
                        pitchBend(chan, ((ec.getValue2() & 127) << 7) | (ec.getValue1() & 127));
                        break;
                    default:
                        break;
                }
            }
            if (!alive(gen)) {
                break;
            }
            // fin del recorrido: esperar el ultimo pulso
            double factor2 = ((double) tempo.getMpqn()) / ((double) baseMpqn);
            wall += (((double) Math.max(0, endTick - prevTick)) * curMpqn * factor2) / 1000.0d / ((double) res);
            if (!sleepUntil((long) wall, gen)) {
                break;
            }
            if (metronomeOnly) {
                this.lastBeatTicks = 0;
                continue;
            }
            if (this.recording) {
                // seguir con el metronomo mientras se graba, hasta que se pare
                long beatMs2 = Math.max(1, tempo.getMpqn() / 1000);
                long next = System.currentTimeMillis();
                while (alive(gen)) {
                    if (this.beating) {
                        noteOn(DRUMS_CHAN, this.beatNote2, this.beatVelocity);
                    }
                    this.lastBeatMillis = System.currentTimeMillis();
                    this.lastBeatTicks += beatTicks;
                    next += beatMs2;
                    if (!sleepUntil(next, gen)) {
                        break;
                    }
                }
            } else if (gen == this.runGen) {
                // la cancion termino sola
                this.playing = false;
                this.pause = false;
            }
            break;
        }
        // limpieza (solo si seguimos siendo la ejecucion vigente)
        boolean current = gen == this.runGen;
        if (current && !this.pause) {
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
