package net.sourceforge.lame.mpg;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes3.dex */
public class Layer2 {
    private static final double[] mulmul = {0.0d, -0.6666666666666666d, 0.6666666666666666d, 0.2857142857142857d, 0.13333333333333333d, 0.06451612903225806d, 0.031746031746031744d, 0.015748031496062992d, 0.00784313725490196d, 0.003913894324853229d, 0.0019550342130987292d, 9.770395701025891E-4d, 4.884004884004884E-4d, 2.4417043096081065E-4d, 1.2207776353537203E-4d, 6.103701895199438E-5d, 3.0518043793392844E-5d, -0.8d, -0.4d, 0.4d, 0.8d, -0.8888888888888888d, -0.4444444444444444d, -0.2222222222222222d, 0.2222222222222222d, 0.4444444444444444d, 0.8888888888888888d};
    private static final int[][][] translate = {new int[][]{new int[]{0, 2, 2, 2, 2, 2, 2, 0, 0, 0, 1, 1, 1, 1, 1, 0}, new int[]{0, 2, 2, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0}}, new int[][]{new int[]{0, 2, 2, 2, 2, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0}, new int[]{0, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}}, new int[][]{new int[]{0, 3, 3, 3, 3, 3, 3, 0, 0, 0, 1, 1, 1, 1, 1, 0}, new int[]{0, 3, 3, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0}}};
    private Common common;
    private int itable;
    private final int[] grp_3tab = new int[96];
    private final int[] grp_5tab = new int[384];
    private final int[] grp_9tab = new int[3072];
    private final int[][] tables = {this.grp_3tab, this.grp_5tab, this.grp_9tab};
    private final int[][] table = {null, null, null, this.grp_3tab, null, this.grp_5tab, null, null, null, this.grp_9tab};
    private final int[][] base = {new int[]{1, 0, 2}, new int[]{17, 18, 0, 19, 20}, new int[]{21, 1, 22, 23, 0, 24, 25, 2, 26}};
    private final int[] tablen = {3, 5, 9};
    private final L2Tables.al_table2[][] tables2 = {L2Tables.alloc_0, L2Tables.alloc_1, L2Tables.alloc_2, L2Tables.alloc_3, L2Tables.alloc_4};
    private final int[] sblims = {27, 30, 8, 12, 30};
    private int[] scfsi_buf = new int[64];

    public Layer2(Common c) {
        this.common = c;
    }

    public void init_layer2() {
        for (int i = 0; i < 3; i++) {
            this.itable = 0;
            int len = this.tablen[i];
            for (int j = 0; j < len; j++) {
                for (int k = 0; k < len; k++) {
                    for (int l = 0; l < len; l++) {
                        int[] iArr = this.tables[i];
                        int i2 = this.itable;
                        this.itable = i2 + 1;
                        iArr[i2] = this.base[i][l];
                        int[] iArr2 = this.tables[i];
                        int i3 = this.itable;
                        this.itable = i3 + 1;
                        iArr2[i3] = this.base[i][k];
                        int[] iArr3 = this.tables[i];
                        int i4 = this.itable;
                        this.itable = i4 + 1;
                        iArr3[i4] = this.base[i][j];
                    }
                }
            }
        }
        for (int k2 = 0; k2 < 27; k2++) {
            double m = mulmul[k2];
            float[] table = this.common.muls[k2];
            int tablePos = 0;
            int j2 = 3;
            int i5 = 0;
            while (i5 < 63) {
                table[tablePos] = (float) (Math.pow(2.0d, ((double) j2) / 3.0d) * m);
                i5++;
                j2--;
                tablePos++;
            }
            int tablePos2 = tablePos + 1;
            table[tablePos] = 0.0f;
        }
    }

    private void II_step_one(MPGLib.mpstr_tag mp, int[] bit_alloc, int[] scale, Frame fr) {
        int scalePos = 0;
        int stereo = fr.stereo - 1;
        int sblimit = fr.II_sblimit;
        int jsbound = fr.jsbound;
        int sblimit2 = fr.II_sblimit << stereo;
        int alloc1 = 0;
        int bita = 0;
        if (stereo != 0) {
            int i = jsbound;
            while (i != 0) {
                int bita2 = bita + 1;
                Common common = this.common;
                int step = fr.alloc[alloc1].bits;
                bit_alloc[bita] = (char) common.getbits(mp, step);
                bita = bita2 + 1;
                bit_alloc[bita2] = (char) this.common.getbits(mp, step);
                i--;
                alloc1 += 1 << step;
            }
            int i2 = sblimit - jsbound;
            while (i2 != 0) {
                Common common2 = this.common;
                int step2 = fr.alloc[alloc1].bits;
                bit_alloc[bita + 0] = (char) common2.getbits(mp, step2);
                bit_alloc[bita + 1] = bit_alloc[bita + 0];
                bita += 2;
                i2--;
                alloc1 += 1 << step2;
            }
            int bita3 = 0;
            int scfsi = 0;
            int i3 = sblimit2;
            while (i3 != 0) {
                int bita4 = bita3 + 1;
                if (bit_alloc[bita3] != 0) {
                    this.scfsi_buf[scfsi] = (char) this.common.getbits_fast(mp, 2);
                    scfsi++;
                }
                i3--;
                bita3 = bita4;
            }
        } else {
            int i4 = sblimit;
            while (i4 != 0) {
                Common common3 = this.common;
                int step3 = fr.alloc[alloc1].bits;
                bit_alloc[bita] = (char) common3.getbits(mp, step3);
                i4--;
                alloc1 += 1 << step3;
                bita++;
            }
            int bita5 = 0;
            int scfsi2 = 0;
            int i5 = sblimit;
            while (i5 != 0) {
                int bita6 = bita5 + 1;
                if (bit_alloc[bita5] != 0) {
                    this.scfsi_buf[scfsi2] = (char) this.common.getbits_fast(mp, 2);
                    scfsi2++;
                }
                i5--;
                bita5 = bita6;
            }
        }
        int bita7 = 0;
        int scfsi3 = 0;
        int i6 = sblimit2;
        while (i6 != 0) {
            int bita8 = bita7 + 1;
            if (bit_alloc[bita7] != 0) {
                int scfsi4 = scfsi3 + 1;
                switch (this.scfsi_buf[scfsi3]) {
                    case 0:
                        int scalePos2 = scalePos + 1;
                        scale[scalePos] = this.common.getbits_fast(mp, 6);
                        int scalePos3 = scalePos2 + 1;
                        scale[scalePos2] = this.common.getbits_fast(mp, 6);
                        scale[scalePos3] = this.common.getbits_fast(mp, 6);
                        scalePos = scalePos3 + 1;
                        scfsi3 = scfsi4;
                        break;
                    case 1:
                        int scalePos4 = scalePos + 1;
                        int sc = this.common.getbits_fast(mp, 6);
                        scale[scalePos] = sc;
                        int scalePos5 = scalePos4 + 1;
                        scale[scalePos4] = sc;
                        scale[scalePos5] = this.common.getbits_fast(mp, 6);
                        scalePos = scalePos5 + 1;
                        scfsi3 = scfsi4;
                        break;
                    case 2:
                        int scalePos6 = scalePos + 1;
                        int sc2 = this.common.getbits_fast(mp, 6);
                        scale[scalePos] = sc2;
                        int scalePos7 = scalePos6 + 1;
                        scale[scalePos6] = sc2;
                        scale[scalePos7] = sc2;
                        scalePos = scalePos7 + 1;
                        scfsi3 = scfsi4;
                        break;
                    default:
                        int scalePos8 = scalePos + 1;
                        scale[scalePos] = this.common.getbits_fast(mp, 6);
                        int scalePos9 = scalePos8 + 1;
                        int sc3 = this.common.getbits_fast(mp, 6);
                        scale[scalePos8] = sc3;
                        scale[scalePos9] = sc3;
                        scalePos = scalePos9 + 1;
                        scfsi3 = scfsi4;
                        break;
                }
            }
            i6--;
            bita7 = bita8;
        }
    }

    private void II_step_two(MPGLib.mpstr_tag mp, int[] bit_alloc, float[][][] fraction, int[] scale, Frame fr, int x1) {
        MPGLib.mpstr_tag mpstr_tagVar = mp;
        Frame frame = fr;
        int scalePos = 0;
        int stereo = frame.stereo;
        int sblimit = frame.II_sblimit;
        int jsbound = frame.jsbound;
        int alloc1 = 0;
        int bita = 0;
        int i = 0;
        while (true) {
            char c = 0;
            char c2 = 1;
            if (i >= jsbound) {
                break;
            }
            int step = frame.alloc[alloc1].bits;
            int j = 0;
            while (j < stereo) {
                int bita2 = bita + 1;
                int ba = bit_alloc[bita];
                if (ba != 0) {
                    int alloc2 = alloc1 + ba;
                    int k = frame.alloc[alloc2].bits;
                    int d1 = frame.alloc[alloc2].d;
                    if (d1 < 0) {
                        float cm = this.common.muls[k][scale[scalePos + x1]];
                        fraction[j][c][i] = (this.common.getbits(mpstr_tagVar, k) + d1) * cm;
                        fraction[j][c2][i] = (this.common.getbits(mpstr_tagVar, k) + d1) * cm;
                        fraction[j][2][i] = (this.common.getbits(mpstr_tagVar, k) + d1) * cm;
                    } else {
                        int m = scale[scalePos + x1];
                        int idx = this.common.getbits(mpstr_tagVar, k);
                        int tab = idx + idx + idx;
                        int tab2 = tab + 1;
                        fraction[j][0][i] = this.common.muls[this.table[d1][tab]][m];
                        fraction[j][1][i] = this.common.muls[this.table[d1][tab2]][m];
                        fraction[j][2][i] = this.common.muls[this.table[d1][tab2 + 1]][m];
                    }
                    scalePos += 3;
                } else {
                    float[] fArr = fraction[j][0];
                    float[] fArr2 = fraction[j][1];
                    fraction[j][2][i] = 0.0f;
                    fArr2[i] = 0.0f;
                    fArr[i] = 0.0f;
                }
                j++;
                bita = bita2;
                c = 0;
                c2 = 1;
            }
            i++;
            alloc1 += 1 << step;
        }
        int i2 = jsbound;
        while (i2 < sblimit) {
            int step2 = frame.alloc[alloc1].bits;
            int bita3 = bita + 1;
            int bita4 = bita3 + 1;
            int ba2 = bit_alloc[bita3];
            if (ba2 != 0) {
                int alloc3 = alloc1 + ba2;
                int k2 = frame.alloc[alloc3].bits;
                int d2 = frame.alloc[alloc3].d;
                if (d2 < 0) {
                    float cm2 = this.common.muls[k2][scale[scalePos + x1 + 3]];
                    float[] fArr3 = fraction[1][0];
                    float[] fArr4 = fraction[0][0];
                    float f = this.common.getbits(mpstr_tagVar, k2) + d2;
                    fArr4[i2] = f;
                    fArr3[i2] = f * cm2;
                    float[] fArr5 = fraction[1][1];
                    float[] fArr6 = fraction[0][1];
                    float f2 = this.common.getbits(mpstr_tagVar, k2) + d2;
                    fArr6[i2] = f2;
                    fArr5[i2] = f2 * cm2;
                    float[] fArr7 = fraction[1][2];
                    float[] fArr8 = fraction[0][2];
                    float f3 = this.common.getbits(mpstr_tagVar, k2) + d2;
                    fArr8[i2] = f3;
                    fArr7[i2] = f3 * cm2;
                    float cm3 = this.common.muls[k2][scale[scalePos + x1]];
                    float[] fArr9 = fraction[0][0];
                    fArr9[i2] = fArr9[i2] * cm3;
                    float[] fArr10 = fraction[0][1];
                    fArr10[i2] = fArr10[i2] * cm3;
                    float[] fArr11 = fraction[0][2];
                    fArr11[i2] = fArr11[i2] * cm3;
                } else {
                    int m1 = scale[scalePos + x1];
                    int m2 = scale[scalePos + x1 + 3];
                    int idx2 = this.common.getbits(mpstr_tagVar, k2);
                    int tab3 = idx2 + idx2 + idx2;
                    fraction[0][0][i2] = this.common.muls[this.table[d2][tab3]][m1];
                    int tab4 = tab3 + 1;
                    fraction[1][0][i2] = this.common.muls[this.table[d2][tab3]][m2];
                    fraction[0][1][i2] = this.common.muls[this.table[d2][tab4]][m1];
                    int tab5 = tab4 + 1;
                    fraction[1][1][i2] = this.common.muls[this.table[d2][tab4]][m2];
                    fraction[0][2][i2] = this.common.muls[this.table[d2][tab5]][m1];
                    fraction[1][2][i2] = this.common.muls[this.table[d2][tab5]][m2];
                }
                scalePos += 6;
            } else {
                jsbound = jsbound;
                float[] fArr12 = fraction[0][0];
                float[] fArr13 = fraction[0][1];
                float[] fArr14 = fraction[0][2];
                float[] fArr15 = fraction[1][0];
                float[] fArr16 = fraction[1][1];
                fraction[1][2][i2] = 0.0f;
                fArr16[i2] = 0.0f;
                fArr15[i2] = 0.0f;
                fArr14[i2] = 0.0f;
                fArr13[i2] = 0.0f;
                fArr12[i2] = 0.0f;
            }
            i2++;
            alloc1 += 1 << step2;
            mpstr_tagVar = mp;
            frame = fr;
            bita = bita4;
            jsbound = jsbound;
        }
        for (int i3 = sblimit; i3 < 32; i3++) {
            for (int j2 = 0; j2 < stereo; j2++) {
                float[] fArr17 = fraction[j2][0];
                float[] fArr18 = fraction[j2][1];
                fraction[j2][2][i3] = 0.0f;
                fArr18[i3] = 0.0f;
                fArr17[i3] = 0.0f;
            }
        }
    }

    private void II_select_table(Frame fr) {
        int table;
        if (fr.lsf != 0) {
            table = 4;
        } else {
            table = translate[fr.sampling_frequency][2 - fr.stereo][fr.bitrate_index];
        }
        int sblim = this.sblims[table];
        fr.alloc = this.tables2[table];
        fr.II_sblimit = sblim;
    }

    public <T> int do_layer2(MPGLib.mpstr_tag mp, float[] pcm_sample, MPGLib.ProcessedBytes pcm_point, Interface.ISynth synth) {
        int j;
        float[][][] fraction = (float[][][]) Array.newInstance((Class<?>) Float.TYPE, 2, 4, 32);
        int[] bit_alloc = new int[64];
        int[] scale = new int[192];
        Frame fr = mp.fr;
        int stereo = fr.stereo;
        int single = fr.single;
        II_select_table(fr);
        fr.jsbound = fr.mode == 1 ? (fr.mode_ext << 2) + 4 : fr.II_sblimit;
        int single2 = (stereo == 1 || single == 3) ? 0 : single;
        II_step_one(mp, bit_alloc, scale, fr);
        int clip = 0;
        int i = 0;
        while (i < 12) {
            int i2 = i;
            int stereo2 = stereo;
            II_step_two(mp, bit_alloc, fraction, scale, fr, i >> 2);
            int j2 = 0;
            while (j2 < 3) {
                if (single2 >= 0) {
                    clip += synth.synth_1to1_mono_ptr(mp, fraction[single2][j2], 0, pcm_sample, pcm_point);
                    j = j2;
                } else {
                    MPGLib.ProcessedBytes p1 = new MPGLib.ProcessedBytes();
                    p1.pb = pcm_point.pb;
                    j = j2;
                    clip = clip + synth.synth_1to1_ptr(mp, fraction[0][j2], 0, 0, pcm_sample, p1) + synth.synth_1to1_ptr(mp, fraction[1][j], 0, 1, pcm_sample, pcm_point);
                }
                j2 = j + 1;
            }
            i = i2 + 1;
            stereo = stereo2;
        }
        return clip;
    }
}
