# Software Requirements Specification (SRS)
## Wavee — Local & Offline Android Music Player

---

### Document Overview
- **Project Name:** Wavee The Music Player
- **Package Name:** `com.dharmendar.waveethemusicplayer`
- **Document Version:** 1.2.0
- **Target OS Version:** Android 14+ (API Level 34–37), Minimum Android 7.0 (API Level 24)
- **Status:** Active / Production Baseline

---

## 1. Executive Summary & Vision

**Wavee** is a native, high-performance offline and local music player engineered for Android with Jetpack Compose, Material 3, and Modern Android Architecture.

Wavee is built around three core pillars:
1. **Atmospheric Minimalism:** Ultra-clean interfaces with dynamic dual theming (*Dark Fluid Acoustic* and *Light Modern Kinetic Minimalism*).
2. **Single-Thumb Ergonomics:** Bottom-anchored interactive sheets, persistent mini-player dock, and accessible touch targets.
3. **Robust Media Playback:** Reliable audio streaming via Jetpack Media3, handling audio focus, headphone disconnects, lockscreen notification media controls, and reactive queue management.

---

## 2. System Architecture & Tech Stack

Wavee strictly adheres to Android's official architectural guidelines (Clean Architecture + MVVM + Unidirectional Data Flow):

| Layer / Concern | Technology / Library | Description |
|---|---|---|
| **UI Framework** | Jetpack Compose + Material 3 | Declarative UI toolkit utilizing custom theme tokens and kinetic animations |
| **Architecture** | MVVM + UDF | Unidirectional Data Flow with `StateFlow` and single-event `Channel` pipelines |
| **Dependency Injection** | Hilt (`@HiltViewModel`, `@AndroidEntryPoint`) | Modular, testable dependency injection graph |
| **Media Playback Engine** | Jetpack Media3 (`ExoPlayer`, `MediaSessionService`) | Robust audio lifecycle, foreground playback, and background continuity |
| **Asynchronous Streaming** | Kotlin Coroutines & Flows | Reactive state emission using `collectAsStateWithLifecycle()` |
| **Navigation** | Navigation Compose (Type-Safe Routes) | Kotlin Serialization-backed type-safe navigation graph |
| **Image Loading** | Coil 3 (`AsyncImage`) | Memory-cached asynchronous album art decoding with custom gradient fallbacks |
| **Local Storage / Media Access** | ContentResolver / MediaStore API + Room | Querying device audio files with scoped storage permission models |
| **List Reordering** | Calvin Reorderable (`ReorderableItem`) | Smooth 60fps drag-to-reorder list gesture physics in the Queue |

---

## 3. Functional Requirements (FR)

### FR-01: Core Audio Engine & Background Playback
- **FR-01.1:** Audio playback MUST run in an isolated `MediaSessionService` (`PlaybackService`) marked with `foregroundServiceType="mediaPlayback"`.
- **FR-01.2:** Audio attributes MUST configure `USAGE_MEDIA` and `CONTENT_TYPE_MUSIC` with automatic audio focus handling (`handleAudioFocus = true`).
- **FR-01.3:** Playback MUST automatically pause when audio becomes noisy (e.g., wired/Bluetooth headphones disconnected).
- **FR-01.4:** The service MUST release resources and stop when playback is completed, paused indefinitely, or when the task is removed from recents.

### FR-02: Notification Media Controls (System Media Control)
- **FR-02.1:** An active playback notification MUST be posted to the system tray and lockscreen via `POST_NOTIFICATIONS` and Media3's built-in session integration.
- **FR-02.2:** Notification MUST display track title, artist name, and album artwork.
- **FR-02.3:** Notification MUST expose standard MediaStyle transport controls:
  - Previous Track
  - Play / Pause Toggle
  - Next Track
  - Scrubbable progress bar (on supported Android versions)
- **FR-02.4:** Tapping the notification body MUST launch or bring `MainActivity` to the foreground using `FLAG_ACTIVITY_SINGLE_TOP` via `sessionActivity`.

### FR-03: Mini-Player Dock
- **FR-03.1:** A persistent mini-player bar MUST display across all primary tab destinations whenever an audio track is active.
- **FR-03.2:** Mini-player MUST include:
  - Album artwork thumbnail with smooth rounded corners.
  - Track title and artist with overflow truncation.
  - 2dp horizontal playback progress indicator line.
  - Play/Pause toggle button.
  - Queue toggle button.
- **FR-03.3:** Tapping the mini-player body MUST navigate to the full-screen **Now Playing** screen.

### FR-04: Full-Screen Now Playing Interface
- **FR-04.1:** High-resolution album artwork with ambient glow and rounded corners.
- **FR-04.2:** Real-time playback scrubber slider with current position and total duration timestamps.
- **FR-04.3:** Primary playback controls: Play/Pause, Skip Next, Skip Previous, Shuffle toggle, and Repeat Mode toggle (Off, All, One).
- **FR-04.4:** Direct Favorite toggle button: Instant state persistence reflecting across all app surfaces.
- **FR-04.5:** Queue entry button: Opens the bottom sheet queue overlaid on top of the playback view.

### FR-05: Queue Management & Dynamic Playlist
- **FR-05.1:** Animated bottom-sheet presentation with gesture dismiss and full-screen expansion.
- **FR-05.2 (Queue Favourite):** Dedicated Favorite toggle button on the active "Now Playing" queue card, allowing users to favorite or unfavorite the active track directly inside the queue without navigating away.
- **FR-05.3:** Interactive track reordering via drag-and-drop gesture handles (`ReorderableItem`).
- **FR-05.4:** Quick swipe or action-driven track removal from the up-next list.
- **FR-05.5:** Total up-next track count and total calculated queue duration metrics.
- **FR-05.6:** Autoplay toggle card allowing continuous track curation.

### FR-06: Navigation & Universal Now Playing Routing
- **FR-06.1:** Type-safe navigation across all destinations using `kotlinx.serialization` routes:
  - `NavRoutes.ForYou`
  - `NavRoutes.Songs`
  - `NavRoutes.Artists`
  - `NavRoutes.ArtistDetail(artistId)`
  - `NavRoutes.Albums`
  - `NavRoutes.AlbumDetail(albumId)`
  - `NavRoutes.Playlists`
  - `NavRoutes.PlaylistDetail(playlistId)`
  - `NavRoutes.AddSongs(playlistId)`
  - `NavRoutes.Favorites`
  - `NavRoutes.NowPlaying`
- **FR-06.2 (Cross-Screen Now Playing Navigation):** Direct tap on the Mini-Player or track item across EVERY screen MUST seamlessly navigate into `NavRoutes.NowPlaying`:
  - From **Home / For You**
  - From **Songs**
  - From **Artists**
  - From **Artist Detail**
  - From **Albums**
  - From **Album Detail**
  - From **Playlists**
  - From **Playlist Detail**
  - From **Favourites**

### FR-07: Library & Songs Hub
- **FR-07.1:** Full indexed list of local audio files with metadata: Title, Artist, Album, Duration, File Size, and Quality indicators (e.g., FLAC, Lossless, 24-bit).
- **FR-07.2:** Quick action controls: Play All, Shuffle Play, and Multi-criteria Sorting (Title, Artist, Duration, Date Added).
- **FR-07.3:** Device storage breakdown card displaying total songs count, gigabytes consumed, and available device memory.

### FR-08: Favourites & Offline Hub
- **FR-08.1:** Dedicated Favourites dashboard showing total liked songs count and combined listening duration.
- **FR-08.2 (Favourite Sort):** Interactive Sort button with dropdown selector allowing dynamic ordering of favorited tracks:
  - Date Added / Recent (`DATE_ADDED_DESC`, `DATE_ADDED_ASC`)
  - Title (`TITLE_ASC`, `TITLE_DESC`)
  - Artist (`ARTIST_ASC`, `ARTIST_DESC`)
  - Duration (`DURATION_DESC`, `DURATION_ASC`)
- **FR-08.3:** Real-time updates when tracks are favorited/unfavorited from Queue, Mini-Player, Songs, or Now Playing.
- **FR-08.4:** Offline storage health indicator displaying ready status.

### FR-09: Artists & Artist Detail
- **FR-09.1:** 2-column artist grid displaying artist profile avatars, album/track counts, and ambient gradients.
- **FR-09.2:** Dedicated Artist Detail view featuring:
  - Hero header with artist art and track count.
  - Quick action buttons: Play All, Shuffle.
  - Top songs list with rank indicators.
  - Discography / Albums section.

### FR-10: Albums & Album Detail
- **FR-10.1:** Comprehensive 2-column album art grid with release year and duration tags.
- **FR-10.2:** Album Detail view with cover art hero, metadata badge, Play All, Shuffle, and full album tracklist.

### FR-11: Playlists & Custom Collections
- **FR-11.1:** Create, rename, and delete custom playlists.
- **FR-11.2:** Playlist Detail view showing track counts and total playtime.
- **FR-11.3:** "Add Songs" bottom sheet allowing multi-selection of local tracks into playlists.

### FR-12: Dual Kinetic Design System
- **FR-12.1:** **Dark Theme (*Fluid Acoustic*):** Obsidian-slate background (`#121319`), elevated surfaces (`#1A1C24`), luminous lavender violet accents (`#BBA4FF`), high-contrast text.
- **FR-12.2:** **Light Theme (*Modern Kinetic Minimalism*):** Luminous off-white background (`#F8F9FF`), crisp slate surfaces (`#FFFFFF`), electric violet accents (`#7C3AED`).

---

## 4. Non-Functional Requirements (NFR)

### NFR-01: Performance & Smooth Rendering
- Compose UI must maintain a consistent **60 fps / 120 fps** refresh rate without dropped frames during scrolling or bottom-sheet drags.
- ViewModel state collections must utilize `SharingStarted.WhileSubscribed(5_000)` to stop background work when UI is in background.

### NFR-02: Playback Latency & Responsiveness
- Track skip and play/pause state transitions must respond within **< 100ms**.
- Audio focus ducking and resumption must be seamless when navigation prompts or phone calls occur.

### NFR-03: Offline-First Operation & Privacy
- Zero cloud dependencies for core music playback. All metadata scanning, playlist management, and favorites are stored strictly on-device.
- Zero analytics tracking or telemetry collection.

### NFR-04: Storage & Permissions
- Compliance with Android 13+ (API 33+) granular permissions: `READ_MEDIA_AUDIO` and `POST_NOTIFICATIONS`.
- Legacy fallback to `READ_EXTERNAL_STORAGE` for API <= 32.

### NFR-05: Battery & Power Optimization
- `PlaybackService` must minimize wake lock duration and delegate lockscreen updates to system `MediaSession`.

---

## 5. Acceptance Criteria Matrix (Recent Features & Fixes)

| ID | Feature / Fix | Verification Criteria | Status |
|---|---|---|---|
| **AC-01** | **Notification Media Control** | Starting playback displays a notification with track metadata, artwork, Play/Pause, Next, Previous controls, and lockscreen media styling. Tapping notification opens app. | ✅ Implemented |
| **AC-02** | **Favourite Sort** | In the Favourites screen, tapping the Sort option opens the sort menu and reorganizes favorite tracks dynamically by Recent, Title, Artist, or Duration. | ✅ Implemented |
| **AC-03** | **Navigate to Now Playing from Artist** | Tapping Mini-Player on Artists screen routes directly to `NavRoutes.NowPlaying`. | ✅ Implemented |
| **AC-04** | **Navigate to Now Playing from Artist Detail** | Tapping Mini-Player on Artist Detail screen routes directly to `NavRoutes.NowPlaying`. | ✅ Implemented |
| **AC-05** | **Navigate to Now Playing from Album** | Tapping Mini-Player on Albums screen routes directly to `NavRoutes.NowPlaying`. | ✅ Implemented |
| **AC-06** | **Navigate to Now Playing from Album Detail** | Tapping Mini-Player on Album Detail screen routes directly to `NavRoutes.NowPlaying`. | ✅ Implemented |
| **AC-07** | **Navigate to Now Playing from Playlist** | Tapping Mini-Player on Playlists screen routes directly to `NavRoutes.NowPlaying`. | ✅ Implemented |
| **AC-08** | **Navigate to Now Playing from Playlist Detail** | Tapping Mini-Player on Playlist Detail screen routes directly to `NavRoutes.NowPlaying`. | ✅ Implemented |
| **AC-09** | **Navigate to Now Playing from Favourites** | Tapping Mini-Player on Favourites screen routes directly to `NavRoutes.NowPlaying`. | ✅ Implemented |
| **AC-10** | **Queue Favourite** | The active track card in the Queue bottom sheet displays a Favorite heart icon that toggles favorite state instantaneously without closing the queue. | ✅ Implemented |
