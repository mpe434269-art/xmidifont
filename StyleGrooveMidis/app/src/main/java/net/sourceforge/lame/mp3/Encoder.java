package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes8.dex */
public class Encoder {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final int BLKSIZE = 1024;
    public static final int BLKSIZE_s = 256;
    public static final int CBANDS = 64;
    public static final int DECDELAY = 528;
    public static final int ENCDELAY = 576;
    public static final int FFTOFFSET = 272;
    public static final int HBLKSIZE = 513;
    public static final int HBLKSIZE_s = 129;
    public static final int MDCTDELAY = 48;
    public static final int MPG_MD_LR_I = 1;
    public static final int MPG_MD_LR_LR = 0;
    public static final int MPG_MD_MS_I = 3;
    public static final int MPG_MD_MS_LR = 2;
    public static final int NORM_TYPE = 0;
    public static final int POSTDELAY = 1152;
    public static final int PSFB12 = 6;
    public static final int PSFB21 = 6;
    public static final int SBLIMIT = 32;
    public static final int SBMAX_l = 22;
    public static final int SBMAX_s = 13;
    public static final int SBPSY_l = 21;
    public static final int SBPSY_s = 12;
    public static final int SHORT_TYPE = 2;
    public static final int START_TYPE = 1;
    public static final int STOP_TYPE = 3;
    private static final float[] fircoef = {-0.1039435f, -0.18920651f, -0.216236f, -0.155915f, 3.898045E-17f, 0.2338725f, 0.50455f, 0.756825f, 0.93549f};
    BitStream bs;
    private NewMDCT newMDCT = new NewMDCT();
    public PsyModel psy;
    QuantizePVT qupvt;
    VBRTag vbr;

    public final void setModules(BitStream bs, PsyModel psy, QuantizePVT qupvt, VBRTag vbr) {
        this.bs = bs;
        this.psy = psy;
        this.vbr = vbr;
        this.qupvt = qupvt;
    }

    private void adjust_ATH(LameInternalFlags gfc) {
        float max_pow;
        float gr2_max;
        if (gfc.ATH.useAdjust == 0) {
            gfc.ATH.adjust = 1.0f;
            return;
        }
        float max_pow2 = gfc.loudness_sq[0][0];
        float gr2_max2 = gfc.loudness_sq[1][0];
        if (gfc.channels_out == 2) {
            max_pow = max_pow2 + gfc.loudness_sq[0][1];
            gr2_max = gr2_max2 + gfc.loudness_sq[1][1];
        } else {
            max_pow = max_pow2 + max_pow2;
            gr2_max = gr2_max2 + gr2_max2;
        }
        if (gfc.mode_gr == 2) {
            max_pow = Math.max(max_pow, gr2_max);
        }
        float max_pow3 = ((float) (((double) max_pow) * 0.5d)) * gfc.ATH.aaSensitivityP;
        if (max_pow3 > 0.03125d) {
            if (gfc.ATH.adjust >= 1.0d) {
                gfc.ATH.adjust = 1.0f;
            } else if (gfc.ATH.adjust < gfc.ATH.adjustLimit) {
                gfc.ATH.adjust = gfc.ATH.adjustLimit;
            }
            gfc.ATH.adjustLimit = 1.0f;
            return;
        }
        float adj_lim_new = (31.98f * max_pow3) + 6.25E-4f;
        if (gfc.ATH.adjust >= adj_lim_new) {
            ATH ath = gfc.ATH;
            ath.adjust = (float) (((double) ath.adjust) * ((((double) adj_lim_new) * 0.075d) + 0.925d));
            if (gfc.ATH.adjust < adj_lim_new) {
                gfc.ATH.adjust = adj_lim_new;
            }
        } else if (gfc.ATH.adjustLimit >= adj_lim_new) {
            gfc.ATH.adjust = adj_lim_new;
        } else if (gfc.ATH.adjust < gfc.ATH.adjustLimit) {
            gfc.ATH.adjust = gfc.ATH.adjustLimit;
        }
        gfc.ATH.adjustLimit = adj_lim_new;
    }

    private void updateStats(LameInternalFlags gfc) {
        if (gfc.bitrate_index < 0 || gfc.bitrate_index >= 16) {
            throw new AssertionError();
        }
        if (gfc.mode_ext < 0 || gfc.mode_ext >= 4) {
            throw new AssertionError();
        }
        int[] iArr = gfc.bitrate_stereoMode_Hist[gfc.bitrate_index];
        iArr[4] = iArr[4] + 1;
        int[] iArr2 = gfc.bitrate_stereoMode_Hist[15];
        iArr2[4] = iArr2[4] + 1;
        if (gfc.channels_out == 2) {
            int[] iArr3 = gfc.bitrate_stereoMode_Hist[gfc.bitrate_index];
            int i = gfc.mode_ext;
            iArr3[i] = iArr3[i] + 1;
            int[] iArr4 = gfc.bitrate_stereoMode_Hist[15];
            int i2 = gfc.mode_ext;
            iArr4[i2] = iArr4[i2] + 1;
        }
        for (int gr = 0; gr < gfc.mode_gr; gr++) {
            for (int ch = 0; ch < gfc.channels_out; ch++) {
                int bt = gfc.l3_side.tt[gr][ch].block_type;
                if (gfc.l3_side.tt[gr][ch].mixed_block_flag != 0) {
                    bt = 4;
                }
                int[] iArr5 = gfc.bitrate_blockType_Hist[gfc.bitrate_index];
                iArr5[bt] = iArr5[bt] + 1;
                int[] iArr6 = gfc.bitrate_blockType_Hist[gfc.bitrate_index];
                iArr6[5] = iArr6[5] + 1;
                int[] iArr7 = gfc.bitrate_blockType_Hist[15];
                iArr7[bt] = iArr7[bt] + 1;
                int[] iArr8 = gfc.bitrate_blockType_Hist[15];
                iArr8[5] = iArr8[5] + 1;
            }
        }
    }

    private void lame_encode_frame_init(LameGlobalFlags gfp, float[][] inbuf) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfc.lame_encode_frame_init == 0) {
            float[] primebuff0 = new float[2014];
            float[] primebuff1 = new float[2014];
            gfc.lame_encode_frame_init = 1;
            int j = 0;
            for (int i = 0; i < ((gfc.mode_gr + 1) * ENCDELAY) + 286; i++) {
                if (i < gfc.mode_gr * ENCDELAY) {
                    primebuff0[i] = 0.0f;
                    if (gfc.channels_out == 2) {
                        primebuff1[i] = 0.0f;
                    }
                } else {
                    primebuff0[i] = inbuf[0][j];
                    if (gfc.channels_out == 2) {
                        primebuff1[i] = inbuf[1][j];
                    }
                    j++;
                }
            }
            for (int gr = 0; gr < gfc.mode_gr; gr++) {
                for (int ch = 0; ch < gfc.channels_out; ch++) {
                    gfc.l3_side.tt[gr][ch].block_type = 2;
                }
            }
            this.newMDCT.mdct_sub48(gfc, primebuff0, primebuff1);
            if (gfc.mf_size < (gfp.getFrameSize() + BLKSIZE) - 272) {
                throw new AssertionError();
            }
            if (gfc.mf_size < (gfp.getFrameSize() + 512) - 32) {
                throw new AssertionError();
            }
        }
    }

    public final int lame_encode_mp3_frame(LameGlobalFlags gfp, float[] inbuf_l, float[] inbuf_r, byte[] mp3buf, int mp3bufPos, int mp3buf_size) {
        float[] ms_ener_ratio;
        LameInternalFlags gfc;
        float[][] inbuf;
        int gr;
        III_psy_ratio[][] masking;
        float[][] pe_use;
        int ret;
        III_psy_ratio[][] masking_LR = (III_psy_ratio[][]) Array.newInstance((Class<?>) III_psy_ratio.class, 2, 2);
        masking_LR[0][0] = new III_psy_ratio();
        masking_LR[0][1] = new III_psy_ratio();
        masking_LR[1][0] = new III_psy_ratio();
        masking_LR[1][1] = new III_psy_ratio();
        III_psy_ratio[][] masking_MS = (III_psy_ratio[][]) Array.newInstance((Class<?>) III_psy_ratio.class, 2, 2);
        masking_MS[0][0] = new III_psy_ratio();
        masking_MS[0][1] = new III_psy_ratio();
        masking_MS[1][0] = new III_psy_ratio();
        masking_MS[1][1] = new III_psy_ratio();
        LameInternalFlags gfc2 = gfp.internal_flags;
        float[][] tot_ener = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, 4);
        float[] ms_ener_ratio2 = {0.5f, 0.5f};
        float[][] pe = {new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}};
        float[][] pe_MS = {new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}};
        float[][] inbuf2 = {inbuf_l, inbuf_r};
        if (gfc2.lame_encode_frame_init == 0) {
            lame_encode_frame_init(gfp, inbuf2);
        }
        gfc2.padding = 0;
        int i = gfc2.slot_lag - gfc2.frac_SpF;
        gfc2.slot_lag = i;
        if (i < 0) {
            gfc2.slot_lag += gfp.getOutSampleRate();
            gfc2.padding = 1;
        }
        int i2 = gfc2.psymodel;
        int i3 = FFTOFFSET;
        int i4 = ENCDELAY;
        if (i2 != 0) {
            float[][] bufp = new float[2][];
            int ret2 = 0;
            int[] blocktype = new int[2];
            gr = 0;
            while (gr < gfc2.mode_gr) {
                int bufpPos = ret2;
                int ch = 0;
                while (ch < bufpPos) {
                    bufp[ch] = inbuf2[ch];
                    int bufpPos2 = ((gr * ENCDELAY) + i4) - i3;
                    ch++;
                    bufpPos = bufpPos2;
                }
                if (gfp.getVBR() == VbrMode.vbr_mtrh || gfp.getVBR() == VbrMode.vbr_mt) {
                    ret = this.psy.L3psycho_anal_vbr(gfp, bufp, bufpPos, gr, masking_LR, masking_MS, pe[gr], pe_MS[gr], tot_ener[gr], blocktype);
                } else {
                    PsyModel psyModel = this.psy;
                    float[] fArr = pe[gr];
                    float[] fArr2 = pe_MS[gr];
                    float[] fArr3 = tot_ener[gr];
                    gr = gr;
                    int gr2 = bufpPos;
                    blocktype = blocktype;
                    bufp = bufp;
                    ms_ener_ratio2 = ms_ener_ratio2;
                    gfc2 = gfc2;
                    inbuf2 = inbuf2;
                    ret = psyModel.L3psycho_anal_ns(gfp, bufp, gr2, gr, masking_LR, masking_MS, fArr, fArr2, fArr3, blocktype);
                }
                if (ret != 0) {
                    return -4;
                }
                if (gfp.getMode() == MPEGMode.JOINT_STEREO) {
                    ms_ener_ratio2[gr] = tot_ener[gr][2] + tot_ener[gr][3];
                    if (ms_ener_ratio2[gr] > 0.0f) {
                        ms_ener_ratio2[gr] = tot_ener[gr][3] / ms_ener_ratio2[gr];
                    }
                }
                for (int ch2 = 0; ch2 < gfc2.channels_out; ch2++) {
                    GrInfo cod_info = gfc2.l3_side.tt[gr][ch2];
                    cod_info.block_type = blocktype[ch2];
                    cod_info.mixed_block_flag = 0;
                }
                gr++;
                ms_ener_ratio2 = ms_ener_ratio2;
                gfc2 = gfc2;
                ret2 = bufpPos;
                inbuf2 = inbuf2;
                blocktype = blocktype;
                bufp = bufp;
                i4 = ENCDELAY;
                i3 = FFTOFFSET;
            }
            ms_ener_ratio = ms_ener_ratio2;
            gfc = gfc2;
            inbuf = inbuf2;
        } else {
            ms_ener_ratio = ms_ener_ratio2;
            gfc = gfc2;
            inbuf = inbuf2;
            gr = 0;
            while (gr < gfc.mode_gr) {
                for (int ch3 = 0; ch3 < gfc.channels_out; ch3++) {
                    gfc.l3_side.tt[gr][ch3].block_type = 0;
                    gfc.l3_side.tt[gr][ch3].mixed_block_flag = 0;
                    float[] fArr4 = pe_MS[gr];
                    pe[gr][ch3] = 700.0f;
                    fArr4[ch3] = 700.0f;
                }
                gr++;
            }
        }
        adjust_ATH(gfc);
        this.newMDCT.mdct_sub48(gfc, inbuf[0], inbuf[1]);
        gfc.mode_ext = 0;
        if (gfp.force_ms) {
            gfc.mode_ext = 2;
        } else if (gfp.getMode() == MPEGMode.JOINT_STEREO) {
            float sum_pe_MS = 0.0f;
            float sum_pe_LR = 0.0f;
            gr = 0;
            while (gr < gfc.mode_gr) {
                for (int ch4 = 0; ch4 < gfc.channels_out; ch4++) {
                    sum_pe_MS += pe_MS[gr][ch4];
                    sum_pe_LR += pe[gr][ch4];
                }
                gr++;
            }
            if (sum_pe_MS <= ((double) sum_pe_LR) * 1.0d) {
                GrInfo[] gi0 = gfc.l3_side.tt[0];
                GrInfo[] gi1 = gfc.l3_side.tt[gfc.mode_gr - 1];
                if (gi0[0].block_type == gi0[1].block_type && gi1[0].block_type == gi1[1].block_type) {
                    gfc.mode_ext = 2;
                }
            }
        }
        if (gfc.mode_ext == 2) {
            masking = masking_MS;
            pe_use = pe_MS;
        } else {
            masking = masking_LR;
            pe_use = pe;
        }
        if (gfp.analysis && gfc.pinfo != null) {
            gr = 0;
            while (gr < gfc.mode_gr) {
                for (int ch5 = 0; ch5 < gfc.channels_out; ch5++) {
                    gfc.pinfo.ms_ratio[gr] = gfc.ms_ratio[gr];
                    gfc.pinfo.ms_ener_ratio[gr] = ms_ener_ratio[gr];
                    gfc.pinfo.blocktype[gr][ch5] = gfc.l3_side.tt[gr][ch5].block_type;
                    gfc.pinfo.pe[gr][ch5] = pe_use[gr][ch5];
                    System.arraycopy(gfc.l3_side.tt[gr][ch5].xr, 0, gfc.pinfo.xr[gr][ch5], 0, ENCDELAY);
                    if (gfc.mode_ext == 2) {
                        gfc.pinfo.ers[gr][ch5] = gfc.pinfo.ers[gr][ch5 + 2];
                        System.arraycopy(gfc.pinfo.energy[gr][ch5 + 2], 0, gfc.pinfo.energy[gr][ch5], 0, gfc.pinfo.energy[gr][ch5].length);
                    }
                }
                gr++;
            }
        }
        if (gfp.getVBR() == VbrMode.vbr_off || gfp.getVBR() == VbrMode.vbr_abr) {
            for (int i5 = 0; i5 < 18; i5++) {
                gfc.nsPsy.pefirbuf[i5] = gfc.nsPsy.pefirbuf[i5 + 1];
            }
            float f = 0.0f;
            for (int gr3 = 0; gr3 < gfc.mode_gr; gr3++) {
                for (int ch6 = 0; ch6 < gfc.channels_out; ch6++) {
                    f += pe_use[gr3][ch6];
                }
            }
            gfc.nsPsy.pefirbuf[18] = f;
            float f2 = gfc.nsPsy.pefirbuf[9];
            for (int i6 = 0; i6 < 9; i6++) {
                f2 += (gfc.nsPsy.pefirbuf[i6] + gfc.nsPsy.pefirbuf[18 - i6]) * fircoef[i6];
            }
            float f3 = ((gfc.mode_gr * 3350) * gfc.channels_out) / f2;
            for (int gr4 = 0; gr4 < gfc.mode_gr; gr4++) {
                for (int ch7 = 0; ch7 < gfc.channels_out; ch7++) {
                    float[] fArr5 = pe_use[gr4];
                    fArr5[ch7] = fArr5[ch7] * f3;
                }
            }
        }
        gfc.iteration_loop.iteration_loop(gfp, pe_use, ms_ener_ratio, masking);
        this.bs.format_bitstream(gfp);
        int mp3count = this.bs.copy_buffer(gfc, mp3buf, mp3bufPos, mp3buf_size, 1);
        if (gfp.bWriteVbrTag) {
            this.vbr.addVbrFrame(gfp);
        }
        if (gfp.analysis && gfc.pinfo != null) {
            for (int ch8 = 0; ch8 < gfc.channels_out; ch8++) {
                for (int j = 0; j < 272; j++) {
                    gfc.pinfo.pcmdata[ch8][j] = gfc.pinfo.pcmdata[ch8][gfp.getFrameSize() + j];
                }
                for (int j2 = FFTOFFSET; j2 < 1600; j2++) {
                    gfc.pinfo.pcmdata[ch8][j2] = inbuf[ch8][j2 - 272];
                }
            }
            this.qupvt.set_frame_pinfo(gfp, masking);
        }
        updateStats(gfc);
        return mp3count;
    }
}
