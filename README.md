# xmidifont

`StyleGrooveMidis/` = proyecto Android (base: el zip "bueno" donde sonaba el Electric Finger Bass).
El workflow `.github/workflows/build.yml` compila dos APK debug:

- `SGM_D_debug.apk`: la version buena + open hi-hat mas fuerte + ride bell seco + registro de cierres.
- `SGM_M_debug_sin_master.apk`: lo mismo con la masterizacion nativa apagada por defecto (solo para diagnosticar el bajo).
