package net.duceng.xmidi;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import net.duceng.xmidi.ui.Fx;
import net.duceng.xsynth.SoundStudio;
import net.duceng.xsynth.Synth;
import net.duceng.xsynth.XSynth;
import net.sourceforge.lame.mp3.Lame;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes4.dex */
public class ExtraTools {
    public static final String K_ANIM = "x_anim";
    public static final String K_BRIGHT = "x_bright";
    public static final String K_COUNTIN = "x_countin";
    private static final String K_FAVS = "x_favs";
    public static final String K_FLASH = "x_flash";
    public static final String K_HAPTIC = "x_haptic";
    public static final String K_KEEPON = "x_keepon";
    private static final String K_RECENTS = "x_recents";
    public static final String K_TEMPOLOCK = "x_tempolock";
    public static final String K_VOLKEYS = "x_volkeys";
    private final Activity act;
    private LinearLayout box;
    private AlertDialog dialog;
    private final Host host;
    private final SharedPreferences pref;
    private final Synth synth;
    private final ArrayList<Long> taps = new ArrayList<>();
    private static final Handler H = new Handler();
    private static Runnable sleepTask = null;
    private static final long SESSION_START = System.currentTimeMillis();
    private static Runnable rampTask = null;

    public interface Host {
        void applyScreen();

        File currentStyle();

        int getAutoVariation();

        int getBpm();

        int getStyleVol();

        void loadStyle(File file);

        void muteChanged(int i);

        void panic();

        void randomSection();

        void resetTempo();

        void restoreNow();

        void saveNow();

        void setAutoVariation(int i);

        void setBpm(int i);

        void setStyleVol(int i);

        void stopAll();

        String styleInfo();

        void transpose(int i);
    }

    public static void cancelTimers() {
        if (sleepTask != null) {
            H.removeCallbacks(sleepTask);
            sleepTask = null;
        }
        if (rampTask != null) {
            H.removeCallbacks(rampTask);
            rampTask = null;
        }
    }

    public ExtraTools(Activity act, Synth synth, Host host) {
        this.act = act;
        this.synth = synth;
        this.host = host;
        this.pref = PreferenceManager.getDefaultSharedPreferences(act);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static ArrayList<String> readList(SharedPreferences p, String key) {
        ArrayList<String> out = new ArrayList<>();
        try {
            JSONArray ja = new JSONArray(p.getString(key, "[]"));
            for (int i = 0; i < ja.length(); i++) {
                out.add(ja.getString(i));
            }
        } catch (Exception e) {
        }
        return out;
    }

    private static void writeList(SharedPreferences p, String key, ArrayList<String> l) {
        p.edit().putString(key, new JSONArray((Collection) l).toString()).apply();
    }

    public static void pushRecent(Context c, File f) {
        SharedPreferences p = PreferenceManager.getDefaultSharedPreferences(c);
        ArrayList<String> l = readList(p, K_RECENTS);
        l.remove(f.getAbsolutePath());
        l.add(0, f.getAbsolutePath());
        while (l.size() > 15) {
            l.remove(l.size() - 1);
        }
        writeList(p, K_RECENTS, l);
    }

    public void show() {
        StringBuilder sbAppend;
        String str;
        float d = this.act.getResources().getDisplayMetrics().density;
        ScrollView sv = new ScrollView(this.act);
        sv.setBackgroundColor(-15591910);
        this.box = new LinearLayout(this.act);
        char c = 1;
        this.box.setOrientation(1);
        int pad = (int) (14.0f * d);
        this.box.setPadding(pad, pad, pad, pad);
        sv.addView(this.box);
        TextView intro = text("Menú FUNC: aquí están las funciones avanzadas del teclado (tempo, mezcla, ambiente, estilos y registros). Los botones más usados también están en la barra de abajo de la pantalla.");
        intro.setTextColor(-6645094);
        this.box.addView(intro);
        this.box.addView(text("Sesión: " + ((System.currentTimeMillis() - SESSION_START) / 60000) + " min tocando"));
        header("Tempo");
        final TextView bpmLabel = text("");
        updateBpm(bpmLabel);
        char c2 = 0;
        row(button("Tap tempo", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.1
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.tap();
                ExtraTools.this.updateBpm(bpmLabel);
            }
        }), button("-5", delta(-5, bpmLabel)), button("-1", delta(-1, bpmLabel)), button("+1", delta(1, bpmLabel)), button("+5", delta(5, bpmLabel)));
        this.box.addView(bpmLabel);
        row(button("Tempo del estilo", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.2
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.host.resetTempo();
                ExtraTools.this.updateBpm(bpmLabel);
            }
        }));
        toggle("Bloquear tempo al cambiar de estilo", K_TEMPOLOCK, false);
        row(button("Tempos por género", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.3
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.genreTempo(bpmLabel);
            }
        }), button("Acelerar +20", ramp(20, bpmLabel)), button("Frenar -20", ramp(-20, bpmLabel)));
        header("Tonalidad");
        row(button("Transponer -1", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.4
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.host.transpose(-1);
            }
        }), button("Transponer +1", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.5
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.host.transpose(1);
            }
        }));
        header("Mezcla general");
        int g = this.pref.getInt(Settings.SYNTH_GAIN, 3);
        slider("Volumen general", 10, g, new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.ExtraTools.6
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar b, int p, boolean u) {
                if (u) {
                    ExtraTools.this.synth.setGain(p / 10.0f);
                    ExtraTools.this.pref.edit().putInt(Settings.SYNTH_GAIN, p).apply();
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar b) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar b) {
            }
        });
        slider("Volumen del estilo", 127, this.host.getStyleVol(), new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.ExtraTools.7
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar b, int p, boolean u) {
                if (u) {
                    ExtraTools.this.host.setStyleVol(p);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar b) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar b) {
            }
        });
        slider("Reverb general", 127, Math.max(0, this.synth.getReverb(0)), new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.ExtraTools.8
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar b, int p, boolean u) {
                if (u) {
                    for (int c3 = 0; c3 < 16; c3++) {
                        ExtraTools.this.synth.setReverb(c3, p);
                    }
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar b) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar b) {
            }
        });
        slider("Chorus general", 127, Math.max(0, this.synth.getChorus(0)), new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.ExtraTools.9
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar b, int p, boolean u) {
                if (u) {
                    for (int c3 = 0; c3 < 16; c3++) {
                        ExtraTools.this.synth.setChorus(c3, p);
                    }
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar b) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar b) {
            }
        });
        header("Ecualizador y compresor");
        toggleSs("Adaptar automáticamente a cada ritmo", SoundStudio.K_ADAPT, true);
        if (SoundStudio.eqAvailable()) {
            toggleSs("Ecualizador activado", SoundStudio.K_EQ_ON, true);
            row(button("Yamaha", ssPreset(0)), button("Plano", ssPreset(1)), button("Graves+", ssPreset(2)), button("Brillante", ssPreset(3)));
            int[] rg = SoundStudio.rangeDb();
            int b = 0;
            while (b < SoundStudio.bandCount()) {
                final int band = b;
                int hz = SoundStudio.bandHz(b);
                if (hz >= 1000) {
                    sbAppend = new StringBuilder().append(hz / Lame.R3MIX);
                    str = " kHz";
                } else {
                    sbAppend = new StringBuilder().append(hz);
                    str = " Hz";
                }
                String lab = sbAppend.append(str).toString();
                final int lo = rg[c2];
                slider(lab, rg[c] - rg[c2], SoundStudio.bandDb(this.act, b) - lo, new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.ExtraTools.10
                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onProgressChanged(SeekBar sb, int p, boolean u) {
                        if (u) {
                            SoundStudio.setBandDb(ExtraTools.this.act, band, lo + p);
                        }
                    }

                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onStartTrackingTouch(SeekBar sb) {
                    }

                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onStopTrackingTouch(SeekBar sb) {
                    }
                });
                b++;
                c2 = 0;
                c = 1;
            }
        } else {
            this.box.addView(text("El ecualizador general no está disponible en este teléfono."));
        }
        slider("Compresor (0 = apagado)", 100, this.pref.getInt(SoundStudio.K_COMP, 45), new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.ExtraTools.11
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar sb, int p, boolean u) {
                if (u) {
                    ExtraTools.this.pref.edit().putInt(SoundStudio.K_COMP, p).apply();
                    ExtraTools.this.synth.setCompressor(p / 100.0f);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar sb) {
            }
        });
        if (SoundStudio.limiterAvailable()) {
            toggleSs("Limitador / ganancia", SoundStudio.K_LIMIT, true);
            slider("Ganancia del limitador (dB)", 12, this.pref.getInt(SoundStudio.K_LIMIT_DB, 5), new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.ExtraTools.12
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar sb, int p, boolean u) {
                    if (u) {
                        ExtraTools.this.pref.edit().putInt(SoundStudio.K_LIMIT_DB, p).apply();
                        SoundStudio.applyLimiter(ExtraTools.this.act);
                    }
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar sb) {
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar sb) {
                }
            });
        }
        header("Canales del estilo (como el CHANNEL ON/OFF Yamaha)");
        channel("Bateria", 8, 9);
        channel("Bajo", 10);
        channel("Acordes", 11, 12);
        channel("Pad", 13);
        channel("Frases", 14, 15);
        row(button("PANICO (silenciar todo)", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.13
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.host.panic();
            }
        }));
        header("Mezcla rápida");
        row(button("Solo batería", mix(true, false, false)), button("Batería+bajo", mix(true, true, false)));
        row(button("Sin batería", mix(false, true, true)), button("Todo activo", mix(true, true, true)));
        header("Ambiente (reverb)");
        row(button("Seco", room(0.1d, 0.9d, 10.0d, 0.05d)), button("Sala", room(0.4d, 0.5d, 40.0d, 0.4d)));
        row(button("Salón", room(0.75d, 0.35d, 70.0d, 0.7d)), button("Estadio", room(1.05d, 0.15d, 100.0d, 1.0d)));
        header("Interpretacion");
        row(button("Sección aleatoria", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.14
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.host.randomSection();
            }
        }), button("Auto-variación", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.15
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.autoVariation();
            }
        }));
        toggle("Cuenta previa de 4 tiempos al dar play", K_COUNTIN, false);
        toggle("Teclas de volumen cambian el tempo", K_VOLKEYS, false);
        toggle("Vibracion al tocar los pads", K_HAPTIC, false);
        toggle("Animacion al pulsar los pads", K_ANIM, true);
        toggle("Destello en el tiempo 1", K_FLASH, false);
        row(button("Temporizador de apagado", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.16
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.sleepTimer();
            }
        }));
        header("Pantalla");
        toggle("Mantener pantalla encendida", K_KEEPON, false);
        slider("Brillo (0 = automatico)", 100, this.pref.getInt(K_BRIGHT, 0), new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.ExtraTools.17
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar b2, int p, boolean u) {
                if (u) {
                    ExtraTools.this.pref.edit().putInt(ExtraTools.K_BRIGHT, p).apply();
                    ExtraTools.this.host.applyScreen();
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar b2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar b2) {
            }
        });
        header("Biblioteca de estilos");
        row(button("Recientes", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.18
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.pickStyle("Estilos recientes", ExtraTools.readList(ExtraTools.this.pref, ExtraTools.K_RECENTS));
            }
        }), button("Favoritos", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.19
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.pickStyle("Estilos favoritos", ExtraTools.readList(ExtraTools.this.pref, ExtraTools.K_FAVS));
            }
        }), button("★ Favorito", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.20
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.toggleFav();
            }
        }));
        row(button("Info del estilo", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.21
            @Override // java.lang.Runnable
            public void run() {
                new AlertDialog.Builder(ExtraTools.this.act).setTitle("Estilo").setMessage(ExtraTools.this.host.styleInfo()).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
            }
        }));
        row(button("Buscar estilo", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.22
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.searchStyle();
            }
        }), button("◀ Anterior", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.23
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.stepStyle(-1);
            }
        }), button("Siguiente ▶", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.24
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.stepStyle(1);
            }
        }), button("Aleatorio", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.25
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.stepStyle(0);
            }
        }));
        header("Registros (memoria de registro)");
        LinearLayout saveRow = new LinearLayout(this.act);
        LinearLayout loadRow = new LinearLayout(this.act);
        for (int i = 1; i <= 8; i++) {
            final int n = i;
            saveRow.addView(small("G" + i, new Runnable() { // from class: net.duceng.xmidi.ExtraTools.26
                @Override // java.lang.Runnable
                public void run() {
                    ExtraTools.this.saveReg(n);
                }
            }));
            loadRow.addView(small((hasReg(i) ? new StringBuilder().append("R").append(i).append("●") : new StringBuilder().append("R").append(i)).toString(), new Runnable() { // from class: net.duceng.xmidi.ExtraTools.27
                @Override // java.lang.Runnable
                public void run() {
                    ExtraTools.this.loadReg(n);
                }
            }));
        }
        this.box.addView(text("Guardar (G) / Recuperar (R)"));
        this.box.addView(saveRow);
        this.box.addView(loadRow);
        row(button("Copia de registros", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.28
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.backupRegs();
            }
        }), button("Restaurar copia", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.29
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.restoreRegs();
            }
        }));
        header("Mantenimiento");
        row(button("Restablecer extras", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.30
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.pref.edit().remove(ExtraTools.K_HAPTIC).remove(ExtraTools.K_ANIM).remove(ExtraTools.K_COUNTIN).remove(ExtraTools.K_VOLKEYS).remove(ExtraTools.K_KEEPON).remove(ExtraTools.K_BRIGHT).remove(ExtraTools.K_FLASH).remove(ExtraTools.K_TEMPOLOCK).apply();
                ExtraTools.this.host.applyScreen();
                ExtraTools.this.toast("Extras restablecidos");
                ExtraTools.this.dialog.dismiss();
            }
        }), button("Borrar listas", new Runnable() { // from class: net.duceng.xmidi.ExtraTools.31
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.pref.edit().remove(ExtraTools.K_RECENTS).remove(ExtraTools.K_FAVS).apply();
                ExtraTools.this.toast("Listas borradas");
            }
        }));
        this.dialog = new AlertDialog.Builder(this.act).setTitle("★ Extras").setView(sv).setPositiveButton("Cerrar", (DialogInterface.OnClickListener) null).create();
        this.dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void tap() {
        long now = System.currentTimeMillis();
        if (!this.taps.isEmpty() && now - this.taps.get(this.taps.size() - 1).longValue() > 2000) {
            this.taps.clear();
        }
        this.taps.add(Long.valueOf(now));
        while (this.taps.size() > 5) {
            this.taps.remove(0);
        }
        if (this.taps.size() >= 2) {
            long span = this.taps.get(this.taps.size() - 1).longValue() - this.taps.get(0).longValue();
            double avg = span / ((double) (this.taps.size() - 1));
            this.host.setBpm((int) Math.round(60000.0d / avg));
        }
    }

    private Runnable delta(final int dlt, final TextView label) {
        return new Runnable() { // from class: net.duceng.xmidi.ExtraTools.32
            @Override // java.lang.Runnable
            public void run() {
                ExtraTools.this.host.setBpm(ExtraTools.this.host.getBpm() + dlt);
                ExtraTools.this.updateBpm(label);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBpm(TextView l) {
        l.setText("Tempo: " + this.host.getBpm() + " BPM");
    }

    private void channel(String label, final int... chans) {
        CheckBox cb = new CheckBox(this.act);
        cb.setText(label);
        cb.setTextColor(-1);
        cb.setChecked(!this.synth.isMute(chans[0]));
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: net.duceng.xmidi.ExtraTools.33
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b, boolean on) {
                for (int c : chans) {
                    ExtraTools.this.synth.setMute(c, !on);
                    ExtraTools.this.host.muteChanged(c);
                }
            }
        });
        this.box.addView(cb);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sleepTimer() {
        String[] names = {"Apagado", "15 minutos", "30 minutos", "60 minutos", "90 minutos"};
        final int[] mins = {0, 15, 30, 60, 90};
        new AlertDialog.Builder(this.act).setTitle("Detener el ritmo en...").setItems(names, new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ExtraTools.34
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                if (ExtraTools.sleepTask != null) {
                    ExtraTools.H.removeCallbacks(ExtraTools.sleepTask);
                    Runnable unused = ExtraTools.sleepTask = null;
                }
                if (mins[w] > 0) {
                    Runnable unused2 = ExtraTools.sleepTask = new Runnable() { // from class: net.duceng.xmidi.ExtraTools.34.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ExtraTools.this.host.stopAll();
                        }
                    };
                    ExtraTools.H.postDelayed(ExtraTools.sleepTask, ((long) mins[w]) * 60000);
                    ExtraTools.this.toast("El ritmo se detendra en " + mins[w] + " min");
                    return;
                }
                ExtraTools.this.toast("Temporizador desactivado");
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pickStyle(String title, ArrayList<String> paths) {
        final ArrayList<File> files = new ArrayList<>();
        ArrayList<String> names = new ArrayList<>();
        for (String p : paths) {
            File f = new File(p);
            if (f.exists()) {
                files.add(f);
                names.add(f.getName());
            }
        }
        if (files.isEmpty()) {
            toast("No hay estilos en la lista");
        } else {
            new AlertDialog.Builder(this.act).setTitle(title).setItems((CharSequence[]) names.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ExtraTools.35
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    ExtraTools.this.host.loadStyle((File) files.get(w));
                    if (ExtraTools.this.dialog != null) {
                        ExtraTools.this.dialog.dismiss();
                    }
                }
            }).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleFav() {
        File f = this.host.currentStyle();
        if (f == null) {
            toast("No hay estilo cargado");
            return;
        }
        ArrayList<String> l = readList(this.pref, K_FAVS);
        if (l.remove(f.getAbsolutePath())) {
            toast("Quitado de favoritos");
        } else {
            l.add(f.getAbsolutePath());
            toast("★ Agregado a favoritos");
        }
        writeList(this.pref, K_FAVS, l);
    }

    boolean hasReg(int n) {
        return this.pref.contains("xreg" + n + "|bpm");
    }

    void saveReg(int n) {
        this.host.saveNow();
        SharedPreferences.Editor ed = this.pref.edit();
        for (Map.Entry<String, ?> en : this.pref.getAll().entrySet()) {
            String k = en.getKey();
            Object v = en.getValue();
            if (k.startsWith("drums_")) {
                String nk = "xreg" + n + "|" + k;
                if (v instanceof String) {
                    ed.putString(nk, (String) v);
                } else if (v instanceof Integer) {
                    ed.putInt(nk, ((Integer) v).intValue());
                } else if (v instanceof Boolean) {
                    ed.putBoolean(nk, ((Boolean) v).booleanValue());
                } else if (v instanceof Float) {
                    ed.putFloat(nk, ((Float) v).floatValue());
                } else if (v instanceof Long) {
                    ed.putLong(nk, ((Long) v).longValue());
                }
            }
        }
        ed.putInt("xreg" + n + "|bpm", this.host.getBpm());
        ed.apply();
        toast("Se guardó el registro " + n);
    }

    void loadReg(int n) {
        if (!hasReg(n)) {
            toast("No hay nada registrado");
            return;
        }
        String prefix = "xreg" + n + "|";
        SharedPreferences.Editor ed = this.pref.edit();
        String style = null;
        for (Map.Entry<String, ?> en : this.pref.getAll().entrySet()) {
            String k = en.getKey();
            Object v = en.getValue();
            if (k.startsWith(prefix) && !k.equals(prefix + "bpm")) {
                String nk = k.substring(prefix.length());
                if (nk.equals("drums_sty_path") && (v instanceof String)) {
                    style = (String) v;
                }
                if (v instanceof String) {
                    ed.putString(nk, (String) v);
                } else if (v instanceof Integer) {
                    ed.putInt(nk, ((Integer) v).intValue());
                } else if (v instanceof Boolean) {
                    ed.putBoolean(nk, ((Boolean) v).booleanValue());
                } else if (v instanceof Float) {
                    ed.putFloat(nk, ((Float) v).floatValue());
                } else if (v instanceof Long) {
                    ed.putLong(nk, ((Long) v).longValue());
                }
            }
        }
        ed.commit();
        File cur = this.host.currentStyle();
        if (style != null && new File(style).exists() && (cur == null || !cur.getAbsolutePath().equals(style))) {
            this.host.loadStyle(new File(style));
        }
        this.host.restoreNow();
        this.host.setBpm(this.pref.getInt(prefix + "bpm", this.host.getBpm()));
        toast("Registro " + n + " recuperado");
        if (this.dialog != null) {
            this.dialog.dismiss();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void genreTempo(final TextView label) {
        String[] names = {"Balada lenta 65", "Bolero 80", "Pop 100", "Cumbia 95", "Reggaeton 92", "Rock 120", "Disco 125", "Salsa 180", "Vals 150"};
        final int[] bpms = {65, 80, 100, 95, 92, 120, 125, 180, 150};
        new AlertDialog.Builder(this.act).setTitle("Tempo por género").setItems(names, new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ExtraTools.36
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                ExtraTools.this.host.setBpm(bpms[w]);
                ExtraTools.this.updateBpm(label);
            }
        }).show();
    }

    private Runnable ramp(final int total, final TextView label) {
        return new Runnable() { // from class: net.duceng.xmidi.ExtraTools.37
            @Override // java.lang.Runnable
            public void run() {
                if (ExtraTools.rampTask != null) {
                    ExtraTools.H.removeCallbacks(ExtraTools.rampTask);
                }
                final int target = Math.max(40, Math.min(240, ExtraTools.this.host.getBpm() + total));
                final int step = total > 0 ? 1 : -1;
                Runnable unused = ExtraTools.rampTask = new Runnable() { // from class: net.duceng.xmidi.ExtraTools.37.1
                    @Override // java.lang.Runnable
                    public void run() {
                        int cur = ExtraTools.this.host.getBpm();
                        if (cur == target) {
                            Runnable unused2 = ExtraTools.rampTask = null;
                            return;
                        }
                        ExtraTools.this.host.setBpm(step + cur);
                        ExtraTools.this.updateBpm(label);
                        ExtraTools.H.postDelayed(this, 350L);
                    }
                };
                ExtraTools.H.post(ExtraTools.rampTask);
                ExtraTools.this.toast(total > 0 ? "Acelerando..." : "Frenando...");
            }
        };
    }

    private Runnable mix(final boolean drums, final boolean bass, final boolean harmony) {
        return new Runnable() { // from class: net.duceng.xmidi.ExtraTools.38
            @Override // java.lang.Runnable
            public void run() {
                int[] dr = {8, 9};
                int[] ba = {10};
                int[] ha = {11, 12, 13, 14, 15};
                for (int c : dr) {
                    ExtraTools.this.synth.setMute(c, !drums);
                    ExtraTools.this.host.muteChanged(c);
                }
                for (int c2 : ba) {
                    ExtraTools.this.synth.setMute(c2, !bass);
                    ExtraTools.this.host.muteChanged(c2);
                }
                for (int c3 : ha) {
                    ExtraTools.this.synth.setMute(c3, !harmony);
                    ExtraTools.this.host.muteChanged(c3);
                }
                ExtraTools.this.toast("Mezcla aplicada");
                if (ExtraTools.this.dialog != null) {
                    ExtraTools.this.dialog.dismiss();
                }
            }
        };
    }

    private Runnable room(final double size, final double damp, final double width, final double level) {
        return new Runnable() { // from class: net.duceng.xmidi.ExtraTools.39
            @Override // java.lang.Runnable
            public void run() {
                try {
                    XSynth.midiPlayerReverbOn(1);
                    XSynth.midiPlayerReverb(size, damp, width, level);
                    ExtraTools.this.toast("Ambiente aplicado");
                } catch (Throwable th) {
                    ExtraTools.this.toast("No disponible en este motor");
                }
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void autoVariation() {
        final String[] names = {"Apagada", "Cada 2 compases", "Cada 4 compases", "Cada 8 compases", "Cada 16 compases"};
        final int[] bars = {0, 2, 4, 8, 16};
        new AlertDialog.Builder(this.act).setTitle("Cambiar de MAIN automáticamente").setItems(names, new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ExtraTools.40
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                ExtraTools.this.host.setAutoVariation(bars[w]);
                ExtraTools.this.toast(bars[w] == 0 ? "Auto-variación apagada" : "Auto-variación: " + names[w].toLowerCase());
            }
        }).show();
    }

    private static void collect(File dir, ArrayList<File> out, int depth) {
        File[] fs = dir.listFiles();
        if (fs == null || depth > 4) {
            return;
        }
        for (File f : fs) {
            if (f.isDirectory()) {
                collect(f, out, depth + 1);
            } else if (f.getName().toLowerCase().endsWith(".sty")) {
                out.add(f);
            }
        }
    }

    private ArrayList<File> allStyles() {
        ArrayList<File> out = new ArrayList<>();
        collect(new File(Synth.PATH_STY), out, 0);
        Collections.sort(out, new Comparator<File>() { // from class: net.duceng.xmidi.ExtraTools.41
            @Override // java.util.Comparator
            public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        return out;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void searchStyle() {
        final ArrayList<File> all = allStyles();
        if (all.isEmpty()) {
            toast("No hay estilos en la carpeta");
            return;
        }
        final EditText et = new EditText(this.act);
        et.setHint("Parte del nombre...");
        new AlertDialog.Builder(this.act).setTitle("Buscar estilo").setView(et).setPositiveButton("Buscar", new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ExtraTools.42
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                String q = et.getText().toString().trim().toLowerCase();
                ArrayList<String> hits = new ArrayList<>();
                for (File f : all) {
                    if (f.getName().toLowerCase().contains(q)) {
                        hits.add(f.getAbsolutePath());
                    }
                    if (hits.size() >= 60) {
                        break;
                    }
                }
                ExtraTools.this.pickStyle("Resultados (" + hits.size() + ")", hits);
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stepStyle(int dir) {
        int next;
        ArrayList<File> all = allStyles();
        if (all.isEmpty()) {
            toast("No hay estilos en la carpeta");
            return;
        }
        File cur = this.host.currentStyle();
        int idx = -1;
        for (int i = 0; i < all.size(); i++) {
            if (cur != null && all.get(i).getAbsolutePath().equals(cur.getAbsolutePath())) {
                idx = i;
            }
        }
        if (dir == 0) {
            next = (int) (Math.random() * ((double) all.size()));
        } else {
            next = ((idx < 0 ? 0 : idx + dir) + all.size()) % all.size();
        }
        this.host.loadStyle(all.get(next));
        toast(all.get(next).getName());
    }

    private File backupFile() {
        return new File(Synth.PATH_ROOT, "registros.json");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void backupRegs() {
        try {
            JSONObject root = new JSONObject();
            for (Map.Entry<String, ?> en : this.pref.getAll().entrySet()) {
                if (en.getKey().startsWith("xreg")) {
                    Object v = en.getValue();
                    JSONArray a = new JSONArray();
                    if (v instanceof Integer) {
                        a.put("i").put(((Integer) v).intValue());
                        root.put(en.getKey(), a);
                    } else if (v instanceof Boolean) {
                        a.put("b").put(((Boolean) v).booleanValue());
                        root.put(en.getKey(), a);
                    } else if (v instanceof String) {
                        a.put("s").put((String) v);
                        root.put(en.getKey(), a);
                    }
                }
            }
            FileOutputStream os = new FileOutputStream(backupFile());
            os.write(root.toString().getBytes("UTF-8"));
            os.close();
            toast("Copia guardada en registros.json");
        } catch (Exception e) {
            toast("No se pudo guardar la copia");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreRegs() {
        int n;
        try {
            File f = backupFile();
            if (!f.exists()) {
                toast("No hay copia (registros.json)");
                return;
            }
            FileInputStream in = new FileInputStream(f);
            byte[] buf = new byte[(int) f.length()];
            int off = 0;
            while (off < buf.length && (n = in.read(buf, off, buf.length - off)) > 0) {
                off += n;
            }
            in.close();
            JSONObject root = new JSONObject(new String(buf, "UTF-8"));
            SharedPreferences.Editor ed = this.pref.edit();
            Iterator<String> it = root.keys();
            while (it.hasNext()) {
                String k = it.next();
                JSONArray a = root.getJSONArray(k);
                String t = a.getString(0);
                if ("i".equals(t)) {
                    ed.putInt(k, a.getInt(1));
                } else if ("b".equals(t)) {
                    ed.putBoolean(k, a.getBoolean(1));
                } else {
                    ed.putString(k, a.getString(1));
                }
            }
            ed.commit();
            toast("Registros restaurados");
            if (this.dialog != null) {
                this.dialog.dismiss();
            }
        } catch (Exception e) {
            toast("No se pudo restaurar la copia");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toast(String s) {
        Toast.makeText(this.act, s, 0).show();
    }

    private TextView text(String s) {
        TextView t = new TextView(this.act);
        t.setText(s);
        t.setTextColor(-3355444);
        t.setTextSize(14.0f);
        t.setPadding(0, 6, 0, 6);
        return t;
    }

    private void header(String s) {
        TextView t = new TextView(this.act);
        t.setText(s.toUpperCase());
        t.setTextColor(Fx.GOLD);
        t.setTextSize(13.0f);
        t.setPadding(0, (int) (this.act.getResources().getDisplayMetrics().density * 14.0f), 0, 4);
        this.box.addView(t);
    }

    private Button button(String s, final Runnable r) {
        Button b = new Button(this.act);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.ExtraTools.43
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                r.run();
            }
        });
        return b;
    }

    private Button small(String s, Runnable r) {
        Button b = button(s, r);
        b.setTextSize(11.0f);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(2, 0, 2, 0);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        return b;
    }

    private void row(View... views) {
        LinearLayout l = new LinearLayout(this.act);
        l.setGravity(16);
        for (View v : views) {
            l.addView(v, new LinearLayout.LayoutParams(0, -2, 1.0f));
        }
        this.box.addView(l);
    }

    private Runnable ssPreset(final int which) {
        return new Runnable() { // from class: net.duceng.xmidi.ExtraTools.44
            @Override // java.lang.Runnable
            public void run() {
                SoundStudio.preset(ExtraTools.this.act, which);
                ExtraTools.this.toast("Ecualizador aplicado");
                if (ExtraTools.this.dialog != null) {
                    ExtraTools.this.dialog.dismiss();
                }
            }
        };
    }

    private void toggleSs(String label, final String key, boolean def) {
        CheckBox cb = new CheckBox(this.act);
        cb.setText(label);
        cb.setTextColor(-1);
        cb.setChecked(this.pref.getBoolean(key, def));
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: net.duceng.xmidi.ExtraTools.45
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b, boolean on) {
                ExtraTools.this.pref.edit().putBoolean(key, on).apply();
                SoundStudio.applyEq(ExtraTools.this.act);
                SoundStudio.applyLimiter(ExtraTools.this.act);
                SoundStudio.applyTone(ExtraTools.this.act, ExtraTools.this.synth, ExtraTools.this.pref.getBoolean(SoundStudio.K_ADAPT, true));
            }
        });
        this.box.addView(cb);
    }

    private void toggle(String label, final String key, boolean def) {
        CheckBox cb = new CheckBox(this.act);
        cb.setText(label);
        cb.setTextColor(-1);
        cb.setChecked(this.pref.getBoolean(key, def));
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: net.duceng.xmidi.ExtraTools.46
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b, boolean on) {
                ExtraTools.this.pref.edit().putBoolean(key, on).apply();
                ExtraTools.this.host.applyScreen();
            }
        });
        this.box.addView(cb);
    }

    private void slider(String label, int max, int progress, SeekBar.OnSeekBarChangeListener l) {
        this.box.addView(text(label));
        SeekBar sb = new SeekBar(this.act);
        sb.setMax(max);
        sb.setProgress(Math.max(0, Math.min(max, progress)));
        sb.setOnSeekBarChangeListener(l);
        this.box.addView(sb);
    }
}
