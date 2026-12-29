# Book model

## Entry points
- `core/model/src/main/kotlin/app/perelisto/core/model/Book.kt` — chapters, metadata and TOC.
- `core/model/src/main/kotlin/app/perelisto/core/model/Block.kt` — block kinds and inline spans.
- `core/model/src/main/kotlin/app/perelisto/core/model/Position.kt` — locations, links and progress.
- `core/model/src/main/kotlin/app/perelisto/core/model/BookCodec.kt` — canonical cache codec.

## Invariants
- Keep positions independent of pagination; offsets index Kotlin text, and span ends are exclusive.
- Route in-book links through `internalTarget` and `parseInternalTarget`; footnote keys use `footnoteBlocks`.
- No backward compatibility required for persisted positions; see `.agents/rules/storage.md` before changing encoding.
- Bump `BookCodec.VERSION` when changing binary fields or serialized enum order; stale caches are rebuilt.
- Serialize long text with the codec's long-string helpers; `writeUTF` has a 64 KiB limit.
- Keep this module JVM-only; leave resource extraction to `core/format/` and file ownership to `core/data/`.
