package net.duceng.xsynth;

/**
 * Masterizacion final (libxmaster.so, solo arm64): EQ + compresor "glue" + limitador sobre la salida del motor.
 * Codigo fuente en app/src/main/cpp. Si la libreria no existe o el motor es otra version, no hace nada.
 */
public final class XMaster {
    private static boolean loaded;
    private static boolean hooked;
    private static volatile boolean on = true;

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

    public static boolean isHooked() {
        return hooked;
    }

    private static native boolean installHook();

    private static native void setEnabled(boolean enabled);
}
