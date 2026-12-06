package net.duceng.xmidi.util;

import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.TreeMap;
import net.duceng.midi.MetaTempo;
import net.duceng.xsynth.Synth;
import net.sourceforge.lame.mp3.Lame;

/* JADX INFO: loaded from: classes6.dex */
public final class RightHand {
    private static final int FIRST_ARP = 5;
    public static final int VOICE1_CHAN = 0;
    public static final int VOICE2_CHAN = 1;
    private final Synth synth;
    public static final String[] TYPE_NAMES = {"Harmony: Duet", "Harmony: Trio", "Harmony: Block", "Harmony: Octave", "Harmony: 1+5", "Arpeggio: Up 1/8", "Arpeggio: Up 1/16", "Arpeggio: Down 1/8", "Arpeggio: Up-Down 1/8", "Arpeggio: Random 1/16"};
    private static final int[] ARP_PATTERN = {0, 0, 1, 2, 3};
    private static final int[] ARP_DIV = {2, 4, 2, 2, 4};
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final TreeMap<Integer, Integer> held = new TreeMap<>();
    private final HashMap<Integer, int[]> harmonyOf = new HashMap<>();
    private boolean voice1 = true;
    private boolean voice2 = false;
    private boolean enabled = false;
    private int type = 0;
    private Chords.Chord chord = null;
    private boolean arpRunning = false;
    private int arpIndex = 0;
    private int arpSounding = -1;
    private final Runnable arpTick = new Runnable() { // from class: net.duceng.xmidi.util.RightHand.1
        @Override // java.lang.Runnable
        public void run() {
            int idx;
            if (RightHand.this.arpSounding >= 0) {
                RightHand.this.soundOff(RightHand.this.arpSounding);
                RightHand.this.arpSounding = -1;
            }
            if (!RightHand.this.enabled || !RightHand.this.isArpeggio() || RightHand.this.held.isEmpty()) {
                RightHand.this.arpRunning = false;
                return;
            }
            ArrayList<Integer> seq = new ArrayList<>(RightHand.this.held.keySet());
            int base = seq.size();
            if (base < 3) {
                for (int i = 0; i < base; i++) {
                    int up = seq.get(i).intValue() + 12;
                    if (up <= 127) {
                        seq.add(Integer.valueOf(up));
                    }
                }
            }
            int n = seq.size();
            switch (RightHand.ARP_PATTERN[RightHand.this.type - 5]) {
                case 1:
                    idx = (n - 1) - (RightHand.this.arpIndex % n);
                    RightHand.access$708(RightHand.this);
                    break;
                case 2:
                    if (n == 1) {
                        idx = 0;
                    } else {
                        int idx2 = n * 2;
                        int period = idx2 - 2;
                        int k = RightHand.this.arpIndex % period;
                        int idx3 = k < n ? k : period - k;
                        RightHand.access$708(RightHand.this);
                        idx = idx3;
                    }
                    break;
                case 3:
                    idx = RightHand.this.random.nextInt(n);
                    break;
                default:
                    idx = RightHand.this.arpIndex % n;
                    RightHand.access$708(RightHand.this);
                    break;
            }
            int note = seq.get(idx).intValue();
            Integer v = (Integer) RightHand.this.held.get(Integer.valueOf(note));
            if (v == null) {
                v = (Integer) RightHand.this.held.get(Integer.valueOf(note - 12));
            }
            int vel = v != null ? v.intValue() : 90;
            RightHand.this.soundOn(note, vel);
            RightHand.this.arpSounding = note;
            RightHand.this.handler.postDelayed(this, RightHand.this.stepMillis());
        }
    };

    static /* synthetic */ int access$708(RightHand x0) {
        int i = x0.arpIndex;
        x0.arpIndex = i + 1;
        return i;
    }

    public RightHand(Synth synth) {
        this.synth = synth;
    }

    public void setVoiceEnabled(int voice, boolean on) {
        if (voice == 1) {
            this.voice1 = on;
        } else {
            this.voice2 = on;
        }
        if (!on) {
            this.synth.keysOff(voice == 1 ? 0 : 1);
        }
    }

    public boolean isVoiceEnabled(int voice) {
        return voice == 1 ? this.voice1 : this.voice2;
    }

    public void setEnabled(boolean on) {
        if (this.enabled == on) {
            return;
        }
        this.enabled = on;
        stopArpeggio();
        if (!on) {
            for (Integer melody : new ArrayList<Integer>(this.harmonyOf.keySet())) {
                noteOff(melody.intValue());
            }
        }
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setType(int t) {
        if (t < 0 || t >= TYPE_NAMES.length) {
            return;
        }
        boolean wasArp = isArpeggio();
        this.type = t;
        this.arpIndex = 0;
        if (wasArp != isArpeggio()) {
            stopArpeggio();
        }
    }

    public int getType() {
        return this.type;
    }

    public String getTypeName() {
        return TYPE_NAMES[this.type];
    }

    public boolean isArpeggio() {
        return this.type >= 5;
    }

    public void setChord(Chords.Chord c) {
        this.chord = c;
    }

    public void noteOn(int note, int vel) {
        if (this.enabled && isArpeggio()) {
            this.held.put(Integer.valueOf(note), Integer.valueOf(vel));
            if (!this.arpRunning) {
                this.arpRunning = true;
                this.arpIndex = 0;
                this.handler.post(this.arpTick);
                return;
            }
            return;
        }
        soundOn(note, vel);
        if (this.enabled) {
            int[] h = harmonyNotes(note);
            if (h.length > 0) {
                this.harmonyOf.put(Integer.valueOf(note), h);
                int hv = Math.max(1, (int) (vel * 0.75f));
                for (int n : h) {
                    soundOn(n, hv);
                }
            }
        }
    }

    public void noteOff(int note) {
        if (this.held.remove(Integer.valueOf(note)) != null) {
            return;
        }
        soundOff(note);
        int[] h = this.harmonyOf.remove(Integer.valueOf(note));
        if (h != null) {
            for (int n : h) {
                soundOff(n);
            }
        }
    }

    public void releaseAll() {
        stopArpeggio();
        this.harmonyOf.clear();
        this.synth.keysOff(0);
        this.synth.keysOff(1);
    }

    private void stopArpeggio() {
        this.handler.removeCallbacks(this.arpTick);
        this.arpRunning = false;
        this.held.clear();
        if (this.arpSounding >= 0) {
            soundOff(this.arpSounding);
            this.arpSounding = -1;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int stepMillis() {
        int mpqn = this.synth.getMidiFile().getTempo().getMpqn();
        if (mpqn <= 0) {
            mpqn = MetaTempo.DEFAULT_MPQN;
        }
        int div = ARP_DIV[this.type - 5];
        return Math.max(40, (mpqn / Lame.R3MIX) / div);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void soundOn(int note, int vel) {
        if (note < 0 || note > 127) {
            return;
        }
        if (this.voice1) {
            this.synth.keyOn(0, note, vel);
        }
        if (this.voice2) {
            this.synth.keyOn(1, note, vel);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void soundOff(int note) {
        if (note < 0 || note > 127) {
            return;
        }
        this.synth.keyOff(0, note);
        this.synth.keyOff(1, note);
    }

    private int[] harmonyNotes(int note) {
        switch (this.type) {
            case 0:
                return below(note, 1);
            case 1:
                return below(note, 2);
            case 2:
                return below(note, 3);
            case 3:
                return clip(new int[]{note - 12});
            case 4:
                return clip(new int[]{note - 7});
            default:
                return new int[0];
        }
    }

    private int[] below(int note, int count) {
        if (this.chord == null || this.chord.chords == null) {
            return clip(new int[]{note - 12});
        }
        boolean[] pcs = new boolean[12];
        for (int i = 0; i < this.chord.chords.length; i++) {
            pcs[(this.chord.root + this.chord.chords[i]) % 12] = true;
        }
        int[] out = new int[count];
        int found = 0;
        for (int n = note - 3; n >= 0 && found < count; n--) {
            if (pcs[n % 12]) {
                out[found] = n;
                found++;
            }
        }
        int[] res = new int[found];
        System.arraycopy(out, 0, res, 0, found);
        return res;
    }

    private static int[] clip(int[] in) {
        int c = 0;
        for (int v : in) {
            if (v >= 0 && v <= 127) {
                c++;
            }
        }
        int[] out = new int[c];
        int j = 0;
        for (int v2 : in) {
            if (v2 >= 0 && v2 <= 127) {
                out[j] = v2;
                j++;
            }
        }
        return out;
    }
}
