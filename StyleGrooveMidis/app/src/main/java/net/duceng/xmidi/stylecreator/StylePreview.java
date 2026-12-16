package net.duceng.xmidi.stylecreator;

import android.content.Context;
import android.os.Process;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.concurrent.ThreadFactory;
import net.duceng.midi.EventChannel;
import net.duceng.midi.StyFile;
import net.duceng.xmidi.util.Chords;
import net.duceng.xmidi.util.StyleEngine;
import net.duceng.xsynth.Synth;

/** Vista previa de una seccion con el mismo motor que la pantalla de ritmos (StyleEngine). */
public final class StylePreview {
    private final Synth synth;
    private final Chords chords = new Chords();
    private StyleEngine engine;
    private volatile boolean playing;
    private int root = 0, type = 2; // CM7 por defecto
    private int mpqn = 500000;
    volatile boolean metronome;

    public StylePreview(Synth synth) { this.synth = synth; }

    public boolean isPlaying() { return playing; }
    public int getRoot() { return root; }
    public int getType() { return type; }

    public Chords.Chord chord() { return chords.getChordTyped(root, type); }

    public void setChord(int root, int type) {
        this.root = root; this.type = type;
        if (engine != null && playing) engine.setChord(chord());
    }

    /** Arranca la seccion con el proyecto actual. Devuelve un mensaje de error o null. */
    public String start(StyleProject p, String section, Context ctx) {
        stop();
        try {
            StyFile sf = new StyFile(new ByteArrayInputStream(p.toBytes()));
            if (!sf.containsSection(section)) return "La seccion no existe";
            this.mpqn = Math.max(1, 60000000 / Math.max(20, p.getTempo()));
            ArrayList<EventChannel> setup = sf.getSection(section).getSetupEvents();
            for (EventChannel e : setup) synth.execEvent(e);
            engine = new StyleEngine(sf, new StyleEngine.Sink() {
                @Override public void send(EventChannel e) {
                    if (e.getType() == 9 && synth.isMute(e.getChannel())) return;
                    synth.execEvent(e);
                }
                @Override public void silence() { synth.silenceChannels(8, 15); }
            }, new StyleEngine.Host() {
                @Override public int mpqn() { return mpqn; }
            }, new ThreadFactory() {
                @Override public Thread newThread(final Runnable r) {
                    return new Thread(new Runnable() {
                        @Override public void run() {
                            try { Process.setThreadPriority(-16); } catch (Throwable t) { }
                            r.run();
                        }
                    }, "SC-Preview");
                }
            });
            engine.setListener(new StyleEngine.Listener() {
                @Override public void onBeat(int beat) { }
                @Override public void onNext(String dest) { }
                @Override public void onSection(String name) { }
                @Override public void onStopped() { playing = false; }
            });
            engine.setChord(chord());
            if (metronome) engine.setMetronome(true, 76, 77, 100);
            String after = null;
            if (!section.startsWith("Main") && sf.containsSection("Main A")) after = "Main A";
            playing = true;
            engine.start(section, after);
            engine.setChord(chord());
            return null;
        } catch (Throwable t) {
            playing = false;
            return "No se pudo reproducir: " + t.getMessage();
        }
    }

    public void stop() {
        playing = false;
        if (engine != null) {
            try { engine.stopAndWait(300L); } catch (Throwable t) { }
            engine = null;
        }
        try { synth.silenceChannels(8, 15); } catch (Throwable t) { }
    }
}
