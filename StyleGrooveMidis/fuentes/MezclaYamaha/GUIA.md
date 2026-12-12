# Guía de mezcla tipo Yamaha (versión 3.8)

Qué hace, de dónde sale cada decisión y qué es medido, qué es de oído y qué es propio de la app.
Todo está **sin probar en un dispositivo**: se probó el procesado en escritorio con una grabación de la propia app (68 s) y se comparó con una grabación de un PSR-SX600 con el mismo estilo.

## 1. Lo que dicen las fuentes

| Tema | Fuente | Qué dice |
|---|---|---|
| Master EQ | Manual de referencia PSR-SX900/SX700, págs. 103-104 | EQ digital de **8 bandas** (ganancia, Q y frecuencia por banda; por defecto 80, 250, 500, 630, 800 Hz y 1, 4, 8 kHz). 5 tipos de fábrica + 30 de usuario: **Flat** (0 dB en todo), **Powerful** (enfatiza todas las frecuencias), **Mellow** (baja un poco los agudos), **Bright** (sube los agudos), **With Subwoofer** (reduce los graves). No se aplica a canciones de audio, AUX IN ni metrónomo. |
| Master EQ (otra serie) | Manual PSR-S670 | Standard, Mellow, **Loudness**, Powerful, Flat + 2 de usuario. |
| Master EQ (SX600) | Manual PSR-SX600 | 5 bandas (Gain / Q / Freq). |
| Master Compressor | Manual SX900/SX700 (apartado "Editing Master Compressor Settings") | Existe, pero no se pudo leer la lista de tipos. Natural / Rich / Light son nombres de la app. |
| Mezclador por parte | Manuales SX | Volume, Pan, Reverb, Chorus, EQ High/Low por parte. Yamaha **no publica** el paneo de fábrica de cada parte: va dentro de cada estilo. |
| Paneo | psrtutorial.com, hilo "PANNING FOR WIDTH" (Sam Wacker, feb 2025) y hilos de ajustes de fábrica del SX900 | Revisar el paneo de cada canal del estilo; separar instrumentos parecidos (guitarras en direcciones opuestas); batería, voz principal y bajo al centro; piano ≈ 64; izquierda 0 / centro 64 / derecha 127; pensar un escenario fijo; comprobar en mono. Batería de fábrica baja (subirla), bajo unos puntos por debajo de la batería, menos reverb en la batería. |
| Escenario | Yamaha Hub, "Recording basics: the virtual soundstage" | Bombo, caja, bajo y voz al centro; presencia en 4-6 kHz; 250-500 Hz es la zona que más se embarra; con mezcla llena, estrechar los instrumentos estéreo y revisar mono. |

Enlaces:
- https://hub.yamaha.com/proaudio/recording/recording-basics-the-virtual-soundstage
- https://forum.psrtutorial.com/index.php?msg=529917
- https://www.manualowl.com/m/Yamaha/PSR-SX700/Manual/521164?page=103 y `?page=104`
- https://dk.yamaha.com/files/download/other_assets/7/1279207/psrsx900_en_rm_b0.pdf (manual de referencia SX900)

**Importante:** Yamaha no publica frecuencia, ganancia ni Q de cada tipo de EQ ni los parámetros de su compresor. Los números de `xmaster.h` son **de la app**: se ajustaron contra la grabación del SX600.

## 2. Cadena de audio (solo arm64, `libxmaster.so`)

reverb de placa (Dattorro, solo ambiente) → HPF → EQ de 8 bandas (curva medida contra el SX600) → **EQ maestro seleccionable** → imagen estéreo (graves en mono, medios abiertos, ancho ajustable) → **compresor** → saturación suave → limitador con anticipación.

Los ajustes llegan por `XMaster.applyParams(eq, ancho, compresor, ambiente, clásico)` (JNI `setParams`, aplicado en el hilo de audio sin cerrojos).

### Tipos de EQ maestro (frecuencia, ganancia, Q)

| Tipo | Bandas | Compensación de nivel |
|---|---|---|
| Flat | — | 0 dB |
| **Pop** (defecto) | LS 110 Hz +2,2 · PK 1600 Hz −1,8 (Q 0,5) · HS 9,5 kHz +1,0 | −0,6 dB |
| Powerful | LS 100 +2,5 · PK 900 +1,0 · PK 3,5 k +2,0 · HS 9 k +2,5 | −1,5 dB |
| Mellow | LS 150 +0,8 · PK 2,8 k −1,0 · HS 5 k −2,5 | +0,2 dB |
| Bright | PK 300 −0,8 · HS 4 k +3,0 · PK 10 k +1,5 | −1,2 dB |
| With Subwoofer | LS 120 −4,0 · LS 50 −2,0 | +0,6 dB |
| Loudness | LS 90 +4,0 · PK 1,5 k −1,0 · HS 8 k +3,0 | −1,5 dB |

La compensación de nivel está medida con el compresor Rich: todos los tipos quedan a ±0,25 LU entre sí (excepto With Subwoofer, 0,2 LU más bajo a propósito), para que cambiar de tipo no sea solo "más volumen".

### Compresores
- **Natural:** el de siempre (umbral −22 dB, 1,6:1, ataque 12 ms, relajación 180 ms).
- **Rich** (defecto): umbral −24 dB, 2:1, relleno +6,5 dB, ataque 10 ms, relajación 150 ms. Más cuerpo y volumen aparente.
- **Light:** umbral −20 dB, 1,25:1, casi transparente.

### Ancho y ambiente
Ancho: Estrecho ×0,75 · Normal ×1 · Amplio ×1,3 sobre el canal lateral. Ambiente (reverb general): Seco 0,07 · Normal 0,13 · Sala 0,19. Los graves siempre en mono (HPF 90 Hz de 4.º orden en el lateral).
Además, el canal lateral lleva un recorte estrecho (−6 dB, Q 2) en 400 Hz: ahí la app era mucho más ancha que el SX600 (medido: +4,2 dB vs −5,6 dB de lateral frente al centro).

### Modo clásico
`classic = true` desactiva todo lo nuevo: el resultado es **idéntico bit a bit** a la masterización anterior (probado con `cmp` en escritorio). Sin llamar a `setParams` también es idéntico.

## 3. Medidas (grabación de la app antes del master, 68 s, contra el SX600, 148 s)

| | LUFS aprox. | PLR | correlación L/R | error espectral rms* |
|---|---|---|---|---|
| SX600 | −13,1 | 15,1 | 0,82 | — |
| Antes (Flat + Natural) | −15,3 | 16,7 | 0,73 | 3,20 dB |
| **Pop + Rich** (nuevo defecto) | −13,8 | 15,7 | 0,75 | **2,65 dB** |
| Pop + Natural | −15,3 | 16,7 | 0,78 | 2,41 dB |

\* Diferencia por bandas de 1/3 de octava, normalizada por la media de la banda, 40 Hz-16 kHz. Los graves siguen cortos (−6 dB en 40 Hz, −3 dB en 100-160 Hz) porque no quise empujar el subgrave (en altavoz de móvil no suena y consume margen); los medios 630 Hz-2,5 kHz quedan +2 dB por encima.
No hay NaN, el limitador actúa 0,4 dB como máximo y el cambio de ajustes en caliente (probado cambiando cada 3000 muestras) no produce saltos anormales.
Ojo: es **una** grabación y un solo estilo; las voces del SX600 y las del soundfont no son las mismas. Por eso la corrección es parcial.

## 4. Paneo L/R por canal ("perfil de escenario")

Canales de estilo (base 0): 8 percusión, 9 batería, 10 bajo, 11 acorde 1, 12 acorde 2, 13 pad, 14 frase 1, 15 frase 2.

Estudio de 6 estilos de usuario (CC10 que define cada `.sty`; `FAVORITE02.STY` no es SMF estándar y no se pudo leer):
batería/rhy1 44-100 · bajo 52 (uno) · acorde 1 casi siempre derecha (74) · acorde 2 izquierda (52-54) · pad 43-64 (uno a 119) · frase 1 36/52/86 · frase 2 36/64/68. Muchos estilos no definen paneo en varias partes y la app se quedaba en 64.

```
   L  <----------------------- centro ----------------------->  R
 frase1(48)  acorde2(52)  pad(60)  [bombo · caja · bajo]  acorde1(74)  frase2(78)
```

- **Valor por defecto** (cuando el estilo no define paneo): percusión 70, batería 64, bajo 64, acorde 1 → 74, acorde 2 → 52, pad → 60, frase 1 → 48, frase 2 → 78.
- **Si el estilo define paneo se respeta y se ajusta** según la función y la familia de voz (factor de apertura sobre el centro 64):

| Parte / familia GM | Factor |
|---|---|
| Batería (canal 9) | ×0,6 (bombo y caja deben quedar centrados) |
| Percusión (canal 8) | sin cambios |
| Bajo (canal 10) y voces de bajo | ×0,25 / ×0,4 |
| Pianos | ×0,8 |
| Guitarras | ×1,25 (opuestas entre sí) |
| Cuerdas, coros, pads y FX | ×1,35 (envolventes) |
| Metales, cañas, flautas, synth lead | ×0,7-0,9 (solistas al frente) |
| Resto | ×1-1,2 |

  Límites 10-117 (en mono tiene que seguir sonando).
- **Profundidad:** el pad sube su envío de reverb a un mínimo de 54 y las frases a 48 (batería y bajo siguen secos). Es un ajuste moderado sobre lo que ya hacía la app.
- Un paneo movido a mano en el mezclador (barra Pan del diálogo del canal) manda sobre el estilo y sobre el perfil.
- Al cambiar de voz en un canal, el paneo se recalcula con la familia de la voz nueva.
- Interruptor en Ajustes: "Perfil de escenario".

## 5. Cómo recompilar `libxmaster.so`

```
cd StyleGrooveMidis/app/src/main/cpp
clang-18 --target=aarch64-linux-android21 -O2 -ffreestanding -fPIC -shared -nostdlib -fuse-ld=lld \
  -Wl,-z,max-page-size=16384 -Wl,-z,now -Wl,-soname,libxmaster.so \
  -L<libs_vacias_con_libc.so_libm.so_libdl.so> xmaster.c -lc -lm -ldl -o libxmaster.so
```
Con ese comando, compilando el `xmaster.c` anterior, sale un `.so` con el mismo código máquina que el incluido (solo cambia el orden de la tabla PLT).
`laboratorio/` trae el banco de pruebas de escritorio: `run.c` (procesa un WAV con los ajustes elegidos), `eval_cfg.py` + `ms.py` (medidas), `run_sw.c` (cambios en caliente), `test_hook.c` (prueba el gancho y `setParams` sin Android).
