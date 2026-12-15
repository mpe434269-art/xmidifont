package net.duceng.xmidi;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import net.duceng.xsynth.Synth;
import net.duceng.xsynth.VoiceRouting;

/** Pantalla FUNC -> "Ruteo de voces": que soundfont toca cada familia GM (o cada programa). Construida por codigo, sin XML. */
public class VoiceRoutingUi {
    private final Activity act;
    private final Synth synth;
    private AlertDialog dialog;
    private LinearLayout box;

    public VoiceRoutingUi(Activity act, Synth synth) {
        this.act = act;
        this.synth = synth;
    }

    public void show() {
        try {
            VoiceRouting.load(act);
            ScrollView sv = new ScrollView(act);
            box = new LinearLayout(act);
            box.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(14);
            box.setPadding(pad, pad, pad, pad);
            sv.addView(box);
            dialog = new AlertDialog.Builder(act).setTitle("Ruteo de voces").setView(sv).setPositiveButton("Cerrar", null).create();
            build();
            dialog.show();
        } catch (Throwable t) {
            toast("No se pudo abrir el ruteo de voces");
        }
    }

    private int dp(int v) {
        return (int) (v * act.getResources().getDisplayMetrics().density);
    }

    private void toast(String s) {
        Toast.makeText(act, s, Toast.LENGTH_SHORT).show();
    }

    private TextView label(String s, int color, int size) {
        TextView t = new TextView(act);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        t.setPadding(0, dp(4), 0, dp(4));
        return t;
    }

    private Button button(String s, final Runnable r) {
        Button b = new Button(act);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                r.run();
            }
        });
        return b;
    }

    private void build() {
        box.removeAllViews();
        CheckBox on = new CheckBox(act);
        on.setText("Ruteo de voces activado");
        on.setTextColor(Color.WHITE);
        on.setChecked(VoiceRouting.isEnabled());
        on.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean v) {
                VoiceRouting.setEnabled(act, v);
                synth.refreshRouting(act);
            }
        });
        box.addView(on);
        box.addView(label("Sin reglas, el sonido es el de siempre. Toca una familia para elegir su soundfont (.sf2 de la carpeta sf2). \u25B6 prueba la voz.", 0xffa3a7ad, 12));

        box.addView(label("FAMILIAS", 0xffa3a7ad, 13));
        for (int f = 0; f < 16; f++) {
            familyRow(f);
        }

        box.addView(label("POR PROGRAMA (ajuste fino)", 0xffa3a7ad, 13));
        boolean any = false;
        for (final VoiceRouting.Rule r : VoiceRouting.rules()) {
            if (!r.family) {
                any = true;
                String t = "Programa " + (r.key + 1) + (r.chan >= 0 ? " (canal " + (r.chan + 1) + ")" : "") + " \u2192 " + r.sf + " [banco " + r.bank + ", " + (r.preset < 0 ? "mismo preset" : "preset " + r.preset) + "]  (tocar = borrar)";
                TextView tv = label(t, 0xffcccccc, 13);
                tv.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        VoiceRouting.set(act, false, r.key, r.chan, null, 0, -1);
                        synth.refreshRouting(act);
                        build();
                    }
                });
                box.addView(tv);
            }
        }
        if (!any) {
            box.addView(label("Ninguno", 0xff777777, 13));
        }
        box.addView(button("Agregar ajuste por programa...", new Runnable() {
            public void run() {
                programDialog();
            }
        }));

        box.addView(label("TABLA", 0xffa3a7ad, 13));
        box.addView(button("Restaurar valores originales", new Runnable() {
            public void run() {
                new AlertDialog.Builder(act).setMessage("Se borran todas las reglas y vuelve el sonido de siempre.").setPositiveButton("Restaurar", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        VoiceRouting.reset(act);
                        synth.refreshRouting(act);
                        build();
                        toast("Valores originales");
                    }
                }).setNegativeButton("Cancelar", null).show();
            }
        }));
        LinearLayout row = new LinearLayout(act);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(button("Exportar", new Runnable() {
            public void run() {
                try {
                    ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(ClipData.newPlainText("ruteo", VoiceRouting.export()));
                    toast("Tabla copiada al portapapeles");
                } catch (Throwable t) {
                    toast("No se pudo copiar");
                }
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        row.addView(button("Importar", new Runnable() {
            public void run() {
                try {
                    ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData cd = cm.getPrimaryClip();
                    String txt = (cd != null && cd.getItemCount() > 0 && cd.getItemAt(0).getText() != null) ? cd.getItemAt(0).getText().toString() : "";
                    int n = VoiceRouting.importFrom(act, txt);
                    if (n > 0 || txt.trim().length() == 0) {
                        synth.refreshRouting(act);
                        build();
                        toast(n + " reglas importadas");
                    } else {
                        toast("El portapapeles no tiene una tabla valida");
                    }
                } catch (Throwable t) {
                    toast("No se pudo importar");
                }
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        box.addView(row);
        box.addView(label("Se mantienen cargados como maximo " + Synth.MAX_USER_SF + " soundfonts extra; cada uno usa memoria y tarda en cargar la primera vez.", 0xff777777, 11));
    }

    private void familyRow(final int fam) {
        VoiceRouting.Rule r = VoiceRouting.get(true, fam, VoiceRouting.ANY_CHAN);
        LinearLayout row = new LinearLayout(act);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView tv = label(VoiceRouting.FAMILIES[fam] + "  \u2192  " + (r == null ? "Predeterminado" : r.sf), r == null ? 0xffcccccc : 0xffff9a3c, 14);
        tv.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                pickSoundfont(VoiceRouting.FAMILIES[fam], new Chosen() {
                    public void done(String sf) {
                        VoiceRouting.set(act, true, fam, VoiceRouting.ANY_CHAN, sf, 0, VoiceRouting.SAME);
                        synth.refreshRouting(act);
                        build();
                    }
                });
            }
        });
        row.addView(tv, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button play = new Button(act);
        play.setText("\u25B6");
        play.setMinWidth(0);
        play.setMinimumWidth(0);
        play.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                synth.playRouteTest(fam * 8, 60);
            }
        });
        row.addView(play, new LinearLayout.LayoutParams(-2, -2));
        box.addView(row);
    }

    private interface Chosen {
        void done(String sf);
    }

    /** Lista: "Predeterminado" + los .sf2 instalados. */
    private void pickSoundfont(String title, final Chosen cb) {
        final List<String> names = new ArrayList<>();
        names.add("Predeterminado (como antes)");
        names.addAll(Synth.userSoundfonts());
        new AlertDialog.Builder(act).setTitle(title).setItems(names.toArray(new String[0]), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int which) {
                cb.done(which == 0 ? null : names.get(which));
            }
        }).setNegativeButton("Cancelar", null).show();
    }

    private void programDialog() {
        LinearLayout l = new LinearLayout(act);
        l.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(14);
        l.setPadding(pad, pad, pad, pad);
        final EditText prog = num("Programa GM (1-128)", "");
        final EditText bank = num("Banco del soundfont (0 = normal)", "0");
        final EditText pre = num("Preset del soundfont (vacio = el mismo programa, 1-128)", "");
        l.addView(prog);
        l.addView(bank);
        l.addView(pre);
        new AlertDialog.Builder(act).setTitle("Ajuste por programa").setView(l).setPositiveButton("Elegir soundfont", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) {
                final int p = parse(prog, -1) - 1;
                final int b = Math.max(0, parse(bank, 0));
                final int ps = parse(pre, 0) - 1; // vacio -> -1 = mismo
                if (p < 0 || p > 127) {
                    toast("Programa fuera de rango");
                    return;
                }
                pickSoundfont("Programa " + (p + 1), new Chosen() {
                    public void done(String sf) {
                        VoiceRouting.set(act, false, p, VoiceRouting.ANY_CHAN, sf, b, ps);
                        synth.refreshRouting(act);
                        build();
                        if (sf != null) {
                            synth.playRouteTest(p, 60);
                        }
                    }
                });
            }
        }).setNegativeButton("Cancelar", null).show();
    }

    private EditText num(String hint, String val) {
        EditText e = new EditText(act);
        e.setHint(hint);
        e.setText(val);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        return e;
    }

    private static int parse(EditText e, int def) {
        try {
            String s = e.getText().toString().trim();
            return s.length() == 0 ? def : Integer.parseInt(s);
        } catch (NumberFormatException x) {
            return def;
        }
    }
}
