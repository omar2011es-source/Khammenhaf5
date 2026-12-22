package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.Difficulty
import com.example.data.GameCategory
import com.example.ui.AppStrings
import com.example.ui.GameUiState
import com.example.ui.components.CategoryCard
import com.example.ui.components.DifficultySelectorRow
import com.example.ui.components.GameBackground
import com.example.ui.components.PrimaryActionButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardHigh
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TealMint
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletGlow

@Composable
fun SplashScreen(
    language: AppLanguage,
    totalQuestions: Int,
    onStart: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val pulse = rememberInfiniteTransition(label = "logo_pulse")
    val glowScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )

    GameBackground(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Atmospheric hero backdrop
            Image(
                painter = painterResource(id = R.drawable.img_hero_spotlight_1797955291130),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .align(Alignment.TopCenter)
                    .alpha(0.55f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, MidnightBg.copy(alpha = 0.65f), MidnightBg)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .widthIn(max = 520.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(12.dp))

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(500)) + scaleIn(initialScale = 0.85f, animationSpec = tween(500))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(132.dp)
                                .scale(glowScale)
                                .clip(RoundedCornerShape(32.dp))
                                .border(2.dp, AmberGold.copy(alpha = 0.55f), RoundedCornerShape(32.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_game_logo_1797955289790),
                                contentDescription = AppStrings.appTitle(language),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.height(28.dp))
                        Text(
                            text = AppStrings.appTitle(language),
                            style = MaterialTheme.typography.displayLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = AppStrings.tagline(language),
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(24.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FeatureBadge(text = if (language == AppLanguage.AR) "12 قسم" else "12 Categories")
                            FeatureBadge(text = if (language == AppLanguage.AR) "$totalQuestions+ سؤال" else "$totalQuestions+ Qs")
                            FeatureBadge(text = if (language == AppLanguage.AR) "بدون نت" else "Offline")
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 5-to-1 mini visual bar
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(5, 4, 3, 2, 1).forEachIndexed { idx, pts ->
                            Surface(
                                shape = CircleShape,
                                color = if (idx == 0) AmberGold else SurfaceCardHigh,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$pts",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (idx == 0) TextOnAccent else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    PrimaryActionButton(
                        text = AppStrings.startPlaying(language),
                        onClick = onStart,
                        containerColor = AmberGold,
                        contentColor = TextOnAccent,
                        testTag = "splash_start_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = SurfaceCard.copy(alpha = 0.9f),
        modifier = Modifier.border(1.dp, SurfaceOutline, RoundedCornerShape(50))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun HomeScreen(
    state: GameUiState,
    onSinglePlayer: () -> Unit,
    onLocalMulti: () -> Unit,
    onOnlineMulti: () -> Unit,
    onCategoryClick: (GameCategory) -> Unit,
    onDifficultyChange: (Difficulty) -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    val lang = state.settings.language
    GameBackground(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${AppStrings.appTitle(lang)} 🎯",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${AppStrings.bestScore(lang)}: ${state.stats.highScore}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenTutorial,
                        modifier = Modifier.testTag("home_tutorial_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = "How to play",
                            tint = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onOpenStats,
                        modifier = Modifier.testTag("home_stats_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = AppStrings.statsTitle(lang),
                            tint = TealMint
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = AppStrings.settingsTitle(lang),
                            tint = TextSecondary
                        )
                    }
                }
            }

            // Primary mode cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeActionCard(
                        emoji = "👤",
                        title = AppStrings.singlePlayer(lang),
                        subtitle = AppStrings.singlePlayerSub(lang),
                        accent = TealMint,
                        onClick = onSinglePlayer,
                        testTag = "mode_single_btn"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactModeCard(
                            emoji = "👥",
                            title = AppStrings.localMulti(lang),
                            subtitle = if (lang == AppLanguage.AR) "2–4 لاعبين" else "2–4 Players",
                            accent = AmberGold,
                            onClick = onLocalMulti,
                            modifier = Modifier.weight(1f),
                            testTag = "mode_local_btn"
                        )
                        CompactModeCard(
                            emoji = "🌐",
                            title = AppStrings.onlineMulti(lang),
                            subtitle = if (lang == AppLanguage.AR) "قريبًا أونلاين" else "Cloud Setup",
                            accent = VioletGlow,
                            onClick = onOnlineMulti,
                            modifier = Modifier.weight(1f),
                            testTag = "mode_online_btn"
                        )
                    }
                }
            }

            // Difficulty selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = AppStrings.difficulty(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        if (state.selectedHomeDifficulty == Difficulty.EXPERT) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AmberGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.AR) "نقاط مضاعفة ×2" else "Double Pts ×2",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    DifficultySelectorRow(
                        selected = state.selectedHomeDifficulty,
                        language = lang,
                        onSelect = onDifficultyChange
                    )
                }
            }

            // Categories header
            item {
                Text(
                    text = AppStrings.categories(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // 12 category cards in 2-column rows
            val rows = GameCategory.entries.chunked(2)
            items(rows.size) { rowIndex ->
                val pair = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { category ->
                        CategoryCard(
                            category = category,
                            questionCount = state.categoryCounts[category] ?: 100,
                            language = lang,
                            onClick = { onCategoryClick(category) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ModeActionCard(
    emoji: String,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SurfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 28.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Surface(
                shape = CircleShape,
                color = accent,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "5",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextOnAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactModeCard(
    emoji: String,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 22.sp)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TutorialDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val lines = if (language == AppLanguage.AR) {
        listOf(
            "1️⃣ لديك 5 تلميحات متدرجة لكل سؤال.",
            "2️⃣ ابدأ بالتلميح الأول (الأصعب).",
            "3️⃣ كلما استخدمت تلميحات أكثر، تقل نقاطك (5 ← 4 ← 3 ← 2 ← 1).",
            "4️⃣ خمّن مبكرًا لتحصل على 5 نقاط كاملة!"
        )
    } else {
        listOf(
            "1️⃣ You get 5 progressive hints per question.",
            "2️⃣ Start with Hint 1 (the hardest clue).",
            "3️⃣ More hints revealed = fewer points (5 → 4 → 3 → 2 → 1).",
            "4️⃣ Guess early to earn all 5 points!"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = AppStrings.tutorialTitle(language),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                lines.forEach { line ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCardHigh
                    ) {
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            PrimaryActionButton(
                text = AppStrings.tutorialGotIt(language),
                onClick = onDismiss,
                containerColor = AmberGold,
                contentColor = TextOnAccent,
                testTag = "tutorial_got_it_btn"
            )
        }
    )
}
