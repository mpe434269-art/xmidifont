package net.duceng.xmidi.stylecreator;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.duceng.xmidi.util.Chords;
import net.duceng.xsynth.Synth;

/**
 * Style Creator (Turno 1: base). Pantalla horizontal: arriba nombre, seccion, pestanas y Guardar; al centro las
 * 8 pistas; abajo transporte. Los demas turnos enchufan sus paneles con StyleCreatorPanels.
 */
public class StyleCreatorActivity extends Activity implements StyleCreatorPanels.Ctx {
    private static final int BG = 0xFF121212, PANEL = 0xFF1E1E1E, TEXT = 0xFFEEEEEE, DIM = 0xFF9A9A9A, ACCENT = 0xFFE53935;
    private static final int[] COLORS = {0xFFE53935, 0xFFFB8C00, 0xFFFDD835, 0xFF43A047, 0xFF00ACC1, 0xFF1E88E5, 0xFF8E24AA, 0xFFEC407A};
    private static final String PREF_STY = "drums_sty_path";
    private static boolean registered;

    private Synth synth;
    private StylePreview preview;
    private StyleProject project;
    private String styleName = "Estilo nuevo";
    private String section = "Main A";
    private int channel = StyleProject.FIRST_CH;
    private int tab = StyleCreatorPanels.TAB_TRACKS;
    private boolean dirty;
    private File savedFile;
    private final boolean[] mute = new boolean[16], solo = new boolean[16];
    private Handler handler;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Runnable restartPreview = new Runnable() { @Override public void run() { if (preview.isPlaying()) startPreview(); } };

    private LinearLayout content;
    private TextView lblName;
    private Button btnSection, btnPlay, btnUndo, btnRedo, btnTempo, btnChord;
    private final Button[] tabButtons = new Button[3];

    // ---------- registro de paneles de los demas turnos ----------
    private static synchronized void registerPanels() {
        if (registered) return;
        registered = true;
        StyleCreatorPanels.register(StyleCreatorPanels.TAB_EDIT, "Grabar y editar notas", new StyleCreatorPanels.Factory() {
            @Override public View create(final StyleCreatorPanels.Ctx c) {
                LinearLayout r = new LinearLayout(c.context());
                String[] names = {"\u25CF Grabar", "Piano roll", "Pasos", "Cuantizar"};
                for (int i = 0; i < names.length; i++) {
                    final int t = i;
                    Button b = new Button(c.context());
                    b.setText(names[i]);
                    b.setAllCaps(false);
                    b.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) { NoteEditor.show((Activity) c.context(), c, t); }
                    });
                    r.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
                }
                return r;
            }
        });
        StyleCreatorPanels.register(StyleCreatorPanels.TAB_EDIT, "Assembly (canales de otros ritmos)", AssemblyUi::panel);
        StyleCreatorPanels.register(StyleCreatorPanels.TAB_EDIT, "Channel Edit (Groove, Dynamics, Velocity)", Turn4Ui::channelEditPanel);
        StyleCreatorPanels.register(StyleCreatorPanels.TAB_EDIT, "SFF Edit (Source, NTR, NTT, RTR)", Turn4Ui::sffPanel);
        StyleCreatorPanels.register(StyleCreatorPanels.TAB_SETTINGS, "Drum Setup y One Touch Settings", Turn4Ui::settingsPanel);
    }

    // ---------- ciclo de vida ----------
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        registerPanels();
        net.duceng.midi.StySection.GUITAR_ALL_PURPOSE_FOLLOWS_CHORD = true;
        Synth.configurePaths(this);
        synth = Synth.getInstance();
        preview = new StylePreview(synth);
        handler = new Handler();
        project = StyleProject.createEmpty("Main A", 120, 4, 4, 4);
        buildUi();
        refreshAll();
    }

    @Override protected void onPause() {
        super.onPause();
        NoteEditor.pause();
        AssemblyUi.stop(synth);
        Turn4Ui.stop(synth);
        stopPreview();
    }

    @Override protected void onDestroy() {
        net.duceng.midi.StySection.GUITAR_ALL_PURPOSE_FOLLOWS_CHORD = false;
        NoteEditor.close();
        stopPreview();
        for (int c = 8; c < 16; c++) synth.setMute(c, false);
        io.shutdown();
        synth.freeInstance();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (!dirty) { super.onBackPressed(); return; }
        new AlertDialog.Builder(this).setTitle("Hay cambios sin guardar")
                .setMessage("El borrador se guarda solo y puedes recuperarlo desde Abrir.")
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { saveCurrent(true); }
                })
                .setNegativeButton("Salir", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { dirty = false; finish(); }
                })
                .setNeutralButton("Seguir", null).show();
    }

    // ---------- Ctx ----------
    @Override public StyleProject project() { return project; }
    @Override public String section() { return section; }
    @Override public int channel() { return channel; }
    @Override public Context context() { return this; }
    @Override public Synth synth() { return synth; }
    @Override public void stopPlayback() { stopPreview(); refreshAll(); }
    @Override public void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }

    @Override public void changed() {
        dirty = true;
        autosave();
        refreshAll();
        if (preview.isPlaying()) {
            handler.removeCallbacks(restartPreview);
            handler.postDelayed(restartPreview, 400);
        }
    }

    // ---------- utilidades de UI ----------
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private Button btn(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        b.setBackgroundColor(PANEL);
        b.setMinHeight(dp(48));
        b.setMinWidth(dp(48));
        b.setPadding(dp(8), 0, dp(8), 0);
        b.setOnClickListener(l);
        return b;
    }

    private TextView label(String t, int size, int color) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(size);
        v.setTextColor(color);
        return v;
    }

    private LinearLayout.LayoutParams lp(int w, int h, float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, weight);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        return p;
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(btn("\u2190", new View.OnClickListener() { @Override public void onClick(View v) { onBackPressed(); } }), lp(dp(52), dp(52), 0));
        lblName = label(styleName, 15, TEXT);
        lblName.setSingleLine(true);
        lblName.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { renameDialog(); } });
        top.addView(lblName, lp(0, dp(52), 1));
        btnSection = btn("Main A \u25BE", new View.OnClickListener() { @Override public void onClick(View v) { sectionDialog(); } });
        top.addView(btnSection, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(52), 0));
        String[] tabs = {"Pistas", "Editar", "Ajustes"};
        for (int i = 0; i < 3; i++) {
            final int t = i;
            tabButtons[i] = btn(tabs[i], new View.OnClickListener() { @Override public void onClick(View v) { tab = t; refreshAll(); } });
            top.addView(tabButtons[i], lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(52), 0));
        }
        top.addView(btn("Guardar", new View.OnClickListener() { @Override public void onClick(View v) { saveCurrent(false); } }), lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(52), 0));
        top.addView(btn("?", new View.OnClickListener() { @Override public void onClick(View v) { helpDialog(); } }), lp(dp(52), dp(52), 0));
        root.addView(top, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content, new FrameLayout.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.addView(btn("\u2302", new View.OnClickListener() { @Override public void onClick(View v) { onBackPressed(); } }), lp(dp(52), dp(52), 0));
        bottom.addView(btn("\u25CF", new View.OnClickListener() { @Override public void onClick(View v) { NoteEditor.show(StyleCreatorActivity.this, StyleCreatorActivity.this, NoteEditor.REC); } }), lp(dp(52), dp(52), 0));
        btnPlay = btn("\u25B6", new View.OnClickListener() { @Override public void onClick(View v) { togglePlay(); } });
        bottom.addView(btnPlay, lp(dp(64), dp(52), 0));
        btnUndo = btn("\u21B6", new View.OnClickListener() { @Override public void onClick(View v) { project.undo(); changed(); } });
        bottom.addView(btnUndo, lp(dp(52), dp(52), 0));
        btnRedo = btn("\u21B7", new View.OnClickListener() { @Override public void onClick(View v) { project.redo(); changed(); } });
        bottom.addView(btnRedo, lp(dp(52), dp(52), 0));
        bottom.addView(btn("Metr\u00F3nomo", new View.OnClickListener() { @Override public void onClick(View v) {
            preview.metronome = !preview.metronome;
            toast(preview.metronome ? "Metr\u00F3nomo activado" : "Metr\u00F3nomo apagado");
            if (preview.isPlaying()) startPreview();
        } }), lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(52), 0));
        btnTempo = btn("120", new View.OnClickListener() { @Override public void onClick(View v) { tempoDialog(); } });
        bottom.addView(btnTempo, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(52), 0));
        View sp = new View(this);
        bottom.addView(sp, lp(0, 1, 1));
        btnChord = btn("CM7", new View.OnClickListener() { @Override public void onClick(View v) { chordDialog(); } });
        bottom.addView(btnChord, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(52), 0));
        root.addView(bottom, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
    }

    // ---------- refresco ----------
    private void refreshAll() {
        lblName.setText(styleName + (dirty ? " *" : ""));
        btnSection.setText(section + " \u25BE");
        btnTempo.setText("\u2669=" + project.getTempo());
        btnChord.setText(preview.chord().name);
        btnUndo.setAlpha(project.canUndo() ? 1f : 0.35f);
        btnRedo.setAlpha(project.canRedo() ? 1f : 0.35f);
        btnPlay.setText(preview.isPlaying() ? "\u25A0" : "\u25B6");
        for (int i = 0; i < 3; i++) tabButtons[i].setBackgroundColor(i == tab ? ACCENT : PANEL);
        content.removeAllViews();
        if (tab == StyleCreatorPanels.TAB_TRACKS) buildTracks(); else buildPanels();
    }

    private void buildTracks() {
        if (!project.hasSection(section)) {
            List<String> names = project.sectionNames();
            section = names.isEmpty() ? "Main A" : names.get(0);
        }
        int len = project.getSectionBars(section);
        content.addView(label(section + " \u00B7 " + len + " compases \u00B7 " + project.getTimeSig()[0] + "/" + project.getTimeSig()[1], 13, DIM));
        final int barTicks = project.barTicks();
        for (int ch = StyleProject.FIRST_CH; ch <= StyleProject.LAST_CH; ch++) {
            final int c = ch;
            final int color = COLORS[ch - StyleProject.FIRST_CH];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBackgroundColor(c == channel ? 0xFF2A2A2A : PANEL);
            row.setPadding(0, dp(2), 0, dp(2));
            row.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { channel = c; refreshAll(); } });

            View bar = new View(this);
            bar.setBackgroundColor(color);
            row.addView(bar, lp(dp(8), ViewGroup.LayoutParams.MATCH_PARENT, 0));

            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            LinearLayout l1 = new LinearLayout(this);
            l1.setGravity(Gravity.CENTER_VERTICAL);
            StyleProject.ChannelSetup cs = project.getSetup(c);
            TextView nm = label(AssemblyUi.name(this, c), 13, TEXT);
            nm.setSingleLine(true);
            l1.addView(nm, lp(0, dp(40), 1));
            l1.addView(small("M", mute[c], new View.OnClickListener() { @Override public void onClick(View v) { mute[c] = !mute[c]; applyMutes(); refreshAll(); } }), lp(dp(44), dp(44), 0));
            l1.addView(small("S", solo[c], new View.OnClickListener() { @Override public void onClick(View v) { solo[c] = !solo[c]; applyMutes(); refreshAll(); } }), lp(dp(44), dp(44), 0));
            l1.addView(small("Fx", false, new View.OnClickListener() { @Override public void onClick(View v) { AssemblyUi.fx(StyleCreatorActivity.this, c); } }), lp(dp(44), dp(44), 0));
            l1.addView(small("\u22EE", false, new View.OnClickListener() { @Override public void onClick(View v) { channel = c; AssemblyUi.menu(StyleCreatorActivity.this, c); } }), lp(dp(44), dp(44), 0));
            left.addView(l1);
            TextView voice = label("Voz: " + AssemblyUi.voiceName(this, c) + "  \u25BE", 12, DIM);
            voice.setMinHeight(dp(36));
            voice.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { channel = c; AssemblyUi.voice(StyleCreatorActivity.this, c); } });
            voice.setSingleLine(true);
            left.addView(voice);
            LinearLayout l2 = new LinearLayout(this);
            l2.setGravity(Gravity.CENTER_VERTICAL);
            l2.addView(label("Vol", 11, DIM));
            l2.addView(slider(Assembly.value(project, section, c, 7, cs.volume), c, true), lp(0, dp(36), 2));
            l2.addView(label("Pan", 11, DIM));
            l2.addView(slider(Assembly.value(project, section, c, 10, cs.pan), c, false), lp(0, dp(36), 1));
            left.addView(l2);
            row.addView(left, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 3));

            NoteStrip strip = new NoteStrip(this, color, Assembly.notes(project, section, c), project.getSectionBars(section) * barTicks, barTicks);
            row.addView(strip, lp(0, dp(100), 5));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
            rp.setMargins(0, dp(3), 0, dp(3));
            content.addView(row, rp);
        }
    }

    private Button small(String t, boolean on, View.OnClickListener l) {
        Button b = btn(t, l);
        b.setMinWidth(dp(44));
        b.setMinHeight(dp(44));
        b.setBackgroundColor(on ? ACCENT : 0xFF333333);
        return b;
    }

    private SeekBar slider(int value, final int ch, final boolean isVolume) {
        SeekBar s = new SeekBar(this);
        s.setMax(127);
        s.setProgress(value);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                if (!fromUser) return;
                if (isVolume) synth.setVolume(ch, p); else synth.setPan(ch, p);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) {
                Assembly.mix(project, section, ch, isVolume ? 7 : 10, sb.getProgress());
                changed();
            }
        });
        return s;
    }

    private void applyMutes() {
        boolean any = false;
        for (int c = 8; c < 16; c++) if (solo[c]) any = true;
        for (int c = 8; c < 16; c++) synth.setMute(c, any ? !solo[c] : mute[c]);
    }

    private void buildPanels() {
        if (tab == StyleCreatorPanels.TAB_SETTINGS) {
            addCard("B\u00E1sico", buildBasic());
        }
        for (StyleCreatorPanels.Entry e : StyleCreatorPanels.entries(tab)) {
            if (e.factory != null) {
                addCard(e.title, e.factory.create(this));
            } else {
                addCard(e.title, label("Pr\u00F3ximamente" + (e.owner != null ? " (" + e.owner + ")" : ""), 14, DIM));
            }
        }
    }

    private void addCard(String title, View body) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(PANEL);
        card.setPadding(dp(10), dp(8), dp(10), dp(8));
        card.addView(label(title, 15, TEXT));
        card.addView(body);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        content.addView(card, p);
    }

    private View buildBasic() {
        LinearLayout g = new LinearLayout(this);
        g.setOrientation(LinearLayout.VERTICAL);
        LinearLayout r1 = new LinearLayout(this);
        r1.addView(btn("Nuevo estilo", new View.OnClickListener() { @Override public void onClick(View v) { newDialog(); } }), lp(0, dp(52), 1));
        r1.addView(btn("Abrir .STY", new View.OnClickListener() { @Override public void onClick(View v) { openDialog(); } }), lp(0, dp(52), 1));
        r1.addView(btn("Guardar como", new View.OnClickListener() { @Override public void onClick(View v) { saveCurrent(true); } }), lp(0, dp(52), 1));
        g.addView(r1);
        LinearLayout r2 = new LinearLayout(this);
        r2.addView(btn("Compases: " + project.getSectionBars(section), new View.OnClickListener() { @Override public void onClick(View v) { barsDialog(); } }), lp(0, dp(52), 1));
        r2.addView(btn("Comp\u00E1s: " + project.getTimeSig()[0] + "/" + project.getTimeSig()[1], new View.OnClickListener() { @Override public void onClick(View v) { timeSigDialog(); } }), lp(0, dp(52), 1));
        r2.addView(btn("Tempo: " + project.getTempo(), new View.OnClickListener() { @Override public void onClick(View v) { tempoDialog(); } }), lp(0, dp(52), 1));
        g.addView(r2);
        LinearLayout r3 = new LinearLayout(this);
        r3.addView(btn("Copiar secci\u00F3n a\u2026", new View.OnClickListener() { @Override public void onClick(View v) { copyDialog(); } }), lp(0, dp(52), 1));
        r3.addView(btn("Vaciar notas", new View.OnClickListener() { @Override public void onClick(View v) { confirm("\u00BFVaciar las notas de " + section + "?", new Runnable() { @Override public void run() { project.clearSection(section); changed(); } }); } }), lp(0, dp(52), 1));
        r3.addView(btn("Borrar secci\u00F3n", new View.OnClickListener() { @Override public void onClick(View v) { deleteSection(); } }), lp(0, dp(52), 1));
        g.addView(r3);
        return g;
    }

    // ---------- dialogos ----------
    private void confirm(String msg, final Runnable yes) {
        new AlertDialog.Builder(this).setMessage(msg)
                .setPositiveButton("S\u00ED", new DialogInterface.OnClickListener() { @Override public void onClick(DialogInterface d, int w) { yes.run(); } })
                .setNegativeButton("No", null).show();
    }

    private void input(String title, String initial, boolean number, final java.util.function.Consumer<String> ok) {
        final EditText e = new EditText(this);
        e.setText(initial);
        if (number) e.setInputType(InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this).setTitle(title).setView(e)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() { @Override public void onClick(DialogInterface d, int w) { ok.accept(e.getText().toString().trim()); } })
                .setNegativeButton("Cancelar", null).show();
    }

    private void renameDialog() {
        input("Nombre del estilo", styleName, false, s -> { if (!s.isEmpty()) { styleName = s; refreshAll(); } });
    }

    private void tempoDialog() {
        input("Tempo (20-300)", String.valueOf(project.getTempo()), true, s -> {
            try { project.setTempo(Math.max(20, Math.min(300, Integer.parseInt(s)))); changed(); } catch (NumberFormatException ex) { toast("N\u00FAmero no v\u00E1lido"); }
        });
    }

    private void barsDialog() {
        input("Longitud de " + section + " (compases)", String.valueOf(project.getSectionBars(section)), true, s -> {
            try { project.setSectionBars(section, Math.max(1, Math.min(32, Integer.parseInt(s)))); changed(); } catch (NumberFormatException ex) { toast("N\u00FAmero no v\u00E1lido"); }
        });
    }

    private void timeSigDialog() {
        final String[] names = {"2/4", "3/4", "4/4", "5/4", "6/8", "7/8", "9/8", "12/8"};
        final int[][] v = {{2, 4}, {3, 4}, {4, 4}, {5, 4}, {6, 8}, {7, 8}, {9, 8}, {12, 8}};
        new AlertDialog.Builder(this).setTitle("Comp\u00E1s").setItems(names, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) { project.setTimeSig(v[i][0], v[i][1]); changed(); }
        }).show();
    }

    private List<String> allSectionNames() {
        List<String> all = new ArrayList<>();
        for (String n : StyleProject.CANON) all.add(n);
        for (String n : project.sectionNames()) if (!all.contains(n)) all.add(n);
        return all;
    }

    private void sectionDialog() {
        final List<String> all = allSectionNames();
        String[] items = new String[all.size()];
        for (int i = 0; i < items.length; i++) {
            String n = all.get(i);
            items[i] = project.hasSection(n) ? "\u2713 " + n + " (" + project.getSectionBars(n) + " compases)" : "+ " + n + " (crear)";
        }
        new AlertDialog.Builder(this).setTitle("Secci\u00F3n").setItems(items, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                String n = all.get(i);
                if (!project.hasSection(n)) project.addSection(n, project.hasSection(section) ? project.getSectionBars(section) : 4);
                section = n;
                changed();
            }
        }).show();
    }

    private void copyDialog() {
        final List<String> all = allSectionNames();
        all.remove(section);
        String[] items = new String[all.size()];
        for (int i = 0; i < items.length; i++) items[i] = all.get(i) + (project.hasSection(all.get(i)) ? " (reemplaza)" : " (nueva)");
        new AlertDialog.Builder(this).setTitle("Copiar " + section + " a").setItems(items, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                final String to = all.get(i);
                Runnable go = new Runnable() { @Override public void run() { project.copySection(section, to); section = to; changed(); } };
                if (project.hasSection(to)) confirm("\u00BFReemplazar " + to + "?", go); else go.run();
            }
        }).show();
    }

    private void deleteSection() {
        if (project.sectionNames().size() <= 1) { toast("Debe quedar al menos una secci\u00F3n"); return; }
        confirm("\u00BFBorrar " + section + "? Puedes deshacer.", new Runnable() {
            @Override public void run() {
                project.removeSection(section);
                section = project.sectionNames().get(0);
                changed();
            }
        });
    }

    private void newDialog() {
        confirm("\u00BFEmpezar un estilo nuevo vac\u00EDo?", new Runnable() {
            @Override public void run() {
                stopPreview();
                project = StyleProject.createEmpty("Main A", 120, 4, 4, 4);
                styleName = "Estilo nuevo"; section = "Main A"; savedFile = null; dirty = false;
                refreshAll();
            }
        });
    }

    private void chordDialog() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        final Spinner root = new Spinner(this), type = new Spinner(this);
        final String[] rn = {"C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B"};
        final String[] tn = {"Maj", "Maj7", "m", "m7", "7", "sus4", "dim", "7sus", "m7b5"};
        final int[] tv = {0, 2, 8, 10, 19, 32, 17, 20, 11};
        root.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, rn));
        type.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, tn));
        root.setSelection(preview.getRoot());
        for (int i = 0; i < tv.length; i++) if (tv[i] == preview.getType()) type.setSelection(i);
        l.addView(root, new LinearLayout.LayoutParams(0, -2, 1));
        l.addView(type, new LinearLayout.LayoutParams(0, -2, 1));
        new AlertDialog.Builder(this).setTitle("Acorde de prueba").setView(l)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        preview.setChord(root.getSelectedItemPosition(), tv[type.getSelectedItemPosition()]);
                        refreshAll();
                    }
                }).setNegativeButton("Cancelar", null).show();
    }

    private void helpDialog() {
        String t;
        if (tab == StyleCreatorPanels.TAB_TRACKS) t = "Cada fila es un canal del estilo. Toca una fila para elegirla. M silencia, S deja solo ese canal. Vol y Pan ajustan el canal. \u25B6 toca la secci\u00F3n en bucle con el acorde de prueba (abajo a la derecha).";
        else if (tab == StyleCreatorPanels.TAB_EDIT) t = "Herramientas de edici\u00F3n: grabar y editar notas, Assembly (canales de otros ritmos), Channel Edit (swing, acentos, velocidad, compases) y SFF Edit (c\u00F3mo sigue el canal a los acordes). En Channel Edit puedes Escuchar antes de Aplicar.";
        else t = "Nuevo, Abrir y Guardar como. Tambi\u00E9n longitud, comp\u00E1s y tempo, copiar o borrar secci\u00F3n, Drum Setup, One Touch Settings y la gu\u00EDa r\u00E1pida. Nunca se pisa el .STY original: se guarda una copia.";
        new AlertDialog.Builder(this).setTitle("Ayuda").setMessage(t).setPositiveButton("OK", null).show();
    }

    // ---------- reproduccion ----------
    private void togglePlay() {
        if (preview.isPlaying()) stopPreview(); else startPreview();
        refreshAll();
    }

    private void startPreview() {
        final StyleProject snapshotOwner = project;
        final String sec = section;
        io.execute(new Runnable() {
            @Override public void run() {
                final String err;
                synchronized (StyleCreatorActivity.this) { err = preview.start(snapshotOwner, sec, StyleCreatorActivity.this); }
                handler.post(new Runnable() { @Override public void run() { if (err != null) toast(err); refreshAll(); } });
            }
        });
    }

    private void stopPreview() {
        handler.removeCallbacks(restartPreview);
        if (preview != null) preview.stop();
    }

    // ---------- abrir y guardar ----------
    private File draftFile() { return new File(getFilesDir(), "stylecreator_draft.sty"); }

    private void autosave() {
        final byte[] data;
        try { data = project.toBytes(); } catch (Throwable t) { return; }
        final String nm = styleName;
        AssemblyUi.info(project, draftFile(), true);
        io.execute(new Runnable() {
            @Override public void run() {
                try {
                    FileOutputStream o = new FileOutputStream(draftFile());
                    o.write(data); o.close();
                    FileOutputStream n = new FileOutputStream(new File(getFilesDir(), "stylecreator_draft.txt"));
                    n.write(nm.getBytes("UTF-8")); n.close();
                } catch (Throwable t) { }
            }
        });
    }

    private static byte[] readAll(InputStream is) throws java.io.IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[32768];
        int n;
        while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
        return bo.toByteArray();
    }

    private void collect(File dir, int depth, List<File> out) {
        File[] fs = dir.listFiles();
        if (fs == null) return;
        for (File f : fs) {
            if (f.isDirectory() && depth < 2) collect(f, depth + 1, out);
            else if (f.isFile() && f.getName().toLowerCase().endsWith(".sty")) out.add(f);
        }
    }

    private void openDialog() {
        final List<File> files = new ArrayList<>();
        collect(new File(Synth.PATH_STY), 0, files);
        Collections.sort(files, new java.util.Comparator<File>() {
            @Override public int compare(File a, File b) { return a.getName().compareToIgnoreCase(b.getName()); }
        });
        final boolean hasDraft = draftFile().isFile();
        final List<String> items = new ArrayList<>();
        if (hasDraft) items.add("\u21BA Recuperar borrador autom\u00E1tico");
        for (File f : files) items.add(f.getName());
        if (items.isEmpty()) { toast("No hay archivos .STY en la carpeta sty"); return; }
        new AlertDialog.Builder(this).setTitle("Abrir estilo (se abre una copia)")
                .setItems(items.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int i) {
                        if (hasDraft && i == 0) loadFile(draftFile(), "Borrador");
                        else loadFile(files.get(hasDraft ? i - 1 : i), null);
                    }
                }).show();
    }

    private void loadFile(File f, String forcedName) {
        try {
            FileInputStream in = new FileInputStream(f);
            byte[] b;
            try { b = readAll(in); } finally { in.close(); }
            StyleProject p = StyleProject.parse(b);
            if (p.sectionNames().isEmpty()) { toast("El archivo no tiene secciones"); return; }
            stopPreview();
            AssemblyUi.info(p, f, false);
            project = p;
            styleName = forcedName != null ? forcedName : f.getName().replaceFirst("(?i)\\.sty$", "");
            section = p.hasSection("Main A") ? "Main A" : p.sectionNames().get(0);
            savedFile = null; // el original nunca se pisa
            dirty = false;
            refreshAll();
            toast("Abierto: " + f.getName());
        } catch (Throwable t) {
            toast("No se pudo abrir: " + t.getMessage());
        }
    }

    /** asNew = "Guardar como" (pide nombre y nunca pisa un archivo existente). */
    private void saveCurrent(boolean asNew) {
        if (!asNew && savedFile != null) { writeTo(savedFile); return; }
        input("Guardar como", styleName, false, new java.util.function.Consumer<String>() {
            @Override public void accept(String s) {
                if (s.isEmpty()) return;
                String base = s.replaceAll("[\\\\/:*?\"<>|]", "_");
                File dir = new File(Synth.PATH_STY);
                dir.mkdirs();
                File f = new File(dir, base + ".sty");
                int n = 2;
                while (f.exists()) f = new File(dir, base + " (" + (n++) + ").sty");
                styleName = f.getName().replaceFirst("(?i)\\.sty$", "");
                writeTo(f);
            }
        });
    }

    private void writeTo(File f) {
        try {
            byte[] data = project.toBytes();
            FileOutputStream o = new FileOutputStream(f);
            try { o.write(data); } finally { o.close(); }
            savedFile = f;
            AssemblyUi.info(project, f, true);
            dirty = false;
            PreferenceManager.getDefaultSharedPreferences(this).edit().putString(PREF_STY, f.getAbsolutePath()).apply();
            refreshAll();
            toast("Guardado: " + f.getName() + ". Se abrir\u00E1 en Ritmos");
        } catch (Throwable t) {
            toast("No se pudo guardar: " + t.getMessage());
        }
    }

    // ---------- tira de notas ----------
    private static final class NoteStrip extends View {
        private final int color, ticks, barTicks;
        private final List<StyleProject.Note> notes;
        private final Paint p = new Paint();
        NoteStrip(Context c, int color, List<StyleProject.Note> notes, int ticks, int barTicks) {
            super(c);
            this.color = color; this.notes = notes; this.ticks = Math.max(1, ticks); this.barTicks = Math.max(1, barTicks);
        }
        @Override protected void onDraw(Canvas cv) {
            int w = getWidth(), h = getHeight();
            p.setColor(0xFF161616);
            cv.drawRect(0, 0, w, h, p);
            p.setColor(0xFF3A3A3A);
            for (int t = 0; t < ticks; t += barTicks) { float x = (float) t * w / ticks; cv.drawRect(x, 0, x + 2, h, p); }
            if (notes.isEmpty()) return;
            int lo = 127, hi = 0;
            for (StyleProject.Note n : notes) { lo = Math.min(lo, n.key); hi = Math.max(hi, n.key); }
            int span = Math.max(12, hi - lo + 1);
            float nh = Math.max(3f, (float) (h - 8) / span);
            p.setColor(color);
            for (StyleProject.Note n : notes) {
                float x0 = (float) n.tick * w / ticks, x1 = Math.max(x0 + 3, (float) (n.tick + n.dur) * w / ticks);
                float y = 4 + (hi - n.key) * ((h - 8 - nh) / Math.max(1, span - 1));
                cv.drawRect(x0, y, x1, y + nh, p);
            }
        }
    }
}
