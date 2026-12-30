---
trigger: model_decision
description: Changing .github/workflows/android.yml, release scripts, version, signing, or cutting a release.
globs: ".github/workflows/android.yml, scripts/*release*, scripts/ci-emulator.ps1, app/build.gradle.kts"
---
# Rule: CI, signing and releases

Push tags and publish releases only on explicit user request.

## Workflow `.github/workflows/android.yml`
- Push/PR to main: JDK 17, SDK platform 37 + build-tools 36.0.0, `:core:opds:test :core:format:test :core:layout:testDebugUnitTest
  :core:data:testDebugUnitTest :core:designsystem:testDebugUnitTest :feature:reader:testDebugUnitTest
  :feature:catalog:testDebugUnitTest :feature:settings:testDebugUnitTest :app:assembleRelease :app:lintDebug`, metadata tests.
  APK signed with a throwaway CI key, labelled `ci-release`; reports kept 14 days. No ADB regressions.
- Manual run: same with the permanent preview key; by default `scripts/ci-emulator.ps1` on API 35
  (install, launch, rotation, restart, no crash). No Release.
- Tag `vX.Y.Z`: version and signature checks, build, emulator launch check, release published
  automatically (draft while files upload, then published as a regular, latest release).
- `scripts/doctor.ps1` and `:core:speech:testDebugUnitTest` are not run by CI; run them locally.
- Actions are pinned by commit SHA; bumping them is CI maintenance, not an app dependency update.

## Signing
- Secret `ANDROID_DEBUG_KEYSTORE_BASE64` (test keystore). Never put keystores or tokens in git or workflows.
- Preview cert SHA-256 `4331fb97926d57ba1894e3e310d923e1f6092c8602398429b0c292f9251fe854`; packaging
  fails on mismatch. Emulator and publish jobs never get the key.
- This is a debug signature, not a Play production key. Switching keys needs a data-migration decision.

## Cutting a release
1. Bump `versionName` and `versionCode` in `app/build.gradle.kts`. Base version must equal the tag
   (a suffix like `-reader-design` is allowed).
2. Commit, push main, wait for green CI.
3. `git tag -a vX.Y.Z -m "Perelisto X.Y.Z"` on the verified commit; `git push origin vX.Y.Z`.
4. Wait for build, emulator check and publication. No manual step; the phone check happens after.
- Release job failed after creating the draft: `gh run rerun <id> --failed` fills in the missing files
  and publishes. A release that reached publication is final.
- Never move tags; published releases are never overwritten. Re-running the release job only fills in
  missing files of a matching draft (same SHA-256); mismatches fail.

## Assets
- `Perelisto-vX.Y.Z-android14plus-universal-preview-release.apk`, README-release-ru.md (generated),
  `SHA256SUMS.txt`, `release-metadata.json` (version, minSdk, APK name, certificate).

## Local
- `./scripts/test-release-metadata.ps1`
- `./scripts/package-release.ps1 -SigningKind preview -ExpectedCertificateSha256 <sha256>`
