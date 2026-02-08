# PeopleNotes

A personal CRM Android app for keeping notes about the people in your life. Built with Jetpack Compose, Room, and manual DI.

## Commands

```bash
# Build (Windows — use gradlew.bat via cmd.exe)
cmd.exe /c ".\gradlew.bat assembleDebug"

# Run tests
cmd.exe /c ".\gradlew.bat test"                    # Unit tests
cmd.exe /c ".\gradlew.bat connectedAndroidTest"    # Instrumented tests

# Type check / compile without APK
cmd.exe /c ".\gradlew.bat compileDebugKotlin"
```

No linter or formatter is configured. No CI pipeline exists.

## Architecture

### Stack
- Pure Compose UI (no XML layouts), Material 3, light-theme only
- Room 2.7.1 with KSP for annotation processing
- Navigation Compose for screen routing
- StateFlow + Flow (no LiveData anywhere)
- Manual DI via `PeopleNotesApp` Application class (no Hilt/Koin)
- Coroutines for all async work

### Screens
Two screens connected via Navigation Compose:
1. **PeopleList** — search bar (300ms debounce, 2-char min), tag filter chips, person list sorted by `updatedAt DESC`, FAB to create
2. **PersonCard** — top bar with name + tags + dropdown menu, two swipeable tabs via `HorizontalPager` (Pinned Facts / Timeline), FAB to add entries

### Data layer
- 5 Room entities: `PersonEntity`, `TagEntity`, `PersonTagCrossRef`, `PinnedFactEntity`, `TimelineEntryEntity`
- 4 DAOs: `PersonDao`, `TagDao`, `PinnedFactDao`, `TimelineEntryDao`
- Single `PeopleRepository` wrapping all DAOs. It auto-touches `person.updatedAt` whenever facts or timeline entries change.
- Search combines results from person names, pinned facts, and timeline entries into a unified `SearchResult` list using `Flow.combine()`

### ViewModel pattern
All ViewModels use:
```kotlin
companion object {
    val Factory = viewModelFactory {
        initializer {
            val app = this[APPLICATION_KEY] as PeopleNotesApp
            SomeViewModel(app.repository, this.createSavedStateHandle())
        }
    }
}
```

### Key UI behaviors
- **Drag-to-reorder**: Pinned facts use `detectDragGesturesAfterLongPress()` with graphicsLayer transforms
- **Tab swiping**: `HorizontalPager` synced with `TabRow` for navigating between Pinned/Timeline tabs
- **Entry deletion**: Delete and pin actions are in the edit bottom sheet (no swipe-to-dismiss)
- **Undo**: Deleted items trigger a Snackbar with restore action
- **Copy/export**: Person data formatted as Markdown for clipboard via `formatPersonData()`

## Design System — "Warm Stationery"

### Colors
| Role | Color | Hex |
|------|-------|-----|
| Background | Cream | `#FAF8F5` |
| Surface | WarmWhite | `#F5F2ED` |
| Primary | Terracotta | `#C4725A` |
| Secondary | Sage | `#8FA683` |
| Text | Charcoal | `#3B3532` |
| Error | ErrorWarm | `#BF4D4D` |

### Typography
- **Headers**: Lora (serif) — SemiBold for headlines, Medium for titles
- **Body/Labels**: Inter (sans-serif) — Regular for body, Medium for labels
- Variable TTF fonts in `res/font/`

### Theme rules
- Light-theme only. Do not add a dark theme.
- Status bar uses Cream background with dark icons.
- All new UI should use the existing `WarmStationeryScheme` colors from `Theme.kt`.

## Things That Will Bite You

- **Material Icons Extended** requires an explicit dependency: `implementation("androidx.compose.material:material-icons-extended")`. It is NOT included transitively by material3 or the BOM. The BOM manages its version, so no version string is needed.
- **AGP 9.0 + KSP** requires `android.disallowKotlinSourceSets=false` in `gradle.properties` or KSP won't find Kotlin sources.
- **Room schemas** are exported to `app/schemas/` for versioning. The database currently uses `fallbackToDestructiveMigration(dropAllTables = true)` — this destroys all data on schema changes. Write proper migrations before shipping.
- **Database version** is currently 3. Bump it when changing any entity.
- **PersonWithTags** is a `@Relation` data class using `@Junction(PersonTagCrossRef::class)`. Queries returning it need `@Transaction`.
- **Search** requires 2+ characters and debounces 300ms. Results come from three sources (person names, facts, timeline entries) — if adding a new searchable entity, add it to `PeopleRepository.search()`.
- **Compose BOM `2026.01.01`** manages all `androidx.compose.*` versions. Don't add explicit versions for Compose libraries unless overriding the BOM.

## Code Conventions

- Kotlin with Java 11 source/target compatibility
- Package: `com.example.peoplenotes`
- Single-module project (`:app`)
- UI state modeled as a single `data class XxxUiState` per screen
- ViewModels expose `StateFlow<UiState>` with `SharingStarted.WhileSubscribed(5_000)`
- Composable functions that represent full screens are suffixed `Screen` (e.g., `PeopleListScreen`)
- Reusable composables live in `ui/components/`
- Entities live in `data/entity/`, DAOs in `data/dao/`
- Navigation routes defined in `navigation/Screen` sealed class

## When Adding Features

1. If it needs new data, add a Room entity + DAO, wire into `PeopleRepository`, bump DB version
2. If it's a new screen, add a route to `Screen` sealed class + `PeopleNotesNavHost`
3. If it needs a new dependency, add version to `libs.versions.toml`, library alias, then use in `build.gradle.kts`
4. Always verify the build compiles: `cmd.exe /c ".\gradlew.bat compileDebugKotlin"`
