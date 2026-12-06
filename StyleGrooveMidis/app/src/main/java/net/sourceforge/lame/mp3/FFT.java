package net.sourceforge.lame.mp3;

import net.duceng.midi.MetaTimeSignature;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes8.dex */
public class FFT {
    private static final float[] costab = {0.9238795f, 0.38268343f, 0.9951847f, 0.09801714f, 0.9996988f, 0.024541229f, 0.99998116f, 0.0061358847f};
    private static final byte[] rv_tbl = {0, -128, 64, -64, 32, -96, 96, -32, 16, -112, 80, -48, 48, -80, 112, -16, 8, -120, 72, -56, 40, -88, 104, -24, MetaTimeSignature.DEFAULT_METER, -104, 88, -40, 56, -72, 120, -8, 4, -124, 68, -60, 36, -92, 100, -28, 20, -108, 84, -44, 52, -76, 116, -12, 12, -116, 76, -52, 44, -84, 108, -20, 28, -100, 92, -36, 60, -68, 124, -4, 2, -126, 66, -62, 34, -94, 98, -30, 18, -110, 82, -46, 50, -78, 114, -14, 10, -118, 74, -54, 42, -86, 106, -22, 26, -102, 90, -38, 58, -70, 122, -6, 6, -122, 70, -58, 38, -90, 102, -26, 22, -106, 86, -42, 54, -74, 118, -10, 14, -114, 78, -50, 46, -82, 110, -18, 30, -98, 94, -34, 62, -66, 126, -2};
    private static float[] window = new float[Encoder.BLKSIZE];
    private static float[] window_s = new float[Synth.WAH_PROGRAM];

    private void fht(float[] fz, int fzPos, int n) {
        int tri = 0;
        int n2 = n << 1;
        int fn = fzPos + n2;
        int k4 = 4;
        do {
            int kx = k4 >> 1;
            int k1 = k4;
            int k2 = k4 << 1;
            int k3 = k2 + k1;
            k4 = k2 << 1;
            int fi = fzPos;
            int gi = fi + kx;
            do {
                float f1 = fz[fi + 0] - fz[fi + k1];
                float f0 = fz[fi + 0] + fz[fi + k1];
                float f3 = fz[fi + k2] - fz[fi + k3];
                float f2 = fz[fi + k2] + fz[fi + k3];
                fz[fi + k2] = f0 - f2;
                fz[fi + 0] = f0 + f2;
                fz[fi + k3] = f1 - f3;
                fz[fi + k1] = f1 + f3;
                float f4 = fz[gi + 0] - fz[gi + k1];
                float f5 = fz[gi + 0] + fz[gi + k1];
                float f6 = fz[gi + k3] * 1.4142135f;
                float f7 = fz[gi + k2] * 1.4142135f;
                fz[gi + k2] = f5 - f7;
                fz[gi + 0] = f5 + f7;
                fz[gi + k3] = f4 - f6;
                fz[gi + k1] = f4 + f6;
                gi += k4;
                fi += k4;
            } while (fi < fn);
            float c1 = costab[tri + 0];
            float s1 = costab[tri + 1];
            for (int i = 1; i < kx; i++) {
                float c2 = 1.0f - ((s1 * 2.0f) * s1);
                float s2 = 2.0f * s1 * c1;
                int fi2 = fzPos + i;
                int gi2 = (fzPos + k1) - i;
                do {
                    int gi3 = fi2 + k1;
                    float b = (fz[gi3] * s2) - (fz[gi2 + k1] * c2);
                    float a = (fz[fi2 + k1] * c2) + (fz[gi2 + k1] * s2);
                    float f8 = fz[fi2 + 0] - a;
                    float f9 = fz[fi2 + 0] + a;
                    float g1 = fz[gi2 + 0] - b;
                    float g0 = fz[gi2 + 0] + b;
                    float b2 = (fz[fi2 + k3] * s2) - (fz[gi2 + k3] * c2);
                    float a2 = (fz[fi2 + k3] * c2) + (fz[gi2 + k3] * s2);
                    float f10 = fz[fi2 + k2] - a2;
                    float f11 = fz[fi2 + k2] + a2;
                    float g3 = fz[gi2 + k2] - b2;
                    float g2 = fz[gi2 + k2] + b2;
                    float b3 = (s1 * f11) - (c1 * g3);
                    float a3 = (c1 * f11) + (s1 * g3);
                    fz[fi2 + k2] = f9 - a3;
                    fz[fi2 + 0] = f9 + a3;
                    fz[gi2 + k3] = g1 - b3;
                    fz[gi2 + k1] = g1 + b3;
                    float b4 = (c1 * g2) - (s1 * f10);
                    float a4 = (s1 * g2) + (c1 * f10);
                    fz[gi2 + k2] = g0 - a4;
                    fz[gi2 + 0] = g0 + a4;
                    fz[fi2 + k3] = f8 - b4;
                    fz[fi2 + k1] = f8 + b4;
                    gi2 += k4;
                    fi2 += k4;
                } while (fi2 < fn);
                float c3 = c1;
                c1 = (costab[tri + 0] * c3) - (costab[tri + 1] * s1);
                s1 = (costab[tri + 1] * c3) + (costab[tri + 0] * s1);
            }
            tri += 2;
        } while (k4 < n2);
    }

    public final void fft_short(LameInternalFlags gfc, float[][] x_real, int chn, float[][] buffer, int bufPos) {
        for (int b = 0; b < 3; b++) {
            int x = Synth.WAH_PROGRAM;
            short k = (short) ((b + 1) * 192);
            int j = 31;
            do {
                int i = rv_tbl[j << 2] & 255;
                float f0 = window_s[i] * buffer[chn][bufPos + i + k];
                float w = window_s[127 - i] * buffer[chn][bufPos + i + k + Synth.WAH_PROGRAM];
                float f1 = f0 - w;
                float f2 = f0 + w;
                float f3 = window_s[i + 64] * buffer[chn][bufPos + i + k + 64];
                float w2 = window_s[63 - i] * buffer[chn][bufPos + i + k + 192];
                float w3 = f3 - w2;
                float f4 = f3 + w2;
                x -= 4;
                x_real[b][x + 0] = f2 + f4;
                x_real[b][x + 2] = f2 - f4;
                x_real[b][x + 1] = f1 + w3;
                x_real[b][x + 3] = f1 - w3;
                float f5 = window_s[i + 1] * buffer[chn][bufPos + i + k + 1];
                float w4 = window_s[126 - i] * buffer[chn][bufPos + i + k + 129];
                float f6 = f5 - w4;
                float f7 = f5 + w4;
                float f8 = window_s[i + 65] * buffer[chn][bufPos + i + k + 65];
                float w5 = window_s[62 - i] * buffer[chn][bufPos + i + k + 193];
                float w6 = f8 - w5;
                float f9 = f8 + w5;
                x_real[b][x + Synth.WAH_PROGRAM + 0] = f7 + f9;
                x_real[b][x + Synth.WAH_PROGRAM + 2] = f7 - f9;
                x_real[b][x + Synth.WAH_PROGRAM + 1] = f6 + w6;
                x_real[b][x + Synth.WAH_PROGRAM + 3] = f6 - w6;
                j--;
            } while (j >= 0);
            fht(x_real[b], x, Synth.WAH_PROGRAM);
        }
    }

    public final void fft_long(LameInternalFlags gfc, float[] y, int chn, float[][] buffer, int bufPos) {
        int jj = 127;
        int x = 512;
        do {
            int i = rv_tbl[jj] & 255;
            float f0 = window[i] * buffer[chn][bufPos + i];
            float w = window[i + 512] * buffer[chn][bufPos + i + 512];
            float f1 = f0 - w;
            float f2 = f0 + w;
            float f3 = window[i + 256] * buffer[chn][bufPos + i + 256];
            float w2 = window[i + 768] * buffer[chn][bufPos + i + 768];
            float w3 = f3 - w2;
            float f4 = f3 + w2;
            x -= 4;
            y[x + 0] = f2 + f4;
            y[x + 2] = f2 - f4;
            y[x + 1] = f1 + w3;
            y[x + 3] = f1 - w3;
            float f5 = window[i + 1] * buffer[chn][bufPos + i + 1];
            float w4 = window[i + Encoder.HBLKSIZE] * buffer[chn][bufPos + i + Encoder.HBLKSIZE];
            float f6 = f5 - w4;
            float f7 = f5 + w4;
            float f8 = window[i + 257] * buffer[chn][bufPos + i + 257];
            float w5 = window[i + 769] * buffer[chn][bufPos + i + 769];
            float w6 = f8 - w5;
            float f9 = f8 + w5;
            y[x + 512 + 0] = f7 + f9;
            y[x + 512 + 2] = f7 - f9;
            y[x + 512 + 1] = f6 + w6;
            y[x + 512 + 3] = f6 - w6;
            jj--;
        } while (jj >= 0);
        fht(y, x, 512);
    }

    public final void init_fft(LameInternalFlags gfc) {
        for (int i = 0; i < 1024; i++) {
            window[i] = (float) ((0.42d - (Math.cos(((((double) i) + 0.5d) * 6.283185307179586d) / 1024.0d) * 0.5d)) + (Math.cos(((((double) i) + 0.5d) * 12.566370614359172d) / 1024.0d) * 0.08d));
        }
        for (int i2 = 0; i2 < 128; i2++) {
            window_s[i2] = (float) ((1.0d - Math.cos(((((double) i2) + 0.5d) * 6.283185307179586d) / 256.0d)) * 0.5d);
        }
    }
}
