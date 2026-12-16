package net.duceng.midi;

import java.util.ArrayList;
import java.util.List;

/**
 * Lector de los One Touch Settings (chunk "OTSc") de un .STY de Yamaha. Java puro (sin Android).
 *
 * Segun la especificacion "Style File Format v2.1" (cap. 4.7) el chunk OTSc contiene de 1 a 4 pistas
 * MIDI estandar ("MTrk"), una por OTS (OTS 1..4 = Main A..D). El contenido de cada pista (cambios de banco,
 * programa, volumen, paneo, reverb, chorus por canal) no esta documentado con detalle, asi que este lector
 * es tolerante: se queda con el ultimo valor de cada parametro por canal y nunca lanza excepciones.
 *
 * Canal MIDI de la pista OTS -> parte del teclado. Ver {@link #CH_RIGHT1} etc. (Right1 = canal 1, Right2 = 2,
 * Left = 3, Right3 = 4). CONFIRMADO con 31 estilos reales de PSR-SX600: el canal 3 (Left) siempre viene apagado y el 4
 * (Right3) con la voz fija 'prog 4', y el sysex 43 73 01 50 08 pp 00 vv da el ON/OFF de cada parte.
 */
public final class OtsReader {
    /** Canales 0-based de la pista OTS para cada parte. */
    public static final int CH_RIGHT1 = 0;
    public static final int CH_RIGHT2 = 1;
    public static final int CH_LEFT = 2;
    public static final int CH_RIGHT3 = 3;

    /** Estado de un canal dentro de un OTS. -1 = el OTS no lo define. */
    public static final class Part {
        public int msb = -1;
        public int lsb = -1;
        public int prog = -1;
        public int vol = -1;
        public int pan = -1;
        public int reverb = -1;
        public int chorus = -1;
        /** ON/OFF de la parte (sysex Yamaha 43 73 01 50 08 pp 00 vv): 1 = encendida, 0 = apagada, -1 = no definido. */
        public int on = -1;

        /** true si el OTS define una voz para este canal. */
        public boolean hasVoice() {
            return prog >= 0;
        }
    }

    /** Un One Touch Setting (una pista MIDI). */
    public static final class Ots {
        public String name = "";
        public final Part[] ch = new Part[16];

        Ots() {
            for (int i = 0; i < 16; i++) {
                this.ch[i] = new Part();
            }
        }

        public Part part(int channel) {
            return this.ch[channel & 15];
        }

        /** true si al menos una de las 4 partes del teclado tiene voz. */
        public boolean hasKeyboardVoices() {
            return part(CH_RIGHT1).hasVoice() || part(CH_RIGHT2).hasVoice()
                    || part(CH_RIGHT3).hasVoice() || part(CH_LEFT).hasVoice();
        }
    }

    private OtsReader() {
    }

    private static int u32(byte[] b, int p) {
        return ((b[p] & 255) << 24) | ((b[p + 1] & 255) << 16) | ((b[p + 2] & 255) << 8) | (b[p + 3] & 255);
    }

    private static boolean tag(byte[] b, int p, String t) {
        if (p + 4 > b.length) {
            return false;
        }
        for (int i = 0; i < 4; i++) {
            if ((b[p + i] & 255) != t.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Lee el cuerpo de un chunk OTSc (sin la cabecera de 8 bytes): b[start..end).
     * Devuelve la lista de OTS en orden (indice 0 = OTS 1 = Main A). Lista vacia si no hay nada legible.
     */
    public static List<Ots> parse(byte[] b, int start, int end) {
        ArrayList<Ots> out = new ArrayList<Ots>();
        try {
            int p = Math.max(0, start);
            end = Math.min(end, b.length);
            while (p + 8 <= end) {
                int size = u32(b, p + 4);
                long next = (long) p + 8 + size;
                if (size < 0 || next > end) {
                    next = end;
                }
                if (tag(b, p, "MTrk")) {
                    out.add(parseTrack(b, p + 8, (int) next));
                }
                // otros chunks (p.ej. un MThd suelto) se saltan
                p = (int) next;
            }
        } catch (RuntimeException ignored) {
            // lectura defensiva: se devuelve lo que se haya podido leer
        }
        return out;
    }

    private static Ots parseTrack(byte[] b, int p, int end) {
        Ots ots = new Ots();
        int running = 0;
        try {
            while (p < end) {
                // tiempo delta (longitud variable, hasta 4 bytes)
                int n = 0;
                while (p < end && n < 4) {
                    int c = b[p++] & 255;
                    n++;
                    if ((c & 0x80) == 0) {
                        break;
                    }
                }
                if (p >= end) {
                    break;
                }
                int st = b[p] & 255;
                if (st == 0xFF) { // meta
                    if (p + 2 > end) {
                        break;
                    }
                    int type = b[p + 1] & 255;
                    int[] len = vlq(b, p + 2, end);
                    int dataStart = len[1];
                    if (dataStart + len[0] > end) {
                        break;
                    }
                    if ((type == 0x03 || type == 0x01 || type == 0x06) && ots.name.length() == 0) {
                        ots.name = text(b, dataStart, len[0]);
                    }
                    p = dataStart + len[0];
                    if (type == 0x2F) {
                        break;
                    }
                    continue;
                }
                if (st == 0xF0 || st == 0xF7) { // sysex
                    int[] len = vlq(b, p + 1, end);
                    int ds = len[1];
                    // Confirmado con estilos reales (PSR-SX600): F0 43 73 01 50 08 <parte> 00 <7F|00> = parte ON/OFF
                    if (len[0] >= 8 && ds + 8 <= end && (b[ds] & 255) == 0x43 && (b[ds + 1] & 255) == 0x73
                            && (b[ds + 2] & 255) == 0x01 && (b[ds + 3] & 255) == 0x50 && (b[ds + 4] & 255) == 0x08
                            && (b[ds + 6] & 255) == 0x00) {
                        int part = b[ds + 5] & 255;
                        if (part < 16) {
                            ots.ch[part].on = (b[ds + 7] & 255) >= 0x40 ? 1 : 0;
                        }
                    }
                    p = len[1] + len[0];
                    continue;
                }
                int data1;
                if ((st & 0x80) != 0) {
                    running = st;
                    p++;
                } else if (running != 0) {
                    st = running; // running status: el byte ya es dato
                } else {
                    p++;
                    continue;
                }
                int type = st & 0xF0;
                int chn = st & 0x0F;
                if (p >= end) {
                    break;
                }
                data1 = b[p++] & 255;
                if (type == 0xC0) { // program change
                    ots.ch[chn].prog = data1 & 127;
                    continue;
                }
                if (type == 0xD0) { // channel pressure: 1 byte
                    continue;
                }
                if (p >= end) {
                    break;
                }
                int data2 = b[p++] & 255;
                if (type == 0xB0) {
                    Part pt = ots.ch[chn];
                    switch (data1) {
                        case 0: pt.msb = data2 & 127; break;
                        case 32: pt.lsb = data2 & 127; break;
                        case 7: pt.vol = data2 & 127; break;
                        case 10: pt.pan = data2 & 127; break;
                        case 91: pt.reverb = data2 & 127; break;
                        case 93: pt.chorus = data2 & 127; break;
                        default: break;
                    }
                }
                // 0x80, 0x90, 0xA0, 0xE0: 2 bytes de datos, ya consumidos
            }
        } catch (RuntimeException ignored) {
            // se conserva lo leido
        }
        return ots;
    }

    /** Longitud variable: devuelve {valor, posicion del primer byte siguiente}. */
    private static int[] vlq(byte[] b, int p, int end) {
        int v = 0;
        for (int i = 0; i < 4 && p < end; i++) {
            int c = b[p++] & 255;
            v = (v << 7) | (c & 0x7F);
            if ((c & 0x80) == 0) {
                break;
            }
        }
        return new int[] {v, p};
    }

    private static String text(byte[] b, int p, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n && p + i < b.length; i++) {
            int c = b[p + i] & 255;
            if (c >= 32 && c < 127) {
                sb.append((char) c);
            }
        }
        return sb.toString().trim();
    }
}
