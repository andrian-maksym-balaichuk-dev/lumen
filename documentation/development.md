# Development

## Requirements

- Android Studio (latest stable), or JDK 17+ with the Android SDK platform 37.
- The build uses a JDK 17 toolchain. If none is installed, Gradle downloads one.
- A device or emulator with Android 13 (API 33) or newer.

## Build and run

| Command | Result |
|---|---|
| `./gradlew installDebug` | Builds and installs the debug app `sk.mpage.lumen.dev` next to a release install |
| `./gradlew assembleDebug` | Debug APK in `app/build/outputs/apk/debug/` |
| `./gradlew assembleRelease` | R8-shrunk release APK in `app/build/outputs/apk/release/` |
| `./gradlew test testDebugUnitTest` | All unit, Room, WorkManager and Compose UI tests |
| `./gradlew spotlessApply` | Formats the code |
| `./gradlew spotlessCheck lintDebug test testDebugUnitTest assembleDebug` | The full check that CI runs |

Debug builds enable StrictMode, which logs disk or network access on the main thread.

## Install an APK

1. Download `Lumen.apk` from the
   [latest release](https://github.com/andrian-maksym-balaichuk-dev/lumen/releases/latest/download/Lumen.apk).
2. Open it on the phone and allow installing apps from that source when Android asks.
3. Or, with USB debugging: `adb install Lumen.apk`.

## Project structure

Each module applies one convention plugin from `build-logic/convention` and sets its namespace:

| Plugin | Used by |
|---|---|
| `lumen.android.application` + `lumen.android.application.compose` | `app` |
| `lumen.android.feature` | `feature:*` (Compose, Hilt, ViewModel, navigation and the shared core modules) |
| `lumen.android.library` / `lumen.android.library.compose` | Android core modules |
| `lumen.jvm.library` | `core:common`, `core:model`, `core:domain` (plain Kotlin, explicit API mode, Android Lint) |
| `lumen.android.room` | `core:database` (Room, KSP, exported schema) |
| `lumen.hilt` | Every module with injection |

To add a module: create the folder with a `build.gradle.kts` that applies the right plugin, add it to
`settings.gradle.kts`, and add any new dependency to `gradle/libs.versions.toml`. Versions are never
written in module build files, and only stable versions are allowed. Sources go in
`src/main/kotlin/sk/mpage/lumen/<core|feature>/<name>/`, tests in `src/test/kotlin/…`.

## Code style

- Formatting: ktlint (`ktlint_official`, max line length 120, trailing commas) through Spotless,
  configured in `.editorconfig`.
- Library modules keep declarations `internal` unless another module uses them.
- User-facing text lives in `strings.xml`, in English (`values/`) and Slovak (`values-sk/`).
- Time is read through an injected `Clock` or `MonotonicClock`, never `System.currentTimeMillis()`.
- Dispatchers are injected, never hard-coded in business code.
- Coroutine cancellation is never swallowed; `runCatching` is not used around suspend calls.
- Naming: implementations are named by what makes them different (`OfflineFirstCategoryRepository`,
  not `CategoryRepositoryImpl`); use cases are verb + noun + `UseCase`; tests are backtick
  sentences that describe behaviour.
- Test code is opted in to the experimental coroutine test APIs by the build; production code is not.

## Tests

| Level | Where | Tools |
|---|---|---|
| Pure unit | `core:common`, `core:model`, `core:domain` | JUnit 4, kotlin.test, coroutines-test |
| Data | `core:network`, `core:database`, `core:datastore`, `core:data` | MockWebServer, in-memory Room on Robolectric, temporary DataStore |
| ViewModel | `feature:*` | Fakes from `core:testing`, Turbine, virtual time |
| Compose UI | `feature:*`, `core:designsystem` | Compose UI test (v2 rule) on Robolectric |
| Worker | `core:work` | WorkManager test helpers |

All tests run on the JVM, so no device is needed.

## Continuous integration

[`.github/workflows/ci.yml`](../.github/workflows/ci.yml) runs on every push to `main`: it rejects
pre-release dependencies, runs the full check and uploads the reports and the debug APK as artifacts.

## Release

[`.github/workflows/release.yml`](../.github/workflows/release.yml) runs when a tag starting with `v`
is pushed. It runs the checks and tests, builds the release APK signed with the release key,
**fails if the APK is signed with the debug key**, and publishes a GitHub release with:

- `Lumen-<version>.apk`, the versioned file,
- `Lumen.apk`, the same file under a fixed name, so
  [`releases/latest/download/Lumen.apk`](https://github.com/andrian-maksym-balaichuk-dev/lumen/releases/latest/download/Lumen.apk)
  always points to the newest version,
- `Lumen-<version>.apk.sha256`, the checksum.

Tags with a hyphen (`v1.2.0-rc1`) become pre-releases.

### Publishing a version

1. Set `versionCode` (always higher than the last one) and `versionName` in `app/build.gradle.kts`,
   for example `11` and `"1.1.0"`.
2. Commit and push.
3. Tag and push the tag:

   ```sh
   git tag v1.1.0
   git push origin v1.1.0
   ```

### Signing setup (once)

The release key never enters the repository.

1. Create a keystore outside the project and back it up. Every future update must be signed with it:

   ```sh
   keytool -genkeypair -v -keystore ~/keys/lumen-release.jks -alias lumen -keyalg RSA -keysize 4096 -validity 10000
   ```

2. For local release builds, add the four properties to `~/.gradle/gradle.properties`:

   ```properties
   lumenKeystorePath=/Users/you/keys/lumen-release.jks
   lumenKeystorePassword=…
   lumenKeyAlias=lumen
   lumenKeyPassword=…
   ```

   Without them `assembleRelease` falls back to the debug key, which is fine for local testing only.

3. For CI, add the same values as repository secrets:

   ```sh
   base64 -i ~/keys/lumen-release.jks | gh secret set LUMEN_KEYSTORE_BASE64
   gh secret set LUMEN_KEYSTORE_PASSWORD
   gh secret set LUMEN_KEY_ALIAS
   gh secret set LUMEN_KEY_PASSWORD
   ```

4. Check any APK's signature:

   ```sh
   $ANDROID_HOME/build-tools/<version>/apksigner verify --print-certs Lumen.apk
   ```
