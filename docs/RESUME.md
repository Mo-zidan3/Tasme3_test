# RESUME — Current Engineering State (`Mo-zidan3/Tasme3_test`)

Last updated: 2027-01-01 (PR 1 correctness fixes opened on `fix/pr1-correctness`; design mockups delivered for Mo's approval)

## Current Goal
Take `Mo-zidan3/Tasme3_test` (Iqraa / «اقرأ», `com.iqraa.tasmee`, free fully-offline Android Quran recitation & tasmee' app) from a working prototype to a **professional app**: first the correctness bugs Mo saw on his phone, then a full redesign (mockups approved before any UI code).

## Current Git & CI State (2027-01-01)
- `main`: `94684cc` (PR #12 + PR #20 merged; post-#12 run #160 `52057293213` was 5/5 GREEN — V-049).
- PR 1 = **PR #21** (`fix/pr1-correctness`, open 2027-01-01): five fixes from Mo's phone test + tests + D-025 + V-050. The `run-instrumented` label is on the PR, so the CI synchronize run executes the full matrix (all five jobs, incl. instrumented API 27/35) on the branch — check its check runs; the sandbox cannot run emulators.
- Orientation rule: read this file, `docs/STATUS.md`, `docs/DECISIONS.md`, `docs/SPEC_DELTAS.md`, `upload/QURAN_APP_SPEC.md` ONCE; resume from here only.

## What is DONE
- V-049: post-merge verification + phone-kit APK (expires 2027-01-03).
- Mo's phone test (English locale, Al-Fatiha, tasmee'): the core works — 25 words correct; basmala not recited, so "3 not recited + 1 hinted" was expected.
- **PR 1 (V-050, D-025):** (1) Quran text forced RTL regardless of UI locale + position-asserting instrumented test; (2) summary rows show the word, surah/ayah and a localized state with explanation; (3) EXTRA count fixed — de-duplication by audio-interval overlap instead of an exact timestamp key (cause of "Extra words: 27"); (4) empty sessions are never saved (no "0 of 0" rows; legacy rows purged on DB open) — follow-along mode itself is not broken (CI journey test runs in follow mode); (5) developer note removed from Settings. Local: 127 unit tests green, coverage 93.6 % / 90.7 %, detekt + ktlint + lint clean. CI cycle 1 (run 53100610151): scan/build/release GREEN, instrumented RED — the E2E journey test still asserted the pre-D-025 «0 of N» flow; updated it to the approved semantics (empty-session dialog, empty history); cycle 2 pushed.
- **Design mockups (proposal, Arabic, light/dark/sepia):** 13 screens + overview delivered to Mo (home, home states, range setup, recitation follow/tasmee', mic states + end dialog, summary, history + empty/delete-all, settings, diagnostics, onboarding + permission denied). Fonts: Amiri Quran 1.003 (project pin) + IBM Plex Sans Arabic (OFL, proposed UI font).
- Mo approved the design direction, colors and fonts (2027-01-01) and gave round-2 mockup fixes: hidden current word in tasmee' (highlight the placeholder, add a test when implementing), current-word highlight must never cover ayah markers or neighbours, tasmee' placeholders must match the real words' width/position, show the CLOSE state on recitation + summary clearly distinct from the gold current highlight, summary counting must match the real logic (24 correct + 1 close + 2 missed + 1 hinted of 28 ⇒ «صحيحة ٢٤ من ٢٧»), tappable typed ayah numbers in range setup, "follow system" theme option, compact mic card, and a fully-rendered diagnostics screenshot.

## What is OPEN
- **Round-2 mockups** (Mo's nine fixes above) — direction/colors/fonts are approved; NO design code until the round-2 screens are approved.
- PR 1 CI (instrumented API 27 + 35) and Mo's merge; re-test on his phone.
- Design implementation order (one PR each, after approval): 1 design system + D-024 Arabic default with ar/en switch → 2 recitation screen → 3 home + range setup → 4 summary + history → 5 settings + about + onboarding → 6 diagnostics export (size-capped local log, zip via system share sheet, optional session audio OFF by default, no new permissions).
- §13 accuracy gate (≥60 held-out phone clips) — NOT met; accuracy is not proven; WRONG stays rendered as CLOSE.
- Arabic strings review; `.env` history decision; release keystore/distribution decisions (unchanged).

## Next 3 Actions
1. Watch PR #21's CI (all five jobs, incl. instrumented API 27/35); when green, give Mo the run/APK link — he merges and re-tests on his phone.
2. Apply Mo's round-2 mockup fixes and resend the affected screens.
3. After CI is green and Mo confirms the fixes on his phone: open the "design system" PR (tokens, typography, components + D-024 Arabic default with ar/en switch).

## Decisions / Actions Awaiting Mo
- ~~D-025 ratification~~ — **APPROVED by Mo 2027-01-01** (no threshold changes; genuine repetitions still counted, asserted by a test).
- **Design direction + UI font (IBM Plex Sans Arabic, OFL) — or an alternative.**
- **Security:** confirm the old PAT was revoked; decide on purging the `.env` commit (`299b869`).
- **Accuracy gate (§13):** ≥60 held-out correct phone clips (≥3 speakers) before any red WRONG flag.
- **Release decisions:** keystore, distribution, toolchain freeze, `strictOverlapIndependence` default.
