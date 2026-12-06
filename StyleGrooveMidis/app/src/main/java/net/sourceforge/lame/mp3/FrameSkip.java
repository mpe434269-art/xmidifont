package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public class FrameSkip {
    private int encoderDelay = -1;
    private int encoderPadding = -1;

    public final int getEncoderDelay() {
        return this.encoderDelay;
    }

    public final void setEncoderDelay(int encoderDelay) {
        this.encoderDelay = encoderDelay;
    }

    public final int getEncoderPadding() {
        return this.encoderPadding;
    }

    public final void setEncoderPadding(int enccoderPadding) {
        this.encoderPadding = enccoderPadding;
    }
}
