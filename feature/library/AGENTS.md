# Home and library

## Entry points
- Read `.agents/design/home-library.md` before changing Home, shelves, library or collections visuals.
- `feature/library/src/main/kotlin/app/perelisto/feature/library/LibraryViewModel.kt` — derived shelves, sorting and mutations.
- `feature/library/src/main/kotlin/app/perelisto/feature/library/LibraryScreen.kt` — canonical screen/host-callback example.
- `feature/library/src/main/kotlin/app/perelisto/feature/library/HomeScreen.kt` — continue-reading, cover shelves and `ReadingGoalsCard` / `ReadingGoalSheet`.
- `feature/library/src/main/kotlin/app/perelisto/feature/library/BookInfoSheet.kt` — annotation, file details, metadata and cover editor.
- `feature/library/src/main/kotlin/app/perelisto/feature/library/LibraryFilters.kt` — status filter strip and series grouping (`Shelf.Series`).
- `feature/library/src/main/kotlin/app/perelisto/feature/library/Common.kt` — context-sensitive book menus and confirmation dialogs.
- `feature/library/src/main/kotlin/app/perelisto/feature/library/CollectionsSheet.kt` — built-in/user collection editing.
- `feature/library/src/main/kotlin/app/perelisto/feature/library/SearchScreen.kt` — local search and recent queries.
- The gear on «Главная» opens «Настройки» (`feature/settings`); app appearance and «Настройки чтения» live there, not in «•••».

## Invariants
- Keep picker and navigation actions in host callbacks; import and scan through the ViewModel repositories.
- Keep `Shelf.key`/`fromKey` compatible with navigation routes; want-to-read/finished shelves use flags, user shelves use collection IDs.
- Derive Home sections in the ViewModel: opened unfinished visible books continue; hidden/finished opened books go to previous.
- Preserve search across display title, original title and authors, including the existing Cyrillic normalization.
- Store selection by book ID and lazy-item keys; drag reordering switches to persisted manual sorting.
- Route shared book actions through `BookMenu` and `MenuContext`; preserve each shelf's removal semantics.
- Preserve delete confirmation; remove book appearance and chrome style overrides when deleting a book.
- Pair `bookTransition` source keys with `BookTransition.open` when adding an entry point to the reader.
- Add text to `feature/library/src/main/res/values/strings.xml` and `feature/library/src/main/res/values-ru/strings.xml`.
