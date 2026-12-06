package net.duceng.xmidi.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;
import net.duceng.xmidi.util.Immersive;
import net.duceng.xsynth.R;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes5.dex */
public class DialogProgram extends Dialog {
    private BaseAdapter adapter;
    private TextView[] chips;
    private TextView countText;
    private int family;
    private GridView grid;
    private String[] instruments;
    private OnClickListener onClickListener;
    private View panel;
    private EditText search;
    private int selected;
    private final ArrayList<Integer> shown;
    protected Synth synth;

    public interface OnClickListener {
        boolean onClick(int i);
    }

    public DialogProgram(Context context, Synth s) {
        super(context, R.style.dialog);
        this.selected = 0;
        this.family = -1;
        this.shown = new ArrayList<>();
        this.synth = s;
    }

    public void setOnClickListener(OnClickListener l) {
        this.onClickListener = l;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dp(float v) {
        return Fx.dp(getContext(), v);
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(1);
        super.onCreate(savedInstanceState);
        final Context c = getContext();
        this.instruments = c.getResources().getStringArray(R.array.preset_instruments);
        FrameLayout frameLayout = new FrameLayout(c);
        frameLayout.setBackgroundColor(-872415232);
        frameLayout.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogProgram.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DialogProgram.this.dismiss();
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
        LinearLayout head = new LinearLayout(c);
        head.setGravity(16);
        TextView icon = Fx.badge(c, "🎹", -9786881, -14593864, 40, 22.0f);
        head.addView(icon);
        TextView title = new TextView(c);
        title.setText("VOCES");
        title.setTextColor(Fx.GOLD_LIGHT);
        title.setTextSize(17.0f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(0.12f);
        title.setPadding(dp(12.0f), 0, 0, 0);
        head.addView(title, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.countText = new TextView(c);
        this.countText.setTextColor(Fx.MINT);
        this.countText.setTextSize(12.0f);
        this.countText.setTypeface(Typeface.DEFAULT_BOLD);
        this.countText.setPadding(0, 0, dp(12.0f), 0);
        head.addView(this.countText);
        TextView close = new TextView(c);
        close.setText("✕");
        close.setTextColor(-1);
        close.setTextSize(14.0f);
        close.setTypeface(Typeface.DEFAULT_BOLD);
        close.setGravity(17);
        TextView close2 = close;
        close2.setBackground(Fx.grad(-10869456, -13757928, 22.0f, 1442840575, 1.0f, c));
        close2.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogProgram.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DialogProgram.this.dismiss();
            }
        });
        Fx.pressFx(close2);
        head.addView(close2, new LinearLayout.LayoutParams(dp(48.0f), dp(36.0f)));
        linearLayout.addView(head, new LinearLayout.LayoutParams(-1, -2));
        icon.animate().rotationBy(360.0f).setDuration(1200L).start();
        LinearLayout sb = new LinearLayout(c);
        sb.setGravity(16);
        sb.setBackground(Fx.grad(-15921389, -15394786, 24.0f, -11910864, 1.2f, c));
        sb.setPadding(dp(14.0f), 0, dp(8.0f), 0);
        TextView mag = new TextView(c);
        mag.setText("🔍");
        mag.setTextSize(16.0f);
        sb.addView(mag);
        this.search = new EditText(c);
        this.search.setHint("Buscar voz (piano, guitarra, bateria, 25...)");
        this.search.setHintTextColor(-9670016);
        this.search.setTextColor(-1);
        this.search.setTextSize(15.0f);
        this.search.setSingleLine(true);
        this.search.setBackground(null);
        this.search.setPadding(dp(10.0f), 0, dp(10.0f), 0);
        this.search.setImeOptions(268435456);
        sb.addView(this.search, new LinearLayout.LayoutParams(0, dp(42.0f), 1.0f));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(-1, dp(44.0f));
        sblp.topMargin = dp(8.0f);
        linearLayout.addView(sb, sblp);
        this.search.addTextChangedListener(new TextWatcher() { // from class: net.duceng.xmidi.ui.DialogProgram.3
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int a, int b, int d) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int a, int b, int d) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                DialogProgram.this.refilter(false);
            }
        });
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(c);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(c);
        this.chips = new TextView[17];
        int i = -1;
        while (i < 16) {
            final int fam = i;
            TextView ch = new TextView(c);
            ch.setText(i < 0 ? "TODAS" : Fx.familyEmoji(i) + " " + Fx.FAMILY_NAME[i]);
            ch.setTextSize(12.0f);
            ch.setTypeface(Typeface.DEFAULT_BOLD);
            ch.setGravity(17);
            ch.setSingleLine(true);
            TextView close3 = close2;
            ch.setPadding(dp(12.0f), 0, dp(12.0f), 0);
            ch.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogProgram.4
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    DialogProgram.this.family = fam;
                    DialogProgram.this.refilter(true);
                }
            });
            Fx.pressFx(ch);
            this.chips[i + 1] = ch;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(32.0f));
            lp.rightMargin = dp(6.0f);
            chipRow.addView(ch, lp);
            i++;
            mag = mag;
            close2 = close3;
        }
        horizontalScrollView.addView(chipRow);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, dp(34.0f));
        hlp.topMargin = dp(8.0f);
        linearLayout.addView(horizontalScrollView, hlp);
        this.grid = new GridView(c);
        this.grid.setNumColumns(3);
        this.grid.setHorizontalSpacing(dp(8.0f));
        this.grid.setVerticalSpacing(dp(8.0f));
        this.grid.setSelector(new ColorDrawable(0));
        this.grid.setPadding(0, dp(6.0f), 0, dp(4.0f));
        this.grid.setClipToPadding(false);
        this.adapter = new BaseAdapter() { // from class: net.duceng.xmidi.ui.DialogProgram.5
            @Override // android.widget.Adapter
            public int getCount() {
                return DialogProgram.this.shown.size();
            }

            @Override // android.widget.Adapter
            public Object getItem(int i2) {
                return DialogProgram.this.shown.get(i2);
            }

            @Override // android.widget.Adapter
            public long getItemId(int i2) {
                return ((Integer) DialogProgram.this.shown.get(i2)).intValue();
            }

            @Override // android.widget.Adapter
            public View getView(int pos, View convert, ViewGroup parent) {
                final int prog = ((Integer) DialogProgram.this.shown.get(pos)).intValue();
                LinearLayout linearLayout2 = new LinearLayout(c);
                linearLayout2.setGravity(16);
                linearLayout2.setPadding(DialogProgram.this.dp(8.0f), DialogProgram.this.dp(6.0f), DialogProgram.this.dp(8.0f), DialogProgram.this.dp(6.0f));
                linearLayout2.setBackground(Fx.cardBg(c, prog == DialogProgram.this.selected));
                linearLayout2.setMinimumHeight(DialogProgram.this.dp(58.0f));
                int[] col = Fx.voiceColors(prog);
                linearLayout2.addView(Fx.badge(c, Fx.voiceEmoji(prog), col[0], col[1], 42, 20.0f));
                LinearLayout t = new LinearLayout(c);
                t.setOrientation(1);
                t.setPadding(DialogProgram.this.dp(10.0f), 0, 0, 0);
                TextView nm = new TextView(c);
                nm.setText(DialogProgram.this.instruments[prog]);
                nm.setTextColor(prog == DialogProgram.this.selected ? Fx.GOLD_LIGHT : -1);
                nm.setTextSize(13.0f);
                nm.setTypeface(Typeface.DEFAULT_BOLD);
                nm.setMaxLines(2);
                nm.setEllipsize(TextUtils.TruncateAt.END);
                t.addView(nm);
                TextView sub = new TextView(c);
                sub.setText("#" + prog + "  •  " + Fx.FAMILY_NAME[Fx.familyOf(prog)]);
                sub.setTextColor(col[0]);
                sub.setTextSize(10.0f);
                sub.setSingleLine(true);
                t.addView(sub);
                linearLayout2.addView(t, new LinearLayout.LayoutParams(0, -2, 1.0f));
                linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.ui.DialogProgram.5.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        DialogProgram.this.selected = prog;
                        if (DialogProgram.this.onClickListener != null) {
                            DialogProgram.this.onClickListener.onClick(prog);
                        }
                    }
                });
                Fx.pressFx(linearLayout2);
                Fx.popIn(linearLayout2, pos);
                return linearLayout2;
            }
        };
        this.grid.setAdapter((ListAdapter) this.adapter);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        glp.topMargin = dp(6.0f);
        linearLayout.addView(this.grid, glp);
        setContentView(frameLayout);
        refilter(false);
    }

    private void paintChips() {
        for (int i = 0; i < this.chips.length; i++) {
            boolean on = i + (-1) == this.family;
            this.chips[i].setBackground(on ? Fx.grad(Fx.GOLD_LIGHT, Fx.GOLD, 22.0f, -1, 1.0f, getContext()) : Fx.grad(-13420476, -15000026, 22.0f, 1442840575, 1.0f, getContext()));
            this.chips[i].setTextColor(on ? -14018048 : -1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refilter(boolean fromChip) {
        String q = this.search.getText().toString().trim().toLowerCase(Locale.ROOT);
        this.shown.clear();
        for (int i = 0; i < Math.min(130, this.instruments.length); i++) {
            if ((this.family < 0 || Fx.familyOf(i) == this.family) && (q.length() <= 0 || this.instruments[i].toLowerCase(Locale.ROOT).contains(q) || String.valueOf(i).equals(q) || Fx.FAMILY_NAME[Fx.familyOf(i)].toLowerCase(Locale.ROOT).contains(q))) {
                this.shown.add(Integer.valueOf(i));
            }
        }
        paintChips();
        this.countText.setText(this.shown.size() + " voces");
        this.adapter.notifyDataSetChanged();
    }

    @Override // android.app.Dialog
    protected void onStart() {
        super.onStart();
        getWindow().setLayout(-1, -1);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setSoftInputMode(18);
        Immersive.apply(getWindow());
        if (this.panel != null) {
            this.panel.setScaleX(0.9f);
            this.panel.setScaleY(0.9f);
            this.panel.setAlpha(0.0f);
            this.panel.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(240L).start();
        }
    }

    public void setSelected(int pos) {
        this.selected = pos;
        if (this.grid == null) {
            return;
        }
        this.search.setText("");
        this.family = Fx.familyOf(pos);
        refilter(true);
        int idx = this.shown.indexOf(Integer.valueOf(pos));
        if (idx >= 0) {
            this.grid.setSelection(idx);
        }
    }
}
