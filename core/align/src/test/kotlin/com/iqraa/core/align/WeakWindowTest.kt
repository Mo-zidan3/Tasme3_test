package com.iqraa.core.align

import com.iqraa.core.align.model.AsrWord
import com.iqraa.core.align.model.Observation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WeakWindowTest {
    private val fatiha =
        "بسم الله الرحمن الرحيم الحمد لله رب العلمين الرحمن الرحيم ملك يوم الدين اياك نعبد واياك نستعين اهدنا الصرط المستقيم"
            .split(" ")

    private fun tracker(
        words: List<String>,
        config: TrackerConfig = TrackerConfig(),
    ) = RecitationTrackerImpl().apply {
        reset(words.mapIndexed { i, text -> ExpectedWord(i, 1, 1, text) }, config)
    }

    private fun window(
        words: List<String>,
        start: Long = 0,
        final: Boolean = true,
    ) = Observation(
        words.mapIndexed { i, text -> AsrWord(text, start + i * 400, start + i * 400 + 300) },
        start,
        start + words.size * 400,
        final,
        "test",
    )

    @Test
    fun `Fatiha w12 cannot lock out the first iyyaka`() {
        val tracker = tracker(fatiha)
        // Synthetic prefix and recovery around the exact w12 fragment from the phone.
        tracker.onObservation(window(fatiha.take(13)))
        assertEquals(13, tracker.pointerPublic())
        val fragment = Observation(listOf(AsrWord("ادن", 17460, 18539)), 17400, 18100, true, "test")
        val result = tracker.onObservation(fragment)
        assertEquals(13, result.pointer)
        assertEquals(12, tracker.anchoredIdxAtOrBefore(19000))
        for (i in 13..16) {
            assertEquals(WordState.PENDING, result.states[i])
            assertEquals(0, tracker.absenceIndependentCount(i))
        }
        assertEquals(WordState.CLOSE, result.states[17])
        val next = tracker.onObservation(window(listOf("اياك"), 19000))
        assertEquals(WordState.CORRECT, next.states[13])
        tracker.onObservation(window(fatiha.drop(14), 20000))
        assertEquals(20, tracker.summary().correct)
        assertEquals(0, tracker.summary().missed)
    }

    @Test
    fun `two junk words matching ahead neither jump nor vote for absence`() {
        val tracker = tracker(fatiha.drop(13))
        for (final in listOf(false, true)) {
            val result = tracker.onObservation(window(listOf("ادن", "الصر"), final = final))
            assertEquals(0, result.pointer)
            assertEquals(0, tracker.anchorCount())
            for (i in 0..3) {
                assertEquals(WordState.PENDING, result.states[i])
                assertEquals(0, tracker.absenceIndependentCount(i))
            }
            assertEquals(WordState.CLOSE, result.states[4])
            assertEquals(WordState.CLOSE, result.states[5])
        }
    }

    @Test
    fun `weak progress stops at the first gap even with another weak match beyond it`() {
        val tracker = tracker(listOf("اهدنا", "الصرط", "هو", "المستقيم"), TrackerConfig(gapMissed = 0.1))
        val result = tracker.onObservation(window(listOf("اهدا", "الصر", "المستقي")))
        assertEquals(2, result.pointer)
        assertEquals(0, tracker.anchorCount())
        assertEquals(0, tracker.absenceIndependentCount(2))
        assertEquals(WordState.PENDING, result.states[2])
        assertEquals(WordState.CLOSE, result.states[3])
    }

    @Test
    fun `a merge below threshold cannot jump but equality restores strong window behavior`() {
        val words = listOf("رب", "اهدنا")
        val split = window(listOf("اه", "دا"))
        val weak = tracker(words)
        assertEquals(0, weak.onObservation(split).pointer)
        assertEquals(0, weak.anchorCount())
        assertEquals(WordState.CLOSE, weak.snapshot().states[1])
        val strong = tracker(words, TrackerConfig(tauCorrect = sim("اهدا", "اهدنا")))
        assertEquals(2, strong.onObservation(split).pointer)
        assertEquals(1, strong.anchorCount())
        assertEquals(1, strong.absenceIndependentCount(0))
    }

    @Test
    fun `a weak window may overlap past words but must start progress at the pointer`() {
        val tracker = tracker(listOf("اهدنا", "الصرط", "المستقيم"))
        tracker.onObservation(window(listOf("اهدنا")))
        val next = tracker.onObservation(window(listOf("اهدا", "الصر"), 1000))
        assertEquals(2, next.pointer)
        assertEquals(1, tracker.anchorCount())
        assertEquals(0, tracker.anchoredIdxAtOrBefore(2000))
        assertEquals(WordState.CORRECT, next.states[0])
        assertEquals(WordState.CLOSE, next.states[1])
        assertEquals(WordState.PENDING, next.states[2])
    }

    @Test
    fun `a single strong match still licenses the entire mixed span`() {
        val tracker = tracker(listOf("رب", "اهدنا", "الصرط"))
        val result = tracker.onObservation(window(listOf("اهدنا", "الصر")))
        assertEquals(3, result.pointer)
        assertEquals(2, tracker.anchorCount())
        assertEquals(1, tracker.absenceIndependentCount(0))
        assertEquals(WordState.CORRECT, result.states[1])
        assertEquals(WordState.CLOSE, result.states[2])
    }
}
