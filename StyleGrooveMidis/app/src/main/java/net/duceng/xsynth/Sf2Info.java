package net.duceng.xsynth;

import java.io.File;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

/**
 * Lector minimo de SoundFont 2 (solo la parte pdta, no carga las muestras). Dice que teclas y velocidades
 * toca realmente un preset, para que el bajo nunca pida una nota que el soundfont no tiene (silencio).
 */
public final class Sf2Info {
    public static final class Zone {
        public int keyLo = 0, keyHi = 127, velLo = 1, velHi = 127, attenCb = 0;
        public long sampleLen = 0;
        public String sample = "";
        public boolean rom = false;

        public boolean usable() {
            return sampleLen > 0 && !rom && attenCb < 900;
        }
    }

    public static final class Preset {
        public String name = "";
        public int bank, program;
        public final List<Zone> zones = new ArrayList<>();
        public int keyLo = 127, keyHi = 0, velLo = 127, velHi = 1;

        void finish() {
            for (Zone z : zones) {
                keyLo = Math.min(keyLo, z.keyLo);
                keyHi = Math.max(keyHi, z.keyHi);
                velLo = Math.min(velLo, z.velLo);
                velHi = Math.max(velHi, z.velHi);
            }
        }

        public boolean playable() {
            for (Zone z : zones) {
                if (z.usable()) {
                    return true;
                }
            }
            return false;
        }

        /** Teclas que suenan de verdad (zonas con muestra, sin ROM ni atenuacion absurda). */
        public boolean[] coverage() {
            boolean[] c = new boolean[128];
            for (Zone z : zones) {
                if (z.usable()) {
                    for (int k = Math.max(0, z.keyLo); k <= Math.min(127, z.keyHi); k++) {
                        c[k] = true;
                    }
                }
            }
            return c;
        }

        public int usableVelLo() {
            int v = 127;
            for (Zone z : zones) {
                if (z.usable()) {
                    v = Math.min(v, z.velLo);
                }
            }
            return v;
        }

        public int usableVelHi() {
            int v = 1;
            for (Zone z : zones) {
                if (z.usable()) {
                    v = Math.max(v, z.velHi);
                }
            }
            return v;
        }
    }

    private byte[] phdr, pbag, pgen, inst, ibag, igen, shdr;

    private static int u16(byte[] b, int o) {
        return (b[o] & 255) | ((b[o + 1] & 255) << 8);
    }

    private static long u32(byte[] b, int o) {
        return (u16(b, o) | ((long) u16(b, o + 2) << 16)) & 0xFFFFFFFFL;
    }

    private static String str(byte[] b, int o) {
        int n = 0;
        while (n < 20 && b[o + n] != 0) {
            n++;
        }
        return new String(b, o, n);
    }

    public static Sf2Info open(File f) {
        RandomAccessFile r = null;
        try {
            r = new RandomAccessFile(f, "r");
            byte[] h = new byte[12];
            r.readFully(h);
            if (!"RIFF".equals(new String(h, 0, 4)) || !"sfbk".equals(new String(h, 8, 4))) {
                return null;
            }
            Sf2Info s = new Sf2Info();
            long pos = 12;
            long len = r.length();
            while (pos + 8 <= len) {
                r.seek(pos);
                byte[] ch = new byte[8];
                r.readFully(ch);
                long size = u32(ch, 4);
                String id = new String(ch, 0, 4);
                if ("LIST".equals(id)) {
                    byte[] t = new byte[4];
                    r.readFully(t);
                    if ("pdta".equals(new String(t))) {
                        long end = pos + 8 + size;
                        long p = pos + 12;
                        while (p + 8 <= end) {
                            r.seek(p);
                            byte[] sh = new byte[8];
                            r.readFully(sh);
                            long sz = u32(sh, 4);
                            if (sz > 64L * 1024 * 1024) {
                                return null;
                            }
                            byte[] d = new byte[(int) sz];
                            r.readFully(d);
                            String sid = new String(sh, 0, 4);
                            if ("phdr".equals(sid)) s.phdr = d;
                            else if ("pbag".equals(sid)) s.pbag = d;
                            else if ("pgen".equals(sid)) s.pgen = d;
                            else if ("inst".equals(sid)) s.inst = d;
                            else if ("ibag".equals(sid)) s.ibag = d;
                            else if ("igen".equals(sid)) s.igen = d;
                            else if ("shdr".equals(sid)) s.shdr = d;
                            p += 8 + sz + (sz & 1);
                        }
                        break;
                    }
                }
                pos += 8 + size + (size & 1);
            }
            if (s.phdr == null || s.pbag == null || s.pgen == null || s.inst == null || s.ibag == null || s.igen == null || s.shdr == null) {
                return null;
            }
            return s;
        } catch (Throwable t) {
            return null;
        } finally {
            try {
                if (r != null) {
                    r.close();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public int presetCount() {
        return phdr.length / 38 - 1;
    }

    public Preset find(int bank, int program) {
        for (int i = 0; i < presetCount(); i++) {
            int o = i * 38;
            if (u16(phdr, o + 20) == program && u16(phdr, o + 22) == bank) {
                return build(i);
            }
        }
        return null;
    }

    public Preset at(int i) {
        return build(i);
    }

    /** Lee las zonas de un conjunto de gens [g0,g1): devuelve {keyLo,keyHi,velLo,velHi,instrumento/muestra,atenuacion} (-1 = no definido). */
    private static int[] gens(byte[] g, int g0, int g1, int linkOper) {
        int[] r = {-1, -1, -1, -1, -1, -1};
        for (int k = g0; k < g1; k++) {
            int o = k * 4;
            if (o + 4 > g.length) {
                break;
            }
            int op = u16(g, o);
            if (op == 43) {
                r[0] = g[o + 2] & 255;
                r[1] = g[o + 3] & 255;
            } else if (op == 44) {
                r[2] = g[o + 2] & 255;
                r[3] = g[o + 3] & 255;
            } else if (op == linkOper) {
                r[4] = u16(g, o + 2);
            } else if (op == 48) {
                r[5] = u16(g, o + 2);
            }
        }
        return r;
    }

    private Preset build(int pi) {
        Preset p = new Preset();
        int po = pi * 38;
        p.name = str(phdr, po);
        p.program = u16(phdr, po + 20);
        p.bank = u16(phdr, po + 22);
        int b0 = u16(phdr, po + 24);
        int b1 = u16(phdr, po + 38 + 24);
        int[] pglob = null;
        for (int z = b0; z < b1; z++) {
            int g0 = u16(pbag, z * 4), g1 = u16(pbag, z * 4 + 4);
            int[] g = gens(pgen, g0, g1, 41);
            if (g[4] < 0) {
                if (z == b0) {
                    pglob = g;
                }
                continue;
            }
            int[] pk = merge(g, pglob);
            int ii = g[4];
            if (ii * 22 + 44 > inst.length) {
                continue;
            }
            int i0 = u16(inst, ii * 22 + 20);
            int i1 = u16(inst, (ii + 1) * 22 + 20);
            int[] iglob = null;
            for (int iz = i0; iz < i1; iz++) {
                int h0 = u16(ibag, iz * 4), h1 = u16(ibag, iz * 4 + 4);
                int[] ig = gens(igen, h0, h1, 53);
                if (ig[4] < 0) {
                    if (iz == i0) {
                        iglob = ig;
                    }
                    continue;
                }
                int[] ik = merge(ig, iglob);
                Zone zn = new Zone();
                zn.keyLo = Math.max(def(pk[0], 0), def(ik[0], 0));
                zn.keyHi = Math.min(def(pk[1], 127), def(ik[1], 127));
                zn.velLo = Math.max(def(pk[2], 1), def(ik[2], 1));
                zn.velHi = Math.min(def(pk[3], 127), def(ik[3], 127));
                zn.attenCb = Math.max(0, def(ik[5], 0)) + Math.max(0, def(pk[5], 0));
                int sid = ig[4];
                if (sid * 46 + 46 <= shdr.length) {
                    long st = u32(shdr, sid * 46 + 20), en = u32(shdr, sid * 46 + 24);
                    zn.sampleLen = en - st;
                    zn.sample = str(shdr, sid * 46);
                    zn.rom = (u16(shdr, sid * 46 + 44) & 0x8000) != 0;
                }
                if (zn.keyLo <= zn.keyHi && zn.velLo <= zn.velHi) {
                    p.zones.add(zn);
                }
            }
        }
        p.finish();
        return p;
    }

    private static int def(int v, int d) {
        return v < 0 ? d : v;
    }

    private static int[] merge(int[] zone, int[] glob) {
        int[] r = zone.clone();
        if (glob != null) {
            for (int i = 0; i < r.length; i++) {
                if (i == 4) {
                    continue;
                }
                if (r[i] < 0) {
                    r[i] = glob[i];
                }
            }
        }
        return r;
    }

    /** Resumen legible de un preset (para el archivo de diagnostico). */
    public static String describe(Preset p) {
        if (p == null) {
            return "  (no existe)\n";
        }
        StringBuilder b = new StringBuilder();
        b.append("  ").append(p.name).append(" banco ").append(p.bank).append(" prog ").append(p.program)
                .append(" teclas ").append(p.keyLo).append("-").append(p.keyHi)
                .append(" vel ").append(p.velLo).append("-").append(p.velHi).append(" zonas ").append(p.zones.size()).append("\n");
        int n = 0;
        for (Zone z : p.zones) {
            if (n++ >= 24) {
                b.append("   ...\n");
                break;
            }
            b.append("   k").append(z.keyLo).append("-").append(z.keyHi).append(" v").append(z.velLo).append("-").append(z.velHi)
                    .append(" aten ").append(z.attenCb / 10.0).append(" dB muestra ").append(z.sample).append(" (").append(z.sampleLen).append(z.rom ? " ROM" : "").append(z.usable() ? "" : " NO SUENA").append(")\n");
        }
        return b.toString();
    }
}
