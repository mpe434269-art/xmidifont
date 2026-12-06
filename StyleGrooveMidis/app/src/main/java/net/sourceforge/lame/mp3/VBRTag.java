package net.sourceforge.lame.mp3;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.Charset;
import java.util.Arrays;
import net.duceng.midi.StySection;

/* JADX INFO: loaded from: classes8.dex */
public class VBRTag {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final int BYTES_FLAG = 2;
    private static final int FRAMES_FLAG = 1;
    private static final int LAMEHEADERSIZE = 156;
    public static final int MAXFRAMESIZE = 2880;
    public static final int NUMTOCENTRIES = 100;
    private static final int TOC_FLAG = 4;
    private static final int VBRHEADERSIZE = 120;
    private static final String VBRTag0 = "Xing";
    private static final String VBRTag1 = "Info";
    private static final int VBR_SCALE_FLAG = 8;
    private static final int XING_BITRATE1 = 128;
    private static final int XING_BITRATE2 = 64;
    private static final int XING_BITRATE25 = 32;
    BitStream bs;
    Lame lame;
    private Version version = new Version();
    private static final Charset ISO_8859_1 = Charset.forName("ISO-8859-1");
    private static int[] crc16Lookup = {0, 49345, 49537, LameInternalFlags.BPC, 49921, 960, 640, 49729, 50689, 1728, 1920, 51009, 1280, 50625, 50305, 1088, 52225, 3264, 3456, 52545, 3840, 53185, 52865, 3648, 2560, 51905, 52097, 2880, 51457, 2496, 2176, 51265, 55297, 6336, 6528, 55617, 6912, 56257, 55937, 6720, LameInternalFlags.MAX_BITS_PER_GRANULE, 57025, 57217, 8000, 56577, 7616, 7296, 56385, 5120, 54465, 54657, 5440, 55041, 6080, 5760, 54849, 53761, 4800, 4992, 54081, 4352, 53697, 53377, 4160, 61441, 12480, 12672, 61761, 13056, 62401, 62081, 12864, 13824, 63169, 63361, 14144, 62721, 13760, 13440, 62529, 15360, 64705, 64897, 15680, 65281, 16320, 16000, 65089, 64001, 15040, 15232, 64321, 14592, 63937, 63617, 14400, 10240, 59585, 59777, 10560, 60161, 11200, 10880, 59969, 60929, 11968, 12160, 61249, 11520, 60865, 60545, 11328, 58369, 9408, 9600, 58689, 9984, 59329, 59009, 9792, 8704, 58049, 58241, 9024, 57601, 8640, 8320, 57409, 40961, 24768, 24960, 41281, 25344, 41921, 41601, 25152, 26112, 42689, 42881, 26432, 42241, 26048, 25728, 42049, 27648, 44225, 44417, 27968, 44801, 28608, 28288, 44609, 43521, 27328, 27520, 43841, 26880, 43457, 43137, 26688, 30720, 47297, 47489, 31040, 47873, 31680, 31360, 47681, 48641, 32448, 32640, 48961, 32000, 48577, 48257, 31808, 46081, 29888, 30080, 46401, 30464, 47041, 46721, 30272, 29184, 45761, 45953, 29504, 45313, 29120, 28800, 45121, 20480, 37057, 37249, 20800, 37633, 21440, 21120, 37441, 38401, 22208, 22400, 38721, 21760, 38337, 38017, 21568, 39937, 23744, 23936, 40257, 24320, 40897, 40577, 24128, 23040, 39617, 39809, 23360, 39169, 22976, 22656, 38977, 34817, 18624, 18816, 35137, 19200, 35777, 35457, 19008, 19968, 36545, 36737, 20288, 36097, 19904, 19584, 35905, 17408, 33985, 34177, 17728, 34561, 18368, 18048, 34369, 33281, 17088, 17280, 33601, 16640, 33217, 32897, 16448};

    public final void setModules(Lame lame, BitStream bs) {
        this.lame = lame;
        this.bs = bs;
    }

    private void addVbr(VBRSeekInfo v, int bitrate) {
        v.nVbrNumFrames++;
        v.sum += bitrate;
        v.seen++;
        if (v.seen < v.want) {
            return;
        }
        if (v.pos < v.size) {
            v.bag[v.pos] = v.sum;
            v.pos++;
            v.seen = 0;
        }
        if (v.pos == v.size) {
            for (int i = 1; i < v.size; i += 2) {
                v.bag[i / 2] = v.bag[i];
            }
            int i2 = v.want;
            v.want = i2 * 2;
            v.pos /= 2;
        }
    }

    private void xingSeekTable(VBRSeekInfo v, byte[] t) {
        if (v.pos <= 0) {
            return;
        }
        for (int i = 1; i < 100; i++) {
            float j = i / 100.0f;
            int indx = (int) Math.floor(v.pos * j);
            if (indx > v.pos - 1) {
                indx = v.pos - 1;
            }
            float act = v.bag[indx];
            float sum = v.sum;
            int seek_point = (int) ((((double) act) * 256.0d) / ((double) sum));
            if (seek_point > 255) {
                seek_point = 255;
            }
            t[i] = (byte) seek_point;
        }
    }

    public final void addVbrFrame(LameGlobalFlags gfp) {
        LameInternalFlags gfc = gfp.internal_flags;
        int kbps = Tables.bitrate_table[gfp.getMpegVersion()][gfc.bitrate_index];
        if (gfc.VBR_seek_table.bag == null) {
            throw new AssertionError();
        }
        addVbr(gfc.VBR_seek_table, kbps);
    }

    private int extractInteger(byte[] buf, int bufPos) {
        int x = buf[bufPos + 0] & 255;
        return (((((x << 8) | (buf[bufPos + 1] & 255)) << 8) | (buf[bufPos + 2] & 255)) << 8) | (buf[bufPos + 3] & 255);
    }

    private void createInteger(byte[] buf, int bufPos, int value) {
        buf[bufPos + 0] = (byte) ((value >> 24) & 255);
        buf[bufPos + 1] = (byte) ((value >> 16) & 255);
        buf[bufPos + 2] = (byte) ((value >> 8) & 255);
        buf[bufPos + 3] = (byte) (value & 255);
    }

    private void createShort(byte[] buf, int bufPos, int value) {
        buf[bufPos + 0] = (byte) ((value >> 8) & 255);
        buf[bufPos + 1] = (byte) (value & 255);
    }

    private boolean isVbrTag(byte[] buf, int bufPos) {
        if (new String(buf, bufPos, VBRTag0.length(), ISO_8859_1).equals(VBRTag0) || new String(buf, bufPos, VBRTag1.length(), ISO_8859_1).equals(VBRTag1)) {
            return true;
        }
        return $assertionsDisabled;
    }

    private byte shiftInBitsValue(byte x, int n, int v) {
        return (byte) ((x << n) | ((~((-1) << n)) & v));
    }

    private void setLameTagFrameHeader(LameGlobalFlags gfp, byte[] buffer) {
        int i;
        int i2;
        int bitrate;
        byte bbyte;
        LameInternalFlags gfc = gfp.internal_flags;
        buffer[0] = shiftInBitsValue(buffer[0], 8, 255);
        buffer[1] = shiftInBitsValue(buffer[1], 3, 7);
        byte b = buffer[1];
        if (gfp.getOutSampleRate() < 16000) {
            i = 0;
        } else {
            i = 1;
        }
        buffer[1] = shiftInBitsValue(b, 1, i);
        buffer[1] = shiftInBitsValue(buffer[1], 1, gfp.getMpegVersion());
        buffer[1] = shiftInBitsValue(buffer[1], 2, 1);
        byte b2 = buffer[1];
        if (!gfp.error_protection) {
            i2 = 1;
        } else {
            i2 = 0;
        }
        buffer[1] = shiftInBitsValue(b2, 1, i2);
        buffer[2] = shiftInBitsValue(buffer[2], 4, gfc.bitrate_index);
        buffer[2] = shiftInBitsValue(buffer[2], 2, gfc.samplerate_index);
        buffer[2] = shiftInBitsValue(buffer[2], 1, 0);
        buffer[2] = shiftInBitsValue(buffer[2], 1, gfp.extension);
        buffer[3] = shiftInBitsValue(buffer[3], 2, gfp.getMode().getNumMode());
        buffer[3] = shiftInBitsValue(buffer[3], 2, gfc.mode_ext);
        buffer[3] = shiftInBitsValue(buffer[3], 1, gfp.copyright);
        buffer[3] = shiftInBitsValue(buffer[3], 1, gfp.original);
        buffer[3] = shiftInBitsValue(buffer[3], 2, gfp.emphasis);
        buffer[0] = -1;
        byte abyte = (byte) (buffer[1] & 241);
        if (1 == gfp.getMpegVersion()) {
            bitrate = 128;
        } else {
            int bitrate2 = gfp.getOutSampleRate();
            if (bitrate2 < 16000) {
                bitrate = 32;
            } else {
                bitrate = 64;
            }
        }
        if (gfp.getVBR() == VbrMode.vbr_off) {
            bitrate = gfp.getBitRate();
        }
        if (gfp.free_format) {
            bbyte = 0;
        } else {
            bbyte = (byte) (this.lame.BitrateIndex(bitrate, gfp.getMpegVersion(), gfp.getOutSampleRate()) * 16);
        }
        if (gfp.getMpegVersion() == 1) {
            buffer[1] = (byte) (abyte | 10);
            buffer[2] = (byte) (bbyte | ((byte) (buffer[2] & 13)));
        } else {
            buffer[1] = (byte) (abyte | 2);
            buffer[2] = (byte) (bbyte | ((byte) (buffer[2] & 13)));
        }
    }

    public final VBRTagData getVbrTag(byte[] buf) {
        int bufPos;
        VBRTagData pTagData = new VBRTagData();
        pTagData.flags = 0;
        int hId = (buf[0 + 1] >> 3) & 1;
        int hSrIndex = (buf[0 + 2] >> 2) & 3;
        int hMode = (buf[0 + 3] >> 6) & 3;
        int hBitrate = (buf[0 + 2] >> 4) & 15;
        int hBitrate2 = Tables.bitrate_table[hId][hBitrate];
        if ((buf[0 + 1] >> 4) == 14) {
            pTagData.samprate = Tables.samplerate_table[2][hSrIndex];
        } else {
            pTagData.samprate = Tables.samplerate_table[hId][hSrIndex];
        }
        if (hId != 0) {
            if (hMode != 3) {
                bufPos = 0 + 36;
            } else {
                bufPos = 0 + 21;
            }
        } else if (hMode != 3) {
            bufPos = 0 + 21;
        } else {
            bufPos = 0 + 13;
        }
        if (!isVbrTag(buf, bufPos)) {
            return null;
        }
        int bufPos2 = bufPos + 4;
        pTagData.hId = hId;
        int head_flags = extractInteger(buf, bufPos2);
        pTagData.flags = head_flags;
        int bufPos3 = bufPos2 + 4;
        if ((head_flags & 1) != 0) {
            pTagData.frames = extractInteger(buf, bufPos3);
            bufPos3 += 4;
        }
        if ((head_flags & 2) != 0) {
            pTagData.bytes = extractInteger(buf, bufPos3);
            bufPos3 += 4;
        }
        if ((head_flags & 4) != 0) {
            if (pTagData.toc != null) {
                for (int i = 0; i < 100; i++) {
                    pTagData.toc[i] = buf[bufPos3 + i];
                }
            }
            bufPos3 += 100;
        }
        pTagData.vbrScale = -1;
        if ((head_flags & 8) != 0) {
            pTagData.vbrScale = extractInteger(buf, bufPos3);
            bufPos3 += 4;
        }
        pTagData.headersize = (((hId + 1) * 72000) * hBitrate2) / pTagData.samprate;
        int bufPos4 = bufPos3 + 21;
        int encDelay = (buf[bufPos4 + 0] << 4) + (buf[bufPos4 + 1] >> 4);
        int encPadding = ((buf[bufPos4 + 1] & StySection.Phrase2) << 8) + (buf[bufPos4 + 2] & 255);
        if (encDelay < 0 || encDelay > 3000) {
            encDelay = -1;
        }
        if (encPadding < 0 || encPadding > 3000) {
            encPadding = -1;
        }
        pTagData.encDelay = encDelay;
        pTagData.encPadding = encPadding;
        return pTagData;
    }

    public final void InitVbrTag(LameGlobalFlags gfp) {
        int kbps_header;
        LameInternalFlags gfc = gfp.internal_flags;
        if (1 == gfp.getMpegVersion()) {
            kbps_header = 128;
        } else {
            int kbps_header2 = gfp.getOutSampleRate();
            if (kbps_header2 < 16000) {
                kbps_header = 32;
            } else {
                kbps_header = 64;
            }
        }
        if (gfp.getVBR() == VbrMode.vbr_off) {
            kbps_header = gfp.getBitRate();
        }
        int totalFrameSize = (((gfp.getMpegVersion() + 1) * 72000) * kbps_header) / gfp.getOutSampleRate();
        int headerSize = gfc.sideinfo_len + LAMEHEADERSIZE;
        gfc.VBR_seek_table.TotalFrameSize = totalFrameSize;
        if (totalFrameSize >= headerSize && totalFrameSize <= 2880) {
            gfc.VBR_seek_table.nVbrNumFrames = 0;
            gfc.VBR_seek_table.nBytesWritten = 0;
            gfc.VBR_seek_table.sum = 0;
            gfc.VBR_seek_table.seen = 0;
            gfc.VBR_seek_table.want = 1;
            gfc.VBR_seek_table.pos = 0;
            if (gfc.VBR_seek_table.bag == null) {
                gfc.VBR_seek_table.bag = new int[400];
                gfc.VBR_seek_table.size = 400;
            }
            byte[] buffer = new byte[2880];
            setLameTagFrameHeader(gfp, buffer);
            int n = gfc.VBR_seek_table.TotalFrameSize;
            for (int i = 0; i < n; i++) {
                this.bs.add_dummy_byte(gfp, buffer[i] & 255, 1);
            }
            return;
        }
        gfp.bWriteVbrTag = $assertionsDisabled;
    }

    private int crcUpdateLookup(int value, int crc) {
        int tmp = crc ^ value;
        return (crc >> 8) ^ crc16Lookup[tmp & 255];
    }

    public final void updateMusicCRC(int[] crc, byte[] buffer, int bufferPos, int size) {
        for (int i = 0; i < size; i++) {
            crc[0] = crcUpdateLookup(buffer[bufferPos + i], crc[0]);
        }
    }

    private int putLameVBR(LameGlobalFlags gfp, int musicLength, byte[] streamBuffer, int streamBufferPos, int crc) {
        int lowpass;
        int vbr;
        int radioReplayGain;
        int peakSignalAmplitude;
        LameGlobalFlags lameGlobalFlags;
        int stereoMode;
        int sourceFreq;
        LameInternalFlags gfc = gfp.internal_flags;
        int encDelay = gfp.getEncoderDelay();
        int encPadding = gfp.encoder_padding;
        int quality = (100 - (gfp.getVBRQuality() * 10)) - gfp.getQuality();
        String versionStr = this.version.getLameVeryShortVersion();
        int[] vbrTypeTranslator = {1, 5, 3, 2, 4, 0, 3};
        int lowpass2 = (int) ((((double) gfp.lowpassfreq) / 100.0d) + 0.5d > 255.0d ? 255.0d : (((double) gfp.lowpassfreq) / 100.0d) + 0.5d);
        int noiseShaping = gfp.internal_flags.noise_shaping;
        int nonOptimal = 0;
        int peakSignalAmplitude2 = gfp.exp_nspsytune;
        boolean expNPsyTune = (peakSignalAmplitude2 & 1) != 0;
        int radioReplayGain2 = gfp.exp_nspsytune;
        boolean safeJoint = (radioReplayGain2 & 2) != 0;
        int i = 0;
        int i2 = 0;
        int noGapCount = gfp.internal_flags.nogap_total;
        int noGapCurr = gfp.internal_flags.nogap_current;
        int audiophileReplayGain = gfp.ATHtype;
        switch (gfp.getVBR()) {
            case vbr_abr:
                lowpass = gfp.VBR_mean_bitrate_kbps;
                break;
            case vbr_off:
                lowpass = gfp.getBitRate();
                break;
            default:
                lowpass = gfp.VBR_min_bitrate_kbps;
                break;
        }
        int abrBitrate = lowpass;
        if (gfp.getVBR().ordinal() < vbrTypeTranslator.length) {
            vbr = vbrTypeTranslator[gfp.getVBR().ordinal()];
        } else {
            vbr = 0;
        }
        int revMethod = (0 * 16) + vbr;
        if (!gfc.findReplayGain) {
            radioReplayGain = 0;
        } else {
            if (gfc.RadioGain > 510) {
                gfc.RadioGain = 510;
            }
            if (gfc.RadioGain < -510) {
                gfc.RadioGain = -510;
            }
            int radioReplayGain3 = 8192 | 3072;
            if (gfc.RadioGain >= 0) {
                radioReplayGain = radioReplayGain3 | gfc.RadioGain;
            } else {
                radioReplayGain = radioReplayGain3 | 512 | (-gfc.RadioGain);
            }
        }
        if (!gfc.findPeakSample) {
            peakSignalAmplitude = 0;
        } else {
            peakSignalAmplitude = Math.abs((int) (((((double) gfc.PeakSample) / 32767.0d) * Math.pow(2.0d, 23.0d)) + 0.5d));
        }
        if (noGapCount != -1) {
            if (noGapCurr > 0) {
                i2 = 1;
            }
            if (noGapCurr < noGapCount - 1) {
                i = 1;
            }
        }
        int flags = ((expNPsyTune ? 1 : 0) << 4) + audiophileReplayGain + ((safeJoint ? 1 : 0) << 5) + (i << 6) + (i2 << 7);
        if (quality < 0) {
            quality = 0;
        }
        switch (gfp.getMode()) {
            case MONO:
                lameGlobalFlags = gfp;
                stereoMode = 0;
                break;
            case STEREO:
                lameGlobalFlags = gfp;
                stereoMode = 1;
                break;
            case DUAL_CHANNEL:
                lameGlobalFlags = gfp;
                stereoMode = 2;
                break;
            case JOINT_STEREO:
                lameGlobalFlags = gfp;
                if (lameGlobalFlags.force_ms) {
                    stereoMode = 4;
                } else {
                    stereoMode = 3;
                }
                break;
            default:
                lameGlobalFlags = gfp;
                stereoMode = 7;
                break;
        }
        if (gfp.getInSampleRate() <= 32000) {
            sourceFreq = 0;
        } else {
            int sourceFreq2 = gfp.getInSampleRate();
            if (sourceFreq2 == 48000) {
                sourceFreq = 2;
            } else {
                int sourceFreq3 = gfp.getInSampleRate();
                if (sourceFreq3 > 48000) {
                    sourceFreq = 3;
                } else {
                    sourceFreq = 1;
                }
            }
        }
        if (lameGlobalFlags.short_blocks == ShortBlock.short_block_forced || lameGlobalFlags.short_blocks == ShortBlock.short_block_dispensed || ((lameGlobalFlags.lowpassfreq == -1 && lameGlobalFlags.highpassfreq == -1) || lameGlobalFlags.scale_left < lameGlobalFlags.scale_right || lameGlobalFlags.scale_left > lameGlobalFlags.scale_right || ((lameGlobalFlags.disable_reservoir && gfp.getBitRate() < 320) || lameGlobalFlags.noATH || lameGlobalFlags.ATHonly || audiophileReplayGain == 0 || gfp.getInSampleRate() <= 32000))) {
            nonOptimal = 1;
        }
        int misc = (stereoMode << 2) + noiseShaping + (nonOptimal << 5) + (sourceFreq << 6);
        int noGapCount2 = gfc.nMusicCRC;
        createInteger(streamBuffer, streamBufferPos + 0, quality);
        int bytesWritten = 0 + 4;
        int j = 0;
        while (true) {
            int quality2 = quality;
            if (j < 9) {
                streamBuffer[streamBufferPos + bytesWritten + j] = (byte) versionStr.charAt(j);
                j++;
                quality = quality2;
                expNPsyTune = expNPsyTune;
                safeJoint = safeJoint;
            } else {
                int bytesWritten2 = bytesWritten + 9;
                streamBuffer[streamBufferPos + bytesWritten2] = (byte) revMethod;
                int bytesWritten3 = bytesWritten2 + 1;
                streamBuffer[streamBufferPos + bytesWritten3] = (byte) lowpass2;
                int bytesWritten4 = bytesWritten3 + 1;
                createInteger(streamBuffer, streamBufferPos + bytesWritten4, peakSignalAmplitude);
                int bytesWritten5 = bytesWritten4 + 4;
                createShort(streamBuffer, streamBufferPos + bytesWritten5, radioReplayGain);
                int bytesWritten6 = bytesWritten5 + 2;
                createShort(streamBuffer, streamBufferPos + bytesWritten6, 0);
                int bytesWritten7 = bytesWritten6 + 2;
                streamBuffer[streamBufferPos + bytesWritten7] = (byte) flags;
                int bytesWritten8 = bytesWritten7 + 1;
                if (abrBitrate >= 255) {
                    streamBuffer[streamBufferPos + bytesWritten8] = -1;
                } else {
                    streamBuffer[streamBufferPos + bytesWritten8] = (byte) abrBitrate;
                }
                int bytesWritten9 = bytesWritten8 + 1;
                streamBuffer[streamBufferPos + bytesWritten9] = (byte) (encDelay >> 4);
                streamBuffer[streamBufferPos + bytesWritten9 + 1] = (byte) ((encDelay << 4) + (encPadding >> 8));
                int encPadding2 = encPadding;
                streamBuffer[streamBufferPos + bytesWritten9 + 2] = (byte) encPadding2;
                int bytesWritten10 = bytesWritten9 + 3;
                streamBuffer[streamBufferPos + bytesWritten10] = (byte) misc;
                int bytesWritten11 = bytesWritten10 + 1;
                int bytesWritten12 = bytesWritten11 + 1;
                streamBuffer[streamBufferPos + bytesWritten11] = 0;
                createShort(streamBuffer, streamBufferPos + bytesWritten12, lameGlobalFlags.preset);
                int bytesWritten13 = bytesWritten12 + 2;
                createInteger(streamBuffer, streamBufferPos + bytesWritten13, musicLength);
                int bytesWritten14 = bytesWritten13 + 4;
                createShort(streamBuffer, streamBufferPos + bytesWritten14, noGapCount2);
                int bytesWritten15 = bytesWritten14 + 2;
                int misc2 = 0;
                int crc2 = crc;
                while (misc2 < bytesWritten15) {
                    crc2 = crcUpdateLookup(streamBuffer[streamBufferPos + misc2], crc2);
                    misc2++;
                    encPadding2 = encPadding2;
                }
                int i3 = streamBufferPos + bytesWritten15;
                createShort(streamBuffer, i3, crc2);
                return bytesWritten15 + 2;
            }
        }
    }

    private int skipId3v2(RandomAccessFile fpStream) throws IOException {
        fpStream.seek(0L);
        byte[] id3v2Header = new byte[10];
        fpStream.readFully(id3v2Header);
        if (!new String(id3v2Header, "ISO-8859-1").startsWith("ID3")) {
            int id3v2TagSize = (((id3v2Header[6] & 127) << 21) | ((id3v2Header[7] & 127) << 14) | ((id3v2Header[8] & 127) << 7) | (id3v2Header[9] & 127)) + id3v2Header.length;
            return id3v2TagSize;
        }
        return 0;
    }

    public final int getLameTagFrame(LameGlobalFlags gfp, byte[] buffer) {
        int streamIndex;
        LameInternalFlags gfc = gfp.internal_flags;
        if (!gfp.bWriteVbrTag || gfc.Class_ID != Lame.LAME_ID || gfc.VBR_seek_table.pos <= 0) {
            return 0;
        }
        if (buffer.length < gfc.VBR_seek_table.TotalFrameSize) {
            return gfc.VBR_seek_table.TotalFrameSize;
        }
        Arrays.fill(buffer, 0, gfc.VBR_seek_table.TotalFrameSize, (byte) 0);
        setLameTagFrameHeader(gfp, buffer);
        byte[] toc = new byte[100];
        if (gfp.free_format) {
            for (int i = 1; i < 100; i++) {
                toc[i] = (byte) ((i * 255) / 100);
            }
        } else {
            xingSeekTable(gfc.VBR_seek_table, toc);
        }
        int streamIndex2 = gfc.sideinfo_len;
        if (gfp.error_protection) {
            streamIndex2 -= 2;
        }
        if (gfp.getVBR() == VbrMode.vbr_off) {
            int streamIndex3 = streamIndex2 + 1;
            buffer[streamIndex2] = (byte) VBRTag1.charAt(0);
            int streamIndex4 = streamIndex3 + 1;
            buffer[streamIndex3] = (byte) VBRTag1.charAt(1);
            int streamIndex5 = streamIndex4 + 1;
            buffer[streamIndex4] = (byte) VBRTag1.charAt(2);
            streamIndex = streamIndex5 + 1;
            buffer[streamIndex5] = (byte) VBRTag1.charAt(3);
        } else {
            int streamIndex6 = streamIndex2 + 1;
            buffer[streamIndex2] = (byte) VBRTag0.charAt(0);
            int streamIndex7 = streamIndex6 + 1;
            buffer[streamIndex6] = (byte) VBRTag0.charAt(1);
            int streamIndex8 = streamIndex7 + 1;
            buffer[streamIndex7] = (byte) VBRTag0.charAt(2);
            streamIndex = streamIndex8 + 1;
            buffer[streamIndex8] = (byte) VBRTag0.charAt(3);
        }
        createInteger(buffer, streamIndex, 15);
        int streamIndex9 = streamIndex + 4;
        createInteger(buffer, streamIndex9, gfc.VBR_seek_table.nVbrNumFrames);
        int streamIndex10 = streamIndex9 + 4;
        int streamSize = gfc.VBR_seek_table.nBytesWritten + gfc.VBR_seek_table.TotalFrameSize;
        createInteger(buffer, streamIndex10, streamSize);
        int streamIndex11 = streamIndex10 + 4;
        System.arraycopy(toc, 0, buffer, streamIndex11, toc.length);
        int streamIndex12 = streamIndex11 + toc.length;
        if (gfp.error_protection) {
            this.bs.CRC_writeheader(gfc, buffer);
        }
        int crc = 0;
        for (int i2 = 0; i2 < streamIndex12; i2++) {
            crc = crcUpdateLookup(buffer[i2], crc);
        }
        int iPutLameVBR = streamIndex12 + putLameVBR(gfp, streamSize, buffer, streamIndex12, crc);
        return gfc.VBR_seek_table.TotalFrameSize;
    }

    public final int putVbrTag(LameGlobalFlags gfp, RandomAccessFile stream) throws IOException {
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfc.VBR_seek_table.pos <= 0) {
            return -1;
        }
        stream.seek(stream.length());
        if (stream.length() == 0) {
            return -1;
        }
        int id3v2TagSize = skipId3v2(stream);
        stream.seek(id3v2TagSize);
        byte[] buffer = new byte[2880];
        int bytes = getLameTagFrame(gfp, buffer);
        if (bytes > buffer.length) {
            return -1;
        }
        if (bytes < 1) {
            return 0;
        }
        stream.write(buffer, 0, bytes);
        return 0;
    }
}
