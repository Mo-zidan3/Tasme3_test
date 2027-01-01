# RESUME — Current Engineering State (`Mo-zidan3/Tasme3_test`)

Last updated: 2027-01-01 (PR #24 merged, weak-window fix in #25, first design slice in #26)

## Current Goal
Take `Mo-zidan3/Tasme3_test` (Iqraa / «اقرأ», `com.iqraa.tasmee`, free fully-offline Android Quran recitation & tasmee' app) from a working prototype to a **professional app**: first the correctness bugs Mo saw on his phone, then a full redesign (mockups approved before any UI code).

## Current Git & CI State (2027-01-01)
- Base at handoff: `ae628db` (R1 merged via #24). #25 and #26 target main independently.
- #25 (`fix/weak-window-progress`) implements D-029 A. The old 21-window log was not available. Tests use its reported w12 timing with synthetic surrounding observations and include two weak matches.
- #26 (`design/arabic-first-theme`) starts D-024 and the design system. The approved mockup files are outside the repo, so compare the proposed color values to those files before visual sign-off.
- Orientation rule: read this file, `docs/STATUS.md`, `docs/DECISIONS.md`, `docs/SPEC_DELTAS.md`, `upload/QURAN_APP_SPEC.md` ONCE; resume from here only.

## What is DONE
- **PR #21 (V-050, D-025) — MERGED**: five phone-test fixes (RTL Quran text; summary rows show the word; EXTRA de-dup by time overlap; empty sessions never saved + legacy rows purged; developer note removed).
- **PR #22 (V-051, D-026) — MERGED**: one shared `core:align AccuracyGate` renders WRONG as CLOSE on the recite screen AND the summary (words, labels, explanations, counts); stored §15 data untouched.
- **PR #23 (V-052, D-027) — MERGED**: both early-reveal mechanisms reproduced RED (held on local `repro/tasmee-reveal` until the rule was approved — now merged into `fix/reveal-r1` as green tests); text-only diagnostics log (`SessionDiagnosticsLog` + `ReciteSession.observationSink` + Settings share row) shipped for the unexplained early-GREEN words.
- **R1 reveal rule implemented on `fix/reveal-r1` (D-028/V-053) — merged as #24**: local gates green (full CI test command + assembleDebug + releaseSmoke androidTest compile + detekt BUILD SUCCESSFUL; ktlint 0 outside baseline).
- **Design round 1 approved** (direction, colors, fonts: Amiri Quran + IBM Plex Sans Arabic).
- **Round-3 mockup fixes delivered and APPROVED by Mo** (2027-01-01): placeholder cross-line overlap, current-word highlight, summary labels, ring caption, settings split, diagnostics privacy text + file icon, home/history overflows, snackbar position. Mo's implementation notes for the design PRs: Android plurals for ayah counts (٣–١٠ آيات، ١١+ آية); CLOSE wording = "we could not confirm it matches" (never "nearly correct"); comfortable spacing between ayah blocks in the summary review card.

## What is OPEN
- **Mid-ayah completions (B on hold)**: the new 10-window recording demonstrates extra high-similarity recognizer output even after a strong predecessor. A cannot suppress it. A predecessor-only rule and filtering only the last word both miss multiword suffixes. Keep failing replay tests local and do not commit phone logs or audio.
- **Design implementation PRs (after the R1 PR merges), one PR each in this order:** 1 design system + D-024 Arabic default with ar/en switch → 2 recitation screen (incl. the tasmee' hidden-current-word test Mo required) → 3 home + range setup → 4 summary + history → 5 settings + about + onboarding → 6 diagnostics export (size-capped local log, zip via system share sheet, optional session audio OFF by default, no new permissions). Keep the diagnostics share button working throughout.
- §13 accuracy gate (≥60 held-out phone clips) — NOT met; accuracy is not proven; WRONG renders CLOSE everywhere via the shared `AccuracyGate`.
- Arabic strings review; `.env` history decision; release keystore/distribution decisions (unchanged).

## Next 3 Actions
1. Check the latest CI and phone kit in #25. Test weak fragments and genuine jumps separately from mid-ayah pauses.
2. Review #26 on an English-language device. Fresh install should be Arabic. Change to English and relaunch, then switch back and verify diagnostics sharing in both languages.
3. Compare to the approved mockups before the next design slice. Keep the hidden-current-word test in the recitation PR.

## Decisions / Actions Awaiting Mo
- **B** remains on hold. Compare acoustic evidence for actual vs predicted tails before deciding on any new rule.
- **Security:** confirm the old PAT was revoked; decide on purging the `.env` commit (`299b869`).
- **Accuracy gate (§13):** ≥60 held-out correct phone clips (≥3 speakers) before `AccuracyGate.MET` flips to true.
- **Release decisions:** keystore, distribution, toolchain freeze, `strictOverlapIndependence` default.
