package net.duceng.xmidi;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Set;
import java.util.TreeSet;
import net.duceng.xmidi.util.ChordDetector;
import net.duceng.xmidi.util.Chords;
import net.duceng.xmidi.util.RightHand;
import net.duceng.xsynth.R;
import net.duceng.xsynth.Synth;

/**
 * Modo "Keyboard Connected" del boton M: un teclado MIDI real (USB/Bluetooth) toca las voces
 * de la derecha y, por debajo del punto de division, los acordes con ACMP (deteccion estilo Yamaha).
 * Toda la logica vive aqui; Drums solo la conecta (ver Drums.kbHost).
 */
public final class KeyboardConnected implements MidiKeyboard.Listener {
    public interface Host {
        boolean acmpOn();

        boolean playing();

        /** Hay un acorde detectado nuevo: aplicarlo (ritmo, armonia, stop chord). */
        void chordDetected(Chords.Chord c);

        /** Se soltaron todas las teclas de la zona de acordes. */
        void chordKeysReleased();

        void sustain(boolean on);

        /** Cambio el punto de division (aprendido desde el teclado). */
        void splitChanged();

        /** Turno 1: semitonos de TRANSPOSE (con signo) que deben sumarse a las notas de la mano derecha/Left. */
        int pianoShift();
    }

    public static final String PREF_MODE = "drums_kb_fingering";
    private static final String[] NOTE_NAMES = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};

    private final Activity act;
    private final Handler handler;
    private final Chords gChords;
    private final RightHand rh;
    private final Synth synth;
    private final Host host;
    private MidiKeyboard midi;
    private TextView overlay;
    private boolean active = false;
    private boolean learning = false;
    private int fingering;

    private final TreeSet<Integer> zone = new TreeSet<>();      // teclas pulsadas que forman el acorde
    private final net.duceng.xmidi.util.ChordShift.NoteMap noteMap = new net.duceng.xmidi.util.ChordShift.NoteMap();
    private final TreeSet<Integer> sounding = new TreeSet<>();  // teclas enviadas a la mano derecha/Left
    private ChordDetector.Result last = null;

    private final Runnable hideOverlay = new Runnable() {
        @Override
        public void run() {
            if (KeyboardConnected.this.overlay != null && KeyboardConnected.this.midi != null
                    && KeyboardConnected.this.midi.isConnected()) {
                KeyboardConnected.this.overlay.setVisibility(View.GONE);
            }
        }
    };

    public KeyboardConnected(Activity act, Handler handler, Chords gChords, RightHand rh, Synth synth, Host host) {
        this.act = act;
        this.handler = handler;
        this.gChords = gChords;
        this.rh = rh;
        this.synth = synth;
        this.host = host;
        this.fingering = PreferenceManager.getDefaultSharedPreferences(act).getInt(PREF_MODE, ChordDetector.MULTI);
        if (this.fingering < 0 || this.fingering >= ChordDetector.MODE_NAMES.length) {
            this.fingering = ChordDetector.MULTI;
        }
    }

    // ------------------------------------------------------------ entrar / salir
    public void enter() {
        if (this.active) {
            return;
        }
        this.active = true;
        clearState();
        try {
            ensureOverlay();
            this.midi = new MidiKeyboard(this.act, this.handler, this);
            showStatus(false);
            this.midi.start();
        } catch (Throwable t) {
            showStatus(false);
        }
    }

    public void exit() {
        if (!this.active) {
            return;
        }
        this.active = false;
        this.learning = false;
        this.handler.removeCallbacks(this.hideOverlay);
        if (this.midi != null) {
            try {
                this.midi.stop();
            } catch (Throwable ignored) {
            }
            this.midi = null;
        }
        releaseAllNotes();
        if (this.overlay != null) {
            this.overlay.setVisibility(View.GONE);
        }
    }

    public boolean isActive() {
        return this.active;
    }

    private void ensureOverlay() {
        if (this.overlay != null) {
            return;
        }
        View root = this.act.findViewById(R.id.drums_layout);
        if (root == null || !(root.getParent() instanceof ViewGroup)) {
            return;
        }
        ViewGroup parent = (ViewGroup) root.getParent(); // el contenedor del contenido; la barra superior queda fuera
        TextView tv = new TextView(this.act);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(28f);
        tv.setTextColor(Color.WHITE);
        tv.setBackgroundColor(0xE6000000);
        tv.setClickable(true); // traga los toques para no tocar los botones de abajo
        tv.setVisibility(View.GONE);
        parent.addView(tv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        this.overlay = tv;
    }

    private void showStatus(boolean connected) {
        if (this.overlay == null) {
            return;
        }
        this.handler.removeCallbacks(this.hideOverlay);
        this.overlay.bringToFront();
        this.overlay.setVisibility(View.VISIBLE);
        if (connected) {
            this.overlay.setText("Connected");
            this.overlay.setTextColor(0xFF4CAF50);
            this.handler.postDelayed(this.hideOverlay, 1500L);
        } else {
            this.overlay.setText("Piano not connected");
            this.overlay.setTextColor(Color.WHITE);
        }
    }

    // ------------------------------------------------------------ eventos MIDI (hilo principal)
    @Override
    public void connectionChanged(boolean connected, String name) {
        if (!this.active) {
            return;
        }
        if (!connected) {
            releaseAllNotes();
        }
        showStatus(connected);
    }

    @Override
    public void noteOn(int ch, int note, int vel) {
        if (!this.active || note < 0 || note > 127) {
            return;
        }
        try {
            if (this.learning) {
                this.learning = false;
                this.rh.setLeftSplit(note);
                PreferenceManager.getDefaultSharedPreferences(this.act).edit().putInt("drums_left_split", this.rh.getLeftSplit()).apply();
                this.host.splitChanged();
                Toast.makeText(this.act, "Punto de división: " + noteName(this.rh.getLeftSplit()), Toast.LENGTH_SHORT).show();
                return;
            }
            boolean acmp = this.host.acmpOn();
            boolean full = this.fingering == ChordDetector.FULL;
            boolean inZone = acmp && !full && note < this.rh.getLeftSplit();
            if (inZone) {
                this.zone.add(Integer.valueOf(note));
                if (this.rh.isLeftEnabled()) {
                    this.sounding.add(Integer.valueOf(note));
                    this.rh.noteOn(this.noteMap.on(note, this.host.pianoShift()), vel);
                }
                detect();
            } else {
                this.sounding.add(Integer.valueOf(note));
                this.rh.noteOn(this.noteMap.on(note, this.host.pianoShift()), vel);
                if (acmp && full) {
                    this.zone.add(Integer.valueOf(note));
                    detect();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void noteOff(int ch, int note) {
        if (!this.active) {
            return;
        }
        try {
            if (this.sounding.remove(Integer.valueOf(note))) {
                this.rh.noteOff(this.noteMap.off(note));
            }
            if (this.zone.remove(Integer.valueOf(note)) && this.zone.isEmpty()) {
                this.last = null;
                this.host.chordKeysReleased();
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void controller(int ch, int cc, int val) {
        if (!this.active) {
            return;
        }
        try {
            if (cc == 64) {
                this.host.sustain(val >= 64);
            } else if (cc == 1) {
                this.synth.setCC(RightHand.VOICE1_CHAN, 1, val);
                this.synth.setCC(RightHand.VOICE2_CHAN, 1, val);
                this.synth.setCC(RightHand.VOICE3_CHAN, 1, val);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void pitchBend(int ch, int value14) {
        if (!this.active) {
            return;
        }
        try {
            this.synth.setPitchBend(RightHand.VOICE1_CHAN, value14);
            this.synth.setPitchBend(RightHand.VOICE2_CHAN, value14);
            this.synth.setPitchBend(RightHand.VOICE3_CHAN, value14);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void program(int ch, int prog) {
    }

    // ------------------------------------------------------------ acordes
    private void detect() {
        if (this.zone.isEmpty()) {
            return;
        }
        int[] notes = new int[this.zone.size()];
        int i = 0;
        for (Integer n : this.zone) {
            notes[i++] = n.intValue();
        }
        ChordDetector.Result r = ChordDetector.detect(notes, this.fingering);
        if (r == null) {
            return; // no es un acorde: se conserva el anterior
        }
        if (r.sameAs(this.last)) {
            return;
        }
        this.last = r;
        Chords.Chord c = this.gChords.getChordTyped(r.root, r.type);
        if (r.bass >= 0) {
            c.bass = r.bass;
            c.name = c.name + "/" + Chords.TONALITIES[r.bass];
        }
        this.host.chordDetected(c);
    }

    private void clearState() {
        this.zone.clear();
        this.sounding.clear();
        this.last = null;
    }

    /** Suelta todas las notas y el acorde en curso (al desconectar o salir del modo). */
    public void releaseAllNotes() {
        try {
            for (Integer n : new ArrayList<Integer>(this.sounding)) {
                this.rh.noteOff(this.noteMap.off(n.intValue()));
            }
            this.rh.releaseAll();
            this.synth.setPitchBend(RightHand.VOICE1_CHAN, 8192);
            this.synth.setPitchBend(RightHand.VOICE2_CHAN, 8192);
            this.synth.setPitchBend(RightHand.VOICE3_CHAN, 8192);
        } catch (Throwable ignored) {
        }
        boolean hadChord = !this.zone.isEmpty();
        clearState();
        if (hadChord) {
            this.host.chordKeysReleased();
        }
    }

    public void destroy() {
        exit();
    }

    // ------------------------------------------------------------ configuracion (pulsacion larga en M)
    public static String noteName(int note) {
        return NOTE_NAMES[((note % 12) + 12) % 12] + (note / 12 - 1);
    }

    public void showConfig() {
        try {
            AlertDialog.Builder b = new AlertDialog.Builder(this.act);
            b.setTitle("Keyboard Connected");
            b.setSingleChoiceItems(ChordDetector.MODE_NAMES, this.fingering, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int which) {
                    KeyboardConnected.this.fingering = which;
                    KeyboardConnected.this.last = null;
                    PreferenceManager.getDefaultSharedPreferences(KeyboardConnected.this.act).edit().putInt(PREF_MODE, which).apply();
                }
            });
            b.setPositiveButton("División: " + noteName(this.rh.getLeftSplit()) + " (aprender)", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int which) {
                    KeyboardConnected.this.learning = true;
                    Toast.makeText(KeyboardConnected.this.act, "Toca una tecla del teclado conectado", Toast.LENGTH_LONG).show();
                }
            });
            b.setNeutralButton("Bluetooth MIDI", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int which) {
                    KeyboardConnected.this.pickBluetooth();
                }
            });
            b.setNegativeButton("Cerrar", null);
            b.show();
        } catch (Throwable ignored) {
        }
    }

    /** Lista los dispositivos Bluetooth ya emparejados en Android y abre el que elija el usuario como BLE MIDI. */
    private void pickBluetooth() {
        try {
            if (Build.VERSION.SDK_INT >= 31
                    && this.act.checkSelfPermission("android.permission.BLUETOOTH_CONNECT") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                this.act.requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT"}, 77);
                Toast.makeText(this.act, "Concede el permiso de Bluetooth y vuelve a pulsar la opción", Toast.LENGTH_LONG).show();
                return;
            }
            BluetoothAdapter ad = BluetoothAdapter.getDefaultAdapter();
            if (ad == null || !ad.isEnabled()) {
                Toast.makeText(this.act, "Bluetooth apagado o no disponible", Toast.LENGTH_LONG).show();
                return;
            }
            Set<BluetoothDevice> bonded = ad.getBondedDevices();
            final ArrayList<BluetoothDevice> list = new ArrayList<>(bonded);
            if (list.isEmpty()) {
                Toast.makeText(this.act, "No hay dispositivos emparejados. Empareja el teclado en Ajustes de Android.", Toast.LENGTH_LONG).show();
                return;
            }
            String[] names = new String[list.size()];
            for (int i = 0; i < names.length; i++) {
                String n = list.get(i).getName();
                names[i] = n != null ? n : list.get(i).getAddress();
            }
            new AlertDialog.Builder(this.act).setTitle("Teclado Bluetooth MIDI")
                    .setItems(names, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            if (KeyboardConnected.this.midi != null) {
                                KeyboardConnected.this.midi.openBluetooth(list.get(which));
                            }
                        }
                    }).setNegativeButton("Cerrar", null).show();
        } catch (Throwable t) {
            Toast.makeText(this.act, "No se pudo abrir Bluetooth MIDI", Toast.LENGTH_LONG).show();
        }
    }
}
