import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.sound.midi.*;
import net.duceng.xmidi.stylecreator.*;

/** Pruebas de escritorio del Style Creator (modelo, StyWriter, CASM, deshacer). Sin Android. */
public class StyleCreatorTest {
    static int fails = 0, checks = 0;

    static void ok(boolean c, String msg) { checks++; if (!c) { fails++; System.out.println("FALLA: " + msg); } }
    static void eq(byte[] a, byte[] b, String msg) { ok(Arrays.equals(a, b), msg + " (" + a.length + " vs " + b.length + " bytes)"); }

    // ---- ensamblador independiente del codigo bajo prueba ----
    static ByteArrayOutputStream tr;
    static void vint(ByteArrayOutputStream o, int v) {
        if (v < 128) { o.write(v); return; }
        if (v < 16384) { o.write(0x80 | (v >> 7)); o.write(v & 127); return; }
        o.write(0x80 | (v >> 14)); o.write(0x80 | ((v >> 7) & 127)); o.write(v & 127);
    }
    static void marker(int delta, String t) { vint(tr, delta); tr.write(0xFF); tr.write(6); tr.write(t.length()); tr.writeBytes(t.getBytes(StandardCharsets.ISO_8859_1)); }
    static void ev(int delta, int... b) { vint(tr, delta); for (int x : b) tr.write(x); }
    static void chunk(ByteArrayOutputStream o, String tag, byte[] d) {
        o.writeBytes(tag.getBytes(StandardCharsets.ISO_8859_1));
        o.write(d.length >>> 24); o.write(d.length >>> 16); o.write(d.length >>> 8); o.write(d.length);
        o.writeBytes(d);
    }
    static byte[] ctab(int ch, int ntt) {
        byte[] d = new byte[26];
        d[0] = (byte) ch; d[9] = (byte) ch; d[10] = 1; d[11] = 0x0F; d[12] = (byte) 0xFF; d[19] = 2;
        d[20] = (byte) (ch < 10 ? 1 : 0); d[21] = (byte) ntt; d[24] = 127; d[25] = 1;
        return d;
    }

    static byte[] sample() throws IOException {
        tr = new ByteArrayOutputStream();
        ev(0, 0xFF, 0x51, 3, 0x07, 0xA1, 0x20);            // tempo 120
        ev(0, 0xFF, 0x58, 4, 4, 2, 24, 8);                  // 4/4
        marker(0, "SFF1");
        ev(0, 0xB8, 0, 127);                                // CC en canal 9 (indice 8)
        marker(0, "SInt");
        ev(0, 0xB8, 0, 127); ev(0, 0xB8, 32, 0); ev(0, 0xC8, 0);
        ev(0, 0xBA, 7, 100); ev(0, 0xBA, 10, 64); ev(0, 0xCA, 33);
        marker(0, "Main A");
        ev(0, 0x98, 36, 100);                               // notas del canal 8
        ev(240, 0x88, 36, 0);
        ev(0, 0x3E, 90);                                    // running status: 0x88 nota 62... (no es nota-on) -> usar status explicito abajo
        ev(0, 0x8A, 62, 0);
        ev(480, 0x9A, 40, 90);
        ev(240, 0x8A, 40, 0);
        marker(480, "Main B");                              // 480 = lo que falta hasta el fin de Main A
        ev(0, 0x9A, 45, 80);
        ev(480, 0x8A, 45, 0);
        // Main B dura 1920: el EOT lleva el resto
        vint(tr, 1440); tr.write(0xFF); tr.write(0x2F); tr.write(0);
        ByteArrayOutputStream f = new ByteArrayOutputStream();
        f.writeBytes(new byte[]{'M', 'T', 'h', 'd', 0, 0, 0, 6, 0, 0, 0, 1, 0x01, (byte) 0xE0});
        byte[] t = tr.toByteArray();
        f.writeBytes(new byte[]{'M', 'T', 'r', 'k', (byte) (t.length >>> 24), (byte) (t.length >>> 16), (byte) (t.length >>> 8), (byte) t.length});
        f.writeBytes(t);
        // CASM: un CSEG compartido por Main A y Main B, y otro solo de Main B
        ByteArrayOutputStream cs1 = new ByteArrayOutputStream();
        chunk(cs1, "Sdec", "Main A,Main B".getBytes());
        chunk(cs1, "Ctab", ctab(8, 0)); chunk(cs1, "Ctab", ctab(10, 3)); chunk(cs1, "Ctab", ctab(11, 2));
        chunk(cs1, "Cntt", new byte[]{10, 3});
        ByteArrayOutputStream casm = new ByteArrayOutputStream();
        chunk(casm, "CSEG", cs1.toByteArray());
        chunk(f, "CASM", casm.toByteArray());
        chunk(f, "OTSc", new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9});
        chunk(f, "MDB ", new byte[]{9, 8, 7});
        chunk(f, "ZZZZ", new byte[]{42});
        return f.toByteArray();
    }

    static Sequence seq(byte[] b) throws Exception { return MidiSystem.getSequence(new ByteArrayInputStream(b)); }

    static byte[] tail(byte[] all, String tag) {
        // devuelve el bloque (tag+size+data) buscando despues de la pista
        int p = 14; int len = ((all[p + 4] & 255) << 24) | ((all[p + 5] & 255) << 16) | ((all[p + 6] & 255) << 8) | (all[p + 7] & 255);
        p += 8 + len;
        while (p + 8 <= all.length) {
            int n = ((all[p + 4] & 255) << 24) | ((all[p + 5] & 255) << 16) | ((all[p + 6] & 255) << 8) | (all[p + 7] & 255);
            if (new String(all, p, 4, StandardCharsets.ISO_8859_1).equals(tag)) return Arrays.copyOfRange(all, p, p + 8 + n);
            p += 8 + n;
        }
        return null;
    }

    public static void main(String[] a) throws Exception {
        byte[] orig = sample();

        // 1) abrir y guardar sin cambios = mismos bytes
        StyleProject p = StyleProject.parse(orig);
        eq(p.toBytes(), orig, "roundtrip sin cambios identico");
        ok(p.sectionNames().equals(Arrays.asList("Main A", "Main B")), "secciones leidas: " + p.sectionNames());
        ok(p.getTempo() == 120, "tempo 120");
        ok(p.getTimeSig()[0] == 4 && p.getTimeSig()[1] == 4, "compas 4/4");
        ok(p.getResolution() == 480, "resolucion 480");
        ok(p.getSectionBars("Main A") == 1 && p.getSectionBars("Main B") == 1, "longitud en compases A=" + p.getSectionBars("Main A") + " B=" + p.getSectionBars("Main B"));

        // 2) notas
        List<StyleProject.Note> na = p.getNotes("Main A", 8);
        ok(na.size() == 1 && na.get(0).key == 36 && na.get(0).dur == 240 && na.get(0).tick == 0, "nota canal 8 de Main A");
        List<StyleProject.Note> nb = p.getNotes("Main A", 10);
        ok(nb.size() == 1 && nb.get(0).key == 40 && nb.get(0).tick == 720, "nota canal 10 de Main A");

        // 3) validar con un lector MIDI independiente
        Sequence s0 = seq(orig), s1 = seq(p.toBytes());
        ok(s1.getTracks().length == 1 && s1.getResolution() == 480, "javax: 1 pista, 480");
        ok(s0.getTracks()[0].size() == s1.getTracks()[0].size(), "javax: mismos eventos");

        // 4) editar una seccion: lo demas queda igual
        byte[] mainABefore = p.toBytes();
        List<StyleProject.Note> nn = new ArrayList<>();
        nn.add(new StyleProject.Note(0, 120, 60, 100)); nn.add(new StyleProject.Note(480, 240, 64, 90));
        p.setNotes("Main B", 11, nn);
        byte[] ed = p.toBytes();
        StyleProject q = StyleProject.parse(ed);
        List<StyleProject.Note> got = q.getNotes("Main B", 11);
        ok(got.size() == 2 && got.get(0).key == 60 && got.get(1).tick == 480 && got.get(1).dur == 240, "notas guardadas y releidas");
        ok(q.getNotes("Main A", 10).size() == 1, "Main A intacta");
        eq(tail(ed, "OTSc"), tail(orig, "OTSc"), "OTSc igual byte por byte");
        eq(tail(ed, "MDB "), tail(orig, "MDB "), "MDB igual byte por byte");
        eq(tail(ed, "ZZZZ"), tail(orig, "ZZZZ"), "bloque desconocido igual");
        eq(tail(ed, "CASM"), tail(orig, "CASM"), "CASM igual si no se toco");
        ok(seq(ed).getTracks().length == 1, "javax lee el editado");

        // 5) deshacer / rehacer
        ok(p.canUndo(), "hay deshacer");
        p.undo();
        eq(p.toBytes(), orig, "deshacer vuelve al original");
        p.redo();
        eq(p.toBytes(), ed, "rehacer vuelve a lo editado");

        // 6) CASM por canal: se separa el CSEG compartido
        StyleProject c = StyleProject.parse(orig);
        byte[] before = c.getControl("Main A", 10);
        ok(before != null && before[21] == 3, "Ctab de bajo leido");
        byte[] mod = ctab(10, 2);
        c.setControl("Main B", 10, mod);
        ok(c.getControl("Main B", 10)[21] == 2, "Main B cambiada");
        ok(c.getControl("Main A", 10)[21] == 3, "Main A no cambia");
        ok(c.getControl("Main B", 11) != null && c.getControl("Main A", 11) != null, "los otros canales siguen en ambas");
        StyleProject c2 = StyleProject.parse(c.toBytes());
        ok(c2.getControl("Main B", 10)[21] == 2 && c2.getControl("Main A", 10)[21] == 3, "CASM releido");
        ok(c2.getCasm().sectionNames().containsAll(Arrays.asList("Main A", "Main B")), "CASM lista ambas");

        // 7) crear desde cero
        StyleProject n = StyleProject.createEmpty("Main A", 100, 3, 4, 2);
        byte[] nb2 = n.toBytes();
        Sequence ns = seq(nb2);
        ok(ns.getTracks().length == 1, "nuevo: javax lo lee");
        StyleProject r = StyleProject.parse(nb2);
        ok(r.sectionNames().equals(Arrays.asList("Main A")), "nuevo: seccion Main A");
        ok(r.getTempo() == 100 && r.getTimeSig()[0] == 3 && r.getTimeSig()[1] == 4, "nuevo: tempo y compas");
        ok(r.getSectionBars("Main A") == 2, "nuevo: 2 compases");
        for (int ch = 8; ch <= 15; ch++) ok(r.getControl("Main A", ch) != null, "nuevo: CASM canal " + ch);
        ok(r.getSetup(10).program == 33 && r.getSetup(8).bankMsb == 127 && r.getSetup(8).volume == 100, "nuevo: voces");
        eq(r.toBytes(), nb2, "nuevo: roundtrip identico");

        // 8) secciones: agregar en orden, copiar, borrar, deshacer
        n.addSection("Intro A", 1); n.addSection("Ending A", 1); n.addSection("Main B", 4); n.addSection("Fill In AA", 1);
        ok(n.sectionNames().equals(Arrays.asList("Intro A", "Main A", "Main B", "Fill In AA", "Ending A")), "orden canonico: " + n.sectionNames());
        List<StyleProject.Note> bd = new ArrayList<>(); bd.add(new StyleProject.Note(0, 60, 36, 100));
        n.setNotes("Main A", 8, bd);
        n.copySection("Main A", "Main C");
        StyleProject m = StyleProject.parse(n.toBytes());
        ok(m.getNotes("Main C", 8).size() == 1, "copiar seccion copia notas");
        ok(m.getControl("Main C", 10) != null, "copiar seccion copia CASM");
        n.removeSection("Main C");
        ok(!n.hasSection("Main C") && n.getCasm().sectionNames().indexOf("Main C") < 0, "borrar seccion y su CASM");
        n.undo();
        ok(n.hasSection("Main C"), "deshacer borrado");
        n.setSectionBars("Main A", 1);
        ok(n.getSectionBars("Main A") == 1, "recortar compases");
        n.setTempo(90); n.setTimeSig(6, 8);
        StyleProject t = StyleProject.parse(n.toBytes());
        ok(t.getTempo() == 90 && t.getTimeSig()[0] == 6 && t.getTimeSig()[1] == 8, "tempo y compas editados");
        ok(seq(n.toBytes()).getTracks().length == 1, "javax lee el estilo armado");

        // 9) voz y volumen
        StyleProject v = StyleProject.parse(orig);
        StyleProject.ChannelSetup cs = v.getSetup(10);
        ok(cs.program == 33 && cs.volume == 100, "setup leido");
        cs.program = 34; cs.volume = 80; cs.pan = 20;
        v.setSetup(10, cs);
        StyleProject v2 = StyleProject.parse(v.toBytes());
        ok(v2.getSetup(10).program == 34 && v2.getSetup(10).volume == 80 && v2.getSetup(10).pan == 20, "setup guardado");
        ok(v2.getNotes("Main A", 10).size() == 1, "las notas siguen");

        // 11) running status heredado a traves de un marcador: se reescribe sin perder notas
        tr = new ByteArrayOutputStream();
        ev(0, 0xFF, 0x51, 3, 0x07, 0xA1, 0x20);
        marker(0, "Main A");
        ev(0, 0x9A, 40, 90); ev(240, 0x8A, 40, 0);
        marker(1680, "Main B");
        ev(0, 45, 80);                     // sin status: hereda 0x8A (nota apagada key 45)
        ev(10, 0x9A, 47, 70); ev(100, 47, 0);
        vint(tr, 1000); tr.write(0xFF); tr.write(0x2F); tr.write(0);
        ByteArrayOutputStream f2 = new ByteArrayOutputStream();
        f2.writeBytes(new byte[]{'M', 'T', 'h', 'd', 0, 0, 0, 6, 0, 0, 0, 1, 0x01, (byte) 0xE0});
        byte[] t2 = tr.toByteArray();
        f2.writeBytes(new byte[]{'M', 'T', 'r', 'k', 0, 0, 0, (byte) t2.length});
        f2.writeBytes(t2);
        StyleProject rs = StyleProject.parse(f2.toByteArray());
        StyleProject rs2 = StyleProject.parse(rs.toBytes());
        ok(rs2.getNotes("Main B", 10).size() == 1 && rs2.getNotes("Main B", 10).get(0).key == 47, "running status heredado se conserva");
        ok(rs2.getNotes("Main A", 10).size() == 1, "Main A con running status");

        // 10) estado vacio / errores
        try { StyleProject.parse(new byte[]{1, 2, 3}); ok(false, "debe rechazar basura"); } catch (IOException e) { ok(true, ""); }

        System.out.println(checks + " comprobaciones, " + fails + " fallas");
        if (fails > 0) System.exit(1);
    }
}
