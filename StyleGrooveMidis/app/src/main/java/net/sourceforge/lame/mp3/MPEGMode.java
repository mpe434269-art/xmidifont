package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public enum MPEGMode {
    STEREO(0),
    JOINT_STEREO(1),
    DUAL_CHANNEL(2),
    MONO(3),
    NOT_SET(-1);

    private int mode;

    MPEGMode(int md) {
        this.mode = md;
    }

    public final int getNumMode() {
        return this.mode;
    }
}
