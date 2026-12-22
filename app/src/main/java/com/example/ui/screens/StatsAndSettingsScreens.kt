package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.GameCategory
import com.example.ui.AppStrings
import com.example.ui.GameUiState
import com.example.ui.components.GameBackground
import com.example.ui.components.GameTopBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import com.example.ui.theme.LimeSuccess
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardHigh
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TealMint
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletGlow
import java.util.Locale

@Composable
fun StatsScreen(
    state: GameUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.settings.language
    val stats = state.stats
    val bestCat = stats.bestCategory
    val avgFormatted = String.format(Locale.US, "%.1f", stats.averagePointsPerQuestion)

    GameBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            GameTopBar(title = "📊 ${AppStrings.statsTitle(lang)}", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        emoji = "🏆",
                        label = AppStrings.bestScore(lang),
                        value = "${stats.highScore}",
                        accent = AmberGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        emoji = "✨",
                        label = if (lang == AppLanguage.AR) "مجموع النقاط" else "Total Points",
                        value = "${stats.totalScore}",
                        accent = TealMint,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        emoji = "🎮",
                        label = if (lang == AppLanguage.AR) "عدد الجولات" else "Questions",
                        value = "${stats.questionsPlayed}",
                        accent = VioletGlow,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        emoji = "✅",
                        label = if (lang == AppLanguage.AR) "إجابات صحيحة" else "Correct",
                        value = "${stats.correctAnswers}",
                        accent = LimeSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        emoji = "📈",
                        label = if (lang == AppLanguage.AR) "متوسط النقاط/سؤال" else "Avg Pts/Q",
                        value = avgFormatted,
                        accent = AmberGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        emoji = "❌",
                        label = if (lang == AppLanguage.AR) "محاولات خاطئة" else "Wrong Tries",
                        value = "${stats.wrongAnswers}",
                        accent = CoralRose,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Best category banner
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, (bestCat?.accent ?: SurfaceOutline).copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(text = bestCat?.emoji ?: "🎯", fontSize = 36.sp)
                        Column {
                            Text(
                                text = if (lang == AppLanguage.AR) "أفضل قسم" else "Best Category",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                            Text(
                                text = bestCat?.title(lang)
                                    ?: if (lang == AppLanguage.AR) "العب جولة لتكتشف!" else "Play a round first!",
                                style = MaterialTheme.typography.titleLarge,
                                color = bestCat?.accent ?: TextSecondary
                            )
                        }
                    }
                }

                // Category performance bars
                Text(
                    text = if (lang == AppLanguage.AR) "أداؤك حسب القسم" else "Performance by Category",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 6.dp)
                )

                val maxPts = stats.perCategory.values.maxOfOrNull { it.points }?.coerceAtLeast(1) ?: 1
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GameCategory.entries.forEach { cat ->
                            val cStat = stats.perCategory[cat.id]
                            val pts = cStat?.points ?: 0
                            val fraction = if (maxPts == 0) 0f else pts.toFloat() / maxPts.toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${cat.emoji} ${cat.title(lang)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "$pts ${AppStrings.pointsUnit(lang)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cat.accent
                                    )
                                }
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                ) {
                                    drawRoundRect(
                                        color = Color(0xFF232E4A),
                                        size = size,
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    if (fraction > 0f) {
                                        drawRoundRect(
                                            color = cat.accent,
                                            size = Size(width = size.width * fraction.coerceIn(0.04f, 1f), height = size.height),
                                            cornerRadius = CornerRadius(8f, 8f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    emoji: String,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        modifier = modifier.border(1.dp, SurfaceOutline, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = emoji, fontSize = 22.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SettingsScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleAmbient: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onResetStats: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.settings.language
    var showResetConfirm by remember { mutableStateOf(false) }

    GameBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 580.dp)
                .align(Alignment.TopCenter)
        ) {
            GameTopBar(title = "⚙️ ${AppStrings.settingsTitle(lang)}", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsToggleRow(
                    emoji = "🔊",
                    title = AppStrings.soundLabel(lang),
                    subtitle = if (lang == AppLanguage.AR) "أصوات خفيفة عند الإجابة والتلميح والفوز" else "Soft chimes for guesses, hints & wins",
                    checked = state.settings.soundEnabled,
                    onCheckedChange = onToggleSound,
                    testTag = "settings_sound_switch"
                )

                SettingsToggleRow(
                    emoji = "🎵",
                    title = AppStrings.ambientLabel(lang),
                    subtitle = if (lang == AppLanguage.AR) "موسيقى هادئة جدًا في الخلفية" else "Gentle background pad tones",
                    checked = state.settings.ambientEnabled,
                    onCheckedChange = onToggleAmbient,
                    testTag = "settings_ambient_switch"
                )

                // Language picker
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SurfaceOutline, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "🌍 ${AppStrings.languageLabel(lang)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppLanguage.entries.forEach { option ->
                                val selected = state.settings.language == option
                                Surface(
                                    onClick = { onSelectLanguage(option) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) TealMint.copy(alpha = 0.2f) else SurfaceCardHigh,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) TealMint else SurfaceOutline,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .testTag("lang_${option.code}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) TealMint else TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Reset stats
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CoralRose.copy(alpha = 0.1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CoralRose.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .clickable { showResetConfirm = true }
                        .testTag("settings_reset_stats_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "🗑️", fontSize = 22.sp)
                        Column {
                            Text(
                                text = AppStrings.resetStats(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = CoralRose
                            )
                            Text(
                                text = if (lang == AppLanguage.AR) "يمسح كل النقاط والسجلات المحلية" else "Clears all local scores and history",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // About card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SurfaceOutline, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ℹ️ ${AppStrings.aboutGame(lang)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (lang == AppLanguage.AR)
                                "خمنها في 5 — الإصدار 1.0\nلعبة تخمين عربية خفيفة وسريعة تضم 12 قسمًا و${state.totalQuestionsLoaded} سؤالًا فريدًا بـ 5 تلميحات متدرجة. تعمل بالكامل بدون إنترنت في اللعب الفردي والمنافسة المحلية."
                            else
                                "Guess It in 5 — v1.0\nLightweight offline-ready Arabic guessing game with 12 categories and ${state.totalQuestionsLoaded} unique questions with 5 progressive hints.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = SurfaceCard,
            title = { Text(AppStrings.resetConfirmTitle(lang), color = TextPrimary) },
            text = { Text(AppStrings.resetConfirmBody(lang), color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetStats()
                    },
                    modifier = Modifier.testTag("confirm_reset_stats_btn")
                ) {
                    Text(AppStrings.deleteAction(lang), color = CoralRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(AppStrings.cancel(lang), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    emoji: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceOutline, RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = emoji, fontSize = 22.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TextOnAccent,
                    checkedTrackColor = TealMint,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SurfaceCardHigh
                ),
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
