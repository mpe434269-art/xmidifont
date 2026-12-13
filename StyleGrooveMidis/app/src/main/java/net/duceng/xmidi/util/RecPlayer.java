package net.duceng.xmidi.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.preference.PreferenceManager;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;
import net.duceng.xsynth.Synth;

/**
 * Reproductor de las grabaciones (panel AUDIO de la pantalla principal y biblioteca de grabaciones).
 * Un unico MediaPlayer compartido: play/pausa, anterior, siguiente y volumen propio (no toca el volumen del sintetizador).
 */
public final class RecPlayer {
    public interface Listener {
        /** Cambio de pista, de estado (play/pausa) o de volumen. */
        void onChanged();
    }

    public static final int VOL_MAX = 10;
    private static final String PREF_CURRENT = "rec_current";
    private static final String PREF_VOLUME = "rec_volume";
    private static final String[] EXT = {".mp3", ".wav", ".m4a", ".aac", ".ogg", ".flac"};

    private static RecPlayer instance;

    private final Context app;
    private final ArrayList<Listener> listeners = new ArrayList<Listener>();
    private MediaPlayer mp;
    private File current;
    private boolean prepared = false;
    private boolean playing = false;
    private int level;

    public static synchronized RecPlayer get(Context c) {
        if (instance == null) {
            instance = new RecPlayer(c.getApplicationContext());
        }
        return instance;
    }

    private RecPlayer(Context app) {
        this.app = app;
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(app);
        this.level = Math.max(0, Math.min(VOL_MAX, pref.getInt(PREF_VOLUME, 8)));
        String p = pref.getString(PREF_CURRENT, null);
        if (p != null && new File(p).isFile()) {
            this.current = new File(p);
        }
    }

    // ------------------------------------------------------------ utilidades
    public static boolean isAudio(File f) {
        if (f == null || !f.isFile()) {
            return false;
        }
        String n = f.getName().toLowerCase(Locale.ROOT);
        for (String e : EXT) {
            if (n.endsWith(e)) {
                return true;
            }
        }
        return false;
    }

    public static File rootDir() {
        File d = new File(Synth.PATH_RECORDINGS);
        if (!d.exists()) {
            d.mkdirs();
        }
        return d;
    }

    /** Grabaciones de una carpeta, ordenadas por nombre (las del tipo Grabacion_fecha quedan en orden cronologico). */
    public static ArrayList<File> listAudio(File dir) {
        ArrayList<File> out = new ArrayList<File>();
        File[] fs = dir == null ? null : dir.listFiles();
        if (fs != null) {
            for (File f : fs) {
                if (isAudio(f) && !f.getName().startsWith(".")) {
                    out.add(f);
                }
            }
        }
        Collections.sort(out, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        return out;
    }

    public static String baseName(File f) {
        String n = f.getName();
        int i = n.lastIndexOf('.');
        return i > 0 ? n.substring(0, i) : n;
    }

    public static String extOf(File f) {
        String n = f.getName();
        int i = n.lastIndexOf('.');
        return i > 0 ? n.substring(i) : "";
    }

    public static String fmtTime(long ms) {
        long s = Math.max(0, ms / 1000);
        return (s / 60) + ":" + (s % 60 < 10 ? "0" : "") + (s % 60);
    }

    // ------------------------------------------------------------ escuchas
    public synchronized void addListener(Listener l) {
        if (!this.listeners.contains(l)) {
            this.listeners.add(l);
        }
    }

    public synchronized void removeListener(Listener l) {
        this.listeners.remove(l);
    }

    private void fire() {
        ArrayList<Listener> copy;
        synchronized (this) {
            copy = new ArrayList<Listener>(this.listeners);
        }
        for (Listener l : copy) {
            l.onChanged();
        }
    }

    // ------------------------------------------------------------ estado
    public File getCurrent() {
        return this.current;
    }

    public boolean isPlaying() {
        return this.playing;
    }

    public int getLevel() {
        return this.level;
    }

    public int getPosition() {
        try {
            return this.mp != null && this.prepared ? this.mp.getCurrentPosition() : 0;
        } catch (RuntimeException e) {
            return 0;
        }
    }

    public int getDuration() {
        try {
            return this.mp != null && this.prepared ? this.mp.getDuration() : 0;
        } catch (RuntimeException e) {
            return 0;
        }
    }

    public void seekTo(int ms) {
        try {
            if (this.mp != null && this.prepared) {
                this.mp.seekTo(ms);
            }
        } catch (RuntimeException ignored) {
        }
    }

    /** Carpeta donde se busca el anterior/siguiente: la de la grabacion elegida o la raiz. */
    private File folder() {
        if (this.current != null && this.current.getParentFile() != null) {
            return this.current.getParentFile();
        }
        return rootDir();
    }

    public int countInFolder() {
        return listAudio(folder()).size();
    }

    // ------------------------------------------------------------ control
    /** Deja elegida una grabacion (aparece su nombre en el panel) sin reproducirla. */
    public void select(File f) {
        stopInternal();
        this.current = f;
        saveCurrent();
        fire();
    }

    public void play(File f) {
        if (f == null || !f.isFile()) {
            return;
        }
        stopInternal();
        this.current = f;
        saveCurrent();
        start();
    }

    /** Play / pausa. Sin grabacion elegida empieza por la primera de la biblioteca. Devuelve false si no hay grabaciones. */
    public boolean toggle() {
        if (this.current == null || !this.current.isFile()) {
            ArrayList<File> l = listAudio(rootDir());
            if (l.isEmpty()) {
                return false;
            }
            this.current = l.get(0);
            saveCurrent();
        }
        if (this.playing) {
            try {
                if (this.mp != null) {
                    this.mp.pause();
                }
            } catch (RuntimeException ignored) {
            }
            this.playing = false;
            fire();
            return true;
        }
        if (this.mp != null && !this.prepared) {
            return true; // todavia preparando el archivo
        }
        if (this.mp != null && this.prepared) {
            try {
                this.mp.start();
                this.playing = true;
                fire();
                return true;
            } catch (RuntimeException ignored) {
                stopInternal();
            }
        }
        start();
        return true;
    }

    public boolean next() {
        return step(1);
    }

    public boolean previous() {
        return step(-1);
    }

    private boolean step(int d) {
        ArrayList<File> l = listAudio(folder());
        if (l.isEmpty()) {
            return false;
        }
        int idx = -1;
        for (int i = 0; i < l.size(); i++) {
            if (this.current != null && l.get(i).equals(this.current)) {
                idx = i;
            }
        }
        int ni;
        if (idx < 0) {
            ni = d > 0 ? 0 : l.size() - 1;
        } else {
            ni = (idx + d + l.size()) % l.size();
        }
        boolean wasPlaying = this.playing;
        stopInternal();
        this.current = l.get(ni);
        saveCurrent();
        if (wasPlaying) {
            start();
        } else {
            fire();
        }
        return true;
    }

    public void stop() {
        stopInternal();
        fire();
    }

    /** Se llama antes de borrar o mover una grabacion para soltar el archivo. */
    public void release(File f) {
        if (this.current != null && f != null && this.current.getAbsolutePath().startsWith(f.getAbsolutePath())) {
            stopInternal();
            this.current = null;
            saveCurrent();
            fire();
        }
    }

    /** Tras renombrar o mover: la grabacion elegida sigue siendo la misma, con otra ruta. */
    public void replaced(File from, File to) {
        if (this.current != null && from != null && this.current.equals(from)) {
            boolean wasPlaying = this.playing;
            int pos = getPosition();
            stopInternal();
            this.current = to;
            saveCurrent();
            if (wasPlaying) {
                start();
                seekTo(pos);
            } else {
                fire();
            }
        }
    }

    public void setLevel(int l) {
        this.level = Math.max(0, Math.min(VOL_MAX, l));
        PreferenceManager.getDefaultSharedPreferences(this.app).edit().putInt(PREF_VOLUME, this.level).apply();
        applyVolume();
        fire();
    }

    public void volumeUp() {
        setLevel(this.level + 1);
    }

    public void volumeDown() {
        setLevel(this.level - 1);
    }

    // ------------------------------------------------------------ interno
    private void saveCurrent() {
        PreferenceManager.getDefaultSharedPreferences(this.app).edit()
                .putString(PREF_CURRENT, this.current != null ? this.current.getAbsolutePath() : "").apply();
    }

    private void applyVolume() {
        if (this.mp != null) {
            float v = this.level / (float) VOL_MAX;
            try {
                this.mp.setVolume(v, v);
            } catch (RuntimeException ignored) {
            }
        }
    }

    private void start() {
        if (this.current == null) {
            return;
        }
        try {
            final MediaPlayer p = new MediaPlayer();
            p.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            p.setDataSource(this.current.getAbsolutePath());
            p.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer m) {
                    if (RecPlayer.this.mp == m) {
                        RecPlayer.this.playing = false;
                        try {
                            m.seekTo(0);
                        } catch (RuntimeException ignored) {
                        }
                        fire();
                    }
                }
            });
            p.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer m, int what, int extra) {
                    if (RecPlayer.this.mp == m) {
                        stopInternal();
                        fire();
                    }
                    return true;
                }
            });
            p.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer m) {
                    if (RecPlayer.this.mp != m) {
                        return;
                    }
                    RecPlayer.this.prepared = true;
                    applyVolume();
                    try {
                        m.start();
                        RecPlayer.this.playing = true;
                    } catch (RuntimeException e) {
                        RecPlayer.this.playing = false;
                    }
                    fire();
                }
            });
            this.mp = p;
            this.prepared = false;
            this.playing = false;
            p.prepareAsync();
            fire();
        } catch (Throwable t) {
            stopInternal();
            fire();
        }
    }

    private void stopInternal() {
        this.playing = false;
        this.prepared = false;
        if (this.mp != null) {
            try {
                this.mp.setOnCompletionListener(null);
                this.mp.setOnPreparedListener(null);
                this.mp.setOnErrorListener(null);
                this.mp.release();
            } catch (RuntimeException ignored) {
            }
            this.mp = null;
        }
    }
}
