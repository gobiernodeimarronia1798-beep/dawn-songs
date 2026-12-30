# Dawn Songs

Aplicación Android nativa (Kotlin + Jetpack Compose + Material 3) impulsada por **`yt-dlp` + `FFmpeg`** (`youtubedl-android 0.18.1`), diseñada **exclusivamente para descargar y reproducir música** con tema **100% oscuro** en tonos **azul y verde** (botón de descarga verde, resto de la interfaz azul).

> **Aviso:** `yt-dlp` solo funciona con fuentes **sin DRM**. Usa esta aplicación únicamente con audio que tengas derecho a descargar.

## Descargar el APK compilado (GitHub Actions)

1. Abre la pestaña **Actions** de este repositorio.
2. Entra a la ejecución más reciente de **Build Dawn Songs APK**.
3. Baja a **Artifacts** y descarga **`Dawn-Songs-APKs`**:
   - `app-arm64-v8a-release.apk` (la mayoría de móviles Android modernos).
   - `app-armeabi-v7a-release.apk` (equipos antiguos de 32 bits).
4. Instala el archivo en tu móvil (el APK ya sale firmado con clave debug listo para instalar; solo activa *Instalar apps desconocidas*).

## Características principales

- **Solo música (ultra personalizable):**
  - Formatos: `MP3`, `M4A`, `Opus`, `FLAC` (sin pérdida), `WAV` (sin pérdida), `OGG (Vorbis)` y `Original`.
  - Calidad / bitrate: `Mejor (VBR 0)`, `320 kbps`, `256 kbps`, `192 kbps`, `128 kbps`, `96 kbps`, `64 kbps`.
  - FFmpeg: frecuencia de muestreo (`Auto`, `44.1 kHz`, `48 kHz`), canales (`Auto`, `Estéreo`, `Mono`), normalización `loudnorm`, división por capítulos (`--split-chapters`).
  - Metadatos y carátula incrustados (con conversión opcional a JPG para máxima compatibilidad).
  - Playlists completas, rango de pistas (ej. `1-10` o `1,3,5`), subcarpeta por playlist.
  - Plantillas de nombre personalizables, selector `-f`, omitir duplicados (`--download-archive`), SponsorBlock (`music_offtopic`), nombres ASCII (`--restrict-filenames`), flags libres de `yt-dlp` y **actualizador integrado de `yt-dlp`** (Stable / Nightly).
- **Cola e historial en tiempo real:** servicio en primer plano (`dataSync`) con notificación de progreso y botón **Cancelar**, reintentos y persistencia ligera en JSON (`filesDir/history.json`).
- **Reproductor integrado:** mini-reproductor flotante + reproductor completo con barra de progreso, aleatorio y repetir.
- **Compartir desde otras apps:** filtro `ACTION_SEND` que captura el enlace automáticamente.
- **Ligera y eficiente:** sin Room/KSP, sin Coil/Glide, sin `material-icons-extended`, splits por ABI y R8.

## Compilar localmente (opcional)

```bash
gradle assembleRelease
```
Para generar una sola APK universal, cambia `isUniversalApk = true` en `app/build.gradle.kts`.
