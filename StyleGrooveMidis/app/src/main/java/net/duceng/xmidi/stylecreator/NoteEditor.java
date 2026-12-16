package net.duceng.xmidi.stylecreator;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import net.duceng.midi.EventChannel;
import net.duceng.xmidi.MidiKeyboard;
import net.duceng.xsynth.Synth;

/** Turno 2: pantalla completa con Grabar, Piano roll, Pasos y Cuantizar. */
final class NoteEditor implements MidiKeyboard.Listener {
    static final int REC = 0, ROLL = 1, STEPS = 2, QUANT = 3;
    private static final int[] DIVS = {8, 12, 16, 24};
    private static final String[] DIV_NAMES = {"1/8", "1/8T", "1/16", "1/16T"};
    private static final int[] Q_DIVS = {0, 8, 12, 16, 24};
    private static final String[] Q_NAMES = {"0", "1/8", "1/8T", "1/16", "1/16T"};

    private static NoteEditor open;
    private static List<StyleProject.Note> clipboard = new ArrayList<>();

    private final Activity act;
    private final StyleCreatorPanels.Ctx ctx;
    private final Synth synth;
    private final String section;
    private final LoopPlayer player;
    private final Handler handler = new Handler();
    private final Dialog dialog;
    private final LinearLayout root;
    private MidiKeyboard midi;

    private int channel, tab, octave = 0, div = 16, barPage, rollBars = 1, rollLow = -1, drumPage;
    private int qDiv = 16, qStrength = 100;
    private NoteTools.Take take;
    private List<StyleProject.Note> takeBase;
    private int lastTick;
    private boolean stepRec, deleteSound;
    private int stepCursor, held;
    private GridView grid;
    private PianoKeysView keys;
    private TextView status;

    private final Runnable frame = new Runnable() {
        @Override public void run() {
            if (player.isRunning()) {
                int t = player.tick();
                if (take != null) {
                    if (t >= 0 && t < lastTick && !take.isEmpty()) player.setTrack(channel, take.mergedWith(takeBase));
                    lastTick = t;
                    if (status != null) status.setText(t < 0 ? "Cuenta atr\u00e1s\u2026" : "\u25cf Grabando \u00b7 comp\u00e1s " + (t / ctx.project().barTicks() + 1));
                }
                if (grid != null) { grid.playTick = t; grid.invalidate(); }
            }
            handler.postDelayed(this, 30);
        }
    };

    static void show(Activity act, StyleCreatorPanels.Ctx ctx, int tab) {
        if (!ctx.project().hasSection(ctx.section())) { ctx.toast("Primero crea la secci\u00f3n"); return; }
        if (open != null) return;
        ctx.stopPlayback();
        open = new NoteEditor(act, ctx, tab);
    }

    static void close() {
        if (open != null) open.dialog.dismiss();
    }

    /** La pantalla se fue a segundo plano: parar de sonar. */
    static void pause() {
        if (open != null) { open.stopAll(); open.render(); }
    }

    private NoteEditor(Activity act, StyleCreatorPanels.Ctx ctx, int tab) {
        this.act = act;
        this.ctx = ctx;
        this.tab = tab;
        synth = ctx.synth();
        section = ctx.section();
        channel = ctx.channel();
        player = new LoopPlayer(synth);
        dialog = new Dialog(act, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF121212);
        dialog.setContentView(root);
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface d) {
                stopAll();
                if (midi != null) midi.stop();
                handler.removeCallbacksAndMessages(null);
                open = null;
            }
        });
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        player.loadVoices(ctx.project(), section);
        render();
        dialog.show();
        midi = new MidiKeyboard(act, handler, this);
        midi.start();
        handler.post(frame);
    }

    // ---------- datos ----------
    private int len() { return ctx.project().getSectionBars(section) * ctx.project().barTicks(); }
    private boolean drums() { return channel == 8 || channel == 9; }
    private List<StyleProject.Note> notes() { return ctx.project().getNotes(section, channel); }
    private int stepTicks() { return NoteTools.gridTicks(div, ctx.project().getResolution()); }

    private void commit(List<StyleProject.Note> n) {
        ctx.project().setNotes(section, channel, NoteTools.clean(n, len()));
        ctx.changed();
        if (player.isRunning()) player.reload(ctx.project(), section);
    }

    private void send(int key, int vel, boolean on) {
        synth.execEvent(new EventChannel(0, (byte) (on ? 9 : 8), (byte) channel, (byte) key, (byte) vel));
    }

    // ---------- reproducir y grabar ----------
    private void stopAll() {
        stopRecording();
        if (keys != null) keys.releaseAll();
        player.stop();
    }

    private void togglePlay() {
        if (player.isRunning()) stopAll(); else player.start(ctx.project(), section, false);
        render();
    }

    private void askRecord() {
        if (take != null) { stopAll(); render(); return; }
        stepRec = false;
        deleteSound = false;
        if (!drums() && !notes().isEmpty()) {
            new AlertDialog.Builder(act).setTitle("Este canal ya tiene notas")
                    .setPositiveButton("Reemplazar", new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int w) { record(true); }
                    })
                    .setNeutralButton("Sumar notas", new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int w) { record(false); }
                    })
                    .setNegativeButton("Cancelar", null).show();
        } else record(false);
    }

    private void record(boolean replace) {
        player.stop();
        takeBase = replace ? new ArrayList<StyleProject.Note>() : notes();
        take = new NoteTools.Take(len());
        lastTick = -1;
        player.start(ctx.project(), section, true);
        player.setTrack(channel, takeBase);
        render();
    }

    private void stopRecording() {
        if (take == null) return;
        NoteTools.Take t = take;
        take = null;
        t.finish(Math.max(0, player.tick()));
        if (!t.isEmpty()) commit(t.mergedWith(takeBase));
        else if (player.isRunning()) player.reload(ctx.project(), section);
    }

    // ---------- teclas (pantalla y teclado MIDI) ----------
    private void keyOn(int key, int vel) {
        if (deleteSound && drums()) {
            deleteSound = false;
            commit(NoteTools.removeKey(notes(), key));
            ctx.toast("Borrado: " + PianoKeysView.drumName(key));
            render();
            return;
        }
        send(key, vel, true);
        if (take != null) {
            int t = player.tick();
            int early = ctx.project().getResolution() / 2;
            if (t >= 0) take.on(t, key, vel);
            else if (t > -early) take.on(0, key, vel); // un poco antes del primer tiempo
        } else if (stepRec && stepCursor < len()) {
            List<StyleProject.Note> n = notes();
            n.add(new StyleProject.Note(stepCursor, stepTicks(), key, vel));
            commit(n);
            held++;
        }
    }

    private void keyOff(int key) {
        send(key, 0, false);
        if (take != null) {
            if (player.tick() >= 0) take.off(player.tick(), key);
        } else if (stepRec && held > 0 && --held == 0) {
            advance(1); // varias teclas a la vez forman un acorde
        }
    }

    private void advance(int steps) {
        stepCursor = Math.max(0, stepCursor + steps * stepTicks());
        if (stepCursor >= len()) stepCursor = 0;
        showCursor();
    }

    private void showCursor() {
        if (status == null || !stepRec) return;
        int bar = ctx.project().barTicks();
        status.setText("Paso a paso \u00b7 comp\u00e1s " + (stepCursor / bar + 1) + ", paso " + (stepCursor % bar / stepTicks() + 1));
    }

    @Override public void noteOn(int ch, int note, int vel) { keyOn(note, vel); }
    @Override public void noteOff(int ch, int note) { keyOff(note); }
    @Override public void controller(int ch, int cc, int val) { }
    @Override public void pitchBend(int ch, int value14) { }
    @Override public void program(int ch, int prog) { }
    @Override public void connectionChanged(boolean connected, String name) {
        if (connected) ctx.toast("Teclado conectado");
    }

    // ---------- interfaz ----------
    private int dp(int v) { return Math.round(v * act.getResources().getDisplayMetrics().density); }

    private Button btn(LinearLayout row, String text, boolean on, final Runnable r) {
        Button b = new Button(act);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(0xFFEEEEEE);
        b.setBackgroundColor(on ? 0xFFE53935 : 0xFF2A2A2A);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(2), 0, dp(2), 0);
        b.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { r.run(); } });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), 1);
        p.setMargins(dp(1), dp(1), dp(1), dp(1));
        row.addView(b, p);
        return b;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(act);
        root.addView(r, new LinearLayout.LayoutParams(-1, -2));
        return r;
    }

    private void go(int t) {
        stopRecording();
        stepRec = false;
        deleteSound = false;
        tab = t;
        render();
    }

    private void render() {
        if (keys != null) keys.releaseAll();
        root.removeAllViews();
        grid = null;
        keys = null;
        LinearLayout top = row();
        btn(top, "\u2190", false, new Runnable() { @Override public void run() { dialog.dismiss(); } });
        btn(top, StyleProject.CHANNEL_NAMES[channel - 8] + " \u25be", false, new Runnable() { @Override public void run() { pickChannel(); } });
        String[] names = {"Grabar", "Piano roll", "Pasos", "Cuantizar"};
        for (int i = 0; i < 4; i++) {
            final int t = i;
            btn(top, names[i], tab == i, new Runnable() { @Override public void run() { go(t); } });
        }
        btn(top, player.isRunning() ? "\u25a0" : "\u25b6", false, new Runnable() { @Override public void run() { togglePlay(); } });
        btn(top, "\u21b6", false, new Runnable() { @Override public void run() { history(false); } });
        btn(top, "\u21b7", false, new Runnable() { @Override public void run() { history(true); } });
        btn(top, "?", false, new Runnable() { @Override public void run() { help(); } });
        if (tab == REC) buildRec();
        else if (tab == ROLL) buildRoll();
        else if (tab == STEPS) buildSteps();
        else buildQuant();
    }

    private void history(boolean redo) {
        if (take != null) stopAll();
        if (redo) ctx.project().redo(); else ctx.project().undo();
        if (!ctx.project().hasSection(section)) { dialog.dismiss(); return; }
        ctx.changed();
        if (player.isRunning()) player.reload(ctx.project(), section);
        render();
    }

    private void pickChannel() {
        new AlertDialog.Builder(act).setTitle("Instrumento").setItems(StyleProject.CHANNEL_NAMES, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                stopAll();
                channel = 8 + i;
                rollLow = -1;
                drumPage = 0;
                render();
            }
        }).show();
    }

    private void buildRec() {
        LinearLayout r = row();
        btn(r, take != null ? "\u25a0 Parar" : "\u25cf Grabar", take != null, new Runnable() { @Override public void run() { askRecord(); } });
        btn(r, "Metr\u00f3nomo", player.metronome, new Runnable() { @Override public void run() { player.metronome = !player.metronome; render(); } });
        btn(r, "Paso a paso", stepRec, new Runnable() { @Override public void run() {
            stopAll(); stepRec = !stepRec; deleteSound = false; stepCursor = 0; held = 0; render(); } });
        if (stepRec) {
            btn(r, "Valor " + DIV_NAMES[divIndex()], false, new Runnable() { @Override public void run() { nextDiv(); stepCursor = 0; render(); } });
            btn(r, "Silencio", false, new Runnable() { @Override public void run() { advance(1); } });
            btn(r, "\u25c0", false, new Runnable() { @Override public void run() { advance(-1); } });
        }
        if (drums()) {
            btn(r, "Borrar instrumento", deleteSound, new Runnable() { @Override public void run() { stopRecording(); deleteSound = !deleteSound; render(); } });
        } else {
            btn(r, "Octava \u2212", false, new Runnable() { @Override public void run() { octave = Math.max(-3, octave - 1); render(); } });
            btn(r, "Octava +", false, new Runnable() { @Override public void run() { octave = Math.min(3, octave + 1); render(); } });
        }
        status = new TextView(act);
        status.setTextColor(0xFF9A9A9A);
        status.setPadding(dp(8), dp(4), dp(8), dp(4));
        status.setText(deleteSound ? "Toca el sonido que quieres quitar"
                : drums() ? "En bater\u00eda cada vuelta suma golpes"
                : "Escribe en CM7. Las teclas verdes son seguras");
        root.addView(status);
        showCursor();
        keys = new PianoKeysView(act, new PianoKeysView.Listener() {
            @Override public void on(int key, int vel) { keyOn(key, vel); }
            @Override public void off(int key) { keyOff(key); }
        });
        keys.setup(channel, (channel == 10 ? 36 : 60) + octave * 12);
        root.addView(keys, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private int divIndex() { for (int i = 0; i < DIVS.length; i++) if (DIVS[i] == div) return i; return 2; }
    private void nextDiv() { div = DIVS[(divIndex() + 1) % DIVS.length]; barPage = 0; }

    private GridView newGrid() {
        GridView g = new GridView(act, new GridView.Listener() {
            @Override public void toggle(int key, int step) {
                List<StyleProject.Note> n = NoteTools.toggleStep(notes(), key, step, stepTicks(), grid.velocity, len());
                if (n.size() > notes().size()) preview(key);
                commit(n);
                grid.notes = notes();
                grid.invalidate();
            }
            @Override public void edited(List<StyleProject.Note> n) {
                // la seleccion se conserva buscando la nota equivalente despues de guardar
                List<StyleProject.Note> sel = NoteTools.copyAll(grid.selected);
                commit(n);
                grid.notes = notes();
                reselect(sel);
            }
            @Override public void preview(final int key) {
                send(key, 100, true);
                handler.postDelayed(new Runnable() { @Override public void run() { send(key, 0, false); } }, 250);
            }
        });
        g.channel = channel;
        g.len = len();
        g.bar = ctx.project().barTicks();
        g.notes = notes();
        return g;
    }

    private void reselect(List<StyleProject.Note> sel) {
        grid.selected.clear();
        for (StyleProject.Note s : sel) for (StyleProject.Note n : grid.notes)
            if (n.tick == s.tick && n.key == s.key && !grid.selected.contains(n)) { grid.selected.add(n); break; }
        grid.invalidate();
    }

    private void page(int delta) {
        int bars = ctx.project().getSectionBars(section);
        barPage = Math.floorMod(barPage + delta, Math.max(1, (bars + rollBars - 1) / rollBars));
        render();
    }

    private void buildRoll() {
        final GridView g = newGrid();
        LinearLayout r = row();
        final String[] modes = {"Dibujar", "Borrar", "Elegir"};
        btn(r, modes[rollMode], true, new Runnable() { @Override public void run() { rollMode = (rollMode + 1) % 3; render(); } });
        btn(r, "Valor " + DIV_NAMES[divIndex()], false, new Runnable() { @Override public void run() { nextDiv(); render(); } });
        btn(r, "Zoom " + rollBars, false, new Runnable() { @Override public void run() { rollBars = rollBars == 1 ? 2 : rollBars == 2 ? 4 : 1; barPage = 0; render(); } });
        btn(r, "\u25c0", false, new Runnable() { @Override public void run() { page(-1); } });
        btn(r, "\u25b6 comp\u00e1s", false, new Runnable() { @Override public void run() { page(1); } });
        btn(r, "\u25b2 oct", false, new Runnable() { @Override public void run() { rollLow = Math.min(115, rollLow + 12); render(); } });
        btn(r, "\u25bc oct", false, new Runnable() { @Override public void run() { rollLow = Math.max(0, rollLow - 12); render(); } });
        LinearLayout r2 = row();
        btn(r2, "Todo", false, new Runnable() { @Override public void run() { grid.selected.clear(); grid.selected.addAll(grid.notes); grid.invalidate(); } });
        btn(r2, "Copiar", false, new Runnable() { @Override public void run() { copySelected(); } });
        btn(r2, "Pegar", false, new Runnable() { @Override public void run() { paste(); } });
        btn(r2, "Borrar elegidas", false, new Runnable() { @Override public void run() {
            List<StyleProject.Note> n = new ArrayList<>(grid.notes);
            n.removeAll(grid.selected);
            if (n.size() != grid.notes.size()) { commit(n); render(); } } });
        btn(r2, "Fuerza \u2212", false, new Runnable() { @Override public void run() { velocity(-15); } });
        btn(r2, "Fuerza +", false, new Runnable() { @Override public void run() { velocity(15); } });

        if (rollLow < 0) rollLow = drums() ? 36 : channel == 10 ? 36 : 60;
        int[] k = new int[13];
        for (int i = 0; i < 13; i++) k[i] = Math.min(127, rollLow + 12 - i);
        g.keys = k;
        g.mode = rollMode;
        g.velocity = velocity;
        g.stepTicks = stepTicks();
        g.firstTick = Math.min(barPage * rollBars, ctx.project().getSectionBars(section) - 1) * g.bar;
        g.columns = Math.max(1, rollBars * g.bar / g.stepTicks);
        grid = g;
        root.addView(g, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private int rollMode = GridView.DRAW, velocity = 100;

    private void copySelected() {
        List<StyleProject.Note> src = grid.selected.isEmpty() ? grid.notes : grid.selected;
        if (src.isEmpty()) { ctx.toast("No hay notas"); return; }
        int min = Integer.MAX_VALUE;
        for (StyleProject.Note n : src) min = Math.min(min, n.tick);
        int base = min / ctx.project().barTicks() * ctx.project().barTicks();
        clipboard = new ArrayList<>();
        for (StyleProject.Note n : src) clipboard.add(new StyleProject.Note(n.tick - base, n.dur, n.key, n.vel));
        ctx.toast("Copiadas " + clipboard.size() + " notas");
    }

    private void paste() {
        if (clipboard.isEmpty()) { ctx.toast("Primero copia"); return; }
        List<StyleProject.Note> n = notes();
        for (StyleProject.Note c : clipboard) n.add(new StyleProject.Note(c.tick + grid.firstTick, c.dur, c.key, c.vel));
        commit(n);
        render();
        ctx.toast("Pegado en el comp\u00e1s visible");
    }

    private void velocity(int delta) {
        velocity = Math.max(10, Math.min(127, velocity + delta));
        grid.velocity = velocity;
        if (grid.selected.isEmpty()) { ctx.toast("Fuerza de notas nuevas: " + velocity); return; }
        List<StyleProject.Note> sel = NoteTools.copyAll(grid.selected);
        for (StyleProject.Note n : grid.selected) n.vel = Math.max(1, Math.min(127, n.vel + delta));
        commit(grid.notes);
        grid.notes = notes();
        reselect(sel);
    }

    private void buildSteps() {
        GridView g = newGrid();
        g.stepMode = true;
        g.stepTicks = stepTicks();
        final int bars = ctx.project().getSectionBars(section);
        rollBars = 1;
        barPage = Math.min(barPage, bars - 1);
        g.firstTick = barPage * g.bar;
        g.columns = Math.max(1, g.bar / g.stepTicks);
        LinearLayout r = row();
        btn(r, "Pasos " + DIV_NAMES[divIndex()], false, new Runnable() { @Override public void run() { nextDiv(); render(); } });
        btn(r, "\u25c0", false, new Runnable() { @Override public void run() { page(-1); } });
        btn(r, "Comp\u00e1s " + (barPage + 1) + "/" + bars, false, new Runnable() { @Override public void run() { page(1); } });
        btn(r, drums() ? "M\u00e1s sonidos" : "Otra octava", false, new Runnable() { @Override public void run() { drumPage = (drumPage + 1) % (drums() ? 2 : 3); render(); } });
        if (drums()) {
            g.keys = new int[6];
            System.arraycopy(PianoKeysView.DRUM_KEYS, drumPage % 2 * 6, g.keys, 0, 6);
        } else {
            int low = (channel == 10 ? 36 : 60) + (drumPage == 1 ? 12 : drumPage == 2 ? -12 : 0);
            int[] k = {11, 9, 7, 5, 4, 2, 0};
            for (int i = 0; i < k.length; i++) k[i] += low;
            g.keys = k;
        }
        grid = g;
        root.addView(g, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private void preview() {
        List<StyleProject.Note> q = NoteTools.quantize(notes(), NoteTools.gridTicks(qDiv, ctx.project().getResolution()), qStrength, len());
        if (player.isRunning()) player.setTrack(channel, q);
        if (grid != null) { grid.notes = q; grid.invalidate(); }
    }

    private void buildQuant() {
        LinearLayout r = row();
        for (int i = 0; i < Q_DIVS.length; i++) {
            final int d = Q_DIVS[i];
            btn(r, Q_NAMES[i], qDiv == d, new Runnable() { @Override public void run() { qDiv = d; render(); } });
        }
        btn(r, "\u2713 Aplicar", false, new Runnable() { @Override public void run() {
            commit(grid.notes);
            ctx.toast("Cuantizado. Puedes deshacer");
            go(ROLL); } });
        LinearLayout r2 = row();
        final TextView l = new TextView(act);
        l.setTextColor(0xFFEEEEEE);
        l.setText("  Intensidad " + qStrength + " %  ");
        r2.addView(l);
        SeekBar s = new SeekBar(act);
        s.setMax(100);
        s.setProgress(qStrength);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean user) {
                qStrength = p;
                l.setText("  Intensidad " + p + " %  ");
                preview();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) { }
        });
        r2.addView(s, new LinearLayout.LayoutParams(0, dp(48), 1));

        GridView g = newGrid();
        g.stepMode = false;
        // vista de todo el patron, solo para mirar
        List<Integer> used = new ArrayList<>();
        for (StyleProject.Note n : g.notes) if (!used.contains(n.key)) used.add(n.key);
        java.util.Collections.sort(used, java.util.Collections.reverseOrder());
        if (used.isEmpty()) used.add(60);
        g.keys = new int[used.size()];
        for (int i = 0; i < g.keys.length; i++) g.keys[i] = used.get(i);
        g.stepTicks = Math.max(1, ctx.project().getResolution() / 4);
        g.columns = Math.max(1, len() / g.stepTicks);
        g.setEnabled(false);
        g.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, android.view.MotionEvent e) { return true; }
        });
        grid = g;
        root.addView(g, new LinearLayout.LayoutParams(-1, 0, 1));
        preview();
    }

    private void help() {
        String[] t = {
                "Grabar: hay 1 comp\u00e1s de cuenta atr\u00e1s. En bater\u00eda cada vuelta suma. En otros canales puedes reemplazar o sumar. Paso a paso: toca una tecla (o varias) y avanza solo.",
                "Dibujar: toca para poner una nota y arrastra para alargarla. Arrastra una nota para moverla; arrastra su final para alargarla. Elegir: toca varias y mu\u00e9velas en modo Dibujar.",
                "Cada casilla pone o quita un golpe. Cambia 1/8, 1/16 o tresillos arriba.",
                "Elige la rejilla y la intensidad. Lo ves y lo oyes antes de aplicar con \u2713."};
        new AlertDialog.Builder(act).setTitle("Ayuda").setMessage(t[tab]).setPositiveButton("OK", null).show();
    }
}
