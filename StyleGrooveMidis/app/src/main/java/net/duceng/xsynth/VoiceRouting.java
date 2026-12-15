package net.duceng.xsynth;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla de ruteo de voces por soundfont (Turno 3). El usuario decide de que .sf2 sale cada voz.
 * Orden de busqueda: canal+programa, programa, canal+familia, familia.
 * Si no hay regla del usuario, Synth usa las reglas de siempre (voces libres, Finger Bass). Sin reglas = sonido identico al anterior.
 * Logica de reglas en Java puro (solo la persistencia usa Android).
 */
public final class VoiceRouting {
    public static final String K_RULES = "voice_routing_rules";
    public static final String K_ON = "voice_routing_on";
    public static final int ANY_CHAN = -1;
    public static final int SAME = -1; // preset = el mismo programa GM

    public static final String[] FAMILIES = {
        "Piano", "Chromatic Percussion", "Organ", "Guitar", "Bass", "Strings", "Ensemble", "Brass",
        "Reed", "Pipe", "Synth Lead", "Synth Pad", "Synth FX", "Ethnic", "Percussive", "Sound FX"
    };

    public static final class Rule {
        public boolean family; // true: key = familia 0-15; false: key = programa 0-127
        public int key;
        public int chan = ANY_CHAN;
        public String sf;      // nombre de archivo .sf2 (en la carpeta sf2)
        public int bank = 0;
        public int preset = SAME;

        public Rule(boolean family, int key, int chan, String sf, int bank, int preset) {
            this.family = family;
            this.key = key;
            this.chan = chan;
            this.sf = sf;
            this.bank = bank;
            this.preset = preset;
        }

        String enc() {
            return (family ? "F" : "P") + "|" + key + "|" + chan + "|" + sf + "|" + bank + "|" + preset;
        }
    }

    private static final List<Rule> RULES = new ArrayList<>();
    private static boolean enabled = true;
    private static boolean loaded = false;

    private VoiceRouting() {
    }

    public static int familyOf(int prog) {
        return Math.max(0, Math.min(127, prog)) / 8;
    }

    // ---- consulta ----
    public static synchronized Rule find(int chan, int prog) {
        if (!enabled || RULES.isEmpty()) {
            return null;
        }
        int fam = familyOf(prog);
        Rule best = null;
        int bestScore = -1;
        for (Rule r : RULES) {
            int score;
            if (!r.family && r.key == prog) {
                score = r.chan == chan ? 4 : (r.chan == ANY_CHAN ? 3 : -1);
            } else if (r.family && r.key == fam) {
                score = r.chan == chan ? 2 : (r.chan == ANY_CHAN ? 1 : -1);
            } else {
                score = -1;
            }
            if (score > bestScore) {
                bestScore = score;
                best = r;
            }
        }
        return best;
    }

    public static synchronized List<Rule> rules() {
        return new ArrayList<>(RULES);
    }

    public static synchronized Rule get(boolean family, int key, int chan) {
        for (Rule r : RULES) {
            if (r.family == family && r.key == key && r.chan == chan) {
                return r;
            }
        }
        return null;
    }

    public static synchronized boolean isEnabled() {
        return enabled;
    }

    public static synchronized void setEnabled(Context c, boolean on) {
        enabled = on;
        if (c != null) {
            pref(c).edit().putBoolean(K_ON, on).apply();
        }
    }

    // ---- edicion ----
    /** Crea o reemplaza la regla (misma clave y canal). sf = null o vacio la borra. */
    public static synchronized void set(Context c, boolean family, int key, int chan, String sf, int bank, int preset) {
        for (int i = RULES.size() - 1; i >= 0; i--) {
            Rule r = RULES.get(i);
            if (r.family == family && r.key == key && r.chan == chan) {
                RULES.remove(i);
            }
        }
        if (sf != null && sf.length() > 0 && ok(sf)) {
            RULES.add(new Rule(family, key, chan, sf, Math.max(0, Math.min(128, bank)), Math.max(SAME, Math.min(127, preset))));
        }
        save(c);
    }

    public static synchronized void reset(Context c) {
        RULES.clear();
        enabled = true;
        if (c != null) {
            pref(c).edit().remove(K_RULES).putBoolean(K_ON, true).apply();
        }
    }

    // ---- persistencia / exportar / importar ----
    private static boolean ok(String s) {
        return s.indexOf('|') < 0 && s.indexOf(';') < 0 && s.indexOf('/') < 0 && s.indexOf('\\') < 0 && !s.startsWith(".");
    }

    public static synchronized String export() {
        StringBuilder sb = new StringBuilder();
        for (Rule r : RULES) {
            if (sb.length() > 0) {
                sb.append(';');
            }
            sb.append(r.enc());
        }
        return sb.toString();
    }

    /** Devuelve cuantas reglas validas leyo. Reemplaza la tabla solo si hay al menos una o el texto esta vacio. */
    public static synchronized int importFrom(Context c, String text) {
        List<Rule> in = parse(text);
        if (text != null && text.trim().length() > 0 && in.isEmpty()) {
            return 0;
        }
        RULES.clear();
        RULES.addAll(in);
        save(c);
        return in.size();
    }

    static List<Rule> parse(String text) {
        List<Rule> out = new ArrayList<>();
        if (text == null) {
            return out;
        }
        for (String part : text.split(";")) {
            String[] f = part.trim().split("\\|", -1);
            if (f.length != 6) {
                continue;
            }
            try {
                boolean fam = f[0].equals("F");
                if (!fam && !f[0].equals("P")) {
                    continue;
                }
                int key = Integer.parseInt(f[1]);
                int chan = Integer.parseInt(f[2]);
                int bank = Integer.parseInt(f[4]);
                int pre = Integer.parseInt(f[5]);
                if (key < 0 || key > (fam ? 15 : 127) || chan < -1 || chan > 15 || f[3].length() == 0 || !ok(f[3]) || bank < 0 || bank > 128 || pre < -1 || pre > 127) {
                    continue;
                }
                out.add(new Rule(fam, key, chan, f[3], bank, pre));
            } catch (NumberFormatException e) {
            }
        }
        return out;
    }

    private static SharedPreferences pref(Context c) {
        return PreferenceManager.getDefaultSharedPreferences(c.getApplicationContext());
    }

    public static synchronized void load(Context c) {
        if (loaded || c == null) {
            return;
        }
        loaded = true;
        try {
            SharedPreferences p = pref(c);
            enabled = p.getBoolean(K_ON, true);
            RULES.clear();
            RULES.addAll(parse(p.getString(K_RULES, "")));
        } catch (Throwable t) {
        }
    }

    private static void save(Context c) {
        if (c != null) {
            try {
                pref(c).edit().putString(K_RULES, export()).apply();
            } catch (Throwable t) {
            }
        }
    }
}
