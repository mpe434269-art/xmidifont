# StyleGrooveMidi's - proyecto reconstruido (6 dic)
Reconstruido desde el fuente descompilado del APK 18 (incluye todos los cambios anteriores: kits, master, hi-hat propio, fade, cambio de ritmo suave).
- Build: GitHub Actions (.github/workflows/build.yml) -> gradle :app:assembleDebug.
- libxmaster.so / libxsynth.so van precompiladas en app/src/main/jniLibs (el fuente C de xmaster no se conserva).
- Al venir de una descompilacion, el primer build puede mostrar errores menores de compilacion: mandarlos y se corrigen.

## Transposicion NTT exacta de Yamaha (portada de sra / libsracore, AGPLv3)
- app/src/main/resources/ntt_tables.bin: tablas NTT de Yamaha (34 acordes origen x 34 destino x 12 notas) para Melody, Chord, Bass, Melodic/Harmonic/Natural minor.
- midi/NttTables.java: carga las tablas y aplica el algoritmo de sty_filter_note() (NTR Root Trans / Root Fixed, High Key, limites de nota).
- StySection.transposeNote lo usa para NTT 1-8; Dorian, Guitar y casos raros siguen con el metodo anterior.
- Probado fuera de Android con un acorde C: Maj->min baja E y B; Maj->7th baja B; Gm/F desplazan la octava segun High Key.
- Licencia: sra es AGPLv3; uso personal sin problema, si se distribuye la app hay que abrir su codigo.
