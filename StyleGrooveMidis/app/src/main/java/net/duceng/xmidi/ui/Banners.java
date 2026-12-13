package net.duceng.xmidi.ui;

import net.duceng.xsynth.R;

/**
 * Banners de las categorias de voces (las imagenes del usuario). Indices 0..15 = familias GM
 * (programa / 8) y 16 = Drumkit.
 */
public final class Banners {
    public static final int DRUMKIT = 16;
    public static final int COUNT = 17;

    public static final String[] NAMES = {
            "Piano", "Chromatic Percussion", "Organ", "Guitar", "Bass", "Strings", "Ensemble", "Brass",
            "Woodwinds", "Flutes", "Lead", "Pad", "Synth Effects", "Ethnic", "Percussive", "Sound FX", "Drumkit"};

    private static final int[] RES = {
            R.drawable.banner_piano, R.drawable.banner_chromperc, R.drawable.banner_organ, R.drawable.banner_guitar,
            R.drawable.banner_bass, R.drawable.banner_strings, R.drawable.banner_ensemble, R.drawable.banner_brass,
            R.drawable.banner_woodwinds, R.drawable.banner_flutes, R.drawable.banner_lead, R.drawable.banner_pad,
            R.drawable.banner_synthfx, R.drawable.banner_ethnic, R.drawable.banner_percussive, R.drawable.banner_soundfx,
            R.drawable.banner_drumkit};

    private Banners() {
    }

    public static int res(int category) {
        return RES[Math.max(0, Math.min(COUNT - 1, category))];
    }

    public static String name(int category) {
        return NAMES[Math.max(0, Math.min(COUNT - 1, category))];
    }

    /** Categoria de un programa GM (0..127). */
    public static int ofProgram(int program) {
        return Math.max(0, Math.min(15, program / 8));
    }
}
