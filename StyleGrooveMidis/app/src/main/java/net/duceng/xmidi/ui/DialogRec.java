package net.duceng.xmidi.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaMetadataRetriever;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import net.duceng.xmidi.util.Immersive;
import net.duceng.xmidi.util.RecPlayer;
import net.duceng.xsynth.R;

/**
 * Biblioteca de grabaciones (el cuadro gris del microfono): carpetas (crear / mover / sacar / renombrar / borrar),
 * busqueda, reproduccion con anterior / play-pausa / siguiente, barra de avance y volumen.
 * Funciona igual que la biblioteca de ritmos.
 */
public class DialogRec extends Dialog {
    private static final class Item {
        File file;
        boolean up;
        String sub;
    }

    private static final HashMap<String, Long> DURATIONS = new HashMap<String, Long>();

    private final RecPlayer player;
    private final ArrayList<Item> items = new ArrayList<Item>();
    private final Handler ui = new Handler(Looper.getMainLooper());
    private ItemAdapter adapter;
    private GridView grid;
    private EditText search;
    private TextView pathText;
    private TextView countText;
    private TextView btnPlay;
    private TextView timeText;
    private TextView nameText;
    private TextView volText;
    private SeekBar seek;
    private View panel;
    private File root;
    private File current;
    private int generation = 0;
    private String lastSig = "";
    private boolean animateNext = true;
    private boolean dragging = false;

    private final RecPlayer.Listener playerListener = new RecPlayer.Listener() {
        @Override
        public void onChanged() {
            ui.post(new Runnable() {
                @Override
                public void run() {
                    refreshPlayer();
                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }
                }
            });
        }
    };

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!isShowing()) {
                return;
            }
            if (player.isPlaying() && !dragging) {
                updateSeek();
            }
            ui.postDelayed(this, 300);
        }
    };

    public DialogRec(Context context) {
        super(context, R.style.dialog);
        this.player = RecPlayer.get(context);
    }

    private int dp(float v) {
        return Fx.dp(getContext(), v);
    }

    private TextView pill(String text, int top, int bottom, View.OnClickListener l) {
        TextView t = new TextView(getContext());
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(13);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setPadding(dp(14), 0, dp(14), 0);
        t.setBackground(Fx.grad(top, bottom, 22, 0x55ffffff, 1f, getContext()));
        t.setOnClickListener(l);
        Fx.pressFx(t);
        return t;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(1);
        super.onCreate(savedInstanceState);
        final Context c = getContext();
        this.root = RecPlayer.rootDir();
        this.current = this.root;

        FrameLayout scrim = new FrameLayout(c);
        scrim.setBackgroundColor(0xcc000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        LinearLayout p = new LinearLayout(c);
        this.panel = p;
        p.setOrientation(LinearLayout.VERTICAL);
        p.setBackgroundResource(R.drawable.bg_panel_metal);
        p.setPadding(dp(14), dp(10), dp(14), dp(10));
        p.setClickable(true);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(-1, -1);
        plp.setMargins(dp(70), dp(10), dp(70), dp(10));
        scrim.addView(p, plp);

        // ---- cabecera
        LinearLayout head = new LinearLayout(c);
        head.setGravity(Gravity.CENTER_VERTICAL);
        ImageView mic = new ImageView(c);
        mic.setImageResource(R.drawable.ic_rec_mic);
        mic.setPadding(dp(8), dp(8), dp(8), dp(8));
        mic.setBackground(Fx.grad(0xff8a95a3, 0xff4a535f, 20, 0x66ffffff, 1f, c));
        head.addView(mic, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout titles = new LinearLayout(c);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(12), 0, 0, 0);
        TextView title = new TextView(c);
        title.setText("RECORDINGS");
        title.setTextColor(Fx.GOLD_LIGHT);
        title.setTextSize(17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(0.08f);
        titles.addView(title);
        this.pathText = new TextView(c);
        this.pathText.setTextColor(0xff9aa3b2);
        this.pathText.setTextSize(11);
        this.pathText.setSingleLine(true);
        this.pathText.setEllipsize(android.text.TextUtils.TruncateAt.START);
        titles.addView(this.pathText);
        head.addView(titles, new LinearLayout.LayoutParams(0, -2, 1f));
        this.countText = new TextView(c);
        this.countText.setTextColor(Fx.MINT);
        this.countText.setTextSize(12);
        this.countText.setTypeface(Typeface.DEFAULT_BOLD);
        this.countText.setPadding(0, 0, dp(12), 0);
        head.addView(this.countText);
        TextView close = pill("✕", 0xff5a2530, 0xff2e1218, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        head.addView(close, new LinearLayout.LayoutParams(-2, dp(38)));
        p.addView(head, new LinearLayout.LayoutParams(-1, -2));

        // ---- buscador + carpeta nueva
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout sb = new LinearLayout(c);
        sb.setGravity(Gravity.CENTER_VERTICAL);
        sb.setBackground(Fx.grad(0xff0d0f13, 0xff15181e, 24, 0xff444850, 1.2f, c));
        sb.setPadding(dp(14), 0, dp(8), 0);
        TextView mag = new TextView(c);
        mag.setText("🔍");
        mag.setTextSize(16);
        sb.addView(mag);
        this.search = new EditText(c);
        this.search.setHint("Buscar grabaciones (en todas las carpetas)...");
        this.search.setHintTextColor(0xff6c7280);
        this.search.setTextColor(Color.WHITE);
        this.search.setTextSize(15);
        this.search.setSingleLine(true);
        this.search.setBackground(null);
        this.search.setPadding(dp(10), 0, dp(10), 0);
        this.search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH | android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        sb.addView(this.search, new LinearLayout.LayoutParams(0, dp(42), 1f));
        final TextView clr = new TextView(c);
        clr.setText("✕");
        clr.setTextColor(0xff9aa3b2);
        clr.setTextSize(15);
        clr.setPadding(dp(10), dp(6), dp(10), dp(6));
        clr.setVisibility(View.GONE);
        clr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                search.setText("");
            }
        });
        sb.addView(clr);
        row.addView(sb, new LinearLayout.LayoutParams(0, dp(44), 1f));
        TextView newFolder = pill("📁+ CARPETA", 0xffd5d9de, 0xff8f949b, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askNewFolder();
            }
        });
        newFolder.setTextColor(0xff15181c);
        LinearLayout.LayoutParams nflp = new LinearLayout.LayoutParams(-2, dp(40));
        nflp.leftMargin = dp(8);
        row.addView(newFolder, nflp);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(8);
        p.addView(row, rlp);
        this.search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int d) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int d) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                clr.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                reload();
            }
        });

        // ---- lista
        this.grid = new GridView(c);
        this.grid.setNumColumns(2);
        this.grid.setHorizontalSpacing(dp(8));
        this.grid.setVerticalSpacing(dp(8));
        this.grid.setSelector(new android.graphics.drawable.ColorDrawable(0));
        this.grid.setClipToPadding(false);
        this.grid.setPadding(0, dp(6), 0, dp(4));
        this.adapter = new ItemAdapter();
        this.grid.setAdapter(this.adapter);
        this.grid.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int pos, long id) {
                if (pos < 0 || pos >= items.size()) {
                    return;
                }
                Item it = items.get(pos);
                if (it.up || it.file.isDirectory()) {
                    search.setText("");
                    current = it.file;
                    animateNext = true;
                    reload();
                } else if (player.getCurrent() != null && player.getCurrent().equals(it.file)) {
                    player.toggle();
                } else {
                    player.play(it.file);
                }
            }
        });
        this.grid.setOnItemLongClickListener(new android.widget.AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(android.widget.AdapterView<?> parent, View view, int pos, long id) {
                if (pos < 0 || pos >= items.size() || items.get(pos).up) {
                    return false;
                }
                showActions(items.get(pos).file);
                return true;
            }
        });
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-1, 0, 1f);
        glp.topMargin = dp(6);
        p.addView(this.grid, glp);

        // ---- reproductor
        LinearLayout bar = new LinearLayout(c);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(Fx.grad(0xff22262e, 0xff12141a, 16, 0xff3a3f4c, 1f, c));
        bar.setPadding(dp(10), dp(4), dp(10), dp(4));
        TextView prev = pill("|◀", 0xff333844, 0xff1b1e26, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!player.previous()) {
                    toast("No hay grabaciones");
                }
            }
        });
        bar.addView(prev, new LinearLayout.LayoutParams(dp(52), dp(36)));
        this.btnPlay = pill("▶", 0xff4be39a, 0xff0f7a58, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!player.toggle()) {
                    toast("No hay grabaciones");
                }
            }
        });
        LinearLayout.LayoutParams bplp = new LinearLayout.LayoutParams(dp(60), dp(36));
        bplp.leftMargin = dp(6);
        bplp.rightMargin = dp(6);
        bar.addView(this.btnPlay, bplp);
        TextView next = pill("▶|", 0xff333844, 0xff1b1e26, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!player.next()) {
                    toast("No hay grabaciones");
                }
            }
        });
        bar.addView(next, new LinearLayout.LayoutParams(dp(52), dp(36)));
        LinearLayout mid = new LinearLayout(c);
        mid.setOrientation(LinearLayout.VERTICAL);
        mid.setPadding(dp(12), 0, dp(8), 0);
        this.nameText = new TextView(c);
        this.nameText.setTextColor(Color.WHITE);
        this.nameText.setTextSize(13);
        this.nameText.setTypeface(Typeface.DEFAULT_BOLD);
        this.nameText.setSingleLine(true);
        this.nameText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        mid.addView(this.nameText);
        LinearLayout sr = new LinearLayout(c);
        sr.setGravity(Gravity.CENTER_VERTICAL);
        this.seek = new SeekBar(c);
        this.seek.setMax(1000);
        this.seek.setProgressTintList(ColorStateList.valueOf(Fx.GOLD));
        this.seek.setThumbTintList(ColorStateList.valueOf(Fx.GOLD_LIGHT));
        this.seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar b, int pr, boolean user) {
                if (user) {
                    int d = player.getDuration();
                    if (d > 0) {
                        timeText.setText(RecPlayer.fmtTime((long) d * pr / 1000) + " / " + RecPlayer.fmtTime(d));
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar b) {
                dragging = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar b) {
                dragging = false;
                int d = player.getDuration();
                if (d > 0) {
                    player.seekTo((int) ((long) d * b.getProgress() / 1000));
                }
            }
        });
        sr.addView(this.seek, new LinearLayout.LayoutParams(0, -2, 1f));
        this.timeText = new TextView(c);
        this.timeText.setTextColor(0xff9aa3b2);
        this.timeText.setTextSize(11);
        this.timeText.setPadding(dp(8), 0, 0, 0);
        sr.addView(this.timeText);
        mid.addView(sr);
        bar.addView(mid, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView vm = pill("−", 0xff333844, 0xff1b1e26, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                player.volumeDown();
            }
        });
        vm.setPadding(0, 0, 0, 0);
        bar.addView(vm, new LinearLayout.LayoutParams(dp(36), dp(34)));
        this.volText = new TextView(c);
        this.volText.setTextColor(Fx.GOLD);
        this.volText.setTextSize(11);
        this.volText.setTypeface(Typeface.DEFAULT_BOLD);
        this.volText.setGravity(Gravity.CENTER);
        bar.addView(this.volText, new LinearLayout.LayoutParams(dp(58), -2));
        TextView vp = pill("+", 0xff333844, 0xff1b1e26, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                player.volumeUp();
            }
        });
        vp.setPadding(0, 0, 0, 0);
        bar.addView(vp, new LinearLayout.LayoutParams(dp(36), dp(34)));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, dp(52));
        blp.topMargin = dp(6);
        p.addView(bar, blp);

        setContentView(scrim);
        refreshPlayer();
        reload();
    }

    @Override
    protected void onStart() {
        super.onStart();
        getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        Immersive.apply(getWindow());
        if (this.panel != null) {
            this.panel.setScaleX(0.9f);
            this.panel.setScaleY(0.9f);
            this.panel.setAlpha(0f);
            this.panel.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(240).start();
        }
        File cur = this.player.getCurrent();
        if (cur != null && this.search != null && this.search.getText().length() == 0) {
            File par = cur.getParentFile();
            if (par != null && par.exists() && par.getAbsolutePath().startsWith(this.root.getAbsolutePath())) {
                this.current = par;
            }
        }
        this.player.addListener(this.playerListener);
        this.animateNext = true;
        refreshPlayer();
        reload();
        this.ui.removeCallbacks(this.tick);
        this.ui.postDelayed(this.tick, 300);
    }

    @Override
    protected void onStop() {
        this.player.removeListener(this.playerListener);
        this.ui.removeCallbacks(this.tick);
        super.onStop();
    }

    @Override
    public void onBackPressed() {
        if (this.search != null && this.search.getText().length() > 0) {
            this.search.setText("");
        } else if (this.current != null && !this.current.equals(this.root) && this.current.getParentFile() != null) {
            this.current = this.current.getParentFile();
            reload();
        } else {
            super.onBackPressed();
        }
    }

    // ------------------------------------------------------------------
    //  Reproductor
    // ------------------------------------------------------------------
    private void refreshPlayer() {
        if (this.btnPlay == null) {
            return;
        }
        this.btnPlay.setText(this.player.isPlaying() ? "❚❚" : "▶");
        File cur = this.player.getCurrent();
        this.nameText.setText(cur == null ? "Ninguna grabacion elegida" : cur.getName());
        this.volText.setText("VOL " + this.player.getLevel() + "/" + RecPlayer.VOL_MAX);
        updateSeek();
    }

    private void updateSeek() {
        if (this.seek == null) {
            return;
        }
        int d = this.player.getDuration();
        int pos = this.player.getPosition();
        if (d > 0) {
            this.seek.setProgress((int) ((long) pos * 1000 / d));
            this.timeText.setText(RecPlayer.fmtTime(pos) + " / " + RecPlayer.fmtTime(d));
        } else {
            this.seek.setProgress(0);
            this.timeText.setText("0:00");
        }
    }

    // ------------------------------------------------------------------
    //  Carga de la lista (en segundo plano) + busqueda recursiva
    // ------------------------------------------------------------------
    private void reload() {
        if (this.grid == null) {
            return;
        }
        final int gen = ++this.generation;
        final String q = this.search.getText().toString().trim().toLowerCase(Locale.ROOT);
        final File dir = this.current;
        final File rootDir = this.root;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final ArrayList<Item> res = new ArrayList<Item>();
                if (q.length() == 0) {
                    if (!dir.getAbsolutePath().equals(rootDir.getAbsolutePath()) && dir.getParentFile() != null) {
                        Item up = new Item();
                        up.file = dir.getParentFile();
                        up.up = true;
                        res.add(up);
                    }
                    File[] fs = dir.listFiles();
                    if (fs != null) {
                        for (File f : fs) {
                            addIfOk(res, f, null);
                        }
                    }
                } else {
                    walk(rootDir, rootDir, q, res, 0);
                }
                sortItems(res);
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        if (gen != generation) {
                            return;
                        }
                        StringBuilder sg = new StringBuilder();
                        sg.append(dir.getAbsolutePath()).append('|').append(q);
                        for (Item it : res) {
                            sg.append(';').append(it.file.getAbsolutePath()).append(it.file.lastModified());
                        }
                        String sig = sg.toString();
                        if (!sig.equals(lastSig)) {
                            lastSig = sig;
                            items.clear();
                            items.addAll(res);
                            adapter.notifyDataSetChanged();
                            ui.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    animateNext = false;
                                }
                            }, 450);
                        }
                        pathText.setText(q.length() > 0 ? "Resultados para \"" + q + "\"" : "📂 " + relPath(dir));
                        int n = 0;
                        for (Item it : res) {
                            if (!it.up) {
                                n++;
                            }
                        }
                        countText.setText(n + (n == 1 ? " elemento" : " elementos"));
                    }
                });
            }
        }).start();
    }

    private String relPath(File dir) {
        String r = dir.getAbsolutePath();
        String b = this.root.getAbsolutePath();
        if (r.equals(b)) {
            return "Grabaciones";
        }
        return "Grabaciones" + r.substring(b.length());
    }

    private static void walk(File base, File dir, String q, ArrayList<Item> out, int depth) {
        File[] fs = dir.listFiles();
        if (fs == null || depth > 8 || out.size() > 600) {
            return;
        }
        for (File f : fs) {
            if (f.getName().startsWith(".")) {
                continue;
            }
            if (f.isDirectory()) {
                if (f.getName().toLowerCase(Locale.ROOT).contains(q)) {
                    addIfOk(out, f, base);
                }
                walk(base, f, q, out, depth + 1);
            } else if (f.getName().toLowerCase(Locale.ROOT).contains(q)) {
                addIfOk(out, f, base);
            }
        }
    }

    private static long durationOf(File f) {
        String key = f.getAbsolutePath() + "|" + f.lastModified();
        synchronized (DURATIONS) {
            Long v = DURATIONS.get(key);
            if (v != null) {
                return v.longValue();
            }
        }
        long d = 0;
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            r.setDataSource(f.getAbsolutePath());
            String s = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            d = s == null ? 0 : Long.parseLong(s);
        } catch (Throwable ignored) {
            d = 0;
        } finally {
            try {
                r.release();
            } catch (Throwable ignored) {
            }
        }
        synchronized (DURATIONS) {
            DURATIONS.put(key, Long.valueOf(d));
        }
        return d;
    }

    private static void addIfOk(ArrayList<Item> out, File f, File base) {
        if (f.getName().startsWith(".")) {
            return;
        }
        Item it = new Item();
        it.file = f;
        if (f.isDirectory()) {
            String[] l = f.list();
            int n = l == null ? 0 : l.length;
            it.sub = n + (n == 1 ? " elemento" : " elementos");
        } else {
            if (!RecPlayer.isAudio(f)) {
                return;
            }
            long ms = durationOf(f);
            String date = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date(f.lastModified()));
            it.sub = (ms > 0 ? RecPlayer.fmtTime(ms) + "  •  " : "") + String.format(Locale.US, "%.1f MB", f.length() / 1048576.0) + "  •  " + date;
            if (base != null && f.getParentFile() != null && !f.getParentFile().equals(base)) {
                it.sub += "  •  " + f.getParentFile().getName();
            }
        }
        out.add(it);
    }

    private static void sortItems(ArrayList<Item> l) {
        Collections.sort(l, new Comparator<Item>() {
            @Override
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

    // ------------------------------------------------------------------
    //  Adaptador de tarjetas
    // ------------------------------------------------------------------
    private class ItemAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Item getItem(int i) {
            return items.get(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @Override
        public View getView(int pos, View convert, ViewGroup parent) {
            final Context c = getContext();
            final Item it = items.get(pos);
            LinearLayout row = new LinearLayout(c);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(8), dp(10), dp(8));
            File cur = player.getCurrent();
            final boolean isSel = !it.up && cur != null && it.file.equals(cur);
            row.setBackground(Fx.cardBg(c, isSel));
            row.setMinimumHeight(dp(64));
            View badge;
            String name = it.file.getName();
            String sub = it.sub == null ? "" : it.sub;
            int subColor = 0xff9aa3b2;
            if (it.up) {
                badge = Fx.badge(c, "⬆", 0xff7a8396, 0xff3a4052, 46, 22);
                name = "Volver";
                sub = it.file.getName();
            } else if (it.file.isDirectory()) {
                badge = Fx.imageBadge(c, R.drawable.folder_art, 46);
                subColor = 0xffd5d9de;
            } else {
                ImageView iv = new ImageView(c);
                iv.setImageResource(R.drawable.ic_rec_mic);
                iv.setPadding(dp(11), dp(11), dp(11), dp(11));
                iv.setBackground(Fx.grad(isSel ? 0xff4be39a : 0xff8a95a3, isSel ? 0xff0f7a58 : 0xff4a535f, 23, 0x66ffffff, 1f, c));
                iv.setLayoutParams(new LinearLayout.LayoutParams(dp(46), dp(46)));
                badge = iv;
                name = RecPlayer.baseName(it.file);
                if (isSel) {
                    sub = (player.isPlaying() ? "▶ SONANDO" : "❚❚ ELEGIDA") + "  •  " + sub;
                    subColor = 0xff5eead4;
                }
            }
            row.addView(badge);
            LinearLayout col = new LinearLayout(c);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(dp(12), 0, 0, 0);
            TextView nm = new TextView(c);
            nm.setText(name);
            nm.setTextColor(isSel ? Fx.GOLD_LIGHT : Color.WHITE);
            nm.setTextSize(15);
            nm.setTypeface(Typeface.DEFAULT_BOLD);
            nm.setSingleLine(true);
            nm.setEllipsize(android.text.TextUtils.TruncateAt.END);
            col.addView(nm);
            TextView sb = new TextView(c);
            sb.setText(sub);
            sb.setTextColor(subColor);
            sb.setTextSize(11);
            sb.setSingleLine(true);
            sb.setEllipsize(android.text.TextUtils.TruncateAt.END);
            col.addView(sb);
            row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
            if (animateNext) {
                Fx.popIn(row, pos);
            }
            return row;
        }
    }

    // ------------------------------------------------------------------
    //  Carpetas y archivos
    // ------------------------------------------------------------------
    private void toast(String m) {
        Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show();
    }

    private static String cleanName(String n) {
        return n.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private void askNewFolder() {
        final EditText et = new EditText(getContext());
        et.setHint("Nombre de la carpeta");
        et.setSingleLine(true);
        new AlertDialog.Builder(getContext()).setTitle("Nueva carpeta de grabaciones").setView(et)
                .setPositiveButton("Crear", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        String n = cleanName(et.getText().toString());
                        if (n.length() == 0) {
                            return;
                        }
                        File f = new File(current, n);
                        if (f.exists()) {
                            toast("Ya existe esa carpeta");
                        } else if (f.mkdirs()) {
                            toast("Carpeta creada");
                            reload();
                        } else {
                            toast("No se pudo crear la carpeta");
                        }
                    }
                }).setNegativeButton("Cancelar", null).show();
    }

    private void showActions(final File f) {
        ArrayList<String> opts = new ArrayList<String>();
        opts.add("📂  Mover a una carpeta...");
        final boolean inSub = !f.getParentFile().getAbsolutePath().equals(this.root.getAbsolutePath());
        if (inSub) {
            opts.add("⬆  Sacar de esta carpeta");
        }
        opts.add("✏  Renombrar");
        opts.add("🗑  Eliminar");
        final String[] arr = opts.toArray(new String[0]);
        new AlertDialog.Builder(getContext()).setTitle(f.getName()).setItems(arr, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int which) {
                String s = arr[which];
                if (s.contains("Mover")) {
                    pickDestination(f);
                } else if (s.contains("Sacar")) {
                    moveTo(f, f.getParentFile().getParentFile());
                } else if (s.contains("Renombrar")) {
                    rename(f);
                } else {
                    confirmDelete(f);
                }
            }
        }).show();
    }

    /** Carpetas de la biblioteca (para elegir destino); tambien la usa el dialogo de guardar. */
    public static void collectDirs(File dir, ArrayList<File> out, File exclude, int depth) {
        File[] fs = dir.listFiles();
        if (fs == null || depth > 6) {
            return;
        }
        java.util.Arrays.sort(fs, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        for (File x : fs) {
            if (x.isDirectory() && !x.getName().startsWith(".") && (exclude == null || !x.equals(exclude))) {
                out.add(x);
                collectDirs(x, out, exclude, depth + 1);
            }
        }
    }

    /** Nombre legible de una carpeta de la biblioteca. */
    public static String dirLabel(File root, File dir) {
        String r = dir.getAbsolutePath();
        String b = root.getAbsolutePath();
        if (r.equals(b)) {
            return "🏠  Raiz (Grabaciones)";
        }
        return "📁  " + r.substring(b.length() + 1);
    }

    private void pickDestination(final File f) {
        final ArrayList<File> dirs = new ArrayList<File>();
        dirs.add(this.root);
        collectDirs(this.root, dirs, f.isDirectory() ? f : null, 0);
        final String[] names = new String[dirs.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = dirLabel(this.root, dirs.get(i));
        }
        new AlertDialog.Builder(getContext()).setTitle("Mover \"" + f.getName() + "\" a...").setItems(names, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int which) {
                moveTo(f, dirs.get(which));
            }
        }).setNegativeButton("Cancelar", null).show();
    }

    private void moveTo(File f, File destDir) {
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
        this.player.release(f.isDirectory() ? f : null);
        boolean wasCurrent = f.equals(this.player.getCurrent());
        boolean ok = f.renameTo(dest);
        if (!ok && f.isFile()) {
            try {
                FileInputStream in = new FileInputStream(f);
                FileOutputStream out = new FileOutputStream(dest);
                byte[] b = new byte[16384];
                int n;
                while ((n = in.read(b)) > 0) {
                    out.write(b, 0, n);
                }
                in.close();
                out.close();
                ok = f.delete();
            } catch (Throwable t) {
                ok = false;
            }
        }
        if (ok && wasCurrent) {
            this.player.replaced(f, dest);
        }
        toast(ok ? "Movido a " + (destDir.equals(this.root) ? "la raiz" : destDir.getName()) : "No se pudo mover");
        reload();
    }

    private void rename(final File f) {
        final EditText et = new EditText(getContext());
        final boolean isFile = f.isFile();
        et.setText(isFile ? RecPlayer.baseName(f) : f.getName());
        et.setSingleLine(true);
        et.selectAll();
        new AlertDialog.Builder(getContext()).setTitle("Renombrar").setView(et)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        String n = cleanName(et.getText().toString());
                        if (n.length() == 0) {
                            return;
                        }
                        if (isFile) {
                            n = n + RecPlayer.extOf(f);
                        }
                        File nf = new File(f.getParentFile(), n);
                        if (nf.exists()) {
                            toast("Ya existe ese nombre");
                        } else {
                            boolean wasCurrent = f.equals(player.getCurrent());
                            if (wasCurrent || f.isDirectory()) {
                                player.release(f.isDirectory() ? f : null);
                            }
                            boolean ok = f.renameTo(nf);
                            if (ok && wasCurrent) {
                                player.replaced(f, nf);
                            }
                            toast(ok ? "Renombrado" : "No se pudo renombrar");
                            reload();
                        }
                    }
                }).setNegativeButton("Cancelar", null).show();
    }

    private void confirmDelete(final File f) {
        new AlertDialog.Builder(getContext()).setTitle("Eliminar").setMessage("¿Eliminar \"" + f.getName() + "\"" + (f.isDirectory() ? " y todo lo que contiene?" : "?"))
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        player.release(f);
                        deleteRec(f);
                        reload();
                    }
                }).setNegativeButton("Cancelar", null).show();
    }

    public static void deleteRec(File f) {
        if (f.isDirectory()) {
            File[] fs = f.listFiles();
            if (fs != null) {
                for (File x : fs) {
                    deleteRec(x);
                }
            }
        }
        f.delete();
    }
}
