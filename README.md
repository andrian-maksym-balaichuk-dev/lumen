# Lumen

[![CI](https://github.com/andrian-maksym-balaichuk-dev/lumen/actions/workflows/ci.yml/badge.svg)](https://github.com/andrian-maksym-balaichuk-dev/lumen/actions/workflows/ci.yml)

Lumen is a single-player Android quiz app built on the [Open Trivia DB](https://opentdb.com) API.
Pick a category, a difficulty and a question type, then play a 10-question **Classic** round or an
endless **Marathon** that ends at the first mistake. Every game is saved with all its answers, and
that history powers a 7-day streak challenge, a marathon personal best and smart reminders.

[![Latest version](https://img.shields.io/github/v/release/andrian-maksym-balaichuk-dev/lumen?label=latest%20version&sort=semver)](https://github.com/andrian-maksym-balaichuk-dev/lumen/releases/latest)
· Android 13 (API 33) or newer · English and Slovak

**[Download the latest Lumen.apk](https://github.com/andrian-maksym-balaichuk-dev/lumen/releases/latest/download/Lumen.apk)**
· [Screenshots](documentation/screenshots.md) · [All releases](https://github.com/andrian-maksym-balaichuk-dev/lumen/releases)

## Features

**Profile**
- Name and avatar (eight presets or a photo from the gallery), set on first start and editable later.

**Play**
- Classic (10 questions) or Marathon (until the first mistake).
- Any or a fixed difficulty, multiple choice or true/false, any of the Open Trivia DB categories.
- The last setup is remembered; the current streak and the marathon personal best are shown.
- Works offline as far as possible: Start is disabled without a connection, everything else still works.

**Game**
- A 15-second timer per question, then the answer is revealed with the correct option highlighted.
- Questions are never repeated until all questions for the settings have been seen.
- Leaving asks for confirmation; a running game survives the app being killed in the background.

**Results and history**
- Score, accuracy, total and average answer time, and a review of every answer.
- A new marathon personal best is celebrated with confetti and a notification.
- Share any result through the Android share sheet.
- History grouped by day, sorted by newest, best score or fastest, filtered by mode and category.

**Awards**
- **7 in a row:** a day counts when at least one game scores 80 % or more. The last seven days,
  current and best streak, completed challenges and the marathon best.
- The Awards tab shows a badge when today's streak is at risk.

**Reminders**
- A background check about every 4 hours: an evening reminder when the streak is at risk and a
  come-back reminder after three days without playing. No notifications between 22:00 and 09:00.
- A button in Profile runs the check immediately.

**Settings and accessibility**
- Theme (system, light, dark), wallpaper colors, language (system, English, Slovak).
- Reduce transparency and reduce motion; TalkBack labels and live announcements; scales with the
  system font size.
- Tablets and landscape: a navigation rail replaces the dock and the game shows the question and
  the answers side by side.

The exact rules are in [Features](documentation/features.md).

## Technology

| Area | Technology |
|---|---|
| Language | [Kotlin](https://kotlinlang.org) 2.4, [coroutines and Flow](https://kotlinlang.org/docs/coroutines-overview.html) |
| UI | [Jetpack Compose](https://developer.android.com/compose), [Material 3](https://m3.material.io), [Navigation 3](https://developer.android.com/guide/navigation/navigation-3), [Haze](https://github.com/chrisbanes/haze) for the glass blur |
| Architecture | MVVM, unidirectional data flow, repository as the single source of truth, 17 Gradle modules |
| Dependency injection | [Hilt](https://developer.android.com/training/dependency-injection/hilt-android) with assisted injection |
| Database | [Room](https://developer.android.com/training/data-storage/room) |
| Preferences | [DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore) |
| Network | [Retrofit](https://square.github.io/retrofit/), [OkHttp](https://square.github.io/okhttp/), [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization) |
| Background work | [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) |
| Images | [Coil](https://coil-kt.github.io/coil/) |
| Tests | JUnit 4, kotlin.test, coroutines-test, [Turbine](https://github.com/cashapp/turbine), [Robolectric](https://robolectric.org), MockWebServer, Compose UI test |
| Quality | [Spotless](https://github.com/diffplug/spotless) + [ktlint](https://pinterest.github.io/ktlint/), Android Lint, StrictMode, GitHub Actions CI and release |
| Build | AGP 9.4, Gradle 9.6, JDK 17, minSdk 33, target SDK 37, R8 |

## Documentation

| Document | Contents |
|---|---|
| [Screenshots](documentation/screenshots.md) | Every screen in light, dark and landscape |
| [Features](documentation/features.md) | Game rules, streak, personal best, reminders, definitions, how to verify each feature |
| [Architecture](documentation/architecture.md) | Layers, modules, UDF, state and side effects in Compose, game engine, navigation, DI, concurrency, errors, testing |
| [Database](documentation/database.md) | Room schema, queries and indexes, DataStore keys, files |
| [Design system](documentation/design.md) | Lumora colors, typography, shapes, spacing, glass, motion, Material 3 components |
| [Development](documentation/development.md) | Build and run, install, code style, tests, CI, signed releases |

## Attribution and license

Questions come from [Open Trivia DB](https://opentdb.com) under
[CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Lumen is released under the
[MIT License](LICENSE); the Inter font, the question data and the libraries keep their own licenses,
listed at the end of [LICENSE](LICENSE).
