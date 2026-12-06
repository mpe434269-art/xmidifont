package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public class MP3Data {
    public int bitrate;
    private int frameSize;
    private int framesDecodedCounter;
    public boolean header_parsed;
    public int mode;
    public int mode_ext;
    private int numSamples;
    public int samplerate;
    public int stereo;
    private int totalFrames;

    public int getFrameSize() {
        return this.frameSize;
    }

    public void setFrameSize(int frameSize) {
        this.frameSize = frameSize;
    }

    public int getNumSamples() {
        return this.numSamples;
    }

    public void setNumSamples(int numSamples) {
        this.numSamples = numSamples;
    }

    public int getTotalFrames() {
        return this.totalFrames;
    }

    public void setTotalFrames(int totalFrames) {
        this.totalFrames = totalFrames;
    }

    public int getFramesDecodedCounter() {
        return this.framesDecodedCounter;
    }

    public void setFramesDecodedCounter(int framesDecodedCounter) {
        this.framesDecodedCounter = framesDecodedCounter;
    }
}
