# Data and repositories

## Entry points
- `core/data/src/main/kotlin/app/perelisto/core/data/library/LibraryRepository.kt` — canonical import/load/mutation example.
- `core/data/src/main/kotlin/app/perelisto/core/data/library/BookFiles.kt` — original, parsed cache and image paths.
- `core/data/src/main/kotlin/app/perelisto/core/data/db/PerelistoDatabase.kt` — Room schema registration; old migrations removed.
- `core/data/src/main/kotlin/app/perelisto/core/data/settings/SettingsRepository.kt` — persisted reader/library preferences
  (`ReaderPreferences.kt` shared codecs, `BookOverrides.kt` per-book overrides).
- `core/data/src/main/kotlin/app/perelisto/core/data/catalog/CatalogRepository.kt` — feeds, covers and catalog sources.
- `core/data/src/main/kotlin/app/perelisto/core/data/catalog/DownloadManager.kt` — download rows, resume and workers.
- `core/data/src/main/kotlin/app/perelisto/core/data/library/FolderScanner.kt` — SAF folder scans and scheduled imports.
- `core/data/src/main/kotlin/app/perelisto/core/data/library/ReadingStats.kt` — pure daily goal / streak / year-summary calculator (`ReadingStatsCalculator`).
- `core/data/src/main/kotlin/app/perelisto/core/data/backup/BackupManager.kt` — local JSON backup (`BackupCodec` v1, no passwords or book binaries).
- `core/data/src/main/kotlin/app/perelisto/core/data/modules/ModuleInstaller.kt` — engine/app installs from `perelisto-modules`
  (`ModulesRepository`, `ModuleIndexCodec`; SHA-256 + package + Perelisto cert check before `PackageInstaller`).
  `ModuleKind`: engines (`modules`) vs viewers (`viewers`); `PdfModule`/`PdfModuleLauncher` — Perelisto Документы
  protocol (sync with its `PerelistoLink.kt`). Lists: `CatalogRepository.fetchList`/`import`/`exportList` + `CatalogListCodec`;
  built-in catalog: `CatalogPresets` (iKnigi only).
- `core/data/src/main/kotlin/app/perelisto/core/data/di/DataModule.kt` — Hilt repository bindings; keep UI in feature modules.

## Invariants
- Load `.agents/rules/storage.md` before changing files, Room schemas, IDs, position strings or preference keys.
- Import through `LibraryRepository.import`; retain its mutex and byte-based deduplication for concurrent imports.
- Rebuild parsed caches through `LibraryRepository.load` from retained originals; caches are disposable.
- Model new persisted mutations after repository suspend functions and DAO flows, rather than screen-owned files or tables.
- Validate a catalog's feed address and optional download origin before saving; route network requests through `core/opds` HTTPS helpers.
- A download mirror rewrites only links whose host is its own catalog's (`downloadAddress`); other catalogs' links go as is.
- Catalog requests pass `CatalogRepository.auth(link)` to `HttpsRequest`: it scopes a sign-in to the catalog host and mirror.
- Keep acquisition IDs distinct from imported book IDs; download rows use link hashes and retain the returned `bookId`.
- Preserve unique worker scheduling and partial files for pause/resume; removing a download keeps the imported book.
- Keep want-to-read/finished shelves as book flags; user collection membership belongs to Room cross-reference rows.
- Preserve SAF source URI tracking and depth limits when extending folder scans; use the existing scanner worker.
- Edit reader settings through `updateReader`/`updateBookReader` (one DataStore edit); keep only book fields that differ.
- Use `SpacingPresets` for card cycles; persist actual spacing and margin values, without a custom-mode flag or saved preset index.

## Commands
- `./gradlew.bat :core:data:testDebugUnitTest --console=plain`
