package net.duceng.xmidi.stylecreator;

import android.app.AlertDialog;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.util.*;
import android.widget.ListView;
import net.duceng.xsynth.Synth;

/** Pantallas de Assembly y menus del mezclador (Turno 3). */
final class AssemblyUi {
    private static StylePreview preview;
    private AssemblyUi() {}

    static void stop(Synth synth) {
        if (preview == null) return;
        preview.stop();
        preview = null;
        for (int c = 8; c < 16; c++) synth.setMute(c, false);
    }

    private static void list(StyleCreatorPanels.Ctx c, String title, List<String> items, java.util.function.IntConsumer ok) {
        new AlertDialog.Builder(c.context()).setTitle(title)
                .setItems(items.toArray(new String[0]), (d, i) -> ok.accept(i)).show();
    }

    private static void find(File dir, int depth, List<File> out) {
        File[] fs = dir.listFiles();
        if (fs != null) for (File f : fs) {
            if (f.isDirectory() && depth < 2) find(f, depth + 1, out);
            else if (f.getName().toLowerCase().endsWith(".sty")) out.add(f);
        }
    }

    private static StyleProject clone(StyleProject p) {
        try { return StyleProject.parse(p.toBytes()); } catch (IOException e) { throw new IllegalStateException(e); }
    }

    static View panel(StyleCreatorPanels.Ctx c) {
        LinearLayout l = new LinearLayout(c.context());
        l.setOrientation(LinearLayout.VERTICAL);
        String[] names = {"Traer canales de otro ritmo", "Rellenar secciones vac\u00edas", "\u00bfDe d\u00f3nde viene cada canal?"};
        for (int i = 0; i < names.length; i++) {
            final int k = i;
            Button b = new Button(c.context());
            b.setText(names[i]);
            b.setOnClickListener(v -> { if (k == 2) table(c); else pickStyle(c, k == 1); });
            l.addView(b);
        }
        return l;
    }

    static String name(StyleCreatorPanels.Ctx c, int ch) {
        String n = c.project().info.get("n|" + ch);
        return n != null ? n : StyleProject.CHANNEL_NAMES[ch - 8];
    }

    static String voiceName(StyleCreatorPanels.Ctx c, int ch) {
        List<Integer> src = Assembly.sources(c.project(), c.section(), ch);
        int s = src.isEmpty() ? ch : src.get(0);
        int prog = Assembly.value(c.project(), c.section(), s, -1, 0);
        if (Assembly.drums(ch)) return c.synth().drumLabel(prog, c.context().getResources().getStringArray(net.duceng.xsynth.R.array.preset_drums));
        String[] all = c.context().getResources().getStringArray(net.duceng.xsynth.R.array.preset_instruments);
        int msb = Assembly.value(c.project(), c.section(), s, 0, 0);
        return (prog < all.length ? all[prog] : "Programa " + (prog + 1)) + (msb > 0 ? " (voz Yamaha " + msb + ")" : "");
    }

    static void voice(StyleCreatorPanels.Ctx c, int ch) {
        if (Assembly.drums(ch)) {
            String[] kits = c.synth().drumKitNames(c.context().getResources().getStringArray(net.duceng.xsynth.R.array.preset_drums));
            list(c, "Kit de bater\u00eda", Arrays.asList(kits), i -> {
                Assembly.voice(c.project(), c.section(), ch, 127, 0, c.synth().drumKitPreset(i, 8));
                c.changed();
            });
            return;
        }
        String[] groups = c.context().getResources().getStringArray(net.duceng.xsynth.R.array.preset_groups);
        String[] all = c.context().getResources().getStringArray(net.duceng.xsynth.R.array.preset_instruments);
        list(c, "Categor\u00eda", Arrays.asList(groups), g -> {
            List<String> names = new ArrayList<>();
            for (int i = g * 8; i < Math.min(all.length, g * 8 + 8); i++) names.add(all[i]);
            list(c, groups[g], names, k -> tryVoice(c, ch, g * 8 + k, names.get(k)));
        });
    }

    private static void tryVoice(StyleCreatorPanels.Ctx c, int ch, int prog, String title) {
        c.synth().playRouteTest(prog, ch == 10 ? 40 : 60);
        new AlertDialog.Builder(c.context()).setTitle(title)
                .setPositiveButton("Usar", (d, w) -> { Assembly.voice(c.project(), c.section(), ch, 0, 0, prog); c.changed(); })
                .setNeutralButton("Otra", (d, w) -> voice(c, ch))
                .setNegativeButton("Cancelar", null).show();
    }

    private static void rename(StyleCreatorPanels.Ctx c, int ch) {
        EditText e = new EditText(c.context());
        e.setText(name(c, ch));
        new AlertDialog.Builder(c.context()).setTitle("Nombre (solo en esta app)").setView(e)
                .setPositiveButton("OK", (d, w) -> {
                    String n = e.getText().toString().trim();
                    if (n.isEmpty()) c.project().info.remove("n|" + ch);
                    else c.project().info.put("n|" + ch, n);
                    c.changed();
                }).setNegativeButton("Cancelar", null).show();
    }

    private static void table(StyleCreatorPanels.Ctx c) {
        StringBuilder t = new StringBuilder();
        for (int ch = 8; ch < 16; ch++) {
            String o = c.project().info.get(c.section() + "|" + ch);
            if (o == null) o = Assembly.hasNotes(c.project(), c.section(), ch) ? "este estilo" : "vac\u00edo";
            t.append(name(c, ch)).append(": ").append(o).append('\n');
        }
        new AlertDialog.Builder(c.context()).setTitle(c.section()).setMessage(t).setPositiveButton("OK", null).show();
    }

    static void info(StyleProject p, File sty, boolean save) {
        File f = new File(sty.getPath() + ".origen");
        Properties pr = new Properties();
        try {
            if (save) {
                pr.putAll(p.info);
                try (OutputStream o = new FileOutputStream(f)) { pr.store(o, "Style Creator"); }
            } else if (f.isFile()) {
                try (InputStream in = new FileInputStream(f)) { pr.load(in); }
                for (String k : pr.stringPropertyNames()) p.info.put(k, pr.getProperty(k));
            }
        } catch (IOException ignored) { }
    }

    /** Lista de ritmos con buscador; mantener pulsado marca favorito. */
    private static void pickStyle(StyleCreatorPanels.Ctx c, boolean fill) {
        android.content.SharedPreferences pref = c.context().getSharedPreferences("style_creator", 0);
        Set<String> fav = new HashSet<>(pref.getStringSet("fav", new HashSet<String>()));
        List<File> files = new ArrayList<>();
        find(new File(Synth.PATH_STY), 0, files);
        Collections.sort(files, (x, y) -> {
            int d = Boolean.compare(fav.contains(y.getName()), fav.contains(x.getName()));
            return d != 0 ? d : x.getName().compareToIgnoreCase(y.getName());
        });
        List<String> names = new ArrayList<>();
        names.add("Este estilo");
        for (File f : files) names.add((fav.contains(f.getName()) ? "\u2605 " : "") + f.getName());
        LinearLayout l = new LinearLayout(c.context());
        l.setOrientation(LinearLayout.VERTICAL);
        EditText q = new EditText(c.context());
        q.setHint("Buscar (mant\u00e9n pulsado = favorito)");
        q.setSingleLine(true);
        ListView lv = new ListView(c.context());
        ArrayAdapter<String> ad = new ArrayAdapter<>(c.context(), android.R.layout.simple_list_item_1, new ArrayList<>(names));
        lv.setAdapter(ad);
        l.addView(q);
        l.addView(lv);
        q.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int n) { }
            public void onTextChanged(CharSequence s, int a, int b, int n) { ad.getFilter().filter(s); }
            public void afterTextChanged(android.text.Editable s) { }
        });
        AlertDialog dlg = new AlertDialog.Builder(c.context()).setTitle("1. Ritmo de origen").setView(l).show();
        lv.setOnItemLongClickListener((p, v, pos, id) -> {
            int i = names.indexOf(ad.getItem(pos));
            if (i > 0) {
                String n = files.get(i - 1).getName();
                if (!fav.remove(n)) fav.add(n);
                pref.edit().putStringSet("fav", fav).apply();
                dlg.dismiss();
                pickStyle(c, fill);
            }
            return true;
        });
        lv.setOnItemClickListener((p, v, pos, id) -> {
            int i = names.indexOf(ad.getItem(pos));
            dlg.dismiss();
            try {
                StyleProject src;
                if (i == 0) src = clone(c.project());
                else {
                    File f = files.get(i - 1);
                    byte[] data = new byte[(int) f.length()];
                    try (DataInputStream in = new DataInputStream(new FileInputStream(f))) { in.readFully(data); }
                    src = StyleProject.parse(data);
                }
                if (fill) {
                    int n = Assembly.fill(c.project(), src).size();
                    c.changed();
                    c.toast("Secciones rellenadas: " + n);
                    return;
                }
                String from0 = i == 0 ? "este estilo" : files.get(i - 1).getName();
                src.info.put("file", from0);
                List<String> secs = src.sectionNames();
                list(c, "2. Secci\u00F3n de origen", secs, k -> pickChannels(c, src, secs.get(k)));
            } catch (Throwable t) { c.toast("No se pudo abrir: " + t.getMessage()); }
        });
    }

    private static void pickChannels(StyleCreatorPanels.Ctx c, StyleProject src, String from) {
        List<Integer> chs = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (int d = 8; d < 16; d++) if (Assembly.hasNotes(src, from, d)) { chs.add(d); names.add(StyleProject.CHANNEL_NAMES[d - 8]); }
        boolean[] on = new boolean[chs.size()];
        new AlertDialog.Builder(c.context()).setTitle("3. Canales a copiar a " + c.section())
                .setMultiChoiceItems(names.toArray(new String[0]), on, (d, i, v) -> on[i] = v)
                .setPositiveButton("Seguir", (d, w) -> {
                    List<int[]> pairs = new ArrayList<>();
                    for (int i = 0; i < on.length; i++) if (on[i]) pairs.add(new int[]{chs.get(i), chs.get(i)});
                    if (pairs.isEmpty()) return;
                    if (pairs.size() > 1) { confirm(c, src, from, pairs.toArray(new int[0][])); return; }
                    int f = pairs.get(0)[0];
                    List<Integer> to = new ArrayList<>();
                    List<String> toNames = new ArrayList<>();
                    for (int t = 8; t < 16; t++) if (Assembly.drums(t) == Assembly.drums(f)) { to.add(t); toNames.add(StyleProject.CHANNEL_NAMES[t - 8]); }
                    list(c, "4. Canal de destino", toNames, k -> confirm(c, src, from, new int[][]{{f, to.get(k)}}));
                }).setNegativeButton("Cancelar", null).show();
    }

    private static void confirm(StyleCreatorPanels.Ctx c, StyleProject src, String from, int[][] pairs) {
        String sec = c.section();
        int[] a = src.getTimeSig(), b = c.project().getTimeSig();
        String title = a[0] == b[0] && a[1] == b[1] ? "Copiar a " + sec : "Ojo: comp\u00E1s distinto " + a[0] + "/" + a[1];
        AlertDialog d = new AlertDialog.Builder(c.context()).setTitle(title)
                .setItems(new String[]{"\u25B6 Escuchar solo", "\u25B6 Escuchar con la mezcla", "\u2714 Copiar"}, (x, i) -> {
                    stop(c.synth());
                    if (i == 2) {
                        int n = Assembly.copy(c.project(), src, from, sec, pairs);
                        for (int[] p : pairs) if (Assembly.hasNotes(src, from, p[0]))
                            c.project().info.put(sec + "|" + p[1], src.info.get("file") + " \u00b7 " + from + " \u00b7 " + StyleProject.CHANNEL_NAMES[p[0] - 8]);
                        c.changed();
                        c.toast("Canales copiados: " + n);
                        return;
                    }
                    c.stopPlayback();
                    StyleProject tmp = clone(c.project());
                    Assembly.copy(tmp, src, from, sec, pairs);
                    for (int ch = 8; ch < 16; ch++) {
                        boolean mine = false;
                        for (int[] p : pairs) mine |= p[1] == ch;
                        c.synth().setMute(ch, i == 0 && !mine);
                    }
                    preview = new StylePreview(c.synth());
                    String err = preview.start(tmp, sec, c.context());
                    if (err != null) c.toast(err);
                    confirm(c, src, from, pairs);
                }).setNegativeButton("Cancelar", (x, w) -> stop(c.synth())).create();
        d.setOnCancelListener(x -> stop(c.synth()));
        d.show();
    }

    static void fx(StyleCreatorPanels.Ctx c, int ch) {
        LinearLayout l = new LinearLayout(c.context());
        l.setOrientation(LinearLayout.VERTICAL);
        List<Integer> src = Assembly.sources(c.project(), c.section(), ch);
        int first = src.isEmpty() ? ch : src.get(0);
        for (int cc : new int[]{91, 93}) {
            TextView t = new TextView(c.context());
            t.setText(cc == 91 ? "Reverb" : "Chorus");
            SeekBar s = new SeekBar(c.context());
            s.setMax(127);
            s.setProgress(Assembly.value(c.project(), c.section(), first, cc, cc == 91 ? 40 : 0));
            s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar b, int p, boolean u) { if (u) c.synth().setCC(ch, cc, p); }
                public void onStartTrackingTouch(SeekBar b) { }
                public void onStopTrackingTouch(SeekBar b) { Assembly.mix(c.project(), c.section(), ch, cc, b.getProgress()); c.changed(); }
            });
            l.addView(t);
            l.addView(s);
        }
        new AlertDialog.Builder(c.context()).setTitle("Fx - " + StyleProject.CHANNEL_NAMES[ch - 8]).setView(l).setPositiveButton("OK", null).show();
    }

    static void menu(StyleCreatorPanels.Ctx c, int ch) {
        String sec = c.section();
        list(c, StyleProject.CHANNEL_NAMES[ch - 8], Arrays.asList("Duplicar en otro canal", "Copiar a otra secci\u00F3n", "Vaciar canal", "Cambiar voz", "Renombrar"), i -> {
            if (i == 3) { voice(c, ch); return; }
            if (i == 4) { rename(c, ch); return; }
            if (i == 2) { Assembly.clear(c.project(), sec, ch); c.changed(); return; }
            List<String> names = new ArrayList<>();
            List<Integer> chs = new ArrayList<>();
            if (i == 0) {
                for (int t = 8; t < 16; t++) if (t != ch && Assembly.drums(t) == Assembly.drums(ch)) { chs.add(t); names.add(StyleProject.CHANNEL_NAMES[t - 8] + " (reemplaza)"); }
            } else {
                for (String n : StyleProject.CANON) if (!n.equals(sec)) names.add(n);
            }
            list(c, "Destino", names, k -> {
                Assembly.copy(c.project(), clone(c.project()), sec, i == 0 ? sec : names.get(k), new int[][]{{ch, i == 0 ? chs.get(k) : ch}});
                c.changed();
            });
        });
    }
}
