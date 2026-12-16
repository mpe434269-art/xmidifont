package net.duceng.xmidi;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.os.Handler;
import android.os.Process;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.duceng.midi.EventChannel;
import net.duceng.midi.MidiEvent;
import net.duceng.midi.StyFile;
import net.duceng.midi.StySection;
import net.duceng.xmidi.ui.DialogChannel;
import net.duceng.xmidi.ui.DialogChord;
import net.duceng.xmidi.ui.DialogPercussion;
import net.duceng.xmidi.ui.DialogPreset;
import net.duceng.xmidi.ui.DialogProgram;
import net.duceng.xmidi.ui.DialogRec;
import net.duceng.xmidi.ui.Banners;
import net.duceng.xmidi.ui.DialogSty;
import net.duceng.xmidi.ui.Fx;
import net.duceng.xmidi.ui.DialogTonality;
import net.duceng.xmidi.util.ChordShift;
import net.duceng.xmidi.util.Chords;
import net.duceng.xmidi.util.Importer;
import net.duceng.xmidi.util.OtsApplier;
import net.duceng.xmidi.util.MyArray;
import net.duceng.xmidi.util.RecPlayer;
import net.duceng.xmidi.util.RightHand;
import net.duceng.xmidi.util.StyleEngine;
import net.duceng.xmidi.widgets.AudioPanelView;
import net.duceng.xmidi.widgets.KeyPad;
import net.duceng.xmidi.widgets.MoldPanel;
import net.duceng.xmidi.widgets.PianoBoard;
import net.duceng.xmidi.widgets.TempoKnob;
import net.duceng.xsynth.R;
import net.duceng.xsynth.SoundStudio;
import net.duceng.xsynth.Synth;
import java.util.concurrent.ThreadFactory;

/**
 * Pantalla de ritmos (estilos .STY) con el panel de un teclado Yamaha SX600:
 * INTRO / MAIN / BREAK / ENDING con LEDs (naranja = sección actual, azul = disponible,
 * parpadeo al compás durante Fill In / Intro / Ending / Break), AUTO FILL IN, FADE IN/OUT,
 * VOICE RIGHT 1 y 2, SUSTAIN y HARMONY / ARPEGGIO.
 */
public class Drums extends BaseApp {
    private static final String PREF_CHORDS = "drums_chords18";
    private static final String PREF_CHORDS_BASE = "drums_chords_base"; // acordes elegidos por el usuario (sin transporte)
    private static final String PREF_STY = "drums_sty_path";
    private static final String PREF_TONALITY = "drums_tonality";
    private static final String PREF_VOICE1 = "drums_voice1_on";
    private static final String PREF_VOICE2 = "drums_voice2_on";
    private static final String PREF_VOICE3 = "drums_voice3_on";
    private static final String PREF_LEFT_ON = "drums_left_on";
    private static final String PREF_LEFT_HOLD = "drums_left_hold";
    private static final String PREF_LEFT_SPLIT = "drums_left_split";
    private static final String PREF_R3_SPLIT = "drums_r3_split";
    private static final String PREF_HARM_TYPE = "drums_harmony_type";
    private static final String PREF_AUTO_FILL = "drums_auto_fill";
    private static final String PREF_STYLE_VOL = "drums_style_vol";
    private static final String PREF_HARM_ON = "drums_harmony_on";
    private static final String PREF_ARMED = "drums_armed";
    private static final String PREF_CHORD_SEL = "drums_chord_selected";
    private static final String PREF_VOICE_STATE = "drums_voice_state_";

    private static final int COLOR_ORANGE = 0xFFFFA21A;
    private static final int COLOR_BLUE = 0xFF29B6F6;
    private static final int COLOR_GOLD = 0xffa3a7ad;

    private static final String BREAK = "BREAK";
    private static final String[] INTRO = {"Intro A", "Intro B", "Intro C"};
    private static final String[] MAIN = {"Main A", "Main B", "Main C", "Main D"};
    private static final String[] ENDING = {"Ending A", "Ending B", "Ending C"};
    private static final String[] ROMAN = {"I", "II", "III"};
    private static final String[] LETTER = {"A", "B", "C", "D"};

    private static byte NOTE_BASE = (byte) 27;
    private static byte NOTE_CHAN = (byte) 9;
    private static String STY_DEFAULT = "Sample4.sty";
    private int[] notes15 = {9, 10, 11, 14, 16, 18, 20, 21, 23, 15, 17, 19, 22, 24, 26};

    // ---- vistas
    private ImageButton bAuto;
    private Button bKeyboard;
    private ImageButton bLock;
    private Button bPreset;
    private Button bSustain;
    private Button btnFile;
    private ImageButton btnPlay;
    private Button btnTonality;
    private ImageView drumIcon;
    private DialogChannel channDialog;
    private DialogChord dialogChordRef;
    private DialogPercussion dialogPercRef;
    private DialogSty dialogStyRef;
    private DialogTonality dialogTonalityRef;
    private DialogPreset keyboardPreset;
    private DialogPreset rhythmPreset;
    // celdas de voz: 0 = Left, 1..3 = Right 1..3
    private final DialogPreset[] voiceDialogs = new DialogPreset[4];
    private MoldPanel mold;
    private int splitLearn = 0; // 1 = esperando una tecla para el punto de division de Left, 2 = el de Right 3
    private SeekBar seekTempo;
    private SeekBar seekStyleVol;
    private TextView tempoValue;
    private TextView styleVolValue;
    private View divh;
    private View divv;
    private LinearLayout layoutKeys;
    private LinearLayout layoutManual;
    private LinearLayout layoutTop;
    private PianoBoard piano;
    private Button drumLongBtn;
    private Button chordLongBtn;
    private final LinearLayout[] layoutBtns = new LinearLayout[5];
    private final Button[] btnChords = new Button[18];
    private final Button[] btnDrums = new Button[15];
    private final HashMap<String, KeyPad> padByName = new HashMap<String, KeyPad>();
    private KeyPad padAutoFill;
    private KeyPad padSync;
    private KeyPad padStart;
    private KeyPad padFade;
    private KeyPad padSustain;
    private KeyPad padHarmony;
    private Drawable sustainBg;

    // ---- motor / datos
    private StyleEngine engine;
    private StyFile styFile;
    private Chords.Chord chord;
    private final Chords gChords = new Chords();
    private RightHand rightHand;
    private Handler handler;
    private String[] percussions;

    // ---- estado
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
    private final Chords.Chord[] baseChords = new Chords.Chord[18]; // Turno 1: acordes base; los pads = base transpuesta por tonalityIndex
    private final ChordShift.NoteMap pianoMap = new ChordShift.NoteMap();
    private ArrayList<EventChannel> baseApplied = new ArrayList<EventChannel>();

    // ---- LEDs / parpadeo al compás
    private String armed = "Main A";   // sección elegida mientras el ritmo está parado
    private String curSec = null;      // sección que suena
    private String nextSec = null;     // sección que viene (parpadea)
    private String lastMainUi = null;
    private boolean breakFlag = false;
    private boolean blinkOn = false;
    /** Seccion pre-armada antes del play: "Intro X", "Ending X", BREAK o "FILL" (remate del MAIN elegido). */
    private String preStart = null;
    private final Runnable preBlink = new Runnable() {
        @Override
        public void run() {
            if (Drums.this.destroyed || Drums.this.preStart == null || Drums.this.playing) {
                return;
            }
            Drums.this.blinkOn = !Drums.this.blinkOn;
            Drums.this.refreshLeds();
            int mpqn = Drums.this.synth.getMidiFile().getTempo().getMpqn();
            Drums.this.handler.postDelayed(this, Math.max(120, (mpqn > 0 ? mpqn : 500000) / 2000));
        }
    };

    // ---- fade
    private float userGain = 1.0f;
    private float fadeGain = 1.0f;
    private boolean fadeArmed = false;
    private boolean fading = false;
    private boolean fadeIn = true;
    private long fadeStart = 0L;
    private int fadeDur = 3000;

    private final Runnable blinkOff = new Runnable() {
        @Override
        public void run() {
            Drums.this.blinkOn = false;
            Drums.this.refreshLeds();
        }
    };

    private final Runnable fadeTick = new Runnable() {
        @Override
        public void run() {
            if (Drums.this.destroyed || !Drums.this.fading) {
                return;
            }
            long el = SystemClock.uptimeMillis() - Drums.this.fadeStart;
            float t = Math.min(1.0f, el / (float) Drums.this.fadeDur);
            Drums.this.fadeGain = Drums.this.fadeIn ? t : (1.0f - t) * (1.0f - t * 0.5f);
            Drums.this.applyStyleGain();
            Drums.this.padFade.setLed(((el / 200) % 2 == 0) ? KeyPad.LED_BLUE : KeyPad.LED_OFF);
            if (t >= 1.0f) {
                Drums.this.finishFade();
            } else {
                Drums.this.handler.postDelayed(this, 40L);
            }
        }
    };

    private final PianoBoard.PianoBoardListener keyListener = new PianoBoard.PianoBoardListener() {
        @Override
        public void onKeysChanged(int note, int val) {
            if (Drums.this.destroyed) {
                return;
            }
            if (Drums.this.splitLearn != 0) {
                if (val > 0) {
                    Drums.this.applyLearnedSplit(note);
                }
                return;
            }
            Drums.this.lastKeyTime = android.os.SystemClock.uptimeMillis();
            if (val > 0) {
                Drums.this.keysDown++;
                Drums.this.rightHand.noteOn(Drums.this.pianoMap.on(note, ChordShift.signed(Drums.this.tonalityIndex)), val);
            } else {
                Drums.this.keysDown = Math.max(0, Drums.this.keysDown - 1);
                Drums.this.rightHand.noteOff(Drums.this.pianoMap.off(note));
            }
        }
    };
    private volatile long lastKeyTime = 0;
    private volatile int keysDown = 0;

    private final View.OnTouchListener chordTouchListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            int act = event.getAction() & 255;
            if (act == 0) {
                Drums.this.chordSelect((Button) v);
                Drums.this.stopChordDown((Button) v);
            } else if (act == 1 || act == 3) {
                Drums.this.stopChordRelease();
            }
            return false;
        }
    };

    private final View.OnLongClickListener chordLongClickListener = new View.OnLongClickListener() {
        @Override
        public boolean onLongClick(View v) {
            // mientras se toca el teclado con otro dedo, mantener un acorde NO debe abrir el editor de acordes
            if (Drums.this.keysDown > 0 || android.os.SystemClock.uptimeMillis() - Drums.this.lastKeyTime < 1200) {
                return true;
            }
            if (Drums.this.acmpOn && !Drums.this.playing) {
                // ACMP encendido y ritmo parado: mantener pulsado solo sostiene el acorde; no abre el cambio de acorde
                return true;
            }
            Drums.this.chordLongBtn = (Button) v;
            if (Drums.this.dialogChordRef == null) {
                Drums.this.dialogChordRef = new DialogChord(Drums.this, Drums.this.gChords);
                Drums.this.dialogChordRef.setOnSelectListener(new DialogChord.OnSelectListener() {
                    @Override
                    public boolean onSelect(int idx) {
                        if (idx >= 48) {
                            Drums.this.dialogChordRef.dismiss();
                            Drums.this.pickExtendedChord(Drums.this.chordLongBtn);
                            return true;
                        }
                        Drums.this.dialogChordRef.dismiss();
                        Drums.this.askBassThenApply(Drums.this.chordLongBtn, Drums.this.gChords.getChord(idx));
                        return true;
                    }
                });
            }
            Drums.this.dialogChordRef.show();
            return true;
        }
    };

    private final View.OnTouchListener drumTouchListener = new View.OnTouchListener() {
        @Override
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

    private final View.OnLongClickListener drumLongClickListener = new View.OnLongClickListener() {
        @Override
        public boolean onLongClick(View v) {
            Drums.this.drumLongBtn = (Button) v;
            if (Drums.this.dialogPercRef == null) {
                Drums.this.dialogPercRef = new DialogPercussion(Drums.this, Drums.this.percussions);
                Drums.this.dialogPercRef.setOnSelectListener(new DialogPercussion.OnSelectListener() {
                    @Override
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

    // =====================================================================
    //  Ciclo de vida
    // =====================================================================
    @Override // net.duceng.xmidi.BaseApp, net.duceng.xmidi.Base, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.drums);
        this.synth.setStyleMix(true);
        this.rightHand = new RightHand(this.synth);
        this.otsApplier = new OtsApplier(this.synth, new OtsApplier.Callback() {
            @Override
            public void voicesChanged() {
                Drums.this.updateVoiceUi();
            }

            @Override
            public void partsOnOff(int[] on) {
                // orden {Right1, Right2, Left, Right3} -> celdas 1, 2, (Left no se toca), 3
                int[] cells = {1, 2, -1, 3};
                for (int i = 0; i < on.length && i < cells.length; i++) {
                    if (cells[i] > 0 && on[i] >= 0 && Drums.this.cellOn(cells[i]) != (on[i] == 1)) {
                        Drums.this.toggleCell(cells[i]);
                    }
                }
            }
        });
        this.title.setText(R.string.drums);
        this.bPreset = this.title;
        this.title.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (Drums.this.rhythmPreset == null) {
                    Drums.this.rhythmPreset = new DialogPreset(Drums.this, Drums.this.synth);
                    Drums.this.rhythmPreset.setOnDismissListener(new DialogInterface.OnDismissListener() {
                        @Override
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
        if (this.bAuto != null) {
            this.bAuto.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (Drums.this.kbMode && Drums.this.kb != null) {
                        Drums.this.kb.showConfig();
                        return true;
                    }
                    return false;
                }
            });
        }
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
        this.drumIcon.setColorFilter(COLOR_GOLD, PorterDuff.Mode.SRC_IN);
        this.percussions = getResources().getStringArray(R.array.preset_percussions);

        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(this);
        this.autoFill = pref.getBoolean(PREF_AUTO_FILL, true);
        this.rightHand.setVoiceEnabled(1, pref.getBoolean(PREF_VOICE1, true));
        this.rightHand.setVoiceEnabled(2, pref.getBoolean(PREF_VOICE2, false));
        applyLeftPrefs(pref);
        this.rightHand.setType(pref.getInt(PREF_HARM_TYPE, 0));
        prepareKeyVoices();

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
        updatePianoSplit();
        for (int i = 0; i < this.notes15.length; i++) {
            this.btnDrums[i].setText(this.percussions[this.notes15[i]]);
            this.btnDrums[i].setTag(Integer.valueOf(this.notes15[i] + NOTE_BASE));
        }
        this.synth.setBeatListener(new Synth.BeatListener() {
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
                    Drums.this.handler.post(new Runnable() {
                        @Override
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
        OtsApplier.release(this.otsApplier);
        if (this.kb != null) {
            this.kb.destroy();
        }
        this.playing = false;
        this.handler.removeCallbacks(this.fadeTick);
        this.handler.removeCallbacks(this.blinkOff);
        this.handler.removeCallbacks(this.preBlink);
        cancelCountIn();
        ExtraTools.cancelTimers();
        SoundStudio.release();
        net.duceng.xsynth.FxEngine.stop();
        for (int mc = 8; mc < 16; mc++) {
            this.synth.setMute(mc, false);
        }
        this.synth.setBeatListener(null);
        this.synth.setStyleGain(1.0f);
        this.rightHand.releaseAll();
        this.rightHand.setLeftHold(false);
        this.rightHand.setLeftEnabled(false);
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
        RecPlayer.get(this).addListener(this.recListener);
        updateRecUi();
        super.onStart();
    }

    @Override // net.duceng.xmidi.BaseApp, android.app.Activity
    protected void onStop() {
        RecPlayer.get(this).removeListener(this.recListener);
        this.handler.removeCallbacks(this.recTick);
        super.onStop();
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != 4101 || resultCode != -1 || data == null || data.getData() == null) {
            return;
        }
        Importer.importAsync(this, data.getData(), new File(Synth.PATH_STY), new String[]{"sty"}, "sty", new Importer.Callback() {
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

    // =====================================================================
    //  Construcción de la interfaz
    // =====================================================================
    private void setupStyleHeader() {
        this.btnFile = (Button) findViewById(R.id.drums_styfile);
        this.btnFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Drums.this.dialogStyRef == null) {
                    Drums.this.dialogStyRef = new DialogSty(Drums.this);
                    Drums.this.dialogStyRef.setOnSelectListener(new DialogSty.OnSelectListener() {
                        @Override
                        public void onSelect(final File f) {
                            Drums.this.dialogStyRef.dismiss();
                            Drums.this.handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (Drums.this.destroyed) {
                                        return;
                                    }
                                    try {
                                        Drums.this.switchStyleLive(f, true);
                                    } catch (Throwable t) {
                                        Toast.makeText(Drums.this, "No se pudo cargar el ritmo: " + t, 1).show();
                                    }
                                }
                            });
                        }
                    });
                    Drums.this.dialogStyRef.setVolumeControl(new DialogSty.VolumeControl() {
                        @Override
                        public int get() {
                            return Drums.this.seekStyleVol.getProgress();
                        }

                        @Override
                        public int max() {
                            return Drums.this.seekStyleVol.getMax();
                        }

                        @Override
                        public void set(int v) {
                            Drums.this.seekStyleVol.setProgress(v);
                        }
                    });
                }
                String sp = PreferenceManager.getDefaultSharedPreferences(Drums.this).getString(PREF_STY, null);
                Drums.this.dialogStyRef.setCurrentFile(sp == null ? null : new File(sp));
                Drums.this.dialogStyRef.show();
            }
        });
        this.btnPlay = (ImageButton) findViewById(R.id.drums_play);
        this.btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!Drums.this.playing) {
                    Drums.this.play();
                } else {
                    Drums.this.stop();
                }
            }
        });
        this.btnTonality = (Button) findViewById(R.id.drums_tonality);
        this.btnTonality.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Drums.this.dialogTonalityRef == null) {
                    Drums.this.dialogTonalityRef = new DialogTonality(Drums.this, Drums.this.gChords);
                    Drums.this.dialogTonalityRef.setOnSelectListener(new DialogTonality.OnSelectListener() {
                        @Override
                        public boolean onSelect(int id) {
                            Drums.this.applyTonality(id);
                            Drums.this.dialogTonalityRef.dismiss();
                            return true;
                        }
                    });
                }
                Drums.this.dialogTonalityRef.show();
            }
        });
    }

    private void setupChordButtons() {
        int[] rows = {R.id.drums_layout_chord0, R.id.drums_layout_chord1, R.id.drums_layout_chord2};
        int idx = 0;
        for (int r = 0; r < rows.length; r++) {
            LinearLayout row = (LinearLayout) findViewById(rows[r]);
            for (int k = 0; k < row.getChildCount() && idx < this.btnChords.length; k++) {
                this.btnChords[idx] = (Button) row.getChildAt(k);
                this.btnChords[idx].setOnTouchListener(this.chordTouchListener);
                this.btnChords[idx].setOnLongClickListener(this.chordLongClickListener);
                this.btnChords[idx].setTextSize(2, 24.0f);
                this.btnChords[idx].setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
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

    private KeyPad addPad(int containerId, String label, int style) {
        LinearLayout parent = (LinearLayout) findViewById(containerId);
        KeyPad k = new KeyPad(this);
        k.setStyle(style);
        k.setLabel(label);
        LinearLayout.LayoutParams lp;
        if (style == KeyPad.STYLE_PILL) {
            // pastilla ovalada centrada en vertical (como Sync Start / Start-Stop de la referencia)
            lp = new LinearLayout.LayoutParams(0, dpTopx(18), 1.0f);
            parent.setGravity(android.view.Gravity.CENTER_VERTICAL);
        } else {
            lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f);
        }
        int m = dpTopx(1);
        lp.setMargins(m, m, m, m);
        parent.addView(k, lp);
        return k;
    }

    private void bindSection(KeyPad k, final String name) {
        this.padByName.put(name, k);
        k.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if ((event.getAction() & 255) == 0) {
                    if (Drums.this.extraFlag(ExtraTools.K_HAPTIC, false)) {
                        v.performHapticFeedback(1);
                    }
                    if (Drums.this.extraFlag(ExtraTools.K_ANIM, true)) {
                        v.animate().cancel();
                        v.setScaleX(0.92f);
                        v.setScaleY(0.92f);
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(180).start();
                    }
                    if (BREAK.equals(name)) {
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
            bindSection(addPad(R.id.drums_pads_intro, ROMAN[i], KeyPad.STYLE_TALL), INTRO[i]);
        }
        for (int i = 0; i < MAIN.length; i++) {
            bindSection(addPad(R.id.drums_pads_main, LETTER[i], KeyPad.STYLE_TALL), MAIN[i]);
        }
        KeyPad breakPad = addPad(R.id.drums_pads_break, "", KeyPad.STYLE_TALL);
        breakPad.setIcon(KeyPad.ICON_BREAK);
        bindSection(breakPad, BREAK);
        for (int i = 0; i < ENDING.length; i++) {
            bindSection(addPad(R.id.drums_pads_ending, ROMAN[i], KeyPad.STYLE_TALL), ENDING[i]);
        }

        this.padSync = addPad(R.id.drums_pads_sync, "", KeyPad.STYLE_PILL);
        this.padSync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drums.this.syncStart = !Drums.this.syncStart;
                Drums.this.updateToggleLeds();
                Drums.this.pulse(v, 0.92f);
            }
        });
        this.padStart = addPad(R.id.drums_pads_startstop, "", KeyPad.STYLE_PILL);
        this.padStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drums.this.btnPlay.performClick();
                Drums.this.pulse(v, 0.92f);
            }
        });
        this.padAutoFill = addPad(R.id.drums_pads_autofill, "", KeyPad.STYLE_WIDE);
        this.padAutoFill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drums.this.autoFill = !Drums.this.autoFill;
                PreferenceManager.getDefaultSharedPreferences(Drums.this).edit().putBoolean(PREF_AUTO_FILL, Drums.this.autoFill).apply();
                if (Drums.this.engine != null) {
                    Drums.this.engine.setAutoFill(Drums.this.autoFill);
                }
                Drums.this.updateToggleLeds();
            }
        });
        this.padFade = addPad(R.id.drums_pads_fade, "", KeyPad.STYLE_WIDE);
        this.padFade.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drums.this.onFadePad();
            }
        });

        this.padSustain = addPad(R.id.drums_pads_effect, "SUSTAIN", KeyPad.STYLE_TALL);
        this.padSustain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drums.this.applySustain(!Drums.this.sustainOn);
            }
        });
        this.padHarmony = addPad(R.id.drums_pads_effect, "HARMONY\nARPEGGIO", KeyPad.STYLE_TALL);
        this.padHarmony.setOnClickListener(new View.OnClickListener() {
            @Override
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
        this.padHarmony.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Drums.this.chooseHarmony();
                return true;
            }
        });
    }

    // =====================================================================
    //  Voces: Left + Right 1 + Right 2 + Right 3 (celdas 0..3)
    // =====================================================================
    private static int cellChan(int cell) {
        return cell == 0 ? RightHand.LEFT_CHAN : cell == 1 ? RightHand.VOICE1_CHAN : cell == 2 ? RightHand.VOICE2_CHAN : RightHand.VOICE3_CHAN;
    }

    /** Indice de la voz en las preferencias: Right 1..3 = 1..3 (como antes) y Left = 4. */
    private static int stateIdx(int cell) {
        return cell == 0 ? 4 : cell;
    }

    private boolean cellOn(int cell) {
        return cell == 0 ? this.rightHand.isLeftEnabled() : this.rightHand.isVoiceEnabled(cell);
    }

    private void applyLeftPrefs(SharedPreferences pref) {
        this.rightHand.setVoiceEnabled(3, pref.getBoolean(PREF_VOICE3, false));
        this.rightHand.setLeftSplit(pref.getInt(PREF_LEFT_SPLIT, RightHand.DEFAULT_SPLIT));
        this.rightHand.setR3Split(pref.getInt(PREF_R3_SPLIT, -1));
        this.rightHand.setLeftHold(pref.getBoolean(PREF_LEFT_HOLD, false));
        this.rightHand.setLeftEnabled(pref.getBoolean(PREF_LEFT_ON, false));
    }

    /** Voces por defecto de Left (cuerdas, igual que el stop chord de siempre) y Right 3 (guitarra de acero). */
    private void prepareKeyVoices() {
        try {
            this.synth.setBank(RightHand.LEFT_CHAN, 0);
            this.synth.setPreset(RightHand.LEFT_CHAN, 48);
            this.synth.setKeyVolume(RightHand.LEFT_CHAN, 95);
            this.synth.setReverb(RightHand.LEFT_CHAN, 100);
            this.synth.setChorus(RightHand.LEFT_CHAN, 40);
            this.synth.setBank(RightHand.VOICE3_CHAN, 0);
            this.synth.setPreset(RightHand.VOICE3_CHAN, 25);
            this.synth.setKeyVolume(RightHand.VOICE3_CHAN, 100);
            this.synth.setReverb(RightHand.VOICE3_CHAN, 40);
            this.synth.setChorus(RightHand.VOICE3_CHAN, 0);
        } catch (RuntimeException ignored) {
        }
    }

    private void setupVoicePanels() {
        this.mold = (MoldPanel) findViewById(R.id.drums_mold);
        this.mold.setListener(new MoldPanel.Listener() {
            @Override
            public void onVoicePick(int cell) {
                Drums.this.openVoicePicker(cell);
            }

            @Override
            public void onVoiceMixer(int cell) {
                Drums.this.openVoiceDialog(cell);
            }

            @Override
            public void onVoiceToggle(int cell) {
                Drums.this.toggleCell(cell);
            }

            @Override
            public void onVoiceOptions(int cell) {
                if (cell == 0) {
                    Drums.this.showLeftOptions();
                } else if (cell == 3) {
                    Drums.this.showR3Options();
                } else {
                    Drums.this.openVoiceDialog(cell);
                }
            }

            @Override
            public void onStyle() {
                if (Drums.this.btnFile.isEnabled()) {
                    Drums.this.btnFile.performClick();
                }
            }

            @Override
            public void onRec() {
                DialogRec d = new DialogRec(Drums.this);
                d.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        Drums.this.updateRecUi();
                    }
                });
                d.show();
            }

            @Override
            public void onPart(int part) {
                Drums.this.togglePart(part);
            }
        });
        setupAudioPanel();
        updatePartsUi();
    }

    private void toggleCell(int cell) {
        boolean on = !cellOn(cell);
        SharedPreferences.Editor ed = PreferenceManager.getDefaultSharedPreferences(this).edit();
        if (cell == 0) {
            this.rightHand.setLeftEnabled(on);
            ed.putBoolean(PREF_LEFT_ON, on);
            if (on) {
                Toast.makeText(this, "LEFT activo: las teclas por debajo de " + noteName(this.rightHand.getLeftSplit())
                        + " suenan con la voz Left. Mantén pulsado \"Left\" para cambiar el punto de división o activar Left Hold.", Toast.LENGTH_LONG).show();
            }
        } else {
            this.rightHand.setVoiceEnabled(cell, on);
            ed.putBoolean(cell == 1 ? PREF_VOICE1 : cell == 2 ? PREF_VOICE2 : PREF_VOICE3, on);
        }
        ed.apply();
        updateVoiceUi();
    }

    private static final String[] NOTE_NAMES = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};

    /** Nombre de la nota como en las teclas del piano de la app (C4 = nota 60). */
    private static String noteName(int note) {
        return NOTE_NAMES[((note % 12) + 12) % 12] + (note / 12 - 1);
    }

    /** Toca una voz: abre el selector con los banners (categorias). */
    private void openVoicePicker(final int cell) {
        final int chan = cellChan(cell);
        final DialogProgram d = new DialogProgram(this, this.synth);
        final String[] kitNames = this.synth.drumKitNames(this.drums);
        d.setDrumKits(kitNames);
        d.setOnClickListener(new DialogProgram.OnClickListener() {
            @Override
            public boolean onClick(int id) {
                if (Drums.this.synth.getBank(chan) == Synth.DRUMS_BANK) {
                    Drums.this.synth.setBank(chan, 0);
                }
                Drums.this.synth.setPreset(chan, id);
                Drums.this.afterVoicePick(cell);
                d.dismiss();
                return true;
            }
        });
        d.setOnDrumListener(new DialogProgram.OnDrumListener() {
            @Override
            public void onDrumKit(int pos, String name) {
                Drums.this.synth.setBank(chan, Synth.DRUMS_BANK);
                Drums.this.synth.setDrumKit(chan, Drums.this.synth.drumKitPreset(pos, 8));
                Drums.this.afterVoicePick(cell);
                d.dismiss();
            }
        });
        d.show();
        if (this.synth.getBank(chan) == Synth.DRUMS_BANK) {
            String label = this.synth.drumLabel(this.synth.getPreset(chan), this.drums);
            int kp = -1;
            for (int i = 0; i < kitNames.length; i++) {
                if (kitNames[i].equals(label)) {
                    kp = i;
                }
            }
            d.setDrumSelected(kp);
        } else {
            d.setSelected(this.synth.getPreset(chan));
        }
    }

    private void afterVoicePick(int cell) {
        if (!cellOn(cell)) {
            toggleCell(cell); // elegir una voz enciende esa parte
        }
        saveSession();
        updateVoiceUi();
        updateKeyboardUi();
    }

    private void openVoiceDialog(final int cell) {
        int chan = cellChan(cell);
        DialogPreset d = this.voiceDialogs[cell];
        if (d == null) {
            d = new DialogPreset(this, this.synth);
            d.setAbsoluteVolume(true);
            d.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialog) {
                    Drums.this.saveSession();
                    Drums.this.updateVoiceUi();
                    Drums.this.updateKeyboardUi();
                }
            });
            this.voiceDialogs[cell] = d;
        }
        d.setChannel(chan);
        d.show();
    }

    // ---- LEFT: punto de division, Left Hold ----
    private void showLeftOptions() {
        final boolean hold = this.rightHand.isLeftHold();
        final String[] items = {
                "Punto de división: " + noteName(this.rightHand.getLeftSplit()) + "  (tocar una tecla del piano)",
                "Left Hold: " + (hold ? "ACTIVADO  (tocar para apagar)" : "apagado  (tocar para activar)"),
                "Punto de división de fábrica (" + noteName(RightHand.DEFAULT_SPLIT) + ", el F#2 de los Yamaha)",
                "Elegir la voz Left...",
                "Volumen / reverb de la voz Left..."};
        new AlertDialog.Builder(this).setTitle("LEFT").setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    Drums.this.splitLearn = 1;
                    Toast.makeText(Drums.this, "Toca en el piano la tecla donde empieza la mano derecha (las de abajo serán Left).", Toast.LENGTH_LONG).show();
                } else if (which == 1) {
                    Drums.this.rightHand.setLeftHold(!hold);
                    PreferenceManager.getDefaultSharedPreferences(Drums.this).edit().putBoolean(PREF_LEFT_HOLD, !hold).apply();
                    Toast.makeText(Drums.this, hold ? "Left Hold apagado" : "Left Hold activado: la voz Left sigue sonando hasta el siguiente acorde o hasta parar el ritmo", Toast.LENGTH_LONG).show();
                    Drums.this.updateVoiceUi();
                } else if (which == 2) {
                    Drums.this.rightHand.setLeftSplit(RightHand.DEFAULT_SPLIT);
                    PreferenceManager.getDefaultSharedPreferences(Drums.this).edit().putInt(PREF_LEFT_SPLIT, RightHand.DEFAULT_SPLIT).apply();
                    Drums.this.updatePianoSplit();
                } else if (which == 3) {
                    Drums.this.openVoicePicker(0);
                } else {
                    Drums.this.openVoiceDialog(0);
                }
            }
        }).show();
    }

    private void showR3Options() {
        final boolean has = this.rightHand.getR3Split() >= 0;
        final String[] items = {
                "Punto de división de Right 3" + (has ? ": " + noteName(this.rightHand.getR3Split()) : ": sin división") + "  (tocar una tecla)",
                "Quitar la división (Right 3 suena en todo el teclado derecho)",
                "Elegir la voz Right 3...",
                "Volumen / reverb de Right 3..."};
        new AlertDialog.Builder(this).setTitle("RIGHT 3").setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    Drums.this.splitLearn = 2;
                    Toast.makeText(Drums.this, "Toca en el piano la tecla desde la que sonará solo Right 3 (más arriba).", Toast.LENGTH_LONG).show();
                } else if (which == 1) {
                    Drums.this.rightHand.setR3Split(-1);
                    PreferenceManager.getDefaultSharedPreferences(Drums.this).edit().putInt(PREF_R3_SPLIT, -1).apply();
                    Drums.this.updatePianoSplit();
                } else if (which == 2) {
                    Drums.this.openVoicePicker(3);
                } else {
                    Drums.this.openVoiceDialog(3);
                }
            }
        }).show();
    }

    private void applyLearnedSplit(int note) {
        int mode = this.splitLearn;
        this.splitLearn = 0;
        SharedPreferences.Editor ed = PreferenceManager.getDefaultSharedPreferences(this).edit();
        if (mode == 1) {
            this.rightHand.setLeftSplit(note);
            ed.putInt(PREF_LEFT_SPLIT, note);
            if (!this.rightHand.isLeftEnabled()) {
                this.rightHand.setLeftEnabled(true);
                ed.putBoolean(PREF_LEFT_ON, true);
            }
        } else {
            this.rightHand.setR3Split(note);
            ed.putInt(PREF_R3_SPLIT, note);
            if (!this.rightHand.isVoiceEnabled(3)) {
                this.rightHand.setVoiceEnabled(3, true);
                ed.putBoolean(PREF_VOICE3, true);
            }
        }
        ed.apply();
        final String msg = (mode == 1 ? "Left: las teclas por debajo de " : "Right 3: solo suena desde ") + noteName(note);
        this.handler.post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(Drums.this, msg, Toast.LENGTH_SHORT).show();
                Drums.this.updateVoiceUi();
            }
        });
    }

    private void updatePianoSplit() {
        if (this.piano == null) {
            return;
        }
        int l = this.rightHand.isLeftEnabled() ? this.rightHand.getLeftSplit() : -1;
        int r = (this.rightHand.isVoiceEnabled(3) && this.rightHand.getR3Split() >= 0) ? this.rightHand.getR3Split() : -1;
        this.piano.setSplitMarks(l, r);
    }

    // ---- LEFT con los acordes del ritmo (ACMP): el acorde tambien suena con la voz Left ----
    private int[] leftChordNotes = null;

    private void leftChordDown(Button b) {
        Object tag = b.getTag();
        leftChordDown(tag instanceof Chords.Chord ? (Chords.Chord) tag : null);
    }

    private void leftChordDown(Chords.Chord c) {
        if (!this.rightHand.isLeftEnabled() || c == null) {
            return;
        }
        int[] iv = STOP_FAMILIES[Math.max(0, Math.min(3, c.id / 12))];
        if (c.type >= 0 && c.chords != null) {
            iv = new int[Math.min(5, c.chords.length)];
            for (int q = 0; q < iv.length; q++) {
                iv[q] = c.chords[q];
            }
        }
        int base = 52 + ((c.root - 4 + 12) % 12);
        this.rightHand.recycleLeftHold();
        this.leftChordNotes = new int[iv.length + 1];
        for (int i = 0; i < iv.length; i++) {
            this.leftChordNotes[i] = base + iv[i];
        }
        this.leftChordNotes[iv.length] = base + 12;
        for (int n : this.leftChordNotes) {
            this.synth.keyOn(RightHand.LEFT_CHAN, n, 80);
        }
    }

    private void leftChordRelease() {
        if (this.leftChordNotes != null) {
            for (int n : this.leftChordNotes) {
                this.synth.keyOff(RightHand.LEFT_CHAN, n);
            }
            this.leftChordNotes = null;
        }
    }

    // =====================================================================
    //  Partes del ritmo: azul = suena, rojo = silenciada
    // =====================================================================
    /** Canales del ritmo (0-based): 8 ritmo 1, 9 ritmo 2, 10 bajo, 11-12 acordes, 13 pad, 14-15 frases. */
    private static final int[][] PART_CHANS = {{8}, {9}, {10}, {11, 12}, {13}, {14, 15}};

    private boolean partMuted(int part) {
        return this.synth.isMute(PART_CHANS[part][0]);
    }

    private void togglePart(int part) {
        boolean mute = !partMuted(part);
        for (int ch : PART_CHANS[part]) {
            this.synth.setMute(ch, mute);
            if (mute) {
                this.synth.keysOff(ch); // se calla ya, tambien lo que estaba sonando
            }
        }
        updatePartsUi();
    }

    /** Al cambiar de ritmo todas las partes vuelven a sonar (como en un Yamaha). */
    private void resetParts() {
        for (int ch = 8; ch < 16; ch++) {
            this.synth.setMute(ch, false);
        }
        updatePartsUi();
    }

    private void updatePartsUi() {
        if (this.mold == null) {
            return;
        }
        for (int i = 0; i < 6; i++) {
            this.mold.setPartOn(i, !partMuted(i));
        }
    }

    // =====================================================================
    //  Recordings (cuadro gris) y panel AUDIO
    // =====================================================================
    private AudioPanelView audioPanel;

    private final RecPlayer.Listener recListener = new RecPlayer.Listener() {
        @Override
        public void onChanged() {
            Drums.this.handler.post(new Runnable() {
                @Override
                public void run() {
                    if (!Drums.this.destroyed) {
                        Drums.this.updateRecUi();
                    }
                }
            });
        }
    };

    private final Runnable recTick = new Runnable() {
        @Override
        public void run() {
            if (Drums.this.destroyed) {
                return;
            }
            Drums.this.updateRecTime();
            if (RecPlayer.get(Drums.this).isPlaying()) {
                Drums.this.handler.postDelayed(this, 400L);
            }
        }
    };

    private void setupAudioPanel() {
        FrameLayout box = (FrameLayout) findViewById(R.id.drums_audio_box);
        this.audioPanel = new AudioPanelView(this);
        box.addView(this.audioPanel, new FrameLayout.LayoutParams(-1, -1));
        this.audioPanel.setListener(new AudioPanelView.Listener() {
            @Override
            public void onPlayPause() {
                if (!RecPlayer.get(Drums.this).toggle()) {
                    Toast.makeText(Drums.this, "Todavía no hay grabaciones", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onPrevious() {
                if (!RecPlayer.get(Drums.this).previous()) {
                    Toast.makeText(Drums.this, "Todavía no hay grabaciones", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNext() {
                if (!RecPlayer.get(Drums.this).next()) {
                    Toast.makeText(Drums.this, "Todavía no hay grabaciones", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onVolumeDown() {
                RecPlayer.get(Drums.this).volumeDown();
            }

            @Override
            public void onVolumeUp() {
                RecPlayer.get(Drums.this).volumeUp();
            }
        });
    }

    private void updateRecUi() {
        RecPlayer rp = RecPlayer.get(this);
        File cur = rp.getCurrent();
        if (this.mold != null) {
            this.mold.setRec(cur != null ? RecPlayer.baseName(cur) : null, rp.countInFolder());
        }
        updateRecTime();
        if (rp.isPlaying()) {
            this.handler.removeCallbacks(this.recTick);
            this.handler.postDelayed(this.recTick, 400L);
        }
    }

    private void updateRecTime() {
        if (this.audioPanel == null) {
            return;
        }
        RecPlayer rp = RecPlayer.get(this);
        int dur = rp.getDuration();
        String t = RecPlayer.fmtTime(rp.getPosition()) + (dur > 0 ? " / " + RecPlayer.fmtTime(dur) : "");
        this.audioPanel.setState(rp.isPlaying(), t, rp.getLevel(), RecPlayer.VOL_MAX);
    }

    /** Panel naranja del ritmo: compas, tempo y seccion. */
    private void updateStylePanel(int bpm) {
        if (this.mold == null) {
            return;
        }
        if (bpm < 0) {
            bpm = currentBpm();
        }
        String sec = this.curSec != null ? this.curSec : (this.armed != null ? this.armed : "");
        if (this.kbMode && this.chord != null && this.chord.name != null) {
            sec = sec + "  " + this.chord.name; // Keyboard Connected: nombre del acorde detectado en la pantallita
        }
        String meter = "4/4";
        try {
            if (this.styFile != null) {
                int num = this.styFile.getTimeSignature().getNumerator();
                int den = 1 << Math.max(0, Math.min(5, this.styFile.getTimeSignature().getDenominator()));
                meter = num + "/" + den;
            }
        } catch (RuntimeException ignored) {
            meter = "4/4";
        }
        this.mold.setStyleInfo(meter, String.valueOf(bpm), sec);
    }

    private void setupSliders() {
        this.seekTempo = (SeekBar) findViewById(R.id.drums_tempo);
        this.tempoValue = (TextView) findViewById(R.id.drums_tempo_value);
        this.seekStyleVol = (SeekBar) findViewById(R.id.drums_stylevol);
        this.styleVolValue = (TextView) findViewById(R.id.drums_stylevol_value);
        this.seekTempo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int bpm = progress + 40;
                Drums.this.tempoValue.setText(String.valueOf(bpm));
                if (fromUser && !Drums.this.updatingUi) {
                    Drums.this.synth.getMidiFile().getTempo().setMpqn(60000000 / bpm);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
        this.seekStyleVol.setProgress(100);
        this.styleVolValue.setText("100");
        this.seekStyleVol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                Drums.this.styleVolValue.setText(String.valueOf(progress));
                Drums.this.userGain = progress / 100.0f;
                Drums.this.applyStyleGain();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
    }

    // =====================================================================
    //  Teclado / voces
    // =====================================================================
    private void setupKeyboard() {
        this.piano.setPianoBoardListener(this.keyListener);
        this.piano.setVisibleWhiteKeys(14);
        this.piano.setScroll(60);
        updateKeyboardUi();
        applyKeysVisibility();
    }

    private void applySustain(boolean on) {
        this.sustainOn = on;
        int v = on ? 127 : 0;
        this.synth.setSustain(RightHand.VOICE1_CHAN, v);
        this.synth.setSustain(RightHand.VOICE2_CHAN, v);
        this.synth.setSustain(RightHand.VOICE3_CHAN, v);
        if (!on) {
            this.synth.keysOff(RightHand.VOICE1_CHAN);
            this.synth.keysOff(RightHand.VOICE2_CHAN);
            this.synth.keysOff(RightHand.VOICE3_CHAN);
        }
        updateKeyboardUi();
    }

    private void updateKeyboardUi() {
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
            this.padSustain.setLed(this.sustainOn ? KeyPad.LED_BLUE : KeyPad.LED_OFF);
        if (this.padSync != null) {
            this.padSync.setLed(this.syncStart ? KeyPad.LED_ORANGE : KeyPad.LED_BLUE);
        }
        if (this.padStart != null) {
            this.padStart.setLed(this.playing ? KeyPad.LED_ORANGE : KeyPad.LED_BLUE);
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

    private void updateVoiceUi() {
        if (this.mold == null) {
            return;
        }
        String[] labels = {"Left", "Right1", "Right2", "Right3"};
        for (int cell = 0; cell < 4; cell++) {
            int chan = cellChan(cell);
            boolean dr = this.synth.getBank(chan) == Synth.DRUMS_BANK;
            int pr = this.synth.getPreset(chan);
            int cat = dr ? Banners.DRUMKIT : Banners.ofProgram(pr);
            String label = (cell == 0 && this.rightHand.isLeftHold()) ? "Left HOLD" : labels[cell];
            this.mold.setVoice(cell, Banners.name(cat), voicePresetName(chan), Banners.res(cat), cellOn(cell), label);
        }
        updatePartsUi();
        updatePianoSplit();
    }

    private void chooseHarmony() {
        new AlertDialog.Builder(this)
                .setTitle("HARMONY / ARPEGGIO")
                .setItems(RightHand.TYPE_NAMES, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Drums.this.rightHand.setType(which);
                        Drums.this.rightHand.setEnabled(true);
                        Drums.this.applyHarmonyChord();
                        PreferenceManager.getDefaultSharedPreferences(Drums.this).edit().putInt(PREF_HARM_TYPE, which).apply();
                        Drums.this.updateToggleLeds();
                    }
                })
                .setNegativeButton("OFF", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Drums.this.rightHand.setEnabled(false);
                        Drums.this.updateToggleLeds();
                    }
                })
                .show();
    }

    private void applyHarmonyChord() {
        Chords.Chord c = this.chord;
        if (c == null) {
            c = this.gChords.getChord(Math.max(0, Math.min(11, this.tonalityIndex)));
        }
        this.rightHand.setChord(c);
    }

    // =====================================================================
    //  Modo "Keyboard Connected" (logica en KeyboardConnected / MidiKeyboard / ChordDetector)
    // =====================================================================
    private boolean kbMode = false;
    private KeyboardConnected kb;

    private final KeyboardConnected.Host kbHost = new KeyboardConnected.Host() {
        @Override
        public boolean acmpOn() {
            return Drums.this.acmpOn;
        }

        @Override
        public boolean playing() {
            return Drums.this.playing;
        }

        @Override
        public void chordDetected(Chords.Chord c) {
            if (Drums.this.destroyed) {
                return;
            }
            if (Drums.this.tonalityIndex != 0) {
                c = ChordShift.shift(Drums.this.gChords, c, Drums.this.tonalityIndex); // TRANSPOSE tambien mueve los acordes tocados
            }
            Drums.this.chord = c;
            Drums.this.handler.post(new Runnable() {
                @Override
                public void run() {
                    Drums.this.updateStylePanel(-1);
                }
            });
            if (Drums.this.syncStart && !Drums.this.playing) {
                Drums.this.handler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (Drums.this.syncStart && !Drums.this.playing && Drums.this.chord != null) {
                            Drums.this.play();
                        }
                    }
                });
            }
            if (Drums.this.engine != null) {
                Drums.this.engine.setChord(c);
            }
            Drums.this.applyHarmonyChord();
            Drums.this.stopChordDown(c, true);
        }

        @Override
        public int pianoShift() {
            return ChordShift.signed(Drums.this.tonalityIndex);
        }

        @Override
        public void chordKeysReleased() {
            Drums.this.stopChordRelease();
            Drums.this.leftChordRelease();
        }

        @Override
        public void sustain(boolean on) {
            if (Drums.this.sustainOn) {
                return; // el sustain de la pantalla ya esta fijo
            }
            int v = on ? 127 : 0;
            Drums.this.synth.setSustain(RightHand.VOICE1_CHAN, v);
            Drums.this.synth.setSustain(RightHand.VOICE2_CHAN, v);
            Drums.this.synth.setSustain(RightHand.VOICE3_CHAN, v);
        }

        @Override
        public void splitChanged() {
            Drums.this.updateVoiceUi();
        }
    };

    private void setKbMode(boolean on) {
        if (on == this.kbMode) {
            return;
        }
        this.kbMode = on;
        if (on) {
            if (this.piano != null) {
                this.piano.releaseAll();
            }
            this.rightHand.releaseAll();
            if (this.kb == null) {
                this.kb = new KeyboardConnected(this, this.handler, this.gChords, this.rightHand, this.synth, this.kbHost);
            }
            for (int i = 0; i < this.btnChords.length; i++) {
                this.btnChords[i].setSelected(false); // el acorde lo manda el teclado, no un pad
            }
            applyKeysVisibility();
            this.kb.enter();
        } else {
            if (this.kb != null) {
                this.kb.exit();
            }
            stopChordRelease();
            leftChordRelease();
            applyKeysVisibility();
        }
    }

    private void updateAutoIcon() {
        if (this.bAuto != null) {
            this.bAuto.getDrawable().setLevel(this.kbMode ? 2 : (this.auto ? 1 : 0));
        }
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
        View kbChords = findViewById(R.id.drums_layout_chords);
        if (kbChords != null) {
            kbChords.setVisibility((this.auto && this.kbMode) ? 8 : 0); // Keyboard Connected: sin pads de acordes
        }
        if (this.auto) {
            this.layoutTop.setVisibility(0);
            this.layoutKeys.setVisibility(this.kbMode ? 8 : 0); // Keyboard Connected: sin piano en pantalla
            this.layoutManual.setVisibility(8);
            this.divh.setVisibility(this.kbMode ? 8 : 0);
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

    // =====================================================================
    //  Sesion: voces, ritmo, acordes y ajustes se conservan al salir
    // =====================================================================
    private void saveSession() {
        if (this.destroyed || this.rightHand == null || this.synth == null) {
            return;
        }
        SharedPreferences.Editor ed = PreferenceManager.getDefaultSharedPreferences(this).edit();
        for (int cell = 0; cell < 4; cell++) {
            int chan = cellChan(cell);
            String k = PREF_VOICE_STATE + stateIdx(cell) + "_";
            File sf = null;
            try {
                sf = this.synth.getSFonts().get(this.synth.getSFont(chan));
            } catch (RuntimeException ignored) {
                sf = null;
            }
            ed.putString(k + "sf", sf != null ? sf.getName() : "");
            ed.putInt(k + "bank", this.synth.getBank(chan));
            ed.putInt(k + "preset", this.synth.getPreset(chan));
            ed.putInt(k + "vol", this.synth.getBaseVolume(chan));
            ed.putInt(k + "rev", this.synth.getReverb(chan));
            ed.putInt(k + "cho", this.synth.getChorus(chan));
            ed.putBoolean(k + "saved", true);
        }
        ed.putBoolean(PREF_VOICE1, this.rightHand.isVoiceEnabled(1));
        ed.putBoolean(PREF_VOICE2, this.rightHand.isVoiceEnabled(2));
        ed.putBoolean(PREF_VOICE3, this.rightHand.isVoiceEnabled(3));
        ed.putBoolean(PREF_LEFT_ON, this.rightHand.isLeftEnabled());
        ed.putBoolean(PREF_LEFT_HOLD, this.rightHand.isLeftHold());
        ed.putInt(PREF_LEFT_SPLIT, this.rightHand.getLeftSplit());
        ed.putInt(PREF_R3_SPLIT, this.rightHand.getR3Split());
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

    private void restoreSession(SharedPreferences pref) {
        // voces
        for (int cell = 0; cell < 4; cell++) {
            int chan = cellChan(cell);
            String k = PREF_VOICE_STATE + stateIdx(cell) + "_";
            if (!pref.getBoolean(k + "saved", false)) {
                continue;
            }
            try {
                int sfId = -1;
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
        // mano derecha
        applyLeftPrefs(pref);
        this.rightHand.setEnabled(pref.getBoolean(PREF_HARM_ON, false));
        // volumen del estilo
        int vol = Math.max(0, Math.min(200, pref.getInt(PREF_STYLE_VOL, 100)));
        this.seekStyleVol.setProgress(vol);
        // seccion elegida
        String savedArmed = pref.getString(PREF_ARMED, null);
        if (savedArmed != null && this.styFile != null && this.styFile.containsSection(savedArmed)
                && !savedArmed.startsWith("Ending")) {
            this.armed = savedArmed;
            this.lastMainUi = savedArmed.startsWith("Main") ? savedArmed : this.lastMainUi;
        }
        // acorde seleccionado
        int sel = pref.getInt(PREF_CHORD_SEL, -1);
        if (sel >= 0 && sel < this.btnChords.length && !this.btnChords[sel].isSelected()) {
            chordSelect(this.btnChords[sel]);
        }
    }

    // =====================================================================
    //  Acordes
    // =====================================================================
    private void setChordBtn(Button b, Chords.Chord c) {
        b.setText(c.name);
        b.setTag(c);
        b.setTextSize(2, c.name.length() > 5 ? 15.0f : 24.0f);
    }

    private void pickExtendedChord(final Button target) {
        final String[] roots = Chords.TONALITIES;
        new AlertDialog.Builder(this).setTitle("Tonica").setItems(roots, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int root) {
                final int r = root;
                new AlertDialog.Builder(Drums.this).setTitle("Tipo de acorde").setItems(Chords.CNAMES, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d2, int type) {
                        Drums.this.askBassThenApply(target, Drums.this.gChords.getChordTyped(r, type));
                    }
                }).show();
            }
        }).show();
    }

    /** Turno 1: el pad pasa a mostrar "c" (ya con el transporte actual); la base guarda c sin transporte. */
    private void applyPadChord(Button target, Chords.Chord c) {
        int idx = -1;
        for (int i = 0; i < this.btnChords.length; i++) {
            if (this.btnChords[i] == target) {
                idx = i;
            }
        }
        if (idx >= 0) {
            this.baseChords[idx] = ChordShift.shift(this.gChords, c, -this.tonalityIndex);
        }
        setChordBtn(target, c);
        saveChords();
        if (target.isSelected()) {
            this.chord = c;
            if (this.engine != null) {
                this.engine.setChord(c);
            }
            applyHarmonyChord();
        }
    }

    /** Campo opcional "Bajo" (C/E): se pregunta despues de elegir el acorde; "Sin bajo distinto" lo deja normal. */
    private void askBassThenApply(final Button target, final Chords.Chord c) {
        final String[] items = new String[13];
        items[0] = "Sin bajo distinto";
        for (int i = 0; i < 12; i++) {
            items[i + 1] = c.name + "/" + Chords.TONALITIES[i];
        }
        new AlertDialog.Builder(this).setTitle("Bajo (opcional)").setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int which) {
                Drums.this.applyPadChord(target, which == 0 ? c : ChordShift.withBass(Drums.this.gChords, c, which - 1));
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface d) {
                Drums.this.applyPadChord(target, c);
            }
        }).show();
    }

    private void showBasePads() {
        for (int i = 0; i < this.btnChords.length; i++) {
            setChordBtn(this.btnChords[i], ChordShift.shift(this.gChords, this.baseChords[i], this.tonalityIndex));
        }
        this.btnTonality.setText(this.gChords.getGChords18(this.tonalityIndex)[0].name);
    }

    private void saveChords() {
        StringBuilder sb = new StringBuilder();
        StringBuilder sbBase = new StringBuilder();
        for (int i = 0; i < this.btnChords.length; i++) {
            Chords.Chord c = (Chords.Chord) this.btnChords[i].getTag();
            if (c == null || this.baseChords[i] == null) {
                return;
            }
            if (i > 0) {
                sb.append(',');
                sbBase.append(',');
            }
            sb.append(Chords.encode(c));
            sbBase.append(Chords.encode(this.baseChords[i]));
        }
        PreferenceManager.getDefaultSharedPreferences(this).edit().putString(PREF_CHORDS, sb.toString()).putString(PREF_CHORDS_BASE, sbBase.toString()).putInt(PREF_TONALITY, this.tonalityIndex).apply();
    }

    private Chords.Chord[] parseChordList(String saved) {
        if (saved == null) {
            return null;
        }
        String[] parts = saved.split(",");
        if (parts.length != this.btnChords.length) {
            return null;
        }
        try {
            Chords.Chord[] out = new Chords.Chord[parts.length];
            for (int i = 0; i < parts.length; i++) {
                int code = Integer.parseInt(parts[i].trim());
                int bass = code >= 10000 ? code / 10000 - 1 : -1;
                int id = code % 10000;
                if (code < 0 || bass > 11 || (id < 100 && id > 47) || (id >= 100 && (id % 100 > 11 || id / 100 - 1 > 33))) {
                    return null;
                }
                out[i] = this.gChords.decode(code);
            }
            return out;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void restoreChords() {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(this);
        this.tonalityIndex = Math.max(0, Math.min(11, pref.getInt(PREF_TONALITY, 0)));
        Chords.Chord[] shown = parseChordList(pref.getString(PREF_CHORDS, null));
        Chords.Chord[] base = parseChordList(pref.getString(PREF_CHORDS_BASE, null));
        if (base != null && shown != null) {
            // la base solo vale si coincide con lo que se veia (un registro viejo trae solo los pads ya transpuestos)
            for (int i = 0; i < base.length; i++) {
                Chords.Chord t = ChordShift.shift(this.gChords, base[i], this.tonalityIndex);
                if (Chords.encode(t) != Chords.encode(shown[i])) {
                    base = null;
                    break;
                }
            }
        }
        if (base == null) {
            if (shown != null) {
                base = new Chords.Chord[shown.length];
                for (int i = 0; i < shown.length; i++) {
                    base[i] = ChordShift.shift(this.gChords, shown[i], -this.tonalityIndex);
                }
            } else {
                base = this.gChords.getGChords18(0);
            }
        }
        for (int i2 = 0; i2 < this.baseChords.length; i2++) {
            this.baseChords[i2] = base[i2];
        }
        showBasePads();
        applyHarmonyChord();
    }

    public void chordSelect(Button b) {
        pulse(b, 0.9f);
        if (this.syncStart && !this.playing) {
            this.handler.post(new Runnable() {
                @Override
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

    // =====================================================================
    //  Estilo (.STY)
    // =====================================================================
    public void loadStyFile(File f) {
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
                if (this.mold != null) {
                    this.mold.setStyle(f.getName(), Fx.seriesRes(Fx.seriesOf(f)));
                }
                ExtraTools.pushRecent(this, f);
                if (!extraFlag(ExtraTools.K_TEMPOLOCK, false)) {
                    this.synth.getMidiFile().getTempo().setMpqn(this.styFile.getTempo().getMpqn());
                }
                applyStyleSetup();
                resetParts();
                SoundStudio.adaptToStyle(this, this.synth, this.styFile);
                String firstMain = null;
                for (String key : sf.getSections().keySet()) {
                    if (key.startsWith("Main")) {
                        firstMain = key;
                        break;
                    }
                }
                this.armed = sf.containsSection("Main A") ? "Main A" : firstMain;
                this.preStart = null;
                this.handler.removeCallbacks(this.preBlink);
                this.curSec = null;
                this.nextSec = null;
                this.lastMainUi = this.armed;
                this.breakFlag = false;
                applyOts(this.armed);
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

    private OtsApplier otsApplier;

    /** One Touch Settings del .STY: al elegir Main A-D (y al cargar el estilo) cambia las voces Right 1-3 / Left. */
    private void applyOts(String main) {
        if (this.otsApplier == null || this.styFile == null || main == null || !extraFlag(OtsApplier.K_LINK, true)) {
            return;
        }
        this.otsApplier.apply(this.styFile.getOtsFor(main));
    }

    private void applyStyleSetup() {
        this.synth.setStyleMix(true);
        this.synth.clearOverrides(8, 15);
        this.synth.resetChannels(8, 15);
        this.synth.enableRhythmSub(true);
        // Las voces iniciales (cabecera + SInt) ya no se mandan tal cual: cada seccion las traduce con su tabla CASM
        // (pista fuente -> parte destino) y las voces propias de Yamaha a instrumentos GM (ver StySection.getSetupEvents).
        this.baseApplied = new ArrayList<EventChannel>();
        StySection ref = null;
        if (this.styFile.containsSection("Main A")) {
            ref = this.styFile.getSection("Main A");
        } else {
            for (String key : this.styFile.getSections().keySet()) {
                if (key.startsWith("Main")) {
                    ref = this.styFile.getSection(key);
                    break;
                }
            }
        }
        if (ref != null) {
            for (EventChannel e : ref.getSetupEvents()) {
                this.synth.execEvent(e);
            }
        }
    }

    private void buildEngine() {
        if (this.engine != null) {
            this.engine.stop();
        }
        this.engine = new StyleEngine(this.styFile, new StyleEngine.Sink() {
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
        }, new StyleEngine.Host() {
            @Override // net.duceng.xmidi.util.StyleEngine.Host
            public int mpqn() {
                return Drums.this.synth.getMidiFile().getTempo().getMpqn();
            }
        }, new ThreadFactory() {
            @Override // java.util.concurrent.ThreadFactory
            public Thread newThread(final Runnable r) {
                return new Thread(new Runnable() {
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
        this.engine.setListener(new StyleEngine.Listener() {
            @Override // net.duceng.xmidi.util.StyleEngine.Listener
            public void onBeat(final int beat) {
                if (Drums.this.destroyed) {
                    return;
                }
                Drums.this.handler.post(new Runnable() {
                    @Override
                    public void run() {
                        Drums.this.onBeatUi(beat);
                    }
                });
            }

            @Override // net.duceng.xmidi.util.StyleEngine.Listener
            public void onNext(final String dest) {
                Drums.this.handler.post(new Runnable() {
                    @Override
                    public void run() {
                        Drums.this.nextSec = dest;
                        Drums.this.refreshLeds();
                    }
                });
            }

            @Override // net.duceng.xmidi.util.StyleEngine.Listener
            public void onSection(final String name) {
                Drums.this.handler.post(new Runnable() {
                    @Override
                    public void run() {
                        Drums.this.onSectionUi(name);
                    }
                });
            }

            @Override // net.duceng.xmidi.util.StyleEngine.Listener
            public void onStopped() {
                Drums.this.playing = false;
                Drums.this.handler.post(new Runnable() {
                    @Override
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

    // =====================================================================
    //  LEDs sincronizados con el compás
    // =====================================================================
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

    /** Main que seguirá a una intro cuando el usuario no eligió otro. */
    private String mainAfterIntro(String intro) {
        String m = "Main " + intro.charAt(intro.length() - 1);
        if (this.styFile != null && this.styFile.containsSection(m)) {
            return m;
        }
        if (this.styFile != null && this.styFile.containsSection("Main A")) {
            return "Main A";
        }
        return this.lastMainUi;
    }

    private void refreshLeds() {
        updateStylePanel(-1);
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
            if (!available) {
                continue;
            }
            int led;
            if (name.equals(blink)) {
                led = this.blinkOn ? KeyPad.LED_ORANGE : KeyPad.LED_OFF;
            } else if (name.equals(steady)) {
                led = KeyPad.LED_ORANGE;
            } else {
                led = KeyPad.LED_BLUE;
            }
            pad.setLed(led);
        }
    }

    private void updateToggleLeds() {
        if (this.padAutoFill == null) {
            return;
        }
        this.padAutoFill.setLed(this.autoFill ? KeyPad.LED_BLUE : KeyPad.LED_OFF);
        if (!this.fading) {
            this.padFade.setLed(this.fadeArmed ? KeyPad.LED_BLUE : KeyPad.LED_OFF);
        }
        this.padSustain.setLed(this.sustainOn ? KeyPad.LED_BLUE : KeyPad.LED_OFF);
        this.padHarmony.setLed(this.rightHand.isEnabled() ? KeyPad.LED_BLUE : KeyPad.LED_OFF);
    }

    /** Cada pulso: LED naranja encendido (medio pulso) y la batería alterna naranja / azul. */
    private void onBeatUi(int beat) {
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
        if (beat == 0 && extraFlag(ExtraTools.K_FLASH, false)) {
            final View root = findViewById(R.id.drums_layout);
            if (root != null) {
                root.setAlpha(0.8f);
                root.animate().alpha(1.0f).setDuration(220).start();
            }
        }
        this.drumIcon.setColorFilter((beat % 2 == 0) ? COLOR_ORANGE : COLOR_BLUE, PorterDuff.Mode.SRC_IN);
        int glow = (beat % 2 == 0) ? 0xffe9ebed : 0xff5eead4;
        if (this.mold != null) {
            this.mold.pulseBadge();
            this.mold.setGlow(glow);
        }
        if (this.padStart != null) {
            this.padStart.setLed(KeyPad.LED_ORANGE);
        }
        refreshLeds();
        int half = 200;
        if (this.engine != null) {
            half = Math.max(60, this.engine.beatMillis() / 2);
        }
        this.handler.removeCallbacks(this.blinkOff);
        this.handler.postDelayed(this.blinkOff, half);
    }

    private void onSectionUi(String name) {
        this.curSec = name;
        if (isMainName(name)) {
            this.lastMainUi = name;
            this.armed = name;
            this.breakFlag = false;
        }
        refreshLeds();
    }

    private void resetPlaybackUi() {
        if (this.progressBar != null) {
            this.progressBar.animate().cancel();
            this.progressBar.setScaleX(0.0f);
        }
        this.curSec = null;
        this.nextSec = null;
        this.breakFlag = false;
        this.blinkOn = false;
        this.handler.removeCallbacks(this.blinkOff);
        this.drumIcon.setColorFilter(COLOR_GOLD, PorterDuff.Mode.SRC_IN);
        if (this.mold != null) {
            this.mold.setGlow(0xffffffff);
        }
        if (this.padStart != null) {
            this.padStart.setLed(KeyPad.LED_BLUE);
        }
        refreshLeds();
    }

    // =====================================================================
    //  Botones de sección (INTRO / MAIN / BREAK / ENDING)
    // =====================================================================
    private void onSectionPad(String name) {
        if (this.destroyed || this.styFile == null || !this.styFile.containsSection(name)) {
            return;
        }
        this.sectionTouched = true;
        if (name.startsWith("Main")) {
            applyOts(name);
        }
        if (this.engine != null && this.engine.isRunning()) {
            this.engine.requestSection(name);
            return;
        }
        // Parado: pre-armar la seccion con la que empezara el ritmo (parpadea; pulsar otra vez = cancelar)
        String main = armedMain();
        if (name.startsWith("Main")) {
            if (name.equals(main)) {
                if (this.engine != null && this.engine.fillSectionFor(main) == null) {
                    return;
                }
                this.preStart = "FILL".equals(this.preStart) ? null : "FILL";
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

    /** MAIN elegido (el que sonara tras la intro / remate). */
    private String armedMain() {
        if (this.armed != null && this.armed.startsWith("Main")) {
            return this.armed;
        }
        if (this.lastMainUi != null) {
            return this.lastMainUi;
        }
        return this.styFile != null && this.styFile.containsSection("Main A") ? "Main A" : this.armed;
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

    private void onBreakPad() {
        if (this.destroyed || this.engine == null || !this.engine.hasBreak()) {
            return;
        }
        if (!this.engine.isRunning()) {
            this.sectionTouched = true;
            this.preStart = BREAK.equals(this.preStart) ? null : BREAK;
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

    // =====================================================================
    //  FADE IN / OUT
    // =====================================================================
    private void applyStyleGain() {
        this.synth.setStyleGain(this.userGain * this.fadeGain * this.switchGain);
    }

    private void onFadePad() {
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
        this.fadeIn = in;
        this.fading = true;
        this.fadeStart = SystemClock.uptimeMillis();
        this.fadeDur = this.engine != null ? (in ? Math.max(1500, this.engine.barMillis() * 2) : Math.max(7000, this.engine.barMillis() * 4)) : (in ? 3000 : 7000);
        this.fadeGain = in ? 0.0f : 1.0f;
        applyStyleGain();
        this.handler.removeCallbacks(this.fadeTick);
        this.handler.post(this.fadeTick);
    }

    private void finishFade() {
        this.fading = false;
        this.fadeArmed = false;
        if (!this.fadeIn) {
            stop();
            // devolvemos el volumen cuando ya no suena nada
            this.handler.postDelayed(new Runnable() {
                @Override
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

    // =====================================================================
    //  Tempo / metrónomo
    // =====================================================================
    private void syncTempoUi() {
        if (this.seekTempo == null) {
            return;
        }
        int mpqn = this.synth.getMidiFile().getTempo().getMpqn();
        if (mpqn <= 0) {
            mpqn = 500000;
        }
        int bpm = Math.max(40, Math.min(240, Math.round(60000000.0f / mpqn)));
        this.updatingUi = true;
        this.seekTempo.setProgress(bpm - 40);
        this.tempoValue.setText(String.valueOf(bpm));
        pulse(this.tempoValue, 1.25f);
        updateTempoQuick(bpm);
        updateStylePanel(bpm);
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

    // =====================================================================
    //  Acciones de la barra superior
    // =====================================================================
    @Override // net.duceng.xmidi.BaseApp, net.duceng.xmidi.Base
    protected void onActionClick(View view) {
        switch (view.getId()) {
            case R.id.act_beat /* metrónomo */:
                if (this.engine != null && this.engine.isRunning()) {
                    this.metroOn = !this.metroOn;
                    applyMetronome();
                    updateBeatIcon();
                    return;
                }
                break;
            case R.id.act_play /* play del archivo MIDI */:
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
            case R.id.drums_auto /* M / A */:
                // Auto -> Manual (pads) -> Keyboard Connected -> Auto
                if (this.kbMode) {
                    setKbMode(false);
                } else if (this.auto) {
                    this.auto = false;
                    applyKeysVisibility();
                } else {
                    this.auto = true;
                    setKbMode(true);
                }
                updateAutoIcon();
                return;
            case R.id.drums_keyboard:
                if (this.keyboardPreset == null) {
                    this.keyboardPreset = new DialogPreset(this, this.synth);
                    this.keyboardPreset.setAbsoluteVolume(true);
                    this.keyboardPreset.setOnDismissListener(new DialogInterface.OnDismissListener() {
                        @Override
                        public void onDismiss(DialogInterface dialog) {
                            Drums.this.updateKeyboardUi();
                            Drums.this.updateVoiceUi();
                        }
                    });
                }
                this.keyboardPreset.setChannel(0);
                this.keyboardPreset.show();
                return;
            case R.id.drums_lock:
                this.piano.setLocked(!this.piano.isLocked());
                this.bLock.getDrawable().setLevel(this.piano.isLocked() ? 1 : 0);
                return;
            case R.id.drums_sustain:
                applySustain(!this.sustainOn);
                return;
            case R.id.drums_extra:
                openExtras();
                return;
            case R.id.title:
                if (this.channDialog == null) {
                    this.channDialog = new DialogChannel(this, this.synth);
                    this.channDialog.setOnSelectListener(new DialogChannel.OnSelectListener() {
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

    // =====================================================================
    //  Reproducción del estilo
    // =====================================================================
    // =====================================================================
    //  Extras (panel ★)
    // =====================================================================
    // ----- Acorde "stop chord": Bajo + Cuerdas con ACMP encendido y el ritmo parado -----
    private static final int STOP_BASS_CHAN = 2;
    private static final int STOP_STR_CHAN = 3;
    private static final int[][] STOP_FAMILIES = {{0, 4, 7}, {0, 3, 7}, {0, 4, 7, 10}, {0, 3, 7, 10}};
    private boolean stopVoicesReady = false;
    private int stopBassNote = -1;
    private int[] stopStrNotes = null;

    private void prepareStopVoices() {
        if (this.stopVoicesReady) {
            return;
        }
        try {
            this.synth.setBank(STOP_BASS_CHAN, 0);
            this.synth.setPreset(STOP_BASS_CHAN, 33);
            this.synth.setKeyVolume(STOP_BASS_CHAN, 115);
            this.synth.setReverb(STOP_BASS_CHAN, 45);
            // la voz de las cuerdas del stop chord es la voz LEFT (canal 3): se prepara en prepareKeyVoices()
            this.stopVoicesReady = true;
        } catch (RuntimeException ignored) {
        }
    }

    /** Suena el acorde pulsado: nota grave en el Bajo y el acorde completo en Cuerdas. */
    private void stopChordDown(Button b) {
        Object tag = b.getTag();
        stopChordDown(tag instanceof Chords.Chord ? (Chords.Chord) tag : null, false);
    }

    /** physical = el acorde viene de un teclado MIDI: ahi las teclas de la izquierda ya suenan con Left. */
    private void stopChordDown(Chords.Chord c, boolean physical) {
        stopChordRelease();
        leftChordRelease();
        if (!this.acmpOn || this.destroyed) {
            return;
        }
        if (this.playing || this.syncStart) {
            if (!physical) {
                leftChordDown(c); // LEFT encendido: el acorde tambien suena con la voz Left (como en un Yamaha con ACMP)
            }
            return;
        }
        this.rightHand.recycleLeftHold();
        if (c == null) {
            return;
        }
        int[] iv = STOP_FAMILIES[Math.max(0, Math.min(3, c.id / 12))];
        if (c.type >= 0 && c.chords != null) {
            iv = new int[Math.min(5, c.chords.length)];
            for (int q = 0; q < iv.length; q++) {
                iv[q] = c.chords[q];
            }
        }
        int root = c.root;
        prepareStopVoices();
        this.stopBassNote = 36 + (c.bass >= 0 ? c.bass : root);
        this.synth.keyOn(STOP_BASS_CHAN, this.stopBassNote, 105);
        if (physical && this.rightHand.isLeftEnabled()) {
            return; // las cuerdas del stop chord usan el canal Left, que ya suena con las teclas tocadas
        }
        int base = 52 + ((root - 4 + 12) % 12);
        this.stopStrNotes = new int[iv.length + 1];
        for (int i = 0; i < iv.length; i++) {
            this.stopStrNotes[i] = base + iv[i];
        }
        this.stopStrNotes[iv.length] = base + 12;
        for (int n : this.stopStrNotes) {
            this.synth.keyOn(STOP_STR_CHAN, n, 85);
        }
    }

    private void stopChordRelease() {
        if (this.stopBassNote >= 0) {
            this.synth.keyOff(STOP_BASS_CHAN, this.stopBassNote);
            this.stopBassNote = -1;
        }
        if (this.stopStrNotes != null) {
            for (int n : this.stopStrNotes) {
                this.synth.keyOff(STOP_STR_CHAN, n);
            }
            this.stopStrNotes = null;
        }
    }

    private int autoVarBars = 0;
    private int autoVarCount = 0;

    private String nextMainName(boolean random) {
        ArrayList<String> mains = new ArrayList<>();
        for (char c = 'A'; c <= 'D'; c++) {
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
            String pick;
            do {
                pick = mains.get((int) (Math.random() * mains.size()));
            } while (pick.equals(cur));
            return pick;
        }
        return mains.get((idx + 1) % mains.size());
    }

    private void randomMain() {
        String n = nextMainName(true);
        if (n != null) {
            onSectionPad(n);
        }
    }

    private void pulse(View v, float from) {
        if (v == null || !extraFlag(ExtraTools.K_ANIM, true)) {
            return;
        }
        v.animate().cancel();
        v.setScaleX(from);
        v.setScaleY(from);
        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(260).start();
    }

    private int countState = 0; // 0 normal, 1 contando, 2 listo para arrancar
    private final Runnable[] countTasks = new Runnable[6];

    private boolean extraFlag(String key, boolean def) {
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

    /** Cambia de estilo; si el ritmo esta sonando lo reinicia con el nuevo estilo en el mismo MAIN. */
    private volatile float switchGain = 1.0f;

    /** Rampa de volumen del estilo (cambio de ritmo sin cortes secos): de 'from' a 'to' en pasos. */
    private void rampSwitchGain(final float from, final float to, final int steps, final int ms, final Runnable done) {
        for (int i = 1; i <= steps; i++) {
            final float g = from + (to - from) * (i / (float) steps);
            final boolean last = i == steps;
            this.handler.postDelayed(new Runnable() {
                @Override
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
            }, (long) i * ms);
        }
    }

    private void switchStyleLive(final File f, final boolean clearChord) {
        final boolean was = this.playing && this.engine != null && this.engine.isRunning();
        final String main = this.lastMainUi != null ? this.lastMainUi : (this.armed != null && this.armed.startsWith("Main") ? this.armed : "Main A");
        if (was) {
            // primero se baja el volumen (~130 ms) para que los instrumentos no se corten en seco; luego se cambia el estilo
            rampSwitchGain(1.0f, 0.0f, 5, 26, new Runnable() {
                @Override
                public void run() {
                    Drums.this.doSwitchStyle(f, clearChord, true, main);
                }
            });
        } else {
            doSwitchStyle(f, clearChord, false, main);
        }
    }

    private void doSwitchStyle(File f, boolean clearChord, boolean was, String main) {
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
            this.armed = this.styFile.containsSection(main) ? main : (this.styFile.containsSection("Main A") ? "Main A" : this.armed);
            this.preStart = null;
            this.handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!Drums.this.destroyed && !Drums.this.playing) {
                        Drums.this.play();
                    }
                    Drums.this.rampSwitchGain(0.0f, 1.0f, 8, 35, null); // el estilo nuevo entra suave
                }
            }, 200);
        } else {
            this.switchGain = 1.0f;
            applyStyleGain();
        }
    }

    private void startCountIn() {
        this.countState = 1;
        int mpqn = this.synth.getMidiFile().getTempo().getMpqn();
        final int ms = Math.max(150, (mpqn > 0 ? mpqn : 500000) / 1000);
        for (int i = 0; i < 4; i++) {
            final int note = (i == 0) ? this.synth.getBeatNote1() : this.synth.getBeatNote2();
            this.countTasks[i] = new Runnable() {
                @Override
                public void run() {
                    Drums.this.synth.keyOn(9, note, Math.max(60, Drums.this.synth.getBeatVelocity()));
                    Drums.this.handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Drums.this.synth.keyOff(9, note);
                        }
                    }, 80);
                }
            };
            this.handler.postDelayed(this.countTasks[i], (long) i * ms);
        }
        this.countTasks[4] = new Runnable() {
            @Override
            public void run() {
                if (Drums.this.destroyed || Drums.this.countState != 1) {
                    return;
                }
                Drums.this.countState = 2;
                Drums.this.play();
            }
        };
        this.handler.postDelayed(this.countTasks[4], 4L * ms);
    }

    private void applyTonality(int id) {
        id = ((id % 12) + 12) % 12;
        this.tonalityIndex = id;
        showBasePads(); // los pads conservan tipo y bajo; solo cambia la raiz (la base no se toca)
        saveChords();
        for (int i = 0; i < this.btnChords.length; i++) {
            if (this.btnChords[i].isSelected()) {
                this.chord = (Chords.Chord) this.btnChords[i].getTag();
                if (this.engine != null) {
                    this.engine.setChord(this.chord);
                }
            }
        }
        applyHarmonyChord();
    }

    private void applyScreenPrefs() {
        try {
            if (extraFlag(ExtraTools.K_KEEPON, false)) {
                getWindow().addFlags(128);
            } else {
                getWindow().clearFlags(128);
            }
            int br = PreferenceManager.getDefaultSharedPreferences(this).getInt(ExtraTools.K_BRIGHT, 0);
            android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = br <= 0 ? -1.0f : Math.max(0.05f, br / 100.0f);
            getWindow().setAttributes(lp);
        } catch (RuntimeException ignored) {
        }
    }

    private void setBpmExtra(int bpm) {
        bpm = Math.max(40, Math.min(240, bpm));
        this.synth.getMidiFile().getTempo().setMpqn(60000000 / bpm);
        syncTempoUi();
    }

    // =====================================================================
    //  Barra rapida estilo Yamaha
    // =====================================================================
    private LinearLayout quickBar;
    private View progressBar;
    private boolean syncStart = false;
    private boolean acmpOn = true;
    private Button btnAcmp;
    private ExtraTools regTools;
    private final ArrayList<Long> quickTaps = new ArrayList<>();

    private int currentBpm() {
        int m = this.synth.getMidiFile().getTempo().getMpqn();
        return Math.round(60000000.0f / (m > 0 ? m : 500000));
    }

    private Button quickButton(String text, int iconRes, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(9);
        b.setIncludeFontPadding(false);
        b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        b.setTextColor(0xffe3e5e8);
        b.setBackgroundResource(R.drawable.bg_qbtn);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(2, dpTopx(7), 2, 1);
        b.setSingleLine(false);
        b.setMaxLines(2);
        b.setGravity(android.view.Gravity.CENTER);
        if (iconRes != 0) {
            android.graphics.drawable.Drawable ic = getResources().getDrawable(iconRes).mutate();
            ic.setBounds(0, 0, dpTopx(13), dpTopx(13));
            b.setCompoundDrawables(null, ic, null, null);
            b.setCompoundDrawablePadding(dpTopx(1));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1.0f);
        lp.setMargins(3, 4, 3, 4);
        b.setLayoutParams(lp);
        b.setOnClickListener(l);
        return b;
    }

    private TempoKnob tempoKnob;
    private TextView quickTempoText;
    private android.widget.ProgressBar quickTempoBar;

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
        net.duceng.xsynth.FxEngine.load(this);
        // TAP
        this.quickBar.addView(quickButton("TAP", R.drawable.ic_q_tap, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long now = System.currentTimeMillis();
                if (!Drums.this.quickTaps.isEmpty() && now - Drums.this.quickTaps.get(Drums.this.quickTaps.size() - 1) > 2000) {
                    Drums.this.quickTaps.clear();
                }
                Drums.this.quickTaps.add(now);
                while (Drums.this.quickTaps.size() > 5) {
                    Drums.this.quickTaps.remove(0);
                }
                if (Drums.this.quickTaps.size() >= 2) {
                    long span = Drums.this.quickTaps.get(Drums.this.quickTaps.size() - 1) - Drums.this.quickTaps.get(0);
                    double avg = span / (double) (Drums.this.quickTaps.size() - 1);
                    Drums.this.setBpmExtra((int) Math.round(60000.0 / avg));
                }
                Drums.this.pulse(v, 0.9f);
            }
        }));
        // TEMPO (perilla + - + barra)
        LinearLayout tempo = new LinearLayout(this);
        tempo.setOrientation(LinearLayout.HORIZONTAL);
        tempo.setGravity(android.view.Gravity.CENTER_VERTICAL);
        tempo.setBackgroundResource(R.drawable.bg_qpanel);
        tempo.setPadding(dpTopx(6), dpTopx(3), dpTopx(8), dpTopx(3));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -1, 2.3f);
        tlp.setMargins(3, 4, 3, 4);
        tempo.setLayoutParams(tlp);
        this.tempoKnob = new TempoKnob(this);
        this.tempoKnob.setListener(new TempoKnob.Listener() {
            @Override
            public void onDelta(int d) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() + d);
            }
        });
        tempo.addView(this.tempoKnob, new LinearLayout.LayoutParams(dpTopx(34), dpTopx(34)));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(android.view.Gravity.CENTER);
        col.setPadding(dpTopx(8), 0, 0, 0);
        this.quickTempoText = new TextView(this);
        this.quickTempoText.setTextColor(0xffe3e5e8);
        this.quickTempoText.setTextSize(11);
        this.quickTempoText.setIncludeFontPadding(false);
        this.quickTempoText.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        this.quickTempoText.setText("TEMPO");
        col.addView(this.quickTempoText);
        LinearLayout pm = new LinearLayout(this);
        pm.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView minus = new TextView(this);
        minus.setText("\u2212");
        minus.setTextSize(17);
        minus.setIncludeFontPadding(false);
        minus.setTextColor(0xffffffff);
        minus.setGravity(android.view.Gravity.CENTER);
        minus.setPadding(dpTopx(8), 0, dpTopx(8), 0);
        minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() - 1);
            }
        });
        minus.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() - 5);
                return true;
            }
        });
        TextView plus = new TextView(this);
        plus.setText("+");
        plus.setTextSize(17);
        plus.setIncludeFontPadding(false);
        plus.setTextColor(0xffffffff);
        plus.setGravity(android.view.Gravity.CENTER);
        plus.setPadding(dpTopx(8), 0, dpTopx(8), 0);
        plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() + 1);
            }
        });
        plus.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Drums.this.setBpmExtra(Drums.this.currentBpm() + 5);
                return true;
            }
        });
        this.quickTempoBar = new android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        this.quickTempoBar.setMax(200);
        pm.addView(minus);
        pm.addView(this.quickTempoBar, new LinearLayout.LayoutParams(dpTopx(70), dpTopx(5)));
        pm.addView(plus);
        col.addView(pm);
        tempo.addView(col, new LinearLayout.LayoutParams(0, -1, 1.0f));
        this.quickBar.addView(tempo);
        // TRANSPOSE
        this.quickBar.addView(quickButton("TRANSPOSE \u2212", R.drawable.ic_q_left, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drums.this.applyTonality(Drums.this.tonalityIndex - 1);
            }
        }));
        this.quickBar.addView(quickButton("TRANSPOSE +", R.drawable.ic_q_right, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drums.this.applyTonality(Drums.this.tonalityIndex + 1);
            }
        }));
        // ACMP
        this.btnAcmp = quickButton("ACMP", R.drawable.ic_q_piano, new View.OnClickListener() {
            @Override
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
        // REG 1-4
        for (int i = 1; i <= 4; i++) {
            final int n = i;
            final Button b = quickButton("REG " + i, 0, null);
            final boolean[] saved = new boolean[1];
            final Runnable saveTask = new Runnable() {
                @Override
                public void run() {
                    saved[0] = true;
                    Drums.this.regTools.saveReg(n);
                    b.performHapticFeedback(0);
                    Drums.this.pulse(b, 0.85f);
                }
            };
            b.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent ev) {
                    int act = ev.getAction() & 255;
                    if (act == 0) {
                        saved[0] = false;
                        v.setPressed(true);
                        Drums.this.handler.postDelayed(saveTask, 3000);
                        return true;
                    }
                    if (act == 1 || act == 3) {
                        v.setPressed(false);
                        Drums.this.handler.removeCallbacks(saveTask);
                        if (act == 1 && !saved[0]) {
                            Drums.this.regTools.loadReg(n);
                            Drums.this.pulse(v, 0.9f);
                        }
                        return true;
                    }
                    return true;
                }
            });
            this.quickBar.addView(b);
        }
        this.quickBar.addView(quickButton("FUNC", R.drawable.ic_q_gear, new View.OnClickListener() {
            @Override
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
        this.progressBar.animate().scaleX(1.0f).setDuration(barMs).setInterpolator(new android.view.animation.LinearInterpolator()).start();
    }

    /** Aplica en vivo lo que un registro guarda y restoreSession no cubre (sustain, harmony, fills, fade...). */
    private void applyRegistrationExtras() {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(this);
        this.rightHand.setVoiceEnabled(1, pref.getBoolean(PREF_VOICE1, true));
        this.rightHand.setVoiceEnabled(2, pref.getBoolean(PREF_VOICE2, false));
        applyLeftPrefs(pref);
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

    private void openExtras() {
        new ExtraTools(this, this.synth, makeHost()).show();
    }

    private ExtraTools.Host makeHost() {
        return new ExtraTools.Host() {
            @Override
            public int getBpm() {
                int m = Drums.this.synth.getMidiFile().getTempo().getMpqn();
                return Math.round(60000000.0f / (m > 0 ? m : 500000));
            }

            @Override
            public void setBpm(int bpm) {
                Drums.this.setBpmExtra(bpm);
            }

            @Override
            public void resetTempo() {
                if (Drums.this.styFile != null) {
                    Drums.this.synth.getMidiFile().getTempo().setMpqn(Drums.this.styFile.getTempo().getMpqn());
                    Drums.this.syncTempoUi();
                }
            }

            @Override
            public File currentStyle() {
                String p = PreferenceManager.getDefaultSharedPreferences(Drums.this).getString(PREF_STY, null);
                return p == null ? null : new File(p);
            }

            @Override
            public void loadStyle(File f) {
                Drums.this.switchStyleLive(f, false);
            }

            @Override
            public void saveNow() {
                Drums.this.saveSession();
            }

            @Override
            public void restoreNow() {
                Drums.this.restoreChords();
                Drums.this.restoreSession(PreferenceManager.getDefaultSharedPreferences(Drums.this));
                Drums.this.applyRegistrationExtras();
            }

            @Override
            public void panic() {
                Drums.this.synth.allNotesoff();
            }

            @Override
            public void muteChanged(int chan) {
                Drums.this.synth.silenceChannels(chan, chan);
            }

            @Override
            public void applyScreen() {
                Drums.this.applyScreenPrefs();
            }

            @Override
            public void transpose(int delta) {
                Drums.this.applyTonality(Drums.this.tonalityIndex + delta);
            }

            @Override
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

            @Override
            public void stopAll() {
                if (!Drums.this.destroyed) {
                    Drums.this.stop();
                }
            }

            @Override
            public void randomSection() {
                Drums.this.randomMain();
            }

            @Override
            public void setAutoVariation(int bars) {
                Drums.this.autoVarBars = bars;
                Drums.this.autoVarCount = 0;
            }

            @Override
            public int getAutoVariation() {
                return Drums.this.autoVarBars;
            }

            @Override
            public int getStyleVol() {
                return Drums.this.seekStyleVol.getProgress();
            }

            @Override
            public void setStyleVol(int v) {
                Drums.this.seekStyleVol.setProgress(Math.max(0, Math.min(127, v)));
            }
        };
    }

    @Override
    public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
        if (extraFlag(ExtraTools.K_VOLKEYS, false) && (keyCode == 24 || keyCode == 25)) {
            int m = this.synth.getMidiFile().getTempo().getMpqn();
            int bpm = Math.round(60000000.0f / (m > 0 ? m : 500000));
            setBpmExtra(bpm + (keyCode == 24 ? 1 : -1));
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    public void play() {
        if (this.styFile == null || this.engine == null || this.engine.isRunning()) {
            return;
        }
        if (this.countState == 1) {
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
        if (this.rightHand != null) {
            this.rightHand.stopLeft(); // Left Hold se corta al parar el ritmo
        }
        leftChordRelease();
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
        this.handler.post(new Runnable() {
            @Override
            public void run() {
                Drums.this.btnFile.setEnabled(true);
                Drums.this.btnTonality.setEnabled(true);
                Drums.this.btnPlay.getDrawable().setLevel(0);
                Drums.this.resetPlaybackUi();
            }
        });
    }
}
