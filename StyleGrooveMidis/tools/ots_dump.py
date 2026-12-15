#!/usr/bin/env python3
"""Volcador de One Touch Settings (chunk OTSc) de un .STY de Yamaha.
Uso: python3 tools/ots_dump.py ritmo.sty
Muestra, por cada OTS (1..4 = Main A..D) y cada canal, bancos, programa, volumen, paneo, reverb, chorus
y los sysex/meta encontrados, para confirmar la asignacion canal->parte (Right1/2/Left/Right3)."""
import struct, sys

def vlq(b, p):
    v = 0
    for _ in range(4):
        c = b[p]; p += 1
        v = (v << 7) | (c & 0x7F)
        if not c & 0x80:
            break
    return v, p

def dump_track(b):
    p, run, n = 0, 0, 0
    while p < len(b):
        _, p = vlq(b, p)
        if p >= len(b): break
        st = b[p]
        if st == 0xFF:
            t = b[p+1]; l, q = vlq(b, p+2)
            d = b[q:q+l]; p = q + l
            print(f"    meta {t:02X}: {bytes(d)!r}")
            if t == 0x2F: break
            continue
        if st in (0xF0, 0xF7):
            l, q = vlq(b, p+1); print(f"    sysex: {b[q:q+l].hex(' ')}"); p = q + l; continue
        if st & 0x80: run = st; p += 1
        else: st = run
        t, ch = st & 0xF0, st & 0x0F
        d1 = b[p]; p += 1
        if t in (0xC0, 0xD0):
            print(f"    ch{ch} {'PROG' if t == 0xC0 else 'PRESS'} {d1}"); continue
        d2 = b[p]; p += 1
        if t == 0xB0: print(f"    ch{ch} CC{d1}={d2}")
        else: print(f"    ch{ch} ev{t:02X} {d1} {d2}")

def main(path):
    a = open(path, 'rb').read()
    i = a.find(b'OTSc')
    if i < 0:
        print("Este .STY no trae chunk OTSc"); return
    size = struct.unpack('>I', a[i+4:i+8])[0]
    p, end, k = i + 8, min(len(a), i + 8 + size), 0
    print(f"OTSc en {i}, {size} bytes")
    while p + 8 <= end:
        tag = a[p:p+4]; sz = struct.unpack('>I', a[p+4:p+8])[0]
        print(f"  chunk {tag!r} ({sz} bytes)  -> OTS {k+1} = Main {'ABCD'[k] if k < 4 else '?'}")
        if tag == b'MTrk': dump_track(a[p+8:p+8+sz]); k += 1
        p += 8 + sz

if __name__ == '__main__':
    main(sys.argv[1])
