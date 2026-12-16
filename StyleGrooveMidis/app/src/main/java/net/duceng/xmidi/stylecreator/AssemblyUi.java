package net.duceng.xmidi.stylecreator;

import android.app.AlertDialog;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.util.*;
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
        Button b = new Button(c.context());
        b.setText("Traer canales de otro ritmo");
        b.setOnClickListener(v -> pickStyle(c));
        return b;
    }

    private static void pickStyle(StyleCreatorPanels.Ctx c) {
        List<File> files = new ArrayList<>();
        find(new File(Synth.PATH_STY), 0, files);
        Collections.sort(files);
        List<String> names = new ArrayList<>();
        names.add("Este estilo");
        for (File f : files) names.add(f.getName());
        list(c, "1. Ritmo de origen", names, i -> {
            try {
                StyleProject src;
                if (i == 0) src = clone(c.project());
                else {
                    File f = files.get(i - 1);
                    byte[] data = new byte[(int) f.length()];
                    try (DataInputStream in = new DataInputStream(new FileInputStream(f))) { in.readFully(data); }
                    src = StyleProject.parse(data);
                }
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
        list(c, StyleProject.CHANNEL_NAMES[ch - 8], Arrays.asList("Duplicar en otro canal", "Copiar a otra secci\u00F3n", "Vaciar canal"), i -> {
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
