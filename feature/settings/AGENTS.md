# Settings

«Настройки», a pushed screen opened by the gear on «Главная» (route in `app/.../PerelistoNavHost.kt`).

## Entry points
- `feature/settings/src/main/kotlin/app/perelisto/feature/settings/SettingsScreen.kt` — `SettingsViewModel` (appearance & daily goal via
  `SettingsRepository`, backup via `BackupManager`, update check via `ModuleInstaller.checkApp`) and the grouped screen (`BackupAndGoalGroup.kt`).

## Invariants
- App-wide settings and app info go here; actions tied to one screen (library view, folder, catalogs) stay there.
- Sheets of other features open through host callbacks (`onReadingSettings`); no dependency on other `feature/*`.
- Use `GroupHeader`/`GroupedCard`/`GroupedRow` on `groupedBackground`.
- «Модули» (`ModulesGroup.kt`): viewers from `ModuleInstaller.viewers` (install/update) and the PDF switch; engines stay in «Голос».
- Add text to `values/strings.xml` and `values-ru/strings.xml`.
- «Лицензии» (`Licenses.kt`): a new shipped library or font needs an `OpenSourceList` entry and its text in
  `feature/settings/src/main/assets/licenses/`; `OpenSourceListTest` fails otherwise.

## Commands
- `./gradlew.bat :feature:settings:testDebugUnitTest --console=plain`
