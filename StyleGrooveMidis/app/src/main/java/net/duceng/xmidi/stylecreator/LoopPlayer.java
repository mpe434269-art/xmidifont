package net.duceng.xmidi.stylecreator;

import java.io.ByteArrayInputStream;
import java.util.List;
import net.duceng.midi.EventChannel;
import net.duceng.midi.StyFile;
import net.duceng.xsynth.Synth;

/**
 * Turno 2: toca el patron tal como esta escrito (fuente CM7, sin transponer) en bucle, con metronomo y cuenta
 * atras. Sirve para grabar y editar; la prueba con otros acordes sigue siendo la vista previa.
 */
final class LoopPlayer {
    private static final int CLICK_CH = 9, CLICK_HI = 76, CLICK_LO = 77;

    private final Synth synth;
    @SuppressWarnings("unchecked")
    private volatile List<StyleProject.Note>[] tracks = new List[8];
    private volatile boolean running;
    volatile boolean metronome = true;
    private Thread thread;
    private long start;
    private double nsPerTick = 1;
    private int len = 1, beat = 480, bar = 1920;

    LoopPlayer(Synth synth) { this.synth = synth; }

    boolean isRunning() { return running; }
    int length() { return len; }

    /** Tick actual; negativo durante la cuenta atras. */
    int tick() {
        if (!running) return 0;
        long t = (long) ((System.nanoTime() - start) / nsPerTick);
        return t < 0 ? (int) t : (int) (t % len);
    }

    /** Vuelve a leer las notas del proyecto (despues de editar). */
    @SuppressWarnings("unchecked")
    void reload(StyleProject p, String section) {
        List<StyleProject.Note>[] t = new List[8];
        for (int i = 0; i < 8; i++) t[i] = p.getNotes(section, StyleProject.FIRST_CH + i);
        tracks = t;
    }

    void setTrack(int ch, List<StyleProject.Note> notes) {
        List<StyleProject.Note>[] t = tracks.clone();
        t[ch - StyleProject.FIRST_CH] = notes;
        tracks = t;
    }

    /** Carga las voces del estilo en el sintetizador. */
    void loadVoices(StyleProject p, String section) {
        try {
            StyFile sf = new StyFile(new ByteArrayInputStream(p.toBytes()));
            for (EventChannel e : sf.getSection(section).getSetupEvents()) synth.execEvent(e);
        } catch (Throwable t) { /* sin voces del estilo se usan las actuales */ }
    }

    void start(StyleProject p, String section, boolean countIn) {
        stop();
        reload(p, section);
        len = Math.max(1, p.getSectionBars(section) * p.barTicks());
        bar = p.barTicks();
        beat = Math.max(1, p.getResolution() * 4 / p.getTimeSig()[1]);
        nsPerTick = 60e9 / Math.max(20, p.getTempo()) / p.getResolution();
        final int first = countIn ? -bar : 0;
        start = System.nanoTime() - (long) (first * nsPerTick) + 20_000_000L;
        running = true;
        thread = new Thread(new Runnable() { @Override public void run() { loop(first); } }, "SC-Loop");
        thread.start();
    }

    private void note(int ch, int key, int vel, boolean on) {
        synth.execEvent(new EventChannel(0, (byte) (on ? 9 : 8), (byte) ch, (byte) key, (byte) vel));
    }

    private void loop(int first) {
        boolean[][] held = new boolean[8][128];
        int[][] ends = new int[8][128];
        long next = first;
        while (running) {
            long now = (long) Math.floor((System.nanoTime() - start) / nsPerTick);
            for (; next <= now && running; next++) {
                int t = (int) Math.floorMod(next, (long) len);
                boolean counting = next < 0;
                if (Math.floorMod(next, (long) beat) == 0 && (metronome || counting)) {
                    note(CLICK_CH, t % bar == 0 ? CLICK_HI : CLICK_LO, 100, true);
                }
                if (counting) continue;
                List<StyleProject.Note>[] tr = tracks;
                for (int i = 0; i < 8; i++) {
                    for (int k = 0; k < 128; k++) {
                        if (held[i][k] && (ends[i][k] == t)) { note(i + 8, k, 0, false); held[i][k] = false; }
                    }
                    if (tr[i] == null || synth.isMute(i + 8)) continue;
                    for (StyleProject.Note n : tr[i]) {
                        if (n.tick != t) continue;
                        note(i + 8, n.key, n.vel, true);
                        held[i][n.key] = true;
                        ends[i][n.key] = (n.tick + n.dur) % len;
                    }
                }
            }
            try { Thread.sleep(2); } catch (InterruptedException e) { break; }
        }
    }

    void stop() {
        running = false;
        if (thread != null) {
            try { thread.join(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            thread = null;
        }
        try { synth.silenceChannels(8, 15); } catch (Throwable t) { }
    }
}
