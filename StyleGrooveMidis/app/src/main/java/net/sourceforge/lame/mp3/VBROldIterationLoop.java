package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes8.dex */
public final class VBROldIterationLoop implements IIterationLoop {
    private final Quantize quantize;

    VBROldIterationLoop(Quantize quantize) {
        this.quantize = quantize;
    }

    /* JADX WARN: Code duplicated, block: B:47:0x0166 */
    /* JADX WARN: Code duplicated, block: B:48:0x0149 */
    @Override // net.sourceforge.lame.mp3.IIterationLoop
    public void iteration_loop(LameGlobalFlags gfp, float[][] pe, float[] ms_ener_ratio, III_psy_ratio[][] ratio) {
        LameGlobalFlags lameGlobalFlags;
        int[][] min_bits;
        int bits;
        int ch;
        int gr;
        LameInternalFlags gfc = gfp.internal_flags;
        float[][][] l3_xmin = (float[][][]) Array.newInstance((Class<?>) Float.TYPE, 2, 2, 39);
        float[] xrpow = new float[Encoder.ENCDELAY];
        int[][] bands = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
        int[] frameBits = new int[15];
        int[][] min_bits2 = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
        int[][] max_bits = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
        IIISideInfo l3_side = gfc.l3_side;
        int[][] max_bits2 = max_bits;
        int[][] min_bits3 = min_bits2;
        int analog_silence = this.quantize.VBR_old_prepare(gfp, pe, ms_ener_ratio, ratio, l3_xmin, frameBits, min_bits2, max_bits2, bands);
        int mean_bits = 0;
        while (true) {
            int used_bits = 0;
            int gr2 = 0;
            while (gr2 < gfc.mode_gr) {
                int used_bits2 = used_bits;
                int ch2 = 0;
                while (ch2 < used_bits) {
                    GrInfo cod_info = l3_side.tt[gr2][ch2];
                    boolean ret = this.quantize.init_xrpow(gfc, cod_info, xrpow);
                    if (ret) {
                        int[][] max_bits3 = max_bits2;
                        if (max_bits3[gr2][ch2] == 0) {
                            ch = ch2;
                            gr = gr2;
                        } else {
                            ch = ch2;
                            gr = gr2;
                            this.quantize.VBR_encode_granule(gfp, cod_info, l3_xmin[gr2][ch2], xrpow, ch2, min_bits3[gr2][ch2], max_bits3[gr2][ch2]);
                            if ((gfc.substep_shaping & 1) != 0) {
                                this.quantize.trancate_smallspectrums(gfc, l3_side.tt[gr][ch], l3_xmin[gr][ch], xrpow);
                            }
                            int usedB = cod_info.part2_3_length + cod_info.part2_length;
                            used_bits2 += usedB;
                        }
                    } else {
                        ch = ch2;
                        gr = gr2;
                    }
                    ch2 = ch + 1;
                    gr2 = gr;
                    min_bits3 = min_bits3;
                    max_bits2 = max_bits2;
                }
                gr2++;
                used_bits = used_bits2;
                max_bits2 = max_bits2;
            }
            int[][] min_bits4 = min_bits3;
            int[][] max_bits4 = max_bits2;
            if (analog_silence == 0) {
                lameGlobalFlags = gfp;
                min_bits = min_bits4;
            } else {
                lameGlobalFlags = gfp;
                min_bits = min_bits4;
                if (lameGlobalFlags.VBR_hard_min == 0) {
                    gfc.bitrate_index = 1;
                }
                while (gfc.bitrate_index < gfc.VBR_max_bitrate && used_bits > frameBits[gfc.bitrate_index]) {
                    gfc.bitrate_index++;
                }
                MeanBits mb = new MeanBits(mean_bits);
                bits = this.quantize.rv.ResvFrameBegin(lameGlobalFlags, mb);
                mean_bits = mb.bits;
                if (used_bits <= bits) {
                    break;
                }
                this.quantize.bitpressure_strategy(gfc, l3_xmin, min_bits, max_bits4);
                min_bits3 = min_bits;
                max_bits2 = max_bits4;
            }
            gfc.bitrate_index = gfc.VBR_min_bitrate;
            while (gfc.bitrate_index < gfc.VBR_max_bitrate) {
                gfc.bitrate_index++;
            }
            MeanBits mb2 = new MeanBits(mean_bits);
            bits = this.quantize.rv.ResvFrameBegin(lameGlobalFlags, mb2);
            mean_bits = mb2.bits;
            if (used_bits <= bits) {
                break;
            } else {
                this.quantize.bitpressure_strategy(gfc, l3_xmin, min_bits, max_bits4);
                min_bits3 = min_bits;
                max_bits2 = max_bits4;
            }
        }
        for (int gr3 = 0; gr3 < gfc.mode_gr; gr3++) {
            for (int ch3 = 0; ch3 < gfc.channels_out; ch3++) {
                this.quantize.iteration_finish_one(gfc, gr3, ch3);
            }
        }
        this.quantize.rv.ResvFrameEnd(gfc, mean_bits);
    }
}
