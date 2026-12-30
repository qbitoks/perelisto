# Shared visual system

## Entry points
- Read `.agents/design/design-system.md` before changing shared theme, typography, components or navigation visuals.
- `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/Theme.kt` — semantic colours (`inSheet`), `PerelistoRadius`, `PerelistoMotion` and `PerelistoType`.
- `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/ReaderPalette.kt` — reading-surface colours.
- `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/ReaderFonts.kt` — built-in font keys, user `CustomFonts` (`files/fonts/`, `custom:` prefix) and `TypefaceProvider`.
- `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/BookCover.kt` — local-file (mtime cache-busted) and generated covers.
- `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Sections.kt` — canonical themed component example.
- `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Adaptive.kt` — tablet breakpoints (`AdaptiveMath`, `AdaptiveWidth`), `centeredMaxWidth`, `horizontalSafePadding`.
- `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Dialogs.kt` — `PerelistoConfirmDialog`,
  `PerelistoInputDialog`, `GlassToast` (avoid Material `AlertDialog` / `OutlinedTextField`).
- `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Glass.kt` — backdrop source and glass fallback.
- `readerChromeTextStyle`, `PageTurnIcons`, `ReaderSpacingIcons` + stacked `SegmentedControl`: preserve page-turn geometry and outline weight.

## Invariants
- Reuse semantic `Perelisto.colors` and `PerelistoType` in feature UI; add shared visual roles here.
- Keep app theme colours separate from `ReaderPalettes`; book appearance can differ from the app.
- Reader UI colours derive from the page in `ReaderUiColors.kt` and are verified by `ReaderUiColorsTest`.
- Keep reader font keys stable; coordinate new families with settings and both Compose previews and Android typefaces.
- Supply local cover files to `BookCover`; catalog network loading belongs to `core/data/`.
- Build sheets on `PerelistoSheet` (`core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Sheet.kt`),
  not `ModalBottomSheet`: its fling and scroll handoff close it by accident. Dismissal math is in `SheetMath` (`SheetMathTest`).
  On screens >= 600 dp `PerelistoSheet` centres at 580 dp (860 dp with `wide = true`) with side-scrim dismiss.
- Provide `GlassScope` and its source modifier for backdrop blur; preserve fallback fills for separate popup windows.
- Keep navigation actions and repository mutations in callers; shared components expose callbacks.
- Use `IosSlider(enabled = false)` for inactive controls; omit adjustable accessibility actions at the caller.
- Slider gestures use current callbacks, clamp values to the range and omit repeated unchanged values at endpoints.
- Sliders ignore taps and yield vertical moves to the scrolling parent; past touch slop a horizontal drag owns both axes
  through release, retains the thumb grab offset and reports cancellation separately from release.

## Commands
- `./gradlew.bat :core:designsystem:testDebugUnitTest :feature:reader:testDebugUnitTest --console=plain`
