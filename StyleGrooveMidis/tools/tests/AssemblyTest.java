import net.duceng.xmidi.stylecreator.*;
import java.util.*;

public class AssemblyTest {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] args) throws Exception {
        StyleProject a = StyleProject.createEmpty("Main A", 120, 4, 4, 1);
        a.setNotes("Main A", 10, Arrays.asList(new StyleProject.Note(0, 240, 36, 100)));
        byte[] t = a.getControl("Main A", 10).clone();
        t[23] = 30;
        a.setControl("Main A", 10, t);
        StyleProject b = StyleProject.createEmpty("Main B", 100, 4, 4, 2);
        ok(Assembly.copy(b, a, "Main A", "Main B", new int[][]{{10, 11}}) == 1, "copia");
        b = StyleProject.parse(b.toBytes());
        ok(b.getNotes("Main B", 11).size() == 2, "repite a 2 compases");
        byte[] r = b.getControl("Main B", 11);
        ok(r[9] == 11 && r[23] == 30, "CASM completo");
        ok(Assembly.value(b, "Main B", 11, -1, -1) == 33, "voz");
        Assembly.mix(b, "Main B", 11, 7, 55);
        ok(Assembly.value(b, "Main B", 11, 7, -1) == 55, "volumen");
        ok(Assembly.copy(b, a, "Main A", "Main B", new int[][]{{10, 9}}) == 0, "no mezcla bateria con melodia");
        Assembly.voice(b, "Main B", 11, 0, 0, 48);
        ok(Assembly.value(b, "Main B", 11, -1, -1) == 48, "cambiar voz");
        b.undo();
        ok(Assembly.value(b, "Main B", 11, -1, -1) == 33, "un solo deshacer");
        StyleProject e = StyleProject.createEmpty("Main B", 100, 4, 4, 1);
        ok(Assembly.fill(e, a).size() == 1 && Assembly.notes(e, "Main A", 10).size() == 1, "rellenar");
        System.out.println("AssemblyTest OK");
    }
}
