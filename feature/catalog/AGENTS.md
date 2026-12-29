# feature/catalog

«Каталог» tab: several OPDS catalogs (switcher, «Каталоги» sheet), home, folders, search, book sheet, downloads list. Network, cache and
downloads live in `core/data/.../catalog/` (`CatalogRepository`, `DownloadManager`, `NetworkErrors`).
Format capsule rules and observed host quirks: `feature/catalog/docs/agents/formats-and-hosts.md`.

## Entry points
- `feature/catalog/src/main/kotlin/app/perelisto/feature/catalog/CatalogScreen.kt` — home (bands like «Главная»),
  search mode and results, pushed folder screen
- `feature/catalog/src/main/kotlin/app/perelisto/feature/catalog/CatalogViewModel.kt` — `Feed` stack, `SearchResults`,
  author ranking, saved state
- `feature/catalog/src/main/kotlin/app/perelisto/feature/catalog/CatalogParts.kt` — rows, remote covers, error/empty
  blocks, `feedItems` (endless scroll)
- `feature/catalog/src/main/kotlin/app/perelisto/feature/catalog/BookSheet.kt` — sheets alongside
  `DownloadsSheet.kt`, `CatalogsSheet.kt` (favorites, «Мои каталоги», add/import/export; edit),
  `CatalogImport.kt` (import by link or file with ticks)
- `core/data/src/main/kotlin/app/perelisto/core/data/catalog/Catalogs.kt` — `Catalog`, `CatalogPresets`, `CatalogDirectory`
  (saved rows merged with presets, star/reset rules), prefs codec
- `core/data/src/main/kotlin/app/perelisto/core/data/catalog/DownloadManager.kt` — Room row + unique
  WorkManager work per download; Range resume, retries, import

## Conventions
- Layout follows `.agents/design/design-system.md`: `LargeTitleHeader`, `SectionBand`, `SectionTitle`
  from `core/designsystem` (shared with «Главная»); plain rows with 32 dp inset; sheets via `PerelistoSheet`.
- Errors travel as `NetworkErrors` codes and become text in `errorText()`; no raw exception text for known cases.
- Book sheet texts stay catalog-neutral (no «сервер готовит EPUB», no warnings from past refusals); a real failure shows
  its error under the capsule.
- Books with only unsupported formats (e.g. binary DOC; DjVu is now downloadable via Perelisto Документы) are
  hidden from lists with a count note, never shown as downloadable.
- Show only what the catalog declares (`CatalogPage.search/newBooks/popular/facets`); a `Catalog` field overrides it
  (Flibusta: its `/opds/new` is a menu and authors are searched separately). «Все/Книги/Авторы» only with `searchAuthors`.
- A book with no downloads but a `web` page (Open Library loans) is listed and offers «Открыть на сайте».
- «Каталоги»: tap opens any catalog (no add step), ★ toggles favorite, long press edits. Favorites feed the switcher
  menu under the title; built-in iKnigi is never deleted, only unstarred or reset; only own catalogs are removed.
- Downloads open nothing by themselves: book sheet, «Загрузки» and notification (`app/.../DownloadNotifier.kt`)
  offer «Читать». First download asks for notification permission.
- Sign-in: «Логин»/«Пароль» in `EditCatalog` (`vm.saveCatalog(catalog, login, password)`; empty password keeps the
  saved one, blank login signs out). `LOGIN` error offers «Войти» via `LocalSignIn`. Never prefill/show saved password.

## Gotchas
- `Feed` objects hold Compose state and their `LazyListState`; keep them in the ViewModel, not in composables.
- Cancelling a download disconnects its socket; that error must stay a stop (`stopped()`), not a failure.

## Commands
- `./gradlew.bat :feature:catalog:testDebugUnitTest --console=plain`
