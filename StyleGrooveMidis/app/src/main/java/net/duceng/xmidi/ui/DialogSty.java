package net.duceng.xmidi.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Locale;
import net.duceng.xmidi.util.Immersive;
import net.duceng.xmidi.util.Importer;
import net.duceng.xsynth.R;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes5.dex */
public class DialogSty extends Dialog {
    private ItemAdapter adapter;
    private boolean animateNext;
    private LinearLayout chipRow;
    private final TextView[] chips;
    private TextView countText;
    private File current;
    private int filter;
    private int generation;
    private GridView grid;
    private final ArrayList<Item> items;
    private long lastPick;
    private String lastSig;
    private OnSelectListener onSelectListener;
    private View panel;
    private TextView pathText;
    private File root;
    private boolean scrollToSelected;
    private EditText search;
    private File selectedFile;
    private final Handler ui;
    private TextView volLabel;
    private SeekBar volSeek;
    private VolumeControl volumeControl;

    public interface OnSelectListener {
        void onSelect(File file);
    }

    public interface VolumeControl {
        int get();

        int max();

        void set(int i);
    }

    private static final class Item {
        File file;
        int series;
        String sub;
        boolean up;

        private Item() {
        }
    }

    public DialogSty(Context context) {
        super(context, R.style.dialog);
        this.chips = new TextView[3];
        this.items = new ArrayList<>();
        this.filter = -1;
        this.generation = 0;
        this.ui = new Handler(Looper.getMainLooper());
        this.lastSig = "";
        this.scrollToSelected = false;
        this.animateNext = true;
        this.lastPick = 0L;
    }

    public void setOnSelectListener(OnSelectListener l) {
        this.onSelectListener = l;
    }

    public void setCurrentFile(File f) {
        this.selectedFile = f;
    }

    public void setVolumeControl(VolumeControl v) {
        this.volumeControl = v;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dp(float v) {
        return Fx.dp(getContext(), v);
    }

    private TextView pill(String text, int top, int bottom, View.OnClickListener l) {
        TextView t = new TextView(getContext());
        t.setText(text);
        t.setTextColor(-1);
        t.setTextSize(13.0f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(17);
        t.setSingleLine(true);
        t.setPadding(dp(14.0f), 0, dp(14.0f), 0);
        t.setBackground(Fx.grad(top, bottom, 22.0f, 1442840575, 1.0f, getContext()));
        t.setOnClickListener(l);
        Fx.pressFx(t);
        return t;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        LinearLayout actions;
        int i;
        requestWindowFeature(1);
        super.onCreate(savedInstanceState);
        Context c = getContext();
        this.root = new File(Synth.PATH_STY);
        this.current = this.root;
        FrameLayout frameLayout = new FrameLayout(c);
        frameLayout.setBackgroundColor(-872415232);
        frameLayout.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DialogSty.this.dismiss();
            }
        });
        LinearLayout linearLayout = new LinearLayout(c);
        this.panel = linearLayout;
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundResource(R.drawable.bg_panel_metal);
        linearLayout.setPadding(dp(14.0f), dp(10.0f), dp(14.0f), dp(10.0f));
        linearLayout.setClickable(true);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(-1, -1);
        plp.setMargins(dp(70.0f), dp(10.0f), dp(70.0f), dp(10.0f));
        frameLayout.addView(linearLayout, plp);
        LinearLayout linearLayout2 = new LinearLayout(c);
        linearLayout2.setGravity(16);
        TextView icon = Fx.badge(c, "🎶", -15801, -2530806, 40, 22.0f);
        linearLayout2.addView(icon);
        LinearLayout titles = new LinearLayout(c);
        titles.setOrientation(1);
        titles.setPadding(dp(12.0f), 0, 0, 0);
        TextView title = new TextView(c);
        title.setText("BIBLIOTECA DE RITMOS");
        title.setTextColor(Fx.GOLD_LIGHT);
        title.setTextSize(17.0f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(0.08f);
        titles.addView(title);
        this.pathText = new TextView(c);
        this.pathText.setTextColor(-6642766);
        this.pathText.setTextSize(11.0f);
        this.pathText.setSingleLine(true);
        this.pathText.setEllipsize(TextUtils.TruncateAt.START);
        titles.addView(this.pathText);
        linearLayout2.addView(titles, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.countText = new TextView(c);
        this.countText.setTextColor(Fx.MINT);
        this.countText.setTextSize(12.0f);
        this.countText.setTypeface(Typeface.DEFAULT_BOLD);
        this.countText.setPadding(0, 0, dp(12.0f), 0);
        linearLayout2.addView(this.countText);
        TextView close = pill("✕", -10869456, -13757928, new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DialogSty.this.dismiss();
            }
        });
        close.setPadding(dp(14.0f), 0, dp(14.0f), 0);
        linearLayout2.addView(close, new LinearLayout.LayoutParams(-2, dp(38.0f)));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        icon.animate().rotationBy(360.0f).setDuration(1400L).start();
        LinearLayout sb = new LinearLayout(c);
        sb.setGravity(16);
        sb.setBackground(Fx.grad(-15921389, -15394786, 24.0f, -11910864, 1.2f, c));
        sb.setPadding(dp(14.0f), 0, dp(8.0f), 0);
        TextView mag = new TextView(c);
        mag.setText("🔍");
        mag.setTextSize(16.0f);
        sb.addView(mag);
        this.search = new EditText(c);
        this.search.setHint("Buscar ritmos (en todas las carpetas)...");
        this.search.setHintTextColor(-9670016);
        this.search.setTextColor(-1);
        this.search.setTextSize(15.0f);
        this.search.setSingleLine(true);
        this.search.setBackground(null);
        this.search.setPadding(dp(10.0f), 0, dp(10.0f), 0);
        this.search.setImeOptions(268435459);
        sb.addView(this.search, new LinearLayout.LayoutParams(0, dp(42.0f), 1.0f));
        final TextView clr = new TextView(c);
        clr.setText("✕");
        clr.setTextColor(-6642766);
        clr.setTextSize(15.0f);
        clr.setPadding(dp(10.0f), dp(6.0f), dp(10.0f), dp(6.0f));
        clr.setVisibility(8);
        clr.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DialogSty.this.search.setText("");
            }
        });
        sb.addView(clr);
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(-1, dp(44.0f));
        sblp.topMargin = dp(8.0f);
        linearLayout.addView(sb, sblp);
        this.search.addTextChangedListener(new TextWatcher() { // from class: net.duceng.xmidi.ui.DialogSty.4
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int a, int b, int d) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int a, int b, int d) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                clr.setVisibility(s.length() > 0 ? 0 : 8);
                DialogSty.this.reload();
            }
        });
        LinearLayout actions2 = new LinearLayout(c);
        actions2.setGravity(16);
        this.chipRow = new LinearLayout(c);
        String[] chipNames = {"TODOS", "PSR-E", "PSR-SX"};
        final int[] chipFilter = {-1, 1, 2};
        int i2 = 0;
        for (int i3 = 3; i2 < i3; i3 = 3) {
            final int idx = i2;
            TextView close2 = close;
            TextView ch = pill(chipNames[i2], -13420476, -15000026, new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.5
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    DialogSty.this.filter = chipFilter[idx];
                    DialogSty.this.paintChips();
                    DialogSty.this.reload();
                }
            });
            this.chips[i2] = ch;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(32.0f));
            lp.rightMargin = dp(6.0f);
            this.chipRow.addView(ch, lp);
            i2++;
            close = close2;
        }
        actions2.addView(this.chipRow);
        if (this.volumeControl != null) {
            LinearLayout vol = new LinearLayout(c);
            vol.setGravity(16);
            vol.setBackground(Fx.grad(-14539218, -15460837, 20.0f, -12959924, 1.0f, c));
            vol.setPadding(dp(12.0f), 0, dp(10.0f), 0);
            this.volLabel = new TextView(c);
            this.volLabel.setTextColor(Fx.GOLD);
            this.volLabel.setTextSize(11.0f);
            this.volLabel.setTypeface(Typeface.DEFAULT_BOLD);
            this.volLabel.setSingleLine(true);
            vol.addView(this.volLabel);
            this.volSeek = new SeekBar(c);
            this.volSeek.setMax(this.volumeControl.max());
            this.volSeek.setProgress(this.volumeControl.get());
            this.volSeek.setProgressTintList(ColorStateList.valueOf(Fx.GOLD));
            this.volSeek.setThumbTintList(ColorStateList.valueOf(Fx.GOLD_LIGHT));
            this.volLabel.setText("🔊 VOLUMEN STY  " + this.volumeControl.get());
            this.volSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.ui.DialogSty.6
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar b, int pr, boolean user) {
                    if (user) {
                        DialogSty.this.volumeControl.set(pr);
                    }
                    DialogSty.this.volLabel.setText("🔊 VOLUMEN STY  " + pr);
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar b) {
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar b) {
                }
            });
            i = -2;
            vol.addView(this.volSeek, new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(0, dp(36.0f), 1.0f);
            vlp.leftMargin = dp(6.0f);
            vlp.rightMargin = dp(6.0f);
            actions = actions2;
            actions.addView(vol, vlp);
        } else {
            actions = actions2;
            i = -2;
            actions.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1.0f));
        }
        TextView newFolder = pill("📁+ CARPETA", -12454, -3573248, new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DialogSty.this.askNewFolder();
            }
        });
        newFolder.setTextColor(-14018048);
        LinearLayout.LayoutParams nflp = new LinearLayout.LayoutParams(i, dp(34.0f));
        nflp.rightMargin = dp(6.0f);
        actions.addView(newFolder, nflp);
        TextView imp = pill("⇩ IMPORTAR", -11746305, -14986538, new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Activity a = Importer.activityOf(DialogSty.this.getContext());
                if (a != null) {
                    DialogSty.this.dismiss();
                    a.startActivityForResult(Importer.pickIntent(), Importer.REQ_STY);
                }
            }
        });
        actions.addView(imp, new LinearLayout.LayoutParams(-2, dp(34.0f)));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-1, -2);
        alp.topMargin = dp(8.0f);
        linearLayout.addView(actions, alp);
        this.grid = new GridView(c);
        this.grid.setNumColumns(2);
        this.grid.setHorizontalSpacing(dp(8.0f));
        this.grid.setVerticalSpacing(dp(8.0f));
        this.grid.setSelector(new ColorDrawable(0));
        this.grid.setClipToPadding(false);
        this.grid.setPadding(0, dp(6.0f), 0, dp(4.0f));
        this.adapter = new ItemAdapter();
        this.grid.setAdapter((ListAdapter) this.adapter);
        this.grid.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.9
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int pos, long id) {
                if (pos >= 0 && pos < DialogSty.this.items.size()) {
                    Item it = (Item) DialogSty.this.items.get(pos);
                    if (it.up || it.file.isDirectory()) {
                        DialogSty.this.search.setText("");
                        DialogSty.this.current = it.file;
                        DialogSty.this.animateNext = true;
                        DialogSty.this.reload();
                        return;
                    }
                    if (it.file.canRead() && DialogSty.this.onSelectListener != null) {
                        long now = SystemClock.uptimeMillis();
                        if (now - DialogSty.this.lastPick >= 700) {
                            DialogSty.this.lastPick = now;
                            DialogSty.this.selectedFile = it.file;
                            DialogSty.this.onSelectListener.onSelect(it.file);
                        }
                    }
                }
            }
        });
        this.grid.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.10
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> parent, View view, int pos, long id) {
                if (pos >= 0 && pos < DialogSty.this.items.size() && !((Item) DialogSty.this.items.get(pos)).up) {
                    DialogSty.this.showActions(((Item) DialogSty.this.items.get(pos)).file);
                    return true;
                }
                return false;
            }
        });
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        glp.topMargin = dp(8.0f);
        linearLayout.addView(this.grid, glp);
        paintChips();
        setContentView(frameLayout);
        reload();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void paintChips() {
        int[] f = {-1, 1, 2};
        for (int i = 0; i < 3; i++) {
            boolean on = this.filter == f[i];
            this.chips[i].setBackground(on ? Fx.grad(Fx.GOLD_LIGHT, Fx.GOLD, 22.0f, -1, 1.0f, getContext()) : Fx.grad(-13420476, -15000026, 22.0f, 1442840575, 1.0f, getContext()));
            this.chips[i].setTextColor(on ? -14018048 : -1);
        }
    }

    @Override // android.app.Dialog
    protected void onStart() {
        super.onStart();
        getWindow().setLayout(-1, -1);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setSoftInputMode(18);
        Immersive.apply(getWindow());
        if (this.volumeControl != null && this.volSeek != null) {
            this.volSeek.setProgress(this.volumeControl.get());
        }
        if (this.panel != null) {
            this.panel.setScaleX(0.9f);
            this.panel.setScaleY(0.9f);
            this.panel.setAlpha(0.0f);
            this.panel.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(240L).start();
        }
        if (this.selectedFile != null && this.search != null && this.search.getText().length() == 0) {
            File par = this.selectedFile.getParentFile();
            if (par != null && par.exists() && par.getAbsolutePath().startsWith(this.root.getAbsolutePath())) {
                this.current = par;
            }
            this.scrollToSelected = true;
        }
        this.animateNext = true;
        reload();
    }

    @Override // android.app.Dialog
    public void onBackPressed() {
        if (this.search != null && this.search.getText().length() > 0) {
            this.search.setText("");
            return;
        }
        if (this.current != null && !this.current.equals(this.root) && this.current.getParentFile() != null) {
            this.current = this.current.getParentFile();
            reload();
        } else {
            super.onBackPressed();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reload() {
        if (this.grid == null) {
            return;
        }
        int gen = this.generation + 1;
        this.generation = gen;
        String q = this.search.getText().toString().trim().toLowerCase(Locale.ROOT);
        File dir = this.current;
        File rootDir = this.root;
        int flt = this.filter;
        new Thread(new AnonymousClass11(q, dir, rootDir, flt, gen)).start();
    }

    /* JADX INFO: renamed from: net.duceng.xmidi.ui.DialogSty$11, reason: invalid class name */
    class AnonymousClass11 implements Runnable {
        final /* synthetic */ File val$dir;
        final /* synthetic */ int val$flt;
        final /* synthetic */ int val$gen;
        final /* synthetic */ String val$q;
        final /* synthetic */ File val$rootDir;

        AnonymousClass11(String str, File file, File file2, int i, int i2) {
            this.val$q = str;
            this.val$dir = file;
            this.val$rootDir = file2;
            this.val$flt = i;
            this.val$gen = i2;
        }

        @Override // java.lang.Runnable
        public void run() {
            final ArrayList<Item> res = new ArrayList<>();
            if (this.val$q.length() != 0) {
                DialogSty.walk(this.val$rootDir, this.val$rootDir, this.val$q, this.val$flt, res, 0);
            } else {
                if (!this.val$dir.getAbsolutePath().equals(this.val$rootDir.getAbsolutePath()) && this.val$dir.getParentFile() != null) {
                    Item up = new Item();
                    up.file = this.val$dir.getParentFile();
                    up.up = true;
                    res.add(up);
                }
                File[] fs = this.val$dir.listFiles();
                if (fs != null) {
                    for (File f : fs) {
                        DialogSty.addIfOk(res, f, this.val$flt, null);
                    }
                }
            }
            DialogSty.sortItems(res);
            res.size();
            DialogSty.this.ui.post(new Runnable() { // from class: net.duceng.xmidi.ui.DialogSty.11.1
                @Override // java.lang.Runnable
                public void run() {
                    StringBuilder sbAppend;
                    String strRelPath;
                    if (AnonymousClass11.this.val$gen != DialogSty.this.generation) {
                        return;
                    }
                    StringBuilder sg = new StringBuilder();
                    sg.append(AnonymousClass11.this.val$dir.getAbsolutePath()).append('|').append(AnonymousClass11.this.val$q).append('|').append(AnonymousClass11.this.val$flt).append('|').append(DialogSty.this.selectedFile == null ? "" : DialogSty.this.selectedFile.getAbsolutePath());
                    for (Item it : res) {
                        sg.append(';').append(it.file.getAbsolutePath()).append(it.file.lastModified());
                    }
                    String sig = sg.toString();
                    boolean changed = !sig.equals(DialogSty.this.lastSig);
                    if (changed) {
                        DialogSty.this.lastSig = sig;
                        DialogSty.this.items.clear();
                        DialogSty.this.items.addAll(res);
                        DialogSty.this.adapter.notifyDataSetChanged();
                        DialogSty.this.ui.postDelayed(new Runnable() { // from class: net.duceng.xmidi.ui.DialogSty.11.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                DialogSty.this.animateNext = false;
                            }
                        }, 450L);
                    }
                    if (DialogSty.this.scrollToSelected) {
                        DialogSty.this.scrollToSelected = false;
                        for (int k = 0; k < DialogSty.this.items.size(); k++) {
                            if (DialogSty.this.selectedFile != null && !((Item) DialogSty.this.items.get(k)).up && ((Item) DialogSty.this.items.get(k)).file.equals(DialogSty.this.selectedFile)) {
                                DialogSty.this.grid.setSelection(k);
                                break;
                            }
                        }
                    }
                    TextView textView = DialogSty.this.pathText;
                    if (AnonymousClass11.this.val$q.length() > 0) {
                        sbAppend = new StringBuilder().append("Resultados para \"").append(AnonymousClass11.this.val$q);
                        strRelPath = "\"";
                    } else {
                        sbAppend = new StringBuilder().append("📂 ");
                        strRelPath = DialogSty.this.relPath(AnonymousClass11.this.val$dir);
                    }
                    textView.setText(sbAppend.append(strRelPath).toString());
                    int n = 0;
                    Iterator it2 = res.iterator();
                    while (it2.hasNext()) {
                        if (!((Item) it2.next()).up) {
                            n++;
                        }
                    }
                    DialogSty.this.countText.setText(n + (n == 1 ? " elemento" : " elementos"));
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String relPath(File dir) {
        String r = dir.getAbsolutePath();
        String b = this.root.getAbsolutePath();
        return r.equals(b) ? "Estilos" : "Estilos" + r.substring(b.length());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void walk(File base, File dir, String q, int flt, ArrayList<Item> out, int depth) {
        File[] fs = dir.listFiles();
        if (fs == null || depth > 8 || out.size() > 600) {
            return;
        }
        for (File f : fs) {
            if (!f.getName().startsWith(".")) {
                if (f.isDirectory()) {
                    if (f.getName().toLowerCase(Locale.ROOT).contains(q)) {
                        addIfOk(out, f, flt, base);
                    }
                    walk(base, f, q, flt, out, depth + 1);
                } else if (f.getName().toLowerCase(Locale.ROOT).contains(q)) {
                    addIfOk(out, f, flt, base);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void addIfOk(ArrayList<Item> out, File f, int flt, File base) {
        if (f.getName().startsWith(".")) {
            return;
        }
        Item it = new Item();
        it.file = f;
        if (f.isDirectory()) {
            if (flt != -1) {
                return;
            }
            String[] l = f.list();
            int n = l == null ? 0 : l.length;
            it.sub = n + (n == 1 ? " elemento" : " elementos");
        } else {
            it.series = Fx.seriesOf(f);
            if (flt != -1 && it.series != flt) {
                return;
            }
            long s = f.length();
            it.sub = Math.max(1L, s / 1024) + " KB";
            if (base != null && f.getParentFile() != null && !f.getParentFile().equals(base)) {
                it.sub += "  •  " + f.getParentFile().getName();
            }
        }
        out.add(it);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void sortItems(ArrayList<Item> l) {
        Collections.sort(l, new Comparator<Item>() { // from class: net.duceng.xmidi.ui.DialogSty.12
            @Override // java.util.Comparator
            public int compare(Item a, Item b) {
                if (a.up != b.up) {
                    return a.up ? -1 : 1;
                }
                boolean da = a.file.isDirectory();
                boolean db = b.file.isDirectory();
                if (da != db) {
                    return da ? -1 : 1;
                }
                return a.file.getName().compareToIgnoreCase(b.file.getName());
            }
        });
    }

    private class ItemAdapter extends BaseAdapter {
        private ItemAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return DialogSty.this.items.size();
        }

        @Override // android.widget.Adapter
        public Item getItem(int i) {
            return (Item) DialogSty.this.items.get(i);
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        @Override // android.widget.Adapter
        public View getView(int pos, View convert, ViewGroup parent) {
            View badge;
            int subColor;
            Context c = DialogSty.this.getContext();
            Item it = (Item) DialogSty.this.items.get(pos);
            LinearLayout linearLayout = new LinearLayout(c);
            linearLayout.setGravity(16);
            linearLayout.setPadding(DialogSty.this.dp(10.0f), DialogSty.this.dp(8.0f), DialogSty.this.dp(10.0f), DialogSty.this.dp(8.0f));
            boolean isSel = (it.up || DialogSty.this.selectedFile == null || !it.file.equals(DialogSty.this.selectedFile)) ? false : true;
            linearLayout.setBackground(Fx.cardBg(c, isSel));
            linearLayout.setMinimumHeight(DialogSty.this.dp(64.0f));
            String name = it.file.getName();
            String sub = it.sub == null ? "" : it.sub;
            if (it.up) {
                badge = Fx.badge(c, "⬆", -8748138, -12959662, 46, 22.0f);
                name = "Volver";
                sub = it.file.getName();
                subColor = -6642766;
            } else if (it.file.isDirectory()) {
                badge = Fx.imageBadge(c, R.drawable.folder_art, 46);
                subColor = -12454;
            } else {
                int[] col = Fx.seriesColors(it.series);
                View badge2 = Fx.imageBadge(c, Fx.seriesRes(it.series), 46);
                sub = Fx.seriesLabel(it.series) + "  •  " + sub;
                int subColor2 = col[0];
                if (!isSel) {
                    badge = badge2;
                    subColor = subColor2;
                } else {
                    sub = "▶ EN USO  •  " + sub;
                    badge = badge2;
                    subColor = -12454;
                }
            }
            linearLayout.addView(badge);
            LinearLayout col2 = new LinearLayout(c);
            col2.setOrientation(1);
            col2.setPadding(DialogSty.this.dp(12.0f), 0, 0, 0);
            TextView nm = new TextView(c);
            nm.setText(name);
            nm.setTextColor(-1);
            nm.setTextSize(15.0f);
            nm.setTypeface(Typeface.DEFAULT_BOLD);
            nm.setSingleLine(true);
            nm.setEllipsize(TextUtils.TruncateAt.END);
            col2.addView(nm);
            TextView sb = new TextView(c);
            sb.setText(sub);
            sb.setTextColor(subColor);
            sb.setTextSize(11.0f);
            sb.setSingleLine(true);
            sb.setEllipsize(TextUtils.TruncateAt.END);
            col2.addView(sb);
            linearLayout.addView(col2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (DialogSty.this.animateNext) {
                Fx.popIn(linearLayout, pos);
            }
            return linearLayout;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toast(String m) {
        Toast.makeText(getContext(), m, 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void askNewFolder() {
        final EditText et = new EditText(getContext());
        et.setHint("Nombre de la carpeta");
        et.setSingleLine(true);
        new AlertDialog.Builder(getContext()).setTitle("Nueva carpeta de ritmos").setView(et).setPositiveButton("Crear", new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.13
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                String n = et.getText().toString().trim().replaceAll("[\\\\/:*?\"<>|]", "_");
                if (n.length() == 0) {
                    return;
                }
                File f = new File(DialogSty.this.current, n);
                if (f.exists()) {
                    DialogSty.this.toast("Ya existe esa carpeta");
                } else if (f.mkdirs()) {
                    DialogSty.this.toast("Carpeta creada");
                    DialogSty.this.reload();
                } else {
                    DialogSty.this.toast("No se pudo crear la carpeta");
                }
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showActions(final File f) {
        ArrayList<String> opts = new ArrayList<>();
        opts.add("📂  Mover a una carpeta...");
        boolean inSub = !f.getParentFile().getAbsolutePath().equals(this.root.getAbsolutePath());
        if (inSub) {
            opts.add("⬆  Sacar de esta carpeta");
        }
        opts.add("✏  Renombrar");
        opts.add("🗑  Eliminar");
        final String[] arr = (String[]) opts.toArray(new String[0]);
        new AlertDialog.Builder(getContext()).setTitle(f.getName()).setItems(arr, new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.14
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int which) {
                String s = arr[which];
                if (s.contains("Mover")) {
                    DialogSty.this.pickDestination(f);
                    return;
                }
                if (s.contains("Sacar")) {
                    DialogSty.this.moveTo(f, f.getParentFile().getParentFile());
                } else if (s.contains("Renombrar")) {
                    DialogSty.this.rename(f);
                } else {
                    DialogSty.this.confirmDelete(f);
                }
            }
        }).show();
    }

    private void collectDirs(File dir, ArrayList<File> out, File exclude, int depth) {
        File[] fs = dir.listFiles();
        if (fs == null || depth > 6) {
            return;
        }
        Arrays_sort(fs);
        for (File x : fs) {
            if (x.isDirectory() && !x.getName().startsWith(".") && (exclude == null || !x.equals(exclude))) {
                out.add(x);
                collectDirs(x, out, exclude, depth + 1);
            }
        }
    }

    private static void Arrays_sort(File[] fs) {
        Arrays.sort(fs, new Comparator<File>() { // from class: net.duceng.xmidi.ui.DialogSty.15
            @Override // java.util.Comparator
            public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pickDestination(final File f) {
        final ArrayList<File> dirs = new ArrayList<>();
        dirs.add(this.root);
        collectDirs(this.root, dirs, f.isDirectory() ? f : null, 0);
        String[] names = new String[dirs.size()];
        int i = 0;
        while (i < names.length) {
            names[i] = i == 0 ? "🏠  Raiz (Estilos)" : "📁  " + relPath(dirs.get(i)).substring("Estilos/".length());
            i++;
        }
        new AlertDialog.Builder(getContext()).setTitle("Mover \"" + f.getName() + "\" a...").setItems(names, new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.16
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int which) {
                DialogSty.this.moveTo(f, (File) dirs.get(which));
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moveTo(File f, File destDir) {
        String str;
        if (destDir == null || f.getParentFile().equals(destDir)) {
            return;
        }
        if (f.isDirectory() && destDir.getAbsolutePath().startsWith(f.getAbsolutePath())) {
            toast("No se puede mover una carpeta dentro de si misma");
            return;
        }
        File dest = new File(destDir, f.getName());
        if (dest.exists()) {
            toast("Ya hay un elemento con ese nombre en el destino");
            return;
        }
        boolean ok = f.renameTo(dest);
        if (!ok && f.isFile()) {
            try {
                FileInputStream in = new FileInputStream(f);
                FileOutputStream out = new FileOutputStream(dest);
                byte[] b = new byte[16384];
                while (true) {
                    int n = in.read(b);
                    if (n <= 0) {
                        break;
                    } else {
                        out.write(b, 0, n);
                    }
                }
                in.close();
                out.close();
                ok = f.delete();
            } catch (Throwable th) {
                ok = false;
            }
        }
        if (ok) {
            str = "Movido a " + (destDir.equals(this.root) ? "la raiz" : destDir.getName());
        } else {
            str = "No se pudo mover";
        }
        toast(str);
        reload();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rename(final File f) {
        final EditText et = new EditText(getContext());
        et.setText(f.getName());
        et.setSingleLine(true);
        new AlertDialog.Builder(getContext()).setTitle("Renombrar").setView(et).setPositiveButton("Guardar", new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.17
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                String n = et.getText().toString().trim().replaceAll("[\\\\/:*?\"<>|]", "_");
                if (n.length() == 0) {
                    return;
                }
                File nf = new File(f.getParentFile(), n);
                if (nf.exists()) {
                    DialogSty.this.toast("Ya existe ese nombre");
                } else {
                    DialogSty.this.toast(f.renameTo(nf) ? "Renombrado" : "No se pudo renombrar");
                    DialogSty.this.reload();
                }
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDelete(final File f) {
        new AlertDialog.Builder(getContext()).setTitle("Eliminar").setMessage("¿Eliminar \"" + f.getName() + "\"" + (f.isDirectory() ? " y todo lo que contiene?" : "?")).setPositiveButton("Eliminar", new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogSty.18
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                DialogSty.deleteRec(f);
                DialogSty.this.reload();
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void deleteRec(File f) {
        File[] fs;
        if (f.isDirectory() && (fs = f.listFiles()) != null) {
            for (File x : fs) {
                deleteRec(x);
            }
        }
        f.delete();
    }
}
