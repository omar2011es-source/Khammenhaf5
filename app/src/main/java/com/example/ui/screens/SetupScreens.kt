package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Difficulty
import com.example.data.GameCategory
import com.example.ui.AppStrings
import com.example.ui.GameUiState
import com.example.ui.components.DifficultySelectorRow
import com.example.ui.components.GameBackground
import com.example.ui.components.GameTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.theme.AmberGold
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
fun SinglePlayerSetupScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onSelectCategory: (GameCategory?) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectRounds: (Int) -> Unit,
    onStart: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.settings.language
    val selectedCat = state.setupCategory

    GameBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            GameTopBar(title = "👤 ${AppStrings.singlePlayer(lang)}", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Selected category preview banner
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            (selectedCat?.accent ?: TealMint).copy(alpha = 0.5f),
                            RoundedCornerShape(22.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background((selectedCat?.accent ?: TealMint).copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = selectedCat?.emoji ?: "🎲", fontSize = 30.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedCat?.title(lang) ?: AppStrings.allCategories(lang),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = AppStrings.questionsCount(
                                    lang,
                                    if (selectedCat != null) state.categoryCounts[selectedCat] ?: 100
                                    else state.totalQuestionsLoaded
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = selectedCat?.accent ?: TealMint
                            )
                        }
                    }
                }

                // Category quick picker strip
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = AppStrings.categories(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryChip(
                            label = "🎲 ${if (lang == AppLanguage.AR) "الكل" else "All"}",
                            selected = selectedCat == null,
                            onClick = { onSelectCategory(null) }
                        )
                        GameCategory.entries.forEach { cat ->
                            CategoryChip(
                                label = "${cat.emoji} ${cat.title(lang)}",
                                selected = selectedCat == cat,
                                onClick = { onSelectCategory(cat) }
                            )
                        }
                    }
                }

                // Difficulty selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = AppStrings.difficulty(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    DifficultySelectorRow(
                        selected = state.setupDifficulty,
                        language = lang,
                        onSelect = onSelectDifficulty
                    )
                    if (state.setupDifficulty == Difficulty.EXPERT) {
                        Text(
                            text = if (lang == AppLanguage.AR) "🔥 في مستوى الخبير النقاط تتضاعف: 10 / 8 / 6 / 4 / 2" else "🔥 Expert doubles points: 10 / 8 / 6 / 4 / 2",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberGold
                        )
                    }
                }

                // Rounds count selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = AppStrings.roundsCount(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 20, 30).forEach { count ->
                            NumberOptionButton(
                                label = "$count",
                                selected = state.setupRounds == count,
                                accent = TealMint,
                                onClick = { onSelectRounds(count) },
                                modifier = Modifier.weight(1f),
                                testTag = "rounds_$count"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                PrimaryActionButton(
                    text = AppStrings.startMatch(lang),
                    onClick = onStart,
                    containerColor = TealMint,
                    contentColor = TextOnAccent,
                    testTag = "single_start_match_btn"
                )
            }
        }
    }
}

@Composable
fun LocalMultiplayerSetupScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onPlayerCountChange: (Int) -> Unit,
    onPlayerNameChange: (Int, String) -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onSelectCategory: (GameCategory?) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectRounds: (Int) -> Unit,
    onStart: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.settings.language

    GameBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            GameTopBar(title = "👥 ${AppStrings.localMulti(lang)}", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Player count (unlimited)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = AppStrings.playersCount(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, SurfaceOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onPlayerCountChange(state.setupPlayerCount - 1) },
                                enabled = state.setupPlayerCount > 2,
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = SurfaceCardHigh,
                                    contentColor = AmberGold,
                                    disabledContainerColor = SurfaceCardHigh.copy(alpha = 0.4f),
                                    disabledContentColor = TextMuted
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_count_minus")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = AppStrings.removePlayer(lang)
                                )
                            }

                            val countLabel = if (lang == AppLanguage.AR) {
                                when {
                                    state.setupPlayerCount == 2 -> "لاعبان (2)"
                                    state.setupPlayerCount in 3..10 -> "${state.setupPlayerCount} لاعبين"
                                    else -> "${state.setupPlayerCount} لاعب"
                                }
                            } else {
                                "${state.setupPlayerCount} Players"
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = countLabel,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberGold
                                )
                                Text(
                                    text = if (lang == AppLanguage.AR) "بلا حد أقصى" else "Unlimited",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }

                            IconButton(
                                onClick = onAddPlayer,
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = AmberGold.copy(alpha = 0.18f),
                                    contentColor = AmberGold
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_count_plus")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = AppStrings.addPlayer(lang)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2, 3, 4, 6, 8, 10).forEach { count ->
                            NumberOptionButton(
                                label = "$count",
                                selected = state.setupPlayerCount == count,
                                accent = AmberGold,
                                onClick = { onPlayerCountChange(count) },
                                modifier = Modifier.widthIn(min = 56.dp),
                                testTag = "players_$count"
                            )
                        }
                    }
                }

                // Player names
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0 until state.setupPlayerCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = state.setupPlayerNames.getOrNull(i).orEmpty(),
                                onValueChange = { onPlayerNameChange(i, it) },
                                label = { Text(AppStrings.playerNameLabel(lang, i + 1)) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AmberGold,
                                    unfocusedBorderColor = SurfaceOutline,
                                    focusedLabelColor = AmberGold,
                                    unfocusedLabelColor = TextMuted,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = AmberGold,
                                    focusedContainerColor = SurfaceCard,
                                    unfocusedContainerColor = SurfaceCard
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_name_input_$i")
                            )
                            if (state.setupPlayerCount > 2) {
                                IconButton(
                                    onClick = { onRemovePlayer(i) },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = SurfaceCard,
                                        contentColor = TextSecondary
                                    ),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("remove_player_$i")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = AppStrings.removePlayer(lang)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onAddPlayer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AmberGold.copy(alpha = 0.1f),
                            contentColor = AmberGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("add_player_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = AppStrings.addPlayer(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Category selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = AppStrings.categories(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryChip(
                            label = "🎲 ${if (lang == AppLanguage.AR) "كل الأقسام" else "All Mix"}",
                            selected = state.setupCategory == null,
                            onClick = { onSelectCategory(null) }
                        )
                        GameCategory.entries.forEach { cat ->
                            CategoryChip(
                                label = "${cat.emoji} ${cat.title(lang)}",
                                selected = state.setupCategory == cat,
                                onClick = { onSelectCategory(cat) }
                            )
                        }
                    }
                }

                // Rounds per player
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = AppStrings.roundsPerPlayer(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(3, 5, 7, 10, 15).forEach { count ->
                            NumberOptionButton(
                                label = "$count",
                                selected = state.setupRounds == count,
                                accent = AmberGold,
                                onClick = { onSelectRounds(count) },
                                modifier = Modifier.weight(1f),
                                testTag = "multi_rounds_$count"
                            )
                        }
                    }
                }

                // Difficulty
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = AppStrings.difficulty(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    DifficultySelectorRow(
                        selected = state.setupDifficulty,
                        language = lang,
                        onSelect = onSelectDifficulty
                    )
                }
            }

            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                PrimaryActionButton(
                    text = AppStrings.startMatch(lang),
                    onClick = onStart,
                    containerColor = AmberGold,
                    contentColor = TextOnAccent,
                    testTag = "local_start_match_btn"
                )
            }
        }
    }
}

@Composable
fun OnlineLobbyScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onGoLocalMulti: () -> Unit,
    onGoSinglePlayer: () -> Unit
) {
    BackHandler(onBack = onBack)
    GameBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            GameTopBar(title = "🌐 ${AppStrings.onlineMulti(language)}", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(VioletGlow.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = VioletGlow,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Text(
                    text = if (language == AppLanguage.AR)
                        "اللعب الأونلاين محتاج تفعيل السيرفر أولًا"
                    else
                        "Online rooms need a cloud backend",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (language == AppLanguage.AR)
                        "بما إن إعداد Firebase متفعلش، جهّزنا لك البنية البرمجية الكاملة لنظام الغرف والكود والتحقق من الإجابات على السيرفر، وتقدر دلوقتي تلعب منافسة محلية أو فردي بدون إنترنت بالكامل."
                    else
                        "Because Firebase setup was declined, online rooms are paused. The repository contract and server-side anti-cheat room models are ready to wire up anytime. Meanwhile, Local Multiplayer and Single Player work 100% offline.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SurfaceOutline, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.AR) "البنية الجاهزة في المشروع:" else "Ready Architecture:",
                            style = MaterialTheme.typography.titleSmall,
                            color = VioletGlow
                        )
                        ArchitectureBullet(
                            if (language == AppLanguage.AR) "• واجهة OnlineMultiplayerRepository لإنشاء والانضمام للغرف بكود"
                            else "• OnlineMultiplayerRepository for room creation & code joining"
                        )
                        ArchitectureBullet(
                            if (language == AppLanguage.AR) "• مزامنة الأدوار والتلميحات والنقاط في الوقت الحقيقي"
                            else "• Real-time turn, hint, and score synchronization models"
                        )
                        ArchitectureBullet(
                            if (language == AppLanguage.AR) "• منع الغش: الإجابة السرية لا تُرسل للجهاز قبل نهاية الجولة"
                            else "• Anti-cheat: secret answers stay server-side until round end"
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                PrimaryActionButton(
                    text = "👥 ${AppStrings.localMulti(language)}",
                    onClick = onGoLocalMulti,
                    containerColor = AmberGold,
                    contentColor = TextOnAccent,
                    testTag = "online_switch_local_btn"
                )
                PrimaryActionButton(
                    text = "👤 ${AppStrings.singlePlayer(language)}",
                    onClick = onGoSinglePlayer,
                    containerColor = TealMint,
                    contentColor = TextOnAccent,
                    testTag = "online_switch_single_btn"
                )
            }
        }
    }
}

@Composable
private fun ArchitectureBullet(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) TealMint.copy(alpha = 0.22f) else SurfaceCard,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) TealMint else SurfaceOutline,
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) TealMint else TextSecondary
            )
        }
    }
}

@Composable
private fun NumberOptionButton(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else SurfaceCard,
        modifier = modifier
            .heightIn(min = 50.dp)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else SurfaceOutline,
                shape = RoundedCornerShape(14.dp)
            )
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else TextSecondary,
                maxLines = 1
            )
        }
    }
}
