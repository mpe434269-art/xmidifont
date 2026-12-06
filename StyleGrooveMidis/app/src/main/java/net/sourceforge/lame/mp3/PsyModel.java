package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;
import java.util.Arrays;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes8.dex */
public class PsyModel {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final float DELBARK = 0.34f;
    private static final int I1LIMIT = 8;
    private static final int I2LIMIT = 23;
    private static final float LN_TO_LOG10 = 0.23025851f;
    private static final float LOG10 = 2.3025851f;
    private static final int MLIMIT = 15;
    public static final float NSATTACKTHRE = 4.4f;
    public static final int NSATTACKTHRE_S = 25;
    private static final int NSFIRLEN = 21;
    private static final float NS_MSFIX = 3.5f;
    private static final float NS_PREECHO_ATT0 = 0.8f;
    private static final float NS_PREECHO_ATT1 = 0.6f;
    private static final float NS_PREECHO_ATT2 = 0.3f;
    private static final float VO_SCALE = 8.974871E-12f;
    private static final int rpelev = 2;
    private static final int rpelev2 = 16;
    private static final int rpelev2_s = 16;
    private static final int rpelev_s = 2;
    private static final float temporalmask_sustain_sec = 0.01f;
    private FFT fft = new FFT();
    private float ma_max_i1;
    private float ma_max_i2;
    private float ma_max_m;
    private static final float[] tab = {1.0f, 0.79433f, 0.63096f, 0.63096f, 0.63096f, 0.63096f, 0.63096f, 0.25119f, 0.11749f};
    private static final float[] table1 = {11.052965f, 10.48704f, 9.95005f, 9.024737f, 8.185493f, 7.044087f, 6.0618873f, 5.2166557f, 4.4892707f, 3.8632689f, 3.324605f, 2.861037f, 2.4621062f, 2.150857f, 1.8789283f, 1.7170432f, 1.5691069f, 1.4555941f, 1.3503137f, 1.2715945f, 1.1974487f, 1.1361427f, 1.0779837f, 1.038259f, 1.0f};
    private static final float[] table2 = {1.7782757f, 1.8463104f, 1.916951f, 1.9459414f, 1.9753741f, 1.8325038f, 1.6999466f, 1.4962426f, 1.31694f, 1.0f};
    private static final float[] table3 = {5.539622f, 5.2559686f, 4.9868693f, 4.5230656f, 4.1024475f, 3.5304155f, 3.0381534f, 2.6145275f, 2.24997f, 1.9362165f, 1.6662421f, 1.4339106f, 1.2339654f, 1.0779837f};
    private static final float[] table2_ = {1.7782757f, 1.8463104f, 1.916951f, 1.9459414f, 1.9753741f, 1.8325038f, 1.6999466f, 1.4962426f, 1.31694f, 1.0f};
    private static final float[] regcoef_s = {11.8f, 13.6f, 17.2f, 32.0f, 46.5f, 51.3f, 57.5f, 67.1f, 71.5f, 84.6f, 97.6f, 130.0f};
    private static final float[] regcoef_l = {6.8f, 5.8f, 5.8f, 6.4f, 6.5f, 9.9f, 12.1f, 14.4f, 15.0f, 18.9f, 21.6f, 26.9f, 34.2f, 40.2f, 46.8f, 56.5f, 60.7f, 73.9f, 85.7f, 93.4f, 126.1f};
    private static final float[] fircoef = {-1.730326E-17f, -0.01703172f, -1.349528E-17f, 0.0418072f, -6.73278E-17f, -0.0876324f, -3.0835E-17f, 0.1863476f, -1.104424E-16f, -0.627638f};
    private static final float[] fircoef_ = {-1.730326E-17f, -0.01703172f, -1.349528E-17f, 0.0418072f, -6.73278E-17f, -0.0876324f, -3.0835E-17f, 0.1863476f, -1.104424E-16f, -0.627638f};

    private static final float NON_LINEAR_SCALE_ENERGY(float x) {
        return x;
    }

    private float psycho_loudness_approx(float[] energy, LameInternalFlags gfc) {
        float loudness_power = 0.0f;
        for (int i = 0; i < 512; i++) {
            loudness_power += energy[i] * gfc.ATH.eql_w[i];
        }
        return loudness_power * VO_SCALE;
    }

    private void compute_ffts(LameGlobalFlags gfp, float[] fftenergy, float[][] fftenergy_s, float[][] wsamp_l, int wsamp_lPos, float[][][] wsamp_s, int wsamp_sPos, int gr_out, int chn, float[][] buffer, int bufPos) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (chn < 2) {
            this.fft.fft_long(gfc, wsamp_l[wsamp_lPos], chn, buffer, bufPos);
            this.fft.fft_short(gfc, wsamp_s[wsamp_sPos], chn, buffer, bufPos);
        } else if (chn == 2) {
            for (int j = 1023; j >= 0; j--) {
                float l = wsamp_l[wsamp_lPos + 0][j];
                float r = wsamp_l[wsamp_lPos + 1][j];
                wsamp_l[wsamp_lPos + 0][j] = (l + r) * 1.4142135f * 0.5f;
                wsamp_l[wsamp_lPos + 1][j] = (l - r) * 1.4142135f * 0.5f;
            }
            for (int b = 2; b >= 0; b--) {
                for (int j2 = 255; j2 >= 0; j2--) {
                    float l2 = wsamp_s[wsamp_sPos + 0][b][j2];
                    float r2 = wsamp_s[wsamp_sPos + 1][b][j2];
                    wsamp_s[wsamp_sPos + 0][b][j2] = (l2 + r2) * 1.4142135f * 0.5f;
                    wsamp_s[wsamp_sPos + 1][b][j2] = (l2 - r2) * 1.4142135f * 0.5f;
                }
            }
        }
        int b2 = wsamp_lPos + 0;
        fftenergy[0] = NON_LINEAR_SCALE_ENERGY(wsamp_l[b2][0]);
        fftenergy[0] = fftenergy[0] * fftenergy[0];
        for (int j3 = 511; j3 >= 0; j3--) {
            float re = wsamp_l[wsamp_lPos + 0][512 - j3];
            float im = wsamp_l[wsamp_lPos + 0][j3 + 512];
            fftenergy[512 - j3] = NON_LINEAR_SCALE_ENERGY(((re * re) + (im * im)) * 0.5f);
        }
        for (int b3 = 2; b3 >= 0; b3--) {
            fftenergy_s[b3][0] = wsamp_s[wsamp_sPos + 0][b3][0];
            float[] fArr = fftenergy_s[b3];
            fArr[0] = fArr[0] * fftenergy_s[b3][0];
            for (int j4 = 127; j4 >= 0; j4--) {
                float re2 = wsamp_s[wsamp_sPos + 0][b3][128 - j4];
                float im2 = wsamp_s[wsamp_sPos + 0][b3][j4 + Synth.WAH_PROGRAM];
                fftenergy_s[b3][128 - j4] = NON_LINEAR_SCALE_ENERGY(((re2 * re2) + (im2 * im2)) * 0.5f);
            }
        }
        float totalenergy = 0.0f;
        for (int j5 = 11; j5 < 513; j5++) {
            totalenergy += fftenergy[j5];
        }
        gfc.tot_ener[chn] = totalenergy;
        if (gfp.analysis) {
            for (int j6 = 0; j6 < 513; j6++) {
                gfc.pinfo.energy[gr_out][chn][j6] = gfc.pinfo.energy_save[chn][j6];
                gfc.pinfo.energy_save[chn][j6] = fftenergy[j6];
            }
            gfc.pinfo.pe[gr_out][chn] = gfc.pe[chn];
        }
        if (gfp.athaa_loudapprox == 2 && chn < 2) {
            gfc.loudness_sq[gr_out][chn] = gfc.loudness_sq_save[chn];
            gfc.loudness_sq_save[chn] = psycho_loudness_approx(fftenergy, gfc);
        }
    }

    private void init_mask_add_max_values() {
        this.ma_max_i1 = (float) Math.pow(10.0d, 0.5625d);
        this.ma_max_i2 = (float) Math.pow(10.0d, 1.5d);
        this.ma_max_m = (float) Math.pow(10.0d, 1.5d);
    }

    private float mask_add(float m1, float m2, int kk, int b, LameInternalFlags gfc, int shortblock) {
        float ratio;
        float m3;
        if (m2 > m1) {
            if (m2 < this.ma_max_i2 * m1) {
                ratio = m2 / m1;
            } else {
                float ratio2 = m1 + m2;
                return ratio2;
            }
        } else {
            if (m1 >= this.ma_max_i2 * m2) {
                return m1 + m2;
            }
            ratio = m1 / m2;
        }
        if (m1 < 0.0f) {
            throw new AssertionError();
        }
        if (m2 < 0.0f) {
            throw new AssertionError();
        }
        float m4 = m1 + m2;
        if ((((long) (b + 3)) & 4294967295L) <= 6) {
            if (ratio >= this.ma_max_i1) {
                return m4;
            }
            return table2[(int) Util.FAST_LOG10_X(ratio, 16.0f)] * m4;
        }
        int i = (int) Util.FAST_LOG10_X(ratio, 16.0f);
        if (shortblock != 0) {
            m3 = gfc.ATH.cb_s[kk] * gfc.ATH.adjust;
        } else {
            m3 = gfc.ATH.cb_l[kk] * gfc.ATH.adjust;
        }
        if (m3 < 0.0f) {
            throw new AssertionError();
        }
        if (m4 >= this.ma_max_m * m3) {
            return table1[i] * m4;
        }
        if (m4 > m3) {
            float f = 1.0f;
            if (i <= 13) {
                f = table3[i];
            }
            float r = Util.FAST_LOG10_X(m4 / m3, 0.6666667f);
            return (((table1[i] - f) * r) + f) * m4;
        }
        if (i > 13) {
            return m4;
        }
        return table3[i] * m4;
    }

    private float vbrpsy_mask_add(float m1, float m2, int b) {
        float ratio;
        if (m1 < 0.0f) {
            m1 = 0.0f;
        }
        if (m2 < 0.0f) {
            m2 = 0.0f;
        }
        if (m1 <= 0.0f) {
            return m2;
        }
        if (m2 <= 0.0f) {
            return m1;
        }
        if (m2 > m1) {
            ratio = m2 / m1;
        } else {
            ratio = m1 / m2;
        }
        if (-2 <= b && b <= 2) {
            if (ratio >= this.ma_max_i1) {
                return m1 + m2;
            }
            int i = (int) Util.FAST_LOG10_X(ratio, 16.0f);
            return (m1 + m2) * table2_[i];
        }
        if (ratio < this.ma_max_i2) {
            return m1 + m2;
        }
        if (m1 < m2) {
            return m2;
        }
        return m1;
    }

    private void calc_interchannel_masking(LameGlobalFlags gfp, float ratio) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfc.channels_out > 1) {
            for (int sb = 0; sb < 22; sb++) {
                float l = gfc.thm[0].l[sb];
                float r = gfc.thm[1].l[sb];
                float[] fArr = gfc.thm[0].l;
                fArr[sb] = fArr[sb] + (r * ratio);
                float[] fArr2 = gfc.thm[1].l;
                fArr2[sb] = fArr2[sb] + (l * ratio);
            }
            for (int sb2 = 0; sb2 < 13; sb2++) {
                for (int sblock = 0; sblock < 3; sblock++) {
                    float l2 = gfc.thm[0].s[sb2][sblock];
                    float r2 = gfc.thm[1].s[sb2][sblock];
                    float[] fArr3 = gfc.thm[0].s[sb2];
                    fArr3[sblock] = fArr3[sblock] + (r2 * ratio);
                    float[] fArr4 = gfc.thm[1].s[sb2];
                    fArr4[sblock] = fArr4[sblock] + (l2 * ratio);
                }
            }
        }
    }

    private void msfix1(LameInternalFlags gfc) {
        for (int sb = 0; sb < 22; sb++) {
            if (gfc.thm[0].l[sb] <= ((double) gfc.thm[1].l[sb]) * 1.58d && gfc.thm[1].l[sb] <= ((double) gfc.thm[0].l[sb]) * 1.58d) {
                float mld = gfc.mld_l[sb] * gfc.en[3].l[sb];
                float rmid = Math.max(gfc.thm[2].l[sb], Math.min(gfc.thm[3].l[sb], mld));
                float mld2 = gfc.mld_l[sb] * gfc.en[2].l[sb];
                float rside = Math.max(gfc.thm[3].l[sb], Math.min(gfc.thm[2].l[sb], mld2));
                gfc.thm[2].l[sb] = rmid;
                gfc.thm[3].l[sb] = rside;
            }
        }
        for (int sb2 = 0; sb2 < 13; sb2++) {
            for (int sblock = 0; sblock < 3; sblock++) {
                if (gfc.thm[0].s[sb2][sblock] <= ((double) gfc.thm[1].s[sb2][sblock]) * 1.58d && gfc.thm[1].s[sb2][sblock] <= ((double) gfc.thm[0].s[sb2][sblock]) * 1.58d) {
                    float mld3 = gfc.mld_s[sb2] * gfc.en[3].s[sb2][sblock];
                    float rmid2 = Math.max(gfc.thm[2].s[sb2][sblock], Math.min(gfc.thm[3].s[sb2][sblock], mld3));
                    float mld4 = gfc.mld_s[sb2] * gfc.en[2].s[sb2][sblock];
                    float rside2 = Math.max(gfc.thm[3].s[sb2][sblock], Math.min(gfc.thm[2].s[sb2][sblock], mld4));
                    gfc.thm[2].s[sb2][sblock] = rmid2;
                    gfc.thm[3].s[sb2][sblock] = rside2;
                }
            }
        }
    }

    private void ns_msfix(LameInternalFlags gfc, float msfix, float athadjust) {
        float athlower = (float) Math.pow(10.0d, athadjust);
        float msfix2 = msfix * 2.0f;
        float msfix3 = msfix * 2.0f;
        int sb = 0;
        while (true) {
            float f = 0.0f;
            char c = 0;
            if (sb < 22) {
                float ath = gfc.ATH.cb_l[gfc.bm_l[sb]] * athlower;
                float thmLR = Math.min(Math.max(gfc.thm[0].l[sb], ath), Math.max(gfc.thm[1].l[sb], ath));
                float thmM = Math.max(gfc.thm[2].l[sb], ath);
                float thmS = Math.max(gfc.thm[3].l[sb], ath);
                if (thmLR * msfix2 < thmM + thmS) {
                    float f2 = (thmLR * msfix3) / (thmM + thmS);
                    thmM *= f2;
                    thmS *= f2;
                    if (thmM + thmS <= 0.0f) {
                        throw new AssertionError();
                    }
                }
                gfc.thm[2].l[sb] = Math.min(thmM, gfc.thm[2].l[sb]);
                gfc.thm[3].l[sb] = Math.min(thmS, gfc.thm[3].l[sb]);
                sb++;
            } else {
                float athlower2 = athlower * 0.25f;
                int sb2 = 0;
                while (sb2 < 13) {
                    int sblock = 0;
                    while (sblock < 3) {
                        float ath2 = gfc.ATH.cb_s[gfc.bm_s[sb2]] * athlower2;
                        float thmLR2 = Math.min(Math.max(gfc.thm[c].s[sb2][sblock], ath2), Math.max(gfc.thm[1].s[sb2][sblock], ath2));
                        float thmM2 = Math.max(gfc.thm[2].s[sb2][sblock], ath2);
                        float thmS2 = Math.max(gfc.thm[3].s[sb2][sblock], ath2);
                        if (thmLR2 * msfix2 < thmM2 + thmS2) {
                            float f3 = (thmLR2 * msfix2) / (thmM2 + thmS2);
                            thmM2 *= f3;
                            thmS2 *= f3;
                            if (thmM2 + thmS2 <= f) {
                                throw new AssertionError();
                            }
                        }
                        gfc.thm[2].s[sb2][sblock] = Math.min(gfc.thm[2].s[sb2][sblock], thmM2);
                        gfc.thm[3].s[sb2][sblock] = Math.min(gfc.thm[3].s[sb2][sblock], thmS2);
                        sblock++;
                        f = 0.0f;
                        c = 0;
                    }
                    sb2++;
                    f = 0.0f;
                    c = 0;
                }
                return;
            }
        }
    }

    private void convert_partition2scalefac_s(LameInternalFlags gfc, float[] eb, float[] thr, int chn, int sblock) {
        float enn = 0.0f;
        float thmm = 0.0f;
        int sb = 0;
        int b = 0;
        while (sb < 13) {
            int bo_s_sb = gfc.bo_s[sb];
            int npart_s = gfc.npart_s;
            int b_lim = bo_s_sb < npart_s ? bo_s_sb : npart_s;
            while (b < b_lim) {
                if (eb[b] < 0.0f) {
                    throw new AssertionError();
                }
                if (thr[b] < 0.0f) {
                    throw new AssertionError();
                }
                enn += eb[b];
                thmm += thr[b];
                b++;
            }
            gfc.en[chn].s[sb][sblock] = enn;
            gfc.thm[chn].s[sb][sblock] = thmm;
            if (b >= npart_s) {
                sb++;
                break;
            }
            if (eb[b] < 0.0f) {
                throw new AssertionError();
            }
            if (thr[b] < 0.0f) {
                throw new AssertionError();
            }
            float w_curr = gfc.PSY.bo_s_weight[sb];
            float w_next = 1.0f - w_curr;
            float enn2 = eb[b] * w_curr;
            float enn3 = thr[b];
            float thmm2 = enn3 * w_curr;
            float[] fArr = gfc.en[chn].s[sb];
            fArr[sblock] = fArr[sblock] + enn2;
            float[] fArr2 = gfc.thm[chn].s[sb];
            fArr2[sblock] = fArr2[sblock] + thmm2;
            float enn4 = eb[b] * w_next;
            float enn5 = thr[b];
            float thmm3 = w_next * enn5;
            b++;
            sb++;
            thmm = thmm3;
            enn = enn4;
        }
        while (sb < 13) {
            gfc.en[chn].s[sb][sblock] = 0.0f;
            gfc.thm[chn].s[sb][sblock] = 0.0f;
            sb++;
        }
    }

    private void convert_partition2scalefac_l(LameInternalFlags gfc, float[] eb, float[] thr, int chn) {
        float enn = 0.0f;
        float thmm = 0.0f;
        int sb = 0;
        int b = 0;
        while (sb < 22) {
            int bo_l_sb = gfc.bo_l[sb];
            int npart_l = gfc.npart_l;
            int b_lim = bo_l_sb < npart_l ? bo_l_sb : npart_l;
            while (b < b_lim) {
                if (eb[b] < 0.0f) {
                    throw new AssertionError();
                }
                if (thr[b] < 0.0f) {
                    throw new AssertionError();
                }
                enn += eb[b];
                thmm += thr[b];
                b++;
            }
            gfc.en[chn].l[sb] = enn;
            gfc.thm[chn].l[sb] = thmm;
            if (b >= npart_l) {
                sb++;
                break;
            }
            if (eb[b] < 0.0f) {
                throw new AssertionError();
            }
            if (thr[b] < 0.0f) {
                throw new AssertionError();
            }
            float w_curr = gfc.PSY.bo_l_weight[sb];
            float w_next = 1.0f - w_curr;
            float enn2 = eb[b] * w_curr;
            float enn3 = thr[b];
            float thmm2 = enn3 * w_curr;
            float[] fArr = gfc.en[chn].l;
            fArr[sb] = fArr[sb] + enn2;
            float[] fArr2 = gfc.thm[chn].l;
            fArr2[sb] = fArr2[sb] + thmm2;
            float enn4 = eb[b] * w_next;
            float enn5 = thr[b];
            float thmm3 = w_next * enn5;
            b++;
            sb++;
            thmm = thmm3;
            enn = enn4;
        }
        while (sb < 22) {
            gfc.en[chn].l[sb] = 0.0f;
            gfc.thm[chn].l[sb] = 0.0f;
            sb++;
        }
    }

    private void compute_masking_s(LameGlobalFlags gfp, float[][] fftenergy_s, float[] eb, float[] thr, int chn, int sblock) {
        LameInternalFlags gfc = gfp.internal_flags;
        int j = 0;
        int b = 0;
        while (b < gfc.npart_s) {
            float ebb = 0.0f;
            float m = 0.0f;
            int n = gfc.numlines_s[b];
            int i = 0;
            while (i < n) {
                float el = fftenergy_s[sblock][j];
                ebb += el;
                if (m < el) {
                    m = el;
                }
                i++;
                j++;
            }
            eb[b] = ebb;
            b++;
        }
        if (b != gfc.npart_s) {
            throw new AssertionError();
        }
        if (j != 129) {
            throw new AssertionError();
        }
        int b2 = 0;
        int j2 = 0;
        while (b2 < gfc.npart_s) {
            int kk = gfc.s3ind_s[b2][0];
            int j3 = j2 + 1;
            float ecb = gfc.s3_ss[j2] * eb[kk];
            for (int kk2 = kk + 1; kk2 <= gfc.s3ind_s[b2][1]; kk2++) {
                ecb += gfc.s3_ss[j3] * eb[kk2];
                j3++;
            }
            float x = gfc.nb_s1[chn][b2] * 2.0f;
            thr[b2] = Math.min(ecb, x);
            if (gfc.blocktype_old[chn & 1] == 2) {
                float x2 = gfc.nb_s2[chn][b2] * 16.0f;
                float y = thr[b2];
                thr[b2] = Math.min(x2, y);
            }
            gfc.nb_s2[chn][b2] = gfc.nb_s1[chn][b2];
            gfc.nb_s1[chn][b2] = ecb;
            if (thr[b2] >= 0.0f) {
                b2++;
                j2 = j3;
            } else {
                throw new AssertionError();
            }
        }
        while (b2 <= 64) {
            eb[b2] = 0.0f;
            thr[b2] = 0.0f;
            b2++;
        }
    }

    private void block_type_set(LameGlobalFlags gfp, int[] uselongblock, int[] blocktype_d, int[] blocktype) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfp.short_blocks == ShortBlock.short_block_coupled && (uselongblock[0] == 0 || uselongblock[1] == 0)) {
            uselongblock[1] = 0;
            uselongblock[0] = 0;
        }
        for (int chn = 0; chn < gfc.channels_out; chn++) {
            blocktype[chn] = 0;
            if (gfp.short_blocks == ShortBlock.short_block_dispensed) {
                uselongblock[chn] = 1;
            }
            if (gfp.short_blocks == ShortBlock.short_block_forced) {
                uselongblock[chn] = 0;
            }
            if (uselongblock[chn] != 0) {
                if (gfc.blocktype_old[chn] == 1) {
                    throw new AssertionError();
                }
                if (gfc.blocktype_old[chn] == 2) {
                    blocktype[chn] = 3;
                }
            } else {
                blocktype[chn] = 2;
                if (gfc.blocktype_old[chn] == 0) {
                    gfc.blocktype_old[chn] = 1;
                }
                if (gfc.blocktype_old[chn] == 3) {
                    gfc.blocktype_old[chn] = 2;
                }
            }
            blocktype_d[chn] = gfc.blocktype_old[chn];
            gfc.blocktype_old[chn] = blocktype[chn];
        }
    }

    private float NS_INTERP(float x, float y, float r) {
        if (r >= 1.0d) {
            return x;
        }
        if (r <= 0.0d) {
            return y;
        }
        if (y > 0.0d) {
            return (float) (Math.pow(x / y, r) * ((double) y));
        }
        return 0.0f;
    }

    private float pecalc_s(III_psy_ratio mr, float masking_lower) {
        float pe_s = 309.07f;
        for (int sb = 0; sb < 12; sb++) {
            for (int sblock = 0; sblock < 3; sblock++) {
                float thm = mr.thm.s[sb][sblock];
                if (sb < regcoef_s.length) {
                    if (thm > 0.0d) {
                        float x = thm * masking_lower;
                        float en = mr.en.s[sb][sblock];
                        if (en <= x) {
                            continue;
                        } else if (en > ((double) x) * 1.0E10d) {
                            pe_s += regcoef_s[sb] * 23.025852f;
                        } else {
                            if (x <= 0.0f) {
                                throw new AssertionError();
                            }
                            pe_s += regcoef_s[sb] * Util.FAST_LOG10(en / x);
                        }
                    }
                } else {
                    throw new AssertionError();
                }
            }
        }
        return pe_s;
    }

    private float pecalc_l(III_psy_ratio mr, float masking_lower) {
        float pe_l = 281.0575f;
        for (int sb = 0; sb < 21; sb++) {
            float thm = mr.thm.l[sb];
            if (sb < regcoef_l.length) {
                if (thm > 0.0d) {
                    float x = thm * masking_lower;
                    float en = mr.en.l[sb];
                    if (en <= x) {
                        continue;
                    } else if (en > ((double) x) * 1.0E10d) {
                        pe_l += regcoef_l[sb] * 23.025852f;
                    } else {
                        if (x <= 0.0f) {
                            throw new AssertionError();
                        }
                        pe_l += regcoef_l[sb] * Util.FAST_LOG10(en / x);
                    }
                }
            } else {
                throw new AssertionError();
            }
        }
        return pe_l;
    }

    private void calc_energy(LameInternalFlags gfc, float[] fftenergy, float[] eb, float[] max, float[] avg) {
        int j = 0;
        for (int b = 0; b < gfc.npart_l; b++) {
            float ebb = 0.0f;
            float m = 0.0f;
            int i = 0;
            while (i < gfc.numlines_l[b]) {
                float el = fftenergy[j];
                if (el < 0.0f) {
                    throw new AssertionError();
                }
                ebb += el;
                if (m < el) {
                    m = el;
                }
                i++;
                j++;
            }
            eb[b] = ebb;
            max[b] = m;
            avg[b] = gfc.rnumlines_l[b] * ebb;
            if (gfc.rnumlines_l[b] < 0.0f) {
                throw new AssertionError();
            }
            if (ebb < 0.0f) {
                throw new AssertionError();
            }
            if (eb[b] < 0.0f) {
                throw new AssertionError();
            }
            if (max[b] < 0.0f) {
                throw new AssertionError();
            }
            if (avg[b] < 0.0f) {
                throw new AssertionError();
            }
        }
    }

    private void calc_mask_index_l(LameInternalFlags gfc, float[] max, float[] avg, int[] mask_idx) {
        int last_tab_entry = tab.length - 1;
        float a = avg[0] + avg[0 + 1];
        if (a < 0.0f) {
            throw new AssertionError();
        }
        if (a > 0.0d) {
            float m = max[0];
            if (m < max[0 + 1]) {
                m = max[0 + 1];
            }
            if ((gfc.numlines_l[0] + gfc.numlines_l[0 + 1]) - 1 <= 0) {
                throw new AssertionError();
            }
            int k = (int) ((((m * 2.0f) - a) * 20.0f) / (((gfc.numlines_l[0] + gfc.numlines_l[0 + 1]) - 1) * a));
            if (k > last_tab_entry) {
                k = last_tab_entry;
            }
            mask_idx[0] = k;
        } else {
            mask_idx[0] = 0;
        }
        int b = 1;
        while (b < gfc.npart_l - 1) {
            float a2 = avg[b - 1] + avg[b] + avg[b + 1];
            if (a2 >= 0.0f) {
                if (a2 > 0.0d) {
                    float m2 = max[b - 1];
                    if (m2 < max[b]) {
                        m2 = max[b];
                    }
                    if (m2 < max[b + 1]) {
                        m2 = max[b + 1];
                    }
                    if (((gfc.numlines_l[b - 1] + gfc.numlines_l[b]) + gfc.numlines_l[b + 1]) - 1 <= 0) {
                        throw new AssertionError();
                    }
                    int k2 = (int) ((((3.0f * m2) - a2) * 20.0f) / ((((gfc.numlines_l[b - 1] + gfc.numlines_l[b]) + gfc.numlines_l[b + 1]) - 1) * a2));
                    if (k2 > last_tab_entry) {
                        k2 = last_tab_entry;
                    }
                    mask_idx[b] = k2;
                } else {
                    mask_idx[b] = 0;
                }
                b++;
            } else {
                throw new AssertionError();
            }
        }
        if (b <= 0) {
            throw new AssertionError();
        }
        if (b != gfc.npart_l - 1) {
            throw new AssertionError();
        }
        float a3 = avg[b - 1] + avg[b];
        if (a3 < 0.0f) {
            throw new AssertionError();
        }
        if (a3 > 0.0d) {
            float m3 = max[b - 1];
            if (m3 < max[b]) {
                m3 = max[b];
            }
            if ((gfc.numlines_l[b - 1] + gfc.numlines_l[b]) - 1 <= 0) {
                throw new AssertionError();
            }
            int k3 = (int) ((((2.0f * m3) - a3) * 20.0f) / (((gfc.numlines_l[b - 1] + gfc.numlines_l[b]) - 1) * a3));
            if (k3 > last_tab_entry) {
                k3 = last_tab_entry;
            }
            mask_idx[b] = k3;
        } else {
            mask_idx[b] = 0;
        }
        if (b != gfc.npart_l - 1) {
            throw new AssertionError();
        }
    }

    public final int L3psycho_anal_ns(LameGlobalFlags gfp, float[][] buffer, int bufPos, int gr_out, III_psy_ratio[][] masking_ratio, III_psy_ratio[][] masking_MS_ratio, float[] percep_entropy, float[] percep_MS_entropy, float[] energy, int[] blocktype_d) {
        int numchn;
        float pcfact;
        LameGlobalFlags lameGlobalFlags;
        float pcfact2;
        float[] ppe;
        int ppePos;
        int type;
        III_psy_ratio mr;
        int i;
        int i2;
        int i3;
        float[] thr;
        float ratio;
        float p;
        LameGlobalFlags lameGlobalFlags2 = gfp;
        LameInternalFlags gfc = lameGlobalFlags2.internal_flags;
        float[][] wsamp_L = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, Encoder.BLKSIZE);
        float[][][] wsamp_S = (float[][][]) Array.newInstance((Class<?>) Float.TYPE, 2, 3, 256);
        float[] thr2 = new float[65];
        float[] eb_s = new float[65];
        float[] thr3 = new float[66];
        int[] blocktype = new int[2];
        int[] uselongblock = new int[2];
        float[][] ns_hpfsmpl = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, Encoder.ENCDELAY);
        int[] mask_idx_l = new int[66];
        int[] mask_idx_s = new int[66];
        Arrays.fill(mask_idx_s, 0);
        int numchn2 = gfc.channels_out;
        if (gfp.getMode() != MPEGMode.JOINT_STEREO) {
            numchn = numchn2;
        } else {
            numchn = 4;
        }
        if (gfp.getVBR() == VbrMode.vbr_off) {
            pcfact = gfc.ResvMax == 0 ? 0.0f : (gfc.ResvSize / gfc.ResvMax) * 0.5f;
        } else if (gfp.getVBR() == VbrMode.vbr_rh || gfp.getVBR() == VbrMode.vbr_mtrh || gfp.getVBR() == VbrMode.vbr_mt) {
            pcfact = 0.6f;
        } else {
            pcfact = 1.0f;
        }
        int chn = 0;
        while (chn < gfc.channels_out) {
            float[] firbuf = buffer[chn];
            int[] mask_idx_s2 = mask_idx_s;
            int firbufPos = (((bufPos + Encoder.ENCDELAY) - 350) - 21) + 192;
            int[] blocktype2 = blocktype;
            float[] thr4 = thr3;
            if (fircoef.length != 10) {
                throw new AssertionError();
            }
            int i4 = 0;
            while (i4 < 576) {
                float sum1 = firbuf[firbufPos + i4 + 10];
                float sum2 = 0.0f;
                float[] eb_s2 = eb_s;
                for (int j = 0; j < 9; j += 2) {
                    sum1 += fircoef[j] * (firbuf[firbufPos + i4 + j] + firbuf[((firbufPos + i4) + 21) - j]);
                    sum2 += fircoef[j + 1] * (firbuf[firbufPos + i4 + j + 1] + firbuf[(((firbufPos + i4) + 21) - j) - 1]);
                }
                ns_hpfsmpl[chn][i4] = sum1 + sum2;
                i4++;
                eb_s = eb_s2;
            }
            float[] eb_s3 = eb_s;
            masking_ratio[gr_out][chn].en.assign(gfc.en[chn]);
            masking_ratio[gr_out][chn].thm.assign(gfc.thm[chn]);
            if (numchn > 2) {
                masking_MS_ratio[gr_out][chn].en.assign(gfc.en[chn + 2]);
                masking_MS_ratio[gr_out][chn].thm.assign(gfc.thm[chn + 2]);
            }
            chn++;
            mask_idx_s = mask_idx_s2;
            blocktype = blocktype2;
            thr3 = thr4;
            eb_s = eb_s3;
        }
        int[] blocktype3 = blocktype;
        float[] thr5 = thr3;
        float[] eb_s4 = eb_s;
        int chn2 = 0;
        while (chn2 < numchn) {
            float[] en_subshort = new float[12];
            float[] en_short = {0.0f, 0.0f, 0.0f, 0.0f};
            float[] attack_intensity = new float[12];
            int ns_uselongblock = 1;
            float[] max = new float[64];
            float[] avg = new float[64];
            int[] ns_attacks = {0, 0, 0, 0};
            float[] fftenergy = new float[Encoder.HBLKSIZE];
            float[][] fftenergy_s = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 3, 129);
            if (gfc.npart_s > 64) {
                throw new AssertionError();
            }
            if (gfc.npart_l > 64) {
                throw new AssertionError();
            }
            int i5 = 0;
            while (i5 < 3) {
                en_subshort[i5] = gfc.nsPsy.last_en_subshort[chn2][i5 + 6];
                if (gfc.nsPsy.last_en_subshort[chn2][i5 + 4] <= 0.0f) {
                    throw new AssertionError();
                }
                attack_intensity[i5] = en_subshort[i5] / gfc.nsPsy.last_en_subshort[chn2][i5 + 4];
                en_short[0] = en_short[0] + en_subshort[i5];
                i5++;
                ns_uselongblock = ns_uselongblock;
            }
            int ns_uselongblock2 = ns_uselongblock;
            if (chn2 == 2) {
                for (int i6 = 0; i6 < 576; i6++) {
                    float l = ns_hpfsmpl[0][i6];
                    float r = ns_hpfsmpl[1][i6];
                    ns_hpfsmpl[0][i6] = l + r;
                    ns_hpfsmpl[1][i6] = l - r;
                }
            }
            float[] pf = ns_hpfsmpl[chn2 & 1];
            int pfPos = 0;
            int i7 = 0;
            while (i7 < 9) {
                int pfe = pfPos + 64;
                float p2 = 1.0f;
                float[] fftenergy2 = fftenergy;
                int pfPos2 = pfPos;
                while (pfPos2 < pfe) {
                    if (p2 < Math.abs(pf[pfPos2])) {
                        p2 = Math.abs(pf[pfPos2]);
                    }
                    pfPos2++;
                }
                float[] fArr = gfc.nsPsy.last_en_subshort[chn2];
                en_subshort[i7 + 3] = p2;
                fArr[i7] = p2;
                int i8 = (i7 / 3) + 1;
                en_short[i8] = en_short[i8] + p2;
                if (p2 > en_subshort[(i7 + 3) - 2]) {
                    if (en_subshort[(i7 + 3) - 2] <= 0.0f) {
                        throw new AssertionError();
                    }
                    p = p2 / en_subshort[(i7 + 3) - 2];
                } else if (en_subshort[(i7 + 3) - 2] > p2 * 10.0f) {
                    if (p2 <= 0.0f) {
                        throw new AssertionError();
                    }
                    p = en_subshort[(i7 + 3) - 2] / (10.0f * p2);
                } else {
                    p = 0.0f;
                }
                attack_intensity[i7 + 3] = p;
                i7++;
                pfPos = pfPos2;
                fftenergy = fftenergy2;
            }
            float[] fftenergy3 = fftenergy;
            if (lameGlobalFlags2.analysis) {
                float x = attack_intensity[0];
                for (int i9 = 1; i9 < 12; i9++) {
                    if (x < attack_intensity[i9]) {
                        x = attack_intensity[i9];
                    }
                }
                gfc.pinfo.ers[gr_out][chn2] = gfc.pinfo.ers_save[chn2];
                gfc.pinfo.ers_save[chn2] = x;
            }
            float attackThreshold = chn2 == 3 ? gfc.nsPsy.attackthre_s : gfc.nsPsy.attackthre;
            for (int i10 = 0; i10 < 12; i10++) {
                if (ns_attacks[i10 / 3] == 0 && attack_intensity[i10] > attackThreshold) {
                    ns_attacks[i10 / 3] = (i10 % 3) + 1;
                }
            }
            for (int i11 = 1; i11 < 4; i11++) {
                if (en_short[i11 - 1] > en_short[i11]) {
                    if (en_short[i11] <= 0.0f) {
                        throw new AssertionError();
                    }
                    ratio = en_short[i11 - 1] / en_short[i11];
                } else {
                    if (en_short[i11 - 1] <= 0.0f) {
                        throw new AssertionError();
                    }
                    ratio = en_short[i11] / en_short[i11 - 1];
                }
                if (ratio < 1.7d) {
                    ns_attacks[i11] = 0;
                    if (i11 == 1) {
                        ns_attacks[0] = 0;
                    }
                }
            }
            if (ns_attacks[0] != 0 && gfc.nsPsy.lastAttacks[chn2] != 0) {
                ns_attacks[0] = 0;
            }
            if (gfc.nsPsy.lastAttacks[chn2] == 3 || ns_attacks[0] + ns_attacks[1] + ns_attacks[2] + ns_attacks[3] != 0) {
                if (ns_attacks[1] != 0 && ns_attacks[0] != 0) {
                    ns_attacks[1] = 0;
                }
                i = 2;
                if (ns_attacks[2] != 0 && ns_attacks[1] != 0) {
                    ns_attacks[2] = 0;
                }
                i2 = 3;
                if (ns_attacks[3] != 0 && ns_attacks[2] != 0) {
                    ns_attacks[3] = 0;
                }
                ns_uselongblock2 = 0;
            } else {
                i = 2;
                i2 = 3;
            }
            if (chn2 < i) {
                uselongblock[chn2] = ns_uselongblock2;
                i3 = 0;
            } else if (ns_uselongblock2 == 0) {
                i3 = 0;
                uselongblock[1] = 0;
                uselongblock[0] = 0;
            } else {
                i3 = 0;
            }
            energy[chn2] = gfc.tot_ener[chn2];
            float[][] wsamp_l = wsamp_L;
            int[] uselongblock2 = uselongblock;
            int[] blocktype4 = blocktype3;
            float[] thr6 = thr5;
            float[] eb_s5 = eb_s4;
            float[] eb_l = thr2;
            int[] mask_idx_l2 = mask_idx_l;
            int chn3 = i2;
            float pcfact3 = pcfact;
            int i12 = i3;
            int chn4 = chn2;
            int numchn3 = numchn;
            compute_ffts(gfp, fftenergy3, fftenergy_s, wsamp_l, chn2 & 1, wsamp_S, chn2 & 1, gr_out, chn2, buffer, bufPos);
            LameInternalFlags gfc2 = gfc;
            calc_energy(gfc, fftenergy3, eb_l, max, avg);
            float[] avg2 = avg;
            float[] max2 = max;
            calc_mask_index_l(gfc2, max2, avg2, mask_idx_l2);
            int sblock = 0;
            while (sblock < chn3) {
                float[] max3 = max2;
                int i13 = chn3;
                compute_masking_s(gfp, fftenergy_s, eb_s5, thr6, chn4, sblock);
                convert_partition2scalefac_s(gfc2, eb_s5, thr6, chn4, sblock);
                int sb = 0;
                while (sb < 13) {
                    int chn5 = chn4;
                    float thmm = gfc2.thm[chn5].s[sb][sblock] * NS_PREECHO_ATT0;
                    if (ns_attacks[sblock] >= 2 || ns_attacks[sblock + 1] == 1) {
                        int idx = sblock != 0 ? sblock - 1 : 2;
                        double p3 = NS_INTERP(gfc2.thm[chn5].s[sb][idx], thmm, pcfact3 * NS_PREECHO_ATT1);
                        thmm = (float) Math.min(thmm, p3);
                    }
                    if (ns_attacks[sblock] == 1) {
                        int idx2 = sblock != 0 ? sblock - 1 : 2;
                        double p4 = NS_INTERP(gfc2.thm[chn5].s[sb][idx2], thmm, NS_PREECHO_ATT2 * pcfact3);
                        thmm = (float) Math.min(thmm, p4);
                    } else if ((sblock != 0 && ns_attacks[sblock - 1] == 3) || (sblock == 0 && gfc2.nsPsy.lastAttacks[chn5] == 3)) {
                        int idx3 = sblock != 2 ? sblock + 1 : i12;
                        double p5 = NS_INTERP(gfc2.thm[chn5].s[sb][idx3], thmm, NS_PREECHO_ATT2 * pcfact3);
                        thmm = (float) Math.min(thmm, p5);
                    }
                    int idx4 = sblock * 3;
                    float enn = en_subshort[idx4 + 3] + en_subshort[(sblock * 3) + 4] + en_subshort[(sblock * 3) + 5];
                    if (en_subshort[(sblock * 3) + 5] * 6.0f < enn) {
                        thmm = (float) (((double) thmm) * 0.5d);
                        if (en_subshort[(sblock * 3) + 4] * 6.0f < enn) {
                            thmm = (float) (((double) thmm) * 0.5d);
                        }
                    }
                    gfc2.thm[chn5].s[sb][sblock] = thmm;
                    sb++;
                    i13 = 3;
                    chn4 = chn5;
                    avg2 = avg2;
                }
                float[] avg3 = avg2;
                int i14 = i13;
                sblock++;
                max2 = max3;
                chn3 = i14;
                avg2 = avg3;
            }
            int chn6 = chn4;
            char c = 2;
            gfc2.nsPsy.lastAttacks[chn6] = ns_attacks[2];
            int k = 0;
            int b = 0;
            while (b < gfc2.npart_l) {
                int kk = gfc2.s3ind[b][i12];
                float[] eb_l2 = eb_l;
                float eb2 = eb_l2[kk] * tab[mask_idx_l2[kk]];
                int k2 = k + 1;
                float ecb = gfc2.s3_ll[k] * eb2;
                while (true) {
                    int kk2 = kk + 1;
                    if (kk2 > gfc2.s3ind[b][1]) {
                        break;
                    }
                    float eb3 = tab[mask_idx_l2[kk2]] * eb_l2[kk2];
                    int sblock2 = kk2 - b;
                    ecb = mask_add(ecb, gfc2.s3_ll[k2] * eb3, kk2, sblock2, gfc2, 0);
                    eb_l2 = eb_l2;
                    chn6 = chn6;
                    b = b;
                    k2++;
                    wsamp_l = wsamp_l;
                    kk = kk2;
                    c = 2;
                    pcfact3 = pcfact3;
                    sblock = sblock;
                }
                int sblock3 = sblock;
                float[] eb_l3 = eb_l2;
                int b2 = b;
                float pcfact4 = pcfact3;
                float[][] wsamp_l2 = wsamp_l;
                int chn7 = chn6;
                float ecb2 = (float) (((double) ecb) * 0.158489319246111d);
                if (gfc2.blocktype_old[chn7 & 1] == 2) {
                    thr = thr6;
                    thr[b2] = ecb2;
                } else {
                    thr = thr6;
                    thr[b2] = NS_INTERP(Math.min(ecb2, Math.min(gfc2.nb_1[chn7][b2] * 2.0f, gfc2.nb_2[chn7][b2] * 16.0f)), ecb2, pcfact4);
                }
                gfc2.nb_2[chn7][b2] = gfc2.nb_1[chn7][b2];
                gfc2.nb_1[chn7][b2] = ecb2;
                b = b2 + 1;
                chn6 = chn7;
                thr6 = thr;
                k = k2;
                wsamp_l = wsamp_l2;
                c = 2;
                pcfact3 = pcfact4;
                sblock = sblock3;
                eb_l = eb_l3;
            }
            float[] eb_l4 = eb_l;
            float[] thr7 = thr6;
            float pcfact5 = pcfact3;
            int chn8 = chn6;
            while (b <= 64) {
                eb_l4[b] = 0.0f;
                thr7[b] = 0.0f;
                b++;
            }
            convert_partition2scalefac_l(gfc2, eb_l4, thr7, chn8);
            chn2 = chn8 + 1;
            gfc = gfc2;
            pcfact = pcfact5;
            thr5 = thr7;
            mask_idx_l = mask_idx_l2;
            eb_s4 = eb_s5;
            uselongblock = uselongblock2;
            blocktype3 = blocktype4;
            numchn = numchn3;
            lameGlobalFlags2 = gfp;
            thr2 = eb_l4;
        }
        int[] uselongblock3 = uselongblock;
        float[] eb_l5 = thr2;
        float pcfact6 = pcfact;
        int numchn4 = numchn;
        LameInternalFlags gfc3 = gfc;
        int[] blocktype5 = blocktype3;
        if (gfp.getMode() == MPEGMode.STEREO || gfp.getMode() == MPEGMode.JOINT_STEREO) {
            lameGlobalFlags = gfp;
            if (lameGlobalFlags.interChRatio > 0.0d) {
                calc_interchannel_masking(lameGlobalFlags, lameGlobalFlags.interChRatio);
            }
        } else {
            lameGlobalFlags = gfp;
        }
        if (gfp.getMode() == MPEGMode.JOINT_STEREO) {
            msfix1(gfc3);
            float msfix = lameGlobalFlags.msfix;
            if (Math.abs(msfix) > 0.0d) {
                ns_msfix(gfc3, msfix, lameGlobalFlags.ATHlower * gfc3.ATH.adjust);
            }
        }
        block_type_set(lameGlobalFlags, uselongblock3, blocktype_d, blocktype5);
        int chn9 = 0;
        while (true) {
            int numchn5 = numchn4;
            if (chn9 >= numchn5) {
                return 0;
            }
            if (chn9 > 1) {
                ppe = percep_MS_entropy;
                ppePos = -2;
                type = 0;
                if (blocktype_d[0] != 2) {
                    pcfact2 = pcfact6;
                    if (blocktype_d[1] == 2) {
                    }
                    mr = masking_MS_ratio[gr_out][chn9 - 2];
                } else {
                    pcfact2 = pcfact6;
                }
                type = 2;
                mr = masking_MS_ratio[gr_out][chn9 - 2];
            } else {
                pcfact2 = pcfact6;
                ppe = percep_entropy;
                ppePos = 0;
                type = blocktype_d[chn9];
                mr = masking_ratio[gr_out][chn9];
            }
            if (type == 2) {
                ppe[ppePos + chn9] = pecalc_s(mr, gfc3.masking_lower);
            } else {
                ppe[ppePos + chn9] = pecalc_l(mr, gfc3.masking_lower);
            }
            if (lameGlobalFlags.analysis) {
                gfc3.pinfo.pe[gr_out][chn9] = ppe[ppePos + chn9];
            }
            chn9++;
            lameGlobalFlags = gfp;
            numchn4 = numchn5;
            gfc3 = gfc3;
            eb_l5 = eb_l5;
            pcfact6 = pcfact2;
        }
    }

    private void vbrpsy_compute_fft_l(LameGlobalFlags gfp, float[][] buffer, int bufPos, int chn, int gr_out, float[] fftenergy, float[][] wsamp_l, int wsamp_lPos) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (chn < 2) {
            this.fft.fft_long(gfc, wsamp_l[wsamp_lPos], chn, buffer, bufPos);
        } else if (chn == 2) {
            for (int j = 1023; j >= 0; j--) {
                float l = wsamp_l[wsamp_lPos + 0][j];
                float r = wsamp_l[wsamp_lPos + 1][j];
                wsamp_l[wsamp_lPos + 0][j] = (l + r) * 1.4142135f * 0.5f;
                wsamp_l[wsamp_lPos + 1][j] = (l - r) * 1.4142135f * 0.5f;
            }
        }
        int j2 = wsamp_lPos + 0;
        fftenergy[0] = NON_LINEAR_SCALE_ENERGY(wsamp_l[j2][0]);
        fftenergy[0] = fftenergy[0] * fftenergy[0];
        for (int j3 = 511; j3 >= 0; j3--) {
            float re = wsamp_l[wsamp_lPos + 0][512 - j3];
            float im = wsamp_l[wsamp_lPos + 0][j3 + 512];
            fftenergy[512 - j3] = NON_LINEAR_SCALE_ENERGY(((re * re) + (im * im)) * 0.5f);
        }
        float totalenergy = 0.0f;
        for (int j4 = 11; j4 < 513; j4++) {
            totalenergy += fftenergy[j4];
        }
        gfc.tot_ener[chn] = totalenergy;
        if (gfp.analysis) {
            for (int j5 = 0; j5 < 513; j5++) {
                gfc.pinfo.energy[gr_out][chn][j5] = gfc.pinfo.energy_save[chn][j5];
                gfc.pinfo.energy_save[chn][j5] = fftenergy[j5];
            }
            gfc.pinfo.pe[gr_out][chn] = gfc.pe[chn];
        }
    }

    private void vbrpsy_compute_fft_s(LameGlobalFlags gfp, float[][] buffer, int bufPos, int chn, int sblock, float[][] fftenergy_s, float[][][] wsamp_s, int wsamp_sPos) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (sblock == 0 && chn < 2) {
            this.fft.fft_short(gfc, wsamp_s[wsamp_sPos], chn, buffer, bufPos);
        }
        if (chn == 2) {
            for (int j = 255; j >= 0; j--) {
                float l = wsamp_s[wsamp_sPos + 0][sblock][j];
                float r = wsamp_s[wsamp_sPos + 1][sblock][j];
                wsamp_s[wsamp_sPos + 0][sblock][j] = (l + r) * 1.4142135f * 0.5f;
                wsamp_s[wsamp_sPos + 1][sblock][j] = (l - r) * 1.4142135f * 0.5f;
            }
        }
        fftenergy_s[sblock][0] = wsamp_s[wsamp_sPos + 0][sblock][0];
        float[] fArr = fftenergy_s[sblock];
        fArr[0] = fArr[0] * fftenergy_s[sblock][0];
        for (int j2 = 127; j2 >= 0; j2--) {
            float re = wsamp_s[wsamp_sPos + 0][sblock][128 - j2];
            float im = wsamp_s[wsamp_sPos + 0][sblock][j2 + Synth.WAH_PROGRAM];
            fftenergy_s[sblock][128 - j2] = NON_LINEAR_SCALE_ENERGY(((re * re) + (im * im)) * 0.5f);
        }
    }

    private void vbrpsy_compute_loudness_approximation_l(LameGlobalFlags gfp, int gr_out, int chn, float[] fftenergy) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfp.athaa_loudapprox == 2 && chn < 2) {
            gfc.loudness_sq[gr_out][chn] = gfc.loudness_sq_save[chn];
            gfc.loudness_sq_save[chn] = psycho_loudness_approx(fftenergy, gfc);
        }
    }

    private void vbrpsy_attack_detection(LameGlobalFlags gfp, float[][] buffer, int bufPos, int gr_out, III_psy_ratio[][] masking_ratio, III_psy_ratio[][] masking_MS_ratio, float[] energy, float[][] sub_short_factor, int[][] ns_attacks, int[] uselongblock) {
        char c;
        float[] attack_intensity;
        int i;
        int n_chn_out;
        int n_chn_psy;
        float p;
        int i2 = 2;
        char c2 = 1;
        int i3 = Encoder.ENCDELAY;
        float[][] ns_hpfsmpl = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, Encoder.ENCDELAY);
        LameInternalFlags gfc = gfp.internal_flags;
        int n_chn_out2 = gfc.channels_out;
        int i4 = 4;
        int n_chn_psy2 = gfp.getMode() == MPEGMode.JOINT_STEREO ? 4 : n_chn_out2;
        int chn = 0;
        while (true) {
            int pfPos = 9;
            if (chn < n_chn_out2) {
                float[] firbuf = buffer[chn];
                int firbufPos = (((bufPos + Encoder.ENCDELAY) - 350) - 21) + 192;
                if (fircoef_.length != 10) {
                    throw new AssertionError();
                }
                int i5 = 0;
                while (i5 < i3) {
                    float sum1 = firbuf[firbufPos + i5 + 10];
                    float sum2 = 0.0f;
                    for (int j = 0; j < 9; j += 2) {
                        sum1 += fircoef_[j] * (firbuf[firbufPos + i5 + j] + firbuf[((firbufPos + i5) + 21) - j]);
                        sum2 += fircoef_[j + 1] * (firbuf[firbufPos + i5 + j + 1] + firbuf[(((firbufPos + i5) + 21) - j) - 1]);
                    }
                    ns_hpfsmpl[chn][i5] = sum1 + sum2;
                    i5++;
                    i3 = Encoder.ENCDELAY;
                }
                masking_ratio[gr_out][chn].en.assign(gfc.en[chn]);
                masking_ratio[gr_out][chn].thm.assign(gfc.thm[chn]);
                if (n_chn_psy2 > 2) {
                    masking_MS_ratio[gr_out][chn].en.assign(gfc.en[chn + 2]);
                    masking_MS_ratio[gr_out][chn].thm.assign(gfc.thm[chn + 2]);
                }
                chn++;
                i3 = Encoder.ENCDELAY;
            } else {
                int chn2 = 0;
                while (chn2 < n_chn_psy2) {
                    float[] attack_intensity2 = new float[12];
                    float[] en_subshort = new float[12];
                    float[] en_short = new float[i4];
                    // fill-array-data instruction
                    en_short[0] = 0.0f;
                    en_short[1] = 0.0f;
                    en_short[2] = 0.0f;
                    en_short[3] = 0.0f;
                    float[] pf = ns_hpfsmpl[chn2 & 1];
                    int pfPos2 = 0;
                    float attackThreshold = chn2 == 3 ? gfc.nsPsy.attackthre_s : gfc.nsPsy.attackthre;
                    int ns_uselongblock = 1;
                    if (chn2 == i2) {
                        int i6 = 0;
                        for (int j2 = Encoder.ENCDELAY; j2 > 0; j2--) {
                            float l = ns_hpfsmpl[0][i6];
                            float r = ns_hpfsmpl[c2][i6];
                            ns_hpfsmpl[0][i6] = l + r;
                            ns_hpfsmpl[c2][i6] = l - r;
                            i6++;
                        }
                    }
                    int i7 = 0;
                    for (int i8 = 3; i7 < i8; i8 = 3) {
                        en_subshort[i7] = gfc.nsPsy.last_en_subshort[chn2][i7 + 6];
                        if (gfc.nsPsy.last_en_subshort[chn2][i7 + 4] <= 0.0f) {
                            throw new AssertionError();
                        }
                        attack_intensity2[i7] = en_subshort[i7] / gfc.nsPsy.last_en_subshort[chn2][i7 + 4];
                        en_short[0] = en_short[0] + en_subshort[i7];
                        i7++;
                    }
                    int i9 = 0;
                    while (i9 < pfPos) {
                        int pfe = pfPos2 + 64;
                        float p2 = 1.0f;
                        int pfPos3 = pfPos2;
                        while (pfPos3 < pfe) {
                            if (p2 < Math.abs(pf[pfPos3])) {
                                p2 = Math.abs(pf[pfPos3]);
                            }
                            pfPos3++;
                        }
                        float[][] ns_hpfsmpl2 = ns_hpfsmpl;
                        float[] fArr = gfc.nsPsy.last_en_subshort[chn2];
                        en_subshort[i9 + 3] = p2;
                        fArr[i9] = p2;
                        int i10 = (i9 / 3) + 1;
                        en_short[i10] = en_short[i10] + p2;
                        if (p2 <= en_subshort[(i9 + 3) - 2]) {
                            n_chn_out = n_chn_out2;
                            n_chn_psy = n_chn_psy2;
                            if (en_subshort[(i9 + 3) - 2] > ((double) p2) * 10.0d) {
                                if (p2 <= 0.0f) {
                                    throw new AssertionError();
                                }
                                p = en_subshort[(i9 + 3) - 2] / (10.0f * p2);
                            } else {
                                p = 0.0f;
                            }
                        } else {
                            if (en_subshort[(i9 + 3) - 2] <= 0.0f) {
                                throw new AssertionError();
                            }
                            p = p2 / en_subshort[(i9 + 3) - 2];
                            n_chn_out = n_chn_out2;
                            n_chn_psy = n_chn_psy2;
                        }
                        attack_intensity2[i9 + 3] = p;
                        i9++;
                        pfPos2 = pfPos3;
                        ns_hpfsmpl = ns_hpfsmpl2;
                        n_chn_out2 = n_chn_out;
                        n_chn_psy2 = n_chn_psy;
                        pfPos = 9;
                    }
                    float[][] ns_hpfsmpl3 = ns_hpfsmpl;
                    int n_chn_out3 = n_chn_out2;
                    int n_chn_psy3 = n_chn_psy2;
                    for (int i11 = 0; i11 < 3; i11++) {
                        float enn = en_subshort[(i11 * 3) + 3] + en_subshort[(i11 * 3) + 4] + en_subshort[(i11 * 3) + 5];
                        float factor = 1.0f;
                        if (en_subshort[(i11 * 3) + 5] * 6.0f < enn) {
                            factor = 1.0f * 0.5f;
                            if (en_subshort[(i11 * 3) + 4] * 6.0f < enn) {
                                factor *= 0.5f;
                            }
                        }
                        sub_short_factor[chn2][i11] = factor;
                    }
                    if (gfp.analysis) {
                        float x = attack_intensity2[0];
                        for (int i12 = 1; i12 < 12; i12++) {
                            if (x < attack_intensity2[i12]) {
                                x = attack_intensity2[i12];
                            }
                        }
                        gfc.pinfo.ers[gr_out][chn2] = gfc.pinfo.ers_save[chn2];
                        gfc.pinfo.ers_save[chn2] = x;
                    }
                    for (int i13 = 0; i13 < 12; i13++) {
                        if (ns_attacks[chn2][i13 / 3] == 0 && attack_intensity2[i13] > attackThreshold) {
                            ns_attacks[chn2][i13 / 3] = (i13 % 3) + 1;
                        }
                    }
                    int i14 = 1;
                    while (i14 < 4) {
                        float u = en_short[i14 - 1];
                        float v = en_short[i14];
                        float m = Math.max(u, v);
                        if (m >= 40000.0f) {
                            attack_intensity = attack_intensity2;
                        } else if (u < ((double) v) * 1.7d) {
                            attack_intensity = attack_intensity2;
                            if (v < ((double) u) * 1.7d) {
                                if (i14 == 1) {
                                    i = 0;
                                    if (ns_attacks[chn2][0] <= ns_attacks[chn2][i14]) {
                                        ns_attacks[chn2][0] = 0;
                                    }
                                } else {
                                    i = 0;
                                }
                                ns_attacks[chn2][i14] = i;
                            }
                        } else {
                            attack_intensity = attack_intensity2;
                        }
                        i14++;
                        attack_intensity2 = attack_intensity;
                    }
                    if (ns_attacks[chn2][0] <= gfc.nsPsy.lastAttacks[chn2]) {
                        ns_attacks[chn2][0] = 0;
                    }
                    if (gfc.nsPsy.lastAttacks[chn2] == 3 || ns_attacks[chn2][0] + ns_attacks[chn2][1] + ns_attacks[chn2][2] + ns_attacks[chn2][3] != 0) {
                        ns_uselongblock = 0;
                        if (ns_attacks[chn2][1] != 0 && ns_attacks[chn2][0] != 0) {
                            ns_attacks[chn2][1] = 0;
                        }
                        if (ns_attacks[chn2][2] != 0 && ns_attacks[chn2][1] != 0) {
                            ns_attacks[chn2][2] = 0;
                        }
                        if (ns_attacks[chn2][3] != 0 && ns_attacks[chn2][2] != 0) {
                            ns_attacks[chn2][3] = 0;
                        }
                    }
                    i2 = 2;
                    if (chn2 < 2) {
                        uselongblock[chn2] = ns_uselongblock;
                        c = 1;
                    } else if (ns_uselongblock != 0) {
                        c = 1;
                    } else {
                        c = 1;
                        uselongblock[1] = 0;
                        uselongblock[0] = 0;
                    }
                    energy[chn2] = gfc.tot_ener[chn2];
                    chn2++;
                    c2 = c;
                    ns_hpfsmpl = ns_hpfsmpl3;
                    n_chn_out2 = n_chn_out3;
                    n_chn_psy2 = n_chn_psy3;
                    i4 = 4;
                    pfPos = 9;
                }
                return;
            }
        }
    }

    private void vbrpsy_skip_masking_s(LameInternalFlags gfc, int chn, int sblock) {
        if (sblock == 0) {
            for (int b = 0; b < gfc.npart_s; b++) {
                gfc.nb_s2[chn][b] = gfc.nb_s1[chn][b];
                gfc.nb_s1[chn][b] = 0.0f;
            }
        }
    }

    private void vbrpsy_skip_masking_l(LameInternalFlags gfc, int chn) {
        for (int b = 0; b < gfc.npart_l; b++) {
            gfc.nb_2[chn][b] = gfc.nb_1[chn][b];
            gfc.nb_1[chn][b] = 0.0f;
        }
    }

    private void psyvbr_calc_mask_index_s(LameInternalFlags gfc, float[] max, float[] avg, int[] mask_idx) {
        int last_tab_entry = tab.length - 1;
        float a = avg[0] + avg[0 + 1];
        if (a < 0.0f) {
            throw new AssertionError();
        }
        if (a > 0.0d) {
            float m = max[0];
            if (m < max[0 + 1]) {
                m = max[0 + 1];
            }
            if ((gfc.numlines_s[0] + gfc.numlines_s[0 + 1]) - 1 <= 0) {
                throw new AssertionError();
            }
            int k = (int) ((((m * 2.0f) - a) * 20.0f) / (((gfc.numlines_s[0] + gfc.numlines_s[0 + 1]) - 1) * a));
            if (k > last_tab_entry) {
                k = last_tab_entry;
            }
            mask_idx[0] = k;
        } else {
            mask_idx[0] = 0;
        }
        int b = 1;
        while (b < gfc.npart_s - 1) {
            float a2 = avg[b - 1] + avg[b] + avg[b + 1];
            if (b + 1 >= gfc.npart_s) {
                throw new AssertionError();
            }
            if (a2 >= 0.0f) {
                if (a2 > 0.0d) {
                    float m2 = max[b - 1];
                    if (m2 < max[b]) {
                        m2 = max[b];
                    }
                    if (m2 < max[b + 1]) {
                        m2 = max[b + 1];
                    }
                    if (((gfc.numlines_s[b - 1] + gfc.numlines_s[b]) + gfc.numlines_s[b + 1]) - 1 <= 0) {
                        throw new AssertionError();
                    }
                    int k2 = (int) ((((3.0f * m2) - a2) * 20.0f) / ((((gfc.numlines_s[b - 1] + gfc.numlines_s[b]) + gfc.numlines_s[b + 1]) - 1) * a2));
                    if (k2 > last_tab_entry) {
                        k2 = last_tab_entry;
                    }
                    mask_idx[b] = k2;
                } else {
                    mask_idx[b] = 0;
                }
                b++;
            } else {
                throw new AssertionError();
            }
        }
        if (b <= 0) {
            throw new AssertionError();
        }
        if (b != gfc.npart_s - 1) {
            throw new AssertionError();
        }
        float a3 = avg[b - 1] + avg[b];
        if (a3 < 0.0f) {
            throw new AssertionError();
        }
        if (a3 > 0.0d) {
            float m3 = max[b - 1];
            if (m3 < max[b]) {
                m3 = max[b];
            }
            if ((gfc.numlines_s[b - 1] + gfc.numlines_s[b]) - 1 <= 0) {
                throw new AssertionError();
            }
            int k3 = (int) ((((2.0f * m3) - a3) * 20.0f) / (((gfc.numlines_s[b - 1] + gfc.numlines_s[b]) - 1) * a3));
            if (k3 > last_tab_entry) {
                k3 = last_tab_entry;
            }
            mask_idx[b] = k3;
        } else {
            mask_idx[b] = 0;
        }
        if (b != gfc.npart_s - 1) {
            throw new AssertionError();
        }
    }

    private void vbrpsy_compute_masking_s(LameGlobalFlags gfp, float[][] fftenergy_s, float[] eb, float[] thr, int chn, int sblock) {
        PsyModel psyModel = this;
        LameInternalFlags gfc = gfp.internal_flags;
        float[] max = new float[64];
        float[] avg = new float[64];
        int[] mask_idx_s = new int[64];
        char c = 0;
        int j = 0;
        int b = 0;
        while (b < gfc.npart_s) {
            float ebb = 0.0f;
            float m = 0.0f;
            int n = gfc.numlines_s[b];
            int i = 0;
            while (i < n) {
                float el = fftenergy_s[sblock][j];
                ebb += el;
                if (m < el) {
                    m = el;
                }
                i++;
                j++;
            }
            eb[b] = ebb;
            if (ebb < 0.0f) {
                throw new AssertionError();
            }
            max[b] = m;
            if (n <= 0) {
                throw new AssertionError();
            }
            avg[b] = ebb / n;
            if (avg[b] >= 0.0f) {
                b++;
            } else {
                throw new AssertionError();
            }
        }
        if (b != gfc.npart_s) {
            throw new AssertionError();
        }
        if (j != 129) {
            throw new AssertionError();
        }
        while (b < 64) {
            max[b] = 0.0f;
            avg[b] = 0.0f;
            b++;
        }
        psyModel.psyvbr_calc_mask_index_s(gfc, max, avg, mask_idx_s);
        int b2 = 0;
        int j2 = 0;
        while (b2 < gfc.npart_s) {
            int kk = gfc.s3ind_s[b2][c];
            int last = gfc.s3ind_s[b2][1];
            int dd = mask_idx_s[kk];
            int dd_n = 1;
            float ecb = gfc.s3_ss[j2] * eb[kk] * tab[mask_idx_s[kk]];
            j2++;
            for (int kk2 = kk + 1; kk2 <= last; kk2++) {
                dd += mask_idx_s[kk2];
                dd_n++;
                ecb = psyModel.vbrpsy_mask_add(ecb, gfc.s3_ss[j2] * eb[kk2] * tab[mask_idx_s[kk2]], kk2 - b2);
                j2++;
            }
            float avg_mask = tab[((dd * 2) + 1) / (dd_n * 2)] * 0.5f;
            float ecb2 = ecb * avg_mask;
            thr[b2] = ecb2;
            gfc.nb_s2[chn][b2] = gfc.nb_s1[chn][b2];
            gfc.nb_s1[chn][b2] = ecb2;
            float x = max[b2] * gfc.minval_s[b2] * avg_mask;
            if (thr[b2] > x) {
                thr[b2] = x;
            }
            if (gfc.masking_lower > 1.0f) {
                thr[b2] = thr[b2] * gfc.masking_lower;
            }
            if (thr[b2] > eb[b2]) {
                thr[b2] = eb[b2];
            }
            if (gfc.masking_lower < 1.0f) {
                thr[b2] = thr[b2] * gfc.masking_lower;
            }
            if (thr[b2] >= 0.0f) {
                b2++;
                c = 0;
                psyModel = this;
            } else {
                throw new AssertionError();
            }
        }
        while (b2 < 64) {
            eb[b2] = 0.0f;
            thr[b2] = 0.0f;
            b2++;
        }
    }

    private void vbrpsy_compute_masking_l(LameInternalFlags gfc, float[] fftenergy, float[] eb_l, float[] thr, int chn) {
        float ecb_limit;
        float[] max = new float[64];
        float[] avg = new float[64];
        int[] mask_idx_l = new int[66];
        calc_energy(gfc, fftenergy, eb_l, max, avg);
        calc_mask_index_l(gfc, max, avg, mask_idx_l);
        int k = 0;
        int b = 0;
        while (b < gfc.npart_l) {
            int kk = gfc.s3ind[b][0];
            int last = gfc.s3ind[b][1];
            int dd = mask_idx_l[kk];
            int dd_n = 0 + 1;
            float ecb = gfc.s3_ll[k] * eb_l[kk] * tab[mask_idx_l[kk]];
            k++;
            for (int kk2 = kk + 1; kk2 <= last; kk2++) {
                dd += mask_idx_l[kk2];
                dd_n++;
                float x = gfc.s3_ll[k] * eb_l[kk2] * tab[mask_idx_l[kk2]];
                float t = vbrpsy_mask_add(ecb, x, kk2 - b);
                ecb = t;
                k++;
            }
            float avg_mask = tab[((dd * 2) + 1) / (dd_n * 2)] * 0.5f;
            float ecb2 = ecb * avg_mask;
            if (gfc.blocktype_old[chn & 1] == 2) {
                float ecb_limit2 = gfc.nb_1[chn][b] * 2.0f;
                if (ecb_limit2 > 0.0f) {
                    thr[b] = Math.min(ecb2, ecb_limit2);
                } else {
                    thr[b] = Math.min(ecb2, eb_l[b] * NS_PREECHO_ATT2);
                }
            } else {
                float ecb_limit_2 = gfc.nb_2[chn][b] * 16.0f;
                float ecb_limit_1 = gfc.nb_1[chn][b] * 2.0f;
                if (ecb_limit_2 <= 0.0f) {
                    ecb_limit_2 = ecb2;
                }
                if (ecb_limit_1 <= 0.0f) {
                    ecb_limit_1 = ecb2;
                }
                if (gfc.blocktype_old[chn & 1] == 0) {
                    ecb_limit = Math.min(ecb_limit_1, ecb_limit_2);
                } else {
                    ecb_limit = ecb_limit_1;
                }
                thr[b] = Math.min(ecb2, ecb_limit);
            }
            gfc.nb_2[chn][b] = gfc.nb_1[chn][b];
            gfc.nb_1[chn][b] = ecb2;
            float x2 = max[b] * gfc.minval_l[b] * avg_mask;
            if (thr[b] > x2) {
                thr[b] = x2;
            }
            if (gfc.masking_lower > 1.0f) {
                thr[b] = thr[b] * gfc.masking_lower;
            }
            if (thr[b] > eb_l[b]) {
                thr[b] = eb_l[b];
            }
            if (gfc.masking_lower < 1.0f) {
                thr[b] = thr[b] * gfc.masking_lower;
            }
            if (thr[b] >= 0.0f) {
                b++;
            } else {
                throw new AssertionError();
            }
        }
        while (b < 64) {
            eb_l[b] = 0.0f;
            thr[b] = 0.0f;
            b++;
        }
    }

    private void vbrpsy_compute_block_type(LameGlobalFlags gfp, int[] uselongblock) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfp.short_blocks == ShortBlock.short_block_coupled && (uselongblock[0] == 0 || uselongblock[1] == 0)) {
            uselongblock[1] = 0;
            uselongblock[0] = 0;
        }
        for (int chn = 0; chn < gfc.channels_out; chn++) {
            if (gfp.short_blocks == ShortBlock.short_block_dispensed) {
                uselongblock[chn] = 1;
            }
            if (gfp.short_blocks == ShortBlock.short_block_forced) {
                uselongblock[chn] = 0;
            }
        }
    }

    private void vbrpsy_apply_block_type(LameGlobalFlags gfp, int[] uselongblock, int[] blocktype_d) {
        LameInternalFlags gfc = gfp.internal_flags;
        for (int chn = 0; chn < gfc.channels_out; chn++) {
            int blocktype = 0;
            if (uselongblock[chn] != 0) {
                if (gfc.blocktype_old[chn] == 1) {
                    throw new AssertionError();
                }
                if (gfc.blocktype_old[chn] == 2) {
                    blocktype = 3;
                }
            } else {
                blocktype = 2;
                if (gfc.blocktype_old[chn] == 0) {
                    gfc.blocktype_old[chn] = 1;
                }
                if (gfc.blocktype_old[chn] == 3) {
                    gfc.blocktype_old[chn] = 2;
                }
            }
            blocktype_d[chn] = gfc.blocktype_old[chn];
            gfc.blocktype_old[chn] = blocktype;
        }
    }

    private void vbrpsy_compute_MS_thresholds(float[][] eb, float[][] thr, float[] cb_mld, float[] ath_cb, float athadjust, float msfix, int n) {
        float rmid;
        float mld_m;
        float f;
        float msfix2 = 2.0f * msfix;
        float athlower = msfix > 0.0f ? (float) Math.pow(10.0d, athadjust) : 1.0f;
        int b = 0;
        while (b < n) {
            float ebM = eb[2][b];
            float ebS = eb[3][b];
            float thmL = thr[0][b];
            float thmR = thr[1][b];
            float thmM = thr[2][b];
            float thmS = thr[3][b];
            float athlower2 = athlower;
            if (thmL <= ((double) thmR) * 1.58d && thmR <= ((double) thmL) * 1.58d) {
                float mld_m2 = cb_mld[b] * ebS;
                float mld_s = cb_mld[b] * ebM;
                rmid = Math.max(thmM, Math.min(thmS, mld_m2));
                mld_m = Math.max(thmS, Math.min(thmM, mld_s));
            } else {
                rmid = thmM;
                mld_m = thmS;
            }
            if (msfix <= 0.0f) {
                f = 0.0f;
            } else {
                float ath = ath_cb[b] * athlower2;
                float thmLR = Math.min(Math.max(thmL, ath), Math.max(thmR, ath));
                float thmM2 = Math.max(rmid, ath);
                float thmS2 = Math.max(mld_m, ath);
                float thmMS = thmM2 + thmS2;
                if (thmMS <= 0.0f || thmLR * msfix2 >= thmMS) {
                    f = 0.0f;
                } else {
                    float f2 = (thmLR * msfix2) / thmMS;
                    thmM2 *= f2;
                    thmS2 *= f2;
                    f = 0.0f;
                    if (thmMS <= 0.0f) {
                        throw new AssertionError();
                    }
                }
                rmid = Math.min(thmM2, rmid);
                mld_m = Math.min(thmS2, mld_m);
            }
            if (rmid > ebM) {
                rmid = ebM;
            }
            if (mld_m > ebS) {
                mld_m = ebS;
            }
            thr[2][b] = rmid;
            thr[3][b] = mld_m;
            b++;
            athlower = athlower2;
        }
    }

    public final int L3psycho_anal_vbr(LameGlobalFlags gfp, float[][] buffer, int bufPos, int gr_out, III_psy_ratio[][] masking_ratio, III_psy_ratio[][] masking_MS_ratio, float[] percep_entropy, float[] percep_MS_entropy, float[] energy, int[] blocktype_d) {
        float[] ppe;
        int ppePos;
        int type;
        III_psy_ratio mr;
        int chn;
        int sblock;
        LameInternalFlags gfc = gfp.internal_flags;
        float[] fftenergy = new float[Encoder.HBLKSIZE];
        float[][] fftenergy_s = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 3, 129);
        float[][] wsamp_L = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, Encoder.BLKSIZE);
        float[][][] wsamp_S = (float[][][]) Array.newInstance((Class<?>) Float.TYPE, 2, 3, 256);
        float[][] eb = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 64);
        float[][] thr = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 64);
        float[][] sub_short_factor = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 3);
        int[][] ns_attacks = {new int[]{0, 0, 0, 0}, new int[]{0, 0, 0, 0}, new int[]{0, 0, 0, 0}, new int[]{0, 0, 0, 0}};
        int[] uselongblock = new int[2];
        int n_chn_psy = gfp.getMode() != MPEGMode.JOINT_STEREO ? gfc.channels_out : 4;
        float[] fftenergy2 = fftenergy;
        vbrpsy_attack_detection(gfp, buffer, bufPos, gr_out, masking_ratio, masking_MS_ratio, energy, sub_short_factor, ns_attacks, uselongblock);
        vbrpsy_compute_block_type(gfp, uselongblock);
        int chn2 = 0;
        while (chn2 < n_chn_psy) {
            int ch01 = chn2 & 1;
            vbrpsy_compute_fft_l(gfp, buffer, bufPos, chn2, gr_out, fftenergy2, wsamp_L, ch01);
            float[] fftenergy3 = fftenergy2;
            vbrpsy_compute_loudness_approximation_l(gfp, gr_out, chn2, fftenergy3);
            if (uselongblock[ch01] != 0) {
                vbrpsy_compute_masking_l(gfc, fftenergy3, eb[chn2], thr[chn2], chn2);
            } else {
                vbrpsy_skip_masking_l(gfc, chn2);
            }
            chn2++;
            fftenergy2 = fftenergy3;
        }
        float[] fftenergy4 = fftenergy2;
        int i = 1;
        if (uselongblock[0] + uselongblock[1] == 2 && gfp.getMode() == MPEGMode.JOINT_STEREO) {
            vbrpsy_compute_MS_thresholds(eb, thr, gfc.mld_cb_l, gfc.ATH.cb_l, gfp.ATHlower * gfc.ATH.adjust, gfp.msfix, gfc.npart_l);
        }
        for (int chn3 = 0; chn3 < n_chn_psy; chn3++) {
            int ch02 = chn3 & 1;
            if (uselongblock[ch02] != 0) {
                convert_partition2scalefac_l(gfc, eb[chn3], thr[chn3], chn3);
            }
        }
        int sblock2 = 0;
        while (sblock2 < 3) {
            int chn4 = 0;
            while (chn4 < n_chn_psy) {
                int ch03 = chn4 & 1;
                if (uselongblock[ch03] != 0) {
                    vbrpsy_skip_masking_s(gfc, chn4, sblock2);
                    chn = chn4;
                    sblock = sblock2;
                } else {
                    chn = chn4;
                    sblock = sblock2;
                    vbrpsy_compute_fft_s(gfp, buffer, bufPos, chn4, sblock2, fftenergy_s, wsamp_S, ch03);
                    vbrpsy_compute_masking_s(gfp, fftenergy_s, eb[chn], thr[chn], chn, sblock);
                }
                chn4 = chn + 1;
                sblock2 = sblock;
                fftenergy4 = fftenergy4;
            }
            int sblock3 = sblock2;
            float[] fftenergy5 = fftenergy4;
            if (uselongblock[0] + uselongblock[1] == 0 && gfp.getMode() == MPEGMode.JOINT_STEREO) {
                vbrpsy_compute_MS_thresholds(eb, thr, gfc.mld_cb_s, gfc.ATH.cb_s, gfp.ATHlower * gfc.ATH.adjust, gfp.msfix, gfc.npart_s);
            }
            for (int chn5 = 0; chn5 < n_chn_psy; chn5++) {
                int ch04 = chn5 & 1;
                if (uselongblock[ch04] == 0) {
                    convert_partition2scalefac_s(gfc, eb[chn5], thr[chn5], chn5, sblock3);
                }
            }
            sblock2 = sblock3 + 1;
            fftenergy4 = fftenergy5;
        }
        int chn6 = 0;
        while (chn6 < n_chn_psy) {
            int ch05 = chn6 & 1;
            if (uselongblock[ch05] == 0) {
                int sb = 0;
                while (sb < 13) {
                    int i2 = 3;
                    float[] new_thmm = new float[3];
                    int sblock4 = 0;
                    while (sblock4 < i2) {
                        float thmm = gfc.thm[chn6].s[sb][sblock4] * NS_PREECHO_ATT0;
                        if (ns_attacks[chn6][sblock4] >= 2 || ns_attacks[chn6][sblock4 + 1] == i) {
                            int idx = sblock4 != 0 ? sblock4 - 1 : 2;
                            double p = NS_INTERP(gfc.thm[chn6].s[sb][idx], thmm, NS_PREECHO_ATT1 * NS_PREECHO_ATT1);
                            thmm = (float) Math.min(thmm, p);
                        } else if (ns_attacks[chn6][sblock4] == i) {
                            int idx2 = sblock4 != 0 ? sblock4 - 1 : 2;
                            new_thmm = new_thmm;
                            double p2 = NS_INTERP(gfc.thm[chn6].s[sb][idx2], thmm, NS_PREECHO_ATT1 * NS_PREECHO_ATT2);
                            thmm = (float) Math.min(thmm, p2);
                        } else {
                            new_thmm = new_thmm;
                            if ((sblock4 != 0 && ns_attacks[chn6][sblock4 - 1] == 3) || (sblock4 == 0 && gfc.nsPsy.lastAttacks[chn6] == 3)) {
                                int idx3 = sblock4 != 2 ? sblock4 + 1 : 0;
                                double p3 = NS_INTERP(gfc.thm[chn6].s[sb][idx3], thmm, NS_PREECHO_ATT1 * NS_PREECHO_ATT2);
                                thmm = (float) Math.min(thmm, p3);
                            }
                        }
                        new_thmm[sblock4] = thmm * sub_short_factor[chn6][sblock4];
                        sblock4++;
                        new_thmm = new_thmm;
                        i2 = 3;
                        i = 1;
                    }
                    float[] new_thmm2 = new_thmm;
                    for (int sblock5 = 0; sblock5 < 3; sblock5++) {
                        gfc.thm[chn6].s[sb][sblock5] = new_thmm2[sblock5];
                    }
                    sb++;
                    i = 1;
                }
            }
            chn6++;
            i = 1;
        }
        for (int chn7 = 0; chn7 < n_chn_psy; chn7++) {
            gfc.nsPsy.lastAttacks[chn7] = ns_attacks[chn7][2];
        }
        vbrpsy_apply_block_type(gfp, uselongblock, blocktype_d);
        for (int chn8 = 0; chn8 < n_chn_psy; chn8++) {
            if (chn8 > 1) {
                ppe = percep_MS_entropy;
                ppePos = -2;
                type = 0;
                if (blocktype_d[0] == 2 || blocktype_d[1] == 2) {
                    type = 2;
                }
                mr = masking_MS_ratio[gr_out][chn8 - 2];
            } else {
                ppe = percep_entropy;
                ppePos = 0;
                type = blocktype_d[chn8];
                mr = masking_ratio[gr_out][chn8];
            }
            if (type == 2) {
                ppe[ppePos + chn8] = pecalc_s(mr, gfc.masking_lower);
            } else {
                ppe[ppePos + chn8] = pecalc_l(mr, gfc.masking_lower);
            }
            if (gfp.analysis) {
                gfc.pinfo.pe[gr_out][chn8] = ppe[ppePos + chn8];
            }
        }
        return 0;
    }

    private float s3_func_x(float bark, float hf_slope) {
        float tempy;
        if (bark >= 0.0f) {
            tempy = (-bark) * 27.0f;
        } else {
            tempy = bark * hf_slope;
        }
        if (tempy <= -72.0d) {
            return 0.0f;
        }
        return (float) Math.exp(LN_TO_LOG10 * tempy);
    }

    private float norm_s3_func_x(float hf_slope) {
        double x = 0.0d;
        while (s3_func_x((float) x, hf_slope) > 1.0E-20d) {
            x -= 1.0d;
        }
        double l = x;
        double h = 0.0d;
        while (Math.abs(h - l) > 1.0E-12d) {
            double x2 = (h + l) / 2.0d;
            if (s3_func_x((float) x2, hf_slope) > 0.0f) {
                h = x2;
            } else {
                l = x2;
            }
        }
        double lim_a = l;
        double x3 = 0.0d;
        while (s3_func_x((float) x3, hf_slope) > 1.0E-20d) {
            x3 += 1.0d;
        }
        double l2 = 0.0d;
        double h2 = x3;
        while (Math.abs(h2 - l2) > 1.0E-12d) {
            double x4 = (h2 + l2) / 2.0d;
            if (s3_func_x((float) x4, hf_slope) > 0.0f) {
                l2 = x4;
            } else {
                h2 = x4;
            }
        }
        double lim_b = h2;
        double sum = 0.0d;
        for (int i = 0; i <= 1000; i++) {
            double x5 = ((((double) i) * (lim_b - lim_a)) / 1000.0d) + lim_a;
            double y = s3_func_x((float) x5, hf_slope);
            sum += y;
        }
        double norm = 1001.0d / ((lim_b - lim_a) * sum);
        return (float) norm;
    }

    private float s3_func(float bark) {
        float tempx;
        float x;
        if (bark >= 0.0f) {
            tempx = bark * 3.0f;
        } else {
            tempx = (float) (((double) bark) * 1.5d);
        }
        if (tempx >= 0.5d && tempx <= 2.5d) {
            float temp = tempx - 0.5f;
            x = ((temp * temp) - (2.0f * temp)) * 8.0f;
        } else {
            x = 0.0f;
        }
        float tempx2 = (float) (((double) tempx) + 0.474d);
        float tempy = ((7.5f * tempx2) + 15.811389f) - (((float) Math.sqrt(((double) (tempx2 * tempx2)) + 1.0d)) * 17.5f);
        if (tempy <= -60.0d) {
            return 0.0f;
        }
        float tempx3 = (float) Math.exp((x + tempy) * LN_TO_LOG10);
        return (float) (((double) tempx3) / 0.6609193d);
    }

    private float freq2bark(float freq) {
        if (freq < 0.0f) {
            freq = 0.0f;
        }
        float freq2 = freq * 0.001f;
        return (((float) Math.atan(((double) freq2) * 0.76d)) * 13.0f) + (((float) Math.atan(((double) (freq2 * freq2)) / 56.25d)) * NS_MSFIX);
    }

    private int init_numline(int[] numlines, int[] bo, int[] bm, float[] bval, float[] bval_width, float[] mld, float[] bo_w, float sfreq, int blksize, int[] scalepos, float deltafreq, int sbmax) {
        int i = blksize;
        int i2 = sbmax;
        float[] b_frq = new float[65];
        float sample_freq_frac = sfreq / (i2 > MLIMIT ? Encoder.POSTDELAY : 384);
        int[] partition = new int[Encoder.HBLKSIZE];
        float sfreq2 = sfreq / i;
        int j = 0;
        int ni = 0;
        int i3 = 0;
        while (i3 < 64) {
            float bark1 = freq2bark(j * sfreq2);
            b_frq[i3] = j * sfreq2;
            int j2 = j;
            while (freq2bark(j2 * sfreq2) - bark1 < DELBARK && j2 <= i / 2) {
                j2++;
            }
            numlines[i3] = j2 - j;
            ni = i3 + 1;
            while (j < j2) {
                if (j >= 513) {
                    throw new AssertionError();
                }
                partition[j] = i3;
                j++;
            }
            if (j <= i / 2) {
                i3++;
            } else {
                j = i / 2;
                i3++;
                break;
            }
        }
        if (i3 >= 64) {
            throw new AssertionError();
        }
        b_frq[i3] = j * sfreq2;
        int sfb = 0;
        while (sfb < i2) {
            int start = scalepos[sfb];
            int end = scalepos[sfb + 1];
            int j3 = j;
            int ni2 = ni;
            int i1 = (int) Math.floor((((double) deltafreq) * (((double) start) - 0.5d)) + 0.5d);
            if (i1 < 0) {
                i1 = 0;
            }
            int i4 = i3;
            int i5 = (int) Math.floor((((double) deltafreq) * (((double) end) - 0.5d)) + 0.5d);
            if (i5 > i / 2) {
                i5 = i / 2;
            }
            bm[sfb] = (partition[i1] + partition[i5]) / 2;
            bo[sfb] = partition[i5];
            float f_tmp = end * sample_freq_frac;
            bo_w[sfb] = (f_tmp - b_frq[bo[sfb]]) / (b_frq[bo[sfb] + 1] - b_frq[bo[sfb]]);
            if (bo_w[sfb] < 0.0f) {
                bo_w[sfb] = 0.0f;
            } else if (bo_w[sfb] > 1.0f) {
                bo_w[sfb] = 1.0f;
            }
            float arg = freq2bark(scalepos[sfb] * sfreq2 * deltafreq);
            mld[sfb] = (float) Math.pow(10.0d, ((1.0d - Math.cos(((double) (((float) Math.min(arg, 15.5d)) / 15.5f)) * 3.141592653589793d)) * 1.25d) - 2.5d);
            sfb++;
            ni = ni2;
            i = blksize;
            i2 = sbmax;
            sample_freq_frac = sample_freq_frac;
            b_frq = b_frq;
            j = j3;
            i3 = i4;
        }
        int ni3 = ni;
        int j4 = 0;
        int k = 0;
        while (true) {
            int ni4 = ni3;
            if (k < ni4) {
                int w = numlines[k];
                float bark2 = freq2bark(j4 * sfreq2);
                float bark3 = freq2bark(((j4 + w) - 1) * sfreq2);
                bval[k] = (bark2 + bark3) * 0.5f;
                float bark4 = freq2bark((j4 - 0.5f) * sfreq2);
                float bark5 = freq2bark(((j4 + w) - 0.5f) * sfreq2);
                bval_width[k] = bark5 - bark4;
                j4 += w;
                k++;
                ni3 = ni4;
            } else {
                return ni4;
            }
        }
    }

    private float[] init_s3_values(int[][] s3ind, int npart, float[] bval, float[] bval_width, float[] norm, boolean use_old_s3) {
        float[][] s3 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 64, 64);
        int numberOfNoneZero = 0;
        if (use_old_s3) {
            for (int i = 0; i < npart; i++) {
                for (int j = 0; j < npart; j++) {
                    float v = s3_func(bval[i] - bval[j]) * bval_width[j];
                    s3[i][j] = norm[i] * v;
                }
            }
        } else {
            for (int j2 = 0; j2 < npart; j2++) {
                float hf_slope = Math.min(21.0f / bval[j2], 12.0f) + 15.0f;
                float s3_x_norm = norm_s3_func_x(hf_slope);
                for (int i2 = 0; i2 < npart; i2++) {
                    float v2 = s3_func_x(bval[i2] - bval[j2], hf_slope) * s3_x_norm * bval_width[j2];
                    s3[i2][j2] = norm[i2] * v2;
                }
            }
        }
        for (int i3 = 0; i3 < npart; i3++) {
            int j3 = 0;
            while (j3 < npart && s3[i3][j3] <= 0.0f) {
                j3++;
            }
            s3ind[i3][0] = j3;
            int j4 = npart - 1;
            while (j4 > 0 && s3[i3][j4] <= 0.0f) {
                j4--;
            }
            s3ind[i3][1] = j4;
            numberOfNoneZero += (s3ind[i3][1] - s3ind[i3][0]) + 1;
        }
        float[] p = new float[numberOfNoneZero];
        int k = 0;
        for (int i4 = 0; i4 < npart; i4++) {
            int j5 = s3ind[i4][0];
            while (j5 <= s3ind[i4][1]) {
                p[k] = s3[i4][j5];
                j5++;
                k++;
            }
        }
        return p;
    }

    private float stereo_demask(double f) {
        double arg = freq2bark((float) f);
        return (float) Math.pow(10.0d, ((1.0d - Math.cos(3.141592653589793d * (Math.min(arg, 15.5d) / 15.5d))) * 1.25d) - 2.5d);
    }

    public final int psymodel_init(LameGlobalFlags gfp) {
        boolean z;
        boolean useOldS3;
        float bvl_a;
        float snr_l_a;
        float snr_l_b;
        float snr_s_a;
        float snr_s_b;
        LameInternalFlags gfc = gfp.internal_flags;
        float[] bval = new float[64];
        float[] bval_width = new float[64];
        float[] norm = new float[64];
        float sfreq = gfp.getOutSampleRate();
        switch (gfp.experimentalZ) {
            case 1:
                if (gfp.getVBR() == VbrMode.vbr_mtrh || gfp.getVBR() == VbrMode.vbr_mt) {
                    z = false;
                } else {
                    z = true;
                }
                boolean useOldS4 = z;
                useOldS3 = useOldS4;
                bvl_a = 13.0f;
                snr_l_a = 0.0f;
                snr_l_b = 0.0f;
                snr_s_a = -8.25f;
                snr_s_b = -4.5f;
                break;
            case 2:
                useOldS3 = false;
                bvl_a = 13.0f;
                snr_l_a = 0.0f;
                snr_l_b = 0.0f;
                snr_s_a = -8.25f;
                snr_s_b = -4.5f;
                break;
            case 3:
                useOldS3 = true;
                bvl_a = 8.0f;
                snr_l_a = -1.75f;
                snr_l_b = -0.0125f;
                snr_s_a = -8.25f;
                snr_s_b = -2.25f;
                break;
            default:
                useOldS3 = true;
                bvl_a = 13.0f;
                snr_l_a = 0.0f;
                snr_l_b = 0.0f;
                snr_s_a = -8.25f;
                snr_s_b = -4.5f;
                break;
        }
        gfc.ms_ener_ratio_old = 0.25f;
        int[] iArr = gfc.blocktype_old;
        gfc.blocktype_old[1] = 0;
        iArr[0] = 0;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 64; j++) {
                gfc.nb_1[i][j] = 1.0E20f;
                gfc.nb_2[i][j] = 1.0E20f;
                float[] fArr = gfc.nb_s1[i];
                gfc.nb_s2[i][j] = 1.0f;
                fArr[j] = 1.0f;
            }
            for (int sb = 0; sb < 22; sb++) {
                gfc.en[i].l[sb] = 1.0E20f;
                gfc.thm[i].l[sb] = 1.0E20f;
            }
            for (int j2 = 0; j2 < 3; j2++) {
                for (int sb2 = 0; sb2 < 13; sb2++) {
                    gfc.en[i].s[sb2][j2] = 1.0E20f;
                    gfc.thm[i].s[sb2][j2] = 1.0E20f;
                }
                gfc.nsPsy.lastAttacks[i] = 0;
            }
            for (int j3 = 0; j3 < 9; j3++) {
                gfc.nsPsy.last_en_subshort[i][j3] = 10.0f;
            }
        }
        float[] fArr2 = gfc.loudness_sq_save;
        gfc.loudness_sq_save[1] = 0.0f;
        fArr2[0] = 0.0f;
        float snr_s_a2 = snr_s_a;
        float snr_l_a2 = snr_l_a;
        char c = '@';
        gfc.npart_l = init_numline(gfc.numlines_l, gfc.bo_l, gfc.bm_l, bval, bval_width, gfc.mld_l, gfc.PSY.bo_l_weight, sfreq, Encoder.BLKSIZE, gfc.scalefac_band.l, 0.8888889f, 22);
        if (gfc.npart_l >= 64) {
            throw new AssertionError();
        }
        int i2 = 0;
        while (i2 < gfc.npart_l) {
            float snr_l_a3 = snr_l_a2;
            double snr = snr_l_a3;
            if (bval[i2] >= bvl_a) {
                snr = (((bval[i2] - bvl_a) * snr_l_b) / (24.0f - bvl_a)) + (((24.0f - bval[i2]) * snr_l_a3) / (24.0f - bvl_a));
            }
            norm[i2] = (float) Math.pow(10.0d, snr / 10.0d);
            if (gfc.numlines_l[i2] > 0) {
                gfc.rnumlines_l[i2] = 1.0f / gfc.numlines_l[i2];
            } else {
                gfc.rnumlines_l[i2] = 0.0f;
            }
            i2++;
            snr_l_a2 = snr_l_a3;
        }
        float snr_l_a4 = snr_l_a2;
        gfc.s3_ll = init_s3_values(gfc.s3ind, gfc.npart_l, bval, bval_width, norm, useOldS3);
        int j4 = 0;
        int i3 = 0;
        while (i3 < gfc.npart_l) {
            double x = 3.4028234663852886E38d;
            int k = 0;
            int j5 = j4;
            while (k < gfc.numlines_l[i3]) {
                float freq = (j5 * sfreq) / 1024000.0f;
                char c2 = c;
                float level = ATHformula(freq * 1000.0f, gfp) - 20.0f;
                float snr_l_a5 = snr_l_a4;
                float level2 = ((float) Math.pow(10.0d, ((double) level) * 0.1d)) * gfc.numlines_l[i3];
                if (x > level2) {
                    x = level2;
                }
                k++;
                j5++;
                c = c2;
                snr_l_a4 = snr_l_a5;
            }
            float snr_l_a6 = snr_l_a4;
            char c3 = c;
            gfc.ATH.cb_l[i3] = (float) x;
            double x2 = ((bval[i3] * 20.0f) / 10.0f) - 20.0f;
            if (x2 > 6.0d) {
                x2 = 100.0d;
            }
            if (x2 < -15.0d) {
                x2 = -15.0d;
            }
            gfc.minval_l[i3] = (float) (Math.pow(10.0d, (x2 - 8.0d) / 10.0d) * ((double) gfc.numlines_l[i3]));
            i3++;
            j4 = j5;
            c = c3;
            snr_l_a4 = snr_l_a6;
        }
        gfc.npart_s = init_numline(gfc.numlines_s, gfc.bo_s, gfc.bm_s, bval, bval_width, gfc.mld_s, gfc.PSY.bo_s_weight, sfreq, 256, gfc.scalefac_band.s, 0.6666667f, 13);
        if (gfc.npart_s >= 64) {
            throw new AssertionError();
        }
        int j6 = 0;
        int i4 = 0;
        while (i4 < gfc.npart_s) {
            float snr_s_a3 = snr_s_a2;
            double snr2 = snr_s_a3;
            if (bval[i4] >= bvl_a) {
                snr2 = (((bval[i4] - bvl_a) * snr_s_b) / (24.0f - bvl_a)) + ((snr_s_a3 * (24.0f - bval[i4])) / (24.0f - bvl_a));
            }
            norm[i4] = (float) Math.pow(10.0d, snr2 / 10.0d);
            double x3 = 3.4028234663852886E38d;
            int k2 = 0;
            while (k2 < gfc.numlines_s[i4]) {
                float freq2 = (j6 * sfreq) / 256000.0f;
                int j7 = j6;
                float level3 = ((float) Math.pow(10.0d, ((double) (ATHformula(freq2 * 1000.0f, gfp) - 20.0f)) * 0.1d)) * gfc.numlines_s[i4];
                if (x3 > level3) {
                    x3 = level3;
                }
                k2++;
                j6 = j7 + 1;
            }
            int j8 = j6;
            gfc.ATH.cb_s[i4] = (float) x3;
            double x4 = ((((double) bval[i4]) * 7.0d) / 12.0d) - 7.0d;
            if (bval[i4] > 12.0f) {
                x4 *= (Math.log(x4 + 1.0d) * 3.1d) + 1.0d;
            }
            if (bval[i4] < 12.0f) {
                x4 *= (Math.log(1.0d - x4) * 2.3d) + 1.0d;
            }
            if (x4 < -15.0d) {
                x4 = -15.0d;
            }
            gfc.minval_s[i4] = ((float) Math.pow(10.0d, (x4 - 8.0d) / 10.0d)) * gfc.numlines_s[i4];
            i4++;
            snr_s_a2 = snr_s_a3;
            j6 = j8;
        }
        gfc.s3_ss = init_s3_values(gfc.s3ind_s, gfc.npart_s, bval, bval_width, norm, useOldS3);
        init_mask_add_max_values();
        this.fft.init_fft(gfc);
        gfc.decay = (float) Math.exp((-2.3025851249694824d) / (((double) (sfreq * temporalmask_sustain_sec)) / 192.0d));
        float msfix = NS_MSFIX;
        if ((gfp.exp_nspsytune & 2) != 0) {
            msfix = 1.0f;
        }
        if (Math.abs(gfp.msfix) > 0.0d) {
            msfix = gfp.msfix;
        }
        gfp.msfix = msfix;
        for (int b = 0; b < gfc.npart_l; b++) {
            if (gfc.s3ind[b][1] > gfc.npart_l - 1) {
                gfc.s3ind[b][1] = gfc.npart_l - 1;
            }
        }
        float frame_duration = (gfc.mode_gr * 576.0f) / sfreq;
        gfc.ATH.decay = (float) Math.pow(10.0d, ((double) frame_duration) * (-1.2d));
        gfc.ATH.adjust = temporalmask_sustain_sec;
        gfc.ATH.adjustLimit = 1.0f;
        if (gfc.bo_l[21] > gfc.npart_l) {
            throw new AssertionError();
        }
        if (gfc.bo_s[12] > gfc.npart_s) {
            throw new AssertionError();
        }
        if (gfp.ATHtype != -1) {
            float freq_inc = gfp.getOutSampleRate() / 1024.0f;
            float eql_balance = 0.0f;
            float freq3 = 0.0f;
            for (int i5 = 0; i5 < 512; i5++) {
                freq3 += freq_inc;
                gfc.ATH.eql_w[i5] = 1.0f / ((float) Math.pow(10.0d, ATHformula(freq3, gfp) / 10.0f));
                eql_balance += gfc.ATH.eql_w[i5];
            }
            float eql_balance2 = 1.0f / eql_balance;
            int i6 = 512;
            while (true) {
                i6--;
                if (i6 >= 0) {
                    float[] fArr3 = gfc.ATH.eql_w;
                    fArr3[i6] = fArr3[i6] * eql_balance2;
                } else {
                    break;
                }
            }
        }
        int j9 = 0;
        for (int b2 = 0; b2 < gfc.npart_s; b2++) {
            for (int i7 = 0; i7 < gfc.numlines_s[b2]; i7++) {
                j9++;
            }
        }
        if (j9 != 129) {
            throw new AssertionError();
        }
        int j10 = 0;
        for (int b3 = 0; b3 < gfc.npart_l; b3++) {
            for (int i8 = 0; i8 < gfc.numlines_l[b3]; i8++) {
                j10++;
            }
        }
        if (j10 != 513) {
            throw new AssertionError();
        }
        int j11 = 0;
        int i9 = 0;
        while (i9 < gfc.npart_l) {
            float freq4 = (sfreq * ((gfc.numlines_l[i9] / 2) + j11)) / 1024.0f;
            gfc.mld_cb_l[i9] = stereo_demask(freq4);
            j11 += gfc.numlines_l[i9];
            i9++;
        }
        while (i9 < 64) {
            gfc.mld_cb_l[i9] = 1.0f;
            i9++;
        }
        int j12 = 0;
        int i10 = 0;
        while (i10 < gfc.npart_s) {
            float freq5 = (sfreq * ((gfc.numlines_s[i10] / 2) + j12)) / 256.0f;
            gfc.mld_cb_s[i10] = stereo_demask(freq5);
            j12 += gfc.numlines_s[i10];
            i10++;
        }
        while (i10 < 64) {
            gfc.mld_cb_s[i10] = 1.0f;
            i10++;
        }
        return 0;
    }

    private float ATHformula_GB(float f, float value) {
        if (f < -0.3d) {
            f = 3410.0f;
        }
        float f2 = (float) Math.max(0.1d, f / 1000.0f);
        float ath = ((((float) Math.pow(f2, -0.8d)) * 3.64f) - (((float) Math.exp(Math.pow(((double) f2) - 3.4d, 2.0d) * (-0.6d))) * 6.8f)) + (((float) Math.exp(Math.pow(((double) f2) - 8.7d, 2.0d) * (-0.15d))) * 6.0f) + (((0.04f * value) + NS_PREECHO_ATT1) * 0.001f * ((float) Math.pow(f2, 4.0d)));
        return ath;
    }

    public final float ATHformula(float f, LameGlobalFlags gfp) {
        switch (gfp.ATHtype) {
            case 0:
                float ath = ATHformula_GB(f, 9.0f);
                return ath;
            case 1:
                float ath2 = ATHformula_GB(f, -1.0f);
                return ath2;
            case 2:
                float ath3 = ATHformula_GB(f, 0.0f);
                return ath3;
            case 3:
                float ath4 = ATHformula_GB(f, 1.0f) + 6.0f;
                return ath4;
            case 4:
                float ath5 = gfp.ATHcurve;
                return ATHformula_GB(f, ath5);
            default:
                float ath6 = ATHformula_GB(f, 0.0f);
                return ath6;
        }
    }
}
