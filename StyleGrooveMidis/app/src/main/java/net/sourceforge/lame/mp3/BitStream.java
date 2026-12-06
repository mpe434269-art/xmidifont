package net.sourceforge.lame.mp3;

import java.lang.reflect.Array;
import java.util.Arrays;
import net.sourceforge.lame.mpg.MPGLib;

/* JADX INFO: loaded from: classes8.dex */
public class BitStream {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final int CRC16_POLYNOMIAL = 32773;
    private static final int MAX_LENGTH = 32;
    private byte[] buf;
    private int bufBitIdx;
    private int bufByteIdx;
    GainAnalysis ga;
    MPGLib mpg;
    private int totbit;
    VBRTag vbr;
    private Version version = new Version();

    public static class TotalBytes {
        public int total;
    }

    public static boolean EQ(float a, float b) {
        if (Math.abs(a) > Math.abs(b)) {
            if (Math.abs(a - b) <= Math.abs(a) * 1.0E-6f) {
                return true;
            }
            return $assertionsDisabled;
        }
        if (Math.abs(a - b) <= Math.abs(b) * 1.0E-6f) {
            return true;
        }
        return $assertionsDisabled;
    }

    public static boolean NEQ(float a, float b) {
        return !EQ(a, b);
    }

    public final void setModules(GainAnalysis ga, MPGLib mpg, VBRTag vbr) {
        this.ga = ga;
        this.mpg = mpg;
        this.vbr = vbr;
    }

    public final int getframebits(LameGlobalFlags gfp) {
        int bit_rate;
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfc.bitrate_index != 0) {
            bit_rate = Tables.bitrate_table[gfp.getMpegVersion()][gfc.bitrate_index];
        } else {
            bit_rate = gfp.getBitRate();
        }
        if (8 > bit_rate || bit_rate > 640) {
            throw new AssertionError();
        }
        return (((((gfp.getMpegVersion() + 1) * 72000) * bit_rate) / gfp.getOutSampleRate()) + gfc.padding) * 8;
    }

    private void putheader_bits(LameInternalFlags gfc) {
        System.arraycopy(gfc.header[gfc.w_ptr].buf, 0, this.buf, this.bufByteIdx, gfc.sideinfo_len);
        this.bufByteIdx += gfc.sideinfo_len;
        this.totbit += gfc.sideinfo_len * 8;
        gfc.w_ptr = (gfc.w_ptr + 1) & 255;
    }

    private void putbits2(LameInternalFlags gfc, int val, int j) {
        if (j >= 30) {
            throw new AssertionError();
        }
        while (j > 0) {
            if (this.bufBitIdx == 0) {
                this.bufBitIdx = 8;
                this.bufByteIdx++;
                if (this.bufByteIdx >= 147456) {
                    throw new AssertionError();
                }
                if (gfc.header[gfc.w_ptr].write_timing < this.totbit) {
                    throw new AssertionError();
                }
                if (gfc.header[gfc.w_ptr].write_timing == this.totbit) {
                    putheader_bits(gfc);
                }
                this.buf[this.bufByteIdx] = 0;
            }
            int k = Math.min(j, this.bufBitIdx);
            j -= k;
            this.bufBitIdx -= k;
            if (j < 32) {
                if (this.bufBitIdx >= 32) {
                    throw new AssertionError();
                }
                byte[] bArr = this.buf;
                int i = this.bufByteIdx;
                bArr[i] = (byte) (bArr[i] | ((val >> j) << this.bufBitIdx));
                this.totbit += k;
            } else {
                throw new AssertionError();
            }
        }
    }

    private void putbits_noheaders(LameInternalFlags gfc, int val, int j) {
        if (j >= 30) {
            throw new AssertionError();
        }
        while (j > 0) {
            if (this.bufBitIdx == 0) {
                this.bufBitIdx = 8;
                this.bufByteIdx++;
                if (this.bufByteIdx >= 147456) {
                    throw new AssertionError();
                }
                this.buf[this.bufByteIdx] = 0;
            }
            int k = Math.min(j, this.bufBitIdx);
            j -= k;
            this.bufBitIdx -= k;
            if (j < 32) {
                if (this.bufBitIdx >= 32) {
                    throw new AssertionError();
                }
                byte[] bArr = this.buf;
                int i = this.bufByteIdx;
                bArr[i] = (byte) (bArr[i] | ((val >> j) << this.bufBitIdx));
                this.totbit += k;
            } else {
                throw new AssertionError();
            }
        }
    }

    private void drain_into_ancillary(LameGlobalFlags lameGlobalFlags, int i) {
        LameInternalFlags lameInternalFlags = lameGlobalFlags.internal_flags;
        if (i < 0) {
            throw new AssertionError();
        }
        if (i >= 8) {
            putbits2(lameInternalFlags, 76, 8);
            i -= 8;
        }
        if (i >= 8) {
            putbits2(lameInternalFlags, 65, 8);
            i -= 8;
        }
        if (i >= 8) {
            putbits2(lameInternalFlags, 77, 8);
            i -= 8;
        }
        if (i >= 8) {
            putbits2(lameInternalFlags, 69, 8);
            i -= 8;
        }
        if (i >= 32) {
            String lameShortVersion = this.version.getLameShortVersion();
            if (i >= 32) {
                for (int i2 = 0; i2 < lameShortVersion.length() && i >= 8; i2++) {
                    i -= 8;
                    putbits2(lameInternalFlags, lameShortVersion.charAt(i2), 8);
                }
            }
        }
        while (i >= 1) {
            putbits2(lameInternalFlags, lameInternalFlags.ancillary_flag, 1);
            lameInternalFlags.ancillary_flag = (1 ^ (lameGlobalFlags.disable_reservoir ? 1 : 0)) ^ lameInternalFlags.ancillary_flag;
            i--;
        }
        if (i != 0) {
            throw new AssertionError();
        }
    }

    private void writeheader(LameInternalFlags gfc, int val, int j) {
        int ptr = gfc.header[gfc.h_ptr].ptr;
        while (j > 0) {
            int k = Math.min(j, 8 - (ptr & 7));
            j -= k;
            if (j >= 32) {
                throw new AssertionError();
            }
            byte[] bArr = gfc.header[gfc.h_ptr].buf;
            int i = ptr >> 3;
            bArr[i] = (byte) (bArr[i] | ((val >> j) << ((8 - (ptr & 7)) - k)));
            ptr += k;
        }
        gfc.header[gfc.h_ptr].ptr = ptr;
    }

    private int CRC_update(int value, int crc) {
        int value2 = value << 8;
        for (int i = 0; i < 8; i++) {
            value2 <<= 1;
            crc <<= 1;
            if (((crc ^ value2) & 65536) != 0) {
                crc ^= CRC16_POLYNOMIAL;
            }
        }
        return crc;
    }

    public final void CRC_writeheader(LameInternalFlags gfc, byte[] header) {
        int crc = CRC_update(header[2] & 255, 65535);
        int crc2 = CRC_update(header[3] & 255, crc);
        for (int i = 6; i < gfc.sideinfo_len; i++) {
            crc2 = CRC_update(header[i] & 255, crc2);
        }
        int i2 = crc2 >> 8;
        header[4] = (byte) i2;
        header[5] = (byte) (crc2 & 255);
    }

    private void encodeSideInfo2(LameGlobalFlags lameGlobalFlags, int i) {
        LameInternalFlags lameInternalFlags = lameGlobalFlags.internal_flags;
        IIISideInfo iIISideInfo = lameInternalFlags.l3_side;
        lameInternalFlags.header[lameInternalFlags.h_ptr].ptr = 0;
        Arrays.fill(lameInternalFlags.header[lameInternalFlags.h_ptr].buf, 0, lameInternalFlags.sideinfo_len, (byte) 0);
        if (lameGlobalFlags.getOutSampleRate() < 16000) {
            writeheader(lameInternalFlags, 4094, 12);
        } else {
            writeheader(lameInternalFlags, LameInternalFlags.MAX_BITS_PER_CHANNEL, 12);
        }
        writeheader(lameInternalFlags, lameGlobalFlags.getMpegVersion(), 1);
        int i2 = 2;
        writeheader(lameInternalFlags, 1, 2);
        writeheader(lameInternalFlags, !lameGlobalFlags.error_protection ? 1 : 0, 1);
        writeheader(lameInternalFlags, lameInternalFlags.bitrate_index, 4);
        writeheader(lameInternalFlags, lameInternalFlags.samplerate_index, 2);
        writeheader(lameInternalFlags, lameInternalFlags.padding, 1);
        writeheader(lameInternalFlags, lameGlobalFlags.extension, 1);
        writeheader(lameInternalFlags, lameGlobalFlags.getMode().getNumMode(), 2);
        writeheader(lameInternalFlags, lameInternalFlags.mode_ext, 2);
        writeheader(lameInternalFlags, lameGlobalFlags.copyright, 1);
        writeheader(lameInternalFlags, lameGlobalFlags.original, 1);
        writeheader(lameInternalFlags, lameGlobalFlags.emphasis, 2);
        if (lameGlobalFlags.error_protection) {
            writeheader(lameInternalFlags, 0, 16);
        }
        if (lameGlobalFlags.getMpegVersion() == 1) {
            if (iIISideInfo.main_data_begin >= 0) {
                writeheader(lameInternalFlags, iIISideInfo.main_data_begin, 9);
                if (lameInternalFlags.channels_out == 2) {
                    writeheader(lameInternalFlags, iIISideInfo.private_bits, 3);
                } else {
                    writeheader(lameInternalFlags, iIISideInfo.private_bits, 5);
                }
                for (int i3 = 0; i3 < lameInternalFlags.channels_out; i3++) {
                    for (int i4 = 0; i4 < 4; i4++) {
                        writeheader(lameInternalFlags, iIISideInfo.scfsi[i3][i4], 1);
                    }
                }
                for (int i5 = 0; i5 < 2; i5++) {
                    for (int i6 = 0; i6 < lameInternalFlags.channels_out; i6++) {
                        GrInfo grInfo = iIISideInfo.tt[i5][i6];
                        writeheader(lameInternalFlags, grInfo.part2_3_length + grInfo.part2_length, 12);
                        writeheader(lameInternalFlags, grInfo.big_values / 2, 9);
                        writeheader(lameInternalFlags, grInfo.global_gain, 8);
                        writeheader(lameInternalFlags, grInfo.scalefac_compress, 4);
                        if (grInfo.block_type != 0) {
                            writeheader(lameInternalFlags, 1, 1);
                            writeheader(lameInternalFlags, grInfo.block_type, 2);
                            writeheader(lameInternalFlags, grInfo.mixed_block_flag, 1);
                            if (grInfo.table_select[0] == 14) {
                                grInfo.table_select[0] = 16;
                            }
                            writeheader(lameInternalFlags, grInfo.table_select[0], 5);
                            if (grInfo.table_select[1] == 14) {
                                grInfo.table_select[1] = 16;
                            }
                            writeheader(lameInternalFlags, grInfo.table_select[1], 5);
                            writeheader(lameInternalFlags, grInfo.subblock_gain[0], 3);
                            writeheader(lameInternalFlags, grInfo.subblock_gain[1], 3);
                            writeheader(lameInternalFlags, grInfo.subblock_gain[2], 3);
                        } else {
                            writeheader(lameInternalFlags, 0, 1);
                            if (grInfo.table_select[0] == 14) {
                                grInfo.table_select[0] = 16;
                            }
                            writeheader(lameInternalFlags, grInfo.table_select[0], 5);
                            if (grInfo.table_select[1] == 14) {
                                grInfo.table_select[1] = 16;
                            }
                            writeheader(lameInternalFlags, grInfo.table_select[1], 5);
                            if (grInfo.table_select[2] == 14) {
                                grInfo.table_select[2] = 16;
                            }
                            writeheader(lameInternalFlags, grInfo.table_select[2], 5);
                            if (grInfo.region0_count < 0 || grInfo.region0_count >= 16) {
                                throw new AssertionError();
                            }
                            if (grInfo.region1_count >= 0 && grInfo.region1_count < 8) {
                                writeheader(lameInternalFlags, grInfo.region0_count, 4);
                                writeheader(lameInternalFlags, grInfo.region1_count, 3);
                            } else {
                                throw new AssertionError();
                            }
                        }
                        writeheader(lameInternalFlags, grInfo.preflag, 1);
                        writeheader(lameInternalFlags, grInfo.scalefac_scale, 1);
                        writeheader(lameInternalFlags, grInfo.count1table_select, 1);
                    }
                }
            } else {
                throw new AssertionError();
            }
        } else if (iIISideInfo.main_data_begin >= 0) {
            writeheader(lameInternalFlags, iIISideInfo.main_data_begin, 8);
            writeheader(lameInternalFlags, iIISideInfo.private_bits, lameInternalFlags.channels_out);
            int i7 = 0;
            while (i7 < lameInternalFlags.channels_out) {
                GrInfo grInfo2 = iIISideInfo.tt[0][i7];
                writeheader(lameInternalFlags, grInfo2.part2_3_length + grInfo2.part2_length, 12);
                writeheader(lameInternalFlags, grInfo2.big_values / i2, 9);
                writeheader(lameInternalFlags, grInfo2.global_gain, 8);
                writeheader(lameInternalFlags, grInfo2.scalefac_compress, 9);
                if (grInfo2.block_type != 0) {
                    writeheader(lameInternalFlags, 1, 1);
                    writeheader(lameInternalFlags, grInfo2.block_type, i2);
                    writeheader(lameInternalFlags, grInfo2.mixed_block_flag, 1);
                    if (grInfo2.table_select[0] == 14) {
                        grInfo2.table_select[0] = 16;
                    }
                    writeheader(lameInternalFlags, grInfo2.table_select[0], 5);
                    if (grInfo2.table_select[1] == 14) {
                        grInfo2.table_select[1] = 16;
                    }
                    writeheader(lameInternalFlags, grInfo2.table_select[1], 5);
                    writeheader(lameInternalFlags, grInfo2.subblock_gain[0], 3);
                    writeheader(lameInternalFlags, grInfo2.subblock_gain[1], 3);
                    writeheader(lameInternalFlags, grInfo2.subblock_gain[i2], 3);
                } else {
                    writeheader(lameInternalFlags, 0, 1);
                    if (grInfo2.table_select[0] == 14) {
                        grInfo2.table_select[0] = 16;
                    }
                    writeheader(lameInternalFlags, grInfo2.table_select[0], 5);
                    if (grInfo2.table_select[1] == 14) {
                        grInfo2.table_select[1] = 16;
                    }
                    writeheader(lameInternalFlags, grInfo2.table_select[1], 5);
                    if (grInfo2.table_select[i2] == 14) {
                        grInfo2.table_select[i2] = 16;
                    }
                    writeheader(lameInternalFlags, grInfo2.table_select[i2], 5);
                    if (grInfo2.region0_count < 0 || grInfo2.region0_count >= 16) {
                        throw new AssertionError();
                    }
                    if (grInfo2.region1_count >= 0 && grInfo2.region1_count < 8) {
                        writeheader(lameInternalFlags, grInfo2.region0_count, 4);
                        writeheader(lameInternalFlags, grInfo2.region1_count, 3);
                    } else {
                        throw new AssertionError();
                    }
                }
                writeheader(lameInternalFlags, grInfo2.scalefac_scale, 1);
                writeheader(lameInternalFlags, grInfo2.count1table_select, 1);
                i7++;
                i2 = 2;
            }
        } else {
            throw new AssertionError();
        }
        if (lameGlobalFlags.error_protection) {
            CRC_writeheader(lameInternalFlags, lameInternalFlags.header[lameInternalFlags.h_ptr].buf);
        }
        int i8 = lameInternalFlags.h_ptr;
        if (lameInternalFlags.header[i8].ptr != lameInternalFlags.sideinfo_len * 8) {
            throw new AssertionError();
        }
        lameInternalFlags.h_ptr = (i8 + 1) & 255;
        lameInternalFlags.header[lameInternalFlags.h_ptr].write_timing = lameInternalFlags.header[i8].write_timing + i;
        if (lameInternalFlags.h_ptr == lameInternalFlags.w_ptr) {
            System.err.println("Error: MAX_HEADER_BUF too small in bitstream.c \n");
        }
    }

    private int huffman_coder_count1(LameInternalFlags gfc, GrInfo gi) {
        HuffCodeTab h = Tables.ht[gi.count1table_select + 32];
        int bits = 0;
        int ix = gi.big_values;
        int xr = gi.big_values;
        if (gi.count1table_select >= 2) {
            throw new AssertionError();
        }
        for (int i = (gi.count1 - gi.big_values) / 4; i > 0; i--) {
            int huffbits = 0;
            int p = 0;
            int v = gi.l3_enc[ix + 0];
            if (v != 0) {
                p = 0 + 8;
                if (gi.xr[xr + 0] < 0.0f) {
                    huffbits = 0 + 1;
                }
                if (v > 1) {
                    throw new AssertionError();
                }
            }
            int v2 = gi.l3_enc[ix + 1];
            if (v2 != 0) {
                p += 4;
                huffbits *= 2;
                if (gi.xr[xr + 1] < 0.0f) {
                    huffbits++;
                }
                if (v2 > 1) {
                    throw new AssertionError();
                }
            }
            int v3 = gi.l3_enc[ix + 2];
            if (v3 != 0) {
                p += 2;
                huffbits *= 2;
                if (gi.xr[xr + 2] < 0.0f) {
                    huffbits++;
                }
                if (v3 > 1) {
                    throw new AssertionError();
                }
            }
            int v4 = gi.l3_enc[ix + 3];
            if (v4 != 0) {
                p++;
                huffbits *= 2;
                if (gi.xr[xr + 3] < 0.0f) {
                    huffbits++;
                }
                if (v4 > 1) {
                    throw new AssertionError();
                }
            }
            ix += 4;
            xr += 4;
            putbits2(gfc, h.table[p] + huffbits, h.hlen[p]);
            bits += h.hlen[p];
        }
        return bits;
    }

    private int Huffmancode(LameInternalFlags gfc, int tableindex, int start, int end, GrInfo gi) {
        int i = tableindex;
        HuffCodeTab h = Tables.ht[i];
        int bits = 0;
        if (i >= 32) {
            throw new AssertionError();
        }
        if (i == 0) {
            return 0;
        }
        int i2 = start;
        while (i2 < end) {
            int cbits = 0;
            int xbits = 0;
            int linbits = h.xlen;
            int xlen = h.xlen;
            int ext = 0;
            int x1 = gi.l3_enc[i2];
            int x2 = gi.l3_enc[i2 + 1];
            if (x1 != 0) {
                if (gi.xr[i2] < 0.0f) {
                    ext = 0 + 1;
                }
                cbits = 0 - 1;
            }
            if (i > 15) {
                if (x1 > 14) {
                    int linbits_x1 = x1 - 15;
                    if (linbits_x1 > h.linmax) {
                        throw new AssertionError();
                    }
                    ext |= linbits_x1 << 1;
                    xbits = linbits;
                    x1 = 15;
                }
                if (x2 > 14) {
                    int linbits_x2 = x2 - 15;
                    if (linbits_x2 > h.linmax) {
                        throw new AssertionError();
                    }
                    xbits += linbits;
                    x2 = 15;
                    ext = (ext << linbits) | linbits_x2;
                }
                xlen = 16;
            }
            if (x2 != 0) {
                int ext2 = ext << 1;
                if (gi.xr[i2 + 1] >= 0.0f) {
                    ext = ext2;
                } else {
                    ext = ext2 + 1;
                }
                cbits--;
            }
            if ((x1 | x2) >= 16) {
                throw new AssertionError();
            }
            int x3 = (x1 * xlen) + x2;
            int xbits2 = xbits - cbits;
            int cbits2 = cbits + h.hlen[x3];
            if (cbits2 > 32) {
                throw new AssertionError();
            }
            if (xbits2 <= 32) {
                putbits2(gfc, h.table[x3], cbits2);
                putbits2(gfc, ext, xbits2);
                bits += cbits2 + xbits2;
                i2 += 2;
                i = tableindex;
            } else {
                throw new AssertionError();
            }
        }
        return bits;
    }

    private int ShortHuffmancodebits(LameInternalFlags gfc, GrInfo gi) {
        int region1Start = gfc.scalefac_band.s[3] * 3;
        if (region1Start > gi.big_values) {
            region1Start = gi.big_values;
        }
        int bits = Huffmancode(gfc, gi.table_select[0], 0, region1Start, gi);
        return bits + Huffmancode(gfc, gi.table_select[1], region1Start, gi.big_values, gi);
    }

    private int LongHuffmancodebits(LameInternalFlags gfc, GrInfo gi) {
        int region1Start;
        int region2Start;
        int bigvalues = gi.big_values;
        if (bigvalues < 0 || bigvalues > 576) {
            throw new AssertionError();
        }
        int i = gi.region0_count + 1;
        if (i < 0) {
            throw new AssertionError();
        }
        if (i >= gfc.scalefac_band.l.length) {
            throw new AssertionError();
        }
        int region1Start2 = gfc.scalefac_band.l[i];
        int i2 = i + gi.region1_count + 1;
        if (i2 < 0) {
            throw new AssertionError();
        }
        if (i2 >= gfc.scalefac_band.l.length) {
            throw new AssertionError();
        }
        int region2Start2 = gfc.scalefac_band.l[i2];
        if (region1Start2 <= bigvalues) {
            region1Start = region1Start2;
        } else {
            region1Start = bigvalues;
        }
        if (region2Start2 <= bigvalues) {
            region2Start = region2Start2;
        } else {
            region2Start = bigvalues;
        }
        int bits = Huffmancode(gfc, gi.table_select[0], 0, region1Start, gi);
        return bits + Huffmancode(gfc, gi.table_select[1], region1Start, region2Start, gi) + Huffmancode(gfc, gi.table_select[2], region2Start, bigvalues, gi);
    }

    private int writeMainData(LameGlobalFlags gfp) {
        int i;
        boolean z;
        int data_bits;
        int data_bits2;
        int tot_bits = 0;
        LameInternalFlags gfc = gfp.internal_flags;
        IIISideInfo l3_side = gfc.l3_side;
        int i2 = 2;
        if (gfp.getMpegVersion() == 1) {
            for (int gr = 0; gr < 2; gr++) {
                for (int ch = 0; ch < gfc.channels_out; ch++) {
                    GrInfo gi = l3_side.tt[gr][ch];
                    int slen1 = Takehiro.slen1_tab[gi.scalefac_compress];
                    int slen2 = Takehiro.slen2_tab[gi.scalefac_compress];
                    int data_bits3 = 0;
                    int sfb = 0;
                    while (sfb < gi.sfbdivide) {
                        if (gi.scalefac[sfb] != -1) {
                            putbits2(gfc, gi.scalefac[sfb], slen1);
                            data_bits3 += slen1;
                        }
                        sfb++;
                    }
                    while (sfb < gi.sfbmax) {
                        if (gi.scalefac[sfb] != -1) {
                            putbits2(gfc, gi.scalefac[sfb], slen2);
                            data_bits3 += slen2;
                        }
                        sfb++;
                    }
                    if (data_bits3 != gi.part2_length) {
                        throw new AssertionError();
                    }
                    if (gi.block_type == 2) {
                        data_bits2 = data_bits3 + ShortHuffmancodebits(gfc, gi);
                    } else {
                        data_bits2 = data_bits3 + LongHuffmancodebits(gfc, gi);
                    }
                    int data_bits4 = data_bits2 + huffman_coder_count1(gfc, gi);
                    if (data_bits4 != gi.part2_3_length + gi.part2_length) {
                        throw new AssertionError();
                    }
                    tot_bits += data_bits4;
                }
            }
        } else {
            int ch2 = 0;
            while (ch2 < gfc.channels_out) {
                GrInfo gi2 = l3_side.tt[0][ch2];
                int scale_bits = 0;
                if (gi2.sfb_partition_table == null) {
                    throw new AssertionError();
                }
                int sfb2 = 0;
                int sfb_partition = 0;
                if (gi2.block_type != i2) {
                    i = i2;
                    z = true;
                    while (sfb_partition < 4) {
                        int sfbs = gi2.sfb_partition_table[sfb_partition];
                        int slen = gi2.slen[sfb_partition];
                        int i3 = 0;
                        while (i3 < sfbs) {
                            putbits2(gfc, Math.max(gi2.scalefac[sfb2], 0), slen);
                            scale_bits += slen;
                            i3++;
                            sfb2++;
                        }
                        sfb_partition++;
                    }
                    data_bits = 0 + LongHuffmancodebits(gfc, gi2);
                } else {
                    for (int i4 = 4; sfb_partition < i4; i4 = 4) {
                        int sfbs2 = gi2.sfb_partition_table[sfb_partition] / 3;
                        int slen3 = gi2.slen[sfb_partition];
                        int i5 = 0;
                        while (i5 < sfbs2) {
                            putbits2(gfc, Math.max(gi2.scalefac[(sfb2 * 3) + 0], 0), slen3);
                            putbits2(gfc, Math.max(gi2.scalefac[(sfb2 * 3) + 1], 0), slen3);
                            putbits2(gfc, Math.max(gi2.scalefac[(sfb2 * 3) + 2], 0), slen3);
                            scale_bits += slen3 * 3;
                            i5++;
                            sfb2++;
                        }
                        sfb_partition++;
                        i2 = 2;
                    }
                    i = i2;
                    z = true;
                    data_bits = 0 + ShortHuffmancodebits(gfc, gi2);
                }
                int data_bits5 = data_bits + huffman_coder_count1(gfc, gi2);
                if (data_bits5 != gi2.part2_3_length) {
                    throw new AssertionError();
                }
                if (scale_bits != gi2.part2_length) {
                    throw new AssertionError();
                }
                tot_bits += scale_bits + data_bits5;
                ch2++;
                i2 = i;
            }
        }
        return tot_bits;
    }

    private int compute_flushbits(LameGlobalFlags gfp, TotalBytes total_bytes_output) {
        LameInternalFlags gfc = gfp.internal_flags;
        int first_ptr = gfc.w_ptr;
        int last_ptr = gfc.h_ptr - 1;
        if (last_ptr == -1) {
            last_ptr = 255;
        }
        int flushbits = gfc.header[last_ptr].write_timing - this.totbit;
        total_bytes_output.total = flushbits;
        if (flushbits >= 0) {
            int remaining_headers = (last_ptr + 1) - first_ptr;
            if (last_ptr < first_ptr) {
                remaining_headers = ((last_ptr + 1) - first_ptr) + 256;
            }
            flushbits -= (remaining_headers * 8) * gfc.sideinfo_len;
        }
        int bitsPerFrame = getframebits(gfp);
        int flushbits2 = flushbits + bitsPerFrame;
        total_bytes_output.total += bitsPerFrame;
        if (total_bytes_output.total % 8 != 0) {
            total_bytes_output.total = (total_bytes_output.total / 8) + 1;
        } else {
            total_bytes_output.total /= 8;
        }
        total_bytes_output.total += this.bufByteIdx + 1;
        if (flushbits2 < 0) {
            System.err.println("strange error flushing buffer ... \n");
        }
        return flushbits2;
    }

    public final void flush_bitstream(LameGlobalFlags gfp) {
        LameInternalFlags gfc = gfp.internal_flags;
        int last_ptr = gfc.h_ptr - 1;
        if (last_ptr == -1) {
            last_ptr = 255;
        }
        IIISideInfo l3_side = gfc.l3_side;
        int flushbits = compute_flushbits(gfp, new TotalBytes());
        if (flushbits < 0) {
            return;
        }
        drain_into_ancillary(gfp, flushbits);
        if (gfc.header[last_ptr].write_timing + getframebits(gfp) != this.totbit) {
            throw new AssertionError();
        }
        gfc.ResvSize = 0;
        l3_side.main_data_begin = 0;
        if (gfc.findReplayGain) {
            float RadioGain = this.ga.GetTitleGain(gfc.rgdata);
            if (!NEQ(RadioGain, -24601.0f)) {
                throw new AssertionError();
            }
            gfc.RadioGain = (int) Math.floor((((double) RadioGain) * 10.0d) + 0.5d);
        }
        if (gfc.findPeakSample) {
            gfc.noclipGainChange = (int) Math.ceil(Math.log10(((double) gfc.PeakSample) / 32767.0d) * 20.0d * 10.0d);
            if (gfc.noclipGainChange > 0) {
                if (EQ(gfp.scale, 1.0f) || EQ(gfp.scale, 0.0f)) {
                    gfc.noclipScale = (float) (Math.floor((32767.0d / ((double) gfc.PeakSample)) * 100.0d) / 100.0d);
                    return;
                } else {
                    gfc.noclipScale = -1.0f;
                    return;
                }
            }
            gfc.noclipScale = -1.0f;
        }
    }

    public final void add_dummy_byte(LameGlobalFlags gfp, int val, int n) {
        LameInternalFlags gfc = gfp.internal_flags;
        while (true) {
            int n2 = n - 1;
            if (n > 0) {
                putbits_noheaders(gfc, val, 8);
                for (int i = 0; i < 256; i++) {
                    gfc.header[i].write_timing += 8;
                }
                n = n2;
            } else {
                return;
            }
        }
    }

    public final int format_bitstream(LameGlobalFlags gfp) {
        LameInternalFlags gfc = gfp.internal_flags;
        IIISideInfo l3_side = gfc.l3_side;
        int bitsPerFrame = getframebits(gfp);
        drain_into_ancillary(gfp, l3_side.resvDrain_pre);
        encodeSideInfo2(gfp, bitsPerFrame);
        int bits = gfc.sideinfo_len * 8;
        int bits2 = bits + writeMainData(gfp);
        drain_into_ancillary(gfp, l3_side.resvDrain_post);
        int bits3 = bits2 + l3_side.resvDrain_post;
        l3_side.main_data_begin += (bitsPerFrame - bits3) / 8;
        if (compute_flushbits(gfp, new TotalBytes()) != gfc.ResvSize) {
            System.err.println("Internal buffer inconsistency. flushbits <> ResvSize");
        }
        if (l3_side.main_data_begin * 8 != gfc.ResvSize) {
            System.err.printf("bit reservoir error: \nl3_side.main_data_begin: %d \nResvoir size:             %d \nresv drain (post)         %d \nresv drain (pre)          %d \nheader and sideinfo:      %d \ndata bits:                %d \ntotal bits:               %d (remainder: %d) \nbitsperframe:             %d \n", Integer.valueOf(l3_side.main_data_begin * 8), Integer.valueOf(gfc.ResvSize), Integer.valueOf(l3_side.resvDrain_post), Integer.valueOf(l3_side.resvDrain_pre), Integer.valueOf(gfc.sideinfo_len * 8), Integer.valueOf((bits3 - l3_side.resvDrain_post) - (gfc.sideinfo_len * 8)), Integer.valueOf(bits3), Integer.valueOf(bits3 % 8), Integer.valueOf(bitsPerFrame));
            System.err.println("This is a fatal error.  It has several possible causes:");
            System.err.println("90%%  LAME compiled with buggy version of gcc using advanced optimizations");
            System.err.println(" 9%%  Your system is overclocked");
            System.err.println(" 1%%  bug in LAME encoding library");
            gfc.ResvSize = l3_side.main_data_begin * 8;
        }
        if (this.totbit % 8 != 0) {
            throw new AssertionError();
        }
        if (this.totbit > 1000000000) {
            for (int i = 0; i < 256; i++) {
                gfc.header[i].write_timing -= this.totbit;
            }
            this.totbit = 0;
        }
        return 0;
    }

    public final int copy_buffer(LameInternalFlags gfc, byte[] buffer, int bufferPos, int size, int mp3data) {
        char c;
        char c2 = 1;
        int minimum = this.bufByteIdx + 1;
        if (minimum <= 0) {
            return 0;
        }
        if (size == 0 || minimum <= size) {
            System.arraycopy(this.buf, 0, buffer, bufferPos, minimum);
            this.bufByteIdx = -1;
            this.bufBitIdx = 0;
            if (mp3data != 0) {
                int[] crc = {gfc.nMusicCRC};
                this.vbr.updateMusicCRC(crc, buffer, bufferPos, minimum);
                gfc.nMusicCRC = crc[0];
                if (minimum > 0) {
                    gfc.VBR_seek_table.nBytesWritten += minimum;
                }
                if (gfc.decode_on_the_fly) {
                    int i = Encoder.POSTDELAY;
                    float[][] pcm_buf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 2, Encoder.POSTDELAY);
                    int mp3_in = minimum;
                    int samples_out = -1;
                    while (samples_out != 0) {
                        MPGLib mPGLib = this.mpg;
                        MPGLib.mpstr_tag mpstr_tagVar = gfc.hip;
                        float[] fArr = pcm_buf[0];
                        float[] fArr2 = pcm_buf[c2];
                        int i2 = i;
                        int[] crc2 = crc;
                        int samples_out2 = mPGLib.hip_decode1_unclipped(mpstr_tagVar, buffer, bufferPos, mp3_in, fArr, fArr2);
                        mp3_in = 0;
                        if (samples_out2 == -1) {
                            samples_out2 = 0;
                        }
                        if (samples_out2 <= 0) {
                            c = 1;
                        } else {
                            if (samples_out2 > i2) {
                                throw new AssertionError();
                            }
                            if (gfc.findPeakSample) {
                                for (int i3 = 0; i3 < samples_out2; i3++) {
                                    if (pcm_buf[0][i3] > gfc.PeakSample) {
                                        gfc.PeakSample = pcm_buf[0][i3];
                                    } else if ((-pcm_buf[0][i3]) > gfc.PeakSample) {
                                        gfc.PeakSample = -pcm_buf[0][i3];
                                    }
                                }
                                char c3 = 1;
                                if (gfc.channels_out > 1) {
                                    int i4 = 0;
                                    while (i4 < samples_out2) {
                                        if (pcm_buf[c3][i4] > gfc.PeakSample) {
                                            gfc.PeakSample = pcm_buf[c3][i4];
                                        } else if ((-pcm_buf[c3][i4]) > gfc.PeakSample) {
                                            gfc.PeakSample = -pcm_buf[c3][i4];
                                        }
                                        i4++;
                                        c3 = 1;
                                    }
                                }
                            }
                            if (gfc.findReplayGain) {
                                c = 1;
                                if (this.ga.AnalyzeSamples(gfc.rgdata, pcm_buf[0], 0, pcm_buf[1], 0, samples_out2, gfc.channels_out) == 0) {
                                    return -6;
                                }
                            } else {
                                c = 1;
                            }
                        }
                        samples_out = samples_out2;
                        i = i2;
                        crc = crc2;
                        c2 = c;
                    }
                }
            }
            return minimum;
        }
        return -1;
    }

    public final void init_bit_stream_w(LameInternalFlags gfc) {
        this.buf = new byte[Lame.LAME_MAXMP3BUFFER];
        gfc.w_ptr = 0;
        gfc.h_ptr = 0;
        gfc.header[gfc.h_ptr].write_timing = 0;
        this.bufByteIdx = -1;
        this.bufBitIdx = 0;
        this.totbit = 0;
    }
}
