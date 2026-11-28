# Third-party notices — Melo Desktop

## libmpv

Melo Desktop descarga en tiempo de compilación el build oficial **libmpv v0.42.0 x86_64 Windows (LGPL)** desde:

https://github.com/mpv-player/mpv/releases/tag/v0.42.0

El archivo `libmpv-2.dll` se extrae a `build/native/mpv` y se carga con JNA. El texto de licencia `LICENSE.LGPL` está incluido en el ZIP oficial. Melo no redistribuye el binario en Git.

## Nunito

`src/main/composeResources/font/nunito_variable.ttf` — SIL Open Font License 1.1, copia en `OFL_Nunito.txt`.

## Material Symbols

Iconos ligados de Google, licencia Apache 2.0.

## Dependencias JVM

JNA, JAudiotagger, Kotlinx Serialization y Compose Multiplatform se resuelven desde Maven Central bajo sus respectivas licencias de código abierto.
