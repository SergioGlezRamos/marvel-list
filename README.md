# Marvel List

[![CI](https://github.com/SergioGlezRamos/marvel-list/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/SergioGlezRamos/marvel-list/actions/workflows/ci.yml)

Android app to browse Marvel characters, search them by name or with a phrase like "strong villains", and see their power stats and biography. It works offline after the first load.

It started in 2021 as a technical test, written with XML views, fragments and Kodein. In 2026 I updated it to the way I would build it today.

| List | Smart search | Detail | Dark theme |
|---|---|---|---|
| ![Character list](docs/screenshots/list.jpg) | ![Search with a phrase](docs/screenshots/search.jpg) | ![Character detail](docs/screenshots/detail.jpg) | ![Detail in dark theme](docs/screenshots/detail_dark.jpg) |

## Features

- List of Marvel characters, with search by name.
- Smart search: phrases in English, Spanish and French, read with [on-device AI](#smart-search) when the phone has it.
- The filters understood from a phrase are shown as chips, and each one can be removed.
- Detail with power stats, biography and affiliations.
- Offline support: the characters are saved on the device.
- Clear error messages, with the option to retry.
- Comic book look, in light and dark theme.

## Smart search

You can search with a phrase instead of a name:

- "fast heroes of the X-Men"
- "villanos fuertes"
- "des héros pas très forts"

The phrase becomes a filter with a side (heroes or villains), high or low power stats and a team. The filter is applied to the characters saved on the device. Phrases about anything else, like films or dates, are not understood.

### Who reads the phrase

1. **Names go first.** If a character matches the text, it is a normal search and nothing else happens.
2. **Keywords, while typing.** A small vocabulary in the three languages gives an immediate answer.
3. **Gemini Nano, when you press search on the keyboard.** It is the AI model included in some Android phones, used through the [ML Kit Prompt API](https://developers.google.com/ml-kit/genai/prompt/android).

If Gemini Nano is not there, does not understand the phrase or takes more than 8 seconds, the keywords are used. The screen always says which of the two understood it.

### When the AI works

| Phone | What happens |
|---|---|
| Compatible, with the model ready | Gemini Nano reads the phrase when you press search |
| Compatible, without the model | When you search with a phrase, the app offers to download it. Keywords are used until it is ready |
| Not compatible, or with the bootloader unlocked | Only keywords. There is no AI |
| Emulator | Only keywords in the one I used |

The compatible phones are recent high-end models, such as the Pixel 9 and the Galaxy S25 and later. Google keeps the [full list](https://developers.google.com/ml-kit/genai#prompt-device).

There is nothing to configure: no API key, account or server. The phrase is read on the phone and is not sent to any server to be understood.

### How well it works

I wrote ten searches and translated them to the three languages. `SearchPhrasesTest` checks them on a device:

| | English | Spanish | French |
|---|---|---|---|
| Keywords | 7/10 | 7/10 | 7/10 |
| Gemini Nano | Not measured | Not measured | Not measured |

- I adjusted the keywords with these same phrases, so expect fewer hits with others. They miss figurative ones, like "characters that run like the wind".
- **I have not been able to try Gemini Nano on a real phone.** Choosing between the two, the time limit and reading the answer of the model are covered by unit tests, but its accuracy is unknown. On a compatible phone, the same test measures it.
- I also tried a small open model (Qwen3 0.6B) for the other phones. It understood 1 of 10 phrases in a short test, so I left it out.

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
| `feature:characters` | List, smart search and detail |
| `feature:about` | About screen |
| `core:ui` | Comic theme and shared Compose components |
| `core:domain` | Models, use cases, the keyword search and the interfaces of the repository and the AI. It is a plain Kotlin module, without Android dependencies |
| `core:data` | Retrofit API, Room database, Gemini Nano and the repository implementation |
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
| On-device AI | Gemini Nano with the ML Kit Prompt API |
| Build | Gradle Kotlin DSL, version catalog, convention plugins, KSP, R8 |
| Quality | JUnit, MockWebServer, Compose UI tests, detekt with ktlint rules, GitHub Actions |

## Build and run

You need JDK 17 and the Android SDK 36. No API key is required.

```bash
./gradlew assembleDebug                # Build the app
./gradlew testDebugUnitTest :core:domain:test    # Unit tests

# Database, search and UI tests, on a device or emulator
./gradlew :core:data:connectedDebugAndroidTest :feature:characters:connectedDebugAndroidTest

./gradlew detekt lintDebug             # Static analysis
```

GitHub Actions runs the static analysis, the unit tests and the build on every push to `develop` and `master` and on every pull request.

## Credits

The data and images come from [superhero-api](https://github.com/akabab/superhero-api). Marvel and its characters belong to their owners. This is a personal project, not affiliated with Marvel.

The titles use the [Bangers](https://fonts.google.com/specimen/Bangers) font, under the [SIL Open Font License](core/ui/src/main/assets/licenses/bangers_ofl.txt).

Developed by Sergio González Ramos.
