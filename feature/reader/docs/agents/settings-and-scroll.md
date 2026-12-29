# feature/reader — settings panel & scroll-line rules

Detail companion to `feature/reader/AGENTS.md` and `.agents/design/reader.md`.

## Settings panel
- Settings (`core/data/.../settings/SettingsRepository.kt`): `ThemesSheet` → `ReadingSettingsSheet`
  (also `ReadingDefaultsSheet`) in a full-height `PerelistoSheet`, no grabber; edit via `SettingsEditor`.
- Pin `PageSettingsPreview` (`PreviewSource`) outside per-tab scrolling; use `Paginator`/`PageView` with
  `samplePreviewSource()`, even in a book (book numbers flicker on re-pagination).
- Preview taps only step the guide (turning at its ends); tabs/manual scroll navigate settings. Keep
  «Прокрутка» scroll; paged modes swipe via `HorizontalPageTurner`.
- Apply settings immediately; use `SettingsSegments` (shrinking labels; `SettingsOptions` only >130 % text)
  for short choices, `SettingsChoice` for fonts; disable overscroll stretch in the settings panel.
- Keep palette/size/window/turning on Basic; start Advanced with lines, then font/spacing/colour, guide
  last. Reset affects Advanced only. Ignore unchanged edits, including repeated slider endpoint events.
- Use `SpacingSettingsCard` for cyclic interval/margin controls and shared-value sliders.
- Use `FooterContentCapsules`; cycle progress on tap. Show only geometry in «Подробнее», or a hidden-line
  hint when empty; retain saved settings.

## Line disclosures & Scroll boundaries
- Order line details in `SettingsSubheader` groups: look (size, opacity, capitals), position, separation
  (rule, gap, boundary), behaviour (chapter start); default Scroll blocks to 36 dp.
- Keep disclosure state separate from persisted line settings; edits activate only visible legacy values.
- In Scroll, keep each boundary in its line disclosure; use `ReaderLineBlock` geometry in reader & preview.
- Keep the rule on the block edge; absolute gap 0 reaches it. Preserve legacy paged gaps; resolve None to Clip.
