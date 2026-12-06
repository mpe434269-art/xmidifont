package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
final class ShortBlockConstrain implements VBRQuantize.alloc_sf_f {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final VBRQuantize vbrQuantize;

    ShortBlockConstrain(VBRQuantize vbrQuantize) {
        this.vbrQuantize = vbrQuantize;
    }

    @Override // net.sourceforge.lame.mp3.VBRQuantize.alloc_sf_f
    public void alloc(VBRQuantize.algo_t that, int[] vbrsf, int[] vbrsfmin, int vbrmax) {
        int mover;
        GrInfo cod_info = that.cod_info;
        LameInternalFlags gfc = that.gfc;
        int maxminsfb = that.mingain_l;
        int maxover0 = 0;
        int maxover1 = 0;
        int delta = 0;
        int psymax = cod_info.psymax;
        for (int sfb = 0; sfb < psymax; sfb++) {
            if (vbrsf[sfb] < vbrsfmin[sfb]) {
                throw new AssertionError();
            }
            int v = vbrmax - vbrsf[sfb];
            if (delta < v) {
                delta = v;
            }
            int v0 = v - ((VBRQuantize.max_range_short[sfb] * 2) + 56);
            int v1 = v - ((VBRQuantize.max_range_short[sfb] * 4) + 56);
            if (maxover0 < v0) {
                maxover0 = v0;
            }
            if (maxover1 < v1) {
                maxover1 = v1;
            }
        }
        if (gfc.noise_shaping == 2) {
            mover = Math.min(maxover0, maxover1);
        } else {
            mover = maxover0;
        }
        if (delta > mover) {
            delta = mover;
        }
        int vbrmax2 = vbrmax - delta;
        int maxover2 = maxover1 - mover;
        if (maxover0 - mover == 0) {
            cod_info.scalefac_scale = 0;
        } else if (maxover2 == 0) {
            cod_info.scalefac_scale = 1;
        }
        if (vbrmax2 < maxminsfb) {
            vbrmax2 = maxminsfb;
        }
        cod_info.global_gain = vbrmax2;
        if (cod_info.global_gain < 0) {
            cod_info.global_gain = 0;
        } else if (cod_info.global_gain > 255) {
            cod_info.global_gain = 255;
        }
        int[] sf_temp = new int[39];
        for (int sfb2 = 0; sfb2 < 39; sfb2++) {
            sf_temp[sfb2] = vbrsf[sfb2] - vbrmax2;
        }
        this.vbrQuantize.set_subblock_gain(cod_info, that.mingain_s, sf_temp);
        this.vbrQuantize.set_scalefacs(cod_info, vbrsfmin, sf_temp, VBRQuantize.max_range_short);
        if (!this.vbrQuantize.checkScalefactor(cod_info, vbrsfmin)) {
            throw new AssertionError();
        }
    }
}
