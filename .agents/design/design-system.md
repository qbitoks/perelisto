# Shared visual system

- Apply `.agents/design/apple-books-guidelines.md` for scope and `.agents/DECISIONS.md` for overrides;
  build every screen from `core/designsystem` tokens and components instead of per-screen styling.
- Keep covers large and chrome sparse; pair `SerifDisplay` (Source Serif) display titles with `UiSans` (Inter)
  controls and metadata.
- Two themed surfaces share one component set:
  - **App chrome** (`perelistoColors(dark)` in `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/Theme.kt`):
    Light and Dark modes.
  - **Reader chrome** (`ReaderPalette.uiColors()` in `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/ReaderUiColors.kt`):
    every panel, sheet, menu, button and dialog opened from a book mixes surfaces and labels from the reading
    page; never hardcode white, black, or `#242424` fills in reader UI.
- Keep navigation, selected tabs, primary CTAs, active filters/segments and selection outlines monochrome
  (`label` / `background` / `fill`). Use one brand green `accent` across the app (including switches,
  inline actions and reading goals); reserve other hues strictly for covers, semantic statuses and in-book marks.

## Semantic colors (`PerelistoColors`)
Canonical values live in `Theme.kt`; update code, `ThemeColorsTest` and this table together.

| Token | Light | Dark | Role |
|---|---|---|---|
| `background` | `#FFFFFF` | `#000000` | Plain screens and dark full-screen grouped screens («Настройки») |
| `groupedBackground` | `#F2F1F7` | `#000000` (screen) / `#1C1C1E` (sheet) | Grouped-card screens and grouped modal sheets |
| `surface` | `#FFFFFF` | `#1C1C1E` | Plain modal sheets and cards on dark `#000000` grouped screens |
| `card` | `#FFFFFF` | `#2C2C2E` | `GroupedCard` in sheets, standalone cards, dialogs over dark sheets |
| `selectedRow` | `#E5E5EA` | `#525256` | Selected segment (dark), current TOC chapter (≥ 7:1 with `label`) |
| `label` | `#000000` | `#FFFFFF` | Primary text, icons, primary CTA/pill/`Confirm` fill, selection rings |
| `secondaryLabel` | `#6C6C70` | `#A5A5A7` | Authors, subtitles, footnotes, search hints (≥ 4.5:1 on `card` and `groupedBackground`) |
| `tertiaryLabel` | `#8E8E93` | `#7C7C80` | Chevrons, clear buttons, placeholders, disabled text (≥ 3:1 on `card`) |
| `separator` | `#DCDCDE` | `#38383A` | `0.5 dp` hairline dividers and card/swatch borders |
| `fill` | `#EDEDEF` | `#3D787880` | Control tracks, inactive pills, input fills, secondary buttons inside cards |
| `capsule` | `#E5E5E7` | `#343434` | Secondary `CapsuleButton` on `background` / `groupedBackground` / `surface` |
| `glass` / `glassFallback` | `#B8F7F7F7` / `#F2F7F7F7` | `#B31C1C1E` / `#F21C1C1E` | Backdrop-blurred glass tint / popup fallback |
| `bandTop` → `bandBottom` | `#FFFFFF` → `#F1F1F1` | `#1E1E1E` → `#010101` | `SectionBand` vertical gradient |
| `accent` | `#2E6A4F` | `#5FB38A` | Single brand green: inline action rows, enabled `IosSwitch`, favorite ★, override dot/«Книга» badge, downloaded check, reading-goal arc and day rings (≥ 5.5:1 on `card`) |
| `onAccent` | `#FFFFFF` | `#000000` | Text and icons drawn on solid `accent` fills (≥ 6.3:1) |
| `destructive` | `#D70015` | `#FF6961` | Delete/remove actions, per-tab resets, validation/download errors (≥ 4.7:1) |
| `bookmark` | `#FF3B30` | `#FF3B30` | Active bookmark icon and corner ribbon |
| `badgeBackground` / `badgeText` | `#DDEBFB` / `#1C416E` | `#1C416E` / `#D8F5FF` | «НОВАЯ» unread cover badge (≥ 8.5:1) |

- **Dark elevation ladder:** step layers cleanly (`#000000` full-screen → `#1C1C1E` modal sheets & full-screen cards →
  `#2C2C2E` sheet cards & dialogs over sheets → `#525256` active highlight) so dialogs never match the sheet behind them.
- **Reader chrome contrast (`ReaderUiColors.kt`):** maintain WCAG AA contrast on reader `surface` and `card` for
  **all** foreground roles — not only `label`, but also `secondaryLabel`, `accent` and `destructive` (shift lightness
  toward white/black on mid-tone pages such as «Тихая» or dark «Тепло» to stay ≥ 4.5:1). Keep `fill` visibly separated
  from `card` (≥ 10% luminance step) so tracks and tiles remain clear inside reader cards.
- **Bands & disabled states:** separate Home and Catalog sections with `SectionBand` gradients (first dark band flat `background`),
  never divider lines. Dim disabled rows, icons and sliders with `alpha = 0.35–0.40`; use `tertiaryLabel` for disabled labels.
- Never hardcode hex UI colors in features when a `PerelistoColors` token exists (including reading goals, bookmarks and
  `CircleButtonStyle.Confirm`, which uses inverted `label` / `background`). Keep in-book text marks in `.agents/design/reader.md`.

## Typography (`PerelistoType`)
Canonical values live in `Theme.kt`; respect Android font scaling (`sp`).

| Token | Family | Size / line, sp | Weight | Role |
|---|---|---|---|---|
| `largeTitle` | `SerifDisplay` | 34 / 41 | Bold | Top-level and pushed large titles («Главная», «Библиотека», «Каталог», «Настройки», collections) |
| `title1` | `SerifDisplay` | 26 / 32 | Bold | Centered display section titles («Цели по чтению») |
| `section` | `SerifDisplay` | 24 / 29 | Bold | `SectionTitle` headers and long (> 22 char) pushed folder titles |
| `sheetTitle` | `SerifDisplay` | 22 / 28 | Bold | Leading sheet hub titles («Коллекции», «Загрузки»), inline pushed titles («Предыдущие»), empty-state titles |
| `bookTitle` | `SerifDisplay` | 20 / 25 | Semibold | Featured book titles (collection large list, catalog book sheet, contents header) |
| `title3` | `UiSans` | 20 / 25 | Bold | Settings group headers (`GroupHeader`) |
| `headline` | `UiSans` | 17 / 22 | Semibold | Centered sheet navbar titles, all book list row titles, dialog titles, primary capsules |
| `body` | `UiSans` | 17 / 22 | Regular | Grouped/menu/folder rows, form inputs, `GlassCapsule`, dialog actions |
| `callout` | `UiSans` | 16 / 21 | Regular | Long-form prose in sheets (book descriptions and annotations) |
| `subheadline` | `UiSans` | 15 / 20 | Regular (Semibold for compact card titles and active pills) | Authors, cover captions, compact continue/previous cards, filter pills, segments, slider values |
| `footnote` | `UiSans` | 13 / 18 | Regular | Row subtitles, card footnotes, metadata, status and error notes |
| `badge` | `UiSans` | 13 / 16 | Semibold, uppercase, +0.6 sp | «НОВАЯ» badge, `ActionPill` («ЧИТАТЬ») |
| `caption` | `UiSans` | 12 / 16 | Regular (Semibold uppercase +0.6 sp for subheaders) | Form field labels, choice-tile captions, stacked segment captions, series labels, card subheaders |
| `tab` | `UiSans` | 11 / 13 | Medium | `FloatingTabBar` labels |
| Reader chrome | Preset | Preset | Preset | `readerChromeTextStyle` (`core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/ReaderChromeStyle.kt`); see `.agents/design/reader.md` |

- Use `SheetHeader` with exactly two tiers: leading `sheetTitle` (Serif 22 Bold) for collection/list hubs («Коллекции», «Загрузки»),
  or centered `headline` (Sans 17 Semibold) for settings, editors, add/edit flows and modal tools. Never mix centered serif or ad-hoc sans sizes.
- Use `headline` (17 Semibold) for book titles in every book list («Библиотека» list, «Серии», «Предыдущие», library search,
  catalog feeds, «Загрузки»), and `subheadline` Semibold (15) inside compact `242 dp` horizontal cards.

## Surfaces, spacing, radii and glass
- **5-step corner radius scale** (plus concentric inner rule `inner = outer − padding`):
  - `Cover` (`1.5 dp`): `BookCover` only.
  - `Small` (`12 dp`): compact horizontal cards («Продолжить»/«Предыдущие»), TOC active row, dialog inputs, choice-tile swatches (`16 − 4`).
  - `Medium` (`16 dp`): choice-tile outer rings, cyclic spacing tiles, stacked `SegmentedControl` (inner `16 − 3 = 13 dp`), page preview frame.
  - `Large` (`20 dp`): `GroupedCard` and standalone cards.
  - `Overlay` (`22–23 dp`): `PullDownMenu` (`22 dp`), dialogs (`22 dp`), `PerelistoSheet` top corners (`23 dp`).
  - `Pill` (`CircleShape`): buttons, capsules, `FloatingTabBar`, search bars, inline `SegmentedControl`, filter/preset pills, floating speech mini-player.
  - Inline text-link ripple clip: `8 dp` (`CircleShape` for full-width reader panel rows).

| Element | Canonical dp | Shape |
|---|---|---|
| `CircleButton` | `44` header/toolbar (`40` compact row, `48` search/book action, `52` selection bar, `58` bottom search) | `CircleShape` |
| `CapsuleButton` / `GlassCapsule` | Min height `48` (`44` `GlassCapsule` in headers, `52` selection bar) | `CircleShape` |
| `ActionPill` / filter pill | Compact (`22 × 7` action pill; `14 × 7` filter/preset pill; min touch target `44–48`) | `CircleShape` |
| `GroupedCard` / `GroupedRow` | Inset `16`; unified row min height `52` across all grouped lists and settings | `Large` (`20 dp`) |
| `PerelistoSheet` | Below status bar (`max(statusTop, 24)` on tablets); no `ModalBottomSheet` | Top `23 dp` |
| `PullDownMenu` | Width `250` standard / `280` wide (book & format menus) | `Overlay` (`22 dp`) |
| `PerelistoConfirmDialog` / `PerelistoInputDialog` | Width `270–330`; split buttons min `48`; input min `44` | `Overlay` (`22 dp`) / `Small` (`12 dp`) |
| `SegmentedControl` | Min height `36` inline (`58` stacked icon+label) | `CircleShape` / `Medium` (`16 dp`) |
| Choice tile (palettes, fonts, tones) | Swatch height `64` (5 palettes in one row; `84` scrolling tiles) | `Small` (`12 dp`) in `Medium` (`16 dp`) ring |
| Compact horizontal book card | Width `242`, min height `78`, gap `16` | `Small` (`12 dp`) |
| `BookCover` | Preserve aspect ratio on shelves (`2:3` fallback) | `Cover` (`1.5 dp`), `hardcover()` + `softShadow` |

- **Surface hierarchy:** Grouped screens/sheets sit on `groupedBackground` with borderless `GroupedCard`s (`card`).
  Standalone cards on plain `background` (update banners, neutral «Предыдущие» cards) take a `0.5 dp` `separator` border
  (plus subtle `softShadow` in light mode).
- **Spacing and dividers:**
  - Main screens («Главная», «Библиотека», «Каталог»): `32 dp` horizontal content inset; `LargeTitleHeader` trailing controls at `16 dp` right (`12 dp` gap).
  - Grouped layouts: `16 dp` card inset, `18 dp` start / `16 dp` end inner row padding, `36 dp` horizontal inset for `GroupHeader` and card footnotes.
  - Dividers (`0.5 dp` `separator`) start at the text edge (after cover or leading icon slot) across `GroupedRow` and all book/folder lists.
- **Glass (`core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Glass.kt`):**
  - Wrap screens in `GlassScope` and use `.glass(shape, tint, elevation)` (Haze `22 dp` blur + `0.5 dp` hairline border: white `10%` dark / black `6%` light)
    for `FloatingTabBar`, floating search capsules, `CircleButton(Glass)`, `GlassCapsule`, `GlassToast`, and reader top/bottom panels.
  - Android `Popup` windows (`PullDownMenu`) cannot blur the parent window; use `glassFallback` (`alpha = 0.98f`), `0.5 dp` hairline border,
    and `28 dp` transparent shadow room so shadows never clip.
- **Sheets (`core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Sheet.kt`):**
  - Build all sheets on `PerelistoSheet` (closes on `35%` pull or fast `80 dp` fling; content scroll never closes; `Black 32%` scrim; no grabber unless required).
  - Close read-only and live-edit sheets with trailing `CircleButton(Close, Glass)`; edit/save sheets use leading `Close` (`Glass`) and trailing `Check` (`CircleButtonStyle.Confirm`).

## Shared components, controls and iconography
- **Buttons (`Buttons.kt`):** Primary CTA = `CapsuleButton` (`label` / `background`); Secondary = `CapsuleButton` (`capsule` / `label` on screens/sheets, `fill` / `label` inside cards);
  compact row CTA = `ActionPill`; header/bar text action = `GlassCapsule`; destructive card action = centered `destructive` text row inside `GroupedCard`.
- **Filter and preset pills:** Use one monochrome capsule style across status filters, catalog facets, goal presets and header toggles:
  active = `label` fill / `background` text (`subheadline` Semibold); inactive = `fill` / `label` text (`subheadline` Medium).
- **Inputs and search:** Never use Material `OutlinedTextField`. Use:
  - Glass search capsule (`CircleShape`, `.glass()`, leading search icon, trailing clear `Cancel`): `58 dp` bottom library search, `48 dp` catalog search and reader search sheet.
  - Inline sheet filter (`44 dp`, `CircleShape`, `fill` background).
  - Form fields: borderless `BasicTextField` inside `GroupedCard` with `caption` (`secondaryLabel`) above, or `12 dp` `fill` input in `PerelistoInputDialog`.
- **Dialogs and toasts (`Dialogs.kt`):** Always use `PerelistoConfirmDialog`, `PerelistoInputDialog` and `GlassToast` (`SnackbarHost`);
  never use Material `AlertDialog` or system `android.widget.Toast`.
- **Controls (`Controls.kt`, `Sections.kt`):** Use `IosSwitch` (`51 × 31 dp`, `accent` when on), `IosSlider` (`4 dp` `fill`/`label` track, `36 × 24 dp` white capsule thumb;
  horizontal-drag only past touch slop), `SegmentedControl` (sliding raised pill: `card` light / `selectedRow` dark, shrinking labels), and `ProgressBar` (`4 dp` capsule).
- **Pull-down menus (`Menu.kt`):** Optional top `Actions` icon-above-label row, optional `checkColumn`, `22 dp` icons, `body` items,
  `subheadline` `secondaryLabel` headers, `0.5 dp` dividers, and `destructive` actions separated at the bottom.
- **Empty, loading and error states:** Center `sheetTitle` (`label` with a `68 dp` `fill` circle emblem + primary/secondary `CapsuleButton` on empty main screens;
  `secondaryLabel` on empty shelves/search/tabs), optional `subheadline` `secondaryLabel` copy, `24 dp` `secondaryLabel` `CircularProgressIndicator`,
  and `ErrorOutline` + message + `CapsuleButton` retry. Pull-to-refresh uses `card` container and `label` spinner.
- **Iconography:**
  - **Filled (`Icons.Rounded`):** `FloatingTabBar` (`26 dp`), active toggle/status glyphs (active bookmark, favorite ★, downloaded/selected checkmarks), and solid playback controls (`Play`/`Pause`/`Skip`).
  - **Outlined (`Icons.Outlined`):** `CircleButton` icons (`size × 0.5`, e.g. `22 dp` at `44 dp`, including gear/download/delete/share), `GroupedRow` and settings rows (`24 dp` in `36 dp` slot),
    folder/collection lists (`24 dp`), `PullDownMenu` items and top `Actions` (`22–24 dp`), inactive reader toolbar icons (`26 dp`), and empty-state emblems (`32 dp`).
    Use stroke navigation glyphs (`ArrowBackIosNew`, `Close`, `MoreHoriz`, `Search`) consistently; never mix filled and outlined icons inside the same card or menu.
- **Book covers (`BookCover.kt`):** Route every local, remote and generated cover through `BookCover` (`hardcover()` spine shadow/highlight, light edges, `softShadow`, `1.5 dp` corners).

## Interaction, motion, accessibility and edge-to-edge
- **Touch targets and font scaling:** Ensure interactive targets are at least `44–48 dp` (pad compact pills, inline clear buttons and small icons so their hit box stays ≥ `44 dp`).
  Use `heightIn(min = ...)` instead of fixed `.height(...)` on every text-bearing card, row and button so large Android font scales never clip; fall back from `SegmentedControl` to a vertical radio list above `130%` font scale.
- **Press feedback:** Always apply `.clip(shape)` before `.clickable(...)` so ripples never bleed outside rounded shapes; omit ripple (`indication = null`) only where a dedicated thumb or sliding pill animates (`FloatingTabBar`, `IosSwitch`).
- **Motion and haptics:**
  - Tabs switch instantly (`EnterTransition.None`); pushed screens slide `1/3` width + fade (`260 ms` in / `220 ms` out); opening a book runs shared-element `BookTransition` (`420 / 400 ms`) or `0.92` scale+fade fallback.
  - Sliding pills use spring (`dampingRatio = 0.85f`, `stiffness = 500–550f`); disclosures, color crossfades and selection rings use `180–220 ms` tween; `PerelistoSheet` settles with `DampingRatioNoBouncy`.
  - Use light haptic ticks on choice-tile selection, bookmark toggles, drag start/reorder, and destructive long-press menus.
- **Edge-to-edge and IME:** Draw edge-to-edge behind transparent status and navigation bars; apply `statusBarsPadding()` to top bars, `horizontalSafePadding()` for landscape cutouts/nav bars,
  bottom scroll padding `96 + 24 dp` above `FloatingTabBar`, and `navigationBarsPadding().imePadding()` on every screen or sheet with text input.

## App navigation
- Keep «Главная · Библиотека · Каталог» in `FloatingTabBar` (`height 58 dp`, `21 dp` side / `12 dp` bottom inset above `navigationBarsPadding()`)
  with a separate `58 dp` glass search button (`9 dp` gap).
- Mark the selected tab with a translucent monochrome pill (`label` at `8%` light / `14%` dark); keep all tab icons and text monochrome `label`.
  Keep the bar fixed while content scrolls and blurs underneath.
- Top-level screens use `LargeTitleHeader` (`statusBarsPadding()`, `32 dp` start, `16 dp` end, `14 dp` top, `8 dp` bottom, `44 dp` trailing buttons, `12 dp` gap):
  - **Главная:** trailing gear (`Settings`) pushing «Настройки» (grouped screen, tab bar hidden).
  - **Библиотека:** trailing «≡» («Коллекции») and «•••» (view/sort/actions).
  - **Каталог:** trailing downloads (with monochrome count badge) and «•••», plus catalog switcher under the title.
- Pushed screens use a top bar (`16 dp` horizontal, `8 dp` vertical) with leading `CircleButton(ArrowBackIosNew)` and either a `LargeTitle` below at `32 dp`
  («Настройки», collections, catalog folders; `section` 24 sp when > 22 chars) or an inline centered `sheetTitle` for compact lists («Предыдущие»).
- Tapping the search button replaces the tab bar with a bottom `58 dp` glass search capsule and `58 dp` library/back circle (`.agents/design/home-library.md`);
  catalog search stays inline under the «Каталог» switcher.

## Adaptive and tablet layout (`Adaptive.kt`)
- Breakpoints (`AdaptiveMath` in `core/designsystem/src/main/kotlin/app/perelisto/core/designsystem/components/Adaptive.kt`):
  tablet at `≥ 600 dp`; two-column shelves and catalog sections at `≥ 720 dp`.
- Apply `horizontalSafePadding()` to clear landscape display cutouts and side navigation bars.
- Cap wide-screen columns with `centeredMaxWidth(AdaptiveWidth.*)`: `TabBar` (`460 dp`), `ActionBar` (`520 dp`), `SearchBar` (`600 dp`),
  `Settings` / `ReaderChrome` (`680 dp`), `List` (`760 dp`), `Catalog` (`840 dp`).
- `PerelistoSheet` spans full width on phones and centers at `580 dp` on tablets (`860 dp` with `wide = true`, `24 dp` side margin, side-scrim dismiss).
- Library grid scales from 2 columns on phones to 3–6 columns on tablets (`AdaptiveMath.libraryGridColumns`).
