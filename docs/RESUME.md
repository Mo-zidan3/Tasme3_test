# RESUME — Current Engineering State (`Mo-zidan3/Tasme3_test`)

Last updated: 2027-01-01 (post-merge verification — PR #12 MERGED; main CI run #160 `52057293213` ALL FIVE JOBS GREEN)

## Current Goal
Take `Mo-zidan3/Tasme3_test` (Iqraa / «اقرأ», `com.iqraa.tasmee`, free fully-offline Android Quran recitation & tasmee' app) to a state that is **usable on Mo's phone** and honestly verified across Phases 1–5.

## Current Git & CI State (VERIFIED 2027-01-01 via GitHub API + job logs)
- `main`: `fe15896` — merge of PR #12 (V-048), merged 2026-12-27T04:32:52Z by Mo-zidan3. Issue #11 CLOSED by the merge (2026-12-27T04:32:53Z).
- Open PRs: none before this docs PR. Open issues: none. Bisect PRs #13–#19 remain CLOSED; `bisect/*` branches deleted.
- Latest CI run on `main`: **run #160 (`52057293213`, `push`, 2026-12-27 04:32:54–04:41:48 UTC) — ALL FIVE JOBS GREEN**:
  - `secrets-scan` (`160961943836`): **PASS**
  - `build` (`160961944123`): **PASS** (unit tests + JaCoCo coverage gate, T11 replay, ReleaseSmoke compile gate, ktlint 1.8.0, detekt, Android Lint, merged-manifest offline check, classpath hygiene, ABI floor)
  - `release` (`160961944047`): **PASS** (notices canonical-SHA, R8 minify + mapping.txt, arm64-only ABI, phone-kit artifact, bundletool AAB download size **56.5 MB ≤ 80 MB** budget MET)
  - `instrumented (27)` (`160961944009`): **PASS** — `connectedDebugAndroidTest` + `connectedReleaseSmokeAndroidTest` BUILD SUCCESSFUL; `IqraaReleaseSmoke: decoded 5 words (R8 build)` in the job log; `manual_ui_script.sh` M1 install Success, M2/M4/M5 PASS
  - `instrumented (35)` (`160961944198`): **PASS** — same proofs (`decoded 5 words (R8 build)`; M2/M4/M5 PASS)
- The two run-#155 failures are FIXED on `main`: `e98d7fc` (declare `NavType.IntType` on `range/{surah}` + real NavHost args test) and `b7d7681` (blocking AudioCapture loop moved to `Dispatchers.IO` — main-thread ANR fix). PR-head run `52056381131` was 5/5 GREEN immediately before the merge.
- Honest scope: job-level GREEN is VERIFIED (API conclusions + job logs). The exact **25/25 per-floor test count is INFERRED** from the green suites (test matrix unchanged since run #155's 25 tests); per-test XML is in the `instrumented-api27`/`instrumented-api35` artifacts of run `52057293213`.
- Perf smoke (job logs, **INDICATIVE — emulator x86_64, NOT a phone; Q7 OPEN**): API 27 load=297 ms decode=206 ms RTF=0.026 coldStartToFirstDecode=503 ms; API 35 load=379 ms decode=200 ms RTF=0.025 coldStartToFirstDecode=579 ms.

## Phone-test artifact (for Mo — TESTING ONLY, debug-signed, NOT for Play)
- `app-release-smoke.apk` artifact **id 17955555359** on run `52057293213` (zip 58,378,272 bytes ≈ 58.4 MB: app APK + androidTest APK + PHONE-KIT-README.txt; R8 ON; arm64-v8a; sha256 `dd95e6da94344f8c9f2002f95c5bbd7f999395cb2be6bb049bf361ac965b0bc1`).
- Download (GitHub login required): https://github.com/Mo-zidan3/Tasme3_test/actions/runs/52057293213/artifacts/17955555359
- **EXPIRES 2027-01-03T04:40:13Z** (7-day retention) — download before then, or re-run CI to regenerate.
- Install without Android Studio: unzip, copy `app-release-smoke.apk` to the phone, tap it in Files, allow install-from-this-source (or `adb install -r`). Then run `docs/PHONE_TEST.md` (H1–H4) + `scripts/phone_perf.sh` (Q7).

## What is DONE
- Orientation completed once (`docs/STATUS.md`, `docs/VERIFICATION.md` V-040+, `docs/DECISIONS.md` D-001..D-024, `docs/SPEC_DELTAS.md`, `docs/PHONE_TEST.md`, `docs/TESTING.md`, `upload/QURAN_APP_SPEC.md`, `.github/workflows/ci.yml`, `git log`).
- Phase 1 Step 1 (2026-12-26): run #155 (`52025779407`) triaged — the exact 2 failing tests (`readerScreen_tapSurah_navigates`, `fullJourney_grantToRangeToReciteToSummaryToHistory`) and the single root cause (missing `NavType.IntType` on `range/{surah}` → `Bundle.getInt()` returns 0 → surah null → infinite spinner).
- Phase 1 Steps 2–3 (2026-12-27): NavType fix (`e98d7fc`) + AudioCapture ANR fix (`b7d7681`); PR-head run `52056381131` 5/5 GREEN; **PR #12 MERGED**; post-merge `main` run `52057293213` 5/5 GREEN (V-049). Issue #11 closed.

## What is OPEN
- **Mo's phone testing FIRST (Mo's instruction, 2027-01-01):** H1–H4 + Q7 on real hardware with the artifact above. **D-024 and ALL new feature work are ON HOLD until Mo finishes testing.**
- **Phase 2:** D-024 (Arabic default locale via `AppCompatDelegate.setApplicationLocales` + Settings ar/en toggle persisted in DataStore + tests + ADR status) — NOT STARTED, on hold. End-to-end proof matrix (every step with test name + run id). 10-line phone checklist.
- **Phase 3:** screen-by-screen inventory (REAL vs PLACEHOLDER) + remaining §10/§11 gaps in small PRs with content tests. The hardware gate (H1–H4 recorded) keeps Phase 3 NOT DONE.
- **Phase 4:** turnkey phone-recording accuracy protocol (`tools:eval` + `docs/PHONE_TEST.md`) for ≥60 held-out correct clips (≥3 speakers, phone mic, clip-level FA ≤5%); current studio-only evidence (6 clips) remains INDICATIVE.
- **Phase 5:** release readiness checklist + Arabic/English privacy policy & store listing docs (no publishing).

## Next 3 Actions
1. **Mo:** download the APK before 2027-01-03, run `docs/PHONE_TEST.md` H1–H4 + `scripts/phone_perf.sh`, record/paste the results (Q7 closes only when `eval/reports/phone-<device>.md` exists).
2. Merge this docs-only PR (RESUME/STATUS/VERIFICATION match the post-merge reality; no code change).
3. Only after Mo's phone results and explicit go-ahead: resume Phase 2 with D-024.

## Decisions / Actions Awaiting Mo
- **Security:** Confirm the old PAT used before `.env` was untracked (V-041) has been revoked; decide whether to purge git history for the old `.env` commit (`299b869`).
- **Arabic strings review:** All T8/T9/V-048 Arabic UI strings remain UNREVIEWED until Mo signs off.
- **Hardware testing (H1–H4):** `docs/PHONE_TEST.md` + `scripts/phone_perf.sh` on Mo's phone (Phase 3 hardware gate).
- **Accuracy gate (§13):** Recording ≥60 held-out correct clips on phone mics (≥3 speakers) — WRONG remains rendered as CLOSE until met.
- **Release decisions (Phase 5):** Final release keystore (CI secrets), Play/F-Droid/APK-only distribution, toolchain freeze vs Plan B, `strictOverlapIndependence` default confirmation.
