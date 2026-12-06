package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;
import java.util.Arrays;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes8.dex */
public class VBRQuantize {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    QuantizePVT qupvt;
    Takehiro tak;
    protected static final int[] max_range_short = {15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 0, 0, 0};
    protected static final int[] max_range_long = {15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 0};
    protected static final int[] max_range_long_lsf_pretab = {7, 7, 7, 7, 7, 7, 3, 3, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};

    interface alloc_sf_f {
        void alloc(algo_t algo_tVar, int[] iArr, int[] iArr2, int i);
    }

    public final void setModules(QuantizePVT qupvt, Takehiro tk) {
        this.qupvt = qupvt;
        this.tak = tk;
    }

    private float max_x34(float[] xr34, int x34Pos, int bw) {
        float xfsf = 0.0f;
        int j = bw >> 1;
        int remaining = j & 1;
        for (int j2 = j >> 1; j2 > 0; j2--) {
            if (xfsf < xr34[x34Pos + 0]) {
                xfsf = xr34[x34Pos + 0];
            }
            if (xfsf < xr34[x34Pos + 1]) {
                xfsf = xr34[x34Pos + 1];
            }
            if (xfsf < xr34[x34Pos + 2]) {
                xfsf = xr34[x34Pos + 2];
            }
            if (xfsf < xr34[x34Pos + 3]) {
                xfsf = xr34[x34Pos + 3];
            }
            x34Pos += 4;
        }
        if (remaining == 0) {
            return xfsf;
        }
        if (xfsf < xr34[x34Pos + 0]) {
            xfsf = xr34[x34Pos + 0];
        }
        if (xfsf < xr34[x34Pos + 1]) {
            float xfsf2 = xr34[x34Pos + 1];
            return xfsf2;
        }
        return xfsf;
    }

    private int findLowestScalefac(float xr34) {
        int sfOk = 255;
        int sf = Synth.WAH_PROGRAM;
        int delsf = 64;
        for (int i = 0; i < 8; i++) {
            float xfsf = this.qupvt.ipow20[sf] * xr34;
            if (xfsf <= 8206.0f) {
                sfOk = sf;
                sf -= delsf;
            } else {
                sf += delsf;
            }
            delsf >>= 1;
        }
        return sfOk;
    }

    private int belowNoiseFloor(float[] xr, int xrPos, float l3xmin, int bw) {
        float sum = 0.0f;
        int i = 0;
        for (int j = bw; j > 0; j--) {
            float x = xr[xrPos + i];
            sum += x * x;
            i++;
        }
        return ((double) (l3xmin - sum)) >= -1.0E-20d ? 1 : 0;
    }

    private void k_34_4(double[] x, int[] l3, int l3Pos) {
        if (x[0] > 8206.0d || x[1] > 8206.0d || x[2] > 8206.0d || x[3] > 8206.0d) {
            throw new AssertionError();
        }
        l3[l3Pos + 0] = (int) x[0];
        l3[l3Pos + 1] = (int) x[1];
        l3[l3Pos + 2] = (int) x[2];
        l3[l3Pos + 3] = (int) x[3];
        x[0] = x[0] + ((double) this.qupvt.adj43[l3[l3Pos + 0]]);
        x[1] = x[1] + ((double) this.qupvt.adj43[l3[l3Pos + 1]]);
        x[2] = x[2] + ((double) this.qupvt.adj43[l3[l3Pos + 2]]);
        x[3] = x[3] + ((double) this.qupvt.adj43[l3[l3Pos + 3]]);
        l3[l3Pos + 0] = (int) x[0];
        l3[l3Pos + 1] = (int) x[1];
        l3[l3Pos + 2] = (int) x[2];
        l3[l3Pos + 3] = (int) x[3];
    }

    private void k_34_2(double[] x, int[] l3, int l3Pos) {
        if (x[0] > 8206.0d || x[1] > 8206.0d) {
            throw new AssertionError();
        }
        l3[l3Pos + 0] = (int) x[0];
        l3[l3Pos + 1] = (int) x[1];
        x[0] = x[0] + ((double) this.qupvt.adj43[l3[l3Pos + 0]]);
        x[1] = x[1] + ((double) this.qupvt.adj43[l3[l3Pos + 1]]);
        l3[l3Pos + 0] = (int) x[0];
        l3[l3Pos + 1] = (int) x[1];
    }

    private float calc_sfb_noise_x34(float[] xr, float[] xr34, int xrPos, int bw, int sf) {
        double[] x = new double[4];
        int[] l3 = new int[4];
        float sfpow = this.qupvt.pow20[sf + QuantizePVT.Q_MAX2];
        float sfpow34 = this.qupvt.ipow20[sf];
        int j = bw >> 1;
        int remaining = j & 1;
        float xfsf = 0.0f;
        int xrPos2 = xrPos;
        for (int j2 = j >> 1; j2 > 0; j2--) {
            x[0] = xr34[xrPos2 + 0] * sfpow34;
            x[1] = xr34[xrPos2 + 1] * sfpow34;
            x[2] = xr34[xrPos2 + 2] * sfpow34;
            x[3] = xr34[xrPos2 + 3] * sfpow34;
            k_34_4(x, l3, 0);
            x[0] = Math.abs(xr[xrPos2 + 0]) - (this.qupvt.pow43[l3[0]] * sfpow);
            x[1] = Math.abs(xr[xrPos2 + 1]) - (this.qupvt.pow43[l3[1]] * sfpow);
            x[2] = Math.abs(xr[xrPos2 + 2]) - (this.qupvt.pow43[l3[2]] * sfpow);
            x[3] = Math.abs(xr[xrPos2 + 3]) - (this.qupvt.pow43[l3[3]] * sfpow);
            xfsf = (float) (((double) xfsf) + (x[0] * x[0]) + (x[1] * x[1]) + (x[2] * x[2]) + (x[3] * x[3]));
            xrPos2 += 4;
        }
        if (remaining != 0) {
            x[0] = xr34[xrPos2 + 0] * sfpow34;
            x[1] = xr34[xrPos2 + 1] * sfpow34;
            k_34_2(x, l3, 0);
            x[0] = Math.abs(xr[xrPos2 + 0]) - (this.qupvt.pow43[l3[0]] * sfpow);
            x[1] = Math.abs(xr[xrPos2 + 1]) - (this.qupvt.pow43[l3[1]] * sfpow);
            return (float) (((double) xfsf) + (x[0] * x[0]) + (x[1] * x[1]));
        }
        return xfsf;
    }

    private boolean tri_calc_sfb_noise_x34(float[] xr, float[] xr34, int xrPos, float l3_xmin, int bw, int sf, CalcNoiseCache[] did_it) {
        if (did_it[sf].valid == 0) {
            did_it[sf].valid = 1;
            did_it[sf].value = calc_sfb_noise_x34(xr, xr34, xrPos, bw, sf);
        }
        if (l3_xmin < did_it[sf].value) {
            return true;
        }
        if (sf < 255) {
            int sf_x = sf + 1;
            if (did_it[sf_x].valid == 0) {
                did_it[sf_x].valid = 1;
                did_it[sf_x].value = calc_sfb_noise_x34(xr, xr34, xrPos, bw, sf_x);
            }
            if (l3_xmin < did_it[sf_x].value) {
                return true;
            }
        }
        if (sf > 0) {
            int sf_x2 = sf - 1;
            if (did_it[sf_x2].valid == 0) {
                did_it[sf_x2].valid = 1;
                did_it[sf_x2].value = calc_sfb_noise_x34(xr, xr34, xrPos, bw, sf_x2);
            }
            return l3_xmin < did_it[sf_x2].value;
        }
        return false;
    }

    private int find_scalefac_x34(float[] xr, float[] xr34, int xrPos, float l3_xmin, int bw, int sf_min) {
        CalcNoiseCache[] did_it = new CalcNoiseCache[256];
        int delsf = Synth.WAH_PROGRAM;
        for (int j = 0; j < did_it.length; j++) {
            did_it[j] = new CalcNoiseCache();
        }
        int sf = 128;
        int sf_ok = 255;
        int seen_good_one = 0;
        int i = 0;
        while (i < 8) {
            int delsf2 = delsf >> 1;
            if (sf <= sf_min) {
                sf += delsf2;
            } else {
                boolean bad = tri_calc_sfb_noise_x34(xr, xr34, xrPos, l3_xmin, bw, sf, did_it);
                if (bad) {
                    sf -= delsf2;
                } else {
                    int sf_ok2 = sf;
                    sf += delsf2;
                    sf_ok = sf_ok2;
                    seen_good_one = 1;
                }
            }
            i++;
            delsf = delsf2;
        }
        if (seen_good_one > 0) {
            return sf_ok;
        }
        if (sf <= sf_min) {
            return sf_min;
        }
        return sf;
    }

    private int block_sf(algo_t that, float[] l3_xmin, int[] vbrsf, int[] vbrsfmin) {
        int i;
        int j;
        int sfb;
        char c;
        int m2;
        float[] xr = that.cod_info.xr;
        float[] xr34_orig = that.xr34orig;
        int[] width = that.cod_info.width;
        int max_nonzero_coeff = that.cod_info.max_nonzero_coeff;
        int psymax = that.cod_info.psymax;
        if (that.cod_info.max_nonzero_coeff < 0) {
            throw new AssertionError();
        }
        that.mingain_l = 0;
        that.mingain_s[0] = 0;
        that.mingain_s[1] = 0;
        that.mingain_s[2] = 0;
        int maxsf = 0;
        int sfb2 = 0;
        int maxsf2 = 0;
        int i2 = 0;
        while (i2 <= max_nonzero_coeff) {
            int w = width[sfb2];
            int m = (max_nonzero_coeff - i2) + 1;
            int l = w;
            if (l > m) {
                l = m;
            }
            float max_xr34 = max_x34(xr34_orig, i2, l);
            int m1 = findLowestScalefac(max_xr34);
            vbrsfmin[sfb2] = m1;
            if (that.mingain_l < m1) {
                that.mingain_l = m1;
            }
            if (that.mingain_s[maxsf2] < m1) {
                that.mingain_s[maxsf2] = m1;
            }
            int i3 = maxsf2 + 1;
            if (i3 <= 2) {
                i = i3;
            } else {
                i = 0;
            }
            if (sfb2 < psymax) {
                if (belowNoiseFloor(xr, i2, l3_xmin[sfb2], l) == 0) {
                    j = i2;
                    sfb = sfb2;
                    int maxsf3 = maxsf;
                    c = 2;
                    m2 = find_scalefac_x34(xr, xr34_orig, i2, l3_xmin[sfb2], l, m1);
                    if (maxsf3 >= m2) {
                        maxsf = maxsf3;
                    } else {
                        maxsf = m2;
                    }
                } else {
                    j = i2;
                    sfb = sfb2;
                    c = 2;
                    m2 = 255;
                    maxsf = 255;
                }
            } else {
                j = i2;
                sfb = sfb2;
                int maxsf4 = maxsf;
                c = 2;
                if (maxsf4 >= m1) {
                    maxsf = maxsf4;
                } else {
                    maxsf = m1;
                }
                m2 = maxsf;
            }
            vbrsf[sfb] = m2;
            sfb2 = sfb + 1;
            i2 = j + w;
            maxsf2 = i;
        }
        int maxsf5 = maxsf;
        while (sfb2 < 39) {
            vbrsf[sfb2] = maxsf5;
            vbrsfmin[sfb2] = 0;
            sfb2++;
        }
        return maxsf5;
    }

    private final void quantize_x34(algo_t that) {
        int i;
        int l;
        double[] x = new double[4];
        int xr34_orig = 0;
        GrInfo cod_info = that.cod_info;
        int ifqstep = cod_info.scalefac_scale == 0 ? 2 : 4;
        int l3 = 0;
        int j = 0;
        int sfb = 0;
        int max_nonzero_coeff = cod_info.max_nonzero_coeff;
        if (cod_info.max_nonzero_coeff < 0) {
            throw new AssertionError();
        }
        if (cod_info.max_nonzero_coeff >= 576) {
            throw new AssertionError();
        }
        while (j <= max_nonzero_coeff) {
            int i2 = cod_info.scalefac[sfb];
            if (cod_info.preflag != 0) {
                i = this.qupvt.pretab[sfb];
            } else {
                i = 0;
            }
            int s = ((i2 + i) * ifqstep) + (cod_info.subblock_gain[cod_info.window[sfb]] * 8);
            int sfac = cod_info.global_gain - s;
            float sfpow34 = this.qupvt.ipow20[sfac];
            int w = cod_info.width[sfb];
            int m = (max_nonzero_coeff - j) + 1;
            if (cod_info.global_gain - s < 0) {
                throw new AssertionError();
            }
            if (cod_info.width[sfb] < 0) {
                throw new AssertionError();
            }
            if (w <= m) {
                l = w;
            } else {
                l = m;
            }
            int j2 = j + w;
            sfb++;
            int l2 = l >> 1;
            int l4 = l2 & 1;
            int l5 = l2 >> 1;
            while (l5 > 0) {
                x[0] = that.xr34orig[xr34_orig + 0] * sfpow34;
                x[1] = that.xr34orig[xr34_orig + 1] * sfpow34;
                x[2] = that.xr34orig[xr34_orig + 2] * sfpow34;
                x[3] = that.xr34orig[xr34_orig + 3] * sfpow34;
                k_34_4(x, cod_info.l3_enc, l3);
                l3 += 4;
                xr34_orig += 4;
                l5--;
                ifqstep = ifqstep;
                m = m;
                j2 = j2;
            }
            int ifqstep2 = ifqstep;
            int j3 = j2;
            if (l4 != 0) {
                x[0] = that.xr34orig[xr34_orig + 0] * sfpow34;
                x[1] = that.xr34orig[xr34_orig + 1] * sfpow34;
                k_34_2(x, cod_info.l3_enc, l3);
                l3 += 2;
                xr34_orig += 2;
            }
            ifqstep = ifqstep2;
            j = j3;
        }
    }

    protected void set_subblock_gain(GrInfo cod_info, int[] mingain_s, int[] sf) {
        int ifqstepShift = cod_info.scalefac_scale == 0 ? 1 : 2;
        int[] sbg = cod_info.subblock_gain;
        int psymax = cod_info.psymax;
        int psydiv = 18;
        int min_sbg = 7;
        if (18 > psymax) {
            psydiv = psymax;
        }
        for (int i = 0; i < 3; i++) {
            int maxsf1 = 0;
            int maxsf2 = 0;
            int minsf = 1000;
            int sfb = i;
            while (sfb < psydiv) {
                int v = -sf[sfb];
                if (maxsf1 < v) {
                    maxsf1 = v;
                }
                if (minsf > v) {
                    minsf = v;
                }
                sfb += 3;
            }
            while (sfb < 39) {
                int v2 = -sf[sfb];
                if (maxsf2 < v2) {
                    maxsf2 = v2;
                }
                if (minsf > v2) {
                    minsf = v2;
                }
                sfb += 3;
            }
            int m2 = maxsf2 - (7 << ifqstepShift);
            int m1 = Math.max(maxsf1 - (15 << ifqstepShift), m2);
            if (minsf > 0) {
                sbg[i] = minsf >> 3;
            } else {
                sbg[i] = 0;
            }
            if (m1 > 0) {
                int m3 = (m1 + 7) >> 3;
                sbg[i] = Math.max(sbg[i], m3);
            }
            if (sbg[i] > 0 && mingain_s[i] > cod_info.global_gain - (sbg[i] * 8)) {
                sbg[i] = (cod_info.global_gain - mingain_s[i]) >> 3;
            }
            if (sbg[i] > 7) {
                sbg[i] = 7;
            }
            if (min_sbg > sbg[i]) {
                min_sbg = sbg[i];
            }
        }
        int sbg0 = sbg[0] * 8;
        int sbg1 = sbg[1] * 8;
        int sbg2 = sbg[2] * 8;
        for (int sfb2 = 0; sfb2 < 39; sfb2 += 3) {
            int i2 = sfb2 + 0;
            sf[i2] = sf[i2] + sbg0;
            int i3 = sfb2 + 1;
            sf[i3] = sf[i3] + sbg1;
            int i4 = sfb2 + 2;
            sf[i4] = sf[i4] + sbg2;
        }
        if (min_sbg > 0) {
            for (int i5 = 0; i5 < 3; i5++) {
                sbg[i5] = sbg[i5] - min_sbg;
            }
            int i6 = cod_info.global_gain;
            cod_info.global_gain = i6 - (min_sbg * 8);
        }
    }

    protected void set_scalefacs(GrInfo cod_info, int[] vbrsfmin, int[] sf, int[] max_range) {
        int ifqstep = cod_info.scalefac_scale == 0 ? 2 : 4;
        int ifqstepShift = cod_info.scalefac_scale == 0 ? 1 : 2;
        int[] scalefac = cod_info.scalefac;
        int sfbmax = cod_info.sfbmax;
        int[] sbg = cod_info.subblock_gain;
        int[] window = cod_info.window;
        int preflag = cod_info.preflag;
        if (preflag != 0) {
            for (int sfb = 11; sfb < sfbmax; sfb++) {
                sf[sfb] = sf[sfb] + (this.qupvt.pretab[sfb] * ifqstep);
            }
        }
        for (int sfb2 = 0; sfb2 < sfbmax; sfb2++) {
            int gain = (cod_info.global_gain - (sbg[window[sfb2]] * 8)) - ((preflag != 0 ? this.qupvt.pretab[sfb2] : 0) * ifqstep);
            if (sf[sfb2] < 0) {
                int m = gain - vbrsfmin[sfb2];
                scalefac[sfb2] = ((ifqstep - 1) - sf[sfb2]) >> ifqstepShift;
                if (scalefac[sfb2] > max_range[sfb2]) {
                    scalefac[sfb2] = max_range[sfb2];
                }
                if (scalefac[sfb2] > 0 && (scalefac[sfb2] << ifqstepShift) > m) {
                    scalefac[sfb2] = m >> ifqstepShift;
                }
            } else {
                scalefac[sfb2] = 0;
            }
        }
        for (int sfb3 = sfbmax; sfb3 < 39; sfb3++) {
            scalefac[sfb3] = 0;
        }
    }

    protected boolean checkScalefactor(GrInfo cod_info, int[] vbrsfmin) {
        int ifqstep = cod_info.scalefac_scale == 0 ? 2 : 4;
        for (int sfb = 0; sfb < cod_info.psymax; sfb++) {
            int s = ((cod_info.scalefac[sfb] + (cod_info.preflag != 0 ? this.qupvt.pretab[sfb] : 0)) * ifqstep) + (cod_info.subblock_gain[cod_info.window[sfb]] * 8);
            if (cod_info.global_gain - s < vbrsfmin[sfb]) {
                return false;
            }
        }
        return true;
    }

    private void bitcount(algo_t that) {
        boolean rc;
        if (that.gfc.mode_gr == 2) {
            rc = this.tak.scale_bitcount(that.cod_info);
        } else {
            rc = this.tak.scale_bitcount_lsf(that.gfc, that.cod_info);
        }
        if (!rc) {
        } else {
            throw new RuntimeException("INTERNAL ERROR IN VBR NEW CODE (986), please send bug report");
        }
    }

    private int quantizeAndCountBits(algo_t that) {
        quantize_x34(that);
        that.cod_info.part2_3_length = this.tak.noquant_count_bits(that.gfc, that.cod_info, null);
        return that.cod_info.part2_3_length;
    }

    private int tryGlobalStepsize(algo_t that, int[] sfwork, int[] vbrsfmin, int delta) {
        float xrpow_max = that.cod_info.xrpow_max;
        int[] sftemp = new int[39];
        int vbrmax = 0;
        for (int i = 0; i < 39; i++) {
            int gain = sfwork[i] + delta;
            if (gain < vbrsfmin[i]) {
                gain = vbrsfmin[i];
            }
            if (gain > 255) {
                gain = 255;
            }
            if (vbrmax < gain) {
                vbrmax = gain;
            }
            sftemp[i] = gain;
        }
        that.alloc.alloc(that, sftemp, vbrsfmin, vbrmax);
        bitcount(that);
        int nbits = quantizeAndCountBits(that);
        that.cod_info.xrpow_max = xrpow_max;
        return nbits;
    }

    private void searchGlobalStepsizeMax(algo_t that, int[] sfwork, int[] vbrsfmin, int target) {
        GrInfo cod_info = that.cod_info;
        int gain = cod_info.global_gain;
        int curr = gain;
        int gain_ok = Encoder.BLKSIZE;
        int l = gain;
        int r = 512;
        if (gain < 0) {
            throw new AssertionError();
        }
        while (l <= r) {
            curr = (l + r) >> 1;
            int nbits = tryGlobalStepsize(that, sfwork, vbrsfmin, curr - gain);
            if (nbits == 0 || cod_info.part2_length + nbits < target) {
                r = curr - 1;
                gain_ok = curr;
            } else {
                l = curr + 1;
                if (gain_ok == 1024) {
                    gain_ok = curr;
                }
            }
        }
        if (gain_ok != curr) {
            int curr2 = gain_ok;
            tryGlobalStepsize(that, sfwork, vbrsfmin, curr2 - gain);
        }
    }

    private int sfDepth(int[] sfwork) {
        int m = 0;
        int j = 39;
        int i = 0;
        while (j > 0) {
            int di = 255 - sfwork[i];
            if (m < di) {
                m = di;
            }
            if (sfwork[i] < 0) {
                throw new AssertionError();
            }
            if (sfwork[i] <= 255) {
                j--;
                i++;
            } else {
                throw new AssertionError();
            }
        }
        if (m < 0) {
            throw new AssertionError();
        }
        if (m > 255) {
            throw new AssertionError();
        }
        return m;
    }

    private void cutDistribution(int[] sfwork, int[] sf_out, int cut) {
        int j = 39;
        int i = 0;
        while (j > 0) {
            int x = sfwork[i];
            sf_out[i] = x < cut ? x : cut;
            j--;
            i++;
        }
    }

    private int flattenDistribution(int[] sfwork, int[] sf_out, int dm, int k, int p) {
        int sfmax = 0;
        if (dm > 0) {
            int j = 39;
            int i = 0;
            while (j > 0) {
                int di = p - sfwork[i];
                int x = sfwork[i] + ((k * di) / dm);
                if (x < 0) {
                    x = 0;
                } else if (x > 255) {
                    x = 255;
                }
                sf_out[i] = x;
                if (sfmax < x) {
                    sfmax = x;
                }
                j--;
                i++;
            }
        } else {
            int j2 = 39;
            int i2 = 0;
            while (j2 > 0) {
                int x2 = sfwork[i2];
                sf_out[i2] = x2;
                if (sfmax < x2) {
                    sfmax = x2;
                }
                j2--;
                i2++;
            }
        }
        return sfmax;
    }

    private int tryThatOne(algo_t that, int[] sftemp, int[] vbrsfmin, int vbrmax) {
        float xrpow_max = that.cod_info.xrpow_max;
        that.alloc.alloc(that, sftemp, vbrsfmin, vbrmax);
        bitcount(that);
        int nbits = quantizeAndCountBits(that);
        int nbits2 = nbits + that.cod_info.part2_length;
        that.cod_info.xrpow_max = xrpow_max;
        return nbits2;
    }

    private void outOfBitsStrategy(algo_t that, int[] sfwork, int[] vbrsfmin, int target) {
        int bu;
        int bo;
        int bu2;
        int bo2;
        int[] wrk = new int[39];
        int dm = sfDepth(sfwork);
        int p = that.cod_info.global_gain;
        int bi = dm / 2;
        int bi2 = bi;
        int bi_ok = -1;
        int bu3 = 0;
        int bo3 = dm;
        while (true) {
            int sfmax = flattenDistribution(sfwork, wrk, dm, bi2, p);
            int nbits = tryThatOne(that, wrk, vbrsfmin, sfmax);
            if (nbits <= target) {
                int bi_ok2 = bi2;
                bi_ok = bi_ok2;
                bo = bi2 - 1;
                bu = bu3;
            } else {
                int bi_ok3 = bi2 + 1;
                bu = bi_ok3;
                bo = bo3;
            }
            if (bu > bo) {
                break;
            }
            bi2 = (bu + bo) / 2;
            bo3 = bo;
            bu3 = bu;
        }
        if (bi_ok >= 0) {
            if (bi2 != bi_ok) {
                int bo4 = bi_ok;
                int sfmax2 = flattenDistribution(sfwork, wrk, dm, bo4, p);
                tryThatOne(that, wrk, vbrsfmin, sfmax2);
                return;
            }
            return;
        }
        int bi3 = (p + 255) / 2;
        int bi4 = bi3;
        int bi_ok4 = -1;
        int bu4 = p;
        int bo5 = 255;
        while (true) {
            int sfmax3 = flattenDistribution(sfwork, wrk, dm, dm, bi4);
            int nbits2 = tryThatOne(that, wrk, vbrsfmin, sfmax3);
            if (nbits2 <= target) {
                int bi_ok5 = bi4;
                bi_ok4 = bi_ok5;
                bo2 = bi4 - 1;
                bu2 = bu4;
            } else {
                int bi_ok6 = bi4 + 1;
                bu2 = bi_ok6;
                bo2 = bo5;
            }
            if (bu2 > bo2) {
                break;
            }
            bi4 = (bu2 + bo2) / 2;
            bo5 = bo2;
            bu4 = bu2;
        }
        if (bi_ok4 >= 0) {
            if (bi4 != bi_ok4) {
                int bu5 = bi_ok4;
                int sfmax4 = flattenDistribution(sfwork, wrk, dm, dm, bu5);
                tryThatOne(that, wrk, vbrsfmin, sfmax4);
                return;
            }
            return;
        }
        searchGlobalStepsizeMax(that, wrk, vbrsfmin, target);
    }

    private int reduce_bit_usage(LameInternalFlags gfc, int gr, int ch) {
        GrInfo cod_info = gfc.l3_side.tt[gr][ch];
        this.tak.best_scalefac_store(gfc, gr, ch, gfc.l3_side);
        if (gfc.use_best_huffman == 1) {
            this.tak.best_huffman_divide(gfc, cod_info);
        }
        return cod_info.part2_3_length + cod_info.part2_length;
    }

    public int VBR_encode_frame(LameInternalFlags gfc, float[][][] xr34orig, float[][][] l3_xmin, int[][] max_bits) {
        VBRQuantize vBRQuantize;
        boolean ok;
        int i = 0;
        int[][][] sfwork_ = (int[][][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2, 39);
        int[][][] vbrsfmin_ = (int[][][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2, 39);
        algo_t[][] that_ = (algo_t[][]) Array.newInstance((Class<?>) algo_t.class, 2, 2);
        int ngr = gfc.mode_gr;
        int nch = gfc.channels_out;
        int[][] max_nbits_ch = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
        int[] max_nbits_gr = new int[2];
        int max_nbits_fr = 0;
        int[][] use_nbits_ch = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
        int[] use_nbits_gr = new int[2];
        int gr = 0;
        while (gr < ngr) {
            max_nbits_gr[gr] = i;
            int ch = 0;
            while (ch < nch) {
                max_nbits_ch[gr][ch] = max_bits[gr][ch];
                use_nbits_ch[gr][ch] = i;
                max_nbits_gr[gr] = max_nbits_gr[gr] + max_bits[gr][ch];
                max_nbits_fr += max_bits[gr][ch];
                that_[gr][ch] = new algo_t();
                that_[gr][ch].gfc = gfc;
                that_[gr][ch].cod_info = gfc.l3_side.tt[gr][ch];
                that_[gr][ch].xr34orig = xr34orig[gr][ch];
                if (that_[gr][ch].cod_info.block_type == 2) {
                    that_[gr][ch].alloc = new ShortBlockConstrain(this);
                } else {
                    that_[gr][ch].alloc = new LongBlockConstrain(this);
                }
                ch++;
                i = 0;
            }
            gr++;
            i = 0;
        }
        for (int gr2 = 0; gr2 < ngr; gr2++) {
            int ch2 = 0;
            while (ch2 < nch) {
                if (max_bits[gr2][ch2] > 0) {
                    algo_t that = that_[gr2][ch2];
                    int[] sfwork = sfwork_[gr2][ch2];
                    int[] vbrsfmin = vbrsfmin_[gr2][ch2];
                    int vbrmax = block_sf(that, l3_xmin[gr2][ch2], sfwork, vbrsfmin);
                    that.alloc.alloc(that, sfwork, vbrsfmin, vbrmax);
                    bitcount(that);
                }
                ch2++;
                max_nbits_ch = max_nbits_ch;
                vbrsfmin_ = vbrsfmin_;
                sfwork_ = sfwork_;
            }
        }
        int[][][] sfwork_2 = sfwork_;
        int[][][] vbrsfmin_2 = vbrsfmin_;
        int[][] max_nbits_ch2 = max_nbits_ch;
        int use_nbits_fr = 0;
        for (int gr3 = 0; gr3 < ngr; gr3++) {
            use_nbits_gr[gr3] = 0;
            int ch3 = 0;
            while (ch3 < nch) {
                algo_t that2 = that_[gr3][ch3];
                if (max_bits[gr3][ch3] > 0) {
                    int max_nonzero_coeff = that2.cod_info.max_nonzero_coeff;
                    if (max_nonzero_coeff < 576) {
                        Arrays.fill(that2.cod_info.l3_enc, max_nonzero_coeff, Encoder.ENCDELAY, 0);
                        quantizeAndCountBits(that2);
                    } else {
                        throw new AssertionError();
                    }
                }
                use_nbits_ch[gr3][ch3] = reduce_bit_usage(gfc, gr3, ch3);
                use_nbits_gr[gr3] = use_nbits_gr[gr3] + use_nbits_ch[gr3][ch3];
                ch3++;
                that_ = that_;
            }
            int ch4 = use_nbits_gr[gr3];
            use_nbits_fr += ch4;
        }
        algo_t[][] that_2 = that_;
        int gr4 = LameInternalFlags.MAX_BITS_PER_GRANULE;
        int i2 = LameInternalFlags.MAX_BITS_PER_CHANNEL;
        if (use_nbits_fr <= max_nbits_fr) {
            boolean ok2 = true;
            for (int gr5 = 0; gr5 < ngr; gr5++) {
                if (use_nbits_gr[gr5] > 7680) {
                    ok2 = false;
                }
                for (int ch5 = 0; ch5 < nch; ch5++) {
                    if (use_nbits_ch[gr5][ch5] > 4095) {
                        ok2 = false;
                    }
                }
            }
            if (ok2) {
                return use_nbits_fr;
            }
        }
        boolean ok3 = true;
        int sum_fr = 0;
        int gr6 = 0;
        while (gr6 < ngr) {
            max_nbits_gr[gr6] = 0;
            for (int ch6 = 0; ch6 < nch; ch6++) {
                if (use_nbits_ch[gr6][ch6] > i2) {
                    max_nbits_ch2[gr6][ch6] = i2;
                } else {
                    max_nbits_ch2[gr6][ch6] = use_nbits_ch[gr6][ch6];
                }
                max_nbits_gr[gr6] = max_nbits_gr[gr6] + max_nbits_ch2[gr6][ch6];
            }
            if (max_nbits_gr[gr6] <= gr4) {
                ok = ok3;
            } else {
                float[] f = new float[2];
                float s = 0.0f;
                int ch7 = 0;
                while (ch7 < nch) {
                    if (max_nbits_ch2[gr6][ch7] > 0) {
                        f[ch7] = (float) Math.sqrt(Math.sqrt(max_nbits_ch2[gr6][ch7]));
                        s += f[ch7];
                    } else {
                        f[ch7] = 0.0f;
                    }
                    ch7++;
                    ok3 = ok3;
                }
                ok = ok3;
                for (int ch8 = 0; ch8 < nch; ch8++) {
                    if (s > 0.0f) {
                        max_nbits_ch2[gr6][ch8] = (int) ((f[ch8] * 7680.0f) / s);
                    } else {
                        max_nbits_ch2[gr6][ch8] = 0;
                    }
                }
                if (nch > 1) {
                    if (max_nbits_ch2[gr6][0] > use_nbits_ch[gr6][0] + 32) {
                        int[] iArr = max_nbits_ch2[gr6];
                        iArr[1] = iArr[1] + max_nbits_ch2[gr6][0];
                        int[] iArr2 = max_nbits_ch2[gr6];
                        iArr2[1] = iArr2[1] - (use_nbits_ch[gr6][0] + 32);
                        max_nbits_ch2[gr6][0] = use_nbits_ch[gr6][0] + 32;
                    }
                    if (max_nbits_ch2[gr6][1] > use_nbits_ch[gr6][1] + 32) {
                        int[] iArr3 = max_nbits_ch2[gr6];
                        iArr3[0] = iArr3[0] + max_nbits_ch2[gr6][1];
                        int[] iArr4 = max_nbits_ch2[gr6];
                        iArr4[0] = iArr4[0] - (use_nbits_ch[gr6][1] + 32);
                        max_nbits_ch2[gr6][1] = use_nbits_ch[gr6][1] + 32;
                    }
                    if (max_nbits_ch2[gr6][0] > 4095) {
                        max_nbits_ch2[gr6][0] = 4095;
                    }
                    if (max_nbits_ch2[gr6][1] > 4095) {
                        max_nbits_ch2[gr6][1] = 4095;
                    }
                }
                max_nbits_gr[gr6] = 0;
                for (int ch9 = 0; ch9 < nch; ch9++) {
                    max_nbits_gr[gr6] = max_nbits_gr[gr6] + max_nbits_ch2[gr6][ch9];
                }
            }
            sum_fr += max_nbits_gr[gr6];
            gr6++;
            ok3 = ok;
            gr4 = LameInternalFlags.MAX_BITS_PER_GRANULE;
            i2 = LameInternalFlags.MAX_BITS_PER_CHANNEL;
        }
        boolean ok4 = ok3;
        if (sum_fr > max_nbits_fr) {
            float[] f2 = new float[2];
            float s2 = 0.0f;
            for (int gr7 = 0; gr7 < ngr; gr7++) {
                if (max_nbits_gr[gr7] > 0) {
                    f2[gr7] = (float) Math.sqrt(max_nbits_gr[gr7]);
                    s2 += f2[gr7];
                } else {
                    f2[gr7] = 0.0f;
                }
            }
            for (int gr8 = 0; gr8 < ngr; gr8++) {
                if (s2 > 0.0f) {
                    max_nbits_gr[gr8] = (int) ((max_nbits_fr * f2[gr8]) / s2);
                } else {
                    max_nbits_gr[gr8] = 0;
                }
            }
            if (ngr > 1) {
                if (max_nbits_gr[0] > use_nbits_gr[0] + 125) {
                    max_nbits_gr[1] = max_nbits_gr[1] + max_nbits_gr[0];
                    max_nbits_gr[1] = max_nbits_gr[1] - (use_nbits_gr[0] + 125);
                    max_nbits_gr[0] = use_nbits_gr[0] + 125;
                }
                if (max_nbits_gr[1] > use_nbits_gr[1] + 125) {
                    max_nbits_gr[0] = max_nbits_gr[0] + max_nbits_gr[1];
                    max_nbits_gr[0] = max_nbits_gr[0] - (use_nbits_gr[1] + 125);
                    max_nbits_gr[1] = use_nbits_gr[1] + 125;
                }
                for (int gr9 = 0; gr9 < ngr; gr9++) {
                    if (max_nbits_gr[gr9] > 7680) {
                        max_nbits_gr[gr9] = 7680;
                    }
                }
            }
            for (int gr10 = 0; gr10 < ngr; gr10++) {
                float[] f3 = new float[2];
                float s3 = 0.0f;
                for (int ch10 = 0; ch10 < nch; ch10++) {
                    if (max_nbits_ch2[gr10][ch10] > 0) {
                        f3[ch10] = (float) Math.sqrt(max_nbits_ch2[gr10][ch10]);
                        s3 += f3[ch10];
                    } else {
                        f3[ch10] = 0.0f;
                    }
                }
                for (int ch11 = 0; ch11 < nch; ch11++) {
                    if (s3 > 0.0f) {
                        max_nbits_ch2[gr10][ch11] = (int) ((max_nbits_gr[gr10] * f3[ch11]) / s3);
                    } else {
                        max_nbits_ch2[gr10][ch11] = 0;
                    }
                }
                if (nch > 1) {
                    if (max_nbits_ch2[gr10][0] > use_nbits_ch[gr10][0] + 32) {
                        int[] iArr5 = max_nbits_ch2[gr10];
                        iArr5[1] = iArr5[1] + max_nbits_ch2[gr10][0];
                        int[] iArr6 = max_nbits_ch2[gr10];
                        iArr6[1] = iArr6[1] - (use_nbits_ch[gr10][0] + 32);
                        max_nbits_ch2[gr10][0] = use_nbits_ch[gr10][0] + 32;
                    }
                    if (max_nbits_ch2[gr10][1] > use_nbits_ch[gr10][1] + 32) {
                        int[] iArr7 = max_nbits_ch2[gr10];
                        iArr7[0] = iArr7[0] + max_nbits_ch2[gr10][1];
                        int[] iArr8 = max_nbits_ch2[gr10];
                        iArr8[0] = iArr8[0] - (use_nbits_ch[gr10][1] + 32);
                        max_nbits_ch2[gr10][1] = use_nbits_ch[gr10][1] + 32;
                    }
                    for (int ch12 = 0; ch12 < nch; ch12++) {
                        if (max_nbits_ch2[gr10][ch12] > 4095) {
                            max_nbits_ch2[gr10][ch12] = 4095;
                        }
                    }
                }
            }
        }
        int sum_fr2 = 0;
        boolean ok5 = ok4;
        for (int gr11 = 0; gr11 < ngr; gr11++) {
            int sum_gr = 0;
            for (int ch13 = 0; ch13 < nch; ch13++) {
                sum_gr += max_nbits_ch2[gr11][ch13];
                if (max_nbits_ch2[gr11][ch13] > 4095) {
                    ok5 = false;
                }
            }
            sum_fr2 += sum_gr;
            if (sum_gr > 7680) {
                ok5 = false;
            }
        }
        if (sum_fr2 > max_nbits_fr) {
            ok5 = false;
        }
        if (!ok5) {
            for (int gr12 = 0; gr12 < ngr; gr12++) {
                for (int ch14 = 0; ch14 < nch; ch14++) {
                    max_nbits_ch2[gr12][ch14] = max_bits[gr12][ch14];
                }
            }
        }
        for (int ch15 = 0; ch15 < nch; ch15++) {
            gfc.l3_side.scfsi[ch15][0] = 0;
            gfc.l3_side.scfsi[ch15][1] = 0;
            gfc.l3_side.scfsi[ch15][2] = 0;
            gfc.l3_side.scfsi[ch15][3] = 0;
        }
        for (int gr13 = 0; gr13 < ngr; gr13++) {
            for (int ch16 = 0; ch16 < nch; ch16++) {
                gfc.l3_side.tt[gr13][ch16].scalefac_compress = 0;
            }
        }
        int use_nbits_fr2 = 0;
        for (int gr14 = 0; gr14 < ngr; gr14++) {
            use_nbits_gr[gr14] = 0;
            for (int ch17 = 0; ch17 < nch; ch17++) {
                algo_t that3 = that_2[gr14][ch17];
                use_nbits_ch[gr14][ch17] = 0;
                if (max_bits[gr14][ch17] <= 0) {
                    vBRQuantize = this;
                } else {
                    int[] sfwork2 = sfwork_2[gr14][ch17];
                    int[] vbrsfmin2 = vbrsfmin_2[gr14][ch17];
                    vBRQuantize = this;
                    vBRQuantize.cutDistribution(sfwork2, sfwork2, that3.cod_info.global_gain);
                    vBRQuantize.outOfBitsStrategy(that3, sfwork2, vbrsfmin2, max_nbits_ch2[gr14][ch17]);
                }
                use_nbits_ch[gr14][ch17] = vBRQuantize.reduce_bit_usage(gfc, gr14, ch17);
                if (use_nbits_ch[gr14][ch17] > max_nbits_ch2[gr14][ch17]) {
                    throw new AssertionError();
                }
                use_nbits_gr[gr14] = use_nbits_gr[gr14] + use_nbits_ch[gr14][ch17];
            }
            int ch18 = use_nbits_gr[gr14];
            use_nbits_fr2 += ch18;
        }
        if (use_nbits_fr2 <= max_nbits_fr) {
            return use_nbits_fr2;
        }
        throw new RuntimeException(String.format("INTERNAL ERROR IN VBR NEW CODE (1313), please send bug report\nmaxbits=%d usedbits=%d\n", Integer.valueOf(max_nbits_fr), Integer.valueOf(use_nbits_fr2)));
    }

    protected static class algo_t {
        alloc_sf_f alloc;
        GrInfo cod_info;
        LameInternalFlags gfc;
        int mingain_l;
        int[] mingain_s = new int[3];
        float[] xr34orig;

        protected algo_t() {
        }
    }

    protected static class CalcNoiseCache {
        int valid;
        float value;

        protected CalcNoiseCache() {
        }
    }
}
