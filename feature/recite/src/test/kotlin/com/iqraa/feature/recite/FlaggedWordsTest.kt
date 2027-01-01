package com.iqraa.feature.recite

import com.iqraa.core.align.ExpectedWord
import com.iqraa.core.align.WordState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * D-028 (b, approved by Mo 2027-01-01): the summary must list CLOSE words too — under
 * R1 a CLOSE word keeps its placeholder on the recite screen, so the flagged list is the
 * ONLY place every word that stayed hidden is visible. The §15 store keeps the RAW
 * tracker state (never rewritten); rendering through the shared AccuracyGate is pinned
 * separately by [SummaryAccuracyGateTest].
 */
class FlaggedWordsTest {
    private val expected =
        listOf(
            ExpectedWord(0, 112, 1, "بسم"),
            ExpectedWord(1, 112, 1, "الله"),
            ExpectedWord(2, 112, 2, "قل"),
            ExpectedWord(3, 112, 2, "هو"),
            ExpectedWord(4, 112, 2, "الله"),
        )

    @Test
    fun `every word that stayed hidden is flagged - WRONG, MISSED and CLOSE`() {
        val flags =
            deriveFlaggedWords(
                states =
                    mapOf(
                        0 to WordState.CORRECT,
                        1 to WordState.CLOSE,
                        2 to WordState.WRONG,
                        3 to WordState.MISSED,
                        4 to WordState.HINTED,
                    ),
                sessionId = 7L,
                surah = 112,
                fromAyah = 1,
                expected = expected,
            )
        assertEquals(listOf(1, 2, 3), flags.map { it.globalWordIndex })
        // The RAW state is stored — CLOSE stays CLOSE, WRONG stays WRONG (§15 is never
        // rewritten; the AccuracyGate applies at RENDER time only).
        assertEquals(listOf("CLOSE", "WRONG", "MISSED"), flags.map { it.state })
        assertEquals(7L, flags[0].sessionId)
        assertEquals(112, flags[0].surah)
        assertEquals(1, flags[0].ayah)
        assertEquals(2, flags[1].ayah)
    }

    @Test
    fun `settled and untouched words are never flagged`() {
        val flags =
            deriveFlaggedWords(
                states =
                    mapOf(
                        0 to WordState.CORRECT,
                        1 to WordState.HINTED,
                        2 to WordState.PENDING,
                        3 to WordState.EXTRA,
                    ),
                sessionId = 1L,
                surah = 112,
                fromAyah = 1,
                expected = expected,
            )
        assertTrue(flags.isEmpty(), "CORRECT/HINTED/PENDING/EXTRA words stay out of the list")
    }
}
