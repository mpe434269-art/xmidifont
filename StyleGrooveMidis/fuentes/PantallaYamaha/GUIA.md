# Pantalla principal tipo Yamaha: Left, Right 3 y partes del ritmo

## Fuentes consultadas
- Manual de referencia del Yamaha SX900 (seccion Keyboard Voices / Split Point, p. 45).
- Manual del PSR-S950 (p. 35) y del Tyros 3 (p. 34): Split Point, Left Hold, Right 1-3.
- Foro psrtutorial (funcionamiento de Left, Left Hold y ACMP).

## Como funciona en un Yamaha (resumen)
- El Split Point por defecto es F#2 (nota MIDI 54; en Yamaha C3 = 60). Con LEFT encendido las teclas por debajo del punto tocan la voz Left y las de arriba las voces Right.
- LEFT HOLD: la voz Left sigue sonando al soltar las teclas (como el pedal de sustain) hasta que se para el ritmo o se toca otro acorde.
- En los SX/Tyros Right 3 tiene su propio punto de division: la zona alta se reparte entre Right 1/2 y Right 3.
- Con ACMP encendido, tocar en la zona de acordes tambien hace sonar la voz Left.

## Que hace la app
- Left = canal 3 (comparte canal con la voz de cuerdas del acorde parado). Right 1 = canal 0, Right 2 = canal 1, Right 3 = canal 4. Canal 2 = bajo del acorde parado.
- Valores por defecto: Left = Strings Ensemble 1, Right 3 = Steel Guitar.
- Left Hold se implementa con el pedal de sustain (CC 64) del canal 3 y se suelta al parar el ritmo.
- Las partes del ritmo se silencian con `Synth.setMute`: el motor descarta las notas nuevas de ese canal y la app apaga las que suenan.
- Todo sin probar en dispositivo.
