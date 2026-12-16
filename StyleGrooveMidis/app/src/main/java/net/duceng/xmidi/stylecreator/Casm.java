package net.duceng.xmidi.stylecreator;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * CASM del .STY: lista de CSEG; cada CSEG trae Sdec (secciones a las que aplica) y tablas Ctab/Ctb2/Cntt por canal.
 * Lo que no se edita se conserva byte por byte (raw).
 */
public final class Casm {
    public static final class Chunk {
        public String tag;
        public byte[] data;
        public Chunk(String tag, byte[] data) { this.tag = tag; this.data = data; }
        public Chunk copy() { return new Chunk(tag, data.clone()); }
    }

    public static final class Cseg {
        public final List<Chunk> chunks = new ArrayList<>();
        /** Bytes originales del CSEG; null si fue modificado. */
        byte[] raw;

        public Cseg copy() {
            Cseg c = new Cseg();
            for (Chunk k : chunks) c.chunks.add(k.copy());
            c.raw = raw == null ? null : raw.clone();
            return c;
        }

        public List<String> names() {
            List<String> out = new ArrayList<>();
            for (Chunk k : chunks) {
                if (k.tag.equals("Sdec")) {
                    for (String s : new String(k.data, StandardCharsets.ISO_8859_1).split(",")) {
                        String n = s.replace("\u0000", "").trim();
                        if (!n.isEmpty()) out.add(n);
                    }
                }
            }
            return out;
        }

        void setNames(List<String> names) {
            raw = null;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < names.size(); i++) { if (i > 0) sb.append(','); sb.append(names.get(i)); }
            byte[] d = sb.toString().getBytes(StandardCharsets.ISO_8859_1);
            boolean done = false;
            for (int i = 0; i < chunks.size(); i++) {
                if (chunks.get(i).tag.equals("Sdec")) {
                    if (!done) { chunks.get(i).data = d; done = true; } else { chunks.remove(i--); }
                }
            }
            if (!done) chunks.add(0, new Chunk("Sdec", d));
        }

        Chunk control(int ch) {
            for (Chunk k : chunks) {
                if ((k.tag.equals("Ctab") || k.tag.equals("Ctb2")) && k.data.length > 0 && (k.data[0] & 255) == ch) return k;
            }
            return null;
        }

        byte[] build() {
            if (raw != null) return raw;
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            for (Chunk k : chunks) writeChunk(o, k.tag, k.data);
            return o.toByteArray();
        }
    }

    /** Elemento de primer nivel dentro de CASM. */
    public static final class Item {
        public String tag;
        public byte[] data;
        public Cseg cseg; // solo si tag == CSEG
        Item copy() {
            Item i = new Item();
            i.tag = tag; i.data = data == null ? null : data.clone();
            i.cseg = cseg == null ? null : cseg.copy();
            return i;
        }
    }

    public final List<Item> items = new ArrayList<>();

    public Casm copy() {
        Casm c = new Casm();
        for (Item i : items) c.items.add(i.copy());
        return c;
    }

    static void writeChunk(ByteArrayOutputStream o, String tag, byte[] d) {
        byte[] t = tag.getBytes(StandardCharsets.ISO_8859_1);
        o.write(t, 0, 4);
        o.write(d.length >>> 24); o.write(d.length >>> 16); o.write(d.length >>> 8); o.write(d.length);
        o.write(d, 0, d.length);
    }

    static int u32(byte[] b, int p) {
        return ((b[p] & 255) << 24) | ((b[p + 1] & 255) << 16) | ((b[p + 2] & 255) << 8) | (b[p + 3] & 255);
    }

    static String tag(byte[] b, int p) { return new String(b, p, 4, StandardCharsets.ISO_8859_1); }

    public static Casm parse(byte[] data) {
        Casm c = new Casm();
        int p = 0;
        while (p + 8 <= data.length) {
            int size = u32(data, p + 4);
            int end = (size < 0 || (long) p + 8 + size > data.length) ? data.length : p + 8 + size;
            Item it = new Item();
            it.tag = tag(data, p);
            it.data = Arrays.copyOfRange(data, p + 8, end);
            if (it.tag.equals("CSEG")) {
                Cseg cs = new Cseg();
                cs.raw = it.data;
                int q = 0;
                while (q + 8 <= it.data.length) {
                    int sz = u32(it.data, q + 4);
                    int e2 = (sz < 0 || (long) q + 8 + sz > it.data.length) ? it.data.length : q + 8 + sz;
                    cs.chunks.add(new Chunk(tag(it.data, q), Arrays.copyOfRange(it.data, q + 8, e2)));
                    q = e2;
                }
                it.cseg = cs;
            }
            c.items.add(it);
            p = end;
        }
        return c;
    }

    public byte[] build() {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (Item i : items) writeChunk(o, i.tag, i.cseg != null ? i.cseg.build() : i.data);
        return o.toByteArray();
    }

    // ---- API de edicion ----

    public List<String> sectionNames() {
        List<String> out = new ArrayList<>();
        for (Item i : items) if (i.cseg != null) for (String n : i.cseg.names()) if (!out.contains(n)) out.add(n);
        return out;
    }

    /** Tabla (Ctab o Ctb2) del canal fuente para la seccion, o null. */
    public byte[] controlFor(String section, int ch) {
        byte[] ctb2 = null;
        for (Item i : items) {
            if (i.cseg == null || !i.cseg.names().contains(section)) continue;
            Chunk k = i.cseg.control(ch);
            if (k == null) continue;
            if (k.tag.equals("Ctab")) return k.data;
            if (ctb2 == null) ctb2 = k.data;
        }
        return ctb2;
    }

    private Item exclusive(String section) {
        for (int idx = 0; idx < items.size(); idx++) {
            Item i = items.get(idx);
            if (i.cseg == null) continue;
            List<String> names = i.cseg.names();
            if (!names.contains(section)) continue;
            if (names.size() == 1) return i;
            Item n = i.copy();
            n.cseg.raw = null;
            n.cseg.setNames(new ArrayList<>(java.util.Collections.singletonList(section)));
            names.remove(section);
            i.cseg.setNames(names);
            items.add(idx + 1, n);
            return n;
        }
        Item n = new Item();
        n.tag = "CSEG";
        n.cseg = new Cseg();
        n.cseg.setNames(new ArrayList<>(java.util.Collections.singletonList(section)));
        int pos = 0;
        for (int k = 0; k < items.size(); k++) if (items.get(k).cseg != null) pos = k + 1;
        items.add(pos, n);
        return n;
    }

    /** Reemplaza la tabla del canal (se quita tambien su Cntt, que podria contradecirla). */
    public void setControl(String section, int ch, byte[] ctab) {
        Item it = exclusive(section);
        Cseg cs = it.cseg;
        cs.raw = null;
        int insertAt = -1;
        for (int k = 0; k < cs.chunks.size(); k++) {
            Chunk c = cs.chunks.get(k);
            boolean mine = (c.tag.equals("Ctab") || c.tag.equals("Ctb2") || c.tag.equals("Cntt")) && c.data.length > 0 && (c.data[0] & 255) == ch;
            if (mine) {
                if (insertAt < 0 && !c.tag.equals("Cntt")) insertAt = k;
                cs.chunks.remove(k--);
            }
        }
        if (insertAt < 0) {
            insertAt = 0;
            for (int k = 0; k < cs.chunks.size(); k++) {
                String t = cs.chunks.get(k).tag;
                if (t.equals("Sdec") || t.equals("Ctab") || t.equals("Ctb2")) insertAt = k + 1;
            }
        }
        // Ctb2 (SFF2) tiene al menos 40 bytes; Ctab (SFF1) 26 o 31 con rasgo especial. La etiqueta debe coincidir con el contenido.
        cs.chunks.add(Math.min(insertAt, cs.chunks.size()), new Chunk(ctab.length >= 40 ? "Ctb2" : "Ctab", ctab.clone()));
    }

    public void removeSection(String name) {
        for (int idx = 0; idx < items.size(); idx++) {
            Item i = items.get(idx);
            if (i.cseg == null) continue;
            List<String> names = i.cseg.names();
            if (!names.contains(name)) continue;
            names.remove(name);
            if (names.isEmpty()) items.remove(idx--); else i.cseg.setNames(names);
        }
    }

    /** Copia todo el CASM de una seccion a otra (to deja de tener el suyo propio). */
    public void copySection(String from, String to) {
        removeSection(to);
        List<Item> add = new ArrayList<>();
        for (Item i : items) {
            if (i.cseg != null && i.cseg.names().contains(from)) {
                Item n = i.copy();
                n.cseg.raw = null;
                n.cseg.setNames(new ArrayList<>(java.util.Collections.singletonList(to)));
                add.add(n);
            }
        }
        int pos = 0;
        for (int k = 0; k < items.size(); k++) if (items.get(k).cseg != null) pos = k + 1;
        items.addAll(pos, add);
    }

    private static boolean owns(Chunk c, int src) {
        return (c.tag.equals("Ctab") || c.tag.equals("Ctb2") || c.tag.equals("Cntt")) && c.data.length > 0 && (c.data[0] & 255) == src;
    }

    /** Copias de la tabla (Ctab/Ctb2) y del Cntt de la pista fuente en la seccion; la tabla va primero. */
    List<Chunk> tables(String section, int src) {
        Chunk main = null, extra = null;
        for (Item i : items) {
            if (i.cseg == null || !i.cseg.names().contains(section)) continue;
            Chunk k = i.cseg.control(src);
            if (k != null) main = k;
            for (Chunk c : i.cseg.chunks) if (c.tag.equals("Cntt") && owns(c, src)) extra = c;
        }
        List<Chunk> out = new ArrayList<>();
        if (main != null) out.add(main.copy());
        if (extra != null) out.add(extra.copy());
        return out;
    }

    void removeTables(String section, int src) {
        for (int idx = 0; idx < items.size(); idx++) {
            Item i = items.get(idx);
            if (i.cseg == null || !i.cseg.names().contains(section)) continue;
            boolean found = false;
            for (Chunk c : i.cseg.chunks) found |= owns(c, src);
            if (!found) continue;
            List<String> names = i.cseg.names();
            if (names.size() > 1) {
                Item n = i.copy();
                n.cseg.setNames(new ArrayList<>(java.util.Collections.singletonList(section)));
                names.remove(section);
                i.cseg.setNames(names);
                items.add(++idx, n);
                i = n;
            }
            i.cseg.raw = null;
            i.cseg.chunks.removeIf(c -> owns(c, src));
        }
    }

    void addTables(String section, List<Chunk> add) {
        Cseg cs = exclusive(section).cseg;
        cs.raw = null;
        cs.chunks.addAll(add);
    }

    /** Tabla Ctab de 26 bytes por defecto (igual que StyControl.defaultFor, la que usa el motor). */
    public static byte[] defaultCtab(int ch) {
        byte[] d = new byte[26];
        d[0] = (byte) ch;
        byte[] nm = ("Ch" + ch + "      ").getBytes(StandardCharsets.ISO_8859_1);
        System.arraycopy(nm, 0, d, 1, 8);
        d[9] = (byte) ch;
        d[10] = 1;
        d[11] = 0x0F;
        d[12] = (byte) 0xFF;
        d[19] = 2;
        boolean rhythm = ch == 8 || ch == 9;
        d[20] = (byte) (rhythm ? 1 : 0);
        d[21] = (byte) (rhythm ? 0 : ch == 10 ? 3 : (ch == 14 || ch == 15) ? 1 : 2);
        d[22] = (byte) (rhythm ? 6 : 7);
        d[23] = (byte) (ch == 10 ? 28 : 0);
        d[24] = 127;
        d[25] = 1;
        return d;
    }
}
