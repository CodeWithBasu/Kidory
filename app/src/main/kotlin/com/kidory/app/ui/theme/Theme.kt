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
    val accentSecondary: Color,
    val dividerSubtle: Color,
    val successMint: Color,
    val isDark: Boolean,
)

fun ReadingTheme.toPalette(): KidoryPalette = when (this) {
    ReadingTheme.DAYLIGHT -> KidoryPalette(
        // Exact warm cream & deep burgundy palette from the user's reference Home UI
        surfaceBase = Color(0xFFFAF5EE),
        surfaceCard = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFF2EAE0),
        textPrimary = Color(0xFF281216),
        textSecondary = Color(0xFF6E5C57),
        accentPrimary = Color(0xFF5D1320),
        accentSecondary = Color(0xFF7B4837),
        dividerSubtle = Color(0x18281216),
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
        accentSecondary = Color(0xFFC96F53),
        dividerSubtle = Color(0x1AF4E7D3),
        successMint = Color(0xFF74C69D),
        isDark = true,
    )
    ReadingTheme.OLED -> KidoryPalette(
        surfaceBase = Color(0xFF000000),
        surfaceCard = Color(0xFF0D0D11),
        surfaceElevated = Color(0xFF17171D),
        textPrimary = Color(0xFFD8D3C8),
        textSecondary = Color(0xFF87827A),
        accentPrimary = Color(0xFF8B9DFF),
        accentSecondary = Color(0xFF5EEAD4),
        dividerSubtle = Color(0x14FFFFFF),
        successMint = Color(0xFF52B788),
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
