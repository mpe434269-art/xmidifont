import net.duceng.midi.MidiInParser;
public class MidiInParserTest {
  static StringBuilder sb=new StringBuilder();
  static MidiInParser p=new MidiInParser(new MidiInParser.Listener(){
    public void noteOn(int c,int n,int v){sb.append("on"+c+":"+n+":"+v+" ");}
    public void noteOff(int c,int n){sb.append("off"+c+":"+n+" ");}
    public void controller(int c,int cc,int v){sb.append("cc"+c+":"+cc+":"+v+" ");}
    public void pitchBend(int c,int v){sb.append("pb"+c+":"+v+" ");}
    public void program(int c,int v){sb.append("pr"+c+":"+v+" ");}
  });
  static int fails=0;
  static void t(String name,String exp,int... b){
    sb.setLength(0); byte[] d=new byte[b.length]; for(int i=0;i<b.length;i++)d[i]=(byte)b[i];
    p.reset(); p.feed(d,0,d.length);
    String g=sb.toString().trim(); boolean ok=g.equals(exp); if(!ok)fails++;
    System.out.println((ok?"OK   ":"FALLA")+" "+name+" -> "+g+(ok?"":"  (esperado "+exp+")"));
  }
  public static void main(String[] a){
    t("note on/off","on0:60:100 off0:60",0x90,60,100,0x80,60,0);
    t("running status","on0:60:100 on0:64:90 off0:60",0x90,60,100,64,90,60,0);
    t("vel 0 = off","on0:60:100 off0:60",0x90,60,100,0x90,60,0);
    t("varios en paquete","on1:60:100 cc1:64:127 pb1:8192",0x91,60,100,0xB1,64,127,0xE1,0,64);
    t("tiempo real intercalado","on0:60:100 on0:62:80",0x90,60,0xF8,100,62,0xFE,80);
    t("sysex ignorado","on0:60:100",0xF0,1,2,3,0xF7,0x90,60,100);
    t("datos sin status","",60,100);
    t("program change","pr0:5 on0:60:1",0xC0,5,0x90,60,1);
    t("running tras program","pr0:5 pr0:6",0xC0,5,6);
    t("sistema comun corta running","on0:60:100",0x90,60,100,0xF2,1,2,64,90);
    t("aftertouch canal ignorado","on0:60:100",0xD0,50,0x90,60,100);
    t("mod wheel","cc0:1:50",0xB0,1,50);
    // partido en dos paquetes
    sb.setLength(0); p.reset(); p.feed(new byte[]{(byte)0x90,60},0,2); p.feed(new byte[]{100},0,1);
    boolean ok=sb.toString().trim().equals("on0:60:100"); if(!ok)fails++; System.out.println((ok?"OK   ":"FALLA")+" partido en 2 paquetes -> "+sb);
    p.feed(null,0,0);
    System.out.println(fails==0?"TODAS BIEN":"FALLAS: "+fails);
  }
}
