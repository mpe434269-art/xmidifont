package net.duceng.xmidi.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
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
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;
import net.duceng.xmidi.util.Immersive;
import net.duceng.xsynth.R;
import net.duceng.xsynth.Synth;

/**
 * Selector de voces. Primero se elige la categoria con los banners (Piano, Strings, Brass... y Drumkit)
 * y despues el instrumento de la lista. Tambien tiene buscador y una fila de familias.
 */
public class DialogProgram extends Dialog {
    public interface OnClickListener {
        boolean onClick(int i);
    }

    public interface OnDrumListener {
        void onDrumKit(int pos, String name);
    }

    protected Synth synth;
    private OnClickListener onClickListener;
    private OnDrumListener onDrumListener;
    private String[] instruments;
    private String[] kitNames = new String[0];
    private int selected = 0;
    private int selectedKit = -1;
    private boolean currentIsDrums = false;
    private int family = -1;
    private boolean tilesMode = true;
    private boolean drumMode = false;
    private final ArrayList<Integer> shown = new ArrayList<Integer>();
    private GridView grid;
    private GridView tiles;
    private EditText search;
    private BaseAdapter adapter;
    private BaseAdapter tilesAdapter;
    private TextView[] chips;
    private TextView catChip;
    private HorizontalScrollView chipScroll;
    private FrameLayout banner;
    private ImageView bannerImg;
    private TextView bannerText;
    private TextView countText;
    private TextView titleText;
    private View panel;

    public DialogProgram(Context context, Synth s) {
        super(context, R.style.dialog);
        this.synth = s;
    }

    public void setOnClickListener(OnClickListener l) {
        this.onClickListener = l;
    }

    public void setOnDrumListener(OnDrumListener l) {
        this.onDrumListener = l;
    }

    /** Nombres de los kits de bateria que se ofrecen en la categoria Drumkit. */
    public void setDrumKits(String[] names) {
        this.kitNames = names == null ? new String[0] : names;
    }

    private int dp(float v) {
        return Fx.dp(getContext(), v);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(1);
        super.onCreate(savedInstanceState);
        final Context c = getContext();
        this.instruments = c.getResources().getStringArray(R.array.preset_instruments);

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

        LinearLayout head = new LinearLayout(c);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = Fx.badge(c, "🎹", 0xff6aa9ff, 0xff2150b8, 40, 22);
        head.addView(icon);
        this.titleText = new TextView(c);
        this.titleText.setText("VOCES");
        this.titleText.setTextColor(Fx.GOLD_LIGHT);
        this.titleText.setTextSize(17);
        this.titleText.setTypeface(Typeface.DEFAULT_BOLD);
        this.titleText.setLetterSpacing(0.12f);
        this.titleText.setPadding(dp(12), 0, 0, 0);
        head.addView(this.titleText, new LinearLayout.LayoutParams(0, -2, 1f));
        this.countText = new TextView(c);
        this.countText.setTextColor(Fx.MINT);
        this.countText.setTextSize(12);
        this.countText.setTypeface(Typeface.DEFAULT_BOLD);
        this.countText.setPadding(0, 0, dp(12), 0);
        head.addView(this.countText);
        TextView close = new TextView(c);
        close.setText("✕");
        close.setTextColor(Color.WHITE);
        close.setTextSize(14);
        close.setTypeface(Typeface.DEFAULT_BOLD);
        close.setGravity(Gravity.CENTER);
        close.setBackground(Fx.grad(0xff5a2530, 0xff2e1218, 22, 0x55ffffff, 1f, c));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        Fx.pressFx(close);
        head.addView(close, new LinearLayout.LayoutParams(dp(48), dp(36)));
        p.addView(head, new LinearLayout.LayoutParams(-1, -2));
        icon.animate().rotationBy(360f).setDuration(1200).start();

        LinearLayout sb = new LinearLayout(c);
        sb.setGravity(Gravity.CENTER_VERTICAL);
        sb.setBackground(Fx.grad(0xff0d0f13, 0xff15181e, 24, 0xff444850, 1.2f, c));
        sb.setPadding(dp(14), 0, dp(8), 0);
        TextView mag = new TextView(c);
        mag.setText("🔍");
        mag.setTextSize(16);
        sb.addView(mag);
        this.search = new EditText(c);
        this.search.setHint("Buscar voz (piano, guitarra, bateria, 25...)");
        this.search.setHintTextColor(0xff6c7280);
        this.search.setTextColor(Color.WHITE);
        this.search.setTextSize(15);
        this.search.setSingleLine(true);
        this.search.setBackground(null);
        this.search.setPadding(dp(10), 0, dp(10), 0);
        this.search.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        sb.addView(this.search, new LinearLayout.LayoutParams(0, dp(42), 1f));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(-1, dp(44));
        sblp.topMargin = dp(8);
        p.addView(sb, sblp);
        this.search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int d) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int d) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0 && (tilesMode || drumMode)) {
                    tilesMode = false;
                    drumMode = false;
                    family = -1;
                }
                refilter();
            }
        });

        // categorias + familias (solo en la vista de lista)
        this.chipScroll = new HorizontalScrollView(c);
        this.chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(c);
        this.catChip = new TextView(c);
        this.catChip.setText("◀ CATEGORIAS");
        this.catChip.setTextSize(12);
        this.catChip.setTypeface(Typeface.DEFAULT_BOLD);
        this.catChip.setGravity(Gravity.CENTER);
        this.catChip.setSingleLine(true);
        this.catChip.setTextColor(0xff15181c);
        this.catChip.setPadding(dp(14), 0, dp(14), 0);
        this.catChip.setBackground(Fx.grad(0xffd5d9de, 0xff8f949b, 22, 0xffffffff, 1f, c));
        this.catChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                search.setText("");
                showTiles();
            }
        });
        Fx.pressFx(this.catChip);
        LinearLayout.LayoutParams cclp = new LinearLayout.LayoutParams(-2, dp(32));
        cclp.rightMargin = dp(10);
        chipRow.addView(this.catChip, cclp);
        this.chips = new TextView[17];
        for (int i = -1; i < 16; i++) {
            final int fam = i;
            TextView ch = new TextView(c);
            ch.setText(i < 0 ? "TODAS" : Fx.familyEmoji(i) + " " + Fx.FAMILY_NAME[i]);
            ch.setTextSize(12);
            ch.setTypeface(Typeface.DEFAULT_BOLD);
            ch.setGravity(Gravity.CENTER);
            ch.setSingleLine(true);
            ch.setPadding(dp(12), 0, dp(12), 0);
            ch.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    tilesMode = false;
                    drumMode = false;
                    family = fam;
                    refilter();
                }
            });
            Fx.pressFx(ch);
            this.chips[i + 1] = ch;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(32));
            lp.rightMargin = dp(6);
            chipRow.addView(ch, lp);
        }
        this.chipScroll.addView(chipRow);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, dp(34));
        hlp.topMargin = dp(8);
        p.addView(this.chipScroll, hlp);

        // banner de la categoria elegida
        this.banner = new FrameLayout(c);
        this.bannerImg = new ImageView(c);
        this.bannerImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        this.banner.addView(this.bannerImg, new FrameLayout.LayoutParams(-1, -1));
        View shade = new View(c);
        shade.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xcc0a1a50, 0x00000000}));
        this.banner.addView(shade, new FrameLayout.LayoutParams(-1, -1));
        this.bannerText = new TextView(c);
        this.bannerText.setTextColor(Color.WHITE);
        this.bannerText.setTextSize(20);
        this.bannerText.setTypeface(Typeface.DEFAULT_BOLD);
        this.bannerText.setShadowLayer(6f, 0f, 2f, 0xff000000);
        this.bannerText.setPadding(dp(16), 0, dp(16), 0);
        this.bannerText.setGravity(Gravity.CENTER_VERTICAL);
        this.banner.addView(this.bannerText, new FrameLayout.LayoutParams(-1, -1));
        this.banner.setBackground(Fx.grad(0xff1446c8, 0xff0b2a80, 12, 0xff3c6cff, 1.5f, c));
        this.banner.setPadding(dp(2), dp(2), dp(2), dp(2));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, dp(54));
        blp.topMargin = dp(8);
        p.addView(this.banner, blp);

        // lista de instrumentos / kits
        this.grid = new GridView(c);
        this.grid.setNumColumns(3);
        this.grid.setHorizontalSpacing(dp(8));
        this.grid.setVerticalSpacing(dp(8));
        this.grid.setSelector(new android.graphics.drawable.ColorDrawable(0));
        this.grid.setPadding(0, dp(6), 0, dp(4));
        this.grid.setClipToPadding(false);
        this.adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return shown.size();
            }

            @Override
            public Object getItem(int i) {
                return shown.get(i);
            }

            @Override
            public long getItemId(int i) {
                return shown.get(i);
            }

            @Override
            public View getView(int pos, View convert, ViewGroup parent) {
                final int prog = shown.get(pos);
                final boolean drums = drumMode;
                boolean sel = drums ? (currentIsDrums && prog == selectedKit) : (!currentIsDrums && prog == selected);
                LinearLayout row = new LinearLayout(c);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(8), dp(6), dp(8), dp(6));
                row.setBackground(Fx.cardBg(c, sel));
                row.setMinimumHeight(dp(58));
                int[] col = drums ? new int[]{0xffff7a7a, 0xffa01818} : Fx.voiceColors(prog);
                row.addView(Fx.badge(c, drums ? Fx.DRUM_EMOJI : Fx.voiceEmoji(prog), col[0], col[1], 42, 20));
                LinearLayout t = new LinearLayout(c);
                t.setOrientation(LinearLayout.VERTICAL);
                t.setPadding(dp(10), 0, 0, 0);
                TextView nm = new TextView(c);
                nm.setText(drums ? kitNames[prog] : instruments[prog]);
                nm.setTextColor(sel ? Fx.GOLD_LIGHT : Color.WHITE);
                nm.setTextSize(13);
                nm.setTypeface(Typeface.DEFAULT_BOLD);
                nm.setMaxLines(2);
                nm.setEllipsize(android.text.TextUtils.TruncateAt.END);
                t.addView(nm);
                TextView sub = new TextView(c);
                sub.setText(drums ? "Drumkit" : "#" + prog + "  •  " + Fx.FAMILY_NAME[Fx.familyOf(prog)]);
                sub.setTextColor(col[0]);
                sub.setTextSize(10);
                sub.setSingleLine(true);
                t.addView(sub);
                row.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (drums) {
                            selectedKit = prog;
                            currentIsDrums = true;
                            if (onDrumListener != null) {
                                onDrumListener.onDrumKit(prog, kitNames[prog]);
                            }
                        } else {
                            selected = prog;
                            currentIsDrums = false;
                            if (onClickListener != null) {
                                onClickListener.onClick(prog);
                            }
                        }
                    }
                });
                Fx.pressFx(row);
                Fx.popIn(row, pos);
                return row;
            }
        };
        this.grid.setAdapter(this.adapter);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-1, 0, 1f);
        glp.topMargin = dp(6);
        p.addView(this.grid, glp);

        // cuadricula de categorias con los banners
        this.tiles = new GridView(c);
        this.tiles.setNumColumns(4);
        this.tiles.setHorizontalSpacing(dp(8));
        this.tiles.setVerticalSpacing(dp(8));
        this.tiles.setSelector(new android.graphics.drawable.ColorDrawable(0));
        this.tiles.setPadding(0, dp(8), 0, dp(4));
        this.tiles.setClipToPadding(false);
        this.tilesAdapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return Banners.COUNT;
            }

            @Override
            public Object getItem(int i) {
                return i;
            }

            @Override
            public long getItemId(int i) {
                return i;
            }

            @Override
            public View getView(int pos, View convert, ViewGroup parent) {
                final int cat = pos;
                boolean isCur = cat == Banners.DRUMKIT ? currentIsDrums : (!currentIsDrums && Banners.ofProgram(selected) == cat);
                LinearLayout tile = new LinearLayout(c);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setBackground(Fx.grad(0xff1446c8, 0xff0b2a80, 6, isCur ? Fx.GOLD_LIGHT : 0xff3c6cff, isCur ? 2.5f : 1.5f, c));
                tile.setPadding(dp(2), dp(2), dp(2), dp(2));
                TextView nm = new TextView(c);
                nm.setText(Banners.name(cat));
                nm.setTextColor(isCur ? Fx.GOLD_LIGHT : Color.WHITE);
                nm.setTextSize(13);
                nm.setTypeface(Typeface.DEFAULT_BOLD);
                nm.setSingleLine(true);
                nm.setEllipsize(android.text.TextUtils.TruncateAt.END);
                nm.setGravity(Gravity.CENTER_VERTICAL);
                nm.setPadding(dp(8), 0, dp(4), 0);
                tile.addView(nm, new LinearLayout.LayoutParams(-1, dp(24)));
                ImageView img = new ImageView(c);
                img.setImageResource(Banners.res(cat));
                img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                int w = tiles.getColumnWidth();
                if (w <= 0) {
                    w = dp(160);
                }
                tile.addView(img, new LinearLayout.LayoutParams(-1, Math.max(dp(40), (int) ((w - dp(4)) / 3.0f))));
                tile.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        search.setText("");
                        if (cat == Banners.DRUMKIT) {
                            showDrums();
                        } else {
                            showFamily(cat);
                        }
                    }
                });
                Fx.pressFx(tile);
                Fx.popIn(tile, pos);
                return tile;
            }
        };
        this.tiles.setAdapter(this.tilesAdapter);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, 0, 1f);
        tlp.topMargin = dp(4);
        p.addView(this.tiles, tlp);

        setContentView(scrim);
        refilter();
    }

    // ------------------------------------------------------------------ vistas
    private void showTiles() {
        this.tilesMode = true;
        this.drumMode = false;
        this.family = -1;
        refilter();
    }

    private void showFamily(int fam) {
        this.tilesMode = false;
        this.drumMode = false;
        this.family = fam;
        refilter();
        int idx = this.shown.indexOf(this.selected);
        if (idx >= 0 && !this.currentIsDrums) {
            this.grid.setSelection(idx);
        }
    }

    private void showDrums() {
        this.tilesMode = false;
        this.drumMode = true;
        this.family = -1;
        refilter();
        if (this.currentIsDrums && this.selectedKit >= 0) {
            this.grid.setSelection(this.selectedKit);
        }
    }

    private void paintChips() {
        for (int i = 0; i < this.chips.length; i++) {
            boolean on = (i - 1) == this.family;
            this.chips[i].setBackground(on ? Fx.grad(0xffe1e4e8, 0xffa3a7ad, 22, 0xffffffff, 1f, getContext())
                    : Fx.grad(0xff333844, 0xff1b1e26, 22, 0x55ffffff, 1f, getContext()));
            this.chips[i].setTextColor(on ? 0xff15181c : Color.WHITE);
        }
    }

    private void refilter() {
        String q = this.search.getText().toString().trim().toLowerCase(Locale.ROOT);
        this.shown.clear();
        if (this.tilesMode) {
            this.tiles.setVisibility(View.VISIBLE);
            this.grid.setVisibility(View.GONE);
            this.chipScroll.setVisibility(View.GONE);
            this.banner.setVisibility(View.GONE);
            this.titleText.setText("VOCES  •  CATEGORIAS");
            this.countText.setText(Banners.COUNT + " categorias");
            this.tilesAdapter.notifyDataSetChanged();
            return;
        }
        this.tiles.setVisibility(View.GONE);
        this.grid.setVisibility(View.VISIBLE);
        this.chipScroll.setVisibility(View.VISIBLE);
        if (this.drumMode) {
            for (int i = 0; i < this.kitNames.length; i++) {
                this.shown.add(i);
            }
            this.bannerImg.setImageResource(Banners.res(Banners.DRUMKIT));
            this.bannerText.setText("Drumkit");
            this.banner.setVisibility(View.VISIBLE);
            this.titleText.setText("VOCES  •  DRUMKIT");
            this.countText.setText(this.shown.size() + " kits");
            for (TextView ch : this.chips) {
                ch.setBackground(Fx.grad(0xff333844, 0xff1b1e26, 22, 0x55ffffff, 1f, getContext()));
                ch.setTextColor(Color.WHITE);
            }
            this.adapter.notifyDataSetChanged();
            return;
        }
        for (int i = 0; i < Math.min(130, this.instruments.length); i++) {
            if (this.family >= 0 && Fx.familyOf(i) != this.family) {
                continue;
            }
            if (q.length() > 0 && !this.instruments[i].toLowerCase(Locale.ROOT).contains(q) && !String.valueOf(i).equals(q)
                    && !Fx.FAMILY_NAME[Fx.familyOf(i)].toLowerCase(Locale.ROOT).contains(q)) {
                continue;
            }
            this.shown.add(i);
        }
        if (this.family >= 0) {
            this.bannerImg.setImageResource(Banners.res(this.family));
            this.bannerText.setText(Banners.name(this.family));
            this.banner.setVisibility(View.VISIBLE);
            this.titleText.setText("VOCES  •  " + Banners.name(this.family).toUpperCase(Locale.ROOT));
        } else {
            this.banner.setVisibility(View.GONE);
            this.titleText.setText("VOCES");
        }
        paintChips();
        this.countText.setText(this.shown.size() + " voces");
        this.adapter.notifyDataSetChanged();
    }

    @Override
    public void onBackPressed() {
        if (!this.tilesMode) {
            this.search.setText("");
            showTiles();
        } else {
            super.onBackPressed();
        }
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
    }

    /** Voz melodica actual del canal: resalta su categoria y vuelve a la pantalla de banners. */
    public void setSelected(int pos) {
        this.selected = pos;
        this.currentIsDrums = false;
        if (this.search == null) {
            return;
        }
        this.search.setText("");
        showTiles();
    }

    /** El canal usa un kit de bateria (indice en la lista de kits, -1 si no se sabe). */
    public void setDrumSelected(int kitPos) {
        this.currentIsDrums = true;
        this.selectedKit = kitPos;
        if (this.search == null) {
            return;
        }
        this.search.setText("");
        showTiles();
    }
}
