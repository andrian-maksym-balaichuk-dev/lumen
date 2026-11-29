# Architecture

Lumen follows the [official Android architecture guidance](https://developer.android.com/topic/architecture):
**MVVM** with **unidirectional data flow**, a **repository layer as the single source of truth**, and
Clean Architecture boundaries enforced by Gradle modules. This document describes how the app is put
together and why each decision was made.

1. [Principles](#1-principles)
2. [Layers](#2-layers)
3. [Modules](#3-modules)
4. [Unidirectional data flow](#4-unidirectional-data-flow)
5. [UI state](#5-ui-state)
6. [One-shot events](#6-one-shot-events)
7. [Side effects in Compose](#7-side-effects-in-compose)
8. [Recomposition performance](#8-recomposition-performance)
9. [Game engine](#9-game-engine)
10. [Surviving process death](#10-surviving-process-death)
11. [Navigation](#11-navigation)
12. [Dependency injection](#12-dependency-injection)
13. [Concurrency](#13-concurrency)
14. [Error handling](#14-error-handling)
15. [Data and offline behaviour](#15-data-and-offline-behaviour)
16. [Background work](#16-background-work)
17. [Testing](#17-testing)
18. [Build and release](#18-build-and-release)

## 1. Principles

| Principle | What it means in Lumen |
|---|---|
| Single source of truth | Persisted data (Room, DataStore, files) is the truth. The UI observes it as `Flow` and never keeps its own copy |
| Unidirectional data flow | State goes down from ViewModel to UI, user intents go up as typed actions |
| Separation of concerns | Composables draw, ViewModels decide what to show, use cases and the reducer hold the rules, repositories own the data |
| Dependency rule | Dependencies point to the domain. The domain is plain Kotlin and knows nothing about Android |
| Main-safety | Any suspend function can be called from the main thread; the data layer moves work to the right dispatcher itself |
| Errors are values | Failures travel as typed results, not exceptions, and every error has a message for the player |
| Testability | Time, dispatchers and data sources are injected, so every layer is tested with fakes and virtual time |

## 2. Layers

```mermaid
flowchart TB
    subgraph UI["UI layer · feature:*, core:ui, core:designsystem"]
        Screen["Screen<br/>stateless composable"] -- "Action" --> VM["ViewModel"]
        VM -- "UiState" --> Screen
        VM -- "Effect (once)" --> Route["Route<br/>navigation, snackbars"]
    end
    subgraph Domain["Domain layer · core:domain, core:model · pure Kotlin"]
        UC["Use cases<br/>QuizReducer, GameRules"]
        Ports["Repository and port interfaces"]
    end
    subgraph Data["Data layer · core:data"]
        Repo["Repositories<br/>question feeds, token manager"]
    end
    subgraph Sources["Data sources"]
        Room["Room · core:database"]
        Store["DataStore · core:datastore"]
        Api["Retrofit · core:network"]
        Files["Files · checkpoint, avatar"]
    end
    VM --> UC & Ports
    UC --> Ports
    Repo -. implements .-> Ports
    Repo --> Room & Store & Api & Files
```

| Layer | Owns | Never does |
|---|---|---|
| UI | Composables, ViewModels, UI state, strings | Talk to Room, Retrofit or DataStore |
| Domain | Models, repository and port interfaces, use cases, the game reducer | Depend on Android (JVM modules, so the compiler enforces it) |
| Data | Repository implementations, mapping, caching, question feeds, the session token | Expose entities or DTOs to the layers above |
| Data sources | Room DAOs, DataStore, the Retrofit API | Know about each other |

**Ports** are interfaces in the domain for things the domain needs from the platform:
`NetworkMonitor`, `TodayProvider`, `ReminderNotifier`, `AchievementNotifier` and `ReminderCheck`.
The data and work modules implement them, so the rules that use them run on the plain JVM in tests.

**Use cases** exist only where there is real logic: `SaveQuizResultUseCase`,
`CalculateStreakUseCase`, `ObserveStreakUseCase`, `DecideReminderUseCase`, `BuildShareSummaryUseCase`.
Simple reads go straight from a ViewModel to a repository interface instead of through a
pass-through use case.

## 3. Modules

17 Gradle modules. Feature modules never depend on each other; navigation between them is wired
in `app`. Pure Kotlin modules are green.

```mermaid
graph TD
    app --> fProfile[feature:profile] & fLobby[feature:lobby] & fGame[feature:game] & fHistory[feature:history] & fAwards[feature:awards]
    app --> data[core:data] & work[core:work]

    fProfile & fLobby & fGame & fHistory & fAwards --> ui[core:ui]
    fProfile & fLobby & fGame & fHistory & fAwards --> domain[core:domain]

    ui --> ds[core:designsystem]
    ui --> model[core:model]
    ui --> common[core:common]

    data --> domain
    data --> db[core:database] & net[core:network] & store[core:datastore]

    work --> domain & common
    domain --> model & common
    db --> model
    store --> model & common
    net --> common

    classDef jvm fill:#e8f5e9,stroke:#2e7d32
    class model,domain,common jvm
```

| Module | Responsibility |
|---|---|
| `app` | Activity, application class, navigation back stack, top-level destinations, WorkManager setup |
| `feature:profile` | Onboarding and the Profile tab |
| `feature:lobby` | The Play tab: quiz setup, streak card, personal best |
| `feature:game` | Game, results, quit dialog |
| `feature:history` | History list with sort and filter, answer review |
| `feature:awards` | Streak calendar and records |
| `core:ui` | Shared UI that needs domain types: event collection, error texts, share intents, avatars, notification permission |
| `core:designsystem` | Lumora theme, tokens, components, icons, previews; knows no domain types |
| `core:domain` | Interfaces, use cases, the game reducer and rules |
| `core:model` | Immutable domain models |
| `core:common` | Result and error types, dispatcher qualifiers, monotonic clock, HTML decoding |
| `core:data` | Repositories, question feeds, session token, avatar storage, network and date monitors |
| `core:database` | Room database, entities, DAOs, converters |
| `core:datastore` | DataStore and its keys |
| `core:network` | Retrofit API, DTOs, rate limiter, response-code mapping |
| `core:work` | Reminder worker and scheduler, notification channels, app usage tracker |
| `core:testing` | Fakes and test rules shared by all modules |

Why modules: the compiler enforces the layer rules, features can be built and tested on their own,
Gradle compiles in parallel and caches unchanged modules, and `internal` visibility hides
implementations behind their interfaces. Shared build configuration lives in convention plugins in
`build-logic`, so each module only names its plugin and namespace.

## 4. Unidirectional data flow

```mermaid
sequenceDiagram
    actor Player
    participant Screen
    participant VM as ViewModel
    participant Repo as Repository
    participant DB as Room / DataStore
    Player->>Screen: tap
    Screen->>VM: Action
    VM->>Repo: suspend call
    Repo->>DB: write
    DB-->>Repo: Flow emits new data
    Repo-->>VM: Flow
    VM-->>Screen: new UiState
    Screen-->>Player: recomposed UI
```

Every screen has two parts:

- **Route**: gets the ViewModel from Hilt, collects its state and effects, and handles navigation,
  snackbars and system intents.
- **Screen**: a stateless composable that receives an immutable `UiState` and a single
  `onAction` callback. It can be previewed and UI-tested with any state, without Hilt.

User intents are a sealed `Action` type per feature, and one-shot results are a sealed `Effect`
type. Every interaction is therefore a named value that a test can send, instead of a loose callback.

A write never updates the UI directly. The repository writes to storage, storage emits, and the new
state flows back down. Saving a game this way updates the history, the streak, the awards and the
personal best on every screen at once.

## 5. UI state

Each ViewModel exposes **one** `StateFlow<UiState>`, built by combining repository flows with a
little local state and converting the result with `stateIn`.

| Choice | Reason |
|---|---|
| `combine` of repository flows | The state is derived, so it is always consistent with storage |
| `stateIn(viewModelScope, WhileSubscribed(5_000), initial)` | Upstream flows stop 5 s after the screen leaves, so nothing is observed in the background, but a rotation reconnects without restarting them |
| `SharingStarted.Eagerly` (game only) | The game must keep reducing and checkpointing while the screen is briefly hidden |
| `collectAsStateWithLifecycle` | Collection pauses below `STARTED`, saving work and battery |
| `shareIn(appScope, WhileSubscribed(5_000), replay = 1)` | App-wide streams (connectivity, the current date) run once per process and are shared by every screen |
| `rememberSaveable` in composables | Purely visual state (an open dialog, a text field) stays in the UI and survives rotation and process death |
| Immutable `UiState` data classes and `ImmutableList` | Compose can skip unchanged parts of the tree |

The current date is a stream too: `TodayProvider` re-emits at local midnight and when the time zone
or clock changes, so streak cards and history headers roll over without a restart.

## 6. One-shot events

Navigation, snackbars and the share sheet must happen exactly once. Kept as state, they would fire
again after a rotation, so each ViewModel sends them through a buffered `Channel` exposed as a
`Flow`, and the Route collects them with `ObserveAsEvents` from `core:ui`:

| Detail | Why |
|---|---|
| Buffered channel | An event sent while the screen is in the background waits instead of being lost |
| `repeatOnLifecycle(STARTED)` | Events are handled only while the screen is visible |
| `Dispatchers.Main.immediate` | The event is handled in the same frame it is sent, closing the gap during a configuration change |
| `rememberUpdatedState` for the handler | The latest handler is used without restarting the collector |

## 7. Side effects in Compose

Composables stay free of side effects. Anything that has to happen outside composition uses an
effect API with explicit keys:

| API | Used in | Purpose |
|---|---|---|
| `LaunchedEffect(key)` | Question entry, history sort, result animation, aura drift, deep link from a notification | Runs a coroutine tied to a key. A new key cancels the old coroutine, so a new question restarts its animation and an old one can never finish late |
| `rememberUpdatedState` | Event collection, "question shown" callback | Uses the latest lambda inside a long-running effect |
| `LifecycleStartEffect` | Game | Reports visibility to the ViewModel: a question shown in the background does not start its timer, and the reveal waits for the player |
| `LifecycleResumeEffect` | Notification permission | Re-reads the permission after returning from system settings |
| `SideEffect` | Collapsing top bar | Publishes the collapse limit to the shared scroll state after each composition |
| `derivedStateOf` | Timer ring | The timer ticks every 100 ms, but the label recomposes only when the whole second or the warning level changes |
| `BackHandler` | Game | Back opens the quit confirmation instead of leaving |

Effects never make business decisions. They translate lifecycle, animation and platform events into
actions and leave the decision to the ViewModel.

## 8. Recomposition performance

| Technique | Effect |
|---|---|
| Stability configuration (`compose_compiler_config.conf`) marks `java.time`, immutable collections and all of `core:model` as stable | Composables taking domain models are skippable |
| The game timer is a separate `StateFlow` passed down as a `() -> Long` lambda | Only the timer ring reads it; the rest of the game screen does not recompose 10 times a second |
| Animated values are read in `graphicsLayer`, `layout` and `drawBehind` | Top bar collapse and background drift skip composition and layout |
| The aura background updates 10 times a second and stops in the background or with reduce motion | Idle CPU stays low |
| Lazy lists use stable keys | Items keep their state when the list changes |

## 9. Game engine

The game is a **pure state machine** in `core:domain`. `QuizReducer` takes the current `QuizState`
and an action and returns the next state. It has no clock, coroutine or Android dependency, so every
rule is unit-tested.

```mermaid
stateDiagram-v2
    [*] --> Loading
    Loading --> Presenting: question loaded
    Loading --> LoadFailed: error or not enough questions
    LoadFailed --> Loading: Retry
    Presenting --> Answering: fully shown, timer starts
    Answering --> Reveal: answer or time up
    Answering --> Saving: marathon miss
    Reveal --> Loading: next (classic)
    Reveal --> Waiting: next (marathon)
    Reveal --> Saving: after the 10th classic answer
    Waiting --> Presenting: question loaded
    Waiting --> Stalled: connection lost
    Waiting --> Saving: no unseen questions left (win)
    Stalled --> Waiting: Retry
    Saving --> Finished: saved
    Saving --> SaveFailed: storage error
    SaveFailed --> Saving: Retry
    Finished --> [*]
```

Quitting is allowed from every phase before saving and ends in `Abandoned`, which saves nothing.

| Design point | Why |
|---|---|
| Stale actions are ignored | An answer for an old question, or a time-up before the deadline, returns the state unchanged, so double taps and late timers are harmless |
| One action at a time | Every action goes into a channel consumed by one coroutine that reduces, publishes the state, writes a checkpoint and starts the new phase's work. Taps, the timer and network results never race |
| Phase work in the ViewModel | Loading asks the feed for a question, `Answering` runs the timer, `Reveal` waits and moves on, `Saving` saves. Entering a phase cancels the previous phase's work |
| Monotonic time | The timer uses `elapsedRealtime`, so changing the clock cannot cheat it; the wall clock is used only for dates |
| Question feeds | The game asks a feed for the next question and does not know about the API. The classic feed loads 10 questions once; the marathon feed keeps up to 60 buffered, refills 50 when 10 remain, runs one refill at a time and drops repeats |

## 10. Surviving process death

Android can kill a backgrounded app at any time. A running game continues with the same question,
option order and deadline:

```mermaid
sequenceDiagram
    participant VM as GameViewModel
    participant SSH as SavedStateHandle
    participant File as active_game.json
    participant DB as Room
    VM->>SSH: game UUID (once)
    loop every action
        VM->>File: checkpoint (state + question buffer), atomic write
    end
    Note over VM: process killed, app reopened
    VM->>SSH: read game UUID
    VM->>File: load checkpoint
    File-->>VM: same UUID and boot → continue the game
    VM->>DB: save the finished game, keyed by UUID
    DB-->>VM: already saved? return the existing row
```

- The checkpoint is written with `AtomicFile`, so a crash during a write never leaves a broken file.
- A checkpoint from another game or from before a reboot is rejected, and the player sees a clear
  "can't be continued" message.
- The insert is idempotent: a save repeated after a restore returns the existing game instead of a
  duplicate.

## 11. Navigation

[Navigation 3](https://developer.android.com/guide/navigation/navigation-3) keeps the back stack as a
saveable list of `@Serializable` keys owned by the app.

| Aspect | Implementation |
|---|---|
| Back stack | `rememberNavBackStack` in `app`, wrapped by a small `Navigator` (push, replace top, select tab, back) |
| Feature independence | Each feature contributes its entries and receives navigation as callbacks; only `app` knows every destination |
| Per-entry scope | Each entry gets its own ViewModel store and saveable state through Navigation 3 entry decorators |
| Unique game entries | A game key holds the quiz settings plus a unique launch ID, so two games with the same settings never share a ViewModel |
| Tabs | Play is the root; selecting another tab replaces everything above the root |
| Deep link | A notification opens a result through an intent extra that the root turns into a result key |
| Adaptive layout | `LumoraWindow` decides between the dock and the navigation rail and between the stacked and side-by-side game layout |

## 12. Dependency injection

Hilt builds the whole object graph.

| Aspect | Implementation |
|---|---|
| Bindings | `@Binds` from interface to implementation; `@Provides` for Room, DataStore, OkHttp and Retrofit; all singletons |
| Visibility | Implementations are `internal`, so other modules can only reach the interface |
| Runtime parameters | The game ViewModel needs the quiz settings from the navigation key: assisted injection passes them in while the rest is injected |
| Qualifiers | `@Dispatcher(IO)`, `@Dispatcher(Default)` and `@ApplicationScope` |
| Workers | `HiltWorkerFactory`, registered through `Configuration.Provider` in the application class |
| Tests | `@UninstallModules` and `@BindValue` swap real bindings, for example the API base URL for MockWebServer |

## 13. Concurrency

| Rule | Implementation |
|---|---|
| Main-safe data layer | Repositories switch to the injected IO or Default dispatcher themselves; ViewModels never choose a dispatcher |
| Injected dispatchers | Tests replace them with a `StandardTestDispatcher` and control time |
| Structured concurrency | Screen work runs in `viewModelScope`; work that must outlive a screen (token fetch, token reset, shared streams) runs in `@ApplicationScope`, a `SupervisorJob` scope |
| Mutual exclusion | `Mutex` guards the category refresh, the session token, the checkpoint file, the rate limiter and the marathon buffer |
| Rate limit | Open Trivia DB allows one request per 5 s; one limiter spaces all calls 5.1 s apart |
| Cancellation | Never swallowed: no `runCatching` around suspend calls, and the network wrapper rethrows `CancellationException` |
| Main thread checks | StrictMode in debug builds reports disk or network access on the main thread |

## 14. Error handling

```mermaid
flowchart LR
    Ex["IOException, timeout,<br/>HTTP status, API response code,<br/>Room / file failure"] --> Map["mapped at the boundary"]
    Map --> Res["AppResult.Failure(DataError)"]
    Res --> VM["ViewModel"]
    VM --> UI["localized message:<br/>error card · snackbar · offline banner"]
```

- Every data call returns `AppResult`: `Success(value)` or `Failure(DataError)`.
- `DataError` is a closed set: no internet, timeout, rate limited, no results, invalid token,
  invalid request, HTTP error, serialization, storage, unknown.
- Exceptions and Open Trivia DB response codes are converted at the network boundary, so nothing
  above `core:network` sees an exception or a status code.
- The UI maps each `DataError` to a localized text and chooses the presentation: a full error card
  with Retry and Exit when nothing can be shown, a snackbar when cached data is still visible, or a
  banner when offline.
- Settings with too few questions are remembered for the session, so a second attempt fails at once
  without another request.

## 15. Data and offline behaviour

| Data | Source of truth | Strategy |
|---|---|---|
| Finished games and answers | Room | Written once in a transaction, observed as `Flow` |
| Categories | Room cache | Offline-first: the UI always reads Room; a refresh downloads when the cache is stale and replaces it |
| Streak, personal best | Computed from Room | Never stored, so never out of sync |
| Profile, settings, last setup, reminder bookkeeping, session token | DataStore | Observed as `Flow` |
| Running game | Checkpoint file | Written after every action |
| Custom avatar | File in app storage | Copied from the gallery, so deleting the original does not break it |
| Questions | Open Trivia DB | Not cached; a session token prevents repeats |
| App language | Android `LocaleManager` | Stored by the system per app |

Without a connection only starting a new game is unavailable; history, awards, results and settings
keep working. The full schema is in [database.md](database.md).

## 16. Background work

`ReminderWorker` is unique periodic work, every 4 hours with a 1-hour flex window. It reads the
streak, the settings and the app usage, asks the pure `DecideReminderUseCase` what to do and posts
at most one notification. Profile can enqueue the same worker as unique one-time work and shows its
progress. `AppUsageTracker` observes the process lifecycle to record when the app was last opened.
The rules are in [features.md](features.md#reminders).

## 17. Testing

| Level | Examples | Tools |
|---|---|---|
| Domain | Reducer, streak, reminder decision, share text | JUnit 4, kotlin.test |
| Network | API parsing, response codes, rate limiter | MockWebServer |
| Database | DAO queries, transaction, cascade, idempotent insert | In-memory Room on Robolectric |
| Repository | Token handling, feeds, offline-first refresh | MockWebServer, Hilt testing |
| ViewModel | A full game with virtual time, including process death and a failed save | Fakes from `core:testing`, Turbine, `StandardTestDispatcher` |
| Compose UI | Game, history, onboarding screens | Compose UI test on Robolectric |
| Worker | Reminder scheduling and notifications | WorkManager test helpers |

Fakes are preferred over mocks: `core:testing` has an in-memory version of every repository, so
tests describe behaviour instead of method calls.

## 18. Build and release

- Convention plugins share Android, Kotlin, Compose, Hilt and Room setup across modules.
- All versions are in the version catalog; CI rejects pre-release dependencies.
- Spotless with ktlint, Android Lint and all tests run on every push.
- Release builds are shrunk with R8 and signed from properties outside the repository. A `v*` tag
  builds, verifies the signature and publishes the APK. See [development.md](development.md).
