package net.duceng.xmidi.util;

import java.io.IOException;
import java.io.RandomAccessFile;

/**
 * Antes codificaba MP3 con un LAME descompilado que no funcionaba (fallaba al iniciar).
 * Ahora escribe WAV PCM 16 bit estereo, que es exacto y no puede fallar.
 */
public class Mp3Encoder {
    private final RandomAccessFile raf;
    private final int sampleRate;
    private long dataBytes = 0;

    public Mp3Encoder(String path, int sampleRate, int kbps) throws IOException {
        this.sampleRate = sampleRate;
        this.raf = new RandomAccessFile(path, "rw");
        this.raf.setLength(0);
        this.raf.write(new byte[44]);
    }

    public void encode(byte[] pcm, int len) throws IOException {
        int n = len - (len % 4);
        if (n <= 0) {
            return;
        }
        this.raf.write(pcm, 0, n);
        this.dataBytes += n;
    }

    private static void le32(byte[] b, int o, long v) {
        b[o] = (byte) v;
        b[o + 1] = (byte) (v >> 8);
        b[o + 2] = (byte) (v >> 16);
        b[o + 3] = (byte) (v >> 24);
    }

    public void finish() throws IOException {
        try {
            byte[] h = new byte[44];
            System.arraycopy("RIFF".getBytes(), 0, h, 0, 4);
            le32(h, 4, 36 + this.dataBytes);
            System.arraycopy("WAVEfmt ".getBytes(), 0, h, 8, 8);
            le32(h, 16, 16);
            h[20] = 1;
            h[22] = 2;
            le32(h, 24, this.sampleRate);
            le32(h, 28, this.sampleRate * 4L);
            h[32] = 4;
            h[34] = 16;
            System.arraycopy("data".getBytes(), 0, h, 36, 4);
            le32(h, 40, this.dataBytes);
            this.raf.seek(0);
            this.raf.write(h);
        } finally {
            this.raf.close();
        }
    }
}
