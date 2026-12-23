package com.kidory.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kidory.app.ui.theme.KidoryThemeTokens

enum class TopTab(val label: String, val icon: ImageVector) {
    HOME("Home", KidoryIcons.Home),
    EXPLORE("Explore", KidoryIcons.Explore),
    AUDIO("Audio", KidoryIcons.Audio),
    LIBRARY("Library", KidoryIcons.Library),
}

/**
 * Cinema-inspired bottom bar with elevated coral-amber center Play/Read action button
 * matching the user's reference layout.
 */
@Composable
fun KidoryBottomBar(
    selectedTab: TopTab,
    onSelect: (TopTab) -> Unit,
    modifier: Modifier = Modifier,
    onCenterAction: (() -> Unit)? = null,
) {
    val palette = KidoryThemeTokens.palette
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            color = palette.surfaceCard.copy(alpha = 0.98f),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
                HorizontalDivider(color = palette.dividerSubtle, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NavBarItem(TopTab.HOME, selectedTab == TopTab.HOME, { onSelect(TopTab.HOME) }, Modifier.weight(1f))
                    NavBarItem(TopTab.EXPLORE, selectedTab == TopTab.EXPLORE, { onSelect(TopTab.EXPLORE) }, Modifier.weight(1f))
                    Spacer(Modifier.weight(1.05f))
                    NavBarItem(TopTab.AUDIO, selectedTab == TopTab.AUDIO, { onSelect(TopTab.AUDIO) }, Modifier.weight(1f))
                    NavBarItem(TopTab.LIBRARY, selectedTab == TopTab.LIBRARY, { onSelect(TopTab.LIBRARY) }, Modifier.weight(1f))
                }
            }
        }

        // Elevated circular gradient hero Read button centered above bar
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .offset(y = (-14).dp)
                .size(62.dp)
                .background(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFF6B6B), Color(0xFFE83E45))),
                    shape = CircleShape,
                )
                .clickable { onCenterAction?.invoke() ?: onSelect(TopTab.HOME) },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = KidoryIcons.Play,
                    contentDescription = "Quick Read",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Read",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun NavBarItem(
    tab: TopTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = KidoryThemeTokens.palette
    val tint = if (selected) palette.textPrimary else palette.textSecondary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 6.dp),
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(21.dp),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = tint,
        )
    }
}
