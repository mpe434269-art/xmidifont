package net.duceng.xsynth;

/**
 * Masterizacion final (libxmaster.so, solo arm64): EQ + EQ maestro seleccionable + imagen estereo + compresor "glue" + limitador sobre
 * la salida del motor. Los ajustes de mezcla (tipo de EQ, ancho, compresor, ambiente, modo clasico) llegan por applyParams().
 * Codigo fuente en app/src/main/cpp. Si la libreria no existe o el motor es otra version, no hace nada.
 */
public final class XMaster {
    private static boolean loaded;
    private static boolean hooked;
    private static volatile boolean on = true;
    // ultimos ajustes de mezcla (se reenvian al instalar el gancho); por defecto: Pop / ancho normal / compresor Rich / ambiente normal
    private static int pEq = 1, pWidth = 1, pComp = 1, pRev = 1, pClassic = 0;

    private XMaster() {
    }

    /** Se llama despues de crear el motor. */
    public static synchronized boolean attach() {
        try {
            if (!loaded) {
                System.loadLibrary("xmaster");
                loaded = true;
            }
            hooked = installHook();
            setEnabled(on);
            if (hooked) {
                try {
                    setParams(pEq, pWidth, pComp, pRev, pClassic);
                } catch (Throwable ignored) {
                    // libreria sin ajustes de mezcla: queda la mastering de siempre
                }
            }
            return hooked;
        } catch (Throwable t) {
            hooked = false;
            return false;
        }
    }

    public static synchronized void setOn(boolean enabled) {
        on = enabled;
        if (loaded) {
            try {
                setEnabled(enabled);
            } catch (Throwable ignored) {
            }
        }
    }

    /** eq 0..6, width 0..2, comp 0..2, rev 0..2; classic = cadena identica a la version anterior. Seguro de llamar en cualquier momento. */
    public static synchronized void applyParams(int eq, int width, int comp, int rev, boolean classic) {
        pEq = eq;
        pWidth = width;
        pComp = comp;
        pRev = rev;
        pClassic = classic ? 1 : 0;
        if (loaded && hooked) {
            try {
                setParams(pEq, pWidth, pComp, pRev, pClassic);
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean isHooked() {
        return hooked;
    }

    private static native boolean installHook();

    private static native void setEnabled(boolean enabled);

    private static native void setParams(int eq, int width, int comp, int rev, int classic);
}
