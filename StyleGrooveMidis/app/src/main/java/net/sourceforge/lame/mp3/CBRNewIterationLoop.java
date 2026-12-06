package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public final class CBRNewIterationLoop implements IIterationLoop {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final Quantize quantize;

    CBRNewIterationLoop(Quantize quantize) {
        this.quantize = quantize;
    }

    @Override // net.sourceforge.lame.mp3.IIterationLoop
    public void iteration_loop(LameGlobalFlags gfp, float[][] pe, float[] ms_ener_ratio, III_psy_ratio[][] ratio) {
        int gr;
        int mean_bits;
        float masking_lower_db;
        int ch;
        LameGlobalFlags lameGlobalFlags = gfp;
        LameInternalFlags gfc = lameGlobalFlags.internal_flags;
        float[] l3_xmin = new float[39];
        float[] xrpow = new float[Encoder.ENCDELAY];
        int i = 2;
        int[] targ_bits = new int[2];
        IIISideInfo l3_side = gfc.l3_side;
        MeanBits mb = new MeanBits(0);
        this.quantize.rv.ResvFrameBegin(lameGlobalFlags, mb);
        int mean_bits2 = mb.bits;
        int gr2 = 0;
        while (gr2 < gfc.mode_gr) {
            int gr3 = gr2;
            int mean_bits3 = mean_bits2;
            int max_bits = this.quantize.qupvt.on_pe(gfp, pe, targ_bits, mean_bits2, gr2, gr3);
            if (gfc.mode_ext != i) {
                gr = gr3;
                mean_bits = mean_bits3;
            } else {
                gr = gr3;
                this.quantize.ms_convert(gfc.l3_side, gr);
                mean_bits = mean_bits3;
                this.quantize.qupvt.reduce_side(targ_bits, ms_ener_ratio[gr], mean_bits, max_bits);
            }
            int ch2 = 0;
            while (ch2 < gfc.channels_out) {
                GrInfo cod_info = l3_side.tt[gr][ch2];
                if (cod_info.block_type != i) {
                    masking_lower_db = gfc.PSY.mask_adjust - 0.0f;
                } else {
                    masking_lower_db = gfc.PSY.mask_adjust_short - 0.0f;
                }
                int[] targ_bits2 = targ_bits;
                gfc.masking_lower = (float) Math.pow(10.0d, ((double) masking_lower_db) * 0.1d);
                this.quantize.init_outer_loop(gfc, cod_info);
                if (!this.quantize.init_xrpow(gfc, cod_info, xrpow)) {
                    ch = ch2;
                } else {
                    this.quantize.qupvt.calc_xmin(lameGlobalFlags, ratio[gr][ch2], cod_info, l3_xmin);
                    ch = ch2;
                    this.quantize.outer_loop(gfp, cod_info, l3_xmin, xrpow, ch, targ_bits2[ch2]);
                }
                int ch3 = ch;
                this.quantize.iteration_finish_one(gfc, gr, ch3);
                if (cod_info.part2_3_length > 4095) {
                    throw new AssertionError();
                }
                if (cod_info.part2_3_length <= targ_bits2[ch3]) {
                    ch2 = ch3 + 1;
                    mean_bits = mean_bits;
                    gr = gr;
                    targ_bits = targ_bits2;
                    l3_xmin = l3_xmin;
                    max_bits = max_bits;
                    i = 2;
                    lameGlobalFlags = gfp;
                } else {
                    throw new AssertionError();
                }
            }
            gr2 = gr + 1;
            mean_bits2 = mean_bits;
            l3_xmin = l3_xmin;
            i = 2;
            lameGlobalFlags = gfp;
        }
        this.quantize.rv.ResvFrameEnd(gfc, mean_bits2);
    }
}
