package net.sourceforge.lame.mp3;

import java.nio.charset.Charset;
import java.util.Arrays;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes8.dex */
public class ID3Tag {
    private static final int ADD_V2_FLAG = 2;
    private static final int CHANGED_FLAG = 1;
    private static final int GENRE_INDEX_OTHER = 12;
    private static final int GENRE_NUM_UNKNOWN = 255;
    private static final int PAD_V2_FLAG = 32;
    private static final int V1_ONLY_FLAG = 4;
    private static final int V2_ONLY_FLAG = 8;
    private static final String mime_gif = "image/gif";
    private static final String mime_jpeg = "image/jpeg";
    private static final String mime_png = "image/png";
    BitStream bits;
    private Version version = new Version();
    private static final String[] genre_names = {"Blues", "Classic Rock", "Country", "Dance", "Disco", "Funk", "Grunge", "Hip-Hop", "Jazz", "Metal", "New Age", "Oldies", "Other", "Pop", "R&B", "Rap", "Reggae", "Rock", "Techno", "Industrial", "Alternative", "Ska", "Death Metal", "Pranks", "Soundtrack", "Euro-Techno", "Ambient", "Trip-Hop", "Vocal", "Jazz+Funk", "Fusion", "Trance", "Classical", "Instrumental", "Acid", "House", "Game", "Sound Clip", "Gospel", "Noise", "Alternative Rock", "Bass", "Soul", "Punk", "Space", "Meditative", "Instrumental Pop", "Instrumental Rock", "Ethnic", "Gothic", "Darkwave", "Techno-Industrial", "Electronic", "Pop-Folk", "Eurodance", "Dream", "Southern Rock", "Comedy", "Cult", "Gangsta", "Top 40", "Christian Rap", "Pop/Funk", "Jungle", "Native US", "Cabaret", "New Wave", "Psychedelic", "Rave", "Showtunes", "Trailer", "Lo-Fi", "Tribal", "Acid Punk", "Acid Jazz", "Polka", "Retro", "Musical", "Rock & Roll", "Hard Rock", "Folk", "Folk-Rock", "National Folk", "Swing", "Fast Fusion", "Bebob", "Latin", "Revival", "Celtic", "Bluegrass", "Avantgarde", "Gothic Rock", "Progressive Rock", "Psychedelic Rock", "Symphonic Rock", "Slow Rock", "Big Band", "Chorus", "Easy Listening", "Acoustic", "Humour", "Speech", "Chanson", "Opera", "Chamber Music", "Sonata", "Symphony", "Booty Bass", "Primus", "Porn Groove", "Satire", "Slow Jam", "Club", "Tango", "Samba", "Folklore", "Ballad", "Power Ballad", "Rhythmic Soul", "Freestyle", "Duet", "Punk Rock", "Drum Solo", "A Cappella", "Euro-House", "Dance Hall", "Goa", "Drum & Bass", "Club-House", "Hardcore", "Terror", "Indie", "BritPop", "Negerpunk", "Polsk Punk", "Beat", "Christian Gangsta", "Heavy Metal", "Black Metal", "Crossover", "Contemporary Christian", "Christian Rock", "Merengue", "Salsa", "Thrash Metal", "Anime", "JPop", "SynthPop"};
    private static final int SPACE_V1_FLAG = 16;
    private static final int[] genre_alpha_map = {123, 34, 74, 73, 99, 20, 40, 26, 145, 90, QuantizePVT.Q_MAX2, 41, 135, 85, 96, 138, 89, 0, 107, 132, 65, 88, 104, 102, 97, 136, 61, 141, 32, 1, 112, Synth.WAH_PROGRAM, 57, 140, 2, 139, 58, 3, 125, 50, 22, 4, 55, 127, 122, 120, 98, 52, 48, 54, 124, 25, 84, 80, 115, 81, 119, 5, 30, 36, 59, 126, 38, 49, 91, 6, 129, 79, 137, 7, 35, 100, 131, 19, 33, 46, 47, 8, 29, 146, 63, 86, 71, 45, 142, 9, 77, 82, 64, 133, 10, 66, 39, 11, 103, 12, 75, 134, 13, 53, 62, 109, 117, 23, 108, 92, 67, 93, 43, 121, 15, 68, 14, SPACE_V1_FLAG, 76, 87, 118, 17, 78, 143, 114, 110, 69, 21, 111, 95, 105, 42, 37, 24, 56, 44, 101, 83, 94, 106, 147, 113, 18, 51, 130, 144, 60, 70, 31, 72, 27, 28};
    private static final int ID_TITLE = FRAME_ID('T', 'I', 'T', '2');
    private static final int ID_ARTIST = FRAME_ID('T', 'P', 'E', '1');
    private static final int ID_ALBUM = FRAME_ID('T', 'A', 'L', 'B');
    private static final int ID_GENRE = FRAME_ID('T', 'C', 'O', 'N');
    private static final int ID_ENCODER = FRAME_ID('T', 'S', 'S', 'E');
    private static final int ID_PLAYLENGTH = FRAME_ID('T', 'L', 'E', 'N');
    private static final int ID_COMMENT = FRAME_ID('C', 'O', 'M', 'M');
    private static final int ID_DATE = FRAME_ID('T', 'D', 'A', 'T');
    private static final int ID_TIME = FRAME_ID('T', 'I', 'M', 'E');
    private static final int ID_TPOS = FRAME_ID('T', 'P', 'O', 'S');
    private static final int ID_TRACK = FRAME_ID('T', 'R', 'C', 'K');
    private static final int ID_YEAR = FRAME_ID('T', 'Y', 'E', 'R');
    private static final int ID_TXXX = FRAME_ID('T', 'X', 'X', 'X');
    private static final int ID_WXXX = FRAME_ID('W', 'X', 'X', 'X');
    private static final int ID_SYLT = FRAME_ID('S', 'Y', 'L', 'T');
    private static final int ID_APIC = FRAME_ID('A', 'P', 'I', 'C');
    private static final int ID_GEOB = FRAME_ID('G', 'E', 'O', 'B');
    private static final int ID_PCNT = FRAME_ID('P', 'C', 'N', 'T');
    private static final int ID_AENC = FRAME_ID('A', 'E', 'N', 'C');
    private static final int ID_LINK = FRAME_ID('L', 'I', 'N', 'K');
    private static final int ID_ENCR = FRAME_ID('E', 'N', 'C', 'R');
    private static final int ID_GRID = FRAME_ID('G', 'R', 'I', 'D');
    private static final int ID_PRIV = FRAME_ID('P', 'R', 'I', 'V');
    private static final Charset ASCII = Charset.forName("US-ASCII");

    enum MimeType {
        MIMETYPE_NONE,
        MIMETYPE_JPEG,
        MIMETYPE_PNG,
        MIMETYPE_GIF
    }

    private static int FRAME_ID(char a, char b, char c, char d) {
        return ((a & 255) << 24) | ((b & 255) << SPACE_V1_FLAG) | ((c & 255) << 8) | ((d & 255) << 0);
    }

    public final void setModules(BitStream bits) {
        this.bits = bits;
    }

    private void copyV1ToV2(LameGlobalFlags gfp, int frame_id, String s) {
        LameInternalFlags gfc = gfp.internal_flags;
        int flags = gfc.tag_spec.flags;
        id3v2_add_latin1(gfp, frame_id, null, null, s);
        gfc.tag_spec.flags = flags;
    }

    private void id3v2AddLameVersion(LameGlobalFlags gfp) {
        copyV1ToV2(gfp, ID_ENCODER, this.version.getVersion());
    }

    private void id3v2AddAudioDuration(LameGlobalFlags gfp) {
        long playlength_ms;
        if (gfp.num_samples != -1) {
            double ms = (((double) gfp.num_samples) * 1000.0d) / ((double) gfp.getInSampleRate());
            if (ms > 2.147483647E9d) {
                playlength_ms = (long) 2.147483647E9d;
            } else if (ms < 0.0d) {
                playlength_ms = 0;
            } else {
                playlength_ms = (long) ms;
            }
            String buffer = String.format("%d", Long.valueOf(playlength_ms));
            copyV1ToV2(gfp, ID_PLAYLENGTH, buffer);
        }
    }

    public final void id3tag_genre_list(GenreListHandler handler) {
        if (handler != null) {
            for (int i = 0; i < genre_names.length; i++) {
                if (i < genre_alpha_map.length) {
                    int j = genre_alpha_map[i];
                    handler.genre_list_handler(j, genre_names[j]);
                }
            }
        }
    }

    public final void init(LameGlobalFlags gfp) {
        LameInternalFlags gfc = gfp.internal_flags;
        gfc.tag_spec = new ID3TagSpec();
        gfc.tag_spec.genre_id3v1 = GENRE_NUM_UNKNOWN;
        gfc.tag_spec.padding_size = Synth.WAH_PROGRAM;
        id3v2AddLameVersion(gfp);
    }

    public final void id3tag_add_v2(LameGlobalFlags gfp) {
        LameInternalFlags gfc = gfp.internal_flags;
        gfc.tag_spec.flags &= -5;
        gfc.tag_spec.flags |= 2;
    }

    public final void id3tag_v1_only(LameGlobalFlags gfp) {
        LameInternalFlags gfc = gfp.internal_flags;
        gfc.tag_spec.flags &= -11;
        gfc.tag_spec.flags |= 4;
    }

    public final void id3tag_v2_only(LameGlobalFlags gfp) {
        LameInternalFlags gfc = gfp.internal_flags;
        gfc.tag_spec.flags &= -5;
        gfc.tag_spec.flags |= 8;
    }

    public final void id3tag_space_v1(LameGlobalFlags gfp) {
        LameInternalFlags gfc = gfp.internal_flags;
        gfc.tag_spec.flags &= -9;
        gfc.tag_spec.flags |= SPACE_V1_FLAG;
    }

    public final void id3tag_pad_v2(LameGlobalFlags gfp) {
        id3tag_set_pad(gfp, Synth.WAH_PROGRAM);
    }

    public final void id3tag_set_pad(LameGlobalFlags gfp, int n) {
        LameInternalFlags gfc = gfp.internal_flags;
        gfc.tag_spec.flags &= -5;
        gfc.tag_spec.flags |= 32;
        gfc.tag_spec.flags |= 2;
        gfc.tag_spec.padding_size = n;
    }

    public final boolean id3tag_set_albumart(LameGlobalFlags gfp, byte[] image, int size) {
        MimeType mimetype;
        MimeType mimeType = MimeType.MIMETYPE_NONE;
        LameInternalFlags gfc = gfp.internal_flags;
        if (131072 < size) {
            return false;
        }
        if (2 >= size || image[0] != -1 || image[1] != -40) {
            if (4 < size && image[0] == 137 && new String(image, 1, 3, ASCII).startsWith("PNG")) {
                mimetype = MimeType.MIMETYPE_PNG;
            } else {
                if (4 >= size || !new String(image, 1, 3, ASCII).startsWith("GIF8")) {
                    return false;
                }
                mimetype = MimeType.MIMETYPE_GIF;
            }
        } else {
            mimetype = MimeType.MIMETYPE_JPEG;
        }
        if (gfc.tag_spec.albumart != null) {
            gfc.tag_spec.albumart = null;
            gfc.tag_spec.albumart_size = 0;
            gfc.tag_spec.albumart_mimetype = MimeType.MIMETYPE_NONE;
        }
        if (size < 1) {
            return true;
        }
        gfc.tag_spec.albumart = new byte[size];
        if (gfc.tag_spec.albumart != null) {
            System.arraycopy(image, 0, gfc.tag_spec.albumart, 0, size);
            gfc.tag_spec.albumart_size = size;
            gfc.tag_spec.albumart_mimetype = mimetype;
            gfc.tag_spec.flags |= 1;
            id3tag_add_v2(gfp);
        }
        return true;
    }

    private int set_4_byte_value(byte[] bytes, int bytesPos, int value) {
        for (int i = 3; i >= 0; i--) {
            bytes[bytesPos + i] = (byte) (value & GENRE_NUM_UNKNOWN);
            value >>= 8;
        }
        return bytesPos + 4;
    }

    private int toID3v2TagId(String s) {
        int x = 0;
        if (s == null) {
            return 0;
        }
        for (int i = 0; i < 4 && i < s.length(); i++) {
            char c = s.charAt(i);
            int u = c & 255;
            x = (x << 8) | u;
            if ((c < 'A' || 'Z' < c) && (c < '0' || '9' < c)) {
                return 0;
            }
        }
        return x;
    }

    private boolean isNumericString(int frame_id) {
        if (frame_id == ID_DATE || frame_id == ID_TIME || frame_id == ID_TPOS || frame_id == ID_TRACK || frame_id == ID_YEAR) {
            return true;
        }
        return false;
    }

    private boolean isMultiFrame(int frame_id) {
        if (frame_id == ID_TXXX || frame_id == ID_WXXX || frame_id == ID_COMMENT || frame_id == ID_SYLT || frame_id == ID_APIC || frame_id == ID_GEOB || frame_id == ID_PCNT || frame_id == ID_AENC || frame_id == ID_LINK || frame_id == ID_ENCR || frame_id == ID_GRID || frame_id == ID_PRIV) {
            return true;
        }
        return false;
    }

    private boolean hasUcs2ByteOrderMarker(char bom) {
        if (bom == 65534 || bom == 65279) {
            return true;
        }
        return false;
    }

    private FrameDataNode findNode(ID3TagSpec tag, int frame_id, FrameDataNode last) {
        for (FrameDataNode node = last != null ? last.nxt : tag.v2_head; node != null; node = node.nxt) {
            if (node.fid == frame_id) {
                return node;
            }
        }
        return null;
    }

    private void appendNode(ID3TagSpec tag, FrameDataNode node) {
        if (tag.v2_tail == null || tag.v2_head == null) {
            tag.v2_head = node;
            tag.v2_tail = node;
        } else {
            tag.v2_tail.nxt = node;
            tag.v2_tail = node;
        }
    }

    private String setLang(String src) {
        if (src == null || src.length() == 0) {
            return "XXX";
        }
        StringBuilder dst = new StringBuilder();
        if (src != null) {
            dst.append(src.substring(0, 3));
        }
        for (int i = dst.length(); i < 3; i++) {
            dst.append(' ');
        }
        return dst.toString();
    }

    private boolean isSameLang(String l1, String l2) {
        String d = setLang(l2);
        for (int i = 0; i < 3; i++) {
            char a = Character.toLowerCase(l1.charAt(i));
            char b = Character.toLowerCase(d.charAt(i));
            if (a < ' ') {
                a = ' ';
            }
            if (b < ' ') {
                b = ' ';
            }
            if (a != b) {
                return false;
            }
        }
        return true;
    }

    private boolean isSameDescriptor(FrameDataNode node, String dsc) {
        if (node.dsc.enc == 1 && node.dsc.dim > 0) {
            return false;
        }
        for (int i = 0; i < node.dsc.dim; i++) {
            if (dsc == null || node.dsc.l.charAt(i) != dsc.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    private boolean isSameDescriptorUcs2(FrameDataNode node, String dsc) {
        if (node.dsc.enc != 1 && node.dsc.dim > 0) {
            return false;
        }
        for (int i = 0; i < node.dsc.dim; i++) {
            if (dsc == null || node.dsc.l.charAt(i) != dsc.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    private void id3v2_add_ucs2(LameGlobalFlags gfp, int frame_id, String lang, String desc, String text) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfc != null) {
            FrameDataNode node = findNode(gfc.tag_spec, frame_id, null);
            if (isMultiFrame(frame_id)) {
                while (node != null && (!isSameLang(node.lng, lang) || !isSameDescriptorUcs2(node, desc))) {
                    node = findNode(gfc.tag_spec, frame_id, node);
                }
            }
            if (node == null) {
                node = new FrameDataNode();
                appendNode(gfc.tag_spec, node);
            }
            node.fid = frame_id;
            node.lng = setLang(lang);
            node.dsc.l = desc;
            node.dsc.dim = desc != null ? desc.length() : 0;
            node.dsc.enc = 1;
            node.txt.l = text;
            node.txt.dim = text != null ? text.length() : 0;
            node.txt.enc = 1;
            gfc.tag_spec.flags |= 3;
        }
    }

    private void id3v2_add_latin1(LameGlobalFlags gfp, int frame_id, String lang, String desc, String text) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfc != null) {
            FrameDataNode node = findNode(gfc.tag_spec, frame_id, null);
            if (isMultiFrame(frame_id)) {
                while (node != null && (!isSameLang(node.lng, lang) || !isSameDescriptor(node, desc))) {
                    node = findNode(gfc.tag_spec, frame_id, node);
                }
            }
            if (node == null) {
                node = new FrameDataNode();
                appendNode(gfc.tag_spec, node);
            }
            node.fid = frame_id;
            node.lng = setLang(lang);
            node.dsc.l = desc;
            node.dsc.dim = desc != null ? desc.length() : 0;
            node.dsc.enc = 0;
            node.txt.l = text;
            node.txt.dim = text != null ? text.length() : 0;
            node.txt.enc = 0;
            gfc.tag_spec.flags |= 3;
        }
    }

    public final int id3tag_set_textinfo_ucs2(LameGlobalFlags gfp, String id, String text) {
        long t_mask = FRAME_ID('T', (char) 0, (char) 0, (char) 0);
        int frame_id = toID3v2TagId(id);
        if (frame_id == 0) {
            return -1;
        }
        if ((((long) frame_id) & t_mask) == t_mask) {
            if (isNumericString(frame_id)) {
                return -2;
            }
            if (text == null) {
                return 0;
            }
            if (!hasUcs2ByteOrderMarker(text.charAt(0))) {
                return -3;
            }
            if (gfp != null) {
                id3v2_add_ucs2(gfp, frame_id, null, null, text);
                return 0;
            }
            return -255;
        }
        return -255;
    }

    private int id3tag_set_textinfo_latin1(LameGlobalFlags gfp, String id, String text) {
        long t_mask = FRAME_ID('T', (char) 0, (char) 0, (char) 0);
        int frame_id = toID3v2TagId(id);
        if (frame_id == 0) {
            return -1;
        }
        if ((((long) frame_id) & t_mask) == t_mask) {
            if (text == null) {
                return 0;
            }
            if (gfp != null) {
                id3v2_add_latin1(gfp, frame_id, null, null, text);
                return 0;
            }
            return -255;
        }
        return -255;
    }

    public final int id3tag_set_comment(LameGlobalFlags gfp, String lang, String desc, String text, int textPos) {
        if (gfp != null) {
            id3v2_add_latin1(gfp, ID_COMMENT, lang, desc, text);
            return 0;
        }
        return -255;
    }

    public final void id3tag_set_title(LameGlobalFlags gfp, String title) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (title != null && title.length() != 0) {
            gfc.tag_spec.title = title;
            gfc.tag_spec.flags |= 1;
            copyV1ToV2(gfp, ID_TITLE, title);
        }
    }

    public final void id3tag_set_artist(LameGlobalFlags gfp, String artist) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (artist != null && artist.length() != 0) {
            gfc.tag_spec.artist = artist;
            gfc.tag_spec.flags |= 1;
            copyV1ToV2(gfp, ID_ARTIST, artist);
        }
    }

    public final void id3tag_set_album(LameGlobalFlags gfp, String album) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (album != null && album.length() != 0) {
            gfc.tag_spec.album = album;
            gfc.tag_spec.flags |= 1;
            copyV1ToV2(gfp, ID_ALBUM, album);
        }
    }

    public final void id3tag_set_year(LameGlobalFlags gfp, String year) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (year != null && year.length() != 0) {
            int num = Integer.valueOf(year).intValue();
            if (num < 0) {
                num = 0;
            }
            if (num > 9999) {
                num = 9999;
            }
            if (num != 0) {
                gfc.tag_spec.year = num;
                gfc.tag_spec.flags |= 1;
            }
            copyV1ToV2(gfp, ID_YEAR, year);
        }
    }

    public final void id3tag_set_comment(LameGlobalFlags gfp, String comment) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (comment != null && comment.length() != 0) {
            gfc.tag_spec.comment = comment;
            gfc.tag_spec.flags |= 1;
            int flags = gfc.tag_spec.flags;
            id3v2_add_latin1(gfp, ID_COMMENT, "XXX", "", comment);
            gfc.tag_spec.flags = flags;
        }
    }

    public final int id3tag_set_track(LameGlobalFlags gfp, String track) {
        int num;
        LameInternalFlags gfc = gfp.internal_flags;
        int ret = 0;
        if (track != null && track.length() != 0) {
            int trackcount = track.indexOf(47);
            if (trackcount != -1) {
                num = Integer.parseInt(track.substring(0, trackcount));
            } else {
                num = Integer.parseInt(track);
            }
            if (num < 1 || num > GENRE_NUM_UNKNOWN) {
                num = 0;
                ret = -1;
                gfc.tag_spec.flags |= 3;
            }
            if (num != 0) {
                gfc.tag_spec.track_id3v1 = num;
                ID3TagSpec iD3TagSpec = gfc.tag_spec;
                iD3TagSpec.flags = 1 | iD3TagSpec.flags;
            }
            if (trackcount != -1) {
                gfc.tag_spec.flags |= 3;
            }
            copyV1ToV2(gfp, ID_TRACK, track);
        }
        return ret;
    }

    private int nextUpperAlpha(String p, int pPos, char x) {
        char c = Character.toUpperCase(p.charAt(pPos));
        while (pPos < p.length()) {
            if ('A' > c || c > 'Z' || c == x) {
                c = Character.toUpperCase(p.charAt(pPos));
                pPos++;
            } else {
                return pPos;
            }
        }
        return pPos;
    }

    private boolean sloppyCompared(String p, String q) {
        int pPos = nextUpperAlpha(p, 0, (char) 0);
        int qPos = nextUpperAlpha(q, 0, (char) 0);
        char cp = pPos < p.length() ? Character.toUpperCase(p.charAt(pPos)) : (char) 0;
        char cq = Character.toUpperCase(q.charAt(qPos));
        while (cp == cq) {
            if (cp == 0) {
                return true;
            }
            if (p.charAt(1) == '.') {
                while (qPos < q.length()) {
                    int qPos2 = qPos + 1;
                    if (q.charAt(qPos) == 32) {
                        qPos = qPos2;
                        break;
                    }
                    qPos = qPos2;
                }
            }
            pPos = nextUpperAlpha(p, pPos, cp);
            qPos = nextUpperAlpha(q, qPos, cq);
            cp = pPos < p.length() ? Character.toUpperCase(p.charAt(pPos)) : (char) 0;
            cq = Character.toUpperCase(q.charAt(qPos));
        }
        return false;
    }

    private int sloppySearchGenre(String genre) {
        for (int i = 0; i < genre_names.length; i++) {
            if (sloppyCompared(genre, genre_names[i])) {
                return i;
            }
        }
        return genre_names.length;
    }

    private int searchGenre(String genre) {
        for (int i = 0; i < genre_names.length; i++) {
            if (genre_names[i].equals(genre)) {
                return i;
            }
        }
        return genre_names.length;
    }

    public final int id3tag_set_genre(LameGlobalFlags gfp, String genre) {
        int num;
        LameInternalFlags gfc = gfp.internal_flags;
        int ret = 0;
        if (genre != null && genre.length() != 0) {
            try {
                num = Integer.parseInt(genre);
                if (num >= 0 && num < genre_names.length) {
                    genre = genre_names[num];
                    gfc.tag_spec.genre_id3v1 = num;
                    gfc.tag_spec.flags |= 1;
                    if (ret != 0) {
                        gfc.tag_spec.flags |= 2;
                    }
                    copyV1ToV2(gfp, ID_GENRE, genre);
                }
                return -1;
            } catch (NumberFormatException e) {
                int num2 = searchGenre(genre);
                if (num2 == genre_names.length) {
                    num2 = sloppySearchGenre(genre);
                }
                if (num2 == genre_names.length) {
                    ret = -2;
                    num = 12;
                } else {
                    genre = genre_names[num2];
                    num = num2;
                }
            }
        }
        return ret;
    }

    private int set_frame_custom(byte[] frame, int framePos, char[] fieldvalue) {
        if (fieldvalue != null && fieldvalue[0] != 0) {
            int value = 5;
            int framePos2 = new String(fieldvalue, 5, fieldvalue.length - 5).length();
            int framePos3 = framePos + 1;
            frame[framePos] = (byte) fieldvalue[0];
            int framePos4 = framePos3 + 1;
            frame[framePos3] = (byte) fieldvalue[1];
            int framePos5 = framePos4 + 1;
            frame[framePos4] = (byte) fieldvalue[2];
            int i = framePos5 + 1;
            frame[framePos5] = (byte) fieldvalue[3];
            int framePos6 = set_4_byte_value(frame, 5, new String(fieldvalue, 5, fieldvalue.length - 5).length() + 1);
            int framePos7 = framePos6 + 1;
            frame[framePos6] = 0;
            int framePos8 = framePos7 + 1;
            frame[framePos7] = 0;
            frame[framePos8] = 0;
            framePos = framePos8 + 1;
            while (true) {
                int length = framePos2 - 1;
                if (framePos2 == 0) {
                    break;
                }
                frame[framePos] = (byte) fieldvalue[value];
                framePos++;
                value++;
                framePos2 = length;
            }
        }
        return framePos;
    }

    private int sizeOfNode(FrameDataNode node) {
        if (node == null) {
            return 0;
        }
        int n = 10 + 1;
        switch (node.txt.enc) {
            case 1:
                return n + (node.txt.dim * 2);
            default:
                return n + node.txt.dim;
        }
    }

    private int sizeOfCommentNode(FrameDataNode node) {
        int n;
        if (node == null) {
            return 0;
        }
        int n2 = 10 + 1 + 3;
        switch (node.dsc.enc) {
            case 1:
                n = n2 + (node.dsc.dim * 2) + 2;
                break;
            default:
                n = n2 + node.dsc.dim + 1;
                break;
        }
        switch (node.txt.enc) {
            case 1:
                return n + (node.txt.dim * 2);
            default:
                return n + node.txt.dim;
        }
    }

    private int writeChars(byte[] frame, int framePos, String str, int strPos, int framePos2) {
        while (true) {
            int n = framePos2 - 1;
            if (framePos2 != 0) {
                frame[framePos] = (byte) str.charAt(strPos);
                framePos++;
                framePos2 = n;
                strPos++;
            } else {
                return framePos;
            }
        }
    }

    private int writeUcs2s(byte[] frame, int framePos, String str, int strPos, int n) {
        while (true) {
            int n2 = n - 1;
            if (n != 0) {
                int framePos2 = framePos + 1;
                frame[framePos] = (byte) ((str.charAt(strPos) >> '\b') & GENRE_NUM_UNKNOWN);
                framePos = framePos2 + 1;
                frame[framePos2] = (byte) (str.charAt(strPos) & GENRE_NUM_UNKNOWN);
                n = n2;
                strPos++;
            } else {
                return framePos;
            }
        }
    }

    private int set_frame_comment(byte[] frame, int framePos, FrameDataNode node) {
        int framePos2;
        int n = sizeOfCommentNode(node);
        if (n > 10) {
            int framePos3 = set_4_byte_value(frame, set_4_byte_value(frame, framePos, ID_COMMENT), n - 10);
            int framePos4 = framePos3 + 1;
            frame[framePos3] = 0;
            int framePos5 = framePos4 + 1;
            frame[framePos4] = 0;
            int framePos6 = framePos5 + 1;
            frame[framePos5] = node.txt.enc == 1 ? (byte) 1 : (byte) 0;
            int framePos7 = framePos6 + 1;
            frame[framePos6] = (byte) node.lng.charAt(0);
            int framePos8 = framePos7 + 1;
            frame[framePos7] = (byte) node.lng.charAt(1);
            int framePos9 = framePos8 + 1;
            frame[framePos8] = (byte) node.lng.charAt(2);
            if (node.dsc.enc != 1) {
                int framePos10 = writeChars(frame, framePos9, node.dsc.l, 0, node.dsc.dim);
                framePos2 = framePos10 + 1;
                frame[framePos10] = 0;
            } else {
                int framePos11 = writeUcs2s(frame, framePos9, node.dsc.l, 0, node.dsc.dim);
                int framePos12 = framePos11 + 1;
                frame[framePos11] = 0;
                frame[framePos12] = 0;
                framePos2 = framePos12 + 1;
            }
            if (node.txt.enc != 1) {
                return writeChars(frame, framePos2, node.txt.l, 0, node.txt.dim);
            }
            return writeUcs2s(frame, framePos2, node.txt.l, 0, node.txt.dim);
        }
        return framePos;
    }

    private int set_frame_custom2(byte[] frame, int framePos, FrameDataNode node) {
        int n = sizeOfNode(node);
        if (n > 10) {
            int framePos2 = set_4_byte_value(frame, set_4_byte_value(frame, framePos, node.fid), n - 10);
            int framePos3 = framePos2 + 1;
            frame[framePos2] = 0;
            int framePos4 = framePos3 + 1;
            frame[framePos3] = 0;
            int framePos5 = framePos4 + 1;
            frame[framePos4] = node.txt.enc == 1 ? (byte) 1 : (byte) 0;
            if (node.txt.enc != 1) {
                return writeChars(frame, framePos5, node.txt.l, 0, node.txt.dim);
            }
            return writeUcs2s(frame, framePos5, node.txt.l, 0, node.txt.dim);
        }
        return framePos;
    }

    private int set_frame_apic(byte[] frame, int framePos, char[] mimetype, byte[] data, int framePos2) {
        if (mimetype != null && data != null && framePos2 != 0) {
            int framePos3 = set_4_byte_value(frame, set_4_byte_value(frame, framePos, FRAME_ID('A', 'P', 'I', 'C')), mimetype.length + 4 + framePos2);
            int framePos4 = framePos3 + 1;
            frame[framePos3] = 0;
            int framePos5 = framePos4 + 1;
            frame[framePos4] = 0;
            int framePos6 = framePos5 + 1;
            frame[framePos5] = 0;
            for (char c : mimetype) {
                frame[framePos6] = (byte) c;
                framePos6++;
            }
            int framePos7 = framePos6 + 1;
            frame[framePos6] = 0;
            int framePos8 = framePos7 + 1;
            frame[framePos7] = 0;
            int framePos9 = framePos8 + 1;
            frame[framePos8] = 0;
            int dataPos = 0;
            while (true) {
                int size = framePos2 - 1;
                if (framePos2 != 0) {
                    frame[framePos9] = data[dataPos];
                    framePos9++;
                    framePos2 = size;
                    dataPos++;
                } else {
                    int mimetypePos = framePos9;
                    return mimetypePos;
                }
            }
        } else {
            return framePos;
        }
    }

    public final int id3tag_set_fieldvalue(LameGlobalFlags gfp, String fieldvalue) {
        LameInternalFlags gfc = gfp.internal_flags;
        if (fieldvalue != null && fieldvalue.length() != 0) {
            int frame_id = toID3v2TagId(fieldvalue);
            if (fieldvalue.length() < 5 || fieldvalue.charAt(4) != '=') {
                return -1;
            }
            if (frame_id != 0 && id3tag_set_textinfo_latin1(gfp, fieldvalue, fieldvalue.substring(5)) != 0) {
                gfc.tag_spec.values.add(fieldvalue);
                gfc.tag_spec.num_values++;
            }
            gfc.tag_spec.flags |= 1;
        }
        id3tag_add_v2(gfp);
        return 0;
    }

    public final int lame_get_id3v2_tag(LameGlobalFlags gfp, byte[] buffer, int size) {
        LameInternalFlags gfc;
        String albumart_mime;
        int tag_size;
        int iSizeOfNode;
        if (gfp == null || (gfc = gfp.internal_flags) == null || (gfc.tag_spec.flags & 4) != 0) {
            return 0;
        }
        int title_length = gfc.tag_spec.title != null ? gfc.tag_spec.title.length() : 0;
        int artist_length = gfc.tag_spec.artist != null ? gfc.tag_spec.artist.length() : 0;
        int album_length = gfc.tag_spec.album != null ? gfc.tag_spec.album.length() : 0;
        int comment_length = gfc.tag_spec.comment != null ? gfc.tag_spec.comment.length() : 0;
        if ((gfc.tag_spec.flags & 10) == 0 && title_length <= 30 && artist_length <= 30 && album_length <= 30 && comment_length <= 30 && (gfc.tag_spec.track_id3v1 == 0 || comment_length <= 28)) {
            return 0;
        }
        String albumart_mime2 = null;
        id3v2AddAudioDuration(gfp);
        int tag_size2 = 10;
        for (int i = 0; i < gfc.tag_spec.num_values; i++) {
            tag_size2 += gfc.tag_spec.values.get(i).length() + 6;
        }
        if (gfc.tag_spec.albumart != null && gfc.tag_spec.albumart_size != 0) {
            switch (gfc.tag_spec.albumart_mimetype.ordinal()) {
                case 1:
                    albumart_mime2 = mime_jpeg;
                    break;
                case 2:
                    albumart_mime2 = mime_png;
                    break;
                case 3:
                    albumart_mime2 = mime_gif;
                    break;
            }
            if (albumart_mime2 == null) {
                albumart_mime = albumart_mime2;
            } else {
                tag_size2 += albumart_mime2.length() + 14 + gfc.tag_spec.albumart_size;
                albumart_mime = albumart_mime2;
            }
        } else {
            albumart_mime = null;
        }
        ID3TagSpec tag = gfc.tag_spec;
        if (tag.v2_head != null) {
            for (FrameDataNode node = tag.v2_head; node != null; node = node.nxt) {
                if (node.fid == ID_COMMENT) {
                    iSizeOfNode = sizeOfCommentNode(node);
                } else {
                    iSizeOfNode = sizeOfNode(node);
                }
                tag_size2 += iSizeOfNode;
            }
        }
        if ((gfc.tag_spec.flags & 32) == 0) {
            tag_size = tag_size2;
        } else {
            tag_size = tag_size2 + gfc.tag_spec.padding_size;
        }
        if (size < tag_size) {
            return tag_size;
        }
        if (buffer == null) {
            return 0;
        }
        int p = 0 + 1;
        buffer[0] = 73;
        int p2 = p + 1;
        buffer[p] = 68;
        int p3 = p2 + 1;
        buffer[p2] = 51;
        int p4 = p3 + 1;
        buffer[p3] = 3;
        int p5 = p4 + 1;
        buffer[p4] = 0;
        int p6 = p5 + 1;
        buffer[p5] = 0;
        int adjusted_tag_size = tag_size - 10;
        int p7 = p6 + 1;
        buffer[p6] = (byte) ((adjusted_tag_size >> 21) & 127);
        int p8 = p7 + 1;
        buffer[p7] = (byte) ((adjusted_tag_size >> 14) & 127);
        int p9 = p8 + 1;
        buffer[p8] = (byte) ((adjusted_tag_size >> 7) & 127);
        int p10 = p9 + 1;
        buffer[p9] = (byte) (adjusted_tag_size & 127);
        ID3TagSpec tag2 = gfc.tag_spec;
        if (tag2.v2_head != null) {
            FrameDataNode node2 = tag2.v2_head;
            while (node2 != null) {
                ID3TagSpec tag3 = tag2;
                if (node2.fid == ID_COMMENT) {
                    p10 = set_frame_comment(buffer, p10, node2);
                } else {
                    p10 = set_frame_custom2(buffer, p10, node2);
                }
                node2 = node2.nxt;
                tag2 = tag3;
            }
        }
        int p11 = p10;
        for (int i2 = 0; i2 < gfc.tag_spec.num_values; i2++) {
            p11 = set_frame_custom(buffer, p11, gfc.tag_spec.values.get(i2).toCharArray());
        }
        if (albumart_mime != null) {
            p11 = set_frame_apic(buffer, p11, albumart_mime.toCharArray(), gfc.tag_spec.albumart, gfc.tag_spec.albumart_size);
        }
        Arrays.fill(buffer, p11, tag_size, (byte) 0);
        return tag_size;
    }

    public final int id3tag_write_v2(LameGlobalFlags gfp) {
        LameInternalFlags gfc = gfp.internal_flags;
        if ((gfc.tag_spec.flags & 1) == 0 || (gfc.tag_spec.flags & 4) != 0) {
            return 0;
        }
        int n = lame_get_id3v2_tag(gfp, null, 0);
        byte[] tag = new byte[n];
        int tag_size = lame_get_id3v2_tag(gfp, tag, n);
        if (tag_size > n) {
            return -1;
        }
        for (int i = 0; i < tag_size; i++) {
            this.bits.add_dummy_byte(gfp, tag[i] & 255, 1);
        }
        return tag_size;
    }

    private int set_text_field(byte[] field, int fieldPos, String text, int size, int pad) {
        int textPos = 0;
        while (true) {
            size--;
            if (size != 0) {
                if (text != null && textPos < text.length()) {
                    field[fieldPos] = (byte) text.charAt(textPos);
                    fieldPos++;
                    textPos++;
                } else {
                    field[fieldPos] = (byte) pad;
                    fieldPos++;
                }
            } else {
                return fieldPos;
            }
        }
    }

    public final int lame_get_id3v1_tag(LameGlobalFlags gfp, byte[] buffer, int size) {
        if (gfp == null) {
            return 0;
        }
        if (size < 128) {
            return Synth.WAH_PROGRAM;
        }
        LameInternalFlags gfc = gfp.internal_flags;
        if (gfc == null || buffer == null) {
            return 0;
        }
        if ((gfc.tag_spec.flags & 1) == 0 || (gfc.tag_spec.flags & 8) != 0) {
            return 0;
        }
        int pad = (gfc.tag_spec.flags & SPACE_V1_FLAG) != 0 ? 32 : 0;
        int p = 0 + 1;
        buffer[0] = 84;
        int p2 = p + 1;
        buffer[p] = 65;
        buffer[p2] = 71;
        int p3 = set_text_field(buffer, p2 + 1, gfc.tag_spec.title, 30, pad);
        String str = gfc.tag_spec.artist;
        int i = pad;
        int p4 = set_text_field(buffer, set_text_field(buffer, p3, str, 30, i), gfc.tag_spec.album, 30, i);
        String year = String.format("%d", Integer.valueOf(gfc.tag_spec.year));
        int p5 = set_text_field(buffer, set_text_field(buffer, p4, gfc.tag_spec.year != 0 ? year : null, 4, pad), gfc.tag_spec.comment, gfc.tag_spec.track_id3v1 != 0 ? 28 : 30, pad);
        if (gfc.tag_spec.track_id3v1 != 0) {
            int p6 = p5 + 1;
            buffer[p5] = 0;
            p5 = p6 + 1;
            buffer[p6] = (byte) gfc.tag_spec.track_id3v1;
        }
        int i2 = p5 + 1;
        buffer[p5] = (byte) gfc.tag_spec.genre_id3v1;
        return Synth.WAH_PROGRAM;
    }

    public final int id3tag_write_v1(LameGlobalFlags gfp) {
        byte[] tag = new byte[Synth.WAH_PROGRAM];
        int m = tag.length;
        int n = lame_get_id3v1_tag(gfp, tag, m);
        if (n > m) {
            return 0;
        }
        for (int i = 0; i < n; i++) {
            this.bits.add_dummy_byte(gfp, tag[i] & 255, 1);
        }
        return n;
    }
}
