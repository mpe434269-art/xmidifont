package net.duceng.xmidi.util;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import net.sourceforge.lame.mp3.Lame;
import net.sourceforge.lame.mp3.MPEGMode;

/** Codificador MP3 (LAME en Java, java-lame, LGPL). Entrada: PCM 16 bit little-endian estereo intercalado. */
public class Mp3Encoder {
    private final Lame lame = new Lame();
    private final OutputStream out;
    private final byte[] mp3buf = new byte[1024 * 64];
    private float[] l = new float[0];
    private float[] r = new float[0];

    public Mp3Encoder(String path, int sampleRate, int kbps) throws IOException {
        this.out = new java.io.BufferedOutputStream(new FileOutputStream(path), 1 << 16);
        lame.getFlags().setInNumChannels(2);
        lame.getFlags().setInSampleRate(sampleRate);
        lame.getFlags().setMode(MPEGMode.STEREO);
        lame.getFlags().setBitRate(kbps);
        lame.getFlags().setQuality(2); // 2 = casi la mejor calidad
        lame.getId3().init(lame.getFlags());
        lame.getFlags().setWriteId3tagAutomatic(false);
        if (lame.initParams() < 0) {
            throw new IOException("LAME no acepto los parametros");
        }
    }

    /** @param pcm bytes PCM16 LE estereo; @param len bytes validos */
    public void encode(byte[] pcm, int len) throws IOException {
        int frames = len / 4;
        if (frames <= 0) {
            return;
        }
        if (l.length < frames) {
            l = new float[frames];
            r = new float[frames];
        }
        for (int i = 0; i < frames; i++) {
            int o = i * 4;
            l[i] = (float) ((((pcm[o] & 0xff) | (pcm[o + 1] << 8))) << 16);
            r[i] = (float) ((((pcm[o + 2] & 0xff) | (pcm[o + 3] << 8))) << 16);
        }
        int n = lame.encodeBuffer(l, r, frames, mp3buf);
        if (n < 0) {
            throw new IOException("Error de codificacion MP3 (" + n + ")");
        }
        if (n > 0) {
            out.write(mp3buf, 0, n);
        }
    }

    public void finish() throws IOException {
        try {
            int n = lame.encodeFlush(mp3buf);
            if (n > 0) {
                out.write(mp3buf, 0, n);
            }
        } finally {
            out.flush();
            out.close();
            lame.close();
        }
    }
}
