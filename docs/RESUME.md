# RESUME — Current Engineering State (`Mo-zidan3/Tasme3_test`)

Last updated: 2027-01-01 (R1 reveal rule APPLIED on `fix/reveal-r1` — PR open; round-3 mockups APPROVED; design PRs next)

## Current Goal
Take `Mo-zidan3/Tasme3_test` (Iqraa / «اقرأ», `com.iqraa.tasmee`, free fully-offline Android Quran recitation & tasmee' app) from a working prototype to a **professional app**: first the correctness bugs Mo saw on his phone, then a full redesign (mockups approved before any UI code).

## Current Git & CI State (2027-01-01)
- `main`: `9a898ee` (PR #23 merged by Mo — D-027/V-052: text-only diagnostics log + observation sink; CI 5/5 green incl. instrumented).
- Open PR: **R1 reveal rule** (`fix/reveal-r1`, D-028/V-053): tasmee' reveals ONLY on CORRECT/HINTED (one shared `WordState.revealedInTasmee()` in core:align — UI and tests use the same function); the hint targets the FIRST still-hidden word (PENDING/CLOSE/WRONG/MISSED — `stillHiddenInTasmee`, tracker + diagnostics index); the summary flags WRONG+MISSED+CLOSE (`deriveFlaggedWords`, RAW states in §15, rendered through the shared gate). The two repro tests from `repro/tasmee-reveal` are IN this PR, GREEN against the real predicate; new tests for (a) and (b). `explain_close` copy now "we could not confirm it matches" (Mo's rule). The `run-instrumented` label must be on the PR for the full CI matrix.
- Orientation rule: read this file, `docs/STATUS.md`, `docs/DECISIONS.md`, `docs/SPEC_DELTAS.md`, `upload/QURAN_APP_SPEC.md` ONCE; resume from here only.

## What is DONE
- **PR #21 (V-050, D-025) — MERGED**: five phone-test fixes (RTL Quran text; summary rows show the word; EXTRA de-dup by time overlap; empty sessions never saved + legacy rows purged; developer note removed).
- **PR #22 (V-051, D-026) — MERGED**: one shared `core:align AccuracyGate` renders WRONG as CLOSE on the recite screen AND the summary (words, labels, explanations, counts); stored §15 data untouched.
- **PR #23 (V-052, D-027) — MERGED**: both early-reveal mechanisms reproduced RED (held on local `repro/tasmee-reveal` until the rule was approved — now merged into `fix/reveal-r1` as green tests); text-only diagnostics log (`SessionDiagnosticsLog` + `ReciteSession.observationSink` + Settings share row) shipped for the unexplained early-GREEN words.
- **R1 reveal rule implemented on `fix/reveal-r1` (D-028/V-053) — PR open**: local gates green (full CI test command + assembleDebug + releaseSmoke androidTest compile + detekt BUILD SUCCESSFUL; ktlint 0 outside baseline).
- **Design round 1 approved** (direction, colors, fonts: Amiri Quran + IBM Plex Sans Arabic).
- **Round-3 mockup fixes delivered and APPROVED by Mo** (2027-01-01): placeholder cross-line overlap, current-word highlight, summary labels, ring caption, settings split, diagnostics privacy text + file icon, home/history overflows, snackbar position. Mo's implementation notes for the design PRs: Android plurals for ayah counts (٣–١٠ آيات، ١١+ آية); CLOSE wording = "we could not confirm it matches" (never "nearly correct"); comfortable spacing between ayah blocks in the summary review card.

## What is OPEN
- **The R1 PR (`fix/reveal-r1`, PR #24)** — **CI 5/5 GREEN on the final head `3cdf01d`** (run 53141020081, event pull_request, label present: secrets-scan, build, release, instrumented 27, instrumented 35 all success). APK for Mo's phone re-test: artifact `app-release-smoke.apk` id 18401583486 on that run. Awaiting Mo's merge.
- **Early-GREEN (CORRECT) words at the end of Al-Fatiha — UNEXPLAINED**: Mo sends a diagnostics log (the PR #23 share button); analyze it BEFORE changing anything related. No guessing.
- **Design implementation PRs (after the R1 PR merges), one PR each in this order:** 1 design system + D-024 Arabic default with ar/en switch → 2 recitation screen (incl. the tasmee' hidden-current-word test Mo required) → 3 home + range setup → 4 summary + history → 5 settings + about + onboarding → 6 diagnostics export (size-capped local log, zip via system share sheet, optional session audio OFF by default, no new permissions). Keep the diagnostics share button working throughout.
- §13 accuracy gate (≥60 held-out phone clips) — NOT met; accuracy is not proven; WRONG renders CLOSE everywhere via the shared `AccuracyGate`.
- Arabic strings review; `.env` history decision; release keystore/distribution decisions (unchanged).

## Next 3 Actions
1. Mo merges PR #24 (CI 5/5 green, run 53141020081) and re-tests tasmee' on his phone with the `app-release-smoke.apk` artifact — hidden words must stay hidden now; CLOSE words listed in the summary.
2. Analyze the diagnostics log Mo sends (early-GREEN words) — BEFORE touching anything related.
3. Start design PR #1: design system + D-024 Arabic default with ar/en switch (mockups approved; apply Mo's three implementation notes).

## Decisions / Actions Awaiting Mo
- **Diagnostics log from his phone re-test** (early-GREEN words at the end of Al-Fatiha).
- **Security:** confirm the old PAT was revoked; decide on purging the `.env` commit (`299b869`).
- **Accuracy gate (§13):** ≥60 held-out correct phone clips (≥3 speakers) before `AccuracyGate.MET` flips to true.
- **Release decisions:** keystore, distribution, toolchain freeze, `strictOverlapIndependence` default.
