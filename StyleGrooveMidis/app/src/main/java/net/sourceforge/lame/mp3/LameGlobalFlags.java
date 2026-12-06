package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public class LameGlobalFlags {
    public float ATHcurve;
    public float ATHlower;
    public boolean ATHonly;
    public boolean ATHshort;
    public int ATHtype;
    private VbrMode VBR;
    private int VBRQuality;
    public int VBR_hard_min;
    public int VBR_max_bitrate_kbps;
    public int VBR_mean_bitrate_kbps;
    public int VBR_min_bitrate_kbps;
    public float VBR_q_frac;
    public boolean analysis;
    public int athaa_loudapprox;
    public float athaa_sensitivity;
    public int athaa_type;
    public boolean bWriteVbrTag;
    private int bitRate;
    public long class_id;
    public float compression_ratio;
    public int copyright;
    public boolean decode_on_the_fly;
    public boolean decode_only;
    public boolean disable_reservoir;
    public int emphasis;
    private int encoderDelay;
    public int encoder_padding;
    public boolean error_protection;
    public int exp_nspsytune;
    public boolean experimentalY;
    public int experimentalZ;
    public int extension;
    private boolean findReplayGain;
    public boolean force_ms;
    public int frameNum;
    private int frameSize;
    public boolean free_format;
    public int highpassfreq;
    public int highpasswidth;
    private int inNumChannels;
    private int inSampleRate;
    public float interChRatio;
    public LameInternalFlags internal_flags;
    public int lame_allocated_gfp;
    public int lowpassfreq;
    public int lowpasswidth;
    public float maskingadjust;
    public float maskingadjust_short;
    private MPEGMode mode = MPEGMode.STEREO;
    private int mpegVersion;
    public float msfix;
    public boolean noATH;
    public int num_samples;
    public int original;
    private int outSampleRate;
    public int preset;
    private int quality;
    public int quant_comp;
    public int quant_comp_short;
    public float scale;
    public float scale_left;
    public float scale_right;
    public ShortBlock short_blocks;
    public boolean strict_ISO;
    public boolean tune;
    public float tune_value_a;
    public Boolean useTemporal;
    private boolean writeId3tagAutomatic;

    public final int getInNumChannels() {
        return this.inNumChannels;
    }

    public final void setInNumChannels(int inNumChannels) {
        this.inNumChannels = inNumChannels;
    }

    public final int getInSampleRate() {
        return this.inSampleRate;
    }

    public final void setInSampleRate(int inSampleRate) {
        this.inSampleRate = inSampleRate;
    }

    public int getOutSampleRate() {
        return this.outSampleRate;
    }

    public void setOutSampleRate(int outSampleRate) {
        this.outSampleRate = outSampleRate;
    }

    public int getQuality() {
        return this.quality;
    }

    public void setQuality(int quality) {
        this.quality = quality;
    }

    public final MPEGMode getMode() {
        return this.mode;
    }

    public final void setMode(MPEGMode mode) {
        this.mode = mode;
    }

    public boolean isFindReplayGain() {
        return this.findReplayGain;
    }

    public void setFindReplayGain(boolean findReplayGain) {
        this.findReplayGain = findReplayGain;
    }

    public final boolean isWriteId3tagAutomatic() {
        return this.writeId3tagAutomatic;
    }

    public final void setWriteId3tagAutomatic(boolean writeId3tagAutomatic) {
        this.writeId3tagAutomatic = writeId3tagAutomatic;
    }

    public final int getBitRate() {
        return this.bitRate;
    }

    public final void setBitRate(int bitRate) {
        this.bitRate = bitRate;
    }

    public final VbrMode getVBR() {
        return this.VBR;
    }

    public final void setVBR(VbrMode vBR) {
        this.VBR = vBR;
    }

    public final int getVBRQuality() {
        return this.VBRQuality;
    }

    public final void setVBRQuality(int vBRQuality) {
        this.VBRQuality = vBRQuality;
    }

    public int getMpegVersion() {
        return this.mpegVersion;
    }

    public void setMpegVersion(int mpegVersion) {
        this.mpegVersion = mpegVersion;
    }

    public int getEncoderDelay() {
        return this.encoderDelay;
    }

    public void setEncoderDelay(int encoderDelay) {
        this.encoderDelay = encoderDelay;
    }

    public int getFrameSize() {
        return this.frameSize;
    }

    public void setFrameSize(int frameSize) {
        this.frameSize = frameSize;
    }
}
