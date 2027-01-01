package com.iqraa.core.align

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/**
 * §13.4 shared gate: while the accuracy gate is unmet WRONG renders CLOSE on EVERY
 * screen (recite + summary) — words AND counts — while every other state renders itself
 * and §15 stored data keeps the real values. [AccuracyGate.MET] flips only when Mo
 * accepts the §13 evidence; these tests pin BOTH the unmet (today's) and met (future)
 * behaviour, so the flip cannot silently regress either path.
 */
class AccuracyGateTest {
    @Test
    fun `wrong renders close on every screen while the gate is unmet`() {
        assertFalse(AccuracyGate.MET, "the §13.4 gate is NOT met — accuracy is not proven (§13)")
        assertEquals(WordState.CLOSE, AccuracyGate.displayed(WordState.WRONG))
    }

    @Test
    fun `every other state renders itself while the gate is unmet`() {
        val others =
            listOf(
                WordState.CORRECT,
                WordState.CLOSE,
                WordState.MISSED,
                WordState.HINTED,
                WordState.PENDING,
                WordState.EXTRA,
            )
        others.forEach { state -> assertEquals(state, AccuracyGate.displayed(state)) }
    }

    @Test
    fun `wrong renders wrong once the gate is met`() {
        assertEquals(WordState.WRONG, AccuracyGate.displayed(WordState.WRONG, met = true))
    }

    @Test
    fun `stored wrong words are counted as close in the summary while unmet`() {
        val (closeShown, wrongShown) = AccuracyGate.displayedCounts(close = 3, wrong = 2)
        assertEquals(5, closeShown)
        assertEquals(0, wrongShown)
    }

    @Test
    fun `counts render as stored once the gate is met`() {
        val (closeShown, wrongShown) = AccuracyGate.displayedCounts(close = 3, wrong = 2, met = true)
        assertEquals(3, closeShown)
        assertEquals(2, wrongShown)
    }
}
