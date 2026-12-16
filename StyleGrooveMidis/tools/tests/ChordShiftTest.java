import net.duceng.xmidi.util.ChordShift;
import net.duceng.xmidi.util.Chords;
public class ChordShiftTest {
  static int fails = 0;
  static void eq(String n, Object got, Object exp) {
    boolean ok = String.valueOf(got).equals(String.valueOf(exp));
    if (!ok) fails++;
    System.out.println((ok ? "OK   " : "FALLA") + " " + n + " -> " + got + (ok ? "" : "  (esperado " + exp + ")"));
  }
  public static void main(String[] a) {
    Chords g = new Chords();
    // Dm7 (D=2, tipo m7=10) +2 -> Em7, y de vuelta a 0 -> Dm7
    Chords.Chord dm7 = g.getChordTyped(2, 10);
    eq("Dm7 nombre", dm7.name, "DDm7".replace("DDm7", "Dm7"));
    Chords.Chord em7 = ChordShift.shift(g, dm7, 2);
    eq("Dm7 +2", em7.name, "Em7");
    eq("Dm7 +2 ida y vuelta", ChordShift.shift(g, em7, -2).name, "Dm7");
    eq("Dm7 tipo conservado", em7.type, 10);
    // acorde de familia (id < 48): Am (id 21) +3 -> Cm
    Chords.Chord am = g.getChord(21);
    eq("Am +3", ChordShift.shift(g, am, 3).name, "Cm");
    eq("A7 (id 33) +5", ChordShift.shift(g, g.getChord(33), 5).name, "D7");
    eq("G -1 pasa de octava: C -1", ChordShift.shift(g, g.getChord(0), -1).name, "B");
    // bajo distinto
    Chords.Chord ce = ChordShift.withBass(g, g.getChord(0), 4);
    eq("C/E nombre", ce.name, "C/E");
    eq("C/E bass", ce.bass, 4);
    Chords.Chord de = ChordShift.shift(g, ce, 2);
    eq("C/E +2", de.name, "D/bG".replace("bG", "#F"));
    eq("C/E +2 bass", de.bass, 6);
    eq("C/E original intacto", ce.name + ce.bass, "C/E4");
    eq("quitar bajo", ChordShift.withBass(g, ce, -1).name, "C");
    // encode/decode con bajo
    Chords.Chord back = g.decode(Chords.encode(ce));
    eq("decode C/E", back.name + back.bass, "C/E4");
    Chords.Chord t = ChordShift.withBass(g, g.getChordTyped(2, 10), 5);
    Chords.Chord t2 = g.decode(Chords.encode(t));
    eq("decode Dm7/F", t2.name + t2.bass + t2.type, "Dm7/F510");
    eq("decode sin bajo igual que antes", g.decode(Chords.encode(g.getChordTyped(7, 19))).name, "G7");
    eq("encode sin bajo", Chords.encode(g.getChord(5)), 5);
    // dim7 corregido
    eq("dim7", java.util.Arrays.toString(Chords.CBASES[18]), "[0, 3, 6, 9]");
    // signed
    eq("signed 0", ChordShift.signed(0), 0);
    eq("signed 2", ChordShift.signed(2), 2);
    eq("signed 6", ChordShift.signed(6), 6);
    eq("signed 7", ChordShift.signed(7), -5);
    eq("signed 11", ChordShift.signed(11), -1);
    // piano
    ChordShift.NoteMap m = new ChordShift.NoteMap();
    eq("piano C4 +2 = D4", m.on(60, 2), 62);
    eq("piano suelta lo que sono", m.off(60), 62);
    eq("piano cambia transporte con tecla pulsada", m.on(60, 2) + "," + m.on(64, -1) + "," + m.off(60) + "," + m.off(64), "62,63,62,63");
    eq("piano tope 127", m.on(126, 5), 127);
    eq("piano tope 0", m.on(1, -5), 0);
    eq("piano off sin on", m.off(50), 50);
    System.out.println(fails == 0 ? "TODAS PASAN" : fails + " FALLAS");
    if (fails != 0) System.exit(1);
  }
}
