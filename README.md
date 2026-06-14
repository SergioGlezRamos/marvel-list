# Marvel List

[![CI](https://github.com/SergioGlezRamos/marvel-list/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/SergioGlezRamos/marvel-list/actions/workflows/ci.yml)

Android app to browse Marvel characters, search them by name and see their power stats and biography. It works offline after the first load.

It started in 2021 as a technical test, written with XML views, fragments and Kodein. In 2026 I updated it to the way I would build it today.

| List | Search | Detail | Dark theme |
|---|---|---|---|
| ![Character list](docs/screenshots/list.jpg) | ![Search](docs/screenshots/search.jpg) | ![Character detail](docs/screenshots/detail.jpg) | ![Detail in dark theme](docs/screenshots/detail_dark.jpg) |

## Features

- List of Marvel characters, with search by name.
- Detail with power stats, biography and affiliations.
- Offline support: the characters are saved on the device.
- Clear error messages, with the option to retry.
- Light and dark theme.

## Architecture

The app follows MVVM with use cases and is split into modules by feature:

```mermaid
graph TD
    app --> characters[feature:characters]
    app --> about[feature:about]
    app --> data[core:data]
    app --> ui[core:ui]
    characters --> domain[core:domain]
    characters --> ui
    about --> ui
    data --> domain
    ui --> domain
```

| Module | What it contains |
|---|---|
| `app` | The activity and the navigation between features |
| `feature:characters` | List, search and detail |
| `feature:about` | About screen |
| `core:ui` | Theme and shared Compose components |
| `core:domain` | Models, use cases and the repository interface. It is a plain Kotlin module, without Android dependencies |
| `core:data` | Retrofit API, Room database and the repository implementation |
| `build-logic` | Gradle convention plugins with the configuration shared by the modules |

- The features do not know each other. Each one only exposes its navigation, and `app` connects them.
- The features never see `core:data`. They use the interfaces of `core:domain`, and Hilt provides the implementation.

An app with three screens does not need this many modules. I split it to show how I would organize it to grow.

### How the data flows

The database is the only source the screens read from, and the API is just used to keep it up to date:

1. The ViewModel observes the characters saved in Room.
2. At the same time it asks for a refresh, which downloads the characters and replaces the saved ones.
3. Room emits the new list and the screen updates itself.

If the refresh fails, the saved characters stay on the screen. The error is only shown when there is nothing saved yet.

Each screen receives a single `UiState` (`Loading`, `Success` or `Error`), exposed by its ViewModel as a `StateFlow`.

## Tech stack

| | |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation Compose, Coil |
| Async | Coroutines, Flow |
| Dependency injection | Hilt |
| Network | Retrofit, OkHttp, kotlinx.serialization |
| Storage | Room |
| Build | Gradle Kotlin DSL, version catalog, convention plugins, KSP, R8 |
| Quality | JUnit, MockWebServer, Compose UI tests, detekt with ktlint rules, GitHub Actions |

## Build and run

You need JDK 17 and the Android SDK 36. No API key is required.

```bash
./gradlew assembleDebug                # Build the app
./gradlew testDebugUnitTest            # Unit tests
./gradlew connectedDebugAndroidTest    # Database and UI tests, on a device or emulator
./gradlew detekt lintDebug             # Static analysis
```

GitHub Actions runs the static analysis, the unit tests and the build on every push to `develop` and `master` and on every pull request.

## Credits

The data and images come from [superhero-api](https://github.com/akabab/superhero-api). Marvel and its characters belong to their owners. This is a personal project, not affiliated with Marvel.

Developed by Sergio González Ramos.
