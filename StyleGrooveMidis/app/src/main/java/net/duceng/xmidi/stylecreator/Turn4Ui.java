package net.duceng.xmidi.stylecreator;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.widget.*;
import java.io.IOException;
import java.util.*;
import net.duceng.midi.OtsReader;
import net.duceng.xmidi.stylecreator.StyleProject.Note;
import net.duceng.xmidi.util.Chords;
import net.duceng.xsynth.Synth;

/** Turno 4: pantallas de Channel Edit, SFF Edit, Drum Setup y One Touch Settings. La logica esta en ChannelEdit, SffEdit, DrumSetup y OtsWriter. */
final class Turn4Ui {
    private static StylePreview preview;
    private static final int[] BEATS = {8, 12, 16};
    private static final int[] ROLE_OF = {0, 0, 1, 2, 2, 3, 4, 4}; // canal 8..15 -> papel del modo facil

    private Turn4Ui() {}

    static void stop(Synth synth) {
        if (preview == null) return;
        preview.stop();
        preview = null;
        for (int c = 8; c < 16; c++) synth.setMute(c, false);
    }

    // ---------- piezas de interfaz ----------
    private interface Transform { List<Note> apply(List<Note> in, int ch); }

    private static final class Val {
        final SeekBar bar; final TextView tv; final int min; final String label;
        Val(Context x, LinearLayout parent, String label, int min, int max, int init) {
            this.min = min; this.label = label;
            tv = new TextView(x);
            bar = new SeekBar(x);
            bar.setMax(max - min);
            bar.setProgress(init - min);
            tv.setText(label + ": " + init);
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar sb, int p, boolean fromUser) { tv.setText(Val.this.label + ": " + (p + Val.this.min)); }
                @Override public void onStartTrackingTouch(SeekBar sb) { }
                @Override public void onStopTrackingTouch(SeekBar sb) { }
            });
            parent.addView(tv);
            parent.addView(bar);
        }
        int get() { return bar.getProgress() + min; }
        void set(int v) { bar.setProgress(v - min); }
    }

    private static LinearLayout col(Context x) {
        LinearLayout l = new LinearLayout(x);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (10 * x.getResources().getDisplayMetrics().density);
        l.setPadding(p, p / 2, p, p / 2);
        return l;
    }

    private static TextView lab(Context x, String t) {
        TextView v = new TextView(x);
        v.setText(t);
        v.setTextSize(13);
        return v;
    }

    private static Spinner spin(Context x, String label, LinearLayout parent, String... items) {
        if (label != null) parent.addView(lab(x, label));
        Spinner s = new Spinner(x);
        s.setAdapter(new ArrayAdapter<>(x, android.R.layout.simple_spinner_dropdown_item, items));
        parent.addView(s);
        return s;
    }

    private static Button button(Context x, String t, View.OnClickListener l) {
        Button b = new Button(x);
        b.setText(t);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        b.setMinHeight((int) (48 * x.getResources().getDisplayMetrics().density));
        return b;
    }

    private static String[] bars(int n) {
        String[] r = new String[n];
        for (int i = 0; i < n; i++) r[i] = "Compas " + (i + 1);
        return r;
    }

    private static StyleProject cloneOf(StyleProject p) {
        try { return StyleProject.parse(p.toBytes()); } catch (IOException e) { throw new IllegalStateException(e); }
    }

    /** Canales fuente que alimentan el canal de pantalla (en estilos Yamaha pueden ser varios). */
    private static List<Integer> sources(StyleProject p, String sec, int dest) {
        List<Integer> s = Assembly.sources(p, sec, dest);
        if (s.isEmpty()) s = Collections.singletonList(dest);
        return s;
    }

    private static List<Integer> targets(StyleProject p, String sec, int channel, boolean all) {
        List<Integer> out = new ArrayList<>();
        if (!all) { out.addAll(sources(p, sec, channel)); return out; }
        for (int ch = 8; ch < 16; ch++) for (int s : sources(p, sec, ch)) if (!out.contains(s)) out.add(s);
        return out;
    }

    private static void applyNotes(StyleProject p, String sec, List<Integer> src, Transform t) {
        p.batch(() -> {
            for (int ch : src) {
                List<Note> in = p.getNotes(sec, ch);
                if (in.isEmpty()) continue;
                p.setNotes(sec, ch, t.apply(in, ch));
            }
        });
    }

    /** Dialogo con alcance (este canal o todos), Escuchar, Aplicar y Cerrar. Nada cambia hasta Aplicar. */
    private static void run(StyleCreatorPanels.Ctx c, String title, LinearLayout options, Transform t) {
        Context x = c.context();
        LinearLayout root = col(x);
        Spinner scope = spin(x, "Aplicar a", root, "Este canal: " + StyleProject.CHANNEL_NAMES[c.channel() - 8], "Todos los canales");
        root.addView(options);
        ScrollView sv = new ScrollView(x);
        sv.addView(root);
        AlertDialog d = new AlertDialog.Builder(x).setTitle(title).setView(sv)
                .setPositiveButton("Aplicar", null).setNeutralButton("Escuchar", null).setNegativeButton("Cerrar", null).create();
        d.setOnDismissListener(di -> stop(c.synth()));
        d.show();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            stop(c.synth());
            c.stopPlayback();
            List<Integer> src = targets(c.project(), c.section(), c.channel(), scope.getSelectedItemPosition() == 1);
            applyNotes(c.project(), c.section(), src, t);
            c.changed();
            c.toast("Hecho. Puedes deshacer con la flecha de abajo.");
            d.dismiss();
        });
        d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            if (preview != null && preview.isPlaying()) { stop(c.synth()); return; }
            c.stopPlayback();
            StyleProject tmp = cloneOf(c.project());
            applyNotes(tmp, c.section(), targets(tmp, c.section(), c.channel(), scope.getSelectedItemPosition() == 1), t);
            preview = new StylePreview(c.synth());
            String err = preview.start(tmp, c.section(), c.context());
            if (err != null) c.toast(err);
        });
    }

    private static int len(StyleProject p, String sec) { return Math.max(1, p.getSectionBars(sec)) * p.barTicks(); }

    private static String noteName(int key) {
        String[] n = {"Do", "Do#", "Re", "Mib", "Mi", "Fa", "Fa#", "Sol", "Sol#", "La", "Sib", "Si"};
        return key + " (" + n[key % 12] + (key / 12 - 1) + ")";
    }

    // ---------- Channel Edit ----------
    static View channelEditPanel(StyleCreatorPanels.Ctx c) {
        LinearLayout l = col(c.context());
        l.addView(button(c.context(), "Groove (pulso, swing, push/heavy)", v -> groove(c)));
        l.addView(button(c.context(), "Dynamics (acento, expandir, subir)", v -> dynamics(c)));
        l.addView(button(c.context(), "Velocity (por sonido y compases)", v -> velocity(c)));
        l.addView(button(c.context(), "Compases: copiar o borrar", v -> barOps(c)));
        l.addView(button(c.context(), "Quitar un sonido (Remove Event)", v -> removeEvent(c)));
        return l;
    }

    private static void groove(StyleCreatorPanels.Ctx c) {
        Context x = c.context();
        StyleProject p = c.project();
        LinearLayout o = col(x);
        Spinner mode = spin(x, "Accion", o, "Beat Converter", "Swing A-E", "Fine: Push (adelanta)", "Fine: Heavy (atrasa)");
        Spinner from = spin(x, "Original Beat (como esta grabado)", o, "8 beat", "12 beat", "16 beat");
        Spinner to = spin(x, "Beat nuevo (solo Beat Converter)", o, "8 beat", "12 beat", "16 beat");
        Spinner sw = spin(x, "Swing (solo Swing)", o, "A (suave)", "B", "C", "D (tresillo)", "E (fuerte)");
        Val lvl = new Val(x, o, "Nivel Fine (solo Push/Heavy)", 1, 5, 2);
        int det = ChannelEdit.detectBeat(p.getNotes(c.section(), sources(p, c.section(), c.channel()).get(0)), p.getResolution());
        from.setSelection(det == 8 ? 0 : det == 12 ? 1 : 2);
        to.setSelection(det == 8 ? 1 : 0);
        o.addView(lab(x, "Detecte " + det + " beat en este canal. Cambialo si no es cierto."));
        run(c, "Groove", o, (in, ch) -> {
            int res = p.getResolution(), len = len(p, c.section());
            switch (mode.getSelectedItemPosition()) {
                case 0: return ChannelEdit.beatConvert(in, BEATS[from.getSelectedItemPosition()], BEATS[to.getSelectedItemPosition()], res, len);
                case 1: return ChannelEdit.swing(in, sw.getSelectedItemPosition(), res, len);
                case 2: return ChannelEdit.fine(in, ChannelEdit.FINE_PUSH, lvl.get(), res, p.barTicks(), len);
                default: return ChannelEdit.fine(in, ChannelEdit.FINE_HEAVY, lvl.get(), res, p.barTicks(), len);
            }
        });
    }

    private static void dynamics(StyleCreatorPanels.Ctx c) {
        Context x = c.context();
        StyleProject p = c.project();
        LinearLayout o = col(x);
        Spinner mode = spin(x, "Accion", o, "Acento", "Expandir / comprimir", "Subir / bajar");
        Spinner type = spin(x, "Tipo de acento (solo Acento)", o, ChannelEdit.ACCENT_NAMES);
        Val strength = new Val(x, o, "Fuerza del acento 0-100", 0, 100, 50);
        Val pct = new Val(x, o, "Expandir / comprimir % (100 = igual)", 0, 300, 100);
        Val delta = new Val(x, o, "Subir / bajar (+/-)", -60, 60, 0);
        run(c, "Dynamics", o, (in, ch) -> {
            switch (mode.getSelectedItemPosition()) {
                case 0: return ChannelEdit.accent(in, type.getSelectedItemPosition(), strength.get(), p.getResolution(), p.barTicks(), p.getTimeSig()[0]);
                case 1: return ChannelEdit.expandCompress(in, pct.get());
                default: return ChannelEdit.boostCut(in, delta.get());
            }
        });
    }

    private static String[] keyChoices(StyleProject p, String sec, int channel) {
        TreeSet<Integer> keys = new TreeSet<>();
        for (int s : sources(p, sec, channel)) keys.addAll(DrumSetup.keysUsed(p.getNotes(sec, s)));
        List<String> out = new ArrayList<>();
        out.add("Todas las notas");
        boolean drum = channel == 8 || channel == 9;
        for (int k : keys) out.add(drum ? k + " " + PianoKeysView.drumName(k) : noteName(k));
        return out.toArray(new String[0]);
    }

    private static int keyAt(StyleProject p, String sec, int channel, int index) {
        if (index <= 0) return -1;
        TreeSet<Integer> keys = new TreeSet<>();
        for (int s : sources(p, sec, channel)) keys.addAll(DrumSetup.keysUsed(p.getNotes(sec, s)));
        int i = 1;
        for (int k : keys) if (i++ == index) return k;
        return -1;
    }

    private static void velocity(StyleCreatorPanels.Ctx c) {
        Context x = c.context();
        StyleProject p = c.project();
        int nb = Math.max(1, p.getSectionBars(c.section()));
        LinearLayout o = col(x);
        Spinner mode = spin(x, "Accion", o, "Fijar a un valor (1-127)", "Sumar o restar", "Porcentaje (100 = igual)", "Humanizar (+/-)");
        Val value = new Val(x, o, "Valor", -100, 200, 100);
        Spinner key = spin(x, "Sonido", o, keyChoices(p, c.section(), c.channel()));
        Spinner b1 = spin(x, "Desde", o, bars(nb));
        Spinner b2 = spin(x, "Hasta", o, bars(nb));
        b2.setSelection(nb - 1);
        o.addView(lab(x, "Fijar: 1-127. Sumar: -100 a 100. Porcentaje: 0-200. Humanizar: 0-30. Con 'Todos los canales' el sonido se ignora."));
        run(c, "Velocity", o, (in, ch) -> {
            int bt = p.barTicks();
            int from = Math.min(b1.getSelectedItemPosition(), b2.getSelectedItemPosition()) * bt;
            int to = (Math.max(b1.getSelectedItemPosition(), b2.getSelectedItemPosition()) + 1) * bt;
            int k = keyAt(p, c.section(), c.channel(), key.getSelectedItemPosition());
            int m = mode.getSelectedItemPosition();
            if (m == 3) return ChannelEdit.humanize(in, Math.max(0, Math.min(30, value.get())), 1234L);
            return ChannelEdit.velocity(in, m, m == 1 ? Math.max(-100, Math.min(100, value.get())) : Math.max(0, value.get()), k, from, to);
        });
    }

    private static void barOps(StyleCreatorPanels.Ctx c) {
        Context x = c.context();
        StyleProject p = c.project();
        int nb = Math.max(1, p.getSectionBars(c.section()));
        LinearLayout o = col(x);
        Spinner mode = spin(x, "Accion", o, "Bar Copy: copiar un compas sobre otros", "Bar Clear: borrar compases");
        Spinner src = spin(x, "Compas a copiar (Bar Copy)", o, bars(nb));
        Spinner b1 = spin(x, "Destino / borrar desde", o, bars(nb));
        Spinner b2 = spin(x, "Hasta", o, bars(nb));
        b2.setSelection(nb - 1);
        run(c, "Compases", o, (in, ch) -> {
            int bt = p.barTicks(), len = len(p, c.section());
            int a = Math.min(b1.getSelectedItemPosition(), b2.getSelectedItemPosition()), z = Math.max(b1.getSelectedItemPosition(), b2.getSelectedItemPosition());
            if (mode.getSelectedItemPosition() == 0) return ChannelEdit.barCopyRange(in, src.getSelectedItemPosition(), a, z, bt, len);
            return ChannelEdit.barClear(in, a, z, bt);
        });
    }

    private static void removeEvent(StyleCreatorPanels.Ctx c) {
        Context x = c.context();
        StyleProject p = c.project();
        int nb = Math.max(1, p.getSectionBars(c.section()));
        String[] keys = keyChoices(p, c.section(), c.channel());
        if (keys.length < 2) { c.toast("Este canal no tiene notas en esta seccion."); return; }
        LinearLayout o = col(x);
        Spinner key = spin(x, "Sonido a quitar", o, Arrays.copyOfRange(keys, 1, keys.length));
        Spinner b1 = spin(x, "Desde", o, bars(nb));
        Spinner b2 = spin(x, "Hasta", o, bars(nb));
        b2.setSelection(nb - 1);
        o.addView(lab(x, "Con 'Todos los canales' se quita esa misma nota en todos."));
        run(c, "Quitar sonido", o, (in, ch) -> {
            int k = keyAt(p, c.section(), c.channel(), key.getSelectedItemPosition() + 1);
            int a = Math.min(b1.getSelectedItemPosition(), b2.getSelectedItemPosition()), z = Math.max(b1.getSelectedItemPosition(), b2.getSelectedItemPosition());
            return ChannelEdit.removeEvent(in, k, a, z, p.barTicks());
        });
    }

    // ---------- SFF Edit ----------
    private static byte[] table(StyleProject p, String sec, int src) {
        byte[] t = p.getControl(sec, src);
        return t != null ? t : Casm.defaultCtab(src);
    }

    private static void markSff2(StyleProject p) {
        for (StyleProject.Segment s : p.segments()) if ("SFF1".equals(s.name)) {
            s.name = "SFF2";
            s.markerText = new byte[] {'S', 'F', 'F', '2'};
            s.raw = null;
        }
    }

    private static void putTable(StyleProject p, String sec, int src, byte[] t) {
        if (SffEdit.isV2(t)) markSff2(p);
        p.setControl(sec, src, t);
    }

    static View sffPanel(StyleCreatorPanels.Ctx c) {
        Context x = c.context();
        StyleProject p = c.project();
        LinearLayout l = col(x);
        for (int s : sources(p, c.section(), c.channel())) {
            TextView t = lab(x, "Canal fuente " + (s + 1) + ": " + SffEdit.describe(table(p, c.section(), s)));
            l.addView(t);
        }
        l.addView(button(x, "Modo facil (Ritmo, Bajo, Acordes, Pad, Melodia)", v -> easy(c)));
        l.addView(button(x, "Modo experto (Source, NTR, NTT, RTR...)", v -> expert(c)));
        return l;
    }

    private static void easy(StyleCreatorPanels.Ctx c) {
        String[] items = {"Ritmo (Root Fixed + Bypass + Bass Off)", "Bajo", "Acordes", "Pad", "Melodia", "Todos los canales segun su papel"};
        new AlertDialog.Builder(c.context()).setTitle("Modo facil: " + StyleProject.CHANNEL_NAMES[c.channel() - 8])
                .setItems(items, (d, i) -> {
                    StyleProject p = c.project();
                    c.stopPlayback();
                    p.batch(() -> {
                        if (i < 5) {
                            for (int s : sources(p, c.section(), c.channel())) putTable(p, c.section(), s, SffEdit.easy(table(p, c.section(), s), i));
                        } else {
                            for (int ch = 8; ch < 16; ch++) for (int s : sources(p, c.section(), ch)) putTable(p, c.section(), s, SffEdit.easy(table(p, c.section(), s), ROLE_OF[ch - 8]));
                        }
                    });
                    c.changed();
                    c.toast("Listo. Toca \u25B6 para oir el resultado.");
                }).setNegativeButton("Cerrar", null).show();
    }

    private static void expert(StyleCreatorPanels.Ctx c) {
        Context x = c.context();
        StyleProject p = c.project();
        List<Integer> srcs = sources(p, c.section(), c.channel());
        final int[] cur = {srcs.get(0)};
        LinearLayout o = col(x);
        if (srcs.size() > 1) {
            String[] n = new String[srcs.size()];
            for (int i = 0; i < n.length; i++) n[i] = "Canal fuente " + (srcs.get(i) + 1);
            Spinner sp = spin(x, "Canal fuente a editar", o, n);
            sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override public void onItemSelected(AdapterView<?> a, View v, int pos, long id) { cur[0] = srcs.get(pos); }
                @Override public void onNothingSelected(AdapterView<?> a) { }
            });
        }
        byte[] t0 = table(p, c.section(), cur[0]);
        boolean v2 = SffEdit.isV2(t0);
        Spinner root = spin(x, "Source Root (tonica de lo grabado)", o, SffEdit.NOTE_NAMES);
        Spinner chord = spin(x, "Source Chord", o, Chords.CNAMES);
        root.setSelection(SffEdit.sourceRoot(t0));
        chord.setSelection(Math.min(Chords.CNAMES.length - 1, SffEdit.sourceChordType(t0)));
        CheckBox toV2 = new CheckBox(x);
        toV2.setText("Pasar a SFF2 (necesario para Guitar y las escalas nuevas)");
        toV2.setChecked(v2);
        toV2.setEnabled(!v2);
        o.addView(toV2);
        Spinner part = spin(x, "Tramo del teclado (SFF2)", o, "Todos", "Bajo", "Medio", "Alto");
        Spinner ntr = spin(x, "NTR", o, SffEdit.NTR_NAMES);
        Spinner ntt = spin(x, "NTT", o, SffEdit.NTT_NAMES_V2);
        CheckBox bass = new CheckBox(x);
        bass.setText("NTT Bass (reconoce acordes con bajo distinto)");
        o.addView(bass);
        Spinner hk = spin(x, "High Key", o, SffEdit.NOTE_NAMES);
        Val low = new Val(x, o, "Note Limit - nota mas baja", 0, 127, 0);
        Val high = new Val(x, o, "Note Limit - nota mas alta", 0, 127, 127);
        Spinner rtr = spin(x, "RTR", o, SffEdit.RTR_NAMES);
        Spinner tr = spin(x, "Acorde de prueba (para Probar)", o, Chords.TONALITIES);
        Spinner tt = spin(x, null, o, Chords.CNAMES);
        tt.setSelection(8);

        Runnable fillNtt = () -> {
            boolean useV2 = SffEdit.isV2(table(p, c.section(), cur[0])) || toV2.isChecked() || ntr.getSelectedItemPosition() == SffEdit.GUITAR;
            String[] names = ntr.getSelectedItemPosition() == SffEdit.GUITAR ? SffEdit.NTT_NAMES_GUITAR : useV2 ? SffEdit.NTT_NAMES_V2 : SffEdit.NTT_NAMES_V1;
            int keep = ntt.getSelectedItemPosition();
            ntt.setAdapter(new ArrayAdapter<>(x, android.R.layout.simple_spinner_dropdown_item, names));
            ntt.setSelection(Math.max(0, Math.min(names.length - 1, keep)));
            bass.setEnabled(useV2);
        };
        Runnable load = () -> {
            byte[] t = table(p, c.section(), cur[0]);
            int idx = SffEdit.isV2(t) ? Math.max(0, part.getSelectedItemPosition() - 1) : 0;
            if (SffEdit.isV2(t) && part.getSelectedItemPosition() == 0) idx = 1;
            SffEdit.Part pt = SffEdit.part(t, idx);
            ntr.setSelection(Math.min(2, pt.ntr));
            fillNtt.run();
            ntt.setSelection(Math.max(0, Math.min(ntt.getAdapter().getCount() - 1, pt.ntt)));
            bass.setChecked(pt.bass);
            hk.setSelection(Math.min(11, pt.highKey));
            low.set(pt.low);
            high.set(pt.high);
            rtr.setSelection(Math.min(5, pt.rtr));
        };
        load.run();
        AdapterView.OnItemSelectedListener refill = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> a, View v, int pos, long id) { fillNtt.run(); }
            @Override public void onNothingSelected(AdapterView<?> a) { }
        };
        ntr.setOnItemSelectedListener(refill);
        toV2.setOnCheckedChangeListener((b, on) -> fillNtt.run());
        part.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> a, View v, int pos, long id) { load.run(); }
            @Override public void onNothingSelected(AdapterView<?> a) { }
        });

        o.addView(lab(x, "Regla de Yamaha para el ritmo: Root Fixed + Bypass + Bass Off. High Key solo cuenta con Root Trans."));
        ScrollView sv = new ScrollView(x);
        sv.addView(o);

        // construye la tabla nueva a partir de lo que muestra la pantalla
        java.util.function.Function<StyleProject, byte[]> build = proj -> {
            byte[] t = table(proj, c.section(), cur[0]);
            boolean want2 = SffEdit.isV2(t) || toV2.isChecked() || ntr.getSelectedItemPosition() == SffEdit.GUITAR;
            if (want2 && !SffEdit.isV2(t)) t = SffEdit.toV2(t);
            t = SffEdit.setSource(t, root.getSelectedItemPosition(), chord.getSelectedItemPosition());
            SffEdit.Part pt = new SffEdit.Part();
            pt.ntr = ntr.getSelectedItemPosition();
            pt.ntt = ntt.getSelectedItemPosition();
            pt.bass = bass.isChecked();
            pt.highKey = hk.getSelectedItemPosition();
            pt.low = low.get();
            pt.high = high.get();
            pt.rtr = rtr.getSelectedItemPosition();
            if (!SffEdit.isV2(t)) return SffEdit.setPart(t, 0, pt);
            int which = part.getSelectedItemPosition();
            return which == 0 ? SffEdit.setAllParts(t, pt) : SffEdit.setPart(t, which - 1, pt);
        };

        AlertDialog d = new AlertDialog.Builder(x).setTitle("SFF Edit: " + StyleProject.CHANNEL_NAMES[c.channel() - 8]).setView(sv)
                .setPositiveButton("Aplicar", null).setNeutralButton("Probar", null).setNegativeButton("Cerrar", null).create();
        d.setOnDismissListener(di -> stop(c.synth()));
        d.show();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            stop(c.synth());
            c.stopPlayback();
            putTable(p, c.section(), cur[0], build.apply(p));
            c.changed();
            c.toast("Tabla guardada. Deshacer esta disponible abajo.");
            d.dismiss();
        });
        d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            if (preview != null && preview.isPlaying()) { stop(c.synth()); return; }
            c.stopPlayback();
            StyleProject tmp = cloneOf(p);
            putTable(tmp, c.section(), cur[0], build.apply(tmp));
            preview = new StylePreview(c.synth());
            preview.setChord(tr.getSelectedItemPosition(), tt.getSelectedItemPosition());
            String err = preview.start(tmp, c.section(), c.context());
            if (err != null) c.toast(err);
        });
    }

    // ---------- Drum Setup ----------
    static View settingsPanel(StyleCreatorPanels.Ctx c) {
        LinearLayout l = col(c.context());
        l.addView(button(c.context(), "Drum Setup (sonidos de la bateria)", v -> drumSetup(c)));
        l.addView(button(c.context(), "One Touch Settings (voces del teclado)", v -> ots(c)));
        l.addView(button(c.context(), "Guia rapida de uso", v -> guide(c)));
        return l;
    }

    private static void drumSetup(StyleCreatorPanels.Ctx c) {
        Context x = c.context();
        StyleProject p = c.project();
        int ch = (c.channel() == 8 || c.channel() == 9) ? c.channel() : 9;
        TreeSet<Integer> keys = new TreeSet<>();
        for (int s : sources(p, c.section(), ch)) keys.addAll(DrumSetup.keysUsed(p.getNotes(c.section(), s)));
        if (keys.isEmpty()) { c.toast("No hay sonidos de bateria en " + c.section() + " (canal " + StyleProject.CHANNEL_NAMES[ch - 8] + ")."); return; }
        final List<Integer> list = new ArrayList<>(keys);
        String[] names = new String[list.size()];
        for (int i = 0; i < names.length; i++) names[i] = list.get(i) + " " + PianoKeysView.drumName(list.get(i));
        String[] all = new String[61];
        for (int k = 27; k <= 87; k++) all[k - 27] = k + " " + PianoKeysView.drumName(k);

        LinearLayout o = col(x);
        o.addView(lab(x, "Canal: " + StyleProject.CHANNEL_NAMES[ch - 8] + " | Seccion: " + c.section()));
        Spinner sound = spin(x, "Sonido", o, names);
        Spinner newSound = spin(x, "Cambiar instrumento por", o, all);
        CheckBox every = new CheckBox(x);
        every.setText("En todas las secciones del estilo");
        o.addView(every);
        o.addView(button(x, "Cambiar instrumento", v -> {
            int from = list.get(sound.getSelectedItemPosition()), to = 27 + newSound.getSelectedItemPosition();
            c.stopPlayback();
            p.batch(() -> {
                for (String sec : every.isChecked() ? p.sectionNames() : Collections.singletonList(c.section())) {
                    int len = len(p, sec);
                    for (int s : sources(p, sec, ch)) {
                        List<Note> in = p.getNotes(sec, s);
                        if (!in.isEmpty()) p.setNotes(sec, s, DrumSetup.changeInstrument(in, from, to, len));
                    }
                }
            });
            c.changed();
            c.toast("Cambiado. Se oye en la vista previa.");
        }));
        Val vol = new Val(x, o, "Volumen del sonido % (100 = igual)", 0, 200, 100);
        o.addView(button(x, "Aplicar volumen", v -> {
            int key = list.get(sound.getSelectedItemPosition());
            c.stopPlayback();
            p.batch(() -> {
                for (String sec : every.isChecked() ? p.sectionNames() : Collections.singletonList(c.section())) {
                    for (int s : sources(p, sec, ch)) {
                        List<Note> in = p.getNotes(sec, s);
                        if (!in.isEmpty()) p.setNotes(sec, s, DrumSetup.level(in, key, vol.get()));
                    }
                }
            });
            c.changed();
            c.toast("Volumen aplicado a la velocidad de las notas.");
        }));
        TextView warn = lab(x, "Paneo, tono, filtro y efectos de cada sonido se guardan dentro del .STY para un teclado Yamaha. "
                + "La vista previa de la app NO los aplica: solo tiene un kit y un nivel por canal.");
        o.addView(warn);
        Val pan = new Val(x, o, "Paneo (0 izq, 64 centro, 127 der)", 0, 127, 64);
        Val pitch = new Val(x, o, "Tono (-24 a +24 semitonos)", -24, 24, 0);
        Val cut = new Val(x, o, "Filtro (0-127, 64 = sin cambio)", 0, 127, 64);
        Val rev = new Val(x, o, "Envio a reverb", 0, 127, 40);
        Val cho = new Val(x, o, "Envio a chorus", 0, 127, 0);
        Runnable loadVals = () -> {
            int key = list.get(sound.getSelectedItemPosition());
            int g;
            if ((g = DrumSetup.get(p, key, DrumSetup.P_PAN)) >= 0) pan.set(g); else pan.set(64);
            if ((g = DrumSetup.get(p, key, DrumSetup.P_PITCH)) >= 0) pitch.set(g - 64); else pitch.set(0);
            if ((g = DrumSetup.get(p, key, DrumSetup.P_CUTOFF)) >= 0) cut.set(g); else cut.set(64);
            if ((g = DrumSetup.get(p, key, DrumSetup.P_REVERB)) >= 0) rev.set(g); else rev.set(40);
            if ((g = DrumSetup.get(p, key, DrumSetup.P_CHORUS)) >= 0) cho.set(g); else cho.set(0);
        };
        loadVals.run();
        sound.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> a, View v, int pos, long id) { loadVals.run(); }
            @Override public void onNothingSelected(AdapterView<?> a) { }
        });
        o.addView(button(x, "Guardar para el teclado Yamaha", v -> {
            int key = list.get(sound.getSelectedItemPosition());
            p.batch(() -> {
                DrumSetup.set(p, key, DrumSetup.P_PAN, pan.get());
                DrumSetup.set(p, key, DrumSetup.P_PITCH, pitch.get() + 64);
                DrumSetup.set(p, key, DrumSetup.P_CUTOFF, cut.get());
                DrumSetup.set(p, key, DrumSetup.P_REVERB, rev.get());
                DrumSetup.set(p, key, DrumSetup.P_CHORUS, cho.get());
            });
            c.changed();
            c.toast("Guardado en el estilo (no se oye en la app).");
        }));
        ScrollView sv = new ScrollView(x);
        sv.addView(o);
        new AlertDialog.Builder(x).setTitle("Drum Setup").setView(sv).setNegativeButton("Cerrar", null).show();
    }

    // ---------- One Touch Settings ----------
    private static void ots(StyleCreatorPanels.Ctx c) {
        Context x = c.context();
        StyleProject p = c.project();
        String[] voices = x.getResources().getStringArray(net.duceng.xsynth.R.array.preset_instruments);
        String[] vlist = new String[voices.length + 1];
        vlist[0] = "(sin cambiar)";
        System.arraycopy(voices, 0, vlist, 1, voices.length);
        LinearLayout o = col(x);
        Spinner which = spin(x, "One Touch Setting", o, "OTS 1 (Main A)", "OTS 2 (Main B)", "OTS 3 (Main C)", "OTS 4 (Main D)");
        which.setSelection(Math.max(0, Math.min(3, c.section().startsWith("Main") && c.section().length() >= 6 ? c.section().charAt(5) - 'A' : 0)));
        Spinner part = spin(x, "Parte del teclado", o, OtsWriter.PART_NAMES);
        Spinner voice = spin(x, "Voz (GM)", o, vlist);
        CheckBox on = new CheckBox(x);
        on.setText("Parte encendida");
        o.addView(on);
        Val vol = new Val(x, o, "Volumen", 0, 127, 100);
        Val rev = new Val(x, o, "Reverb", 0, 127, 40);
        Val cho = new Val(x, o, "Chorus", 0, 127, 0);
        final TextView state = lab(x, "");
        o.addView(state);
        Runnable show = () -> {
            List<OtsReader.Ots> all = p.getOts();
            int wi = which.getSelectedItemPosition();
            if (wi >= all.size()) { state.setText("Este OTS aun no existe: se crea al guardar."); on.setChecked(part.getSelectedItemPosition() != 2); return; }
            OtsReader.Part pt = all.get(wi).part(part.getSelectedItemPosition());
            state.setText(pt.hasVoice() ? "Ahora: programa " + (pt.prog + 1) + (pt.msb > 0 ? " (voz Yamaha banco " + pt.msb + ")" : "") : "Ahora: sin voz definida");
            on.setChecked(pt.on != 0);
            if (pt.vol >= 0) vol.set(pt.vol);
            if (pt.reverb >= 0) rev.set(pt.reverb);
            if (pt.chorus >= 0) cho.set(pt.chorus);
        };
        show.run();
        AdapterView.OnItemSelectedListener l = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> a, View v, int pos, long id) { show.run(); }
            @Override public void onNothingSelected(AdapterView<?> a) { }
        };
        which.setOnItemSelectedListener(l);
        part.setOnItemSelectedListener(l);
        o.addView(lab(x, "Solo cambia lo que pongas aqui; lo demas del OTS queda igual. Si eliges una voz GM, se guarda con banco 0."));
        ScrollView sv = new ScrollView(x);
        sv.addView(o);
        AlertDialog d = new AlertDialog.Builder(x).setTitle("One Touch Settings").setView(sv)
                .setPositiveButton("Guardar en el estilo", null).setNegativeButton("Cerrar", null).create();
        d.show();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            OtsReader.Part nv = new OtsReader.Part();
            int vi = voice.getSelectedItemPosition();
            if (vi > 0) { nv.msb = 0; nv.lsb = 0; nv.prog = vi - 1; }
            nv.vol = vol.get(); nv.reverb = rev.get(); nv.chorus = cho.get();
            nv.on = on.isChecked() ? 1 : 0;
            byte[] body = OtsWriter.setPart(p.getOtsBody(), which.getSelectedItemPosition(), part.getSelectedItemPosition(), nv);
            p.setOtsBody(body);
            c.changed();
            c.toast("OTS guardado en el estilo.");
            show.run();
        });
    }

    private static void guide(StyleCreatorPanels.Ctx c) {
        String t = "1. Pistas: toca una fila para elegir el canal. M silencia, S deja solo ese canal.\n"
                + "2. Editar > Grabar y editar notas: graba, dibuja y cuantiza.\n"
                + "3. Editar > Assembly: trae canales de otros ritmos.\n"
                + "4. Editar > Channel Edit: swing, acentos, velocidad, copiar o borrar compases. Escuchar antes de Aplicar.\n"
                + "5. Editar > SFF Edit: como se transpone el canal al cambiar de acorde. Modo facil: un boton por papel.\n"
                + "6. Ajustes > Drum Setup y One Touch Settings.\n"
                + "7. Guardar crea una copia; el original nunca se pisa. Cada cambio se puede deshacer.\n"
                + "Si algo suena mal con los acordes, abre SFF Edit y usa Modo facil en ese canal.";
        new AlertDialog.Builder(c.context()).setTitle("Guia rapida").setMessage(t).setPositiveButton("OK", null).show();
    }
}
