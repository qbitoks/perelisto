# Shared visual system

- Apply `.agents/design/apple-books-guidelines.md` for scope and `.agents/DECISIONS.md` for overrides;
  build every screen from `core/designsystem` tokens and components instead of per-screen styling.
- Keep covers prominent and chrome sparse; pair `SerifDisplay` (Source Serif) display titles with
  `UiSans` (Inter) controls and metadata.
- Two themed surfaces share one component set:
  - **App chrome** (`perelistoColors(dark)` in
    `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/Theme.kt`): Light and Dark modes.
  - **Reader chrome** (`ReaderPalette.uiColors()` in
    `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/ReaderUiColors.kt`): panels,
    sheets, menus, buttons and dialogs opened from a book mix surfaces from the page.
- Keep navigation, selected tabs, primary/compact CTAs (`CapsuleButton`, `ActionPill` «ЧИТАТЬ»),
  active filters/segments and selection rings monochrome (`label` / `background` / `fill`). Use one
  brand green `accent` for `IosSwitch`, inline text actions («Установить», «Открыть», «Экспорт»),
  favorites ★, per-book overrides, downloaded checks and reading goals. Reserve other hues strictly
  for covers, `destructive`, `bookmark`, unread `badge`, and in-book links/selection/highlights.

## Semantic colors (`PerelistoColors`)
Canonical Light/Dark hex values live in `Theme.kt`. Contrast invariants are enforced by
`core/designsystem/src/test/kotlin/app/perelisto/core/designsystem/ThemeColorsTest.kt` and
`feature/reader/src/test/kotlin/app/perelisto/feature/reader/ReaderUiColorsTest.kt`
(run `:core:designsystem:testDebugUnitTest` and `:feature:reader:testDebugUnitTest`).

| Token | Role & contrast invariant |
|---|---|
| `background` | Plain screens and dark full-screen grouped screens |
| `groupedBackground` | Full-screen grouped canvas (steps to sheet tone inside dark `PerelistoSheet`) |
| `surface` | Base-screen plain modal sheets & dialogs (do not paint inside-sheet backgrounds with it) |
| `card` | Base-screen `GroupedCard` and standalone cards (auto-elevated inside sheets via `inSheet()`) |
| `elevatedCard` | Internal token for `inSheet()`; feature code uses `card` / `surface` instead |
| `selectedRow` | Selected segment (dark), active TOC row (`label` ≥ 7:1 app / ≥ 4.5:1 reader) |
| `label` | Primary text, icons, primary CTA/`Confirm` fill, rings (≥ 7:1 app / ≥ 4.5:1 reader) |
| `secondaryLabel` | Authors, subtitles, footnotes, hints, active placeholders (≥ 4.5:1 on surfaces) |
| `tertiaryLabel` | Chevrons, clear glyphs, disabled button labels (≥ 3:1 on `card` and reader `surface`) |
| `separator` | `0.5 dp` hairline dividers and card/swatch borders |
| `fill` | Tracks, inactive pills, inputs, in-card secondary CTAs (`compositeOver(card)` ≥ 1.2:1) |
| `capsule` | Secondary `CapsuleButton` on screen/sheet canvases |
| `glass` / `glassFallback` | Backdrop-blurred tint / 98 % fallback (popups, sheets, reader top bars) |
| `bandTop` → `bandBottom` | `SectionBand` vertical gradient |
| `accent` / `onAccent` | Brand green (`accent` ≥ 4.5:1 on surfaces) & foreground (`onAccent` ≥ 4.5:1 on `accent`) |
| `destructive` | Delete/remove actions, resets, errors (≥ 4.5:1 on surfaces) |
| `bookmark` | Active bookmark icon and corner ribbon |
| `badgeBackground` / `badgeText` | «НОВАЯ» unread cover badge (≥ 7:1) |

- **Elevation ladders and `inSheet()`:**
  - Dark mode steps via `PerelistoColors.inSheet()` inside `PerelistoSheet`: base screen
    `groupedBackground` → modal sheet backdrop → sheet `elevatedCard` (cards, dialogs, and sheet
    `glassFallback` buttons) → `selectedRow`.
  - **Sheet background trap:** inside `PerelistoSheet`, dark `inSheet()` sets `surface = elevatedCard`
    so dialogs stand out above the sheet, while light plain sheets sit on white (`baseColors.surface`)
    and `groupedBackground` stays grey. Leave inner sheet backgrounds and sticky headers transparent
    (use `groupedBackground` only inside `grouped = true` sheets, never `surface`).
  - Light mode keeps `surface`, `card` and dialogs white, communicating elevation through the sheet
    scrim, `softShadow` and `separator` hairlines.
- **Reader chrome (`ReaderUiColors.kt`):** shift lightness minimally on mid-tone pages («Тишина»,
  dark «Тепло») to satisfy the table's contrast invariants, and keep dark `selectedRow` brighter than
  composited `fill`.
- **Section bands:** separate Home and Catalog sections with `SectionBand` gradients (first dark band
  flat `background`) instead of divider lines.
- **Disabled states:** use `tertiaryLabel` for disabled button labels (`CapsuleButton`, confirm dialog,
  reset rows); dim disabled rows, icons and sliders with `alpha = 0.38f`.
- **Hardcoded colors:** use `PerelistoColors` tokens in features (`CircleButtonStyle.Confirm` uses
  `label` / `background`), never ad-hoc hex UI fills. Legitimate fixed white/black exceptions:
  - White thumbs of `IosSwitch` and `IosSlider`.
  - Full-screen `ImageViewer` (`feature/reader/src/main/kotlin/app/perelisto/feature/reader/Overlays.kt`)
    white/black canvas.
  - White text over cover-tinted «Продолжить» cards and selection badges over covers.
  - In-book text marks (`palette.link`, selection blue, highlight inks) live in `.agents/design/reader.md`.

## Typography (`PerelistoType`)
Canonical font sizes, line heights and weights live in `Theme.kt`; respect Android font scaling (`sp`).
`PerelistoTheme` also maps these tokens to M3 `Typography` (e.g., `titleMedium = headline`,
`bodyLarge = body`, `labelLarge = callout`) so Material helpers inherit our scale.

| Token | Family | Role |
|---|---|---|
| `largeTitle` | `SerifDisplay` | Top-level and pushed large screen titles |
| `title1` | `SerifDisplay` | Centered display section titles («Цели по чтению») |
| `section` | `SerifDisplay` | `SectionTitle` headers, long (> 22 char) folder titles |
| `sheetTitle` | `SerifDisplay` | Leading `SheetHeader` hubs, inline pushed titles, empty titles |
| `bookTitle` | `SerifDisplay` | Featured rows (`118–127 dp` cover width) and TOC sheet header |
| `title3` | `UiSans` | Settings group headers (`GroupHeader`) |
| `headline` | `UiSans` | Centered `SheetHeader`, dialogs, primary CTAs, standard book list rows (`42–52 dp` covers) |
| `body` | `UiSans` | Grouped/menu/folder rows, inputs, `GlassCapsule`, dialog buttons |
| `callout` | `UiSans` | Long-form prose in sheets (book descriptions, annotations) |
| `subheadline` | `UiSans` | Authors, captions, inactive pills/segments, slider values |
| `subheadlineStrong` | `UiSans` | Compact `242 dp` card titles, active pills/segments, `GlassToast` |
| `footnote` | `UiSans` | Row subtitles, card footnotes, metadata, status and errors |
| `badge` | `UiSans` | «НОВАЯ» badge, `ActionPill` (shared components call `.uppercase()`) |
| `caption` | `UiSans` | Field labels, choice-tile captions, stacked segments, series |
| `sectionCaption` | `UiSans` | Card subheaders (`SettingsSubheader`; caller calls `.uppercase()`) |
| `tab` | `UiSans` | `FloatingTabBar` labels |
| Reader chrome | Preset | `readerChromeTextStyle` in `ReaderChromeStyle.kt`; see `.agents/design/reader.md` |

- Inside `SheetHeader`, use only two tiers: leading `sheetTitle` for collection/list hubs
  («Коллекции», «Загрузки»), or centered `headline` for settings, editors and modal tools. Avoid
  centered serif or ad-hoc sans sizes inside `SheetHeader`.
- Standard book list rows using `headline` cover «Библиотека» list, «Серии», «Предыдущие», library
  search, catalog feeds and «Загрузки».

## Surfaces, spacing, radii and glass
- **Corner radii (`PerelistoRadius` in `Theme.kt`; concentric inner radius = `outer − padding`):**
  - `Cover`: book covers (`BookCover`).
  - `Ripple`: text/row press ripples.
  - `Small`: compact cards, TOC active row, dialog inputs, choice swatches (`Medium − 4 dp`).
  - `Medium`: tile rings, spacing tiles, stacked `SegmentedControl` (inner `Medium − 3 dp`), preview.
  - `Large`: `GroupedCard` and standalone cards.
  - `Overlay`: `PullDownMenu`, dialogs and `PerelistoSheet` top corners.
  - `CircleShape`: round buttons, capsules, `FloatingTabBar`, search bars, inline segments, pills,
    speech mini-player.
- **Call-site sizing (component defaults live in `core/designsystem/components/`):**
  - Main screens («Главная», «Библиотека», «Каталог»): `32 dp` horizontal content inset.
  - `CircleButton` overrides: `48 dp` (search/book action), `52 dp` (selection bar), `58 dp` (library
    search back button); `CapsuleButton` uses `52 dp` min height in the selection bar.
  - `PullDownMenu`: pass `width = 280.dp` for wide book and format menus.
  - Filter / preset pills: `horizontal = 14 dp, vertical = 7 dp` inside a `44 dp` min hit box.
  - Choice tiles (palettes, fonts, tones): `64 dp` swatch height (5 palettes in one row; scrolling
    tiles `84 dp` wide).
  - Compact horizontal book card: `242 dp` wide, min height `78 dp`, `16 dp` gap, `PerelistoRadius.Small`.
- **Surface hierarchy and dividers:**
  - Grouped screens and `PerelistoSheet(grouped = true)` use `groupedBackground` with borderless
    `GroupedCard`s (`card`). Standalone cards on plain `background` (update banners, neutral
    «Предыдущие» cards) take a `0.5 dp` `separator` border (plus `softShadow` in light mode).
  - Dividers (`0.5 dp` `separator`) start at the text edge (after cover, leading icon or `checkColumn`)
    across `GroupedRow`, `PullDownMenu` and all book/folder lists.
- **Glass (`core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Glass.kt`):**
  - Wrap screens in `GlassScope` and apply `.glass(shape, tint, elevation)` (Haze blur +
    `glassHairline(isDark)`) to `FloatingTabBar`, glass search bars, `CircleButton(Glass)`,
    `GlassCapsule`, `GlassToast`, and reader top/bottom panels.
  - `PerelistoSheet` and reader top bars reset `LocalGlassState` to `null` so buttons inside them use
    solid `glassFallback` without double-blurring. `PullDownMenu` (`Popup`) and dialogs also share
    `glassHairline(isDark)`.
- **Sheets (`core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Sheet.kt`):**
  - Build all sheets on `PerelistoSheet` (never Material `ModalBottomSheet`): strict drag-to-close
    without accidental scroll dismissal, dimmed scrim, no grabber unless needed.
  - Close read-only and live-edit sheets with trailing `CircleButton(Close, Glass)`; edit/save sheets
    use leading `Close` (`Glass`) and trailing `Check` (`CircleButtonStyle.Confirm`).

## Shared components, controls and iconography
- **Buttons (`Buttons.kt`):** Primary CTA = `CapsuleButton` (`label` / `background`); Secondary =
  `CapsuleButton` (`capsule` / `label` on canvases, `fill` / `label` inside cards); compact row CTA =
  `ActionPill`; header/bar text action = `GlassCapsule`; destructive card action = centered
  `destructive` row inside `GroupedCard`.
- **Filter and preset pills:** Monochrome capsule across status filters, catalog facets, goal presets
  and header toggles: active = `label` / `background` (`subheadlineStrong`); inactive = `fill` /
  `label` (`subheadline`).
- **Inputs and search:** Never use Material `OutlinedTextField`. Active placeholders use
  `secondaryLabel`. Use:
  - Glass search capsule (`CircleShape`, `.glass()`, leading search icon, trailing `44 dp` clear box):
    min height `58 dp` in bottom library search (paired with `58 dp` back circle), `48 dp` in catalog
    search and reader search sheet.
  - Inline sheet filter (min height `44 dp`, `CircleShape`, `fill` background).
  - Form fields: borderless `BasicTextField` inside `GroupedCard` with `caption` (`secondaryLabel`)
    above, or `Small` `fill` input in `PerelistoInputDialog`.
- **Dialogs and toasts (`Dialogs.kt`):** Always use `PerelistoConfirmDialog`, `PerelistoInputDialog`
  and `GlassToast` (`SnackbarHost`); never use Material `AlertDialog` or `android.widget.Toast`.
- **Controls (`Controls.kt`, `Sections.kt`):** `IosSwitch` (`accent` when on), `IosSlider`
  (horizontal-drag only), `SegmentedControl` (sliding raised pill: `card` light / `selectedRow` dark;
  vertical radio fallback above 130 % font scale), and `ProgressBar`.
- **Pull-down menus (`Menu.kt`):** Optional top `Actions` row, optional `checkColumn`, `22 dp` icons,
  `body` items, `subheadline` `secondaryLabel` headers, `0.5 dp` dividers, `destructive` items at end.
- **Empty, loading and error states:**
  - Empty main screen: centered `68 dp` `fill` circle emblem, `sheetTitle` (`label`), optional
    `subheadline` (`secondaryLabel`), primary/secondary `CapsuleButton`.
  - Empty shelf or search: centered `sheetTitle` (`secondaryLabel`) and optional `subheadline` hint.
  - Loading: `24 dp` `secondaryLabel` `CircularProgressIndicator`; pull-to-refresh uses `card` / `label`.
  - Error: `ErrorOutline` emblem, message and `CapsuleButton` retry.
- **Iconography:**
  - **Filled (`Icons.Rounded`):** `FloatingTabBar` (`26 dp`), active toggle/status glyphs (active
    bookmark, favorite ★, downloaded/selected checkmarks), playback controls (`Play`/`Pause`/`Skip`),
    and structural utility glyphs (`ArrowBackIosNew`, `KeyboardArrowRight`, `Check`, `Cancel`,
    `RemoveCircle`, `DragHandle`, `OpenInNew`, `Search` in tab/search bars).
  - **Outlined (`Icons.Outlined`):** `CircleButton` (`size × 0.5`), `GroupedRow` and settings rows
    (`24 dp` in `36 dp` slot), folder/collection lists (`24 dp`), `PullDownMenu` items and top
    `Actions` (`22` / `24 dp`), inactive reader toolbar (`26 dp`), and empty-state emblems (`32 dp`).
  - Keep one icon family per card or menu except structural utility glyphs above; an active toggle
    switches that specific glyph from `Outlined` to `Rounded`.
- **Book covers (`BookCover.kt`):** Route every local, remote and generated cover through `BookCover`
  (`hardcover()` lighting, `softShadow`, `PerelistoRadius.Cover`, preserving aspect ratio with `2:3`
  fallback).

## Interaction, motion, accessibility and edge-to-edge
- **Touch targets and scaling:** Standard interactive targets are `48 dp` (Android baseline) with a
  `44 dp` floor for compact header/inline controls (`CircleButton`, pills, clear buttons, `IosSwitch`,
  `IosSlider`, `GroupedRow` remove ⊖, clickable `SectionTitle`); inline `SegmentedControl` (`36 dp`)
  is the single compact-density exception. Use `heightIn(min = ...)` instead of fixed `.height(...)`
  on text-bearing cards, rows, buttons and `FloatingTabBar` so large Android font scales never clip.
- **Accessibility (a11y):**
  - Provide localized `contentDescription` on every icon-only control; pass `null` on decorative icons
    paired with visible text.
  - Set explicit semantics `Role` (`Button`, `Tab`, `Switch`, `RadioButton`); use `.toggleable()` /
    `.selectable()` so TalkBack announces localized states natively (never hardcode English
    `stateDescription`).
  - Compose animations honor the system animator scale automatically.
- **Press feedback:** Apply `.clip(shape)` before `.clickable(...)` so ripples match rounded corners;
  omit ripple (`indication = null`) only where a dedicated thumb or sliding pill animates
  (`FloatingTabBar`, `IosSwitch`).
- **Motion (`PerelistoMotion` in `Theme.kt`):** canonical durations and springs live in `Theme.kt`.
  - Reuse `PerelistoMotion` instead of hardcoded durations; specialized gesture or gauge curves
    (`ScrollScrubber`, `EdgeBrightnessOverlay`, `ReadingGoalsCard`) may stay local.
  - Tabs switch instantly (`EnterTransition.None`); pushed screens slide `1/3` width + fade; search
    fades; book open/close runs shared-element `BookTransition` or scale+fade fallback.
  - `PullDownMenu` scales from its anchor; reader panels, chips and selection rings use `FastMs`;
    disclosures, chevrons, `BookTransition` fades and palette crossfades use `StandardMs`; sliding
    pills use `PillSpring`; `PerelistoSheet` uses `SheetSpring`.

| Haptic event | `HapticFeedbackType` |
|---|---|
| Bookmark toggle | `ToggleOn` / `ToggleOff` |
| Choice tile, selection handle, scroll scrubber | `TextHandleMove` |
| Drag-reorder start / step | `GestureThresholdActivate` / `SegmentFrequentTick` |
| Reader word selection, catalog row edit, custom font delete | `LongPress` |

- **Edge-to-edge and IME:** Draw behind transparent status and navigation bars; apply
  `statusBarsPadding()` to top bars, `horizontalSafePadding()` for landscape cutouts/nav bars,
  `floatingBarBottomClearance()` (in `TabBar.kt`) for lists scrolling behind `FloatingTabBar` or the
  bottom search bar, and `navigationBarsPadding().imePadding()` on every screen or sheet with input.

## App navigation
- Keep «Главная · Библиотека · Каталог» in `FloatingTabBar` alongside the glass search circle; mark
  the selected tab with a translucent monochrome pill while content scrolls and blurs underneath.
- Top-level screens use `LargeTitleHeader`:
  - **Главная:** trailing gear (`Settings`) pushing «Настройки» (grouped screen, tab bar hidden).
  - **Библиотека:** trailing «≡» («Коллекции») and «•••» (view/sort/actions).
  - **Каталог:** trailing downloads (with monochrome count badge) and «•••», plus catalog switcher.
- Pushed screens use a top bar (`16 dp` horizontal, `8 dp` vertical) with leading
  `CircleButton(ArrowBackIosNew)` and either a `largeTitle` below at `32 dp` (`section` when
  > 22 chars) or an inline centered `sheetTitle` for compact lists («Предыдущие»).
- Search button replaces the tab bar with the bottom glass search bar (see `.agents/design/home-library.md`);
  catalog search stays inline under the switcher.

## Adaptive and tablet layout (`Adaptive.kt`)
- Canonical breakpoints and column widths live in `AdaptiveMath` / `AdaptiveWidth`
  (`core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Adaptive.kt`).
- Apply `horizontalSafePadding()` and cap wide-screen columns with `centeredMaxWidth(AdaptiveWidth.*)`.
- `PerelistoSheet` uses full width on phones and centers on tablets (wider with `wide = true`,
  side-scrim dismiss); the library grid scales column count from available width.
