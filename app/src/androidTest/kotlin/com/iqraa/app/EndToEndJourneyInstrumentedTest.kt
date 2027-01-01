package com.iqraa.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.iqraa.core.data.SessionRepository
import com.iqraa.tasmee.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * FIX §5 (issue #11): the full §10.1 journey through the REAL MainActivity on the CI
 * emulator — grant → reader (real list) → tap الفاتحة → range picker → start recitation →
 * words render → end → PR 1 (D-025): a session with no recognised word is NEVER saved —
 * the plain «No recitation captured» message with Go back → reader; the History tab
 * shows the EMPTY state (the "0 of N" rows Mo saw on his phone are gone).
 *
 * HONEST LIMIT (emulator): the virtual mic yields silence, so word STATES cannot change
 * live here — that half is proven by RecitationFlowInstrumentedTest (real fixture audio
 * through the same assembly, which also proves a RESULT-ful session IS persisted to §15
 * and read back) and stays Mo's H1–H4 hardware steps (docs/PHONE_TEST.md).
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class EndToEndJourneyInstrumentedTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // grant BEFORE the activity launches (run 45977626337): MainViewModel reads the
    // RECORD_AUDIO state in init — with the old order the activity started first and saw
    // granted=false → onboarding card → the assertDoesNotExist below failed.
    @get:Rule(order = 1)
    val micPermission: GrantPermissionRule = GrantPermissionRule.grant(android.Manifest.permission.RECORD_AUDIO)

    @get:Rule(order = 2)
    val activityRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var sessions: SessionRepository

    @Test
    fun fullJourney_grantToRangeToReciteToSummaryToHistory() {
        hiltRule.inject()
        runBlocking { sessions.deleteAll() }

        // 1. permission granted → NO onboarding card; the reader shows the real list
        activityRule.onNodeWithText(ONBOARDING_ALLOW).assertDoesNotExist()
        activityRule.waitUntil(TIMEOUT_MS) {
            activityRule.onAllNodesWithText(FATIHA_ROW).fetchSemanticsNodes().isNotEmpty()
        }

        // 2. tap الفاتحة → the §10.1 range picker
        activityRule.onNodeWithText(FATIHA_ROW).performClick()
        activityRule.waitUntil(TIMEOUT_MS) {
            activityRule.onAllNodesWithText(RANGE_TITLE).fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithText("الفاتحة").assertExists()

        // 3. start the recitation (defaults: full surah, follow-along)
        activityRule.onNodeWithText(START).performClick()

        // 4. the recite screen renders the expected words after model load (Preparing → live)
        activityRule.waitUntil(LONG_TIMEOUT_MS) {
            activityRule.onAllNodesWithText(FIRST_WORD, substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // 5. end the session → PR 1 (D-025): a session without any recognised word is
        //    NEVER saved — the plain empty-session message appears, NOT a "0 of N" summary
        activityRule.onNodeWithText(END).performClick()
        activityRule.waitUntil(TIMEOUT_MS) {
            activityRule.onAllNodesWithText(EMPTY_TITLE).fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(
            "the old empty-summary screen must not appear (D-025: never save empty sessions)",
            activityRule.onAllNodesWithText(SUMMARY_ZERO, substring = true).fetchSemanticsNodes().isEmpty(),
        )

        // 6. Go back → the reader; the History tab shows the EMPTY state (§15: nothing persisted)
        activityRule.onNodeWithText(GO_BACK).performClick()
        activityRule.waitUntil(TIMEOUT_MS) {
            activityRule.onAllNodesWithText(FATIHA_ROW).fetchSemanticsNodes().isNotEmpty()
        }
        activityRule.onNodeWithText(HISTORY_TAB).performClick()
        activityRule.waitUntil(TIMEOUT_MS) {
            activityRule.onAllNodesWithText(HISTORY_EMPTY).fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(
            "no empty session row may be written to history (D-025)",
            activityRule.onAllNodesWithText("1:1–7").fetchSemanticsNodes().isEmpty(),
        )
    }

    private companion object {
        const val TIMEOUT_MS = 30_000L
        const val LONG_TIMEOUT_MS = 120_000L
        const val ONBOARDING_ALLOW = "Allow microphone and continue"
        const val FATIHA_ROW = "1. الفاتحة"
        const val RANGE_TITLE = "Choose the ayah range"
        const val START = "Start recitation"
        const val FIRST_WORD = "بِسْمِ"
        const val END = "End session"
        const val SUMMARY_ZERO = "Correct: 0 of"
        const val EMPTY_TITLE = "No recitation captured"
        const val GO_BACK = "Go back"
        const val HISTORY_EMPTY = "No sessions yet. Recite something first."
        const val HISTORY_TAB = "History"
    }
}
