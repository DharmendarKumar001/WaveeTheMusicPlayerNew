# Wavee Music Player 🎵

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Media3](https://img.shields.io/badge/Audio-Jetpack%20Media3%20ExoPlayer-FF6F00)](https://developer.android.com/media/media3)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**Wavee** is a modern, high-performance offline and local music player built natively for Android using Jetpack Compose, Material 3, and modern Android architecture best practices.

Designed with a focus on refined atmospheric minimalism, smooth single-thumb ergonomics, and fluid kinetic UI responsiveness, Wavee delivers an effortless local music browsing and playback experience.

---

## 📱 Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center"><b>For You</b></td>
      <td align="center"><b>Songs</b></td>
      <td align="center"><b>Now Playing</b></td>
      <td align="center"><b>Queue</b></td>
    </tr>
    <tr>
      <td><img src="screenshots/For_You_With_Favourites.png" width="200" alt="For You Screen"/></td>
      <td><img src="screenshots/Songs.png" width="200" alt="Songs Screen"/></td>
      <td><img src="screenshots/Now_Playing.png" width="200" alt="Now Playing Screen"/></td>
      <td><img src="screenshots/Queue.png" width="200" alt="Queue Bottom Sheet"/></td>
    </tr>
    <tr>
      <td align="center"><b>Favourites</b></td>
      <td align="center"><b>Artists</b></td>
      <td align="center"><b>Albums</b></td>
      <td align="center"><b>Playlists</b></td>
    </tr>
    <tr>
      <td><img src="screenshots/Favourites.png" width="200" alt="Favourites Screen"/></td>
      <td><img src="screenshots/Artists.png" width="200" alt="Artists Screen"/></td>
      <td><img src="screenshots/Albums.png" width="200" alt="Albums Screen"/></td>
      <td><img src="screenshots/Playlist_With_Songs.png" width="200" alt="Playlists Screen"/></td>
    </tr>
    <tr>
      <td align="center"><b>Artist Detail</b></td>
      <td align="center"><b>Album Detail</b></td>
      <td align="center"><b>Playlist Detail</b></td>
      <td align="center"><b>Playlist Edit</b></td>
    </tr>
    <tr>
      <td><img src="screenshots/Artist_Detail.png" width="200" alt="Artist Detail Screen"/></td>
      <td><img src="screenshots/Album_Detail.png" width="200" alt="Album Detail Screen"/></td>
      <td><img src="screenshots/Playlist_Detail_Empty.png" width="200" alt="Playlist Detail Screen"/></td>
      <td><img src="screenshots/Playlist_Edit.png" width="200" alt="Playlist Edit Dialog"/></td>
    </tr>
  </table>
</div>

---

## ✨ Features

- **Home ("For You"):** Quick access to recently played tracks, most played songs, favorite tracks, and last added music.
- **Audio Engine & Notification Media Controls:**
  - Robust background playback powered by **Jetpack Media3 `MediaSessionService`**.
  - Lockscreen and notification media controls with metadata, artwork, scrubbable progress bar, and Play/Pause/Skip actions.
  - Automatic audio focus management (incoming calls, GPS notifications) and noisy audio disconnection handling.
- **Interactive Queue & Reordering:**
  - Smooth bottom-sheet queue management with 60fps drag-to-reorder (`ReorderableItem`).
  - **Queue Favourite Toggle:** Heart/unheart the currently playing track directly from the Queue bottom sheet card.
  - Up-next track durations and continuous Autoplay toggle.
- **Favorites & Offline Hub with Dynamic Sorting:**
  - **Favourite Sort:** Multi-criteria sorting menu to sort favorite tracks by **Recent / Date Added**, **Title**, **Artist**, and **Duration**.
  - Total liked songs count, cumulative listening duration, and offline storage readiness.
- **Universal Now Playing Navigation:**
  - Direct one-tap jump from any screen or mini-player into the full-screen **Now Playing** experience (available across **Artist, Artist Detail, Album, Album Detail, Playlist, Playlist Detail, Favourites, Songs, and Home**).
- **Songs Management:** Complete audio track lists with sorting, metadata display, quality indicators (e.g., FLAC, Hi-Res, Lossless 24-bit), and device storage metrics.
- **Artists & Artist Detail:** 
  - Dynamic 2-column artist grid with visual art gradients and track counts.
  - Rich **Artist Detail** screen featuring artist hero headers, bio, popular songs ranking, *Play All*, *Shuffle*, and favorite toggling.
- **Albums & Album Detail:** Comprehensive album grid and detailed tracklist views displaying cover art, track counts, release years, and album durations.
- **Playlists & "Add Songs" Sheet:** Curated playlists, custom collection management, and multi-select track picker.
- **Mini-Player Dock:** Floating persistent playback bar with a 2dp progress track and playback controls (Play/Pause, Skip, Previous, Queue toggle).
- **Dual Dynamic Theming:** Full support for both **Dark Mode** (*Fluid Acoustic*) and **Light Mode** (*Modern Kinetic Minimalism*).

---

## 🛠️ Architecture & Tech Stack

Wavee is built strictly following Android's recommended architecture principles:

- **Language:** 100% [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) + [Material 3](https://m3.material.io/)
- **Architecture Pattern:** MVVM (Model-View-ViewModel) with Unidirectional Data Flow (UDF)
- **Dependency Injection:** [Hilt](https://developer.android.com/training/dependency-injection/hilt-android) (`@HiltViewModel`, `@AndroidEntryPoint`)
- **Async & Reactive Streams:** Kotlin Coroutines & `StateFlow` / `Channel` / `collectAsStateWithLifecycle`
- **Navigation:** [Navigation Compose](https://developer.android.com/guide/navigation/design) with Type-Safe Routes (`kotlinx.serialization`)
- **Playback Engine:** [Jetpack Media3](https://developer.android.com/media/media3) (`ExoPlayer`, `MediaSession`, `MediaSessionService`)
- **Image Loading:** [Coil 3](https://coil-kt.github.io/coil/)
- **Persistence & Preferences:** [Room](https://developer.android.com/training/data-storage/room) & [Preferences DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- **Drag-to-Reorder Gestures:** [Calvin Reorderable](https://github.com/Calvin-LL/Reorderable)
- **Annotation Processing:** [KSP](https://kotlinlang.org/docs/ksp-overview.html) (Kotlin Symbol Processing)

---

## 🎨 Design System

The app adheres to a bespoke design specification (`design.md`):

- **Dark Theme (*Fluid Acoustic*):** Deep obsidian-slate canvas (`#121319`), luminous lavender violet primary accents (`#BBA4FF`), and subtle surface stratification.
- **Light Theme (*Modern Kinetic Minimalism*):** Luminous off-white background (`#F8F9FF`), crisp slate typography, and electric violet acoustic triggers (`#7C3AED`).
- **Typography:** Inter & Plus Jakarta Sans typography scales.
- **Shapes & Elevation:** Organic pill-shaped controls (`PillShape`), rounded cards (`CardShape`), and ambient shadow layers.

For complete software requirements and specifications, see [`specification/requirement.md`](specification/requirement.md).

---

## 📁 Project Structure

```
com.dharmendar.waveethemusicplayer
├── data/
│   ├── local/              # Room database & DataStore preferences
│   ├── repository/         # Data repositories (Home, Queue, Audio, etc.)
│   └── model/              # Local data entities & mappers
├── di/                     # Hilt dependency injection modules
├── domain/
│   ├── model/              # Domain models (Audio, Artist, Album, Playlist, SortOrder)
│   └── repository/         # Repository interfaces
├── playback/               # Media3 PlaybackService, MediaSession & AudioPlaybackState
├── ui/
│   ├── components/         # Shared reusable UI elements (MiniPlayer, TopTabsNavigation)
│   ├── navigation/         # NavHost and type-safe Screen destinations (NavRoutes)
│   ├── playback/           # Global PlaybackViewModel & PlaybackUiState
│   ├── screens/
│   │   ├── addsongs/       # Add Songs Bottom Sheet & ViewModel
│   │   ├── albumdetail/    # Album Detail Screen & ViewModel
│   │   ├── albums/         # Albums Screen & ViewModel
│   │   ├── artistdetail/   # Artist Detail Screen & ViewModel
│   │   ├── artists/        # Artists Screen & ViewModel
│   │   ├── favorites/      # Favorites Screen, Sorting & ViewModel
│   │   ├── home/           # For You / Home Screen & ViewModel
│   │   ├── nowplaying/     # Full-Screen Now Playing & ViewModel
│   │   ├── playlistdetail/ # Playlist Detail Screen & ViewModel
│   │   ├── playlists/      # Playlists Screen & ViewModel
│   │   ├── queue/          # Queue Bottom Sheet, Drag-and-Drop & ViewModel
│   │   └── songs/          # Songs Screen, Sorting & ViewModel
│   └── theme/              # Color, Dimens, Shape, Theme, and Type tokens
├── utils/                  # Helper utilities (NotificationHelper, Formatters)
└── WaveeApplication.kt     # Hilt Application entry point
```

---

## 🔄 Recent Updates & Changelog

### Latest Release:
- **Added:**
  - **Notification Media Control:** MediaSessionService-powered lockscreen and system notification playback controls with metadata and action handlers.
  - **Favourite Sort:** Multi-order sorting in Favourites screen (Recent / Date Added, Title, Artist, Duration).
- **Fix:**
  - **Navigate To Now Player:** Fixed and unified one-tap navigation to Now Playing across **Artist**, **Artist Detail**, **Album**, **Album Detail**, **Playlist**, **Playlist Detail**, and **Favourites**.
  - **Queue Favourite:** Instant heart/favorite toggle on the active track card inside the Queue bottom sheet without exiting.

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
