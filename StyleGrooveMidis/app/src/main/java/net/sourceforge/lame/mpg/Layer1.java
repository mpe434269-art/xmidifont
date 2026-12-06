package net.sourceforge.lame.mpg;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes3.dex */
public class Layer1 {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private Common common;
    private Decode decode;

    public Layer1(Common c, Decode d) {
        this.common = c;
        this.decode = d;
    }

    private void I_step_one(MPGLib.mpstr_tag mp, int[] balloc, int[] scale_index, Frame fr) {
        int ba = 0;
        int sca = 0;
        if (fr.stereo != 1 && fr.stereo != 2) {
            throw new AssertionError();
        }
        if (fr.stereo == 2) {
            int jsbound = fr.jsbound;
            for (int i = 0; i < jsbound; i++) {
                int ba2 = ba + 1;
                balloc[ba] = this.common.getbits(mp, 4);
                ba = ba2 + 1;
                balloc[ba2] = this.common.getbits(mp, 4);
            }
            int i2 = jsbound;
            while (i2 < 32) {
                balloc[ba] = this.common.getbits(mp, 4);
                i2++;
                ba++;
            }
            int ba3 = 0;
            int i3 = 0;
            while (i3 < jsbound) {
                int i4 = balloc[ba3];
                balloc[ba3] = i4 + 1;
                if (i4 != 0) {
                    scale_index[sca] = this.common.getbits(mp, 6);
                    sca++;
                }
                int sca2 = ba3 + 1;
                if (balloc[ba3] != 0) {
                    scale_index[sca] = this.common.getbits(mp, 6);
                    sca++;
                }
                i3++;
                ba3 = sca2;
            }
            int i5 = jsbound;
            while (i5 < 32) {
                int ba4 = ba3 + 1;
                if (balloc[ba3] != 0) {
                    int sca3 = sca + 1;
                    scale_index[sca] = this.common.getbits(mp, 6);
                    sca = sca3 + 1;
                    scale_index[sca3] = this.common.getbits(mp, 6);
                }
                i5++;
                ba3 = ba4;
            }
            return;
        }
        int i6 = 0;
        while (i6 < 32) {
            balloc[ba] = this.common.getbits(mp, 4);
            i6++;
            ba++;
        }
        int ba5 = 0;
        int i7 = 0;
        while (i7 < 32) {
            int ba6 = ba5 + 1;
            if (balloc[ba5] != 0) {
                scale_index[sca] = this.common.getbits(mp, 6);
                sca++;
            }
            i7++;
            ba5 = ba6;
        }
    }

    private void I_step_two(MPGLib.mpstr_tag mp, float[][] fraction, int[] balloc, int[] scale_index, Frame fr) {
        int[] smpb = new int[64];
        int sca = 0;
        if (fr.stereo != 1 && fr.stereo != 2) {
            throw new AssertionError();
        }
        if (fr.stereo == 2) {
            int jsbound = fr.jsbound;
            int f0 = 0;
            int f1 = 0;
            int n = 0;
            int sample = 0;
            int i = 0;
            while (i < jsbound) {
                int ba = n + 1;
                int n2 = balloc[n];
                if (n2 != 0) {
                    smpb[sample] = this.common.getbits(mp, n2 + 1);
                    sample++;
                }
                int ba2 = ba + 1;
                int n3 = balloc[ba];
                if (n3 != 0) {
                    smpb[sample] = this.common.getbits(mp, n3 + 1);
                    sample++;
                }
                i++;
                n = ba2;
            }
            int i2 = jsbound;
            while (i2 < 32) {
                int ba3 = n + 1;
                int n4 = balloc[n];
                if (n4 != 0) {
                    smpb[sample] = this.common.getbits(mp, n4 + 1);
                    sample++;
                }
                i2++;
                n = ba3;
            }
            int n5 = 0;
            int sample2 = 0;
            int i3 = 0;
            while (i3 < jsbound) {
                int ba4 = n5 + 1;
                int n6 = balloc[n5];
                if (n6 != 0) {
                    fraction[0][f0] = (((-1) << n6) + smpb[sample2] + 1) * this.common.muls[n6 + 1][scale_index[sca]];
                    f0++;
                    sample2++;
                    sca++;
                } else {
                    fraction[0][f0] = 0.0f;
                    f0++;
                }
                int f2 = ba4 + 1;
                int n7 = balloc[ba4];
                if (n7 != 0) {
                    fraction[1][f1] = (((-1) << n7) + smpb[sample2] + 1) * this.common.muls[n7 + 1][scale_index[sca]];
                    f1++;
                    sample2++;
                    sca++;
                } else {
                    fraction[1][f1] = 0.0f;
                    f1++;
                }
                i3++;
                n5 = f2;
            }
            int i4 = jsbound;
            while (i4 < 32) {
                int ba5 = n5 + 1;
                int n8 = balloc[n5];
                if (n8 != 0) {
                    int sample3 = sample2 + 1;
                    float samp = ((-1) << n8) + smpb[sample2] + 1;
                    int sca2 = sca + 1;
                    fraction[0][f0] = this.common.muls[n8 + 1][scale_index[sca]] * samp;
                    fraction[1][f1] = this.common.muls[n8 + 1][scale_index[sca2]] * samp;
                    f1++;
                    sample2 = sample3;
                    f0++;
                    sca = sca2 + 1;
                } else {
                    float[] fArr = fraction[0];
                    fraction[1][f1] = 0.0f;
                    fArr[f0] = 0.0f;
                    f0++;
                    f1++;
                }
                i4++;
                n5 = ba5;
            }
            for (int i5 = fr.down_sample_sblimit; i5 < 32; i5++) {
                float[] fArr2 = fraction[0];
                fraction[1][i5] = 0.0f;
                fArr2[i5] = 0.0f;
            }
            return;
        }
        int f3 = 0;
        int n9 = 0;
        int sample4 = 0;
        int i6 = 0;
        while (i6 < 32) {
            int ba6 = n9 + 1;
            int n10 = balloc[n9];
            if (n10 != 0) {
                smpb[sample4] = this.common.getbits(mp, n10 + 1);
                sample4++;
            }
            i6++;
            n9 = ba6;
        }
        int n11 = 0;
        int i7 = 0;
        int sample5 = 0;
        while (i7 < 32) {
            int ba7 = n11 + 1;
            int n12 = balloc[n11];
            if (n12 != 0) {
                fraction[0][f3] = (((-1) << n12) + smpb[sample5] + 1) * this.common.muls[n12 + 1][scale_index[sca]];
                f3++;
                sample5++;
                sca++;
            } else {
                fraction[0][f3] = 0.0f;
                f3++;
            }
            i7++;
            n11 = ba7;
        }
        int ba8 = fr.down_sample_sblimit;
        for (int i8 = ba8; i8 < 32; i8++) {
            fraction[0][i8] = 0.0f;
        }
    }

    public int do_layer1(MPGLib.mpstr_tag mp, float[] pcm_sample, MPGLib.ProcessedBytes pcm_point) {
        char c;
        int[] balloc = new int[64];
        int[] scale_index = new int[64];
        char c2 = 1;
        float[][] fraction = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, 32);
        Frame fr = mp.fr;
        int stereo = fr.stereo;
        int single = fr.single;
        fr.jsbound = fr.mode == 1 ? (fr.mode_ext << 2) + 4 : 32;
        int single2 = (stereo == 1 || single == 3) ? 0 : single;
        I_step_one(mp, balloc, scale_index, fr);
        int clip = 0;
        int i = 0;
        while (i < 12) {
            I_step_two(mp, fraction, balloc, scale_index, fr);
            if (single2 >= 0) {
                clip += this.decode.synth1to1mono(mp, fraction[single2], 0, pcm_sample, pcm_point);
                c = c2;
            } else {
                MPGLib.ProcessedBytes p1 = new MPGLib.ProcessedBytes();
                p1.pb = pcm_point.pb;
                c = c2;
                clip = clip + this.decode.synth_1to1(mp, fraction[0], 0, 0, pcm_sample, p1) + this.decode.synth_1to1(mp, fraction[c], 0, 1, pcm_sample, pcm_point);
            }
            i++;
            stereo = stereo;
            fr = fr;
            c2 = c;
            scale_index = scale_index;
        }
        return clip;
    }
}
