package net.duceng.midi;
import java.io.*; import java.nio.file.*; import java.util.*;
/** Lee el chunk OTSc de .PRS/.STY reales (carpeta como argumento) y comprueba canal->parte y ON/OFF. */
public class OtsRealTest {
  public static void main(String[] a) throws Exception {
    int files=0, bad=0, unmapped=0, voices=0;
    TreeSet<String> miss=new TreeSet<>();
    File[] fs=new File(a[0]).listFiles(); Arrays.sort(fs);
    for (File f: fs) {
      byte[] b=Files.readAllBytes(f.toPath());
      int p=14, s=-1, e=-1;
      while (p+8<=b.length) {
        String id=new String(b,p,4,"ISO-8859-1"); int l=((b[p+4]&255)<<24)|((b[p+5]&255)<<16)|((b[p+6]&255)<<8)|(b[p+7]&255);
        if (id.equals("OTSc")) { s=p+8; e=p+8+l; }
        p+=8+l;
      }
      if (s<0) { System.out.println("sin OTSc: "+f.getName()); continue; }
      files++;
      List<OtsReader.Ots> l=OtsReader.parse(b,s,e);
      StringBuilder sb=new StringBuilder();
      if (l.size()!=4) { bad++; System.out.println("FALLA "+f.getName()+" OTS="+l.size()); }
      for (OtsReader.Ots o: l) {
        for (int c=0;c<4;c++) {
          OtsReader.Part pt=o.part(c);
          if (!pt.hasVoice()||pt.on<0) { bad++; System.out.println("FALLA "+f.getName()+" canal "+c+" sin voz/ON"); }
          voices++;
          int[] v=YamahaVoices.toSynth(pt.msb<0?0:pt.msb, pt.lsb<0?0:pt.lsb, pt.prog, null, 11);
          if (v==null||v.length<3) { unmapped++; miss.add(pt.msb+"/"+pt.lsb+"/"+pt.prog); }
        }
        if (o.part(2).on!=0) { bad++; System.out.println("FALLA "+f.getName()+" Left encendido"); }
        sb.append(o.part(0).on).append(o.part(1).on).append(o.part(3).on).append(' ');
      }
      System.out.println("OK "+f.getName()+"  R1R2R3 por OTS: "+sb);
    }
    System.out.println("archivos con OTS="+files+" voces="+voices+" fallas="+bad+" sin traducir="+unmapped+" "+miss);
    if (bad!=0) System.exit(1);
  }
}
