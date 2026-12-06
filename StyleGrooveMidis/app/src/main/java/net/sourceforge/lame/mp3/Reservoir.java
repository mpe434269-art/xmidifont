package net.sourceforge.lame.mp3;

import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes8.dex */
public class Reservoir {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    BitStream bs;

    public final void setModules(BitStream bs) {
        this.bs = bs;
    }

    public final int ResvFrameBegin(LameGlobalFlags gfp, MeanBits mean_bits) {
        int maxmp3buf;
        LameInternalFlags gfc = gfp.internal_flags;
        IIISideInfo l3_side = gfc.l3_side;
        int frameLength = this.bs.getframebits(gfp);
        mean_bits.bits = (frameLength - (gfc.sideinfo_len * 8)) / gfc.mode_gr;
        int resvLimit = (gfc.mode_gr * 2048) - 8;
        if (gfp.getBitRate() > 320) {
            maxmp3buf = ((int) (((double) (((gfp.getBitRate() * Lame.R3MIX) / (gfp.getOutSampleRate() / 1152.0f)) / 8.0f)) + 0.5d)) * 8;
        } else {
            maxmp3buf = 11520;
            if (gfp.strict_ISO) {
                maxmp3buf = ((int) (((double) ((320000.0f / (gfp.getOutSampleRate() / 1152.0f)) / 8.0f)) + 0.5d)) * 8;
            }
        }
        gfc.ResvMax = maxmp3buf - frameLength;
        if (gfc.ResvMax > resvLimit) {
            gfc.ResvMax = resvLimit;
        }
        if (gfc.ResvMax < 0 || gfp.disable_reservoir) {
            gfc.ResvMax = 0;
        }
        int fullFrameBits = (mean_bits.bits * gfc.mode_gr) + Math.min(gfc.ResvSize, gfc.ResvMax);
        if (fullFrameBits > maxmp3buf) {
            fullFrameBits = maxmp3buf;
        }
        if (gfc.ResvMax % 8 != 0) {
            throw new AssertionError();
        }
        if (gfc.ResvMax < 0) {
            throw new AssertionError();
        }
        l3_side.resvDrain_pre = 0;
        if (gfc.pinfo != null) {
            gfc.pinfo.mean_bits = mean_bits.bits / 2;
            gfc.pinfo.resvsize = gfc.ResvSize;
        }
        return fullFrameBits;
    }

    public final int ResvMaxBits(LameGlobalFlags gfp, int mean_bits, MeanBits targ_bits, int cbr) {
        int add_bits;
        LameInternalFlags gfc = gfp.internal_flags;
        int ResvSize = gfc.ResvSize;
        int ResvMax = gfc.ResvMax;
        if (cbr != 0) {
            ResvSize += mean_bits;
        }
        if ((gfc.substep_shaping & 1) != 0) {
            ResvMax = (int) (((double) ResvMax) * 0.9d);
        }
        targ_bits.bits = mean_bits;
        if (ResvSize * 10 > ResvMax * 9) {
            add_bits = ResvSize - ((ResvMax * 9) / 10);
            targ_bits.bits += add_bits;
            gfc.substep_shaping |= Synth.WAH_PROGRAM;
        } else {
            add_bits = 0;
            gfc.substep_shaping &= 127;
            if (!gfp.disable_reservoir && (gfc.substep_shaping & 1) == 0) {
                targ_bits.bits = (int) (((double) targ_bits.bits) - (((double) mean_bits) * 0.1d));
            }
        }
        int extra_bits = (ResvSize < (gfc.ResvMax * 6) / 10 ? ResvSize : (gfc.ResvMax * 6) / 10) - add_bits;
        if (extra_bits < 0) {
            return 0;
        }
        return extra_bits;
    }

    public final void ResvAdjust(LameInternalFlags gfc, GrInfo gi) {
        gfc.ResvSize -= gi.part2_3_length + gi.part2_length;
    }

    public final void ResvFrameEnd(LameInternalFlags gfc, int mean_bits) {
        IIISideInfo l3_side = gfc.l3_side;
        gfc.ResvSize += gfc.mode_gr * mean_bits;
        int stuffingBits = 0;
        l3_side.resvDrain_post = 0;
        l3_side.resvDrain_pre = 0;
        int over_bits = gfc.ResvSize % 8;
        if (over_bits != 0) {
            stuffingBits = 0 + over_bits;
        }
        int over_bits2 = (gfc.ResvSize - stuffingBits) - gfc.ResvMax;
        if (over_bits2 > 0) {
            if (over_bits2 % 8 != 0) {
                throw new AssertionError();
            }
            if (over_bits2 < 0) {
                throw new AssertionError();
            }
            stuffingBits += over_bits2;
        }
        int mdb_bytes = Math.min(l3_side.main_data_begin * 8, stuffingBits) / 8;
        l3_side.resvDrain_pre += mdb_bytes * 8;
        int stuffingBits2 = stuffingBits - (mdb_bytes * 8);
        gfc.ResvSize -= mdb_bytes * 8;
        l3_side.main_data_begin -= mdb_bytes;
        l3_side.resvDrain_post += stuffingBits2;
        gfc.ResvSize -= stuffingBits2;
    }
}
