package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
final class LongBlockConstrain implements VBRQuantize.alloc_sf_f {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final VBRQuantize vbrQuantize;

    LongBlockConstrain(VBRQuantize vbrQuantize) {
        this.vbrQuantize = vbrQuantize;
    }

    @Override // net.sourceforge.lame.mp3.VBRQuantize.alloc_sf_f
    public void alloc(VBRQuantize.algo_t that, int[] vbrsf, int[] vbrsfmin, int vbrmax) {
        int a;
        GrInfo cod_info;
        int[] max_rangep;
        GrInfo cod_info2 = that.cod_info;
        LameInternalFlags gfc = that.gfc;
        int maxminsfb = that.mingain_l;
        int delta = 0;
        int vm0p = 1;
        int v0 = 1;
        int psymax = cod_info2.psymax;
        int[] max_rangep2 = gfc.mode_gr == 2 ? VBRQuantize.max_range_long : VBRQuantize.max_range_long_lsf_pretab;
        int maxover0 = 0;
        int maxover1 = 0;
        int maxover0p = 0;
        int maxover1p = 0;
        int sfb = 0;
        while (sfb < psymax) {
            int vm1p = v0;
            if (vbrsf[sfb] < vbrsfmin[sfb]) {
                throw new AssertionError();
            }
            int v = vbrmax - vbrsf[sfb];
            if (delta < v) {
                delta = v;
            }
            int v1 = v - (VBRQuantize.max_range_long[sfb] * 2);
            int delta2 = delta;
            int delta3 = v - (VBRQuantize.max_range_long[sfb] * 4);
            GrInfo cod_info3 = cod_info2;
            int v0p = v - ((max_rangep2[sfb] + this.vbrQuantize.qupvt.pretab[sfb]) * 2);
            int[] max_rangep3 = max_rangep2;
            int v1p = v - ((max_rangep2[sfb] + this.vbrQuantize.qupvt.pretab[sfb]) * 4);
            if (maxover0 < v1) {
                maxover0 = v1;
            }
            if (maxover1 < delta3) {
                maxover1 = delta3;
            }
            if (maxover0p < v0p) {
                maxover0p = v0p;
            }
            if (maxover1p < v1p) {
                maxover1p = v1p;
            }
            sfb++;
            v0 = vm1p;
            delta = delta2;
            cod_info2 = cod_info3;
            max_rangep2 = max_rangep3;
        }
        GrInfo cod_info4 = cod_info2;
        int vm1p2 = v0;
        int[] max_rangep4 = max_rangep2;
        if (1 != 1) {
            a = vm1p2;
        } else {
            int gain = vbrmax - maxover0p;
            if (gain < maxminsfb) {
                gain = maxminsfb;
            }
            int sfb2 = 0;
            while (true) {
                if (sfb2 >= psymax) {
                    a = vm1p2;
                    break;
                }
                int a2 = (gain - vbrsfmin[sfb2]) - (this.vbrQuantize.qupvt.pretab[sfb2] * 2);
                if (a2 > 0) {
                    sfb2++;
                } else {
                    vm0p = 0;
                    a = 0;
                    break;
                }
            }
        }
        if (a == 1) {
            int gain2 = vbrmax - maxover1p;
            if (gain2 < maxminsfb) {
                gain2 = maxminsfb;
            }
            for (int sfb3 = 0; sfb3 < psymax; sfb3++) {
                int b = (gain2 - vbrsfmin[sfb3]) - (this.vbrQuantize.qupvt.pretab[sfb3] * 4);
                if (b <= 0) {
                    a = 0;
                    break;
                }
            }
        }
        if (vm0p == 0) {
            maxover0p = maxover0;
        }
        if (a == 0) {
            maxover1p = maxover1;
        }
        if (gfc.noise_shaping != 2) {
            maxover1 = maxover0;
            maxover1p = maxover0p;
        }
        int mover = Math.min(Math.min(Math.min(maxover0, maxover0p), maxover1), maxover1p);
        if (delta > mover) {
            delta = mover;
        }
        int vbrmax2 = vbrmax - delta;
        if (vbrmax2 < maxminsfb) {
            vbrmax2 = maxminsfb;
        }
        int maxover0p2 = maxover0p - mover;
        int maxover2 = maxover1 - mover;
        int maxover1p2 = maxover1p - mover;
        if (maxover0 - mover == 0) {
            cod_info = cod_info4;
            cod_info.scalefac_scale = 0;
            cod_info.preflag = 0;
            max_rangep = VBRQuantize.max_range_long;
        } else {
            cod_info = cod_info4;
            if (maxover0p2 == 0) {
                cod_info.scalefac_scale = 0;
                cod_info.preflag = 1;
            } else if (maxover2 == 0) {
                cod_info.scalefac_scale = 1;
                cod_info.preflag = 0;
                max_rangep = VBRQuantize.max_range_long;
            } else {
                if (maxover1p2 != 0) {
                    throw new AssertionError();
                }
                cod_info.scalefac_scale = 1;
                cod_info.preflag = 1;
            }
            max_rangep = max_rangep4;
        }
        cod_info.global_gain = vbrmax2;
        if (cod_info.global_gain < 0) {
            cod_info.global_gain = 0;
        } else if (cod_info.global_gain > 255) {
            cod_info.global_gain = 255;
        }
        int[] sf_temp = new int[39];
        for (int sfb4 = 0; sfb4 < 39; sfb4++) {
            sf_temp[sfb4] = vbrsf[sfb4] - vbrmax2;
        }
        this.vbrQuantize.set_scalefacs(cod_info, vbrsfmin, sf_temp, max_rangep);
        if (!this.vbrQuantize.checkScalefactor(cod_info, vbrsfmin)) {
            throw new AssertionError();
        }
    }
}
