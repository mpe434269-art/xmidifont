package net.duceng.xsynth;

/* JADX INFO: loaded from: classes2.dex */
public final class XMaster {
    private static boolean hooked;
    private static boolean loaded;
    private static volatile boolean on = false;

    private static native boolean installHook();

    private static native void setEnabled(boolean z);

    private XMaster() {
    }

    public static synchronized boolean attach() {
        // DSP nativo: solo si el usuario lo activa en Ajustes (por defecto apagado, no probado en dispositivo)
        try {
            android.content.Context ctx = net.duceng.xmidi.CrashApp.instance;
            if (ctx == null || !android.preference.PreferenceManager.getDefaultSharedPreferences(ctx).getBoolean("xmaster_on", false)) {
                return false;
            }
        } catch (Throwable t) {
            return false;
        }
        try {
            if (!loaded) {
                System.loadLibrary("xmaster");
                loaded = true;
            }
            hooked = installHook();
            setEnabled(on);
        } catch (Throwable th) {
            hooked = false;
            return false;
        }
        return hooked;
    }

    public static synchronized void setOn(boolean enabled) {
        on = enabled;
        if (loaded) {
            try {
                setEnabled(enabled);
            } catch (Throwable th) {
            }
        }
    }

    public static boolean isHooked() {
        return hooked;
    }
}
