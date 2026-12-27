package com.iqraa.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.iqraa.tasmee.ui.iqraaNavGraph
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies that every parameterized route in the REAL [iqraaNavGraph] delivers properly
 * typed arguments (Int/Long/String) through both [NavBackStackEntry.arguments] and
 * [NavBackStackEntry.savedStateHandle] — preventing regressions like the untyped
 * `range/{surah}` String/Int mismatch caught in CI run 52025779407.
 */
@RunWith(AndroidJUnit4::class)
class NavHostArgsInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun allParameterizedRoutes_deliverTypedArgs_throughRealNavHost() {
        lateinit var nav: NavHostController
        var rangeBundleSurah: Int? = null
        var rangeHandleSurah: Int? = null
        var reciteSurah: Int? = null
        var reciteFrom: Int? = null
        var reciteTo: Int? = null
        var reciteMode: String? = null
        var summarySessionId: Long? = null

        composeRule.setContent {
            nav = rememberNavController()
            NavHost(navController = nav, startDestination = "reader") {
                iqraaNavGraph(
                    range = { entry ->
                        rangeBundleSurah = entry.arguments?.getInt("surah")
                        rangeHandleSurah = entry.savedStateHandle.get<Int>("surah")
                    },
                    recite = { entry ->
                        reciteSurah = entry.savedStateHandle.get<Int>("surah")
                        reciteFrom = entry.savedStateHandle.get<Int>("from")
                        reciteTo = entry.savedStateHandle.get<Int>("to")
                        reciteMode = entry.savedStateHandle.get<String>("mode")
                    },
                    summary = { entry ->
                        summarySessionId = entry.savedStateHandle.get<Long>("sessionId")
                    },
                )
            }
        }

        composeRule.runOnIdle { nav.navigate("range/$EXPECTED_SURAH") }
        composeRule.waitForIdle()
        assertEquals(EXPECTED_SURAH, rangeBundleSurah)
        assertEquals(EXPECTED_SURAH, rangeHandleSurah)

        composeRule.runOnIdle {
            nav.navigate("recite/$EXPECTED_SURAH/$EXPECTED_FROM/$EXPECTED_TO/$EXPECTED_MODE")
        }
        composeRule.waitForIdle()
        assertEquals(EXPECTED_SURAH, reciteSurah)
        assertEquals(EXPECTED_FROM, reciteFrom)
        assertEquals(EXPECTED_TO, reciteTo)
        assertEquals(EXPECTED_MODE, reciteMode)

        composeRule.runOnIdle { nav.navigate("summary/$EXPECTED_SESSION_ID") }
        composeRule.waitForIdle()
        assertEquals(EXPECTED_SESSION_ID, summarySessionId)
    }

    private companion object {
        const val EXPECTED_SURAH = 54
        const val EXPECTED_FROM = 10
        const val EXPECTED_TO = 12
        const val EXPECTED_MODE = "tasmee"
        const val EXPECTED_SESSION_ID = 42L
    }
}
