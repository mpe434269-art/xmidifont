package net.sourceforge.lame.mpg;

import java.lang.reflect.Array;
import net.duceng.xsynth.Synth;
import net.sourceforge.lame.mp3.Encoder;
import net.sourceforge.lame.mp3.Lame;
import net.sourceforge.lame.mp3.LameInternalFlags;

/* JADX INFO: loaded from: classes3.dex */
public class Layer3 {
    private float COS6_1;
    private float COS6_2;
    private Common common;
    private static final int[][] slen = {new int[]{0, 0, 0, 0, 3, 1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4}, new int[]{0, 1, 2, 3, 0, 1, 2, 3, 1, 2, 3, 1, 2, 3, 2, 3}};
    private static final int[][][] stab = {new int[][]{new int[]{6, 5, 5, 5}, new int[]{6, 5, 7, 3}, new int[]{11, 10, 0, 0}, new int[]{7, 7, 7, 0}, new int[]{6, 6, 6, 3}, new int[]{8, 8, 5, 0}}, new int[][]{new int[]{9, 9, 9, 9}, new int[]{9, 9, 12, 6}, new int[]{18, 18, 0, 0}, new int[]{12, 12, 12, 0}, new int[]{12, 9, 9, 6}, new int[]{15, 12, 9, 0}}, new int[][]{new int[]{6, 9, 9, 9}, new int[]{6, 9, 12, 6}, new int[]{15, 18, 0, 0}, new int[]{6, 15, 12, 0}, new int[]{6, 12, 9, 6}, new int[]{6, 18, 9, 0}}};
    private static final int[] pretab1 = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 3, 3, 3, 2, 0};
    private static final int[] pretab2 = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    private static bandInfoStruct[] bandInfo = {new bandInfoStruct(new short[]{0, 4, 8, 12, 16, 20, 24, 30, 36, 44, 52, 62, 74, 90, 110, 134, 162, 196, 238, 288, 342, 418, 576}, new short[]{4, 4, 4, 4, 4, 4, 6, 6, 8, 8, 10, 12, 16, 20, 24, 28, 34, 42, 50, 54, 76, 158}, new short[]{0, 12, 24, 36, 48, 66, 90, 120, 156, 198, 252, 318, 408, 576}, new short[]{4, 4, 4, 4, 6, 8, 10, 12, 14, 18, 22, 30, 56}), new bandInfoStruct(new short[]{0, 4, 8, 12, 16, 20, 24, 30, 36, 42, 50, 60, 72, 88, 106, 128, 156, 190, 230, 276, 330, 384, 576}, new short[]{4, 4, 4, 4, 4, 4, 6, 6, 6, 8, 10, 12, 16, 18, 22, 28, 34, 40, 46, 54, 54, 192}, new short[]{0, 12, 24, 36, 48, 66, 84, 114, 150, 192, 240, 300, 378, 576}, new short[]{4, 4, 4, 4, 6, 6, 10, 12, 14, 16, 20, 26, 66}), new bandInfoStruct(new short[]{0, 4, 8, 12, 16, 20, 24, 30, 36, 44, 54, 66, 82, 102, 126, 156, 194, 240, 296, 364, 448, 550, 576}, new short[]{4, 4, 4, 4, 4, 4, 6, 6, 8, 10, 12, 16, 20, 24, 30, 38, 46, 56, 68, 84, 102, 26}, new short[]{0, 12, 24, 36, 48, 66, 90, 126, 174, 234, 312, 414, 540, 576}, new short[]{4, 4, 4, 4, 6, 8, 12, 16, 20, 26, 34, 42, 12}), new bandInfoStruct(new short[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, 116, 140, 168, 200, 238, 284, 336, 396, 464, 522, 576}, new short[]{6, 6, 6, 6, 6, 6, 8, 10, 12, 14, 16, 20, 24, 28, 32, 38, 46, 52, 60, 68, 58, 54}, new short[]{0, 12, 24, 36, 54, 72, 96, 126, 168, 222, 300, 396, 522, 576}, new short[]{4, 4, 4, 6, 6, 8, 10, 14, 18, 26, 32, 42, 18}), new bandInfoStruct(new short[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, 114, 136, 162, 194, 232, 278, 332, 394, 464, 540, 576}, new short[]{6, 6, 6, 6, 6, 6, 8, 10, 12, 14, 16, 18, 22, 26, 32, 38, 46, 54, 62, 70, 76, 36}, new short[]{0, 12, 24, 36, 54, 78, 108, 144, 186, 240, 312, 408, 540, 576}, new short[]{4, 4, 4, 6, 8, 10, 12, 14, 18, 24, 32, 44, 12}), new bandInfoStruct(new short[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, 116, 140, 168, 200, 238, 284, 336, 396, 464, 522, 576}, new short[]{6, 6, 6, 6, 6, 6, 8, 10, 12, 14, 16, 20, 24, 28, 32, 38, 46, 52, 60, 68, 58, 54}, new short[]{0, 12, 24, 36, 54, 78, 108, 144, 186, 240, 312, 402, 522, 576}, new short[]{4, 4, 4, 6, 8, 10, 12, 14, 18, 24, 30, 40, 18}), new bandInfoStruct(new short[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, 116, 140, 168, 200, 238, 284, 336, 396, 464, 522, 576}, new short[]{6, 6, 6, 6, 6, 6, 8, 10, 12, 14, 16, 20, 24, 28, 32, 38, 46, 52, 60, 68, 58, 54}, new short[]{0, 12, 24, 36, 54, 78, 108, 144, 186, 240, 312, 402, 522, 576}, new short[]{4, 4, 4, 6, 8, 10, 12, 14, 18, 24, 30, 40, 18}), new bandInfoStruct(new short[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, 116, 140, 168, 200, 238, 284, 336, 396, 464, 522, 576}, new short[]{6, 6, 6, 6, 6, 6, 8, 10, 12, 14, 16, 20, 24, 28, 32, 38, 46, 52, 60, 68, 58, 54}, new short[]{0, 12, 24, 36, 54, 78, 108, 144, 186, 240, 312, 402, 522, 576}, new short[]{4, 4, 4, 6, 8, 10, 12, 14, 18, 24, 30, 40, 18}), new bandInfoStruct(new short[]{0, 12, 24, 36, 48, 60, 72, 88, 108, 132, 160, 192, 232, 280, 336, 400, 476, 566, 568, 570, 572, 574, 576}, new short[]{12, 12, 12, 12, 12, 12, 16, 20, 24, 28, 32, 40, 48, 56, 64, 76, 90, 2, 2, 2, 2, 2}, new short[]{0, 24, 48, 72, 108, 156, 216, 288, 372, 480, 486, 492, 498, 576}, new short[]{8, 8, 8, 12, 16, 20, 24, 28, 36, 2, 2, 2, 26})};
    private static double[] Ci = {-0.6d, -0.535d, -0.33d, -0.185d, -0.095d, -0.041d, -0.0142d, -0.0037d};
    private static int[] len = {36, 36, 12, 36};
    private float[] ispow = new float[8207];
    private float[] aa_ca = new float[8];
    private float[] aa_cs = new float[8];
    private float[][] COS1 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 12, 6);
    private float[][] win = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 36);
    private float[][] win1 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 36);
    private float[] gainpow2 = new float[378];
    private float[] COS9 = new float[9];
    private float[] tfcos36 = new float[9];
    private float[] tfcos12 = new float[3];
    private int[][] longLimit = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 9, 23);
    private int[][] shortLimit = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 9, 14);
    private int[][] mapbuf0 = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 9, 152);
    private int[][] mapbuf1 = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 9, 156);
    private int[][] mapbuf2 = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 9, 44);
    private int[][][] map = (int[][][]) Array.newInstance((Class<?>) int[].class, 9, 3);
    private int[][] mapend = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 9, 3);
    private int[] n_slen2 = new int[512];
    private int[] i_slen2 = new int[256];
    private float[] tan1_1 = new float[16];
    private float[] tan2_1 = new float[16];
    private float[] tan1_2 = new float[16];
    private float[] tan2_2 = new float[16];
    private float[][] pow1_1 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, 16);
    private float[][] pow2_1 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, 16);
    private float[][] pow1_2 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, 16);
    private float[][] pow2_2 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, 16);
    private MPG123.III_sideinfo sideinfo = new MPG123.III_sideinfo();
    private float[][] hybridIn = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, Encoder.ENCDELAY);
    private float[][] hybridOut = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, Encoder.ENCDELAY);

    public Layer3(Common c) {
        this.common = c;
    }

    private int get1bit(MPGLib.mpstr_tag mp) {
        int rval = (mp.wordpointer[mp.wordpointerPos] & 255) << mp.bitindex;
        mp.bitindex++;
        mp.wordpointerPos += mp.bitindex >> 3;
        mp.bitindex &= 7;
        return (rval & 255) >> 7;
    }

    public void init_layer3(int down_sample_sblimit) {
        double d;
        double d2;
        for (int i = -256; i < 122; i++) {
            this.gainpow2[i + 256] = (float) Math.pow(2.0d, ((double) (i + 210)) * (-0.25d));
        }
        for (int i2 = 0; i2 < 8207; i2++) {
            this.ispow[i2] = (float) Math.pow(i2, 1.3333333333333333d);
        }
        for (int i3 = 0; i3 < 8; i3++) {
            double sq = Math.sqrt((Ci[i3] * Ci[i3]) + 1.0d);
            this.aa_cs[i3] = (float) (1.0d / sq);
            this.aa_ca[i3] = (float) (Ci[i3] / sq);
        }
        int i4 = 0;
        while (true) {
            d = 3.141592653589793d;
            d2 = 0.5d;
            if (i4 >= 18) {
                break;
            }
            float[] fArr = this.win[0];
            float[] fArr2 = this.win[1];
            float fSin = (float) ((Math.sin(((double) (((i4 + 0) * 2) + 1)) * 0.04363323129985824d) * 0.5d) / Math.cos((((double) (((i4 + 0) * 2) + 19)) * 3.141592653589793d) / 72.0d));
            fArr2[i4] = fSin;
            fArr[i4] = fSin;
            float fSin2 = (float) ((Math.sin(((double) (((i4 + 18) * 2) + 1)) * 0.04363323129985824d) * 0.5d) / Math.cos((((double) (((i4 + 18) * 2) + 19)) * 3.141592653589793d) / 72.0d));
            this.win[3][i4 + 18] = fSin2;
            this.win[0][i4 + 18] = fSin2;
            i4++;
        }
        for (int i5 = 0; i5 < 6; i5++) {
            this.win[1][i5 + 18] = (float) (0.5d / Math.cos((((double) (((i5 + 18) * 2) + 19)) * 3.141592653589793d) / 72.0d));
            this.win[3][i5 + 12] = (float) (0.5d / Math.cos((((double) (((i5 + 12) * 2) + 19)) * 3.141592653589793d) / 72.0d));
            this.win[1][i5 + 24] = (float) ((Math.sin(((double) ((i5 * 2) + 13)) * 0.1308996938995747d) * 0.5d) / Math.cos((((double) (((i5 + 24) * 2) + 19)) * 3.141592653589793d) / 72.0d));
            this.win[3][i5] = 0.0f;
            this.win[1][i5 + 30] = 0.0f;
            this.win[3][i5 + 6] = (float) ((Math.sin(((double) ((i5 * 2) + 1)) * 0.1308996938995747d) * 0.5d) / Math.cos((((double) (((i5 + 6) * 2) + 19)) * 3.141592653589793d) / 72.0d));
        }
        for (int i6 = 0; i6 < 9; i6++) {
            this.COS9[i6] = (float) Math.cos(((double) i6) * 0.17453292519943295d);
        }
        for (int i7 = 0; i7 < 9; i7++) {
            this.tfcos36[i7] = (float) (0.5d / Math.cos((((double) ((i7 * 2) + 1)) * 3.141592653589793d) / 36.0d));
        }
        for (int i8 = 0; i8 < 3; i8++) {
            this.tfcos12[i8] = (float) (0.5d / Math.cos((((double) ((i8 * 2) + 1)) * 3.141592653589793d) / 12.0d));
        }
        this.COS6_1 = (float) Math.cos(0.5235987755982988d);
        this.COS6_2 = (float) Math.cos(1.0471975511965976d);
        for (int i9 = 0; i9 < 12; i9++) {
            this.win[2][i9] = (float) ((Math.sin(((double) ((i9 * 2) + 1)) * 0.1308996938995747d) * 0.5d) / Math.cos((((double) ((i9 * 2) + 7)) * 3.141592653589793d) / 24.0d));
            for (int j = 0; j < 6; j++) {
                this.COS1[i9][j] = (float) Math.cos(((double) (((i9 * 2) + 7) * ((j * 2) + 1))) * 0.1308996938995747d);
            }
        }
        for (int j2 = 0; j2 < 4; j2++) {
            for (int i10 = 0; i10 < len[j2]; i10 += 2) {
                this.win1[j2][i10] = this.win[j2][i10];
            }
            for (int i11 = 1; i11 < len[j2]; i11 += 2) {
                this.win1[j2][i11] = -this.win[j2][i11];
            }
        }
        int i12 = 0;
        while (i12 < 16) {
            double t = Math.tan((((double) i12) * d) / 12.0d);
            double d3 = 1.0d;
            this.tan1_1[i12] = (float) (t / (t + 1.0d));
            this.tan2_1[i12] = (float) (1.0d / (t + 1.0d));
            this.tan1_2[i12] = (float) ((t * 1.4142135623730951d) / (t + 1.0d));
            this.tan2_2[i12] = (float) (1.4142135623730951d / (t + 1.0d));
            int j3 = 0;
            while (j3 < 2) {
                double t2 = t;
                double base = Math.pow(2.0d, (((double) j3) + d3) * (-0.25d));
                double p1 = 1.0d;
                double p2 = 1.0d;
                if (i12 <= 0) {
                    d3 = 1.0d;
                } else if ((i12 & 1) != 0) {
                    d3 = 1.0d;
                    p1 = Math.pow(base, (((double) i12) + 1.0d) * d2);
                } else {
                    d3 = 1.0d;
                    p2 = Math.pow(base, ((double) i12) * d2);
                }
                double p3 = p1;
                double p4 = p2;
                this.pow1_1[j3][i12] = (float) p3;
                this.pow2_1[j3][i12] = (float) p4;
                int j4 = j3;
                this.pow1_2[j3][i12] = (float) (p3 * 1.4142135623730951d);
                this.pow2_2[j4][i12] = (float) (p4 * 1.4142135623730951d);
                j3 = j4 + 1;
                t = t2;
                d2 = 0.5d;
            }
            i12++;
            d = 3.141592653589793d;
            d2 = 0.5d;
        }
        for (int j5 = 0; j5 < 9; j5++) {
            bandInfoStruct bi = bandInfo[j5];
            this.map[j5][0] = this.mapbuf0[j5];
            int mp = 0;
            int bdf = 0;
            int i13 = 0;
            int cb = 0;
            while (cb < 8) {
                int mp2 = mp + 1;
                this.map[j5][0][mp] = bi.longDiff[bdf] >> 1;
                int mp3 = mp2 + 1;
                this.map[j5][0][mp2] = i13;
                int mp4 = mp3 + 1;
                this.map[j5][0][mp3] = 3;
                this.map[j5][0][mp4] = cb;
                cb++;
                i13 += bi.longDiff[bdf];
                mp = mp4 + 1;
                bdf++;
            }
            int bdf2 = 3;
            int cb2 = 3;
            while (cb2 < 13) {
                int bdf3 = bdf2 + 1;
                int l = bi.shortDiff[bdf2] >> 1;
                int lwin = 0;
                while (lwin < 3) {
                    int mp5 = mp + 1;
                    this.map[j5][0][mp] = l;
                    int mp6 = mp5 + 1;
                    this.map[j5][0][mp5] = i13 + lwin;
                    int mp7 = mp6 + 1;
                    this.map[j5][0][mp6] = lwin;
                    this.map[j5][0][mp7] = cb2;
                    lwin++;
                    mp = mp7 + 1;
                }
                int mp8 = l * 6;
                i13 += mp8;
                cb2++;
                bdf2 = bdf3;
            }
            this.mapend[j5][0] = mp;
            this.map[j5][1] = this.mapbuf1[j5];
            int mp9 = 0;
            int bdf4 = 0;
            int i14 = 0;
            int cb3 = 0;
            while (cb3 < 13) {
                int bdf5 = bdf4 + 1;
                int mp10 = 1;
                int l2 = bi.shortDiff[bdf4] >> 1;
                int lwin2 = 0;
                while (lwin2 < 3) {
                    int mp11 = mp9 + 1;
                    this.map[j5][mp10][mp9] = l2;
                    int mp12 = mp11 + 1;
                    this.map[j5][mp10][mp11] = i14 + lwin2;
                    int mp13 = mp12 + 1;
                    this.map[j5][mp10][mp12] = lwin2;
                    this.map[j5][mp10][mp13] = cb3;
                    lwin2++;
                    mp9 = mp13 + 1;
                    mp10 = 1;
                }
                int mp14 = l2 * 6;
                i14 += mp14;
                cb3++;
                bdf4 = bdf5;
            }
            this.mapend[j5][1] = mp9;
            this.map[j5][2] = this.mapbuf2[j5];
            int mp15 = 0;
            int mp16 = 0;
            int cb4 = 0;
            while (cb4 < 22) {
                int mp17 = mp15 + 1;
                int bdf6 = mp16 + 1;
                this.map[j5][2][mp15] = bi.longDiff[mp16] >> 1;
                this.map[j5][2][mp17] = cb4;
                cb4++;
                mp15 = mp17 + 1;
                mp16 = bdf6;
            }
            this.mapend[j5][2] = mp15;
        }
        for (int j6 = 0; j6 < 9; j6++) {
            for (int i15 = 0; i15 < 23; i15++) {
                this.longLimit[j6][i15] = (((bandInfo[j6].longIdx[i15] - 1) + 8) / 18) + 1;
                if (this.longLimit[j6][i15] > down_sample_sblimit) {
                    this.longLimit[j6][i15] = down_sample_sblimit;
                }
            }
            for (int i16 = 0; i16 < 14; i16++) {
                this.shortLimit[j6][i16] = ((bandInfo[j6].shortIdx[i16] - 1) / 18) + 1;
                if (this.shortLimit[j6][i16] > down_sample_sblimit) {
                    this.shortLimit[j6][i16] = down_sample_sblimit;
                }
            }
        }
        for (int i17 = 0; i17 < 5; i17++) {
            for (int j7 = 0; j7 < 6; j7++) {
                for (int k = 0; k < 6; k++) {
                    int n = (j7 * 6) + k + (i17 * 36);
                    this.i_slen2[n] = (j7 << 3) | i17 | (k << 6) | 12288;
                }
            }
        }
        int i18 = 0;
        while (true) {
            int i19 = 4;
            if (i18 >= 4) {
                break;
            }
            int j8 = 0;
            while (j8 < i19) {
                int k2 = 0;
                while (k2 < i19) {
                    int n2 = (j8 * 4) + k2 + (i18 * 16);
                    this.i_slen2[n2 + 180] = (j8 << 3) | i18 | (k2 << 6) | 16384;
                    k2++;
                    i19 = 4;
                }
                j8++;
                i19 = 4;
            }
            i18++;
        }
        for (int i20 = 0; i20 < 4; i20++) {
            for (int j9 = 0; j9 < 3; j9++) {
                int n3 = (i20 * 3) + j9;
                this.i_slen2[n3 + 244] = (j9 << 3) | i20 | 20480;
                this.n_slen2[n3 + Lame.V0] = (j9 << 3) | i20 | 8192 | 32768;
            }
        }
        for (int i21 = 0; i21 < 5; i21++) {
            for (int j10 = 0; j10 < 5; j10++) {
                int k3 = 0;
                while (true) {
                    if (k3 < 4) {
                        int l3 = 0;
                        for (int i22 = 4; l3 < i22; i22 = 4) {
                            int n4 = (k3 * 4) + l3 + (j10 * 16) + (i21 * 80);
                            this.n_slen2[n4] = (j10 << 3) | i21 | (k3 << 6) | (l3 << 9) | 0;
                            l3++;
                        }
                        k3++;
                    }
                }
            }
        }
        for (int i23 = 0; i23 < 5; i23++) {
            for (int j11 = 0; j11 < 5; j11++) {
                for (int k4 = 0; k4 < 4; k4++) {
                    int n5 = (j11 * 4) + k4 + (i23 * 20);
                    this.n_slen2[n5 + 400] = (j11 << 3) | i23 | (k4 << 6) | 4096;
                }
            }
        }
    }

    private void III_get_side_info_1(MPGLib.mpstr_tag mp, MPG123.III_sideinfo si, int stereo, int ms_stereo, int sfreq, int single) {
        char c;
        boolean z;
        int i;
        boolean z2;
        int i2 = 4;
        boolean z3 = false;
        char c2 = 3;
        int powdiff = single == 3 ? 4 : 0;
        int i3 = 9;
        si.main_data_begin = this.common.getbits(mp, 9);
        int i4 = 5;
        boolean z4 = true;
        if (stereo == 1) {
            si.private_bits = this.common.getbits_fast(mp, 5);
        } else {
            si.private_bits = this.common.getbits_fast(mp, 3);
        }
        for (int ch = 0; ch < stereo; ch++) {
            si.ch[ch].gr[0].scfsi = -1;
            si.ch[ch].gr[1].scfsi = this.common.getbits_fast(mp, 4);
        }
        int gr = 0;
        while (true) {
            int i5 = 2;
            if (gr < 2) {
                int ch2 = 0;
                while (ch2 < stereo) {
                    MPG123.gr_info_s gr_infos = si.ch[ch2].gr[gr];
                    gr_infos.part2_3_length = this.common.getbits(mp, 12);
                    gr_infos.big_values = this.common.getbits_fast(mp, i3);
                    if (gr_infos.big_values > 288) {
                        System.err.printf("big_values too large! %d\n", Integer.valueOf(gr_infos.big_values));
                        gr_infos.big_values = 288;
                    }
                    int qss = this.common.getbits_fast(mp, 8);
                    gr_infos.pow2gain = this.gainpow2;
                    gr_infos.pow2gainPos = (256 - qss) + powdiff;
                    if (mp.pinfo != null) {
                        mp.pinfo.qss[gr][ch2] = qss;
                    }
                    if (ms_stereo != 0) {
                        gr_infos.pow2gainPos += i5;
                    }
                    gr_infos.scalefac_compress = this.common.getbits_fast(mp, i2);
                    if (get1bit(mp) != 0) {
                        gr_infos.block_type = this.common.getbits_fast(mp, i5);
                        gr_infos.mixed_block_flag = get1bit(mp);
                        gr_infos.table_select[0] = this.common.getbits_fast(mp, i4);
                        gr_infos.table_select[1] = this.common.getbits_fast(mp, i4);
                        gr_infos.table_select[i5] = 0;
                        for (int i6 = 0; i6 < 3; i6++) {
                            int sbg = this.common.getbits_fast(mp, 3) << 3;
                            gr_infos.full_gain[i6] = gr_infos.pow2gain;
                            gr_infos.full_gainPos[i6] = gr_infos.pow2gainPos + sbg;
                            if (mp.pinfo != null) {
                                mp.pinfo.sub_gain[gr][ch2][i6] = sbg / 8;
                            }
                        }
                        if (gr_infos.block_type == 0) {
                            System.err.printf("Blocktype == 0 and window-switching == 1 not allowed.\n", new Object[0]);
                        }
                        gr_infos.region1start = 18;
                        gr_infos.region2start = 288;
                        z2 = false;
                        c = 3;
                        z = true;
                    } else {
                        for (int i7 = 0; i7 < 3; i7++) {
                            gr_infos.table_select[i7] = this.common.getbits_fast(mp, i4);
                        }
                        int r0c = this.common.getbits_fast(mp, i2);
                        c = 3;
                        int r1c = this.common.getbits_fast(mp, 3);
                        gr_infos.region1start = bandInfo[sfreq].longIdx[r0c + 1] >> 1;
                        if (r0c + 1 + r1c + 1 < bandInfo[sfreq].longIdx.length) {
                            z = true;
                            i = bandInfo[sfreq].longIdx[((r0c + 1) + r1c) + 1] >> 1;
                        } else {
                            z = true;
                            i = bandInfo[sfreq].longDiff[(((r0c + 1) + r1c) + 1) - bandInfo[sfreq].longIdx.length] >> 1;
                        }
                        gr_infos.region2start = i;
                        z2 = false;
                        gr_infos.block_type = 0;
                        gr_infos.mixed_block_flag = 0;
                    }
                    int i8 = get1bit(mp);
                    gr_infos.preflag = i8;
                    gr_infos.scalefac_scale = get1bit(mp);
                    gr_infos.count1table_select = get1bit(mp);
                    ch2++;
                    z3 = z2;
                    c2 = c;
                    z4 = z;
                    i2 = 4;
                    i4 = 5;
                    i3 = 9;
                    i5 = 2;
                }
                gr++;
                z4 = z4;
                i2 = 4;
                i4 = 5;
                i3 = 9;
            } else {
                return;
            }
        }
    }

    private void III_get_side_info_2(MPGLib.mpstr_tag mp, MPG123.III_sideinfo si, int stereo, int ms_stereo, int sfreq, int single) {
        boolean z;
        int powdiff = single == 3 ? 4 : 0;
        int i = 8;
        si.main_data_begin = this.common.getbits(mp, 8);
        int i2 = 2;
        if (stereo != 1) {
            si.private_bits = this.common.getbits_fast(mp, 2);
        } else {
            si.private_bits = get1bit(mp);
        }
        int ch = 0;
        while (ch < stereo) {
            MPG123.gr_info_s gr_infos = si.ch[ch].gr[0];
            gr_infos.part2_3_length = this.common.getbits(mp, 12);
            gr_infos.big_values = this.common.getbits_fast(mp, 9);
            if (gr_infos.big_values > 288) {
                System.err.printf("big_values too large! %d\n", Integer.valueOf(gr_infos.big_values));
                gr_infos.big_values = 288;
            }
            int qss = this.common.getbits_fast(mp, i);
            gr_infos.pow2gain = this.gainpow2;
            gr_infos.pow2gainPos = (256 - qss) + powdiff;
            if (mp.pinfo != null) {
                mp.pinfo.qss[0][ch] = qss;
            }
            if (ms_stereo != 0) {
                gr_infos.pow2gainPos += i2;
            }
            gr_infos.scalefac_compress = this.common.getbits(mp, 9);
            if (get1bit(mp) != 0) {
                gr_infos.block_type = this.common.getbits_fast(mp, i2);
                gr_infos.mixed_block_flag = get1bit(mp);
                gr_infos.table_select[0] = this.common.getbits_fast(mp, 5);
                gr_infos.table_select[1] = this.common.getbits_fast(mp, 5);
                gr_infos.table_select[i2] = 0;
                for (int i3 = 0; i3 < 3; i3++) {
                    int sbg = this.common.getbits_fast(mp, 3) << 3;
                    gr_infos.full_gain[i3] = gr_infos.pow2gain;
                    gr_infos.full_gainPos[i3] = gr_infos.pow2gainPos + sbg;
                    if (mp.pinfo != null) {
                        mp.pinfo.sub_gain[0][ch][i3] = sbg / 8;
                    }
                }
                if (gr_infos.block_type == 0) {
                    System.err.printf("Blocktype == 0 and window-switching == 1 not allowed.\n", new Object[0]);
                }
                if (gr_infos.block_type == i2) {
                    if (sfreq == 8) {
                        gr_infos.region1start = 36;
                    } else {
                        gr_infos.region1start = 18;
                    }
                } else if (sfreq == 8) {
                    gr_infos.region1start = 54;
                } else {
                    gr_infos.region1start = 27;
                }
                gr_infos.region2start = 288;
                z = true;
            } else {
                for (int i4 = 0; i4 < 3; i4++) {
                    gr_infos.table_select[i4] = this.common.getbits_fast(mp, 5);
                }
                int r0c = this.common.getbits_fast(mp, 4);
                int r1c = this.common.getbits_fast(mp, 3);
                z = true;
                gr_infos.region1start = bandInfo[sfreq].longIdx[r0c + 1] >> 1;
                gr_infos.region2start = bandInfo[sfreq].longIdx[((r0c + 1) + r1c) + 1] >> 1;
                gr_infos.block_type = 0;
                gr_infos.mixed_block_flag = 0;
            }
            int i5 = get1bit(mp);
            gr_infos.scalefac_scale = i5;
            gr_infos.count1table_select = get1bit(mp);
            ch++;
            i2 = 2;
            i = 8;
        }
    }

    private int III_get_scale_factors_1(MPGLib.mpstr_tag mp, int[] scf, MPG123.gr_info_s gr_infos) {
        int numbits;
        int scfPos = 0;
        int num0 = slen[0][gr_infos.scalefac_compress];
        int num1 = slen[1][gr_infos.scalefac_compress];
        if (gr_infos.block_type == 2) {
            int i = 18;
            numbits = (num0 + num1) * 18;
            if (gr_infos.mixed_block_flag != 0) {
                int i2 = 8;
                while (i2 != 0) {
                    scf[scfPos] = this.common.getbits_fast(mp, num0);
                    i2--;
                    scfPos++;
                }
                i = 9;
                numbits -= num0;
            }
            while (i != 0) {
                scf[scfPos] = this.common.getbits_fast(mp, num0);
                i--;
                scfPos++;
            }
            int i3 = 18;
            while (i3 != 0) {
                scf[scfPos] = this.common.getbits_fast(mp, num1);
                i3--;
                scfPos++;
            }
            int scfPos2 = scfPos + 1;
            scf[scfPos] = 0;
            int scfPos3 = scfPos2 + 1;
            scf[scfPos2] = 0;
            int i4 = scfPos3 + 1;
            scf[scfPos3] = 0;
        } else {
            int scfsi = gr_infos.scfsi;
            if (scfsi < 0) {
                int i5 = 11;
                while (i5 != 0) {
                    scf[scfPos] = this.common.getbits_fast(mp, num0);
                    i5--;
                    scfPos++;
                }
                int i6 = 10;
                while (i6 != 0) {
                    scf[scfPos] = this.common.getbits_fast(mp, num1);
                    i6--;
                    scfPos++;
                }
                numbits = ((num0 + num1) * 10) + num0;
            } else {
                numbits = 0;
                if ((scfsi & 8) == 0) {
                    int i7 = 6;
                    while (i7 != 0) {
                        scf[scfPos] = this.common.getbits_fast(mp, num0);
                        i7--;
                        scfPos++;
                    }
                    numbits = 0 + (num0 * 6);
                } else {
                    scfPos = 0 + 6;
                }
                if ((scfsi & 4) == 0) {
                    int i8 = 5;
                    while (i8 != 0) {
                        scf[scfPos] = this.common.getbits_fast(mp, num0);
                        i8--;
                        scfPos++;
                    }
                    numbits += num0 * 5;
                } else {
                    scfPos += 5;
                }
                if ((scfsi & 2) == 0) {
                    int i9 = 5;
                    while (i9 != 0) {
                        scf[scfPos] = this.common.getbits_fast(mp, num1);
                        i9--;
                        scfPos++;
                    }
                    numbits += num1 * 5;
                } else {
                    scfPos += 5;
                }
                if ((scfsi & 1) == 0) {
                    int i10 = 5;
                    while (i10 != 0) {
                        scf[scfPos] = this.common.getbits_fast(mp, num1);
                        i10--;
                        scfPos++;
                    }
                    numbits += num1 * 5;
                } else {
                    scfPos += 5;
                }
            }
            int i11 = scfPos + 1;
            scf[scfPos] = 0;
        }
        return numbits;
    }

    private int III_get_scale_factors_2(MPGLib.mpstr_tag mp, int[] scf, MPG123.gr_info_s gr_infos, int i_stereo) {
        int slen2;
        int scfPos = 0;
        int numbits = 0;
        if (i_stereo != 0) {
            slen2 = this.i_slen2[gr_infos.scalefac_compress >> 1];
        } else {
            slen2 = this.n_slen2[gr_infos.scalefac_compress];
        }
        gr_infos.preflag = (slen2 >> 15) & 1;
        int n = 0;
        if (gr_infos.block_type == 2) {
            n = 0 + 1;
            if (gr_infos.mixed_block_flag != 0) {
                n++;
            }
        }
        int[] pnt = stab[n][(slen2 >> 12) & 7];
        for (int i = 0; i < 4; i++) {
            int num = slen2 & 7;
            slen2 >>= 3;
            if (num != 0) {
                int j = 0;
                while (j < pnt[i]) {
                    scf[scfPos] = this.common.getbits_fast(mp, num);
                    j++;
                    scfPos++;
                }
                int scfPos2 = pnt[i];
                numbits += scfPos2 * num;
            } else {
                int j2 = 0;
                while (j2 < pnt[i]) {
                    scf[scfPos] = 0;
                    j2++;
                    scfPos++;
                }
            }
        }
        int n2 = (n << 1) + 1;
        int i2 = 0;
        while (i2 < n2) {
            scf[scfPos] = 0;
            i2++;
            scfPos++;
        }
        return numbits;
    }

    private int III_dequantize_sample(MPGLib.mpstr_tag mp, float[] xr, int[] scf, MPG123.gr_info_s gr_infos, int sfreq, int part2bits) {
        int x;
        short a;
        float v;
        short s;
        int xrpntPos;
        int xrpntPos2;
        int xrpntPos3;
        int mPos;
        int[] m;
        int me;
        int i;
        int step;
        short a2;
        float v2;
        short s2;
        int[] l;
        int scfPos = 0;
        int shift = gr_infos.scalefac_scale + 1;
        int xrpntPos4 = 0;
        int[] l2 = new int[3];
        int part2remain = gr_infos.part2_3_length - part2bits;
        for (int i2 = (576 - 0) >> 1; i2 > 0; i2--) {
            int xrpntPos5 = xrpntPos4 + 1;
            xr[xrpntPos4] = 0.0f;
            xrpntPos4 = xrpntPos5 + 1;
            xr[xrpntPos5] = 0.0f;
        }
        float[] xrpnt = xr;
        int xrpntPos6 = 0;
        int i3 = gr_infos.big_values;
        int region1 = gr_infos.region1start;
        int region2 = gr_infos.region2start;
        int l3 = (288 - i3) >> 1;
        if (i3 <= region1) {
            l2[0] = i3;
            l2[1] = 0;
            l2[2] = 0;
        } else {
            l2[0] = region1;
            if (i3 <= region2) {
                l2[1] = i3 - l2[0];
                l2[2] = 0;
            } else {
                l2[1] = region2 - l2[0];
                l2[2] = i3 - region2;
            }
        }
        for (int i4 = 0; i4 < 3; i4++) {
            if (l2[i4] < 0) {
                System.err.printf("hip: Bogus region length (%d)\n", Integer.valueOf(l2[i4]));
                l2[i4] = 0;
            }
        }
        if (gr_infos.block_type == 2) {
            int[] max = new int[4];
            int step2 = 0;
            int scfPos2 = 0;
            int cb = 0;
            float v3 = 0.0f;
            if (gr_infos.mixed_block_flag != 0) {
                max[3] = -1;
                max[2] = 2;
                max[1] = 2;
                max[0] = 2;
                m = this.map[sfreq][0];
                mPos = 0;
                me = this.mapend[sfreq][0];
            } else {
                max[3] = -1;
                max[2] = -1;
                max[1] = -1;
                max[0] = -1;
                mPos = 0;
                m = this.map[sfreq][1];
                me = this.mapend[sfreq][1];
            }
            int mc = 0;
            int i5 = 0;
            for (int i6 = 2; i5 < i6; i6 = 2) {
                int lp = l2[i5];
                Huffman.newhuff[] h = Huffman.ht;
                int hPos = gr_infos.table_select[i5];
                while (lp != 0) {
                    if (mc == 0) {
                        int mPos2 = mPos + 1;
                        mc = m[mPos];
                        int mPos3 = mPos2 + 1;
                        int xrpntPos7 = m[mPos2];
                        int mPos4 = mPos3 + 1;
                        int lwin = m[mPos3];
                        mPos = mPos4 + 1;
                        cb = m[mPos4];
                        if (lwin == 3) {
                            v3 = gr_infos.pow2gain[gr_infos.pow2gainPos + (scf[scfPos] << shift)];
                            step2 = 1;
                            scfPos++;
                            xrpntPos6 = xrpntPos7;
                            scfPos2 = lwin;
                            xrpnt = xr;
                        } else {
                            v3 = gr_infos.full_gain[lwin][gr_infos.full_gainPos[lwin] + (scf[scfPos] << shift)];
                            step2 = 3;
                            scfPos++;
                            xrpntPos6 = xrpntPos7;
                            scfPos2 = lwin;
                            xrpnt = xr;
                        }
                    }
                    short[] val = h[hPos].table;
                    int valPos = 0;
                    while (true) {
                        int valPos2 = valPos + 1;
                        s2 = val[valPos];
                        if (s2 >= 0) {
                            break;
                        }
                        if (get1bit(mp) != 0) {
                            valPos2 -= s2;
                        }
                        valPos = valPos2;
                        part2remain--;
                    }
                    int valPos3 = scfPos;
                    int scfPos3 = s2 >> 4;
                    int y = s2 & 15;
                    int valPos4 = l3;
                    if (scfPos3 == 15) {
                        max[scfPos2] = cb;
                        part2remain -= h[hPos].linbits + 1;
                        l = l2;
                        int x2 = scfPos3 + this.common.getbits(mp, h[hPos].linbits);
                        if (get1bit(mp) != 0) {
                            xrpnt[xrpntPos6] = (-this.ispow[x2]) * v3;
                        } else {
                            xrpnt[xrpntPos6] = this.ispow[x2] * v3;
                        }
                    } else {
                        l = l2;
                        if (scfPos3 != 0) {
                            max[scfPos2] = cb;
                            if (get1bit(mp) != 0) {
                                xrpnt[xrpntPos6] = (-this.ispow[scfPos3]) * v3;
                            } else {
                                xrpnt[xrpntPos6] = this.ispow[scfPos3] * v3;
                            }
                            part2remain--;
                        } else {
                            xrpnt[xrpntPos6] = 0.0f;
                        }
                    }
                    int xrpntPos8 = xrpntPos6 + step2;
                    if (y == 15) {
                        max[scfPos2] = cb;
                        part2remain -= h[hPos].linbits + 1;
                        int y2 = y + this.common.getbits(mp, h[hPos].linbits);
                        if (get1bit(mp) != 0) {
                            xrpnt[xrpntPos8] = (-this.ispow[y2]) * v3;
                        } else {
                            xrpnt[xrpntPos8] = this.ispow[y2] * v3;
                        }
                    } else if (y != 0) {
                        max[scfPos2] = cb;
                        if (get1bit(mp) != 0) {
                            xrpnt[xrpntPos8] = (-this.ispow[y]) * v3;
                        } else {
                            xrpnt[xrpntPos8] = this.ispow[y] * v3;
                        }
                        part2remain--;
                    } else {
                        xrpnt[xrpntPos8] = 0.0f;
                    }
                    xrpntPos6 = xrpntPos8 + step2;
                    lp--;
                    mc--;
                    scfPos = valPos3;
                    l3 = valPos4;
                    part2remain = part2remain;
                    l2 = l;
                }
                i5++;
            }
            while (l3 != 0 && part2remain > 0) {
                Huffman.newhuff[] h2 = Huffman.htc;
                int scfPos4 = scfPos;
                short[] val2 = h2[gr_infos.count1table_select].table;
                int valPos5 = 0;
                while (true) {
                    int valPos6 = valPos5 + 1;
                    short s3 = val2[valPos5];
                    a2 = s3;
                    if (s3 >= 0) {
                        break;
                    }
                    part2remain--;
                    if (part2remain < 0) {
                        part2remain++;
                        a2 = 0;
                        break;
                    }
                    if (get1bit(mp) == 0) {
                        valPos5 = valPos6;
                    } else {
                        valPos5 = valPos6 - a2;
                    }
                }
                int i7 = 0;
                while (true) {
                    short[] val3 = val2;
                    if (i7 >= 4) {
                        break;
                    }
                    if ((i7 & 1) != 0) {
                        v2 = v3;
                    } else {
                        if (mc == 0) {
                            int mPos5 = mPos + 1;
                            mc = m[mPos];
                            int mPos6 = mPos5 + 1;
                            int xrpntPos9 = m[mPos5];
                            int xrpntPos10 = mPos6 + 1;
                            int xrpntPos11 = m[mPos6];
                            mPos = xrpntPos10 + 1;
                            cb = m[xrpntPos10];
                            if (xrpntPos11 == 3) {
                                v3 = gr_infos.pow2gain[gr_infos.pow2gainPos + (scf[scfPos4] << shift)];
                                step2 = 1;
                                scfPos4++;
                                xrpntPos6 = xrpntPos9;
                                xrpnt = xr;
                                scfPos2 = xrpntPos11;
                            } else {
                                v3 = gr_infos.full_gain[xrpntPos11][gr_infos.full_gainPos[xrpntPos11] + (scf[scfPos4] << shift)];
                                step2 = 3;
                                scfPos4++;
                                xrpntPos6 = xrpntPos9;
                                xrpnt = xr;
                                scfPos2 = xrpntPos11;
                            }
                        }
                        mc--;
                        v2 = v3;
                    }
                    if ((a2 & (8 >> i7)) != 0) {
                        max[scfPos2] = cb;
                        part2remain--;
                        if (part2remain < 0) {
                            part2remain++;
                            v3 = v2;
                            break;
                        }
                        if (get1bit(mp) != 0) {
                            xrpnt[xrpntPos6] = -v2;
                        } else {
                            xrpnt[xrpntPos6] = v2;
                        }
                    } else {
                        xrpnt[xrpntPos6] = 0.0f;
                    }
                    xrpntPos6 += step2;
                    i7++;
                    v3 = v2;
                    val2 = val3;
                    h2 = h2;
                }
                scfPos = scfPos4;
                l3--;
            }
            int step3 = mPos;
            while (step3 < me) {
                if (mc == 0) {
                    int mPos7 = step3 + 1;
                    mc = m[step3];
                    xrpnt = xr;
                    int mPos8 = mPos7 + 1;
                    xrpntPos6 = m[mPos7];
                    int mPos9 = mPos8 + 1;
                    if (m[mPos8] == 3) {
                        step = 1;
                    } else {
                        step = 3;
                    }
                    step2 = step;
                    step3 = mPos9 + 1;
                }
                mc--;
                xrpnt[xrpntPos6] = 0.0f;
                int xrpntPos12 = xrpntPos6 + step2;
                xrpnt[xrpntPos12] = 0.0f;
                xrpntPos6 = xrpntPos12 + step2;
            }
            gr_infos.maxband[0] = max[0] + 1;
            gr_infos.maxband[1] = max[1] + 1;
            gr_infos.maxband[2] = max[2] + 1;
            gr_infos.maxbandl = max[3] + 1;
            int rmax = max[0] > max[1] ? max[0] : max[1];
            int mPos10 = max[2];
            int rmax2 = (rmax > mPos10 ? rmax : max[2]) + 1;
            if (rmax2 != 0) {
                i = this.shortLimit[sfreq][rmax2];
            } else {
                i = this.longLimit[sfreq][max[3] + 1];
            }
            gr_infos.maxb = i;
        } else {
            int[] pretab = gr_infos.preflag != 0 ? pretab1 : pretab2;
            int pretabPos = 0;
            int max2 = -1;
            int cb2 = 0;
            int[] m2 = this.map[sfreq][2];
            int mPos11 = 0;
            float v4 = 0.0f;
            int mc2 = 0;
            int scfPos5 = 0;
            int scfPos6 = 0;
            while (true) {
                x = xrpntPos6;
                if (scfPos6 >= 3) {
                    break;
                }
                int lp2 = l2[scfPos6];
                Huffman.newhuff[] h3 = Huffman.ht;
                int hPos2 = gr_infos.table_select[scfPos6];
                while (lp2 != 0) {
                    if (mc2 == 0) {
                        int mPos12 = mPos11 + 1;
                        mc2 = m2[mPos11];
                        float[] fArr = gr_infos.pow2gain;
                        int max3 = gr_infos.pow2gainPos;
                        v4 = fArr[max3 + ((scf[scfPos5] + pretab[pretabPos]) << shift)];
                        mPos11 = mPos12 + 1;
                        cb2 = m2[mPos12];
                        scfPos5++;
                        pretabPos++;
                    }
                    short[] val4 = h3[hPos2].table;
                    int valPos7 = 0;
                    while (true) {
                        int valPos8 = valPos7 + 1;
                        s = val4[valPos7];
                        if (s >= 0) {
                            break;
                        }
                        if (get1bit(mp) != 0) {
                            valPos8 -= s;
                        }
                        valPos7 = valPos8;
                        part2remain--;
                    }
                    int valPos9 = pretabPos;
                    int x3 = s >> 4;
                    int y3 = s & 15;
                    int valPos10 = mPos11;
                    if (x3 == 15) {
                        int max4 = cb2;
                        max2 = max4;
                        int part2remain2 = part2remain - (h3[hPos2].linbits + 1);
                        x3 += this.common.getbits(mp, h3[hPos2].linbits);
                        if (get1bit(mp) != 0) {
                            int xrpntPos13 = x + 1;
                            xrpnt[x] = (-this.ispow[x3]) * v4;
                            xrpntPos = xrpntPos13;
                            part2remain = part2remain2;
                        } else {
                            int xrpntPos14 = x + 1;
                            xrpnt[x] = this.ispow[x3] * v4;
                            xrpntPos = xrpntPos14;
                            part2remain = part2remain2;
                        }
                    } else if (x3 != 0) {
                        int max5 = get1bit(mp);
                        if (max5 == 0) {
                            int max6 = x + 1;
                            xrpntPos2 = max6;
                            xrpnt[x] = this.ispow[x3] * v4;
                        } else {
                            xrpntPos2 = x + 1;
                            xrpnt[x] = (-this.ispow[x3]) * v4;
                        }
                        part2remain--;
                        xrpntPos = xrpntPos2;
                        max2 = cb2;
                    } else {
                        xrpntPos = x + 1;
                        xrpnt[x] = 0.0f;
                    }
                    if (y3 == 15) {
                        int max7 = cb2;
                        int part2remain3 = part2remain - (h3[hPos2].linbits + 1);
                        int y4 = y3 + this.common.getbits(mp, h3[hPos2].linbits);
                        if (get1bit(mp) != 0) {
                            xrpnt[xrpntPos] = (-this.ispow[y4]) * v4;
                            hPos2 = hPos2;
                            x = xrpntPos + 1;
                            max2 = max7;
                            part2remain = part2remain3;
                        } else {
                            xrpnt[xrpntPos] = this.ispow[y4] * v4;
                            hPos2 = hPos2;
                            x = xrpntPos + 1;
                            max2 = max7;
                            part2remain = part2remain3;
                        }
                    } else if (y3 != 0) {
                        int max8 = cb2;
                        if (get1bit(mp) == 0) {
                            xrpntPos3 = xrpntPos + 1;
                            xrpnt[xrpntPos] = this.ispow[y3] * v4;
                        } else {
                            xrpntPos3 = xrpntPos + 1;
                            xrpnt[xrpntPos] = (-this.ispow[y3]) * v4;
                        }
                        part2remain--;
                        max2 = max8;
                        x = xrpntPos3;
                    } else {
                        hPos2 = hPos2;
                        xrpnt[xrpntPos] = 0.0f;
                        x = xrpntPos + 1;
                        max2 = max2;
                    }
                    lp2--;
                    mc2--;
                    pretabPos = valPos9;
                    mPos11 = valPos10;
                    hPos2 = hPos2;
                }
                scfPos6++;
                xrpntPos6 = x;
            }
            int i8 = x;
            int scfPos7 = mc2;
            int mc3 = l3;
            while (mc3 != 0 && part2remain > 0) {
                Huffman.newhuff[] h4 = Huffman.htc;
                int hPos3 = gr_infos.count1table_select;
                int pretabPos2 = pretabPos;
                short[] val5 = h4[hPos3].table;
                int valPos11 = 0;
                while (true) {
                    int valPos12 = valPos11 + 1;
                    short s4 = val5[valPos11];
                    a = s4;
                    if (s4 >= 0) {
                        break;
                    }
                    part2remain--;
                    if (part2remain < 0) {
                        part2remain++;
                        a = 0;
                        break;
                    }
                    if (get1bit(mp) == 0) {
                        valPos11 = valPos12;
                    } else {
                        valPos11 = valPos12 - a;
                    }
                }
                int i9 = max2;
                int xrpntPos15 = i8;
                int xrpntPos16 = 0;
                int mc4 = scfPos7;
                int scfPos8 = scfPos5;
                float v5 = v4;
                int mPos13 = mPos11;
                int cb3 = cb2;
                int part2remain4 = part2remain;
                int max9 = i9;
                while (true) {
                    int hPos4 = hPos3;
                    if (xrpntPos16 >= 4) {
                        v = v5;
                        break;
                    }
                    if ((xrpntPos16 & 1) != 0) {
                        val5 = val5;
                        v = v5;
                    } else {
                        if (mc4 == 0) {
                            int mPos14 = mPos13 + 1;
                            mc4 = m2[mPos13];
                            mPos13 = mPos14 + 1;
                            cb3 = m2[mPos14];
                            v5 = gr_infos.pow2gain[gr_infos.pow2gainPos + ((scf[scfPos8] + pretab[pretabPos2]) << shift)];
                            scfPos8++;
                            pretabPos2++;
                        }
                        mc4--;
                        v = v5;
                    }
                    if ((a & (8 >> xrpntPos16)) != 0) {
                        max9 = cb3;
                        part2remain4--;
                        if (part2remain4 < 0) {
                            part2remain4++;
                            break;
                        }
                        if (get1bit(mp) != 0) {
                            xrpnt[xrpntPos15] = -v;
                            xrpntPos15++;
                        } else {
                            xrpnt[xrpntPos15] = v;
                            xrpntPos15++;
                        }
                    } else {
                        xrpnt[xrpntPos15] = 0.0f;
                        xrpntPos15++;
                    }
                    xrpntPos16++;
                    v5 = v;
                    hPos3 = hPos4;
                    val5 = val5;
                }
                scfPos5 = scfPos8;
                scfPos7 = mc4;
                pretabPos = pretabPos2;
                mc3--;
                int i10 = mPos13;
                v4 = v;
                scfPos6 = xrpntPos16;
                i8 = xrpntPos15;
                max2 = max9;
                part2remain = part2remain4;
                cb2 = cb3;
                mPos11 = i10;
            }
            for (int i11 = (576 - i8) >> 1; i11 != 0; i11--) {
                int xrpntPos17 = i8 + 1;
                xrpnt[i8] = 0.0f;
                i8 = xrpntPos17 + 1;
                xrpnt[xrpntPos17] = 0.0f;
            }
            gr_infos.maxbandl = max2 + 1;
            int[] iArr = this.longLimit[sfreq];
            int i12 = gr_infos.maxbandl;
            gr_infos.maxb = iArr[i12];
        }
        while (part2remain > 16) {
            this.common.getbits(mp, 16);
            part2remain -= 16;
        }
        if (part2remain > 0) {
            this.common.getbits(mp, part2remain);
        } else if (part2remain < 0) {
            System.err.printf("hip: Can't rewind stream by %d bits!\n", Integer.valueOf(-part2remain));
            return 1;
        }
        return 0;
    }

    private void III_i_stereo(float[][] fArr, int[] iArr, MPG123.gr_info_s gr_info_sVar, int i, int i2, int i3) {
        float[] fArr2;
        float[] fArr3;
        int i4;
        int i5;
        bandInfoStruct bandinfostruct = bandInfo[i];
        if (i3 != 0) {
            int i6 = gr_info_sVar.scalefac_compress & 1;
            if (i2 != 0) {
                fArr2 = this.pow1_2[i6];
                fArr3 = this.pow2_2[i6];
            } else {
                fArr2 = this.pow1_1[i6];
                fArr3 = this.pow2_1[i6];
            }
        } else if (i2 != 0) {
            fArr2 = this.tan1_2;
            fArr3 = this.tan2_2;
        } else {
            fArr2 = this.tan1_1;
            fArr3 = this.tan2_1;
        }
        if (gr_info_sVar.block_type == 2) {
            int i7 = 0;
            if (gr_info_sVar.mixed_block_flag != 0) {
                i7 = 1;
            }
            for (int i8 = 0; i8 < 3; i8++) {
                int i9 = gr_info_sVar.maxband[i8];
                if (i9 > 3) {
                    i7 = 0;
                }
                while (i9 < 12) {
                    int i10 = iArr[((i9 * 3) + i8) - gr_info_sVar.mixed_block_flag];
                    if (i10 != 7) {
                        short s = bandinfostruct.shortDiff[i9];
                        int i11 = bandinfostruct.shortIdx[i9] + i8;
                        float f = fArr2[i10];
                        float f2 = fArr3[i10];
                        for (int i12 = s; i12 > 0; i12--) {
                            float f3 = fArr[0][i11];
                            fArr[0][i11] = f3 * f;
                            fArr[1][i11] = f3 * f2;
                            i11 += 3;
                        }
                    }
                    i9++;
                }
                int i13 = iArr[(i8 + 33) - gr_info_sVar.mixed_block_flag];
                short s2 = bandinfostruct.shortDiff[12];
                int i14 = bandinfostruct.shortIdx[12] + i8;
                if (i13 != 7) {
                    float f4 = fArr2[i13];
                    float f5 = fArr3[i13];
                    for (int i15 = s2; i15 > 0; i15--) {
                        float f6 = fArr[0][i14];
                        fArr[0][i14] = f6 * f4;
                        fArr[1][i14] = f6 * f5;
                        i14 += 3;
                    }
                }
            }
            if (i7 != 0) {
                int i16 = gr_info_sVar.maxbandl;
                int i17 = bandinfostruct.longIdx[i16];
                while (i16 < 8) {
                    short s3 = bandinfostruct.longDiff[i16];
                    int i18 = iArr[i16];
                    if (i18 != 7) {
                        float f7 = fArr2[i18];
                        float f8 = fArr3[i18];
                        i5 = i17;
                        for (int i19 = s3; i19 > 0; i19--) {
                            float f9 = fArr[0][i5];
                            fArr[0][i5] = f9 * f7;
                            fArr[1][i5] = f9 * f8;
                            i5++;
                        }
                    } else {
                        i5 = i17 + s3;
                    }
                    i16++;
                    i17 = i5;
                }
                return;
            }
            return;
        }
        int i20 = gr_info_sVar.maxbandl;
        int i21 = bandinfostruct.longIdx[i20];
        while (i20 < 21) {
            short s4 = bandinfostruct.longDiff[i20];
            int i22 = iArr[i20];
            if (i22 != 7) {
                float f10 = fArr2[i22];
                float f11 = fArr3[i22];
                i4 = i21;
                for (int i23 = s4; i23 > 0; i23--) {
                    float f12 = fArr[0][i4];
                    fArr[0][i4] = f12 * f10;
                    fArr[1][i4] = f12 * f11;
                    i4++;
                }
            } else {
                i4 = i21 + s4;
            }
            i20++;
            i21 = i4;
        }
        int i24 = iArr[20];
        if (i24 != 7) {
            float f13 = fArr2[i24];
            float f14 = fArr3[i24];
            int i25 = i21;
            for (int i26 = bandinfostruct.longDiff[21]; i26 > 0; i26--) {
                float f15 = fArr[0][i25];
                fArr[0][i25] = f15 * f13;
                fArr[1][i25] = f15 * f14;
                i25++;
            }
        }
    }

    private void III_antialias(float[] xr, MPG123.gr_info_s gr_infos) {
        int sblim;
        if (gr_infos.block_type == 2) {
            if (gr_infos.mixed_block_flag == 0) {
                return;
            } else {
                sblim = 1;
            }
        } else {
            int sblim2 = gr_infos.maxb;
            sblim = sblim2 - 1;
        }
        int xr1Pos = 18;
        int sb = sblim;
        while (sb != 0) {
            float[] cs = this.aa_cs;
            float[] ca = this.aa_ca;
            int caPos = 0;
            int csPos = 0;
            int xr2Pos = xr1Pos;
            int ss = 7;
            while (ss >= 0) {
                xr2Pos--;
                float bu = xr[xr2Pos];
                float bd = xr[xr1Pos];
                xr[xr2Pos] = (cs[csPos] * bu) - (ca[caPos] * bd);
                xr[xr1Pos] = (cs[csPos] * bd) + (ca[caPos] * bu);
                ss--;
                xr1Pos++;
                csPos++;
                caPos++;
            }
            sb--;
            xr1Pos += 10;
        }
    }

    private void dct36(float[] inbuf, int inbufPos, float[] o1, int o1Pos, float[] o2, int o2Pos, float[] wintab, float[] tsbuf, int tsPos) {
        int i = inbufPos + 17;
        inbuf[i] = inbuf[i] + inbuf[inbufPos + 16];
        int i2 = inbufPos + 16;
        inbuf[i2] = inbuf[i2] + inbuf[inbufPos + 15];
        int i3 = inbufPos + 15;
        inbuf[i3] = inbuf[i3] + inbuf[inbufPos + 14];
        int i4 = inbufPos + 14;
        inbuf[i4] = inbuf[i4] + inbuf[inbufPos + 13];
        int i5 = inbufPos + 13;
        inbuf[i5] = inbuf[i5] + inbuf[inbufPos + 12];
        int i6 = inbufPos + 12;
        inbuf[i6] = inbuf[i6] + inbuf[inbufPos + 11];
        int i7 = inbufPos + 11;
        inbuf[i7] = inbuf[i7] + inbuf[inbufPos + 10];
        int i8 = inbufPos + 10;
        inbuf[i8] = inbuf[i8] + inbuf[inbufPos + 9];
        int i9 = inbufPos + 9;
        inbuf[i9] = inbuf[i9] + inbuf[inbufPos + 8];
        int i10 = inbufPos + 8;
        inbuf[i10] = inbuf[i10] + inbuf[inbufPos + 7];
        int i11 = inbufPos + 7;
        inbuf[i11] = inbuf[i11] + inbuf[inbufPos + 6];
        int i12 = inbufPos + 6;
        inbuf[i12] = inbuf[i12] + inbuf[inbufPos + 5];
        int i13 = inbufPos + 5;
        inbuf[i13] = inbuf[i13] + inbuf[inbufPos + 4];
        int i14 = inbufPos + 4;
        inbuf[i14] = inbuf[i14] + inbuf[inbufPos + 3];
        int i15 = inbufPos + 3;
        inbuf[i15] = inbuf[i15] + inbuf[inbufPos + 2];
        int i16 = inbufPos + 2;
        inbuf[i16] = inbuf[i16] + inbuf[inbufPos + 1];
        int i17 = inbufPos + 1;
        inbuf[i17] = inbuf[i17] + inbuf[inbufPos + 0];
        int i18 = inbufPos + 17;
        inbuf[i18] = inbuf[i18] + inbuf[inbufPos + 15];
        int i19 = inbufPos + 15;
        inbuf[i19] = inbuf[i19] + inbuf[inbufPos + 13];
        int i20 = inbufPos + 13;
        inbuf[i20] = inbuf[i20] + inbuf[inbufPos + 11];
        int i21 = inbufPos + 11;
        inbuf[i21] = inbuf[i21] + inbuf[inbufPos + 9];
        int i22 = inbufPos + 9;
        inbuf[i22] = inbuf[i22] + inbuf[inbufPos + 7];
        int i23 = inbufPos + 7;
        inbuf[i23] = inbuf[i23] + inbuf[inbufPos + 5];
        int i24 = inbufPos + 5;
        inbuf[i24] = inbuf[i24] + inbuf[inbufPos + 3];
        int i25 = inbufPos + 3;
        inbuf[i25] = inbuf[i25] + inbuf[inbufPos + 1];
        float[] c = this.COS9;
        float ta33 = inbuf[inbufPos + 6 + 0] * c[3];
        float ta66 = inbuf[inbufPos + 12 + 0] * c[6];
        float tb33 = inbuf[inbufPos + 6 + 1] * c[3];
        float tb66 = inbuf[inbufPos + 12 + 1] * c[6];
        float tmp1a = (inbuf[inbufPos + 2 + 0] * c[1]) + ta33 + (inbuf[inbufPos + 10 + 0] * c[5]) + (inbuf[inbufPos + 14 + 0] * c[7]);
        float tmp1b = (inbuf[inbufPos + 2 + 1] * c[1]) + tb33 + (inbuf[inbufPos + 10 + 1] * c[5]) + (inbuf[inbufPos + 14 + 1] * c[7]);
        float tmp2a = inbuf[inbufPos + 0 + 0] + (inbuf[inbufPos + 4 + 0] * c[2]) + (inbuf[inbufPos + 8 + 0] * c[4]) + ta66 + (inbuf[inbufPos + 16 + 0] * c[8]);
        float tmp2b = inbuf[inbufPos + 0 + 1] + (inbuf[inbufPos + 4 + 1] * c[2]) + (inbuf[inbufPos + 8 + 1] * c[4]) + tb66 + (inbuf[inbufPos + 16 + 1] * c[8]);
        float sum0 = tmp1a + tmp2a;
        float sum1 = (tmp1b + tmp2b) * this.tfcos36[0];
        float tmp = sum0 + sum1;
        o2[o2Pos + 9 + 0] = tmp * wintab[27];
        o2[(o2Pos + 8) - 0] = wintab[26] * tmp;
        float sum2 = sum0 - sum1;
        tsbuf[tsPos + 256] = o1[o1Pos + 8 + 0] + (wintab[8] * sum2);
        tsbuf[tsPos + 288] = o1[o1Pos + 9 + 0] + (wintab[9] * sum2);
        float sum3 = tmp2a - tmp1a;
        float sum4 = (tmp2b - tmp1b) * this.tfcos36[8];
        float tmp2 = sum3 + sum4;
        o2[o2Pos + 9 + 8] = tmp2 * wintab[35];
        o2[(o2Pos + 8) - 8] = wintab[18] * tmp2;
        float sum5 = sum3 - sum4;
        tsbuf[tsPos + 0] = o1[(o1Pos + 8) - 8] + (wintab[0] * sum5);
        tsbuf[tsPos + 544] = o1[o1Pos + 9 + 8] + (wintab[17] * sum5);
        float tmp1a2 = ((inbuf[(inbufPos + 2) + 0] - inbuf[(inbufPos + 10) + 0]) - inbuf[(inbufPos + 14) + 0]) * c[3];
        float tmp1b2 = ((inbuf[(inbufPos + 2) + 1] - inbuf[(inbufPos + 10) + 1]) - inbuf[(inbufPos + 14) + 1]) * c[3];
        float tmp2a2 = ((((inbuf[(inbufPos + 4) + 0] - inbuf[(inbufPos + 8) + 0]) - inbuf[(inbufPos + 16) + 0]) * c[6]) - inbuf[(inbufPos + 12) + 0]) + inbuf[inbufPos + 0 + 0];
        float tmp2b2 = ((((inbuf[(inbufPos + 4) + 1] - inbuf[(inbufPos + 8) + 1]) - inbuf[(inbufPos + 16) + 1]) * c[6]) - inbuf[(inbufPos + 12) + 1]) + inbuf[inbufPos + 0 + 1];
        float sum6 = tmp1a2 + tmp2a2;
        float sum7 = (tmp1b2 + tmp2b2) * this.tfcos36[1];
        float tmp3 = sum6 + sum7;
        o2[o2Pos + 9 + 1] = tmp3 * wintab[28];
        o2[(o2Pos + 8) - 1] = wintab[25] * tmp3;
        float sum8 = sum6 - sum7;
        tsbuf[tsPos + 224] = o1[(o1Pos + 8) - 1] + (wintab[7] * sum8);
        tsbuf[tsPos + LameInternalFlags.BPC] = o1[o1Pos + 9 + 1] + (wintab[10] * sum8);
        float sum9 = tmp2a2 - tmp1a2;
        float sum10 = (tmp2b2 - tmp1b2) * this.tfcos36[7];
        float tmp4 = sum9 + sum10;
        o2[o2Pos + 9 + 7] = tmp4 * wintab[34];
        o2[(o2Pos + 8) - 7] = wintab[19] * tmp4;
        float sum11 = sum9 - sum10;
        tsbuf[tsPos + 32] = o1[(o1Pos + 8) - 7] + (wintab[1] * sum11);
        tsbuf[tsPos + 512] = o1[o1Pos + 9 + 7] + (wintab[16] * sum11);
        float tmp1a3 = (((inbuf[(inbufPos + 2) + 0] * c[5]) - ta33) - (inbuf[(inbufPos + 10) + 0] * c[7])) + (inbuf[inbufPos + 14 + 0] * c[1]);
        float tmp1b3 = (((inbuf[(inbufPos + 2) + 1] * c[5]) - tb33) - (inbuf[(inbufPos + 10) + 1] * c[7])) + (inbuf[inbufPos + 14 + 1] * c[1]);
        float tmp2a3 = ((inbuf[(inbufPos + 0) + 0] - (inbuf[(inbufPos + 4) + 0] * c[8])) - (inbuf[(inbufPos + 8) + 0] * c[2])) + ta66 + (inbuf[inbufPos + 16 + 0] * c[4]);
        float tmp2b3 = ((inbuf[(inbufPos + 0) + 1] - (inbuf[(inbufPos + 4) + 1] * c[8])) - (inbuf[(inbufPos + 8) + 1] * c[2])) + tb66 + (inbuf[inbufPos + 16 + 1] * c[4]);
        float sum12 = tmp1a3 + tmp2a3;
        float sum13 = (tmp1b3 + tmp2b3) * this.tfcos36[2];
        float tmp5 = sum12 + sum13;
        o2[o2Pos + 9 + 2] = tmp5 * wintab[29];
        o2[(o2Pos + 8) - 2] = wintab[24] * tmp5;
        float sum14 = sum12 - sum13;
        tsbuf[tsPos + 192] = o1[(o1Pos + 8) - 2] + (wintab[6] * sum14);
        tsbuf[tsPos + 352] = o1[o1Pos + 9 + 2] + (wintab[11] * sum14);
        float sum15 = tmp2a3 - tmp1a3;
        float sum16 = (tmp2b3 - tmp1b3) * this.tfcos36[6];
        float tmp6 = sum15 + sum16;
        o2[o2Pos + 9 + 6] = tmp6 * wintab[33];
        o2[(o2Pos + 8) - 6] = wintab[20] * tmp6;
        float sum17 = sum15 - sum16;
        tsbuf[tsPos + 64] = o1[(o1Pos + 8) - 6] + (wintab[2] * sum17);
        tsbuf[tsPos + 480] = o1[o1Pos + 9 + 6] + (wintab[15] * sum17);
        float tmp1a4 = (((inbuf[(inbufPos + 2) + 0] * c[7]) - ta33) + (inbuf[(inbufPos + 10) + 0] * c[1])) - (inbuf[(inbufPos + 14) + 0] * c[5]);
        float tmp1b4 = (((inbuf[(inbufPos + 2) + 1] * c[7]) - tb33) + (inbuf[(inbufPos + 10) + 1] * c[1])) - (inbuf[(inbufPos + 14) + 1] * c[5]);
        float tmp2a4 = (((inbuf[(inbufPos + 0) + 0] - (inbuf[(inbufPos + 4) + 0] * c[4])) + (inbuf[(inbufPos + 8) + 0] * c[8])) + ta66) - (inbuf[(inbufPos + 16) + 0] * c[2]);
        float tmp2b4 = (((inbuf[(inbufPos + 0) + 1] - (inbuf[(inbufPos + 4) + 1] * c[4])) + (inbuf[(inbufPos + 8) + 1] * c[8])) + tb66) - (inbuf[(inbufPos + 16) + 1] * c[2]);
        float sum18 = tmp1a4 + tmp2a4;
        float sum19 = (tmp1b4 + tmp2b4) * this.tfcos36[3];
        float tmp7 = sum18 + sum19;
        o2[o2Pos + 9 + 3] = tmp7 * wintab[30];
        o2[(o2Pos + 8) - 3] = wintab[23] * tmp7;
        float sum20 = sum18 - sum19;
        tsbuf[tsPos + 160] = o1[(o1Pos + 8) - 3] + (wintab[5] * sum20);
        tsbuf[tsPos + 384] = o1[o1Pos + 9 + 3] + (wintab[12] * sum20);
        float sum21 = tmp2a4 - tmp1a4;
        float sum22 = (tmp2b4 - tmp1b4) * this.tfcos36[5];
        float tmp8 = sum21 + sum22;
        o2[o2Pos + 9 + 5] = tmp8 * wintab[32];
        o2[(o2Pos + 8) - 5] = wintab[21] * tmp8;
        float sum23 = sum21 - sum22;
        tsbuf[tsPos + 96] = o1[(o1Pos + 8) - 5] + (wintab[3] * sum23);
        tsbuf[tsPos + 448] = o1[o1Pos + 9 + 5] + (wintab[14] * sum23);
        float sum24 = (((inbuf[(inbufPos + 0) + 0] - inbuf[(inbufPos + 4) + 0]) + inbuf[(inbufPos + 8) + 0]) - inbuf[(inbufPos + 12) + 0]) + inbuf[inbufPos + 16 + 0];
        float sum25 = ((((inbuf[(inbufPos + 0) + 1] - inbuf[(inbufPos + 4) + 1]) + inbuf[(inbufPos + 8) + 1]) - inbuf[(inbufPos + 12) + 1]) + inbuf[inbufPos + 16 + 1]) * this.tfcos36[4];
        float tmp9 = sum24 + sum25;
        o2[o2Pos + 9 + 4] = tmp9 * wintab[31];
        o2[(o2Pos + 8) - 4] = wintab[22] * tmp9;
        float sum26 = sum24 - sum25;
        tsbuf[tsPos + Synth.WAH_PROGRAM] = o1[(o1Pos + 8) - 4] + (wintab[4] * sum26);
        tsbuf[tsPos + 416] = o1[o1Pos + 9 + 4] + (wintab[13] * sum26);
    }

    private void dct12(float[] in, int inbufPos, float[] rawout1, int rawout1Pos, float[] rawout2, int rawout2Pos, float[] wi, float[] ts, int tsPos) {
        ts[tsPos + 0] = rawout1[rawout1Pos + 0];
        ts[tsPos + 32] = rawout1[rawout1Pos + 1];
        ts[tsPos + 64] = rawout1[rawout1Pos + 2];
        ts[tsPos + 96] = rawout1[rawout1Pos + 3];
        ts[tsPos + Synth.WAH_PROGRAM] = rawout1[rawout1Pos + 4];
        ts[tsPos + 160] = rawout1[rawout1Pos + 5];
        float in5 = in[inbufPos + 15];
        float in4 = in[inbufPos + 12];
        float in6 = in5 + in4;
        float in3 = in[inbufPos + 9];
        float in7 = in4 + in3;
        float in2 = in[inbufPos + 6];
        float in8 = in3 + in2;
        float in1 = in[inbufPos + 3];
        float in9 = in2 + in1;
        float in0 = in[inbufPos + 0];
        float in10 = in1 + in0;
        float in11 = in6 + in8;
        float in12 = in9 * this.COS6_1;
        float in13 = (in8 + in10) * this.COS6_1;
        float tmp1 = in0 - in7;
        float tmp2 = (in10 - in11) * this.tfcos12[1];
        float tmp0 = tmp1 + tmp2;
        float tmp3 = tmp1 - tmp2;
        ts[tsPos + 512] = rawout1[(rawout1Pos + 17) - 1] + (wi[10] * tmp0);
        ts[tsPos + 416] = rawout1[rawout1Pos + 12 + 1] + (wi[7] * tmp0);
        ts[tsPos + 224] = rawout1[rawout1Pos + 6 + 1] + (wi[1] * tmp3);
        ts[tsPos + LameInternalFlags.BPC] = rawout1[(rawout1Pos + 11) - 1] + (wi[4] * tmp3);
        float in14 = in0 + (this.COS6_2 * in7);
        float in15 = in14 + in12;
        float in16 = in14 - in12;
        float in17 = in10 + (this.COS6_2 * in11);
        float in18 = (in17 + in13) * this.tfcos12[0];
        float in19 = in17 - in13;
        float in20 = in19 * this.tfcos12[2];
        float in21 = in15 + in18;
        float in22 = in15 - in18;
        float in23 = in16 + in20;
        float in24 = in16 - in20;
        ts[tsPos + 544] = rawout1[(rawout1Pos + 17) - 0] + (wi[11] * in23);
        ts[tsPos + 384] = rawout1[rawout1Pos + 12 + 0] + (wi[6] * in23);
        ts[tsPos + 448] = rawout1[rawout1Pos + 12 + 2] + (wi[8] * in21);
        ts[tsPos + 480] = rawout1[(rawout1Pos + 17) - 2] + (wi[9] * in21);
        ts[tsPos + 192] = rawout1[rawout1Pos + 6 + 0] + (wi[0] * in24);
        ts[tsPos + 352] = rawout1[(rawout1Pos + 11) - 0] + (wi[5] * in24);
        ts[tsPos + 256] = rawout1[rawout1Pos + 6 + 2] + (wi[2] * in22);
        ts[tsPos + 288] = rawout1[(rawout1Pos + 11) - 2] + (wi[3] * in22);
        int inbufPos2 = inbufPos + 1;
        float in25 = in[inbufPos2 + 15];
        float in26 = in[inbufPos2 + 12];
        float in27 = in25 + in26;
        float in28 = in[inbufPos2 + 9];
        float in29 = in26 + in28;
        float in30 = in[inbufPos2 + 6];
        float in31 = in28 + in30;
        float in32 = in[inbufPos2 + 3];
        float in33 = in30 + in32;
        float in34 = in[inbufPos2 + 0];
        float in35 = in32 + in34;
        float in36 = in27 + in31;
        float in37 = in33 * this.COS6_1;
        float in38 = (in31 + in35) * this.COS6_1;
        float tmp4 = in34 - in29;
        float tmp5 = (in35 - in36) * this.tfcos12[1];
        float tmp6 = tmp4 + tmp5;
        float tmp7 = tmp4 - tmp5;
        rawout2[(rawout2Pos + 5) - 1] = wi[10] * tmp6;
        rawout2[rawout2Pos + 0 + 1] = wi[7] * tmp6;
        int i = tsPos + 416;
        ts[i] = ts[i] + (wi[1] * tmp7);
        int i2 = tsPos + 512;
        ts[i2] = ts[i2] + (wi[4] * tmp7);
        float in39 = in34 + (this.COS6_2 * in29);
        float in40 = in39 + in37;
        float in41 = in39 - in37;
        float in42 = in35 + (this.COS6_2 * in36);
        float in43 = (in42 + in38) * this.tfcos12[0];
        float in44 = in42 - in38;
        float in45 = in44 * this.tfcos12[2];
        float in46 = in40 + in43;
        float in47 = in40 - in43;
        float in48 = in41 + in45;
        float in49 = in41 - in45;
        rawout2[(rawout2Pos + 5) - 0] = wi[11] * in48;
        rawout2[rawout2Pos + 0 + 0] = wi[6] * in48;
        rawout2[rawout2Pos + 0 + 2] = wi[8] * in46;
        rawout2[(rawout2Pos + 5) - 2] = wi[9] * in46;
        int i3 = tsPos + 384;
        ts[i3] = ts[i3] + (wi[0] * in49);
        int i4 = tsPos + 544;
        ts[i4] = ts[i4] + (wi[5] * in49);
        int i5 = tsPos + 448;
        ts[i5] = ts[i5] + (wi[2] * in47);
        int i6 = tsPos + 480;
        ts[i6] = ts[i6] + (wi[3] * in47);
        int inbufPos3 = inbufPos2 + 1;
        rawout2[rawout2Pos + 17] = 0.0f;
        rawout2[rawout2Pos + 16] = 0.0f;
        rawout2[rawout2Pos + 15] = 0.0f;
        rawout2[rawout2Pos + 14] = 0.0f;
        rawout2[rawout2Pos + 13] = 0.0f;
        rawout2[rawout2Pos + 12] = 0.0f;
        float in50 = in[inbufPos3 + 15];
        float in51 = in[inbufPos3 + 12];
        float in52 = in50 + in51;
        float in53 = in[inbufPos3 + 9];
        float in54 = in51 + in53;
        float in55 = in[inbufPos3 + 6];
        float in56 = in53 + in55;
        float in57 = in[inbufPos3 + 3];
        float in58 = in55 + in57;
        float in59 = in[inbufPos3 + 0];
        float in60 = in57 + in59;
        float in61 = in52 + in56;
        float in62 = in58 * this.COS6_1;
        float in63 = (in56 + in60) * this.COS6_1;
        float tmp8 = in59 - in54;
        float tmp9 = (in60 - in61) * this.tfcos12[1];
        float tmp10 = tmp8 + tmp9;
        float tmp11 = tmp8 - tmp9;
        rawout2[(rawout2Pos + 11) - 1] = wi[10] * tmp10;
        rawout2[rawout2Pos + 6 + 1] = wi[7] * tmp10;
        int i7 = rawout2Pos + 0 + 1;
        rawout2[i7] = rawout2[i7] + (wi[1] * tmp11);
        int i8 = (rawout2Pos + 5) - 1;
        rawout2[i8] = rawout2[i8] + (wi[4] * tmp11);
        float in64 = in59 + (this.COS6_2 * in54);
        float in65 = in64 + in62;
        float in66 = in64 - in62;
        float in67 = in60 + (this.COS6_2 * in61);
        float in68 = (in67 + in63) * this.tfcos12[0];
        float in69 = in67 - in63;
        float in70 = in69 * this.tfcos12[2];
        float in71 = in65 + in68;
        float in72 = in65 - in68;
        float in73 = in66 + in70;
        float in74 = in66 - in70;
        rawout2[(rawout2Pos + 11) - 0] = wi[11] * in73;
        rawout2[rawout2Pos + 6 + 0] = wi[6] * in73;
        rawout2[rawout2Pos + 6 + 2] = wi[8] * in71;
        rawout2[(rawout2Pos + 11) - 2] = wi[9] * in71;
        int i9 = rawout2Pos + 0 + 0;
        rawout2[i9] = rawout2[i9] + (wi[0] * in74);
        int i10 = (rawout2Pos + 5) - 0;
        rawout2[i10] = rawout2[i10] + (wi[5] * in74);
        int i11 = rawout2Pos + 0 + 2;
        rawout2[i11] = rawout2[i11] + (wi[2] * in72);
        int i12 = (rawout2Pos + 5) - 2;
        rawout2[i12] = rawout2[i12] + (wi[3] * in72);
    }

    private void III_hybrid(MPGLib.mpstr_tag mp, float[] fsIn, float[] tsOut, int ch, MPG123.gr_info_s gr_infos) {
        int i;
        int rawout2Pos;
        int rawout2Pos2;
        int rawout1Pos;
        int tspntPos;
        int tspntPos2 = 0;
        float[][][] block = mp.hybrid_block;
        int[] blc = mp.hybrid_blc;
        int sb = 0;
        int b = blc[ch];
        float[] rawout1 = block[b][ch];
        int rawout1Pos2 = 0;
        int b2 = (-b) + 1;
        float[] rawout2 = block[b2][ch];
        int rawout2Pos3 = 0;
        blc[ch] = b2;
        if (gr_infos.mixed_block_flag != 0) {
            dct36(fsIn, 0, rawout1, 0, rawout2, 0, this.win[0], tsOut, 0 + 0);
            dct36(fsIn, 18, rawout1, 0 + 18, rawout2, 0 + 18, this.win1[0], tsOut, 0 + 1);
            rawout1Pos2 = 0 + 36;
            rawout2Pos3 = 0 + 36;
            tspntPos2 = 0 + 2;
            sb = 2;
        }
        int bt = gr_infos.block_type;
        char c = 2;
        int i2 = 18;
        if (bt == 2) {
            rawout2Pos = rawout2Pos3;
            rawout2Pos2 = rawout1Pos2;
            rawout1Pos = tspntPos2;
            tspntPos = sb;
            while (tspntPos < sb) {
                char c2 = c;
                dct12(fsIn, tspntPos * 18, rawout1, rawout2Pos2, rawout2, rawout2Pos, this.win[c], tsOut, rawout1Pos + 0);
                dct12(fsIn, (tspntPos + 1) * 18, rawout1, rawout2Pos2 + 18, rawout2, rawout2Pos + 18, this.win1[c2], tsOut, rawout1Pos + 1);
                tspntPos += 2;
                rawout1Pos += 2;
                rawout2Pos2 += 36;
                rawout2Pos += 36;
                i2 = i2;
                c = c2;
                bt = bt;
            }
            i = i2;
        } else {
            i = 18;
            rawout2Pos = rawout2Pos3;
            rawout2Pos2 = rawout1Pos2;
            rawout1Pos = tspntPos2;
            tspntPos = sb;
            while (tspntPos < sb) {
                dct36(fsIn, tspntPos * 18, rawout1, rawout2Pos2, rawout2, rawout2Pos, this.win[bt], tsOut, rawout1Pos + 0);
                dct36(fsIn, (tspntPos + 1) * 18, rawout1, rawout2Pos2 + 18, rawout2, rawout2Pos + 18, this.win1[bt], tsOut, rawout1Pos + 1);
                tspntPos += 2;
                rawout1Pos += 2;
                rawout2Pos2 += 36;
                rawout2Pos += 36;
            }
        }
        while (tspntPos < 32) {
            int i3 = 0;
            while (i3 < i) {
                int rawout1Pos3 = rawout2Pos2 + 1;
                tsOut[rawout1Pos + (i3 * 32)] = rawout1[rawout2Pos2];
                rawout2[rawout2Pos] = 0.0f;
                i3++;
                rawout2Pos++;
                rawout2Pos2 = rawout1Pos3;
            }
            tspntPos++;
            rawout1Pos++;
        }
    }

    public int layer3_audiodata_precedesframes(MPGLib.mpstr_tag mp) {
        int audioDataInFrame = (mp.bsize - 4) - mp.ssize;
        int framesToBacktrack = ((this.sideinfo.main_data_begin + audioDataInFrame) - 1) / audioDataInFrame;
        return framesToBacktrack;
    }

    public int do_layer3_sideinfo(MPGLib.mpstr_tag mp) {
        int single;
        int ms_stereo;
        int granules;
        Frame fr = mp.fr;
        int stereo = fr.stereo;
        int single2 = fr.single;
        int sfreq = fr.sampling_frequency;
        if (stereo != 1) {
            single = single2;
        } else {
            single = 0;
        }
        int single3 = fr.mode;
        if (single3 == 1) {
            ms_stereo = fr.mode_ext & 2;
        } else {
            ms_stereo = 0;
        }
        if (fr.lsf != 0) {
            granules = 1;
            III_get_side_info_2(mp, this.sideinfo, stereo, ms_stereo, sfreq, single);
        } else {
            granules = 2;
            III_get_side_info_1(mp, this.sideinfo, stereo, ms_stereo, sfreq, single);
        }
        int databits = 0;
        for (int gr = 0; gr < granules; gr++) {
            for (int ch = 0; ch < stereo; ch++) {
                MPG123.gr_info_s gr_infos = this.sideinfo.ch[ch].gr[gr];
                databits += gr_infos.part2_3_length;
            }
        }
        return databits - (this.sideinfo.main_data_begin * 8);
    }

    /* JADX WARN: Code duplicated, block: B:168:0x0226 */
    /* JADX WARN: Code duplicated, block: B:71:0x01d0 */
    /* JADX WARN: Code duplicated, block: B:72:0x01d3 */
    /* JADX WARN: Code duplicated, block: B:75:0x01e6 */
    /* JADX WARN: Code duplicated, block: B:77:0x01f9 */
    /* JADX WARN: Code duplicated, block: B:80:0x020d */
    public int do_layer3(MPGLib.mpstr_tag mpstr_tagVar, float[] fArr, MPGLib.ProcessedBytes processedBytes, Interface.ISynth iSynth) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        int i7;
        int i8;
        int i9;
        int i10;
        int i11;
        int[][] iArr;
        int i12;
        int i13;
        Frame frame;
        int i14;
        int i15;
        Frame frame2;
        int i16;
        int iIII_get_scale_factors_1;
        int i17;
        MPG123.gr_info_s gr_info_sVar;
        char c;
        float[] fArr2;
        float[] fArr3;
        int i18;
        int i19;
        int i20;
        float[] fArr4;
        float[] fArr5;
        int i21;
        int i22;
        int i23;
        MPGLib.mpstr_tag mpstr_tagVar2 = mpstr_tagVar;
        int i24 = 0;
        int[][] iArr2 = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 39);
        Frame frame3 = mpstr_tagVar2.fr;
        int i25 = frame3.stereo;
        int i26 = frame3.single;
        int i27 = frame3.sampling_frequency;
        if (this.common.set_pointer(mpstr_tagVar2, this.sideinfo.main_data_begin) == -1) {
            return 0;
        }
        if (i25 == 1) {
            i = 0;
            i2 = 1;
        } else if (i26 >= 0) {
            i = i26;
            i2 = 1;
        } else {
            i = i26;
            i2 = 2;
        }
        if (frame3.mode == 1) {
            int i28 = frame3.mode_ext & 2;
            i3 = frame3.mode_ext & 1;
            i4 = i28;
        } else {
            i3 = 0;
            i4 = 0;
        }
        if (frame3.lsf != 0) {
            i5 = 1;
        } else {
            i5 = 2;
        }
        int iSynth_1to1_ptr = 0;
        int i29 = 0;
        while (i29 < i5) {
            MPG123.gr_info_s gr_info_sVar2 = this.sideinfo.ch[i24].gr[i29];
            int iIII_get_scale_factors_2 = frame3.lsf != 0 ? III_get_scale_factors_2(mpstr_tagVar2, iArr2[i24], gr_info_sVar2, i24) : III_get_scale_factors_1(mpstr_tagVar2, iArr2[i24], gr_info_sVar2);
            if (mpstr_tagVar2.pinfo == null) {
                i6 = i29;
                i7 = i5;
            } else {
                mpstr_tagVar2.pinfo.sfbits[i29][i24] = iIII_get_scale_factors_2;
                int i30 = 0;
                while (i30 < 39) {
                    mpstr_tagVar2.pinfo.sfb_s[i29][0][i30] = iArr2[0][i30];
                    i30++;
                    i5 = i5;
                    i29 = i29;
                }
                i6 = i29;
                i7 = i5;
            }
            int i31 = i6;
            int i32 = i3;
            int i33 = i4;
            int i34 = i2;
            int i35 = i;
            int i36 = i27;
            if (III_dequantize_sample(mpstr_tagVar, this.hybridIn[0], iArr2[0], gr_info_sVar2, i27, iIII_get_scale_factors_2) != 0) {
                return iSynth_1to1_ptr;
            }
            if (i25 != 2) {
                i8 = i31;
                i9 = i25;
                mpstr_tagVar2 = mpstr_tagVar;
                i10 = i35;
                i11 = i32;
                iArr = iArr2;
            } else {
                char c2 = 1;
                MPG123.gr_info_s gr_info_sVar3 = this.sideinfo.ch[1].gr[i31];
                if (frame3.lsf != 0) {
                    i16 = i32;
                    mpstr_tagVar2 = mpstr_tagVar;
                    iIII_get_scale_factors_1 = III_get_scale_factors_2(mpstr_tagVar2, iArr2[1], gr_info_sVar3, i16);
                } else {
                    i16 = i32;
                    mpstr_tagVar2 = mpstr_tagVar;
                    iIII_get_scale_factors_1 = III_get_scale_factors_1(mpstr_tagVar2, iArr2[1], gr_info_sVar3);
                }
                if (mpstr_tagVar2.pinfo == null) {
                    i17 = i35;
                } else {
                    mpstr_tagVar2.pinfo.sfbits[i6][1] = iIII_get_scale_factors_1;
                    int i37 = 0;
                    while (i37 < 39) {
                        mpstr_tagVar2.pinfo.sfb_s[i6][c2][i37] = iArr2[c2][i37];
                        i37++;
                        i35 = i35;
                        c2 = 1;
                    }
                    i17 = i35;
                }
                i11 = i16;
                i8 = i6;
                i9 = i25;
                if (III_dequantize_sample(mpstr_tagVar, this.hybridIn[1], iArr2[1], gr_info_sVar3, i36, iIII_get_scale_factors_1) != 0) {
                    return iSynth_1to1_ptr;
                }
                if (i33 != 0) {
                    for (int i38 = 0; i38 < 576; i38++) {
                        float f = this.hybridIn[0][i38];
                        float f2 = this.hybridIn[1][i38];
                        this.hybridIn[1][i38] = f - f2;
                        this.hybridIn[0][i38] = f + f2;
                    }
                }
                if (i11 != 0) {
                    III_i_stereo(this.hybridIn, iArr2[1], gr_info_sVar3, i36, i33, frame3.lsf);
                }
                if (i33 == 0 && i11 == 0) {
                    i10 = i17;
                    gr_info_sVar = gr_info_sVar3;
                    c = 0;
                    switch (i10) {
                        case 1:
                            iArr = iArr2;
                            fArr2 = this.hybridIn[0];
                            fArr3 = this.hybridIn[1];
                            i18 = 0;
                            i19 = 0;
                            i20 = 0;
                            while (i20 < gr_info_sVar.maxb * 18) {
                                fArr2[i18] = fArr3[i19];
                                i20++;
                                i18++;
                                i19++;
                            }
                            break;
                        case 2:
                        default:
                            iArr = iArr2;
                            break;
                        case 3:
                            fArr4 = this.hybridIn[c];
                            fArr5 = this.hybridIn[1];
                            i21 = 0;
                            i22 = 0;
                            i23 = 0;
                            while (true) {
                                iArr = iArr2;
                                if (i23 < gr_info_sVar.maxb * 18) {
                                    fArr4[i21] = fArr4[i21] + fArr5[i22];
                                    i23++;
                                    i21++;
                                    iArr2 = iArr;
                                    i22++;
                                }
                                break;
                            }
                            break;
                    }
                } else {
                    i10 = i17;
                }
                gr_info_sVar = gr_info_sVar3;
                c = 0;
                if (gr_info_sVar.maxb > this.sideinfo.ch[0].gr[i8].maxb) {
                    this.sideinfo.ch[0].gr[i8].maxb = gr_info_sVar.maxb;
                } else {
                    gr_info_sVar.maxb = this.sideinfo.ch[0].gr[i8].maxb;
                }
                switch (i10) {
                    case 1:
                        iArr = iArr2;
                        fArr2 = this.hybridIn[0];
                        fArr3 = this.hybridIn[1];
                        i18 = 0;
                        i19 = 0;
                        i20 = 0;
                        while (i20 < gr_info_sVar.maxb * 18) {
                            fArr2[i18] = fArr3[i19];
                            i20++;
                            i18++;
                            i19++;
                        }
                        break;
                    case 2:
                    default:
                        iArr = iArr2;
                        break;
                    case 3:
                        fArr4 = this.hybridIn[c];
                        fArr5 = this.hybridIn[1];
                        i21 = 0;
                        i22 = 0;
                        i23 = 0;
                        while (true) {
                            iArr = iArr2;
                            if (i23 < gr_info_sVar.maxb * 18) {
                                fArr4[i21] = fArr4[i21] + fArr5[i22];
                                i23++;
                                i21++;
                                iArr2 = iArr;
                                i22++;
                            }
                            break;
                        }
                        break;
                }
            }
            if (mpstr_tagVar2.pinfo == null) {
                i12 = i11;
                i13 = i33;
                frame = frame3;
            } else {
                mpstr_tagVar2.pinfo.bitrate = Common.tabsel_123[frame3.lsf][frame3.lay - 1][frame3.bitrate_index];
                mpstr_tagVar2.pinfo.sampfreq = Common.freqs[i36];
                mpstr_tagVar2.pinfo.emph = frame3.emphasis;
                mpstr_tagVar2.pinfo.crc = frame3.error_protection ? 1 : 0;
                mpstr_tagVar2.pinfo.padding = frame3.padding;
                mpstr_tagVar2.pinfo.stereo = frame3.stereo;
                mpstr_tagVar2.pinfo.js = frame3.mode == 1 ? 1 : 0;
                mpstr_tagVar2.pinfo.ms_stereo = i33;
                mpstr_tagVar2.pinfo.i_stereo = i11;
                mpstr_tagVar2.pinfo.maindata = this.sideinfo.main_data_begin;
                for (int i39 = 0; i39 < i34; i39++) {
                    MPG123.gr_info_s gr_info_sVar4 = this.sideinfo.ch[i39].gr[i8];
                    mpstr_tagVar2.pinfo.big_values[i8][i39] = gr_info_sVar4.big_values;
                    mpstr_tagVar2.pinfo.scalefac_scale[i8][i39] = gr_info_sVar4.scalefac_scale;
                    mpstr_tagVar2.pinfo.mixed[i8][i39] = gr_info_sVar4.mixed_block_flag;
                    mpstr_tagVar2.pinfo.mpg123blocktype[i8][i39] = gr_info_sVar4.block_type;
                    mpstr_tagVar2.pinfo.mainbits[i8][i39] = gr_info_sVar4.part2_3_length;
                    mpstr_tagVar2.pinfo.preflag[i8][i39] = gr_info_sVar4.preflag;
                    if (i8 == 1) {
                        mpstr_tagVar2.pinfo.scfsi[i39] = gr_info_sVar4.scfsi;
                    }
                }
                int i40 = 0;
                while (i40 < i34) {
                    MPG123.gr_info_s gr_info_sVar5 = this.sideinfo.ch[i40].gr[i8];
                    float f3 = mpstr_tagVar2.pinfo.scalefac_scale[i8][i40] == 0 ? 0.5f : 1.0f;
                    if (2 == gr_info_sVar5.block_type) {
                        int i41 = 0;
                        while (i41 < 3) {
                            int i42 = 0;
                            while (i42 < 12) {
                                int i43 = (i42 * 3) + i41;
                                mpstr_tagVar2.pinfo.sfb_s[i8][i40][i43] = ((double) (-f3)) * mpstr_tagVar2.pinfo.sfb_s[i8][i40][i43 - gr_info_sVar5.mixed_block_flag];
                                double[] dArr = mpstr_tagVar2.pinfo.sfb_s[i8][i40];
                                dArr[i43] = dArr[i43] - ((double) (mpstr_tagVar2.pinfo.sub_gain[i8][i40][i41] * 2));
                                i42++;
                                i33 = i33;
                                i11 = i11;
                                frame3 = frame3;
                            }
                            mpstr_tagVar2.pinfo.sfb_s[i8][i40][(i42 * 3) + i41] = mpstr_tagVar2.pinfo.sub_gain[i8][i40][i41] * (-2);
                            i41++;
                            i33 = i33;
                            i11 = i11;
                            frame3 = frame3;
                        }
                        i14 = i11;
                        i15 = i33;
                        frame2 = frame3;
                    } else {
                        i14 = i11;
                        i15 = i33;
                        frame2 = frame3;
                        for (int i44 = 0; i44 < 21; i44++) {
                            mpstr_tagVar2.pinfo.sfb[i8][i40][i44] = mpstr_tagVar2.pinfo.sfb_s[i8][i40][i44];
                            if (gr_info_sVar5.preflag != 0) {
                                double[] dArr2 = mpstr_tagVar2.pinfo.sfb[i8][i40];
                                dArr2[i44] = dArr2[i44] + ((double) pretab1[i44]);
                            }
                            double[] dArr3 = mpstr_tagVar2.pinfo.sfb[i8][i40];
                            dArr3[i44] = dArr3[i44] * ((double) (-f3));
                        }
                        mpstr_tagVar2.pinfo.sfb[i8][i40][21] = 0.0d;
                    }
                    i40++;
                    i33 = i15;
                    i11 = i14;
                    frame3 = frame2;
                }
                i12 = i11;
                i13 = i33;
                frame = frame3;
                for (int i45 = 0; i45 < i34; i45++) {
                    int i46 = 0;
                    for (int i47 = 0; i47 < 32; i47++) {
                        int i48 = 0;
                        while (i48 < 18) {
                            mpstr_tagVar2.pinfo.mpg123xr[i8][i45][i46] = this.hybridIn[i45][(i47 * 18) + i48];
                            i48++;
                            i46++;
                        }
                    }
                }
            }
            for (int i49 = 0; i49 < i34; i49++) {
                MPG123.gr_info_s gr_info_sVar6 = this.sideinfo.ch[i49].gr[i8];
                III_antialias(this.hybridIn[i49], gr_info_sVar6);
                III_hybrid(mpstr_tagVar, this.hybridIn[i49], this.hybridOut[i49], i49, gr_info_sVar6);
            }
            int i50 = 0;
            while (i50 < 18) {
                if (i10 >= 0) {
                    iSynth_1to1_ptr += iSynth.synth_1to1_mono_ptr(mpstr_tagVar, this.hybridOut[0], i50 * 32, fArr, processedBytes);
                } else {
                    MPGLib.ProcessedBytes processedBytes2 = new MPGLib.ProcessedBytes();
                    processedBytes2.pb = processedBytes.pb;
                    iSynth_1to1_ptr = iSynth_1to1_ptr + iSynth.synth_1to1_ptr(mpstr_tagVar, this.hybridOut[0], i50 * 32, 0, fArr, processedBytes2) + iSynth.synth_1to1_ptr(mpstr_tagVar, this.hybridOut[1], i50 * 32, 1, fArr, processedBytes);
                }
                i50++;
                i10 = i10;
            }
            i29 = i8 + 1;
            i2 = i34;
            i24 = 0;
            i5 = i7;
            i = i10;
            iArr2 = iArr;
            i27 = i36;
            i4 = i13;
            i25 = i9;
            i3 = i12;
            frame3 = frame;
        }
        return iSynth_1to1_ptr;
    }

    private static class bandInfoStruct {
        short[] longDiff;
        short[] longIdx;
        short[] shortDiff;
        short[] shortIdx;

        public bandInfoStruct(short[] lIdx, short[] lDiff, short[] sIdx, short[] sDiff) {
            this.longIdx = new short[23];
            this.longDiff = new short[22];
            this.shortIdx = new short[14];
            this.shortDiff = new short[13];
            this.longIdx = lIdx;
            this.longDiff = lDiff;
            this.shortIdx = sIdx;
            this.shortDiff = sDiff;
        }
    }
}
