package net.duceng.xmidi;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import net.duceng.xsynth.FxEngine;

/** FUNC -> "Efectos": interruptor general, tipo de reverb, tipo de chorus y un efecto por parte. Construida por codigo. */
public class FxUi {
    private final Activity act;
    private LinearLayout box;

    public FxUi(Activity act, int bpm) {
        this.act = act;
        FxEngine.setBpm(bpm);
    }

    public void show() {
        try {
            FxEngine.load(act);
            ScrollView sv = new ScrollView(act);
            box = new LinearLayout(act);
            box.setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (14 * act.getResources().getDisplayMetrics().density);
            box.setPadding(pad, pad, pad, pad);
            sv.addView(box);
            AlertDialog d = new AlertDialog.Builder(act).setTitle("Efectos").setView(sv).setPositiveButton("Cerrar", null).create();
            build();
            d.show();
        } catch (Throwable t) {
            Toast.makeText(act, "No se pudo abrir Efectos", Toast.LENGTH_SHORT).show();
        }
    }

    private void build() {
        box.removeAllViews();
        CheckBox cb = new CheckBox(act);
        cb.setText("Efectos activados");
        cb.setChecked(FxEngine.isOn());
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean on) {
                FxEngine.setOn(on);
                FxEngine.save(act);
            }
        });
        box.addView(cb);
        note("Apagado = sonido original. Eco usa el tempo de cuando abriste esta pantalla.");
        picker("Reverb", FxEngine.REVERBS, FxEngine.getRev(), new Pick() {
            public void on(int i) {
                FxEngine.setReverb(i);
            }
        });
        picker("Chorus", FxEngine.CHORUSES, FxEngine.getCho(), new Pick() {
            public void on(int i) {
                FxEngine.setChorus(i);
            }
        });
        note("Reverb y chorus valen para todo el teclado (el motor no los separa por voz).");
        for (int p = 0; p < FxEngine.PARTS.length; p++) {
            final int part = p;
            picker(FxEngine.PARTS[p], FxEngine.FX, FxEngine.getPart(p), new Pick() {
                public void on(int i) {
                    FxEngine.setPart(part, i);
                }
            });
        }
        Button reset = new Button(act);
        reset.setText("Restaurar sonido original");
        reset.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                FxEngine.setReverb(0);
                FxEngine.setChorus(0);
                for (int i = 0; i < FxEngine.PARTS.length; i++) {
                    FxEngine.setPart(i, 0);
                }
                FxEngine.save(act);
                build();
            }
        });
        box.addView(reset);
    }

    private interface Pick {
        void on(int i);
    }

    private void note(String s) {
        TextView t = new TextView(act);
        t.setText(s);
        t.setTextSize(12f);
        box.addView(t);
    }

    private void picker(final String title, final String[] names, int cur, final Pick pick) {
        final Button b = new Button(act);
        b.setAllCaps(false);
        b.setText(title + ": " + names[cur]);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new AlertDialog.Builder(act).setTitle(title).setItems(names, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        pick.on(w);
                        FxEngine.save(act);
                        b.setText(title + ": " + names[w]);
                    }
                }).show();
            }
        });
        box.addView(b);
    }
}
