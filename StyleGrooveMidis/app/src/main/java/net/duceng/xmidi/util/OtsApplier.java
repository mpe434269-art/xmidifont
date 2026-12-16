package net.duceng.xmidi.util;

import net.duceng.midi.OtsReader;
import net.duceng.midi.YamahaVoices;
import net.duceng.xsynth.Synth;

/**
 * Aplica un One Touch Setting del estilo (OtsReader.Ots) a las voces del teclado: Right 1, Right 2, Right 3 y Left.
 * Cambia voz, volumen, paneo, reverb y chorus de esos 4 canales y el ON/OFF de Right 1-3 (Left lo decide el usuario).
 * No toca la bateria ni el ritmo. Antes de aplicar el primer OTS guarda las voces del usuario para poder volver a ellas.
 */
public final class OtsApplier {
    public static final String K_LINK = "x_ots_link";

    /** Instancia activa (la crea la pantalla principal); sirve para el boton del menu FUNC. */
    private static OtsApplier current;

    private static final int[] SYNTH_CHANS = {
        net.duceng.xmidi.util.RightHand.VOICE1_CHAN,
        net.duceng.xmidi.util.RightHand.VOICE2_CHAN,
        net.duceng.xmidi.util.RightHand.LEFT_CHAN,
        net.duceng.xmidi.util.RightHand.VOICE3_CHAN,
    };
    /** Canal de la pista OTS que corresponde a cada elemento de SYNTH_CHANS. */
    private static final int[] OTS_CHANS = {
        OtsReader.CH_RIGHT1, OtsReader.CH_RIGHT2, OtsReader.CH_LEFT, OtsReader.CH_RIGHT3,
    };

    /** {banco, programa, volumen base, paneo, reverb, chorus} por canal; null si no hay copia. */
    private int[][] saved;
    private final Synth synth;

    public interface Callback {
        void voicesChanged();

        /** ON/OFF que pide el OTS, en el orden {Right1, Right2, Left, Right3}: 1 = encender, 0 = apagar, -1 = no tocar. */
        void partsOnOff(int[] on);
    }

    private Callback callback;

    public OtsApplier(Synth synth, Callback cb) {
        this.synth = synth;
        this.callback = cb;
        current = this;
    }

    public static void release(OtsApplier a) {
        if (current == a) {
            current = null;
        }
    }

    /** Para el boton "Volver a mis voces" del menu FUNC. */
    public static boolean restoreCurrent() {
        return current != null && current.restore();
    }

    private void saveIfNeeded() {
        if (this.saved != null) {
            return;
        }
        int[][] s = new int[SYNTH_CHANS.length][];
        for (int i = 0; i < SYNTH_CHANS.length; i++) {
            int c = SYNTH_CHANS[i];
            s[i] = new int[] {
                this.synth.getBank(c), this.synth.getPreset(c), this.synth.getBaseVolume(c),
                this.synth.getPan(c), this.synth.getReverb(c), this.synth.getChorus(c),
            };
        }
        this.saved = s;
    }

    /** Aplica el OTS. Devuelve true si cambio alguna voz. Nunca lanza excepciones. */
    public boolean apply(OtsReader.Ots ots) {
        if (ots == null || !ots.hasKeyboardVoices()) {
            return false;
        }
        boolean changed = false;
        try {
            saveIfNeeded();
            for (int i = 0; i < SYNTH_CHANS.length; i++) {
                OtsReader.Part p = ots.part(OTS_CHANS[i]);
                if (!p.hasVoice()) {
                    continue;
                }
                int c = SYNTH_CHANS[i];
                int msb = p.msb < 0 ? 0 : p.msb;
                int lsb = p.lsb < 0 ? 0 : p.lsb;
                if (msb == 127 || msb == 126) {
                    continue; // un kit de bateria no se aplica a una voz del teclado
                }
                int[] v = YamahaVoices.toSynth(msb, lsb, p.prog, null, 11);
                // Igual que el selector de voces de la app: banco GM 0 y programa; el motor ya aplica sus respaldos.
                this.synth.setBank(c, 0);
                this.synth.setPreset(c, v[2]);
                if (p.vol >= 0) {
                    this.synth.setKeyVolume(c, p.vol);
                }
                if (p.pan >= 0) {
                    this.synth.setPan(c, p.pan);
                }
                if (p.reverb >= 0) {
                    this.synth.setReverb(c, p.reverb);
                }
                if (p.chorus >= 0) {
                    this.synth.setChorus(c, p.chorus);
                }
                changed = true;
            }
        } catch (RuntimeException ignored) {
            // el OTS es un extra: si algo falla, las voces siguen como estaban
        }
        if (changed && this.callback != null) {
            this.callback.voicesChanged();
        }
        if (this.callback != null) {
            try {
                int[] on = new int[OTS_CHANS.length];
                boolean any = false;
                for (int i = 0; i < on.length; i++) {
                    on[i] = ots.part(OTS_CHANS[i]).on;
                    any |= on[i] >= 0;
                }
                if (any) {
                    this.callback.partsOnOff(on);
                }
            } catch (RuntimeException ignored) {
            }
        }
        return changed;
    }

    /** Vuelve a las voces que tenia el usuario antes del primer OTS. */
    public boolean restore() {
        if (this.saved == null) {
            return false;
        }
        try {
            for (int i = 0; i < SYNTH_CHANS.length; i++) {
                int[] s = this.saved[i];
                int c = SYNTH_CHANS[i];
                if (s[0] == Synth.DRUMS_BANK) {
                    continue; // las voces de bateria de los selectores no se tocan
                }
                this.synth.setBank(c, s[0]);
                this.synth.setPreset(c, s[1]);
                this.synth.setKeyVolume(c, s[2]);
                this.synth.setPan(c, s[3]);
                this.synth.setReverb(c, s[4]);
                this.synth.setChorus(c, s[5]);
            }
        } catch (RuntimeException ignored) {
        }
        this.saved = null;
        if (this.callback != null) {
            this.callback.voicesChanged();
        }
        return true;
    }

    /** Olvida la copia (cuando el usuario cambia una voz a mano, esa voz ya es "suya"). */
    public void forgetSaved() {
        this.saved = null;
    }
}
