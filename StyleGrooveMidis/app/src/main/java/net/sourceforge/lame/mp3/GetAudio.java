package net.sourceforge.lame.mp3;

import java.io.DataOutput;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Array;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.Arrays;
import net.duceng.midi.MetaTimeSignature;
import net.duceng.xmidi.util.RecorderService;
import net.sourceforge.lame.mpg.MPGLib;

/* JADX INFO: loaded from: classes8.dex */
public class GetAudio {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final int IFF_ID_2CBE = 1953984371;
    private static final int IFF_ID_2CLE = 1936684916;
    private static final int IFF_ID_AIFC = 1095321155;
    private static final int IFF_ID_AIFF = 1095321158;
    private static final int IFF_ID_COMM = 1129270605;
    private static final int IFF_ID_FORM = 1179603533;
    private static final int IFF_ID_NONE = 1313820229;
    private static final int IFF_ID_SSND = 1397968452;
    private static final short WAVE_FORMAT_EXTENSIBLE = -2;
    private static final short WAVE_FORMAT_PCM = 1;
    private static final int WAV_ID_DATA = 1684108385;
    private static final int WAV_ID_FMT = 1718449184;
    private static final int WAV_ID_RIFF = 1380533830;
    private static final int WAV_ID_WAVE = 1463899717;
    private static final String type_name = "MP3 file";
    private boolean count_samples_carefully;
    private MPGLib.mpstr_tag hip;
    MPGLib mpg;
    private RandomAccessFile musicin;
    private int num_samples_read;
    Parse parse;
    private boolean pcm_is_unsigned_8bit;
    private int pcmbitwidth;
    private boolean pcmswapbytes;
    private static final Charset ISO_8859_1 = Charset.forName("ISO-8859-1");
    private static final char[] abl2 = {0, 7, 7, 7, 0, 7, 0, 0, 0, 0, 0, '\b', '\b', '\b', '\b', '\b'};

    public enum SoundFileFormat {
        sf_unknown,
        sf_raw,
        sf_wave,
        sf_aiff,
        sf_mp1,
        sf_mp2,
        sf_mp3,
        sf_mp123,
        sf_ogg
    }

    public void setModules(Parse parse2, MPGLib mpg2) {
        this.parse = parse2;
        this.mpg = mpg2;
    }

    public final void initInFile(LameGlobalFlags gfp, String inPath, FrameSkip enc) {
        this.count_samples_carefully = $assertionsDisabled;
        this.num_samples_read = 0;
        this.pcmbitwidth = this.parse.in_bitwidth;
        this.pcmswapbytes = this.parse.swapbytes;
        this.pcm_is_unsigned_8bit = !this.parse.in_signed;
        this.musicin = OpenSndFile(gfp, inPath, enc);
    }

    public final void close_infile() {
        if (this.musicin != null) {
            try {
                this.musicin.close();
            } catch (IOException e) {
                throw new RuntimeException("Could not close sound file", e);
            }
        }
    }

    public final int get_audio(LameGlobalFlags gfp, float[][] buffer) {
        return get_audio_common(gfp, buffer, null);
    }

    public final int get_audio16(LameGlobalFlags gfp, float[][] buffer) {
        return get_audio_common(gfp, null, buffer);
    }

    private int get_audio_common(LameGlobalFlags gfp, float[][] buffer, float[][] buffer16) {
        int samples_read;
        int remaining;
        int num_channels = gfp.getInNumChannels();
        int[] insamp = new int[2304];
        char c = 0;
        float[][] buf_tmp16 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, Encoder.POSTDELAY);
        int samples_to_read = gfp.getFrameSize();
        if (samples_to_read > 1152) {
            throw new AssertionError();
        }
        int tmp_num_samples = gfp.num_samples;
        if (this.count_samples_carefully && (remaining = tmp_num_samples - Math.min(tmp_num_samples, this.num_samples_read)) < samples_to_read && tmp_num_samples != 0) {
            samples_to_read = remaining;
        }
        if (!is_mpeg_file_format(this.parse.getInputFormat())) {
            int samples_read2 = read_samples_pcm(this.musicin, insamp, num_channels * samples_to_read);
            if (samples_read2 < 0) {
                return samples_read2;
            }
            int p = samples_read2;
            samples_read = samples_read2 / num_channels;
            if (buffer != null) {
                if (num_channels == 2) {
                    int i = samples_read;
                    while (true) {
                        i--;
                        if (i < 0) {
                            break;
                        }
                        int p2 = p - 1;
                        buffer[1][i] = insamp[p2];
                        p = p2 - 1;
                        buffer[c][i] = insamp[p];
                        c = 0;
                    }
                } else if (num_channels == 1) {
                    char c2 = 0;
                    Arrays.fill(buffer[1], 0, samples_read, 0.0f);
                    int i2 = samples_read;
                    while (true) {
                        i2--;
                        if (i2 < 0) {
                            break;
                        }
                        p--;
                        buffer[c2][i2] = insamp[p];
                        c2 = 0;
                    }
                } else {
                    throw new AssertionError();
                }
            } else if (num_channels == 2) {
                int i3 = samples_read;
                while (true) {
                    i3--;
                    if (i3 < 0) {
                        break;
                    }
                    int p3 = p - 1;
                    buffer16[1][i3] = (insamp[p3] >> 16) & 65535;
                    p = p3 - 1;
                    buffer16[0][i3] = (insamp[p] >> 16) & 65535;
                }
            } else if (num_channels == 1) {
                char c3 = 0;
                Arrays.fill(buffer16[1], 0, samples_read, 0.0f);
                int i4 = samples_read;
                while (true) {
                    i4--;
                    if (i4 < 0) {
                        break;
                    }
                    p--;
                    buffer16[c3][i4] = (insamp[p] >> 16) & 65535;
                    c3 = 0;
                }
            } else {
                throw new AssertionError();
            }
        } else {
            samples_read = buffer != null ? read_samples_mp3(gfp, this.musicin, buf_tmp16) : read_samples_mp3(gfp, this.musicin, buffer16);
            if (samples_read < 0) {
                return samples_read;
            }
        }
        if (is_mpeg_file_format(this.parse.getInputFormat()) && buffer != null) {
            int i5 = samples_read;
            while (true) {
                i5--;
                if (i5 < 0) {
                    break;
                }
                int value = (int) buf_tmp16[0][i5];
                buffer[0][i5] = value << 16;
            }
            if (num_channels == 2) {
                int i6 = samples_read;
                while (true) {
                    i6--;
                    if (i6 < 0) {
                        break;
                    }
                    int value2 = (int) buf_tmp16[1][i6];
                    buffer[1][i6] = value2 << 16;
                }
            } else if (num_channels == 1) {
                Arrays.fill(buffer[1], 0, samples_read, 0.0f);
            } else {
                throw new AssertionError();
            }
        }
        if (tmp_num_samples != Integer.MAX_VALUE) {
            this.num_samples_read += samples_read;
        }
        return samples_read;
    }

    int read_samples_mp3(LameGlobalFlags gfp, RandomAccessFile musicin, float[][] mpg123pcm) {
        int out = lame_decode_fromfile(musicin, mpg123pcm[0], mpg123pcm[1], this.parse.getMp3InputData());
        if (out < 0) {
            Arrays.fill(mpg123pcm[0], 0.0f);
            Arrays.fill(mpg123pcm[1], 0.0f);
            return 0;
        }
        if (gfp.getInNumChannels() != this.parse.getMp3InputData().stereo) {
            if (this.parse.silent < 10) {
                System.err.printf("Error: number of channels has changed in %s - not supported\n", type_name);
            }
            out = -1;
        }
        if (gfp.getInSampleRate() != this.parse.getMp3InputData().samplerate) {
            if (this.parse.silent < 10) {
                System.err.printf("Error: sample frequency has changed in %s - not supported\n", type_name);
            }
            return -1;
        }
        return out;
    }

    public final int WriteWaveHeader(DataOutput fp, int pcmbytes, int freq, int channels, int bits) {
        try {
            int bytes = (bits + 7) / 8;
            fp.writeBytes("RIFF");
            write32BitsLowHigh(fp, (pcmbytes + 44) - 8);
            fp.writeBytes("WAVEfmt ");
            write32BitsLowHigh(fp, 16);
            write16BitsLowHigh(fp, 1);
            write16BitsLowHigh(fp, channels);
            write32BitsLowHigh(fp, freq);
            write32BitsLowHigh(fp, freq * channels * bytes);
            write16BitsLowHigh(fp, channels * bytes);
            write16BitsLowHigh(fp, bits);
            fp.writeBytes(RecorderService.EXTRA_DATA);
            write32BitsLowHigh(fp, pcmbytes);
            return 0;
        } catch (IOException e) {
            return -1;
        }
    }

    private int unpack_read_samples(int samples_to_read, int bytes_per_sample, boolean swap_order, int[] sample_buffer, RandomAccessFile pcm_in) throws IOException {
        byte[] bytes = new byte[bytes_per_sample * samples_to_read];
        pcm_in.readFully(bytes);
        int op = samples_to_read;
        if (!swap_order) {
            if (bytes_per_sample == 1) {
                int i = samples_to_read * bytes_per_sample;
                while (true) {
                    int i2 = i - bytes_per_sample;
                    i = i2;
                    if (i2 < 0) {
                        break;
                    }
                    op--;
                    sample_buffer[op] = (bytes[i] & 255) << 24;
                }
            }
            if (bytes_per_sample == 2) {
                int i3 = samples_to_read * bytes_per_sample;
                while (true) {
                    int i4 = i3 - bytes_per_sample;
                    i3 = i4;
                    if (i4 < 0) {
                        break;
                    }
                    op--;
                    sample_buffer[op] = ((bytes[i3] & 255) << 16) | ((bytes[i3 + 1] & 255) << 24);
                }
            }
            if (bytes_per_sample == 3) {
                int i5 = samples_to_read * bytes_per_sample;
                while (true) {
                    int i6 = i5 - bytes_per_sample;
                    i5 = i6;
                    if (i6 < 0) {
                        break;
                    }
                    op--;
                    sample_buffer[op] = ((bytes[i5] & 255) << 8) | ((bytes[i5 + 1] & 255) << 16) | ((bytes[i5 + 2] & 255) << 24);
                }
            }
            if (bytes_per_sample == 4) {
                int i7 = samples_to_read * bytes_per_sample;
                while (true) {
                    int i8 = i7 - bytes_per_sample;
                    i7 = i8;
                    if (i8 < 0) {
                        break;
                    }
                    op--;
                    sample_buffer[op] = (bytes[i7] & 255) | ((bytes[i7 + 1] & 255) << 8) | ((bytes[i7 + 2] & 255) << 16) | ((bytes[i7 + 3] & 255) << 24);
                }
            }
        } else {
            if (bytes_per_sample == 1) {
                int i9 = samples_to_read * bytes_per_sample;
                while (true) {
                    int i10 = i9 - bytes_per_sample;
                    i9 = i10;
                    if (i10 < 0) {
                        break;
                    }
                    op--;
                    sample_buffer[op] = (((bytes[i9] ^ 128) & 255) << 24) | 8323072;
                }
            }
            if (bytes_per_sample == 2) {
                int i11 = samples_to_read * bytes_per_sample;
                while (true) {
                    int i12 = i11 - bytes_per_sample;
                    i11 = i12;
                    if (i12 < 0) {
                        break;
                    }
                    op--;
                    sample_buffer[op] = ((bytes[i11] & 255) << 24) | ((bytes[i11 + 1] & 255) << 16);
                }
            }
            if (bytes_per_sample == 3) {
                int i13 = samples_to_read * bytes_per_sample;
                while (true) {
                    int i14 = i13 - bytes_per_sample;
                    i13 = i14;
                    if (i14 < 0) {
                        break;
                    }
                    op--;
                    sample_buffer[op] = ((bytes[i13] & 255) << 24) | ((bytes[i13 + 1] & 255) << 16) | ((bytes[i13 + 2] & 255) << 8);
                }
            }
            if (bytes_per_sample == 4) {
                int i15 = samples_to_read * bytes_per_sample;
                while (true) {
                    int i16 = i15 - bytes_per_sample;
                    i15 = i16;
                    if (i16 < 0) {
                        break;
                    }
                    op--;
                    sample_buffer[op] = ((bytes[i15] & 255) << 24) | ((bytes[i15 + 1] & 255) << 16) | ((bytes[i15 + 2] & 255) << 8) | (bytes[i15 + 3] & 255);
                }
            }
        }
        return samples_to_read;
    }

    private int read_samples_pcm(RandomAccessFile musicin, int[] sample_buffer, int samples_to_read) {
        try {
            switch (this.pcmbitwidth) {
                case 8:
                    int samples_read = unpack_read_samples(samples_to_read, 1, this.pcm_is_unsigned_8bit, sample_buffer, musicin);
                    return samples_read;
                case 16:
                case 24:
                case 32:
                    if (!this.parse.in_signed) {
                        throw new RuntimeException("Unsigned input only supported with bitwidth 8");
                    }
                    boolean z = true;
                    boolean swap_byte_order = this.parse.in_endian != ByteOrder.LITTLE_ENDIAN;
                    if (this.pcmswapbytes) {
                        if (swap_byte_order) {
                            z = false;
                        }
                        swap_byte_order = z;
                    }
                    int samples_read2 = unpack_read_samples(samples_to_read, this.pcmbitwidth / 8, swap_byte_order, sample_buffer, musicin);
                    return samples_read2;
                default:
                    throw new RuntimeException("Only 8, 16, 24 and 32 bit input files supported");
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading input file", e);
        }
    }

    private int parse_wave_header(LameGlobalFlags gfp, RandomAccessFile sf) {
        int format_tag = 0;
        int channels = 0;
        int bits_per_sample = 0;
        int samples_per_sec = 0;
        boolean is_wav = $assertionsDisabled;
        int data_length = 0;
        Read32BitsHighLow(sf);
        if (Read32BitsHighLow(sf) != WAV_ID_WAVE) {
            return -1;
        }
        for (int loop_sanity = 0; loop_sanity < 20; loop_sanity++) {
            int type = Read32BitsHighLow(sf);
            if (type == WAV_ID_FMT) {
                int subSize = Read32BitsLowHigh(sf);
                if (subSize < 16) {
                    return -1;
                }
                format_tag = Read16BitsLowHigh(sf);
                channels = Read16BitsLowHigh(sf);
                samples_per_sec = Read32BitsLowHigh(sf);
                Read32BitsLowHigh(sf);
                Read16BitsLowHigh(sf);
                bits_per_sample = Read16BitsLowHigh(sf);
                int subSize2 = (((((subSize - 2) - 2) - 4) - 4) - 2) - 2;
                if (subSize2 > 9 && format_tag == -2) {
                    Read16BitsLowHigh(sf);
                    Read16BitsLowHigh(sf);
                    Read32BitsLowHigh(sf);
                    format_tag = Read16BitsLowHigh(sf);
                    subSize2 -= 10;
                }
                if (subSize2 > 0) {
                    try {
                        sf.skipBytes(subSize2);
                    } catch (IOException e) {
                        return -1;
                    }
                } else {
                    continue;
                }
            } else {
                if (type == WAV_ID_DATA) {
                    int subSize3 = Read32BitsLowHigh(sf);
                    data_length = subSize3;
                    is_wav = true;
                    break;
                }
                int subSize4 = Read32BitsLowHigh(sf);
                try {
                    sf.skipBytes(subSize4);
                } catch (IOException e2) {
                    return -1;
                }
            }
        }
        if (!is_wav) {
            return -1;
        }
        if (format_tag != 1) {
            if (this.parse.silent < 10) {
                System.err.printf("Unsupported data format: 0x%04X\n", Integer.valueOf(format_tag));
            }
            return 0;
        }
        gfp.setInNumChannels(channels);
        if (-1 == gfp.getInNumChannels()) {
            if (this.parse.silent < 10) {
                System.err.printf("Unsupported number of channels: %d\n", Integer.valueOf(channels));
            }
            return 0;
        }
        gfp.setInSampleRate(samples_per_sec);
        this.pcmbitwidth = bits_per_sample;
        this.pcm_is_unsigned_8bit = true;
        gfp.num_samples = data_length / (((bits_per_sample + 7) / 8) * channels);
        return 1;
    }

    private int aiff_check2(IFF_AIFF pcm_aiff_data) {
        if (pcm_aiff_data.sampleType != IFF_ID_SSND) {
            if (this.parse.silent < 10) {
                System.err.printf("ERROR: input sound data is not PCM\n", new Object[0]);
            }
            return 1;
        }
        switch (pcm_aiff_data.sampleSize) {
            case 8:
            case 16:
            case 24:
            case 32:
                if (pcm_aiff_data.numChannels != 1 && pcm_aiff_data.numChannels != 2) {
                    if (this.parse.silent < 10) {
                        System.err.printf("ERROR: input sound data is not mono or stereo\n", new Object[0]);
                    }
                    return 1;
                }
                if (pcm_aiff_data.blkAlgn.blockSize == 0) {
                    return 0;
                }
                if (this.parse.silent < 10) {
                    System.err.printf("ERROR: block size of input sound data is not 0 bytes\n", new Object[0]);
                }
                return 1;
            default:
                if (this.parse.silent < 10) {
                    System.err.printf("ERROR: input sound data is not 8, 16, 24 or 32 bits\n", new Object[0]);
                }
                return 1;
        }
    }

    private long make_even_number_of_bytes_in_length(int x) {
        if ((x & 1) != 0) {
            return x + 1;
        }
        return x;
    }

    private int parse_aiff_header(LameGlobalFlags gfp, RandomAccessFile sf) throws IOException {
        long ckSize;
        int subSize = 0;
        int dataType = IFF_ID_NONE;
        IFF_AIFF aiff_info = new IFF_AIFF();
        int seen_comm_chunk = 0;
        int seen_ssnd_chunk = 0;
        long pcm_data_pos = -1;
        int chunkSize = Read32BitsHighLow(sf);
        int typeID = Read32BitsHighLow(sf);
        int i = IFF_ID_AIFC;
        if (typeID != IFF_ID_AIFF && typeID != IFF_ID_AIFC) {
            return -1;
        }
        while (chunkSize > 0) {
            int type = Read32BitsHighLow(sf);
            int chunkSize2 = chunkSize - 4;
            if (type == IFF_ID_COMM) {
                seen_comm_chunk = seen_ssnd_chunk + 1;
                int subSize2 = Read32BitsHighLow(sf);
                long ckSize2 = make_even_number_of_bytes_in_length(subSize2);
                chunkSize = (int) (((long) chunkSize2) - ckSize2);
                aiff_info.numChannels = (short) Read16BitsHighLow(sf);
                aiff_info.numSampleFrames = Read32BitsHighLow(sf);
                aiff_info.sampleSize = (short) Read16BitsHighLow(sf);
                long ckSize3 = ((ckSize2 - 2) - 4) - 2;
                try {
                    aiff_info.sampleRate = readIeeeExtendedHighLow(sf);
                    long ckSize4 = ckSize3 - 10;
                    if (typeID != i) {
                        ckSize = ckSize4;
                    } else {
                        dataType = Read32BitsHighLow(sf);
                        ckSize = ckSize4 - 4;
                    }
                    try {
                        sf.skipBytes((int) ckSize);
                        typeID = typeID;
                        subSize = subSize2;
                    } catch (IOException e) {
                        return -1;
                    }
                } catch (IOException e2) {
                    return -1;
                }
            } else if (type == IFF_ID_SSND) {
                seen_ssnd_chunk = 1;
                int subSize3 = Read32BitsHighLow(sf);
                long ckSize5 = make_even_number_of_bytes_in_length(subSize3);
                int chunkSize3 = (int) (((long) chunkSize2) - ckSize5);
                aiff_info.blkAlgn.offset = Read32BitsHighLow(sf);
                aiff_info.blkAlgn.blockSize = Read32BitsHighLow(sf);
                long ckSize6 = (ckSize5 - 4) - 4;
                aiff_info.sampleType = IFF_ID_SSND;
                if (seen_comm_chunk > 0) {
                    try {
                        sf.skipBytes(aiff_info.blkAlgn.offset);
                        break;
                    } catch (IOException e3) {
                        return -1;
                    }
                }
                try {
                    pcm_data_pos = sf.getFilePointer();
                    if (pcm_data_pos >= 0) {
                        pcm_data_pos += (long) aiff_info.blkAlgn.offset;
                    }
                    try {
                        sf.skipBytes((int) ckSize6);
                        subSize = subSize3;
                        chunkSize = chunkSize3;
                    } catch (IOException e4) {
                        return -1;
                    }
                } catch (IOException e5) {
                    return -1;
                }
            } else {
                typeID = typeID;
                int subSize4 = Read32BitsHighLow(sf);
                long ckSize7 = make_even_number_of_bytes_in_length(subSize4);
                chunkSize = (int) (((long) chunkSize2) - ckSize7);
                try {
                    sf.skipBytes((int) ckSize7);
                    subSize = subSize4;
                } catch (IOException e6) {
                    return -1;
                }
            }
            typeID = typeID;
            i = IFF_ID_AIFC;
        }
        if (dataType == IFF_ID_2CLE) {
            this.pcmswapbytes = this.parse.swapbytes;
        } else if (dataType == IFF_ID_2CBE || dataType == IFF_ID_NONE) {
            this.pcmswapbytes = !this.parse.swapbytes;
        } else {
            return -1;
        }
        if (seen_comm_chunk == 0) {
            return -1;
        }
        if (seen_ssnd_chunk > 0 || aiff_info.numSampleFrames == 0) {
            if (aiff_check2(aiff_info) != 0) {
                return 0;
            }
            gfp.setInNumChannels(aiff_info.numChannels);
            if (-1 == gfp.getInNumChannels()) {
                if (this.parse.silent < 10) {
                    System.err.printf("Unsupported number of channels: %u\n", Short.valueOf(aiff_info.numChannels));
                }
                return 0;
            }
            gfp.setInSampleRate((int) aiff_info.sampleRate);
            gfp.num_samples = aiff_info.numSampleFrames;
            this.pcmbitwidth = aiff_info.sampleSize;
            this.pcm_is_unsigned_8bit = $assertionsDisabled;
            if (pcm_data_pos >= 0) {
                try {
                    sf.seek(pcm_data_pos);
                } catch (IOException e7) {
                    if (this.parse.silent < 10) {
                        System.err.printf("Can't rewind stream to audio data position\n", new Object[0]);
                    }
                    return 0;
                }
            }
            return 1;
        }
        return -1;
    }

    private SoundFileFormat parse_file_header(LameGlobalFlags gfp, RandomAccessFile sf) throws IOException {
        int type = Read32BitsHighLow(sf);
        this.count_samples_carefully = $assertionsDisabled;
        this.pcm_is_unsigned_8bit = !this.parse.in_signed;
        if (type == WAV_ID_RIFF) {
            int ret = parse_wave_header(gfp, sf);
            if (ret > 0) {
                this.count_samples_carefully = true;
                return SoundFileFormat.sf_wave;
            }
            if (ret < 0 && this.parse.silent < 10) {
                System.err.println("Warning: corrupt or unsupported WAVE format");
            }
        } else if (type == IFF_ID_FORM) {
            int ret2 = parse_aiff_header(gfp, sf);
            if (ret2 > 0) {
                this.count_samples_carefully = true;
                return SoundFileFormat.sf_aiff;
            }
            if (ret2 < 0 && this.parse.silent < 10) {
                System.err.printf("Warning: corrupt or unsupported AIFF format\n", new Object[0]);
            }
        } else if (this.parse.silent < 10) {
            System.err.println("Warning: unsupported audio format\n");
        }
        return SoundFileFormat.sf_unknown;
    }

    private RandomAccessFile OpenSndFile(LameGlobalFlags gfp, String inPath, FrameSkip enc) {
        gfp.num_samples = -1;
        try {
            this.musicin = new RandomAccessFile(inPath, "r");
            if (is_mpeg_file_format(this.parse.getInputFormat())) {
                if (-1 == lame_decode_initfile(this.musicin, this.parse.getMp3InputData(), enc)) {
                    throw new RuntimeException(String.format("Error reading headers in mp3 input file %s.", inPath));
                }
                gfp.setInNumChannels(this.parse.getMp3InputData().stereo);
                gfp.setInSampleRate(this.parse.getMp3InputData().samplerate);
                gfp.num_samples = this.parse.getMp3InputData().getNumSamples();
            } else {
                if (this.parse.getInputFormat() == SoundFileFormat.sf_ogg) {
                    throw new RuntimeException("sorry, vorbis support in LAME is deprecated.");
                }
                if (this.parse.getInputFormat() == SoundFileFormat.sf_raw) {
                    if (this.parse.silent < 10) {
                        System.out.println("Assuming raw pcm input file");
                        if (this.parse.swapbytes) {
                            System.out.printf(" : Forcing byte-swapping\n", new Object[0]);
                        } else {
                            System.out.printf("\n", new Object[0]);
                        }
                    }
                    this.pcmswapbytes = this.parse.swapbytes;
                } else {
                    try {
                        this.parse.setInputFormat(parse_file_header(gfp, this.musicin));
                    } catch (IOException e) {
                        this.parse.setInputFormat(SoundFileFormat.sf_unknown);
                    }
                }
            }
            if (this.parse.getInputFormat() != SoundFileFormat.sf_unknown) {
                if (gfp.num_samples == -1) {
                    double flen = new File(inPath).length();
                    if (flen >= 0.0d) {
                        if (is_mpeg_file_format(this.parse.getInputFormat())) {
                            if (this.parse.getMp3InputData().bitrate > 0) {
                                double totalseconds = (8.0d * flen) / (((double) this.parse.getMp3InputData().bitrate) * 1000.0d);
                                int tmp_num_samples = (int) (((double) gfp.getInSampleRate()) * totalseconds);
                                gfp.num_samples = tmp_num_samples;
                                this.parse.getMp3InputData().setNumSamples(tmp_num_samples);
                            }
                        } else {
                            gfp.num_samples = (int) (flen / ((double) (gfp.getInNumChannels() * 2)));
                        }
                    }
                }
                return this.musicin;
            }
            throw new RuntimeException("Unknown sound format!");
        } catch (FileNotFoundException e) {
            throw new RuntimeException(String.format("Could not find \"%s\".", inPath), e);
        }
    }

    private boolean check_aid(byte[] header) {
        return new String(header, ISO_8859_1).startsWith("AiD\u0001");
    }

    private boolean is_syncword_mp123(byte[] headerptr) {
        if ((headerptr[0 + 0] & 255) != 255 || (headerptr[0 + 1] & 224) != 224 || (headerptr[0 + 1] & MetaTimeSignature.DEFAULT_METER) == 8) {
            return $assertionsDisabled;
        }
        switch (headerptr[0 + 1] & 6) {
            case 2:
                if (this.parse.getInputFormat() != SoundFileFormat.sf_mp3 && this.parse.getInputFormat() != SoundFileFormat.sf_mp123) {
                    return $assertionsDisabled;
                }
                this.parse.setInputFormat(SoundFileFormat.sf_mp3);
                break;
            case 3:
            case 5:
            default:
                return $assertionsDisabled;
            case 4:
                if (this.parse.getInputFormat() != SoundFileFormat.sf_mp2 && this.parse.getInputFormat() != SoundFileFormat.sf_mp123) {
                    return $assertionsDisabled;
                }
                this.parse.setInputFormat(SoundFileFormat.sf_mp2);
                break;
            case 6:
                if (this.parse.getInputFormat() != SoundFileFormat.sf_mp1 && this.parse.getInputFormat() != SoundFileFormat.sf_mp123) {
                    return $assertionsDisabled;
                }
                this.parse.setInputFormat(SoundFileFormat.sf_mp1);
                break;
        }
        if ((headerptr[0 + 1] & 6) == 0 || (headerptr[0 + 2] & 240) == 240 || (headerptr[0 + 2] & 12) == 12) {
            return $assertionsDisabled;
        }
        if (((headerptr[0 + 1] & MetaTimeSignature.DEFAULT_METER) == 24 && (headerptr[0 + 1] & 6) == 4 && (abl2[(headerptr[0 + 2] & 255) >> 4] & (1 << ((255 & headerptr[0 + 3]) >> 6))) != 0) || (headerptr[0 + 3] & 3) == 2) {
            return $assertionsDisabled;
        }
        return true;
    }

    private int lame_decode_initfile(RandomAccessFile fd, MP3Data mp3data, FrameSkip enc) {
        int i;
        boolean freeformat;
        byte[] buf = new byte[100];
        float[] pcm_l = new float[Encoder.POSTDELAY];
        float[] pcm_r = new float[Encoder.POSTDELAY];
        if (this.hip != null) {
            this.mpg.hip_decode_exit(this.hip);
        }
        this.hip = this.mpg.hip_decode_init();
        int len = 4;
        try {
            fd.readFully(buf, 0, 4);
            if (buf[0] == 73 && buf[1] == 68 && buf[2] == 51) {
                if (this.parse.silent < 10) {
                    System.out.println("ID3v2 found. Be aware that the ID3 tag is currently lost when transcoding.");
                }
                try {
                    fd.readFully(buf, 0, 6);
                    buf[2] = (byte) (buf[2] & 127);
                    buf[3] = (byte) (buf[3] & 127);
                    buf[4] = (byte) (buf[4] & 127);
                    buf[5] = (byte) (buf[5] & 127);
                    try {
                        fd.skipBytes((((((buf[2] << 7) + buf[3]) << 7) + buf[4]) << 7) + buf[5]);
                        len = 4;
                        try {
                            fd.readFully(buf, 0, 4);
                        } catch (IOException e) {
                            e.printStackTrace();
                            return -1;
                        }
                    } catch (IOException e2) {
                        e2.printStackTrace();
                        return -1;
                    }
                } catch (IOException e3) {
                    e3.printStackTrace();
                    return -1;
                }
            }
            if (check_aid(buf)) {
                try {
                    fd.readFully(buf, 0, 2);
                    int aid_header = (buf[0] & 255) + ((buf[1] & 255) * 256);
                    if (this.parse.silent < 10) {
                        System.out.printf("Album ID found.  length=%d \n", Integer.valueOf(aid_header));
                    }
                    try {
                        fd.skipBytes(aid_header - 6);
                        try {
                            fd.readFully(buf, 0, len);
                        } catch (IOException e4) {
                            e4.printStackTrace();
                            return -1;
                        }
                    } catch (IOException e5) {
                        e5.printStackTrace();
                        return -1;
                    }
                } catch (IOException e6) {
                    e6.printStackTrace();
                    return -1;
                }
            }
            while (!is_syncword_mp123(buf)) {
                for (int i2 = 0; i2 < 4 - 1; i2++) {
                    buf[i2] = buf[i2 + 1];
                }
                try {
                    fd.readFully(buf, 4 - 1, 1);
                } catch (IOException e7) {
                    e7.printStackTrace();
                    return -1;
                }
            }
            int i3 = buf[2];
            if ((i3 & 240) != 0) {
                i = 10;
                freeformat = false;
            } else {
                i = 10;
                if (this.parse.silent < 10) {
                    System.out.println("Input file is freeformat.");
                }
                freeformat = true;
            }
            int i4 = i;
            int ret = this.mpg.hip_decode1_headers(this.hip, buf, 4, pcm_l, pcm_r, mp3data, enc);
            if (-1 == ret) {
                return -1;
            }
            while (!mp3data.header_parsed) {
                try {
                    fd.readFully(buf);
                    ret = this.mpg.hip_decode1_headers(this.hip, buf, buf.length, pcm_l, pcm_r, mp3data, enc);
                    if (-1 == ret) {
                        return -1;
                    }
                } catch (IOException e8) {
                    e8.printStackTrace();
                    return -1;
                }
            }
            if (mp3data.bitrate == 0 && !freeformat) {
                if (this.parse.silent < i4) {
                    System.err.println("fail to sync...");
                }
                return lame_decode_initfile(fd, mp3data, enc);
            }
            if (mp3data.getTotalFrames() <= 0) {
                mp3data.setNumSamples(-1);
                return 0;
            }
            return 0;
        } catch (IOException e9) {
            e9.printStackTrace();
            return -1;
        }
    }

    private int lame_decode_fromfile(RandomAccessFile fd, float[] pcm_l, float[] pcm_r, MP3Data mp3data) {
        int ret;
        byte[] buf = new byte[Encoder.BLKSIZE];
        int ret2 = this.mpg.hip_decode1_headers(this.hip, buf, 0, pcm_l, pcm_r, mp3data, new FrameSkip());
        if (ret2 != 0) {
            return ret2;
        }
        do {
            try {
                int len = fd.read(buf, 0, Encoder.BLKSIZE);
                if (len <= 0) {
                    int ret3 = this.mpg.hip_decode1_headers(this.hip, buf, 0, pcm_l, pcm_r, mp3data, new FrameSkip());
                    if (ret3 <= 0) {
                        this.mpg.hip_decode_exit(this.hip);
                        this.hip = null;
                        return -1;
                    }
                    return ret3;
                }
                ret = this.mpg.hip_decode1_headers(this.hip, buf, len, pcm_l, pcm_r, mp3data, new FrameSkip());
                if (ret == -1) {
                    this.mpg.hip_decode_exit(this.hip);
                    this.hip = null;
                    return -1;
                }
            } catch (IOException e) {
                e.printStackTrace();
                return -1;
            }
        } while (ret <= 0);
        return ret;
    }

    private boolean is_mpeg_file_format(SoundFileFormat input_file_format) {
        switch (input_file_format.ordinal()) {
            case 4:
            case 5:
            case 6:
            case 7:
                return true;
            default:
                return $assertionsDisabled;
        }
    }

    private int Read32BitsLowHigh(RandomAccessFile fp) {
        int first = Read16BitsLowHigh(fp) & 65535;
        int second = 65535 & Read16BitsLowHigh(fp);
        int result = (second << 16) + first;
        return result;
    }

    private int Read16BitsLowHigh(RandomAccessFile fp) {
        try {
            int first = fp.read() & 255;
            int second = fp.read() & 255;
            int result = (second << 8) + first;
            return result;
        } catch (IOException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private int Read16BitsHighLow(RandomAccessFile fp) {
        try {
            int high = fp.readUnsignedByte();
            int low = fp.readUnsignedByte();
            return (high << 8) | low;
        } catch (IOException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private int Read32BitsHighLow(RandomAccessFile fp) {
        int first = Read16BitsHighLow(fp) & 65535;
        int second = 65535 & Read16BitsHighLow(fp);
        int result = (first << 16) + second;
        return result;
    }

    private double unsignedToFloat(double u) {
        return ((long) ((u - 2.147483647E9d) - 1.0d)) + 2.147483648E9d;
    }

    private double ldexp(double x, double exp) {
        return Math.pow(2.0d, exp) * x;
    }

    private double convertFromIeeeExtended(byte[] bytes) {
        double f;
        long expon = ((bytes[0] & 127) << 8) | (bytes[1] & 255);
        long hiMant = (((long) (bytes[2] & 255)) << 24) | (((long) (bytes[3] & 255)) << 16) | (((long) (bytes[4] & 255)) << 8) | ((long) (bytes[5] & 255));
        long loMant = (((long) (bytes[8] & 255)) << 8) | (((long) (bytes[6] & 255)) << 24) | (((long) (bytes[7] & 255)) << 16) | ((long) (bytes[9] & 255));
        if (expon == 0 && hiMant == 0 && loMant == 0) {
            f = 0.0d;
        } else if (expon == 32767) {
            f = Double.POSITIVE_INFINITY;
        } else {
            long expon2 = (expon - 16383) - 31;
            double f2 = ldexp(unsignedToFloat(hiMant), (int) expon2);
            f = f2 + ldexp(unsignedToFloat(loMant), (int) (expon2 - 32));
        }
        if ((bytes[0] & 128) != 0) {
            return -f;
        }
        return f;
    }

    private double readIeeeExtendedHighLow(RandomAccessFile fp) throws IOException {
        byte[] bytes = new byte[10];
        fp.readFully(bytes);
        return convertFromIeeeExtended(bytes);
    }

    private void write32BitsLowHigh(DataOutput fp, int i) throws IOException {
        write16BitsLowHigh(fp, (int) (((long) i) & 65535));
        write16BitsLowHigh(fp, (int) (((long) (i >> 16)) & 65535));
    }

    public final void write16BitsLowHigh(DataOutput fp, int i) throws IOException {
        fp.write(i & 255);
        fp.write((i >> 8) & 255);
    }

    protected static final class BlockAlign {
        int blockSize;
        int offset;

        protected BlockAlign() {
        }
    }

    protected static final class IFF_AIFF {
        BlockAlign blkAlgn = new BlockAlign();
        short numChannels;
        int numSampleFrames;
        double sampleRate;
        short sampleSize;
        int sampleType;

        protected IFF_AIFF() {
        }
    }
}
