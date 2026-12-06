package net.duceng.xmidi.util;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import net.sourceforge.lame.mp3.Lame;
import net.sourceforge.lame.mp3.MPEGMode;

/* JADX INFO: loaded from: classes6.dex */
public class Mp3Encoder {
    private final OutputStream out;
    private final Lame lame = new Lame();
    private final byte[] mp3buf = new byte[65536];
    private float[] l = new float[0];
    private float[] r = new float[0];

    public Mp3Encoder(String path, int sampleRate, int kbps) throws IOException {
        this.out = new BufferedOutputStream(new FileOutputStream(path), 65536);
        this.lame.getFlags().setInNumChannels(2);
        this.lame.getFlags().setInSampleRate(sampleRate);
        this.lame.getFlags().setMode(MPEGMode.STEREO);
        this.lame.getFlags().setBitRate(kbps);
        this.lame.getFlags().setQuality(2);
        this.lame.getId3().init(this.lame.getFlags());
        this.lame.getFlags().setWriteId3tagAutomatic(false);
        if (this.lame.initParams() < 0) {
            throw new IOException("LAME no acepto los parametros");
        }
    }

    public void encode(byte[] pcm, int len) throws IOException {
        int frames = len / 4;
        if (frames <= 0) {
            return;
        }
        if (this.l.length < frames) {
            this.l = new float[frames];
            this.r = new float[frames];
        }
        for (int i = 0; i < frames; i++) {
            int o = i * 4;
            this.l[i] = ((pcm[o] & 255) | (pcm[o + 1] << 8)) << 16;
            this.r[i] = ((pcm[o + 2] & 255) | (pcm[o + 3] << 8)) << 16;
        }
        int n = this.lame.encodeBuffer(this.l, this.r, frames, this.mp3buf);
        if (n < 0) {
            throw new IOException("Error de codificacion MP3 (" + n + ")");
        }
        if (n > 0) {
            this.out.write(this.mp3buf, 0, n);
        }
    }

    public void finish() throws IOException {
        try {
            int n = this.lame.encodeFlush(this.mp3buf);
            if (n > 0) {
                this.out.write(this.mp3buf, 0, n);
            }
        } finally {
            this.out.flush();
            this.out.close();
            this.lame.close();
        }
    }
}
