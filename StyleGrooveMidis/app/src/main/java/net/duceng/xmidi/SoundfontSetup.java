package net.duceng.xmidi;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import net.duceng.xmidi.ui.Fx;
import net.duceng.xsynth.Synth;
import org.json.JSONArray;

/* JADX INFO: loaded from: classes4.dex */
public class SoundfontSetup extends Activity {
    static final String PREF_DECLINED = "sf_prompt_declined";
    private static final int REQ_PICK = 4711;
    private final TextView[] marks = new TextView[2];
    static final String[] KEYS = {"sx700", "tyros"};
    static final String[] TITLES = {"Yamaha SX700", "Yamaha Tyros 4"};
    static final String[] DEFAULT_NAMES = {"Yamaha_SX700.sf2", "Yamaha_Tyros4.sf2"};
    static final String[] LINKS = {"https://drive.usercontent.google.com/download?id=10EzjBIosJ5a6q17Wa5-xX6mVAwwuLpUZ&export=download&authuser=0", "https://drive.usercontent.google.com/download?id=1fNkSjXuVInBwjgPl_SvIYf3HWfceet-S&export=download"};

    static String findName(int i) {
        File[] files = new File(Synth.PATH_FONT).listFiles();
        if (files != null) {
            for (File f : files) {
                String n = f.getName().toLowerCase().replace(" ", "").replace("_", "").replace("-", "");
                if ((n.endsWith(".sf2") || n.endsWith(".sf3")) && n.contains(KEYS[i])) {
                    return f.getName();
                }
            }
            return null;
        }
        return null;
    }

    static void autoSelect(Context c, boolean force) {
        try {
            String sx = findName(0);
            String ty = findName(1);
            if (sx != null && ty != null) {
                SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(c);
                if (!force && sp.getBoolean("sf_yamaha_auto", false)) {
                    return;
                }
                LinkedHashSet<String> set = new LinkedHashSet<>();
                try {
                    JSONArray ja = new JSONArray(sp.getString(Settings.SYNTH_SFONTS, "[]"));
                    for (int i = 0; i < ja.length(); i++) {
                        set.add(ja.getString(i));
                    }
                } catch (Exception e) {
                }
                set.add(sx);
                set.add(ty);
                sp.edit().putString(Settings.SYNTH_SFONTS, new JSONArray((Collection) set).toString()).putString(Settings.SYNTH_SFONT_DEFAULT, sx).putString("synth_sfont_second", ty).putBoolean("sf_yamaha_auto", true).commit();
                Synth synth = Synth.getInstance();
                if (synth != null && synth.isInited()) {
                    File f = new File(Synth.PATH_FONT, sx);
                    int idx = synth.getSFonts().indexOfValue(f);
                    if (idx < 0) {
                        synth.loadSFont(f);
                        idx = synth.getSFonts().indexOfValue(f);
                    }
                    if (idx >= 0) {
                        int id = synth.getSFonts().keyAt(idx);
                        for (int ch = 0; ch < 16; ch++) {
                            synth.setSFont(ch, id);
                        }
                    }
                    synth.setFallbackByName(ty);
                }
            }
        } catch (Exception e2) {
        }
    }

    static boolean[] present(Context c) {
        boolean[] r = new boolean[2];
        File[] files = new File(Synth.PATH_FONT).listFiles();
        if (files != null) {
            for (File f : files) {
                String n = f.getName().toLowerCase().replace(" ", "").replace("_", "").replace("-", "");
                if (n.endsWith(".sf2") || n.endsWith(".sf3")) {
                    for (int i = 0; i < 2; i++) {
                        if (n.contains(KEYS[i])) {
                            r[i] = true;
                        }
                    }
                }
            }
        }
        return r;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        float d = getResources().getDisplayMetrics().density;
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(-15591910);
        LinearLayout linearLayout = new LinearLayout(this);
        int i = 1;
        linearLayout.setOrientation(1);
        int pad = (int) (20.0f * d);
        linearLayout.setPadding(pad, pad, pad, pad);
        scrollView.addView(linearLayout);
        TextView title = new TextView(this);
        title.setText("Soundfonts recomendados");
        title.setTextColor(Fx.GOLD);
        title.setTextSize(22.0f);
        linearLayout.addView(title);
        TextView sub = new TextView(this);
        sub.setText("Descarga los dos archivos (se abren en el navegador) y luego pulsa IMPORTAR para elegirlos desde tu almacenamiento.");
        sub.setTextColor(-3355444);
        float f = 14.0f;
        sub.setTextSize(14.0f);
        sub.setPadding(0, (int) (6.0f * d), 0, (int) (d * 14.0f));
        linearLayout.addView(sub);
        int i2 = 0;
        while (i2 < 2) {
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setPadding(0, (int) (d * 8.0f), 0, (int) (8.0f * d));
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(i);
            TextView name = new TextView(this);
            name.setText(TITLES[i2]);
            name.setTextColor(-1);
            name.setTextSize(17.0f);
            col.addView(name);
            TextView link = new TextView(this);
            link.setText("Descargar (abrir en el navegador)");
            link.setTextColor(-14043402);
            link.setTextSize(f);
            link.setPaintFlags(link.getPaintFlags() | 8);
            final String url = LINKS[i2];
            link.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.SoundfontSetup.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    try {
                        SoundfontSetup.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));
                    } catch (Exception e) {
                        Toast.makeText(SoundfontSetup.this, "No se pudo abrir el navegador", 0).show();
                    }
                }
            });
            col.addView(link);
            linearLayout2.addView(col, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView mark = new TextView(this);
            mark.setTextSize(28.0f);
            mark.setTextColor(-11751600);
            this.marks[i2] = mark;
            linearLayout2.addView(mark);
            linearLayout.addView(linearLayout2);
            i2++;
            pad = pad;
            i = 1;
            f = 14.0f;
        }
        Button imp = new Button(this);
        imp.setText("IMPORTAR");
        imp.setTextColor(-15591910);
        imp.setBackgroundColor(Fx.GOLD);
        imp.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.SoundfontSetup.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent i3 = new Intent("android.intent.action.OPEN_DOCUMENT");
                i3.addCategory("android.intent.category.OPENABLE");
                i3.setType("*/*");
                i3.putExtra("android.intent.extra.ALLOW_MULTIPLE", true);
                SoundfontSetup.this.startActivityForResult(i3, SoundfontSetup.REQ_PICK);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int) (52.0f * d));
        lp.topMargin = (int) (16.0f * d);
        linearLayout.addView(imp, lp);
        Button skip = new Button(this);
        skip.setText("Omitir");
        skip.setTextColor(-3355444);
        skip.setBackgroundColor(0);
        skip.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.SoundfontSetup.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SoundfontSetup.this.finish();
            }
        });
        linearLayout.addView(skip, new LinearLayout.LayoutParams(-1, -2));
        setContentView(scrollView);
        refreshMarks();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshMarks() {
        boolean[] p = present(this);
        for (int i = 0; i < 2; i++) {
            this.marks[i].setText(p[i] ? "✓" : "");
        }
        if (p[0] && p[1]) {
            final Context app = getApplicationContext();
            new Thread(new Runnable() { // from class: net.duceng.xmidi.SoundfontSetup.4
                @Override // java.lang.Runnable
                public void run() {
                    SoundfontSetup.autoSelect(app, true);
                }
            }).start();
            Toast.makeText(this, "Listo, soundfonts instalados", 1).show();
            finish();
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_PICK || res != -1 || data == null) {
            return;
        }
        final ArrayList<Uri> uris = new ArrayList<>();
        if (data.getData() != null) {
            uris.add(data.getData());
        }
        ClipData cd = data.getClipData();
        if (cd != null) {
            for (int i = 0; i < cd.getItemCount(); i++) {
                uris.add(cd.getItemAt(i).getUri());
            }
        }
        Toast.makeText(this, "Importando...", 0).show();
        new Thread(new Runnable() { // from class: net.duceng.xmidi.SoundfontSetup.5
            @Override // java.lang.Runnable
            public void run() {
                for (Uri u : uris) {
                    SoundfontSetup.this.copyOne(u);
                    SoundfontSetup.this.runOnUiThread(new Runnable() { // from class: net.duceng.xmidi.SoundfontSetup.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SoundfontSetup.this.refreshMarks();
                        }
                    });
                }
            }
        }).start();
    }

    private String displayName(Uri u) {
        int ix;
        Cursor c = null;
        try {
            c = getContentResolver().query(u, null, null, null, null);
            if (c != null && c.moveToFirst() && (ix = c.getColumnIndex("_display_name")) >= 0) {
                return c.getString(ix);
            }
            if (c == null) {
                return "soundfont.sf2";
            }
        } catch (Exception e) {
            if (c == null) {
                return "soundfont.sf2";
            }
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return "soundfont.sf2";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void copyOne(Uri u) {
        int i;
        String name = displayName(u).replaceAll("[\\\\/:*?\"<>|]", "_");
        String norm = name.toLowerCase().replace(" ", "").replace("_", "").replace("-", "");
        boolean[] have = present(this);
        int slot = -1;
        for (int i2 = 0; i2 < 2; i2++) {
            if (norm.contains(KEYS[i2])) {
                slot = i2;
            }
        }
        if (slot < 0) {
            if (have[0]) {
                i = 1;
                if (have[1]) {
                    i = -1;
                }
            } else {
                i = 0;
            }
            int slot2 = i;
            if (slot2 < 0) {
                return;
            } else {
                name = DEFAULT_NAMES[slot2];
            }
        }
        File dir = new File(Synth.PATH_FONT);
        dir.mkdirs();
        File tmp = new File(dir, name + ".part");
        File out = new File(dir, name);
        try {
            InputStream in = getContentResolver().openInputStream(u);
            OutputStream os = new FileOutputStream(tmp);
            byte[] buf = new byte[65536];
            while (true) {
                int n = in.read(buf);
                if (n <= 0) {
                    break;
                } else {
                    os.write(buf, 0, n);
                }
            }
            os.close();
            in.close();
            if (out.exists()) {
                out.delete();
            }
            tmp.renameTo(out);
        } catch (Exception e) {
            tmp.delete();
            runOnUiThread(new Runnable() { // from class: net.duceng.xmidi.SoundfontSetup.6
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(SoundfontSetup.this, "No se pudo importar el archivo", 0).show();
                }
            });
        }
    }
}
