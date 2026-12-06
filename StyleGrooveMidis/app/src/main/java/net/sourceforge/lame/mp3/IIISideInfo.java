package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes8.dex */
public class IIISideInfo {
    int main_data_begin;
    int private_bits;
    int resvDrain_post;
    int resvDrain_pre;
    GrInfo[][] tt = (GrInfo[][]) Array.newInstance((Class<?>) GrInfo.class, 2, 2);
    int[][] scfsi = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 4);

    public IIISideInfo() {
        for (int gr = 0; gr < 2; gr++) {
            for (int ch = 0; ch < 2; ch++) {
                this.tt[gr][ch] = new GrInfo();
            }
        }
    }
}
