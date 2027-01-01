package com.iqraa.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.iqraa.core.designsystem.QuranText
import com.iqraa.core.quran.ExpectedWords
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.iqraa.core.quran.QuranText as TanzilQuran

/**
 * PR 1 (Mo's phone, English locale, 2027-01-01): the hidden basmala dots rendered at the LEFT
 * end of line 1 and hidden words progressed left-to-right — the Quran paragraph was laid out
 * in the (LTR) locale's direction. This test asserts word POSITIONS inside the laid-out
 * paragraph while the surrounding layout is explicitly LTR:
 *  - the paragraph resolves RTL;
 *  - within every line, each word sits to the RIGHT of the word that follows it;
 *  - the first word starts at the RIGHT edge of its line.
 * Al-Fatihah 1:1–2 comes from the committed Tanzil asset (never retyped).
 */
@RunWith(AndroidJUnit4::class)
class QuranTextRtlInstrumentedTest {
    @get:Rule
    val compose = createComposeRule()

    /** Al-Fatihah 1:1–2 display words from the committed asset. */
    private val display: List<String> =
        ExpectedWords
            .forRange(TanzilQuran.load().filter { it.surah == 1 && it.ayah in 1..2 }, 1, 1, 2)
            .map { it.display }

    @Test
    fun followAlong_wordsAreLaidOutRightToLeft_insideAnLtrLayout() {
        assertEquals(8, display.size)
        assertRightToLeft(display)
    }

    @Test
    fun tasmee_hiddenPlaceholdersComeFirstFromTheRight_insideAnLtrLayout() {
        // the basmala (first four words) hidden — exactly what Mo saw on his phone
        val shown = display.mapIndexed { i, w -> if (i < 4) PLACEHOLDER else w }
        val layout = assertRightToLeft(shown)
        // the four placeholders occupy the RIGHT end of line 1, the revealed words continue leftwards
        val text = layout.layoutInput.text.text
        val placeholderRight = layout.getBoundingBox(text.indexOf(PLACEHOLDER)).right
        val firstRevealedLeft = layout.getBoundingBox(text.indexOf(display[4])).left
        assertTrue(
            "hidden words must start at the right, before the revealed words (got $placeholderRight vs $firstRevealedLeft)",
            placeholderRight > firstRevealedLeft,
        )
    }

    /** Lays [words] out through the production [QuranText] inside a forced-LTR parent and
     *  asserts the RTL ordering; returns the paragraph's [TextLayoutResult]. */
    private fun assertRightToLeft(words: List<String>): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        compose.setContent {
            // An English-locale device lays the app out LTR — reproduce that explicitly.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                QuranText(
                    words = words,
                    states = List(words.size) { null },
                    modifier = Modifier.fillMaxWidth().testTag(QURAN_TAG),
                    onTextLayout = { results += it },
                )
            }
        }
        compose.waitForIdle()
        val layout = results.last()
        assertEquals("the Quran paragraph must resolve RTL", ResolvedTextDirection.Rtl, layout.getParagraphDirection(0))

        // words are joined by single spaces with no state spans → offsets are exact
        val starts = words.runningFold(0) { acc, w -> acc + w.length + 1 }.dropLast(1)
        val boxes = starts.map { layout.getBoundingBox(it) }
        val lines = starts.map { layout.getLineForOffset(it) }
        for (i in 0 until words.lastIndex) {
            if (lines[i] != lines[i + 1]) continue
            assertTrue(
                "word $i (${words[i]}) must sit to the RIGHT of word ${i + 1} (${words[i + 1]}); " +
                    "left edges ${boxes[i].left} vs ${boxes[i + 1].left}",
                boxes[i].left > boxes[i + 1].right,
            )
        }
        val firstLineRight = layout.getLineRight(lines.first())
        assertTrue(
            "the first word must begin at the RIGHT edge of its line (${boxes.first().right} vs $firstLineRight)",
            firstLineRight - boxes.first().right < EDGE_TOLERANCE_PX,
        )
        return layout
    }

    private companion object {
        const val QURAN_TAG = "quran_text_under_test"
        const val PLACEHOLDER = "•••"
        const val EDGE_TOLERANCE_PX = 2f
    }
}
