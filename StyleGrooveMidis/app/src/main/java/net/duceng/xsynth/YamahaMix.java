package net.duceng.xsynth;

import android.content.SharedPreferences;

/**
 * Perfil de mezcla "tipo Yamaha" del StyleGrooveMidi's: EQ maestro, compresor, ancho estereo, ambiente y paneo L/R por canal.
 *
 * Esta clase junta en un solo sitio lo que dicen las guias oficiales de Yamaha y lo que recomiendan los foros de usuarios de
 * teclados arregladores, y lo traduce a numeros concretos para la app. Es el unico archivo que hay que tocar para cambiar el
 * "gusto" de la mezcla; el procesado de audio esta en app/src/main/cpp/xmaster.h (solo arm64) y el paneo se aplica en Synth.java.
 *
 * ---------------------------------------------------------------------------------------------------------------------------
 * LO QUE DICEN LAS FUENTES (y lo que NO dicen)
 * ---------------------------------------------------------------------------------------------------------------------------
 * 1) Master EQ. Manual de referencia del PSR-SX900/SX700 (pags. 103-104): "ecualizador digital de ocho bandas"; cada banda tiene
 *    Ganancia, Q (ancho) y Frecuencia; frecuencias por defecto 80, 250, 500, 630, 800 Hz y 1, 4, 8 kHz; cinco tipos de fabrica y
 *    30 de usuario (User1-30). Los tipos y su descripcion oficial:
 *        Flat           ganancia 0 dB en todas las frecuencias
 *        Powerful       "todas las frecuencias se enfatizan"
 *        Mellow         suave; "las bandas de agudos se reducen un poco"
 *        Bright         sube el nivel de los agudos (suena mas brillante)
 *        With Subwoofer "las bandas de graves se reducen"
 *    El PSR-S670 trae otra lista: Standard, Mellow, Loudness, Powerful, Flat + 2 de usuario. El SX600 tiene cinco bandas.
 *    El Master EQ no se aplica a las canciones de audio, a la entrada AUX ni al metronomo.
 *    >> Yamaha NO publica la frecuencia, ganancia ni Q de cada tipo. Los numeros de xmaster.h son de la app: se ajustaron
 *       midiendo contra una grabacion real de un PSR-SX600 con el mismo estilo, y se nivelaron para que cambiar de tipo no sea
 *       solo "mas volumen" (engana al oido).
 * 2) Master Compressor: existe en el SX900/SX700 (apartado "Editing Master Compressor Settings"). Yamaha no publica sus
 *    parametros; "Natural / Rich / Light" son nombres de la app.
 * 3) Mezclador por parte (Mixing Console): Volume, Pan, Reverb send, Chorus send, EQ High/Low. Yamaha no publica el paneo de
 *    fabrica de cada parte de un estilo: va dentro de cada estilo. Se midio el de 6 estilos de usuario (ver PAN_* mas abajo).
 * 4) Foros (psrtutorial.com, hilo "PANNING FOR WIDTH", Sam Wacker, feb 2025, y otros sobre ajustes de fabrica del SX900):
 *    - revisar primero el paneo de cada canal del estilo; separar instrumentos parecidos (guitarras en direcciones opuestas);
 *    - bateria, voz principal y bajo al centro (se colocan con reverb/ecualizacion, no con paneo); piano ~64;
 *    - posiciones basicas: izquierda 0, centro 64, derecha 127; pensar un "escenario" fijo para que el solista no "vague";
 *    - comprobar en mono: lo que se separa bien en mono suena mas lleno en estereo;
 *    - subir la bateria (de fabrica esta baja), bajo unos puntos por debajo de la bateria, menos reverb en bateria (~70 %).
 * 5) Yamaha Hub, "Recording basics: the virtual soundstage": bombo, caja, bajo y voz al centro; presencia en 4-6 kHz;
 *    250-500 Hz es la zona donde la mezcla se "embarra"; en una mezcla llena conviene estrechar los instrumentos estereo y
 *    revisar la compatibilidad en mono.
 *
 * Todo esto esta sin probar en un dispositivo: son criterios de oido, no una medida de "lo correcto".
 */
public final class YamahaMix {
    private YamahaMix() {
    }

    // ------------------------------------------------------------------ preferencias
    public static final String K_EQ = "mix_eq";
    public static final String K_WIDTH = "mix_width";
    public static final String K_COMP = "mix_comp";
    public static final String K_REV = "mix_rev";
    public static final String K_CLASSIC = "mix_classic";
    public static final String K_PAN = "mix_pan";

    /** 0 Flat, 1 Pop, 2 Powerful, 3 Mellow, 4 Bright, 5 With Subwoofer, 6 Loudness (el mismo orden que XM_EQ en xmaster.h). */
    public static final String[] EQ_NAMES = {"Flat", "Pop", "Powerful", "Mellow", "Bright", "With Subwoofer", "Loudness"};
    public static final String[] EQ_INFO = {
            "Sin cambios: 0 dB en todas las bandas (definicion oficial de Yamaha).",
            "Tipo propio de la app: graves con cuerpo, medios despejados y brillo suave. Es el que mas se parece al SX600 medido.",
            "Oficial de Yamaha: realza todas las frecuencias. Graves, presencia y aire arriba.",
            "Oficial de Yamaha: suave, baja un poco los agudos. Bueno para auriculares o voces largas.",
            "Oficial de Yamaha: sube los agudos; todo suena mas brillante.",
            "Oficial de Yamaha: reduce los graves. Para cuando se usa subwoofer o altavoz grande.",
            "Nombre del PSR-S670: curva \"loudness\" clasica (mas graves y agudos, medios algo abajo). Bueno a volumen bajo."};
    public static final String[] WIDTH_NAMES = {"Estrecho", "Normal", "Amplio"};
    public static final String[] COMP_NAMES = {"Natural", "Rich", "Light"};
    public static final String[] COMP_INFO = {
            "Como la mastering anterior: dinamica natural.",
            "Mas cuerpo y densidad, mas volumen aparente (como un teclado Yamaha). Es el recomendado.",
            "Casi transparente: mas dinamica y menos volumen."};
    public static final String[] REV_NAMES = {"Seco", "Normal", "Sala"};

    public static volatile int eq = 1;
    public static volatile int width = 1;
    public static volatile int comp = 1;
    public static volatile int rev = 1;
    /** true = cadena identica a la version anterior (EQ plano, compresor natural, sin ajuste lateral nuevo). */
    public static volatile boolean classic = false;
    /** Perfil de paneo L/R por canal y profundidad (reverb) por funcion. */
    public static volatile boolean panProfile = true;

    public static void load(SharedPreferences p) {
        if (p == null) {
            return;
        }
        eq = clamp(p.getInt(K_EQ, 1), 0, EQ_NAMES.length - 1);
        width = clamp(p.getInt(K_WIDTH, 1), 0, 2);
        comp = clamp(p.getInt(K_COMP, 1), 0, 2);
        rev = clamp(p.getInt(K_REV, 1), 0, 2);
        classic = p.getBoolean(K_CLASSIC, false);
        panProfile = p.getBoolean(K_PAN, true);
    }

    /** Envia los ajustes al procesador de audio (no hace nada si no esta instalado). */
    public static void apply() {
        XMaster.applyParams(eq, width, comp, rev, classic);
    }

    private static int clamp(int v, int a, int b) {
        return v < a ? a : (v > b ? b : v);
    }

    // ------------------------------------------------------------------ paneo por canal
    /*
     * Canales de estilo (base 0): 8 percusion (sub-ritmo), 9 bateria, 10 bajo, 11 acorde 1, 12 acorde 2, 13 pad, 14 frase 1, 15 frase 2.
     *
     * Estudio de 6 estilos de usuario (paneo CC10 que define cada .sty; "-" = no define y la app se quedaba en 64):
     *     bateria/rhy1: 44-100 segun el estilo      bajo: 52 (uno), resto sin definir
     *     acorde 1: casi siempre a la derecha (74)  acorde 2: izquierda (52-54)
     *     pad: 43-64 (uno a 119)                    frase 1: 36 / 52 / 86     frase 2: 36 / 64 / 68
     * Con eso se arma un escenario que reparte la armonia a ambos lados y deja el centro libre para bombo, caja, bajo y solista:
     *
     *            L  <-------------------- centro --------------------->  R
     *         frase 1(48)  acorde 2(52)  pad(60)  [bombo caja bajo]  acorde 1(74)  frase 2(78)
     */
    private static final int[] DEFAULT_PAN = {64, 64, 64, 64, 64, 64, 64, 64, 70, 64, 64, 74, 52, 60, 48, 78};

    /** Paneo inicial de un canal de estilo cuando el estilo no define ninguno. */
    public static int defaultPan(int chan) {
        if (!panProfile || chan < 8 || chan > 15) {
            return 64;
        }
        return DEFAULT_PAN[chan];
    }

    /**
     * Factor de apertura segun la familia GM de la voz (1 = como lo pide el estilo; >1 mas separado del centro; <1 mas al centro).
     * Criterio: cuerdas, pads y efectos se abren (envolvente); guitarras en direcciones opuestas; piano casi centrado;
     * solistas (metales, canas, lead) al frente, es decir, cerca del centro.
     */
    static float familyWidth(int program) {
        if (program < 0) {
            return 1.2f;
        }
        if (program < 8) {
            return 0.8f;      // pianos
        }
        if (program < 16) {
            return 1.0f;      // percusion cromatica (vibrafono, marimba...)
        }
        if (program < 24) {
            return 1.0f;      // organos
        }
        if (program < 32) {
            return 1.25f;     // guitarras
        }
        if (program < 40) {
            return 0.4f;      // bajos
        }
        if (program < 56) {
            return 1.35f;     // cuerdas, ensemble, coros
        }
        if (program < 72) {
            return 0.8f;      // metales y canas
        }
        if (program < 80) {
            return 0.9f;      // flautas
        }
        if (program < 88) {
            return 0.7f;      // synth lead
        }
        if (program < 104) {
            return 1.35f;     // pads y efectos de sintetizador
        }
        if (program < 112) {
            return 1.0f;      // etnicos
        }
        return 1.2f;
    }

    /**
     * Paneo final de un canal de estilo a partir del valor que pide el estilo.
     * @param chan canal 8..15
     * @param program programa GM actual de la voz (-1 si no se sabe)
     * @param drumBank true si el canal lleva un kit de bateria
     * @param p paneo del estilo (0..127)
     */
    public static int stylePan(int chan, int program, boolean drumBank, int p) {
        if (!panProfile || chan < 8 || chan > 15) {
            return p;
        }
        if (drumBank) {
            // bateria: bombo y caja deben quedar centrados; el resto de la bateria ya viene repartida dentro del kit.
            // La percusion (canal 8) conserva el paneo del estilo: es donde Yamaha coloca shakers, panderos, congas...
            return chan == 8 ? p : center(p, 0.6f, 20, 108);
        }
        if (chan == 10) {
            return center(p, 0.25f, 40, 88);   // bajo: casi al centro
        }
        if (chan < 11) {
            return p;
        }
        return center(p, familyWidth(program), 10, 117);   // sin llegar a los extremos: en mono tiene que seguir sonando
    }

    private static int center(int p, float k, int lo, int hi) {
        int v = 64 + Math.round((p - 64) * k);
        return v < lo ? lo : (v > hi ? hi : v);
    }

    // ------------------------------------------------------------------ profundidad (envio de reverb por funcion)
    /**
     * Piso del envio de reverb (CC91) de cada funcion. Delante: bateria y bajo secos (Yamaha y los foros: menos reverb en la bateria);
     * al medio: acordes; atras: pad y frases con mas cola. Devuelve -1 si no hay piso propio (se usa el de siempre).
     */
    public static int reverbFloor(int chan) {
        if (!panProfile) {
            return -1;
        }
        switch (chan) {
            case 13:
                return 54;   // pad: el mas lejano
            case 14:
            case 15:
                return 48;   // frases
            default:
                return -1;
        }
    }

    // ------------------------------------------------------------------ texto de la guia
    public static String guide() {
        StringBuilder sb = new StringBuilder();
        sb.append("MEZCLA TIPO YAMAHA\n\n");
        sb.append("EQ maestro. Los tipos Flat, Powerful, Mellow, Bright y With Subwoofer vienen del manual del PSR-SX900/SX700 (EQ digital de 8 bandas; Yamaha no publica los numeros de cada tipo). ");
        sb.append("Loudness viene del PSR-S670. Pop es el tipo propio de la app. Los valores de cada banda los ajusto yo, midiendo contra una grabacion de un SX600, y los tipos estan nivelados al mismo volumen.\n\n");
        sb.append("Compresor. Natural (como antes), Rich (mas cuerpo y volumen, recomendado) y Light (casi transparente).\n\n");
        sb.append("Ancho estereo. Los graves siempre van en mono (centrados y firmes); el ancho abre los medios y agudos. En un teclado de altavoz pequeno, Normal; con auriculares, Amplio.\n\n");
        sb.append("Ambiente. Reverb general de sala (Seco / Normal / Sala).\n\n");
        sb.append("Paneo L/R por canal (perfil de escenario). Bateria y bajo al centro; acorde 1 a la derecha, acorde 2 a la izquierda; pad ligeramente a la izquierda; frase 1 a la izquierda y frase 2 a la derecha. ");
        sb.append("Se abren las cuerdas y los pads, las guitarras van en direcciones opuestas, el piano casi centrado y los solistas al frente. Si un estilo define su propio paneo se respeta y solo se ajusta; si algun canal lo cambias a mano en el mezclador, tu valor manda.\n\n");
        sb.append("Modo clasico: vuelve exactamente a la masterizacion anterior. Todo esto esta sin probar en un dispositivo.\n\n");
        sb.append("Fuentes: manual de referencia PSR-SX900/SX700 (Master EQ, pags. 103-104), manual del PSR-S670, Yamaha Hub \"Recording basics: the virtual soundstage\", foro psrtutorial.com (hilo \"PANNING FOR WIDTH\" y ajustes de fabrica del SX900).");
        return sb.toString();
    }
}
