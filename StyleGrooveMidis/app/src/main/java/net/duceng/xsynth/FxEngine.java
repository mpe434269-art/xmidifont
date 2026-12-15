package net.duceng.xsynth;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.HandlerThread;
import android.preference.PreferenceManager;

/**
 * Efectos por voz (Turno 4). Todo en Java sobre lo que ofrece el motor:
 * - reverb y chorus GLOBALES con tipos (presets de parametros de midiPlayerReverb / midiPlayerChorus);
 * - por parte: rotary (paneo oscilante tipo Leslie) y eco (notas repetidas mas suaves).
 * Valores por defecto = "Original" y "Ninguno": el sonido no cambia. Las claves empiezan por drums_fx_ para que los REG 1-4 las guarden.
 */
public final class FxEngine {
    public static final String[] REVERBS = {"Original", "Room", "Hall", "Plate", "Stage", "Catedral"};
    public static final String[] CHORUSES = {"Original", "Suave", "Celeste", "Flanger"};
    public static final String[] FX = {"Ninguno", "Rotary lento", "Rotary r\u00e1pido", "Eco (delay)"};
    public static final String[] PARTS = {"Right 1", "Right 2", "Right 3", "Left", "Bajo", "Acordes", "Pad", "Frases"};
    public static final int[][] PART_CHANS = {{0}, {1}, {4}, {3}, {10}, {11, 12}, {13}, {14, 15}};
    public static final int FX_NONE = 0, FX_ROT_SLOW = 1, FX_ROT_FAST = 2, FX_ECHO = 3;

    // size, damp, width, level
    private static final double[][] REV = {
        {0.28, 0.6, 0.75, 0.15}, // Original (igual que Synth.create)
        {0.35, 0.55, 0.8, 0.18},
        {0.7, 0.4, 1.2, 0.22},
        {0.5, 0.25, 1.0, 0.2},
        {0.55, 0.45, 1.0, 0.26},
        {0.95, 0.3, 1.5, 0.3}};
    // nr, level, speed Hz, depth ms, tipo
    private static final double[][] CHO = {
        {3, 0.9, 0.3, 5.0, 0}, // Original
        {2, 0.6, 0.3, 4.0, 0},
        {4, 1.2, 0.25, 7.0, 0},
        {1, 1.0, 0.8, 3.0, 1}};

    private static volatile boolean on = true;
    private static volatile int rev = 0, cho = 0;
    private static final int[] chanFx = new int[16];
    private static int[] partFx = new int[PARTS.length];
    private static volatile int bpm = 120;
    private static HandlerThread thread;
    private static Handler h;
    private static final int[] basePan = new int[16];
    private static final boolean[] rotating = new boolean[16];
    private static double phase;
    private static boolean looping;

    private FxEngine() {
    }

    public static boolean isOn() {
        return on;
    }

    public static int getRev() {
        return rev;
    }

    public static int getCho() {
        return cho;
    }

    public static int getPart(int i) {
        return (i >= 0 && i < partFx.length) ? partFx[i] : 0;
    }

    public static void setBpm(int b) {
        if (b >= 30 && b <= 300) {
            bpm = b;
        }
    }

    /** Lee las preferencias (tambien tras recuperar un REG) y aplica. */
    public static synchronized void load(Context c) {
        try {
            SharedPreferences p = PreferenceManager.getDefaultSharedPreferences(c);
            on = p.getBoolean("drums_fx_on", true);
            rev = clamp(p.getInt("drums_fx_rev", 0), REVERBS.length);
            cho = clamp(p.getInt("drums_fx_cho", 0), CHORUSES.length);
            for (int i = 0; i < partFx.length; i++) {
                partFx[i] = clamp(p.getInt("drums_fx_p" + i, 0), FX.length);
            }
            applyAll();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void save(Context c) {
        try {
            SharedPreferences.Editor e = PreferenceManager.getDefaultSharedPreferences(c).edit();
            e.putBoolean("drums_fx_on", on).putInt("drums_fx_rev", rev).putInt("drums_fx_cho", cho);
            for (int i = 0; i < partFx.length; i++) {
                e.putInt("drums_fx_p" + i, partFx[i]);
            }
            e.apply();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void setOn(boolean v) {
        on = v;
        applyAll();
    }

    public static synchronized void setReverb(int t) {
        rev = clamp(t, REVERBS.length);
        applyAll();
    }

    public static synchronized void setChorus(int t) {
        cho = clamp(t, CHORUSES.length);
        applyAll();
    }

    public static synchronized void setPart(int part, int fx) {
        if (part >= 0 && part < partFx.length) {
            partFx[part] = clamp(fx, FX.length);
            applyAll();
        }
    }

    private static int clamp(int v, int n) {
        return (v < 0 || v >= n) ? 0 : v;
    }

    private static void ensureThread() {
        if (thread == null) {
            thread = new HandlerThread("sgm-fx");
            thread.start();
            h = new Handler(thread.getLooper());
        }
    }

    /** Reverb/chorus globales + mapa canal->efecto. Seguro de llamar en cualquier momento. */
    public static synchronized void applyAll() {
        try {
            int r = on ? rev : 0;
            int ch = on ? cho : 0;
            XSynth.midiPlayerReverbOn(1);
            XSynth.midiPlayerReverb(REV[r][0], REV[r][1], REV[r][2], REV[r][3]);
            XSynth.midiPlayerChorusOn(1);
            XSynth.midiPlayerChorus((int) CHO[ch][0], CHO[ch][1], CHO[ch][2], CHO[ch][3], (int) CHO[ch][4]);
        } catch (Throwable ignored) {
        }
        boolean[] before = rotating.clone();
        boolean anyRot = false;
        for (int c = 0; c < 16; c++) {
            chanFx[c] = 0;
        }
        if (on) {
            for (int i = 0; i < partFx.length; i++) {
                for (int c : PART_CHANS[i]) {
                    chanFx[c] = partFx[i];
                }
            }
        }
        for (int c = 0; c < 16; c++) {
            boolean rot = chanFx[c] == FX_ROT_SLOW || chanFx[c] == FX_ROT_FAST;
            if (rot && !before[c]) {
                try {
                    basePan[c] = XSynth.midiPlayerGetCC(c, XSynth.PAN_MSB);
                } catch (Throwable t) {
                    basePan[c] = 64;
                }
            }
            if (!rot && before[c]) {
                restorePan(c);
            }
            rotating[c] = rot;
            anyRot |= rot;
        }
        if (anyRot && !looping) {
            ensureThread();
            looping = true;
            h.post(tick);
        }
    }

    private static void restorePan(int c) {
        try {
            XSynth.midiPlayerCC(c, XSynth.PAN_MSB, basePan[c]);
        } catch (Throwable ignored) {
        }
    }

    private static final Runnable tick = new Runnable() {
        public void run() {
            boolean any = false;
            try {
                phase += 0.045;
                for (int c = 0; c < 16; c++) {
                    if (!rotating[c]) {
                        continue;
                    }
                    any = true;
                    double hz = chanFx[c] == FX_ROT_FAST ? 6.5 : 0.8;
                    int v = basePan[c] + (int) Math.round(30.0 * Math.sin(2 * Math.PI * hz * phase));
                    XSynth.midiPlayerCC(c, XSynth.PAN_MSB, Math.max(0, Math.min(127, v)));
                }
            } catch (Throwable ignored) {
            }
            if (any) {
                h.postDelayed(this, 45);
            } else {
                looping = false;
            }
        }
    };

    /** Gancho desde Synth.noteOn: barato si la parte no tiene eco. */
    public static void onNote(int chan, int key, int vel) {
        if (chan < 0 || chan > 15 || chanFx[chan] != FX_ECHO || vel <= 0 || h == null && !prep()) {
            return;
        }
        final int c = chan, k = key;
        int d = Math.max(150, Math.min(600, (int) (60000L / bpm * 3 / 4)));
        for (int n = 1; n <= 2; n++) {
            final int v = Math.max(1, (int) (vel * (n == 1 ? 0.5 : 0.28)));
            h.postDelayed(new Runnable() {
                public void run() {
                    if (chanFx[c] != FX_ECHO) {
                        return;
                    }
                    try {
                        XSynth.midiPlayerNoteon(c, k, v);
                    } catch (Throwable ignored) {
                    }
                }
            }, (long) d * n);
            h.postDelayed(new Runnable() {
                public void run() {
                    try {
                        XSynth.midiPlayerNoteoff(c, k);
                    } catch (Throwable ignored) {
                    }
                }
            }, (long) d * n + 220);
        }
    }

    private static synchronized boolean prep() {
        ensureThread();
        return h != null;
    }

    /** Al cerrar la app: para el LFO y devuelve el paneo. */
    public static synchronized void stop() {
        for (int c = 0; c < 16; c++) {
            if (rotating[c]) {
                rotating[c] = false;
                restorePan(c);
            }
            chanFx[c] = 0;
        }
        if (h != null) {
            h.removeCallbacksAndMessages(null);
        }
        looping = false;
    }
}
