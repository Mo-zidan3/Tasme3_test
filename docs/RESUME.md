# RESUME — Current Engineering State (`Mo-zidan3/Tasme3_test`)

Last updated: 2026-12-26 (Phase 1 Step 1 complete — CI run #155 `52025779407` triaged)

## Current Goal
Take `Mo-zidan3/Tasme3_test` (Iqraa / «اقرأ», `com.iqraa.tasmee`, free fully-offline Android Quran recitation & tasmee' app) to a state that is **usable on Mo's phone** and honestly verified across Phases 1–5.

## Current Git & CI State (VERIFIED 2026-12-26)
- `main`: `670f43a` (2026-11-24) — RED (`run #114` `45500058965`) because it only has the RED behavioral tests for issue #11; Reader is still empty on `main`.
- `fix/phase3-wiring` (PR #12, fixes issue #11): `8d73be7` (2026-11-27).
- Open PRs: **#12** only (`fix/phase3-wiring`). Bisect PRs #13–#19 are CLOSED and all `bisect/*` remote branches are already deleted.
- Open Issues: **#11** only.
- Latest CI run on `fix/phase3-wiring`: **run #155 (`52025779407`, `workflow_dispatch`, 2026-12-26)**:
  - `secrets-scan` (`160860303007`): **PASS**
  - `build` (`160860302957`): **PASS** (unit tests, JaCoCo coverage ≥85%, T11 replay, ReleaseSmoke compile gate, ktlint 1.8.0, detekt ≤200, Android Lint, merged-manifest offline check, classpath hygiene, ABI floor)
  - `release` (`160860302716`): **PASS** (notices canonical-SHA, R8 minify + mapping.txt, arm64-only ABI, `app-release-smoke.apk` artifact, bundletool AAB size)
  - `instrumented (27)` (`160860302954`): **FAIL** — 23/25 PASSED, **2 FAILED**
  - `instrumented (35)` (`160860303069`): **FAIL** — 23/25 PASSED, **2 FAILED**

## Phase 1 Step 1 Triage — Exact Failing Tests (API 27 & API 35, Run #155 `52025779407`)
Both emulators failed on the **exact same 2 tests** for the **exact same single PRODUCT BUG**:
1. `com.iqraa.app.ReaderFlowInstrumentedTest#readerScreen_tapSurah_navigates`
   - Exception: `ComposeTimeoutException: Condition still not satisfied after 30000 ms` at `ReaderFlowInstrumentedTest.kt:64`
   - Class: **PRODUCT BUG**
2. `com.iqraa.app.EndToEndJourneyInstrumentedTest#fullJourney_grantToRangeToReciteToSummaryToHistory`
   - Exception: `ComposeTimeoutException: Condition still not satisfied after 30000 ms` at `EndToEndJourneyInstrumentedTest.kt:60`
   - Class: **PRODUCT BUG**

**Root Cause (VERIFIED in `app/src/main/kotlin/com/iqraa/tasmee/ui/AppRoot.kt:98,204-210`):**
- `composable("range/{surah}")` at line 98 omits `arguments = listOf(navArgument("surah") { type = NavType.IntType })`.
- Navigation Compose therefore stores `"surah"` as a `String`.
- `RangePickerRoute` at line 204 reads `entry.arguments?.getInt("surah") ?: 1`. Android `Bundle.getInt()` returns `0` (not `null`) on type mismatch.
- No surah has `number == 0`, so `surah` is always `null` and `RangePickerRoute` spins forever on `CircularProgressIndicator` whenever any surah is tapped.

**Passing on BOTH API 27 & 35 (23/25, run `52025779407`):**
`readerScreen_shows114Surahs`, `onboarding_shownOnce`, `readerScreen_emptyListNeverRendersAsSuccess`, `readerScreen_emptySource_rendersError_notSuccess`, `readerScreen_errorState_isVisible_withRetry`, `recitation_fixtureThroughRealAssembly_wordsChangeState_andHistoryIsWritten`, `pipeline_endToEnd_fixture_realVadSegmenterRecognizerTracker`, `micCapture_smoke_stateRecording_andReadsPcm`, `releaseSmoke_minifiedBuild_decodes_fixture`, `MainActivityUiTest` (2), `NativeSmokeInstrumentedTest` (5), `ReciteUiTest` (5), `RoomDbTest` (2).

## What is DONE
- Orientation completed once (`docs/STATUS.md`, `docs/VERIFICATION.md` V-040+, `docs/DECISIONS.md` D-001..D-024, `docs/SPEC_DELTAS.md`, `docs/PHONE_TEST.md`, `docs/TESTING.md`, `upload/QURAN_APP_SPEC.md`, `.github/workflows/ci.yml`, `git log`).
- Phase 1 Step 1 completed: triggered `workflow_dispatch` #155 (`52025779407`), downloaded `instrumented-api27` and `instrumented-api35`, identified the exact 2 failing tests and verified the root cause.

## What is OPEN
- **Phase 1 (Steps 2–3):** Fix `range/{surah}` `NavType.IntType` in `AppRoot.kt` (+ handle non-Loading error state in `RangePickerRoute` if needed), run pinned ktlint locally, push to `fix/phase3-wiring`, run `workflow_dispatch` to verify all 5 jobs (including API 27 + 35 `instrumented` + `releaseSmoke` + `manual_ui_script.sh`) GREEN, then merge PR #12 to `main` and confirm `main` CI GREEN.
- **Phase 2:** End-to-end proof matrix (every step with test name + run id), implement **D-024** (Arabic default locale via `AppCompatDelegate.setApplicationLocales` + Settings ar/en toggle persisted in DataStore + tests + update ADR status), deliver fresh `app-release-smoke.apk` link from `main` + 10-line phone checklist.
- **Phase 3:** Screen-by-screen inventory (REAL vs PLACEHOLDER) and finish any remaining §10/§11 gaps in small PRs with content tests.
- **Phase 4:** Turnkey phone-recording accuracy evaluation protocol (`tools:eval` + `docs/PHONE_TEST.md`) for ≥60 held-out correct clips (clip-level FA ≤5% gate); honest report on current indicative studio-only evidence (6 clips).
- **Phase 5:** Release readiness checklist + Arabic/English privacy policy & store listing docs (no publishing).

## Next 3 Actions
1. Fix `composable("range/{surah}")` in `app/src/main/kotlin/com/iqraa/tasmee/ui/AppRoot.kt` by declaring `arguments = listOf(navArgument("surah") { type = NavType.IntType })` (matching `recite` and `summary`), verify with pinned ktlint 1.8.0 locally, and push to `fix/phase3-wiring` (with `docs/RESUME.md`).
2. Trigger `workflow_dispatch` on `fix/phase3-wiring`, verify ALL 5 CI jobs (including `instrumented (27)` and `instrumented (35)` — 25/25 debug tests + `ReleaseSmokeInstrumentedTest` + `manual_ui_script.sh`) are GREEN.
3. Merge PR #12 into `main`, verify the post-merge `main` CI run is 5/5 GREEN, update `docs/STATUS.md` / `docs/VERIFICATION.md` / `docs/RESUME.md`, and proceed to Phase 2 (D-024 Arabic default locale + Settings toggle + fresh APK for Mo).

## Decisions / Actions Awaiting Mo
- **Security:** Confirm the old PAT used before `.env` was untracked (V-041) has been revoked; decide whether to purge git history for the old `.env` commit (`299b869`).
- **Arabic strings review:** All T8/T9/V-048 Arabic UI strings remain UNREVIEWED until Mo signs off.
- **Hardware testing (H1–H4):** `docs/PHONE_TEST.md` + `scripts/phone_perf.sh` on Mo's phone (Phase 3 hardware gate).
- **Accuracy gate (§13):** Recording ≥60 held-out correct clips on phone mics (≥3 speakers) — WRONG remains rendered as CLOSE until met.
- **Release decisions (Phase 5):** Final release keystore (CI secrets), Play/F-Droid/APK-only distribution, toolchain freeze vs Plan B, `strictOverlapIndependence` default confirmation.
