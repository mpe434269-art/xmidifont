package net.sourceforge.lame.mpg;

import java.util.ArrayList;
import net.sourceforge.lame.mp3.VBRTag;
import net.sourceforge.lame.mp3.VBRTagData;

/* JADX INFO: loaded from: classes3.dex */
public class Interface {
    public static final int XING_HEADER_SIZE = 194;
    private VBRTag vbr;
    protected Decode decode = new Decode();
    private Common common = new Common();
    private Layer1 layer1 = new Layer1(this.common, this.decode);
    private Layer2 layer2 = new Layer2(this.common);
    private Layer3 layer3 = new Layer3(this.common);

    interface ISynth {
        int synth_1to1_mono_ptr(MPGLib.mpstr_tag mpstr_tagVar, float[] fArr, int i, float[] fArr2, MPGLib.ProcessedBytes processedBytes);

        int synth_1to1_ptr(MPGLib.mpstr_tag mpstr_tagVar, float[] fArr, int i, int i2, float[] fArr2, MPGLib.ProcessedBytes processedBytes);
    }

    public void setModules(VBRTag v) {
        this.vbr = v;
    }

    MPGLib.mpstr_tag InitMP3() {
        MPGLib.mpstr_tag mp = new MPGLib.mpstr_tag();
        mp.framesize = 0;
        mp.num_frames = 0;
        mp.enc_delay = -1;
        mp.enc_padding = -1;
        mp.vbr_header = false;
        mp.header_parsed = false;
        mp.side_parsed = false;
        mp.data_parsed = false;
        mp.free_format = false;
        mp.old_free_format = false;
        mp.ssize = 0;
        mp.dsize = 0;
        mp.fsizeold = -1;
        mp.bsize = 0;
        mp.list = new ArrayList();
        mp.fr.single = -1;
        mp.bsnum = 0;
        mp.wordpointer = mp.bsspace[mp.bsnum];
        mp.wordpointerPos = 512;
        mp.bitindex = 0;
        mp.synth_bo = 1;
        mp.sync_bitstream = true;
        this.layer3.init_layer3(32);
        this.layer2.init_layer2();
        return mp;
    }

    void ExitMP3(MPGLib.mpstr_tag mp) {
        mp.list.clear();
    }

    MPGLib.buf addbuf(MPGLib.mpstr_tag mp, byte[] buf, int bufPos, int size) {
        MPGLib.buf nbuf = new MPGLib.buf();
        nbuf.pnt = new byte[size];
        nbuf.size = size;
        System.arraycopy(buf, bufPos, nbuf.pnt, 0, size);
        nbuf.pos = 0;
        mp.list.add(nbuf);
        mp.bsize += size;
        return nbuf;
    }

    void remove_buf(MPGLib.mpstr_tag mp) {
        mp.list.remove(0);
    }

    int read_buf_byte(MPGLib.mpstr_tag mp) {
        int pos = mp.list.get(0).pos;
        while (pos >= mp.list.get(0).size) {
            remove_buf(mp);
            if (mp.list.get(0) == null) {
                throw new RuntimeException("hip: Fatal error! tried to read past mp buffer");
            }
            pos = mp.list.get(0).pos;
        }
        int b = mp.list.get(0).pnt[pos] & 255;
        mp.bsize--;
        mp.list.get(0).pos++;
        return b;
    }

    void read_head(MPGLib.mpstr_tag mp) {
        long head = read_buf_byte(mp);
        mp.header = (((((head << 8) | ((long) read_buf_byte(mp))) << 8) | ((long) read_buf_byte(mp))) << 8) | ((long) read_buf_byte(mp));
    }

    void copy_mp(MPGLib.mpstr_tag mp, int size, byte[] ptr, int ptrPos) {
        int nlen;
        int len = 0;
        while (len < size && mp.list.get(0) != null) {
            int blen = mp.list.get(0).size - mp.list.get(0).pos;
            if (size - len <= blen) {
                nlen = size - len;
            } else {
                nlen = blen;
            }
            System.arraycopy(mp.list.get(0).pnt, mp.list.get(0).pos, ptr, ptrPos + len, nlen);
            len += nlen;
            mp.list.get(0).pos += nlen;
            mp.bsize -= nlen;
            if (mp.list.get(0).pos == mp.list.get(0).size) {
                remove_buf(mp);
            }
        }
    }

    int check_vbr_header(MPGLib.mpstr_tag mp, int bytes) {
        int l = 0;
        MPGLib.buf buf = mp.list.get(0);
        byte[] xing = new byte[XING_HEADER_SIZE];
        int pos = buf.pos;
        for (int i = 0; i < bytes; i++) {
            while (pos >= buf.size) {
                l++;
                if (l == mp.list.size()) {
                    return -1;
                }
                buf = mp.list.get(l);
                pos = buf.pos;
            }
            pos++;
        }
        for (int i2 = 0; i2 < 194; i2++) {
            while (pos >= buf.size) {
                l++;
                if (l == mp.list.size()) {
                    return -1;
                }
                buf = mp.list.get(l);
                pos = buf.pos;
            }
            xing[i2] = buf.pnt[pos];
            pos++;
        }
        VBRTagData pTagData = this.vbr.getVbrTag(xing);
        mp.vbr_header = pTagData != null;
        if (!mp.vbr_header) {
            return 0;
        }
        mp.num_frames = pTagData.frames;
        mp.enc_delay = pTagData.encDelay;
        mp.enc_padding = pTagData.encPadding;
        if (pTagData.headersize < 1) {
            return 1;
        }
        return pTagData.headersize;
    }

    int sync_buffer(MPGLib.mpstr_tag mp, boolean free_match) {
        int lsf;
        boolean mpeg25;
        int sampling_frequency;
        MPGLib.mpstr_tag mpstr_tagVar = mp;
        int i = 0;
        int[] b = {0, 0, 0, 0};
        int l = 0;
        if (mpstr_tagVar.list.size() == 0) {
            return -1;
        }
        MPGLib.buf buf = mpstr_tagVar.list.get(0);
        int pos = buf.pos;
        int i2 = 0;
        while (i2 < mpstr_tagVar.bsize) {
            b[i] = b[1];
            int i3 = 2;
            b[1] = b[2];
            b[2] = b[3];
            while (pos >= buf.size) {
                l++;
                buf = mpstr_tagVar.list.get(l);
                pos = buf.pos;
            }
            b[3] = buf.pnt[pos] & 255;
            int pos2 = pos + 1;
            if (i2 >= 3) {
                Frame fr = mpstr_tagVar.fr;
                long head = ((((((long) b[1]) | (((long) b[i]) << 8)) << 8) | ((long) b[2])) << 8) | ((long) b[3]);
                boolean h = this.common.head_check(head, fr.lay);
                if (h && free_match) {
                    if ((1048576 & head) != 0) {
                        lsf = (524288 & head) != 0 ? i : 1;
                        mpeg25 = false;
                    } else {
                        lsf = 1;
                        mpeg25 = true;
                    }
                    int mode = (int) ((head >> 6) & 3);
                    if (mode == 3) {
                        i3 = 1;
                    }
                    int stereo = i3;
                    if (mpeg25) {
                        sampling_frequency = (int) (((head >> 10) & 3) + 6);
                    } else {
                        sampling_frequency = (int) (((head >> 10) & 3) + ((long) (lsf * 3)));
                    }
                    h = stereo == fr.stereo && lsf == fr.lsf && mpeg25 == fr.mpeg25 && sampling_frequency == fr.sampling_frequency;
                }
                if (h) {
                    return i2 - 3;
                }
            } else {
                b = b;
            }
            i2++;
            mpstr_tagVar = mp;
            pos = pos2;
            b = b;
            i = 0;
        }
        return -1;
    }

    int audiodata_precedesframes(MPGLib.mpstr_tag mp) {
        if (mp.fr.lay == 3) {
            return this.layer3.layer3_audiodata_precedesframes(mp);
        }
        return 0;
    }

    int decodeMP3_clipchoice(MPGLib.mpstr_tag mp, byte[] in, int inPos, int isize, float[] out, MPGLib.ProcessedBytes done, ISynth synth) {
        int bytes;
        if (in != null && isize != 0 && addbuf(mp, in, inPos, isize) == null) {
            return -1;
        }
        if (!mp.header_parsed) {
            if (mp.fsizeold == -1 || mp.sync_bitstream) {
                mp.sync_bitstream = false;
                bytes = sync_buffer(mp, false);
                if (mp.bsize < bytes + XING_HEADER_SIZE) {
                    return 1;
                }
                int vbrbytes = check_vbr_header(mp, bytes);
                if (mp.vbr_header) {
                    if (bytes + vbrbytes > mp.bsize) {
                        return 1;
                    }
                    for (int i = 0; i < vbrbytes + bytes; i++) {
                        read_buf_byte(mp);
                    }
                    return 1;
                }
            } else {
                bytes = sync_buffer(mp, true);
            }
            if (bytes < 0) {
                return 1;
            }
            if (bytes > 0) {
                System.err.printf("hip: bitstream problem, resyncing skipping %d bytes...\n", Integer.valueOf(bytes));
                mp.old_free_format = false;
                mp.sync_bitstream = true;
                int size = mp.wordpointerPos - 512;
                if (size > 2880) {
                    System.err.printf("hip: wordpointer trashed.  size=%i (%i)  bytes=%i \n", Integer.valueOf(size), 2880, Integer.valueOf(bytes));
                    size = 0;
                    mp.wordpointer = mp.bsspace[mp.bsnum];
                    mp.wordpointerPos = 512;
                }
                for (int i2 = (size + bytes) - 2880; i2 > 0; i2--) {
                    bytes--;
                    read_buf_byte(mp);
                }
                copy_mp(mp, bytes, mp.wordpointer, mp.wordpointerPos);
                mp.fsizeold += bytes;
            }
            read_head(mp);
            this.common.decode_header(mp.fr, mp.header);
            mp.header_parsed = true;
            mp.framesize = mp.fr.framesize;
            mp.free_format = mp.framesize == 0;
            if (mp.fr.lsf != 0) {
                mp.ssize = mp.fr.stereo == 1 ? 9 : 17;
            } else {
                mp.ssize = mp.fr.stereo != 1 ? 32 : 17;
            }
            if (mp.fr.error_protection) {
                mp.ssize += 2;
            }
            mp.bsnum = 1 - mp.bsnum;
            mp.wordpointer = mp.bsspace[mp.bsnum];
            mp.wordpointerPos = 512;
            mp.bitindex = 0;
            if (mp.fsizeold == -1) {
                return 1;
            }
        }
        if (!mp.side_parsed) {
            if (mp.fr.lay == 3) {
                if (mp.bsize < mp.ssize) {
                    return 1;
                }
                copy_mp(mp, mp.ssize, mp.wordpointer, mp.wordpointerPos);
                if (mp.fr.error_protection) {
                    this.common.getbits(mp, 16);
                }
                int bits = this.layer3.do_layer3_sideinfo(mp);
                if (bits < 0) {
                    bits = 0;
                }
                mp.dsize = (bits + 7) / 8;
            } else {
                if (mp.fr.framesize > mp.bsize) {
                    return 1;
                }
                mp.dsize = mp.fr.framesize;
                mp.ssize = 0;
            }
            mp.side_parsed = true;
        }
        int iret = 1;
        if (!mp.data_parsed) {
            if (mp.dsize > mp.bsize) {
                return 1;
            }
            copy_mp(mp, mp.dsize, mp.wordpointer, mp.wordpointerPos);
            done.pb = 0;
            switch (mp.fr.lay) {
                case 1:
                    if (mp.fr.error_protection) {
                        this.common.getbits(mp, 16);
                    }
                    this.layer1.do_layer1(mp, out, done);
                    break;
                case 2:
                    if (mp.fr.error_protection) {
                        this.common.getbits(mp, 16);
                    }
                    this.layer2.do_layer2(mp, out, done, synth);
                    break;
                case 3:
                    this.layer3.do_layer3(mp, out, done, synth);
                    break;
                default:
                    System.err.printf("hip: invalid layer %d\n", Integer.valueOf(mp.fr.lay));
                    break;
            }
            mp.wordpointer = mp.bsspace[mp.bsnum];
            mp.wordpointerPos = mp.ssize + 512 + mp.dsize;
            mp.data_parsed = true;
            iret = 0;
        }
        if (mp.free_format) {
            if (mp.old_free_format) {
                mp.framesize = mp.fsizeold_nopadding + mp.fr.padding;
            } else {
                int bytes2 = sync_buffer(mp, true);
                if (bytes2 < 0) {
                    return iret;
                }
                mp.framesize = mp.ssize + bytes2 + mp.dsize;
                mp.fsizeold_nopadding = mp.framesize - mp.fr.padding;
            }
        }
        int bytes3 = mp.framesize - (mp.ssize + mp.dsize);
        if (bytes3 > mp.bsize) {
            return iret;
        }
        if (bytes3 > 0) {
            copy_mp(mp, bytes3, mp.wordpointer, mp.wordpointerPos);
            mp.wordpointerPos += bytes3;
            if (mp.wordpointerPos - 512 > 2880) {
                System.err.printf("hip: fatal error.  MAXFRAMESIZE not large enough.\n", new Object[0]);
            }
        }
        mp.fsizeold = mp.framesize;
        mp.old_free_format = mp.free_format;
        mp.framesize = 0;
        mp.header_parsed = false;
        mp.side_parsed = false;
        mp.data_parsed = false;
        return iret;
    }

    int decodeMP3(MPGLib.mpstr_tag mp, byte[] in, int bufferPos, int isize, float[] out, int osize, MPGLib.ProcessedBytes done) {
        if (osize < 2304) {
            System.err.printf("hip: Insufficient memory for decoding buffer %d\n", Integer.valueOf(osize));
            return -1;
        }
        ISynth synth = new ISynth() { // from class: net.sourceforge.lame.mpg.Interface.1
            @Override // net.sourceforge.lame.mpg.Interface.ISynth
            public int synth_1to1_mono_ptr(MPGLib.mpstr_tag mp2, float[] in2, int inPos, float[] out2, MPGLib.ProcessedBytes p) {
                return Interface.this.decode.synth1to1mono(mp2, in2, inPos, out2, p);
            }

            @Override // net.sourceforge.lame.mpg.Interface.ISynth
            public int synth_1to1_ptr(MPGLib.mpstr_tag mp2, float[] in2, int inPos, int i, float[] out2, MPGLib.ProcessedBytes p) {
                return Interface.this.decode.synth_1to1(mp2, in2, inPos, i, out2, p);
            }
        };
        return decodeMP3_clipchoice(mp, in, bufferPos, isize, out, done, synth);
    }

    int decodeMP3_unclipped(MPGLib.mpstr_tag mp, byte[] in, int bufferPos, int isize, float[] out, int osize, MPGLib.ProcessedBytes done) {
        if (osize < 2304) {
            System.err.printf("hip: out space too small for unclipped mode\n", new Object[0]);
            return -1;
        }
        ISynth synth = new ISynth() { // from class: net.sourceforge.lame.mpg.Interface.2
            @Override // net.sourceforge.lame.mpg.Interface.ISynth
            public int synth_1to1_mono_ptr(MPGLib.mpstr_tag mp2, float[] in2, int inPos, float[] out2, MPGLib.ProcessedBytes p) {
                Interface.this.decode.synth1to1monoUnclipped(mp2, in2, inPos, out2, p);
                return 0;
            }

            @Override // net.sourceforge.lame.mpg.Interface.ISynth
            public int synth_1to1_ptr(MPGLib.mpstr_tag mp2, float[] in2, int inPos, int i, float[] out2, MPGLib.ProcessedBytes p) {
                Interface.this.decode.synth_1to1_unclipped(mp2, in2, inPos, i, out2, p);
                return 0;
            }
        };
        return decodeMP3_clipchoice(mp, in, bufferPos, isize, out, done, synth);
    }
}
