package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes8.dex */
public final class ABRIterationLoop implements IIterationLoop {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final Quantize quantize;

    ABRIterationLoop(Quantize quantize) {
        this.quantize = quantize;
    }

    @Override // net.sourceforge.lame.mp3.IIterationLoop
    public final void iteration_loop(LameGlobalFlags gfp, float[][] pe, float[] ms_ener_ratio, III_psy_ratio[][] ratio) {
        float masking_lower_db;
        LameInternalFlags gfc = gfp.internal_flags;
        float[] l3_xmin = new float[39];
        float[] xrpow = new float[Encoder.ENCDELAY];
        int i = 2;
        int gr = 0;
        int[][] targ_bits = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
        int[] max_frame_bits = new int[1];
        int[] analog_silence_bits = new int[1];
        IIISideInfo l3_side = gfc.l3_side;
        IIISideInfo l3_side2 = l3_side;
        this.quantize.calc_target_bits(gfp, pe, ms_ener_ratio, targ_bits, analog_silence_bits, max_frame_bits);
        int gr2 = 0;
        while (gr2 < gfc.mode_gr) {
            if (gfc.mode_ext == i) {
                this.quantize.ms_convert(gfc.l3_side, gr2);
            }
            int ch = 0;
            while (ch < gfc.channels_out) {
                GrInfo cod_info = l3_side2.tt[gr2][ch];
                if (cod_info.block_type != i) {
                    masking_lower_db = gfc.PSY.mask_adjust - 0.0f;
                } else {
                    masking_lower_db = gfc.PSY.mask_adjust_short - 0.0f;
                }
                IIISideInfo l3_side3 = l3_side2;
                gfc.masking_lower = (float) Math.pow(10.0d, ((double) masking_lower_db) * 0.1d);
                this.quantize.init_outer_loop(gfc, cod_info);
                if (this.quantize.init_xrpow(gfc, cod_info, xrpow)) {
                    int ath_over = this.quantize.qupvt.calc_xmin(gfp, ratio[gr2][ch], cod_info, l3_xmin);
                    if (ath_over == 0) {
                        targ_bits[gr2][ch] = analog_silence_bits[gr];
                    }
                    this.quantize.outer_loop(gfp, cod_info, l3_xmin, xrpow, ch, targ_bits[gr2][ch]);
                }
                int ch2 = ch;
                this.quantize.iteration_finish_one(gfc, gr2, ch2);
                ch = ch2 + 1;
                gr2 = gr2;
                l3_side2 = l3_side3;
                i = 2;
                gr = 0;
            }
            gr2++;
            i = 2;
            gr = 0;
        }
        gfc.bitrate_index = gfc.VBR_min_bitrate;
        int mean_bits = 0;
        while (gfc.bitrate_index <= gfc.VBR_max_bitrate) {
            MeanBits mb = new MeanBits(mean_bits);
            int rc = this.quantize.rv.ResvFrameBegin(gfp, mb);
            mean_bits = mb.bits;
            if (rc >= 0) {
                break;
            } else {
                gfc.bitrate_index++;
            }
        }
        if (gfc.bitrate_index > gfc.VBR_max_bitrate) {
            throw new AssertionError();
        }
        this.quantize.rv.ResvFrameEnd(gfc, mean_bits);
    }
}
