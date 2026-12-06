package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
class VBRPresets {
    float ath_curve;
    float ath_lower;
    float ath_sensitivity;
    int expY;
    float interch;
    float masking_adj;
    float masking_adj_short;
    float msfix;
    int quant_comp;
    int quant_comp_s;
    int safejoint;
    int sfb21mod;
    float st_lrm;
    float st_s;
    int vbr_q;

    public VBRPresets(int qual, int comp, int compS, int y, float shThreshold, float shThresholdS, float adj, float adjShort, float lower, float curve, float sens, float inter, int joint, int mod, float fix) {
        this.vbr_q = qual;
        this.quant_comp = comp;
        this.quant_comp_s = compS;
        this.expY = y;
        this.st_lrm = shThreshold;
        this.st_s = shThresholdS;
        this.masking_adj = adj;
        this.masking_adj_short = adjShort;
        this.ath_lower = lower;
        this.ath_curve = curve;
        this.ath_sensitivity = sens;
        this.interch = inter;
        this.safejoint = joint;
        this.sfb21mod = mod;
        this.msfix = fix;
    }
}
