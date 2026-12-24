package com.kidory.app.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.AmbientGlowPulse
import com.kidory.app.ui.components.tactilePress
import com.kidory.app.ui.theme.KidoryThemeTokens
import com.kidory.app.ui.theme.accentColors

/**
 * Neutral first-launch Age World & Language selector (zero forced login).
 * Matches Kidory spec section 5.1 and Google Play Families Policy.
 */
@Composable
fun OnboardingScreen(
    onComplete: (world: AgeWorld, languages: Set<StoryLanguage>, activeLang: StoryLanguage) -> Unit,
    onSkip: () -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    var selectedWorld by remember { mutableStateOf(AgeWorld.MYTHIC_EPICS) }
    var selectedLanguages by remember { mutableStateOf(setOf(StoryLanguage.EN, StoryLanguage.HI)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.surfaceBase)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSkip) {
                Text("Skip", color = palette.textSecondary, style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(Modifier.height(10.dp))

        // Lantern emblem with Mozi-style ambient glow pulse
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(92.dp)) {
            AmbientGlowPulse(color = palette.accentPrimary, radiusDp = 46.dp)
            Canvas(modifier = Modifier.size(68.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(palette.accentPrimary.copy(alpha = 0.20f), size.minDimension * 0.50f, c)
                drawCircle(palette.accentPrimary.copy(alpha = 0.42f), size.minDimension * 0.32f, c)
                drawCircle(palette.accentPrimary, size.minDimension * 0.16f, c)
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Kidory", style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Stories you don't just read — you step inside.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(30.dp))

        Text(
            text = "Who is reading today?",
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        // 2x2 Age World neutral cards
        AgeWorld.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { world ->
                    val selected = world == selectedWorld
                    val (accentA, _) = world.accentColors()
                    Surface(
                        onClick = { selectedWorld = world },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) accentA.copy(alpha = 0.18f) else palette.surfaceCard,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            brush = SolidColor(if (selected) accentA else palette.dividerSubtle),
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = world.label,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) accentA else palette.textPrimary,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Ages ${world.ageRange}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Preferred Languages",
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StoryLanguage.entries.forEach { lang ->
                val selected = lang in selectedLanguages
                Surface(
                    onClick = {
                        selectedLanguages = if (selected && selectedLanguages.size > 1) {
                            selectedLanguages - lang
                        } else {
                            selectedLanguages + lang
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) palette.accentPrimary else palette.surfaceCard,
                    border = BorderStroke(1.dp, SolidColor(if (selected) palette.accentPrimary else palette.dividerSubtle)),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 13.dp)) {
                        Text(
                            text = lang.nativeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else palette.textPrimary,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(34.dp))

        val ctaInteraction = remember { MutableInteractionSource() }
        Button(
            onClick = {
                val active = selectedLanguages.firstOrNull() ?: StoryLanguage.EN
                onComplete(selectedWorld, selectedLanguages, active)
            },
            interactionSource = ctaInteraction,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accentPrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.fillMaxWidth().height(54.dp).tactilePress(ctaInteraction),
        ) {
            Text("Start First Story", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(Modifier.height(12.dp))
    }
}
