package net.duceng.xmidi.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import net.duceng.xmidi.util.Immersive;
import net.duceng.xmidi.util.RecPlayer;
import net.duceng.xsynth.R;

/**
 * Se abre al terminar una grabacion de pantalla: permite ponerle nombre, elegir la carpeta y
 * GUARDAR (queda en el cuadro gris "Recordings") o CANCELAR (descarta la grabacion).
 */
public class DialogRecSave extends Dialog {
    private final File file;
    private final File root;
    private File dest;
    private EditText nameEdit;
    private TextView folderBtn;

    private static DialogRecSave openDialog;

    /** Muestra el dialogo para la grabacion `path` (si la pantalla ya no existe, la grabacion se queda con su nombre). */
    public static void show(Activity a, String path) {
        if (a == null || path == null) {
            return;
        }
        File f = new File(path);
        if (!f.isFile()) {
            return;
        }
        if (a.isFinishing() || a.isDestroyed()) {
            RecPlayer.get(a).select(f);
            return;
        }
        if (openDialog != null && openDialog.isShowing()) {
            try {
                openDialog.dismiss();
            } catch (RuntimeException ignored) {
            }
        }
        DialogRecSave d = new DialogRecSave(a, f);
        openDialog = d;
        d.show();
    }

    private DialogRecSave(Context c, File f) {
        super(c, R.style.dialog);
        this.file = f;
        this.root = RecPlayer.rootDir();
        File par = f.getParentFile();
        this.dest = par != null ? par : this.root;
        setCancelable(false);
    }

    private int dp(float v) {
        return Fx.dp(getContext(), v);
    }

    private TextView pill(String text, int top, int bottom, int textColor, View.OnClickListener l) {
        TextView t = new TextView(getContext());
        t.setText(text);
        t.setTextColor(textColor);
        t.setTextSize(14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setPadding(dp(18), 0, dp(18), 0);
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
        FrameLayout scrim = new FrameLayout(c);
        scrim.setBackgroundColor(0xcc000000);
        LinearLayout p = new LinearLayout(c);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setBackgroundResource(R.drawable.bg_panel_metal);
        p.setPadding(dp(18), dp(14), dp(18), dp(14));
        p.setClickable(true);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(dp(440), -2);
        plp.gravity = Gravity.CENTER;
        scrim.addView(p, plp);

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
        title.setText("GRABACION TERMINADA");
        title.setTextColor(Fx.GOLD_LIGHT);
        title.setTextSize(16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titles.addView(title);
        TextView sub = new TextView(c);
        sub.setText("Ponle nombre y guardala en Recordings");
        sub.setTextColor(0xff9aa3b2);
        sub.setTextSize(11);
        titles.addView(sub);
        head.addView(titles, new LinearLayout.LayoutParams(0, -2, 1f));
        p.addView(head);

        this.nameEdit = new EditText(c);
        this.nameEdit.setText(RecPlayer.baseName(this.file));
        this.nameEdit.setSingleLine(true);
        this.nameEdit.setTextColor(Color.WHITE);
        this.nameEdit.setHintTextColor(0xff6c7280);
        this.nameEdit.setHint("Nombre de la grabacion");
        this.nameEdit.setTextSize(16);
        this.nameEdit.setBackground(Fx.grad(0xff0d0f13, 0xff15181e, 14, 0xff4a4130, 1.2f, c));
        this.nameEdit.setPadding(dp(14), 0, dp(14), 0);
        this.nameEdit.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        this.nameEdit.selectAll();
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, dp(46));
        nlp.topMargin = dp(12);
        p.addView(this.nameEdit, nlp);

        this.folderBtn = new TextView(c);
        this.folderBtn.setTextColor(0xffffcf5a);
        this.folderBtn.setTextSize(13);
        this.folderBtn.setTypeface(Typeface.DEFAULT_BOLD);
        this.folderBtn.setGravity(Gravity.CENTER_VERTICAL);
        this.folderBtn.setSingleLine(true);
        this.folderBtn.setEllipsize(android.text.TextUtils.TruncateAt.END);
        this.folderBtn.setPadding(dp(14), 0, dp(14), 0);
        this.folderBtn.setBackground(Fx.grad(0xff2a2f3a, 0xff171a21, 14, 0xff3a3f4c, 1f, c));
        this.folderBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickFolder();
            }
        });
        Fx.pressFx(this.folderBtn);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, dp(42));
        flp.topMargin = dp(8);
        p.addView(this.folderBtn, flp);
        updateFolder();

        LinearLayout btns = new LinearLayout(c);
        btns.setGravity(Gravity.END);
        TextView cancel = pill("CANCELAR", 0xff5a2530, 0xff2e1218, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDiscard();
            }
        });
        btns.addView(cancel, new LinearLayout.LayoutParams(-2, dp(40)));
        TextView save = pill("GUARDAR", 0xff4be39a, 0xff0f7a58, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, dp(40));
        slp.leftMargin = dp(10);
        btns.addView(save, slp);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = dp(14);
        p.addView(btns, blp);
        setContentView(scrim);
    }

    @Override
    protected void onStart() {
        super.onStart();
        getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        Immersive.apply(getWindow());
    }

    private void updateFolder() {
        this.folderBtn.setText("Carpeta:  " + DialogRec.dirLabel(this.root, this.dest) + "   ▾");
    }

    private void pickFolder() {
        final ArrayList<File> dirs = new ArrayList<File>();
        dirs.add(this.root);
        DialogRec.collectDirs(this.root, dirs, null, 0);
        final String[] names = new String[dirs.size() + 1];
        for (int i = 0; i < dirs.size(); i++) {
            names[i] = DialogRec.dirLabel(this.root, dirs.get(i));
        }
        names[dirs.size()] = "📁+  Nueva carpeta...";
        new AlertDialog.Builder(getContext()).setTitle("Guardar en...").setItems(names, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int which) {
                if (which < dirs.size()) {
                    dest = dirs.get(which);
                    updateFolder();
                } else {
                    askNewFolder();
                }
            }
        }).setNegativeButton("Cancelar", null).show();
    }

    private void askNewFolder() {
        final EditText et = new EditText(getContext());
        et.setHint("Nombre de la carpeta");
        et.setSingleLine(true);
        new AlertDialog.Builder(getContext()).setTitle("Nueva carpeta").setView(et)
                .setPositiveButton("Crear", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        String n = et.getText().toString().trim().replaceAll("[\\\\/:*?\"<>|]", "_");
                        if (n.length() == 0) {
                            return;
                        }
                        File f = new File(root, n);
                        if (f.isDirectory() || f.mkdirs()) {
                            dest = f;
                            updateFolder();
                        } else {
                            Toast.makeText(getContext(), "No se pudo crear la carpeta", Toast.LENGTH_SHORT).show();
                        }
                    }
                }).setNegativeButton("Cancelar", null).show();
    }

    private void save() {
        String n = this.nameEdit.getText().toString().trim().replaceAll("[\\\\/:*?\"<>|]", "_");
        if (n.length() == 0) {
            n = RecPlayer.baseName(this.file);
        }
        String ext = RecPlayer.extOf(this.file);
        File target = new File(this.dest, n + ext);
        if (!target.equals(this.file)) {
            int k = 2;
            while (target.exists()) {
                target = new File(this.dest, n + " (" + k + ")" + ext);
                k++;
            }
            if (!this.dest.exists()) {
                this.dest.mkdirs();
            }
            if (!this.file.renameTo(target)) {
                Toast.makeText(getContext(), "No se pudo renombrar; se queda como " + this.file.getName(), Toast.LENGTH_LONG).show();
                target = this.file;
            }
        }
        RecPlayer.get(getContext()).select(target);
        Toast.makeText(getContext(), "Guardada en Recordings: " + target.getName(), Toast.LENGTH_LONG).show();
        dismiss();
    }

    private void confirmDiscard() {
        new AlertDialog.Builder(getContext()).setTitle("Descartar grabacion")
                .setMessage("¿Seguro? La grabacion se borrara y no se podra recuperar.")
                .setPositiveButton("Descartar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        file.delete();
                        Toast.makeText(getContext(), "Grabacion descartada", Toast.LENGTH_SHORT).show();
                        dismiss();
                    }
                }).setNegativeButton("Volver", null).show();
    }
}
