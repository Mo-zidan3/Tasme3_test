package com.iqraa.feature.recite

import com.iqraa.core.align.WordState
import com.iqraa.core.align.model.AsrWord
import com.iqraa.core.align.model.Observation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * The text-only diagnostics log (Mo's phone-test aid, 2027-01-01): every window the
 * recognizer produced and every word-state change, last session only, size-capped,
 * exported through the share sheet. Format is pinned HERE so the log Mo reads from his
 * phone stays stable — no audio, no PCM, nothing beyond the recognizer's own output.
 */
class SessionDiagnosticsLogTest {
    private val log = SessionDiagnosticsLog()

    @Test
    fun `no session captured yet - a plain placeholder line, never a crash`() {
        assertEquals("no session captured yet", log.text())
    }

    @Test
    fun `windows state changes hints and the end line are all recorded`() {
        log.sessionStart(
            surah = 1,
            fromAyah = 1,
            toAyah = 7,
            mode = "tasmee",
            preset = "CONSERVATIVE",
            modelId = "quran-asr-small",
            modelRev = "0c2744b",
        )
        log.window(
            Observation(
                words =
                    listOf(
                        AsrWord(text = "بسم", startMs = 4360, endMs = 4700),
                        AsrWord(text = "الله", startMs = 4750, endMs = 5100),
                    ),
                windowStartMs = 4300,
                windowEndMs = 6100,
                isFinal = true,
                modelRev = "0c2744b",
            ),
        )
        log.window(
            Observation(
                words = listOf(AsrWord(text = "قل", startMs = null, endMs = null)),
                windowStartMs = 6100,
                windowEndMs = 7300,
                isFinal = false,
                modelRev = "0c2744b",
            ),
        )
        log.stateChange(6, "ٱلصِّرَٰطَ", WordState.PENDING, WordState.CLOSE)
        log.hint(7, "ٱلضَّآلِّينَ")
        log.sessionEnd(correct = 24, close = 3, wrong = 0, missed = 2, hinted = 1, extra = 0, saved = true)

        val text = log.text()
        assertTrue("surah=1 from=1 to=7 mode=tasmee preset=CONSERVATIVE model=quran-asr-small rev=0c2744b" in text)
        assertTrue("w 1 kind=final 4300..6100 words=[بسم 4360-4700 | الله 4750-5100]" in text)
        assertTrue("w 2 kind=partial 6100..7300 words=[قل ~]" in text)
        assertTrue("s #6 \"ٱلصِّرَٰطَ\" PENDING→CLOSE" in text)
        assertTrue("hint #7 \"ٱلضَّآلِّينَ\"" in text)
        assertTrue("correct=24 close=3 wrong=0 missed=2 hinted=1 extra=0 saved=true" in text)
    }

    @Test
    fun `a new session start clears the previous log - last session only`() {
        log.sessionStart(112, 1, 4, "follow", "BALANCED", "quran-asr-tiny", "r1")
        log.stateChange(0, "old", WordState.PENDING, WordState.CORRECT)
        assertTrue("old" in log.text())
        log.sessionStart(1, 1, 7, "tasmee", "CONSERVATIVE", "quran-asr-small", "r2")
        val text = log.text()
        assertFalse("old" in text, "the previous session's lines must be gone")
        assertTrue("surah=112" !in text)
        assertTrue("surah=1 from=1 to=7 mode=tasmee" in text)
    }

    @Test
    fun `size cap keeps the header and the recent lines, drops the oldest whole lines`() {
        log.sessionStart(1, 1, 7, "tasmee", "CONSERVATIVE", "quran-asr-small", "r1")
        repeat(CAP_LOOP) { i ->
            log.window(
                Observation(
                    words = listOf(AsrWord(text = "w$i", startMs = 0, endMs = 40)),
                    windowStartMs = i.toLong(),
                    windowEndMs = i.toLong() + 100,
                    isFinal = false,
                    modelRev = "r1",
                ),
            )
        }
        val text = log.text()
        assertTrue(text.length < CAP_BOUND_CHARS, "bounded by the cap: ${text.length}")
        assertTrue(text.startsWith("=== iqraa diagnostics"), "the header survives every trim")
        assertTrue("w ${CAP_LOOP - 1} " in text, "the most recent window survives")
        assertFalse("w 1 kind" in text, "the oldest windows are dropped by the cap")
    }

    private companion object {
        /** Enough uniform windows to cross the 256k cap (each line ~ 45 chars). */
        const val CAP_LOOP = 8000

        /** Steady state after trims: between the ~192k keep target and the 256k cap + one line. */
        const val CAP_BOUND_CHARS = 260_000
    }
}
