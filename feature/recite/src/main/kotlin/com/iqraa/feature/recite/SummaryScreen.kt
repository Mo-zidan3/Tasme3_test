package com.iqraa.feature.recite

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqraa.core.align.AccuracyGate
import com.iqraa.core.align.WordState
import com.iqraa.core.designsystem.FeedbackEncoding
import com.iqraa.core.designsystem.QuranTextStyle
import com.iqraa.core.designsystem.quranFontFamily

/**
 * T8/V-048: the §9.6 Summary — «صحيحة: X من Y» headline (X = CORRECT only; Y = expected −
 * HINTED − optional basmala, computed by the caller), CLOSE reported separately,
 * per-state counts, and the TAPPABLE flagged-words list (§3 F5, §15 WordFlagEntity rows —
 * WRONG + MISSED + CLOSE per D-028 b, so every word that stayed hidden is listed).
 * PR 1: every flagged row shows the WORD (Uthmani, forced RTL), its surah name + ayah and a
 * localized state label; tapping it explains the state in plain language.
 * §13.4: rendered through the SHARED AccuracyGate — while the accuracy gate is unmet WRONG
 * shows as CLOSE here exactly as on the recite screen; stored §15 data is never rewritten.
 * No audio, no transcripts — counts and flags only.
 */
@Suppress("FunctionName") // Compose convention: composables are PascalCase
@Composable
fun SummaryScreen(
    correct: Int,
    y: Int,
    close: Int,
    wrong: Int,
    missed: Int,
    hinted: Int,
    extra: Int,
    flaggedWords: List<FlaggedWord>,
    modifier: Modifier = Modifier,
) {
    val expanded = remember { mutableStateMapOf<Int, Boolean>() }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(all = 20.dp),
        verticalArrangement = Arrangement.spacedBy(space = 12.dp),
    ) {
        Text(
            text = stringResource(R.string.summary_headline_fmt, correct, y),
            style = MaterialTheme.typography.headlineMedium,
        )
        // §13.4: while the accuracy gate is unmet the summary never renders WRONG — stored
        // wrong words are counted and shown as CLOSE here; §15 keeps the real numbers.
        val (closeShown, wrongShown) = AccuracyGate.displayedCounts(close, wrong)
        Row(horizontalArrangement = Arrangement.spacedBy(space = 12.dp)) {
            Text(
                text = stringResource(R.string.summary_close_fmt, closeShown),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(stringResource(R.string.summary_missed_fmt, missed), style = MaterialTheme.typography.bodyLarge)
            if (wrongShown > 0) {
                Text(
                    text = stringResource(R.string.summary_wrong_fmt, wrongShown),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(space = 12.dp)) {
            Text(stringResource(R.string.summary_hinted_fmt, hinted), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.summary_extra_fmt, extra), style = MaterialTheme.typography.bodyLarge)
        }
        HorizontalDivider()
        Text(stringResource(R.string.summary_title), style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(space = 16.dp)) {
            items(flaggedWords, key = { it.id }) { w ->
                FlaggedWordCard(
                    word = w,
                    expanded = expanded[w.id] == true,
                    onToggle = { expanded[w.id] = !(expanded[w.id] ?: false) },
                )
            }
        }
    }
}

/** One flagged word: the word, where it is, its state — and a plain explanation on tap. */
@Suppress("FunctionName") // Compose convention: composables are PascalCase
@Composable
private fun FlaggedWordCard(
    word: FlaggedWord,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val enc = word.encoding()
    val stateLabel = stringResource(word.state.labelRes())
    val location = stringResource(R.string.flagged_location_fmt, word.surahName, word.ayah)
    val cardDescription = stringResource(R.string.flagged_card_description, word.text, location, stateLabel)
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .semantics { contentDescription = cardDescription },
    ) {
        Column(Modifier.padding(all = 12.dp)) {
            Text(
                text = word.text,
                style = QuranTextStyle.copy(fontFamily = quranFontFamily(), fontSize = 24.sp, lineHeight = 44.sp),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(location, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${enc.glyph} $stateLabel",
                color = enc.color,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (expanded) {
                Text(
                    text = stringResource(word.state.explanationRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

/** One flagged word (mirrors §15 WordFlagEntity plus the Quran text looked up for display). */
data class FlaggedWord(
    val surah: Int,
    val ayah: Int,
    val text: String,
    val state: WordState,
    /** position in the session's range-derived word list — the row identity */
    val id: Int = 0,
    val surahName: String = "",
)

/**
 * §10.2 encoding for a flagged word — color + glyph + label, never color-only.
 * §13.4: gated through [AccuracyGate] — a stored WRONG flag renders CLOSE while the
 * accuracy gate is unmet (the same gate the recite screen renders through).
 */
internal fun FlaggedWord.encoding(): FeedbackEncoding =
    when (AccuracyGate.displayed(state)) {
        WordState.CORRECT -> FeedbackEncoding.CORRECT
        WordState.CLOSE -> FeedbackEncoding.CLOSE
        WordState.WRONG -> FeedbackEncoding.WRONG
        WordState.MISSED -> FeedbackEncoding.MISSED
        WordState.HINTED -> FeedbackEncoding.HINTED
        WordState.EXTRA -> FeedbackEncoding.CLOSE
        WordState.PENDING -> FeedbackEncoding.MISSED
    }

/**
 * §10.2 localized state label (Arabic primary, English secondary — resources, never
 * hardcoded). §13.4: gated through [AccuracyGate] — WRONG labels CLOSE while unmet.
 */
internal fun WordState.labelRes(): Int =
    when (AccuracyGate.displayed(this)) {
        WordState.CORRECT -> R.string.state_correct
        WordState.CLOSE -> R.string.state_close
        WordState.WRONG -> R.string.state_wrong
        WordState.MISSED -> R.string.state_missed
        WordState.HINTED -> R.string.state_hinted
        WordState.EXTRA -> R.string.state_close
        WordState.PENDING -> R.string.state_missed
    }

/**
 * Plain-language explanation of a state, shown when a flagged word is tapped.
 * §13.4: gated through [AccuracyGate] — WRONG explains CLOSE while unmet.
 */
internal fun WordState.explanationRes(): Int =
    when (AccuracyGate.displayed(this)) {
        WordState.CORRECT -> R.string.explain_correct
        WordState.CLOSE -> R.string.explain_close
        WordState.WRONG -> R.string.explain_wrong
        WordState.MISSED -> R.string.explain_missed
        WordState.HINTED -> R.string.explain_hinted
        WordState.EXTRA -> R.string.explain_close
        WordState.PENDING -> R.string.explain_missed
    }
