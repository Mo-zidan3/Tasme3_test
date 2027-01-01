package com.iqraa.tasmee

import android.content.res.Configuration
import android.os.Bundle
import android.view.ContextThemeWrapper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iqraa.core.data.settings.SettingsRepository
import com.iqraa.core.designsystem.IqraaTheme
import com.iqraa.feature.recite.SessionDiagnosticsLog
import com.iqraa.tasmee.ui.AppRoot
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

/**
 * T6e/V-048: Home + navigation per §10.1 — the wired shell (AppRoot): reader → range →
 * recite → summary → history → settings → about, startDestination COMPUTED (onboarding
 * once). Phase 3's skeleton (emptyList reader + Text() placeholders) is gone (issue #11).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var diagnosticsLog: SessionDiagnosticsLog

    @Inject
    lateinit var settings: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Resolve the saved preference before showing any screen, including onboarding.
            val saved by settings.language.collectAsStateWithLifecycle(initialValue = null)
            val language = saved ?: return@setContent
            val system = LocalConfiguration.current
            val localized =
                remember(language, system) {
                    val localeOverride = Configuration().apply { setLocale(Locale.forLanguageTag(language)) }
                    // Keep the Activity in the context chain for Hilt, dialogs and intents.
                    ContextThemeWrapper(this@MainActivity, 0).apply { applyOverrideConfiguration(localeOverride) }
                }
            val direction = if (language == SettingsRepository.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(
                LocalContext provides localized,
                LocalConfiguration provides localized.resources.configuration,
                LocalLayoutDirection provides direction,
            ) {
                IqraaTheme {
                    AppRoot(diagnosticsLog = diagnosticsLog)
                }
            }
        }
    }
}
