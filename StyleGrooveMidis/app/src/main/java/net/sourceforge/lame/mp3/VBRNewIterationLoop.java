package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes8.dex */
public final class VBRNewIterationLoop implements IIterationLoop {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final Quantize quantize;

    VBRNewIterationLoop(Quantize quantize) {
        this.quantize = quantize;
    }

    @Override // net.sourceforge.lame.mp3.IIterationLoop
    public final void iteration_loop(LameGlobalFlags gfp, float[][] pe, float[] ms_ener_ratio, III_psy_ratio[][] ratio) {
        LameInternalFlags gfc = gfp.internal_flags;
        float[][][] l3_xmin = (float[][][]) Array.newInstance((Class<?>) Float.TYPE, 2, 2, 39);
        float[][][] xrpow = (float[][][]) Array.newInstance((Class<?>) Float.TYPE, 2, 2, Encoder.ENCDELAY);
        int[] frameBits = new int[15];
        int[][] max_bits = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
        IIISideInfo l3_side = gfc.l3_side;
        int analog_silence = this.quantize.VBR_new_prepare(gfp, pe, ratio, l3_xmin, frameBits, max_bits);
        for (int gr = 0; gr < gfc.mode_gr; gr++) {
            for (int ch = 0; ch < gfc.channels_out; ch++) {
                GrInfo cod_info = l3_side.tt[gr][ch];
                if (!this.quantize.init_xrpow(gfc, cod_info, xrpow[gr][ch])) {
                    max_bits[gr][ch] = 0;
                }
            }
        }
        int used_bits = this.quantize.vbr.VBR_encode_frame(gfc, xrpow, l3_xmin, max_bits);
        if (!gfp.free_format) {
            if (analog_silence != 0 && gfp.VBR_hard_min == 0) {
                gfc.bitrate_index = 1;
            } else {
                gfc.bitrate_index = gfc.VBR_min_bitrate;
            }
            while (gfc.bitrate_index < gfc.VBR_max_bitrate && used_bits > frameBits[gfc.bitrate_index]) {
                gfc.bitrate_index++;
            }
            if (gfc.bitrate_index > gfc.VBR_max_bitrate) {
                gfc.bitrate_index = gfc.VBR_max_bitrate;
            }
        } else {
            gfc.bitrate_index = 0;
        }
        if (used_bits > frameBits[gfc.bitrate_index]) {
            throw new RuntimeException("INTERNAL ERROR IN VBR NEW CODE, please send bug report");
        }
        MeanBits mb = new MeanBits(0);
        int fullframebits = this.quantize.rv.ResvFrameBegin(gfp, mb);
        int mean_bits = mb.bits;
        if (used_bits > fullframebits) {
            throw new AssertionError();
        }
        for (int gr2 = 0; gr2 < gfc.mode_gr; gr2++) {
            int ch2 = 0;
            while (ch2 < gfc.channels_out) {
                GrInfo cod_info2 = l3_side.tt[gr2][ch2];
                this.quantize.rv.ResvAdjust(gfc, cod_info2);
                ch2++;
                analog_silence = analog_silence;
            }
        }
        this.quantize.rv.ResvFrameEnd(gfc, mean_bits);
    }
}
