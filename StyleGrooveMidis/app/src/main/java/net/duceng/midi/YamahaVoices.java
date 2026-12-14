package net.duceng.midi;

/**
 * Traduce las voces que piden los ritmos Yamaha (.STY) a programas GM del soundfont instalado.
 *
 * Lo que se sabe de la lista de voces de Yamaha (PSR-S910 / S710):
 *  - MSB 0 con LSB 0..127 (GM, XG y voces de panel "Live!/Cool!/Sweet!", LSB 102..127) y MSB 104 ("nuevas"):
 *    el programa sigue la numeracion GM (la voz es una variante de ese instrumento GM), asi que basta pedir el
 *    mismo programa en el banco 0 -> esa parte ya la resuelve el sintetizador (reintenta en el banco GM).
 *  - MSB 8 = MegaVoice (LSB 0..2) y S.Articulation (LSB 32+): los programas NO son GM
 *    (8/0/0 = guitarra nylon, 8/0/17 = bajo electrico...). Pedirlos como GM hacia sonar un piano donde iba una
 *    guitarra y un organo donde iba el bajo. Aqui se traducen por tabla.
 *  - MSB 9 / 109 (ensembles u otros): sin tabla fiable -> se usa el nombre que el ritmo da a la pista
 *    (p.ej. "Finger B", "NylonGtr") o, si no dice nada, un instrumento tipico del rol de la parte.
 *
 * Todos los numeros de programa son los del archivo (0..127). Sin dependencias de Android.
 */
public final class YamahaVoices {
    private YamahaVoices() {
    }

    /** MegaVoice / S.Articulation (MSB 8): programa del archivo -> programa GM, o -1 si no esta en la tabla. */
    static int mega(int lsb, int p) {
        switch (p) {
            case 0:
                return 24; // Nylon Guitar
            case 1:
                return 25; // Steel Guitar (12 cuerdas, Folk, ...)
            case 2:
                return 25; // Hi-String Guitar
            case 3:
                return lsb == 37 ? 29 : 27; // Clean / Solid Guitar 1-2 (HalfDrive = overdrive suave)
            case 4:
                return 29; // Overdrive Guitar (HeavyRock)
            case 5:
                return 30; // Distortion Guitar (GuitarHero)
            case 16:
                return 32; // Acoustic Bass
            case 17:
                return 33; // Electric Bass (finger)
            case 18:
                return 34; // Pick Bass
            case 19:
                return 35; // Fretless Bass
            case 48:
            case 49:
                return 48; // Small / Large Strings, Concert / Studio Strings
            case 56:
                return 61; // Brass
            case 64:
                return 56; // Trumpet
            case 82:
                return 66; // Tenor Sax (Saxophone)
            case 112:
                return 6; // Harpsichord
            case 113:
                return 18; // Rotary organ
            case 120:
                return 14; // Magic Bell / campanas
            default:
                return -1;
        }
    }

    /** Instrumento GM que sugiere el nombre de 8 letras de la pista (CASM), o -1 si no dice nada util. */
    static int nameHint(String raw) {
        if (raw == null) {
            return -1;
        }
        String n = raw.toLowerCase().replace(" ", "").replace(".", "").replace("_", "").replace("-", "");
        if (n.length() == 0) {
            return -1;
        }
        if (n.startsWith("fingerb") || n.startsWith("fngr") || n.startsWith("fingb")) {
            return 33; // "Finger B", "FingerBa", "FngrBass": el nombre se corta a 8 letras
        }
        if (n.contains("bass") || n.contains("bajo") || n.equals("bs")) {
            if (n.contains("fing") || n.contains("fngr") || n.contains("fb")) {
                return 33;
            }
            if (n.contains("pick")) {
                return 34;
            }
            if (n.contains("fretl")) {
                return 35;
            }
            if (n.contains("slap")) {
                return 36;
            }
            if (n.contains("syn")) {
                return 38;
            }
            if (n.contains("ac") || n.contains("upr") || n.contains("cont")) {
                return 32;
            }
            return 33;
        }
        if (n.contains("nylon")) {
            return 24;
        }
        if (n.contains("steel")) {
            return 25;
        }
        if (n.contains("jazz")) {
            return 26;
        }
        if (n.contains("overdr") || n.contains("crunch")) {
            return 29;
        }
        if (n.contains("dist")) {
            return 30;
        }
        if (n.contains("muted") || n.contains("mutegt")) {
            return 28;
        }
        if (n.contains("clean") || n.contains("solid") || n.contains("gtr") || n.contains("guit") || n.endsWith("gt")) {
            return 27;
        }
        if (n.contains("epiano") || n.contains("rhodes") || n.contains("elecpi")) {
            return 4;
        }
        if (n.contains("brightpi")) {
            return 1;
        }
        if (n.contains("piano") || n.equals("pf") || n.contains("gran")) {
            return 0;
        }
        if (n.contains("hammond") || n.contains("organ") || n.contains("orgn")) {
            return 16;
        }
        if (n.contains("accord")) {
            return 21;
        }
        if (n.contains("pizz")) {
            return 45;
        }
        if (n.contains("violin")) {
            return 40;
        }
        if (n.contains("cello")) {
            return 42;
        }
        if (n.contains("string") || n.contains("strs")) {
            return 48;
        }
        if (n.contains("trump") || n.contains("trp")) {
            return 56;
        }
        if (n.contains("trombon")) {
            return 57;
        }
        if (n.contains("horn")) {
            return 60;
        }
        if (n.contains("brass") || n.contains("brs")) {
            return 61;
        }
        if (n.contains("sax")) {
            return 65;
        }
        if (n.contains("flute")) {
            return 73;
        }
        if (n.contains("clarin")) {
            return 71;
        }
        if (n.contains("oboe")) {
            return 68;
        }
        if (n.contains("choir") || n.contains("vocal") || n.contains("voice") || n.contains("ooh") || n.contains("aah")) {
            return 52;
        }
        if (n.contains("pad")) {
            return 89;
        }
        if (n.contains("lead")) {
            return 80;
        }
        return -1;
    }

    /** Instrumento tipico de cada parte del ritmo (canal 0..15): bajo, acordes 1/2, pad, frases 1/2. */
    static int roleDefault(int dest) {
        switch (dest) {
            case 10:
                return 33; // Bass -> bajo de dedos
            case 11:
                return 0; // Chord 1 -> piano
            case 12:
                return 27; // Chord 2 -> guitarra limpia
            case 13:
                return 48; // Pad -> cuerdas
            case 14:
                return 61; // Phrase 1 -> metales
            case 15:
                return 73; // Phrase 2 -> flauta
            default:
                return 0;
        }
    }

    /** true si el banco MSB tiene numeracion de programas propia de Yamaha (no GM). */
    public static boolean ownNumbering(int msb) {
        return msb == 8 || msb == 9 || msb == 109;
    }

    /**
     * Voz que se manda al sintetizador para una parte melodica.
     *
     * @param msb  banco MSB que pide el ritmo (CC0)
     * @param lsb  banco LSB (CC32)
     * @param prog programa (0..127)
     * @param name nombre de 8 letras de la pista en la tabla CASM (puede ser null)
     * @param dest canal destino 0-based (10 = bajo, 11/12 = acordes, 13 = pad, 14/15 = frases)
     * @return {msb, lsb, programa}
     */
    public static int[] toSynth(int msb, int lsb, int prog, String name, int dest) {
        if (!ownNumbering(msb)) {
            return new int[] {msb, lsb, prog};
        }
        int gm = msb == 8 ? mega(lsb, prog) : -1;
        if (gm < 0) {
            gm = nameHint(name);
        }
        if (gm < 0) {
            gm = roleDefault(dest);
        }
        return new int[] {0, 0, gm};
    }
}
