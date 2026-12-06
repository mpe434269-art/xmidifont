package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public final class ScaleFac {
    int[] l;
    int[] psfb12;
    int[] psfb21;
    int[] s;

    public ScaleFac() {
        this.l = new int[23];
        this.s = new int[14];
        this.psfb21 = new int[7];
        this.psfb12 = new int[7];
    }

    public ScaleFac(int[] arrL, int[] arrS, int[] arr21, int[] arr12) {
        this.l = new int[23];
        this.s = new int[14];
        this.psfb21 = new int[7];
        this.psfb12 = new int[7];
        System.arraycopy(arrL, 0, this.l, 0, Math.min(arrL.length, this.l.length));
        System.arraycopy(arrS, 0, this.s, 0, Math.min(arrS.length, this.s.length));
        System.arraycopy(arr21, 0, this.psfb21, 0, Math.min(arr21.length, this.psfb21.length));
        System.arraycopy(arr12, 0, this.psfb12, 0, Math.min(arr12.length, this.psfb12.length));
    }
}
