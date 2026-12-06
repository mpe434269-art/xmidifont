package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public class HuffCodeTab {
    final int[] hlen;
    final int linmax;
    final int[] table;
    final int xlen;

    public HuffCodeTab(int len, int max, int[] tab, int[] hl) {
        this.xlen = len;
        this.linmax = max;
        this.table = tab;
        this.hlen = hl;
    }
}
