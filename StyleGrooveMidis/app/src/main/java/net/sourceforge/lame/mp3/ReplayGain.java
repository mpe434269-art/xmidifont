package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public final class ReplayGain {
    int first;
    int freqindex;
    int linpre;
    int lout;
    int lstep;
    double lsum;
    int rinpre;
    int rout;
    int rstep;
    double rsum;
    int sampleWindow;
    int totsamp;
    float[] linprebuf = new float[20];
    float[] lstepbuf = new float[2411];
    float[] loutbuf = new float[2411];
    float[] rinprebuf = new float[20];
    float[] rstepbuf = new float[2411];
    float[] routbuf = new float[2411];
    int[] A = new int[12000];
    int[] B = new int[12000];
}
