package com.iqraa.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

/**
 * The Quran text style shared by every Quran paragraph/word in the app (§10, PR 1).
 *
 * The Quran is read right-to-left regardless of the UI locale. On an English-locale phone
 * Compose lays the paragraph out LTR, so neutral runs (the tasmee' placeholders) are ordered
 * left-to-right at the LEFT end of the line (Mo's phone, 2027-01-01). The paragraph direction
 * is therefore FORCED to RTL here, independent of [LocalLayoutDirection] — the text itself is
 * never modified (§7.1).
 */
val QuranTextStyle: TextStyle =
    TextStyle(
        textDirection = TextDirection.Rtl,
        fontFamily = FontFamily.Default,
        fontSize = 24.sp,
        lineHeight = 44.sp,
    )

/** The bundled Amiri Quran is shared by the reader and the summary. */
@Composable
fun quranFontFamily(): FontFamily {
    val assets = LocalContext.current.assets
    return remember(assets) { FontFamily(Font("fonts/AmiriQuran.ttf", assets)) }
}

/**
 * §10 Quran text rendering: Amiri Quran (OFL, D-006 asset) per-word styled by §10.2 state
 * encoding — color + glyph/underline decoration + label, NEVER color-only.
 *
 * Layout direction is forced to RTL for the Quran text only (see [QuranTextStyle]); the
 * surrounding screen keeps the app's own layout direction.
 */
@Suppress("FunctionName") // Compose convention: composables are PascalCase
@Composable
fun QuranText(
    words: List<String>,
    states: List<FeedbackEncoding?>,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily? = null,
    textAlign: TextAlign = TextAlign.Right,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    require(words.size == states.size) { "words/states size mismatch" }
    // T9: adapt to the active surface BEFORE building spans (AA contrast on dark too)
    val scale = LocalQuranFontScale.current
    val adaptedStates = states.map { s -> s?.adapted() }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = annotatedQuran(words, adaptedStates),
            modifier = modifier,
            style =
                QuranTextStyle.copy(
                    fontFamily = fontFamily ?: quranFontFamily(),
                    fontSize = QuranTextStyle.fontSize * scale,
                    lineHeight = QuranTextStyle.lineHeight * scale,
                ),
            textAlign = textAlign,
            onTextLayout = onTextLayout,
        )
    }
}

/** Build the annotated per-word string: state spans carry BOTH color and decoration. */
private fun annotatedQuran(
    words: List<String>,
    states: List<FeedbackEncoding?>,
): AnnotatedString =
    buildAnnotatedString {
        words.forEachIndexed { i, w ->
            val enc = states.getOrNull(i)
            if (enc == null) {
                append(w)
            } else {
                withStyle(
                    SpanStyle(
                        color = enc.color,
                        textDecoration = enc.decoration.textDecoration(),
                    ),
                ) {
                    append(enc.decorate(w))
                }
            }
            if (i != words.lastIndex) append(' ')
        }
    }

/** The glyph/decoration half of the encoding (§10.2: never color-only). */
private fun FeedbackEncoding.decorate(word: String): String =
    when (decoration) {
        FeedbackEncoding.Decoration.CHECK -> "$word✓"

        FeedbackEncoding.Decoration.TILDE -> "$word≈"

        FeedbackEncoding.Decoration.DOTTED_UNDERLINE -> word

        // underline comes via textDecoration
        FeedbackEncoding.Decoration.OUTLINE -> word

        FeedbackEncoding.Decoration.BOX -> word
    }

private fun FeedbackEncoding.Decoration.textDecoration(): androidx.compose.ui.text.style.TextDecoration? =
    when (this) {
        FeedbackEncoding.Decoration.DOTTED_UNDERLINE -> androidx.compose.ui.text.style.TextDecoration.Underline
        else -> null
    }
