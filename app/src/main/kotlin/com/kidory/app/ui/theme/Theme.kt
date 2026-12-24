package com.kidory.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.ReadingTheme

/**
 * Curated literary design tokens matching the warm cream & deep burgundy Readwell UI
 * while preserving Obsidian, Sepia, and Starlight OLED reader themes.
 */
@Immutable
data class KidoryPalette(
    val surfaceBase: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentPrimary: Color,
    val onAccent: Color,
    val accentSecondary: Color,
    val dividerSubtle: Color,
    val successMint: Color,
    val isDark: Boolean,
)

fun ReadingTheme.toPalette(): KidoryPalette = when (this) {
    ReadingTheme.DAYLIGHT -> KidoryPalette(
        // Clean pure white light mode when device Dark Mode is OFF
        surfaceBase = Color(0xFFFFFFFF),
        surfaceCard = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFF3F0EC),
        textPrimary = Color(0xFF1A1012),
        textSecondary = Color(0xFF675A57),
        accentPrimary = Color(0xFF5D1320),
        onAccent = Color(0xFFFFFFFF),
        accentSecondary = Color(0xFF7B4837),
        dividerSubtle = Color(0x161A1012),
        successMint = Color(0xFF2F6F4E),
        isDark = false,
    )
    ReadingTheme.OBSIDIAN -> KidoryPalette(
        surfaceBase = Color(0xFF0B0A10),
        surfaceCard = Color(0xFF15131E),
        surfaceElevated = Color(0xFF201D2C),
        textPrimary = Color(0xFFF5F2EB),
        textSecondary = Color(0xFFABA5B8),
        accentPrimary = Color(0xFFF5B041),
        onAccent = Color(0xFF14110D),
        accentSecondary = Color(0xFFFF7685),
        dividerSubtle = Color(0x1AFFFFFF),
        successMint = Color(0xFF34D399),
        isDark = true,
    )
    ReadingTheme.SEPIA -> KidoryPalette(
        surfaceBase = Color(0xFF1E1712),
        surfaceCard = Color(0xFF2B211A),
        surfaceElevated = Color(0xFF382B22),
        textPrimary = Color(0xFFF4E7D3),
        textSecondary = Color(0xFFBDA88E),
        accentPrimary = Color(0xFFE08E45),
        onAccent = Color(0xFF14110D),
        accentSecondary = Color(0xFFC96F53),
        dividerSubtle = Color(0x1AF4E7D3),
        successMint = Color(0xFF74C69D),
        isDark = true,
    )
    ReadingTheme.OLED -> KidoryPalette(
        // True AMOLED black dark mode when device Dark Mode is ON
        surfaceBase = Color(0xFF000000),
        surfaceCard = Color(0xFF0A0A0C),
        surfaceElevated = Color(0xFF141418),
        textPrimary = Color(0xFFF5F2EE),
        textSecondary = Color(0xFF9A9590),
        accentPrimary = Color(0xFFE05A66),
        onAccent = Color(0xFF14110D),
        accentSecondary = Color(0xFFF5B041),
        dividerSubtle = Color(0x1AFFFFFF),
        successMint = Color(0xFF4ADE80),
        isDark = true,
    )
}

fun AgeWorld.accentColors(): Pair<Color, Color> = when (this) {
    AgeWorld.TINY_TALES -> Color(0xFFFFD166) to Color(0xFF73D2DE)
    AgeWorld.WONDER_SHELF -> Color(0xFF2EC4B6) to Color(0xFFFF9F1C)
    AgeWorld.MYTHIC_EPICS -> Color(0xFFF4A261) to Color(0xFF9E2A2B)
    AgeWorld.AFTER_DARK -> Color(0xFFF5B041) to Color(0xFF6D597A)
}

val LocalKidoryPalette = staticCompositionLocalOf { ReadingTheme.DAYLIGHT.toPalette() }

object KidoryThemeTokens {
    val palette: KidoryPalette
        @Composable get() = LocalKidoryPalette.current
}

@Composable
fun KidoryTheme(
    readingTheme: ReadingTheme = ReadingTheme.DAYLIGHT,
    content: @Composable () -> Unit,
) {
    val p = readingTheme.toPalette()
    val colorScheme = if (p.isDark) {
        darkColorScheme(
            primary = p.accentPrimary,
            onPrimary = Color(0xFF120F0A),
            secondary = p.accentSecondary,
            onSecondary = Color(0xFF120F0A),
            tertiary = p.successMint,
            background = p.surfaceBase,
            onBackground = p.textPrimary,
            surface = p.surfaceCard,
            onSurface = p.textPrimary,
            surfaceVariant = p.surfaceElevated,
            onSurfaceVariant = p.textSecondary,
            outline = p.dividerSubtle,
        )
    } else {
        lightColorScheme(
            primary = p.accentPrimary,
            onPrimary = Color.White,
            secondary = p.accentSecondary,
            onSecondary = Color.White,
            tertiary = p.successMint,
            background = p.surfaceBase,
            onBackground = p.textPrimary,
            surface = p.surfaceCard,
            onSurface = p.textPrimary,
            surfaceVariant = p.surfaceElevated,
            onSurfaceVariant = p.textSecondary,
            outline = p.dividerSubtle,
        )
    }

    CompositionLocalProvider(LocalKidoryPalette provides p) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KidoryTypography,
            content = content,
        )
    }
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFF724937)): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)
