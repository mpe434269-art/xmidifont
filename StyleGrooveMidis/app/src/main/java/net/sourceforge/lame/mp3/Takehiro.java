package net.sourceforge.lame.mp3;

import java.util.Arrays;
import net.duceng.xmidi.widgets.MusicScore;

/* JADX INFO: loaded from: classes8.dex */
public class Takehiro {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    QuantizePVT qupvt;
    private int[][] subdv_table = {new int[]{0, 0}, new int[]{0, 0}, new int[]{0, 0}, new int[]{0, 0}, new int[]{0, 0}, new int[]{0, 1}, new int[]{1, 1}, new int[]{1, 1}, new int[]{1, 2}, new int[]{2, 2}, new int[]{2, 3}, new int[]{2, 3}, new int[]{3, 4}, new int[]{3, 4}, new int[]{3, 4}, new int[]{4, 5}, new int[]{4, 5}, new int[]{4, 6}, new int[]{5, 6}, new int[]{5, 6}, new int[]{5, 7}, new int[]{6, 7}, new int[]{6, 7}};
    public static final int[] slen1_tab = {0, 0, 0, 0, 3, 1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4};
    public static final int[] slen2_tab = {0, 1, 2, 3, 0, 1, 2, 3, 1, 2, 3, 1, 2, 3, 2, 3};
    private static final int[] huf_tbl_noESC = {1, 2, 5, 7, 7, 10, 10, 13, 13, 13, 13, 13, 13, 13, 13};
    private static final int[] slen1_n = {1, 1, 1, 1, 8, 2, 2, 2, 4, 4, 4, 8, 8, 8, 16, 16};
    private static final int[] slen2_n = {1, 2, 4, 8, 1, 2, 4, 8, 2, 4, 8, 2, 4, 8, 4, 8};
    private static final int[] scale_short = {0, 18, 36, 54, 54, 36, 54, 72, 54, 72, 90, 72, 90, 108, 108, 126};
    private static final int[] scale_mixed = {0, 18, 36, 54, 51, 35, 53, 71, 52, 70, 88, 69, 87, 105, 104, 122};
    private static final int[] scale_long = {0, 10, 20, 30, 33, 21, 31, 41, 32, 42, 52, 43, 53, 63, 64, 74};
    private static final int[][] max_range_sfac_tab = {new int[]{15, 15, 7, 7}, new int[]{15, 15, 7, 0}, new int[]{7, 3, 0, 0}, new int[]{15, 31, 31, 0}, new int[]{7, 7, 7, 0}, new int[]{3, 3, 0, 0}};
    private static final int[] log2tab = {0, 1, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 4, 4, 4, 4};

    public final void setModules(QuantizePVT qupvt) {
        this.qupvt = qupvt;
    }

    private void quantize_lines_xrpow_01(int l, float istep, float[] xr, int xrPos, int[] ix, int ixPos) {
        float compareval0 = 0.59459996f / istep;
        if (l <= 0) {
            throw new AssertionError();
        }
        int l2 = l >> 1;
        while (true) {
            int l3 = l2 - 1;
            if (l2 != 0) {
                int ixPos2 = ixPos + 1;
                int xrPos2 = xrPos + 1;
                int i = 0;
                ix[ixPos] = compareval0 > xr[xrPos] ? 0 : 1;
                ixPos = ixPos2 + 1;
                xrPos = xrPos2 + 1;
                if (compareval0 <= xr[xrPos2]) {
                    i = 1;
                }
                ix[ixPos2] = i;
                l2 = l3;
            } else {
                return;
            }
        }
    }

    private void quantize_lines_xrpow(int l, float istep, float[] xr, int xrPos, int[] ix, int ixPos) {
        if (l <= 0) {
            throw new AssertionError();
        }
        int l2 = l >> 1;
        int remaining = l2 % 2;
        int ixPos2 = ixPos;
        int l3 = l2 >> 1;
        int l4 = xrPos;
        while (true) {
            int l5 = l3 - 1;
            if (l3 == 0) {
                break;
            }
            int xrPos2 = l4 + 1;
            float x0 = xr[l4] * istep;
            int xrPos3 = xrPos2 + 1;
            float x1 = xr[xrPos2] * istep;
            int rx0 = (int) x0;
            int xrPos4 = xrPos3 + 1;
            float x2 = xr[xrPos3] * istep;
            int rx1 = (int) x1;
            int xrPos5 = xrPos4 + 1;
            float x3 = xr[xrPos4] * istep;
            int rx2 = (int) x2;
            float x4 = x0 + this.qupvt.adj43[rx0];
            int rx3 = (int) x3;
            float x5 = x1 + this.qupvt.adj43[rx1];
            int ixPos3 = ixPos2 + 1;
            ix[ixPos2] = (int) x4;
            float x6 = x2 + this.qupvt.adj43[rx2];
            int ixPos4 = ixPos3 + 1;
            ix[ixPos3] = (int) x5;
            float x7 = x3 + this.qupvt.adj43[rx3];
            int ixPos5 = ixPos4 + 1;
            ix[ixPos4] = (int) x6;
            ixPos2 = ixPos5 + 1;
            ix[ixPos5] = (int) x7;
            l3 = l5;
            l4 = xrPos5;
        }
        if (remaining != 0) {
            int xrPos6 = l4 + 1;
            float x8 = xr[l4] * istep;
            int i = xrPos6 + 1;
            float x9 = xr[xrPos6] * istep;
            int rx4 = (int) x8;
            int rx5 = (int) x9;
            float x10 = x8 + this.qupvt.adj43[rx4];
            float x11 = x9 + this.qupvt.adj43[rx5];
            int ixPos6 = ixPos2 + 1;
            ix[ixPos2] = (int) x10;
            int i2 = ixPos6 + 1;
            ix[ixPos6] = (int) x11;
        }
    }

    private void quantize_xrpow(float[] xp, int[] pi, float istep, GrInfo codInfo, CalcNoiseData prevNoise) {
        int sfbmax;
        int[] acc_iData;
        int xpPos;
        int usefullsize;
        int acc_iDataPos;
        CalcNoiseData calcNoiseData = prevNoise;
        int j = 0;
        int accumulate = 0;
        int accumulate01 = 0;
        int step = 0;
        int[] iData = pi;
        int iDataPos = 0;
        int[] acc_iData2 = iData;
        int acc_iDataPos2 = 0;
        float[] acc_xp = xp;
        int acc_xpPos = 0;
        boolean prev_data_use = calcNoiseData != null && codInfo.global_gain == calcNoiseData.global_gain;
        if (codInfo.block_type == 2) {
            sfbmax = 38;
        } else {
            sfbmax = 21;
        }
        int sfb = 0;
        while (true) {
            if (sfb > sfbmax) {
                acc_iData = acc_iData2;
                break;
            }
            if (!prev_data_use && codInfo.block_type != 0) {
                iData = iData;
                xpPos = -1;
            } else {
                int i = codInfo.global_gain;
                int i2 = codInfo.scalefac[sfb];
                int iDataPos2 = codInfo.preflag;
                int step2 = (i - ((i2 + (iDataPos2 != 0 ? this.qupvt.pretab[sfb] : 0)) << (codInfo.scalefac_scale + 1))) - (codInfo.subblock_gain[codInfo.window[sfb]] * 8);
                xpPos = step2;
            }
            if (codInfo.width[sfb] < 0) {
                throw new AssertionError();
            }
            if (prev_data_use && calcNoiseData.step[sfb] == xpPos) {
                if (accumulate != 0) {
                    quantize_lines_xrpow(accumulate, istep, acc_xp, acc_xpPos, acc_iData2, acc_iDataPos2);
                    accumulate = 0;
                }
                if (accumulate01 == 0) {
                    acc_iData = acc_iData2;
                } else {
                    quantize_lines_xrpow_01(accumulate01, istep, acc_xp, acc_xpPos, acc_iData2, acc_iDataPos2);
                    accumulate01 = 0;
                    acc_iData = acc_iData2;
                }
            } else {
                int l = codInfo.width[sfb];
                int i3 = codInfo.width[sfb] + j;
                int l2 = codInfo.max_nonzero_coeff;
                if (i3 > l2) {
                    int usefullsize2 = (codInfo.max_nonzero_coeff - j) + 1;
                    Arrays.fill(pi, codInfo.max_nonzero_coeff, Encoder.ENCDELAY, 0);
                    int l3 = usefullsize2;
                    if (l3 < 0) {
                        l3 = 0;
                    }
                    sfb = sfbmax + 1;
                    usefullsize = l3;
                } else {
                    usefullsize = l;
                }
                if (accumulate == 0 && accumulate01 == 0) {
                    acc_iData = iData;
                    acc_iDataPos = iDataPos;
                    acc_xp = xp;
                    acc_xpPos = step;
                } else {
                    acc_iDataPos = acc_iDataPos2;
                    acc_iData = acc_iData2;
                }
                if (calcNoiseData != null && calcNoiseData.sfb_count1 > 0 && sfb >= calcNoiseData.sfb_count1 && calcNoiseData.step[sfb] > 0 && xpPos >= calcNoiseData.step[sfb]) {
                    if (accumulate != 0) {
                        quantize_lines_xrpow(accumulate, istep, acc_xp, acc_xpPos, acc_iData, acc_iDataPos);
                        accumulate = 0;
                        acc_iData = iData;
                        acc_iDataPos = iDataPos;
                        acc_xp = xp;
                        acc_xpPos = step;
                    }
                    accumulate01 += usefullsize;
                    acc_iDataPos2 = acc_iDataPos;
                } else {
                    if (accumulate01 != 0) {
                        quantize_lines_xrpow_01(accumulate01, istep, acc_xp, acc_xpPos, acc_iData, acc_iDataPos);
                        accumulate01 = 0;
                        acc_iData = iData;
                        acc_iDataPos = iDataPos;
                        acc_xp = xp;
                        acc_xpPos = step;
                    }
                    accumulate += usefullsize;
                    acc_iDataPos2 = acc_iDataPos;
                }
                if (usefullsize <= 0) {
                    if (accumulate01 != 0) {
                        quantize_lines_xrpow_01(accumulate01, istep, acc_xp, acc_xpPos, acc_iData, acc_iDataPos2);
                        accumulate01 = 0;
                    }
                    if (accumulate == 0) {
                        break;
                    }
                    quantize_lines_xrpow(accumulate, istep, acc_xp, acc_xpPos, acc_iData, acc_iDataPos2);
                    accumulate = 0;
                    break;
                }
            }
            if (sfb > sfbmax) {
                step = step;
            } else {
                int iDataPos3 = iDataPos + codInfo.width[sfb];
                int xpPos2 = step + codInfo.width[sfb];
                j += codInfo.width[sfb];
                iDataPos = iDataPos3;
                step = xpPos2;
            }
            sfb++;
            calcNoiseData = prevNoise;
            acc_iData2 = acc_iData;
            iDataPos = iDataPos;
            iData = iData;
        }
        if (accumulate != 0) {
            quantize_lines_xrpow(accumulate, istep, acc_xp, acc_xpPos, acc_iData, acc_iDataPos2);
        }
        if (accumulate01 != 0) {
            quantize_lines_xrpow_01(accumulate01, istep, acc_xp, acc_xpPos, acc_iData, acc_iDataPos2);
        }
    }

    private int ix_max(int[] ix, int ixPos, int endPos) {
        int max1 = 0;
        int max2 = 0;
        while (true) {
            int ixPos2 = ixPos + 1;
            int x1 = ix[ixPos];
            int ixPos3 = ixPos2 + 1;
            int x2 = ix[ixPos2];
            if (max1 < x1) {
                max1 = x1;
            }
            if (max2 < x2) {
                max2 = x2;
            }
            if (ixPos3 >= endPos) {
                break;
            }
            ixPos = ixPos3;
        }
        if (max1 < max2) {
            int max3 = max2;
            return max3;
        }
        return max1;
    }

    private int count_bit_ESC(int[] ix, int sum2, int end, int t1, int t2, Bits s) {
        int linbits = (Tables.ht[t1].xlen * 65536) + Tables.ht[t2].xlen;
        int sum = 0;
        while (true) {
            int ixPos = sum2 + 1;
            int x = ix[sum2];
            int ixPos2 = ixPos + 1;
            int y = ix[ixPos];
            if (x != 0) {
                if (x > 14) {
                    x = 15;
                    sum += linbits;
                }
                x *= 16;
            }
            if (y != 0) {
                if (y > 14) {
                    y = 15;
                    sum += linbits;
                }
                x += y;
            }
            sum += Tables.largetbl[x];
            if (ixPos2 >= end) {
                break;
            }
            sum2 = ixPos2;
        }
        int sum3 = 65535 & sum;
        int sum4 = sum >> 16;
        if (sum4 > sum3) {
            sum4 = sum3;
            t1 = t2;
        }
        s.bits += sum4;
        return t1;
    }

    private int count_bit_noESC(int[] ix, int ixPos, int end, Bits s) {
        int sum1 = 0;
        int[] hlen1 = Tables.ht[1].hlen;
        do {
            int x = (ix[ixPos + 0] * 2) + ix[ixPos + 1];
            ixPos += 2;
            sum1 += hlen1[x];
        } while (ixPos < end);
        s.bits += sum1;
        return 1;
    }

    private int count_bit_noESC_from2(int[] ix, int ixPos, int end, int t1, Bits s) {
        int[] hlen;
        int sum = 0;
        int xlen = Tables.ht[t1].xlen;
        if (t1 == 2) {
            hlen = Tables.table23;
        } else {
            hlen = Tables.table56;
        }
        do {
            int x = (ix[ixPos + 0] * xlen) + ix[ixPos + 1];
            ixPos += 2;
            sum += hlen[x];
        } while (ixPos < end);
        int sum2 = 65535 & sum;
        int sum3 = sum >> 16;
        if (sum3 > sum2) {
            sum3 = sum2;
            t1++;
        }
        s.bits += sum3;
        return t1;
    }

    private int count_bit_noESC_from3(int[] ix, int ixPos, int end, int t1, Bits s) {
        int sum1 = 0;
        int sum2 = 0;
        int sum3 = 0;
        int xlen = Tables.ht[t1].xlen;
        int[] hlen1 = Tables.ht[t1].hlen;
        int[] hlen2 = Tables.ht[t1 + 1].hlen;
        int[] hlen3 = Tables.ht[t1 + 2].hlen;
        do {
            int x = (ix[ixPos + 0] * xlen) + ix[ixPos + 1];
            ixPos += 2;
            sum1 += hlen1[x];
            sum2 += hlen2[x];
            sum3 += hlen3[x];
        } while (ixPos < end);
        int t = t1;
        if (sum1 > sum2) {
            sum1 = sum2;
            t++;
        }
        if (sum1 > sum3) {
            sum1 = sum3;
            t = t1 + 2;
        }
        s.bits += sum1;
        return t;
    }

    private int choose_table(int[] ix, int ixPos, int endPos, Bits s) {
        int max = ix_max(ix, ixPos, endPos);
        switch (max) {
            case 0:
                return max;
            case 1:
                return count_bit_noESC(ix, ixPos, endPos, s);
            case 2:
            case 3:
                return count_bit_noESC_from2(ix, ixPos, endPos, huf_tbl_noESC[max - 1], s);
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
            case Encoder.SBMAX_s /* 13 */:
            case MusicScore.TitleHeight /* 14 */:
            case 15:
                return count_bit_noESC_from3(ix, ixPos, endPos, huf_tbl_noESC[max - 1], s);
            default:
                if (max > 8206) {
                    s.bits = QuantizePVT.LARGE_BITS;
                    return -1;
                }
                int max2 = max - 15;
                int choice2 = 24;
                while (choice2 < 32 && Tables.ht[choice2].linmax < max2) {
                    choice2++;
                }
                int choice = choice2 - 8;
                while (choice < 24 && Tables.ht[choice].linmax < max2) {
                    choice++;
                }
                return count_bit_ESC(ix, ixPos, endPos, choice, choice2, s);
        }
    }

    public int noquant_count_bits(LameInternalFlags gfc, GrInfo gi, CalcNoiseData prev_noise) {
        int a1;
        int a2;
        int[] ix = gi.l3_enc;
        int i = Math.min(Encoder.ENCDELAY, ((gi.max_nonzero_coeff + 2) >> 1) << 1);
        if (prev_noise != null) {
            prev_noise.sfb_count1 = 0;
        }
        while (i > 1 && (ix[i - 1] | ix[i - 2]) == 0) {
            i -= 2;
        }
        gi.count1 = i;
        int a3 = 0;
        int a4 = 0;
        while (i > 3) {
            if (((((long) ix[i - 2]) | ((long) ix[i - 1]) | ((long) ix[i - 3]) | ((long) ix[i - 4])) & 4294967295L) > 1) {
                break;
            }
            int p = (((((ix[i - 4] * 2) + ix[i - 3]) * 2) + ix[i - 2]) * 2) + ix[i - 1];
            a3 += Tables.t32l[p];
            a4 += Tables.t33l[p];
            i -= 4;
        }
        int bits = a3;
        gi.count1table_select = 0;
        if (a3 > a4) {
            bits = a4;
            gi.count1table_select = 1;
        }
        gi.count1bits = bits;
        gi.big_values = i;
        if (i == 0) {
            return bits;
        }
        if (gi.block_type == 2) {
            a1 = gfc.scalefac_band.s[3] * 3;
            int a5 = gi.big_values;
            if (a1 > a5) {
                a1 = gi.big_values;
            }
            a2 = gi.big_values;
        } else {
            int a6 = gi.block_type;
            if (a6 == 0) {
                if (i > 576) {
                    throw new AssertionError();
                }
                int a7 = gfc.bv_scf[i - 2];
                gi.region0_count = a7;
                int a8 = gfc.bv_scf[i - 1];
                gi.region1_count = a8;
                if (a7 + a8 + 2 >= 21) {
                    throw new AssertionError();
                }
                a2 = gfc.scalefac_band.l[a7 + a8 + 2];
                a1 = gfc.scalefac_band.l[a7 + 1];
                if (a2 < i) {
                    Bits bi = new Bits(bits);
                    gi.table_select[2] = choose_table(ix, a2, i, bi);
                    bits = bi.bits;
                }
            } else {
                gi.region0_count = 7;
                gi.region1_count = 13;
                a1 = gfc.scalefac_band.l[8];
                a2 = i;
                if (a1 > a2) {
                    a1 = a2;
                }
            }
        }
        int a9 = Math.min(a1, i);
        int a10 = Math.min(a2, i);
        if (a9 < 0) {
            throw new AssertionError();
        }
        if (a10 < 0) {
            throw new AssertionError();
        }
        if (a9 > 0) {
            Bits bi2 = new Bits(bits);
            gi.table_select[0] = choose_table(ix, 0, a9, bi2);
            bits = bi2.bits;
        }
        if (a9 < a10) {
            Bits bi3 = new Bits(bits);
            gi.table_select[1] = choose_table(ix, a9, a10, bi3);
            bits = bi3.bits;
        }
        if (gfc.use_best_huffman == 2) {
            gi.part2_3_length = bits;
            best_huffman_divide(gfc, gi);
            bits = gi.part2_3_length;
        }
        if (prev_noise != null && gi.block_type == 0) {
            int sfb = 0;
            while (gfc.scalefac_band.l[sfb] < gi.big_values) {
                sfb++;
            }
            prev_noise.sfb_count1 = sfb;
        }
        return bits;
    }

    public int count_bits(LameInternalFlags gfc, float[] xr, GrInfo gi, CalcNoiseData prev_noise) {
        int[] ix = gi.l3_enc;
        float w = 8206.0f / this.qupvt.IPOW20(gi.global_gain);
        if (gi.xrpow_max > w) {
            return QuantizePVT.LARGE_BITS;
        }
        quantize_xrpow(xr, ix, this.qupvt.IPOW20(gi.global_gain), gi, prev_noise);
        if ((gfc.substep_shaping & 2) != 0) {
            int j = 0;
            int gain = gi.global_gain + gi.scalefac_scale;
            float roundfac = 0.63452166f / this.qupvt.IPOW20(gain);
            for (int sfb = 0; sfb < gi.sfbmax; sfb++) {
                int width = gi.width[sfb];
                if (width < 0) {
                    throw new AssertionError();
                }
                if (gfc.pseudohalf[sfb] == 0) {
                    j += width;
                } else {
                    j += width;
                    for (int k = j; k < j; k++) {
                        ix[k] = xr[k] >= roundfac ? ix[k] : 0;
                    }
                }
            }
        }
        int j2 = noquant_count_bits(gfc, gi, prev_noise);
        return j2;
    }

    private void recalc_divide_init(LameInternalFlags gfc, GrInfo cod_info, int[] ix, int[] r01_bits, int[] r01_div, int[] r0_tbl, int[] r1_tbl) {
        int a1;
        int a2;
        int bigv = cod_info.big_values;
        for (int r0 = 0; r0 <= 22; r0++) {
            r01_bits[r0] = 100000;
        }
        for (int r1 = 0; r1 < 16 && (a1 = gfc.scalefac_band.l[r1 + 1]) < bigv; r1++) {
            Bits bi = new Bits(0);
            int r0t = choose_table(ix, 0, a1, bi);
            int r0bits = bi.bits;
            for (int r2 = 0; r2 < 8 && (a2 = gfc.scalefac_band.l[r1 + r2 + 2]) < bigv; r2++) {
                Bits bi2 = new Bits(r0bits);
                int r1t = choose_table(ix, a1, a2, bi2);
                int bits = bi2.bits;
                if (r01_bits[r1 + r2] > bits) {
                    r01_bits[r1 + r2] = bits;
                    r01_div[r1 + r2] = r1;
                    r0_tbl[r1 + r2] = r0t;
                    r1_tbl[r1 + r2] = r1t;
                }
            }
        }
    }

    private void recalc_divide_sub(LameInternalFlags gfc, GrInfo cod_info2, GrInfo gi, int[] ix, int[] r01_bits, int[] r01_div, int[] r0_tbl, int[] r1_tbl) {
        int a2;
        int bits;
        int bigv = cod_info2.big_values;
        for (int r2 = 2; r2 < 23 && (a2 = gfc.scalefac_band.l[r2]) < bigv && gi.part2_3_length > (bits = r01_bits[r2 - 2] + cod_info2.count1bits); r2++) {
            Bits bi = new Bits(bits);
            int r2t = choose_table(ix, a2, bigv, bi);
            int bits2 = bi.bits;
            if (gi.part2_3_length > bits2) {
                gi.assign(cod_info2);
                gi.part2_3_length = bits2;
                gi.region0_count = r01_div[r2 - 2];
                gi.region1_count = (r2 - 2) - r01_div[r2 - 2];
                gi.table_select[0] = r0_tbl[r2 - 2];
                gi.table_select[1] = r1_tbl[r2 - 2];
                gi.table_select[2] = r2t;
            }
        }
    }

    public void best_huffman_divide(LameInternalFlags gfc, GrInfo gi) {
        int[] r1_tbl;
        int i;
        int a1;
        int a2;
        Takehiro takehiro;
        GrInfo cod_info2 = new GrInfo();
        int[] ix = gi.l3_enc;
        int[] r01_bits = new int[23];
        int[] r01_div = new int[23];
        int[] r0_tbl = new int[23];
        int[] r1_tbl2 = new int[23];
        if (gi.block_type == 2 && gfc.mode_gr == 1) {
            return;
        }
        cod_info2.assign(gi);
        if (gi.block_type == 0) {
            r1_tbl = r1_tbl2;
            recalc_divide_init(gfc, gi, ix, r01_bits, r01_div, r0_tbl, r1_tbl2);
            recalc_divide_sub(gfc, cod_info2, gi, ix, r01_bits, r01_div, r0_tbl, r1_tbl);
        } else {
            r1_tbl = r1_tbl2;
        }
        int i2 = cod_info2.big_values;
        if (i2 == 0 || (ix[i2 - 2] | ix[i2 - 1]) > 1 || (i = gi.count1 + 2) > 576) {
            return;
        }
        cod_info2.assign(gi);
        cod_info2.count1 = i;
        int a3 = 0;
        if (i > 576) {
            throw new AssertionError();
        }
        int i3 = i;
        int a4 = 0;
        while (i3 > cod_info2.big_values) {
            int p = (((((ix[i3 - 4] * 2) + ix[i3 - 3]) * 2) + ix[i3 - 2]) * 2) + ix[i3 - 1];
            a3 += Tables.t32l[p];
            a4 += Tables.t33l[p];
            i3 -= 4;
        }
        cod_info2.big_values = i3;
        cod_info2.count1table_select = 0;
        if (a3 <= a4) {
            a1 = a3;
        } else {
            int a5 = a4;
            cod_info2.count1table_select = 1;
            a1 = a5;
        }
        cod_info2.count1bits = a1;
        if (cod_info2.block_type == 0) {
            recalc_divide_sub(gfc, cod_info2, gi, ix, r01_bits, r01_div, r0_tbl, r1_tbl);
            return;
        }
        int i4 = i3;
        cod_info2.part2_3_length = a1;
        int a6 = gfc.scalefac_band.l[8];
        if (a6 <= i4) {
            a2 = a6;
        } else {
            a2 = i4;
        }
        if (a2 <= 0) {
            takehiro = this;
        } else {
            Bits bi = new Bits(cod_info2.part2_3_length);
            takehiro = this;
            cod_info2.table_select[0] = takehiro.choose_table(ix, 0, a2, bi);
            cod_info2.part2_3_length = bi.bits;
        }
        if (i4 > a2) {
            Bits bi2 = new Bits(cod_info2.part2_3_length);
            cod_info2.table_select[1] = takehiro.choose_table(ix, a2, i4, bi2);
            cod_info2.part2_3_length = bi2.bits;
        }
        if (gi.part2_3_length > cod_info2.part2_3_length) {
            gi.assign(cod_info2);
        }
    }

    private void scfsi_calc(int ch, IIISideInfo l3_side) {
        int c;
        GrInfo gi = l3_side.tt[1][ch];
        GrInfo g0 = l3_side.tt[0][ch];
        for (int i = 0; i < Tables.scfsi_band.length - 1; i++) {
            int sfb = Tables.scfsi_band[i];
            while (sfb < Tables.scfsi_band[i + 1] && (g0.scalefac[sfb] == gi.scalefac[sfb] || gi.scalefac[sfb] < 0)) {
                sfb++;
            }
            if (sfb == Tables.scfsi_band[i + 1]) {
                for (int sfb2 = Tables.scfsi_band[i]; sfb2 < Tables.scfsi_band[i + 1]; sfb2++) {
                    gi.scalefac[sfb2] = -1;
                }
                l3_side.scfsi[ch][i] = 1;
            }
        }
        int s1 = 0;
        int c1 = 0;
        int sfb3 = 0;
        while (sfb3 < 11) {
            if (gi.scalefac[sfb3] != -1) {
                c1++;
                if (s1 < gi.scalefac[sfb3]) {
                    s1 = gi.scalefac[sfb3];
                }
            }
            sfb3++;
        }
        int s2 = 0;
        int c2 = 0;
        while (sfb3 < 21) {
            if (gi.scalefac[sfb3] != -1) {
                c2++;
                if (s2 < gi.scalefac[sfb3]) {
                    s2 = gi.scalefac[sfb3];
                }
            }
            sfb3++;
        }
        for (int i2 = 0; i2 < 16; i2++) {
            if (s1 < slen1_n[i2] && s2 < slen2_n[i2] && gi.part2_length > (c = (slen1_tab[i2] * c1) + (slen2_tab[i2] * c2))) {
                gi.part2_length = c;
                gi.scalefac_compress = i2;
            }
        }
    }

    public void best_scalefac_store(LameInternalFlags gfc, int gr, int ch, IIISideInfo l3_side) {
        GrInfo gi = l3_side.tt[gr][ch];
        int recalc = 0;
        int j = 0;
        for (int sfb = 0; sfb < gi.sfbmax; sfb++) {
            int width = gi.width[sfb];
            if (width < 0) {
                throw new AssertionError();
            }
            j += width;
            int l = -width;
            while (l < 0 && gi.l3_enc[l + j] == 0) {
                l++;
            }
            if (l == 0) {
                recalc = -2;
                gi.scalefac[sfb] = -2;
            }
        }
        if (gi.scalefac_scale == 0 && gi.preflag == 0) {
            int s = 0;
            for (int sfb2 = 0; sfb2 < gi.sfbmax; sfb2++) {
                if (gi.scalefac[sfb2] > 0) {
                    s |= gi.scalefac[sfb2];
                }
            }
            if ((s & 1) == 0 && s != 0) {
                for (int sfb3 = 0; sfb3 < gi.sfbmax; sfb3++) {
                    if (gi.scalefac[sfb3] > 0) {
                        int[] iArr = gi.scalefac;
                        iArr[sfb3] = iArr[sfb3] >> 1;
                    }
                }
                recalc = 1;
                gi.scalefac_scale = 1;
            }
        }
        int s2 = gi.preflag;
        if (s2 == 0 && gi.block_type != 2 && gfc.mode_gr == 2) {
            int sfb4 = 11;
            while (sfb4 < 21 && (gi.scalefac[sfb4] >= this.qupvt.pretab[sfb4] || gi.scalefac[sfb4] == -2)) {
                sfb4++;
            }
            if (sfb4 == 21) {
                for (int sfb5 = 11; sfb5 < 21; sfb5++) {
                    if (gi.scalefac[sfb5] > 0) {
                        int[] iArr2 = gi.scalefac;
                        iArr2[sfb5] = iArr2[sfb5] - this.qupvt.pretab[sfb5];
                    }
                }
                recalc = 1;
                gi.preflag = 1;
            }
        }
        for (int i = 0; i < 4; i++) {
            l3_side.scfsi[ch][i] = 0;
        }
        if (gfc.mode_gr == 2 && gr == 1 && l3_side.tt[0][ch].block_type != 2 && l3_side.tt[1][ch].block_type != 2) {
            scfsi_calc(ch, l3_side);
            recalc = 0;
        }
        for (int sfb6 = 0; sfb6 < gi.sfbmax; sfb6++) {
            if (gi.scalefac[sfb6] == -2) {
                gi.scalefac[sfb6] = 0;
            }
        }
        if (recalc != 0) {
            if (gfc.mode_gr == 2) {
                scale_bitcount(gi);
            } else {
                scale_bitcount_lsf(gfc, gi);
            }
        }
    }

    private boolean all_scalefactors_not_negative(int[] scalefac, int n) {
        for (int i = 0; i < n; i++) {
            if (scalefac[i] < 0) {
                return false;
            }
        }
        return true;
    }

    public boolean scale_bitcount(GrInfo cod_info) {
        int[] tab;
        int max_slen1 = 0;
        int max_slen2 = 0;
        int[] scalefac = cod_info.scalefac;
        if (!all_scalefactors_not_negative(scalefac, cod_info.sfbmax)) {
            throw new AssertionError();
        }
        if (cod_info.block_type == 2) {
            tab = scale_short;
            if (cod_info.mixed_block_flag != 0) {
                tab = scale_mixed;
            }
        } else {
            tab = scale_long;
            if (cod_info.preflag == 0) {
                int sfb = 11;
                while (sfb < 21 && scalefac[sfb] >= this.qupvt.pretab[sfb]) {
                    sfb++;
                }
                if (sfb == 21) {
                    cod_info.preflag = 1;
                    for (int sfb2 = 11; sfb2 < 21; sfb2++) {
                        scalefac[sfb2] = scalefac[sfb2] - this.qupvt.pretab[sfb2];
                    }
                }
            }
        }
        int sfb3 = 0;
        while (sfb3 < cod_info.sfbdivide) {
            if (max_slen1 < scalefac[sfb3]) {
                max_slen1 = scalefac[sfb3];
            }
            sfb3++;
        }
        while (sfb3 < cod_info.sfbmax) {
            if (max_slen2 < scalefac[sfb3]) {
                max_slen2 = scalefac[sfb3];
            }
            sfb3++;
        }
        cod_info.part2_length = QuantizePVT.LARGE_BITS;
        for (int k = 0; k < 16; k++) {
            if (max_slen1 < slen1_n[k] && max_slen2 < slen2_n[k] && cod_info.part2_length > tab[k]) {
                cod_info.part2_length = tab[k];
                cod_info.scalefac_compress = k;
            }
        }
        return cod_info.part2_length == 100000;
    }

    public boolean scale_bitcount_lsf(LameInternalFlags gfc, GrInfo cod_info) {
        int table_number;
        int row_in_table;
        int[] max_sfac = new int[4];
        int[] scalefac = cod_info.scalefac;
        if (cod_info.preflag != 0) {
            table_number = 2;
        } else {
            table_number = 0;
        }
        for (int i = 0; i < 4; i++) {
            max_sfac[i] = 0;
        }
        int i2 = 3;
        if (cod_info.block_type == 2) {
            row_in_table = 1;
            int[] partition_table = this.qupvt.nr_of_sfb_block[table_number][1];
            int sfb = 0;
            int partition = 0;
            while (partition < 4) {
                int nr_sfb = partition_table[partition] / i2;
                int i3 = 0;
                while (i3 < nr_sfb) {
                    int window = 0;
                    while (window < i2) {
                        if (scalefac[(sfb * 3) + window] > max_sfac[partition]) {
                            max_sfac[partition] = scalefac[(sfb * 3) + window];
                        }
                        window++;
                        i2 = 3;
                    }
                    i3++;
                    sfb++;
                    i2 = 3;
                }
                partition++;
                i2 = 3;
            }
        } else {
            row_in_table = 0;
            int[] partition_table2 = this.qupvt.nr_of_sfb_block[table_number][0];
            int sfb2 = 0;
            for (int partition2 = 0; partition2 < 4; partition2++) {
                int nr_sfb2 = partition_table2[partition2];
                int i4 = 0;
                while (i4 < nr_sfb2) {
                    if (scalefac[sfb2] > max_sfac[partition2]) {
                        max_sfac[partition2] = scalefac[sfb2];
                    }
                    i4++;
                    sfb2++;
                }
            }
        }
        boolean over = false;
        for (int partition3 = 0; partition3 < 4; partition3++) {
            if (max_sfac[partition3] > max_range_sfac_tab[table_number][partition3]) {
                over = true;
            }
        }
        if (!over) {
            cod_info.sfb_partition_table = this.qupvt.nr_of_sfb_block[table_number][row_in_table];
            for (int partition4 = 0; partition4 < 4; partition4++) {
                cod_info.slen[partition4] = log2tab[max_sfac[partition4]];
            }
            int slen1 = cod_info.slen[0];
            int slen2 = cod_info.slen[1];
            int slen3 = cod_info.slen[2];
            int slen4 = cod_info.slen[3];
            switch (table_number) {
                case 0:
                    cod_info.scalefac_compress = (((slen1 * 5) + slen2) << 4) + (slen3 << 2) + slen4;
                    break;
                case 1:
                    cod_info.scalefac_compress = (((slen1 * 5) + slen2) << 2) + 400 + slen3;
                    break;
                case 2:
                    cod_info.scalefac_compress = (slen1 * 3) + Lame.V0 + slen2;
                    break;
                default:
                    System.err.printf("intensity stereo not implemented yet\n", new Object[0]);
                    break;
            }
        }
        if (!over) {
            if (cod_info.sfb_partition_table == null) {
                throw new AssertionError();
            }
            cod_info.part2_length = 0;
            for (int partition5 = 0; partition5 < 4; partition5++) {
                cod_info.part2_length += cod_info.slen[partition5] * cod_info.sfb_partition_table[partition5];
            }
        }
        return over;
    }

    public void huffman_init(LameInternalFlags gfc) {
        for (int i = 2; i <= 576; i += 2) {
            int scfb_anz = 0;
            do {
                scfb_anz++;
            } while (gfc.scalefac_band.l[scfb_anz] < i);
            int bv_index = this.subdv_table[scfb_anz][0];
            while (gfc.scalefac_band.l[bv_index + 1] > i) {
                bv_index--;
            }
            if (bv_index < 0) {
                bv_index = this.subdv_table[scfb_anz][0];
            }
            gfc.bv_scf[i - 2] = bv_index;
            int bv_index2 = this.subdv_table[scfb_anz][1];
            while (gfc.scalefac_band.l[gfc.bv_scf[i - 2] + bv_index2 + 2] > i) {
                bv_index2--;
            }
            if (bv_index2 < 0) {
                bv_index2 = this.subdv_table[scfb_anz][1];
            }
            gfc.bv_scf[i - 1] = bv_index2;
        }
    }

    static class Bits {
        int bits;

        public Bits(int b) {
            this.bits = b;
        }
    }
}
