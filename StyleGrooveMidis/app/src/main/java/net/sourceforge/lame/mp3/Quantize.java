package net.sourceforge.lame.mp3;

import java.util.Arrays;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes8.dex */
public class Quantize {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    BitStream bs;
    QuantizePVT qupvt;
    Reservoir rv;
    Takehiro tk;
    VBRQuantize vbr = new VBRQuantize();

    private enum BinSearchDirection {
        BINSEARCH_NONE,
        BINSEARCH_UP,
        BINSEARCH_DOWN
    }

    public final void setModules(BitStream bs, Reservoir rv, QuantizePVT qupvt, Takehiro tk) {
        this.bs = bs;
        this.rv = rv;
        this.qupvt = qupvt;
        this.tk = tk;
        this.vbr.setModules(qupvt, tk);
    }

    public final void ms_convert(IIISideInfo l3_side, int gr) {
        for (int i = 0; i < 576; i++) {
            float l = l3_side.tt[gr][0].xr[i];
            float r = l3_side.tt[gr][1].xr[i];
            l3_side.tt[gr][0].xr[i] = (l + r) * 0.70710677f;
            l3_side.tt[gr][1].xr[i] = (l - r) * 0.70710677f;
        }
    }

    private float init_xrpow_core(GrInfo cod_info, float[] xrpow, int upper, float sum) {
        float sum2 = 0.0f;
        for (int i = 0; i <= upper; i++) {
            float tmp = Math.abs(cod_info.xr[i]);
            sum2 += tmp;
            xrpow[i] = (float) Math.sqrt(((double) tmp) * Math.sqrt(tmp));
            if (xrpow[i] > cod_info.xrpow_max) {
                cod_info.xrpow_max = xrpow[i];
            }
        }
        return sum2;
    }

    public final boolean init_xrpow(LameInternalFlags gfc, GrInfo cod_info, float[] xrpow) {
        int upper = cod_info.max_nonzero_coeff;
        if (xrpow == null) {
            throw new AssertionError();
        }
        cod_info.xrpow_max = 0.0f;
        if (upper >= 0 && upper <= 575) {
            Arrays.fill(xrpow, upper, Encoder.ENCDELAY, 0.0f);
            float sum = init_xrpow_core(cod_info, xrpow, upper, 0.0f);
            if (sum <= 1.0E-20f) {
                Arrays.fill(cod_info.l3_enc, 0, Encoder.ENCDELAY, 0);
                return false;
            }
            int j = 0;
            if ((gfc.substep_shaping & 2) != 0) {
                j = 1;
            }
            for (int i = 0; i < cod_info.psymax; i++) {
                gfc.pseudohalf[i] = j;
            }
            return true;
        }
        throw new AssertionError();
    }

    private void psfb21_analogsilence(LameInternalFlags gfc, GrInfo cod_info) {
        boolean z;
        ATH ath = gfc.ATH;
        float[] xr = cod_info.xr;
        boolean z2 = false;
        if (cod_info.block_type != 2) {
            boolean stop = false;
            for (int gsfb = 5; gsfb >= 0 && !stop; gsfb--) {
                int start = gfc.scalefac_band.psfb21[gsfb];
                int end = gfc.scalefac_band.psfb21[gsfb + 1];
                float ath21 = this.qupvt.athAdjust(ath.adjust, ath.psfb21[gsfb], ath.floor);
                if (gfc.nsPsy.longfact[21] > 1.0E-12f) {
                    ath21 *= gfc.nsPsy.longfact[21];
                }
                for (int j = end - 1; j >= start; j--) {
                    if (Math.abs(xr[j]) < ath21) {
                        xr[j] = 0.0f;
                    } else {
                        stop = true;
                        break;
                    }
                }
            }
            return;
        }
        int block = 0;
        while (true) {
            int i = 3;
            if (block < 3) {
                boolean stop2 = false;
                int gsfb2 = 5;
                while (gsfb2 >= 0 && !stop2) {
                    int start2 = (gfc.scalefac_band.s[12] * i) + ((gfc.scalefac_band.s[13] - gfc.scalefac_band.s[12]) * block) + (gfc.scalefac_band.psfb12[gsfb2] - gfc.scalefac_band.psfb12[0]);
                    int end2 = (gfc.scalefac_band.psfb12[gsfb2 + 1] - gfc.scalefac_band.psfb12[gsfb2]) + start2;
                    float ath12 = this.qupvt.athAdjust(ath.adjust, ath.psfb12[gsfb2], ath.floor);
                    if (gfc.nsPsy.shortfact[12] > 1.0E-12f) {
                        ath12 *= gfc.nsPsy.shortfact[12];
                    }
                    int j2 = end2 - 1;
                    while (true) {
                        if (j2 >= start2) {
                            if (Math.abs(xr[j2]) < ath12) {
                                xr[j2] = 0.0f;
                                j2--;
                            } else {
                                z = false;
                                stop2 = true;
                                break;
                            }
                        } else {
                            z = false;
                            break;
                        }
                    }
                    gsfb2--;
                    z2 = z;
                    i = 3;
                }
                block++;
                z2 = z2;
            } else {
                return;
            }
        }
    }

    public final void init_outer_loop(LameInternalFlags gfc, GrInfo cod_info) {
        cod_info.part2_3_length = 0;
        cod_info.big_values = 0;
        cod_info.count1 = 0;
        cod_info.global_gain = 210;
        cod_info.scalefac_compress = 0;
        cod_info.table_select[0] = 0;
        cod_info.table_select[1] = 0;
        cod_info.table_select[2] = 0;
        cod_info.subblock_gain[0] = 0;
        cod_info.subblock_gain[1] = 0;
        cod_info.subblock_gain[2] = 0;
        cod_info.subblock_gain[3] = 0;
        cod_info.region0_count = 0;
        cod_info.region1_count = 0;
        cod_info.preflag = 0;
        cod_info.scalefac_scale = 0;
        cod_info.count1table_select = 0;
        cod_info.part2_length = 0;
        cod_info.sfb_lmax = 21;
        cod_info.sfb_smin = 12;
        cod_info.psy_lmax = gfc.sfb21_extra ? 22 : 21;
        cod_info.psymax = cod_info.psy_lmax;
        cod_info.sfbmax = cod_info.sfb_lmax;
        cod_info.sfbdivide = 11;
        for (int sfb = 0; sfb < 22; sfb++) {
            cod_info.width[sfb] = gfc.scalefac_band.l[sfb + 1] - gfc.scalefac_band.l[sfb];
            cod_info.window[sfb] = 3;
        }
        int sfb2 = cod_info.block_type;
        if (sfb2 == 2) {
            float[] ixwork = new float[Encoder.ENCDELAY];
            cod_info.sfb_smin = 0;
            cod_info.sfb_lmax = 0;
            if (cod_info.mixed_block_flag != 0) {
                cod_info.sfb_smin = 3;
                cod_info.sfb_lmax = (gfc.mode_gr * 2) + 4;
            }
            cod_info.psymax = cod_info.sfb_lmax + (((gfc.sfb21_extra ? 13 : 12) - cod_info.sfb_smin) * 3);
            cod_info.sfbmax = cod_info.sfb_lmax + ((12 - cod_info.sfb_smin) * 3);
            cod_info.sfbdivide = cod_info.sfbmax - 18;
            cod_info.psy_lmax = cod_info.sfb_lmax;
            int ix = gfc.scalefac_band.l[cod_info.sfb_lmax];
            System.arraycopy(cod_info.xr, 0, ixwork, 0, Encoder.ENCDELAY);
            for (int sfb3 = cod_info.sfb_smin; sfb3 < 13; sfb3++) {
                int start = gfc.scalefac_band.s[sfb3];
                int end = gfc.scalefac_band.s[sfb3 + 1];
                for (int window = 0; window < 3; window++) {
                    int l = start;
                    while (l < end) {
                        cod_info.xr[ix] = ixwork[(l * 3) + window];
                        l++;
                        ix++;
                    }
                }
            }
            int j = cod_info.sfb_lmax;
            int sfb4 = cod_info.sfb_smin;
            for (int i = 13; sfb4 < i; i = 13) {
                int[] iArr = cod_info.width;
                int i2 = gfc.scalefac_band.s[sfb4 + 1] - gfc.scalefac_band.s[sfb4];
                cod_info.width[j + 2] = i2;
                cod_info.width[j + 1] = i2;
                iArr[j] = i2;
                cod_info.window[j] = 0;
                cod_info.window[j + 1] = 1;
                cod_info.window[j + 2] = 2;
                j += 3;
                sfb4++;
            }
        }
        cod_info.count1bits = 0;
        cod_info.sfb_partition_table = this.qupvt.nr_of_sfb_block[0][0];
        cod_info.slen[0] = 0;
        cod_info.slen[1] = 0;
        cod_info.slen[2] = 0;
        cod_info.slen[3] = 0;
        cod_info.max_nonzero_coeff = 575;
        Arrays.fill(cod_info.scalefac, 0);
        psfb21_analogsilence(gfc, cod_info);
    }

    private int bin_search_StepSize(LameInternalFlags gfc, GrInfo cod_info, int desired_rate, int ch, float[] xrpow) {
        int nBits;
        int step;
        int CurrentStep = gfc.CurrentStep[ch];
        boolean flagGoneOver = false;
        int start = gfc.OldValue[ch];
        BinSearchDirection Direction = BinSearchDirection.BINSEARCH_NONE;
        cod_info.global_gain = start;
        int desired_rate2 = desired_rate - cod_info.part2_length;
        if (CurrentStep == 0) {
            throw new AssertionError();
        }
        while (true) {
            nBits = this.tk.count_bits(gfc, xrpow, cod_info, null);
            if (CurrentStep == 1 || nBits == desired_rate2) {
                break;
            }
            if (nBits > desired_rate2) {
                if (Direction == BinSearchDirection.BINSEARCH_DOWN) {
                    flagGoneOver = true;
                }
                if (flagGoneOver) {
                    CurrentStep /= 2;
                }
                Direction = BinSearchDirection.BINSEARCH_UP;
                step = CurrentStep;
            } else {
                if (Direction == BinSearchDirection.BINSEARCH_UP) {
                    flagGoneOver = true;
                }
                if (flagGoneOver) {
                    CurrentStep /= 2;
                }
                Direction = BinSearchDirection.BINSEARCH_DOWN;
                step = -CurrentStep;
            }
            cod_info.global_gain += step;
            if (cod_info.global_gain < 0) {
                cod_info.global_gain = 0;
                flagGoneOver = true;
            }
            if (cod_info.global_gain > 255) {
                cod_info.global_gain = 255;
                flagGoneOver = true;
            }
        }
        if (cod_info.global_gain < 0) {
            throw new AssertionError();
        }
        if (cod_info.global_gain >= 256) {
            throw new AssertionError();
        }
        while (nBits > desired_rate2 && cod_info.global_gain < 255) {
            cod_info.global_gain++;
            nBits = this.tk.count_bits(gfc, xrpow, cod_info, null);
        }
        gfc.CurrentStep[ch] = start - cod_info.global_gain < 4 ? 2 : 4;
        gfc.OldValue[ch] = cod_info.global_gain;
        cod_info.part2_3_length = nBits;
        return nBits;
    }

    public final void trancate_smallspectrums(LameInternalFlags gfc, GrInfo gi, float[] l3_xmin, float[] work) {
        float trancateThreshold;
        float[] distort = new float[39];
        if (((gfc.substep_shaping & 4) == 0 && gi.block_type == 2) || (gfc.substep_shaping & Synth.WAH_PROGRAM) != 0) {
            return;
        }
        this.qupvt.calc_noise(gi, l3_xmin, distort, new CalcNoiseResult(), null);
        for (int j = 0; j < 576; j++) {
            float xr = 0.0f;
            if (gi.l3_enc[j] != 0) {
                xr = Math.abs(gi.xr[j]);
            }
            work[j] = xr;
        }
        int j2 = 0;
        int sfb = 8;
        if (gi.block_type == 2) {
            sfb = 6;
        }
        do {
            int width = gi.width[sfb];
            j2 += width;
            if (distort[sfb] < 1.0d) {
                Arrays.sort(work, j2 - width, width);
                if (!BitStream.EQ(work[j2 - 1], 0.0f)) {
                    float allowedNoise = (1.0f - distort[sfb]) * l3_xmin[sfb];
                    int start = 0;
                    while (true) {
                        int nsame = 1;
                        while (start + nsame < width && !BitStream.NEQ(work[(start + j2) - width], work[((start + j2) + nsame) - width])) {
                            nsame++;
                        }
                        float noise = work[(start + j2) - width] * work[(start + j2) - width] * nsame;
                        if (allowedNoise < noise) {
                            if (start == 0) {
                                trancateThreshold = 0.0f;
                                break;
                            } else {
                                float trancateThreshold2 = work[((start + j2) - width) - 1];
                                trancateThreshold = trancateThreshold2;
                                break;
                            }
                        }
                        allowedNoise -= noise;
                        start += nsame;
                        if (start >= width) {
                            trancateThreshold = 0.0f;
                            break;
                        }
                    }
                    if (!BitStream.EQ(trancateThreshold, 0.0f)) {
                        do {
                            if (Math.abs(gi.xr[j2 - width]) <= trancateThreshold) {
                                gi.l3_enc[j2 - width] = 0;
                            }
                            width--;
                        } while (width > 0);
                    }
                }
            }
            sfb++;
        } while (sfb < gi.psymax);
        gi.part2_3_length = this.tk.noquant_count_bits(gfc, gi, null);
    }

    private boolean loop_break(GrInfo cod_info) {
        for (int sfb = 0; sfb < cod_info.sfbmax; sfb++) {
            if (cod_info.scalefac[sfb] + cod_info.subblock_gain[cod_info.window[sfb]] == 0) {
                return false;
            }
        }
        return true;
    }

    private double penalties(double noise) {
        return Util.FAST_LOG10((float) ((0.632d * noise * noise * noise) + 0.368d));
    }

    private double get_klemm_noise(float[] distort, GrInfo gi) {
        double klemm_noise = 1.0E-37d;
        for (int sfb = 0; sfb < gi.psymax; sfb++) {
            klemm_noise += penalties(distort[sfb]);
        }
        return Math.max(1.0E-20d, klemm_noise);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:95:0x0172 */
    /* JADX WARN: Code duplicated, block: B:96:0x0174 */
    private boolean quant_compare(int quant_comp, CalcNoiseResult best, CalcNoiseResult calc, GrInfo gi, float[] distort) {
        boolean better;
        switch (quant_comp) {
            case 0:
                better = calc.over_count < best.over_count || (calc.over_count == best.over_count && calc.over_noise < best.over_noise) || (calc.over_count == best.over_count && BitStream.EQ(calc.over_noise, best.over_noise) && calc.tot_noise < best.tot_noise);
                break;
            case 1:
                if (calc.max_noise < best.max_noise) {
                    better = false;
                } else {
                    better = true;
                }
                break;
            case 2:
                better = calc.tot_noise < best.tot_noise;
                break;
            case 3:
                better = calc.tot_noise < best.tot_noise && calc.max_noise < best.max_noise;
                break;
            case 4:
                better = (calc.max_noise <= 0.0d && best.max_noise > 0.2d) || (calc.max_noise <= 0.0d && best.max_noise < 0.0d && best.max_noise > ((double) calc.max_noise) - 0.2d && calc.tot_noise < best.tot_noise) || ((calc.max_noise <= 0.0d && best.max_noise > 0.0d && best.max_noise > ((double) calc.max_noise) - 0.2d && calc.tot_noise < best.tot_noise + best.over_noise) || ((calc.max_noise > 0.0d && best.max_noise > -0.05d && best.max_noise > ((double) calc.max_noise) - 0.1d && calc.tot_noise + calc.over_noise < best.tot_noise + best.over_noise) || (calc.max_noise > 0.0d && best.max_noise > -0.1d && best.max_noise > ((double) calc.max_noise) - 0.15d && (calc.tot_noise + calc.over_noise) + calc.over_noise < (best.tot_noise + best.over_noise) + best.over_noise)));
                break;
            case 5:
                better = calc.over_noise < best.over_noise || (BitStream.EQ(calc.over_noise, best.over_noise) && calc.tot_noise < best.tot_noise);
                break;
            case 6:
                better = calc.over_noise < best.over_noise || (BitStream.EQ(calc.over_noise, best.over_noise) && (calc.max_noise < best.max_noise || (BitStream.EQ(calc.max_noise, best.max_noise) && calc.tot_noise <= best.tot_noise)));
                break;
            case 7:
                better = calc.over_count < best.over_count || calc.over_noise < best.over_noise;
                break;
            case 8:
                calc.max_noise = (float) get_klemm_noise(distort, gi);
                if (calc.max_noise < best.max_noise) {
                    better = false;
                } else {
                    better = true;
                }
                break;
            default:
                if (best.over_count <= 0) {
                    better = calc.max_noise < 0.0f && (calc.max_noise * 10.0f) + calc.bits <= (best.max_noise * 10.0f) + best.bits;
                } else {
                    if (calc.over_SSD <= best.over_SSD) {
                        better = true;
                    } else {
                        better = false;
                    }
                    if (calc.over_SSD == best.over_SSD) {
                        better = calc.bits < best.bits;
                    }
                }
                break;
        }
        if (best.over_count == 0) {
            boolean better2 = better && calc.bits < best.bits;
            return better2;
        }
        return better;
    }

    private void amp_scalefac_bands(LameGlobalFlags gfp, GrInfo cod_info, float[] distort, float[] xrpow, boolean bRefine) {
        float ifqstep34;
        LameInternalFlags gfc = gfp.internal_flags;
        if (cod_info.scalefac_scale == 0) {
            ifqstep34 = 1.2968396f;
        } else {
            ifqstep34 = 1.6817929f;
        }
        float trigger = 0.0f;
        for (int sfb = 0; sfb < cod_info.sfbmax; sfb++) {
            if (trigger < distort[sfb]) {
                trigger = distort[sfb];
            }
        }
        int noise_shaping_amp = gfc.noise_shaping_amp;
        if (noise_shaping_amp == 3) {
            if (bRefine) {
                noise_shaping_amp = 2;
            } else {
                noise_shaping_amp = 1;
            }
        }
        switch (noise_shaping_amp) {
            case 1:
                trigger = trigger <= 1.0d ? (float) (((double) trigger) * 0.95d) : (float) Math.pow(trigger, 0.5d);
                break;
            case 2:
                break;
            default:
                if (trigger <= 1.0d) {
                    trigger = (float) (((double) trigger) * 0.95d);
                } else {
                    trigger = 1.0f;
                }
                break;
        }
        int j = 0;
        for (int sfb2 = 0; sfb2 < cod_info.sfbmax; sfb2++) {
            int width = cod_info.width[sfb2];
            j += width;
            if (distort[sfb2] >= trigger) {
                if ((gfc.substep_shaping & 2) != 0) {
                    gfc.pseudohalf[sfb2] = gfc.pseudohalf[sfb2] == 0 ? 1 : 0;
                    if (gfc.pseudohalf[sfb2] == 0 && gfc.noise_shaping_amp == 2) {
                        return;
                    }
                }
                int[] iArr = cod_info.scalefac;
                iArr[sfb2] = iArr[sfb2] + 1;
                for (int l = -width; l < 0; l++) {
                    int i = j + l;
                    xrpow[i] = xrpow[i] * ifqstep34;
                    if (xrpow[j + l] > cod_info.xrpow_max) {
                        cod_info.xrpow_max = xrpow[j + l];
                    }
                }
                if (gfc.noise_shaping_amp == 2) {
                    return;
                }
            }
        }
    }

    private void inc_scalefac_scale(GrInfo cod_info, float[] xrpow) {
        int j = 0;
        for (int sfb = 0; sfb < cod_info.sfbmax; sfb++) {
            int width = cod_info.width[sfb];
            int s = cod_info.scalefac[sfb];
            if (cod_info.preflag != 0) {
                s += this.qupvt.pretab[sfb];
            }
            j += width;
            if ((s & 1) != 0) {
                s++;
                for (int l = -width; l < 0; l++) {
                    int i = j + l;
                    xrpow[i] = xrpow[i] * 1.2968396f;
                    if (xrpow[j + l] > cod_info.xrpow_max) {
                        cod_info.xrpow_max = xrpow[j + l];
                    }
                }
            }
            cod_info.scalefac[sfb] = s >> 1;
        }
        cod_info.preflag = 0;
        cod_info.scalefac_scale = 1;
    }

    private boolean inc_subblock_gain(LameInternalFlags gfc, GrInfo cod_info, float[] xrpow) {
        int[] scalefac = cod_info.scalefac;
        int sfb = 0;
        while (true) {
            int i = 16;
            if (sfb < cod_info.sfb_lmax) {
                if (scalefac[sfb] >= 16) {
                    return true;
                }
                sfb++;
            } else {
                int window = 0;
                while (window < 3) {
                    int s1 = 0;
                    int s2 = 0;
                    int sfb2 = cod_info.sfb_lmax + window;
                    while (sfb2 < sfb) {
                        if (s1 < scalefac[sfb2]) {
                            s1 = scalefac[sfb2];
                        }
                        sfb2 += 3;
                    }
                    while (sfb2 < cod_info.sfbmax) {
                        if (s2 < scalefac[sfb2]) {
                            s2 = scalefac[sfb2];
                        }
                        sfb2 += 3;
                    }
                    if (s1 >= i || s2 >= 8) {
                        if (cod_info.subblock_gain[window] >= 7) {
                            return true;
                        }
                        int[] iArr = cod_info.subblock_gain;
                        iArr[window] = iArr[window] + 1;
                        int j = gfc.scalefac_band.l[cod_info.sfb_lmax];
                        int sfb3 = cod_info.sfb_lmax + window;
                        while (sfb3 < sfb) {
                            int width = cod_info.width[sfb3];
                            int s = scalefac[sfb3];
                            if (s < 0) {
                                throw new AssertionError();
                            }
                            int s3 = s - (4 >> cod_info.scalefac_scale);
                            if (s3 >= 0) {
                                scalefac[sfb3] = s3;
                                j += width * 3;
                            } else {
                                scalefac[sfb3] = 0;
                                int gain = (s3 << (cod_info.scalefac_scale + 1)) + 210;
                                float amp = this.qupvt.IPOW20(gain);
                                int j2 = j + ((window + 1) * width);
                                for (int l = -width; l < 0; l++) {
                                    int i2 = j2 + l;
                                    xrpow[i2] = xrpow[i2] * amp;
                                    if (xrpow[j2 + l] > cod_info.xrpow_max) {
                                        cod_info.xrpow_max = xrpow[j2 + l];
                                    }
                                }
                                j = j2 + (((3 - window) - 1) * width);
                            }
                            sfb3 += 3;
                        }
                        float amp2 = this.qupvt.IPOW20(202);
                        int j3 = j + (cod_info.width[sfb3] * (window + 1));
                        for (int l2 = -cod_info.width[sfb3]; l2 < 0; l2++) {
                            int i3 = j3 + l2;
                            xrpow[i3] = xrpow[i3] * amp2;
                            if (xrpow[j3 + l2] > cod_info.xrpow_max) {
                                cod_info.xrpow_max = xrpow[j3 + l2];
                            }
                        }
                    }
                    window++;
                    i = 16;
                }
                return false;
            }
        }
    }

    private boolean balance_noise(LameGlobalFlags gfp, GrInfo cod_info, float[] distort, float[] xrpow, boolean bRefine) {
        boolean status;
        boolean z;
        LameInternalFlags gfc = gfp.internal_flags;
        amp_scalefac_bands(gfp, cod_info, distort, xrpow, bRefine);
        boolean status2 = loop_break(cod_info);
        if (status2) {
            return false;
        }
        if (gfc.mode_gr == 2) {
            status = this.tk.scale_bitcount(cod_info);
        } else {
            status = this.tk.scale_bitcount_lsf(gfc, cod_info);
        }
        if (!status) {
            return true;
        }
        if (gfc.noise_shaping > 1) {
            Arrays.fill(gfc.pseudohalf, 0);
            if (cod_info.scalefac_scale == 0) {
                inc_scalefac_scale(cod_info, xrpow);
                status = false;
            } else if (cod_info.block_type == 2 && gfc.subblock_gain > 0) {
                if (!inc_subblock_gain(gfc, cod_info, xrpow) && !loop_break(cod_info)) {
                    z = false;
                } else {
                    z = true;
                }
                status = z;
            }
        }
        if (!status) {
            if (gfc.mode_gr == 2) {
                status = this.tk.scale_bitcount(cod_info);
            } else {
                status = this.tk.scale_bitcount_lsf(gfc, cod_info);
            }
        }
        if (status) {
            return false;
        }
        return true;
    }

    public final int outer_loop(LameGlobalFlags gfp, GrInfo cod_info, float[] l3_xmin, float[] xrpow, int ch, int targ_bits) {
        int search_limit;
        CalcNoiseResult noise_info;
        char c;
        int best_part2_3_length;
        Quantize quantize;
        CalcNoiseData prev_noise;
        int maxggain;
        int better;
        int i;
        Quantize quantize2 = this;
        LameGlobalFlags lameGlobalFlags = gfp;
        LameInternalFlags gfc = lameGlobalFlags.internal_flags;
        GrInfo cod_info_w = new GrInfo();
        int i2 = Encoder.ENCDELAY;
        float[] save_xrpow = new float[Encoder.ENCDELAY];
        float[] distort = new float[39];
        CalcNoiseResult best_noise_info = new CalcNoiseResult();
        int best_part2_3_length2 = 9999999;
        boolean bEndOfSearch = false;
        boolean bRefine = false;
        int best_ggain_pass1 = 0;
        CalcNoiseData prev_noise2 = new CalcNoiseData();
        prev_noise = prev_noise2;
        best_part2_3_length = best_part2_3_length2;
        quantize = quantize2;
        bin_search_StepSize(gfc, cod_info, targ_bits, ch, xrpow);
        if (gfc.noise_shaping == 0) {
            return 100;
        }
        quantize2.qupvt.calc_noise(cod_info, l3_xmin, distort, best_noise_info, prev_noise2);
        best_noise_info.bits = cod_info.part2_3_length;
        cod_info_w.assign(cod_info);
        int better2 = 0;
        System.arraycopy(xrpow, 0, save_xrpow, 0, Encoder.ENCDELAY);
        while (!bEndOfSearch) {
            int age = better2;
            int age2 = best_part2_3_length2;
            while (true) {
                CalcNoiseResult noise_info2 = new CalcNoiseResult();
                if ((gfc.substep_shaping & 2) != 0) {
                    search_limit = 20;
                } else {
                    search_limit = 3;
                }
                if (!gfc.sfb21_extra) {
                    noise_info = noise_info2;
                    c = 2;
                } else {
                    noise_info = noise_info2;
                    if (distort[cod_info_w.sfbmax] > 1.0d) {
                        prev_noise = prev_noise2;
                        Quantize quantize3 = quantize2;
                        best_part2_3_length = age2;
                        quantize = quantize3;
                    } else {
                        c = 2;
                        if (cod_info_w.block_type == 2) {
                            if (distort[cod_info_w.sfbmax + 1] > 1.0d) {
                                best_part2_3_length = age2;
                                prev_noise = prev_noise2;
                                quantize = this;
                            } else if (distort[cod_info_w.sfbmax + 2] > 1.0d) {
                                best_part2_3_length = age2;
                                prev_noise = prev_noise2;
                                quantize = this;
                            }
                        }
                    }
                    prev_noise2 = prev_noise;
                    best_part2_3_length2 = best_part2_3_length;
                    distort = distort;
                    i2 = i2;
                    cod_info_w = cod_info_w;
                    better2 = age;
                    quantize2 = quantize;
                    best_noise_info = best_noise_info;
                    save_xrpow = save_xrpow;
                    i = 3;
                    lameGlobalFlags = gfp;
                    break;
                }
                int search_limit2 = search_limit;
                CalcNoiseResult noise_info3 = noise_info;
                best_part2_3_length = age2;
                if (!balance_noise(gfp, cod_info_w, distort, xrpow, bRefine)) {
                    quantize = this;
                    prev_noise = prev_noise2;
                } else {
                    if (cod_info_w.scalefac_scale == 0) {
                        maxggain = 255;
                    } else {
                        maxggain = 254;
                    }
                    int huff_bits = targ_bits - cod_info_w.part2_length;
                    if (huff_bits <= 0) {
                        quantize = this;
                        prev_noise = prev_noise2;
                    } else {
                        while (true) {
                            quantize = this;
                            prev_noise = prev_noise2;
                            int iCount_bits = quantize.tk.count_bits(gfc, xrpow, cod_info_w, prev_noise);
                            cod_info_w.part2_3_length = iCount_bits;
                            if (iCount_bits <= huff_bits || cod_info_w.global_gain > maxggain) {
                                break;
                            }
                            cod_info_w.global_gain++;
                            prev_noise2 = prev_noise;
                        }
                        if (cod_info_w.global_gain <= maxggain) {
                            if (best_noise_info.over_count == 0) {
                                while (true) {
                                    int iCount_bits2 = quantize.tk.count_bits(gfc, xrpow, cod_info_w, prev_noise);
                                    cod_info_w.part2_3_length = iCount_bits2;
                                    if (iCount_bits2 <= best_part2_3_length || cod_info_w.global_gain > maxggain) {
                                        break;
                                    }
                                    cod_info_w.global_gain++;
                                }
                                if (cod_info_w.global_gain > maxggain) {
                                }
                            }
                            CalcNoiseResult best_noise_info2 = best_noise_info;
                            distort = distort;
                            float[] save_xrpow2 = save_xrpow;
                            cod_info_w = cod_info_w;
                            quantize.qupvt.calc_noise(cod_info_w, l3_xmin, distort, noise_info3, prev_noise);
                            noise_info3.bits = cod_info_w.part2_3_length;
                            if (cod_info.block_type != 2) {
                                lameGlobalFlags = gfp;
                                better = lameGlobalFlags.quant_comp;
                            } else {
                                lameGlobalFlags = gfp;
                                better = lameGlobalFlags.quant_comp_short;
                            }
                            save_xrpow = save_xrpow2;
                            best_noise_info = best_noise_info2;
                            prev_noise2 = prev_noise;
                            best_part2_3_length2 = best_part2_3_length;
                            quantize2 = quantize;
                            int better3 = quant_compare(better, best_noise_info, noise_info3, cod_info_w, distort) ? 1 : 0;
                            if (better3 != 0) {
                                int best_part2_3_length3 = cod_info.part2_3_length;
                                cod_info.assign(cod_info_w);
                                i2 = Encoder.ENCDELAY;
                                System.arraycopy(xrpow, 0, save_xrpow, 0, Encoder.ENCDELAY);
                                best_noise_info = noise_info3;
                                age = 0;
                                i = 3;
                                age2 = best_part2_3_length3;
                            } else {
                                i2 = Encoder.ENCDELAY;
                                if (gfc.full_outer_loop == 0) {
                                    int age3 = age + 1;
                                    if (age3 > search_limit2 && best_noise_info.over_count == 0) {
                                        i = 3;
                                    } else {
                                        i = 3;
                                        if ((gfc.noise_shaping_amp != 3 || !bRefine || age3 <= 30) && (gfc.noise_shaping_amp != 3 || !bRefine || cod_info_w.global_gain - best_ggain_pass1 <= 15)) {
                                            age = age3;
                                            age2 = best_part2_3_length2;
                                        }
                                    }
                                    better2 = age3;
                                    break;
                                }
                                i = 3;
                                age2 = best_part2_3_length2;
                            }
                            if (cod_info_w.global_gain + cod_info_w.scalefac_scale >= 255) {
                                best_part2_3_length2 = age2;
                                better2 = age;
                                break;
                            }
                            best_noise_info = best_noise_info;
                            distort = distort;
                            prev_noise2 = prev_noise2;
                            cod_info_w = cod_info_w;
                            save_xrpow = save_xrpow;
                            i2 = i2;
                        }
                    }
                }
                prev_noise2 = prev_noise;
                best_part2_3_length2 = best_part2_3_length;
                distort = distort;
                i2 = i2;
                cod_info_w = cod_info_w;
                better2 = age;
                quantize2 = quantize;
                best_noise_info = best_noise_info;
                save_xrpow = save_xrpow;
                i = 3;
                lameGlobalFlags = gfp;
                break;
            }
            if (gfc.noise_shaping_amp == i) {
                if (!bRefine) {
                    cod_info_w.assign(cod_info);
                    System.arraycopy(save_xrpow, 0, xrpow, 0, i2);
                    better2 = 0;
                    int best_ggain_pass2 = cod_info_w.global_gain;
                    bRefine = true;
                    best_ggain_pass1 = best_ggain_pass2;
                } else {
                    bEndOfSearch = true;
                }
            } else {
                bEndOfSearch = true;
            }
        }
        int i3 = i2;
        float[] save_xrpow3 = save_xrpow;
        if (cod_info.global_gain + cod_info.scalefac_scale > 255) {
            throw new AssertionError();
        }
        if (gfp.getVBR() == VbrMode.vbr_rh || gfp.getVBR() == VbrMode.vbr_mtrh) {
            System.arraycopy(save_xrpow3, 0, xrpow, 0, i3);
        } else if ((gfc.substep_shaping & 1) != 0) {
            quantize2.trancate_smallspectrums(gfc, cod_info, l3_xmin, xrpow);
        }
        return best_noise_info.over_count;
    }

    public final void iteration_finish_one(LameInternalFlags gfc, int gr, int ch) {
        IIISideInfo l3_side = gfc.l3_side;
        GrInfo cod_info = l3_side.tt[gr][ch];
        this.tk.best_scalefac_store(gfc, gr, ch, l3_side);
        if (gfc.use_best_huffman == 1) {
            this.tk.best_huffman_divide(gfc, cod_info);
        }
        this.rv.ResvAdjust(gfc, cod_info);
    }

    public final void VBR_encode_granule(LameGlobalFlags lameGlobalFlags, GrInfo grInfo, float[] fArr, float[] fArr2, int i, int i2, int i3) {
        int i4;
        int i5;
        LameInternalFlags lameInternalFlags = lameGlobalFlags.internal_flags;
        GrInfo grInfo2 = new GrInfo();
        float[] fArr3 = new float[Encoder.ENCDELAY];
        int i6 = i3 + 1;
        int i7 = (i3 + i2) / 2;
        boolean z = lameInternalFlags.sfb21_extra;
        if (i3 > 4095) {
            throw new AssertionError();
        }
        boolean z2 = false;
        Arrays.fill(grInfo2.l3_enc, 0);
        int i8 = i2;
        int i9 = i3;
        int i10 = 0;
        int i11 = i7;
        while (i11 >= i8) {
            if (i11 > i9) {
                throw new AssertionError();
            }
            if (i8 > i9) {
                throw new AssertionError();
            }
            if (i11 > i3 - 42) {
                lameInternalFlags.sfb21_extra = z2;
            } else {
                lameInternalFlags.sfb21_extra = z;
            }
            int i12 = i11;
            int i13 = i9;
            int i14 = i8;
            boolean z3 = z2;
            boolean z4 = z;
            if (outer_loop(lameGlobalFlags, grInfo, fArr, fArr2, i, i12) <= 0) {
                i5 = 1;
                int i15 = grInfo.part2_3_length;
                grInfo2.assign(grInfo);
                System.arraycopy(fArr2, z3 ? 1 : 0, fArr3, z3 ? 1 : 0, Encoder.ENCDELAY);
                i9 = i15 - 32;
                i4 = i9 - i14;
                i11 = (i9 + i14) / 2;
            } else {
                int i16 = i12 + 32;
                i4 = i13 - i16;
                int i17 = (i13 + i16) / 2;
                if (i10 == 0) {
                    i14 = i16;
                    i11 = i17;
                    i5 = i10;
                    i9 = i13;
                } else {
                    i5 = 2;
                    grInfo.assign(grInfo2);
                    System.arraycopy(fArr3, z3 ? 1 : 0, fArr2, z3 ? 1 : 0, Encoder.ENCDELAY);
                    i14 = i16;
                    i11 = i17;
                    i9 = i13;
                }
            }
            if (i4 <= 12) {
                lameInternalFlags.sfb21_extra = z4;
                if (i5 == 2) {
                    System.arraycopy(grInfo2.l3_enc, z3 ? 1 : 0, grInfo.l3_enc, z3 ? 1 : 0, Encoder.ENCDELAY);
                }
                if (grInfo.part2_3_length > i3) {
                    throw new AssertionError();
                }
                return;
            }
            i10 = i5;
            i8 = i14;
            z = z4;
            z2 = z3;
        }
        throw new AssertionError();
    }

    public final void get_framebits(LameGlobalFlags gfp, int[] frameBits) {
        LameInternalFlags gfc = gfp.internal_flags;
        gfc.bitrate_index = gfc.VBR_min_bitrate;
        this.bs.getframebits(gfp);
        gfc.bitrate_index = 1;
        int bitsPerFrame = this.bs.getframebits(gfp);
        for (int i = 1; i <= gfc.VBR_max_bitrate; i++) {
            gfc.bitrate_index = i;
            MeanBits mb = new MeanBits(bitsPerFrame);
            frameBits[i] = this.rv.ResvFrameBegin(gfp, mb);
            bitsPerFrame = mb.bits;
        }
    }

    public final int VBR_old_prepare(LameGlobalFlags gfp, float[][] pe, float[] ms_ener_ratio, III_psy_ratio[][] ratio, float[][][] l3_xmin, int[] frameBits, int[][] min_bits, int[][] max_bits, int[][] bands) {
        float masking_lower_db;
        Quantize quantize = this;
        LameInternalFlags gfc = gfp.internal_flags;
        gfc.bitrate_index = gfc.VBR_max_bitrate;
        int avg = quantize.rv.ResvFrameBegin(gfp, new MeanBits(0)) / gfc.mode_gr;
        quantize.get_framebits(gfp, frameBits);
        int analog_silence = 1;
        int bits = 0;
        int gr = 0;
        while (gr < gfc.mode_gr) {
            int mxb = quantize.qupvt.on_pe(gfp, pe, max_bits[gr], avg, gr, 0);
            int i = 2;
            if (gfc.mode_ext == 2) {
                quantize.ms_convert(gfc.l3_side, gr);
                quantize.qupvt.reduce_side(max_bits[gr], ms_ener_ratio[gr], avg, mxb);
            }
            int ch = 0;
            while (ch < gfc.channels_out) {
                GrInfo cod_info = gfc.l3_side.tt[gr][ch];
                if (cod_info.block_type != i) {
                    float adjust = (1.28f / (((float) Math.exp(3.5d - (((double) pe[gr][ch]) / 300.0d))) + 1.0f)) - 0.05f;
                    masking_lower_db = gfc.PSY.mask_adjust - adjust;
                } else {
                    float adjust2 = (2.56f / (((float) Math.exp(3.5d - (((double) pe[gr][ch]) / 300.0d))) + 1.0f)) - 0.14f;
                    masking_lower_db = gfc.PSY.mask_adjust_short - adjust2;
                }
                gfc.masking_lower = (float) Math.pow(10.0d, ((double) masking_lower_db) * 0.1d);
                quantize.init_outer_loop(gfc, cod_info);
                bands[gr][ch] = quantize.qupvt.calc_xmin(gfp, ratio[gr][ch], cod_info, l3_xmin[gr][ch]);
                if (bands[gr][ch] != 0) {
                    analog_silence = 0;
                }
                min_bits[gr][ch] = 126;
                bits += max_bits[gr][ch];
                ch++;
                i = 2;
                quantize = this;
            }
            gr++;
            quantize = this;
        }
        for (int gr2 = 0; gr2 < gfc.mode_gr; gr2++) {
            for (int ch2 = 0; ch2 < gfc.channels_out; ch2++) {
                if (bits > frameBits[gfc.VBR_max_bitrate]) {
                    int[] iArr = max_bits[gr2];
                    iArr[ch2] = iArr[ch2] * frameBits[gfc.VBR_max_bitrate];
                    int[] iArr2 = max_bits[gr2];
                    iArr2[ch2] = iArr2[ch2] / bits;
                }
                if (min_bits[gr2][ch2] > max_bits[gr2][ch2]) {
                    min_bits[gr2][ch2] = max_bits[gr2][ch2];
                }
            }
        }
        return analog_silence;
    }

    public final void bitpressure_strategy(LameInternalFlags gfc, float[][][] l3_xmin, int[][] min_bits, int[][] max_bits) {
        double d;
        double d2;
        for (int gr = 0; gr < gfc.mode_gr; gr++) {
            for (int ch = 0; ch < gfc.channels_out; ch++) {
                GrInfo gi = gfc.l3_side.tt[gr][ch];
                float[] pxmin = l3_xmin[gr][ch];
                int pxminPos = 0;
                int sfb = 0;
                while (true) {
                    d = 0.029d;
                    d2 = 1.0d;
                    if (sfb >= gi.psy_lmax) {
                        break;
                    }
                    pxmin[pxminPos] = (float) (((double) pxmin[pxminPos]) * (((((((double) sfb) * 0.029d) * ((double) sfb)) / 22.0d) / 22.0d) + 1.0d));
                    sfb++;
                    pxminPos++;
                }
                int sfb2 = gi.block_type;
                if (sfb2 == 2) {
                    int sfb3 = gi.sfb_smin;
                    while (sfb3 < 13) {
                        int pxminPos2 = pxminPos + 1;
                        pxmin[pxminPos] = (float) (((double) pxmin[pxminPos]) * (((((((double) sfb3) * d) * ((double) sfb3)) / 13.0d) / 13.0d) + d2));
                        int pxminPos3 = pxminPos2 + 1;
                        pxmin[pxminPos2] = (float) (((double) pxmin[pxminPos2]) * (((((((double) sfb3) * 0.029d) * ((double) sfb3)) / 13.0d) / 13.0d) + 1.0d));
                        pxmin[pxminPos3] = (float) (((double) pxmin[pxminPos3]) * (((((((double) sfb3) * 0.029d) * ((double) sfb3)) / 13.0d) / 13.0d) + 1.0d));
                        sfb3++;
                        pxminPos = pxminPos3 + 1;
                        d2 = 1.0d;
                        d = 0.029d;
                    }
                }
                max_bits[gr][ch] = (int) Math.max(min_bits[gr][ch], ((double) max_bits[gr][ch]) * 0.9d);
            }
        }
    }

    public final int VBR_new_prepare(LameGlobalFlags gfp, float[][] pe, III_psy_ratio[][] ratio, float[][][] l3_xmin, int[] frameBits, int[][] max_bits) {
        int avg;
        int maximum_framebits;
        LameInternalFlags gfc = gfp.internal_flags;
        if (!gfp.free_format) {
            gfc.bitrate_index = gfc.VBR_max_bitrate;
            MeanBits mb = new MeanBits(0);
            this.rv.ResvFrameBegin(gfp, mb);
            int avg2 = mb.bits;
            get_framebits(gfp, frameBits);
            avg = avg2;
            maximum_framebits = frameBits[gfc.VBR_max_bitrate];
        } else {
            gfc.bitrate_index = 0;
            MeanBits mb2 = new MeanBits(0);
            int maximum_framebits2 = this.rv.ResvFrameBegin(gfp, mb2);
            int avg3 = mb2.bits;
            frameBits[0] = maximum_framebits2;
            avg = avg3;
            maximum_framebits = maximum_framebits2;
        }
        int analog_silence = 1;
        int bits = 0;
        for (int gr = 0; gr < analog_silence; gr++) {
            this.qupvt.on_pe(gfp, pe, max_bits[gr], avg, gr, 0);
            if (gfc.mode_ext == 2) {
                ms_convert(gfc.l3_side, gr);
            }
            for (int ch = 0; ch < gfc.channels_out; ch++) {
                GrInfo cod_info = gfc.l3_side.tt[gr][ch];
                gfc.masking_lower = (float) Math.pow(10.0d, ((double) gfc.PSY.mask_adjust) * 0.1d);
                init_outer_loop(gfc, cod_info);
                if (this.qupvt.calc_xmin(gfp, ratio[gr][ch], cod_info, l3_xmin[gr][ch]) != 0) {
                    analog_silence = 0;
                }
                bits += max_bits[gr][ch];
            }
        }
        for (int gr2 = 0; gr2 < gfc.mode_gr; gr2++) {
            for (int ch2 = 0; ch2 < gfc.channels_out; ch2++) {
                if (bits > maximum_framebits) {
                    int[] iArr = max_bits[gr2];
                    iArr[ch2] = iArr[ch2] * maximum_framebits;
                    int[] iArr2 = max_bits[gr2];
                    iArr2[ch2] = iArr2[ch2] / bits;
                }
            }
        }
        return analog_silence;
    }

    public final void calc_target_bits(LameGlobalFlags gfp, float[][] pe, float[] ms_ener_ratio, int[][] targ_bits, int[] analog_silence_bits, int[] max_frame_bits) {
        LameInternalFlags gfc = gfp.internal_flags;
        IIISideInfo l3_side = gfc.l3_side;
        gfc.bitrate_index = gfc.VBR_max_bitrate;
        MeanBits mb = new MeanBits(0);
        max_frame_bits[0] = this.rv.ResvFrameBegin(gfp, mb);
        int mean_bits = mb.bits;
        gfc.bitrate_index = 1;
        int mean_bits2 = this.bs.getframebits(gfp) - (gfc.sideinfo_len * 8);
        int mean_bits3 = gfc.mode_gr;
        analog_silence_bits[0] = mean_bits2 / (mean_bits3 * gfc.channels_out);
        int mean_bits4 = gfp.VBR_mean_bitrate_kbps * gfp.getFrameSize() * Lame.R3MIX;
        int mean_bits5 = gfc.substep_shaping;
        if ((1 & mean_bits5) != 0) {
            mean_bits4 = (int) (((double) mean_bits4) * 1.09d);
        }
        int mean_bits6 = ((mean_bits4 / gfp.getOutSampleRate()) - (gfc.sideinfo_len * 8)) / (gfc.mode_gr * gfc.channels_out);
        float res_factor = (((11.0f - gfp.compression_ratio) * 0.07f) / 5.5f) + 0.93f;
        if (res_factor < 0.9d) {
            res_factor = 0.9f;
        }
        if (res_factor > 1.0d) {
            res_factor = 1.0f;
        }
        for (int gr = 0; gr < gfc.mode_gr; gr++) {
            int sum = 0;
            for (int ch = 0; ch < gfc.channels_out; ch++) {
                targ_bits[gr][ch] = (int) (mean_bits6 * res_factor);
                if (pe[gr][ch] > 700.0f) {
                    int add_bits = (int) (((double) (pe[gr][ch] - 700.0f)) / 1.4d);
                    GrInfo cod_info = l3_side.tt[gr][ch];
                    targ_bits[gr][ch] = (int) (mean_bits6 * res_factor);
                    if (cod_info.block_type == 2 && add_bits < mean_bits6 / 2) {
                        add_bits = mean_bits6 / 2;
                    }
                    if (add_bits > (mean_bits6 * 3) / 2) {
                        add_bits = (mean_bits6 * 3) / 2;
                    } else if (add_bits < 0) {
                        add_bits = 0;
                    }
                    int[] iArr = targ_bits[gr];
                    iArr[ch] = iArr[ch] + add_bits;
                }
                if (targ_bits[gr][ch] > 4095) {
                    targ_bits[gr][ch] = 4095;
                }
                sum += targ_bits[gr][ch];
            }
            if (sum > 7680) {
                for (int ch2 = 0; ch2 < gfc.channels_out; ch2++) {
                    int[] iArr2 = targ_bits[gr];
                    iArr2[ch2] = iArr2[ch2] * LameInternalFlags.MAX_BITS_PER_GRANULE;
                    int[] iArr3 = targ_bits[gr];
                    iArr3[ch2] = iArr3[ch2] / sum;
                }
            }
        }
        if (gfc.mode_ext == 2) {
            for (int gr2 = 0; gr2 < gfc.mode_gr; gr2++) {
                this.qupvt.reduce_side(targ_bits[gr2], ms_ener_ratio[gr2], gfc.channels_out * mean_bits6, LameInternalFlags.MAX_BITS_PER_GRANULE);
            }
        }
        int totbits = 0;
        for (int gr3 = 0; gr3 < gfc.mode_gr; gr3++) {
            for (int ch3 = 0; ch3 < gfc.channels_out; ch3++) {
                if (targ_bits[gr3][ch3] > 4095) {
                    targ_bits[gr3][ch3] = 4095;
                }
                totbits += targ_bits[gr3][ch3];
            }
        }
        if (totbits > max_frame_bits[0]) {
            for (int gr4 = 0; gr4 < gfc.mode_gr; gr4++) {
                for (int ch4 = 0; ch4 < gfc.channels_out; ch4++) {
                    int[] iArr4 = targ_bits[gr4];
                    iArr4[ch4] = iArr4[ch4] * max_frame_bits[0];
                    int[] iArr5 = targ_bits[gr4];
                    iArr5[ch4] = iArr5[ch4] / totbits;
                }
            }
        }
    }
}
