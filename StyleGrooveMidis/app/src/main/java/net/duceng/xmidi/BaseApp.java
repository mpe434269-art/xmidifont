package net.duceng.xmidi;

import android.content.DialogInterface;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import net.duceng.midi.MidiFile;
import net.duceng.xmidi.ui.DialogExplorer;
import net.duceng.xmidi.ui.DialogMidi;
import net.duceng.xmidi.ui.DialogTrack;
import net.duceng.xmidi.ui.XDialog;
import net.duceng.xmidi.util.Importer;
import net.duceng.xmidi.util.RecorderService;
import net.duceng.xsynth.R;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes4.dex */
public abstract class BaseApp extends Base {
    private static final int REQ_MIC = 7732;
    private static final int REQ_PROJECTION = 7731;
    private DialogExplorer dialogFile;
    protected String[] drums;
    protected String[] instruments;
    protected Synth synth;

    @Override // net.duceng.xmidi.Base, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.synth = Synth.getInstance();
        this.synth.setStatusListener(new Synth.StatusListener() { // from class: net.duceng.xmidi.BaseApp.1
            @Override // net.duceng.xsynth.Synth.StatusListener
            public void onStatusChanged(final boolean playing) {
                BaseApp.this.runOnUiThread(new Runnable() { // from class: net.duceng.xmidi.BaseApp.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        View v = BaseApp.this.findViewById(R.id.act_play);
                        if ((v instanceof ImageButton) && ((ImageButton) v).getDrawable() != null) {
                            ((ImageButton) v).getDrawable().setLevel(playing ? 1 : 2);
                        }
                    }
                });
            }
        });
        this.instruments = getResources().getStringArray(R.array.preset_instruments);
        this.drums = getResources().getStringArray(R.array.preset_drums);
        LinearLayout linearLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.menu_fixed, (ViewGroup) null);
        while (linearLayout.getChildCount() > 0) {
            View childAt = linearLayout.getChildAt(0);
            linearLayout.removeView(childAt);
            this.listMore.add(childAt);
            childAt.setOnClickListener(this.menuClickListener);
        }
        LinearLayout linearLayout2 = (LinearLayout) getLayoutInflater().inflate(R.layout.action_top, (ViewGroup) null);
        while (linearLayout2.getChildCount() > 0) {
            View childAt2 = linearLayout2.getChildAt(0);
            linearLayout2.removeView(childAt2);
            this.listTop.add(childAt2);
            childAt2.setOnClickListener(this.actionClickListener);
            if (childAt2.getId() == R.id.act_play) {
                childAt2.setOnLongClickListener(new View.OnLongClickListener() { // from class: net.duceng.xmidi.BaseApp.2
                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View v) {
                        BaseApp.this.synth.stop();
                        ImageButton ibMidi = (ImageButton) BaseApp.this.findViewById(R.id.act_play);
                        ibMidi.getDrawable().setLevel(0);
                        return true;
                    }
                });
            }
        }
        LinearLayout linearLayout3 = (LinearLayout) getLayoutInflater().inflate(R.layout.action_bottom, (ViewGroup) null);
        while (linearLayout3.getChildCount() > 0) {
            View childAt3 = linearLayout3.getChildAt(0);
            linearLayout3.removeView(childAt3);
            this.listBottom.add(childAt3);
            childAt3.setOnClickListener(this.actionClickListener);
            if (childAt3.getId() == R.id.act_beat) {
                ((ImageButton) childAt3).getDrawable().setLevel(this.synth.isBeating() ? 1 : 0);
                childAt3.setOnLongClickListener(new View.OnLongClickListener() { // from class: net.duceng.xmidi.BaseApp.3
                    private DialogMidi dialogSynth;

                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View v) {
                        if (this.dialogSynth == null) {
                            this.dialogSynth = new DialogMidi(BaseApp.this, BaseApp.this.synth);
                        }
                        this.dialogSynth.show();
                        return true;
                    }
                });
            } else if (childAt3.getId() == R.id.act_record) {
                View.OnLongClickListener onLongClickListener = new View.OnLongClickListener() { // from class: net.duceng.xmidi.BaseApp.4
                    private EditText et;
                    private XDialog save;

                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View v) {
                        Toast.makeText(BaseApp.this, "Grabaciones MP3: " + Synth.PATH_RECORDINGS, 1).show();
                        return true;
                    }

                    /* JADX INFO: renamed from: net.duceng.xmidi.BaseApp$4$1, reason: invalid class name */
                    class AnonymousClass1 implements View.OnClickListener {
                        final /* synthetic */ EditText val$etFinal;

                        AnonymousClass1(EditText editText) {
                            this.val$etFinal = editText;
                        }

                        @Override // android.view.View.OnClickListener
                        public void onClick(View v2) {
                            BaseApp.this.saveFile(this.val$etFinal.getText().toString());
                        }
                    }

                    /* JADX INFO: renamed from: net.duceng.xmidi.BaseApp$4$2, reason: invalid class name */
                    class AnonymousClass2 implements View.OnClickListener {
                        AnonymousClass2() {
                        }

                        @Override // android.view.View.OnClickListener
                        public void onClick(View v2) {
                            BaseApp.this.synth.getRecordTrack().getEvents().clear();
                        }
                    }
                };
                childAt3.setOnLongClickListener(onLongClickListener);
                childAt3.setTag(onLongClickListener);
            }
        }
        this.title.setBackgroundResource(R.drawable.bg_spinner);
        this.title.setPadding(4, 0, 8, 0);
        this.title.setClickable(true);
        this.title.setOnClickListener(this.actionClickListener);
        this.title.setOnLongClickListener(new View.OnLongClickListener() { // from class: net.duceng.xmidi.BaseApp.5
            private DialogTrack dialogTrack;

            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                if (BaseApp.this.synth.getFile() == null) {
                    return true;
                }
                if (this.dialogTrack == null) {
                    this.dialogTrack = new DialogTrack(BaseApp.this, BaseApp.this.synth);
                    this.dialogTrack.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: net.duceng.xmidi.BaseApp.5.1
                        @Override // android.content.DialogInterface.OnDismissListener
                        public void onDismiss(DialogInterface dialog) {
                            BaseApp.this.onTrackChanged();
                        }
                    });
                }
                this.dialogTrack.show();
                return true;
            }
        });
    }

    @Override // net.duceng.xmidi.Base, android.app.Activity
    protected void onStart() {
        this.title.setTag(this.title.getText());
        if (this.synth.getFile() != null) {
            onMidiChanged(this.synth.getFile());
        }
        super.onStart();
        syncRecordButton();
    }

    @Override // android.app.Activity
    protected void onStop() {
        super.onStop();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        this.synth.setStatusListener(null);
        this.synth.stop();
        this.synth.setBeating(false);
        this.synth.freeInstance();
        System.gc();
        super.onDestroy();
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu menu) {
        showMenu();
        return false;
    }

    @Override // net.duceng.xmidi.Base
    protected void onActionClick(View view) {
        switch (view.getId()) {
            case R.id.act_beat /* 2131034114 */:
                this.synth.setBeating(true ^ this.synth.isBeating());
                ((ImageButton) findViewById(R.id.act_beat)).getDrawable().setLevel(this.synth.isBeating() ? 1 : 0);
                break;
            case R.id.act_drums /* 2131034115 */:
                finish();
                startActivity(new Intent(this, (Class<?>) Drums.class));
                break;
            case R.id.act_guitar /* 2131034117 */:
                finish();
                startActivity(new Intent(this, (Class<?>) Guitar.class));
                break;
            case R.id.act_keyboard /* 2131034118 */:
                finish();
                startActivity(new Intent(this, (Class<?>) Keyboard.class));
                break;
            case R.id.act_metronome /* 2131034119 */:
                finish();
                startActivity(new Intent(this, (Class<?>) Metronome.class));
                break;
            case R.id.act_play /* 2131034120 */:
                if (this.synth.isPlaying()) {
                    this.synth.pause();
                } else {
                    this.synth.play();
                }
                ((ImageButton) findViewById(R.id.act_play)).getDrawable().setLevel(this.synth.isPlaying() ? 1 : 2);
                break;
            case R.id.act_record /* 2131034121 */:
                toggleAudioRecording();
                break;
            case R.id.title /* 2131034302 */:
                showMidi();
                break;
            default:
                super.onActionClick(view);
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncRecordButton() {
        ImageButton imageButton = (ImageButton) findViewById(R.id.act_record);
        if (imageButton != null) {
            imageButton.getDrawable().setLevel(RecorderService.running ? 1 : 0);
        }
    }

    protected void toggleAudioRecording() {
        if (RecorderService.running) {
            startService(new Intent(this, (Class<?>) RecorderService.class).setAction(RecorderService.ACTION_STOP));
            return;
        }
        if (Build.VERSION.SDK_INT < 29) {
            Toast.makeText(this, "Grabar audio requiere Android 10 o superior", 1).show();
        } else if (checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
            requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, REQ_MIC);
        } else {
            MediaProjectionManager mgr = (MediaProjectionManager) getSystemService("media_projection");
            startActivityForResult(mgr.createScreenCaptureIntent(), REQ_PROJECTION);
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_MIC) {
            if (grantResults.length > 0 && grantResults[0] == 0) {
                toggleAudioRecording();
            } else {
                Toast.makeText(this, "Sin permiso de audio no se puede grabar", 1).show();
            }
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 4103) {
            if (resultCode == -1 && data != null && data.getData() != null) {
                Importer.importAsync(this, data.getData(), new File(Synth.PATH_MIDI), new String[]{"mid", "midi", "kar"}, "mid", new Importer.Callback() { // from class: net.duceng.xmidi.BaseApp.6
                    @Override // net.duceng.xmidi.util.Importer.Callback
                    public void onResult(File dest, boolean originalRemoved, String error) {
                        if (error != null || dest == null) {
                            Toast.makeText(BaseApp.this, error != null ? error : "No se pudo importar el MIDI.", 1).show();
                        } else {
                            Toast.makeText(BaseApp.this, "MIDI importado: " + dest.getName(), 1).show();
                            BaseApp.this.onMidiChanged(dest);
                        }
                    }
                });
                return;
            }
            return;
        }
        if (requestCode != REQ_PROJECTION) {
            return;
        }
        if (resultCode != -1 || data == null) {
            Toast.makeText(this, "Grabacion cancelada", 0).show();
            return;
        }
        RecorderService.listener = new RecorderService.Listener() { // from class: net.duceng.xmidi.BaseApp.7
            @Override // net.duceng.xmidi.util.RecorderService.Listener
            public void onFinished(String path, String error) {
                BaseApp.this.syncRecordButton();
                if (error != null) {
                    Toast.makeText(BaseApp.this, error, 1).show();
                } else if (path != null) {
                    Toast.makeText(BaseApp.this, "Guardado: " + path, 1).show();
                }
            }
        };
        Intent svc = new Intent(this, (Class<?>) RecorderService.class).setAction(RecorderService.ACTION_START);
        svc.putExtra(RecorderService.EXTRA_CODE, resultCode);
        svc.putExtra(RecorderService.EXTRA_DATA, data);
        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(svc);
        } else {
            startService(svc);
        }
        ((ImageButton) findViewById(R.id.act_record)).getDrawable().setLevel(1);
    }

    public void saveFile(String fileName) {
        File f = new File(String.valueOf(Synth.PATH_RECORD) + "/" + fileName);
        MidiFile mf = this.synth.getMidiFile();
        if (this.synth.getRecordTrack() != null) {
            mf.addTrack(this.synth.getRecordTrack());
        }
        try {
            FileOutputStream fos = new FileOutputStream(f);
            mf.write(fos);
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    protected String getPresetName(int ch) {
        int p = this.synth.getPreset(ch);
        boolean isdrum = this.synth.getBank(ch) == Synth.DRUMS_BANK;
        if (getResources().getConfiguration().orientation == 1) {
            return String.valueOf(ch) + ":" + (isdrum ? this.synth.drumLabel(p, this.drums) : this.instruments[p]);
        }
        return String.valueOf(ch) + ":" + (isdrum ? String.valueOf(p) + "X" : Integer.valueOf(p));
    }

    private void showMidi() {
        if (this.dialogFile == null) {
            this.dialogFile = new DialogExplorer(this, this.synth);
            this.dialogFile.setOnSelectListener(new DialogExplorer.OnSelectListener() { // from class: net.duceng.xmidi.BaseApp.8
                @Override // net.duceng.xmidi.ui.DialogExplorer.OnSelectListener
                public void onSelect(File f) {
                    BaseApp.this.onMidiChanged(f);
                    BaseApp.this.dialogFile.dismiss();
                }
            });
        }
        this.dialogFile.show();
    }

    protected void onMidiChanged(final File f) {
        if (this.synth.getFile() == null || !this.synth.getFile().equals(f)) {
            if (f != null && f.exists()) {
                this.title.setText("Cargando " + f.getName() + "...");
            }
            this.synth.setFileAsync(f, new Runnable() { // from class: net.duceng.xmidi.BaseApp.9
                @Override // java.lang.Runnable
                public void run() {
                    BaseApp.this.finishMidiLoad(f);
                }
            });
            return;
        }
        finishMidiLoad(f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finishMidiLoad(File f) {
        if (f != null && f.exists()) {
            this.title.setText(f.getName());
        } else if (this.title.getTag() != null) {
            this.title.setText((String) this.title.getTag());
        }
        onMidiLoaded(f);
    }

    protected void onMidiLoaded(File f) {
    }

    protected void onTrackChanged() {
    }
}
