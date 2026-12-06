package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes8.dex */
public final class III_psy_xmin {
    float[] l = new float[22];
    float[][] s = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 13, 3);

    public void assign(III_psy_xmin iii_psy_xmin) {
        System.arraycopy(iii_psy_xmin.l, 0, this.l, 0, 22);
        for (int i = 0; i < 13; i++) {
            for (int j = 0; j < 3; j++) {
                this.s[i][j] = iii_psy_xmin.s[i][j];
            }
        }
    }
}
