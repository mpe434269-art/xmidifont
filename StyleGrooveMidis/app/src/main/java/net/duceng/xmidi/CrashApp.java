package net.duceng.xmidi;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;

/** Guarda el motivo de cualquier cierre inesperado para poder diagnosticarlo. */
public class CrashApp extends Application {
    public static volatile Application instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        final File dir = getExternalFilesDir(null);
        final Thread.UncaughtExceptionHandler old = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                try {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    String txt = new Date() + " hilo=" + t.getName() + "\n" + sw;
                    File[] outs = {new File(dir, "crash.txt"), new File("/sdcard/Download/StyleGroove_crash.txt")};
                    for (File f : outs) {
                        try {
                            FileWriter w = new FileWriter(f, false);
                            w.write(txt);
                            w.close();
                        } catch (Throwable ignored) {
                        }
                    }
                } catch (Throwable ignored) {
                }
                if (old != null) {
                    old.uncaughtException(t, e);
                }
            }
        });
        try {
            File f = new File(dir, "crash.txt");
            if (f.exists()) {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(CrashApp.this, "Hubo un cierre anterior. Reporte: Download/StyleGroove_crash.txt", Toast.LENGTH_LONG).show();
                    }
                }, 1500);
                f.renameTo(new File(dir, "crash_prev.txt"));
            }
        } catch (Throwable ignored) {
        }
    }
}
