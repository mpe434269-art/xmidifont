package net.sourceforge.lame.mp3;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Scanner;

/* JADX INFO: loaded from: classes8.dex */
public class Parse {
    private static boolean INTERNAL_OPTS = false;
    public boolean brhist;
    public boolean disable_wav_header;
    public boolean embedded;
    ID3Tag id3;
    private boolean ignore_tag_errors;
    private GetAudio.SoundFileFormat inputFormat;
    public int mp3_delay;
    public boolean mp3_delay_set;
    Presets pre;
    public boolean print_clipping_info;
    public int silent;
    public float update_interval;
    public boolean swapbytes = false;
    public boolean in_signed = true;
    public ByteOrder in_endian = ByteOrder.LITTLE_ENDIAN;
    public int in_bitwidth = 16;
    private Usage usage = new Usage();
    private Version version = new Version();
    private MP3Data mp3InputData = new MP3Data();

    private enum ID3TAG_MODE {
        ID3TAG_MODE_DEFAULT,
        ID3TAG_MODE_V1_ONLY,
        ID3TAG_MODE_V2_ONLY
    }

    public static class NoGap {
        int num_nogap;
    }

    private enum TextEncoding {
        TENC_RAW,
        TENC_LATIN1,
        TENC_UCS2
    }

    public final void setModules(ID3Tag id32, Presets pre2) {
        this.id3 = id32;
        this.pre = pre2;
    }

    public GetAudio.SoundFileFormat getInputFormat() {
        return this.inputFormat;
    }

    public void setInputFormat(GetAudio.SoundFileFormat inputFormat) {
        this.inputFormat = inputFormat;
    }

    public MP3Data getMp3InputData() {
        return this.mp3InputData;
    }

    public void setMp3InputData(MP3Data mp3InputData) {
        this.mp3InputData = mp3InputData;
    }

    private boolean set_id3tag(LameGlobalFlags gfp, int type, String str) {
        switch (type) {
            case 97:
                this.id3.id3tag_set_artist(gfp, str);
                break;
            case 99:
                this.id3.id3tag_set_comment(gfp, str);
                break;
            case 103:
                this.id3.id3tag_set_genre(gfp, str);
                break;
            case 108:
                this.id3.id3tag_set_album(gfp, str);
                break;
            case 110:
                this.id3.id3tag_set_track(gfp, str);
                break;
            case QuantizePVT.Q_MAX2 /* 116 */:
                this.id3.id3tag_set_title(gfp, str);
                break;
            case 118:
                this.id3.id3tag_set_fieldvalue(gfp, str);
                break;
            case 121:
                this.id3.id3tag_set_year(gfp, str);
                break;
        }
        return false;
    }

    private boolean set_id3v2tag(LameGlobalFlags gfp, int type, String str) {
        switch (type) {
            case 97:
                this.id3.id3tag_set_textinfo_ucs2(gfp, "TPE1", str);
                break;
            case 99:
                this.id3.id3tag_set_comment(gfp, null, null, str, 0);
                break;
            case 103:
                this.id3.id3tag_set_textinfo_ucs2(gfp, "TCON", str);
                break;
            case 108:
                this.id3.id3tag_set_textinfo_ucs2(gfp, "TALB", str);
                break;
            case 110:
                this.id3.id3tag_set_textinfo_ucs2(gfp, "TRCK", str);
                break;
            case QuantizePVT.Q_MAX2 /* 116 */:
                this.id3.id3tag_set_textinfo_ucs2(gfp, "TIT2", str);
                break;
        }
        return false;
    }

    private boolean id3_tag(LameGlobalFlags gfp, int type, TextEncoding enc, String str) {
        switch (enc.ordinal()) {
        }
        switch (enc.ordinal()) {
            case 2:
                boolean result = set_id3v2tag(gfp, type, str);
                return result;
            default:
                boolean result2 = set_id3tag(gfp, type, str);
                return result2;
        }
    }

    private int presets_set(LameGlobalFlags gfp, int fast, int cbr, String preset_name, String ProgramName) {
        int mono = 0;
        if (preset_name.equals("help") && fast < 1 && cbr < 1) {
            System.out.println(this.version.getVersion());
            System.out.println();
            this.usage.printPresets(System.out);
            return -1;
        }
        if (preset_name.equals("phone")) {
            preset_name = "16";
            mono = 1;
        }
        if (preset_name.equals("phon+") || preset_name.equals("lw") || preset_name.equals("mw-eu") || preset_name.equals("sw")) {
            preset_name = "24";
            mono = 1;
        }
        if (preset_name.equals("mw-us")) {
            preset_name = "40";
            mono = 1;
        }
        if (preset_name.equals("voice")) {
            preset_name = "56";
            mono = 1;
        }
        if (preset_name.equals("fm")) {
            preset_name = "112";
        }
        if (preset_name.equals("radio") || preset_name.equals("tape")) {
            preset_name = "112";
        }
        if (preset_name.equals("hifi")) {
            preset_name = "160";
        }
        if (preset_name.equals("cd")) {
            preset_name = "192";
        }
        if (preset_name.equals("studio")) {
            preset_name = "256";
        }
        if (preset_name.equals("medium")) {
            this.pre.lame_set_VBR_q(gfp, 4);
            if (fast > 0) {
                gfp.setVBR(VbrMode.vbr_mtrh);
            } else {
                gfp.setVBR(VbrMode.vbr_rh);
            }
            return 0;
        }
        if (preset_name.equals("standard")) {
            this.pre.lame_set_VBR_q(gfp, 2);
            if (fast > 0) {
                gfp.setVBR(VbrMode.vbr_mtrh);
            } else {
                gfp.setVBR(VbrMode.vbr_rh);
            }
            return 0;
        }
        if (preset_name.equals("extreme")) {
            this.pre.lame_set_VBR_q(gfp, 0);
            if (fast > 0) {
                gfp.setVBR(VbrMode.vbr_mtrh);
            } else {
                gfp.setVBR(VbrMode.vbr_rh);
            }
            return 0;
        }
        if (preset_name.equals("insane") && fast < 1) {
            gfp.preset = Lame.INSANE;
            this.pre.apply_preset(gfp, Lame.INSANE, 1);
            return 0;
        }
        if (Integer.valueOf(preset_name).intValue() > 0 && fast < 1) {
            if (Integer.valueOf(preset_name).intValue() >= 8 && Integer.valueOf(preset_name).intValue() <= 320) {
                gfp.preset = Integer.valueOf(preset_name).intValue();
                this.pre.apply_preset(gfp, Integer.valueOf(preset_name).intValue(), 1);
                if (cbr == 1) {
                    gfp.setVBR(VbrMode.vbr_off);
                }
                if (mono == 1) {
                    gfp.setMode(MPEGMode.MONO);
                }
                return 0;
            }
            System.err.println(this.version.getVersion());
            System.err.println();
            System.err.printf("Error: The bitrate specified is out of the valid range for this preset\n\nWhen using this mode you must enter a value between \"32\" and \"320\"\n\nFor further information try: \"%s --preset help\"\n", ProgramName);
            return -1;
        }
        System.err.println(this.version.getVersion());
        System.err.println();
        System.err.printf("Error: You did not enter a valid profile and/or options with --preset\n\nAvailable profiles are:\n\n   <fast>        medium\n   <fast>        standard\n   <fast>        extreme\n                 insane\n          <cbr> (ABR Mode) - The ABR Mode is implied. To use it,\n                             simply specify a bitrate. For example:\n                             \"--preset 185\" activates this\n                             preset and uses 185 as an average kbps.\n\n", new Object[0]);
        System.err.printf("    Some examples:\n\n or \"%s --preset fast standard <input file> <output file>\"\n or \"%s --preset cbr 192 <input file> <output file>\"\n or \"%s --preset 172 <input file> <output file>\"\n or \"%s --preset extreme <input file> <output file>\"\n\nFor further information try: \"%s --preset help\"\n", ProgramName, ProgramName, ProgramName, ProgramName, ProgramName);
        return -1;
    }

    private GetAudio.SoundFileFormat filename_to_type(String FileName) {
        int len = FileName.length();
        if (len < 4) {
            return GetAudio.SoundFileFormat.sf_unknown;
        }
        String FileName2 = FileName.substring(len - 4);
        if (FileName2.equalsIgnoreCase(".mpg")) {
            return GetAudio.SoundFileFormat.sf_mp123;
        }
        if (FileName2.equalsIgnoreCase(".mp1")) {
            return GetAudio.SoundFileFormat.sf_mp123;
        }
        if (FileName2.equalsIgnoreCase(".mp2")) {
            return GetAudio.SoundFileFormat.sf_mp123;
        }
        if (FileName2.equalsIgnoreCase(".mp3")) {
            return GetAudio.SoundFileFormat.sf_mp123;
        }
        if (FileName2.equalsIgnoreCase(".wav")) {
            return GetAudio.SoundFileFormat.sf_wave;
        }
        if (FileName2.equalsIgnoreCase(".aif")) {
            return GetAudio.SoundFileFormat.sf_aiff;
        }
        if (FileName2.equalsIgnoreCase(".raw")) {
            return GetAudio.SoundFileFormat.sf_raw;
        }
        if (FileName2.equalsIgnoreCase(".ogg")) {
            return GetAudio.SoundFileFormat.sf_ogg;
        }
        return GetAudio.SoundFileFormat.sf_unknown;
    }

    private int resample_rate(double freq) {
        if (freq >= 1000.0d) {
            freq *= 0.001d;
        }
        switch ((int) freq) {
            case 8:
                return 8000;
            case 11:
                return 11025;
            case 12:
                return 12000;
            case 16:
                return 16000;
            case Encoder.SBMAX_l /* 22 */:
                return 22050;
            case 24:
                return 24000;
            case 32:
                return 32000;
            case 44:
                return 44100;
            case Encoder.MDCTDELAY /* 48 */:
                return 48000;
            default:
                System.err.printf("Illegal resample frequency: %.3f kHz\n", Double.valueOf(freq));
                return 0;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private int set_id3_albumart(LameGlobalFlags gfp, String file_name) {
        int ret;
        IOException e;
        if (file_name == null) {
            return 0;
        }
        try {
            RandomAccessFile fpi = new RandomAccessFile(file_name, "r");
            try {
                int size = (int) (fpi.length() & 2147483647L);
                byte[] albumart = new byte[size];
                fpi.readFully(albumart);
                ret = this.id3.id3tag_set_albumart(gfp, albumart, size) ? 0 : 4;
                try {
                    fpi.close();
                } catch (IOException e2) {
                    e = e2;
                    e.printStackTrace();
                }
            } catch (IOException e3) {
                ret = 3;
                try {
                    fpi.close();
                } catch (IOException e4) {
                    e = e4;
                    e.printStackTrace();
                }
            } catch (Throwable th) {
                try {
                    fpi.close();
                } catch (IOException e5) {
                    e5.printStackTrace();
                }
                throw th;
            }
        } catch (FileNotFoundException e6) {
            ret = 1;
        }
        switch (ret) {
            case 1:
                System.err.printf("Could not find: '%s'.\n", file_name);
                return ret;
            case 2:
                System.err.printf("Insufficient memory for reading the albumart.\n", new Object[0]);
                return ret;
            case 3:
                System.err.printf("Read error: '%s'.\n", file_name);
                return ret;
            case 4:
                System.err.printf("Unsupported image: '%s'.\nSpecify JPEG/PNG/GIF image (128KB maximum)\n", file_name);
                return ret;
            default:
                return ret;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r1v26 */
    /* JADX WARN: Type inference failed for: r1v5 */
    /* JADX WARN: Type inference failed for: r1v6, types: [boolean, int] */
    public int parse_args(LameGlobalFlags gfp, ArrayList<String> argv, StringBuilder inPath, StringBuilder outPath, String[] nogap_inPath, NoGap ng) {
        // La app no usa la linea de comandos de LAME; solo el codificador (Mp3Encoder). El analizador de argumentos descompilado no era valido.
        return -1;
    }
}
