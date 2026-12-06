package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;
import net.duceng.xsynth.Synth;
import net.sourceforge.lame.mpg.Interface;
import net.sourceforge.lame.mpg.MPGLib;

/* JADX INFO: loaded from: classes8.dex */
public class Lame {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final int EXTREME = 1002;
    public static final int EXTREME_FAST = 1005;
    public static final int INSANE = 1003;
    public static final long LAME_ID = -487877;
    static final int LAME_MAXALBUMART = 131072;
    public static final int LAME_MAXMP3BUFFER = 147456;
    public static final int MEDIUM = 1006;
    public static final int MEDIUM_FAST = 1007;
    private static final int QUALITY_DEFAULT = 3;
    public static final int QUALITY_HIGH = 2;
    public static final int QUALITY_HIGHEST = 1;
    public static final int QUALITY_LOW = 7;
    public static final int QUALITY_LOWEST = 9;
    public static final int QUALITY_MIDDLE = 5;
    public static final int QUALITY_MIDDLE_LOW = 6;
    public static final int R3MIX = 1000;
    public static final int STANDARD = 1001;
    public static final int STANDARD_FAST = 1004;
    public static final int V0 = 500;
    public static final int V1 = 490;
    public static final int V2 = 480;
    public static final int V3 = 470;
    public static final int V4 = 460;
    public static final int V5 = 450;
    public static final int V6 = 440;
    public static final int V7 = 430;
    public static final int V8 = 420;
    public static final int V9 = 410;
    private MPGLib mpglib;
    private Version version = new Version();
    private LameGlobalFlags gfp = new LameGlobalFlags();
    private GetAudio gaud = new GetAudio();
    private GainAnalysis ga = new GainAnalysis();
    private BitStream bs = new BitStream();
    private Presets p = new Presets();
    private QuantizePVT qupvt = new QuantizePVT();
    private Quantize qu = new Quantize();
    private VBRTag vbr = new VBRTag();
    private ID3Tag id3 = new ID3Tag();
    private Reservoir rv = new Reservoir();
    private Takehiro tak = new Takehiro();
    private Parse parse = new Parse();
    private BRHist hist = new BRHist();
    private PsyModel psy = new PsyModel();
    private Encoder enc = new Encoder();
    private MPGLib mpg = new MPGLib();
    private Interface intf = new Interface();

    public Lame() {
        this.enc.setModules(this.bs, this.psy, this.qupvt, this.vbr);
        this.bs.setModules(this.ga, this.mpg, this.vbr);
        this.id3.setModules(this.bs);
        this.p.setModules(this);
        this.qu.setModules(this.bs, this.rv, this.qupvt, this.tak);
        this.qupvt.setModules(this.tak, this.rv, this.enc.psy);
        this.rv.setModules(this.bs);
        this.tak.setModules(this.qupvt);
        this.vbr.setModules(this, this.bs);
        this.gaud.setModules(this.parse, this.mpg);
        this.parse.setModules(this.id3, this.p);
        this.mpg.setModules(this.intf);
        this.intf.setModules(this.vbr);
        lame_init();
    }

    public LameGlobalFlags getFlags() {
        return this.gfp;
    }

    public Parse getParser() {
        return this.parse;
    }

    public GetAudio getAudio() {
        return this.gaud;
    }

    public VBRTag getVbr() {
        return this.vbr;
    }

    public ID3Tag getId3() {
        return this.id3;
    }

    public BRHist getHist() {
        return this.hist;
    }

    private float filter_coef(float x) {
        if (x > 1.0d) {
            return 0.0f;
        }
        if (x <= 0.0d) {
            return 1.0f;
        }
        return (float) Math.cos(((double) x) * 1.5707963267948966d);
    }

    private void lame_init_params_ppflt() {
        double fc1;
        double fc2;
        LameInternalFlags gfc = this.gfp.internal_flags;
        int lowpass_band = 32;
        int highpass_band = -1;
        if (gfc.lowpass1 > 0.0f) {
            int minband = 999;
            for (int band = 0; band <= 31; band++) {
                float freq = (float) (((double) band) / 31.0d);
                if (freq >= gfc.lowpass2) {
                    lowpass_band = Math.min(lowpass_band, band);
                }
                if (gfc.lowpass1 < freq && freq < gfc.lowpass2) {
                    minband = Math.min(minband, band);
                }
            }
            if (minband == 999) {
                gfc.lowpass1 = (lowpass_band - 0.75f) / 31.0f;
            } else {
                gfc.lowpass1 = (minband - 0.75f) / 31.0f;
            }
            gfc.lowpass2 = lowpass_band / 31.0f;
        }
        if (gfc.highpass2 > 0.0f && gfc.highpass2 < 0.021774193548387097d) {
            gfc.highpass1 = 0.0f;
            gfc.highpass2 = 0.0f;
            System.err.println("Warning: highpass filter disabled.  highpass frequency too small\n");
        }
        if (gfc.highpass2 > 0.0f) {
            int maxband = -1;
            for (int band2 = 0; band2 <= 31; band2++) {
                float freq2 = band2 / 31.0f;
                if (freq2 <= gfc.highpass1) {
                    highpass_band = Math.max(highpass_band, band2);
                }
                if (gfc.highpass1 < freq2 && freq2 < gfc.highpass2) {
                    maxband = Math.max(maxband, band2);
                }
            }
            gfc.highpass1 = highpass_band / 31.0f;
            if (maxband == -1) {
                gfc.highpass2 = (highpass_band + 0.75f) / 31.0f;
            } else {
                gfc.highpass2 = (maxband + 0.75f) / 31.0f;
            }
        }
        for (int band3 = 0; band3 < 32; band3++) {
            float freq3 = band3 / 31.0f;
            if (gfc.highpass2 > gfc.highpass1) {
                fc1 = filter_coef((gfc.highpass2 - freq3) / ((gfc.highpass2 - gfc.highpass1) + 1.0E-20f));
            } else {
                fc1 = 1.0d;
            }
            if (gfc.lowpass2 > gfc.lowpass1) {
                fc2 = filter_coef((freq3 - gfc.lowpass1) / ((gfc.lowpass2 - gfc.lowpass1) + 1.0E-20f));
            } else {
                fc2 = 1.0d;
            }
            gfc.amp_filter[band3] = (float) (fc1 * fc2);
        }
    }

    private void optimum_bandwidth(LowPassHighPass lh, int bitrate) {
        BandPass[] freq_map = {new BandPass(8, 2000), new BandPass(16, 3700), new BandPass(24, 3900), new BandPass(32, 5500), new BandPass(40, 7000), new BandPass(48, 7500), new BandPass(56, 10000), new BandPass(64, 11000), new BandPass(80, 13500), new BandPass(96, 15100), new BandPass(112, 15600), new BandPass(Synth.WAH_PROGRAM, 17000), new BandPass(160, 17500), new BandPass(192, 18600), new BandPass(224, 19400), new BandPass(256, 19700), new BandPass(LameInternalFlags.BPC, 20500)};
        int table_index = nearestBitrateFullIndex(bitrate);
        lh.lowerlimit = freq_map[table_index].lowpass;
    }

    private int optimum_samplefreq(int lowpassfreq, int input_samplefreq) {
        int suggested_samplefreq = 44100;
        if (input_samplefreq >= 48000) {
            suggested_samplefreq = 48000;
        } else if (input_samplefreq >= 44100) {
            suggested_samplefreq = 44100;
        } else if (input_samplefreq >= 32000) {
            suggested_samplefreq = 32000;
        } else if (input_samplefreq >= 24000) {
            suggested_samplefreq = 24000;
        } else if (input_samplefreq >= 22050) {
            suggested_samplefreq = 22050;
        } else if (input_samplefreq >= 16000) {
            suggested_samplefreq = 16000;
        } else if (input_samplefreq >= 12000) {
            suggested_samplefreq = 12000;
        } else if (input_samplefreq >= 11025) {
            suggested_samplefreq = 11025;
        } else if (input_samplefreq >= 8000) {
            suggested_samplefreq = 8000;
        }
        if (lowpassfreq == -1) {
            return suggested_samplefreq;
        }
        if (lowpassfreq <= 15960) {
            suggested_samplefreq = 44100;
        }
        if (lowpassfreq <= 15250) {
            suggested_samplefreq = 32000;
        }
        if (lowpassfreq <= 11220) {
            suggested_samplefreq = 24000;
        }
        if (lowpassfreq <= 9970) {
            suggested_samplefreq = 22050;
        }
        if (lowpassfreq <= 7230) {
            suggested_samplefreq = 16000;
        }
        if (lowpassfreq <= 5420) {
            suggested_samplefreq = 12000;
        }
        if (lowpassfreq <= 4510) {
            suggested_samplefreq = 11025;
        }
        if (lowpassfreq <= 3970) {
            suggested_samplefreq = 8000;
        }
        if (input_samplefreq < suggested_samplefreq) {
            if (input_samplefreq > 44100) {
                return 48000;
            }
            if (input_samplefreq > 32000) {
                return 44100;
            }
            if (input_samplefreq > 24000) {
                return 32000;
            }
            if (input_samplefreq > 22050) {
                return 24000;
            }
            if (input_samplefreq > 16000) {
                return 22050;
            }
            if (input_samplefreq > 12000) {
                return 16000;
            }
            if (input_samplefreq > 11025) {
                return 12000;
            }
            return input_samplefreq > 8000 ? 11025 : 8000;
        }
        return suggested_samplefreq;
    }

    private void lame_init_qval() {
        LameInternalFlags gfc = this.gfp.internal_flags;
        switch (this.gfp.getQuality()) {
            case 0:
                gfc.psymodel = 1;
                if (gfc.noise_shaping == 0) {
                    gfc.noise_shaping = 1;
                }
                if (gfc.substep_shaping == 0) {
                    gfc.substep_shaping = 2;
                }
                gfc.noise_shaping_amp = 2;
                gfc.noise_shaping_stop = 1;
                if (gfc.subblock_gain == -1) {
                    gfc.subblock_gain = 1;
                }
                gfc.use_best_huffman = 1;
                gfc.full_outer_loop = 0;
                return;
            case 1:
                gfc.psymodel = 1;
                if (gfc.noise_shaping == 0) {
                    gfc.noise_shaping = 1;
                }
                if (gfc.substep_shaping == 0) {
                    gfc.substep_shaping = 2;
                }
                gfc.noise_shaping_amp = 2;
                gfc.noise_shaping_stop = 1;
                if (gfc.subblock_gain == -1) {
                    gfc.subblock_gain = 1;
                }
                gfc.use_best_huffman = 1;
                gfc.full_outer_loop = 0;
                return;
            case 2:
                gfc.psymodel = 1;
                if (gfc.noise_shaping == 0) {
                    gfc.noise_shaping = 1;
                }
                if (gfc.substep_shaping == 0) {
                    gfc.substep_shaping = 2;
                }
                gfc.noise_shaping_amp = 1;
                gfc.noise_shaping_stop = 1;
                if (gfc.subblock_gain == -1) {
                    gfc.subblock_gain = 1;
                }
                gfc.use_best_huffman = 1;
                gfc.full_outer_loop = 0;
                return;
            case 3:
                gfc.psymodel = 1;
                if (gfc.noise_shaping == 0) {
                    gfc.noise_shaping = 1;
                }
                gfc.noise_shaping_amp = 1;
                gfc.noise_shaping_stop = 1;
                if (gfc.subblock_gain == -1) {
                    gfc.subblock_gain = 1;
                }
                gfc.use_best_huffman = 1;
                gfc.full_outer_loop = 0;
                return;
            case 4:
                gfc.psymodel = 1;
                if (gfc.noise_shaping == 0) {
                    gfc.noise_shaping = 1;
                }
                gfc.noise_shaping_amp = 0;
                gfc.noise_shaping_stop = 0;
                if (gfc.subblock_gain == -1) {
                    gfc.subblock_gain = 1;
                }
                gfc.use_best_huffman = 1;
                gfc.full_outer_loop = 0;
                return;
            case 5:
                gfc.psymodel = 1;
                if (gfc.noise_shaping == 0) {
                    gfc.noise_shaping = 1;
                }
                gfc.noise_shaping_amp = 0;
                gfc.noise_shaping_stop = 0;
                if (gfc.subblock_gain == -1) {
                    gfc.subblock_gain = 1;
                }
                gfc.use_best_huffman = 0;
                gfc.full_outer_loop = 0;
                return;
            case 6:
                gfc.psymodel = 1;
                if (gfc.noise_shaping == 0) {
                    gfc.noise_shaping = 1;
                }
                gfc.noise_shaping_amp = 0;
                gfc.noise_shaping_stop = 0;
                if (gfc.subblock_gain == -1) {
                    gfc.subblock_gain = 1;
                }
                gfc.use_best_huffman = 0;
                gfc.full_outer_loop = 0;
                return;
            case 7:
                break;
            case 8:
                this.gfp.setQuality(7);
                break;
            default:
                gfc.psymodel = 0;
                gfc.noise_shaping = 0;
                gfc.noise_shaping_amp = 0;
                gfc.noise_shaping_stop = 0;
                gfc.use_best_huffman = 0;
                gfc.full_outer_loop = 0;
                return;
        }
        gfc.psymodel = 1;
        gfc.noise_shaping = 0;
        gfc.noise_shaping_amp = 0;
        gfc.noise_shaping_stop = 0;
        gfc.use_best_huffman = 0;
        gfc.full_outer_loop = 0;
    }

    private double linear_int(double a, double b, double m) {
        return ((b - a) * m) + a;
    }

    private int FindNearestBitrate(int bRate, int version, int samplerate) {
        if (samplerate < 16000) {
            version = 2;
        }
        int bitrate = Tables.bitrate_table[version][1];
        for (int i = 2; i <= 14; i++) {
            if (Tables.bitrate_table[version][i] > 0 && Math.abs(Tables.bitrate_table[version][i] - bRate) < Math.abs(bitrate - bRate)) {
                bitrate = Tables.bitrate_table[version][i];
            }
        }
        return bitrate;
    }

    public final int nearestBitrateFullIndex(int bitrate) {
        int[] full_bitrate_table = {8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, Synth.WAH_PROGRAM, 160, 192, 224, 256, LameInternalFlags.BPC};
        int upper_range_kbps = full_bitrate_table[16];
        int upper_range = 16;
        int lower_range_kbps = full_bitrate_table[16];
        int lower_range = 16;
        for (int b = 0; b < 16; b++) {
            if (Math.max(bitrate, full_bitrate_table[b + 1]) != bitrate) {
                upper_range_kbps = full_bitrate_table[b + 1];
                upper_range = b + 1;
                lower_range_kbps = full_bitrate_table[b];
                lower_range = b;
                break;
            }
        }
        if (upper_range_kbps - bitrate > bitrate - lower_range_kbps) {
            return lower_range;
        }
        return upper_range;
    }

    private int map2MP3Frequency(int freq) {
        if (freq <= 8000) {
            return 8000;
        }
        if (freq <= 11025) {
            return 11025;
        }
        if (freq <= 12000) {
            return 12000;
        }
        if (freq <= 16000) {
            return 16000;
        }
        if (freq <= 22050) {
            return 22050;
        }
        if (freq <= 24000) {
            return 24000;
        }
        if (freq <= 32000) {
            return 32000;
        }
        if (freq <= 44100) {
            return 44100;
        }
        return 48000;
    }

    private int SmpFrqIndex(int sample_freq) {
        switch (sample_freq) {
            case 8000:
                this.gfp.setMpegVersion(0);
                return 2;
            case 11025:
                this.gfp.setMpegVersion(0);
                return 0;
            case 12000:
                this.gfp.setMpegVersion(0);
                return 1;
            case 16000:
                this.gfp.setMpegVersion(0);
                return 2;
            case 22050:
                this.gfp.setMpegVersion(0);
                return 0;
            case 24000:
                this.gfp.setMpegVersion(0);
                return 1;
            case 32000:
                this.gfp.setMpegVersion(1);
                return 2;
            case 44100:
                this.gfp.setMpegVersion(1);
                return 0;
            case 48000:
                this.gfp.setMpegVersion(1);
                return 1;
            default:
                this.gfp.setMpegVersion(0);
                return -1;
        }
    }

    public final int BitrateIndex(int bRate, int version, int samplerate) {
        if (samplerate < 16000) {
            version = 2;
        }
        for (int i = 0; i <= 14; i++) {
            if (Tables.bitrate_table[version][i] > 0 && Tables.bitrate_table[version][i] == bRate) {
                return i;
            }
        }
        return -1;
    }

    private float blackman(float x, float fcn, int l) {
        float wcn = (float) (((double) fcn) * 3.141592653589793d);
        float x2 = x / l;
        if (x2 < 0.0f) {
            x2 = 0.0f;
        }
        if (x2 > 1.0f) {
            x2 = 1.0f;
        }
        float x3 = x2 - 0.5f;
        float bkwn = (0.42f - (((float) Math.cos(((double) (2.0f * x2)) * 3.141592653589793d)) * 0.5f)) + (((float) Math.cos(((double) (4.0f * x2)) * 3.141592653589793d)) * 0.08f);
        if (Math.abs(x3) < 1.0E-9d) {
            return (float) (((double) wcn) / 3.141592653589793d);
        }
        return (float) ((((double) bkwn) * Math.sin((l * wcn) * x3)) / ((((double) l) * 3.141592653589793d) * ((double) x3)));
    }

    private int gcd(int i, int j) {
        return j != 0 ? gcd(j, i % j) : i;
    }

    private int fill_buffer_resample(float[] outbuf, int outbufPos, int desired_len, float[] inbuf, int in_bufferPos, int len, NumUsed num_used, int ch) {
        LameInternalFlags gfc = this.gfp.internal_flags;
        int j = 0;
        int bpc = this.gfp.getOutSampleRate() / gcd(this.gfp.getOutSampleRate(), this.gfp.getInSampleRate());
        if (bpc > 320) {
            bpc = LameInternalFlags.BPC;
        }
        float intratio = Math.abs(gfc.resample_ratio - Math.floor(gfc.resample_ratio + 0.5d)) < 1.0E-4d ? 1.0f : 0.0f;
        float fcn = 1.0f / ((float) gfc.resample_ratio);
        if (fcn > 1.0d) {
            fcn = 1.0f;
        }
        int filter_l = 31;
        if (31 % 2 == 0) {
            filter_l = 31 - 1;
        }
        int filter_l2 = (int) (filter_l + intratio);
        int BLACKSIZE = filter_l2 + 1;
        float f = 2.0f;
        if (gfc.fill_buffer_resample_init == 0) {
            gfc.inbuf_old[0] = new float[BLACKSIZE];
            gfc.inbuf_old[1] = new float[BLACKSIZE];
            for (int i = 0; i <= bpc * 2; i++) {
                gfc.blackfilt[i] = new float[BLACKSIZE];
            }
            gfc.itime[0] = 0.0d;
            gfc.itime[1] = 0.0d;
            j = 0;
            while (j <= bpc * 2) {
                float sum = 0.0f;
                float offset = (j - bpc) / (bpc * f);
                for (int i2 = 0; i2 <= filter_l2; i2++) {
                    float[] fArr = gfc.blackfilt[j];
                    float fBlackman = blackman(i2 - offset, fcn, filter_l2);
                    fArr[i2] = fBlackman;
                    sum += fBlackman;
                }
                for (int i3 = 0; i3 <= filter_l2; i3++) {
                    float[] fArr2 = gfc.blackfilt[j];
                    fArr2[i3] = fArr2[i3] / sum;
                }
                j++;
                f = 2.0f;
            }
            gfc.fill_buffer_resample_init = 1;
        }
        float[] inbuf_old = gfc.inbuf_old[ch];
        int k = 0;
        while (k < desired_len) {
            float intratio2 = intratio;
            float fcn2 = fcn;
            double time0 = ((double) k) * gfc.resample_ratio;
            j = (int) Math.floor(time0 - gfc.itime[ch]);
            if ((filter_l2 + j) - (filter_l2 / 2) >= len) {
                break;
            }
            float offset2 = (float) ((time0 - gfc.itime[ch]) - (((double) j) + (((double) (filter_l2 % 2)) * 0.5d)));
            if (Math.abs(offset2) > 0.501d) {
                throw new AssertionError();
            }
            int joff = (int) Math.floor(((double) ((offset2 * 2.0f * bpc) + bpc)) + 0.5d);
            float xvalue = 0.0f;
            for (int i4 = 0; i4 <= filter_l2; i4++) {
                int j2 = (i4 + j) - (filter_l2 / 2);
                if (j2 >= len) {
                    throw new AssertionError();
                }
                if (j2 + BLACKSIZE < 0) {
                    throw new AssertionError();
                }
                float y = j2 < 0 ? inbuf_old[BLACKSIZE + j2] : inbuf[in_bufferPos + j2];
                xvalue += gfc.blackfilt[joff][i4] * y;
            }
            outbuf[outbufPos + k] = xvalue;
            k++;
            fcn = fcn2;
            intratio = intratio2;
        }
        num_used.num_used = Math.min(len, (filter_l2 + j) - (filter_l2 / 2));
        double[] dArr = gfc.itime;
        dArr[ch] = dArr[ch] + (((double) num_used.num_used) - (((double) k) * gfc.resample_ratio));
        if (num_used.num_used >= BLACKSIZE) {
            for (int i5 = 0; i5 < BLACKSIZE; i5++) {
                inbuf_old[i5] = inbuf[((in_bufferPos + num_used.num_used) + i5) - BLACKSIZE];
            }
        } else {
            int i6 = num_used.num_used;
            int n_shift = BLACKSIZE - i6;
            int i7 = 0;
            while (i7 < n_shift) {
                inbuf_old[i7] = inbuf_old[num_used.num_used + i7];
                i7++;
            }
            int j3 = 0;
            while (i7 < BLACKSIZE) {
                inbuf_old[i7] = inbuf[in_bufferPos + j3];
                i7++;
                j3++;
            }
            if (j3 != num_used.num_used) {
                throw new AssertionError();
            }
        }
        return k;
    }

    private void fill_buffer(float[][] mfbuf, float[][] in_buffer, int in_bufferPos, int nsamples, InOut io) {
        LameInternalFlags gfc = this.gfp.internal_flags;
        if (gfc.resample_ratio < 0.9999d || gfc.resample_ratio > 1.0001d) {
            for (int ch = 0; ch < gfc.channels_out; ch++) {
                NumUsed numUsed = new NumUsed();
                io.n_out = fill_buffer_resample(mfbuf[ch], gfc.mf_size, this.gfp.getFrameSize(), in_buffer[ch], in_bufferPos, nsamples, numUsed, ch);
                io.n_in = numUsed.num_used;
            }
            return;
        }
        io.n_out = Math.min(this.gfp.getFrameSize(), nsamples);
        io.n_in = io.n_out;
        for (int i = 0; i < io.n_out; i++) {
            mfbuf[0][gfc.mf_size + i] = in_buffer[0][in_bufferPos + i];
            if (gfc.channels_out == 2) {
                mfbuf[1][gfc.mf_size + i] = in_buffer[1][in_bufferPos + i];
            }
        }
    }

    public final int initParams() {
        int i;
        double lowpass;
        LameInternalFlags gfc = this.gfp.internal_flags;
        gfc.Class_ID = 0L;
        if (gfc.ATH == null) {
            gfc.ATH = new ATH();
        }
        if (gfc.PSY == null) {
            gfc.PSY = new PSY();
        }
        if (gfc.rgdata == null) {
            gfc.rgdata = new ReplayGain();
        }
        gfc.channels_in = this.gfp.getInNumChannels();
        if (gfc.channels_in == 1) {
            this.gfp.setMode(MPEGMode.MONO);
        }
        gfc.channels_out = this.gfp.getMode() == MPEGMode.MONO ? 1 : 2;
        gfc.mode_ext = 2;
        if (this.gfp.getMode() == MPEGMode.MONO) {
            this.gfp.force_ms = $assertionsDisabled;
        }
        if (this.gfp.getVBR() == VbrMode.vbr_off && this.gfp.VBR_mean_bitrate_kbps != 128 && this.gfp.getBitRate() == 0) {
            this.gfp.setBitRate(this.gfp.VBR_mean_bitrate_kbps);
        }
        if (this.gfp.getVBR() != VbrMode.vbr_off && this.gfp.getVBR() != VbrMode.vbr_mtrh && this.gfp.getVBR() != VbrMode.vbr_mt) {
            this.gfp.free_format = $assertionsDisabled;
        }
        if (this.gfp.getVBR() == VbrMode.vbr_off && this.gfp.getBitRate() == 0 && BitStream.EQ(this.gfp.compression_ratio, 0.0f)) {
            this.gfp.compression_ratio = 11.025f;
        }
        if (this.gfp.getVBR() == VbrMode.vbr_off && this.gfp.compression_ratio > 0.0f) {
            if (this.gfp.getOutSampleRate() == 0) {
                this.gfp.setOutSampleRate(map2MP3Frequency((int) (((double) this.gfp.getInSampleRate()) * 0.97d)));
            }
            this.gfp.setBitRate((int) (((this.gfp.getOutSampleRate() * 16) * gfc.channels_out) / (this.gfp.compression_ratio * 1000.0f)));
            gfc.samplerate_index = SmpFrqIndex(this.gfp.getOutSampleRate());
            if (!this.gfp.free_format) {
                this.gfp.setBitRate(FindNearestBitrate(this.gfp.getBitRate(), this.gfp.getMpegVersion(), this.gfp.getOutSampleRate()));
            }
        }
        if (this.gfp.getOutSampleRate() != 0) {
            if (this.gfp.getOutSampleRate() < 16000) {
                this.gfp.VBR_mean_bitrate_kbps = Math.max(this.gfp.VBR_mean_bitrate_kbps, 8);
                this.gfp.VBR_mean_bitrate_kbps = Math.min(this.gfp.VBR_mean_bitrate_kbps, 64);
            } else if (this.gfp.getOutSampleRate() < 32000) {
                this.gfp.VBR_mean_bitrate_kbps = Math.max(this.gfp.VBR_mean_bitrate_kbps, 8);
                this.gfp.VBR_mean_bitrate_kbps = Math.min(this.gfp.VBR_mean_bitrate_kbps, 160);
            } else {
                this.gfp.VBR_mean_bitrate_kbps = Math.max(this.gfp.VBR_mean_bitrate_kbps, 32);
                this.gfp.VBR_mean_bitrate_kbps = Math.min(this.gfp.VBR_mean_bitrate_kbps, LameInternalFlags.BPC);
            }
        }
        if (this.gfp.lowpassfreq != 0) {
            i = 9;
        } else {
            switch (this.gfp.getVBR()) {
                case vbr_off:
                    i = 9;
                    LowPassHighPass lh = new LowPassHighPass();
                    optimum_bandwidth(lh, this.gfp.getBitRate());
                    double lowpass2 = lh.lowerlimit;
                    lowpass = lowpass2;
                    break;
                case vbr_abr:
                    i = 9;
                    LowPassHighPass lh2 = new LowPassHighPass();
                    optimum_bandwidth(lh2, this.gfp.VBR_mean_bitrate_kbps);
                    double lowpass3 = lh2.lowerlimit;
                    lowpass = lowpass3;
                    break;
                case vbr_rh:
                    int[] x = {19500, 19000, 18600, 18000, 17500, 16000, 15600, 14900, 12500, 10000, 3950};
                    if (this.gfp.getVBRQuality() < 0 || this.gfp.getVBRQuality() > 9) {
                        i = 9;
                        lowpass = 19500.0d;
                    } else {
                        double a = x[this.gfp.getVBRQuality()];
                        double b = x[this.gfp.getVBRQuality() + 1];
                        double m = this.gfp.VBR_q_frac;
                        i = 9;
                        lowpass = linear_int(a, b, m);
                    }
                    break;
                default:
                    i = 9;
                    int[] x2 = {19500, 19000, 18500, 18000, 17500, 16500, 15500, 14500, 12500, 9500, 3950};
                    if (this.gfp.getVBRQuality() >= 0 && this.gfp.getVBRQuality() <= 9) {
                        double a2 = x2[this.gfp.getVBRQuality()];
                        double d = x2[this.gfp.getVBRQuality() + 1];
                        double m2 = this.gfp.VBR_q_frac;
                        lowpass = linear_int(a2, d, m2);
                    } else {
                        lowpass = 19500.0d;
                    }
                    break;
            }
            if (this.gfp.getMode() == MPEGMode.MONO && (this.gfp.getVBR() == VbrMode.vbr_off || this.gfp.getVBR() == VbrMode.vbr_abr)) {
                lowpass *= 1.5d;
            }
            this.gfp.lowpassfreq = (int) lowpass;
        }
        if (this.gfp.getOutSampleRate() == 0) {
            if (this.gfp.lowpassfreq * 2 > this.gfp.getInSampleRate()) {
                this.gfp.lowpassfreq = this.gfp.getInSampleRate() / 2;
            }
            this.gfp.setOutSampleRate(optimum_samplefreq(this.gfp.lowpassfreq, this.gfp.getInSampleRate()));
        }
        this.gfp.lowpassfreq = Math.min(20500, this.gfp.lowpassfreq);
        this.gfp.lowpassfreq = Math.min(this.gfp.getOutSampleRate() / 2, this.gfp.lowpassfreq);
        if (this.gfp.getVBR() == VbrMode.vbr_off) {
            this.gfp.compression_ratio = ((this.gfp.getOutSampleRate() * 16) * gfc.channels_out) / (this.gfp.getBitRate() * 1000.0f);
        }
        if (this.gfp.getVBR() == VbrMode.vbr_abr) {
            this.gfp.compression_ratio = ((this.gfp.getOutSampleRate() * 16) * gfc.channels_out) / (this.gfp.VBR_mean_bitrate_kbps * 1000.0f);
        }
        if (!this.gfp.bWriteVbrTag) {
            this.gfp.setFindReplayGain($assertionsDisabled);
            this.gfp.decode_on_the_fly = $assertionsDisabled;
            gfc.findPeakSample = $assertionsDisabled;
        }
        gfc.findReplayGain = this.gfp.isFindReplayGain();
        gfc.decode_on_the_fly = this.gfp.decode_on_the_fly;
        if (gfc.decode_on_the_fly) {
            gfc.findPeakSample = true;
        }
        if (gfc.findReplayGain && this.ga.InitGainAnalysis(gfc.rgdata, this.gfp.getOutSampleRate()) == 0) {
            this.gfp.internal_flags = null;
            return -6;
        }
        if (gfc.decode_on_the_fly && !this.gfp.decode_only) {
            if (gfc.hip != null) {
                this.mpglib.hip_decode_exit(gfc.hip);
            }
            gfc.hip = this.mpglib.hip_decode_init();
        }
        gfc.mode_gr = this.gfp.getOutSampleRate() <= 24000 ? 1 : 2;
        this.gfp.setFrameSize(gfc.mode_gr * Encoder.ENCDELAY);
        this.gfp.setEncoderDelay(Encoder.ENCDELAY);
        gfc.resample_ratio = ((double) this.gfp.getInSampleRate()) / ((double) this.gfp.getOutSampleRate());
        switch (this.gfp.getVBR()) {
            case vbr_abr:
                this.gfp.compression_ratio = ((this.gfp.getOutSampleRate() * 16) * gfc.channels_out) / (this.gfp.VBR_mean_bitrate_kbps * 1000.0f);
                break;
            case vbr_rh:
            case vbr_mt:
            case vbr_mtrh:
                float[] cmp = {5.7f, 6.5f, 7.3f, 8.2f, 10.0f, 11.9f, 13.0f, 14.0f, 15.0f, 16.5f};
                this.gfp.compression_ratio = cmp[this.gfp.getVBRQuality()];
                break;
            default:
                this.gfp.compression_ratio = ((this.gfp.getOutSampleRate() * 16) * gfc.channels_out) / (this.gfp.getBitRate() * 1000.0f);
                break;
        }
        if (this.gfp.getMode() == MPEGMode.NOT_SET) {
            this.gfp.setMode(MPEGMode.JOINT_STEREO);
        }
        if (this.gfp.highpassfreq > 0) {
            gfc.highpass1 = this.gfp.highpassfreq * 2.0f;
            if (this.gfp.highpasswidth >= 0) {
                gfc.highpass2 = (this.gfp.highpassfreq + this.gfp.highpasswidth) * 2.0f;
            } else {
                gfc.highpass2 = this.gfp.highpassfreq * 2.0f;
            }
            gfc.highpass1 /= this.gfp.getOutSampleRate();
            gfc.highpass2 /= this.gfp.getOutSampleRate();
        } else {
            gfc.highpass1 = 0.0f;
            gfc.highpass2 = 0.0f;
        }
        if (this.gfp.lowpassfreq > 0) {
            gfc.lowpass2 = this.gfp.lowpassfreq * 2.0f;
            if (this.gfp.lowpasswidth >= 0) {
                gfc.lowpass1 = (this.gfp.lowpassfreq - this.gfp.lowpasswidth) * 2.0f;
                if (gfc.lowpass1 < 0.0f) {
                    gfc.lowpass1 = 0.0f;
                }
            } else {
                gfc.lowpass1 = this.gfp.lowpassfreq * 2.0f;
            }
            gfc.lowpass1 /= this.gfp.getOutSampleRate();
            gfc.lowpass2 /= this.gfp.getOutSampleRate();
        } else {
            gfc.lowpass1 = 0.0f;
            gfc.lowpass2 = 0.0f;
        }
        lame_init_params_ppflt();
        gfc.samplerate_index = SmpFrqIndex(this.gfp.getOutSampleRate());
        if (gfc.samplerate_index < 0) {
            this.gfp.internal_flags = null;
            return -1;
        }
        if (this.gfp.getVBR() == VbrMode.vbr_off) {
            if (this.gfp.free_format) {
                gfc.bitrate_index = 0;
            } else {
                this.gfp.setBitRate(FindNearestBitrate(this.gfp.getBitRate(), this.gfp.getMpegVersion(), this.gfp.getOutSampleRate()));
                gfc.bitrate_index = BitrateIndex(this.gfp.getBitRate(), this.gfp.getMpegVersion(), this.gfp.getOutSampleRate());
                if (gfc.bitrate_index <= 0) {
                    this.gfp.internal_flags = null;
                    return -1;
                }
            }
        } else {
            gfc.bitrate_index = 1;
        }
        if (this.gfp.analysis) {
            this.gfp.bWriteVbrTag = $assertionsDisabled;
        }
        if (gfc.pinfo != null) {
            this.gfp.bWriteVbrTag = $assertionsDisabled;
        }
        this.bs.init_bit_stream_w(gfc);
        int j = gfc.samplerate_index + (this.gfp.getMpegVersion() * 3) + ((this.gfp.getOutSampleRate() < 16000 ? 1 : 0) * 6);
        for (int i2 = 0; i2 < 23; i2++) {
            gfc.scalefac_band.l[i2] = this.qupvt.sfBandIndex[j].l[i2];
        }
        int i3 = 0;
        while (true) {
            if (i3 < 7) {
                int size = (gfc.scalefac_band.l[22] - gfc.scalefac_band.l[21]) / 6;
                int start = gfc.scalefac_band.l[21] + (i3 * size);
                gfc.scalefac_band.psfb21[i3] = start;
                i3++;
            } else {
                gfc.scalefac_band.psfb21[6] = 576;
                for (int i4 = 0; i4 < 14; i4++) {
                    gfc.scalefac_band.s[i4] = this.qupvt.sfBandIndex[j].s[i4];
                }
                for (int i5 = 0; i5 < 7; i5++) {
                    int size2 = (gfc.scalefac_band.s[13] - gfc.scalefac_band.s[12]) / 6;
                    int start2 = gfc.scalefac_band.s[12] + (i5 * size2);
                    gfc.scalefac_band.psfb12[i5] = start2;
                }
                gfc.scalefac_band.psfb12[6] = 192;
                if (this.gfp.getMpegVersion() == 1) {
                    gfc.sideinfo_len = gfc.channels_out != 1 ? 36 : 21;
                } else {
                    gfc.sideinfo_len = gfc.channels_out == 1 ? 13 : 21;
                }
                if (this.gfp.error_protection) {
                    gfc.sideinfo_len += 2;
                }
                lame_init_bitstream();
                gfc.Class_ID = LAME_ID;
                for (int k = 0; k < 19; k++) {
                    gfc.nsPsy.pefirbuf[k] = gfc.mode_gr * 700 * gfc.channels_out;
                }
                if (this.gfp.ATHtype == -1) {
                    this.gfp.ATHtype = 4;
                }
                if (this.gfp.getVBRQuality() > i) {
                    throw new AssertionError();
                }
                if (this.gfp.getVBRQuality() >= 0) {
                    switch (this.gfp.getVBR()) {
                        case vbr_rh:
                            this.p.apply_preset(this.gfp, 500 - (this.gfp.getVBRQuality() * 10), 0);
                            gfc.PSY.mask_adjust = this.gfp.maskingadjust;
                            gfc.PSY.mask_adjust_short = this.gfp.maskingadjust_short;
                            if (this.gfp.experimentalY) {
                                gfc.sfb21_extra = $assertionsDisabled;
                            } else {
                                gfc.sfb21_extra = this.gfp.getOutSampleRate() > 44000;
                            }
                            if (this.gfp.getQuality() > 6) {
                                this.gfp.setQuality(6);
                            }
                            if (this.gfp.getQuality() < 0) {
                                this.gfp.setQuality(3);
                            }
                            gfc.iteration_loop = new VBROldIterationLoop(this.qu);
                            break;
                        case vbr_mt:
                            this.gfp.setVBR(VbrMode.vbr_mtrh);
                        case vbr_mtrh:
                            if (this.gfp.useTemporal == null) {
                                this.gfp.useTemporal = Boolean.valueOf($assertionsDisabled);
                            }
                            this.p.apply_preset(this.gfp, 500 - (this.gfp.getVBRQuality() * 10), 0);
                            if (this.gfp.getQuality() < 0) {
                                this.gfp.setQuality(3);
                            }
                            if (this.gfp.getQuality() < 5) {
                                this.gfp.setQuality(0);
                            }
                            if (this.gfp.getQuality() > 5) {
                                this.gfp.setQuality(5);
                            }
                            gfc.PSY.mask_adjust = this.gfp.maskingadjust;
                            gfc.PSY.mask_adjust_short = this.gfp.maskingadjust_short;
                            if (this.gfp.experimentalY) {
                                gfc.sfb21_extra = $assertionsDisabled;
                            } else {
                                gfc.sfb21_extra = this.gfp.getOutSampleRate() > 44000;
                            }
                            gfc.iteration_loop = new VBRNewIterationLoop(this.qu);
                            break;
                        default:
                            gfc.sfb21_extra = $assertionsDisabled;
                            if (this.gfp.getQuality() < 0) {
                                this.gfp.setQuality(3);
                            }
                            VbrMode vbrmode = this.gfp.getVBR();
                            if (vbrmode == VbrMode.vbr_off) {
                                this.gfp.VBR_mean_bitrate_kbps = this.gfp.getBitRate();
                            }
                            this.p.apply_preset(this.gfp, this.gfp.VBR_mean_bitrate_kbps, 0);
                            this.gfp.setVBR(vbrmode);
                            gfc.PSY.mask_adjust = this.gfp.maskingadjust;
                            gfc.PSY.mask_adjust_short = this.gfp.maskingadjust_short;
                            if (vbrmode == VbrMode.vbr_off) {
                                gfc.iteration_loop = new CBRNewIterationLoop(this.qu);
                            } else {
                                gfc.iteration_loop = new ABRIterationLoop(this.qu);
                            }
                            break;
                    }
                    if (this.gfp.getVBR() != VbrMode.vbr_off) {
                        gfc.VBR_min_bitrate = 1;
                        gfc.VBR_max_bitrate = 14;
                        if (this.gfp.getOutSampleRate() < 16000) {
                            gfc.VBR_max_bitrate = 8;
                        }
                        if (this.gfp.VBR_min_bitrate_kbps != 0) {
                            this.gfp.VBR_min_bitrate_kbps = FindNearestBitrate(this.gfp.VBR_min_bitrate_kbps, this.gfp.getMpegVersion(), this.gfp.getOutSampleRate());
                            gfc.VBR_min_bitrate = BitrateIndex(this.gfp.VBR_min_bitrate_kbps, this.gfp.getMpegVersion(), this.gfp.getOutSampleRate());
                            if (gfc.VBR_min_bitrate < 0) {
                                return -1;
                            }
                        }
                        if (this.gfp.VBR_max_bitrate_kbps != 0) {
                            this.gfp.VBR_max_bitrate_kbps = FindNearestBitrate(this.gfp.VBR_max_bitrate_kbps, this.gfp.getMpegVersion(), this.gfp.getOutSampleRate());
                            gfc.VBR_max_bitrate = BitrateIndex(this.gfp.VBR_max_bitrate_kbps, this.gfp.getMpegVersion(), this.gfp.getOutSampleRate());
                            if (gfc.VBR_max_bitrate < 0) {
                                return -1;
                            }
                        }
                        this.gfp.VBR_min_bitrate_kbps = Tables.bitrate_table[this.gfp.getMpegVersion()][gfc.VBR_min_bitrate];
                        this.gfp.VBR_max_bitrate_kbps = Tables.bitrate_table[this.gfp.getMpegVersion()][gfc.VBR_max_bitrate];
                        this.gfp.VBR_mean_bitrate_kbps = Math.min(Tables.bitrate_table[this.gfp.getMpegVersion()][gfc.VBR_max_bitrate], this.gfp.VBR_mean_bitrate_kbps);
                        this.gfp.VBR_mean_bitrate_kbps = Math.max(Tables.bitrate_table[this.gfp.getMpegVersion()][gfc.VBR_min_bitrate], this.gfp.VBR_mean_bitrate_kbps);
                    }
                    if (this.gfp.tune) {
                        gfc.PSY.mask_adjust += this.gfp.tune_value_a;
                        gfc.PSY.mask_adjust_short += this.gfp.tune_value_a;
                    }
                    lame_init_qval();
                    if (this.gfp.athaa_type >= 0) {
                        gfc.ATH.useAdjust = this.gfp.athaa_type;
                    } else {
                        gfc.ATH.useAdjust = 3;
                    }
                    gfc.ATH.aaSensitivityP = (float) Math.pow(10.0d, ((double) this.gfp.athaa_sensitivity) / (-10.0d));
                    if (this.gfp.short_blocks == null) {
                        this.gfp.short_blocks = ShortBlock.short_block_allowed;
                    }
                    if (this.gfp.short_blocks == ShortBlock.short_block_allowed && (this.gfp.getMode() == MPEGMode.JOINT_STEREO || this.gfp.getMode() == MPEGMode.STEREO)) {
                        this.gfp.short_blocks = ShortBlock.short_block_coupled;
                    }
                    if (this.gfp.quant_comp < 0) {
                        this.gfp.quant_comp = 1;
                    }
                    if (this.gfp.quant_comp_short < 0) {
                        this.gfp.quant_comp_short = 0;
                    }
                    if (this.gfp.msfix < 0.0f) {
                        this.gfp.msfix = 0.0f;
                    }
                    this.gfp.exp_nspsytune |= 1;
                    if (this.gfp.internal_flags.nsPsy.attackthre < 0.0f) {
                        this.gfp.internal_flags.nsPsy.attackthre = 4.4f;
                    }
                    if (this.gfp.internal_flags.nsPsy.attackthre_s < 0.0f) {
                        this.gfp.internal_flags.nsPsy.attackthre_s = 25.0f;
                    }
                    if (this.gfp.scale < 0.0f) {
                        this.gfp.scale = 1.0f;
                    }
                    if (this.gfp.ATHtype < 0) {
                        this.gfp.ATHtype = 4;
                    }
                    if (this.gfp.ATHcurve < 0.0f) {
                        this.gfp.ATHcurve = 4.0f;
                    }
                    if (this.gfp.athaa_loudapprox < 0) {
                        this.gfp.athaa_loudapprox = 2;
                    }
                    if (this.gfp.interChRatio < 0.0f) {
                        this.gfp.interChRatio = 0.0f;
                    }
                    if (this.gfp.useTemporal == null) {
                        this.gfp.useTemporal = true;
                    }
                    gfc.frac_SpF = 0;
                    gfc.slot_lag = 0;
                    if (this.gfp.getVBR() == VbrMode.vbr_off) {
                        int mpegVersion = (int) (((((long) (this.gfp.getMpegVersion() + 1)) * 72000) * ((long) this.gfp.getBitRate())) % ((long) this.gfp.getOutSampleRate()));
                        gfc.frac_SpF = mpegVersion;
                        gfc.slot_lag = mpegVersion;
                    }
                    this.qupvt.iteration_init(this.gfp);
                    this.psy.psymodel_init(this.gfp);
                    return 0;
                }
                throw new AssertionError();
            }
        }
    }

    public final void lame_print_config() {
        LameInternalFlags gfc = this.gfp.internal_flags;
        double out_samplerate = this.gfp.getOutSampleRate();
        double in_samplerate = ((double) this.gfp.getOutSampleRate()) * gfc.resample_ratio;
        System.out.println(this.version.getVersion());
        if (this.gfp.getInNumChannels() == 2 && gfc.channels_out == 1) {
            System.out.printf("Autoconverting from stereo to mono. Setting encoding to mono mode.\n", new Object[0]);
        }
        if (BitStream.NEQ((float) gfc.resample_ratio, 1.0f)) {
            System.out.printf("Resampling:  input %g kHz  output %g kHz\n", Double.valueOf(in_samplerate * 0.001d), Double.valueOf(0.001d * out_samplerate));
        }
        if (gfc.highpass2 > 0.0d) {
            System.out.printf("Using polyphase highpass filter, transition band: %5.0f Hz - %5.0f Hz\n", Double.valueOf(((double) gfc.highpass1) * 0.5d * out_samplerate), Double.valueOf(((double) gfc.highpass2) * 0.5d * out_samplerate));
        }
        if (0.0d < gfc.lowpass1 || 0.0d < gfc.lowpass2) {
            System.out.printf("Using polyphase lowpass filter, transition band: %5.0f Hz - %5.0f Hz\n", Double.valueOf(((double) gfc.lowpass1) * 0.5d * out_samplerate), Double.valueOf(((double) gfc.lowpass2) * 0.5d * out_samplerate));
        } else {
            System.out.printf("polyphase lowpass filter disabled\n", new Object[0]);
        }
        if (this.gfp.free_format) {
            System.err.printf("Warning: many decoders cannot handle free format bitstreams\n", new Object[0]);
            if (this.gfp.getBitRate() > 320) {
                System.err.printf("Warning: many decoders cannot handle free format bitrates >320 kbps (see documentation)\n", new Object[0]);
            }
        }
    }

    public final void lame_print_internals() {
        String pc;
        String pc2;
        String pc3;
        String pc4;
        String pc5;
        String pc6;
        LameInternalFlags gfc = this.gfp.internal_flags;
        System.err.printf("\nmisc:\n\n", new Object[0]);
        System.err.printf("\tscaling: %g\n", Float.valueOf(this.gfp.scale));
        System.err.printf("\tch0 (left) scaling: %g\n", Float.valueOf(this.gfp.scale_left));
        System.err.printf("\tch1 (right) scaling: %g\n", Float.valueOf(this.gfp.scale_right));
        switch (gfc.use_best_huffman) {
            case 1:
                pc = "best (outside loop)";
                break;
            case 2:
                pc = "best (inside loop, slow)";
                break;
            default:
                pc = "normal";
                break;
        }
        System.err.printf("\thuffman search: %s\n", pc);
        System.err.printf("\texperimental Y=%d\n", Boolean.valueOf(this.gfp.experimentalY));
        System.err.printf("\t...\n", new Object[0]);
        System.err.printf("\nstream format:\n\n", new Object[0]);
        switch (this.gfp.getMpegVersion()) {
            case 0:
                pc2 = "2.5";
                break;
            case 1:
                pc2 = "1";
                break;
            case 2:
                pc2 = "2";
                break;
            default:
                pc2 = "?";
                break;
        }
        System.err.printf("\tMPEG-%s Layer 3\n", pc2);
        switch (this.gfp.getMode()) {
            case JOINT_STEREO:
                pc3 = "joint stereo";
                break;
            case STEREO:
                pc3 = "stereo";
                break;
            case DUAL_CHANNEL:
                pc3 = "dual channel";
                break;
            case MONO:
                pc3 = "mono";
                break;
            case NOT_SET:
                pc3 = "not set (error)";
                break;
            default:
                pc3 = "unknown (error)";
                break;
        }
        System.err.printf("\t%d channel - %s\n", Integer.valueOf(gfc.channels_out), pc3);
        switch (this.gfp.getVBR()) {
            case vbr_off:
                pc4 = "off";
                break;
            default:
                pc4 = "all";
                break;
        }
        System.err.printf("\tpadding: %s\n", pc4);
        if (VbrMode.vbr_default == this.gfp.getVBR()) {
            pc5 = "(default)";
        } else if (this.gfp.free_format) {
            pc5 = "(free format)";
        } else {
            pc5 = "";
        }
        switch (this.gfp.getVBR()) {
            case vbr_off:
                System.err.printf("\tconstant bitrate - CBR %s\n", pc5);
                break;
            case vbr_abr:
                System.err.printf("\tvariable bitrate - ABR %s\n", pc5);
                break;
            case vbr_rh:
                System.err.printf("\tvariable bitrate - VBR rh %s\n", pc5);
                break;
            case vbr_mt:
                System.err.printf("\tvariable bitrate - VBR mt %s\n", pc5);
                break;
            case vbr_mtrh:
                System.err.printf("\tvariable bitrate - VBR mtrh %s\n", pc5);
                break;
            default:
                System.err.printf("\t ?? oops, some new one ?? \n", new Object[0]);
                break;
        }
        if (this.gfp.bWriteVbrTag) {
            System.err.printf("\tusing LAME Tag\n", new Object[0]);
        }
        System.err.printf("\t...\n", new Object[0]);
        System.err.printf("\npsychoacoustic:\n\n", new Object[0]);
        switch (this.gfp.short_blocks) {
            case short_block_allowed:
                pc6 = "allowed";
                break;
            case short_block_coupled:
                pc6 = "channel coupled";
                break;
            case short_block_dispensed:
                pc6 = "dispensed";
                break;
            case short_block_forced:
                pc6 = "forced";
                break;
            default:
                pc6 = "?";
                break;
        }
        System.err.printf("\tusing short blocks: %s\n", pc6);
        System.err.printf("\tsubblock gain: %d\n", Integer.valueOf(gfc.subblock_gain));
        System.err.printf("\tadjust masking: %g dB\n", Float.valueOf(gfc.PSY.mask_adjust));
        System.err.printf("\tadjust masking short: %g dB\n", Float.valueOf(gfc.PSY.mask_adjust_short));
        System.err.printf("\tquantization comparison: %d\n", Integer.valueOf(this.gfp.quant_comp));
        System.err.printf("\t ^ comparison short blocks: %d\n", Integer.valueOf(this.gfp.quant_comp_short));
        System.err.printf("\tnoise shaping: %d\n", Integer.valueOf(gfc.noise_shaping));
        System.err.printf("\t ^ amplification: %d\n", Integer.valueOf(gfc.noise_shaping_amp));
        System.err.printf("\t ^ stopping: %d\n", Integer.valueOf(gfc.noise_shaping_stop));
        String pc7 = "using";
        if (this.gfp.ATHshort) {
            pc7 = "the only masking for short blocks";
        }
        if (this.gfp.ATHonly) {
            pc7 = "the only masking";
        }
        if (this.gfp.noATH) {
            pc7 = "not used";
        }
        System.err.printf("\tATH: %s\n", pc7);
        System.err.printf("\t ^ type: %d\n", Integer.valueOf(this.gfp.ATHtype));
        System.err.printf("\t ^ shape: %g%s\n", Float.valueOf(this.gfp.ATHcurve), " (only for type 4)");
        System.err.printf("\t ^ level adjustement: %g\n", Float.valueOf(this.gfp.ATHlower));
        System.err.printf("\t ^ adjust type: %d\n", Integer.valueOf(gfc.ATH.useAdjust));
        System.err.printf("\t ^ adjust sensitivity power: %f\n", Float.valueOf(gfc.ATH.aaSensitivityP));
        System.err.printf("\t ^ adapt threshold type: %d\n", Integer.valueOf(this.gfp.athaa_loudapprox));
        System.err.printf("\texperimental psy tunings by Naoki Shibata\n", new Object[0]);
        System.err.printf("\t   adjust masking bass=%g dB, alto=%g dB, treble=%g dB, sfb21=%g dB\n", Double.valueOf(Math.log10(gfc.nsPsy.longfact[0]) * 10.0d), Double.valueOf(Math.log10(gfc.nsPsy.longfact[7]) * 10.0d), Double.valueOf(Math.log10(gfc.nsPsy.longfact[14]) * 10.0d), Double.valueOf(Math.log10(gfc.nsPsy.longfact[21]) * 10.0d));
        String pc8 = this.gfp.useTemporal.booleanValue() ? "yes" : "no";
        System.err.printf("\tusing temporal masking effect: %s\n", pc8);
        System.err.printf("\tinterchannel masking ratio: %g\n", Float.valueOf(this.gfp.interChRatio));
        System.err.printf("\t...\n", new Object[0]);
        System.err.printf("\n", new Object[0]);
    }

    private int lame_encode_frame(float[] inbuf_l, float[] inbuf_r, byte[] mp3buf, int mp3bufPos, int mp3buf_size) {
        int ret = this.enc.lame_encode_mp3_frame(this.gfp, inbuf_l, inbuf_r, mp3buf, mp3bufPos, mp3buf_size);
        this.gfp.frameNum++;
        return ret;
    }

    private void update_inbuffer_size(LameInternalFlags gfc, int nsamples) {
        if (gfc.in_buffer_0 == null || gfc.in_buffer_nsamples < nsamples) {
            gfc.in_buffer_0 = new float[nsamples];
            gfc.in_buffer_1 = new float[nsamples];
            gfc.in_buffer_nsamples = nsamples;
        }
    }

    private int calcNeeded() {
        int mf_needed = Math.max((this.gfp.getFrameSize() + Encoder.BLKSIZE) - 272, (this.gfp.getFrameSize() + 512) - 32);
        if (3984 < mf_needed) {
            throw new AssertionError();
        }
        return mf_needed;
    }

    private int lame_encode_buffer_sample(float[] buffer_l, float[] buffer_r, int nsamples, byte[] mp3buf, int mp3bufPos, int mp3buf_size) {
        char c;
        int buf_size;
        LameInternalFlags gfc = this.gfp.internal_flags;
        int i = 2;
        float[][] mfbuf = new float[2][];
        float[][] in_buffer = new float[2][];
        if (gfc.Class_ID != LAME_ID) {
            return -3;
        }
        if (nsamples == 0) {
            return 0;
        }
        int mp3out = this.bs.copy_buffer(gfc, mp3buf, mp3bufPos, mp3buf_size, 0);
        if (mp3out < 0) {
            return mp3out;
        }
        int mp3bufPos2 = mp3bufPos + mp3out;
        int mp3size = 0 + mp3out;
        in_buffer[0] = buffer_l;
        char c2 = 1;
        in_buffer[1] = buffer_r;
        if (BitStream.NEQ(this.gfp.scale, 0.0f) && BitStream.NEQ(this.gfp.scale, 1.0f)) {
            for (int i2 = 0; i2 < nsamples; i2++) {
                float[] fArr = in_buffer[0];
                fArr[i2] = fArr[i2] * this.gfp.scale;
                if (gfc.channels_out == 2) {
                    float[] fArr2 = in_buffer[1];
                    fArr2[i2] = fArr2[i2] * this.gfp.scale;
                }
            }
        }
        if (BitStream.NEQ(this.gfp.scale_left, 0.0f) && BitStream.NEQ(this.gfp.scale_left, 1.0f)) {
            for (int i3 = 0; i3 < nsamples; i3++) {
                float[] fArr3 = in_buffer[0];
                fArr3[i3] = fArr3[i3] * this.gfp.scale_left;
            }
        }
        if (BitStream.NEQ(this.gfp.scale_right, 0.0f) && BitStream.NEQ(this.gfp.scale_right, 1.0f)) {
            for (int i4 = 0; i4 < nsamples; i4++) {
                float[] fArr4 = in_buffer[1];
                fArr4[i4] = fArr4[i4] * this.gfp.scale_right;
            }
        }
        if (this.gfp.getInNumChannels() == 2 && gfc.channels_out == 1) {
            for (int i5 = 0; i5 < nsamples; i5++) {
                in_buffer[0][i5] = (in_buffer[0][i5] + in_buffer[1][i5]) * 0.5f;
                in_buffer[1][i5] = 0.0f;
            }
        }
        int mf_needed = calcNeeded();
        mfbuf[0] = gfc.mfbuf[0];
        mfbuf[1] = gfc.mfbuf[1];
        int nsamples2 = nsamples;
        int mp3size2 = mp3size;
        int mp3bufPos3 = mp3bufPos2;
        int in_bufferPos = 0;
        while (nsamples2 > 0) {
            float[][] in_buffer_ptr = new float[i][];
            in_buffer_ptr[0] = in_buffer[0];
            in_buffer_ptr[c2] = in_buffer[c2];
            InOut inOut = new InOut();
            float[][] in_buffer2 = in_buffer;
            fill_buffer(mfbuf, in_buffer_ptr, in_bufferPos, nsamples2, inOut);
            int n_in = inOut.n_in;
            int n_out = inOut.n_out;
            if (gfc.findReplayGain && !gfc.decode_on_the_fly && this.ga.AnalyzeSamples(gfc.rgdata, mfbuf[0], gfc.mf_size, mfbuf[c2], gfc.mf_size, n_out, gfc.channels_out) == 0) {
                return -6;
            }
            nsamples2 -= n_in;
            in_bufferPos += n_in;
            int i6 = gfc.channels_out;
            gfc.mf_size += n_out;
            if (gfc.mf_size > 3984) {
                throw new AssertionError();
            }
            if (gfc.mf_samples_to_encode < 1) {
                gfc.mf_samples_to_encode = 1728;
            }
            gfc.mf_samples_to_encode += n_out;
            if (gfc.mf_size >= mf_needed) {
                int buf_size2 = mp3buf_size - mp3size2;
                if (mp3buf_size != 0) {
                    buf_size = buf_size2;
                } else {
                    buf_size = 0;
                }
                c = 1;
                int ret = lame_encode_frame(mfbuf[0], mfbuf[1], mp3buf, mp3bufPos3, buf_size);
                if (ret < 0) {
                    return ret;
                }
                mp3bufPos3 += ret;
                mp3size2 += ret;
                gfc.mf_size -= this.gfp.getFrameSize();
                gfc.mf_samples_to_encode -= this.gfp.getFrameSize();
                for (int ch = 0; ch < gfc.channels_out; ch++) {
                    for (int i7 = 0; i7 < gfc.mf_size; i7++) {
                        mfbuf[ch][i7] = mfbuf[ch][this.gfp.getFrameSize() + i7];
                    }
                }
            } else {
                c = 1;
            }
            c2 = c;
            in_buffer = in_buffer2;
            i = 2;
        }
        if (nsamples2 != 0) {
            throw new AssertionError();
        }
        return mp3size2;
    }

    private int lame_encode_buffer(short[] buffer_l, short[] buffer_r, int nsamples, byte[] mp3buf, int mp3bufPos, int mp3buf_size) {
        LameInternalFlags gfc = this.gfp.internal_flags;
        float[][] in_buffer = new float[2][];
        if (gfc.Class_ID != LAME_ID) {
            return -3;
        }
        if (nsamples == 0) {
            return 0;
        }
        update_inbuffer_size(gfc, nsamples);
        in_buffer[0] = gfc.in_buffer_0;
        in_buffer[1] = gfc.in_buffer_1;
        for (int i = 0; i < nsamples; i++) {
            in_buffer[0][i] = buffer_l[i];
            if (gfc.channels_in > 1) {
                in_buffer[1][i] = buffer_r[i];
            }
        }
        return lame_encode_buffer_sample(in_buffer[0], in_buffer[1], nsamples, mp3buf, mp3bufPos, mp3buf_size);
    }

    public int encodeBuffer(float[] buffer_l, float[] buffer_r, int nsamples, byte[] mp3buf) {
        LameInternalFlags gfc = this.gfp.internal_flags;
        float[][] in_buffer = new float[2][];
        if (gfc.Class_ID != LAME_ID) {
            return -3;
        }
        if (nsamples == 0) {
            return 0;
        }
        update_inbuffer_size(gfc, nsamples);
        in_buffer[0] = gfc.in_buffer_0;
        in_buffer[1] = gfc.in_buffer_1;
        for (int i = 0; i < nsamples; i++) {
            in_buffer[0][i] = buffer_l[i] * 1.5258789E-5f;
            if (gfc.channels_in > 1) {
                in_buffer[1][i] = buffer_r[i] * 1.5258789E-5f;
            }
        }
        return lame_encode_buffer_sample(in_buffer[0], in_buffer[1], nsamples, mp3buf, 0, mp3buf.length);
    }

    public final int lame_encode_flush_nogap(byte[] mp3buffer, int mp3buffer_size) {
        LameInternalFlags gfc = this.gfp.internal_flags;
        this.bs.flush_bitstream(this.gfp);
        return this.bs.copy_buffer(gfc, mp3buffer, 0, mp3buffer_size, 1);
    }

    public final void lame_init_bitstream() {
        LameInternalFlags gfc = this.gfp.internal_flags;
        this.gfp.frameNum = 0;
        if (this.gfp.isWriteId3tagAutomatic()) {
            this.id3.id3tag_write_v2(this.gfp);
        }
        gfc.bitrate_stereoMode_Hist = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 16, 5);
        gfc.bitrate_blockType_Hist = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 16, 6);
        gfc.PeakSample = 0.0f;
        if (this.gfp.bWriteVbrTag) {
            this.vbr.InitVbrTag(this.gfp);
        }
    }

    public final int encodeFlush(byte[] mp3buffer) {
        int end_padding;
        int mp3buffer_size_remaining;
        int mp3buffer_size_remaining2;
        int bunch;
        int mp3buffer_size_remaining3;
        LameInternalFlags gfc = this.gfp.internal_flags;
        int frame_num = 1;
        short[][] sArr = (short[][]) Array.newInstance((Class<?>) Short.TYPE, 2, Encoder.POSTDELAY);
        int samples_to_encode = gfc.mf_samples_to_encode - Encoder.POSTDELAY;
        int mf_needed = calcNeeded();
        if (gfc.mf_samples_to_encode < 1) {
            return 0;
        }
        int samples_to_encode2 = this.gfp.getInSampleRate() != this.gfp.getOutSampleRate() ? (int) (((double) samples_to_encode) + ((((double) this.gfp.getOutSampleRate()) * 16.0d) / ((double) this.gfp.getInSampleRate()))) : samples_to_encode;
        int end_padding2 = this.gfp.getFrameSize() - (samples_to_encode2 % this.gfp.getFrameSize());
        if (end_padding2 >= 576) {
            end_padding = end_padding2;
        } else {
            end_padding = end_padding2 + this.gfp.getFrameSize();
        }
        this.gfp.encoder_padding = end_padding;
        int frames_left = (samples_to_encode2 + end_padding) / this.gfp.getFrameSize();
        int imp3 = 0;
        int frames_left2 = frames_left;
        int mp3count = 0;
        int mp3bufferPos = 0;
        while (frames_left2 > 0 && imp3 >= 0) {
            int bunch2 = mf_needed - gfc.mf_size;
            int frame_num2 = this.gfp.frameNum;
            int bunch3 = (bunch2 * this.gfp.getInSampleRate()) / this.gfp.getOutSampleRate();
            if (bunch3 > 1152) {
                bunch3 = Encoder.POSTDELAY;
            }
            if (bunch3 >= frame_num) {
                bunch = bunch3;
            } else {
                bunch = 1;
            }
            int bunch4 = mp3buffer.length;
            int mp3buffer_size_remaining4 = bunch4 - mp3count;
            if (mp3buffer.length != 0) {
                mp3buffer_size_remaining3 = mp3buffer_size_remaining4;
            } else {
                mp3buffer_size_remaining3 = 0;
            }
            int frame_num3 = mp3buffer_size_remaining3;
            imp3 = lame_encode_buffer(sArr[0], sArr[frame_num], bunch, mp3buffer, mp3bufferPos, frame_num3);
            mp3bufferPos += imp3;
            mp3count += imp3;
            frames_left2 -= frame_num2 != this.gfp.frameNum ? 1 : 0;
            frame_num = 1;
        }
        gfc.mf_samples_to_encode = 0;
        if (imp3 < 0) {
            return imp3;
        }
        int mp3buffer_size_remaining5 = mp3buffer.length - mp3count;
        if (mp3buffer.length != 0) {
            mp3buffer_size_remaining = mp3buffer_size_remaining5;
        } else {
            mp3buffer_size_remaining = 0;
        }
        this.bs.flush_bitstream(this.gfp);
        int imp4 = this.bs.copy_buffer(gfc, mp3buffer, mp3bufferPos, mp3buffer_size_remaining, 1);
        if (imp4 < 0) {
            return imp4;
        }
        int mp3bufferPos2 = mp3bufferPos + imp4;
        int mp3count2 = mp3count + imp4;
        int mp3buffer_size_remaining6 = mp3buffer.length - mp3count2;
        if (mp3buffer.length != 0) {
            mp3buffer_size_remaining2 = mp3buffer_size_remaining6;
        } else {
            mp3buffer_size_remaining2 = 0;
        }
        if (this.gfp.isWriteId3tagAutomatic()) {
            this.id3.id3tag_write_v1(this.gfp);
            int imp5 = this.bs.copy_buffer(gfc, mp3buffer, mp3bufferPos2, mp3buffer_size_remaining2, 0);
            if (imp5 < 0) {
                return imp5;
            }
            return mp3count2 + imp5;
        }
        return mp3count2;
    }

    public final int close() {
        int ret = 0;
        if (this.gfp != null && this.gfp.class_id == LAME_ID) {
            LameInternalFlags gfc = this.gfp.internal_flags;
            this.gfp.class_id = 0L;
            if (gfc == null || gfc.Class_ID != LAME_ID) {
                ret = -3;
            }
            gfc.Class_ID = 0L;
            this.gfp.internal_flags = null;
            this.gfp.lame_allocated_gfp = 0;
        }
        return ret;
    }

    private void lame_init_old() {
        this.gfp.class_id = LAME_ID;
        LameGlobalFlags lameGlobalFlags = this.gfp;
        LameInternalFlags gfc = new LameInternalFlags();
        lameGlobalFlags.internal_flags = gfc;
        this.gfp.setMode(MPEGMode.NOT_SET);
        this.gfp.original = 1;
        this.gfp.setInSampleRate(44100);
        this.gfp.setInNumChannels(2);
        this.gfp.num_samples = -1;
        this.gfp.bWriteVbrTag = true;
        this.gfp.setQuality(-1);
        this.gfp.short_blocks = null;
        gfc.subblock_gain = -1;
        this.gfp.lowpassfreq = 0;
        this.gfp.highpassfreq = 0;
        this.gfp.lowpasswidth = -1;
        this.gfp.highpasswidth = -1;
        this.gfp.setVBR(VbrMode.vbr_off);
        this.gfp.setVBRQuality(4);
        this.gfp.ATHcurve = -1.0f;
        this.gfp.VBR_mean_bitrate_kbps = Synth.WAH_PROGRAM;
        this.gfp.VBR_min_bitrate_kbps = 0;
        this.gfp.VBR_max_bitrate_kbps = 0;
        this.gfp.VBR_hard_min = 0;
        gfc.VBR_min_bitrate = 1;
        gfc.VBR_max_bitrate = 13;
        this.gfp.quant_comp = -1;
        this.gfp.quant_comp_short = -1;
        this.gfp.msfix = -1.0f;
        gfc.resample_ratio = 1.0d;
        gfc.OldValue[0] = 180;
        gfc.OldValue[1] = 180;
        gfc.CurrentStep[0] = 4;
        gfc.CurrentStep[1] = 4;
        gfc.masking_lower = 1.0f;
        gfc.nsPsy.attackthre = -1.0f;
        gfc.nsPsy.attackthre_s = -1.0f;
        this.gfp.scale = -1.0f;
        this.gfp.athaa_type = -1;
        this.gfp.ATHtype = -1;
        this.gfp.athaa_loudapprox = -1;
        this.gfp.athaa_sensitivity = 0.0f;
        this.gfp.useTemporal = null;
        this.gfp.interChRatio = -1.0f;
        gfc.mf_samples_to_encode = 1728;
        this.gfp.encoder_padding = 0;
        gfc.mf_size = Encoder.DECDELAY;
        this.gfp.setFindReplayGain($assertionsDisabled);
        this.gfp.decode_on_the_fly = $assertionsDisabled;
        gfc.decode_on_the_fly = $assertionsDisabled;
        gfc.findReplayGain = $assertionsDisabled;
        gfc.findPeakSample = $assertionsDisabled;
        gfc.RadioGain = 0;
        gfc.AudiophileGain = 0;
        gfc.noclipGainChange = 0;
        gfc.noclipScale = -1.0f;
        this.gfp.preset = 0;
        this.gfp.setWriteId3tagAutomatic(true);
    }

    private final void lame_init() {
        lame_init_old();
        this.gfp.lame_allocated_gfp = 1;
    }

    public final void lame_bitrate_kbps(int[] bitrate_kbps) {
        if (bitrate_kbps == null || this.gfp == null) {
            return;
        }
        LameInternalFlags gfc = this.gfp.internal_flags;
        if (gfc == null) {
            return;
        }
        if (this.gfp.free_format) {
            for (int i = 0; i < 14; i++) {
                bitrate_kbps[i] = -1;
            }
            bitrate_kbps[0] = this.gfp.getBitRate();
            return;
        }
        for (int i2 = 0; i2 < 14; i2++) {
            bitrate_kbps[i2] = Tables.bitrate_table[this.gfp.getMpegVersion()][i2 + 1];
        }
    }

    public final void lame_bitrate_hist(int[] bitrate_count) {
        LameInternalFlags gfc;
        if (bitrate_count == null || this.gfp == null || (gfc = this.gfp.internal_flags) == null) {
            return;
        }
        if (this.gfp.free_format) {
            for (int i = 0; i < 14; i++) {
                bitrate_count[i] = 0;
            }
            bitrate_count[0] = gfc.bitrate_stereoMode_Hist[0][4];
            return;
        }
        for (int i2 = 0; i2 < 14; i2++) {
            bitrate_count[i2] = gfc.bitrate_stereoMode_Hist[i2 + 1][4];
        }
    }

    public final void lame_stereo_mode_hist(int[] stmode_count) {
        LameInternalFlags gfc;
        if (stmode_count == null || this.gfp == null || (gfc = this.gfp.internal_flags) == null) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            stmode_count[i] = gfc.bitrate_stereoMode_Hist[15][i];
        }
    }

    public final void lame_bitrate_stereo_mode_hist(int[][] bitrate_stmode_count) {
        LameInternalFlags gfc;
        if (bitrate_stmode_count == null || this.gfp == null || (gfc = this.gfp.internal_flags) == null) {
            return;
        }
        if (this.gfp.free_format) {
            for (int j = 0; j < 14; j++) {
                for (int i = 0; i < 4; i++) {
                    bitrate_stmode_count[j][i] = 0;
                }
            }
            for (int i2 = 0; i2 < 4; i2++) {
                bitrate_stmode_count[0][i2] = gfc.bitrate_stereoMode_Hist[0][i2];
            }
            return;
        }
        for (int j2 = 0; j2 < 14; j2++) {
            for (int i3 = 0; i3 < 4; i3++) {
                bitrate_stmode_count[j2][i3] = gfc.bitrate_stereoMode_Hist[j2 + 1][i3];
            }
        }
    }

    public final void lame_block_type_hist(int[] btype_count) {
        LameInternalFlags gfc;
        if (btype_count == null || this.gfp == null || (gfc = this.gfp.internal_flags) == null) {
            return;
        }
        for (int i = 0; i < 6; i++) {
            btype_count[i] = gfc.bitrate_blockType_Hist[15][i];
        }
    }

    public final void lame_bitrate_block_type_hist(int[][] bitrate_btype_count) {
        LameInternalFlags gfc;
        if (bitrate_btype_count == null || this.gfp == null || (gfc = this.gfp.internal_flags) == null) {
            return;
        }
        if (this.gfp.free_format) {
            for (int j = 0; j < 14; j++) {
                for (int i = 0; i < 6; i++) {
                    bitrate_btype_count[j][i] = 0;
                }
            }
            for (int i2 = 0; i2 < 6; i2++) {
                bitrate_btype_count[0][i2] = gfc.bitrate_blockType_Hist[0][i2];
            }
            return;
        }
        for (int j2 = 0; j2 < 14; j2++) {
            for (int i3 = 0; i3 < 6; i3++) {
                bitrate_btype_count[j2][i3] = gfc.bitrate_blockType_Hist[j2 + 1][i3];
            }
        }
    }

    protected static class LowPassHighPass {
        double lowerlimit;

        protected LowPassHighPass() {
        }
    }

    private static class BandPass {
        public int lowpass;

        public BandPass(int bitrate, int lPass) {
            this.lowpass = lPass;
        }
    }

    protected static class NumUsed {
        int num_used;

        protected NumUsed() {
        }
    }

    protected static class InOut {
        int n_in;
        int n_out;

        protected InOut() {
        }
    }
}
