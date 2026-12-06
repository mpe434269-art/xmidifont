package net.sourceforge.lame.mpg;

/* JADX INFO: loaded from: classes3.dex */
public class Decode {
    private TabInit tab = new TabInit();
    private DCT64 dct64 = new DCT64();

    private int writeSampleClipped(float sum, int clip, float[] out, int outPos) {
        if (sum > 32767.0d) {
            out[outPos] = 32767.0f;
            return clip + 1;
        }
        if (sum < -32768.0d) {
            out[outPos] = -32768.0f;
            return clip + 1;
        }
        double d = sum;
        out[outPos] = (int) (sum > 0.0f ? d + 0.5d : d - 0.5d);
        return clip;
    }

    private void writeSampleUnclipped(float sum, float[] out, int outPos) {
        out[outPos] = sum;
    }

    int synth1to1mono(MPGLib.mpstr_tag mp, float[] bandPtr, int bandPos, float[] out, MPGLib.ProcessedBytes pnt) {
        float[] samples = new float[64];
        int clip = synth_1to1(mp, bandPtr, bandPos, 0, samples, new MPGLib.ProcessedBytes());
        for (int i = 0; i < samples.length; i += 2) {
            int i2 = pnt.pb;
            pnt.pb = i2 + 1;
            out[i2] = samples[i];
        }
        return clip;
    }

    void synth1to1monoUnclipped(MPGLib.mpstr_tag mp, float[] bandPtr, int bandPos, float[] out, MPGLib.ProcessedBytes pnt) {
        float[] samples = new float[64];
        synth_1to1_unclipped(mp, bandPtr, bandPos, 0, samples, new MPGLib.ProcessedBytes());
        for (int i = 0; i < samples.length; i += 2) {
            int i2 = pnt.pb;
            pnt.pb = i2 + 1;
            out[i2] = samples[i];
        }
    }

    int synth_1to1(MPGLib.mpstr_tag mp, float[] bandPtr, int bandPos, int ch, float[] out, MPGLib.ProcessedBytes pnt) {
        float[] b0;
        int bo1;
        int clip = 0;
        if (ch == 0) {
            mp.synth_bo--;
            mp.synth_bo &= 15;
        } else {
            pnt.pb++;
        }
        if ((mp.synth_bo & 1) == 0) {
            b0 = mp.synth_buffs[ch][1];
            bo1 = mp.synth_bo + 1;
            float[] bufs = new float[64];
            this.dct64.dct64_1(mp.synth_buffs[ch][0], mp.synth_bo, mp.synth_buffs[ch][1], mp.synth_bo + 1, bufs, 32, bandPtr, bandPos, this.tab.pnts);
        } else {
            b0 = mp.synth_buffs[ch][0];
            bo1 = mp.synth_bo;
            float[] bufs2 = new float[64];
            this.dct64.dct64_1(mp.synth_buffs[ch][1], (mp.synth_bo + 1) & 15, mp.synth_buffs[ch][0], mp.synth_bo, bufs2, 32, bandPtr, bandPos, this.tab.pnts);
        }
        int window = 16 - bo1;
        int b0Pos = 0;
        int j = 16;
        while (j != 0) {
            float sum = this.tab.decwin[window + 0] * b0[b0Pos + 0];
            clip = writeSampleClipped(((((((((((((((sum - (this.tab.decwin[window + 1] * b0[b0Pos + 1])) + (this.tab.decwin[window + 2] * b0[b0Pos + 2])) - (this.tab.decwin[window + 3] * b0[b0Pos + 3])) + (this.tab.decwin[window + 4] * b0[b0Pos + 4])) - (this.tab.decwin[window + 5] * b0[b0Pos + 5])) + (this.tab.decwin[window + 6] * b0[b0Pos + 6])) - (this.tab.decwin[window + 7] * b0[b0Pos + 7])) + (this.tab.decwin[window + 8] * b0[b0Pos + 8])) - (this.tab.decwin[window + 9] * b0[b0Pos + 9])) + (this.tab.decwin[window + 10] * b0[b0Pos + 10])) - (this.tab.decwin[window + 11] * b0[b0Pos + 11])) + (this.tab.decwin[window + 12] * b0[b0Pos + 12])) - (this.tab.decwin[window + 13] * b0[b0Pos + 13])) + (this.tab.decwin[window + 14] * b0[b0Pos + 14])) - (this.tab.decwin[window + 15] * b0[b0Pos + 15]), clip, out, pnt.pb);
            j--;
            b0Pos += 16;
            window += 32;
            pnt.pb += 2;
        }
        float sum2 = this.tab.decwin[window + 0] * b0[b0Pos + 0];
        int clip2 = writeSampleClipped(sum2 + (this.tab.decwin[window + 2] * b0[b0Pos + 2]) + (this.tab.decwin[window + 4] * b0[b0Pos + 4]) + (this.tab.decwin[window + 6] * b0[b0Pos + 6]) + (this.tab.decwin[window + 8] * b0[b0Pos + 8]) + (this.tab.decwin[window + 10] * b0[b0Pos + 10]) + (this.tab.decwin[window + 12] * b0[b0Pos + 12]) + (this.tab.decwin[window + 14] * b0[b0Pos + 14]), clip, out, pnt.pb);
        int b0Pos2 = b0Pos - 16;
        pnt.pb += 2;
        int window2 = (window - 32) + (bo1 << 1);
        int j2 = 15;
        while (j2 != 0) {
            float sum3 = (-this.tab.decwin[window2 - 1]) * b0[b0Pos2 + 0];
            clip2 = writeSampleClipped(((((((((((((((sum3 - (this.tab.decwin[window2 - 2] * b0[b0Pos2 + 1])) - (this.tab.decwin[window2 - 3] * b0[b0Pos2 + 2])) - (this.tab.decwin[window2 - 4] * b0[b0Pos2 + 3])) - (this.tab.decwin[window2 - 5] * b0[b0Pos2 + 4])) - (this.tab.decwin[window2 - 6] * b0[b0Pos2 + 5])) - (this.tab.decwin[window2 - 7] * b0[b0Pos2 + 6])) - (this.tab.decwin[window2 - 8] * b0[b0Pos2 + 7])) - (this.tab.decwin[window2 - 9] * b0[b0Pos2 + 8])) - (this.tab.decwin[window2 - 10] * b0[b0Pos2 + 9])) - (this.tab.decwin[window2 - 11] * b0[b0Pos2 + 10])) - (this.tab.decwin[window2 - 12] * b0[b0Pos2 + 11])) - (this.tab.decwin[window2 - 13] * b0[b0Pos2 + 12])) - (this.tab.decwin[window2 - 14] * b0[b0Pos2 + 13])) - (this.tab.decwin[window2 - 15] * b0[b0Pos2 + 14])) - (this.tab.decwin[window2 + 0] * b0[b0Pos2 + 15]), clip2, out, pnt.pb);
            j2--;
            b0Pos2 -= 16;
            window2 -= 32;
            pnt.pb += 2;
        }
        if (ch == 1) {
            pnt.pb--;
        }
        return clip2;
    }

    void synth_1to1_unclipped(MPGLib.mpstr_tag mp, float[] bandPtr, int bandPos, int ch, float[] out, MPGLib.ProcessedBytes pnt) {
        float[] b0;
        int bo1;
        if (ch == 0) {
            mp.synth_bo--;
            mp.synth_bo &= 15;
        } else {
            pnt.pb++;
        }
        if ((mp.synth_bo & 1) != 0) {
            b0 = mp.synth_buffs[ch][0];
            bo1 = mp.synth_bo;
            float[] bufs = new float[64];
            this.dct64.dct64_1(mp.synth_buffs[ch][1], (mp.synth_bo + 1) & 15, mp.synth_buffs[ch][0], mp.synth_bo, bufs, 32, bandPtr, bandPos, this.tab.pnts);
        } else {
            b0 = mp.synth_buffs[ch][1];
            bo1 = mp.synth_bo + 1;
            float[] bufs2 = new float[64];
            this.dct64.dct64_1(mp.synth_buffs[ch][0], mp.synth_bo, mp.synth_buffs[ch][1], mp.synth_bo + 1, bufs2, 32, bandPtr, bandPos, this.tab.pnts);
        }
        int window = 16 - bo1;
        int b0Pos = 0;
        int j = 16;
        while (j != 0) {
            float sum = this.tab.decwin[window + 0] * b0[b0Pos + 0];
            writeSampleUnclipped(((((((((((((((sum - (this.tab.decwin[window + 1] * b0[b0Pos + 1])) + (this.tab.decwin[window + 2] * b0[b0Pos + 2])) - (this.tab.decwin[window + 3] * b0[b0Pos + 3])) + (this.tab.decwin[window + 4] * b0[b0Pos + 4])) - (this.tab.decwin[window + 5] * b0[b0Pos + 5])) + (this.tab.decwin[window + 6] * b0[b0Pos + 6])) - (this.tab.decwin[window + 7] * b0[b0Pos + 7])) + (this.tab.decwin[window + 8] * b0[b0Pos + 8])) - (this.tab.decwin[window + 9] * b0[b0Pos + 9])) + (this.tab.decwin[window + 10] * b0[b0Pos + 10])) - (this.tab.decwin[window + 11] * b0[b0Pos + 11])) + (this.tab.decwin[window + 12] * b0[b0Pos + 12])) - (this.tab.decwin[window + 13] * b0[b0Pos + 13])) + (this.tab.decwin[window + 14] * b0[b0Pos + 14])) - (this.tab.decwin[window + 15] * b0[b0Pos + 15]), out, pnt.pb);
            j--;
            b0Pos += 16;
            window += 32;
            pnt.pb += 2;
        }
        float sum2 = this.tab.decwin[window + 0] * b0[b0Pos + 0];
        writeSampleUnclipped(sum2 + (this.tab.decwin[window + 2] * b0[b0Pos + 2]) + (this.tab.decwin[window + 4] * b0[b0Pos + 4]) + (this.tab.decwin[window + 6] * b0[b0Pos + 6]) + (this.tab.decwin[window + 8] * b0[b0Pos + 8]) + (this.tab.decwin[window + 10] * b0[b0Pos + 10]) + (this.tab.decwin[window + 12] * b0[b0Pos + 12]) + (this.tab.decwin[window + 14] * b0[b0Pos + 14]), out, pnt.pb);
        int b0Pos2 = b0Pos - 16;
        pnt.pb += 2;
        int window2 = (window - 32) + (bo1 << 1);
        int j2 = 15;
        while (j2 != 0) {
            float sum3 = (-this.tab.decwin[window2 - 1]) * b0[b0Pos2 + 0];
            writeSampleUnclipped(((((((((((((((sum3 - (this.tab.decwin[window2 - 2] * b0[b0Pos2 + 1])) - (this.tab.decwin[window2 - 3] * b0[b0Pos2 + 2])) - (this.tab.decwin[window2 - 4] * b0[b0Pos2 + 3])) - (this.tab.decwin[window2 - 5] * b0[b0Pos2 + 4])) - (this.tab.decwin[window2 - 6] * b0[b0Pos2 + 5])) - (this.tab.decwin[window2 - 7] * b0[b0Pos2 + 6])) - (this.tab.decwin[window2 - 8] * b0[b0Pos2 + 7])) - (this.tab.decwin[window2 - 9] * b0[b0Pos2 + 8])) - (this.tab.decwin[window2 - 10] * b0[b0Pos2 + 9])) - (this.tab.decwin[window2 - 11] * b0[b0Pos2 + 10])) - (this.tab.decwin[window2 - 12] * b0[b0Pos2 + 11])) - (this.tab.decwin[window2 - 13] * b0[b0Pos2 + 12])) - (this.tab.decwin[window2 - 14] * b0[b0Pos2 + 13])) - (this.tab.decwin[window2 - 15] * b0[b0Pos2 + 14])) - (this.tab.decwin[window2 + 0] * b0[b0Pos2 + 15]), out, pnt.pb);
            j2--;
            b0Pos2 -= 16;
            window2 -= 32;
            pnt.pb += 2;
        }
        if (ch == 1) {
            pnt.pb--;
        }
    }
}
