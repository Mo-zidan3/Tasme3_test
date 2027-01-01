package com.iqraa.core.align

import com.iqraa.core.align.model.AsrWord
import com.iqraa.core.align.model.Observation
import com.iqraa.core.align.sim.SegmenterConfig
import com.iqraa.core.align.sim.SegmenterSimulator
import com.iqraa.core.align.sim.TimedWord
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Mo's phone regression (2027-01-01, tasmee' Al-Fatiha): words were revealed BEFORE they
 * were recited. Both confirmed mechanisms land on `WordState.CLOSE`, and the old reveal
 * rule (CORRECT || CLOSE) revealed them:
 *  - (a) ABSENCE evidence sets seen=true → CLOSE until MISSED is confirmed (needs ≥2
 *    independent absences AND pointer distance) — a never-spoken word showed CLOSE first;
 *  - (b) a low-similarity substitution (an unrelated word or a fragment) adds ONE interior
 *    vote; Conservative-WRONG needs 2, so a single garbage vote lands CLOSE.
 *
 * D-028 (R1, approved by Mo 2027-01-01) fixes this in the UI predicate — a word is
 * revealed only on CORRECT (positive confirmation) or HINTED (the hint itself); CLOSE,
 * WRONG, MISSED and PENDING keep their placeholder. These tests pin the rule through the
 * SINGLE shared predicate the app renders by ([revealedInTasmee] — no mirrored copy).
 * No §9 threshold changed: the CLOSE words still score CLOSE in the summary.
 */
class TasmeeRevealReproTest {
    /** 18 real Quranic words (surah 112 model-space) — same vocabulary as the frozen sim tests. */
    private val words =
        listOf(
            "بسم",
            "الله",
            "الرحمن",
            "الرحيم",
            "قل",
            "هو",
            "الله",
            "احد",
            "الله",
            "الصمد",
            "لم",
            "يلد",
            "ولم",
            "يولد",
            "ولم",
            "يكن",
            "له",
            "كفوا",
        )

    private fun exp() = words.mapIndexed { i, t -> ExpectedWord(i, 112, 1, t) }

    private fun obs(
        wordsWithTimes: List<Triple<String, Long, Long>>,
        start: Long,
        end: Long,
        isFinal: Boolean,
    ): Observation =
        Observation(
            words = wordsWithTimes.map { (t, s, e) -> AsrWord(text = t, startMs = s, endMs = e) },
            windowStartMs = start,
            windowEndMs = end,
            isFinal = isFinal,
            modelRev = "synthetic",
        )

    @Test
    fun `absence evidence alone must never reveal a tasmee word`() {
        val t = RecitationTrackerImpl()
        t.reset(exp(), TrackerConfig())
        // words 0..3 recited normally (one partial window, all interior)…
        t.onObservation(
            obs(
                (0..3).map { i -> Triple(words[i], 400L + i * PITCH_MS, 720L + i * PITCH_MS) },
                start = 0,
                end = 2500,
                isFinal = false,
            ),
        )
        assertEquals(WordState.CORRECT, t.snapshot().states[0])
        // …then the user JUMPS to words 8..10 — words 4..7 are NEVER spoken.
        t.onObservation(
            obs(
                (8..10).map { i -> Triple(words[i], 3400L + (i - 8) * PITCH_MS, 3720L + (i - 8) * PITCH_MS) },
                start = 3000,
                end = 6500,
                isFinal = false,
            ),
        )
        val skipped = t.snapshot().states[6] ?: WordState.PENDING
        // Documents the mechanism: the never-spoken word 6 is CLOSE — ONE leading-skip
        // absence vote set seen=true; MISSED needs ≥2 independent absences.
        assertEquals(WordState.CLOSE, skipped)
        // D-028 R1: a word with no audio of its own must not be revealed in tasmee'.
        assertFalse(skipped.revealedInTasmee(), "word 6 was never spoken — absence evidence must not reveal it")
    }

    @Test
    fun `a single unrelated word must never reveal a tasmee word`() {
        // Systematic misdecode à la the frozen T2a stream: word 8 («الله») is heard as
        // «الصمد» (sim 0.4 < τ_wrong 0.5) in EVERY overlapping partial. Per-word SET
        // independence keeps the counted interior votes < 2, so Conservative-WRONG never
        // fires and the word lands CLOSE.
        val sim = SegmenterSimulator(SegmenterConfig(vadPadMs = VAD_PAD_MS))
        val timed =
            words.mapIndexed { i, w ->
                TimedWord(
                    if (i == MISDECODE_IDX) MISDECODE else w,
                    i * PITCH_MS,
                    i * PITCH_MS + WORD_MS,
                )
            }
        val observations = sim.simulate(timed).filter { o -> !o.isFinal }
        val t = RecitationTrackerImpl()
        t.reset(exp(), TrackerConfig())
        for (o in observations) t.onObservation(o)
        val misheard = t.snapshot().states[MISDECODE_IDX] ?: WordState.PENDING
        // Documents the mechanism (frozen T2a behaviour: CLOSE, count < 2).
        assertEquals(WordState.CLOSE, misheard)
        // D-028 R1: an unrelated word must not reveal the expected word in tasmee'.
        assertFalse(misheard.revealedInTasmee(), "«$MISDECODE» is not «${words[MISDECODE_IDX]}» — an unrelated word must not reveal it")
    }

    @Test
    fun `only CORRECT and HINTED reveal a tasmee word`() {
        // The approved rule end to end: positive confirmation and the hint reveal;
        // every other state (including the two repro mechanisms above) keeps the placeholder.
        assertTrue(WordState.CORRECT.revealedInTasmee())
        assertTrue(WordState.HINTED.revealedInTasmee())
        assertFalse(WordState.CLOSE.revealedInTasmee())
        assertFalse(WordState.WRONG.revealedInTasmee())
        assertFalse(WordState.MISSED.revealedInTasmee())
        assertFalse(WordState.PENDING.revealedInTasmee())
    }

    private companion object {
        const val PITCH_MS = 400L
        const val WORD_MS = 350L
        const val VAD_PAD_MS = 300L
        const val MISDECODE_IDX = 8
        const val MISDECODE = "الصمد"
    }
}
