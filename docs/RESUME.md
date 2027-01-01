# RESUME — Current Engineering State (`Mo-zidan3/Tasme3_test`)

Last updated: 2027-01-01 (tasmee' early-reveal investigation PR on `fix/tasmee-reveal`; reveal rule PENDING Mo; round-2 mockup fixes in progress)

## Current Goal
Take `Mo-zidan3/Tasme3_test` (Iqraa / «اقرأ», `com.iqraa.tasmee`, free fully-offline Android Quran recitation & tasmee' app) from a working prototype to a **professional app**: first the correctness bugs Mo saw on his phone, then a full redesign (mockups approved before any UI code).

## Current Git & CI State (2027-01-01)
- `main`: `74e29f1` (PR #22 merged by Mo — the shared §13.4 AccuracyGate; its CI was 5/5 green incl. instrumented).
- Open PR: **tasmee' early-reveal** (`fix/tasmee-reveal`, D-027/V-052): two RED repro tests held on the LOCAL branch `repro/tasmee-reveal` (absence→CLOSE reveals; one unrelated-word vote→CLOSE reveals) + a text-only diagnostics log (per-window recognizer output + every state change, share sheet export, no audio/INTERNET) to capture the unexplained early-GREEN words. **The reveal rule is UNCHANGED — proposed in D-027, awaiting Mo's written approval** (R1: reveal only CORRECT/HINTED, threshold-free; R2 lenient alternative). The `run-instrumented` label must be on the PR for the full CI matrix.
- Orientation rule: read this file, `docs/STATUS.md`, `docs/DECISIONS.md`, `docs/SPEC_DELTAS.md`, `upload/QURAN_APP_SPEC.md` ONCE; resume from here only.

## What is DONE
- **PR 1 = PR #21 (V-050, D-025) — MERGED**: five phone-test fixes (RTL Quran text; summary rows show the word; EXTRA de-dup by time overlap; empty sessions never saved + legacy rows purged; developer note removed).
- **PR #22 (V-051, D-026) — MERGED**: one shared `core:align AccuracyGate` renders WRONG as CLOSE on the recite screen AND the summary (words, labels, explanations, counts); stored §15 data untouched; `AccuracyGateTest` (5) + `SummaryAccuracyGateTest` (3) pin both gate paths.
- **Tasmee' early-reveal investigation (V-052, D-027) — PR open**: both mechanisms reproduced RED on `repro/tasmee-reveal` (local only); diagnostics log implemented (`SessionDiagnosticsLog` + `ReciteSession.observationSink` + Settings share row, text-only, size-capped, FileProvider share sheet); local gates green (full test command + lint + detekt BUILD SUCCESSFUL; ktlint 0 outside baseline after fixing ReciteSessionTest's shifted pre-existing debt with `ktlint --format`).
- **Design round 1 approved** (direction, colors, fonts: Amiri Quran + IBM Plex Sans Arabic).
- **Round-2 mockups delivered**; Mo's round-3 fixes (2027-01-01, pending): tasmee' placeholder overlap across lines + the last word visible though not recited; current-word highlight overlapping the line above; summary labels/descriptions glued + cramped clipped review cards + ring caption collision; settings typo «متتحفظ»→«متحفظ» + font preview touching edges; diagnostics privacy text must match content (it includes recognizer output) + solid-black file icon. **VISUAL inspection (not only geometric probes) before resending.**

## What is OPEN
- **The reveal rule (§10.3 tasmee') — awaiting Mo's written approval** (D-027 proposal; no threshold change).
- **The tasmee' early-reveal PR** — CI + Mo's merge; then Mo re-tests on his phone WITH the diagnostics log and shares the log (early-GREEN words at the end of Al-Fatiha are unexplained — read the log, do not guess).
- **Round-2→3 mockup fixes** (Mo's list above) — no design code until approved.
- Design implementation order (one PR each, after approval): 1 design system + D-024 Arabic default with ar/en switch → 2 recitation screen (incl. the tasmee' hidden-current-word test Mo required) → 3 home + range setup → 4 summary + history → 5 settings + about + onboarding → 6 diagnostics export (size-capped local log, zip via system share sheet, optional session audio OFF by default, no new permissions — the slim text-only log from PR `fix/tasmee-reveal` is the bridge).
- §13 accuracy gate (≥60 held-out phone clips) — NOT met; accuracy is not proven; WRONG renders CLOSE everywhere via the shared `AccuracyGate`.
- Arabic strings review; `.env` history decision; release keystore/distribution decisions (unchanged).

## Next 3 Actions
1. Watch the `fix/tasmee-reveal` PR's CI; when green, give Mo the run/APK link — he merges and re-tests with the log.
2. Mo picks the reveal rule (R1/R2) → open the rule PR (repro tests + the approved rule).
3. Apply Mo's round-3 mockup fixes with VISUAL verification and resend the affected screens.

## Decisions / Actions Awaiting Mo
- **The tasmee' reveal rule (D-027)** — R1 strict (recommended) vs R2 lenient.
- **Round-2→3 mockup approval** (direction/colors/fonts already approved).
- **Security:** confirm the old PAT was revoked; decide on purging the `.env` commit (`299b869`).
- **Accuracy gate (§13):** ≥60 held-out correct phone clips (≥3 speakers) before `AccuracyGate.MET` flips to true.
- **Release decisions:** keystore, distribution, toolchain freeze, `strictOverlapIndependence` default.
