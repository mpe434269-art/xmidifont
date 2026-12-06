package net.duceng.xmidi;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Process;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadFactory;
import net.duceng.midi.EventChannel;
import net.duceng.midi.MetaTempo;
import net.duceng.midi.MidiEvent;
import net.duceng.midi.StyFile;
import net.duceng.xmidi.ui.DialogChannel;
import net.duceng.xmidi.ui.DialogChord;
import net.duceng.xmidi.ui.DialogPercussion;
import net.duceng.xmidi.ui.DialogPreset;
import net.duceng.xmidi.ui.DialogSty;
import net.duceng.xmidi.ui.DialogTonality;
import net.duceng.xmidi.ui.Fx;
import net.duceng.xmidi.util.Chords;
import net.duceng.xmidi.util.Importer;
import net.duceng.xmidi.util.MyArray;
import net.duceng.xmidi.util.RightHand;
import net.duceng.xmidi.util.StyleEngine;
import net.duceng.xmidi.widgets.KeyPad;
import net.duceng.xmidi.widgets.PianoBoard;
import net.duceng.xmidi.widgets.TempoKnob;
import net.duceng.xsynth.R;
import net.duceng.xsynth.SoundStudio;
import net.duceng.xsynth.Synth;
import net.sourceforge.lame.mp3.Lame;

/* JADX INFO: loaded from: classes4.dex */
public class Drums extends BaseApp {
    private static final String BREAK = "BREAK";
    private static final int COLOR_BLUE = -14043402;
    private static final int COLOR_GOLD = -3562148;
    private static final int COLOR_ORANGE = -24038;
    private static final String PREF_ARMED = "drums_armed";
    private static final String PREF_AUTO_FILL = "drums_auto_fill";
    private static final String PREF_CHORDS = "drums_chords18";
    private static final String PREF_CHORD_SEL = "drums_chord_selected";
    private static final String PREF_HARM_ON = "drums_harmony_on";
    private static final String PREF_HARM_TYPE = "drums_harmony_type";
    private static final String PREF_STY = "drums_sty_path";
    private static final String PREF_STYLE_VOL = "drums_style_vol";
    private static final String PREF_TONALITY = "drums_tonality";
    private static final String PREF_VOICE1 = "drums_voice1_on";
    private static final String PREF_VOICE2 = "drums_voice2_on";
    private static final String PREF_VOICE_STATE = "drums_voice_state_";
    private static final int STOP_BASS_CHAN = 2;
    private static final int STOP_STR_CHAN = 3;
    private ImageButton bAuto;
    private Button bKeyboard;
    private ImageButton bLock;
    private Button bPreset;
    private Button bSustain;
    private Button btnAcmp;
    private Button btnFile;
    private ImageButton btnPlay;
    private Button btnTonality;
    private DialogChannel channDialog;
    private Chords.Chord chord;
    private Button chordLongBtn;
    private DialogChord dialogChordRef;
    private DialogPercussion dialogPercRef;
    private DialogSty dialogStyRef;
    private DialogTonality dialogTonalityRef;
    private View divh;
    private View divv;
    private ImageView drumIcon;
    private Button drumLongBtn;
    private StyleEngine engine;
    private Handler handler;
    private DialogPreset keyboardPreset;
    private LinearLayout layoutKeys;
    private LinearLayout layoutManual;
    private LinearLayout layoutTop;
    private TextView lcdArt;
    private TextView lcdGenre;
    private TextView lcdTitle;
    private KeyPad padAutoFill;
    private KeyPad padFade;
    private KeyPad padHarmony;
    private KeyPad padStart;
    private KeyPad padSustain;
    private KeyPad padSync;
    private String[] percussions;
    private PianoBoard piano;
    private View progressBar;
    private LinearLayout quickBar;
    private ProgressBar quickTempoBar;
    private TextView quickTempoText;
    private ExtraTools regTools;
    private DialogPreset rhythmPreset;
    private RightHand rightHand;
    private SeekBar seekStyleVol;
    private SeekBar seekTempo;
    private StyFile styFile;
    private TextView styleVolValue;
    private Drawable sustainBg;
    private TempoKnob tempoKnob;
    private TextView tempoValue;
    private static final String[] INTRO = {"Intro A", "Intro B", "Intro C"};
    private static final String[] MAIN = {"Main A", "Main B", "Main C", "Main D"};
    private static final String[] ENDING = {"Ending A", "Ending B", "Ending C"};
    private static final String[] ROMAN = {"I", "II", "III"};
    private static final String[] LETTER = {"A", "B", "C", "D"};
    private static byte NOTE_BASE = (byte) 27;
    private static byte NOTE_CHAN = (byte) 9;
    private static String STY_DEFAULT = "Sample4.sty";
    private static final int[][] STOP_FAMILIES = {new int[]{0, 4, 7}, new int[]{0, 3, 7}, new int[]{0, 4, 7, 10}, new int[]{0, 3, 7, 10}};
    private int[] notes15 = {9, 10, 11, 14, 16, 18, 20, 21, 23, 15, 17, 19, 22, 24, 26};
    private final DialogPreset[] voiceDialogs = new DialogPreset[2];
    private final TextView[] voiceNames = new TextView[2];
    private final TextView[] voiceVols = new TextView[2];
    private final ImageView[] voiceToggles = new ImageView[2];
    private final LinearLayout[] layoutBtns = new LinearLayout[5];
    private final Button[] btnChords = new Button[18];
    private final Button[] btnDrums = new Button[15];
    private final HashMap<String, KeyPad> padByName = new HashMap<>();
    private final Chords gChords = new Chords();
    private volatile boolean destroyed = false;
    private volatile boolean playing = false;
    private boolean auto = true;
    private boolean startedBySynth = false;
    private boolean sustainOn = false;
    private boolean metroOn = false;
    private boolean sectionTouched = false;
    private boolean autoFill = true;
    private boolean updatingUi = false;
    private int tonalityIndex = 0;
    private ArrayList<EventChannel> baseApplied = new ArrayList<>();
    private String armed = "Main A";
    private String curSec = null;
    private String nextSec = null;
    private String lastMainUi = null;
    private boolean breakFlag = false;
    private boolean blinkOn = false;
    private String preStart = null;
    private final Runnable preBlink = new Runnable() { // from class: net.duceng.xmidi.Drums.1
        @Override // java.lang.Runnable
        public void run() {
            if (!Drums.this.destroyed && Drums.this.preStart != null && !Drums.this.playing) {
                Drums.this.blinkOn = !Drums.this.blinkOn;
                Drums.this.refreshLeds();
                int mpqn = Drums.this.synth.getMidiFile().getTempo().getMpqn();
                Drums.this.handler.postDelayed(this, Math.max(120, (mpqn > 0 ? mpqn : MetaTempo.DEFAULT_MPQN) / 2000));
            }
        }
    };
    private float userGain = 1.0f;
    private float fadeGain = 1.0f;
    private boolean fadeArmed = false;
    private boolean fading = false;
    private boolean fadeIn = true;
    private long fadeStart = 0L;
    private int fadeDur = 3000;
    private final Runnable blinkOff = new Runnable() { // from class: net.duceng.xmidi.Drums.2
        @Override // java.lang.Runnable
        public void run() {
            Drums.this.blinkOn = false;
            Drums.this.refreshLeds();
        }
    };
    private final Runnable fadeTick = new Runnable() { // from class: net.duceng.xmidi.Drums.3
        @Override // java.lang.Runnable
        public void run() {
            if (!Drums.this.destroyed && Drums.this.fading) {
                long el = SystemClock.uptimeMillis() - Drums.this.fadeStart;
                float t = Math.min(1.0f, el / Drums.this.fadeDur);
                Drums.this.fadeGain = Drums.this.fadeIn ? t : (1.0f - t) * (1.0f - (0.5f * t));
                Drums.this.applyStyleGain();
                Drums.this.padFade.setLed((el / 200) % 2 == 0 ? 1 : 0);
                if (t >= 1.0f) {
                    Drums.this.finishFade();
                } else {
                    Drums.this.handler.postDelayed(this, 40L);
                }
            }
        }
    };
    private final PianoBoard.PianoBoardListener keyListener = new PianoBoard.PianoBoardListener() { // from class: net.duceng.xmidi.Drums.4
        @Override // net.duceng.xmidi.widgets.PianoBoard.PianoBoardListener
        public void onKeysChanged(int note, int val) {
            if (Drums.this.destroyed) {
                return;
            }
            Drums.this.lastKeyTime = SystemClock.uptimeMillis();
            if (val > 0) {
                Drums.access$1508(Drums.this);
                Drums.this.rightHand.noteOn(note, val);
            } else {
                Drums.this.keysDown = Math.max(0, Drums.this.keysDown - 1);
                Drums.this.rightHand.noteOff(note);
            }
        }
    };
    private volatile long lastKeyTime = 0L;
    private volatile int keysDown = 0;
    private final View.OnTouchListener chordTouchListener = new View.OnTouchListener() { // from class: net.duceng.xmidi.Drums.5
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View v, MotionEvent event) {
            int act = event.getAction() & 255;
            if (act == 0) {
                Drums.this.chordSelect((Button) v);
                Drums.this.stopChordDown((Button) v);
                return false;
            }
            if (act == 1 || act == 3) {
                Drums.this.stopChordRelease();
                return false;
            }
            return false;
        }
    };
    private final View.OnLongClickListener chordLongClickListener = new View.OnLongClickListener() { // from class: net.duceng.xmidi.Drums.6
        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View v) {
            if (Drums.this.keysDown > 0 || SystemClock.uptimeMillis() - Drums.this.lastKeyTime < 1200) {
                return true;
            }
            if (Drums.this.acmpOn && !Drums.this.playing) {
                return true;
            }
            Drums.this.chordLongBtn = (Button) v;
            if (Drums.this.dialogChordRef == null) {
                Drums.this.dialogChordRef = new DialogChord(Drums.this, Drums.this.gChords);
                Drums.this.dialogChordRef.setOnSelectListener(new DialogChord.OnSelectListener() { // from class: net.duceng.xmidi.Drums.6.1
                    @Override // net.duceng.xmidi.ui.DialogChord.OnSelectListener
                    public boolean onSelect(int idx) {
                        if (idx >= 48) {
                            Drums.this.dialogChordRef.dismiss();
                            Drums.this.pickExtendedChord(Drums.this.chordLongBtn);
                            return true;
                        }
                        Chords.Chord c = Drums.this.gChords.getChord(idx);
                        Drums.this.setChordBtn(Drums.this.chordLongBtn, c);
                        Drums.this.saveChords();
                        if (Drums.this.chordLongBtn.isSelected()) {
                            Drums.this.chord = c;
                            if (Drums.this.engine != null) {
                                Drums.this.engine.setChord(c);
                            }
                            Drums.this.applyHarmonyChord();
                        }
                        Drums.this.dialogChordRef.dismiss();
                        return true;
                    }
                });
            }
            Drums.this.dialogChordRef.show();
            return true;
        }
    };
    private final View.OnTouchListener drumTouchListener = new View.OnTouchListener() { // from class: net.duceng.xmidi.Drums.7
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View v, MotionEvent event) {
            int action = event.getAction() & 255;
            if (action == 0) {
                Drums.this.synth.noteOn(((Integer) v.getTag()).byteValue(), (byte) 100);
                return false;
            }
            if (action == 1) {
                Drums.this.synth.noteOff(((Integer) v.getTag()).byteValue());
            }
            return false;
        }
    };
    private final View.OnLongClickListener drumLongClickListener = new View.OnLongClickListener() { // from class: net.duceng.xmidi.Drums.8
        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View v) {
            Drums.this.drumLongBtn = (Button) v;
            if (Drums.this.dialogPercRef == null) {
                Drums.this.dialogPercRef = new DialogPercussion(Drums.this, Drums.this.percussions);
                Drums.this.dialogPercRef.setOnSelectListener(new DialogPercussion.OnSelectListener() { // from class: net.duceng.xmidi.Drums.8.1
                    @Override // net.duceng.xmidi.ui.DialogPercussion.OnSelectListener
                    public boolean onSelect(int idx) {
                        Drums.this.drumLongBtn.setText(Drums.this.percussions[idx]);
                        Drums.this.drumLongBtn.setTag(Integer.valueOf(Drums.NOTE_BASE + idx));
                        Drums.this.dialogPercRef.dismiss();
                        return true;
                    }
                });
            }
            Drums.this.dialogPercRef.show();
            return true;
        }
    };
    private final TextView[] voiceIcons = new TextView[2];
    private boolean stopVoicesReady = false;
    private int stopBassNote = -1;
    private int[] stopStrNotes = null;
    private int autoVarBars = 0;
    private int autoVarCount = 0;
    private int countState = 0;
    private final Runnable[] countTasks = new Runnable[6];
    private volatile float switchGain = 1.0f;
    private boolean syncStart = false;
    private boolean acmpOn = true;
    private final ArrayList<Long> quickTaps = new ArrayList<>();

    static /* synthetic */ int access$1508(Drums x0) {
        int i = x0.keysDown;
        x0.keysDown = i + 1;
        return i;
    }

    @Override // net.duceng.xmidi.BaseApp, net.duceng.xmidi.Base, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.drums);
        this.synth.setStyleMix(true);
        this.rightHand = new RightHand(this.synth);
        this.title.setText(R.string.drums);
        this.bPreset = this.title;
        this.title.setOnLongClickListener(new View.OnLongClickListener() { // from class: net.duceng.xmidi.Drums.9
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                if (Drums.this.rhythmPreset == null) {
                    Drums.this.rhythmPreset = new DialogPreset(Drums.this, Drums.this.synth);
                    Drums.this.rhythmPreset.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: net.duceng.xmidi.Drums.9.1
                        @Override // android.content.DialogInterface.OnDismissListener
                        public void onDismiss(DialogInterface dialog) {
                            Drums.this.bPreset.setText(Drums.this.getPresetName(Drums.this.synth.getRecordChan()));
                        }
                    });
                }
                Drums.this.rhythmPreset.setChannel(Drums.this.synth.getRecordChan());
                Drums.this.rhythmPreset.show();
                return true;
            }
        });
        for (int i = 0; i < this.listMore.size(); i++) {
            if (this.listMore.get(i).getId() == R.id.act_drums) {
                ((Button) this.listMore.get(i)).setBackgroundResource(R.color.focused);
                this.listMore.get(i).setVisibility(8);
                this.listMore.get(i + 1).setVisibility(8);
                break;
            }
        }
        LinearLayout layout = (LinearLayout) getLayoutInflater().inflate(R.layout.action_drums, (ViewGroup) null);
        while (layout.getChildCount() > 0) {
            View child = layout.getChildAt(0);
            layout.removeView(child);
            this.listBottom.add(child);
            child.setOnClickListener(this.actionClickListener);
            if (child.getId() == R.id.drums_keyboard) {
                this.bKeyboard = (Button) child;
            } else if (child.getId() == R.id.drums_sustain) {
                this.bSustain = (Button) child;
                if (child.getBackground() != null && child.getBackground().getConstantState() != null) {
                    this.sustainBg = child.getBackground().getConstantState().newDrawable();
                }
            } else if (child.getId() == R.id.drums_lock) {
                this.bLock = (ImageButton) child;
            } else if (child.getId() == R.id.drums_auto) {
                this.bAuto = (ImageButton) child;
            }
        }
        this.handler = new Handler();
        applyScreenPrefs();
        setupQuickBar();
        SoundStudio.init(this, this.synth);
        this.layoutTop = (LinearLayout) findViewById(R.id.drums_layout_top);
        this.layoutManual = (LinearLayout) findViewById(R.id.drums_layout_manual);
        this.layoutKeys = (LinearLayout) findViewById(R.id.drums_layout_keys);
        this.piano = (PianoBoard) findViewById(R.id.drums_piano);
        this.divh = findViewById(R.id.drums_divider_h0);
        this.divv = findViewById(R.id.drums_divider_v0);
        this.layoutBtns[0] = (LinearLayout) findViewById(R.id.drums_layout_btns0);
        this.layoutBtns[1] = (LinearLayout) findViewById(R.id.drums_layout_btns1);
        this.layoutBtns[2] = (LinearLayout) findViewById(R.id.drums_layout_btns2);
        this.layoutBtns[3] = (LinearLayout) findViewById(R.id.drums_layout_btns3);
        this.layoutBtns[4] = (LinearLayout) findViewById(R.id.drums_layout_btns4);
        this.drumIcon = (ImageView) findViewById(R.id.drums_icon);
        this.drumIcon.setColorFilter(-3562148, PorterDuff.Mode.SRC_IN);
        this.percussions = getResources().getStringArray(R.array.preset_percussions);
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(this);
        this.autoFill = pref.getBoolean(PREF_AUTO_FILL, true);
        this.rightHand.setVoiceEnabled(1, pref.getBoolean(PREF_VOICE1, true));
        this.rightHand.setVoiceEnabled(2, pref.getBoolean(PREF_VOICE2, false));
        this.rightHand.setType(pref.getInt(PREF_HARM_TYPE, 0));
        setupStyleHeader();
        setupChordButtons();
        setupDrumPads();
        setupSectionPads();
        setupVoicePanels();
        setupSliders();
        String savedSty = pref.getString(PREF_STY, null);
        if (savedSty != null && new File(savedSty).isFile()) {
            loadStyFile(new File(savedSty));
        }
        if (this.styFile == null) {
            loadStyFile(new File(String.valueOf(Synth.PATH_STY) + "/" + STY_DEFAULT));
        }
        restoreChords();
        restoreSession(pref);
        for (int i2 = 0; i2 < this.notes15.length; i2++) {
            this.btnDrums[i2].setText(this.percussions[this.notes15[i2]]);
            this.btnDrums[i2].setTag(Integer.valueOf(this.notes15[i2] + NOTE_BASE));
        }
        this.synth.setBeatListener(new Synth.BeatListener() { // from class: net.duceng.xmidi.Drums.10
            @Override // net.duceng.xsynth.Synth.BeatListener
            public void onBeating(long ticks) {
                StyleEngine en = Drums.this.engine;
                if (en == null || !Drums.this.auto || !Drums.this.sectionTouched) {
                    return;
                }
                if (en.isRunning()) {
                    en.sync();
                } else if (Drums.this.synth.isPlaying()) {
                    Drums.this.startedBySynth = true;
                    Drums.this.handler.post(new Runnable() { // from class: net.duceng.xmidi.Drums.10.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Drums.this.play();
                        }
                    });
                }
            }
        });
        setupKeyboard();
        applyStyleGain();
        updateToggleLeds();
        updateVoiceUi();
        refreshLeds();
    }

    @Override // net.duceng.xmidi.BaseApp
    protected void onMidiChanged(File f) {
        this.bPreset.setText(getPresetName(this.synth.getRecordChan()));
    }

    @Override // android.app.Activity
    protected void onPause() {
        saveSession();
        if (this.piano != null) {
            this.piano.releaseAll();
        }
        if (this.rightHand != null) {
            this.rightHand.releaseAll();
        }
        super.onPause();
    }

    @Override // net.duceng.xmidi.BaseApp, android.app.Activity
    protected void onDestroy() {
        this.destroyed = true;
        this.playing = false;
        this.handler.removeCallbacks(this.fadeTick);
        this.handler.removeCallbacks(this.blinkOff);
        this.handler.removeCallbacks(this.preBlink);
        cancelCountIn();
        ExtraTools.cancelTimers();
        SoundStudio.release();
        for (int mc = 8; mc < 16; mc++) {
            this.synth.setMute(mc, false);
        }
        this.synth.setBeatListener(null);
        this.synth.setStyleGain(1.0f);
        this.rightHand.releaseAll();
        if (this.engine != null) {
            this.engine.stopAndWait(500L);
        }
        super.onDestroy();
    }

    @Override // net.duceng.xmidi.BaseApp, net.duceng.xmidi.Base, android.app.Activity
    protected void onStart() {
        this.synth.setRecordChan(NOTE_CHAN);
        this.synth.setStyleMix(true);
        this.metroOn = this.synth.isBeating();
        this.bPreset.setText(getPresetName(this.synth.getRecordChan()));
        updateKeyboardUi();
        updateVoiceUi();
        syncTempoUi();
        super.onStart();
    }

    @Override // net.duceng.xmidi.BaseApp, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != 4101 || resultCode != -1 || data == null || data.getData() == null) {
            return;
        }
        Importer.importAsync(this, data.getData(), new File(Synth.PATH_STY), new String[]{"sty"}, "sty", new Importer.Callback() { // from class: net.duceng.xmidi.Drums.11
            @Override // net.duceng.xmidi.util.Importer.Callback
            public void onResult(File dest, boolean originalRemoved, String error) {
                if (error != null || dest == null) {
                    Toast.makeText(Drums.this, error != null ? error : "No se pudo importar el estilo.", 1).show();
                } else {
                    Toast.makeText(Drums.this, "Estilo importado: " + dest.getName() + (originalRemoved ? " (movido a la carpeta de estilos de la app)" : " (copiado; el original no se pudo borrar)"), 1).show();
                    Drums.this.loadStyFile(dest);
                }
            }
        });
    }

    private void setupStyleHeader() {
        this.btnFile = (Button) findViewById(R.id.drums_styfile);
        this.lcdTitle = (TextView) findViewById(R.id.drums_lcd_title);
        this.lcdGenre = (TextView) findViewById(R.id.drums_genre);
        this.lcdArt = (TextView) findViewById(R.id.drums_lcd_art);
        View lcd = findViewById(R.id.drums_lcd);
        if (lcd != null) {
            lcd.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.12
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Drums.this.btnFile.performClick();
                }
            });
        }
        this.btnFile.setOnClickListener(new AnonymousClass13());
        this.btnPlay = (ImageButton) findViewById(R.id.drums_play);
        this.btnPlay.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.14
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (!Drums.this.playing) {
                    Drums.this.play();
                } else {
                    Drums.this.stop();
                }
            }
        });
        this.btnTonality = (Button) findViewById(R.id.drums_tonality);
        this.btnTonality.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.15
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (Drums.this.dialogTonalityRef == null) {
                    Drums.this.dialogTonalityRef = new DialogTonality(Drums.this, Drums.this.gChords);
                    Drums.this.dialogTonalityRef.setOnSelectListener(new DialogTonality.OnSelectListener() { // from class: net.duceng.xmidi.Drums.15.1
                        @Override // net.duceng.xmidi.ui.DialogTonality.OnSelectListener
                        public boolean onSelect(int id) {
                            Chords.Chord[] chords = Drums.this.gChords.getGChords18(id);
                            for (int i = 0; i < chords.length; i++) {
                                Drums.this.setChordBtn(Drums.this.btnChords[i], chords[i]);
                            }
                            Drums.this.btnTonality.setText(chords[0].name);
                            Drums.this.tonalityIndex = id;
                            Drums.this.saveChords();
                            for (int i2 = 0; i2 < Drums.this.btnChords.length; i2++) {
                                if (Drums.this.btnChords[i2].isSelected()) {
                                    Drums.this.chord = (Chords.Chord) Drums.this.btnChords[i2].getTag();
                                    if (Drums.this.engine != null) {
                                        Drums.this.engine.setChord(Drums.this.chord);
                                    }
                                }
                            }
                            Drums.this.applyHarmonyChord();
                            Drums.this.dialogTonalityRef.dismiss();
                            return true;
                        }
                    });
                }
                Drums.this.dialogTonalityRef.show();
            }
        });
    }

    /* JADX INFO: renamed from: net.duceng.xmidi.Drums$13, reason: invalid class name */
    class AnonymousClass13 implements View.OnClickListener {
        AnonymousClass13() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (Drums.this.dialogStyRef == null) {
                Drums.this.dialogStyRef = new DialogSty(Drums.this);
                Drums.this.dialogStyRef.setOnSelectListener(new DialogSty.OnSelectListener() { // from class: net.duceng.xmidi.Drums.13.1
                    @Override // net.duceng.xmidi.ui.DialogSty.OnSelectListener
                    public void onSelect(final File f) {
                        Drums.this.dialogStyRef.dismiss();
                        Drums.this.handler.post(new Runnable() { // from class: net.duceng.xmidi.Drums.13.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (!Drums.this.destroyed) {
                                    try {
                                        Drums.this.switchStyleLive(f, true);
                                    } catch (Throwable t) {
                                        Toast.makeText(Drums.this, "No se pudo cargar el ritmo: " + t, 1).show();
                                    }
                                }
                            }
                        });
                    }
                });
                Drums.this.dialogStyRef.setVolumeControl(new DialogSty.VolumeControl() { // from class: net.duceng.xmidi.Drums.13.2
                    @Override // net.duceng.xmidi.ui.DialogSty.VolumeControl
                    public int get() {
                        return Drums.this.seekStyleVol.getProgress();
                    }

                    @Override // net.duceng.xmidi.ui.DialogSty.VolumeControl
                    public int max() {
                        return Drums.this.seekStyleVol.getMax();
                    }

                    @Override // net.duceng.xmidi.ui.DialogSty.VolumeControl
                    public void set(int v2) {
                        Drums.this.seekStyleVol.setProgress(v2);
                    }
                });
            }
            String sp = PreferenceManager.getDefaultSharedPreferences(Drums.this).getString(Drums.PREF_STY, null);
            Drums.this.dialogStyRef.setCurrentFile(sp != null ? new File(sp) : null);
            Drums.this.dialogStyRef.show();
        }
    }

    private void setupChordButtons() {
        int[] rows = {R.id.drums_layout_chord0, R.id.drums_layout_chord1, R.id.drums_layout_chord2};
        int idx = 0;
        for (int i : rows) {
            LinearLayout row = (LinearLayout) findViewById(i);
            for (int k = 0; k < row.getChildCount() && idx < this.btnChords.length; k++) {
                this.btnChords[idx] = (Button) row.getChildAt(k);
                this.btnChords[idx].setOnTouchListener(this.chordTouchListener);
                this.btnChords[idx].setOnLongClickListener(this.chordLongClickListener);
                this.btnChords[idx].setTextSize(2, 24.0f);
                this.btnChords[idx].setTypeface(Typeface.DEFAULT_BOLD);
                this.btnChords[idx].setPadding(0, 0, 0, 0);
                idx++;
            }
        }
    }

    private void setupDrumPads() {
        int idx = 0;
        for (int i = 0; i < this.layoutBtns.length; i++) {
            for (int k = 0; k < this.layoutBtns[i].getChildCount() && idx < this.btnDrums.length; k++) {
                this.btnDrums[idx] = (Button) this.layoutBtns[i].getChildAt(k);
                this.btnDrums[idx].setOnTouchListener(this.drumTouchListener);
                this.btnDrums[idx].setOnLongClickListener(this.drumLongClickListener);
                idx++;
            }
        }
    }

    private KeyPad addPad(int containerId, String label, float labelSp) {
        LinearLayout parent = (LinearLayout) findViewById(containerId);
        KeyPad k = new KeyPad(this);
        k.setLabel(label);
        k.setLabelSize(labelSp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1.0f);
        int m = dpTopx(2);
        lp.setMargins(m, m, m, m);
        parent.addView(k, lp);
        return k;
    }

    private void bindSection(KeyPad k, final String name) {
        this.padByName.put(name, k);
        k.setOnTouchListener(new View.OnTouchListener() { // from class: net.duceng.xmidi.Drums.16
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                if ((event.getAction() & 255) == 0) {
                    if (Drums.this.extraFlag(ExtraTools.K_HAPTIC, false)) {
                        v.performHapticFeedback(1);
                    }
                    if (Drums.this.extraFlag(ExtraTools.K_ANIM, true)) {
                        v.animate().cancel();
                        v.setScaleX(0.92f);
                        v.setScaleY(0.92f);
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(180L).start();
                    }
                    if (Drums.BREAK.equals(name)) {
                        Drums.this.onBreakPad();
                    } else {
                        Drums.this.onSectionPad(name);
                    }
                }
                return false;
            }
        });
    }

    private void setupSectionPads() {
        for (int i = 0; i < INTRO.length; i++) {
            bindSection(addPad(R.id.drums_pads_intro, ROMAN[i], 14.0f), INTRO[i]);
        }
        for (int i2 = 0; i2 < MAIN.length; i2++) {
            bindSection(addPad(R.id.drums_pads_main, LETTER[i2], 15.0f), MAIN[i2]);
        }
        bindSection(addPad(R.id.drums_pads_break, "| |", 14.0f), BREAK);
        for (int i3 = 0; i3 < ENDING.length; i3++) {
            bindSection(addPad(R.id.drums_pads_ending, ROMAN[i3], 14.0f), ENDING[i3]);
        }
        this.padSync = addPad(R.id.drums_pads_sync, "SYNC\nSTART", 11.0f);
        this.padSync.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.17
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.syncStart = !Drums.this.syncStart;
                Drums.this.updateToggleLeds();
                Drums.this.pulse(v, 0.92f);
            }
        });
        this.padStart = addPad(R.id.drums_pads_startstop, "▶❙❙", 18.0f);
        this.padStart.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.18
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.btnPlay.performClick();
                Drums.this.pulse(v, 0.92f);
            }
        });
        this.padAutoFill = addPad(R.id.drums_pads_autofill, "", 10.0f);
        this.padAutoFill.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.19
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.autoFill = !Drums.this.autoFill;
                PreferenceManager.getDefaultSharedPreferences(Drums.this).edit().putBoolean(Drums.PREF_AUTO_FILL, Drums.this.autoFill).apply();
                if (Drums.this.engine != null) {
                    Drums.this.engine.setAutoFill(Drums.this.autoFill);
                }
                Drums.this.updateToggleLeds();
            }
        });
        this.padFade = addPad(R.id.drums_pads_fade, "", 10.0f);
        this.padFade.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.20
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.onFadePad();
            }
        });
        this.padSustain = addPad(R.id.drums_pads_effect, "SUSTAIN", 8.0f);
        this.padSustain.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.21
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.applySustain(!Drums.this.sustainOn);
            }
        });
        this.padHarmony = addPad(R.id.drums_pads_effect, "HARMONY\nARPEGGIO", 7.0f);
        this.padHarmony.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.22
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                boolean on = !Drums.this.rightHand.isEnabled();
                Drums.this.rightHand.setEnabled(on);
                Drums.this.applyHarmonyChord();
                Drums.this.updateToggleLeds();
                if (on) {
                    Toast.makeText(Drums.this, Drums.this.rightHand.getTypeName() + "  (mantén pulsado para cambiar)", 0).show();
                }
            }
        });
        this.padHarmony.setOnLongClickListener(new View.OnLongClickListener() { // from class: net.duceng.xmidi.Drums.23
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                Drums.this.chooseHarmony();
                return true;
            }
        });
    }

    private void setupVoicePanels() {
        setupVoice(1, findViewById(R.id.drums_voice1));
        setupVoice(2, findViewById(R.id.drums_voice2));
    }

    private void setupVoice(final int voice, View panel) {
        TextView t = (TextView) panel.findViewById(R.id.voice_title);
        t.setText("VOICE RIGHT " + voice);
        this.voiceNames[voice - 1] = (TextView) panel.findViewById(R.id.voice_name);
        this.voiceIcons[voice - 1] = (TextView) panel.findViewById(R.id.voice_icon);
        this.voiceVols[voice - 1] = (TextView) panel.findViewById(R.id.voice_vol);
        this.voiceToggles[voice - 1] = (ImageView) panel.findViewById(R.id.voice_toggle);
        panel.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.24
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.openVoiceDialog(voice);
            }
        });
        this.voiceToggles[voice - 1].setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.25
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                boolean on = !Drums.this.rightHand.isVoiceEnabled(voice);
                Drums.this.rightHand.setVoiceEnabled(voice, on);
                PreferenceManager.getDefaultSharedPreferences(Drums.this).edit().putBoolean(voice == 1 ? Drums.PREF_VOICE1 : Drums.PREF_VOICE2, on).apply();
                Drums.this.updateVoiceUi();
            }
        });
    }

    private void setupSliders() {
        this.seekTempo = (SeekBar) findViewById(R.id.drums_tempo);
        this.tempoValue = (TextView) findViewById(R.id.drums_tempo_value);
        this.seekStyleVol = (SeekBar) findViewById(R.id.drums_stylevol);
        this.styleVolValue = (TextView) findViewById(R.id.drums_stylevol_value);
        this.seekTempo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.Drums.26
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int bpm = progress + 40;
                Drums.this.tempoValue.setText(String.valueOf(bpm));
                if (fromUser && !Drums.this.updatingUi) {
                    Drums.this.synth.getMidiFile().getTempo().setMpqn(60000000 / bpm);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
        this.seekStyleVol.setProgress(100);
        this.styleVolValue.setText("100");
        this.seekStyleVol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: net.duceng.xmidi.Drums.27
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                Drums.this.styleVolValue.setText(String.valueOf(progress));
                Drums.this.userGain = progress / 100.0f;
                Drums.this.applyStyleGain();
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
    }

    private void setupKeyboard() {
        this.piano.setPianoBoardListener(this.keyListener);
        this.piano.setVisibleWhiteKeys(14);
        this.piano.setScroll(60);
        updateKeyboardUi();
        applyKeysVisibility();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applySustain(boolean on) {
        this.sustainOn = on;
        int v = on ? 127 : 0;
        this.synth.setSustain(0, v);
        this.synth.setSustain(1, v);
        if (!on) {
            this.synth.keysOff(0);
            this.synth.keysOff(1);
        }
        updateKeyboardUi();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class oo0oOoOOooOoo0O.o0o0oOO0O00O00o$OOoooOoOo0OO
    	at oo0oOoOOooOoo0O.o0o0oOO0O00O00o.OOO0OooOo0O000(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:17)
    	at oOoOO0oO0o00O.O0OO00O0oooo0o.o00O0Oo0o0O(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:3)
    	at OooOooo00ooO.O0ooOOOO00OOOOO.o00oo0o0o000oOo(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:14)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.OOOO00oOO0O0o(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:102)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.ooO0Oo0O0OOo0(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:74)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.OOoo0o0ooo0O(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:21)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.OOoooOoOo0OO(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:1)
    	at oooOOo0o0o0.O0ooOOOO00OOOOO.apply(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:44)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.o00O0Oo0o0O(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:32)
     */
    public void updateKeyboardUi() {
        if (this.bKeyboard != null) {
            this.bKeyboard.setText(getPresetName(0));
        }
        this.sustainOn = this.synth.getSustain(0) >= 64;
        if (this.bSustain != null) {
            if (this.sustainOn) {
                this.bSustain.setBackgroundResource(R.color.focused);
            } else if (this.sustainBg != null) {
                this.bSustain.setBackground(this.sustainBg);
            }
        }
        if (this.padSustain != null) {
            this.padSustain.setLed(this.sustainOn ? 1 : 0);
            if (this.padSync != null) {
                this.padSync.setLed(this.syncStart ? 2 : 1);
            }
            if (this.padStart != null) {
                this.padStart.setLed(this.playing ? 2 : 1);
            }
        }
    }

    private String voicePresetName(int chan) {
        int p = this.synth.getPreset(chan);
        if (this.synth.getBank(chan) == Synth.DRUMS_BANK) {
            return this.synth.drumLabel(p, this.drums);
        }
        int i2 = Math.max(0, Math.min(this.instruments.length - 1, p));
        return this.instruments[i2];
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public void updateVoiceUi() {
        int i = 1;
        while (i <= 2) {
            int i2 = i == 1 ? 0 : 1;
            if (this.voiceNames[i - 1] != null) {
                this.voiceNames[i - 1].setText(voicePresetName(i2));
                if (this.voiceIcons[i - 1] != null) {
                    boolean isDrumVoice = this.synth.getBank(i2) == Synth.DRUMS_BANK;
                    int preset = this.synth.getPreset(i2);
                    int[] iArrVoiceColors = isDrumVoice ? new int[]{-34182, -6285288} : Fx.voiceColors(preset);
                    String strVoiceEmoji = isDrumVoice ? Fx.DRUM_EMOJI : Fx.voiceEmoji(preset);
                    if (!strVoiceEmoji.contentEquals(this.voiceIcons[i - 1].getText())) {
                        Fx.setBadgeColors(this, this.voiceIcons[i - 1], iArrVoiceColors[0], iArrVoiceColors[1]);
                        this.voiceIcons[i - 1].setText(strVoiceEmoji);
                        pulse(this.voiceIcons[i - 1], 1.25f);
                    }
                }
                int baseVolume = this.synth.getBaseVolume(i2) - 100;
                this.voiceVols[i - 1].setText("VOL: " + (baseVolume > 0 ? "+" : "") + baseVolume);
                this.voiceToggles[i - 1].setImageLevel(this.rightHand.isVoiceEnabled(i) ? 1 : 0);
            }
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openVoiceDialog(int voice) {
        int chan = voice == 1 ? 0 : 1;
        DialogPreset d = this.voiceDialogs[voice - 1];
        if (d == null) {
            d = new DialogPreset(this, this.synth);
            d.setAbsoluteVolume(true);
            d.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: net.duceng.xmidi.Drums.28
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialog) {
                    Drums.this.saveSession();
                    Drums.this.updateVoiceUi();
                    Drums.this.updateKeyboardUi();
                }
            });
            this.voiceDialogs[voice - 1] = d;
        }
        d.setChannel(chan);
        d.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void chooseHarmony() {
        new AlertDialog.Builder(this).setTitle("HARMONY / ARPEGGIO").setItems(RightHand.TYPE_NAMES, new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.Drums.30
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                Drums.this.rightHand.setType(which);
                Drums.this.rightHand.setEnabled(true);
                Drums.this.applyHarmonyChord();
                PreferenceManager.getDefaultSharedPreferences(Drums.this).edit().putInt(Drums.PREF_HARM_TYPE, which).apply();
                Drums.this.updateToggleLeds();
            }
        }).setNegativeButton("OFF", new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.Drums.29
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                Drums.this.rightHand.setEnabled(false);
                Drums.this.updateToggleLeds();
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyHarmonyChord() {
        Chords.Chord c = this.chord;
        if (c == null) {
            c = this.gChords.getChord(Math.max(0, Math.min(11, this.tonalityIndex)));
        }
        this.rightHand.setChord(c);
    }

    private void applyKeysVisibility() {
        if (this.layoutKeys == null || this.layoutManual == null || this.layoutTop == null) {
            return;
        }
        int qv = this.auto ? 0 : 8;
        if (this.quickBar != null) {
            this.quickBar.setVisibility(qv);
            this.progressBar.setVisibility(qv);
        }
        if (this.auto) {
            this.layoutTop.setVisibility(0);
            this.layoutKeys.setVisibility(0);
            this.layoutManual.setVisibility(8);
            this.divh.setVisibility(0);
        } else {
            this.piano.releaseAll();
            this.rightHand.releaseAll();
            this.layoutTop.setVisibility(8);
            this.layoutKeys.setVisibility(8);
            this.layoutManual.setVisibility(0);
            this.divh.setVisibility(8);
        }
        this.divv.setVisibility(8);
        if (this.bLock != null) {
            this.bLock.setEnabled(this.auto);
        }
        if (this.bSustain != null) {
            this.bSustain.setEnabled(this.auto);
        }
        if (this.bKeyboard != null) {
            this.bKeyboard.setEnabled(this.auto);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSession() {
        File sf;
        if (this.destroyed || this.rightHand == null || this.synth == null) {
            return;
        }
        SharedPreferences.Editor ed = PreferenceManager.getDefaultSharedPreferences(this).edit();
        int v = 1;
        while (true) {
            String name = "";
            if (v > 2) {
                break;
            }
            int chan = v == 1 ? 0 : 1;
            String k = PREF_VOICE_STATE + v + "_";
            try {
                sf = this.synth.getSFonts().get(this.synth.getSFont(chan));
            } catch (RuntimeException e) {
                sf = null;
            }
            String str = k + "sf";
            if (sf != null) {
                name = sf.getName();
            }
            ed.putString(str, name);
            ed.putInt(k + "bank", this.synth.getBank(chan));
            ed.putInt(k + "preset", this.synth.getPreset(chan));
            ed.putInt(k + "vol", this.synth.getBaseVolume(chan));
            ed.putInt(k + "rev", this.synth.getReverb(chan));
            ed.putInt(k + "cho", this.synth.getChorus(chan));
            ed.putBoolean(k + "saved", true);
            v++;
        }
        ed.putBoolean(PREF_VOICE1, this.rightHand.isVoiceEnabled(1));
        ed.putBoolean(PREF_VOICE2, this.rightHand.isVoiceEnabled(2));
        ed.putBoolean(PREF_HARM_ON, this.rightHand.isEnabled());
        ed.putInt(PREF_HARM_TYPE, this.rightHand.getType());
        ed.putBoolean(PREF_AUTO_FILL, this.autoFill);
        ed.putBoolean("drums_sustain", this.sustainOn);
        ed.putBoolean("drums_fade_armed", this.fadeArmed);
        ed.putString("drums_prestart", this.preStart != null ? this.preStart : "");
        ed.putInt(PREF_STYLE_VOL, Math.round(this.userGain * 100.0f));
        if (this.armed != null) {
            ed.putString(PREF_ARMED, this.armed);
        }
        int sel = -1;
        for (int i = 0; i < this.btnChords.length; i++) {
            if (this.btnChords[i].isSelected()) {
                sel = i;
            }
        }
        ed.putInt(PREF_CHORD_SEL, sel);
        ed.apply();
        saveChords();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreSession(SharedPreferences pref) {
        int v = 1;
        while (v <= 2) {
            int chan = v == 1 ? 0 : 1;
            String k = PREF_VOICE_STATE + v + "_";
            if (pref.getBoolean(k + "saved", false)) {
                int sfId = -1;
                try {
                    String sfName = pref.getString(k + "sf", "");
                    MyArray<File> fonts = this.synth.getSFonts();
                    for (int i = 0; i < fonts.size(); i++) {
                        if (fonts.valueAt(i) != null && fonts.valueAt(i).getName().equals(sfName)) {
                            sfId = fonts.keyAt(i);
                            break;
                        }
                    }
                    int bank = pref.getInt(k + "bank", 0);
                    int preset = pref.getInt(k + "preset", 0);
                    if (sfId >= 0) {
                        this.synth.setProgram(chan, sfId, bank, preset);
                    } else {
                        this.synth.setBank(chan, bank);
                        this.synth.setPreset(chan, preset);
                    }
                    this.synth.setKeyVolume(chan, pref.getInt(k + "vol", 100));
                    this.synth.setReverb(chan, pref.getInt(k + "rev", 40));
                    this.synth.setChorus(chan, pref.getInt(k + "cho", 0));
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
            v++;
        }
        this.rightHand.setEnabled(pref.getBoolean(PREF_HARM_ON, false));
        int vol = Math.max(0, Math.min(200, pref.getInt(PREF_STYLE_VOL, 100)));
        this.seekStyleVol.setProgress(vol);
        String savedArmed = pref.getString(PREF_ARMED, null);
        if (savedArmed != null && this.styFile != null && this.styFile.containsSection(savedArmed) && !savedArmed.startsWith("Ending")) {
            this.armed = savedArmed;
            this.lastMainUi = savedArmed.startsWith("Main") ? savedArmed : this.lastMainUi;
        }
        int sel = pref.getInt(PREF_CHORD_SEL, -1);
        if (sel >= 0 && sel < this.btnChords.length && !this.btnChords[sel].isSelected()) {
            chordSelect(this.btnChords[sel]);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setChordBtn(Button b, Chords.Chord c) {
        b.setText(c.name);
        b.setTag(c);
        b.setTextSize(2, c.name.length() > 5 ? 15.0f : 24.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pickExtendedChord(final Button target) {
        String[] roots = Chords.TONALITIES;
        new AlertDialog.Builder(this).setTitle("Tonica").setItems(roots, new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.Drums.31
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, final int root) {
                new AlertDialog.Builder(Drums.this).setTitle("Tipo de acorde").setItems(Chords.CNAMES, new DialogInterface.OnClickListener() { // from class: net.duceng.xmidi.Drums.31.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface d2, int type) {
                        Chords.Chord c = Drums.this.gChords.getChordTyped(root, type);
                        Drums.this.setChordBtn(target, c);
                        Drums.this.saveChords();
                        if (target.isSelected()) {
                            Drums.this.chord = c;
                            if (Drums.this.engine != null) {
                                Drums.this.engine.setChord(c);
                            }
                            Drums.this.applyHarmonyChord();
                        }
                    }
                }).show();
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveChords() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.btnChords.length; i++) {
            Chords.Chord c = (Chords.Chord) this.btnChords[i].getTag();
            if (c == null) {
                return;
            }
            if (i > 0) {
                sb.append(',');
            }
            sb.append(Chords.encode(c));
        }
        PreferenceManager.getDefaultSharedPreferences(this).edit().putString(PREF_CHORDS, sb.toString()).putInt(PREF_TONALITY, this.tonalityIndex).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreChords() {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(this);
        this.tonalityIndex = Math.max(0, Math.min(11, pref.getInt(PREF_TONALITY, 0)));
        Chords.Chord[] chords = this.gChords.getGChords18(this.tonalityIndex);
        String saved = pref.getString(PREF_CHORDS, null);
        if (saved != null) {
            String[] parts = saved.split(",");
            if (parts.length == this.btnChords.length) {
                try {
                    Chords.Chord[] restored = new Chords.Chord[parts.length];
                    for (int i = 0; i < parts.length; i++) {
                        int id = Integer.parseInt(parts[i].trim());
                        if (id < 0 || ((id < 100 && id > 47) || (id >= 100 && (id % 100 > 11 || (id / 100) - 1 > 33)))) {
                            throw new NumberFormatException("acorde fuera de rango");
                        }
                        restored[i] = this.gChords.decode(id);
                    }
                    chords = restored;
                } catch (RuntimeException e) {
                    chords = this.gChords.getGChords18(this.tonalityIndex);
                }
            }
        }
        for (int i2 = 0; i2 < chords.length && i2 < this.btnChords.length; i2++) {
            setChordBtn(this.btnChords[i2], chords[i2]);
        }
        this.btnTonality.setText(this.gChords.getGChords18(this.tonalityIndex)[0].name);
        applyHarmonyChord();
    }

    public void chordSelect(Button b) {
        pulse(b, 0.9f);
        if (this.syncStart && !this.playing) {
            this.handler.post(new Runnable() { // from class: net.duceng.xmidi.Drums.32
                @Override // java.lang.Runnable
                public void run() {
                    if (Drums.this.syncStart && !Drums.this.playing && Drums.this.chord != null) {
                        Drums.this.play();
                    }
                }
            });
        }
        if (b.isSelected()) {
            b.setSelected(false);
            this.chord = null;
        } else {
            for (int i = 0; i < this.btnChords.length; i++) {
                this.btnChords[i].setSelected(false);
            }
            b.setSelected(true);
            this.chord = (Chords.Chord) b.getTag();
        }
        if (this.engine != null) {
            this.engine.setChord(this.chord);
        }
        applyHarmonyChord();
    }

    public void loadStyFile(File f) {
        String str = "Main A";
        try {
            FileInputStream in = new FileInputStream(f);
            try {
                StyFile sf = new StyFile(in);
                in.close();
                if (this.engine != null) {
                    this.engine.stop();
                }
                this.styFile = sf;
                this.sectionTouched = false;
                PreferenceManager.getDefaultSharedPreferences(this).edit().putString(PREF_STY, f.getAbsolutePath()).apply();
                this.btnFile.setText(f.getName());
                if (this.lcdTitle != null) {
                    this.lcdTitle.setText(f.getName());
                }
                if (this.lcdGenre != null) {
                    File par = f.getParentFile();
                    String g = par != null ? par.getName() : "";
                    this.lcdGenre.setText((g.length() == 0 || g.equalsIgnoreCase("sty")) ? "Style" : g);
                }
                this.btnFile.setAlpha(0.0f);
                this.btnFile.animate().alpha(1.0f).setDuration(380L).start();
                if (this.lcdArt != null) {
                    int ser = Fx.seriesOf(f);
                    this.lcdArt.setText("");
                    this.lcdArt.setBackgroundResource(Fx.seriesRes(ser));
                    this.lcdArt.setRotationY(90.0f);
                    this.lcdArt.animate().rotationY(0.0f).setDuration(420L).start();
                    if (this.lcdGenre != null) {
                        this.lcdGenre.setText(((Object) this.lcdGenre.getText()) + "  •  " + Fx.seriesLabel(ser));
                    }
                }
                ExtraTools.pushRecent(this, f);
                if (!extraFlag(ExtraTools.K_TEMPOLOCK, false)) {
                    this.synth.getMidiFile().getTempo().setMpqn(this.styFile.getTempo().getMpqn());
                }
                applyStyleSetup();
                SoundStudio.adaptToStyle(this, this.synth, this.styFile);
                String firstMain = null;
                for (String key : sf.getSections().keySet()) {
                    if (key.startsWith("Main")) {
                        firstMain = key;
                        break;
                    }
                }
                if (!sf.containsSection("Main A")) {
                    str = firstMain;
                }
                this.armed = str;
                this.preStart = null;
                this.handler.removeCallbacks(this.preBlink);
                this.curSec = null;
                this.nextSec = null;
                this.lastMainUi = this.armed;
                this.breakFlag = false;
                buildEngine();
                syncTempoUi();
                applyStyleGain();
                refreshLeds();
            } catch (Throwable th) {
                in.close();
                throw th;
            }
        } catch (Exception e1) {
            e1.printStackTrace();
        }
    }

    private void applyStyleSetup() {
        this.synth.setStyleMix(true);
        this.synth.clearOverrides(8, 15);
        this.synth.resetChannels(8, 15);
        this.synth.enableRhythmSub(true);
        this.baseApplied = new ArrayList<>();
        ArrayList<EventChannel> init = new ArrayList<>();
        for (MidiEvent e : this.styFile.getHead()) {
            if ((e instanceof EventChannel) && ((EventChannel) e).getChannel() >= 8) {
                init.add((EventChannel) e);
            }
        }
        for (MidiEvent e2 : this.styFile.getSint()) {
            if ((e2 instanceof EventChannel) && ((EventChannel) e2).getChannel() >= 8) {
                init.add((EventChannel) e2);
            }
        }
        for (EventChannel e3 : init) {
            int ch = e3.getChannel();
            if (e3.getType() == 11 && (((ch == 8 || ch == 9) && (e3.getValue1() == 0 || e3.getValue1() == 32)) || (ch != 8 && ch != 9 && ((e3.getValue1() == 0 && e3.getValue2() != 127) || e3.getValue1() == 32)))) {
                this.synth.execEvent(e3);
                this.baseApplied.add(e3);
            }
        }
        for (EventChannel e4 : init) {
            e4.getChannel();
            if (e4.getType() == 12) {
                this.synth.execEvent(e4);
                this.baseApplied.add(e4);
            }
        }
        for (EventChannel e5 : init) {
            e5.getChannel();
            if (e5.getType() == 11 && e5.getValue1() != 0 && e5.getValue1() != 32) {
                this.synth.execEvent(e5);
                this.baseApplied.add(e5);
            }
        }
    }

    private void buildEngine() {
        if (this.engine != null) {
            this.engine.stop();
        }
        this.engine = new StyleEngine(this.styFile, new StyleEngine.Sink() { // from class: net.duceng.xmidi.Drums.33
            @Override // net.duceng.xmidi.util.StyleEngine.Sink
            public void send(EventChannel e) {
                if (Drums.this.destroyed) {
                    return;
                }
                if (e.getType() == 9 && Drums.this.synth.isMute(e.getChannel())) {
                    return;
                }
                Drums.this.synth.execEvent(e);
            }

            @Override // net.duceng.xmidi.util.StyleEngine.Sink
            public void silence() {
                if (Drums.this.destroyed) {
                    return;
                }
                Drums.this.synth.silenceChannels(8, 15);
            }
        }, new StyleEngine.Host() { // from class: net.duceng.xmidi.Drums.34
            @Override // net.duceng.xmidi.util.StyleEngine.Host
            public int mpqn() {
                return Drums.this.synth.getMidiFile().getTempo().getMpqn();
            }
        }, new ThreadFactory() { // from class: net.duceng.xmidi.Drums.35
            @Override // java.util.concurrent.ThreadFactory
            public Thread newThread(final Runnable r) {
                return new Thread(new Runnable() { // from class: net.duceng.xmidi.Drums.35.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Process.setThreadPriority(-16);
                        } catch (Throwable th) {
                        }
                        r.run();
                    }
                }, "XMidi-StyleEngine");
            }
        });
        this.engine.setListener(new StyleEngine.Listener() { // from class: net.duceng.xmidi.Drums.36
            @Override // net.duceng.xmidi.util.StyleEngine.Listener
            public void onBeat(final int beat) {
                if (!Drums.this.destroyed) {
                    Drums.this.handler.post(new Runnable() { // from class: net.duceng.xmidi.Drums.36.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Drums.this.onBeatUi(beat);
                        }
                    });
                }
            }

            @Override // net.duceng.xmidi.util.StyleEngine.Listener
            public void onNext(final String dest) {
                Drums.this.handler.post(new Runnable() { // from class: net.duceng.xmidi.Drums.36.2
                    @Override // java.lang.Runnable
                    public void run() {
                        Drums.this.nextSec = dest;
                        Drums.this.refreshLeds();
                    }
                });
            }

            @Override // net.duceng.xmidi.util.StyleEngine.Listener
            public void onSection(final String name) {
                Drums.this.handler.post(new Runnable() { // from class: net.duceng.xmidi.Drums.36.3
                    @Override // java.lang.Runnable
                    public void run() {
                        Drums.this.onSectionUi(name);
                    }
                });
            }

            @Override // net.duceng.xmidi.util.StyleEngine.Listener
            public void onStopped() {
                Drums.this.playing = false;
                Drums.this.handler.post(new Runnable() { // from class: net.duceng.xmidi.Drums.36.4
                    @Override // java.lang.Runnable
                    public void run() {
                        if (Drums.this.metroOn && !Drums.this.destroyed) {
                            Drums.this.synth.setBeating(true);
                        }
                        Drums.this.btnFile.setEnabled(true);
                        Drums.this.btnTonality.setEnabled(true);
                        Drums.this.btnPlay.getDrawable().setLevel(0);
                        Drums.this.resetPlaybackUi();
                    }
                });
            }
        });
        this.engine.setBaseSetup(this.baseApplied);
        this.engine.setAutoFill(this.autoFill);
        applyMetronome();
        this.engine.setChord(this.chord);
    }

    private static boolean isMainName(String n) {
        return n != null && n.startsWith("Main");
    }

    private boolean isAvailable(String name) {
        if (this.styFile == null) {
            return false;
        }
        if (BREAK.equals(name)) {
            return this.engine != null && this.engine.hasBreak();
        }
        return this.styFile.containsSection(name);
    }

    private String mainAfterIntro(String intro) {
        String m = "Main " + intro.charAt(intro.length() - 1);
        if (this.styFile == null || !this.styFile.containsSection(m)) {
            return (this.styFile == null || !this.styFile.containsSection("Main A")) ? this.lastMainUi : "Main A";
        }
        return m;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshLeds() {
        int led;
        if (this.padByName.isEmpty()) {
            return;
        }
        String steady = null;
        String blink = null;
        String cur = this.curSec;
        if (this.playing && cur != null) {
            if (isMainName(cur)) {
                steady = cur;
                if (this.nextSec != null && !this.nextSec.equals(cur)) {
                    blink = this.nextSec;
                }
            } else if (cur.startsWith("Fill In") || cur.startsWith("Break")) {
                if (this.breakFlag) {
                    blink = BREAK;
                    steady = this.nextSec != null ? this.nextSec : this.lastMainUi;
                } else {
                    blink = this.nextSec != null ? this.nextSec : this.lastMainUi;
                }
            } else {
                blink = cur;
                if (cur.startsWith("Intro")) {
                    steady = this.nextSec != null ? this.nextSec : mainAfterIntro(cur);
                }
            }
        } else if (this.preStart != null) {
            blink = "FILL".equals(this.preStart) ? armedMain() : this.preStart;
            steady = armedMain();
        } else {
            steady = this.armed;
        }
        for (Map.Entry<String, KeyPad> en : this.padByName.entrySet()) {
            String name = en.getKey();
            KeyPad pad = en.getValue();
            boolean available = isAvailable(name);
            if (pad.isEnabled() != available) {
                pad.setEnabled(available);
            }
            if (available) {
                if (name.equals(blink)) {
                    led = this.blinkOn ? 2 : 0;
                } else if (name.equals(steady)) {
                    led = 2;
                } else {
                    led = 1;
                }
                pad.setLed(led);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class oo0oOoOOooOoo0O.o0o0oOO0O00O00o$OOoooOoOo0OO
    	at oo0oOoOOooOoo0O.o0o0oOO0O00O00o.OOO0OooOo0O000(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:17)
    	at oOoOO0oO0o00O.O0OO00O0oooo0o.o00O0Oo0o0O(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:3)
    	at OooOooo00ooO.O0ooOOOO00OOOOO.o00oo0o0o000oOo(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:14)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.OOOO00oOO0O0o(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:102)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.ooO0Oo0O0OOo0(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:74)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.OOoo0o0ooo0O(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:21)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.OOoooOoOo0OO(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:1)
    	at oooOOo0o0o0.O0ooOOOO00OOOOO.apply(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:44)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.o00O0Oo0o0O(r8-map-id-9aed2946d330da88b6b719ae3c4c7938c3e006bbb29217424fedff3736fc62df:32)
     */
    public void updateToggleLeds() {
        if (this.padAutoFill == null) {
            return;
        }
        this.padAutoFill.setLed(this.autoFill ? 1 : 0);
        if (!this.fading) {
            this.padFade.setLed(this.fadeArmed ? 1 : 0);
        }
        this.padSustain.setLed(this.sustainOn ? 1 : 0);
        this.padHarmony.setLed(this.rightHand.isEnabled() ? 1 : 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onBeatUi(int beat) {
        View root;
        if (this.destroyed || !this.playing) {
            return;
        }
        this.blinkOn = true;
        if (beat == 0) {
            if (this.engine != null) {
                animateBar(this.engine.barMillis());
            }
            pulse(this.padByName.get(this.curSec), 1.07f);
            pulse(this.btnPlay, 1.1f);
            if (this.autoVarBars > 0) {
                this.autoVarCount++;
                if (this.autoVarCount >= this.autoVarBars) {
                    this.autoVarCount = 0;
                    String nm = nextMainName(false);
                    if (nm != null) {
                        onSectionPad(nm);
                    }
                }
            }
        }
        if (beat == 0 && extraFlag(ExtraTools.K_FLASH, false) && (root = findViewById(R.id.drums_layout)) != null) {
            root.setAlpha(0.8f);
            root.animate().alpha(1.0f).setDuration(220L).start();
        }
        this.drumIcon.setColorFilter(beat % 2 == 0 ? COLOR_ORANGE : COLOR_BLUE, PorterDuff.Mode.SRC_IN);
        int glow = beat % 2 == 0 ? Fx.GOLD_LIGHT : Fx.MINT;
        pulse(this.lcdArt, 1.1f);
        this.btnFile.setTextColor(glow);
        this.btnFile.setShadowLayer(14.0f, 0.0f, 0.0f, glow);
        if (this.lcdTitle != null) {
            this.lcdTitle.setTextColor(glow);
        }
        if (this.padStart != null) {
            this.padStart.setLed(2);
        }
        refreshLeds();
        int half = 200;
        if (this.engine != null) {
            half = Math.max(60, this.engine.beatMillis() / 2);
        }
        this.handler.removeCallbacks(this.blinkOff);
        this.handler.postDelayed(this.blinkOff, half);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSectionUi(String name) {
        this.curSec = name;
        if (isMainName(name)) {
            this.lastMainUi = name;
            this.armed = name;
            this.breakFlag = false;
        }
        refreshLeds();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetPlaybackUi() {
        if (this.progressBar != null) {
            this.progressBar.animate().cancel();
            this.progressBar.setScaleX(0.0f);
        }
        this.curSec = null;
        this.nextSec = null;
        this.breakFlag = false;
        this.blinkOn = false;
        this.handler.removeCallbacks(this.blinkOff);
        this.drumIcon.setColorFilter(-3562148, PorterDuff.Mode.SRC_IN);
        this.btnFile.setTextColor(-1);
        this.btnFile.setShadowLayer(0.0f, 0.0f, 0.0f, 0);
        if (this.lcdTitle != null) {
            this.lcdTitle.setTextColor(-1);
        }
        if (this.padStart != null) {
            this.padStart.setLed(1);
        }
        refreshLeds();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSectionPad(String name) {
        if (this.destroyed || this.styFile == null || !this.styFile.containsSection(name)) {
            return;
        }
        this.sectionTouched = true;
        if (this.engine != null && this.engine.isRunning()) {
            this.engine.requestSection(name);
            return;
        }
        String main = armedMain();
        if (name.startsWith("Main")) {
            if (name.equals(main)) {
                if (this.engine != null && this.engine.fillSectionFor(main) == null) {
                    return;
                } else {
                    this.preStart = "FILL".equals(this.preStart) ? null : "FILL";
                }
            } else {
                this.armed = name;
                this.lastMainUi = name;
                if ("FILL".equals(this.preStart)) {
                    this.preStart = null;
                }
            }
        } else {
            this.preStart = name.equals(this.preStart) ? null : name;
            if (name.startsWith("Main")) {
                this.armed = name;
            }
        }
        startPreBlink();
    }

    private String armedMain() {
        if (this.armed != null && this.armed.startsWith("Main")) {
            return this.armed;
        }
        if (this.lastMainUi != null) {
            return this.lastMainUi;
        }
        return (this.styFile == null || !this.styFile.containsSection("Main A")) ? this.armed : "Main A";
    }

    private void startPreBlink() {
        this.handler.removeCallbacks(this.preBlink);
        if (this.preStart != null && !this.playing) {
            this.blinkOn = true;
            this.handler.post(this.preBlink);
        } else {
            this.blinkOn = false;
            refreshLeds();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onBreakPad() {
        if (this.destroyed || this.engine == null || !this.engine.hasBreak()) {
            return;
        }
        if (!this.engine.isRunning()) {
            this.sectionTouched = true;
            String str = this.preStart;
            String str2 = BREAK;
            if (BREAK.equals(str)) {
                str2 = null;
            }
            this.preStart = str2;
            startPreBlink();
            return;
        }
        if (this.curSec == null || this.curSec.startsWith("Fill In") || this.curSec.startsWith("Break")) {
            return;
        }
        this.sectionTouched = true;
        this.breakFlag = true;
        this.engine.requestBreak();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyStyleGain() {
        this.synth.setStyleGain(this.userGain * this.fadeGain * this.switchGain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onFadePad() {
        if (this.fading) {
            return;
        }
        if (this.playing && this.engine != null && this.engine.isRunning()) {
            startFade(false);
        } else {
            this.fadeArmed = !this.fadeArmed;
            updateToggleLeds();
        }
    }

    private void startFade(boolean in) {
        int i;
        this.fadeIn = in;
        this.fading = true;
        this.fadeStart = SystemClock.uptimeMillis();
        int iMax = 7000;
        if (this.engine != null) {
            int iBarMillis = this.engine.barMillis();
            if (in) {
                i = iBarMillis * 2;
                iMax = 1500;
            } else {
                i = iBarMillis * 4;
            }
            iMax = Math.max(iMax, i);
        } else if (in) {
            iMax = 3000;
        }
        this.fadeDur = iMax;
        this.fadeGain = in ? 0.0f : 1.0f;
        applyStyleGain();
        this.handler.removeCallbacks(this.fadeTick);
        this.handler.post(this.fadeTick);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finishFade() {
        this.fading = false;
        this.fadeArmed = false;
        if (!this.fadeIn) {
            stop();
            this.handler.postDelayed(new Runnable() { // from class: net.duceng.xmidi.Drums.37
                @Override // java.lang.Runnable
                public void run() {
                    Drums.this.fadeGain = 1.0f;
                    Drums.this.applyStyleGain();
                }
            }, 500L);
        } else {
            this.fadeGain = 1.0f;
            applyStyleGain();
        }
        updateToggleLeds();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncTempoUi() {
        if (this.seekTempo == null) {
            return;
        }
        int mpqn = this.synth.getMidiFile().getTempo().getMpqn();
        if (mpqn <= 0) {
            mpqn = MetaTempo.DEFAULT_MPQN;
        }
        int bpm = Math.max(40, Math.min(240, Math.round(6.0E7f / mpqn)));
        this.updatingUi = true;
        this.seekTempo.setProgress(bpm - 40);
        this.tempoValue.setText(String.valueOf(bpm));
        pulse(this.tempoValue, 1.25f);
        updateTempoQuick(bpm);
        this.updatingUi = false;
    }

    private void applyMetronome() {
        if (this.engine != null) {
            this.engine.setMetronome(this.metroOn, this.synth.getBeatNote1(), this.synth.getBeatNote2(), this.synth.getBeatVelocity());
        }
    }

    private void updateBeatIcon() {
        ImageButton imageButton = (ImageButton) findViewById(R.id.act_beat);
        if (imageButton != null) {
            imageButton.getDrawable().setLevel(this.metroOn ? 1 : 0);
        }
    }

    @Override // net.duceng.xmidi.BaseApp, net.duceng.xmidi.Base
    protected void onActionClick(View view) {
        switch (view.getId()) {
            case R.id.act_beat /* 2131034114 */:
                if (this.engine != null && this.engine.isRunning()) {
                    this.metroOn = !this.metroOn;
                    applyMetronome();
                    updateBeatIcon();
                    return;
                }
                break;
            case R.id.act_play /* 2131034120 */:
                if (this.synth.isPlaying()) {
                    this.btnFile.setEnabled(true);
                    this.btnTonality.setEnabled(true);
                    this.btnPlay.setEnabled(true);
                } else {
                    this.btnFile.setEnabled(false);
                    this.btnTonality.setEnabled(false);
                    this.btnPlay.setEnabled(false);
                }
                if (this.auto && !this.sectionTouched && this.styFile != null) {
                    this.sectionTouched = true;
                    this.armed = this.styFile.containsSection("Intro A") ? "Intro A" : "Main A";
                    refreshLeds();
                }
                break;
            case R.id.drums_auto /* 2131034139 */:
                this.auto = !this.auto;
                applyKeysVisibility();
                this.bAuto.getDrawable().setLevel(this.auto ? 1 : 0);
                return;
            case R.id.drums_extra /* 2131034175 */:
                openExtras();
                return;
            case R.id.drums_keyboard /* 2131034178 */:
                if (this.keyboardPreset == null) {
                    this.keyboardPreset = new DialogPreset(this, this.synth);
                    this.keyboardPreset.setAbsoluteVolume(true);
                    this.keyboardPreset.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: net.duceng.xmidi.Drums.38
                        @Override // android.content.DialogInterface.OnDismissListener
                        public void onDismiss(DialogInterface dialog) {
                            Drums.this.updateKeyboardUi();
                            Drums.this.updateVoiceUi();
                        }
                    });
                }
                this.keyboardPreset.setChannel(0);
                this.keyboardPreset.show();
                return;
            case R.id.drums_lock /* 2131034195 */:
                this.piano.setLocked(!this.piano.isLocked());
                this.bLock.getDrawable().setLevel(this.piano.isLocked() ? 1 : 0);
                return;
            case R.id.drums_sustain /* 2131034213 */:
                applySustain(!this.sustainOn);
                return;
            case R.id.title /* 2131034302 */:
                if (this.channDialog == null) {
                    this.channDialog = new DialogChannel(this, this.synth);
                    this.channDialog.setOnSelectListener(new DialogChannel.OnSelectListener() { // from class: net.duceng.xmidi.Drums.39
                        @Override // net.duceng.xmidi.ui.DialogChannel.OnSelectListener
                        public void onSelect(int chan, int preset, String instrument) {
                            Drums.this.synth.setRecordChan((byte) chan);
                            Drums.this.bPreset.setText(Drums.this.getPresetName(chan));
                            Drums.this.channDialog.dismiss();
                        }
                    });
                }
                this.channDialog.show();
                return;
        }
        super.onActionClick(view);
        if (view.getId() == R.id.act_beat) {
            this.metroOn = this.synth.isBeating();
        }
        if (view.getId() == R.id.act_play && !this.synth.isPlaying() && this.startedBySynth && this.engine != null) {
            this.engine.stop();
            this.startedBySynth = false;
        }
    }

    private void prepareStopVoices() {
        if (this.stopVoicesReady) {
            return;
        }
        try {
            this.synth.setBank(2, 0);
            this.synth.setPreset(2, 33);
            this.synth.setKeyVolume(2, 115);
            this.synth.setBank(3, 0);
            this.synth.setPreset(3, 48);
            this.synth.setKeyVolume(3, 95);
            this.synth.setReverb(3, 100);
            this.synth.setReverb(2, 45);
            this.synth.setChorus(3, 40);
            this.stopVoicesReady = true;
        } catch (RuntimeException e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopChordDown(Button b) {
        stopChordRelease();
        if (!this.acmpOn || this.playing || this.syncStart || this.destroyed) {
            return;
        }
        Object tag = b.getTag();
        if (!(tag instanceof Chords.Chord)) {
            return;
        }
        Chords.Chord c = (Chords.Chord) tag;
        int[] iv = STOP_FAMILIES[Math.max(0, Math.min(3, c.id / 12))];
        if (c.type >= 0 && c.chords != null) {
            iv = new int[Math.min(5, c.chords.length)];
            for (int q = 0; q < iv.length; q++) {
                iv[q] = c.chords[q];
            }
        }
        int q2 = c.root;
        prepareStopVoices();
        this.stopBassNote = q2 + 36;
        int base = (((q2 - 4) + 12) % 12) + 52;
        this.stopStrNotes = new int[iv.length + 1];
        for (int i = 0; i < iv.length; i++) {
            this.stopStrNotes[i] = iv[i] + base;
        }
        this.stopStrNotes[iv.length] = base + 12;
        this.synth.keyOn(2, this.stopBassNote, 105);
        for (int n : this.stopStrNotes) {
            this.synth.keyOn(3, n, 85);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopChordRelease() {
        if (this.stopBassNote >= 0) {
            this.synth.keyOff(2, this.stopBassNote);
            this.stopBassNote = -1;
        }
        if (this.stopStrNotes != null) {
            for (int n : this.stopStrNotes) {
                this.synth.keyOff(3, n);
            }
            this.stopStrNotes = null;
        }
    }

    private String nextMainName(boolean random) {
        String pick;
        ArrayList<String> mains = new ArrayList<>();
        for (char c = 'A'; c <= 'D'; c = (char) (c + 1)) {
            if (this.styFile != null && this.styFile.containsSection("Main " + c)) {
                mains.add("Main " + c);
            }
        }
        if (mains.size() < 2) {
            return null;
        }
        String cur = this.lastMainUi != null ? this.lastMainUi : this.armed;
        int idx = mains.indexOf(cur);
        if (random) {
            do {
                pick = mains.get((int) (Math.random() * ((double) mains.size())));
            } while (pick.equals(cur));
            return pick;
        }
        return mains.get((idx + 1) % mains.size());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void randomMain() {
        String n = nextMainName(true);
        if (n != null) {
            onSectionPad(n);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pulse(View v, float from) {
        if (v == null || !extraFlag(ExtraTools.K_ANIM, true)) {
            return;
        }
        v.animate().cancel();
        v.setScaleX(from);
        v.setScaleY(from);
        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(260L).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean extraFlag(String key, boolean def) {
        return PreferenceManager.getDefaultSharedPreferences(this).getBoolean(key, def);
    }

    private void cancelCountIn() {
        for (int i = 0; i < this.countTasks.length; i++) {
            if (this.countTasks[i] != null) {
                this.handler.removeCallbacks(this.countTasks[i]);
                this.countTasks[i] = null;
            }
        }
        this.countState = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rampSwitchGain(float from, float to, int steps, int ms, final Runnable done) {
        int i = 1;
        while (i <= steps) {
            final float g = ((to - from) * (((float) i) / steps)) + from;
            final boolean last = i == steps;
            this.handler.postDelayed(new Runnable() { // from class: net.duceng.xmidi.Drums.40
                @Override // java.lang.Runnable
                public void run() {
                    if (Drums.this.destroyed) {
                        return;
                    }
                    Drums.this.switchGain = g;
                    Drums.this.applyStyleGain();
                    if (last && done != null) {
                        done.run();
                    }
                }
            }, ((long) i) * ((long) ms));
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchStyleLive(final File f, final boolean clearChord) {
        final String main;
        boolean was = this.playing && this.engine != null && this.engine.isRunning();
        if (this.lastMainUi != null) {
            main = this.lastMainUi;
        } else {
            main = (this.armed == null || !this.armed.startsWith("Main")) ? "Main A" : this.armed;
        }
        if (was) {
            rampSwitchGain(1.0f, 0.0f, 5, 26, new Runnable() { // from class: net.duceng.xmidi.Drums.41
                @Override // java.lang.Runnable
                public void run() {
                    Drums.this.doSwitchStyle(f, clearChord, true, main);
                }
            });
        } else {
            doSwitchStyle(f, clearChord, false, main);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doSwitchStyle(File f, boolean clearChord, boolean was, String main) {
        String str;
        if (was) {
            stop();
        }
        loadStyFile(f);
        if (clearChord) {
            for (int i = 0; i < this.btnChords.length; i++) {
                this.btnChords[i].setSelected(false);
            }
            this.chord = null;
            if (this.engine != null) {
                this.engine.setChord(null);
            }
            applyHarmonyChord();
        }
        if (was && this.styFile != null) {
            if (this.styFile.containsSection(main)) {
                str = main;
            } else {
                str = "Main A";
                if (!this.styFile.containsSection("Main A")) {
                    str = this.armed;
                }
            }
            this.armed = str;
            this.preStart = null;
            this.handler.postDelayed(new Runnable() { // from class: net.duceng.xmidi.Drums.42
                @Override // java.lang.Runnable
                public void run() {
                    if (!Drums.this.destroyed && !Drums.this.playing) {
                        Drums.this.play();
                    }
                    Drums.this.rampSwitchGain(0.0f, 1.0f, 8, 35, null);
                }
            }, 200L);
            return;
        }
        this.switchGain = 1.0f;
        applyStyleGain();
    }

    private void startCountIn() {
        this.countState = 1;
        int mpqn = this.synth.getMidiFile().getTempo().getMpqn();
        int ms = Math.max(150, (mpqn > 0 ? mpqn : MetaTempo.DEFAULT_MPQN) / Lame.R3MIX);
        int i = 0;
        while (i < 4) {
            Synth synth = this.synth;
            final int note = i == 0 ? synth.getBeatNote1() : synth.getBeatNote2();
            this.countTasks[i] = new Runnable() { // from class: net.duceng.xmidi.Drums.43
                @Override // java.lang.Runnable
                public void run() {
                    Drums.this.synth.keyOn(9, note, Math.max(60, (int) Drums.this.synth.getBeatVelocity()));
                    Drums.this.handler.postDelayed(new Runnable() { // from class: net.duceng.xmidi.Drums.43.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Drums.this.synth.keyOff(9, note);
                        }
                    }, 80L);
                }
            };
            this.handler.postDelayed(this.countTasks[i], ((long) i) * ((long) ms));
            i++;
        }
        this.countTasks[4] = new Runnable() { // from class: net.duceng.xmidi.Drums.44
            @Override // java.lang.Runnable
            public void run() {
                if (!Drums.this.destroyed && Drums.this.countState == 1) {
                    Drums.this.countState = 2;
                    Drums.this.play();
                }
            }
        };
        this.handler.postDelayed(this.countTasks[4], ((long) ms) * 4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyTonality(int id) {
        int id2 = ((id % 12) + 12) % 12;
        Chords.Chord[] chords = this.gChords.getGChords18(id2);
        for (int i = 0; i < chords.length && i < this.btnChords.length; i++) {
            setChordBtn(this.btnChords[i], chords[i]);
        }
        this.btnTonality.setText(chords[0].name);
        this.tonalityIndex = id2;
        saveChords();
        for (int i2 = 0; i2 < this.btnChords.length; i2++) {
            if (this.btnChords[i2].isSelected()) {
                this.chord = (Chords.Chord) this.btnChords[i2].getTag();
                if (this.engine != null) {
                    this.engine.setChord(this.chord);
                }
            }
        }
        applyHarmonyChord();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyScreenPrefs() {
        try {
            if (extraFlag(ExtraTools.K_KEEPON, false)) {
                getWindow().addFlags(Synth.WAH_PROGRAM);
            } else {
                getWindow().clearFlags(Synth.WAH_PROGRAM);
            }
            int br = PreferenceManager.getDefaultSharedPreferences(this).getInt(ExtraTools.K_BRIGHT, 0);
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = br <= 0 ? -1.0f : Math.max(0.05f, br / 100.0f);
            getWindow().setAttributes(lp);
        } catch (RuntimeException e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setBpmExtra(int bpm) {
        this.synth.getMidiFile().getTempo().setMpqn(60000000 / Math.max(40, Math.min(240, bpm)));
        syncTempoUi();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int currentBpm() {
        int m = this.synth.getMidiFile().getTempo().getMpqn();
        return Math.round(6.0E7f / (m > 0 ? m : MetaTempo.DEFAULT_MPQN));
    }

    private Button quickButton(String text, int iconRes, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(10.0f);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(-1055032);
        b.setBackgroundResource(R.drawable.bg_qbtn);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(2, dpTopx(8), 2, 2);
        b.setSingleLine(false);
        b.setMaxLines(2);
        b.setGravity(17);
        if (iconRes != 0) {
            b.setCompoundDrawablesWithIntrinsicBounds(0, iconRes, 0, 0);
            b.setCompoundDrawablePadding(0);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1.0f);
        lp.setMargins(3, 4, 3, 4);
        b.setLayoutParams(lp);
        b.setOnClickListener(l);
        return b;
    }

    private void updateTempoQuick(int bpm) {
        if (this.tempoKnob != null) {
            this.tempoKnob.setBpm(bpm);
        }
        if (this.quickTempoText != null) {
            this.quickTempoText.setText("TEMPO  " + bpm);
        }
        if (this.quickTempoBar != null) {
            this.quickTempoBar.setProgress(Math.max(0, Math.min(200, bpm - 40)));
        }
    }

    private void setupQuickBar() {
        this.quickBar = (LinearLayout) findViewById(R.id.drums_quickbar);
        this.progressBar = findViewById(R.id.drums_progress);
        if (this.quickBar == null) {
            return;
        }
        this.progressBar.setPivotX(0.0f);
        this.progressBar.setScaleX(0.0f);
        this.regTools = new ExtraTools(this, this.synth, makeHost());
        this.quickBar.addView(quickButton("TAP", R.drawable.ic_q_tap, new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.45
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                long now = System.currentTimeMillis();
                if (!Drums.this.quickTaps.isEmpty() && now - ((Long) Drums.this.quickTaps.get(Drums.this.quickTaps.size() - 1)).longValue() > 2000) {
                    Drums.this.quickTaps.clear();
                }
                Drums.this.quickTaps.add(Long.valueOf(now));
                while (Drums.this.quickTaps.size() > 5) {
                    Drums.this.quickTaps.remove(0);
                }
                if (Drums.this.quickTaps.size() >= 2) {
                    long span = ((Long) Drums.this.quickTaps.get(Drums.this.quickTaps.size() - 1)).longValue() - ((Long) Drums.this.quickTaps.get(0)).longValue();
                    double avg = span / ((double) (Drums.this.quickTaps.size() - 1));
                    Drums.this.setBpmExtra((int) Math.round(60000.0d / avg));
                }
                Drums.this.pulse(v, 0.9f);
            }
        }));
        LinearLayout linearLayout = new LinearLayout(this);
        int i = 0;
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setBackgroundResource(R.drawable.bg_qpanel);
        linearLayout.setPadding(dpTopx(6), dpTopx(3), dpTopx(8), dpTopx(3));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -1, 2.3f);
        tlp.setMargins(3, 4, 3, 4);
        linearLayout.setLayoutParams(tlp);
        this.tempoKnob = new TempoKnob(this);
        this.tempoKnob.setListener(new TempoKnob.Listener() { // from class: net.duceng.xmidi.Drums.46
            @Override // net.duceng.xmidi.widgets.TempoKnob.Listener
            public void onDelta(int d) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() + d);
            }
        });
        linearLayout.addView(this.tempoKnob, new LinearLayout.LayoutParams(dpTopx(42), dpTopx(42)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setGravity(17);
        linearLayout2.setPadding(dpTopx(8), 0, 0, 0);
        this.quickTempoText = new TextView(this);
        this.quickTempoText.setTextColor(-1055032);
        this.quickTempoText.setTextSize(12.0f);
        this.quickTempoText.setTypeface(Typeface.DEFAULT_BOLD);
        this.quickTempoText.setText("TEMPO");
        linearLayout2.addView(this.quickTempoText);
        LinearLayout pm = new LinearLayout(this);
        pm.setGravity(16);
        TextView minus = new TextView(this);
        minus.setText("−");
        minus.setTextSize(22.0f);
        minus.setTextColor(-1);
        minus.setGravity(17);
        minus.setPadding(dpTopx(8), 0, dpTopx(8), 0);
        minus.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.47
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() - 1);
            }
        });
        minus.setOnLongClickListener(new View.OnLongClickListener() { // from class: net.duceng.xmidi.Drums.48
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() - 5);
                return true;
            }
        });
        TextView plus = new TextView(this);
        plus.setText("+");
        plus.setTextSize(22.0f);
        plus.setTextColor(-1);
        plus.setGravity(17);
        plus.setPadding(dpTopx(8), 0, dpTopx(8), 0);
        plus.setOnClickListener(new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.49
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() + 1);
            }
        });
        plus.setOnLongClickListener(new View.OnLongClickListener() { // from class: net.duceng.xmidi.Drums.50
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() + 5);
                return true;
            }
        });
        this.quickTempoBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        this.quickTempoBar.setMax(200);
        pm.addView(minus);
        pm.addView(this.quickTempoBar, new LinearLayout.LayoutParams(dpTopx(70), dpTopx(6)));
        pm.addView(plus);
        linearLayout2.addView(pm);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -1, 1.0f));
        this.quickBar.addView(linearLayout);
        this.quickBar.addView(quickButton("TRANSPOSE −", R.drawable.ic_q_left, new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.51
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.applyTonality(Drums.this.tonalityIndex - 1);
            }
        }));
        this.quickBar.addView(quickButton("TRANSPOSE +", R.drawable.ic_q_right, new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.52
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.applyTonality(Drums.this.tonalityIndex + 1);
            }
        }));
        this.btnAcmp = quickButton("ACMP", R.drawable.ic_q_piano, new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.53
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.acmpOn = !Drums.this.acmpOn;
                v.setSelected(Drums.this.acmpOn);
                if (!Drums.this.acmpOn) {
                    Drums.this.stopChordRelease();
                }
                Drums.this.pulse(v, 0.9f);
            }
        });
        this.btnAcmp.setSelected(true);
        this.quickBar.addView(this.btnAcmp);
        int i2 = 1;
        while (i2 <= 4) {
            final int n = i2;
            final Button b = quickButton("REG " + i2, i, null);
            final boolean[] saved = new boolean[1];
            final Runnable saveTask = new Runnable() { // from class: net.duceng.xmidi.Drums.54
                @Override // java.lang.Runnable
                public void run() {
                    saved[0] = true;
                    Drums.this.regTools.saveReg(n);
                    b.performHapticFeedback(0);
                    Drums.this.pulse(b, 0.85f);
                }
            };
            b.setOnTouchListener(new View.OnTouchListener() { // from class: net.duceng.xmidi.Drums.55
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View v, MotionEvent ev) {
                    int act = ev.getAction() & 255;
                    if (act == 0) {
                        saved[0] = false;
                        v.setPressed(true);
                        Drums.this.handler.postDelayed(saveTask, 3000L);
                        return true;
                    }
                    if (act != 1 && act != 3) {
                        return true;
                    }
                    v.setPressed(false);
                    Drums.this.handler.removeCallbacks(saveTask);
                    if (act == 1 && !saved[0]) {
                        Drums.this.regTools.loadReg(n);
                        Drums.this.pulse(v, 0.9f);
                    }
                    return true;
                }
            });
            this.quickBar.addView(b);
            i2++;
            i = 0;
        }
        this.quickBar.addView(quickButton("FUNC", R.drawable.ic_q_gear, new View.OnClickListener() { // from class: net.duceng.xmidi.Drums.56
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Drums.this.openExtras();
            }
        }));
        updateTempoQuick(currentBpm());
    }

    private void animateBar(int barMs) {
        if (this.progressBar == null || barMs <= 0) {
            return;
        }
        this.progressBar.animate().cancel();
        this.progressBar.setScaleX(0.0f);
        this.progressBar.animate().scaleX(1.0f).setDuration(barMs).setInterpolator(new LinearInterpolator()).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyRegistrationExtras() {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(this);
        this.rightHand.setVoiceEnabled(1, pref.getBoolean(PREF_VOICE1, true));
        this.rightHand.setVoiceEnabled(2, pref.getBoolean(PREF_VOICE2, false));
        this.rightHand.setType(pref.getInt(PREF_HARM_TYPE, this.rightHand.getType()));
        this.autoFill = pref.getBoolean(PREF_AUTO_FILL, this.autoFill);
        if (this.engine != null) {
            this.engine.setAutoFill(this.autoFill);
        }
        applySustain(pref.getBoolean("drums_sustain", false));
        this.fadeArmed = pref.getBoolean("drums_fade_armed", false);
        String pre = pref.getString("drums_prestart", "");
        this.preStart = (pre == null || pre.length() == 0 || this.playing) ? null : pre;
        startPreBlink();
        updateToggleLeds();
        updateVoiceUi();
        refreshLeds();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openExtras() {
        new ExtraTools(this, this.synth, makeHost()).show();
    }

    private ExtraTools.Host makeHost() {
        return new ExtraTools.Host() { // from class: net.duceng.xmidi.Drums.57
            @Override // net.duceng.xmidi.ExtraTools.Host
            public int getBpm() {
                int m = Drums.this.synth.getMidiFile().getTempo().getMpqn();
                return Math.round(6.0E7f / (m > 0 ? m : MetaTempo.DEFAULT_MPQN));
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void setBpm(int bpm) {
                Drums.this.setBpmExtra(bpm);
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void resetTempo() {
                if (Drums.this.styFile != null) {
                    Drums.this.synth.getMidiFile().getTempo().setMpqn(Drums.this.styFile.getTempo().getMpqn());
                    Drums.this.syncTempoUi();
                }
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public File currentStyle() {
                String p = PreferenceManager.getDefaultSharedPreferences(Drums.this).getString(Drums.PREF_STY, null);
                if (p == null) {
                    return null;
                }
                return new File(p);
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void loadStyle(File f) {
                Drums.this.switchStyleLive(f, false);
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void saveNow() {
                Drums.this.saveSession();
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void restoreNow() {
                Drums.this.restoreChords();
                Drums.this.restoreSession(PreferenceManager.getDefaultSharedPreferences(Drums.this));
                Drums.this.applyRegistrationExtras();
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void panic() {
                Drums.this.synth.allNotesoff();
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void muteChanged(int chan) {
                Drums.this.synth.silenceChannels(chan, chan);
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void applyScreen() {
                Drums.this.applyScreenPrefs();
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void transpose(int delta) {
                Drums.this.applyTonality(Drums.this.tonalityIndex + delta);
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public String styleInfo() {
                if (Drums.this.styFile == null) {
                    return "No hay estilo cargado.";
                }
                File f = currentStyle();
                StringBuilder sb = new StringBuilder();
                sb.append(f != null ? f.getName() : "Estilo").append("\n\nTempo: ").append(getBpm()).append(" BPM\n\nSecciones:\n");
                for (String k : Drums.this.styFile.getSections().keySet()) {
                    sb.append(" - ").append(k).append('\n');
                }
                return sb.toString();
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void stopAll() {
                if (!Drums.this.destroyed) {
                    Drums.this.stop();
                }
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void randomSection() {
                Drums.this.randomMain();
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void setAutoVariation(int bars) {
                Drums.this.autoVarBars = bars;
                Drums.this.autoVarCount = 0;
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public int getAutoVariation() {
                return Drums.this.autoVarBars;
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public int getStyleVol() {
                return Drums.this.seekStyleVol.getProgress();
            }

            @Override // net.duceng.xmidi.ExtraTools.Host
            public void setStyleVol(int v) {
                Drums.this.seekStyleVol.setProgress(Math.max(0, Math.min(127, v)));
            }
        };
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (extraFlag(ExtraTools.K_VOLKEYS, false) && (keyCode == 24 || keyCode == 25)) {
            int m = this.synth.getMidiFile().getTempo().getMpqn();
            int bpm = Math.round(6.0E7f / (m > 0 ? m : MetaTempo.DEFAULT_MPQN));
            setBpmExtra((keyCode == 24 ? 1 : -1) + bpm);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    public void play() {
        if (this.styFile == null || this.engine == null || this.engine.isRunning() || this.countState == 1) {
            return;
        }
        if (this.countState == 0 && extraFlag(ExtraTools.K_COUNTIN, false)) {
            startCountIn();
            return;
        }
        this.countState = 0;
        stopChordRelease();
        this.btnPlay.getDrawable().setLevel(3);
        String name = this.armed;
        String after = null;
        if (this.preStart != null) {
            String main = armedMain();
            if ("FILL".equals(this.preStart)) {
                name = this.engine.fillSectionFor(main);
                after = main;
            } else if (BREAK.equals(this.preStart)) {
                name = this.engine.breakSection();
                after = main;
            } else if (this.preStart.startsWith("Intro")) {
                name = this.preStart;
                after = main;
            } else {
                name = this.preStart;
            }
            this.preStart = null;
            this.handler.removeCallbacks(this.preBlink);
            this.blinkOn = false;
        }
        if (name == null || !this.styFile.containsSection(name)) {
            name = this.styFile.containsSection("Main A") ? "Main A" : "Intro A";
            after = null;
        } else if (name.startsWith("Ending") && this.armed != null && this.armed.equals(name)) {
            name = this.styFile.containsSection("Main A") ? "Main A" : "Intro A";
        }
        this.sectionTouched = true;
        this.curSec = null;
        this.nextSec = null;
        this.breakFlag = false;
        this.playing = true;
        if (this.synth.isBeating()) {
            this.synth.setBeating(false);
            this.metroOn = true;
        }
        applyMetronome();
        updateBeatIcon();
        this.engine.setChord(this.chord);
        this.engine.setAutoFill(this.autoFill);
        boolean doFadeIn = this.fadeArmed;
        if (doFadeIn) {
            this.fadeGain = 0.0f;
            applyStyleGain();
        }
        this.engine.start(name, after);
        if (doFadeIn) {
            startFade(true);
        }
    }

    public void stop() {
        cancelCountIn();
        this.startedBySynth = false;
        if (this.engine != null) {
            this.engine.stop();
        }
        this.playing = false;
        this.synth.silenceChannels(8, 15);
        if (this.metroOn) {
            this.synth.setBeating(true);
        }
        if (this.fading && this.fadeIn) {
            this.fading = false;
            this.handler.removeCallbacks(this.fadeTick);
            this.fadeGain = 1.0f;
            applyStyleGain();
            updateToggleLeds();
        }
        this.handler.post(new Runnable() { // from class: net.duceng.xmidi.Drums.58
            @Override // java.lang.Runnable
            public void run() {
                Drums.this.btnFile.setEnabled(true);
                Drums.this.btnTonality.setEnabled(true);
                Drums.this.btnPlay.getDrawable().setLevel(0);
                Drums.this.resetPlaybackUi();
            }
        });
    }
}
