# DECISIONS — ADR log

All version pins verified against primary sources on **2026-11-21**; evidence in `docs/VERIFICATION.md`.

## D-001 Toolchain pins (Phase 0)

| Component | Version | Rationale (source-verified) |
|---|---|---|
| Gradle | 9.9.2 | latest stable; AGP 9.5 requires ≥ 9.6.0 (AGP 9.5 release notes) |
| AGP | 9.5.2 | latest stable AGP (dl.google.com maven-metadata `<release>` chain, alpha excluded); max API 37 |
| Kotlin | 2.4.21 | latest stable Kotlin (Maven metadata; 2.5.0 line only has RC/Beta). Applied via AGP 9 **built-in Kotlin** for Android modules |
| KSP | 2.3.14 | latest stable KSP (KSP2 line). Applied via `plugins{}` with version; **must NOT be put on the buildscript classpath** (breaks AGP 9.5 — see ADR below) |
| Hilt | 2.60.1 | latest stable Dagger |
| compileSdk | 37 + minor 1 (`compileSdk = 37; compileSdkMinor = 1`) | Compose BOM 2026.11.01 (foundation/ui/animation 1.13.0) AAR metadata requires ≥ 37.1; AGP 9.5 supports max API 37 → 37.1 fits |
| minSdk / targetSdk | 26 / 37 | spec §4 |
| Build Tools | 36.0.0 | AGP 9.5 default |
| JDK | 17 (toolchain), Temurin 21 installed in sandbox | AGP 9 requires JDK ≥ 17 |

### ADR: KGP-on-buildscript-classpath is broken with AGP 9.5.2
AGP 9 docs ("Runtime dependency on KGP") recommend `buildscript { dependencies { classpath(kotlin-gradle-plugin) } }`
to raise KGP above the minimum. Empirically (probe project, 2026-11-21), ANY `kotlin-gradle-plugin` on the
buildscript classpath (2.2.21, 2.3.21, 2.4.21, 2.5.0-RC) makes `com.android.application` fail with
`NoClassDefFoundError: com/android/build/gradle/api/BaseVariant` via `KotlinAndroidTarget`. The working
configuration is: no buildscript classpath; apply `org.jetbrains.kotlin.plugin.compose`, `com.google.devtools.ksp`,
`com.google.dagger.hilt.android` (with versions, in the module `plugins{}` blocks via the version catalog).
KSP 2.3.14 resolves standalone (KSP2) without KGP on the classpath. Recorded as a deviation from the
documented path; re-open if AGP/KSP change.

## D-002 Module/dependency pins (Phase 0)
Compose BOM 2026.11.01; activity-compose 1.13.0; core-ktx 1.19.1; lifecycle 2.11.1;
navigation-compose 2.10.2; Room 2.8.5; DataStore 1.3.0; hilt-navigation-compose 1.4.0;
coroutines 1.10.2; JUnit Jupiter 6.1.3; Truth 1.4.5 (probe validated); detekt 1.23.8.
All latest stable from Maven metadata on 2026-11-21 (alpha/beta/RC excluded).

## D-003 sherpa-onnx pin (Spike S2)
- Release tag **v2.0.2** (published 2026-11-19; latest stable; evidence: GitHub releases API).
- jniLibs asset: `sherpa-onnx-v2.0.2-android.tar.bz2` (47.9 MB download; contains all ABIs).
  Extracted **only** `libonnxruntime.so` (22.2 MB) + `libsherpa-onnx-jni.so` (5.4 MB) for arm64-v8a
  into `app/src/main/jniLibs/arm64-v8a/` — per the asset's own README ("you only need libonnxruntime.so
  and libsherpa-onnx-jni.so"). SHA-256 of the archive:
  `08d22f7eb5c49bd161d248633eeb66e84735725706e21202b684800e5081a029`.
- Vendored Kotlin API from the same tag (`sherpa-onnx/kotlin-api/`): `OfflineRecognizer.kt`, `Vad.kt`,
  `FeatureConfig.kt`, `OfflineStream.kt`, `QnnConfig.kt`, `HomophoneReplacerConfig.kt`
  (the latter two are compile deps of `OfflineRecognizerConfig`).
  Package `com.k2fsa.sherpa.onnx` (Apache-2.0, notice in THIRD_PARTY_NOTICES.md).
- jniLibs APK packaging: dependency `.so` for other ABIs excluded via `packaging.jniLibs.excludes`
  (AGP 9 has no `defaultConfig.ndk.abiFilters` in the new DSL; verified empirically).
- API surface matches spec Q1-CLOSED: `OfflineRecognizerResult(text, tokens, timestamps, lang, emotion,
  event, durations, words)` — per-token timestamps, no confidence. `OfflineRecognizer(assetManager, config)`
  constructor confirmed in the vendored source.

## D-004 Model pins (Spike S1)
HF pinned revisions (from HF API `sha` at fetch time, 2026-11-21):
- `Abdou/quran-asr-small` @ `0c2744b9d70aaf45ba574c30c5d318c575258e66`
- `Abdou/quran-asr-tiny` @ `a291b33fd5a31cc4f212363ee1ba2d56d9710b49`
Files + SHA-256 in `scripts/fetch_models.py` (verified by `sha256sum`); models are NOT committed
(`app/src/main/assets/models/` git-ignored). Archive location for the exact shipped files +
license texts: **open question to Mo** (§8.2 / §18 — "Mo's storage / private release asset").
`tokens.txt` read and verified: 31 lines = blank(0) + 29 Arabic letters (ids 1..29) + `▁` word
separator (id 30). Same file ships in both repos (identical SHA-256).

## D-005 Quran text (Spike S4)
Tanzil **Uthmani** with ayah numbers (`quranType=uthmani`, `outType=txt-2`, marks/sajdah/rub enabled)
downloaded from tanzil.net download form (POST `/pub/download/index.php`).
- 1,370,878 bytes; **6,236 ayah lines; 114 surah ids** (verified by awk) — matches §7.3 expectation.
- SHA-256: `bf4f57b968d03f4131c070b1e285da9be0e0a108a21c910e872801ca273312c8`.
- Tanzil CC-BY-3.0 notice block present in-file (must be carried into derived files per Q5-CLOSED).
- Kept at `third_party/tanzil/quran-uthmani.txt` (git-ignored). Phase 1 commits the processed
  read-only asset with the notice preserved.

## D-006 Font (Spike S5)
Amiri **1.003** from upstream `aliftype/amiri` release (not Google Fonts — §7.7).
`AmiriQuran.ttf` (136,920 bytes) SHA-256 `e2a47644762d16bdfb6d33e0d8db8c6ff30beae84150ef5a705316bbd829455c`;
`OFL.txt` (SIL OFL 1.1) SHA-256 `72de68e5954f4fdd24702292ef5a32f003ca960ec9330dc86e5eefb5dffb9b22`.
Asset placed at `app/src/main/assets/fonts/AmiriQuran.ttf`.

## D-007 VAD (Spike S3)
`silero_vad.onnx` (632 KB) from sherpa-onnx releases tag `asr-models`
(https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/silero_vad.onnx),
SHA-256 `9e2449e1087496d8d4caba907f23e0bd3f78d91fa552479bb9c23ac09cbb1fd6`.
Note (vs VAD-CLOSED): the asr-models release also carries silero_vad v4/v5 and ten-vad variants;
we pinned the plain `silero_vad.onnx` named by the spec. Config per §8.4/VAD-CLOSED;
`maxSpeechDuration` must be raised to ≥ `maxSegmentMs/1000` in code (Phase 2).

## D-008 Environment
Sandbox has no preinstalled Android SDK/Gradle/JDK-with-javac. Installed inside the workspace
(git-ignored): cmdline-tools (9862592), platforms;android-37.0 + android-37.1, build-tools;36.0.0
(.sdk/); Temurin JDK 21 (.jdk/). `local.properties` points sdk.dir at `.sdk` (not committed).
Disk: ~7 GB free after all downloads (models+SDK+JDK ≈ 2.6 GB used at the end of Phase 0).

## D-009 Build configuration
- `org.gradle.configuration-cache=false`: AGP+KSP under this Gradle 9.9.2 sandbox showed stale
  configuration-cache entries across script edits (probe); correctness preferred for Phase 0.
  Re-enable in Phase 1+ once the build stabilizes.
- Version catalog `gradle/libs.versions.toml` is the single source for versions.
- Debug APK measured **84 MB** (55 MB models + 26 MB jniLibs + 12.8 MB app&deps; debug is
  uncompressed). Release AAB with R8 + resource shrinking expected well below; the ≤80 MB
  download budget check happens in Phase 4 with the real AAB (not asserted now).

## D-010 Gradle wrapper checksum
gradle-wrapper.jar SHA-256 `621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8`
verified against the value published by services.gradle.org for 9.9.2 (docs/VERIFICATION.md).

## Open `[MO]` items surfaced (ratification list, §18)
- Presets §9.5 (Conservative default), summary semantics §9.6 — implemented as written.
- Font §7.7 Amiri default; KFGQPC only after Mo provides its EULA.
- tiny shipping policy §8.1 (badge «الوضع الخفيف» when active).
- applicationId still `com.iqraa.tasmee` (dev placeholder; Phase 4 Play blocker).
- Archive location for shipped model files + license texts (asked once; local until answered).

## D-011 Phase 1 decisions (2026-11-21)
- N() (§7.4): derived VERBATIM from the model repo's own normalizer (`retrieve.py` at pinned rev
  0c2744b…): fold table {أ/إ/آ/ٱ/ٲ/ٳ→ا, ى/ئ/ے/ی→ي, ؤ→و, ة→ه, ک→ك}; drop every non-letter
  (harakat, 0653–0655, 0670, tatweel, 06E5/06E6, Quranic marks 06D6–06ED). NOT invented. ۥ/ۦ are
  dropped as marks (not folded to و/ي) — matches the author's letters(); verified over the full
  text (V-020). Alef-wasla ٱ→ا. No tanween-split rejoin for Tanzil (0 cases; author's rule targets
  their reference source).
- Tanzil asset committed at core/quran/src/main/resources/quran-uthmani.txt with the VERBATIM
  notice header (28-line block byte-for-byte, sha256 pinned in QuranText). Integrity tests enforce
  114/6,236/checksum/no-mutation. CC-BY-3.0 interpretation recorded per §7.1 (D-011 cross-ref V-019).
- core:align semantics resolved during testing (all traceable to §9):
  - Semi-global DP: free leading/trailing OBSERVED speech AND free leading EXPECTED skips
    (recitation starts mid-back-window); interior expected skips cost gapMissed; trailing
    expected are simply not-yet-recited (best-end scan may end at j<m).
  - Substitution of a high-sim neighbor word is legitimate DP behavior (e.g. skipping الرحمن then
    reciting الرحيم yields CLOSE for the first + CORRECT for the second); the tracker prefers
    whatever maximizes total alignment score — no special-casing.
  - Absence evidence (expected skipped inside a matched span) counts ONLY toward MISSED
  (≥2 independent), never toward WRONG — a skip is not a misrecitation (bug fixed, V-021).
  - An all-EXTRA observation (repeat behind window / ta'awwudh) records EXTRA stats and feeds the
  lost timer (not discarded) (bug fixed, V-021).
  - Boundary exclusion: pause-FINALs relax interiority per §9.2 (verified by test); partials keep it.
- Wrong-word and missed-skip tests require CONTEXT words: an isolated single wrong word is
  legitimately discarded by the semi-global free-edge (score ≤ 0 → pure EXTRA). Recorded as
  harness-realism note (V-022) — real partial windows (partialWindowMs=2500) provide context.
- tools:eval pins kotlinx-serialization-json 1.12.0 (latest stable, Maven-verified) with the
  Kotlin serialization plugin (2.4.21, same Kotlin line).
- §7.5 N() self-validation PENDING: protocol requires a real clean fixture; none exists in the
  sandbox. N()↔author-normalizer equivalence verified on the full text instead. No CER claimed.
- JaCoCo 0.8.13 for coverage measurement; targets MET (91.9% combined).

## D-012 Phase-2 host-side + minSdk ADR (2026-11-21)
- **ADR: raise minSdk 26 → 27 — RATIFIED by Mo (2026-11-22) and runtime-proven on-device
  (loadLibrarySmoke PASS API 27+35, V-037c).** Measured basis (V-016): the prebuilt `libonnxruntime.so`
  carries `.note.android.ident` with API floor 27 (NDK r27d); loading it on API 26 is
  undefined. Raising to 27 (Android 8.1) excludes only Android 8.0 devices (API 26) — a small
  slice. This is a §4 deviation forced by a pinned dependency, flagged for Mo ratification;
  verified on the API-27 emulator entry of the CI instrumented job (docs/CI.md) the first time
  it runs. app/build.gradle.kts will change to `minSdk = 27` in Phase 3 (UI) together with the
  emulator evidence, to keep this commit host-side only. [MO] ratification requested.
- **D-013 trailing-EXTRA root cause** (renumbered from the ad-hoc D-025; 2026-11-22) (aligner, not generator): finals aligned against
  pointer−backWords only. Fixed: finals align with lo=0 (free leading expected skips). The
  synthetic report regenerated: 19/19 CORRECT, MISSED + WRONG fire, hit-rate 96.5%.
- **Scheduler law implemented** (core:audio): effective cadence = max(partialEveryMs, RTF×W);
  queue depth 1 (final never starves); stale-drop by windowEndMs (§6.2). 13 tests, fake RTFs
  0.2/0.3/0.5/0.9/1.4 asserted.
- **core:asr decode implemented** (host-side): greedy CTC via vendored sherpa API
  (createStream/acceptWaveform(pcm, 16000)/decode/getResult), word assembly between ▁ with
  seconds×1000 + FRAME_SHIFT_MS=40 (V-015), null-timing fallback (5 tests).
- **core:session orchestration + calibration**: fake-recognizer driven session; checkpoint
  after each FINAL (§11); calibration = 3 probes, discard first, median → RTF → L0–L3 ladder
  (measured triggers only) + model choice; badge («الوضع الخفيف») from L2 (§8.6/§10.5).
- **D-014 ABI source sets (2026-11-22)**: release ships arm64-v8a only (D-003); the x86_64
  pair from the SAME pinned tarball (sha256 087e…5c3e / cdeb…52a8) is extracted into
  app/src/debug/jniLibs/ ONLY (git-ignored) so the CI x86_64 emulator can System.loadLibrary.
  Implemented via `androidComponents.onVariants(release)` packaging exclude `lib/x86_64/**`;
  debug = arm64 + x86_64. Guards: CI unzip assertions on both APKs + check_abi_floor.py
  (minSdk 27 >= max api_level 27, both ABIs measured). Tarball paths begin "./jniLibs/…" —
  extraction startswith() fixed (masked earlier by the sidecar skip).
- **D-015 minSdk applied (2026-11-22)**: app/build.gradle.kts minSdk 26 → 27 now (was deferred
  to Phase 3 — the known API-26 load failure could not ship even to CI). CI asserts
  minSdk >= max(.note.android.ident api_level) over every shipped .so via
  scripts/check_abi_floor.py so a jniLibs bump cannot regress silently. [MO] ratification
  stays open (D-012).
- **D-016 CI timing fixture (2026-11-22)**: scripts/make_timing_fixture.py regenerates the
  V-015 harmonic-complex 8 s / 16 kHz WAV deterministically (code, not a binary; sha256
  da6798…ec43 verified equal across runs). The instrumented timing test decodes it on-device
  and asserts seconds-scale timestamps + 40 ms grid. Mo's own clip remains the separate
  loud-skip ACCURACY test. No gated/third-party audio ever committed.
- Size options table for Mo (PENDING the CI bundletool measurement — numbers land with the
  first remote run): (a) PAD install-time pack [VERIFY AssetManager access + no INTERNET
  needed], (b) drop tiny −15.6 MB stored (kills the low-end fallback — interacts with §8.6),
  (c) accept with ADR. Do NOT decide before the measurement.

## D-017 — detekt ceiling vs zero-findings [PENDING Mo; wiring = commit B, HELD — 429]
Status (V-037b): commit A pipeline is FULLY GREEN (run 45064204429) without the root
build-script change, exactly as the review split intended. Commit B's typed DetektExtension
block waits for a sandbox window where `./gradlew help` can compile (Maven Central 429
currently blocks plugin resolution at config time). When B lands, the first real findings
count goes to Mo for the ratchet decision.
detekt 1.23.8 wiring moved to commit B (typed `extensions.configure<DetektExtension>` at the
root; the untyped setProperty form from V-035 was never compiled and is removed). Commit B is
held until `./gradlew help` compiles locally — an unverified root build-script change must not
be coupled to the evidence-gathering run (it could kill every job at configuration, including
the currently-green release job). When B lands: maxIssues 100000 ceiling so legacy findings do
not instantly redden CI — a REPORT, not a gate, until Mo picks (a) ratchet down, (b) zero-lock,
(c) curate rules.

## D-018 — size job merged into release; instrumented on ubuntu-24.04 (V-035) [APPLIED]
The standalone `size` job raced the release-outputs artifact (run 45035800627: "Artifact
not found for name: release-outputs"). bundletool 1.17.0 (sha256-pinned) now runs inside
release AFTER bundleRelease: no race by construction, one less job setup, measurement +
budget gates unchanged (≤80 MB warn / >85 MB fail). instrumented moved to ubuntu-24.04
with a mandatory /dev/kvm pre-flight (ubuntu-26.04 images carry no KVM; emulator refuses
-accel off). TCG fallback explicitly rejected pending Mo's sign-off for long runs; if no
hosted KVM runner is available the escalation is macOS arm64 (10× minutes) or Mo's device.

## D-019 — App identity: Iqraa / «اقرأ», applicationId com.iqraa.tasmee (2026-11-22) [RATIFIED Mo]
- Mo's ratified identity applied (T1): label ar «اقرأ» / en "Iqraa" (strings + values-ar),
  applicationId + namespace com.iqraa.tasmee, all package paths com.example.* → com.iqraa.*
  (app, core:*, feature:*, tools:eval), docs/scripts/workflow references updated.
- **No data migration required**: no released build exists (Play blocker
  com.example.* removed by this very change); Room/DataStore carry no released schema —
  the first shipped version will be v1 under the new identity. Storage keys are
  package-independent names from day one (Phase 3 uses explicit file names, not
  context.packageName-derived ones).
- CI green post-rename is the verification (T1 done when the run is green).

## D-020 — Aligner/tracker refrain anchoring + per-word set independence (2026-11-23) [V-041, PR-1]
Fixes Mo's three verified defects. **NO threshold, preset, or default changed** — τ_correct
0.90, τ_wrong 0.50, MISSED gates (pointer+3, ≥2 independent), Conservative default, and
`strictOverlapIndependence=false` (D-017 ratchet, detekt 200, ktlint baseline all untouched;
the ktlint baseline shrank 971→921 entries — pure line-shift + debt removed by the rewrite,
verified by unfiltered-count comparison against main BEFORE regeneration).

1. **Time-anchored FINAL window (A1a):** expected-index→first-match-ms anchor map. A FINAL
   aligns from `lo = max(0, lastAnchorAtOrBefore(windowStart) − backWords)` — segment-early
   words stay reachable (I1/V-025: a whole-segment final has no anchor before its window
   start, so lo=0 exactly as before), while refrain copies far behind the recitation leave
   the candidate set. Partials keep the §9.4 pointer back-window.
2. **Forward tie-break (A1b):** equal-score alignment ends rank FORWARD-nearest to the
   pointer (absolute expected index), behind-nearest only when no forward candidate ties;
   never "earliest occurrence in the surah". This matches the established nearest-forward
   re-anchor semantics (V-031 invariant b).
3. **Relocalization emits positive evidence only (A1c):** the lost-timer range-wide
   re-anchor (§9.4, ≥3 consecutive τ_correct, unchanged) no longer records absence votes.
   Deviation (documented): the proposed "windowed best score below a CLOSE floor triggers
   immediate global relocalization" was NOT added — a CLOSE-floor constant would be a NEW
   threshold (forbidden by I4); the lostAfterMs speech timer remains the sole relocalization
   trigger.
4. **Absence-slot rules (A1d, implemented as the frozen tests demand):**
   - interior skips (between matched span words): unchanged — their slots are bracketed by
     matched audio;
   - leading ANCHORED skips: absence only when the word's known audio position (its anchor)
     lies inside the observing window;
   - leading NEVER-ANCHORED skips: the session-progress channel — the recitation provably
     advanced past a word that was never heard anywhere (V-031 segment-initial skips).
   Guards on ALL absence: not settled (CORRECT/HINTED), not optional-prefix.
   Deviation (documented): the prompt's `k ≥ pointer` / "never k < pointer−backWords" bounds
   are NOT implemented — V-031's frozen regression test requires a second absence vote from
   a window far behind the pointer (k ≪ pointer); with those bounds the test cannot pass.
   The implemented equivalent excludes behind-words via the anchor/settled/optional guards
   instead; the tests (I1/I2/I3, T1–T3) are the arbiter, per Mo's instruction.
5. **Per-word SET independence (A2):** each expected word keeps the list of windows whose
   vote COUNTED for it; a new vote counts only if independent of EVERY window in that list
   (pairwise §9.2 definition unchanged, flag semantics unchanged). Only counting windows
   enter the list — non-interior/non-independent evidence never pollutes it. Observation-level
   `any { independent(...) }` removed.
6. `.env` hygiene: `.env` untracked (present since the initial commit — Mo: rotate the value
   if it was ever real; purging history is Mo's call, not done); `.env.example` placeholders
   only; CI secrets-scan now blocks tracked `.env*` and generic secret shapes
   (private-key headers, and API_KEY / SECRET / PASSWORD / DATABASE_URL assignments carrying
   non-placeholder values). Notices SHA gate untouched.

- **D-020 line 7 (V-044): session ring = 12 s named default** (PipelineEngine.capacityMs),
  spec §8.4 ceiling 30 s. Rationale: the longest window the Segmenter can request is
  maxSegmentMs (8 s) + overlapMs (1 s) + 2×vadPad (600 ms) ≈ 9.6 s; 12 s adds cadence-jitter
  margin while halving ring memory. Configurable, never a literal.

## D-021 — V-046 candidate (a): minDecodeWindowMs context widening for tiny pause-finals (2026-11-24) [V-047, Mo-approved]
A pause-FINAL whose speech spans less than `minDecodeWindowMs` (named config, default
2500 ms = the partial window shape, D-021 line below) decodes a WIDER slice off the session
ring: trailing context first (the pause's own silence — the CTC right context), then leading
(the previous segment's tail), clamped to the ring. The OBSERVATION's word-evidence bounds
stay the HONEST segmenter bounds — context words fall outside them and §9.2 interiority
discounts them, so no tracker law changed (I4 intact: no §9 threshold/preset/default
touched). Forced-cut finals are never widened (they only fire at ≥ maxSegmentMs, never
tiny). 0 disables. Root cause addressed: V-046 — pause-heavy VAD fragmentation fed the CTC
isolated 0.7–4.3 s bursts; isolated tiny-window decodes hallucinate while whole-clip decode
of the same audio is near-perfect; per-window CONTEXT was the missing piece. The default
mirrors the partial window width (SegmenterParams.partialWindowMs = 2500): tiny finals
decode over the SAME width partials already do, no wider.
- **D-022 (V-047): minSdk 27 RATIFIED** (Mo) — matches the measured native floor
  (V-016/D-012: max .note.android.ident api_level = 27) and runtime-proven on the API 27
  emulator floor across every instrumented run. The old "declared 26" open item is CLOSED.
- **D-023 (V-047): AAB size CLOSED** — 55.9 MB measured (bundletool), budget ≤80 MB target
  MET with headroom; V-018's PAD/drop-tiny/accept question is moot. No ADR-bypass needed.

## D-024 — Default UI locale: Arabic, independent of device locale (2026-11-26) [RATIFIED Mo]
- The default UI locale is **Arabic regardless of the device locale** — the app's core content
  is Arabic; a non-Arabic device locale must not switch the UI to English by itself.
- **English stays fully available** via the F6 Settings ar/en toggle; the user's explicit
  choice overrides the default and persists via DataStore (package-independent file names, D-019).
- **This commit RECORDS the decision only** — the AppCompatDelegate-based locale application
  code lands in a later commit on fix/phase3-wiring (PR #12).

## D-025 — PR 1 correctness fixes from Mo's phone test (2027-01-01) [APPROVED Mo 2027-01-01]

Mo approved D-025 as-is on 2027-01-01 (no threshold changes; genuine repetitions at a new audio
position must still be counted — asserted by `a real repeat at a new position is still one EXTRA`
inside the new TrackerFullTest regression).
Five defects Mo saw on his phone (English locale, Al-Fatiha, tasmee'). No §9 threshold,
preset, independence rule or default changed; the Quran text asset is untouched.

1. **Quran text is always RTL.** `QuranText` forces `TextDirection.Rtl` on the paragraph and
   `LocalLayoutDirection.Rtl` around it, independent of the UI locale. Root cause: on an
   English-locale device Compose laid the paragraph out LTR, so the neutral tasmee'
   placeholders resolved LTR and rendered at the LEFT end of line 1. Positions are asserted
   by `QuranTextRtlInstrumentedTest` (word boxes, inside a forced-LTR parent).
2. **EXTRA de-duplication is by TIME OVERLAP, not an exact timestamp key.** Root cause of
   "Extra words: 27" on a 28-word session: the key was `(text, startMs/40ms)` and assumed a
   word gets the identical timestamp in every decode window; a partial and a final decode of
   the same audio differ by a frame or more, so every word a later window re-covered after
   the pointer moved past it was counted again. Now an observed word is the SAME spoken word
   as an earlier one when their audio intervals overlap by ≥50% of the shorter interval
   (positions accounted by previous observations only; a genuine repeat at a new time still
   counts once). Untimed fallback unchanged: `(text, windowEndMs)`. The spec's §9.4 text
   names a 250 ms bucket; the overlap rule is the boundary-robust form of the same intent and
   keeps the frozen V-031 tests green (two repeats 240 ms apart still count twice).
3. **Empty sessions are never saved.** `TasmeeSummary.hasResults` (any expected word in any
   non-PENDING state) gates every checkpoint and the final write; an ended session without
   results navigates back with a plain message instead of an empty summary. Legacy "0 of 0"
   rows are purged when the database opens (`SessionDao.PURGE_EMPTY_SESSIONS_SQL`, data-only,
   schema version unchanged). Follow-along mode itself is NOT broken: the CI journey test
   `recitation_fixtureThroughRealAssembly_…` runs in `mode = "follow"` and is green.
4. **Summary rows show the word.** §15 stores no text by design, so `SummaryViewModel`
   re-derives the Uthmani display word from the committed Tanzil asset for the session's range
   (same range-derived list the recite screen tracked), plus surah name, ayah and a
   localized state label + plain-language explanation (resources, ar/en).
5. **No developer text in the UI.** The Settings "pending product decision" note is removed.

## D-026 — the §13.4 gate applies to the SUMMARY too, via one shared `AccuracyGate` (2027-01-01)

The recite screen (`AppRoot.encodingOf`) already rendered WRONG as CLOSE while the §13 accuracy
gate is unmet (accuracy is NOT proven), but the summary did not: its flagged-word rows carried
the WRONG label («راجع هذه الكلمة» / "Please review this word") and explanation, and the counts
row showed a WRONG count. One screen claiming an accuracy the app does not have is a §13.4
violation, not a cosmetic bug.

One shared gate now covers EVERY screen: `core:align` `AccuracyGate` — `displayed(state)` for
words and `displayedCounts(close, wrong)` for the counts, with a single `MET` switch (false
until the §13 evidence — ≥60 held-out correct phone clips, ≥3 speakers — is accepted by Mo).
The recite screen (`AppRoot.encodingOf`), the summary's encoding/label/explanation
(`SummaryScreen`) and the summary's count row all render through it: while unmet, a stored
WRONG flag renders CLOSE (amber) and its count folds into CLOSE (the wrong row is hidden while
its shown count is 0).

DISPLAY-ONLY: the tracker still derives `WordState.WRONG`, and §15 Room rows (session counts
and WordFlagEntity states) keep the real values — nothing stored is rewritten. Flipping `MET`
requires Mo's written acceptance of the §13 evidence file; both paths are pinned by tests
(`AccuracyGateTest`: unmet + met; `SummaryAccuracyGateTest`: the summary renders CLOSE for a
stored WRONG flag). No §9 threshold, preset, independence rule or default changed; no string
resources changed (the WRONG strings stay for the met-gate future).

## D-027 — text-only session diagnostics log + the OPEN tasmee' reveal rule (2027-01-01) [log APPLIED; reveal rule PENDING Mo]

Mo's phone test (tasmee', Al-Fatiha) showed words revealed before being recited. Code reading + two RED
repro tests (held locally on `repro/tasmee-reveal`, NOT on any pushed branch until the rule is approved —
they must not fail CI) confirm two mechanisms, both landing on `WordState.CLOSE`, which today's reveal
predicate (`ReciteFlowViewModel.revealed`: CORRECT || CLOSE) reveals:
1. **ABSENCE evidence** sets seen=true (`addAbsence`) → CLOSE until MISSED is confirmed (≥2 independent
   absences AND pointer ≥3 beyond) — a never-spoken word shows CLOSE first, and a MISSED word whose
   pointer has not advanced 3 past is downgraded to CLOSE.
2. **A low-sim substitution** (an unrelated word or a fragment — the aligner prefers substituting over
   skip+extra) adds ONE interior vote; Conservative-WRONG needs 2, so a single garbage vote lands CLOSE.

Early GREEN (CORRECT) words near the end of Al-Fatiha are NOT explained by either mechanism — the
diagnostics log exists to capture the real cause from Mo's next session; no guess is recorded here.

**The log (APPLIED):** `SessionDiagnosticsLog` (feature:recite @Singleton) records per session (the
LAST session only, size-capped 256k chars): every decoded window (kind, start/end, recognized words
with timestamps) through a new optional `ReciteSession.observationSink` hook (null default — every
existing caller unchanged), every word-state change (diffed in the ViewModel), hint markers and the
end summary. TEXT ONLY — no audio, no PCM, no INTERNET permission anywhere; exported via the system
share sheet (FileProvider over a cacheDir .txt, temporary read grant, no new permissions) from a
Settings row. No §9 threshold/preset/default changed; the tracker and the reveal rule are untouched.

**The reveal rule (PENDING Mo's written approval — nothing changed yet):** PROPOSED — reveal a tasmee'
word only when the tracker marks it CORRECT (its own audio matched at ≥ τ_correct) or HINTED; CLOSE
never reveals (neither from absence nor from a substitution — an unrelated word or a fragment), so a
wrong or missed word stays hidden until recited properly or hinted. Trade-off: a genuinely-close
recitation (sim between τ_wrong and τ_correct) also stays hidden until recited properly or hinted —
stricter than "the word itself was spoken", but unambiguous and threshold-free. ALTERNATIVE (R2), if
Mo prefers lenient: also reveal CLOSE backed by ≥1 POSITIVE match vote at sim ≥ τ_wrong — requires a
new per-word positive-evidence flag in the tracker API (absence never sets it).

## D-028 — R1 APPROVED and APPLIED: tasmee' reveal rule + hint targeting + CLOSE in the summary (2027-01-01)

Mo's written approval (2027-01-01, after PR #23 merged): "Reveal rule: R1 approved. In tasmee' a word
is revealed only when CORRECT or HINTED. No threshold changes." Plus two required parts in the SAME PR:
(a) the hint targets the FIRST STILL-HIDDEN word (PENDING, CLOSE, WRONG or MISSED), not the first PENDING
one; (b) the summary lists CLOSE words too (through the accuracy gate), so every word that stayed hidden
is visible.

**R1 (applied):** one shared predicate — `WordState.revealedInTasmee()` in core:align (`CORRECT ||
HINTED`). The UI renders by it (`ReciteFlowViewModel.revealed`) and the repro tests pin the REAL
function (no mirrored copy left). CLOSE/WRONG/MISSED/PENDING keep their placeholder: neither absence
evidence nor an unrelated word/fragment can reveal a word. No §9 threshold/preset/default changed.

**(a) Hint targeting (applied):** `WordState.stillHiddenInTasmee` (!CORRECT && !HINTED) drives BOTH
`RecitationTrackerImpl.hint()` and the ViewModel's diagnostics index — a CLOSE word before PENDING
words is no longer skipped by the hint. HINTED stays terminal (§9.3). Scoring is untouched.

**(b) CLOSE in the summary (applied):** `deriveFlaggedWords` (extracted from the ViewModel's
`flagsFor`) stores WRONG + MISSED + CLOSE `WordFlagEntity` rows; §15 keeps the RAW state (never
rewritten), rendering stays through the shared AccuracyGate. New tests: `FlaggedWordsTest` (write
side), `SummaryAccuracyGateTest` extension (a stored CLOSE flag renders CLOSE).

**CLOSE wording (Mo's round-3 rule, applied here because (b) surfaces CLOSE rows in the app summary
now):** never "nearly correct" — say we could not confirm it matches. `explain_close` =
«تعذّر تأكيد مطابقة هذه الكلمة للنص.» / "We could not confirm this word matches the text."
(dropped the old "we heard a similar word" claim — false for absence-backed CLOSE words).

**Known behavior change beyond the predicate (intended):** `TrackerFullTest`'s summary-semantics test
now pins that the hint reveals the CLOSE word itself (الله) instead of skipping it to a later PENDING
word — the old comment already claimed that; the old rule did not do it.

**Not in this PR:** the early-GREEN (CORRECT) words at the end of Al-Fatiha remain UNEXPLAINED — Mo
will share a diagnostics log; nothing related changes until that log is analyzed. No guessing.

## D-029 A — Weak windows cannot skip expected words (2027-01-01)

When no aligned Match or Merge reaches the configured tauCorrect, keep per-word evidence
and EXTRA accounting. Advance only over consecutive expected indices starting at the current
pointer. Never create an audio anchor or a leading/interior absence vote from such a window.
One strong move retains the existing whole-window behavior. Range-wide recovery still chooses
its own run and emits no absence. No thresholds, presets or reveal predicates changed.

WeakWindowTest uses the reported w12 timing with synthetic surrounding words. The new
mid-ayah pause recording is a separate failure mode. A strong decoder completion can pass
R1 even when its predecessor is strong, so the proposed edge relaxation change (B) is on hold.
