package net.duceng.xmidi.util;

/**
 * Detector de acordes estilo Yamaha ("Chord Fingering"). Java puro (sin Android).
 * Recibe las notas MIDI que estan pulsadas y devuelve raiz (0-11) + tipo (indice de
 * {@link Chords#CNAMES}, 0-33) + bajo opcional (0-11, -1 = ninguno). Devuelve null si
 * las notas no forman un acorde (el llamador conserva el acorde anterior).
 */
public final class ChordDetector {
    public static final int SINGLE = 0;
    public static final int FINGERED = 1;
    public static final int FINGERED_ON_BASS = 2;
    public static final int MULTI = 3;
    public static final int FULL = 4;
    public static final String[] MODE_NAMES = {"Single Finger", "Fingered", "Fingered on Bass", "Multi Finger", "Full Keyboard"};

    public static final class Result {
        public final int root;
        public final int type;
        public final int bass; // -1 = sin bajo distinto

        Result(int root, int type, int bass) {
            this.root = root;
            this.type = type;
            this.bass = bass;
        }

        public boolean sameAs(Result o) {
            return o != null && o.root == this.root && o.type == this.type && o.bass == this.bass;
        }

        @Override
        public String toString() {
            String s = Chords.TONALITIES[root] + Chords.CNAMES[type];
            return bass >= 0 ? s + "/" + Chords.TONALITIES[bass] : s;
        }
    }

    // Orden de preferencia en empates: tipos simples primero (indices de CNAMES).
    private static final int[] SIMPLE_ORDER = {0, 8, 19, 10, 2, 32, 1, 9, 17, 7, 11, 18, 20, 15, 4, 12};
    private static final int[] RANK = new int[34];
    private static final int[][] PCS = new int[34][];

    static {
        for (int i = 0; i < 34; i++) {
            RANK[i] = 100 + i;
        }
        for (int i = 0; i < SIMPLE_ORDER.length; i++) {
            RANK[SIMPLE_ORDER[i]] = i;
        }
        for (int t = 0; t < 34; t++) {
            boolean[] seen = new boolean[12];
            int n = 0;
            for (byte b : Chords.CBASES[t]) {
                int pc = ((b % 12) + 12) % 12;
                if (!seen[pc]) {
                    seen[pc] = true;
                    n++;
                }
            }
            int[] a = new int[n];
            n = 0;
            for (int pc = 0; pc < 12; pc++) {
                if (seen[pc]) {
                    a[n++] = pc;
                }
            }
            PCS[t] = a;
        }
        // Chords.CBASES[18] (dim7) trae {0,3,6,8}: es un error de la tabla (un dim7 es 0,3,6,9).
        // Aqui se reconoce lo que el musico toca de verdad; la tabla se deja como esta.
        PCS[18] = new int[]{0, 3, 6, 9};
    }

    private ChordDetector() {
    }

    public static Result detect(int[] notes, int mode) {
        if (notes == null || notes.length == 0) {
            return null;
        }
        switch (mode) {
            case SINGLE:
                return single(notes);
            case FINGERED:
                return fingered(notes, false, 1);
            case FINGERED_ON_BASS:
                return fingered(notes, true, 1);
            case MULTI: {
                Result r = notes.length <= 3 ? single(notes) : null;
                return r != null ? r : fingered(notes, true, 1);
            }
            case FULL:
                // Full Keyboard: se analiza todo el teclado; hacen falta al menos 3 notas distintas
                return fingered(notes, true, 3);
            default:
                return fingered(notes, false, 1);
        }
    }

    private static boolean isBlack(int note) {
        switch (((note % 12) + 12) % 12) {
            case 1:
            case 3:
            case 6:
            case 8:
            case 10:
                return true;
            default:
                return false;
        }
    }

    /** Single Finger: raiz = nota mas aguda; tecla negra/blanca mas cercana a su izquierda. */
    static Result single(int[] notes) {
        int root = -1;
        for (int n : notes) {
            root = Math.max(root, n);
        }
        if (notes.length == 1) {
            return new Result(pc(root), 0, -1);
        }
        int nb = root - 1;
        while (nb >= 0 && !isBlack(nb)) {
            nb--;
        }
        int nw = root - 1;
        while (nw >= 0 && isBlack(nw)) {
            nw--;
        }
        boolean hasB = false;
        boolean hasW = false;
        for (int n : notes) {
            if (n == root) {
                continue;
            }
            if (n == nb) {
                hasB = true;
            } else if (n == nw) {
                hasW = true;
            } else {
                return null; // cualquier otra tecla: no es Single Finger
            }
        }
        if (!hasB && !hasW) {
            return null;
        }
        int type = hasB && hasW ? 10 : (hasB ? 8 : 19); // m7 / m / 7
        return new Result(pc(root), type, -1);
    }

    private static int pc(int note) {
        return ((note % 12) + 12) % 12;
    }

    /** Fingered: compara el conjunto de clases de nota con los 34 tipos, probando cada nota como raiz. */
    static Result fingered(int[] notes, boolean onBass, int minDistinct) {
        boolean[] has = new boolean[12];
        int lowest = Integer.MAX_VALUE;
        for (int n : notes) {
            has[pc(n)] = true;
            lowest = Math.min(lowest, n);
        }
        int count = 0;
        for (boolean b : has) {
            if (b) {
                count++;
            }
        }
        int lowPc = pc(lowest);
        if (count < minDistinct) {
            return null;
        }
        if (count == 1) {
            if (notes.length >= 2) {
                return new Result(lowPc, 30, -1); // 1+8 (octava)
            }
            return new Result(lowPc, 0, -1); // una sola tecla = mayor
        }
        if (count == 2) {
            for (int r = 0; r < 12; r++) {
                if (has[r] && has[(r + 7) % 12]) {
                    // quinta justa: la raiz es la mas grave de las dos
                    int root = has[lowPc] && has[(lowPc + 7) % 12] ? lowPc : r;
                    return new Result(root, 31, -1);
                }
            }
            return null;
        }
        int bestScore = Integer.MAX_VALUE;
        int bestRoot = -1;
        int bestType = -1;
        for (int r = 0; r < 12; r++) {
            if (!has[r]) {
                continue;
            }
            for (int t = 0; t < 34; t++) {
                if (t == 30 || t == 31 || t == 33 && count > 3) {
                    continue;
                }
                int s = score(has, count, r, t, lowPc);
                if (s < bestScore) {
                    bestScore = s;
                    bestRoot = r;
                    bestType = t;
                }
            }
        }
        if (bestRoot < 0) {
            return null;
        }
        int bass = -1;
        if (onBass && bestRoot != lowPc) {
            bass = lowPc;
        }
        return new Result(bestRoot, bestType, bass);
    }

    /** Menor = mejor. Integer.MAX_VALUE = no coincide. */
    private static int score(boolean[] has, int count, int root, int type, int lowPc) {
        int[] pcs = PCS[type];
        boolean[] want = new boolean[12];
        for (int p : pcs) {
            want[(root + p) % 12] = true;
        }
        int missing = 0;
        boolean missingFifth = false;
        for (int p : pcs) {
            int abs = (root + p) % 12;
            if (!has[abs]) {
                missing++;
                if (p == 7) {
                    missingFifth = true;
                }
            }
        }
        for (int i = 0; i < 12; i++) {
            if (has[i] && !want[i]) {
                return Integer.MAX_VALUE; // sobra una nota: este tipo no sirve
            }
        }
        int pen = 0;
        if (missing > 0) {
            // solo se admite la quinta omitida y quedando al menos 3 notas distintas
            if (missing > 1 || !missingFifth || count < 3) {
                return Integer.MAX_VALUE;
            }
            pen = 100;
        }
        if (root != lowPc) {
            pen += 10; // preferencia por raiz = nota mas grave (C6 frente a Am7)
        }
        return pen + RANK[type];
    }
}
