package com.iqraa.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * §10/§10.2 feedback colors — the ONLY place word-state colors are defined.
 * Colors are paired with shapes+glyphs at the call site (FeedbackEncoding): NEVER color-only.
 */
object FeedbackColors {
    // LIGHT-surface palette (T9): shades darkened to pass WCAG AA (>= 4.5:1) on the light
    // surface — COMPUTED in ContrastTest (was 0xFF1B8A3F green @4.42 and 0xFFB26A00 amber
    // @4.24). Dark surfaces use the DARK variants via [FeedbackEncoding.adapted] — a static
    // palette cannot pass AA on both surfaces.
    val correct = Color(0xFF146C34) // green + check glyph — AA 6.4 on light
    val close = Color(0xFF8F5500) // amber + tilde glyph — AA 6.0 on light
    val wrong = Color(0xFFB3261E) // red + DOTTED UNDERLINE (shape, not color alone) — AA 6.6
    val missed = Color(0xFF5F6368) // grey outline — AA 6.0 on light
    val hinted = Color(0xFF1A56DB) // blue outline — AA 6.1 on light
}

/** DARK-surface variants (T9 WCAG AA, ratios computed in ContrastTest). */
object DarkFeedbackColors {
    val correct = Color(0xFF7BD88F) // AA 10.6 on dark
    val close = Color(0xFFE8A33D) // AA 8.6 on dark
    val wrong = Color(0xFFFF8A80) // AA 8.1 on dark
    val missed = Color(0xFFBDC1C6) // AA 9.9 on dark
    val hinted = Color(0xFF9ECBFF) // AA 11.0 on dark
}

/**
 * §10.2 feedback encoding: every state pairs color + SHAPE/GLYPH + localized label.
 * The [glyph] and [decoration] fields are load-bearing: color-only feedback is forbidden.
 */
data class FeedbackEncoding(
    val color: Color,
    val glyph: String,
    val decoration: Decoration,
    val labelAr: String,
    val labelEn: String,
) {
    enum class Decoration { CHECK, TILDE, DOTTED_UNDERLINE, OUTLINE, BOX }

    companion object {
        val CORRECT =
            FeedbackEncoding(
                FeedbackColors.correct,
                "✓",
                Decoration.CHECK,
                "صحيحة",
                "Correct",
            )
        val CLOSE =
            FeedbackEncoding(
                FeedbackColors.close,
                "≈",
                Decoration.TILDE,
                "غير مؤكدة",
                "Unconfirmed",
            )
        val WRONG =
            FeedbackEncoding(
                FeedbackColors.wrong,
                "…",
                Decoration.DOTTED_UNDERLINE,
                "راجع هذه الكلمة",
                "Please review this word",
            )
        val MISSED =
            FeedbackEncoding(
                FeedbackColors.missed,
                "◌",
                Decoration.OUTLINE,
                "لم تُقرأ",
                "Not recited",
            )
        val HINTED =
            FeedbackEncoding(
                FeedbackColors.hinted,
                "؟",
                Decoration.BOX,
                "تلميح",
                "Hint",
            )
    }

    /**
     * T9: dark-mode adaptation — the §10.2 palette must pass WCAG AA on the ACTIVE surface;
     * call at composition time (before building text spans) and render with the result.
     */
    @androidx.compose.runtime.Composable
    fun adapted(darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme()): FeedbackEncoding =
        if (!darkTheme) {
            this
        } else {
            val dark =
                when (decoration) {
                    Decoration.CHECK -> DarkFeedbackColors.correct
                    Decoration.TILDE -> DarkFeedbackColors.close
                    Decoration.DOTTED_UNDERLINE -> DarkFeedbackColors.wrong
                    Decoration.OUTLINE -> DarkFeedbackColors.missed
                    Decoration.BOX -> DarkFeedbackColors.hinted
                }
            copy(color = dark)
        }
}

/** Font scale bounds (§10.4 accessibility: 0.8×–2.0×). */
object FontScale {
    const val MIN = 0.8f
    const val MAX = 2.0f
    const val DEFAULT = 1.0f
}

/** Local override consumed by QuranText so user fontScale applies inside the reader. */
val LocalQuranFontScale = staticCompositionLocalOf { FontScale.DEFAULT }

internal val LightScheme: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF006451),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFC1F1DF),
        onPrimaryContainer = Color(0xFF00392D),
        secondary = Color(0xFF46645B),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDBEEE6),
        onSecondaryContainer = Color(0xFF123D32),
        tertiary = Color(0xFF795615),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFF8F9F5),
        onBackground = Color(0xFF17241F),
        surface = Color(0xFFF8F9F5),
        onSurface = Color(0xFF17241F),
        surfaceVariant = Color(0xFFE3EBE5),
        onSurfaceVariant = Color(0xFF40504A),
        surfaceContainer = Color(0xFFEEF2ED),
        surfaceContainerLow = Color(0xFFF3F6F1),
        surfaceContainerHigh = Color(0xFFE8EEE8),
        surfaceContainerHighest = Color(0xFFE3EBE5),
        outline = Color(0xFF697B73),
    )

internal val DarkScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFF91DEC4),
        onPrimary = Color(0xFF00382D),
        primaryContainer = Color(0xFF004F40),
        onPrimaryContainer = Color(0xFFC1F1DF),
        secondary = Color(0xFFB0CEC2),
        onSecondary = Color(0xFF18372E),
        secondaryContainer = Color(0xFF27493E),
        onSecondaryContainer = Color(0xFFDBEEE6),
        tertiary = Color(0xFFEFC47C),
        onTertiary = Color(0xFF402C00),
        background = Color(0xFF101B17),
        onBackground = Color(0xFFE4EFE8),
        surface = Color(0xFF101B17),
        onSurface = Color(0xFFE4EFE8),
        surfaceVariant = Color(0xFF33423C),
        onSurfaceVariant = Color(0xFFBFCDC6),
        surfaceContainer = Color(0xFF1A2923),
        surfaceContainerLow = Color(0xFF16241E),
        surfaceContainerHigh = Color(0xFF23322C),
        surfaceContainerHighest = Color(0xFF2B3B34),
        outline = Color(0xFF899B92),
    )

private val UiFont =
    FontFamily(
        Font(R.font.ibm_plex_sans_arabic_regular),
        Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    )

private val IqraaTypography =
    Typography().run {
        copy(
            displayLarge = displayLarge.copy(fontFamily = UiFont),
            displayMedium = displayMedium.copy(fontFamily = UiFont),
            displaySmall = displaySmall.copy(fontFamily = UiFont),
            headlineLarge = headlineLarge.copy(fontFamily = UiFont, fontWeight = FontWeight.SemiBold),
            headlineMedium = headlineMedium.copy(fontFamily = UiFont, fontWeight = FontWeight.SemiBold),
            headlineSmall = headlineSmall.copy(fontFamily = UiFont, fontWeight = FontWeight.SemiBold),
            titleLarge = titleLarge.copy(fontFamily = UiFont, fontWeight = FontWeight.SemiBold),
            titleMedium = titleMedium.copy(fontFamily = UiFont, fontWeight = FontWeight.SemiBold),
            titleSmall = titleSmall.copy(fontFamily = UiFont, fontWeight = FontWeight.SemiBold),
            bodyLarge = bodyLarge.copy(fontFamily = UiFont),
            bodyMedium = bodyMedium.copy(fontFamily = UiFont),
            bodySmall = bodySmall.copy(fontFamily = UiFont),
            labelLarge = labelLarge.copy(fontFamily = UiFont, fontWeight = FontWeight.SemiBold),
            labelMedium = labelMedium.copy(fontFamily = UiFont, fontWeight = FontWeight.SemiBold),
            labelSmall = labelSmall.copy(fontFamily = UiFont, fontWeight = FontWeight.SemiBold),
        )
    }

/** §10 Material 3 theme with dark mode + RTL support (LayoutDirection flows from locale). */
@Suppress("FunctionName") // Compose convention: composables are PascalCase
@Composable
fun IqraaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: Float = FontScale.DEFAULT,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalQuranFontScale provides fontScale.coerceIn(FontScale.MIN, FontScale.MAX)) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = IqraaTypography,
            content = content,
        )
    }
}
