import net.duceng.xmidi.util.ChordDetector;
public class ChordDetectorTest {
  static int fails=0;
  static void t(String name,int mode,String expect,int... n){
    ChordDetector.Result r=ChordDetector.detect(n,mode);
    String got=r==null?"null":r.toString();
    boolean ok=got.equals(expect);
    if(!ok)fails++;
    System.out.println((ok?"OK   ":"FALLA")+" "+name+" -> "+got+(ok?"":"  (esperado "+expect+")"));
  }
  public static void main(String[] a){
    int S=ChordDetector.SINGLE,F=ChordDetector.FINGERED,B=ChordDetector.FINGERED_ON_BASS,M=ChordDetector.MULTI,K=ChordDetector.FULL;
    // Single Finger (C4=48)
    t("SF C",S,"CMaj",48);
    t("SF Cm (C+Bb)",S,"Cm",48,46);
    t("SF C7 (C+B)",S,"C7",48,47);
    t("SF Cm7 (C+B+Bb)",S,"Cm7",48,47,46);
    t("SF Dm (D+C#)",S,"Dm",50,49);
    t("SF D7 (D+C)",S,"D7",50,48);
    t("SF triada no es single",S,"null",48,52,55);
    // Fingered
    t("F C",F,"CMaj",48,52,55);
    t("F Cm",F,"Cm",48,51,55);
    t("F C7",F,"C7",48,52,55,58);
    t("F Cm7",F,"Cm7",48,51,55,58);
    t("F Cmaj7",F,"CMaj7",48,52,55,59);
    t("F Csus4",F,"Csus4",48,53,55);
    t("F Cdim",F,"Cdim",48,51,54);
    t("F Caug",F,"Caug",48,52,56);
    t("F C6 (C grave)",F,"CMaj6",48,52,55,57);
    t("F Am7 (A grave)",F,"Am7",45,48,52,55);
    t("F inversion C (E G C)",F,"CMaj",52,55,60);
    t("F inversion Cm (G C Eb)",F,"Cm",55,60,63);
    t("F C7 sin quinta",F,"C7",48,52,58);
    t("F Cdim7",F,"Cdim7",48,51,54,57);
    t("F C+G = 1+5",F,"C1+5",48,55);
    t("F una nota",F,"CMaj",48);
    t("F duplicadas octavas",F,"CMaj",36,48,52,55,60);
    t("F Dm7b5",F,"Dm7b5",50,53,56,60);
    // Fingered on Bass
    t("FoB C/E",B,"CMaj/E",52,55,60);
    t("FoB C normal",B,"CMaj",48,52,55);
    t("FoB Am7",B,"Am7",45,48,52,55);
    t("FoB C/G",B,"CMaj/G",43,48,52);
    t("FoB Cm/Eb",B,"Cm/bE",51,55,60);
    // Multi
    t("Multi single Cm",M,"Cm",48,46);
    t("Multi fingered C7",M,"C7",48,52,55,58);
    t("Multi 1 nota",M,"CMaj",48);
    // Full keyboard
    t("Full 2 notas no",K,"null",48,55);
    t("Full G7",K,"G7",43,47,50,53);
    // vacio
    t("vacio",F,"null");
    System.out.println(fails==0?"TODAS BIEN":"FALLAS: "+fails);
  }
}
