package com.iqraa.feature.recite

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iqraa.core.align.WordState
import com.iqraa.core.data.SessionRepository
import com.iqraa.core.data.db.SessionEntity
import com.iqraa.core.data.db.WordFlagEntity
import com.iqraa.core.quran.ExpectedWords
import com.iqraa.core.quran.QuranText
import com.iqraa.core.quran.SurahNames
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** The persisted §9.6 summary as stored (§15) — counts only, no audio/transcripts. */
data class SummaryData(
    val correct: Int,
    val y: Int,
    val close: Int,
    val wrong: Int,
    val missed: Int,
    val hinted: Int,
    val extra: Int,
)

sealed interface SummaryUiState {
    data object Loading : SummaryUiState

    data class Loaded(
        val data: SummaryData,
        val flagged: List<FlaggedWord>,
    ) : SummaryUiState
}

/**
 * V-048 (issue #11): the summary screen's state — loads the persisted session row + word
 * flags from Room (which is also the proof the history write happened). The §9.6 flagged
 * rows (WRONG+MISSED+CLOSE, D-028 b — every word that stayed hidden is listed) are
 * tappable in the screen — the tap reveals the word's state explanation (Phase-4).
 *
 * PR 1: each flagged row now carries the WORD itself (Uthmani, re-derived from the committed
 * Tanzil asset for the session's range — §15 stores no text by design), its surah name and
 * ayah, so the list no longer reads "1:1 · Not recited" three times without the word.
 */
@HiltViewModel
class SummaryViewModel
    @Inject
    constructor(
        private val sessions: SessionRepository,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val sessionId: Long = savedStateHandle.get<Long>("sessionId") ?: 0L

        private val _state = MutableStateFlow<SummaryUiState>(SummaryUiState.Loading)
        val state: StateFlow<SummaryUiState> = _state.asStateFlow()

        init {
            viewModelScope.launch {
                val row = sessions.sessionById(sessionId)
                if (row == null) {
                    _state.value = SummaryUiState.Loaded(SummaryData(0, 0, 0, 0, 0, 0, 0), emptyList())
                } else {
                    val flags = sessions.wordFlagsFor(sessionId)
                    val y = row.countsCorrect + row.countsClose + row.countsWrong + row.countsMissed
                    _state.value =
                        SummaryUiState.Loaded(
                            SummaryData(
                                correct = row.countsCorrect,
                                y = y,
                                close = row.countsClose,
                                wrong = row.countsWrong,
                                missed = row.countsMissed,
                                hinted = row.countsHinted,
                                extra = row.countsExtra,
                            ),
                            flaggedWords(row, flags),
                        )
                }
            }
        }

        /**
         * The flagged words for [row]: text and surah name are looked up from the app's own
         * Quran assets (never stored per session). `globalWordIndex` is the position in the
         * SAME range-derived list the recite screen tracked, so the lookup is exact.
         */
        private suspend fun flaggedWords(
            row: SessionEntity,
            flags: List<WordFlagEntity>,
        ): List<FlaggedWord> {
            val surahName =
                withContext(Dispatchers.IO) {
                    SurahNames
                        .load()
                        .firstOrNull { it.number == row.surah }
                        ?.name
                        .orEmpty()
                }
            val entries =
                withContext(Dispatchers.IO) {
                    ExpectedWords.forRange(
                        QuranText.load().filter { it.surah == row.surah && it.ayah in row.fromAyah..row.toAyah },
                        row.surah,
                        row.fromAyah,
                        row.toAyah,
                    )
                }
            return flags.map { flag ->
                FlaggedWord(
                    id = flag.globalWordIndex,
                    surah = flag.surah,
                    ayah = flag.ayah,
                    text = entries.getOrNull(flag.globalWordIndex)?.display.orEmpty(),
                    surahName = surahName,
                    state = WordState.valueOf(flag.state),
                )
            }
        }
    }
