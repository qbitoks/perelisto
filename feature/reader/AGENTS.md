# feature/reader
- Read `.agents/design/reader.md` for UI; `.agents/design/design-system.md` for shared components;
  `feature/reader/docs/agents/settings-and-scroll.md` for settings-panel and scroll-line details.

## Entry points
- Resolve symbols below in `feature/reader/src/main/kotlin/app/perelisto/feature/reader/`; search exact names first.
- `ReaderRoute` picks `PdfViewer` (PDF) or `ReaderScreen` — appearance, ink, lifecycle; `ReaderControls` — local UI state.
- PDF/DjVu → Perelisto Документы: `ReaderKind.External` (`core/data/.../PdfModule.kt`, `app/.../ReadingProvider.kt`); else `ModuleOffer`, DjVu `NeedsModule`.
- `ReaderSurface` — viewport, insets, guide geometry and layer order; `ReaderPages` — paged/scroll rendering.
- `readerInteractions` — tap targets, tap zones, long-press selection; `ReaderSelectionOverlays` — selection, notes, palette.
- `ReaderChrome` — overlays and page labels; `ReaderToolbar` / `ReaderNavigationPanel` — controls; `ReaderSheets` — sheets.
- `WindowEffects`, `ImmersiveMode`, `ReadingSessionEffect` — orientation, brightness, bars, session lifecycle.
- `ReaderKeys` / `ReaderKeysEffect` — hardware page keys from `MainActivity.onKeyDown/onKeyUp` into `controls.keyTurns` (pager and scroll); not in PDF.
- `ReaderViewModel` — snapshot `state`, `PaginationEngine`, navigation/history, eager flows and coroutine scope.
- `ReaderSearch` / `searchBook` — search job/state, normalization and snippets; `ReaderAnnotations` — range/text and persistence.
- `HorizontalPageTurner` — Slide/Curl/Fade; `tapZone` — pure gesture math; `ScrollReader` / `planScrollWindow` / `ScrollScrubber` — scroll, window and edge scrubber.
- `EdgeBrightnessOverlay` — opt-in left-edge brightness drag; `AnnotationsExport` — Markdown export from `FragmentsSheet`.
- `footerCenter`, `headerText`, `rememberClock`, `rememberBattery` — page chrome; `ReaderPageSettings` — inline page settings.
- `ChapterProgress` — shared TOC rows, titles and remaining pages; `GuideNavigation` — line state after successful turns.
- Settings (`ThemesSheet`, `ReadingSettingsSheet`, `SettingsEditor`): see `feature/reader/docs/agents/settings-and-scroll.md`.

## Rules
- Header/footer settings change text insets and re-paginate (`layoutGeneration`). Keep `ReaderViewModel.readingPosition`, never page index.
- On screens > 700 dp `ReaderStyle.pageMargin` centres a 700 dp reading column (`horizontalMargin` stays pure %); ignore <= 0 viewports during multi-window resize.
- Page title, footer, `BookmarkRibbon` and `NoteMarkers` slide with the page in paged mode; header/footer/ribbon stay fixed in scroll mode (keep inactive prev/next page buttons non-clickable).
- Fade page labels under controls without changing format/margins; keep visibility out of pagination inputs.
- Draw lines through `headerLook`/`footerLook` and `settings.shownFooter`; `textInsets` owns their space.
- Count remaining pages from TOC ranges, not parser chapters; leave unknown counts and pre-TOC text unlabeled.
- Count history expiry only on reading landings; keep history in `ReaderPositionSheet`; draw `GuidePage` on actual landings.
- Keep plain visible-control taps inert except dismissal; preserve target/selection priority.
- Test pure gestures/progress in `ReaderGesturesTest` / `ReaderProgressTest`; search example: `feature/reader/src/test/kotlin/app/perelisto/feature/reader/ReaderSearchTest.kt`.
- Keep reader overlays and window brightness in `ReaderControls`; keep settings tab/scroll state in `ThemesSheet`.
- Keep annotation flows and `viewModelScope.launch` in the ViewModel; preserve persistence order and read timing.
- Auto brightness disables touch/accessibility adjustment; observe the device setting and use it on manual takeover.

## Gotchas
- Scroll list: resolve pages by item key (`Page.key`), not index (right after prepends, `firstVisibleItemIndex` disagrees for a frame).
- Scroll reports carry the last shown `ScrollJump.id`; `onScrolledTo` drops older ones so stale reports don't undo jumps.
- `scrollToItem` right after replacing list items clamps to the old count: wait for `layoutInfo` first (`show()` in `ScrollReader`).
- Reading `ScrollLocator.originOf` in composition subscribes to every scroll frame; only do it while selection/highlight palette is open.
- `Page.lead` is swallowed spacing at a page break; paged mode ignores it, scroll mode adds it on top.
- `PageView` draws text in its own layer so title/clock/footer recompositions don't redraw text.
- Emulator cold start takes 4–5 s; open test books via `am start -W -a android.intent.action.VIEW -d file://...`.

## Commands
- `./gradlew.bat :feature:reader:testDebugUnitTest --console=plain`
