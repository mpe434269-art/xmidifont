import java.util.*;
import net.duceng.midi.OtsReader;
import net.duceng.xmidi.stylecreator.*;
import net.duceng.xmidi.stylecreator.StyleProject.Note;

/** Turno 4: Channel Edit, SFF Edit, Drum Setup, OTS y reparacion de Ctb2. */
public class Turn4Test {
    static int n;
    static void ok(boolean c, String m) { n++; if (!c) throw new AssertionError(m); }
    static List<Note> of(Note... a) { return new ArrayList<>(Arrays.asList(a)); }

    public static void main(String[] args) throws Exception {
        final int res = 480, bar = res * 4, len = bar * 2;

        // --- Beat Converter ---
        List<Note> e8 = of(new Note(0, 240, 42, 90), new Note(240, 240, 42, 90), new Note(480, 240, 42, 90), new Note(720, 240, 42, 90));
        ok(ChannelEdit.detectBeat(e8, res) == 8, "detecta 8 beat");
        List<Note> t12 = ChannelEdit.beatConvert(e8, 8, 12, res, len);
        ok(t12.get(1).tick == 320 && t12.get(0).tick == 0 && t12.get(2).tick == 480 && t12.get(3).tick == 800, "8 -> 12: la corchea de fuera cae en el 3er tresillo (shuffle)");
        List<Note> s16 = of(new Note(0, 120, 42, 90), new Note(120, 120, 42, 90), new Note(240, 120, 42, 90), new Note(360, 120, 42, 90));
        ok(ChannelEdit.detectBeat(s16, res) == 16, "detecta 16 beat");
        List<Note> back = ChannelEdit.beatConvert(ChannelEdit.beatConvert(e8, 8, 16, res, len), 16, 8, res, len);
        ok(back.size() == 4 && back.get(1).tick == 240, "8 -> 16 -> 8 vuelve igual");
        ok(e8.get(1).tick == 240, "la entrada no se toca");

        // --- Swing ---
        List<Note> sw = ChannelEdit.swing(e8, 3, res, len);
        ok(sw.get(1).tick == 240 + 80, "swing D = tresillo (1/3 de media negra)");
        ok(sw.get(0).tick == 0 && sw.get(2).tick == 480, "swing no mueve los tiempos");
        ok(ChannelEdit.swing(e8, 0, res, len).get(1).tick < sw.get(1).tick, "A swinguea menos que D");

        // --- Fine ---
        List<Note> push = ChannelEdit.fine(e8, ChannelEdit.FINE_PUSH, 3, res, bar, len);
        ok(push.get(0).tick == 0 && push.get(1).tick == 240 - 30, "Push adelanta y deja el 1 quieto");
        ok(ChannelEdit.fine(e8, ChannelEdit.FINE_HEAVY, 3, res, bar, len).get(1).tick == 270, "Heavy atrasa");

        // --- Dynamics ---
        List<Note> qn = of(new Note(0, 100, 38, 90), new Note(480, 100, 38, 90), new Note(960, 100, 38, 90), new Note(1440, 100, 38, 90));
        List<Note> dyn = ChannelEdit.accent(qn, ChannelEdit.ACCENT_BEAT, 100, res, bar, 4);
        ok(dyn.get(0).vel > 90 && dyn.get(2).vel > 90 && dyn.get(1).vel < 90, "acento en 1 y 3");
        List<Note> mix = of(new Note(0, 10, 36, 30), new Note(10, 10, 36, 120));
        List<Note> exp = ChannelEdit.expandCompress(mix, 200), cmp = ChannelEdit.expandCompress(mix, 50);
        ok(exp.get(0).vel < 30 && exp.get(1).vel > 120 && cmp.get(0).vel > 30 && cmp.get(1).vel < 120, "expandir y comprimir");
        ok(ChannelEdit.boostCut(mix, 200).get(1).vel == 127 && ChannelEdit.boostCut(mix, -200).get(0).vel == 1, "subir/bajar con tope");

        // --- Velocity ---
        List<Note> v = ChannelEdit.velocity(of(new Note(0, 10, 36, 80), new Note(0, 10, 38, 80), new Note(960, 10, 36, 80)), 0, 100, 36, 0, 480);
        ok(v.get(0).vel == 100 && v.get(1).vel == 80 && v.get(2).vel == 80, "velocidad por tecla y rango");
        ok(ChannelEdit.humanize(e8, 10, 7).get(2).vel == ChannelEdit.humanize(e8, 10, 7).get(2).vel, "humanizar es repetible");

        // --- Bar Copy / Clear / Remove ---
        List<Note> two = of(new Note(0, 100, 36, 90), new Note(960, 100, 38, 90), new Note(bar + 240, 100, 40, 90));
        List<Note> bc = ChannelEdit.barCopy(two, 0, 1, bar, len);
        ok(bc.size() == 3 && bc.get(2).tick == bar && bc.get(2).key == 36 || containsTick(bc, bar, 36), "copiar compas 1 sobre el 2");
        ok(!containsKey(bc, 40), "el compas destino se reemplaza");
        ok(ChannelEdit.barClear(two, 0, 0, bar).size() == 1, "borrar compas");
        ok(ChannelEdit.removeEvent(two, 36, 0, 1, bar).size() == 2, "quitar evento");

        // --- Drum Setup ---
        List<Note> dr = of(new Note(0, 100, 38, 100), new Note(480, 100, 38, 100), new Note(480, 100, 40, 100));
        List<Note> sn = DrumSetup.changeInstrument(dr, 38, 40, len);
        ok(sn.size() == 2 && sn.get(0).key == 40 && sn.get(1).key == 40, "cambiar instrumento sin duplicar");
        ok(DrumSetup.level(dr, 38, 50).get(0).vel == 50 && DrumSetup.level(dr, 38, 50).get(2).vel == 100, "volumen por sonido");
        ok(DrumSetup.keysUsed(dr).equals(Arrays.asList(38, 40)), "teclas usadas");

        StyleProject p = StyleProject.createEmpty("Main A", 120, 4, 4, 2);
        DrumSetup.set(p, 38, DrumSetup.P_PAN, 20);
        DrumSetup.set(p, 38, DrumSetup.P_PAN, 90);
        DrumSetup.set(p, 36, DrumSetup.P_LEVEL, 100);
        ok(DrumSetup.get(p, 38, DrumSetup.P_PAN) == 90 && DrumSetup.get(p, 36, DrumSetup.P_LEVEL) == 100 && DrumSetup.get(p, 36, DrumSetup.P_PAN) == -1, "sysex por sonido");
        StyleProject q = StyleProject.parse(p.toBytes());
        ok(DrumSetup.get(q, 38, DrumSetup.P_PAN) == 90, "el sysex sobrevive a guardar y releer");
        p.undo();
        ok(DrumSetup.get(p, 36, DrumSetup.P_LEVEL) == -1, "un solo paso de deshacer por cambio");
        DrumSetup.clear(q, 38, DrumSetup.P_PAN);
        ok(DrumSetup.get(q, 38, DrumSetup.P_PAN) == -1, "quitar parametro");

        // --- batch = un solo deshacer ---
        StyleProject b = StyleProject.createEmpty("Main A", 120, 4, 4, 2);
        byte[] before = b.toBytes();
        b.batch(() -> { b.setNotes("Main A", 9, of(new Note(0, 100, 36, 90))); b.setNotes("Main A", 10, of(new Note(0, 100, 36, 90))); });
        b.undo();
        ok(Arrays.equals(before, b.toBytes()) && !b.canUndo(), "batch: un solo paso de deshacer");

        // --- SFF Edit ---
        byte[] c1 = Casm.defaultCtab(11);
        ok(!SffEdit.isV2(c1) && SffEdit.parts(c1) == 1, "Ctab de 26 bytes");
        byte[] bass = SffEdit.easy(c1, 1);
        SffEdit.Part pb = SffEdit.part(bass, 0);
        ok(pb.bass && pb.ntr == SffEdit.ROOT_TRANS && pb.low == 28 && pb.rtr == SffEdit.RTR_PITCH_ROOT, "modo facil: bajo (SFF1)");
        ok(bass[21] == 3, "en SFF1 el bajo se escribe como NTT Bass");
        byte[] v2 = SffEdit.toV2(SffEdit.easy(c1, 2));
        ok(v2.length == 47 && SffEdit.isV2(v2) && SffEdit.parts(v2) == 3, "Ctab -> Ctb2");
        ok(SffEdit.part(v2, 1).ntt == SffEdit.CHORD && SffEdit.part(v2, 0).ntr == SffEdit.ROOT_FIXED, "Ctb2 conserva los valores");
        ok(v2[20] == 0 && (v2[21] & 255) == 127 && v2[44] == (byte) 0x80, "Ctb2: un solo tramo y bytes finales tipicos");
        SffEdit.Part g = SffEdit.part(v2, 1);
        g.ntr = SffEdit.GUITAR; g.ntt = SffEdit.STROKE; g.bass = true;
        byte[] gt = SffEdit.setPart(v2, 1, g);
        ok(SffEdit.part(gt, 1).ntr == 2 && SffEdit.part(gt, 1).ntt == 1 && SffEdit.part(gt, 1).bass && (gt[29] & 255) == 0x81, "guitarra Stroke + bajo = 0x81");
        ok(SffEdit.part(gt, 0).ntr == SffEdit.ROOT_FIXED, "el tramo bajo no cambia");
        ok(Arrays.equals(Arrays.copyOfRange(gt, 0, 20), Arrays.copyOfRange(v2, 0, 20)) && Arrays.equals(Arrays.copyOfRange(gt, 40, 47), Arrays.copyOfRange(v2, 40, 47)), "nombre, mutes y bytes finales intactos");
        g.ntr = SffEdit.ROOT_TRANS; g.ntt = SffEdit.DORIAN5; g.bass = false; g.low = 60; g.high = 62;
        byte[] lim = SffEdit.setPart(v2, 1, g);
        ok(SffEdit.part(lim, 1).high - SffEdit.part(lim, 1).low >= 11, "el rango minimo es una octava");
        byte[] src = SffEdit.setSource(c1, 9, 8);
        ok(SffEdit.sourceRoot(src) == 9 && SffEdit.sourceChordType(src) == 8, "Source Root y Chord");
        ok(SffEdit.isRhythmLike(SffEdit.easy(c1, 0)) && !SffEdit.isRhythmLike(bass), "regla del ritmo: Root Fixed + Bypass + Bass Off");
        ok(SffEdit.describe(v2).contains("Root Fixed"), "resumen");

        // --- la tabla Ctb2 se guarda con su etiqueta ---
        StyleProject s = StyleProject.createEmpty("Main A", 120, 4, 4, 2);
        s.setControl("Main A", 11, v2);
        StyleProject s2 = StyleProject.parse(s.toBytes());
        ok(Arrays.equals(s2.getControl("Main A", 11), v2), "Ctb2 vuelve igual");
        boolean tag = false;
        for (Casm.Item i : s2.getCasm().items) if (i.cseg != null) for (Casm.Chunk k : i.cseg.chunks) if (k.tag.equals("Ctb2") && (k.data[0] & 255) == 11) tag = true;
        ok(tag, "etiqueta Ctb2");

        // --- OTS ---
        byte[] body = OtsWriter.create(4);
        ok(OtsWriter.trackCount(body) == 4, "4 pistas OTS");
        OtsReader.Part pt = new OtsReader.Part();
        pt.msb = 0; pt.lsb = 0; pt.prog = 4; pt.vol = 100; pt.pan = 64; pt.reverb = 40; pt.chorus = 10; pt.on = 1;
        byte[] b1 = OtsWriter.setPart(body, 0, OtsReader.CH_RIGHT1, pt);
        OtsReader.Part pl = new OtsReader.Part();
        pl.prog = 32; pl.on = 0;
        byte[] b2 = OtsWriter.setPart(b1, 0, OtsReader.CH_LEFT, pl);
        List<OtsReader.Ots> r = OtsReader.parse(b2, 0, b2.length);
        ok(r.size() == 4, "se leen 4 OTS");
        OtsReader.Part r1 = r.get(0).part(OtsReader.CH_RIGHT1);
        ok(r1.prog == 4 && r1.vol == 100 && r1.reverb == 40 && r1.chorus == 10 && r1.on == 1 && r1.msb == 0, "Right 1 leida");
        ok(r.get(0).part(OtsReader.CH_LEFT).prog == 32 && r.get(0).part(OtsReader.CH_LEFT).on == 0, "Left apagada con su voz");
        ok(!r.get(1).hasKeyboardVoices(), "las otras pistas siguen vacias");
        pt.prog = 19;
        byte[] b3 = OtsWriter.setPart(b2, 0, OtsReader.CH_RIGHT1, pt);
        ok(OtsReader.parse(b3, 0, b3.length).get(0).part(OtsReader.CH_RIGHT1).prog == 19 && b3.length == b2.length, "cambiar una voz no agrega eventos");
        // las pistas que no se editan quedan byte por byte
        byte[] other = OtsWriter.setPart(b3, 2, OtsReader.CH_RIGHT2, pl);
        ok(sliceTrack(other, 0).equals(sliceTrack(b3, 0)) && sliceTrack(other, 3).equals(sliceTrack(b3, 3)), "pistas sin editar iguales");

        // guardar OTS en el estilo y releer
        s.setOtsBody(b2);
        StyleProject s3 = StyleProject.parse(s.toBytes());
        ok(s3.getOts().size() == 4 && s3.getOts().get(0).part(0).prog == 4, "OTS dentro del .STY");
        s.undo();
        ok(s.getOtsBody() == null, "deshacer OTS");

        System.out.println("Turn4Test: " + n + " comprobaciones OK");
    }

    static boolean containsTick(List<Note> l, int tick, int key) { for (Note x : l) if (x.tick == tick && x.key == key) return true; return false; }
    static boolean containsKey(List<Note> l, int key) { for (Note x : l) if (x.key == key) return true; return false; }

    static String sliceTrack(byte[] body, int idx) {
        int p = 0, i = 0;
        while (p + 8 <= body.length) {
            int size = ((body[p + 4] & 255) << 24) | ((body[p + 5] & 255) << 16) | ((body[p + 6] & 255) << 8) | (body[p + 7] & 255);
            if (i == idx) return Arrays.toString(Arrays.copyOfRange(body, p, p + 8 + size));
            p += 8 + size; i++;
        }
        return "";
    }
}
