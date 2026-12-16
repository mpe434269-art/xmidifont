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

## Version 3.5 (base: la version que si sonaba el bajo)
- Base: exactamente el zip "bueno" (mismo codigo, mismo master libxmaster, mismo SoundStudio, sin tablas NTT, sin guarda del bajo).
- Anadido: Ride Bell (tecla 53) seco en su propio canal (5): mismo kit, envio de reverb/chorus a 0.
- Anadido: open hi-hat un poco mas fuerte (HAT_TRIM 0.64 -> 0.74; kit sin hi-hat propio 0.58 -> 0.68).
- Anadido: reporte de cierres inesperados (Download/StyleGroove_crash.txt).
- No se toca nada del bajo (canal 10), ni el master, ni el filtro de tono.
- Compilacion igual que el proyecto original: assembleDebug con JDK 17.

## Version 3.6 (voces libres SX700 Restoration Project)
- Se integran los dos bancos del zip SX700-Restoration-Project (CC0): Parte 2 (Vibraphone, GM 11) y Parte 8 (Synth Strings 1 y 2 = GM 50 y 51, FX 2 Soundtrack = GM 97, FX 6 Goblins = GM 101). Van en assets como RestoLibre_P2.sf2 y RestoLibre_P8.sf2 (+17,5 MB).
- Analisis previo: ambos son SF2 2.01 validos (16 bit, 44,1 kHz, bucles dentro de cada muestra, pares estereo enlazados, sin sm24). Parte 2 trae 1 preset; Parte 8 trae 4 (los presets tienen filtro/envolventes propios).
- Como funciona: cuando un canal pide uno de esos 5 programas en el banco GM 0 (MSB 0, LSB 0; desde un ritmo, un MIDI o el selector de voces), el canal usa el soundfont libre. Cualquier otro banco o programa sigue en el soundfont principal. Al pedir otra voz el canal vuelve al soundfont principal.
- Ajustes: nueva opcion "Voces libres SX700 Restoration (CC0)" (activada por defecto, clave rest_libre_on). Al apagarla los canales que las usan vuelven enseguida al soundfont principal.
- Sin ajuste de tono (toneFor) para estas voces: traen sus propios filtros. No se tocan el bajo, el master ni el filtro de tono.
- Los archivos .xiz (ZynAddSubFX) son solo fuentes de las muestras: no se pueden usar en la app; se guardan en fuentes/SX700-Restoration/ como referencia.
- No probado en dispositivo.

## Version 3.7 (Finger Bass de respaldo para el SX700)
- Causa del bajo mudo: el soundfont SX700 actualizado ya no traia el preset banco 0 / programa 33 (Electric Bass Finger). No era un fallo del codigo ni del master.
- Se anade RestoLibre_BajoFinger.sf2 (assets, ~1 MB): 1 preset, 10 muestras mono con bucle (teclas 26-60, el resto se transporta), extraido del propio SX700 GM.
- Solo se usa cuando el soundfont principal es el SX700 (nombre con "sx700"). Con otro soundfont principal no se carga ni se usa.
- Entra por el selector de voces, por los ritmos (banco GM 0) y como respaldo cuando un ritmo pide otro banco que el soundfont no trae. Conserva el ajuste de tono (toneFor) de los bajos.
- Ajustes: "Finger Bass del SX700 (respaldo)" (activado por defecto, clave bass_sx700_on).
- Licencia del banco original: CC BY-NC-SA 4.0; muestras de Yamaha: uso personal. Ver fuentes/FingerBass/LEEME.txt.
- No probado en dispositivo.

## Version 3.8 (mezcla tipo Yamaha: EQ maestro, compresor, ancho, paneo L/R)
- Masterizacion (libxmaster.so, solo arm64) con ajustes en caliente: **EQ maestro** con 7 tipos (Flat, Pop, Powerful, Mellow, Bright, With Subwoofer, Loudness; los 5 primeros salen de los manuales SX900/SX700, Loudness del PSR-S670, Pop es de la app), **compresor** Natural / Rich / Light, **ancho estereo** y **ambiente** (reverb general). Por defecto: Pop + Rich + ancho normal (~1,5 dB mas de volumen y mas cuerpo; el SX600 medido esta ~2 dB por encima del master anterior).
- Todos los tipos de EQ estan nivelados al mismo volumen (medido), para que cambiar de tipo no sea solo "mas volumen".
- **Perfil de escenario (paneo L/R por canal)**: bateria y bajo al centro, acorde 1 derecha / acorde 2 izquierda, pad algo a la izquierda, frase 1 izquierda / frase 2 derecha cuando el estilo no define paneo; si lo define se respeta y se ajusta por familia de voz (cuerdas y pads mas abiertos, guitarras opuestas, piano casi centrado, solistas al frente, bajo casi centrado). Pad y frases con algo mas de ambiente.
- Un paneo movido a mano en el mezclador manda sobre el estilo y sobre el perfil.
- **Modo clasico**: vuelve a la masterizacion anterior, identica bit a bit (probado en escritorio).
- Ajustes: nueva seccion "Mezcla tipo Yamaha" (EQ maestro, compresor, ancho, ambiente, perfil de escenario, modo clasico y guia). Claves: mix_eq, mix_comp, mix_width, mix_rev, mix_pan, mix_classic.
- Archivo nuevo `YamahaMix.java` (guias oficiales y criterios) y `fuentes/MezclaYamaha/GUIA.md` (fuentes, numeros y medidas).
- Importante: Yamaha no publica los numeros de sus tipos de EQ ni de su compresor; los de la app son propios. Todo esta sin probar en un dispositivo; si algo no gusta, "Modo clasico" o apagar el perfil de escenario.


## Version 3.9 (pantalla principal nueva: Left + Right 1-3, partes, Recordings, Audio)
- **Franja de voces**: Left, Right 1, Right 2 y Right 3. Tocar la etiqueta (Right 1/2/3 o Left) la enciende (blanco) o apaga (azul apagado). Tocar la celda abre el selector de voz; mantener pulsada abre el mezclador del canal. Canales: Right 1 = 0, Right 2 = 1, Left = 3, Right 3 = 4.
- **Left como en un Yamaha**: las teclas por debajo del punto de division (por defecto F#2 = nota 54, como el PSR-S950, Tyros 3 y SX900) suenan con la voz Left y las voces Right solo por encima. **Left Hold** mantiene la voz Left sonando al soltar (como el pedal de sustain) hasta parar el ritmo. Con ACMP y el ritmo sonando, los acordes de la zona de acordes tambien tocan la voz Left. Mantener pulsada la etiqueta "Left": elegir el punto de division tocando una tecla, Left Hold, punto de fabrica, voz y mezclador. Right 3 tiene su propio punto de division opcional (por encima solo suena Right 3). El piano marca los puntos de division.
- Limite de la pantalla del telefono: el teclado visible empieza cerca de C4 (nota 60), por debajo del punto de fabrica 54; para usar Left hay que desplazar el piano hacia abajo o subir el punto de division.
- **Iconos de serie** E / SX nuevos y **perilla de tempo** metalica (imagenes aportadas).
- **Selector de voz con 17 banners** de categoria (Piano ... Sound FX y Drumkit); la misma imagen se ve en la celda de la voz. La etiqueta "S.Art" se sustituye por el nombre de la categoria.
- **Partes del ritmo** (kit 1, kit 2, bass, chords, pad, frases): punto azul = activa, rojo = silenciada (tambien con el ritmo sonando; al cambiar de ritmo vuelven a activarse, como en un Yamaha). Canales 8, 9, 10, 11+12, 13 y 14+15.
- **Recordings**: biblioteca de grabaciones (panel gris con microfono) con carpetas (crear, renombrar, mover, borrar), busqueda y reproductor. Al terminar una grabacion de pantalla sale un dialogo para ponerle nombre y GUARDAR (a la carpeta que elijas) o CANCELAR.
- **Panel AUDIO**: play/pausa, anterior, siguiente y VOLUMEN - / + de la reproduccion, sin entrar a la biblioteca. El nombre de la grabacion elegida aparece en el panel gris.
- **Finger Bass**: los ritmos que piden el bajo con una variacion de banco ahora tambien usan el Finger Bass de respaldo (`Synth.melodicBank`).
- Fuentes de Yamaha y detalles en `fuentes/PantallaYamaha/GUIA.md`.
- No probado en dispositivo.

## Version 3.10 (pantallita sobre el molde, botones tipo SX, todo en gris)
- **Pantallita** (`widgets/MoldPanel.java`): se dibuja entera con las medidas exactas del molde (772 x 296 unidades) y del ejemplo: 4 celdas de voz con banner grande y etiqueta Left/Right1-3 pequeña debajo (blanca = activa), panel naranja con icono de serie, nombre, compas, tempo y seccion, panel gris "List / recording" con el nombre de la grabacion elegida, y la fila de partes con punto azul (suena) / rojo (silenciada). Tocar la etiqueta = encender/apagar, tocar la celda = selector con banners, mantener pulsada la celda = mezclador, mantener pulsada la etiqueta = opciones (Left: punto de division y Left Hold; Right 3: su division).
- **Botones** (`widgets/KeyPad.java`) redibujados con el estilo de tus imagenes: Intro/Ending con I II III, Main con A B C D, Break con su simbolo, Auto Fill y Fade anchos, Sustain y Harmony/Arpeggio con texto, Sync Start y Start/Stop en pastilla. LED azul = disponible, naranja = en uso, apagado = oscuro. Son mas grandes: la fila de Tap/Tempo/Transpose/ACMP/REG se hizo mas baja para dar espacio.
- **Todo lo dorado pasa a gris** (estilo SX700): colores, bordes, lineas, botones de acordes, titulos, selector, logo superior y carpetas. Se mantienen en naranja el LED activo, el acorde/seccion seleccionada y los estados "on" de Ajustes.
- No probado en dispositivo.

## Version 3.11 (ritmos .STY: instrumentos y baterias como en un Yamaha)
Revisados 9 ritmos reales (Salsa, Jubilo, Gpo, Banda S815, Cumbia, Balada, Bachata PSR-E463 x2, Montes) contra la especificacion "Style File Format" de Yamaha (tablas CASM) y la lista de voces del PSR-S910/S710.
- **Voces iniciales por parte destino** (`StySection.getSetupEvents`): antes la configuracion inicial del ritmo (SInt) se mandaba al mismo numero de canal y solo del canal 9 al 16. Los ritmos que guardan sus voces en pistas fuente distintas (p.ej. Bachata: guitarras en las pistas 1, 2 y 5, bateria en la 11, bajo en la 13) quedaban con instrumentos equivocados o sin voz. Ahora cada seccion traduce pista fuente -> parte destino con su tabla CASM y manda la voz a la parte correcta (Sub Rhythm, Rhythm, Bass, Chord 1/2, Pad, Phrase 1/2).
- **Voces MegaVoice (banco MSB 8)** (`midi/YamahaVoices.java`): sus programas no son GM (8/0/0 = guitarra nylon, 8/0/17 = bajo electrico, 8/0/56 = metales...). Se pedian como GM y sonaban piano donde iba guitarra y organo donde iba el bajo (Balada, Jubilo). Ahora hay tabla MegaVoice/S.Articulation -> GM; para MSB 9/109 sin tabla se usa el nombre de la pista (Finger B, NylonGtr...) o un instrumento tipico de la parte. Las voces MSB 0 (GM/XG/panel LSB 102-127) y MSB 104 siguen la numeracion GM y se resuelven como antes (banco 0, mismo programa).
- **Percusion en pistas no estandar**: una pista que el CASM manda a Sub Rhythm/Rhythm se toca como ritmo (sin acorde, sin transponer, canal = destino del CASM). Antes, si la bateria venia en una pista distinta de la 9 o 10, no sonaba hasta tocar un acorde y se le aplicaban reglas de acorde.
- **Kits de bateria** (`Synth.resolveStyleKit`): Studio / Power Kit 1-2 (127/0/86-88) -> Studio Kit; Dance, Hip Hop, Break -> Electro; Analog T8/T9 -> Analog; Hit Kit -> Standard. Cuban Kit (126/0/40-41) y Pop Latin Kit (126/0/43-44) usan el Pop Latin Kit. Los kits GM (Room, Rock, Electro, Jazz, Brush...) se piden tal cual y caen al Standard si el soundfont no los trae.
- Si el banco cambia pero el programa es el mismo numero, el programa se vuelve a mandar al entrar en la seccion.
- El retrigger al cambiar de acorde usa la regla de la pista cuyo DESTINO es ese canal.
- Esto es una aproximacion con un soundfont GM: no suena identico al teclado Yamaha (no existen las voces Live!/Cool!/S.Art), pero cada parte lleva ya el instrumento que el ritmo pide.
- No probado en dispositivo; compilado solo por CI.

## Version 3.12 (One Touch Settings: voces del .STY al elegir Main A-D)
- Los .STY de Yamaha guardan hasta 4 OTS en el chunk `OTSc` (pistas MIDI estandar, OTS 1..4 = Main A..D). Ahora se leen y, con **OTS Link** activado (por defecto), al pulsar Main A/B/C/D (y al cargar un estilo) se aplican a Right 1, Right 2, Right 3 y Left: voz, volumen, paneo, reverb y chorus.
- Los .STY sin OTS cargan igual que antes y no cambia nada.
- FUNC -> Interpretacion: interruptor **OTS Link** y boton **Volver a mis voces (sin OTS)** (restaura las voces que habia antes del primer OTS).
- Las voces MegaVoice (MSB 8/9/109) se traducen con `YamahaVoices.toSynth`; el resto va con banco GM 0 y el mismo programa (como el selector de voces), asi que valen los respaldos de `Synth`.
- Un kit de bateria (MSB 126/127) dentro de un OTS no se aplica a una voz del teclado.
- NO cambia el ON/OFF de Right 1-3/Left, ni el ritmo, ni la bateria, ni los canales de estilo 9-16. Los registros REG 1-4 no se tocan.
- **Sin confirmar (hace falta un .STY real con OTS):** la asignacion canal de la pista OTS -> parte (hoy Right1=canal 1, Right2=2, Left=3, Right3=4, constantes en `OtsReader`) y como guarda Yamaha el ON/OFF de cada parte. Para verificarlo: `python3 tools/ots_dump.py ritmo.sty`.
- Archivos nuevos: `midi/OtsReader.java` (Java puro), `xmidi/util/OtsApplier.java`, `tools/ots_dump.py`. Tocados: `StyFile` (lee OTSc), `Drums` (3 enlaces), `ExtraTools` (menu).
- No probado en dispositivo; compilado solo por CI. La lectura se probo en escritorio con datos sinteticos (running status, sysex, archivos truncados y basura).

## Version 3.13 (ruteo de voces por soundfont, editable)
- Nueva tabla **FUNC -> Ruteo de voces por soundfont**: eliges de que `.sf2` (carpeta `sf2`) sale cada familia GM (Piano, Organ, Guitar, Bass, Strings, Brass...) y, con **Agregar ajuste por programa**, un programa concreto (con banco y preset del soundfont). El boton \u25B6 toca una nota de prueba con la regla elegida (canal 3 del teclado, que se restaura despues).
- Orden de busqueda: canal+programa, programa, canal+familia, familia. El modelo ya admite regla por canal (`VoiceRouting.set(..., chan, ...)`); la pantalla solo ofrece familia y programa.
- **Sin reglas el sonido es identico al anterior:** las reglas de siempre (Vibraphone, Synth Strings, FX y Finger Bass de respaldo en `Synth.restSfFor`) siguen siendo el valor predeterminado; una regla del usuario solo gana sobre ellas si su soundfont existe y la voz queda seleccionada. Si falla (archivo borrado, tope de memoria) se usa la voz de siempre.
- Funciona igual para voces de ritmos, mano derecha, Left y SoundStudio porque se engancha en `Synth.routeRest` (lo usan `programChange0` y `setPreset`). No afecta a baterias/kits ni al canal de percusion.
- Persistencia en preferencias (`voice_routing_rules`, `voice_routing_on`), texto simple `F|familia|canal|archivo|banco|preset;P|programa|...`. **Exportar/Importar** copia y pega esa tabla por el portapapeles. **Restaurar valores originales** la borra.
- **Limites:** como maximo `Synth.MAX_USER_SF` = 4 soundfonts extra cargados a la vez (RAM; cada .sf2 tarda en cargar la primera vez). Al pasar el tope se descarta uno que ningun canal use; si todos estan en uso, esa voz suena como siempre. Soundfonts internos de la app (RestoLibre, OpenHat, kits, guitarras) no aparecen en la lista.
- No se puede saber desde Java si el banco/preset pedido existe dentro del .sf2: si no existe, la voz puede quedar muda; usar \u25B6 para comprobarlo.
- Archivos nuevos: `xsynth/VoiceRouting.java` (modelo, Java puro salvo la persistencia), `xmidi/VoiceRoutingUi.java`. Tocados: `Synth` (routeRest, carga/descarga perezosa, refreshRouting, prueba), `ExtraTools` (boton en FUNC).
- No probado en dispositivo; compilado solo por CI. El modelo de reglas (prioridades, importar/exportar, rangos) se probo en escritorio con un arnes Java.

## Version 3.14 (efectos por voz)

FUNC -> "Efectos". Todo en Java sobre lo que ofrece el motor; los valores por defecto (Original / Ninguno) no cambian el sonido.
- Interruptor "Efectos activados": apagado = reverb y chorus originales y ningun efecto por parte.
- Reverb por tipo: Original, Room, Hall, Plate, Stage, Catedral (presets de `midiPlayerReverb`). Chorus: Original, Suave, Celeste, Flanger (presets de `midiPlayerChorus`). Son GLOBALES: el motor no tiene reverb/chorus distinto por voz (solo envio CC91/CC93).
- Por parte (Right 1-3, Left, Bajo, Acordes, Pad, Frases): Ninguno, Rotary lento, Rotary rapido (paneo oscilante tipo Leslie, cada 45 ms) o Eco (2 repeticiones mas suaves; tiempo = corchea con puntillo segun el tempo al abrir la pantalla).
- Se guarda en preferencias con claves `drums_fx_*`, asi que REG 1-4 las guardan y recuperan solas.
- NO hecho: overdrive para guitarras. `libxmaster.so` es precompilada (el CI no compila `cpp`) y el motor no tiene distorsion; no se invento nada. Alternativa real: recompilar libxmaster con NDK en el PC y subir la .so nueva.
- Valores de reverb/chorus puestos por criterio, sin oirlos en el telefono.

## Version 3.15 (modo Keyboard Connected: teclado MIDI real y acordes con los dedos)

El boton M ahora cicla **Auto -> Manual (pads) -> Keyboard Connected -> Auto** (icono "K" en el nivel 2). No se guarda en preferencias: la app arranca siempre en Auto.
- **Pantalla:** en Keyboard Connected se ocultan el piano y los pads de acordes; el resto se estira. Una capa oscura dice "Piano not connected"; al conectar un teclado pone "Connected" en verde 1,5 s y se quita. Si se desconecta, vuelve la capa y se sueltan las notas. La barra superior (con M) sigue tocable.
- **Entrada MIDI** (`xmidi/MidiKeyboard.java`, `midi/MidiInParser.java`): android.media.midi, teclados USB (OTG) y Bluetooth LE MIDI ya conocidos por Android. Analizador con running status, varios mensajes por paquete, tiempo real intercalado, SysEx ignorado y note-on con velocidad 0 = note-off. Soporta sustain (CC64), rueda de modulacion (CC1) y pitch bend. Los cambios de programa del teclado se ignoran. Todo defensivo: sin MIDI o sin dispositivo no falla.
- **Detector de acordes** (`xmidi/util/ChordDetector.java`, Java puro): Single Finger, Fingered, Fingered on Bass, Multi Finger (por defecto) y Full Keyboard. Compara con los 34 tipos de `Chords.CBASES` probando cada nota como raiz; prefiere raiz = nota mas grave (C6 con C abajo, Am7 con A abajo), tipos simples en empates, admite quinta omitida y detecta inversiones. Fingered on Bass devuelve `chord.bass` (C/E). Single Finger: raiz = tecla mas aguda; negra a la izquierda = m, blanca = 7, ambas = m7.
- **Zona de acordes:** con ACMP encendido, las teclas por debajo del punto de division (el mismo de Left, `rightHand.getLeftSplit()`) forman el acorde; solo suenan si Left esta encendido. Las de arriba tocan Right 1-3. Con ACMP apagado todo va a la mano derecha. En Full Keyboard no hay zona: se detecta con todo el teclado (hacen falta 3 notas) y todo suena como melodia.
- **El acorde se mantiene** al soltar las teclas mientras suena el ritmo. Con el ritmo parado y ACMP: stop chord (bajo + cuerdas) solo mientras se mantiene. Si Left esta encendido en esa situacion solo suena el bajo (las cuerdas del stop chord usan el canal de Left, que ya suena con tus teclas). Sync Start arranca con el primer acorde, como con los pads.
- **Configuracion:** pulsacion larga en M (solo en Keyboard Connected): tipo de digitacion, aprender punto de division tocando una tecla (se guarda como el de Left) y lista de dispositivos Bluetooth ya emparejados para abrirlos como BLE MIDI (pide permiso BLUETOOTH_CONNECT en Android 12+). Digitacion guardada en `drums_kb_fingering`.
- **Refactor pequeno en Drums:** `stopChordDown`/`leftChordDown` aceptan un `Chords.Chord` (los de boton siguen igual). `Chords.Chord` gana el campo `bass` (-1 = ninguno).
- **Aviso sobre la tabla de acordes:** `Chords.CBASES[18]` (dim7) trae {0,3,6,8}; un dim7 real es {0,3,6,9}. No se toco (es del Turno 1 y cambia el sonido del ritmo); el detector lo reconoce con {0,3,6,9}.
- **Bajo distinto en el ritmo:** el campo `bass` ya se rellena, pero el motor de estilo (`StySection.transposeNote`) todavia usa la raiz. Solo el stop chord usa el bajo distinto. Queda para el Turno 1.
- Pruebas de escritorio en `tools/tests/` (detector: C, Cm, C7, Cm7, Cmaj7, Csus4, Cdim, Caug, Cdim7, C6 vs Am7, inversiones, quinta omitida, C/E, C/G, Single/Multi/Full; analizador MIDI: 13 casos). Todas pasan.
- Manifiesto: `uses-feature` midi, usb.host y bluetooth_le (todos opcionales) y permiso BLUETOOTH_CONNECT.
- No probado en dispositivo; compilado solo por CI. El usuario no tenia teclado MIDI para probar.

## Version 3.16 (acordes con bajo, transporte que conserva acordes, piano que transpone)

- **Transporte sin perder acordes:** los 18 pads guardan una "base" (lo que elegiste) y TRANSPOSE solo suma semitonos a la raiz; el tipo (m, 7, sus4...) y el bajo se conservan. Dm7 con +2 muestra Em7; al volver a 0 vuelve Dm7. Si editas un pad con transporte activo, la base se corrige restando el transporte. Se guarda en `drums_chords_base` (ademas de `drums_chords18`, los pads vistos, por compatibilidad); entra solo en los REG 1-4 porque empieza por `drums_`. Un REG viejo (sin base) se carga igual: la base se deduce de los pads vistos.
- **Piano transpuesto:** con TRANSPOSE las teclas de la pantalla (Right 1-3, Left, armonia) suenan N semitonos mas arriba/abajo (C suena D con +2). Los valores 7-11 del boton se leen como -5..-1 para el piano. La bateria/percusion no se toca. El teclado MIDI del modo Keyboard Connected tambien transpone (notas y acordes detectados). La tecla suelta la nota con la que sono, aunque cambies el transporte con ella pulsada.
- **Acordes con bajo (slash, C/E):** pulsacion larga en un pad -> eliges el acorde -> pregunta "Bajo (opcional)" (Sin bajo distinto, o C/C#, C/D...). El pad muestra `C/E`. Las pistas de bajo del ritmo (tabla Bass en SFF1, bit 7 "Bass on" de NTT en SFF2; campo nuevo `StyControl.bassOn`) cambian la fundamental por la nota del bajo; las demas notas de la linea no cambian. Las pistas de acordes no se tocan. El stop chord y la armonia ya usaban `chord.bass`.
- **Revision del motor (punto 1 del plan):** la mascara `chordMute` (34 bits, bit n = tipo n) ya se evaluaba bien para los 34 tipos; `transposeNote` ya usaba `chord.chords` y las escalas de Ctb2 (melodica, armonica, natural, dorica): no se cambiaron. Si el ritmo no usa una escala, queda igual.
- **Corregido:** `Chords.CBASES[18]` (dim7) era {0,3,6,8}; ahora {0,3,6,9}. Cambia un poco el sonido de dim7 en los ritmos que usen ese tipo.
- Codificacion en preferencias: acorde con bajo = codigo + 10000*(bajo+1). Los codigos viejos se leen igual.
- Cambio de la interfaz `KeyboardConnected.Host`: metodo nuevo `pianoShift()`.
- Pruebas de escritorio en `tools/tests/` (`ChordShiftTest`: transporte, bajo, codificacion, piano; `pkg/.../BassSlashTest`: bajo distinto en transposeNote). Todas pasan; las del detector (Turno 5) siguen pasando.
- No probado en dispositivo; compilado solo por CI.

## Version 3.17 (cierre de pendientes de los turnos 2 y 5)

- **Keyboard Connected:** el nombre del acorde detectado (por ejemplo `Dm7` o `C/E`) aparece en la pantallita naranja, junto al nombre de la seccion.
- **OTS confirmado con estilos reales (Turno 2):** `RICHY_CAMINO.STY` y `JUB_PENTECOSTAL.T567.sty` no traen OTSc, pero los 31 estilos de "S670Styles for PSR-SX600" si (4 OTS cada uno). Resultado: canal 1 = Right 1, 2 = Right 2, 3 = Left, 4 = Right 3 (correcto tal como estaba). Left viene siempre apagado y Right 3 trae una voz fija sin usar.
- **ON/OFF de partes (nuevo):** el sysex `F0 43 73 01 50 08 <parte> 00 <7F|00> F7` da el ON/OFF de cada parte (7F = encendida). `OtsReader.Part.on` lo lee. Al elegir Main A-D con OTS Link activo, se enciende o apaga Right 1, 2 y 3 segun el estilo. Left NO se toca (la decide el usuario, por el punto de division y el ACMP).
- Prueba de escritorio: `tools/tests/pkg/net/duceng/midi/OtsRealTest.java` lee los 31 estilos: 124 OTS, 496 voces, todas se traducen con `YamahaVoices.toSynth`, Left siempre apagado. Sin fallas.
- No probado en dispositivo; compilado solo por CI.

## Version 3.18 (Style Creator - Turno 1: la base)

- **Icono:** `ic_style_creator` (blanco, llave y destornillador) en `res/drawable-hdpi/xhdpi/xxhdpi`; boton `explorer_style_creator` en `action_explorer.xml`, justo despues del piano. Abre `stylecreator.StyleCreatorActivity` (conexion de 3 lineas en `Explorer.onActionClick`, mas la actividad en el manifiesto).
- **Pantalla (horizontal, fondo oscuro):** arriba volver, nombre (toca para renombrar), selector de seccion (las 16: Intro A-C, Main A-D, Fill In AA/BB/CC/DD, Break (Fill In BA), Ending A-C; \u2713 existe, + se crea), pestanas Pistas / Editar / Ajustes, Guardar y ?. Centro: 8 pistas con color, nombre, voz (banco/programa, solo lectura), M, S, Fx (Proximamente), volumen, paneo y sus notas dibujadas. Abajo: inicio, grabar (Proximamente), play/stop, deshacer, rehacer, metronomo (Proximamente), tempo y acorde de prueba (por defecto CM7).
- **Ajustes > Basico:** Nuevo estilo (vacio), Abrir .STY (copia), Guardar como, longitud en compases, compas, tempo, copiar seccion a..., vaciar notas, borrar seccion.
- **Guardar seguro:** "Guardar como" pide nombre y nunca pisa un archivo existente (agrega " (2)"). Un .STY abierto nunca se pisa: se trabaja sobre una copia. Se guarda en la carpeta `sty` y queda como estilo de Ritmos (`drums_sty_path`). Borrador automatico en `files/stylecreator_draft.sty` tras cada cambio (Abrir > "Recuperar borrador").
- **Vista previa:** `StylePreview` arma un `StyFile` con los mismos bytes que se guardarian y lo toca con `StyleEngine` (el mismo motor de Ritmos) con el acorde de prueba. Main A-D en bucle; Intro/Fill/Break/Ending suenan y siguen a Main A.

### API del modelo (`net.duceng.xmidi.stylecreator`, Java puro sin Android)

- `StyleProject.parse(byte[])` / `toBytes()` / `createEmpty(seccion, bpm, num, den, compases)`. Una pista MIDI formato 0 dividida en segmentos por marcador (preludio, SFF1, SInt, secciones) + bloques posteriores (CASM, OTSc, MDB y cualquier otro). Los segmentos que no se tocan se copian **byte por byte**; los bloques que no son CASM tambien. El CASM sin editar sale igual.
- Secciones: `sectionNames()`, `hasSection`, `addSection(nombre, compases)` (se inserta en orden canonico y con CASM por defecto), `removeSection`, `copySection(de, a)` (notas + CASM), `clearSection`, `setSectionBars/getSectionBars`.
- Tempo y compas: `getTempo/setTempo`, `getTimeSig/setTimeSig` ({num, den}); `barTicks()`, `getResolution()`.
- Notas: `getNotes(seccion, canal)` -> `List<Note{tick, dur, key, vel}>`; `setNotes(seccion, canal, lista)` reemplaza solo las notas de ese canal (los CC y cambios de programa quedan). Canales de estilo 8..15 (`FIRST_CH`, `LAST_CH`); ticks relativos al inicio de la seccion.
- Voz y mezcla por canal: `getSetup(canal)` / `setSetup(canal, ChannelSetup{bankMsb, bankLsb, program, volume, pan, reverb, chorus})`, guardados como CC 0/32/7/10/91/93 y cambio de programa en SInt.
- CASM por canal: `getControl(seccion, canal)` (bytes de Ctab/Ctb2), `setControl(seccion, canal, ctab)` (si el CSEG se compartia con otras secciones, se separa solo para esa; se quita el Cntt de ese canal), `getCasm()` con `Casm.copySection/removeSection/sectionNames`, `Casm.defaultCtab(canal)` (igual que `StyControl.defaultFor`, 26 bytes), `ensureDefaultControls(seccion)`.
- Deshacer/rehacer de 50 niveles: cada metodo que cambia algo guarda un paso; `undo()`, `redo()`, `canUndo()`, `canRedo()`.
- Bajo nivel: `segments()`, `trailerChunks()`, `RawEvent` (evento crudo con tick relativo).
- Cambiar algo en la pantalla: llamar `ctx.changed()` despues de modificar el proyecto (guarda borrador, refresca y reinicia la vista previa si esta sonando).

### Para los otros turnos (donde enchufar)

- `StyleCreatorPanels.register(TAB_EDIT | TAB_SETTINGS, "Titulo", ctx -> vista)` o `replaceComingSoon(tab, titulo, fabrica)`; la lista de "Proximamente" esta en `StyleCreatorActivity.registerPanels()` (Turno 2: grabar/piano roll/cuantizar; Turno 3: Assembly; Turno 4: Channel Edit, SFF Edit, Drum Setup y OTS). El panel recibe un `Ctx` con `project()`, `section()`, `channel()` (el canal elegido en Pistas), `changed()` y `toast()`.
- El boton Fx de cada pista y el cambio de voz estan marcados Proximamente (Turno 3); el boton Grabar y Metronomo (Turno 2).
- Guardar un Main nuevo: `ensureDefaultControls` ya deja un CASM por defecto (Rhythm = Root Fixed + Bypass, Bass = tabla Bass, Chord = Chord, Phrase = Melody, fuente CM7).

### Ideas propias anotadas

- El orden de secciones queda canonico al crear (como lo escribe Yamaha).
- Borrador automatico y recuperacion desde Abrir.
- Idea para despues: plantillas de estilo (Pop 8 beat, Ballad 16 beat, Waltz) que cree las secciones con compas y tempo ya puestos, y asistente "duplicar Main A como Main B-D".

### Pruebas

- `tools/tests/StyleCreatorTest.java` (54 comprobaciones): abrir y guardar sin cambios da los mismos bytes; secciones, tempo, compas y notas leidos; OTSc, MDB y un bloque desconocido iguales byte por byte tras editar; CASM sin tocar igual; separacion de CSEG compartido; estilo nuevo; orden de secciones; copiar y borrar secciones (con su CASM); deshacer y rehacer; voz/volumen/paneo; running status heredado a traves de un marcador; validacion con `javax.sound.midi` como lector independiente. Todas pasan (JDK 21).
- No hay `.STY` reales en el repo (no se suben); falta probar con 2 o 3 estilos del paquete S670 en local.

## Version 3.19

Style Creator: grabar en bucle (piano, pads y teclado MIDI), paso a paso, caja de ritmos, piano roll y cuantizar.

## Registro de turnos

### Turno 2 - mpe6447@gmail.com - 2026-12-15
Tarea: One Touch Settings (OTS) leidos del .STY.
Archivos nuevos: midi/OtsReader.java, xmidi/util/OtsApplier.java, tools/ots_dump.py.
Archivos tocados (y por que): midi/StyFile.java (rama OTSc + getOts/getOtsFor), xmidi/Drums.java (applyOts al elegir Main y al cargar estilo; liberar en onDestroy), xmidi/ExtraTools.java (OTS Link + Volver a mis voces).
Decisiones de diseno: solo se tocan las 4 voces del teclado; ON/OFF de partes sin tocar hasta confirmar el formato con un .STY real; `OtsApplier` guarda las voces del usuario antes del primer OTS.
Pendiente / problemas conocidos: confirmar canal->parte y ON/OFF con un .STY real; no existia "Registro de turnos" ni un Turno 1 en la rama al empezar (ultimo commit 9d64ca5), asi que el numero de version puede chocar con el del Turno 1.

### Turno 3 - isaiasquinonez912@gmail.com - 2026-12-15
Tarea: ruteo de voces por soundfont editable por el usuario.
Archivos nuevos: xsynth/VoiceRouting.java, xmidi/VoiceRoutingUi.java.
Archivos tocados (y por que): xsynth/Synth.java (routeRest consulta primero la tabla del usuario; carga perezosa con tope de 4 soundfonts; refreshRouting y playRouteTest; loadRest carga las reglas), xmidi/ExtraTools.java (boton "Ruteo de voces" en FUNC).
Decisiones de diseno: `restSfFor` y las voces libres no se tocaron (son el valor predeterminado); la regla del usuario se prueba antes y, si no aplica, todo sigue igual. Se guarda el programa GM pedido por canal (`reqProg`) para poder re-aplicar la tabla aunque la regla cambie el preset.
Pendiente / problemas conocidos: sin regla por canal en la pantalla (el modelo la soporta); no se verifica que el preset exista dentro del .sf2; el Turno 1 no estaba en la rama al empezar (ultimo commit 88ad098), version 3.13 por si el Turno 1 usa otro numero.
CI: run 49641775655, commit 8136538, D y M en verde (un solo job compila ambas variantes).
No probado en dispositivo.

### Turno 4 - leoquinoquino@gmail.com - 2026-12-15
Tarea: efectos por voz.
Archivos nuevos: xsynth/FxEngine.java, xmidi/FxUi.java.
Archivos tocados (y por que): xsynth/Synth.java (FxEngine.load en loadRest y un gancho FxEngine.onNote al inicio de noteOn), xmidi/ExtraTools.java (boton "Efectos" en FUNC y FxEngine.load tras recuperar un REG), xmidi/Drums.java (FxEngine.load al crear y FxEngine.stop en onDestroy).
Decisiones de diseno: reverb/chorus globales por presets; rotary y eco hechos en Java (hilo propio, ligero); sin overdrive porque libxmaster.so no se recompila por CI.
Pendiente / problemas conocidos: overdrive; el paneo del rotary pisa el paneo del estilo mientras esta activo (se restaura al quitarlo); el eco no se corta con PANICO hasta que terminan sus 2 repeticiones; los numeros de los presets hay que afinarlos de oido.
No probado en dispositivo.
CI: run 49643291447, commit 61f8f08, D y M en verde (un solo job compila ambas variantes).

### Turno 5 - rookieleonel@gmail.com - 2026-12-15
Tarea: modo "Keyboard Connected" (boton M) con teclado MIDI por USB/Bluetooth y deteccion de acordes de mano izquierda.
Archivos nuevos: xmidi/KeyboardConnected.java, xmidi/MidiKeyboard.java, midi/MidiInParser.java, xmidi/util/ChordDetector.java, res/drawable-hdpi/ic_keyboard_mode.png, tools/tests/*.
Archivos tocados (y por que): xmidi/Drums.java (ciclo de 3 estados de M, visibilidad, kbHost, stopChordDown/leftChordDown con Chord, pulsacion larga en M, destroy), xmidi/util/Chords.java (campo `bass`), res/drawable/btn_auto.xml (nivel 2), AndroidManifest.xml (uses-feature midi/usb/ble + BLUETOOTH_CONNECT).
Decisiones de diseno: la capa de estado se agrega al contenedor del contenido (`wapper`), asi la barra superior con M queda fuera y tocable (no hizo falta envolver el layout). El modo se implementa como `kbMode` con `auto=true`; asi no cambia ninguna de las comprobaciones existentes de `auto`. El punto de division es el de Left. El MIDI sigue abierto con la app en segundo plano hasta salir del modo.
Pendiente / problemas conocidos: el Turno 1 no estaba en la rama (ultimo commit e03b5b2): si agrega `bass` a Chords.Chord, es la misma linea (al unir, dejar una sola). `StySection.transposeNote` aun no usa `chord.bass`. No se muestra el nombre del acorde detectado en pantalla. Bluetooth: solo dispositivos ya emparejados en Android; no hay escaneo BLE. CBASES[18] (dim7) esta mal en la tabla.
CI: run 49645472953, commit af51970, D y M en verde (un solo job compila ambas variantes).
No probado en dispositivo.

### Turno 1 - mpe434269@gmail.com - 2026-12-16
Tarea: acordes con bajo distinto (slash), transporte que conserva acordes, piano que transpone, stop chord con acordes transpuestos.
Archivos nuevos: xmidi/util/ChordShift.java, tools/tests/ChordShiftTest.java, tools/tests/pkg/net/duceng/midi/BassSlashTest.java.
Archivos tocados (y por que): xmidi/util/Chords.java (encode/decode con bajo; dim7 corregido), midi/StyControl.java y StyFile.java (campo bassOn), midi/StySection.java (transposeNote usa chord.bass en pistas de bajo), xmidi/Drums.java (base de 18 acordes, applyTonality/restoreChords/saveChords, dialogo "Bajo", piano transpuesto, acorde detectado transpuesto), xmidi/KeyboardConnected.java (Host.pianoShift y notas transpuestas).
Decisiones de diseno: los pads = base transpuesta; la tonalidad sigue siendo 0..11 (el piano la ve como -5..+6). `Chords.Chord.bass` ya lo habia agregado el Turno 5; no se duplico. Con ACMP apagado o ritmo parado, el stop chord usa this.chord / el tag del pad, que ya estan transpuestos.
Pendiente / problemas conocidos: el rango de TRANSPOSE es de una octava (0..11 en circulo), no -12..+12 como un Yamaha. En el modo Keyboard Connected las teclas de la zona de acordes se detectan tal cual y el acorde resultante es el que se transpone. No se muestra aparte la tonalidad con signo.
CI: run 49904989905, commit 2f38abf, D y M en verde (un solo job compila ambas variantes).
No probado en dispositivo.

### Cierre de turnos 2 y 5 - mpe434269@gmail.com - 2026-12-16
Tarea: pendientes del Turno 5 (mostrar el acorde detectado) y del Turno 2 (confirmar OTS con un .STY real).
Archivos tocados: xmidi/Drums.java (nombre del acorde en updateStylePanel; refresco al detectar acorde).
Pendiente: probar en el telefono con un estilo del zip S670 (cambiar Main A a Main B).
No probado en dispositivo.

### Style Creator - Turno 1 - mpe6447@gmail.com - 2026-12-16
Tarea: base (icono, pantalla, modelo del estilo, abrir y guardar .STY, vista previa).
Archivos nuevos: xmidi/stylecreator/{RawEvent, Casm, StyleProject, StyWriter, StylePreview, StyleCreatorPanels, StyleCreatorActivity}.java, res/drawable-hdpi|xhdpi|xxhdpi/ic_style_creator.png, tools/tests/StyleCreatorTest.java.
Archivos tocados y por que: res/layout/action_explorer.xml (boton junto al piano), res/values/strings.xml (`style_creator`), AndroidManifest.xml (actividad), xmidi/Explorer.java (solo el `case` que abre la pantalla), tools/tests/LEEME.txt (como ejecutar la prueba).
Decisiones: modelo y escritor propios en Java puro (StyFile depende de Android y descarta los bytes crudos); segmentos intactos se copian crudos para no perder nada; solo la primera pista (formato 0); StyFile/StyleEngine no se tocaron; la pantalla se arma por codigo (sin XML nuevo) y los turnos 2-4 enchufan paneles con `StyleCreatorPanels`.
Pendiente para el siguiente: grabacion, piano roll, cuantizar y pads (Turno 2); selector de voces y Fx por pista (Turno 3); bucle exacto de Intro/Fill/Ending en la vista previa (hoy siguen a Main A); metronomo; probar con estilos S670 reales.
CI: run 49919873970, commit aa30168, D y M verde (un solo job compila ambas variantes).
No probado en dispositivo.

### Style Creator - Turno 2 - isaiasquinonez912@gmail.com - 2026-12-16
Tarea: grabacion y edicion de notas.
Archivos nuevos: xmidi/stylecreator/{NoteTools, NoteEditor, LoopPlayer, PianoKeysView, GridView}.java, tools/tests/NoteToolsTest.java.
Archivos tocados y por que: StyleCreatorActivity.java (panel del Turno 2, botones Grabar y Metronomo, cierre del editor), StyleCreatorPanels.java (Ctx: synth() y stopPlayback()), StylePreview.java (metronomo).
Decisiones: el editor es una pantalla completa (Dialog) con su propio bucle que toca las notas como estan escritas (CM7); cada toma es un solo paso de deshacer; cuantizar mueve solo el inicio de las notas.
Pendiente para el siguiente: progresion de acordes para Intro/Ending; seleccion por rectangulo; la vista previa de la pantalla principal no sigue los mutes del editor.
CI: run 49921659394, commit ba08b8e, D y M verde (un solo job compila ambas variantes).
No probado en dispositivo.


## Version 3.20 (Style Creator - Turno 3: Assembly y mezclador, nucleo)
- **Editar > Assembly:** ritmo -> seccion -> canales -> escuchar (solo o con mezcla) -> copiar. Copia notas, controles, voz, volumen, paneo, reverb, chorus y CASM; adapta ticks y repite/recorta.
- **Pistas:** boton Fx (reverb y chorus) y menu (duplicar, copiar a seccion, vaciar).

### Style Creator - Turno 3 - leoquinoquino@gmail.com - 2026-12-16
Tarea: Assembly y mezclador (nucleo).
Archivos nuevos: stylecreator/{Assembly, AssemblyUi}.java, tools/tests/AssemblyTest.java.
Archivos tocados y por que: Casm.java (leer/quitar/anadir tablas por pista), StyleProject.java (3 metodos pasan a visibilidad de paquete), StyleCreatorActivity.java (panel, Fx, menu, volumen/paneo por seccion).
Decisiones: la voz se guarda al inicio de la seccion; al copiar Ctb2 a un SFF1 se marca como SFF2 (sin probar en teclado Yamaha); Rhythm 2 comparte volumen/paneo en todo el estilo.
Pendiente del Turno 3: selector de voces, tabla de origen, buscador, favoritos, rellenar secciones vacias, renombrar.
CI: run 49922885625, commit 503ca1f, D y M verde.
No probado en dispositivo.

## Version 3.21 (Style Creator - Turno 3 completo y pulido)
- Selector de voces por categorias con prueba de sonido y kits; renombrar canal; tabla de origen; buscador y favoritos; rellenar secciones vacias.
- Pulido de turnos anteriores: la linea de tiempo muestra las notas de todas las pistas fuente (estilos Yamaha) y la voz sale con su nombre.
- Nombres y origen se guardan en `<estilo>.sty.origen` (solo de la app).
- Pendiente: progresion de acordes para Intro/Ending; seleccion por rectangulo; la vista previa principal no sigue los mutes del editor; editar en piano roll las capas extra.
- No probado en dispositivo.
- CI: run 49923671393, commit 75140db, D y M verde.

## Version 3.22 (Style Creator - Turno 4: edicion avanzada y acabado)

- **Editar > Channel Edit:** Groove (Original Beat detectado, Beat Converter 8/12/16, Swing A-E, Fine Push/Heavy), Dynamics (acento, expandir/comprimir, subir/bajar), Velocity (fijar, sumar, porcentaje, humanizar; por sonido y compases), Bar Copy, Bar Clear y Remove Event. Cada herramienta se puede aplicar a "este canal" o a "todos"; **Escuchar** toca una copia con el cambio y solo **Aplicar** modifica el estilo (un solo paso de deshacer, aunque sean 8 canales).
- **Editar > SFF Edit:** Modo facil (Ritmo, Bajo, Acordes, Pad, Melodia, o todos los canales segun su papel) y Modo experto: Source Root y Source Chord, NTR (Root Trans, Root Fixed, Guitar), NTT (todas las de Ctb2, mas All Purpose / Stroke / Arpeggio para guitarra), NTT Bass, High Key, Note Limit (minimo una octava), RTR (6 reglas), tramos bajo/medio/alto de Ctb2. Probar toca el patron con un acorde de prueba elegido. Si el estilo era SFF1 y eliges Guitar o una escala nueva, se pasa a SFF2 (marcador y tabla Ctb2).
- **Ajustes > Drum Setup:** cambiar instrumento (pasa las notas de un sonido a otro, en esta seccion o en todas) y volumen por sonido (escala la velocidad): ambos se oyen en la vista previa. Paneo, tono, filtro, reverb y chorus por sonido se guardan como sysex XG de Drum Setup dentro de SInt: **los lee un teclado Yamaha, la vista previa de la app NO los aplica** (el motor tiene un kit y un nivel por canal).
- **Ajustes > One Touch Settings:** edita las 4 voces del teclado (Right 1, Right 2, Left, Right 3) de OTS 1-4: voz GM, ON/OFF, volumen, reverb, chorus. Solo cambia lo que se toca; el resto de cada pista OTS y las pistas no editadas quedan igual.
- **Ajustes > Guia rapida** y textos de ayuda "?" actualizados. Ya no queda ningun "Proximamente" registrado.
- **Pulido de turnos anteriores:** (1) `Casm.setControl` escribia siempre la etiqueta `Ctab`, tambien para tablas Ctb2 (SFF2); ahora usa `Ctb2` si la tabla tiene 40 bytes o mas (el teclado habria rechazado el archivo). (2) `StyleProject.batch(Runnable)` agrupa varios cambios en un solo paso de deshacer.

### Archivos y API del Turno 4 (`net.duceng.xmidi.stylecreator`, logica en Java puro)

- `ChannelEdit`: `detectBeat`, `beatConvert`, `swing`, `fine`, `accent`, `expandCompress`, `boostCut`, `velocity`, `humanize`, `barCopy`, `barCopyRange`, `barClear`, `removeEvent`. Siempre devuelven listas nuevas.
- `SffEdit`: lee y escribe tablas Ctab/Ctb2 (`part`, `setPart`, `setAllParts`, `setSource`, `toV2`, `easy`, `describe`). Los bytes que no se editan (nombre, mutes, rasgos especiales, 7 bytes finales de Ctb2) quedan iguales.
- `DrumSetup`: `changeInstrument`, `level`, `keysUsed` y sysex `F0 43 10 4C 30 nn pp dd F7` (`get`, `set`, `clear`).
- `OtsWriter`: `create`, `setPart`, `trackCount`; `StyleProject.getOtsBody/setOtsBody/getOts`.
- `Turn4Ui` (Android): las pantallas.
- Motor: `StySection.GUITAR_ALL_PURPOSE_FOLLOWS_CHORD` (apagado por defecto). Con NTR = Guitar y NTT = All Purpose (valor 0) el motor dejaba las notas sin transponer; el Style Creator lo enciende solo mientras esta abierto, asi la pantalla de Ritmos suena igual que antes. Decidir despues si se enciende tambien alli.

### Decisiones y limites (a decir con la verdad)

- Las formulas de Swing A-E, Push/Heavy y los acentos son interpretacion propia (Yamaha no publica sus numeros). Swing D es exactamente el tresillo.
- Beat Converter: dentro de cada negra la posicion se reescala; la corchea de fuera de 8 beat pasa al tercer tresillo de 12 beat (shuffle).
- RTR y la forma exacta de Stroke / Arpeggio los interpreta el teclado; la vista previa de la app trata Stroke y Arpeggio como transposicion a acorde.
- No pude probar con estilos Yamaha reales en este turno (no hay .STY en el repo). Falta abrir 2 o 3 estilos del paquete S670, cambiar NTT/NTR y compararlos en un teclado.
- Idea propia: "Todos los canales segun su papel" en el modo facil, deteccion del Original Beat, humanizar velocidades y copiar un compas sobre un rango de compases.
- Pendiente: Play Root / Play Chord exactos como el Genos (hoy se prueba el patron completo con un acorde); plantillas de estilo (Pop 8 beat, Ballad 16 beat, Waltz) y asistente "duplicar Main A como B-D" (ideas del Turno 1, no hechas); progresion de acordes para Intro y Ending; seleccion por rectangulo en el piano roll.

### Style Creator - Turno 4 - rookieleonel@gmail.com - 2026-12-16
Tarea: Channel Edit, SFF Edit, Drum Setup, One Touch Settings y acabado.
Archivos nuevos: stylecreator/{ChannelEdit, SffEdit, DrumSetup, OtsWriter, Turn4Ui}.java, tools/tests/Turn4Test.java.
Archivos tocados y por que: Casm.java (etiqueta Ctb2), StyleProject.java (batch, OTS), StyleCreatorActivity.java (registrar paneles, parar vista previa, interruptor de guitarra, ayudas), midi/StySection.java (interruptor de guitarra, apagado por defecto), tools/tests/LEEME.txt.
Decisiones: ver arriba. La edicion de notas actua sobre los canales fuente que alimentan el canal elegido (estilos Yamaha pueden tener varios).
Pendiente para el siguiente: probar en teclado Yamaha y con estilos S670 reales; ver los puntos "Pendiente" de arriba.
CI: etapa 1 run 49927582773 (commit f9968c5) y etapa 2 run 49928203522 (commit 58b1d5c): D y M verde.
No probado en dispositivo.
