# Design system: Lumora

Lumora (lumen + aurora) is the visual language of Lumen: layered translucency, floating chrome,
large titles and soft concentric shapes, built entirely on Material 3 components themed through
`MaterialTheme` and Lumora tokens. Everything lives in `core:designsystem`; feature modules use
`LumoraTheme`, `Lumora.*` tokens and the components below, never raw colors or Haze directly.

## Palette

Three key colors define the theme:

| Name | Role | Hex | Swatch |
|---|---|---|---|
| **Iris** | primary (indigo-violet) | `#4F46E5` | ![#4F46E5](https://placehold.co/24x24/4F46E5/4F46E5.png) |
| **Violet** | secondary | `#6D5BD0` | ![#6D5BD0](https://placehold.co/24x24/6D5BD0/6D5BD0.png) |
| **Ember** | tertiary (warm orange, streaks) | `#C2410C` | ![#C2410C](https://placehold.co/24x24/C2410C/C2410C.png) |

### Material 3 color roles

| Role | Light | | Dark | |
|---|---|---|---|---|
| primary | `#4F46E5` | ![](https://placehold.co/16x16/4F46E5/4F46E5.png) | `#BDBDFF` | ![](https://placehold.co/16x16/BDBDFF/BDBDFF.png) |
| onPrimary | `#FFFFFF` | ![](https://placehold.co/16x16/FFFFFF/FFFFFF.png) | `#20197A` | ![](https://placehold.co/16x16/20197A/20197A.png) |
| primaryContainer | `#E1E0FF` | ![](https://placehold.co/16x16/E1E0FF/E1E0FF.png) | `#3730A3` | ![](https://placehold.co/16x16/3730A3/3730A3.png) |
| onPrimaryContainer | `#14105E` | ![](https://placehold.co/16x16/14105E/14105E.png) | `#E1E0FF` | ![](https://placehold.co/16x16/E1E0FF/E1E0FF.png) |
| secondary | `#6D5BD0` | ![](https://placehold.co/16x16/6D5BD0/6D5BD0.png) | `#C9BFFF` | ![](https://placehold.co/16x16/C9BFFF/C9BFFF.png) |
| onSecondary | `#FFFFFF` | ![](https://placehold.co/16x16/FFFFFF/FFFFFF.png) | `#2A1B78` | ![](https://placehold.co/16x16/2A1B78/2A1B78.png) |
| secondaryContainer | `#E1E0FF` | ![](https://placehold.co/16x16/E1E0FF/E1E0FF.png) | `#3730A3` | ![](https://placehold.co/16x16/3730A3/3730A3.png) |
| onSecondaryContainer | `#14105E` | ![](https://placehold.co/16x16/14105E/14105E.png) | `#E1E0FF` | ![](https://placehold.co/16x16/E1E0FF/E1E0FF.png) |
| tertiary | `#C2410C` | ![](https://placehold.co/16x16/C2410C/C2410C.png) | `#FFB68A` | ![](https://placehold.co/16x16/FFB68A/FFB68A.png) |
| onTertiary | `#FFFFFF` | ![](https://placehold.co/16x16/FFFFFF/FFFFFF.png) | `#532200` | ![](https://placehold.co/16x16/532200/532200.png) |
| tertiaryContainer | `#FFE1CC` | ![](https://placehold.co/16x16/FFE1CC/FFE1CC.png) | `#7A3300` | ![](https://placehold.co/16x16/7A3300/7A3300.png) |
| onTertiaryContainer | `#3A1400` | ![](https://placehold.co/16x16/3A1400/3A1400.png) | `#FFE1CC` | ![](https://placehold.co/16x16/FFE1CC/FFE1CC.png) |
| error | `#BA1A1A` | ![](https://placehold.co/16x16/BA1A1A/BA1A1A.png) | `#FFB4AB` | ![](https://placehold.co/16x16/FFB4AB/FFB4AB.png) |
| onError | `#FFFFFF` | ![](https://placehold.co/16x16/FFFFFF/FFFFFF.png) | `#690005` | ![](https://placehold.co/16x16/690005/690005.png) |
| errorContainer | `#FFDAD6` | ![](https://placehold.co/16x16/FFDAD6/FFDAD6.png) | `#93000A` | ![](https://placehold.co/16x16/93000A/93000A.png) |
| onErrorContainer | `#410002` | ![](https://placehold.co/16x16/410002/410002.png) | `#FFDAD6` | ![](https://placehold.co/16x16/FFDAD6/FFDAD6.png) |
| background | `#F4F5FA` | ![](https://placehold.co/16x16/F4F5FA/F4F5FA.png) | `#0B0C12` | ![](https://placehold.co/16x16/0B0C12/0B0C12.png) |
| onBackground | `#12131A` | ![](https://placehold.co/16x16/12131A/12131A.png) | `#E4E5EE` | ![](https://placehold.co/16x16/E4E5EE/E4E5EE.png) |
| surface | `#F8F9FD` | ![](https://placehold.co/16x16/F8F9FD/F8F9FD.png) | `#0F1017` | ![](https://placehold.co/16x16/0F1017/0F1017.png) |
| onSurface | `#12131A` | ![](https://placehold.co/16x16/12131A/12131A.png) | `#E4E5EE` | ![](https://placehold.co/16x16/E4E5EE/E4E5EE.png) |
| onSurfaceVariant | `#464A57` | ![](https://placehold.co/16x16/464A57/464A57.png) | `#C6C9D4` | ![](https://placehold.co/16x16/C6C9D4/C6C9D4.png) |
| surfaceContainerLowest | `#FFFFFF` | ![](https://placehold.co/16x16/FFFFFF/FFFFFF.png) | `#0A0B10` | ![](https://placehold.co/16x16/0A0B10/0A0B10.png) |
| surfaceContainerLow | `#F2F3F8` | ![](https://placehold.co/16x16/F2F3F8/F2F3F8.png) | `#15161D` | ![](https://placehold.co/16x16/15161D/15161D.png) |
| surfaceContainer | `#ECEEF4` | ![](https://placehold.co/16x16/ECEEF4/ECEEF4.png) | `#1A1B23` | ![](https://placehold.co/16x16/1A1B23/1A1B23.png) |
| surfaceContainerHigh | `#E6E8EF` | ![](https://placehold.co/16x16/E6E8EF/E6E8EF.png) | `#24252E` | ![](https://placehold.co/16x16/24252E/24252E.png) |
| surfaceContainerHighest | `#E0E2EA` | ![](https://placehold.co/16x16/E0E2EA/E0E2EA.png) | `#2F303A` | ![](https://placehold.co/16x16/2F303A/2F303A.png) |
| outline | `#767A88` | ![](https://placehold.co/16x16/767A88/767A88.png) | `#90939F` | ![](https://placehold.co/16x16/90939F/90939F.png) |
| outlineVariant | `#C6C9D4` | ![](https://placehold.co/16x16/C6C9D4/C6C9D4.png) | `#464A57` | ![](https://placehold.co/16x16/464A57/464A57.png) |
| inverseSurface | `#2E3038` | ![](https://placehold.co/16x16/2E3038/2E3038.png) | `#E4E5EE` | ![](https://placehold.co/16x16/E4E5EE/E4E5EE.png) |

Roles not listed use the Material 3 defaults.

### Extra semantic colors

Material 3 has no slots for these, so they live in `LumoraColors` (`Lumora.colors`). They stay
the same when wallpaper colors are turned on.

| Token | Light | | Dark | |
|---|---|---|---|---|
| success | `#1E8E3E` | ![](https://placehold.co/16x16/1E8E3E/1E8E3E.png) | `#6DD58C` | ![](https://placehold.co/16x16/6DD58C/6DD58C.png) |
| successContainer | `#D3F5DC` | ![](https://placehold.co/16x16/D3F5DC/D3F5DC.png) | `#0F3D1E` | ![](https://placehold.co/16x16/0F3D1E/0F3D1E.png) |
| onSuccessContainer | `#062E14` | ![](https://placehold.co/16x16/062E14/062E14.png) | `#C8F5D2` | ![](https://placehold.co/16x16/C8F5D2/C8F5D2.png) |
| warning | `#B26A00` | ![](https://placehold.co/16x16/B26A00/B26A00.png) | `#FFB95C` | ![](https://placehold.co/16x16/FFB95C/FFB95C.png) |
| streakFlame | `#F2610D` | ![](https://placehold.co/16x16/F2610D/F2610D.png) | `#FF8A3D` | ![](https://placehold.co/16x16/FF8A3D/FF8A3D.png) |

## Typography

Font: [Inter](https://rsms.me/inter/) (variable font, SIL Open Font License), bundled as
`res/font/inter_variable.ttf`.

| Style | Size / line height (sp) | Weight |
|---|---|---|
| displayLarge | 64 / 68 | 800 |
| displayMedium | 48 / 52 | 700 |
| displaySmall | 36 / 44 | 700 |
| headlineLarge | 34 / 41 | 700 |
| headlineMedium | 28 / 34 | 700 |
| headlineSmall | 24 / 30 | 600 |
| titleLarge | 20 / 26 | 600 |
| titleMedium | 17 / 22 | 600 |
| titleSmall | 15 / 20 | 600 |
| bodyLarge / Medium / Small | 17/24, 15/20, 13/18 | 400 |
| labelLarge / Medium / Small | 15/20, 13/16, 11/14 | 600 |

## Shapes

| Token | Radius | Material 3 slot |
|---|---|---|
| xs | 8 dp | extraSmall |
| sm | 12 dp | small |
| md | 20 dp | medium |
| lg | 28 dp | large |
| xl | 36 dp | extraLarge |
| pill | 50 % | `CircleShape` |

## Spacing

Base unit 4 dp, read with `Lumora.spacing`.

| Token | Value | | Token | Value |
|---|---|---|---|---|
| xxs | 2 dp | | xl | 20 dp |
| xs | 4 dp | | xxl | 24 dp |
| sm | 8 dp | | xxxl | 32 dp |
| md | 12 dp | | huge | 48 dp |
| lg | 16 dp | | | |

Layout values: screen gutter 20 dp (compact) / 24 dp (medium), content max width 640 dp, card
padding 16 dp, list gap 12 dp, section gap 32 dp, minimum touch target 48 dp.

## Glass

Read with `Lumora.glass`. Text on every tint stays at 4.5:1 or better even without blur.

| Material | Blur | Light tint | Dark tint |
|---|---|---|---|
| Frost | 0 | white α 0.72 | `#1A1B23` α 0.70 |
| Thin | 16 dp | white α 0.55 | `#15161D` α 0.62 |
| Regular | 24 dp | white α 0.68 | `#15161D` α 0.72 |
| Thick | 0 | white α 0.94 | `#15161D` α 0.94 |
| Fallback | 0 | surfaceContainerHigh α 0.96 | surfaceContainerHigh α 0.96 |

Glass is off when "Reduce transparency" is on and in Android Studio previews. Glass surfaces have
a 1 dp top-lit highlight border, a shadow 8 dp below with 24 dp blur, and no tonal elevation.

## Motion

Read with `Lumora.motion`. All springs become instant (`snap`) and color changes a 150 ms fade
when the system animator scale is 0 or reduced motion is turned on.

| Spec | Damping / stiffness |
|---|---|
| press | 0.7 / 1400 |
| selection | 0.8 / 800 |
| dockResize | 0.85 / 500 |
| screen | 0.8 / 380 |
| colorChange | 1.0 / 1600 |
| questionChange | 0.85 / 500 |
| optionEnter | 0.75 / 600 |
| correctPop | 0.45 / 600 |
| badgePop | 0.4 / 500 |
| streakDot | 0.5 / 700 |

## Previews

`@LumoraPreviews` renders a composable in light and dark, at several font scales and screen
sizes.

## App icon

An adaptive icon: a white rounded "L" with a small sparkle (*lumen* means light) on an
indigo-to-violet gradient with a soft glow. It adapts to every launcher shape and supports Android 13
themed icons through its monochrome layer. The splash screen uses the same icon.

## Material 3 components

Every `Lumora*` component wraps or builds on the Material 3 component next to it.

| Screen | Components |
|---|---|
| Navigation | `NavigationBar` in a floating glass pill (`LumoraDock`), `NavigationRail` on wide windows (`LumoraRail`), `Badge` |
| All tabs | `LumoraLargeTopBar`: a large title that collapses into a centered inline title on a glass bar with rounded bottom corners, driven by `TopAppBarScrollBehavior` |
| Onboarding | `OutlinedTextField`, selectable avatar grid, `Button`, `TextButton` |
| Play | `SegmentedButton` (`LumoraSegmented`), `FilterChip`, `PullToRefreshBox`, `Card`, `SnackbarHost` |
| Game | `Card` answers with radio-button semantics, `CircularProgressIndicator` timer (`TimerRing`), `LinearProgressIndicator`, `AlertDialog` (quit), `ErrorState` card with Retry and Exit |
| Results | `Card` stat tiles, `Button`, `FilledTonalButton` |
| History | `ModalBottomSheet` (sort and filter), `Card`, `SegmentedButton` |
| Awards | `Card`, stat tiles, streak dots |
| Profile | `ListItem`, `Switch`, `SegmentedButton` (theme, language), `ModalBottomSheet` (avatar), `AlertDialog` (rename) |

