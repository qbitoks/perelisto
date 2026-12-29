# Manual device workflow

Companion to `scripts/AGENTS.md`.

```powershell
$taskAdb = Join-Path $env:LOCALAPPDATA 'Android/Sdk/platform-tools/adb.exe'
& $taskAdb devices
./scripts/build.ps1
& $taskAdb -s <serial> install -r app/build/outputs/apk/release/app-release.apk
& $taskAdb -s <serial> shell am start -W -n app.perelisto/.MainActivity
```

- Select a currently listed serial; use a dedicated API 34+ test emulator with Russian locale for repeatable UI checks.
- Use `install -r` for upgrade checks; keep the profile instead of uninstalling or clearing app data.
- Import EPUB and FB2 samples, open from Home/library, and reopen a large book after switching to the background during preparation.
- Check left/right thirds, centre controls, swipes and rapid turns across chapter boundaries; wait for layout before judging a stall.
- Check TOC, text search, bookmarks and internal-link jumps; verify history arrows with controls visible.
- Check scroll chapter seams and jumps, text selection/copy/highlights/notes, then reopen and verify position and annotations.
- Change font, size, spacing and page-turn mode; rotate, background, restart and confirm the same reading location.
- Check app appearance and book override/follow-app, header choices, footer page format, time and battery display.
- Check catalog browse/search, EPUB/FB2 acquisition, pause/resume after network loss and opening the completed book.
- Capture screenshots/logcat under `artifacts/` or `.tools/`; report emulator and physical-phone coverage separately.
