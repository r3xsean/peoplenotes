# PeopleNotes

A personal CRM Android app for keeping notes about the people in your life. Track key facts, build timelines, and organize contacts with tags.

## Features

- **People list** with search across names, facts, and timeline entries
- **Tag system** for organizing people into groups (family, work, etc.)
- **Pinned facts** — key details about a person, drag-to-reorder
- **Timeline** — dated notes with date picker, grouped by day
- **Pin to facts** — promote a timeline entry to a pinned fact
- **Copy/export** — person data formatted as Markdown to clipboard
- **Undo delete** — snackbar with restore action for deleted items

## Tech Stack

- Kotlin, Jetpack Compose (Material 3)
- Room 2.7.1 with KSP for local SQLite storage
- Navigation Compose for screen routing
- StateFlow + Coroutines (no LiveData)
- Manual dependency injection (no Hilt/Koin)
- Single-module, offline-first, light-theme only

## Building

```bash
# Debug build
cmd.exe /c ".\gradlew.bat assembleDebug"

# Compile check
cmd.exe /c ".\gradlew.bat compileDebugKotlin"

# Unit tests
cmd.exe /c ".\gradlew.bat test"
```

## Design

"Warm Stationery" theme — cream backgrounds, terracotta accents, sage secondary, charcoal text. Lora serif for headers, Inter sans-serif for body.
