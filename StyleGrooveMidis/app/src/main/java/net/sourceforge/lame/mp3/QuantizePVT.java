package net.sourceforge.lame.mp3;

import net.duceng.xsynth.Synth;
import net.sourceforge.lame.mpg.Interface;

/* JADX INFO: loaded from: classes8.dex */
public class QuantizePVT {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final float DBL_EPSILON = 2.220446E-16f;
    public static final int IXMAX_VAL = 8206;
    public static final int LARGE_BITS = 100000;
    private static final int NSATHSCALE = 100;
    private static final int PRECALC_SIZE = 8208;
    private static final int Q_MAX = 257;
    public static final int Q_MAX2 = 116;
    PsyModel psy;
    Reservoir rv;
    Takehiro tak;
    public float[] pow43 = new float[PRECALC_SIZE];
    public float[] adj43 = new float[PRECALC_SIZE];
    public float[] pow20 = new float[374];
    public float[] ipow20 = new float[Q_MAX];
    public final int[][][] nr_of_sfb_block = {new int[][]{new int[]{6, 5, 5, 5}, new int[]{9, 9, 9, 9}, new int[]{6, 9, 9, 9}}, new int[][]{new int[]{6, 5, 7, 3}, new int[]{9, 9, 12, 6}, new int[]{6, 9, 12, 6}}, new int[][]{new int[]{11, 10, 0, 0}, new int[]{18, 18, 0, 0}, new int[]{15, 18, 0, 0}}, new int[][]{new int[]{7, 7, 7, 0}, new int[]{12, 12, 12, 0}, new int[]{6, 15, 12, 0}}, new int[][]{new int[]{6, 6, 6, 3}, new int[]{12, 9, 9, 6}, new int[]{6, 12, 9, 6}}, new int[][]{new int[]{8, 8, 5, 0}, new int[]{15, 12, 9, 0}, new int[]{6, 18, 9, 0}}};
    public final int[] pretab = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 3, 3, 3, 2, 0};
    public final ScaleFac[] sfBandIndex = {new ScaleFac(new int[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, Q_MAX2, 140, 168, 200, 238, 284, 336, 396, 464, 522, Encoder.ENCDELAY}, new int[]{0, 4, 8, 12, 18, 24, 32, 42, 56, 74, 100, 132, 174, 192}, new int[]{0, 0, 0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0}), new ScaleFac(new int[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, 114, 136, 162, Interface.XING_HEADER_SIZE, 232, 278, 332, 394, 464, 540, Encoder.ENCDELAY}, new int[]{0, 4, 8, 12, 18, 26, 36, 48, 62, 80, 104, 136, 180, 192}, new int[]{0, 0, 0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0}), new ScaleFac(new int[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, Q_MAX2, 140, 168, 200, 238, 284, 336, 396, 464, 522, Encoder.ENCDELAY}, new int[]{0, 4, 8, 12, 18, 26, 36, 48, 62, 80, 104, 134, 174, 192}, new int[]{0, 0, 0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0}), new ScaleFac(new int[]{0, 4, 8, 12, 16, 20, 24, 30, 36, 44, 52, 62, 74, 90, 110, 134, 162, 196, 238, 288, 342, 418, Encoder.ENCDELAY}, new int[]{0, 4, 8, 12, 16, 22, 30, 40, 52, 66, 84, 106, 136, 192}, new int[]{0, 0, 0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0}), new ScaleFac(new int[]{0, 4, 8, 12, 16, 20, 24, 30, 36, 42, 50, 60, 72, 88, 106, Synth.WAH_PROGRAM, 156, 190, 230, 276, 330, 384, Encoder.ENCDELAY}, new int[]{0, 4, 8, 12, 16, 22, 28, 38, 50, 64, 80, 100, 126, 192}, new int[]{0, 0, 0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0}), new ScaleFac(new int[]{0, 4, 8, 12, 16, 20, 24, 30, 36, 44, 54, 66, 82, 102, 126, 156, Interface.XING_HEADER_SIZE, 240, 296, 364, 448, 550, Encoder.ENCDELAY}, new int[]{0, 4, 8, 12, 16, 22, 30, 42, 58, 78, 104, 138, 180, 192}, new int[]{0, 0, 0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0}), new ScaleFac(new int[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, Q_MAX2, 140, 168, 200, 238, 284, 336, 396, 464, 522, Encoder.ENCDELAY}, new int[]{0, 4, 8, 12, 18, 26, 36, 48, 62, 80, 104, 134, 174, 192}, new int[]{0, 0, 0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0}), new ScaleFac(new int[]{0, 6, 12, 18, 24, 30, 36, 44, 54, 66, 80, 96, Q_MAX2, 140, 168, 200, 238, 284, 336, 396, 464, 522, Encoder.ENCDELAY}, new int[]{0, 4, 8, 12, 18, 26, 36, 48, 62, 80, 104, 134, 174, 192}, new int[]{0, 0, 0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0}), new ScaleFac(new int[]{0, 12, 24, 36, 48, 60, 72, 88, 108, 132, 160, 192, 232, 280, 336, 400, 476, 566, 568, 570, 572, 574, Encoder.ENCDELAY}, new int[]{0, 8, 16, 24, 36, 52, 72, 96, 124, 160, 162, 164, 166, 192}, new int[]{0, 0, 0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0})};

    public final void setModules(Takehiro tk, Reservoir rv, PsyModel psy) {
        this.tak = tk;
        this.rv = rv;
        this.psy = psy;
    }

    public final float POW20(int x) {
        if (x + Q_MAX2 < 0 || x >= Q_MAX) {
            throw new AssertionError();
        }
        return this.pow20[x + Q_MAX2];
    }

    public final float IPOW20(int x) {
        if (x < 0 || x >= Q_MAX) {
            throw new AssertionError();
        }
        return this.ipow20[x];
    }

    private float ATHmdct(LameGlobalFlags gfp, float f) {
        float ath = this.psy.ATHformula(f, gfp);
        return (float) Math.pow(10.0d, (((double) (ath - 100.0f)) / 10.0d) + ((double) gfp.ATHlower));
    }

    private void compute_ath(LameGlobalFlags gfp) {
        float f;
        float f2;
        int i;
        float[] ATH_l = gfp.internal_flags.ATH.l;
        float[] ATH_psfb21 = gfp.internal_flags.ATH.psfb21;
        float[] ATH_s = gfp.internal_flags.ATH.s;
        float[] ATH_psfb12 = gfp.internal_flags.ATH.psfb12;
        LameInternalFlags gfc = gfp.internal_flags;
        float samp_freq = gfp.getOutSampleRate();
        int sfb = 0;
        while (true) {
            f = 1152.0f;
            f2 = Float.MAX_VALUE;
            if (sfb >= 22) {
                break;
            }
            int start = gfc.scalefac_band.l[sfb];
            int end = gfc.scalefac_band.l[sfb + 1];
            ATH_l[sfb] = Float.MAX_VALUE;
            for (int i2 = start; i2 < end; i2++) {
                float freq = (i2 * samp_freq) / 1152.0f;
                float ATH_f = ATHmdct(gfp, freq);
                ATH_l[sfb] = Math.min(ATH_l[sfb], ATH_f);
            }
            sfb++;
        }
        int sfb2 = 0;
        while (true) {
            if (sfb2 >= 6) {
                break;
            }
            int start2 = gfc.scalefac_band.psfb21[sfb2];
            int end2 = gfc.scalefac_band.psfb21[sfb2 + 1];
            ATH_psfb21[sfb2] = Float.MAX_VALUE;
            int i3 = start2;
            while (i3 < end2) {
                float freq2 = (i3 * samp_freq) / f;
                float ATH_f2 = ATHmdct(gfp, freq2);
                ATH_psfb21[sfb2] = Math.min(ATH_psfb21[sfb2], ATH_f2);
                i3++;
                f = 1152.0f;
            }
            sfb2++;
            f = 1152.0f;
        }
        int sfb3 = 0;
        while (true) {
            float f3 = 384.0f;
            if (sfb3 >= 13) {
                break;
            }
            int start3 = gfc.scalefac_band.s[sfb3];
            int end3 = gfc.scalefac_band.s[sfb3 + 1];
            ATH_s[sfb3] = f2;
            int i4 = start3;
            while (i4 < end3) {
                float freq3 = (i4 * samp_freq) / f3;
                float ATH_f3 = ATHmdct(gfp, freq3);
                ATH_s[sfb3] = Math.min(ATH_s[sfb3], ATH_f3);
                i4++;
                f3 = 384.0f;
            }
            ATH_s[sfb3] = ATH_s[sfb3] * (gfc.scalefac_band.s[sfb3 + 1] - gfc.scalefac_band.s[sfb3]);
            sfb3++;
            f2 = Float.MAX_VALUE;
        }
        int sfb4 = 0;
        for (i = 6; sfb4 < i; i = 6) {
            int start4 = gfc.scalefac_band.psfb12[sfb4];
            int end4 = gfc.scalefac_band.psfb12[sfb4 + 1];
            ATH_psfb12[sfb4] = Float.MAX_VALUE;
            for (int i5 = start4; i5 < end4; i5++) {
                float freq4 = (i5 * samp_freq) / 384.0f;
                float ATH_f4 = ATHmdct(gfp, freq4);
                ATH_psfb12[sfb4] = Math.min(ATH_psfb12[sfb4], ATH_f4);
            }
            ATH_psfb12[sfb4] = ATH_psfb12[sfb4] * (gfc.scalefac_band.s[13] - gfc.scalefac_band.s[12]);
            sfb4++;
        }
        if (gfp.noATH) {
            for (int sfb5 = 0; sfb5 < 22; sfb5++) {
                ATH_l[sfb5] = 1.0E-20f;
            }
            for (int sfb6 = 0; sfb6 < 6; sfb6++) {
                ATH_psfb21[sfb6] = 1.0E-20f;
            }
            for (int sfb7 = 0; sfb7 < 13; sfb7++) {
                ATH_s[sfb7] = 1.0E-20f;
            }
            for (int sfb8 = 0; sfb8 < 6; sfb8++) {
                ATH_psfb12[sfb8] = 1.0E-20f;
            }
        }
        gfc.ATH.floor = ((float) Math.log10(ATHmdct(gfp, -1.0f))) * 10.0f;
    }

    public final void iteration_init(LameGlobalFlags gfp) {
        float f;
        float f2;
        LameInternalFlags gfc = gfp.internal_flags;
        IIISideInfo l3_side = gfc.l3_side;
        if (gfc.iteration_init_init == 0) {
            gfc.iteration_init_init = 1;
            l3_side.main_data_begin = 0;
            compute_ath(gfp);
            this.pow43[0] = 0.0f;
            for (int i = 1; i < PRECALC_SIZE; i++) {
                this.pow43[i] = (float) Math.pow(i, 1.3333333333333333d);
            }
            int i2 = 0;
            while (i2 < 8207) {
                this.adj43[i2] = (float) (((double) (i2 + 1)) - Math.pow(((double) (this.pow43[i2] + this.pow43[i2 + 1])) * 0.5d, 0.75d));
                i2++;
            }
            this.adj43[i2] = 0.5f;
            for (int i3 = 0; i3 < Q_MAX; i3++) {
                this.ipow20[i3] = (float) Math.pow(2.0d, ((double) (i3 - 210)) * (-0.1875d));
            }
            for (int i4 = 0; i4 <= 373; i4++) {
                this.pow20[i4] = (float) Math.pow(2.0d, ((double) ((i4 - 210) - 116)) * 0.25d);
            }
            this.tak.huffman_init(gfc);
            int i5 = (gfp.exp_nspsytune >> 2) & 63;
            if (i5 >= 32) {
                i5 -= 64;
            }
            float bass = (float) Math.pow(10.0d, (((double) i5) / 4.0d) / 10.0d);
            int i6 = (gfp.exp_nspsytune >> 8) & 63;
            if (i6 >= 32) {
                i6 -= 64;
            }
            float alto = (float) Math.pow(10.0d, (((double) i6) / 4.0d) / 10.0d);
            int i7 = (gfp.exp_nspsytune >> 14) & 63;
            if (i7 >= 32) {
                i7 -= 64;
            }
            float treble = (float) Math.pow(10.0d, (((double) i7) / 4.0d) / 10.0d);
            int i8 = (gfp.exp_nspsytune >> 20) & 63;
            if (i8 >= 32) {
                i8 -= 64;
            }
            float sfb21 = ((float) Math.pow(10.0d, (((double) i8) / 4.0d) / 10.0d)) * treble;
            for (int i9 = 0; i9 < 22; i9++) {
                if (i9 <= 6) {
                    f2 = bass;
                } else if (i9 <= 13) {
                    f2 = alto;
                } else if (i9 <= 20) {
                    f2 = treble;
                } else {
                    f2 = sfb21;
                }
                gfc.nsPsy.longfact[i9] = f2;
            }
            for (int i10 = 0; i10 < 13; i10++) {
                if (i10 <= 5) {
                    f = bass;
                } else if (i10 <= 10) {
                    f = alto;
                } else if (i10 <= 11) {
                    f = treble;
                } else {
                    f = sfb21;
                }
                gfc.nsPsy.shortfact[i10] = f;
            }
        }
    }

    public final int on_pe(LameGlobalFlags gfp, float[][] pe, int[] targ_bits, int mean_bits, int gr, int cbr) {
        LameInternalFlags gfc = gfp.internal_flags;
        int[] add_bits = new int[2];
        MeanBits mb = new MeanBits(0);
        int extra_bits = this.rv.ResvMaxBits(gfp, mean_bits, mb, cbr);
        int tbits = mb.bits;
        int max_bits = tbits + extra_bits;
        if (max_bits > 7680) {
            max_bits = LameInternalFlags.MAX_BITS_PER_GRANULE;
        }
        int bits = 0;
        for (int ch = 0; ch < gfc.channels_out; ch++) {
            targ_bits[ch] = Math.min(LameInternalFlags.MAX_BITS_PER_CHANNEL, tbits / gfc.channels_out);
            int bits2 = bits;
            add_bits[ch] = (int) ((((double) (targ_bits[ch] * pe[gr][ch])) / 700.0d) - ((double) targ_bits[ch]));
            if (add_bits[ch] > (mean_bits * 3) / 4) {
                add_bits[ch] = (mean_bits * 3) / 4;
            }
            if (add_bits[ch] < 0) {
                add_bits[ch] = 0;
            }
            if (add_bits[ch] + targ_bits[ch] > 4095) {
                add_bits[ch] = Math.max(0, 4095 - targ_bits[ch]);
            }
            bits = bits2 + add_bits[ch];
        }
        if (bits > extra_bits) {
            for (int ch2 = 0; ch2 < gfc.channels_out; ch2++) {
                add_bits[ch2] = (add_bits[ch2] * extra_bits) / bits;
            }
        }
        for (int ch3 = 0; ch3 < gfc.channels_out; ch3++) {
            targ_bits[ch3] = targ_bits[ch3] + add_bits[ch3];
            extra_bits -= add_bits[ch3];
        }
        int bits3 = 0;
        for (int ch4 = 0; ch4 < gfc.channels_out; ch4++) {
            bits3 += targ_bits[ch4];
        }
        int i = LameInternalFlags.MAX_BITS_PER_GRANULE;
        if (bits3 > 7680) {
            int sum = 0;
            int ch5 = 0;
            while (ch5 < gfc.channels_out) {
                targ_bits[ch5] = targ_bits[ch5] * i;
                targ_bits[ch5] = targ_bits[ch5] / bits3;
                sum += targ_bits[ch5];
                ch5++;
                i = LameInternalFlags.MAX_BITS_PER_GRANULE;
            }
            if (sum > 7680) {
                throw new AssertionError();
            }
        }
        return max_bits;
    }

    public final void reduce_side(int[] targ_bits, float ms_ener_ratio, int mean_bits, int max_bits) {
        if (max_bits <= 7680) {
            if (targ_bits[0] + targ_bits[1] > 7680) {
                throw new AssertionError();
            }
            float fac = ((0.5f - ms_ener_ratio) * 0.33f) / 0.5f;
            if (fac < 0.0f) {
                fac = 0.0f;
            }
            if (fac > 0.5d) {
                fac = 0.5f;
            }
            int move_bits = (int) (((double) fac) * 0.5d * ((double) (targ_bits[0] + targ_bits[1])));
            if (move_bits > 4095 - targ_bits[0]) {
                move_bits = 4095 - targ_bits[0];
            }
            if (move_bits < 0) {
                move_bits = 0;
            }
            if (targ_bits[1] >= 125) {
                if (targ_bits[1] - move_bits <= 125) {
                    targ_bits[0] = targ_bits[0] + (targ_bits[1] - 125);
                    targ_bits[1] = 125;
                } else {
                    if (targ_bits[0] < mean_bits) {
                        targ_bits[0] = targ_bits[0] + move_bits;
                    }
                    targ_bits[1] = targ_bits[1] - move_bits;
                }
            }
            int move_bits2 = targ_bits[0] + targ_bits[1];
            if (move_bits2 > max_bits) {
                targ_bits[0] = (targ_bits[0] * max_bits) / move_bits2;
                targ_bits[1] = (targ_bits[1] * max_bits) / move_bits2;
            }
            if (targ_bits[0] > 4095) {
                throw new AssertionError();
            }
            if (targ_bits[1] <= 4095) {
                if (targ_bits[0] + targ_bits[1] > 7680) {
                    throw new AssertionError();
                }
                return;
            }
            throw new AssertionError();
        }
        throw new AssertionError();
    }

    public final float athAdjust(float a, float x, float athFloor) {
        float u = Util.FAST_LOG10_X(x, 10.0f);
        float v = a * a;
        float w = 0.0f;
        float u2 = u - athFloor;
        if (v > 1.0E-20d) {
            w = Util.FAST_LOG10_X(v, 0.11073127f) + 1.0f;
        }
        if (w < 0.0f) {
            w = 0.0f;
        }
        return (float) Math.pow(10.0d, ((double) ((u2 * w) + ((90.30873f + athFloor) - 94.82445f))) * 0.1d);
    }

    public final int calc_xmin(LameGlobalFlags gfp, III_psy_ratio ratio, GrInfo cod_info, float[] pxmin) {
        float tmpATH;
        float xmin;
        float tmpATH2;
        int pxminPos;
        float xmin2;
        int ath_over;
        int pxminPos2;
        QuantizePVT quantizePVT = this;
        III_psy_ratio iII_psy_ratio = ratio;
        GrInfo grInfo = cod_info;
        int pxminPos3 = 0;
        LameInternalFlags gfc = gfp.internal_flags;
        int j = 0;
        int ath_over2 = 0;
        ATH ATH = gfc.ATH;
        float[] xr = grInfo.xr;
        int enable_athaa_fix = gfp.getVBR() == VbrMode.vbr_mtrh ? 1 : 0;
        float masking_lower = gfc.masking_lower;
        if (gfp.getVBR() == VbrMode.vbr_mtrh || gfp.getVBR() == VbrMode.vbr_mt) {
            masking_lower = 1.0f;
        }
        int gsfb = 0;
        while (gsfb < grInfo.psy_lmax) {
            if (gfp.getVBR() == VbrMode.vbr_rh || gfp.getVBR() == VbrMode.vbr_mtrh) {
                float xmin3 = ATH.adjust;
                xmin2 = quantizePVT.athAdjust(xmin3, ATH.l[gsfb], ATH.floor);
            } else {
                xmin2 = ATH.adjust * ATH.l[gsfb];
            }
            int width = grInfo.width[gsfb];
            float rh1 = xmin2 / width;
            float rh2 = DBL_EPSILON;
            int l = width >> 1;
            float en0 = 0.0f;
            do {
                float xa = xr[j] * xr[j];
                float en1 = en0 + xa;
                float rh3 = rh2 + (xa < rh1 ? xa : rh1);
                int j2 = j + 1;
                float xb = xr[j2] * xr[j2];
                en0 = en1 + xb;
                rh2 = rh3 + (xb < rh1 ? xb : rh1);
                j = j2 + 1;
                l--;
            } while (l > 0);
            if (en0 > xmin2) {
                ath_over2++;
            }
            if (gsfb == 21) {
                float x = gfc.nsPsy.longfact[gsfb] * xmin2;
                if (rh2 < x) {
                    rh2 = x;
                }
            }
            if (enable_athaa_fix != 0) {
                xmin2 = rh2;
            }
            if (gfp.ATHonly) {
                ath_over = ath_over2;
            } else {
                float e = iII_psy_ratio.en.l[gsfb];
                if (e > 0.0f) {
                    ath_over = ath_over2;
                    float x2 = ((iII_psy_ratio.thm.l[gsfb] * en0) * masking_lower) / e;
                    if (enable_athaa_fix != 0) {
                        x2 *= gfc.nsPsy.longfact[gsfb];
                    }
                    if (xmin2 < x2) {
                        xmin2 = x2;
                    }
                } else {
                    ath_over = ath_over2;
                }
            }
            if (enable_athaa_fix != 0) {
                pxminPos2 = pxminPos3 + 1;
                pxmin[pxminPos3] = xmin2;
            } else {
                pxminPos2 = pxminPos3 + 1;
                pxmin[pxminPos3] = gfc.nsPsy.longfact[gsfb] * xmin2;
            }
            pxminPos3 = pxminPos2;
            gsfb++;
            ath_over2 = ath_over;
            j = j;
        }
        int max_nonzero = 575;
        if (grInfo.block_type != 2) {
            int k = Encoder.ENCDELAY;
            while (true) {
                int k2 = k - 1;
                if (k == 0 || !BitStream.EQ(xr[k2], 0.0f)) {
                    break;
                }
                max_nonzero = k2;
                k = k2;
            }
        }
        grInfo.max_nonzero_coeff = max_nonzero;
        int sfb = grInfo.sfb_smin;
        while (gsfb < grInfo.psymax) {
            int pxminPos4 = pxminPos3;
            if (gfp.getVBR() == VbrMode.vbr_rh || gfp.getVBR() == VbrMode.vbr_mtrh) {
                float tmpATH3 = ATH.adjust;
                tmpATH = quantizePVT.athAdjust(tmpATH3, ATH.s[sfb], ATH.floor);
            } else {
                tmpATH = ATH.adjust * ATH.s[sfb];
            }
            int width2 = grInfo.width[gsfb];
            int b = 0;
            while (b < 3) {
                int l2 = width2 >> 1;
                float en2 = 0.0f;
                float en3 = width2;
                float rh4 = tmpATH / en3;
                float rh5 = DBL_EPSILON;
                while (true) {
                    float xa2 = xr[j] * xr[j];
                    float en4 = en2 + xa2;
                    float rh6 = rh5 + (xa2 < rh4 ? xa2 : rh4);
                    int j3 = j + 1;
                    float xb2 = xr[j3] * xr[j3];
                    en2 = en4 + xb2;
                    rh5 = rh6 + (xb2 < rh4 ? xb2 : rh4);
                    j = j3 + 1;
                    l2--;
                    if (l2 <= 0) {
                        break;
                    }
                    iII_psy_ratio = ratio;
                }
                if (en2 > tmpATH) {
                    ath_over2++;
                }
                if (sfb == 12) {
                    float x3 = gfc.nsPsy.shortfact[sfb] * tmpATH;
                    if (rh5 < x3) {
                        rh5 = x3;
                    }
                }
                if (enable_athaa_fix != 0) {
                    xmin = rh5;
                } else {
                    xmin = tmpATH;
                }
                if (gfp.ATHonly || gfp.ATHshort) {
                    tmpATH2 = tmpATH;
                } else {
                    float e2 = iII_psy_ratio.en.s[sfb][b];
                    if (e2 <= 0.0f) {
                        tmpATH2 = tmpATH;
                    } else {
                        tmpATH2 = tmpATH;
                        float x4 = ((iII_psy_ratio.thm.s[sfb][b] * en2) * masking_lower) / e2;
                        if (enable_athaa_fix != 0) {
                            x4 *= gfc.nsPsy.shortfact[sfb];
                        }
                        if (xmin < x4) {
                            xmin = x4;
                        }
                    }
                }
                if (enable_athaa_fix != 0) {
                    pxminPos = pxminPos4 + 1;
                    pxmin[pxminPos4] = xmin;
                } else {
                    pxminPos = pxminPos4 + 1;
                    pxmin[pxminPos4] = gfc.nsPsy.shortfact[sfb] * xmin;
                }
                pxminPos4 = pxminPos;
                b++;
                iII_psy_ratio = ratio;
                tmpATH = tmpATH2;
            }
            if (gfp.useTemporal.booleanValue()) {
                if (pxmin[pxminPos4 - 3] > pxmin[(pxminPos4 - 3) + 1]) {
                    int i = (pxminPos4 - 3) + 1;
                    pxmin[i] = pxmin[i] + ((pxmin[pxminPos4 - 3] - pxmin[(pxminPos4 - 3) + 1]) * gfc.decay);
                }
                if (pxmin[(pxminPos4 - 3) + 1] > pxmin[(pxminPos4 - 3) + 2]) {
                    int i2 = (pxminPos4 - 3) + 2;
                    pxmin[i2] = pxmin[i2] + ((pxmin[(pxminPos4 - 3) + 1] - pxmin[(pxminPos4 - 3) + 2]) * gfc.decay);
                }
            }
            sfb++;
            gsfb += 3;
            quantizePVT = this;
            iII_psy_ratio = ratio;
            grInfo = cod_info;
            pxminPos3 = pxminPos4;
            j = j;
        }
        return ath_over2;
    }

    private float calc_noise_core(GrInfo cod_info, StartLine startline, int l, float step) {
        float noise = 0.0f;
        int j = startline.s;
        int[] ix = cod_info.l3_enc;
        if (j <= cod_info.count1) {
            if (j <= cod_info.big_values) {
                while (true) {
                    int l2 = l - 1;
                    if (l == 0) {
                        break;
                    }
                    float temp = Math.abs(cod_info.xr[j]) - (this.pow43[ix[j]] * step);
                    int j2 = j + 1;
                    float temp2 = Math.abs(cod_info.xr[j2]) - (this.pow43[ix[j2]] * step);
                    j = j2 + 1;
                    noise = noise + (temp * temp) + (temp2 * temp2);
                    l = l2;
                }
            } else {
                float[] ix01 = {0.0f, step};
                while (true) {
                    int l3 = l - 1;
                    if (l == 0) {
                        break;
                    }
                    float temp3 = Math.abs(cod_info.xr[j]) - ix01[ix[j]];
                    int j3 = j + 1;
                    float temp4 = Math.abs(cod_info.xr[j3]) - ix01[ix[j3]];
                    j = j3 + 1;
                    noise = noise + (temp3 * temp3) + (temp4 * temp4);
                    l = l3;
                }
            }
        } else {
            while (true) {
                int l4 = l - 1;
                if (l == 0) {
                    break;
                }
                float temp5 = cod_info.xr[j];
                int j4 = j + 1;
                float noise2 = noise + (temp5 * temp5);
                float temp6 = cod_info.xr[j4];
                j = j4 + 1;
                noise = noise2 + (temp6 * temp6);
                l = l4;
            }
        }
        startline.s = j;
        return noise;
    }

    public final int calc_noise(GrInfo cod_info, float[] l3_xmin, float[] distort, CalcNoiseResult res, CalcNoiseData prev_noise) {
        int l;
        float noise;
        int distortPos;
        int distortPos2 = 0;
        int l3_xminPos = 0;
        int over = 0;
        float over_noise_db = 0.0f;
        float tot_noise_db = 0.0f;
        float max_noise = -20.0f;
        int j = 0;
        int[] scalefac = cod_info.scalefac;
        int scalefacPos = 0;
        res.over_SSD = 0;
        int sfb = 0;
        while (sfb < cod_info.psymax) {
            int scalefacPos2 = scalefacPos + 1;
            int[] scalefac2 = scalefac;
            int s = (cod_info.global_gain - ((scalefac[scalefacPos] + (cod_info.preflag != 0 ? this.pretab[sfb] : 0)) << (cod_info.scalefac_scale + 1))) - (cod_info.subblock_gain[cod_info.window[sfb]] * 8);
            if (prev_noise != null && prev_noise.step[sfb] == s) {
                float noise2 = prev_noise.noise[sfb];
                j += cod_info.width[sfb];
                distortPos = distortPos2 + 1;
                distort[distortPos2] = noise2 / l3_xmin[l3_xminPos];
                noise = prev_noise.noise_log[sfb];
                l3_xminPos++;
            } else {
                float step = POW20(s);
                int l2 = cod_info.width[sfb] >> 1;
                int i = cod_info.width[sfb] + j;
                int l3 = cod_info.max_nonzero_coeff;
                if (i <= l3) {
                    l = l2;
                } else {
                    int usefullsize = (cod_info.max_nonzero_coeff - j) + 1;
                    if (usefullsize > 0) {
                        l = usefullsize >> 1;
                    } else {
                        l = 0;
                    }
                }
                StartLine sl = new StartLine(j);
                float noise3 = calc_noise_core(cod_info, sl, l, step);
                int j2 = sl.s;
                if (prev_noise != null) {
                    prev_noise.step[sfb] = s;
                    prev_noise.noise[sfb] = noise3;
                }
                int distortPos3 = distortPos2 + 1;
                int l3_xminPos2 = l3_xminPos + 1;
                float noise4 = noise3 / l3_xmin[l3_xminPos];
                distort[distortPos2] = noise4;
                noise = Util.FAST_LOG10((float) Math.max(noise4, 1.0E-20d));
                if (prev_noise != null) {
                    prev_noise.noise_log[sfb] = noise;
                }
                distortPos = distortPos3;
                l3_xminPos = l3_xminPos2;
                j = j2;
            }
            if (prev_noise != null) {
                prev_noise.global_gain = cod_info.global_gain;
            }
            tot_noise_db += noise;
            if (noise > 0.0d) {
                int tmp = Math.max((int) (((double) (10.0f * noise)) + 0.5d), 1);
                res.over_SSD += tmp * tmp;
                over++;
                over_noise_db += noise;
            }
            max_noise = Math.max(max_noise, noise);
            sfb++;
            distortPos2 = distortPos;
            scalefacPos = scalefacPos2;
            scalefac = scalefac2;
        }
        res.over_count = over;
        res.tot_noise = tot_noise_db;
        res.over_noise = over_noise_db;
        res.max_noise = max_noise;
        return over;
    }

    private void set_pinfo(LameGlobalFlags gfp, GrInfo cod_info, III_psy_ratio ratio, int gr, int ch) {
        GrInfo grInfo;
        CalcNoiseResult noise;
        int j;
        float en0;
        float en1;
        GrInfo grInfo2 = cod_info;
        III_psy_ratio iII_psy_ratio = ratio;
        LameInternalFlags gfc = gfp.internal_flags;
        float ifqstep = grInfo2.scalefac_scale == 0 ? 0.5f : 1.0f;
        int[] scalefac = grInfo2.scalefac;
        float[] l3_xmin = new float[39];
        float[] xfsf = new float[39];
        CalcNoiseResult noise2 = new CalcNoiseResult();
        calc_xmin(gfp, iII_psy_ratio, grInfo2, l3_xmin);
        calc_noise(cod_info, l3_xmin, xfsf, noise2, null);
        int j2 = 0;
        int sfb2 = grInfo2.sfb_lmax;
        if (grInfo2.block_type != 2 && grInfo2.mixed_block_flag == 0) {
            sfb2 = 22;
        }
        int sfb = 0;
        while (sfb < sfb2) {
            int start = gfc.scalefac_band.l[sfb];
            int end = gfc.scalefac_band.l[sfb + 1];
            int bw = end - start;
            float en2 = 0.0f;
            while (j2 < end) {
                en2 += grInfo2.xr[j2] * grInfo2.xr[j2];
                j2++;
                sfb2 = sfb2;
                end = end;
            }
            int sfb3 = sfb2;
            float en3 = en2 / bw;
            int j3 = j2;
            gfc.pinfo.en[gr][ch][sfb] = 9.9999999E14f * en3;
            gfc.pinfo.xfsf[gr][ch][sfb] = ((l3_xmin[sfb] * 9.9999999E14f) * xfsf[sfb]) / bw;
            if (iII_psy_ratio.en.l[sfb] > 0.0f && !gfp.ATHonly) {
                en1 = en3 / iII_psy_ratio.en.l[sfb];
            } else {
                en1 = 0.0f;
            }
            gfc.pinfo.thr[gr][ch][sfb] = Math.max(iII_psy_ratio.thm.l[sfb] * en1, gfc.ATH.l[sfb]) * 9.9999999E14f;
            gfc.pinfo.LAMEsfb[gr][ch][sfb] = 0.0d;
            if (grInfo2.preflag != 0 && sfb >= 11) {
                gfc.pinfo.LAMEsfb[gr][ch][sfb] = (-ifqstep) * this.pretab[sfb];
            }
            if (sfb < 21) {
                if (scalefac[sfb] < 0) {
                    throw new AssertionError();
                }
                double[] dArr = gfc.pinfo.LAMEsfb[gr][ch];
                dArr[sfb] = dArr[sfb] - ((double) (scalefac[sfb] * ifqstep));
            }
            sfb++;
            sfb2 = sfb3;
            j2 = j3;
        }
        if (grInfo2.block_type != 2) {
            grInfo = grInfo2;
            noise = noise2;
        } else {
            int sfb4 = sfb;
            int sfb5 = grInfo2.sfb_smin;
            while (sfb5 < 13) {
                int start2 = gfc.scalefac_band.s[sfb5];
                int end2 = gfc.scalefac_band.s[sfb5 + 1];
                int bw2 = end2 - start2;
                int i = 0;
                while (true) {
                    j = j2;
                    if (i < 3) {
                        float en4 = 0.0f;
                        int start3 = start2;
                        int start4 = start3;
                        while (start4 < end2) {
                            en4 += grInfo2.xr[j] * grInfo2.xr[j];
                            j++;
                            start4++;
                            end2 = end2;
                            noise2 = noise2;
                        }
                        int end3 = end2;
                        CalcNoiseResult noise3 = noise2;
                        float ifqstep2 = ifqstep;
                        int[] scalefac2 = scalefac;
                        float en5 = (float) Math.max(en4 / bw2, 1.0E-20d);
                        gfc.pinfo.en_s[gr][ch][(sfb5 * 3) + i] = 9.9999999E14f * en5;
                        gfc.pinfo.xfsf_s[gr][ch][(sfb5 * 3) + i] = ((l3_xmin[sfb4] * 9.9999999E14f) * xfsf[sfb4]) / bw2;
                        if (iII_psy_ratio.en.s[sfb5][i] > 0.0f) {
                            en0 = en5 / iII_psy_ratio.en.s[sfb5][i];
                        } else {
                            en0 = 0.0f;
                        }
                        if (gfp.ATHonly || gfp.ATHshort) {
                            en0 = 0.0f;
                        }
                        gfc.pinfo.thr_s[gr][ch][(sfb5 * 3) + i] = Math.max(iII_psy_ratio.thm.s[sfb5][i] * en0, gfc.ATH.s[sfb5]) * 9.9999999E14f;
                        gfc.pinfo.LAMEsfb_s[gr][ch][(sfb5 * 3) + i] = ((double) cod_info.subblock_gain[i]) * (-2.0d);
                        if (sfb5 < 12) {
                            double[] dArr2 = gfc.pinfo.LAMEsfb_s[gr][ch];
                            int i2 = (sfb5 * 3) + i;
                            dArr2[i2] = dArr2[i2] - ((double) (scalefac2[sfb4] * ifqstep2));
                        }
                        sfb4++;
                        i++;
                        iII_psy_ratio = ratio;
                        grInfo2 = cod_info;
                        j2 = j;
                        start2 = start3;
                        end2 = end3;
                        noise2 = noise3;
                        ifqstep = ifqstep2;
                        scalefac = scalefac2;
                    } else {
                        break;
                    }
                }
                sfb5++;
                iII_psy_ratio = ratio;
                j2 = j;
            }
            grInfo = grInfo2;
            noise = noise2;
        }
        gfc.pinfo.LAMEqss[gr][ch] = grInfo.global_gain;
        gfc.pinfo.LAMEmainbits[gr][ch] = grInfo.part2_3_length + grInfo.part2_length;
        gfc.pinfo.LAMEsfbits[gr][ch] = grInfo.part2_length;
        CalcNoiseResult noise4 = noise;
        gfc.pinfo.over[gr][ch] = noise4.over_count;
        gfc.pinfo.max_noise[gr][ch] = ((double) noise4.max_noise) * 10.0d;
        gfc.pinfo.over_noise[gr][ch] = ((double) noise4.over_noise) * 10.0d;
        gfc.pinfo.tot_noise[gr][ch] = ((double) noise4.tot_noise) * 10.0d;
        gfc.pinfo.over_SSD[gr][ch] = noise4.over_SSD;
    }

    public final void set_frame_pinfo(LameGlobalFlags gfp, III_psy_ratio[][] ratio) {
        LameInternalFlags gfc = gfp.internal_flags;
        gfc.masking_lower = 1.0f;
        for (int gr = 0; gr < gfc.mode_gr; gr++) {
            for (int ch = 0; ch < gfc.channels_out; ch++) {
                GrInfo cod_info = gfc.l3_side.tt[gr][ch];
                int[] scalefac_sav = new int[39];
                System.arraycopy(cod_info.scalefac, 0, scalefac_sav, 0, scalefac_sav.length);
                if (gr == 1) {
                    for (int sfb = 0; sfb < cod_info.sfb_lmax; sfb++) {
                        if (cod_info.scalefac[sfb] < 0) {
                            cod_info.scalefac[sfb] = gfc.l3_side.tt[0][ch].scalefac[sfb];
                        }
                    }
                }
                set_pinfo(gfp, cod_info, ratio[gr][ch], gr, ch);
                System.arraycopy(scalefac_sav, 0, cod_info.scalefac, 0, scalefac_sav.length);
            }
        }
    }

    private static class StartLine {
        int s;

        public StartLine(int j) {
            this.s = j;
        }
    }
}
