package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
class ABRPresets {
    float ath_curve;
    float ath_lower;
    float interch;
    float masking_adj;
    float nsbass;
    float nsmsfix;
    int quant_comp;
    int quant_comp_s;
    int safejoint;
    float scale;
    int sfscale;
    float st_lrm;
    float st_s;

    public ABRPresets(int kbps, int comp, int compS, int joint, float fix, float shThreshold, float shThresholdS, float bass, float sc, float mask, float lower, float curve, float interCh, int sfScale) {
        this.quant_comp = comp;
        this.quant_comp_s = compS;
        this.safejoint = joint;
        this.nsmsfix = fix;
        this.st_lrm = shThreshold;
        this.st_s = shThresholdS;
        this.nsbass = bass;
        this.scale = sc;
        this.masking_adj = mask;
        this.ath_lower = lower;
        this.ath_curve = curve;
        this.interch = interCh;
        this.sfscale = sfScale;
    }
}
