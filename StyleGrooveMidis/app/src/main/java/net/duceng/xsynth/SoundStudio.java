package net.duceng.xsynth;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.preference.PreferenceManager;
import java.util.ArrayList;
import java.util.Iterator;
import net.duceng.midi.EventChannel;
import net.duceng.midi.StyFile;
import net.duceng.midi.StySection;
import net.sourceforge.lame.mp3.Lame;

/* JADX INFO: loaded from: classes2.dex */
public class SoundStudio {
    private static final int GEN_FILTERFC = 8;
    public static final String K_ADAPT = "ss_adapt";
    private static final String K_BAND = "ss_band";
    public static final String K_COMP = "ss_comp";
    public static final String K_EQ_ON = "ss_eq_on";
    public static final String K_LIMIT = "ss_limit";
    public static final String K_LIMIT_DB = "ss_limit_db";
    private static Equalizer eq;
    private static LoudnessEnhancer limiter;
    private static boolean eqFailed = false;
    private static boolean limFailed = false;
    static volatile boolean adaptOn = true;

    private SoundStudio() {
    }

    public static SharedPreferences prefs(Context c) {
        return PreferenceManager.getDefaultSharedPreferences(c);
    }

    public static void init(Context c, Synth synth) {
        prefs(c);
        try {
            if (eq == null && !eqFailed) {
                eq = new Equalizer(0, 0);
            }
        } catch (Throwable th) {
            eq = null;
            eqFailed = true;
        }
        try {
            if (limiter == null && !limFailed) {
                limiter = new LoudnessEnhancer(0);
            }
        } catch (Throwable th2) {
            limiter = null;
            limFailed = true;
        }
        applyAll(c, synth);
    }

    public static void release() {
        try {
            if (eq != null) {
                eq.release();
            }
        } catch (Throwable th) {
        }
        try {
            if (limiter != null) {
                limiter.release();
            }
        } catch (Throwable th2) {
        }
        eq = null;
        limiter = null;
        eqFailed = false;
        limFailed = false;
    }

    public static boolean eqAvailable() {
        return eq != null;
    }

    public static boolean limiterAvailable() {
        return limiter != null;
    }

    public static int bandCount() {
        try {
            if (eq != null) {
                return eq.getNumberOfBands();
            }
            return 0;
        } catch (Throwable th) {
            return 0;
        }
    }

    public static int bandHz(int band) {
        try {
            return eq.getCenterFreq((short) band) / Lame.R3MIX;
        } catch (Throwable th) {
            return 0;
        }
    }

    public static int[] rangeDb() {
        try {
            short[] r = eq.getBandLevelRange();
            return new int[]{r[0] / 100, r[1] / 100};
        } catch (Throwable th) {
            return new int[]{-12, 12};
        }
    }

    public static int bandDb(Context c, int band) {
        return prefs(c).getInt(K_BAND + band, defaultDb(band, Math.max(1, bandCount())));
    }

    private static int defaultDb(int band, int count) {
        double pos = count <= 1 ? 0.0d : ((double) band) / ((double) (count - 1));
        double[] curve = {0.0d, 0.0d, 0.0d, 0.0d, 0.0d};
        double x = ((double) (curve.length - 1)) * pos;
        int i = (int) Math.floor(x);
        int j = Math.min(curve.length - 1, i + 1);
        double v = curve[i] + ((curve[j] - curve[i]) * (x - ((double) i)));
        return (int) Math.round(v);
    }

    public static void setBandDb(Context c, int band, int db) {
        prefs(c).edit().putInt(K_BAND + band, db).apply();
        applyEq(c);
    }

    public static void preset(Context c, int which) {
        int i = 1;
        int n = Math.max(1, bandCount());
        double[][] curves = {new double[]{7.0d, 4.0d, -1.0d, 0.0d, 1.5d}, new double[]{0.0d, 0.0d, 0.0d, 0.0d, 0.0d}, new double[]{9.0d, 5.0d, 0.0d, -1.0d, 1.0d}, new double[]{1.0d, 0.0d, 1.0d, 4.0d, 6.0d}};
        double[] cv = curves[Math.max(0, Math.min(3, which))];
        SharedPreferences.Editor ed = prefs(c).edit();
        int b = 0;
        while (b < n) {
            double pos = n <= i ? 0.0d : ((double) b) / ((double) (n - 1));
            double x = ((double) (cv.length - i)) * pos;
            int i2 = (int) Math.floor(x);
            int j = Math.min(cv.length - i, i2 + 1);
            ed.putInt(K_BAND + b, (int) Math.round(cv[i2] + ((cv[j] - cv[i2]) * (x - ((double) i2)))));
            b++;
            curves = curves;
            i = 1;
        }
        ed.apply();
        applyEq(c);
    }

    public static void applyEq(Context c) {
        if (eq == null) {
            return;
        }
        try {
            boolean on = prefs(c).getBoolean(K_EQ_ON, true);
            short[] r = eq.getBandLevelRange();
            for (int b = 0; b < eq.getNumberOfBands(); b++) {
                int mb = bandDb(c, b) * 100;
                int i = 0;
                int mb2 = Math.max((int) r[0], Math.min((int) r[1], mb));
                Equalizer equalizer = eq;
                short s = (short) b;
                if (on) {
                    i = mb2;
                }
                equalizer.setBandLevel(s, (short) i);
            }
            eq.setEnabled(true);
        } catch (Throwable th) {
        }
    }

    public static void applyLimiter(Context c) {
        if (limiter == null) {
            return;
        }
        try {
            SharedPreferences p = prefs(c);
            boolean on = p.getBoolean(K_LIMIT, false);
            limiter.setTargetGain(on ? p.getInt(K_LIMIT_DB, 5) * 100 : 0);
            limiter.setEnabled(on);
        } catch (Throwable th) {
        }
    }

    public static void applyAll(Context c, Synth synth) {
        applyEq(c);
        applyLimiter(c);
        synth.setCompressor(prefs(c).getInt(K_COMP, 45) / 100.0f);
    }

    public static void adaptToStyle(Context c, Synth synth, StyFile sf) {
        SharedPreferences p;
        String str;
        SharedPreferences p2;
        String str2;
        String name;
        StySection sec;
        StyFile styFile = sf;
        SharedPreferences p3 = prefs(c);
        float[] target = new float[16];
        float[] strength = new float[16];
        for (int i = 0; i < 16; i++) {
            target[i] = 92.0f;
            strength[i] = 1.0f;
        }
        String str3 = K_ADAPT;
        if (styFile == null || !p3.getBoolean(K_ADAPT, true)) {
            p = p3;
            str = K_ADAPT;
        } else {
            double[] sum = new double[16];
            double[] sq = new double[16];
            int[] cnt = new int[16];
            try {
                Iterator<String> it = sf.getSections().keySet().iterator();
                while (it.hasNext()) {
                    String name2 = it.next();
                    if (name2.startsWith("Main")) {
                        StySection sec2 = styFile.getSection(name2);
                        int bar = 0;
                        while (bar < 2) {
                            ArrayList<EventChannel> ev = sec2.getEvents(bar);
                            if (ev == null) {
                                p2 = p3;
                                str2 = str3;
                                name = name2;
                                sec = sec2;
                            } else {
                                for (EventChannel e : ev) {
                                    if (e.getType() != 9 || e.getValue2() <= 0 || e.getChannel() < 8) {
                                        p = p3;
                                        str = str3;
                                    } else {
                                        int ch = e.getChannel();
                                        sum[ch] = sum[ch] + ((double) e.getValue2());
                                        p = p3;
                                        try {
                                            str = str3;
                                            try {
                                                sq[ch] = sq[ch] + (((double) e.getValue2()) * ((double) e.getValue2()));
                                                cnt[ch] = cnt[ch] + 1;
                                            } catch (Throwable th) {
                                            }
                                        } catch (Throwable th2) {
                                            str = str3;
                                        }
                                    }
                                    p3 = p;
                                    str3 = str;
                                    name2 = name2;
                                    sec2 = sec2;
                                }
                                p2 = p3;
                                str2 = str3;
                                name = name2;
                                sec = sec2;
                            }
                            bar++;
                            p3 = p2;
                            str3 = str2;
                            name2 = name;
                            sec2 = sec;
                        }
                        styFile = sf;
                    }
                }
                p = p3;
                str = str3;
            } catch (Throwable th3) {
                p = p3;
                str = str3;
            }
            for (int ch2 = 8; ch2 < 16; ch2++) {
                if (cnt[ch2] >= 4) {
                    double mean = sum[ch2] / ((double) cnt[ch2]);
                    double sd = Math.sqrt(Math.max(0.0d, (sq[ch2] / ((double) cnt[ch2])) - (mean * mean)));
                    target[ch2] = (float) Math.max(60.0d, Math.min(112.0d, mean));
                    strength[ch2] = (float) Math.max(0.5d, Math.min(1.3d, sd / 22.0d));
                }
            }
        }
        synth.setCompressorTargets(target, strength);
        applyTone(c, synth, p.getBoolean(str, true));
    }

    static float toneFor(int program, boolean drums) {
        if (!adaptOn) {
            return 0.0f;
        }
        if (drums) {
            return -300.0f;
        }
        if (program >= 32 && program <= 39) {
            return -150.0f;
        }
        if (program < 48 || program > 55) {
            return (program < 24 || program > 31) ? 0.0f : -100.0f;
        }
        return 150.0f;
    }

    public static void applyTone(Context c, Synth synth, boolean adapt) {
        adaptOn = adapt;
        int ch = 8;
        while (ch < 16) {
            boolean drums = ch == Synth.DRUMS_CHAN || synth.getBank(ch) == Synth.DRUMS_BANK;
            try {
                XSynth.midiPlayerSetGen(ch, 8, toneFor(synth.getPreset(ch), drums));
            } catch (Throwable th) {
            }
            ch++;
        }
    }
}
