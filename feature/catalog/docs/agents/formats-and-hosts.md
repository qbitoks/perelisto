# feature/catalog — format selection & server quirks

Companion to `feature/catalog/AGENTS.md`.

## Format capsule & menu (`BookFormats.kt`)
- `OpdsParser` orders formats: EPUB, FB2, conversions, PDF, DJVU last; `CatalogViewModel.formatsOf` puts
  the open catalog's `Catalog.format` (EPUB/FB2, Flibusta FB2) first.
- The capsule shows the last picked format (newest download `createdAt`, renewed by `enqueue` on every pick;
  a done copy deleted from the library doesn't count), else the catalog's default; transitions progress →
  «Читать» («Читать · TXT» when not the catalog's format or several copies exist).
- `•••` appears whenever there is anything to show: the other EPUB/FB2, conversions under «Другие форматы»
  (only when the book has EPUB/FB2), and «Отменить загрузку» for every pending download.
- Extra formats land as separate library books (`bookId` = file SHA-1). Flibusta offers 6 formats (all but
  FB2 converted on the fly).

## Refusals & observed host quirks (checked 2026-10-16)
- `NetworkErrors.isUnavailable` (sign-in, another site, 4xx, HTML page) is final: the capsule tries the next
  EPUB/FB2 (menu picks do not), then the sheet offers «Открыть на сайте»; `CatalogRepository.downloadIssues`
  marks the catalog until a subsequent success.
- Librusec book links return an HTML page; iKnigi redirects to a LitRes trial (403 from a foreign IP/VPN,
  works from a Russian IP; empty `hub_id` returns HTML); EKNIGA sections return a MySQL error page;
  PROFILIB declares search on dead host `profilib.me`.
