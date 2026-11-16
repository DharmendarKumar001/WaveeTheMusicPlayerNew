# Wavee Music Player 🎵

**Wavee** is a modern, high-performance offline and local music player built natively for Android using Jetpack Compose, Material 3, and modern Android architecture best practices.

Designed with a focus on refined atmospheric minimalism, smooth single-thumb ergonomics, and fluid kinetic UI responsiveness, Wavee delivers an effortless music browsing and playback experience.

---

## ✨ Features

- **Home ("For You"):** Quick access to recently played tracks, most played songs, favorite tracks, and last added music.
- **Songs Management:** Complete audio track lists with sorting, metadata display, quality indicators (e.g., FLAC, Hi-Res), and device storage metrics.
- **Artists & Artist Detail:** 
  - Dynamic 2-column artist grid with visual art gradients and track counts.
  - Rich **Artist Detail** screen featuring artist hero headers, bio, popular songs ranking, *Play All*, *Shuffle*, and favorite toggling.
- **Albums View:** Comprehensive album grid displaying cover art, track counts, release years, and album durations.
- **Playlists & Folder Sync:** Curated playlists, folder auto-sync status, and custom collection management.
- **Favorites & Offline Hub:** Instant access to favorited songs and offline storage distribution.
- **Mini-Player Dock:** Floating persistent playback bar with a 2dp progress track and playback controls (Play/Pause, Skip, Previous, Queue).
- **Dual Dynamic Theming:** Full support for both **Dark Mode** (*Fluid Acoustic*) and **Light Mode** (*Modern Kinetic Minimalism*).

---

## 🛠️ Architecture & Tech Stack

Wavee is built strictly following Android's recommended architecture principles:

- **Language:** 100% [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) + [Material 3](https://m3.material.io/)
- **Architecture Pattern:** MVVM (Model-View-ViewModel) with Unidirectional Data Flow (UDF)
- **Dependency Injection:** [Hilt](https://developer.android.com/training/dependency-injection/hilt-android) (`@HiltViewModel`)
- **Async & Reactive Streams:** Kotlin Coroutines & `StateFlow` / `Channel` / `collectAsStateWithLifecycle`
- **Navigation:** [Navigation Compose](https://developer.android.com/guide/navigation/design) with Type-Safe Routes (`kotlinx.serialization`)
- **Playback Engine:** [Jetpack Media3](https://developer.android.com/media/media3) (`ExoPlayer` & `MediaSession`)
- **Image Loading:** [Coil 3](https://coil-kt.github.io/coil/)
- **Persistence & Preferences:** [Room](https://developer.android.com/training/data-storage/room) & [Preferences DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- **Annotation Processing:** [KSP](https://kotlinlang.org/docs/ksp-overview.html) (Kotlin Symbol Processing)

---

## 🎨 Design System

The app adheres to a bespoke design specification (`design.md`):

- **Dark Theme (*Fluid Acoustic*):** Deep obsidian-slate canvas (`#121319`), luminous lavender violet primary accents (`#BBA4FF`), and subtle surface stratification.
- **Light Theme (*Modern Kinetic Minimalism*):** Luminous off-white background (`#F8F9FF`), crisp slate typography, and electric violet acoustic triggers (`#7C3AED`).
- **Typography:** Inter & Plus Jakarta Sans typography scales.
- **Shapes & Elevation:** Organic pill-shaped controls (`PillShape`), rounded cards (`CardShape`), and ambient shadow layers.

---

## 📁 Project Structure

```
com.dharmendar.waveethemusicplayer
├── data/
│   ├── local/              # Room database & DataStore preferences
│   ├── repository/         # Data repositories (e.g. FakeHomeRepository)
│   └── model/              # Local data entities
├── di/                     # Hilt dependency injection modules
├── domain/
│   ├── model/              # Domain models (Song, Artist, Album, Playlist)
│   └── repository/         # Repository interfaces
├── ui/
│   ├── components/         # Shared reusable UI elements (MiniPlayer, TopTabsNavigation)
│   ├── navigation/         # NavHost and type-safe Screen destinations
│   ├── screens/
│   │   ├── albums/         # Albums Screen & ViewModel
│   │   ├── artistdetail/   # Artist Detail Screen & ViewModel
│   │   ├── artists/        # Artists Screen & ViewModel
│   │   ├── favorites/      # Favorites Screen & ViewModel
│   │   ├── home/           # For You / Home Screen & ViewModel
│   │   ├── playlists/      # Playlists Screen & ViewModel
│   │   └── songs/          # Songs Screen & ViewModel
│   └── theme/              # Color, Dimens, Shape, Theme, and Type tokens
└── WaveeApplication.kt     # Hilt Application entry point
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio:** Ladybug (2024.2.1) or newer
- **JDK:** Version 11 or higher
- **Android SDK:** Target SDK 37 / Minimum SDK 24

### Building & Running
1. Clone the repository:
   ```bash
   git clone https://github.com/dharmendar/WaveeTheMusicPlayer.git
   cd WaveeTheMusicPlayer
   ```
2. Open the project in Android Studio.
3. Sync Gradle project files.
4. Run the application on an Android emulator or physical device running Android 7.0 (API 24) or higher.

To build the debug APK via CLI:
```bash
./gradlew assembleDebug
```

---

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.
