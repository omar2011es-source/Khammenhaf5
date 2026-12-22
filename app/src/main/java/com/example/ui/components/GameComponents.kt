package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Difficulty
import com.example.data.GameCategory
import com.example.ui.AppStrings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardHigh
import com.example.ui.theme.SurfaceNavy
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TealMint
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GameBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(MidnightBg, Color(0xFF10172A), MidnightDeep)
            )
        ),
        content = content
    )
}

@Composable
fun GameTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("top_bar_back")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )
        if (trailing != null) trailing()
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = TealMint,
    contentColor: Color = TextOnAccent,
    enabled: Boolean = true,
    testTag: String = "primary_button"
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        color = if (enabled) containerColor else SurfaceCardHigh,
        contentColor = if (enabled) contentColor else TextMuted,
        shadowElevation = if (enabled) 4.dp else 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PointsFiveMeter(
    hintsShown: Int,
    multiplier: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (step in 1..5) {
            val pts = (6 - step) * multiplier
            val isUsed = step < hintsShown
            val isCurrent = step == hintsShown
            val bgColor by animateColorAsState(
                targetValue = when {
                    isCurrent -> AmberGold
                    isUsed -> SurfaceCardHigh
                    else -> SurfaceNavy
                },
                label = "step_bg_$step"
            )
            val borderColor by animateColorAsState(
                targetValue = when {
                    isCurrent -> AmberGold
                    isUsed -> Color.Transparent
                    else -> SurfaceOutline
                },
                label = "step_border_$step"
            )
            val barHeight by animateDpAsState(
                targetValue = if (isCurrent) 40.dp else 32.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "step_h_$step"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(barHeight)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor)
                    .border(1.5.dp, borderColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isUsed) "✕" else "$pts",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = when {
                        isCurrent -> TextOnAccent
                        isUsed -> TextMuted
                        else -> TextSecondary
                    }
                )
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: GameCategory,
    questionCount: Int,
    language: AppLanguage,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) category.accent else SurfaceOutline,
        label = "cat_border"
    )
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) SurfaceCardHigh else SurfaceCard,
        modifier = modifier
            .fillMaxWidth()
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("category_${category.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(category.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = category.emoji, fontSize = 24.sp)
            }
            Text(
                text = category.title(language),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = category.accent.copy(alpha = 0.14f)
            ) {
                Text(
                    text = AppStrings.questionsCount(language, questionCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = category.accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun DifficultySelectorRow(
    selected: Difficulty,
    language: AppLanguage,
    onSelect: (Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Difficulty.entries.forEach { diff ->
            val active = diff == selected
            val accent = when (diff) {
                Difficulty.ALL -> TealMint
                Difficulty.EASY -> Color(0xFF4ADE80)
                Difficulty.MEDIUM -> AmberGold
                Difficulty.HARD -> CoralRose
                Difficulty.EXPERT -> Color(0xFFFB923C)
            }
            Surface(
                onClick = { onSelect(diff) },
                shape = RoundedCornerShape(14.dp),
                color = if (active) accent.copy(alpha = 0.2f) else SurfaceCard,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .border(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) accent else SurfaceOutline,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .testTag("diff_${diff.id}")
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = diff.emoji, fontSize = 14.sp)
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = diff.label(language),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (active) accent else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
