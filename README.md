# Waver 🎵

A local Hi-Res Android music player built 100% with **Material 3 Expressive** design, **Jetpack Compose**, **Media3 (ExoPlayer + FFmpeg)**, and **Jetpack Glance**.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-M3%20Expressive%201.5.0-4285F4?logo=jetpackcompose&logoColor=white)
![AGP](https://img.shields.io/badge/AGP-9.0%2B-3DDC84?logo=android&logoColor=white)
![Min SDK](https://img.shields.io/badge/API-26%2B-brightgreen)

---

## Screenshots

| Library & Format Badges | Full-Screen Now Playing |
| :---: | :---: |
| ![Library](<img width="100" height="200" alt="homepage" src="https://github.com/user-attachments/assets/b00d3240-63e3-4257-bcc7-32874ad3fbd7" />
) | ![Now Playing](<img width="100" height="200" alt="homepage" src="https://github.com/user-attachments/assets/a7a1a032-3f32-4d35-a8dd-cc6f332d4dfd" />
) |

*(Add your screenshots to `docs/screenshots/` to display them here.)*

---

## Features

### Material 3 Expressive UI & Motion
- **Spring Physics (`MotionScheme.expressive()`):** Bouncy spatial animations across playback controls, play/pause squircle-to-circle morphing, and active track highlights.
- **Dynamic Album-Art Theming:** Extracts vibrant tones from the currently playing track via AndroidX Palette to dynamically theme the full-screen player, mini-player pill, and accents.
- **Interactive Wavy Scrubber:** Built with `LinearWavyProgressIndicator` + touch scrubbing that animates while playing and flattens smoothly when paused or seeking.
- **Adaptive & Monochrome Themed Icon:** Scalloped M3 Expressive music badge supporting Pixel Material You dynamic themed icons.

### Universal Local Audio & Hi-Res Support
- **All Formats Supported:** Plays `FLAC`, `WAV`, `M4A` (AAC & ALAC), `MP3`, `OPUS`, `OGG`, `AIFF`, `WMA`, `APE`, and `DSF` via Media3 ExoPlayer with the FFmpeg extension renderer (`EXTENSION_RENDERER_MODE_PREFER`).
- **Live Audio Specs Pill:** Displays real-time sample rate, bitrate, and codec (e.g., `48.0 kHz • 1746 kbps • FLAC`) on the Now Playing screen.
- **Color-Coded Format Tablets:** Quick-glance audio format badges in song listings:

| Format | Badge Theme |
| :--- | :--- |
| **FLAC** | Golden |
| **WAV / AIFF / DSF** | Cyan-Platinum |
| **M4A / ALAC** | Warm Coral |
| **MP3** | Electric Blue |
| **OPUS / OGG** | Emerald |
| **AAC** | Orchid |

### Library, Playlists & Widgets
- **Multi-Tab Library:** Browse by **Songs**, **Albums**, **Artists**, and **Playlists**, plus instant search filtering by title, artist, or audio format.
- **Local Playlists & Favorites:** Create custom playlists, add tracks from any tab or the Now Playing screen, and toggle Favorites from the bottom action dock.
- **Floating Mini-Player:** Album-art-tinted pill floating above the bottom navigation bar with previous, play/pause, and next controls.
- **Jetpack Glance M3 Widget:** Dynamic-color home screen widget synced directly with the background `MediaSessionService`.

---

## Tech Stack

- **UI:** Jetpack Compose, Material 3 Expressive (`1.5.0`), `androidx.graphics:graphics-shapes`
- **Audio Engine:** Jetpack Media3 ExoPlayer (`1.11.0`), Media3 Session, Jellyfin Media3 FFmpeg Decoder
- **Widgets:** Jetpack Glance (`1.2.0`) with `GlanceTheme`
- **Image Loading & Color Extraction:** Coil 3 (`coil-compose`), AndroidX Palette (`palette-ktx`)
- **Build System:** Android Gradle Plugin `9.0+` (built-in Kotlin support), Gradle Version Catalog (`libs.versions.toml`)
