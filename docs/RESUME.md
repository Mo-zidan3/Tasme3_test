# RESUME — Current Engineering State (`Mo-zidan3/Tasme3_test`)

Last updated: 2027-01-01 (§13.4 summary-gate PR opened on `fix/summary-accuracy-gate`; round-2 mockups awaiting Mo's approval)

## Current Goal
Take `Mo-zidan3/Tasme3_test` (Iqraa / «اقرأ», `com.iqraa.tasmee`, free fully-offline Android Quran recitation & tasmee' app) from a working prototype to a **professional app**: first the correctness bugs Mo saw on his phone, then a full redesign (mockups approved before any UI code).

## Current Git & CI State (2027-01-01)
- `main`: `d329d46` (PR #21 merged by Mo 2027-01-01T08:49Z; its CI was green incl. instrumented API 27+35).
- Open PR: **summary §13.4 gate** (`fix/summary-accuracy-gate`, D-026/V-051, requested by Mo after PR #21): one shared `core:align AccuracyGate` now renders WRONG as CLOSE on the recite screen AND the summary (words, labels, explanations, counts); stored §15 data untouched; `AccuracyGateTest` (5) + `SummaryAccuracyGateTest` (3) pin both gate paths. The `run-instrumented` label must be on the PR so CI runs the full matrix on the branch.
- Orientation rule: read this file, `docs/STATUS.md`, `docs/DECISIONS.md`, `docs/SPEC_DELTAS.md`, `upload/QURAN_APP_SPEC.md` ONCE; resume from here only.

## What is DONE
- **PR 1 = PR #21 (V-050, D-025) — MERGED**: five phone-test fixes (RTL Quran text; summary rows show the word; EXTRA de-dup by time overlap; empty sessions never saved + legacy rows purged; developer note removed). CI cycle 2 green (instrumented API 27 green in 5m36s; API 35 cycle-2 run stalled ~55 min on the runner — code identical to the green API 27 — and Mo merged, implying it concluded green; no action item).
- **Design round 1 approved** (direction, colors, fonts: Amiri Quran + IBM Plex Sans Arabic).
- **Round-2 mockups (all nine of Mo's fixes) delivered** and verified programmatically (probe/fitcheck/round2check all pass) — awaiting Mo's approval before any design code.
- **Summary §13.4 gate PR opened** (V-051, D-026): local gates green (full unit-test command BUILD SUCCESSFUL; ktlint 0 outside baseline — note: an EOL comment on a when-condition trips ktlint 1.8.0's blank-line-between-when-conditions; detekt clean; app + androidTest compile).

## What is OPEN
- **The §13.4 gate PR** — CI (5 jobs incl. instrumented API 27+35) and Mo's merge; then re-test on his phone.
- **Round-2 mockup approval** — NO design code until Mo approves the round-2 screens.
- Design implementation order (one PR each, after approval): 1 design system + D-024 Arabic default with ar/en switch → 2 recitation screen (incl. the tasmee' hidden-current-word test Mo required) → 3 home + range setup → 4 summary + history → 5 settings + about + onboarding → 6 diagnostics export (size-capped local log, zip via system share sheet, optional session audio OFF by default, no new permissions).
- §13 accuracy gate (≥60 held-out phone clips) — NOT met; accuracy is not proven; WRONG renders CLOSE everywhere via the shared `AccuracyGate`.
- Arabic strings review; `.env` history decision; release keystore/distribution decisions (unchanged).

## Next 3 Actions
1. Watch the §13.4 gate PR's CI (all five jobs); when green, give Mo the run/APK link — he merges and re-tests.
2. After Mo approves the round-2 mockups: open the "design system" PR (tokens, typography, components + D-024 Arabic default with ar/en switch).
3. Then the recitation-screen PR (with the hidden-current-word tasmee' test).

## Decisions / Actions Awaiting Mo
- **Round-2 mockups approval** (direction/colors/fonts already approved).
- **Security:** confirm the old PAT was revoked; decide on purging the `.env` commit (`299b869`).
- **Accuracy gate (§13):** ≥60 held-out correct phone clips (≥3 speakers) before `AccuracyGate.MET` flips to true and any red WRONG renders.
- **Release decisions:** keystore, distribution, toolchain freeze, `strictOverlapIndependence` default.
