package net.sourceforge.lame.mpg;

import java.lang.reflect.Array;
import java.util.List;
import net.sourceforge.lame.mp3.Encoder;
import net.sourceforge.lame.mp3.FrameSkip;
import net.sourceforge.lame.mp3.MP3Data;
import net.sourceforge.lame.mp3.PlottingData;

/* JADX INFO: loaded from: classes3.dex */
public class MPGLib {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final int MP3_ERR = -1;
    static final int MP3_NEED_MORE = 1;
    public static final int MP3_OK = 0;
    private static final int OUTSIZE_CLIPPED = 4096;
    private static final int OUTSIZE_UNCLIPPED = 2304;
    private static final int[][] smpls = {new int[]{0, 384, Encoder.POSTDELAY, Encoder.POSTDELAY}, new int[]{0, 384, Encoder.POSTDELAY, Encoder.ENCDELAY}};
    Interface interf;

    interface IDecoder {
        int decode(mpstr_tag mpstr_tagVar, byte[] bArr, int i, int i2, float[] fArr, int i3, ProcessedBytes processedBytes);
    }

    public static class buf {
        byte[] pnt;
        int pos;
        int size;
    }

    public static class mpstr_tag {
        int bitindex;
        int bsize;
        int bsnum;
        boolean data_parsed;
        int dsize;
        int enc_delay;
        int enc_padding;
        int framesize;
        boolean free_format;
        int fsizeold;
        int fsizeold_nopadding;
        long header;
        boolean header_parsed;
        List<buf> list;
        int num_frames;
        boolean old_free_format;
        PlottingData pinfo;
        boolean side_parsed;
        int ssize;
        boolean sync_bitstream;
        int synth_bo;
        boolean vbr_header;
        byte[] wordpointer;
        int wordpointerPos;
        Frame fr = new Frame();
        byte[][] bsspace = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 2, 3904);
        float[][][] hybrid_block = (float[][][]) Array.newInstance((Class<?>) Float.TYPE, 2, 2, Encoder.ENCDELAY);
        int[] hybrid_blc = new int[2];
        float[][][] synth_buffs = (float[][][]) Array.newInstance((Class<?>) Float.TYPE, 2, 2, Encoder.FFTOFFSET);
    }

    public void setModules(Interface i) {
        this.interf = i;
    }

    protected void COPY_MONO(float[] pcm_l, int pcm_lPos, int processed_samples, float[] p) {
        int p_samples = 0;
        int i = 0;
        while (i < processed_samples) {
            pcm_l[pcm_lPos] = p[p_samples];
            i++;
            pcm_lPos++;
            p_samples++;
        }
    }

    protected void COPY_STEREO(float[] pcm_l, int pcm_rPos, float[] pcm_r, int pcm_rPos2, int processed_samples, float[] p) {
        int p_samples = 0;
        int i = 0;
        while (i < processed_samples) {
            int pcm_lPos = pcm_rPos + 1;
            int p_samples2 = p_samples + 1;
            pcm_l[pcm_rPos] = p[p_samples];
            p_samples = p_samples2 + 1;
            pcm_r[pcm_rPos2] = p[p_samples2];
            i++;
            pcm_rPos2++;
            pcm_rPos = pcm_lPos;
        }
    }

    private int decode1_headersB_clipchoice(mpstr_tag pmp, byte[] buffer, int bufferPos, int len, float[] pcm_l, int pcm_lPos, float[] pcm_r, int pcm_rPos, MP3Data mp3data, FrameSkip enc, float[] p, int psize, IDecoder decodeMP3_ptr) {
        mp3data.header_parsed = $assertionsDisabled;
        ProcessedBytes pb = new ProcessedBytes();
        int ret = decodeMP3_ptr.decode(pmp, buffer, bufferPos, len, p, psize, pb);
        int processed_samples = pb.pb;
        if (pmp.header_parsed || pmp.fsizeold > 0 || pmp.framesize > 0) {
            mp3data.header_parsed = true;
            mp3data.stereo = pmp.fr.stereo;
            mp3data.samplerate = Common.freqs[pmp.fr.sampling_frequency];
            mp3data.mode = pmp.fr.mode;
            mp3data.mode_ext = pmp.fr.mode_ext;
            mp3data.setFrameSize(smpls[pmp.fr.lsf][pmp.fr.lay]);
            if (pmp.fsizeold > 0) {
                mp3data.bitrate = (int) ((((double) (((pmp.fsizeold + 4) * 8) * mp3data.samplerate)) / (((double) mp3data.getFrameSize()) * 1000.0d)) + 0.5d);
            } else if (pmp.framesize <= 0) {
                mp3data.bitrate = Common.tabsel_123[pmp.fr.lsf][pmp.fr.lay - 1][pmp.fr.bitrate_index];
            } else {
                mp3data.bitrate = (int) ((((double) (((pmp.framesize + 4) * 8) * mp3data.samplerate)) / (((double) mp3data.getFrameSize()) * 1000.0d)) + 0.5d);
            }
            if (pmp.num_frames > 0) {
                mp3data.setTotalFrames(pmp.num_frames);
                mp3data.setNumSamples(mp3data.getFrameSize() * pmp.num_frames);
                enc.setEncoderDelay(pmp.enc_delay);
                enc.setEncoderPadding(pmp.enc_padding);
            }
        }
        switch (ret) {
            case MP3_ERR /* -1 */:
                return -1;
            case 0:
                switch (pmp.fr.stereo) {
                    case 1:
                        COPY_MONO(pcm_l, pcm_lPos, processed_samples, p);
                        return processed_samples;
                    case 2:
                        int processed_samples2 = processed_samples >> 1;
                        COPY_STEREO(pcm_l, pcm_lPos, pcm_r, pcm_rPos, processed_samples2, p);
                        return processed_samples2;
                    default:
                        throw new AssertionError();
                }
            case 1:
                return 0;
            default:
                throw new AssertionError();
        }
    }

    public mpstr_tag hip_decode_init() {
        return this.interf.InitMP3();
    }

    public int hip_decode_exit(mpstr_tag hip) {
        if (hip != null) {
            this.interf.ExitMP3(hip);
            return 0;
        }
        return 0;
    }

    public int hip_decode1_unclipped(mpstr_tag hip, byte[] buffer, int bufferPos, int len, float[] pcm_l, float[] pcm_r) {
        MP3Data mp3data = new MP3Data();
        FrameSkip enc = new FrameSkip();
        if (hip == null) {
            return 0;
        }
        IDecoder dec = new IDecoder() { // from class: net.sourceforge.lame.mpg.MPGLib.1
            @Override // net.sourceforge.lame.mpg.MPGLib.IDecoder
            public int decode(mpstr_tag mp, byte[] in, int bufferPos2, int isize, float[] out, int osize, ProcessedBytes done) {
                return MPGLib.this.interf.decodeMP3_unclipped(mp, in, bufferPos2, isize, out, osize, done);
            }
        };
        float[] out = new float[OUTSIZE_UNCLIPPED];
        return decode1_headersB_clipchoice(hip, buffer, bufferPos, len, pcm_l, 0, pcm_r, 0, mp3data, enc, out, OUTSIZE_UNCLIPPED, dec);
    }

    public int hip_decode1_headers(mpstr_tag hip, byte[] buffer, int len, float[] pcm_l, float[] pcm_r, MP3Data mp3data, FrameSkip enc) {
        if (hip == null) {
            return -1;
        }
        IDecoder dec = new IDecoder() { // from class: net.sourceforge.lame.mpg.MPGLib.2
            @Override // net.sourceforge.lame.mpg.MPGLib.IDecoder
            public int decode(mpstr_tag mp, byte[] in, int bufferPos, int isize, float[] out, int osize, ProcessedBytes done) {
                return MPGLib.this.interf.decodeMP3(mp, in, bufferPos, isize, out, osize, done);
            }
        };
        float[] out = new float[OUTSIZE_CLIPPED];
        return decode1_headersB_clipchoice(hip, buffer, 0, len, pcm_l, 0, pcm_r, 0, mp3data, enc, out, OUTSIZE_CLIPPED, dec);
    }

    void hip_set_pinfo(mpstr_tag hip, PlottingData pinfo) {
        if (hip != null) {
            hip.pinfo = pinfo;
        }
    }

    static class ProcessedBytes {
        int pb;

        ProcessedBytes() {
        }
    }
}
