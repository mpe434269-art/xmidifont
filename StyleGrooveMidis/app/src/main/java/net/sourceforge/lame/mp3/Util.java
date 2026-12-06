package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public class Util {
    public static final float SQRT2 = 1.4142135f;

    public static float FAST_LOG10(float x) {
        return (float) Math.log10(x);
    }

    public static float FAST_LOG10_X(float x, float y) {
        return ((float) Math.log10(x)) * y;
    }
}
