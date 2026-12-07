# StyleGrooveMidi's – proyecto Android Studio

## Cómo compilar el APK
**Opción A – Android Studio (PC):** abre esta carpeta (File ▸ Open), espera el Gradle Sync y pulsa
*Build ▸ Build APK(s)*. El APK queda en `app/build/outputs/apk/debug/`.

**Opción B – solo con el móvil (GitHub Actions):** sube esta carpeta a un repositorio nuevo de GitHub.
En la pestaña *Actions* se ejecuta solo `Build APK` (archivo `.github/workflows/build.yml`) y al terminar
descargas el APK en *Artifacts ▸ XMidi-debug-apk*.

## Qué cambió
- Tema negro + dorado en toda la app (barra superior, listas, guitarra, piano, metrónomo, diálogos).
- Pantalla de ritmos rediseñada (`res/layout/drums.xml`, `voice_panel.xml`, `Drums.java`, `widgets/KeyPad.java`).
- LEDs: naranja = sección actual, azul = disponible, parpadeo al compás en Fill In / Intro / Ending / Break.
- Icono de batería azul/naranja alternando por pulso mientras suena el ritmo.
- BREAK nuevo, AUTO FILL IN y FADE IN/OUT como en el Yamaha, TEMPO BPM y VOLUME STY.
- VOICE RIGHT 1 / 2 (dos instrumentos a la vez; toca el panel para cambiar instrumento, sf2, volumen y reverb).
- HARMONY / ARPEGGIO (toque = on/off, mantener pulsado = elegir tipo).
- Icono nuevo y nombre "StyleGrooveMidi's".
- Archivos de lógica tocados: `StyleEngine.java`, `Synth.java`, `Chords.java`, `RightHand.java` (nuevo), `PianoBoard.java` (arreglo de un error del decompilador).

## Masterizacion nativa (libxmaster.so)
- Codigo: `app/src/main/cpp/xmaster.h` (DSP) y `xmaster.c` (enganche). Binario precompilado solo para arm64-v8a en `jniLibs/arm64-v8a/libxmaster.so`.
- Se engancha en `Enqueue` del buffer-queue OpenSL del motor (variable global `libxsynth.so+0x1a168`) y aplica EQ de 8 bandas, compresor y limitador.
- Recompilar (clang con lld, sin NDK): ver cabecera de `xmaster.c`; necesita librerias stub libc/libm/libdl para enlazar.

## Kits de bateria (Yamaha-SX700 GM)
- Los tres "Standard" del soundfont: 1 = Real Drum Kit, 2 = Standard Kit clasico, 3 = Studio Kit. Los nombres/roles se detectan del soundfont (`Synth.kitRoles`).
- Un ritmo que pide 127/0/0 o 127/0/1 usa el clasico; 127/0/2 -> Studio; 127/LSB>0 -> Real. Cada peticion nueva se anota en `net.duceng/XMidi/kits.log` para ajustar la tabla (`Synth.resolveStyleKit`).
- Open hi-hat (tecla 46) del kit clasico reemplazado por `assets/OpenHat_v1.sf2` (canal auxiliar 6, el hi-hat cerrado/pedal lo corta).

## Ajuste medido contra grabaciones (app vs SX600)
- Bajo: -6,2 dB (la app salia 6 dB mas fuerte), velocidades casi planas (el golpe inicial sobresalia ~3 dB).
- Bateria: -2 dB; open hi-hat propio: ~-10 dB (picos 10 dB sobre el Yamaha).
- El open hi-hat propio (canal 6) y el kit latino (canal 7) ahora siguen el volumen de la bateria: fade in/out y volumen de estilo.
- Secuenciador del estilo: espera activa en el ultimo ~1,2 ms antes de cada golpe (en la grabacion la app tenia ~10 ms de temblor entre golpes; el Yamaha ~2 ms).

### Correccion (2.a pasada)
- Secuenciador: se revirtio la espera activa (no mejoraba y podia quitar CPU al audio).
- Cambio de ritmo en vivo: el volumen baja ~130 ms antes de cambiar y el estilo nuevo entra con rampa de ~280 ms (sin cortes secos).
- Master: la grabacion completa mostraba 4-5 dB de menos en 2-8 kHz y 4 dB en 250-500 Hz. Se subieron esos tramos, compresion mas suave (relacion 1,6), estereo en graves desde 90 Hz y panoramas de acordes mas abiertos.

## Version 3 (base original + mejoras)
- Base: el proyecto original (codigo fuente real, no la reconstruccion descompilada). Mantiene LAME real para grabar MP3, libxmaster y todos los ajustes anteriores.
- Tablas NTT exactas de Yamaha (NttTables + ntt_tables.bin, portadas de sra, AGPLv3) para las notas que no pasan por el ajuste de acordes.
- Reporte de cierres inesperados: Download/StyleGroove_crash.txt (CrashApp).
- Master (xmaster.h) reajustado con grabaciones del mismo ritmo (app sin master vs Yamaha SX600): mas graves (38/70/125 Hz), menos medios (330/800 Hz), menos presencia en 3,2 kHz, compresor 2:1 con ganancia 6 dB y saturacion suave 1,5. Resultado simulado en escritorio: nivel -15,6 dBFS (Yamaha -15,4), factor de cresta 15 dB (Yamaha 15,4), bandas de 1/3 de octava a +-3 dB salvo 40 Hz (+5).
- libxmaster.so recompilado con clang (sin NDK) con los mismos imports/exports que antes. No probado en dispositivo.

## Version 3.1
- NTT exacto restringido a Root Trans y fuera del bajo (con Root Fixed dejaba los acordes del piano siempre en Do; en el bajo repetia notas). Se usa el metodo anterior en esos casos.
- Master: compresor mas suave (umbral -20 dB, 1,6:1, ataque 30 ms, ganancia 4 dB), saturacion 1,2 y graves +3 dB (38/70/125 Hz). Antes la saturacion fuerte y el compresor rapido hundian el bajo en los remates.

## Version 3.2
- Ride Bell (tecla 53) con su propio canal (5) con el mismo kit y envio de reverb/chorus a 0.
- Open hi-hat un poco mas fuerte (HAT_TRIM 0.64 -> 0.74; kit sin hi-hat propio 0.58 -> 0.68).
- Bajo (programas 32-39): siempre banco GM 0 y sin oscurecer el filtro (para el Electric Finger Bass mudo con Yamaha SX700 GM).

## Version 3.3 (bajo mudo con algunos soundfonts)
- Sf2Info: lector minimo de SoundFont 2 (solo pdta) que dice que teclas/velocidades suenan de verdad en el preset del bajo.
- Guarda del bajo (canal 10): si el estilo pide una nota que el preset no tiene, se sube/baja una octava; velocidad limitada al rango con muestras; si el preset no tiene muestras que suenen se usa otro bajo del mismo banco.
- Diagnostico: Download/StyleGroove_bajo.txt con el preset real del bajo (zonas, teclas, velocidades).

## Version 3.4 (vuelta al audio de la version que si sonaba el bajo)
- Revertido a la version anterior: master (xmaster.h y libxmaster.so), filtro del bajo (SoundStudio) y sin tablas NTT en StySection (NttTables.java queda sin usar). Tambien se quito el banco GM 0 forzado del bajo.
- Se conservan: ride bell seco, open hi-hat mas fuerte, CrashApp, guarda de bajo con Sf2Info y diagnostico Download/StyleGroove_bajo.txt.
