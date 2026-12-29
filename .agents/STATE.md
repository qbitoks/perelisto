---
status: active
---
# STATE

## Current focus
- Current version: `0.12.0`. Work from the user's task; follow-ups below need an explicit task.

## Phone verification pending before distribution
- Tablet/large-screen UI: adaptive 2–6 col library grid, 2-col shelves/catalog sections, centred sheets
  (`FolioSheet`/`ReaderPositionSheet`), 700 dp centred reader column, cutout insets, multi-window resize.
- 0.12.0: DjVu (import, catalogs) opens only in Folio Документы 1.2.0, untried on a phone.
- 0.10.0–0.11.0: «Настройки → Модули» installs Folio Документы; PDFs open in it (pages, «Как книга»,
  contents, search, themes, volume keys) and return page position; untried on a phone or real scan.
- 0.9.0: volume page keys (off while reading aloud), download notifications + «Читать», «Лицензии»,
  «Каталоги» (iKnigi only, list import/re-import/export, old starred kept), «Настройки» screen.
- 0.6.0–0.8.0: read aloud & voice sheet (samples, rate/pitch, sleep timer, Google «Онлайн-голос»
  offline fallback, Piper/Silero engine install & voice download, Home self-update card).
- Reader & import: Basic/Advanced settings, scrubber/history/search/bookmark, txt/windows-1251/open-with,
  folder scan, real Flibusta MOBI/RTF/HTML/TXT & DOCX downloads, catalog switching/preset reset.

## Next steps
- Add secret `ANDROID_DEBUG_KEYSTORE_BASE64` (same preview keystore as Folio) to `qbitoks/folio-modules`
  so engine tags build in CI.
- Generate the baseline profile on a disposable emulator (the generator uninstalls the app).
- Replace archived Readium regressions with checks for the current UI; CI uses `scripts/ci-emulator.ps1`.
- Optional follow-ups (user's call): scroll scrubber with chapter/page bubble; keep or drop
  folio-modules `catalogs.json`.

## Known issues / verification gaps
- Emulator DNS proxy fails behind host VPN; a fresh AVD with `-dns-server` works.
- Page keys don't work in the built-in PDF viewer (they do in Folio Документы).
- Folio Документы has no annotations, forms or bookmarks yet (MJ PDF's engine supports them).
