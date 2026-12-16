import java.util.*;
import net.duceng.xmidi.stylecreator.NoteTools;
import net.duceng.xmidi.stylecreator.StyleProject;
import net.duceng.xmidi.stylecreator.StyleProject.Note;

public class NoteToolsTest {
    static int n;
    static void ok(boolean c, String m) { n++; if (!c) throw new AssertionError(m); }
    static List<Note> of(Note... a) { return new ArrayList<>(Arrays.asList(a)); }

    public static void main(String[] args) throws Exception {
        ok(NoteTools.gridTicks(8, 480) == 240 && NoteTools.gridTicks(12, 480) == 160
                && NoteTools.gridTicks(16, 480) == 120 && NoteTools.gridTicks(24, 480) == 80, "rejillas");
        List<Note> in = of(new Note(130, 100, 60, 90));
        ok(NoteTools.quantize(in, 120, 100, 1920).get(0).tick == 120, "100%");
        ok(NoteTools.quantize(in, 120, 50, 1920).get(0).tick == 125, "50%");
        ok(NoteTools.quantize(in, 120, 0, 1920).get(0).tick == 130 && in.get(0).tick == 130, "0% y entrada intacta");
        ok(NoteTools.quantize(of(new Note(1900, 20, 36, 90)), 120, 100, 1920).get(0).tick == 0, "final = inicio");

        NoteTools.Take t = new NoteTools.Take(1920);
        t.on(1800, 60, 100); t.off(100, 60);
        t.on(1920 + 240, 64, 80); t.finish(1920 + 480);
        List<Note> r = t.mergedWith(of(new Note(0, 120, 36, 90)));
        ok(r.size() == 3, "bucle: cantidad");
        ok(r.get(1).key == 64 && r.get(1).tick == 240 && r.get(1).dur == 240, "segunda vuelta");
        ok(r.get(2).tick == 1800 && r.get(2).dur == 120, "nota que cruza el final");

        List<Note> g = NoteTools.toggleStep(of(), 36, 4, 120, 100, 1920);
        ok(g.size() == 1 && g.get(0).tick == 480, "poner paso");
        ok(NoteTools.toggleStep(g, 36, 4, 120, 100, 1920).isEmpty(), "quitar paso");
        ok(NoteTools.removeKey(of(new Note(0, 1, 36, 1), new Note(0, 1, 38, 1)), 36).size() == 1, "borrar instrumento");
        List<Note> c = NoteTools.clean(of(new Note(0, 500, 60, 90), new Note(240, 100, 60, 90)), 1920);
        ok(c.get(0).dur == 240, "sin solapes");
        ok(NoteTools.isSafe(10, 62) && !NoteTools.isSafe(11, 62) && !NoteTools.isSafe(14, 65) && NoteTools.isSafe(8, 37), "guia");

        // crear Main A con bateria, bajo y acordes, guardar y releer
        StyleProject p = StyleProject.createEmpty("Main A", 120, 4, 4, 2);
        int len = 2 * p.barTicks();
        p.setNotes("Main A", 9, NoteTools.toggleStep(of(), 36, 0, 120, 100, len));
        p.setNotes("Main A", 10, of(new Note(0, 480, 36, 90)));
        p.setNotes("Main A", 11, of(new Note(0, 960, 60, 80), new Note(0, 960, 64, 80)));
        StyleProject q = StyleProject.parse(p.toBytes());
        ok(q.getNotes("Main A", 9).size() == 1 && q.getNotes("Main A", 10).size() == 1
                && q.getNotes("Main A", 11).size() == 2, "guardar y releer");
        System.out.println("NoteToolsTest OK (" + n + " comprobaciones)");
    }
}
