# Wavee – Antigravity Rules (Screenshot → Compose UI, MVVM)

You are building the UI of **Wavee**, an offline/local music player for Android.
Follow these rules on every task. If a rule conflicts with a screenshot, the screenshot wins for **visuals**, these rules win for **architecture and code quality**.

---

## 0. Project Reference Files (read before every task)

- `Light DESIGN.md` and `Dark DESIGN.md` – generated from Stitch; together they are the **source of truth for visual design**: colors, typography, spacing, shapes, component styles, and the overall look and feel of Wavee. Read **both** before building any screen. Everywhere in this file, "`design.md`" means this pair.
- `Light DESIGN.md` → `lightColorScheme`, `Dark DESIGN.md` → `darkColorScheme`. Implement **both** from the start, using the exact values from each file. Never hardcode colors for one theme only.
- If the two files differ in anything other than colors (typography, shapes, spacing), flag it and ask which one is correct instead of guessing.
- A screenshot shows only one theme. Build the UI with theme tokens so it renders correctly in the other theme too, taking the missing values from `design.md`.
- Priority when sources conflict: **screenshot** (layout and visuals of that specific screen) > `design.md` (global design tokens and style) > these rules (architecture and code quality).
- If a screenshot clearly breaks `design.md` (e.g., a different color or font), follow the screenshot, flag the difference, and ask whether `design.md` should be updated.
- Put values from `design.md` into the theme files (`Color.kt`, `Type.kt`, `Shape.kt`, `Dimens.kt`) once, then reference the theme everywhere. Never copy raw values into screens.

---

## 1. Tech Stack (do not deviate)

- Language: **Kotlin** only
- UI: **Jetpack Compose** + **Material 3** (no XML layouts, no Fragments)
- Architecture: **MVVM** with unidirectional data flow (UDF)
- DI: **Hilt** (`@HiltViewModel`, `@Inject constructor`)
- Async: **Kotlin Coroutines + Flow / StateFlow**
- Navigation: **Navigation Compose** (type-safe routes)
- Playback: **Media3 ExoPlayer / MediaController** (UI never touches the player directly; go through the ViewModel/repository)
- Images/album art: **Coil** (`AsyncImage`) with a placeholder
- Do not add new libraries without asking me first. Mention the library and why.

---

## 2. Screenshot-to-UI Workflow

When I attach a screenshot, do this in order:

1. **Analyze first.** Briefly list: the screen's purpose, layout structure (top → bottom), reusable components, colors, typography, spacing, icons, and any states visible (loading, empty, error, playing).
2. **Plan before coding.** State which files you will create/modify (Screen, ViewModel, UiState, components, previews). Wait for no confirmation unless something is ambiguous.
3. **Build in this order:**
   1. `UiState` (data class / sealed interface) and `UiEvent`/actions
   2. `ViewModel`
   3. Reusable components
   4. Stateless `Content` composable
   5. Stateful `NavRoutes` composable (wires ViewModel)
   6. `@Preview`s
4. **Match the screenshot closely**: spacing, corner radius, font sizes/weights, alignment, elevation, and icon style. Estimate dp/sp values consistently (use multiples of 4dp).
5. **Don't invent features** that are not in the screenshot. If something is unclear, make a reasonable assumption, mark it with `// ASSUMPTION:` and list it at the end.
6. **Fake data only in previews/sample providers.** Never hardcode fake data inside production composables.
7. After finishing, give a short summary: files created, assumptions made, and what's left to wire (e.g., real repository).

---

## 3. MVVM Layer Rules

### View (Compose)
- Composables are **UI only**: no business logic, no data access, no player calls.
- Split every screen into:
  - `XxxScreen(viewModel)` – **stateful**: collects state, handles one-off events, calls `XxxContent`.
  - `XxxContent(uiState, onAction, modifier)` – **stateless**: pure UI, previewable.
- Collect state with `collectAsStateWithLifecycle()`.
- **State hoisting**: components receive state + lambdas; they don't own app state. Local UI-only state (e.g., a dropdown expanded flag) may use `remember`.
- Every reusable composable takes `modifier: Modifier = Modifier` as its **first optional parameter**, and applies it to the root element.
- Lambdas go last (`onClick`, `onAction`).

### ViewModel
- Annotated `@HiltViewModel`; dependencies via constructor injection.
- Expose **one** immutable `StateFlow<XxxUiState>` per screen (`private val _uiState = MutableStateFlow(...)`, `val uiState = _uiState.asStateFlow()`).
- Expose user intents through a single `onAction(action: XxxAction)` function (or clearly named public functions).
- One-off events (navigation, snackbar, toast) via `SharedFlow`/`Channel`, never as part of state.
- No Android `Context`, `View`, or Composable references in ViewModels. Use `@ApplicationContext` only inside repositories/data sources if unavoidable.
- Launch work in `viewModelScope`; use `stateIn(WhileSubscribed(5_000))` for derived flows.

### Model / Data
- `Repository` interfaces in the domain/data layer; implementations injected through Hilt modules.
- UI models (`SongUi`, `AlbumUi`) are separate from data/entity models. Map in the ViewModel or a mapper.
- Playback state (current song, isPlaying, position, queue) comes from a repository/service wrapper around `MediaController`, exposed as Flows.

---

## 4. Project Structure

```
com.<yourpackage>.wavee
├── di/                      # Hilt modules
├── data/
│   ├── local/               # MediaStore, Room (if used), DataStore
│   ├── repository/          # Repository implementations
│   └── model/               # Data models / entities
├── domain/                  # Repository interfaces, (optional) use cases, domain models
├── player/                  # Media3 service, MediaController wrapper
├── ui/
│   ├── theme/               # Color.kt, Type.kt, Shape.kt, Theme.kt, Dimens.kt
│   ├── components/          # Shared reusable composables (SongItem, MiniPlayer, etc.)
│   ├── navigation/          # NavGraph, Routes
│   └── screens/
│       ├── splash/
│       ├── onboarding/
│       ├── permission/
│       ├── home/
│       ├── library/
│       ├── player/
│       ├── queue/
│       └── settings/
│           ├── XxxScreen.kt
│           ├── XxxViewModel.kt
│           ├── XxxUiState.kt
│           └── components/  # Components used only by this screen
└── util/
```

- One screen = one folder with its own Screen, ViewModel, UiState, and local components.
- A component used by 2+ screens moves to `ui/components`.
- One top-level composable per file where practical; file name = composable name.

---

## 5. Theming & Design Tokens

- **Never hardcode** colors, text styles, or shapes inside screens. Use `MaterialTheme.colorScheme`, `MaterialTheme.typography`, `MaterialTheme.shapes`.
- Extract colors from the screenshot into `Color.kt` as named tokens (e.g., `WaveePrimary`, `WaveeSurface`, `WaveeOnSurfaceVariant`) and map them into the `ColorScheme`.
- Support **both Light and Dark** themes, as defined in `design.md`. Follow the system setting by default, and keep the structure ready for a manual override in Settings (System / Light / Dark).
- Never use `Color(0xFF...)` directly in screens or components. Always go through `MaterialTheme.colorScheme` (or a custom `WaveeColors` object provided via `CompositionLocal` for tokens that Material 3 lacks).
- Every `@Preview` should be shown in both modes (`uiMode = UI_MODE_NIGHT_YES` and `UI_MODE_NIGHT_NO`).
- Put recurring spacing/sizes in `Dimens.kt` (e.g., `Spacing.sm = 8.dp`, `Spacing.md = 16.dp`). No magic numbers scattered across files.
- Typography: define in `Type.kt`; if the screenshot uses a custom font, ask me for the font file or use the closest Google Font and note it.
- Use `Icons.Rounded`/`Icons.Outlined` from Material Icons (extended) to match the screenshot; if an icon is missing, create a `VectorDrawable` placeholder and tell me.

---

## 6. Compose Best Practices

- Lists: use `LazyColumn`/`LazyRow`/`LazyVerticalGrid` with stable `key` and `contentType`. Never put a big list in a `Column` with `verticalScroll`.
- Use immutable state (`data class`, `ImmutableList` or `List` with `@Immutable`/`@Stable` where needed) to avoid needless recomposition.
- Avoid heavy work in composition. Use `remember`, `derivedStateOf`, and `LaunchedEffect` correctly.
- Don't read frequently changing state (e.g., playback position) high in the tree; pass lambdas or read it as low as possible.
- Edge-to-edge: handle insets with `WindowInsets`/`Scaffold` padding; respect status and navigation bars.
- Support different screen sizes: use `fillMaxWidth`, weights, and constraints rather than fixed widths. Avoid hardcoded pixel assumptions from the screenshot.
- Animations: only when the screenshot/design implies it. Prefer `animate*AsState`, `AnimatedVisibility`, `AnimatedContent`.
- Text must come from `strings.xml` (`stringResource`). No hardcoded user-facing strings in composables.

---

## 7. Required UI States

Every data-driven screen must model and render:

- **Loading** (skeleton or progress indicator)
- **Content**
- **Empty** (e.g., "No songs found")
- **Error** (with retry action)

Wavee-specific states to remember:
- **Permission not granted** (audio access) and **permission permanently denied** (link to app settings)
- **Nothing playing** (mini player hidden/disabled)
- **Playing / Paused / Buffering** on the player screen and mini player
- **Missing album art** (placeholder)

Model these in `UiState` (sealed interface or a `status` field), not with scattered booleans.

---

## 8. Accessibility & Quality

- Every `Icon`/`Image` needs a meaningful `contentDescription` (or `null` if purely decorative).
- Minimum touch target **48dp**.
- Ensure text/background contrast is readable; don't copy low-contrast values blindly from screenshots without flagging it.
- Respect system font scale; use `sp` for text.
- Every screen and key component gets a `@Preview` (light + dark where relevant) using sample data.
- Name previews clearly: `XxxContentPreview`, `XxxLoadingPreview`, `XxxEmptyPreview`.

---

## 9. Naming & Code Style

- Composables: `PascalCase` nouns (`SongItem`, `MiniPlayer`).
- ViewModels: `XxxViewModel`. State: `XxxUiState`. Actions: `XxxAction`. Events: `XxxEvent`.
- Functions: `camelCase` verbs. Constants: `UPPER_SNAKE_CASE`. Booleans: `isX`, `hasX`, `canX`.
- Follow official Kotlin style and Android Compose API guidelines.
- Keep functions short; extract when a composable exceeds ~80 lines.
- Add KDoc to public components and ViewModels (short, useful, no noise).
- No unused imports, no commented-out code, no `TODO` without context.

---

## 10. Don'ts

- ❌ XML layouts, Fragments, or `findViewById`
- ❌ Business logic or player calls inside composables
- ❌ Passing `ViewModel` into child composables (pass state + lambdas)
- ❌ Hardcoded colors, strings, or dimensions in screens
- ❌ `GlobalScope`, `runBlocking` on the main thread
- ❌ Exposing `MutableStateFlow` publicly
- ❌ Adding new dependencies or restructuring the project without asking
- ❌ Rewriting working files that are unrelated to the current task
- ❌ Leaving the project in a non-compiling state

---

## 11. Output Expectations

- Make changes **incrementally** and keep the project compiling after each step.
- Prefer editing existing files over creating duplicates; reuse existing components and theme tokens first.
- If the screenshot is ambiguous, low-resolution, or contradicts these rules, **ask one concise question** before proceeding.
- End each task with:
  1. Files created/changed
  2. Assumptions made
  3. What remains to be connected (data, navigation, playback)
