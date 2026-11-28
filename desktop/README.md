# Melo Desktop

**Tu música, tu Melo** — reproductor local para Windows, escrito desde cero en Kotlin + Compose Desktop.

Este proyecto **no contiene código de PixelPlayerDesktop**. Su arquitectura (sidebar, panel de contenido, mini-player) solo se tomó como referencia visual; toda la implementación es propia y reutiliza ideas y recursos de **Melo Android**.

## Licencia

- Melo Desktop: **GPL-3.0-or-later**, igual que Melo Android.
- Fuentes: `nunito_variable.ttf` bajo SIL OFL (`src/main/resources/font/OFL_Nunito.txt`).
- Iconos: Material Symbols (Apache 2.0).
- Logo de Melo: `src/main/resources/icons/melo.png`, propiedad del proyecto.

## Ejecutar

```powershell
.\gradlew.bat :desktop:run
```

El módulo es un *included build* independiente: sus versiones de Kotlin/Compose no afectan al release Android.

## Qué incluye esta fase

- **Nunito como tipografía principal** (variable, todos los pesos).
- Tema Melo: paleta morada del logo, claro/oscuro, squircle, cookie de 9 piezas, pentágono y wave.
- **Sidebar colapsable** a solo iconos (botón chevron), sin dock flotante, con secciones LIBRERÍA y ACCESO RÁPIDO.
- **Tamaño de interfaz ajustable**: Compacto (0,85) / Normal (1) / Grande (1,15) en Ajustes; se aplica por `LocalDensity`.
- **Crossfade A/B** con curvas equal-power y límite de 500–1200 ms en saltos manuales (mismo contrato que Android).
- Configuración JSON: crossfade, duración, salto con crossfade, Modo básico y tema.
- Escáner local de biblioteca (extensiones de Melo) y reproducción de demostración silenciosa.
- Espacios preparados para Biblioteca, Letras, Estadísticas e integraciones opcionales (Canvas/word-by-word).

## Arquitectura

```
audio/     Transition, Envelope, AudioEngine, CrossfadeMixer
data/      MeloSettingsData, SettingsStore, Song/Playlist
library/   LibraryScanner
ui/theme/  Color, Type (Nunito), Shape, Theme
ui/components/  CollapsibleSidebar, MeloIcons
ui/screens/     Home, Library, Player, Settings, Stats
```

El backend `SilentAudioEngine` es temporal: no emite sonido. La siguiente fase sustituye ese contrato por un motor libVLC/JNA manteniendo `CrossfadeMixer` intacto.
