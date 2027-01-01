package com.iqraa.feature.recite

import com.iqraa.core.align.WordState
import com.iqraa.core.designsystem.FeedbackEncoding
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * §13.4 (SHARED AccuracyGate): while the accuracy gate is unmet the SUMMARY never
 * renders WRONG — a stored WRONG flag renders CLOSE on this screen exactly as on the
 * recite screen (AppRoot.encodingOf), in encoding, label AND explanation. The §15 data
 * itself is NOT rewritten (SummaryViewModel/Room are untouched by the gate); only what
 * is rendered goes through AccuracyGate. The gate function itself, including the
 * count fold and the met-gate path, is pinned by AccuracyGateTest in core:align.
 */
class SummaryAccuracyGateTest {
    @Test
    fun `a stored WRONG flag encodes CLOSE on the summary`() {
        val word = FlaggedWord(surah = 1, ayah = 7, text = "word", state = WordState.WRONG, id = 6)
        assertEquals(FeedbackEncoding.CLOSE, word.encoding())
    }

    @Test
    fun `a stored WRONG flag labels and explains CLOSE on the summary`() {
        assertEquals(R.string.state_close, WordState.WRONG.labelRes())
        assertEquals(R.string.explain_close, WordState.WRONG.explanationRes())
    }

    @Test
    fun `a stored CLOSE flag renders CLOSE - the still-hidden words are listed`() {
        // D-028 (b): CLOSE words join the flagged list; through the gate they render CLOSE —
        // while the accuracy gate is unmet, a genuinely CLOSE word and a gated WRONG word
        // are indistinguishable on this screen (by design, §13.4).
        val word = FlaggedWord(surah = 1, ayah = 7, text = "word", state = WordState.CLOSE, id = 6)
        assertEquals(FeedbackEncoding.CLOSE, word.encoding())
        assertEquals(R.string.state_close, WordState.CLOSE.labelRes())
        assertEquals(R.string.explain_close, WordState.CLOSE.explanationRes())
    }

    @Test
    fun `the gate never mangles the other summary states`() {
        assertEquals(FeedbackEncoding.MISSED, FlaggedWord(1, 7, "word", WordState.MISSED).encoding())
        assertEquals(FeedbackEncoding.HINTED, FlaggedWord(1, 7, "word", WordState.HINTED).encoding())
        assertEquals(R.string.state_missed, WordState.MISSED.labelRes())
        assertEquals(R.string.state_hinted, WordState.HINTED.labelRes())
        assertEquals(R.string.explain_missed, WordState.MISSED.explanationRes())
        assertEquals(R.string.explain_hinted, WordState.HINTED.explanationRes())
    }
}
