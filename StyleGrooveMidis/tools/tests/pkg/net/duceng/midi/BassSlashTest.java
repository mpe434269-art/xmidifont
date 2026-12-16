package net.duceng.midi;
import net.duceng.xmidi.util.*;
public class BassSlashTest {
  static int fails=0;
  static void eq(String n,int got,int exp){boolean ok=got==exp;if(!ok)fails++;System.out.println((ok?"OK   ":"FALLA")+" "+n+" -> "+got+(ok?"":" (esperado "+exp+")"));}
  public static void main(String[] a){
    Chords g=new Chords();
    StyControl bass=StyControl.defaultFor(10);      // bajo: tabla Bass (3) => bassOn
    StyControl chordTrk=StyControl.defaultFor(11);  // acordes: sin bajo distinto
    Chords.Chord c=g.getChord(0);
    Chords.Chord ce=ChordShift.withBass(g,c,4);
    eq("C normal, nota C1(36)",StySection.transposeNote(36,bass,c),36);
    eq("C/E, nota C1 -> E1(40)",StySection.transposeNote(36,bass,ce),40);
    eq("C/E, nota G1(43) no cambia",StySection.transposeNote(43,bass,ce),43);
    eq("C/G, nota C1 -> G0(31)",StySection.transposeNote(36,bass,ChordShift.withBass(g,c,7)),31);
    eq("C/E en pista de acordes no cambia",StySection.transposeNote(60,chordTrk,ce),StySection.transposeNote(60,chordTrk,c));
    Chords.Chord dm7=g.getChordTyped(2,10);
    eq("Dm7 raiz en bajo",StySection.transposeNote(36,bass,dm7)%12,2);
    eq("Dm7/G raiz -> G",StySection.transposeNote(36,bass,ChordShift.withBass(g,dm7,7))%12,7);
    System.out.println(fails==0?"TODAS PASAN":fails+" FALLAS");
    if(fails!=0)System.exit(1);
  }
}
