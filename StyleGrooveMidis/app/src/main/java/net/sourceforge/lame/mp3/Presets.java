package net.sourceforge.lame.mp3;

import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes8.dex */
public class Presets {
    Lame lame;
    private static final VBRPresets[] vbr_old_switch_map = {new VBRPresets(0, 9, 9, 0, 5.2f, 125.0f, -4.2f, -6.3f, 4.8f, 1.0f, 0.0f, 0.0f, 2, 21, 0.97f), new VBRPresets(1, 9, 9, 0, 5.3f, 125.0f, -3.6f, -5.6f, 4.5f, 1.5f, 0.0f, 0.0f, 2, 21, 1.35f), new VBRPresets(2, 9, 9, 0, 5.6f, 125.0f, -2.2f, -3.5f, 2.8f, 2.0f, 0.0f, 0.0f, 2, 21, 1.49f), new VBRPresets(3, 9, 9, 1, 5.8f, 130.0f, -1.8f, -2.8f, 2.6f, 3.0f, -4.0f, 0.0f, 2, 20, 1.64f), new VBRPresets(4, 9, 9, 1, 6.0f, 135.0f, -0.7f, -1.1f, 1.1f, 3.5f, -8.0f, 0.0f, 2, 0, 1.79f), new VBRPresets(5, 9, 9, 1, 6.4f, 140.0f, 0.5f, 0.4f, -7.5f, 4.0f, -12.0f, 2.0E-4f, 0, 0, 1.95f), new VBRPresets(6, 9, 9, 1, 6.6f, 145.0f, 0.67f, 0.65f, -14.7f, 6.5f, -19.0f, 4.0E-4f, 0, 0, 2.3f), new VBRPresets(7, 9, 9, 1, 6.6f, 145.0f, 0.8f, 0.75f, -19.7f, 8.0f, -22.0f, 6.0E-4f, 0, 0, 2.7f), new VBRPresets(8, 9, 9, 1, 6.6f, 145.0f, 1.2f, 1.15f, -27.5f, 10.0f, -23.0f, 7.0E-4f, 0, 0, 0.0f), new VBRPresets(9, 9, 9, 1, 6.6f, 145.0f, 1.6f, 1.6f, -36.0f, 11.0f, -25.0f, 8.0E-4f, 0, 0, 0.0f), new VBRPresets(10, 9, 9, 1, 6.6f, 145.0f, 2.0f, 2.0f, -36.0f, 12.0f, -25.0f, 8.0E-4f, 0, 0, 0.0f)};
    private static final VBRPresets[] vbr_psy_switch_map = {new VBRPresets(0, 9, 9, 0, 4.2f, 25.0f, -7.0f, -4.0f, 7.5f, 1.0f, 0.0f, 0.0f, 2, 26, 0.97f), new VBRPresets(1, 9, 9, 0, 4.2f, 25.0f, -5.6f, -3.6f, 4.5f, 1.5f, 0.0f, 0.0f, 2, 21, 1.35f), new VBRPresets(2, 9, 9, 0, 4.2f, 25.0f, -4.4f, -1.8f, 2.0f, 2.0f, 0.0f, 0.0f, 2, 18, 1.49f), new VBRPresets(3, 9, 9, 1, 4.2f, 25.0f, -3.4f, -1.25f, 1.1f, 3.0f, -4.0f, 0.0f, 2, 15, 1.64f), new VBRPresets(4, 9, 9, 1, 4.2f, 25.0f, -2.2f, 0.1f, 0.0f, 3.5f, -8.0f, 0.0f, 2, 0, 1.79f), new VBRPresets(5, 9, 9, 1, 4.2f, 25.0f, -1.0f, 1.65f, -7.7f, 4.0f, -12.0f, 2.0E-4f, 0, 0, 1.95f), new VBRPresets(6, 9, 9, 1, 4.2f, 25.0f, -0.0f, 2.47f, -7.7f, 6.5f, -19.0f, 4.0E-4f, 0, 0, 2.0f), new VBRPresets(7, 9, 9, 1, 4.2f, 25.0f, 0.5f, 2.0f, -14.5f, 8.0f, -22.0f, 6.0E-4f, 0, 0, 2.0f), new VBRPresets(8, 9, 9, 1, 4.2f, 25.0f, 1.0f, 2.4f, -22.0f, 10.0f, -23.0f, 7.0E-4f, 0, 0, 2.0f), new VBRPresets(9, 9, 9, 1, 4.2f, 25.0f, 1.5f, 2.95f, -30.0f, 11.0f, -25.0f, 8.0E-4f, 0, 0, 2.0f), new VBRPresets(10, 9, 9, 1, 4.2f, 25.0f, 2.0f, 2.95f, -36.0f, 12.0f, -30.0f, 8.0E-4f, 0, 0, 2.0f)};
    private static final ABRPresets[] abr_switch_map = {new ABRPresets(8, 9, 9, 0, 0.0f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, -30.0f, 11.0f, 0.0012f, 1), new ABRPresets(16, 9, 9, 0, 0.0f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, -25.0f, 11.0f, 0.001f, 1), new ABRPresets(24, 9, 9, 0, 0.0f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, -20.0f, 11.0f, 0.001f, 1), new ABRPresets(32, 9, 9, 0, 0.0f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, -15.0f, 11.0f, 0.001f, 1), new ABRPresets(40, 9, 9, 0, 0.0f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, -10.0f, 11.0f, 9.0E-4f, 1), new ABRPresets(48, 9, 9, 0, 0.0f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, -10.0f, 11.0f, 9.0E-4f, 1), new ABRPresets(56, 9, 9, 0, 0.0f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, -6.0f, 11.0f, 8.0E-4f, 1), new ABRPresets(64, 9, 9, 0, 0.0f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, -2.0f, 11.0f, 8.0E-4f, 1), new ABRPresets(80, 9, 9, 0, 0.0f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, 0.0f, 8.0f, 7.0E-4f, 1), new ABRPresets(96, 9, 9, 0, 2.5f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, 1.0f, 5.5f, 6.0E-4f, 1), new ABRPresets(112, 9, 9, 0, 2.25f, 6.6f, 145.0f, 0.0f, 0.95f, 0.0f, 2.0f, 4.5f, 5.0E-4f, 1), new ABRPresets(Synth.WAH_PROGRAM, 9, 9, 0, 1.95f, 6.4f, 140.0f, 0.0f, 0.95f, 0.0f, 3.0f, 4.0f, 2.0E-4f, 1), new ABRPresets(160, 9, 9, 1, 1.79f, 6.0f, 135.0f, 0.0f, 0.95f, -2.0f, 5.0f, 3.5f, 0.0f, 1), new ABRPresets(192, 9, 9, 1, 1.49f, 5.6f, 125.0f, 0.0f, 0.97f, -4.0f, 7.0f, 3.0f, 0.0f, 0), new ABRPresets(224, 9, 9, 1, 1.25f, 5.2f, 125.0f, 0.0f, 0.98f, -6.0f, 9.0f, 2.0f, 0.0f, 0), new ABRPresets(256, 9, 9, 1, 0.97f, 5.2f, 125.0f, 0.0f, 1.0f, -8.0f, 10.0f, 1.0f, 0.0f, 0), new ABRPresets(LameInternalFlags.BPC, 9, 9, 1, 0.9f, 5.2f, 125.0f, 0.0f, 1.0f, -10.0f, 12.0f, 0.0f, 0.0f, 0)};

    public final void setModules(Lame lame) {
        this.lame = lame;
    }

    private void apply_vbr_preset(LameGlobalFlags gfp, int a, int enforce) {
        VBRPresets[] vbr_preset = gfp.getVBR() == VbrMode.vbr_rh ? vbr_old_switch_map : vbr_psy_switch_map;
        float x = gfp.VBR_q_frac;
        VBRPresets p = vbr_preset[a];
        VBRPresets q = vbr_preset[a + 1];
        p.st_lrm += (q.st_lrm - p.st_lrm) * x;
        p.st_s += (q.st_s - p.st_s) * x;
        p.masking_adj += (q.masking_adj - p.masking_adj) * x;
        p.masking_adj_short += (q.masking_adj_short - p.masking_adj_short) * x;
        p.ath_lower += (q.ath_lower - p.ath_lower) * x;
        p.ath_curve += (q.ath_curve - p.ath_curve) * x;
        p.ath_sensitivity += (q.ath_sensitivity - p.ath_sensitivity) * x;
        p.interch += (q.interch - p.interch) * x;
        p.msfix += (q.msfix - p.msfix) * x;
        lame_set_VBR_q(gfp, p.vbr_q);
        if (enforce != 0 || Math.abs(gfp.quant_comp + 1) <= 0) {
            gfp.quant_comp = p.quant_comp;
        }
        if (enforce != 0 || Math.abs(gfp.quant_comp_short + 1) <= 0) {
            gfp.quant_comp_short = p.quant_comp_s;
        }
        if (p.expY != 0) {
            gfp.experimentalY = p.expY != 0;
        }
        if (enforce != 0) {
            gfp.internal_flags.nsPsy.attackthre = p.st_lrm;
        } else if (Math.abs(gfp.internal_flags.nsPsy.attackthre - (-1.0f)) <= 0.0f) {
            gfp.internal_flags.nsPsy.attackthre = p.st_lrm;
        }
        if (enforce != 0) {
            gfp.internal_flags.nsPsy.attackthre_s = p.st_s;
        } else if (Math.abs(gfp.internal_flags.nsPsy.attackthre_s - (-1.0f)) <= 0.0f) {
            gfp.internal_flags.nsPsy.attackthre_s = p.st_s;
        }
        if (enforce != 0 || Math.abs(gfp.maskingadjust - 0.0f) <= 0.0f) {
            gfp.maskingadjust = p.masking_adj;
        }
        if (enforce != 0 || Math.abs(gfp.maskingadjust_short - 0.0f) <= 0.0f) {
            gfp.maskingadjust_short = p.masking_adj_short;
        }
        if (enforce != 0 || Math.abs((((double) (-gfp.ATHlower)) * 10.0d) - 0.0d) <= 0.0d) {
            gfp.ATHlower = (-p.ath_lower) / 10.0f;
        }
        if (enforce != 0 || Math.abs(gfp.ATHcurve - (-1.0f)) <= 0.0f) {
            gfp.ATHcurve = p.ath_curve;
        }
        if (enforce != 0 || Math.abs(gfp.athaa_sensitivity - (-1.0f)) <= 0.0f) {
            gfp.athaa_sensitivity = p.ath_sensitivity;
        }
        if (p.interch > 0.0f && (enforce != 0 || Math.abs(gfp.interChRatio - (-1.0f)) <= 0.0f)) {
            gfp.interChRatio = p.interch;
        }
        if (p.safejoint > 0) {
            gfp.exp_nspsytune |= p.safejoint;
        }
        if (p.sfb21mod > 0) {
            gfp.exp_nspsytune |= p.sfb21mod << 20;
        }
        if (enforce != 0 || Math.abs(gfp.msfix - (-1.0f)) <= 0.0f) {
            gfp.msfix = p.msfix;
        }
        if (enforce == 0) {
            gfp.setVBRQuality(a);
            gfp.VBR_q_frac = x;
        }
    }

    private int apply_abr_preset(LameGlobalFlags gfp, int preset, int enforce) {
        int r = this.lame.nearestBitrateFullIndex(preset);
        gfp.setVBR(VbrMode.vbr_abr);
        gfp.VBR_mean_bitrate_kbps = preset;
        gfp.VBR_mean_bitrate_kbps = Math.min(gfp.VBR_mean_bitrate_kbps, LameInternalFlags.BPC);
        gfp.VBR_mean_bitrate_kbps = Math.max(gfp.VBR_mean_bitrate_kbps, 8);
        gfp.setBitRate(gfp.VBR_mean_bitrate_kbps);
        if (gfp.VBR_mean_bitrate_kbps > 320) {
            gfp.disable_reservoir = true;
        }
        if (abr_switch_map[r].safejoint > 0) {
            gfp.exp_nspsytune |= 2;
        }
        if (abr_switch_map[r].sfscale > 0) {
            gfp.internal_flags.noise_shaping = 2;
        }
        if (Math.abs(abr_switch_map[r].nsbass) > 0.0f) {
            int k = (int) (abr_switch_map[r].nsbass * 4.0f);
            if (k < 0) {
                k += 64;
            }
            gfp.exp_nspsytune |= k << 2;
        }
        if (enforce != 0 || Math.abs(gfp.quant_comp + 1) <= 0) {
            gfp.quant_comp = abr_switch_map[r].quant_comp;
        }
        if (enforce != 0 || Math.abs(gfp.quant_comp_short + 1) <= 0) {
            gfp.quant_comp_short = abr_switch_map[r].quant_comp_s;
        }
        if (enforce != 0 || Math.abs(gfp.msfix - (-1.0f)) <= 0.0f) {
            gfp.msfix = abr_switch_map[r].nsmsfix;
        }
        if (enforce != 0) {
            gfp.internal_flags.nsPsy.attackthre = abr_switch_map[r].st_lrm;
        } else if (Math.abs(gfp.internal_flags.nsPsy.attackthre - (-1.0f)) <= 0.0f) {
            gfp.internal_flags.nsPsy.attackthre = abr_switch_map[r].st_lrm;
        }
        if (enforce != 0) {
            gfp.internal_flags.nsPsy.attackthre_s = abr_switch_map[r].st_s;
        } else if (Math.abs(gfp.internal_flags.nsPsy.attackthre_s - (-1.0f)) <= 0.0f) {
            gfp.internal_flags.nsPsy.attackthre_s = abr_switch_map[r].st_s;
        }
        if (enforce != 0 || Math.abs(gfp.scale - (-1.0f)) <= 0.0f) {
            gfp.scale = abr_switch_map[r].scale;
        }
        if (enforce != 0 || Math.abs(gfp.maskingadjust - 0.0f) <= 0.0f) {
            gfp.maskingadjust = abr_switch_map[r].masking_adj;
        }
        if (abr_switch_map[r].masking_adj > 0.0f) {
            if (enforce != 0 || Math.abs(gfp.maskingadjust_short - 0.0f) <= 0.0f) {
                gfp.maskingadjust_short = (float) (((double) abr_switch_map[r].masking_adj) * 0.9d);
            }
        } else if (enforce != 0 || Math.abs(gfp.maskingadjust_short - 0.0f) <= 0.0f) {
            gfp.maskingadjust_short = (float) (((double) abr_switch_map[r].masking_adj) * 1.1d);
        }
        if (enforce != 0 || Math.abs(((-gfp.ATHlower) * 10.0f) - 0.0f) <= 0.0f) {
            gfp.ATHlower = (-abr_switch_map[r].ath_lower) / 10.0f;
        }
        if (enforce != 0 || Math.abs(gfp.ATHcurve - (-1.0f)) <= 0.0f) {
            gfp.ATHcurve = abr_switch_map[r].ath_curve;
        }
        if (enforce != 0 || Math.abs(gfp.interChRatio - (-1.0f)) <= 0.0f) {
            gfp.interChRatio = abr_switch_map[r].interch;
        }
        return preset;
    }

    public final int apply_preset(LameGlobalFlags gfp, int preset, int enforce) {
        switch (preset) {
            case Lame.R3MIX /* 1000 */:
                preset = Lame.V3;
                gfp.setVBR(VbrMode.vbr_mtrh);
                break;
            case Lame.STANDARD /* 1001 */:
                preset = 480;
                gfp.setVBR(VbrMode.vbr_rh);
                break;
            case Lame.EXTREME /* 1002 */:
                preset = Lame.V0;
                gfp.setVBR(VbrMode.vbr_rh);
                break;
            case Lame.INSANE /* 1003 */:
                gfp.preset = LameInternalFlags.BPC;
                apply_abr_preset(gfp, LameInternalFlags.BPC, enforce);
                gfp.setVBR(VbrMode.vbr_off);
                return LameInternalFlags.BPC;
            case Lame.STANDARD_FAST /* 1004 */:
                preset = 480;
                gfp.setVBR(VbrMode.vbr_mtrh);
                break;
            case Lame.EXTREME_FAST /* 1005 */:
                preset = Lame.V0;
                gfp.setVBR(VbrMode.vbr_mtrh);
                break;
            case Lame.MEDIUM /* 1006 */:
                preset = Lame.V4;
                gfp.setVBR(VbrMode.vbr_rh);
                break;
            case Lame.MEDIUM_FAST /* 1007 */:
                preset = Lame.V4;
                gfp.setVBR(VbrMode.vbr_mtrh);
                break;
        }
        gfp.preset = preset;
        switch (preset) {
            case Lame.V9 /* 410 */:
                apply_vbr_preset(gfp, 9, enforce);
                return preset;
            case Lame.V8 /* 420 */:
                apply_vbr_preset(gfp, 8, enforce);
                return preset;
            case Lame.V7 /* 430 */:
                apply_vbr_preset(gfp, 7, enforce);
                return preset;
            case Lame.V6 /* 440 */:
                apply_vbr_preset(gfp, 6, enforce);
                return preset;
            case Lame.V5 /* 450 */:
                apply_vbr_preset(gfp, 5, enforce);
                return preset;
            case Lame.V4 /* 460 */:
                apply_vbr_preset(gfp, 4, enforce);
                return preset;
            case Lame.V3 /* 470 */:
                apply_vbr_preset(gfp, 3, enforce);
                return preset;
            case 480:
                apply_vbr_preset(gfp, 2, enforce);
                return preset;
            case Lame.V1 /* 490 */:
                apply_vbr_preset(gfp, 1, enforce);
                return preset;
            case Lame.V0 /* 500 */:
                apply_vbr_preset(gfp, 0, enforce);
                return preset;
            default:
                if (8 <= preset && preset <= 320) {
                    return apply_abr_preset(gfp, preset, enforce);
                }
                gfp.preset = 0;
                return preset;
        }
    }

    public int lame_set_VBR_q(LameGlobalFlags gfp, int VBR_q) {
        int ret = 0;
        if (VBR_q < 0) {
            ret = -1;
            VBR_q = 0;
        }
        if (9 < VBR_q) {
            ret = -1;
            VBR_q = 9;
        }
        gfp.setVBRQuality(VBR_q);
        gfp.VBR_q_frac = 0.0f;
        return ret;
    }
}
