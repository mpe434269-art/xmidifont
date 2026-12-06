package net.sourceforge.lame.mpg;

import java.io.PrintStream;
import java.lang.reflect.Array;
import net.duceng.xsynth.Synth;
import net.sourceforge.lame.mp3.LameInternalFlags;

/* JADX INFO: loaded from: classes3.dex */
public class Common {
    private static final int MAX_INPUT_FRAMESIZE = 4096;
    public float[][] muls = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 27, 64);
    public static final int[][][] tabsel_123 = {new int[][]{new int[]{0, 32, 64, 96, Synth.WAH_PROGRAM, 160, 192, 224, 256, 288, LameInternalFlags.BPC, 352, 384, 416, 448}, new int[]{0, 32, 48, 56, 64, 80, 96, 112, Synth.WAH_PROGRAM, 160, 192, 224, 256, LameInternalFlags.BPC, 384}, new int[]{0, 32, 40, 48, 56, 64, 80, 96, 112, Synth.WAH_PROGRAM, 160, 192, 224, 256, LameInternalFlags.BPC}}, new int[][]{new int[]{0, 32, 48, 56, 64, 80, 96, 112, Synth.WAH_PROGRAM, 144, 160, 176, 192, 224, 256}, new int[]{0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, Synth.WAH_PROGRAM, 144, 160}, new int[]{0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, Synth.WAH_PROGRAM, 144, 160}}};
    public static final int[] freqs = {44100, 48000, 32000, 22050, 24000, 16000, 11025, 12000, 8000};
    private static final String[] modes = {"Stereo", "Joint-Stereo", "Dual-Channel", "Single-Channel"};
    private static final String[] layers = {"Unknown", "I", "II", "III"};

    public final boolean head_check(long head, int check_layer) {
        int nLayer = (int) (4 - ((head >> 17) & 3));
        if ((head & 4292870144L) == 4292870144L && nLayer != 4) {
            return ((check_layer > 0 && nLayer != check_layer) || ((head >> 12) & 15) == 15 || ((head >> 10) & 3) == 3 || (head & 3) == 2) ? false : true;
        }
        return false;
    }

    public final int decode_header(Frame fr, long newhead) {
        if ((newhead & 1048576) != 0) {
            fr.lsf = (newhead & 524288) != 0 ? 0 : 1;
            fr.mpeg25 = false;
        } else {
            fr.lsf = 1;
            fr.mpeg25 = true;
        }
        fr.lay = (int) (4 - ((newhead >> 17) & 3));
        if (((newhead >> 10) & 3) == 3) {
            throw new RuntimeException("Stream error");
        }
        if (fr.mpeg25) {
            fr.sampling_frequency = (int) (((newhead >> 10) & 3) + 6);
        } else {
            fr.sampling_frequency = (int) (((newhead >> 10) & 3) + ((long) (fr.lsf * 3)));
        }
        fr.error_protection = ((newhead >> 16) & 1) == 0;
        if (fr.mpeg25) {
            fr.bitrate_index = (int) ((newhead >> 12) & 15);
        }
        fr.bitrate_index = (int) (15 & (newhead >> 12));
        fr.padding = (int) ((newhead >> 9) & 1);
        fr.extension = (int) ((newhead >> 8) & 1);
        fr.mode = (int) ((newhead >> 6) & 3);
        fr.mode_ext = (int) ((newhead >> 4) & 3);
        fr.copyright = (int) ((newhead >> 3) & 1);
        fr.original = (int) ((newhead >> 2) & 1);
        fr.emphasis = (int) (newhead & 3);
        fr.stereo = fr.mode == 3 ? 1 : 2;
        switch (fr.lay) {
            case 1:
                fr.framesize = tabsel_123[fr.lsf][0][fr.bitrate_index] * 12000;
                fr.framesize /= freqs[fr.sampling_frequency];
                fr.framesize = ((fr.framesize + fr.padding) << 2) - 4;
                fr.down_sample = 0;
                fr.down_sample_sblimit = 32 >> fr.down_sample;
                return 1;
            case 2:
                fr.framesize = tabsel_123[fr.lsf][1][fr.bitrate_index] * 144000;
                fr.framesize /= freqs[fr.sampling_frequency];
                fr.framesize += fr.padding - 4;
                fr.down_sample = 0;
                fr.down_sample_sblimit = 32 >> fr.down_sample;
                return 1;
            case 3:
                if (fr.framesize > MAX_INPUT_FRAMESIZE) {
                    System.err.printf("Frame size too big.\n", new Object[0]);
                    fr.framesize = MAX_INPUT_FRAMESIZE;
                    return 0;
                }
                if (fr.bitrate_index != 0) {
                    fr.framesize = tabsel_123[fr.lsf][2][fr.bitrate_index] * 144000;
                    fr.framesize /= freqs[fr.sampling_frequency] << fr.lsf;
                    fr.framesize = (fr.framesize + fr.padding) - 4;
                } else {
                    fr.framesize = 0;
                }
                return 1;
            default:
                System.err.printf("Sorry, layer %d not supported\n", Integer.valueOf(fr.lay));
                return 0;
        }
    }

    public final void print_header(Frame fr) {
        String str;
        PrintStream printStream = System.err;
        if (fr.mpeg25) {
            str = "2.5";
        } else {
            str = fr.lsf != 0 ? "2.0" : "1.0";
        }
        printStream.printf("MPEG %s, Layer: %s, Freq: %d, mode: %s, modext: %d, BPF : %d\n", str, layers[fr.lay], Integer.valueOf(freqs[fr.sampling_frequency]), modes[fr.mode], Integer.valueOf(fr.mode_ext), Integer.valueOf(fr.framesize + 4));
        System.err.printf("Channels: %d, copyright: %s, original: %s, CRC: %s, emphasis: %d.\n", Integer.valueOf(fr.stereo), fr.copyright != 0 ? "Yes" : "No", fr.original != 0 ? "Yes" : "No", fr.error_protection ? "Yes" : "No", Integer.valueOf(fr.emphasis));
        System.err.printf("Bitrate: %d Kbits/s, Extension value: %d\n", Integer.valueOf(tabsel_123[fr.lsf][fr.lay - 1][fr.bitrate_index]), Integer.valueOf(fr.extension));
    }

    public final void print_header_compact(Frame fr) {
        String str;
        PrintStream printStream = System.err;
        if (fr.mpeg25) {
            str = "2.5";
        } else {
            str = fr.lsf != 0 ? "2.0" : "1.0";
        }
        printStream.printf("MPEG %s layer %s, %d kbit/s, %d Hz %s\n", str, layers[fr.lay], Integer.valueOf(tabsel_123[fr.lsf][fr.lay - 1][fr.bitrate_index]), Integer.valueOf(freqs[fr.sampling_frequency]), modes[fr.mode]);
    }

    public final int getbits(MPGLib.mpstr_tag mp, int number_of_bits) {
        if (number_of_bits <= 0 || mp.wordpointer == null) {
            return 0;
        }
        long rval = mp.wordpointer[mp.wordpointerPos + 0] & 255;
        long rval2 = (((((rval << 8) | ((long) (mp.wordpointer[mp.wordpointerPos + 1] & 255))) << 8) | ((long) (mp.wordpointer[mp.wordpointerPos + 2] & 255))) << mp.bitindex) & 16777215;
        mp.bitindex += number_of_bits;
        long rval3 = rval2 >> (24 - number_of_bits);
        mp.wordpointerPos += mp.bitindex >> 3;
        mp.bitindex &= 7;
        return (int) rval3;
    }

    public final int getbits_fast(MPGLib.mpstr_tag mp, int number_of_bits) {
        long rval = mp.wordpointer[mp.wordpointerPos + 0] & 255;
        long rval2 = (((rval << 8) | ((long) (mp.wordpointer[mp.wordpointerPos + 1] & 255))) << mp.bitindex) & 65535;
        mp.bitindex += number_of_bits;
        long rval3 = rval2 >> (16 - number_of_bits);
        mp.wordpointerPos += mp.bitindex >> 3;
        mp.bitindex &= 7;
        return (int) rval3;
    }

    public final int set_pointer(MPGLib.mpstr_tag mp, int backstep) {
        if (mp.fsizeold < 0 && backstep > 0) {
            System.err.printf("hip: Can't step back %d bytes!\n", Integer.valueOf(backstep));
            return -1;
        }
        byte[] bsbufold = mp.bsspace[1 - mp.bsnum];
        mp.wordpointerPos -= backstep;
        if (backstep != 0) {
            System.arraycopy(bsbufold, (mp.fsizeold + 512) - backstep, mp.wordpointer, mp.wordpointerPos, backstep);
        }
        mp.bitindex = 0;
        return 0;
    }
}
