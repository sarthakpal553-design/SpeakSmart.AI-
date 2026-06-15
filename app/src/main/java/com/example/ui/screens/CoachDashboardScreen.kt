package com.example.ui.screens

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.draw.scale
import com.example.data.local.HistorySession
import com.example.ui.viewmodel.CoachViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachDashboardScreen(
    viewModel: CoachViewModel,
    modifier: Modifier = Modifier
) {
    val sessions by viewModel.sessionsList.collectAsState()
    val streak by viewModel.currentStreak.collectAsState()
    val userXP by viewModel.userXP.collectAsState()
    val userLevel by viewModel.userLevel.collectAsState()
    val userName by viewModel.userNameState.collectAsState()
    val userAvatar by viewModel.userAvatarEmojiState.collectAsState()
    val darkModeState by viewModel.darkModeOverride.collectAsState()
    val isDark = darkModeState ?: isSystemInDarkTheme()

    var showQuickLauncher by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Streak & Greeting Header
            item {
                HeaderSection(
                    streak = streak,
                    xp = userXP,
                    level = userLevel,
                    isDark = isDark,
                    userName = userName,
                    userAvatar = userAvatar,
                    onToggleDark = { viewModel.setDarkMode(!isDark) },
                    onLogout = { viewModel.logoutUser() },
                    onNavigateToAdmin = { viewModel.navigateTo(CoachViewModel.AppScreen.AdminConsole) }
                )
            }

            // 2. Performance Stats Sector (Cumulative Scores)
            item {
                StatsSection(sessions = sessions)
            }

            // Streak Tracker section
            item {
                InteractiveStreakTrackerCard(viewModel = viewModel)
            }

            // Daily Dynamic Goal Tracker
            item {
                DailyGoalSection(viewModel = viewModel)
            }

            // Interactive Role-Play Scenarios
            item {
                InteractiveRolePlayModule(viewModel = viewModel)
            }

            // 2a. Daily Training Curriculum
            item {
                DailyCurriculumCard(viewModel = viewModel, sessionsCount = sessions.size)
            }

            // Vocabulary Builder section
            item {
                InteractiveVocabularyBuilderCard(viewModel = viewModel)
            }

            // 2ab. AI Corporate RPG Career Speaking Quests
            item {
                CareerSpeakingQuestsCard(viewModel = viewModel)
            }

            // 2ac. Daily Streak Shield & Fortune Wheel Arena
            item {
                DailyFluencyFortuneCard(viewModel = viewModel)
            }

            // 2ad. Global Peer Arena Leaderboard
            item {
                GlobalPeerLeaderboardCard(viewModel = viewModel)
            }

            // 2b. Grammar Tip of the Day card
            item {
                GrammarTipCard()
            }

            // Daily Fluency Quiz
            item {
                DailyFluencyBoosterCard()
            }

            // Hinglish comparative cheat list
            item {
                HinglishCheatSheet()
            }

            // 2c. AI Pronunciation and Phonics Lab
            item {
                AIPronunciationLabCard(viewModel = viewModel)
            }

            // 3. Conversation Modes Sector
            item {
                Column {
                    Text(
                        text = "Start Speaking Practice",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select a mode below. Your AI Coach is ready to engage with you.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val modes = listOf(
                        ModeItem("Daily English", "Informal friendly dialogue on hobbies & daily routines", Icons.Filled.ChatBubble, Color(0xFF4299E1)),
                        ModeItem("Job Interview", "Simulate standard professional interview questions from top firms", Icons.Filled.Work, Color(0xFF48BB78)),
                        ModeItem("IELTS Speaking", "Formal rigid cue-card and lexical resource test prep", Icons.Filled.School, Color(0xFF9F7AEA)),
                        ModeItem("Travel English", "Situational hotel, airport, and booking roleplays", Icons.Filled.Flight, Color(0xFFED64A6)),
                        ModeItem("Business English", "Office negotiations, briefing clients, and company updates", Icons.Filled.BusinessCenter, Color(0xFFECC94B))
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        modes.forEach { item ->
                            ModeCard(
                                modeItem = item,
                                onStart = { fullModeStr -> viewModel.startNewSession(fullModeStr) }
                            )
                        }
                    }
                }
            }

            // 4. History Sessions Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = "History Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Recent Practiced Sessions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (sessions.isEmpty()) {
                item {
                    EmptySessionsState()
                }
            } else {
                items(sessions, key = { it.id }) { session ->
                    HistorySessionItem(
                        session = session,
                        onSelect = { viewModel.selectHistorySession(session.id) },
                        onDelete = { viewModel.deleteSession(session.id) }
                    )
                }
            }
        }

        // Floating Action Button at bottom-right corner
        androidx.compose.material3.FloatingActionButton(
            onClick = { showQuickLauncher = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("floating_quick_start_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = "Start Speaking Practice"
                )
                Text(
                    text = "Start Practice",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showQuickLauncher) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showQuickLauncher = false }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎙️ Quick-Start Arena",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Choose a focused verbal arena to jump straight into dynamic AI coaching simulation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    var customTopicInput by remember { mutableStateOf("") }
                    val quickTopics = listOf(
                        "Casual Coffee Talk" to "Daily English",
                        "FAANG Tech Mock" to "Job Interview",
                        "Airport Baggage Check" to "Travel English",
                        "IELTS Part 2 Cue-Card" to "IELTS Speaking",
                        "Boardroom Negotiation" to "Business English"
                    )

                    Text(
                        text = "Quick Arenas",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickTopics.forEach { (label, rawMode) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (customTopicInput == rawMode) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    )
                                    .border(
                                        1.dp,
                                        if (customTopicInput == rawMode) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        customTopicInput = rawMode
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (customTopicInput == rawMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Or enter a customized scenario script:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    TextField(
                        value = customTopicInput,
                        onValueChange = { customTopicInput = it },
                        placeholder = { Text("e.g. Discussing global climate policy with CEO...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("custom_topic_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showQuickLauncher = false },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (customTopicInput.isNotBlank()) {
                                    showQuickLauncher = false
                                    viewModel.startNewSession(customTopicInput)
                                }
                            },
                            enabled = customTopicInput.isNotBlank(),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Launch Arena", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(
    streak: Int,
    xp: Int,
    level: Int,
    isDark: Boolean,
    userName: String,
    userAvatar: String,
    onToggleDark: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "AI ENGLISH COACH",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = userAvatar,
                    fontSize = 28.sp
                )
                Text(
                    text = "Namaste, $userName",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "LEVEL $level",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "$xp XP",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )

                // Level Up Threshold tracker (150 XP per lvl)
                val xpInCurrentLvl = xp % 150
                val percentProgress = xpInCurrentLvl.toFloat() / 150f
                val nextLvlTarget = 150 - xpInCurrentLvl

                Text(
                    text = "• ($nextLvlTarget XP to Level-Up)",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Normal
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Admin Console Button
            IconButton(
                onClick = onNavigateToAdmin,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    .size(40.dp)
                    .testTag("admin_console_btn")
            ) {
                Text(text = "🔧", fontSize = 16.sp)
            }

            // Logout Button
            IconButton(
                onClick = onLogout,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f))
                    .size(40.dp)
                    .testTag("logout_action_btn")
            ) {
                Text(text = "🚪", fontSize = 16.sp)
            }

            // Theme Switcher Button
            IconButton(
                onClick = onToggleDark,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle Dark Theme",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Streak Widget Capsule
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("streak_widget"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🔥",
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$streak",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun StatsSection(sessions: List<HistorySession>) {
    // Collect all valid scored sessions
    val sessionsWithScores = sessions.filter { it.avgGrammarScore > 0f }
    
    val avgGrammar = if (sessionsWithScores.isEmpty()) 0f else sessionsWithScores.map { it.avgGrammarScore }.average().toFloat()
    val avgVocab = if (sessionsWithScores.isEmpty()) 0f else sessionsWithScores.map { it.avgVocabularyScore }.average().toFloat()
    val avgFluency = if (sessionsWithScores.isEmpty()) 0f else sessionsWithScores.map { it.avgFluencyScore }.average().toFloat()
    val avgConfidence = if (sessionsWithScores.isEmpty()) 0f else sessionsWithScores.map { it.avgConfidenceScore }.average().toFloat()

    val avgSkillScore = (avgGrammar + avgVocab + avgFluency + avgConfidence) / 4f
    val bandText = when {
        avgSkillScore >= 8.5f -> "IELTS Band 8.5"
        avgSkillScore >= 7.5f -> "IELTS Band 7.5"
        avgSkillScore >= 6.5f -> "IELTS Band 6.5"
        avgSkillScore >= 5.5f -> "IELTS Band 5.5"
        avgSkillScore > 0f -> "IELTS Band 4.5"
        else -> "IELTS Tracker"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Speaking Proficiency",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = bandText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatMetricItem(label = "Grammar", score = avgGrammar)
                VerticalDivider(
                    modifier = Modifier.height(36.dp),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                )
                StatMetricItem(label = "Vocab", score = avgVocab)
                VerticalDivider(
                    modifier = Modifier.height(36.dp),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                )
                StatMetricItem(label = "Fluency", score = avgFluency)
                VerticalDivider(
                    modifier = Modifier.height(36.dp),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                )
                StatMetricItem(label = "Confid.", score = avgConfidence)
            }
        }
    }
}

@Composable
private fun StatMetricItem(label: String, score: Float) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(
            text = if (score > 0f) "%.1f".format(score) else "—",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun GrammarTipCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💡",
                    fontSize = 18.sp
                )
            }
            
            Column {
                Text(
                    text = "Grammar Tip of the Day",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "You often use \"myself\" as a subject. Practice starting with \"I am...\" instead to speak more naturally with native English speakers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

data class ModeItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val colorAccent: Color
)

@Composable
private fun ModeCard(
    modeItem: ModeItem,
    onStart: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("Software Engineer") }

    val careerRoles = listOf(
        "Software Engineer",
        "Customer Service Associate",
        "Data Analyst",
        "Sales & Marketing Manager",
        "Finance Officer"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (modeItem.title == "Job Interview") {
                    isExpanded = !isExpanded
                } else {
                    onStart(modeItem.title)
                }
            }
            .testTag("mode_card_${modeItem.title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(24.dp), // Replicates rounded-3xl from TailWind
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f) // Matches border-[#49454F] in Dark Theme
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp)) // Replicates rounded-xl from HTML
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = modeItem.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(14.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = modeItem.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = modeItem.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Button(
                    onClick = {
                        if (modeItem.title == "Job Interview") {
                            isExpanded = !isExpanded
                        } else {
                            onStart(modeItem.title)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (modeItem.title == "Job Interview" && isExpanded) "Close" else "Practice",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            if (modeItem.title == "Job Interview" && isExpanded) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Select your target career track for mock questions:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    careerRoles.forEach { role ->
                        val isRoleSelected = selectedRole == role
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isRoleSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent)
                                .border(1.dp, if (isRoleSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                .clickable { selectedRole = role }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = role,
                                fontSize = 12.sp,
                                fontWeight = if (isRoleSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isRoleSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (isRoleSelected) {
                                Text(
                                    text = "Selected ➔",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { onStart("Job Interview - $selectedRole") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "Establish Career Interview with AI Coach ➔",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun HistorySessionItem(
    session: HistorySession,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val dateString = DateUtils.getRelativeTimeSpanString(
        session.timestamp,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS,
        DateUtils.FORMAT_ABBREV_RELATIVE
    ).toString()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("history_session_item_${session.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = session.mode,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                if (session.avgGrammarScore > 0f) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Avg Score: %.1f | Vocab: %.1f | Fluency: %.1f".format(
                            session.avgGrammarScore, session.avgVocabularyScore, session.avgFluencyScore
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_session_button_${session.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete Icon",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptySessionsState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No practice sessions yet",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select an option above to trigger your very first conversational English practice session!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

data class FluencyDrill(
    val id: Int,
    val category: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class CheatItem(
    val incorrect: String,
    val correct: String,
    val note: String
)

@Composable
fun DailyFluencyBoosterCard() {
    val drills = remember {
        listOf(
            FluencyDrill(
                id = 1,
                category = "PREPOSITIONS",
                question = "How should you start a meeting discussion about a proposal?",
                options = listOf("Let's discuss the proposal.", "Let's discuss about the proposal."),
                correctIndex = 0,
                explanation = "Avoid adding 'about' after 'discuss'. The verb takes the object directly (e.g. 'discuss the plan')."
            ),
            FluencyDrill(
                id = 2,
                category = "WORKPLACE OFFICE",
                question = "Confirming you will reply to a client email tomorrow:",
                options = listOf("I will revert back tomorrow.", "I will reply tomorrow."),
                correctIndex = 1,
                explanation = "'Revert back' is redundant since revert means returning. 'Reply' is professional, native, and clear."
            ),
            FluencyDrill(
                id = 3,
                category = "GREETINGS & SOCIAL",
                question = "How do you politely ask a foreign client for their name?",
                options = listOf("May I know your good name?", "May I know your name, please?"),
                correctIndex = 1,
                explanation = "'Good name' is a literal translation of 'shubh naam' and is non-standard. Simply use 'your name, please'."
            ),
            FluencyDrill(
                id = 4,
                category = "DAILY LINGO",
                question = "Stating when you completed your college degrees:",
                options = listOf("I graduated from college in 2024.", "I passed out of college in 2024."),
                correctIndex = 0,
                explanation = "In standard English, 'passed out' implies fainting or losing consciousness! Use 'graduated' instead."
            ),
            FluencyDrill(
                id = 5,
                category = "TIME BOUNDS",
                question = "Saying how long you have worked or lived in Delhi:",
                options = listOf("I have lived in Delhi since 10 years.", "I have lived in Delhi for 10 years."),
                correctIndex = 1,
                explanation = "Use 'for' to specify elapsedTime intervals (for 10 years) and 'since' for starting milestones (since 2016)."
            ),
            FluencyDrill(
                id = 6,
                category = "VERB TENSES",
                question = "Concluding that you possess a car or phone:",
                options = listOf("I have a new scooter.", "I am having a new scooter."),
                correctIndex = 0,
                explanation = "Continuous 'having' is incorrect for describing possession. Simply say 'I have a scooter'."
            )
        )
    }

    var currentDrillIndex by remember { mutableStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    val currentDrill = drills[currentDrillIndex]

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.secondary)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = currentDrill.category,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
                
                Text(
                    text = "Drill ${currentDrillIndex + 1} of ${drills.size}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = currentDrill.question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            currentDrill.options.forEachIndexed { idx, option ->
                val isSelected = selectedOptionIndex == idx
                val isCorrect = idx == currentDrill.correctIndex
                val hasAnswered = selectedOptionIndex != null

                val backgroundColor = when {
                    isSelected && isCorrect -> Color(0xFFE6FFFA) // Light Teal
                    isSelected && !isCorrect -> Color(0xFFFFF5F5) // Light red
                    hasAnswered && isCorrect -> Color(0xFFE6FFFA) // reveal correct answer in Teal
                    else -> MaterialTheme.colorScheme.surface
                }

                val borderColor = when {
                    isSelected && isCorrect -> Color(0xFF319795)
                    isSelected && !isCorrect -> Color(0xFFE53E3E)
                    hasAnswered && isCorrect -> Color(0xFF319795).copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
                }

                val contentColor = when {
                    isSelected && isCorrect -> Color(0xFF234E52)
                    isSelected && !isCorrect -> Color(0xFF742A2A)
                    hasAnswered && isCorrect -> Color(0xFF234E52)
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(backgroundColor)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable(enabled = !hasAnswered) {
                            selectedOptionIndex = idx
                        }
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = contentColor,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasAnswered) {
                            if (isCorrect) {
                                Text(text = "✓", color = Color(0xFF319795), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            } else if (isSelected) {
                                Text(text = "✗", color = Color(0xFFE53E3E), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }

            if (selectedOptionIndex != null) {
                Spacer(modifier = Modifier.height(10.dp))
                
                Text(
                    text = currentDrill.explanation,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 17.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                        .padding(10.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        selectedOptionIndex = null
                        currentDrillIndex = (currentDrillIndex + 1) % drills.size
                    },
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Next Drill ➔",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun HinglishCheatSheet() {
    val items = remember {
        listOf(
            CheatItem("✖ My self Amit", "✔ I am Amit / My name is Amit", "reflexive pronouns should not be used as subject identifiers."),
            CheatItem("✖ Discuss about issue", "✔ Let's discuss the issue", "verb 'discuss' doesn't take 'about'. It takes direct object."),
            CheatItem("✖ passed out in 2024", "✔ graduated in 2024", "'Passed out' denotes fainting/unconsciousness in native English!"),
            CheatItem("✖ I will revert back", "✔ I will reply / respond", "'Reverting back' is redundant. Use 'revert' or 'reply' directly."),
            CheatItem("✖ What is your good name?", "✔ May I have your name, please?", "Linguistic translation of polite Hindi 'shubh naam' translates oddly.")
        )
    }

    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🎓", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Hinglish to Fluent Mastery",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Quick comparison of 5 common errors",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    items.forEach { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.incorrect,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC53030), // soft red
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "➔",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = item.correct,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF22543D), // soft green
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.note,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

data class MasterclassDay(
    val dayNum: Int,
    val title: String,
    val strategy: String,
    val keywords: List<String>,
    val mode: String
)

data class MasterclassProgram(
    val index: Int,
    val name: String,
    val icon: String,
    val subtitle: String,
    val description: String,
    val totalDays: Int,
    val durationText: String,
    val days: List<MasterclassDay>
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyCurriculumCard(viewModel: CoachViewModel, sessionsCount: Int) {
    val completedDays by viewModel.completedCurriculumDays.collectAsState()
    val activeProgramIdx by viewModel.activeCurriculumIndex.collectAsState()
    val activeDayNum by viewModel.activeCurriculumDay.collectAsState()

    val programs = remember {
        listOf(
            MasterclassProgram(
                index = 0,
                name = "30-Day Interview Ready",
                icon = "🎯",
                subtitle = "Become interview-ready English speakers in 30 days.",
                description = "Master professional assertiveness, situational frameworks, and spontaneous fluency.",
                totalDays = 30,
                durationText = "30 Days",
                days = listOf(
                    MasterclassDay(1, "Impactful Introduction Pitch", "Deliver a custom structured 60-second introduction pitch highlighting strategic outcomes.", listOf("stellar trajectory", "leveraged competency", "spearheaded initiative"), "Job Interview"),
                    MasterclassDay(2, "Career Trajectory Goals", "Map short and long term career targets without sounding ambiguous.", listOf("compounding expertise", "mutually beneficial", "strategic contributions"), "Job Interview"),
                    MasterclassDay(3, "Critiquing Previous Projects", "Convey major prior achievements using the metric-driven STAR format.", listOf("quantifiable outcome", "mitigated blockers", "pioneered modular standard"), "Job Interview"),
                    MasterclassDay(4, "Strengths & Shortcomings (STAR)", "Refocus self-weaknesses as authentic areas of structural development.", listOf("constructive feedback", "proactive refinement", "feedback-driven growth"), "Job Interview"),
                    MasterclassDay(5, "Daily Project Standups Briefs", "Practice delivering sharp sprint updates under 45 seconds.", listOf("bypassed blockers", "operational alignment", "milestone tracking"), "Business English"),
                    MasterclassDay(6, "Conviction in 'Why This Role?'", "Connect your core experience to organizational purpose beautifully.", listOf("synergy of talents", "cultural alignment", "organizational velocity"), "Job Interview"),
                    MasterclassDay(7, "Impromptu Technical Scenarios", "Develop structured speaking formats for unexpected technical challenges.", listOf("systematic breakdown", "modular diagnostics", "optimal resolution"), "Job Interview"),
                    MasterclassDay(8, "Verbal Conflict Resolution", "Explain previous professional disagreements using calm, data-backed logic.", listOf("de-escalated friction", "objective metrics", "win-win consensus"), "Job Interview"),
                    MasterclassDay(9, "Responding to Live Feedback", "Demonstrate coachability and response to constructive criticism.", listOf("highly feedback-driven", "receptive posture", "focused optimization"), "Job Interview"),
                    MasterclassDay(10, "Directing Morning Scrum Leads", "Command a project update loop, directing team priorities eloquently.", listOf("harnessing team velocity", "milestone delegation", "unblocking flowpath"), "Business English"),
                    MasterclassDay(11, "Owning Mistakes & Failures", "Talk about a previous mistake, showcasing complete ownership and lesson metrics.", listOf("uncompromised accountability", "corrective safeguards", "retrospective analytics"), "Job Interview"),
                    MasterclassDay(12, "Sudden Ambiguity & Scaling", "Describe pivot strategies when project requirements change overnight.", listOf("agile responsiveness", "pivoting strategically", "minimizing project turbulence"), "Job Interview"),
                    MasterclassDay(13, "Cross-Functional Collaboration", "Articulate complex dependencies neatly between mixed departments.", listOf("forging conceptual clarity", "cross-functional alignment", "empathizing with constraints"), "Business English"),
                    MasterclassDay(14, "Task Prioritization Frameworks", "Explain how you manage overlapping severe deadlines.", listOf("Eisenhower priority matrix", "resource allocation", "vocal limits setting"), "Job Interview"),
                    MasterclassDay(15, "Mid-Term Leadership Review", "Summarize core leadership principles and verbal structures mastered.", listOf("holistic alignment", "executing with velocity", "assertive projection"), "Job Interview"),
                    MasterclassDay(16, "Elevating 'Why Hire Me?' Pitch", "Pitch your primary differentiators with high energy and clarity.", listOf("unmatched value-proposition", "catalyzing company targets", "unwavering dedication"), "Job Interview"),
                    MasterclassDay(17, "Compensation & Core Negotiation", "Settle package guidelines matching professional values politely.", listOf("market benchmarks", "compounding results", "mutually sustainable bounds"), "Business English"),
                    MasterclassDay(18, "Polite Dissent with Supervisors", "Disrupt groupthink or bad assumptions without sounding confrontational.", listOf("respectful alternative", "constructive alignment", "objective logic path"), "Business English"),
                    MasterclassDay(19, "Reframing Employment Breaks", "Presents professional pauses as periods of intense self-directed skill building.", listOf("purposeful career-sabbatical", "accelerated upskilling", "intentional alignment"), "Job Interview"),
                    MasterclassDay(20, "Spontaneous Verbal Creativity", "Sell common objects under 60 seconds using high emotional hook triggers.", listOf("triggering purchase urgency", "value-based framework", "closing sales loop"), "Job Interview"),
                    MasterclassDay(21, "Slicing Unclear Deliverables", "Gather strict scope requirements when clients communicate vaguely.", listOf("synthesizing parameters", "conceptual alignment", "demystifying ambiguities"), "Business English"),
                    MasterclassDay(22, "Assertive Boundary Setting", "Set reasonable schedule limits with clients or partners calmly.", listOf("protecting team velocity", "sustainable timelines", "delivering absolute quality"), "Business English"),
                    MasterclassDay(23, "Speaking on Industry Trends", "Convey clear viewpoints on AI, computing, or global infrastructure changes.", listOf("leveraging disruptive tech", "system security", "transformational shifts"), "Business English"),
                    MasterclassDay(24, "Delivering High-Impact Updates", "Communicate high-level summaries directly to the executive board.", listOf("bottom-line impacts", "milestone achievements", "future trajectory forecast"), "Business English"),
                    MasterclassDay(25, "Pitching Innovative Tools", "Suggest workflow enhancements that multiply operational speeds.", listOf("ROI amplification", "frictionless migration", "automating bottlenecks"), "Business English"),
                    MasterclassDay(26, "Tense Client Escalations", "Diffuse heated escalations with empathy, ownership, and swift plans.", listOf("restoring customer alignment", "diagnostic accountability", "impeccable service quality"), "Travel English"),
                    MasterclassDay(27, "Smart Recruiter Interrogation", "Ask insightful culture-focused questions to prospective team managers.", listOf("autonomy in engineering", "growth catalyst pillars", "collaborative team ethos"), "Job Interview"),
                    MasterclassDay(28, "Ethical Decision Frameworks", "Explain how you guide corporate integrity inside tricky silos.", listOf("uncompromised moral standards", "matrix transparency", "protecting team equity"), "Business English"),
                    MasterclassDay(29, "15-Second Executive Drills", "Structure complete, neat answers in under 15 seconds under prompt pressure.", listOf("structural brevity", "conceptual layout", "precise alignment"), "Job Interview"),
                    MasterclassDay(30, "The Ultimate Graduation Panel", "Complete a master simulated corporate presentation and Q&A marathon.", listOf("comprehensive dominance", "vocal presence", "unshapeable posture"), "Job Interview")
                )
            ),
            MasterclassProgram(
                index = 1,
                name = "14-Day Corporate Leader",
                icon = "👔",
                subtitle = "Succeed in boardrooms and command senior roles.",
                description = "High-impact strategies for executives, public speaking, negotiation, and cross-team leadership.",
                totalDays = 14,
                durationText = "14 Days",
                days = listOf(
                    MasterclassDay(1, "The Executive Elevator Pitch", "Inject macro business parameters into your corporate background pitch.", listOf("driving macro value", "operational excellence", "quarterly growth bounds"), "Business English"),
                    MasterclassDay(2, "Statistical Data Presentation", "Present complex numeric slides without using filler words.", listOf("performance metric spike", "key leverage points", "empirical data validation"), "Business English"),
                    MasterclassDay(3, "Cross-Team Status Synthesis", "Provide high-level progress summaries across multiple divisions.", listOf("unifying core milestones", "mitigating structural risks", "inter-departmental bounds"), "Business English"),
                    MasterclassDay(4, "Empathetic Corrective Feedback", "Deliver developmental critiques to direct reports in an uplifting style.", listOf("releasing full capability", "collaborative enhancement", "growth-enabling pillars"), "Business English"),
                    MasterclassDay(5, "Securing Strategic Budget Spacing", "Advocate for additional team headcount or resources backed by ROI metrics.", listOf("multiplying overall output", "re-sourcing bottlenecks", "long-term cost amortisation"), "Business English"),
                    MasterclassDay(6, "The Elite Executive 'No' Phrasing", "Reject scope creep or client oversteps whilst maintaining solid trust.", listOf("ensuring product health", "mutually sustainable models", "alternative delivery paths"), "Business English"),
                    MasterclassDay(7, "Incident Management Briefs", "Deliver updates during outages or critical data events with confidence.", listOf("resolute diagnostic paths", "incident containment", "uncompromising accountability"), "Business English"),
                    MasterclassDay(8, "Commanding Tense Team Dialogues", "Moderate friction between mixed engineering and commercial partners.", listOf("coalescing targets", "diffusing arguments", "synthesizing viewpoints"), "Business English"),
                    MasterclassDay(9, "Spurring Depleted Velocity", "Uplift motivation in team dynamics where sprint speeds have dropped.", listOf("clear alignment", "tailored support pillars", "accelerating trajectory"), "Business English"),
                    MasterclassDay(10, "Presenting 3-Year Strategic Visions", "Pitch clear technology growth paths to prospective board members.", listOf("catalyzing innovation", "disruptive expansion", "securing market dominance"), "Business English"),
                    MasterclassDay(11, "Validation Feedback Loops", "Synthesize and check unclear client guidelines with active listening.", listOf("forging conceptual alignment", "clarifying deliverables", "concise brief mapping"), "Business English"),
                    MasterclassDay(12, "Polite Deadlines Shift Requests", "Explain why rollouts must be pushed back, prioritizing high quality.", listOf("impeccable stability", "uncompromising test standards", "flawless deployment"), "Business English"),
                    MasterclassDay(13, "Deflecting Hostile Board Q&A", "Deflect difficult, targeted financial questions with steady composure.", listOf("integrating multiple variables", "empirical tracking bounds", "tactical risk mitigation"), "Business English"),
                    MasterclassDay(14, "Corporate Leader Graduation Panel", "Complete a final simulated cross-team leadership assessment.", listOf("strategic authority", "executive projection", "convocal competence"), "Business English")
                )
            ),
            MasterclassProgram(
                index = 2,
                name = "10-Day IELTS Band 8.0",
                icon = "🎓",
                subtitle = "Excellence in Part 1, 2, and 3 academic prep.",
                description = "Intense training on lexical richness, speech coherence, complex grammatical structures, and Part 2 cue cards.",
                totalDays = 10,
                durationText = "10 Days",
                days = listOf(
                    MasterclassDay(1, "Part 1 Fluency Quick Drills", "Respond to casual topics with rich vocabularies and zero pauses.", listOf("exceptionally fond of", "predominantly because", "profoundly shapes"), "IELTS Speaking"),
                    MasterclassDay(2, "Part 2 Cue-Card: Inspiring Person", "Speak continuously for 2 minutes on someone who shaped your mindset.", listOf("deeply altruistic nature", "unquestioned integrity", "intellectual caliber"), "IELTS Speaking"),
                    MasterclassDay(3, "Part 2 Cue-Card: Memorable Place", "Examine a holiday destination or architectural wonder beautifully.", listOf("architectural masterpiece", "memories indelibly etched", "highly spectacular scenery"), "IELTS Speaking"),
                    MasterclassDay(4, "Lexical Cohesion & Idiom Usage", "Integrate complex English metaphors and connection phrases seamlessly.", listOf("once in a blue moon", "pivotal stumbling block", "on top of the world"), "IELTS Speaking"),
                    MasterclassDay(5, "Part 3 Social Debating Strategies", "Discuss broad abstract social developments with analytical syntax.", listOf("extensively linked to", "contributing factor", "highly debated topic"), "IELTS Speaking"),
                    MasterclassDay(6, "Banishing Speech Filler Words", "Eliminate 'um' and 'like', substituting strong linkers or pauses.", listOf("consequently", "regarding this aspect", "alternatively"), "IELTS Speaking"),
                    MasterclassDay(7, "Advanced Grammatical Syntaxes", "Use conditional clauses and passive structures to earn top scale scores.", listOf("provided that", "which indicates", "is highly regarded as"), "IELTS Speaking"),
                    MasterclassDay(8, "Part 2 Mock Drill with 60s Prep", "Perform a strict cue-card outline challenge in under 60 seconds.", listOf("first and foremost", "captivating aspect", "ultimately"), "IELTS Speaking"),
                    MasterclassDay(9, "Part 3 Counter-Claim Formulation", "Evaluate and respectfully debate complex arguments with logic details.", listOf("valid counter-claim", "nonetheless", "substantiating my opinion"), "IELTS Speaking"),
                    MasterclassDay(10, "Full IELTS Simulation Assessment", "Run a complete 15-minute simulated test covering Parts 1, 2, and 3.", listOf("syntactic complexity", "lexical precision", "flawless cohesion"), "IELTS Speaking")
                )
            )
        )
    }

    val program = programs.getOrNull(activeProgramIdx) ?: programs[0]

    // Local week state for the 30-day program (Day 1-7 is Week 1, 8-15 is Week 2, 16-22 is Week 3, 22-30 is Week 4)
    var selectedWeek by remember(activeProgramIdx) {
        val initialWeek = when (activeDayNum) {
            in 1..7 -> 1
            in 8..15 -> 2
            in 16..22 -> 3
            else -> 4
        }
        mutableStateOf(initialWeek)
    }

    // Filter which day chips to render based on program and selectedWeek
    val displayedDays = remember(activeProgramIdx, selectedWeek) {
        if (program.index == 0) {
            when (selectedWeek) {
                1 -> program.days.filter { it.dayNum in 1..7 }
                2 -> program.days.filter { it.dayNum in 8..15 }
                3 -> program.days.filter { it.dayNum in 16..22 }
                else -> program.days.filter { it.dayNum in 23..30 }
            }
        } else {
            program.days
        }
    }

    // The currently active day strategy to display right below the chips
    val selectedDay = remember(activeProgramIdx, activeDayNum) {
        program.days.firstOrNull { it.dayNum == activeDayNum } ?: program.days.firstOrNull() ?: program.days[0]
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("masterclass_curriculum_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header: Icon + Title + Progress overall
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🎯", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Fluency Roadmaps",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Curate your professional roadmap styles",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Overall progress percentage
                val completedCountForThisProg = program.days.count { completedDays.contains("${program.index}:${it.dayNum}") }
                val progressPercent = if (program.totalDays > 0) {
                    (completedCountForThisProg.toFloat() / program.totalDays.toFloat() * 100f).toInt()
                } else 0
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$progressPercent% DONE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Horizon Tabs: Select Program Path
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                programs.forEach { prog ->
                    val isSelected = activeProgramIdx == prog.index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                            .border(
                                1.dp,
                                if (isSelected) Color.Transparent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                viewModel.updateActiveCurriculum(prog.index)
                                // Set active day to default to day 1 when switching paths
                                viewModel.updateActiveCurriculumDay(1)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = prog.icon, fontSize = 13.sp)
                            Text(
                                text = prog.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            // Program short subtitle
            Text(
                text = program.subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = program.description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 14.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Sub-select weeks ONLY if 30-day program is active
            if (program.index == 0) {
                Text(
                    text = "SECTOR WEEK PHASES",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        1 to "W1 Breakin",
                        2 to "W2 Behavior",
                        3 to "W3 Assert",
                        4 to "W4 Ultimate"
                    ).forEach { (wNum, wLabel) ->
                        val isWeekSelected = selectedWeek == wNum
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isWeekSelected) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                )
                                .clickable {
                                    selectedWeek = wNum
                                    // Default active day to first day of that week phase
                                    val startDay = when (wNum) {
                                        1 -> 1
                                        2 -> 8
                                        3 -> 16
                                        else -> 23
                                    }
                                    if (activeDayNum < startDay || activeDayNum >= (startDay + 7)) {
                                        viewModel.updateActiveCurriculumDay(startDay)
                                    }
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = wLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isWeekSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Day micro chips selection grid/row
            Text(
                text = "ROADMAP DAY CHIPS (${displayedDays.size} days displayed)",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                displayedDays.forEach { day ->
                    val isDayActive = activeDayNum == day.dayNum
                    val isDayDone = completedDays.contains("${program.index}:${day.dayNum}")

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isDayDone -> Color(0xFF48BB78) // Completed is solid green
                                    isDayActive -> MaterialTheme.colorScheme.primary // Active is primary accent color
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                }
                            )
                            .border(
                                width = if (isDayActive) 2.dp else 1.dp,
                                color = if (isDayActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f),
                                shape = CircleShape
                            )
                            .clickable {
                                viewModel.updateActiveCurriculumDay(day.dayNum)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDayDone && !isDayActive) {
                            Text(text = "✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        } else {
                            Text(
                                text = "D${day.dayNum}",
                                fontSize = 11.sp,
                                fontWeight = if (isDayActive) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (isDayActive || isDayDone) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Action focus pane (Displays detailed goal targets of the active selected day)
            val isSelectedDayCompleted = completedDays.contains("${program.index}:${selectedDay.dayNum}")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isSelectedDayCompleted) Color(0xFF48BB78).copy(alpha = 0.3f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelectedDayCompleted) Color(0xFFE6FFFA)
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "DAY ${selectedDay.dayNum} FOCUS (${selectedDay.mode})",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelectedDayCompleted) Color(0xFF234E52) else MaterialTheme.colorScheme.primary
                        )
                    }

                    if (isSelectedDayCompleted) {
                        Text(
                            text = "✦ COMPLETED",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2F855A)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = selectedDay.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = selectedDay.strategy,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 14.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Words of impact
                Text(
                    text = "TARGET ELITE VOCABULARY TERMS:",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedDay.keywords.forEach { term ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "✦ $term",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Interaction controls for launching practice and toggling done
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.startNewSession("${program.name} Day ${selectedDay.dayNum}: ${selectedDay.title}")
                        },
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Practice Scenario", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            viewModel.markCurriculumDayCompleted(activeProgramIdx, selectedDay.dayNum)
                            viewModel.speakText("Superb! You completed day ${selectedDay.dayNum} of your fluency roadmap! Twenty-five XP has been credited successfully.")
                        },
                        enabled = !isSelectedDayCompleted,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF48BB78),
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isSelectedDayCompleted) "Completed ✓" else "Mark Complete",
                            color = if (isSelectedDayCompleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            // Progress Bar representing overall program progress
            val compDaysInThisProg = program.days.count { completedDays.contains("${program.index}:${it.dayNum}") }
            val progressProgress = if (program.totalDays > 0) {
                compDaysInThisProg.toFloat() / program.totalDays.toFloat()
            } else 0f
            LinearProgressIndicator(
                progress = { progressProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        }
    }
}

data class PronunciationExercise(
    val word: String,
    val phonetics: String,
    val nativeTip: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AIPronunciationLabCard(
    viewModel: CoachViewModel
) {
    val exerciseList = remember {
        listOf(
            PronunciationExercise("Specifically", "/spəˈsɪf.ɪ.kli/", "Tip: The 'al' is silent! Pronounce it as 'speci-fic-ly' with 4 quick syllables rather than 5."),
            PronunciationExercise("Infrastructure", "/ˈɪn.frəˌstrʌk.tʃər/", "Tip: Put the heavy stress on 'IN-fra'. The suffix matches 'cher' rather than 'tour'."),
            PronunciationExercise("Entrepreneur", "/ˌɒn.trə.prəˈnɜː/", "Tip: French origin. Avoid 'enter-preneur'. Say 'on-truh-pruh-nur'."),
            PronunciationExercise("Schedule", "/ˈʃɛd.juːl/", "Tip: Standard British English is 'shed-yool'. American English uses 'sked-yool'. Either is correct, but do not say 'shed-ool'."),
            PronunciationExercise("Receipt", "/rɪˈsiːt/", "Tip: The 'p' is completely silent! Say 're-seet'. Pronouncing the 'p' sounds non-native."),
            PronunciationExercise("Wednesday", "/ˈwɛnz.deɪ/", "Tip: Ignore the first 'd'. It is fully silent. Pronounce it like 'Wenz-day'.")
        )
    }

    var selectedIndex by remember { mutableStateOf(0) }
    val currentExercise = exerciseList[selectedIndex]

    // Speech-to-text live flows from ViewModel
    val micListening by viewModel.micListening.collectAsState()
    val userLiveSpeech by viewModel.userLiveSpeech.collectAsState()
    val audioVolume by viewModel.audioVolume.collectAsState()

    var customWord by remember { mutableStateOf("") }
    var spokenResult by remember { mutableStateOf("") }
    var scoreResult by remember { mutableStateOf<Int?>(null) }
    var activeLabListening by remember { mutableStateOf(false) }

    // Use a clean similarity checker
    fun calculateDiffSimilarity(target: String, spoken: String): Int {
        val cleanTarget = target.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
        val cleanSpoken = spoken.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
        if (cleanTarget.isEmpty() || cleanSpoken.isEmpty()) return 0
        if (cleanTarget == cleanSpoken) return 100

        val dp = Array(cleanTarget.length + 1) { IntArray(cleanSpoken.length + 1) }
        for (i in 0..cleanTarget.length) dp[i][0] = i
        for (j in 0..cleanSpoken.length) dp[0][j] = j

        for (i in 1..cleanTarget.length) {
            for (j in 1..cleanSpoken.length) {
                val cost = if (cleanTarget[i - 1] == cleanSpoken[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        val distance = dp[cleanTarget.length][cleanSpoken.length]
        val maxLen = maxOf(cleanTarget.length, cleanSpoken.length)
        return ((1.0 - (distance.toDouble() / maxLen.toDouble())) * 100.0).toInt().coerceIn(0, 100)
    }

    // Capture completion of microphone Speech recording specifically for active lab practice
    LaunchedEffect(micListening) {
        if (!micListening && activeLabListening) {
            activeLabListening = false
            if (userLiveSpeech.isNotBlank()) {
                spokenResult = userLiveSpeech
                val target = if (customWord.isNotBlank()) customWord else currentExercise.word
                val score = calculateDiffSimilarity(target, userLiveSpeech)
                scoreResult = score
                if (score >= 60) {
                    val bonus = if (score >= 85) 35 else 15
                    viewModel.addXP(bonus)
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🗣️", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI Pronunciation Accent Lab",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Accent Coach",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Word Chip Selector Grid
            Text(
                text = "Select high-impact vocabulary to test:",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                exerciseList.forEachIndexed { index, ex ->
                    val isSelected = selectedIndex == index && customWord.isEmpty()
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .clickable {
                                customWord = ""
                                selectedIndex = index
                                spokenResult = ""
                                scoreResult = null
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = ex.word,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Or input custom word
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = customWord,
                    onValueChange = {
                        customWord = it
                        spokenResult = ""
                        scoreResult = null
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Or practice custom word...", fontSize = 11.sp) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Active Word Card & Phonies
            val activeTargetWord = if (customWord.isNotBlank()) customWord else currentExercise.word
            val activePhonetics = if (customWord.isNotBlank()) "custom phonetic check" else currentExercise.phonetics
            val activeTip = if (customWord.isNotBlank()) "Listen to how you spell it and pronounce it clearly." else currentExercise.nativeTip

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = activeTargetWord,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = activePhonetics,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        // Listen audio speaker
                        IconButton(
                            onClick = { viewModel.speakText(activeTargetWord) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "Listen correct pronunciation",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = activeTip,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Record action box
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (activeLabListening) {
                    val scale by animateFloatAsState(
                        targetValue = 1f + (audioVolume / 8f).coerceIn(0f, 0.4f),
                        animationSpec = tween(100),
                        label = "pulse"
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error)
                                .clickable {
                                    viewModel.speechToTextManager.stopListening()
                                    activeLabListening = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = "Active Listening",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (userLiveSpeech.isNotBlank()) userLiveSpeech else "Listening ... Speak now",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                spokenResult = ""
                                scoreResult = null
                                activeLabListening = true
                                viewModel.textToSpeechManager.stop()
                                viewModel.speechToTextManager.startListening()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Record Verification", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Results showcase
            if (spokenResult.isNotBlank() && scoreResult != null) {
                val score = scoreResult!!
                val resultCardBg = when {
                    score >= 85 -> Color(0xFFE6FFFA) // light teal
                    score >= 60 -> Color(0xFFFEFCBF) // light yellow
                    else -> Color(0xFFFFF5F5) // light red
                }
                val resultBorder = when {
                    score >= 85 -> Color(0xFF319795)
                    score >= 60 -> Color(0xFFD69E2E)
                    else -> Color(0xFFE53E3E)
                }
                val resultText = when {
                    score >= 85 -> "Awesome! Native Match Pronunciation rate: $score%"
                    score >= 60 -> "Good speed but minor syllables were misheard: $score%"
                    else -> "Pronunciation matches only $score%. Keep rehearsing!"
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(resultCardBg)
                        .border(1.dp, resultBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = resultText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2D3748)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "You said: \"$spokenResult\"",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF4A5568)
                        )
                    }
                }
            }
        }
    }
}

data class QuestScenario(
    val title: String,
    val category: String,
    val description: String,
    val dialogue: String,
    val options: List<String>,
    val bestOptionIndex: Int,
    val explanations: List<String>,
    val professionalTerm: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CareerSpeakingQuestsCard(viewModel: CoachViewModel) {
    val scenarios = remember {
        listOf(
            QuestScenario(
                title = "Microsoft Salary Negotiation",
                category = "Negotiation",
                description = "Defend your compensation parameters confidently to Microsoft India's recruiting officer.",
                dialogue = "Officer: \"Your salary expectation is quite high. Can you rationalize why we should meeting this number?\"",
                options = listOf(
                    "Sir honestly, I work so hard and I can finish any task very fastly, please help me with high salary.",
                    "I am very competitive and I believe this company can easily afford a higher package for my hard work.",
                    "Based on my specialized cloud skill set and history of delivering critical technical milestones ahead of schedule, I’m confident my business impact justifies this compensation tier."
                ),
                bestOptionIndex = 2,
                explanations = listOf(
                    "❌ Hinglish transfers ('honestly', 'fastly') and weak pleading nouns undermine your professional image.",
                    "⚠️ Too generic. Avoid descriptive self-praise like 'I believe I am competitive'. Focus on metrics of capability instead.",
                    "🎯 Excellent! Using corporate verbs ('specialized skill set', 'delivering milestones', 'business impact') justifies your demand neutrally."
                ),
                professionalTerm = "Preposition mastery & Corporate Verbs"
            ),
            QuestScenario(
                title = "TCS Client Delay Apology",
                category = "Crisis Control",
                description = "A late delivery on an AWS server migration has frustrated the client. Calibrate their reaction.",
                dialogue = "Director: \"This is the second time we missed the reporting gate. The stakeholders are seeking explanations!\"",
                options = listOf(
                    "Extremely sorry sir, my net speed was slow. Today night itself I will supply the excel sheet.",
                    "Apologies for this. We had some internal issues on the team but they are resolved now. Let's start over.",
                    "I completely take ownership of this operational delay. We have resolved our code quality bottlenecks and redirected extra developer bandwidth to deliver the final reports by 4 PM today."
                ),
                bestOptionIndex = 2,
                explanations = listOf(
                    "❌ Avoid trivial excuses like 'net speed' or non-standard terms like 'today night itself' (use 'tonight' instead).",
                    "⚠️ Don't blame teammates ('internal issues on the team') or downplay key problems ('let's start over'). It lacks professional poise.",
                    "🎯 Superb! Taking 'complete ownership' while proposing 'mitigating action' and presenting a concrete timeline ('by 4 PM today') radiates leadership."
                ),
                professionalTerm = "Active Accountability Phrasing"
            ),
            QuestScenario(
                title = "Wipro Elevator Pitch",
                category = "Elevator Pitch",
                description = "You bumped into the Wipro CEO. You have 30 seconds to pitch your Generative AI optimization project.",
                dialogue = "CEO: \"Good afternoon. What are you currently working on in our AI Innovation division?\"",
                options = listOf(
                    "Sir actually, we are thinking to combine ChatGPT in our code to clear customer doubts instantly and save double money.",
                    "I am building custom AI helpers to automate tickets and tasks so workers can feel light.",
                    "My team is building fine-tuned private language models to automate customer support queues; this lowers ticket volumes by 40% and speeds up resolution cycles."
                ),
                bestOptionIndex = 2,
                explanations = listOf(
                    "❌ 'Actually' is an overused filler word. Phrases like 'save double money' sound child-like and non-standard.",
                    "⚠️ Using loose informal terms ('feel light') sounds non-serious. Use target metrics.",
                    "🎯 Perfect! Clear business metrics ('lowers volumes by 40%') paired with structured technical language demonstrates strategic vision."
                ),
                professionalTerm = "Impact-Driven Metrics"
            )
        )
    }

    var selectedIndex by remember { mutableStateOf(0) }
    val currentScenario = scenarios[selectedIndex]

    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var evaluated by remember { mutableStateOf(false) }
    var activeQuestListening by remember { mutableStateOf(false) }
    var spokenResult by remember { mutableStateOf("") }
    var similarityQuestScore by remember { mutableStateOf<Int?>(null) }

    val micListening by viewModel.micListening.collectAsState()
    val userLiveSpeech by viewModel.userLiveSpeech.collectAsState()
    val audioVolume by viewModel.audioVolume.collectAsState()

    // Similarity calculator
    fun calculateDiffSimilarity(target: String, spoken: String): Int {
        val cleanTarget = target.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
        val cleanSpoken = spoken.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
        if (cleanTarget.isEmpty() || cleanSpoken.isEmpty()) return 0
        if (cleanTarget == cleanSpoken) return 100

        val dp = Array(cleanTarget.length + 1) { IntArray(cleanSpoken.length + 1) }
        for (i in 0..cleanTarget.length) dp[i][0] = i
        for (j in 0..cleanSpoken.length) dp[0][j] = j

        for (i in 1..cleanTarget.length) {
            for (j in 1..cleanSpoken.length) {
                val cost = if (cleanTarget[i - 1] == cleanSpoken[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        val distance = dp[cleanTarget.length][cleanSpoken.length]
        val maxLen = maxOf(cleanTarget.length, cleanSpoken.length)
        return ((1.0 - (distance.toDouble() / maxLen.toDouble())) * 100.0).toInt().coerceIn(0, 100)
    }

    LaunchedEffect(micListening) {
        if (!micListening && activeQuestListening) {
            activeQuestListening = false
            if (userLiveSpeech.isNotBlank()) {
                spokenResult = userLiveSpeech
                val premiumOptionText = currentScenario.options[2]
                val score = calculateDiffSimilarity(premiumOptionText, userLiveSpeech)
                similarityQuestScore = score
                evaluated = true
                
                // Reward XP dynamically based on spoken match
                if (score >= 70) {
                    viewModel.addXP(45)
                    viewModel.speakText("Superb! You matched the premium corporate structure. You earned forty five XP points!")
                } else if (score >= 40) {
                    viewModel.addXP(20)
                    viewModel.speakText("Good try! You matched the corporate outline. Earned twenty XP points!")
                } else {
                    viewModel.speakText("Thanks for trying. Speak clearly with closer terms to try again!")
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header row with Level & Quest stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🎮", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI Career RPG Quests",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${selectedIndex + 1} / ${scenarios.size} QUESTS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Play interactive high-performance corporate scenarios. Perfect your speaking style to win promotional badges and XP!",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Current Active Quest block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentScenario.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFE6FFFA))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = currentScenario.category,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF234E52)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentScenario.description,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // The Interactive dialogue bubble from boss
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = currentScenario.dialogue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!evaluated) {
                // Display the 3 selectable options
                Text(
                    text = "Select your response strategy:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentScenario.options.forEachIndexed { optIndex, optionText ->
                        val isSelected = selectedOptionIndex == optIndex
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedOptionIndex = optIndex
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                                    }
                                }
                                Text(
                                    text = optionText,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Control Action Row (Submit option OR Record spoken word)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Option Submit button
                    Button(
                        onClick = {
                            if (selectedOptionIndex != null) {
                                evaluated = true
                                val correct = selectedOptionIndex == currentScenario.bestOptionIndex
                                if (correct) {
                                    viewModel.addXP(25)
                                    viewModel.speakText("Perfect choice! Your phrasing is polished and strictly matches top-tier global standards!")
                                } else {
                                    viewModel.speakText("Good review, but let's read the native corrective comparison.")
                                }
                            }
                        },
                        enabled = selectedOptionIndex != null,
                        modifier = Modifier.weight(1.5f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Submit Choice", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Speak option
                    if (activeQuestListening) {
                        val scale by animateFloatAsState(
                            targetValue = 1f + (audioVolume / 8f).coerceIn(0f, 0.4f),
                            animationSpec = tween(100),
                            label = "pulse_quest"
                        )
                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error)
                                .clickable {
                                    viewModel.speechToTextManager.stopListening()
                                    activeQuestListening = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Filled.Mic, contentDescription = "Active Listening", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        Button(
                            onClick = {
                                spokenResult = ""
                                similarityQuestScore = null
                                activeQuestListening = true
                                viewModel.textToSpeechManager.stop()
                                viewModel.speechToTextManager.startListening()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Speak Reply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                if (activeQuestListening) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (userLiveSpeech.isNotBlank()) userLiveSpeech else "Speak the premium script aloud now ...",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

            } else {
                // Evaluation result section
                Text(
                    text = "💼 Evaluation & Pitfalls Review:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                // If spoken custom reply
                if (similarityQuestScore != null) {
                    val score = similarityQuestScore!!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (score >= 70) Color(0xFFE6FFFA) else Color(0xFFFFF5F5))
                            .border(1.dp, if (score >= 70) Color(0xFF319795) else Color(0xFFE53E3E), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Speaking Match Rate: $score%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2D3748)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Transcription: \"$spokenResult\"",
                                fontSize = 11.sp,
                                color = Color(0xFF4A5568)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (score >= 70) "🎉 Phenomenal! You spoke with premium business tone. +45 XP added!" else "Good try but match rate is generic. Focus on: ${currentScenario.professionalTerm}.",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (score >= 70) Color(0xFF234E52) else Color(0xFF742A2A)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // If submitted option choice
                if (selectedOptionIndex != null) {
                    val chosenIdx = selectedOptionIndex!!
                    val correct = chosenIdx == currentScenario.bestOptionIndex
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (correct) Color(0xFFE6FFFA) else Color(0xFFFFF5F5))
                            .border(1.dp, if (correct) Color(0xFF319795) else Color(0xFFE53E3E), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = if (correct) "✓ Correct Strategy chosen (+25 XP)!" else "✗ Non-optimal strategy selected",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (correct) Color(0xFF22543D) else Color(0xFF742A2A)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = currentScenario.explanations[chosenIdx],
                                fontSize = 11.sp,
                                color = Color(0xFF2D3748),
                                lineHeight = 15.sp
                            )
                        }
                    }

                    if (!correct) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "💡 Study the Professional Master reply:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE))
                        ) {
                            Text(
                                text = currentScenario.options[2],
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1),
                                modifier = Modifier.padding(10.dp),
                                lineHeight = 15.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Move Next or Reset button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Focus: ${currentScenario.professionalTerm}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Button(
                        onClick = {
                            // Cycle scenarios
                            selectedIndex = (selectedIndex + 1) % scenarios.size
                            selectedOptionIndex = null
                            evaluated = false
                            spokenResult = ""
                            similarityQuestScore = null
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Next Quest ❯", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DailyFluencyFortuneCard(viewModel: CoachViewModel) {
    // Persistent state for Streak Shield
    var shieldActive by remember { mutableStateOf(false) }

    // State for Wheel
    var isSpinning by remember { mutableStateOf(false) }
    var rotationAngleTarget by remember { mutableStateOf(0f) }
    var wheelWinnerMessage by remember { mutableStateOf<String?>(null) }

    val animatedRotationAngle by animateFloatAsState(
        targetValue = rotationAngleTarget,
        animationSpec = tween(
            durationMillis = 3500,
            easing = androidx.compose.animation.core.LinearOutSlowInEasing
        ),
        label = "wheelRotation",
        finishedListener = {
            isSpinning = false
            // Find which slice stopped at the top pointer (index 0 is at bottom right, let's determine slice cleanly)
            val degreesNormalized = (rotationAngleTarget % 360f + 360f) % 360f
            // We have 6 slices, each 60 degrees. Let's award a dynamic reward
            val sliceIdx = (((360f - degreesNormalized) / 60f).toInt()) % 6
            val rewardText = when (sliceIdx) {
                0 -> "🚀 50 XP Mega Booster! Enjoy your accelerated rank sprint."
                1 -> "🛡️ Streak Shield Activated! Your streak is secured for the week."
                2 -> "💡 Grammar Core Multiplier! Speak with native precision."
                3 -> "🌟 Elite Arena Rank boost (+35 XP granted)!"
                4 -> "🔥 2x Active Streak Protection (Shield active)!"
                else -> "🎤 Premium Golden Microphone Token + 15 bonus XP!"
            }
            wheelWinnerMessage = rewardText

            // Grant XP rewards to ViewModel
            if (sliceIdx == 0) {
                viewModel.addXP(50)
                viewModel.speakText("Incredible! You have scored the fifty XP mega booster!")
            } else if (sliceIdx == 1 || sliceIdx == 4) {
                shieldActive = true
                viewModel.addXP(20)
                viewModel.speakText("Splendid! You have activated your personal Streak Shield and secured twenty XP points!")
            } else if (sliceIdx == 3) {
                viewModel.addXP(35)
                viewModel.speakText("Outstanding! Thirty five Rank XP credited to your account!")
            } else {
                viewModel.addXP(15)
                viewModel.speakText("Amazing! You unlocked a golden mic token and fifteen bonus XP points!")
            }
        }
    )

    // Tongue Twister States
    val twisters = remember {
        listOf(
            "She sells seashells by the seashore",
            "Peter piper picked a peck of pickled peppers",
            "Six sticky skeletons smiling sweetly"
        )
    }
    var activeTwisterIndex by remember { mutableStateOf(0) }
    val currentTwister = twisters[activeTwisterIndex]

    var twisterSpokenText by remember { mutableStateOf("") }
    var twisterScoreResult by remember { mutableStateOf<Int?>(null) }
    var activeTwisterListening by remember { mutableStateOf(false) }

    val micListening by viewModel.micListening.collectAsState()
    val userLiveSpeech by viewModel.userLiveSpeech.collectAsState()
    val audioVolume by viewModel.audioVolume.collectAsState()

    // Similarity checker
    fun calculateDiffSimilarity(target: String, spoken: String): Int {
        val cleanTarget = target.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
        val cleanSpoken = spoken.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
        if (cleanTarget.isEmpty() || cleanSpoken.isEmpty()) return 0
        if (cleanTarget == cleanSpoken) return 100

        val dp = Array(cleanTarget.length + 1) { IntArray(cleanSpoken.length + 1) }
        for (i in 0..cleanTarget.length) dp[i][0] = i
        for (j in 0..cleanSpoken.length) dp[0][j] = j

        for (i in 1..cleanTarget.length) {
            for (j in 1..cleanSpoken.length) {
                val cost = if (cleanTarget[i - 1] == cleanSpoken[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        val distance = dp[cleanTarget.length][cleanSpoken.length]
        val maxLen = maxOf(cleanTarget.length, cleanSpoken.length)
        return ((1.0 - (distance.toDouble() / maxLen.toDouble())) * 100.0).toInt().coerceIn(0, 100)
    }

    LaunchedEffect(micListening) {
        if (!micListening && activeTwisterListening) {
            activeTwisterListening = false
            if (userLiveSpeech.isNotBlank()) {
                twisterSpokenText = userLiveSpeech
                val score = calculateDiffSimilarity(currentTwister, userLiveSpeech)
                twisterScoreResult = score

                if (score >= 75) {
                    shieldActive = true
                    viewModel.addXP(40)
                    viewModel.speakText("Terrific! You mastered the tongue twister. Your streak is shielded, and forty extra XP has been unlocked!")
                } else {
                    viewModel.speakText("That was a good attempt. Try to speak closer to the script to activate the shield!")
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🛡️", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Fluency Streak Shield",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Active Shield Indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (shieldActive) Color(0xFFC6F6D5) else MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, if (shieldActive) Color(0xFF38A169) else Color.Transparent, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (shieldActive) "✦ ACTIVE" else "✦ INACTIVE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = if (shieldActive) Color(0xFF22543D) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Keep your voice habits safe! Solve the speech tongue-twister challenge to activate Streak Shield, or spin the Fortune Wheel once per day.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Sub-Modes layout (2 Cards: Wheel & Tongue Twister)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Column: Interactive Spin Wheel
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Fortune Wheel",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Canvas Wheel implementation
                    Box(
                        modifier = Modifier.size(105.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sizeMin = size.minDimension
                            val rectSize = Size(sizeMin, sizeMin)
                            val sliceAngle = 360f / 6f
                            
                            // Colors reflecting Claude warm scholarly theme (terracotta, mocha, creams, gold, sienna)
                            val colors = listOf(
                                Color(0xFFD95D39), // Rich terracotta
                                Color(0xFF3C3530), // Cocoa dark charcoal
                                Color(0xFFFBF1EB), // Soft cream
                                Color(0xFFD97706), // Saffron amber
                                Color(0xFFFFFDF9), // Fine crisp linen
                                Color(0xFFE5D5C5)  // Sand clay grey
                            )

                            for (i in 0 until 6) {
                                drawArc(
                                    color = colors[i],
                                    startAngle = i * sliceAngle + animatedRotationAngle,
                                    sweepAngle = sliceAngle,
                                    useCenter = true,
                                    size = rectSize
                                )
                            }
                        }

                        // Outer golden border
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Color(0xFFD97706).copy(alpha = 0.8f),
                                radius = size.minDimension / 2f,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }

                        // Pointer tick on top
                        Text(text = "▼", fontSize = 16.sp, color = Color(0xFF1E1A17), modifier = Modifier.align(Alignment.TopCenter))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            if (!isSpinning) {
                                isSpinning = true
                                wheelWinnerMessage = null
                                viewModel.speakText("Spinning the fortune wheel!")
                                // Generate a fresh spin to random target landing
                                val luckySlice = (0..5).random()
                                val extraRotations = 5f * 360f
                                val targetAngle = rotationAngleTarget + extraRotations + (luckySlice * 60f) + 30f
                                rotationAngleTarget = targetAngle
                            }
                        },
                        enabled = !isSpinning,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isSpinning) "Spinning..." else "SPIN WHEEL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Right Column: Tongue Twister Challenge
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Speech Twister",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable {
                                    activeTwisterIndex = (activeTwisterIndex + 1) % twisters.size
                                    twisterSpokenText = ""
                                    twisterScoreResult = null
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "\"${currentTwister}\"",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            lineHeight = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (activeTwisterListening) {
                        val scale by animateFloatAsState(
                            targetValue = 1f + (audioVolume / 8f).coerceIn(0f, 0.4f),
                            animationSpec = tween(100),
                            label = "pulse_twister"
                        )
                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error)
                                .clickable {
                                    viewModel.speechToTextManager.stopListening()
                                    activeTwisterListening = false
                                }
                                .align(Alignment.CenterHorizontally),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Filled.Mic, contentDescription = "Active Listening", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    } else {
                        Button(
                            onClick = {
                                twisterSpokenText = ""
                                twisterScoreResult = null
                                activeTwisterListening = true
                                viewModel.textToSpeechManager.stop()
                                viewModel.speechToTextManager.startListening()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text("RECORD CHALLENGE", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Winner Output Banner
            if (wheelWinnerMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFFAF0))
                        .border(1.dp, Color(0xFFECC94B), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = wheelWinnerMessage!!,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB7791F)
                    )
                }
            }

            // Twister Score result
            if (twisterSpokenText.isNotBlank() && twisterScoreResult != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val score = twisterScoreResult!!
                val correct = score >= 75
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (correct) Color(0xFFE6FFFA) else Color(0xFFFFF5F5))
                        .border(1.dp, if (correct) Color(0xFF319795) else Color(0xFFE53E3E), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = if (correct) "🎉 Mastery Scored: $score%" else "⚠️ Mastery Scored: $score% (Needs 75%)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (correct) Color(0xFF234E52) else Color(0xFF742A2A)
                        )
                        Text(
                            text = "Recorded: \"$twisterSpokenText\"",
                            fontSize = 10.sp,
                            color = Color(0xFF2D3748)
                        )
                        if (correct) {
                            Text(
                                text = "✦ STREAK SHIELD IS NOW SHINY & ACTIVE! +40 XP ADDED.",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF2F855A)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class LeaderboardUser(
    val name: String,
    val position: Int,
    val level: Int,
    val xp: Int,
    val isMe: Boolean,
    val flag: String,
    val title: String
)

@Composable
fun GlobalPeerLeaderboardCard(viewModel: CoachViewModel) {
    val currentXP by viewModel.userXP.collectAsState()
    val currentLevel by viewModel.userLevel.collectAsState()
    val userName by viewModel.userNameState.collectAsState()
    val userAvatar by viewModel.userAvatarEmojiState.collectAsState()

    // Dynamically sort peers list as currentXP modifies!
    val peers = remember(currentXP, currentLevel, userName, userAvatar) {
        listOf(
            LeaderboardUser("Shivani K.", 1, 4, 450, false, "🇮🇳", "Diamond Elite"),
            LeaderboardUser("Rohan M.", 2, 3, 310, false, "🇮🇳", "Platinum Orator"),
            LeaderboardUser("$userAvatar You ($userName)", 3, currentLevel, currentXP, true, "🇮🇳", "Fluency Saffron"),
            LeaderboardUser("Emily S.", 4, 2, 180, false, "🇺🇸", "Silver Speaker"),
            LeaderboardUser("David L.", 5, 1, 95, false, "🇬🇧", "Vocal Apprentice")
        ).sortedByDescending { it.xp }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🏆", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Global Arena Leaderboard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Show my rank highlight
                val myRankIndex = peers.indexOfFirst { it.isMe } + 1
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "RANK #$myRankIndex",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Dynamic ranking shifts in real-time as you practice spoken quests and perfect your native syllabus.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Display ranked rows
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                peers.forEachIndexed { sortedIndex, peer ->
                    val rankNum = sortedIndex + 1
                    val isYou = peer.isMe
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isYou) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else Color.Transparent
                            )
                            .border(
                                width = if (isYou) 1.dp else 0.dp,
                                color = if (isYou) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Rank Number Box / Medal
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (rankNum) {
                                            1 -> Color(0xFFFFD700) // gold
                                            2 -> Color(0xFFC0C0C0) // silver
                                            3 -> Color(0xFFCD7F32) // bronze
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (rankNum) {
                                        1 -> "🥇"
                                        2 -> "🥈"
                                        3 -> "🥉"
                                        else -> "$rankNum"
                                    },
                                    fontSize = if (rankNum <= 3) 12.sp else 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (rankNum <= 3) Color.Unspecified else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Flag, Name, and Title
                            Text(text = peer.flag, fontSize = 16.sp)
                            
                            Column {
                                Text(
                                    text = peer.name,
                                    fontSize = 12.sp,
                                    fontWeight = if (isYou) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = if (isYou) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = peer.title,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Right side level and score
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Lvl ${peer.level}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "${peer.xp} XP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveStreakTrackerCard(viewModel: CoachViewModel) {
    val streak by viewModel.currentStreak.collectAsState()
    val completedDaysOfWeek by viewModel.completedStreakDaysOfWeek.collectAsState()

    val daysOfWeek = remember { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun") }
    val isWeeklyBonusEligible = completedDaysOfWeek.size >= 3

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("interactive_streak_tracker_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.12f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🔥", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Fluency Streak Tracker",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Supercharge neuroplasticity with daily practice!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondary)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$streak DAYS ACTIVE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "WEEKLY ACTIVITY MILESTONES (Mon-Sun)",
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                daysOfWeek.forEach { day ->
                    val isActive = completedDaysOfWeek.contains(day)
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) Color(0xFFFF8C00)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isActive) Color(0xFFFF8C00) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    if (!isActive) {
                                        viewModel.triggerStreakActivityManual(day)
                                        viewModel.speakText("Streak logged for $day! You earned ten bonus experience points!")
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isActive) {
                                Text(text = "🔥", fontSize = 14.sp)
                            } else {
                                Text(text = "+", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            text = day,
                            fontSize = 10.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            color = if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isWeeklyBonusEligible) Color(0xFF48BB78).copy(alpha = 0.3f)
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "💎 Weekly Consistency Bonus",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isWeeklyBonusEligible) Color(0xFF2F855A) else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isWeeklyBonusEligible) "Ready to unlock! Click claim." else "Practice at least 3 days to earn +100 XP.",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        viewModel.claimWeeklyStreakBonus()
                        viewModel.speakText("Incredible commitment! Consistency is the backbone of language acquisition. One hundred XP has been successfully added!")
                    },
                    enabled = isWeeklyBonusEligible,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF48BB78),
                        contentColor = Color.White,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("claim_weekly_streak_bonus_btn")
                ) {
                    Text(text = "Claim +100 XP", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🧠", fontSize = 16.sp)
                    Text(
                        text = "Scientific Insight: Consistent speaking practice for 10 minutes daily strengthens neuromuscular speech loops 4x faster than high-volume cramming.",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 12.sp
                    )
                }
            }
        }
    }
}

data class VocabWord(
    val word: String,
    val category: String,
    val definition: String,
    val example: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveVocabularyBuilderCard(viewModel: CoachViewModel) {
    val savedTerms by viewModel.savedVocabularyTerms.collectAsState()
    val customTermsSet by viewModel.customVocabularyTerms.collectAsState()

    val preloadedWords = remember {
        listOf(
            VocabWord("stellar trajectory", "Job Interview", "A rapid and highly successful professional career path.", "I spearheaded scalable databases to catalyze my stellar trajectory."),
            VocabWord("quantifiable outcome", "Job Interview", "A result that can be measured or evaluated numerically.", "I prefer focusing on quantifiable outcomes to prove product impact."),
            VocabWord("compromised accountability", "General Fluency", "Failing to live up to agreements or professional standards.", "The server outage represents compromised accountability on our end."),
            VocabWord("mitigated blockers", "Business English", "Cleared or resolved items that stop progress in a workflow.", "Our team proactively mitigated blockers during the project sprint."),
            VocabWord("synergy of talents", "Business English", "The interaction of cooperative workers to produce an enhanced joint resource.", "This cross-functional effort creates a perfect synergy of talents."),
            VocabWord("predominantly because", "IELTS Speaking", "Mainly or mostly due to a specific reason.", "I prefer using public transport predominantly because it minimizes carbon footpaths."),
            VocabWord("exceptionally fond of", "IELTS Speaking", "Having a strong liking for something.", "I am exceptionally fond of hiking under beautiful mountain terrains."),
            VocabWord("pivoting strategically", "Business English", "Changing business core direction using data-backed logic.", "The start-up is pivoting strategically toward native artificial intelligence engines."),
            VocabWord("empirical validation", "Business English", "Proving a hypothesis or result using real-world trials.", "We require empirical validation before deploying structural algorithms."),
            VocabWord("conceptual alignment", "IELTS Speaking", "Mutual agreement on high-level concepts and structures.", "Achieving conceptual alignment is crucial before resolving detailed guidelines.")
        )
    }

    val parsedCustomWords = remember(customTermsSet) {
        customTermsSet.mapNotNull { serialized ->
            val parts = serialized.split("|")
            if (parts.size >= 4) {
                VocabWord(parts[0], parts[1], parts[2], parts[3])
            } else null
        }
    }

    val allWords = remember(parsedCustomWords) {
        preloadedWords + parsedCustomWords
    }

    var activeCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var customWord by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf("Business English") }
    var customDef by remember { mutableStateOf("") }
    var customExample by remember { mutableStateOf("") }

    var showFlashcards by remember { mutableStateOf(false) }
    var currentFlashcardIdx by remember { mutableStateOf(0) }
    var flashcardFlipped by remember { mutableStateOf(false) }

    val filteredWords = remember(allWords, activeCategory, searchQuery, savedTerms) {
        allWords.filter { word ->
            val matchesCategory = when (activeCategory) {
                "All" -> true
                "Saved Binder" -> savedTerms.contains(word.word) || parsedCustomWords.any { it.word == word.word }
                else -> word.category == activeCategory
            }
            val matchesSearch = word.word.contains(searchQuery, ignoreCase = true) || 
                                word.definition.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("interactive_vocab_builder_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "📖", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Professional Vocab Builder",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Elevate speaking impact & lexical precision!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Button(
                    onClick = { showAddCustomDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("add_custom_vocab_phrase_fab")
                ) {
                    Text(text = "＋ Custom", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search words, phrases, definitions...", fontSize = 12.sp) },
                leadingIcon = { Text(text = "🔍", modifier = Modifier.padding(start = 10.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        Text(
                            text = "✕",
                            modifier = Modifier
                                .clickable { searchQuery = "" }
                                .padding(end = 10.dp)
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("vocab_search_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Saved Binder", "Job Interview", "Business English", "IELTS Speaking").forEach { cat ->
                    val isCatSelected = activeCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isCatSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                            .clickable { activeCategory = cat }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (cat == "Saved Binder") "📁 My Binder" else cat,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCatSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredWords.isNotEmpty()) {
                Button(
                    onClick = {
                        currentFlashcardIdx = 0
                        flashcardFlipped = false
                        showFlashcards = true
                        viewModel.speakText("Launching flashcard game deck. Tap cards to flip and view professional examples.")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("launch_flashcards_deck_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "🎓 Play Deck Flashcards (Flip Game) — ${filteredWords.size} Words", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (filteredWords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)), RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "📁", fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No Vocabulary Found",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (activeCategory == "Saved Binder")
                                "Your speaking binder is empty! Bookmark words below or create custom ones using the FAB button."
                            else "No phrases match your active search filter details. Let's try typing something else!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 14.sp
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredWords.take(5).forEach { vocab ->
                        val isStarred = savedTerms.contains(vocab.word)
                        val isCustom = parsedCustomWords.any { it.word == vocab.word }
                        
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("vocab_card_${vocab.word.replace(" ", "_")}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = vocab.word,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = vocab.category,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = vocab.definition,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 14.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                viewModel.speakText("The phrase is ${vocab.word}. Pronounced specifically for active conversations.")
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Text(text = "🔊", fontSize = 12.sp)
                                        }

                                        IconButton(
                                            onClick = {
                                                if (isCustom) {
                                                    viewModel.removeCustomVocabulary(vocab.word)
                                                    viewModel.speakText("Removed custom word from binder successfully.")
                                                } else {
                                                    viewModel.toggleSavedVocabulary(vocab.word)
                                                    viewModel.speakText(if (!isStarred) "Phrase added to binder bookmark!" else "Phrase removed from bookmark list.")
                                                }
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Text(
                                                text = if (isStarred || isCustom) "⭐" else "☆",
                                                fontSize = 14.sp,
                                                color = if (isStarred || isCustom) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "Example: \"${vocab.example}\"",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        lineHeight = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    if (filteredWords.size > 5) {
                        Text(
                            text = "And ${filteredWords.size - 5} more phrases found. Play flashcards above to review the complete deck!",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAddCustomDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showAddCustomDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "＋ Create Custom Key Phrase",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    TextField(
                        value = customWord,
                        onValueChange = { customWord = it },
                        placeholder = { Text("Enter phrase e.g. leverage competency", fontSize = 11.sp) },
                        label = { Text("Key Word/Phrase", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("custom_word_name_input"),
                        singleLine = true
                    )

                    Column {
                        Text("Target Category / Context:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Business English", "Job Interview", "IELTS Speaking", "General").forEach { cat ->
                                val selected = customCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        .clickable { customCategory = cat }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(text = cat, fontSize = 9.sp, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    TextField(
                        value = customDef,
                        onValueChange = { customDef = it },
                        placeholder = { Text("Meaning e.g. use skills strategically to gain value", fontSize = 11.sp) },
                        label = { Text("Definition / Meaning", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("custom_word_def_input")
                    )

                    TextField(
                        value = customExample,
                        onValueChange = { customExample = it },
                        placeholder = { Text("I can leverage competency to improve team metrics.", fontSize = 11.sp) },
                        label = { Text("Real Context Example", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("custom_word_example_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showAddCustomDialog = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                if (customWord.isNotBlank() && customDef.isNotBlank() && customExample.isNotBlank()) {
                                    viewModel.addCustomVocabulary(customWord, customCategory, customDef, customExample)
                                    viewModel.speakText("Custom phrase $customWord added to binder bookmark portfolio!")
                                    
                                    customWord = ""
                                    customDef = ""
                                    customExample = ""
                                    showAddCustomDialog = false
                                } else {
                                    viewModel.speakText("Please fulfill all custom descriptor parameters before saving.")
                                }
                            },
                            modifier = Modifier.weight(1.2f).testTag("save_custom_vocab_phrase_btn")
                        ) {
                            Text("Add to Binder", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showFlashcards && filteredWords.isNotEmpty()) {
        val word = filteredWords.getOrNull(currentFlashcardIdx) ?: filteredWords[0]

        androidx.compose.ui.window.Dialog(onDismissRequest = { showFlashcards = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎓 FLASHCARD STUDY DECK",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${currentFlashcardIdx + 1} / ${filteredWords.size}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clickable {
                                flashcardFlipped = !flashcardFlipped
                                if (flashcardFlipped) {
                                    viewModel.speakText("Explanation targets: ${word.definition}")
                                }
                            }
                            .testTag("flashcard_body_view"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (flashcardFlipped) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (!flashcardFlipped) {
                                Text(
                                    text = word.word,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Text(text = "Category: ${word.category}", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(text = "👆 Tap card to flip & reveal meaning", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Text(
                                    text = "💡 Definition / Meaning:",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = word.definition,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    lineHeight = 16.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                DividerSpacer()
                                Text(
                                    text = "In Context usage:",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "\"${word.example}\"",
                                    fontSize = 11.sp,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (currentFlashcardIdx > 0) {
                                    currentFlashcardIdx--
                                    flashcardFlipped = false
                                }
                            },
                            enabled = currentFlashcardIdx > 0,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(text = "◀ Prev", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Button(
                            onClick = {
                                viewModel.addXP(5)
                                if (currentFlashcardIdx < filteredWords.size - 1) {
                                    currentFlashcardIdx++
                                    flashcardFlipped = false
                                } else {
                                    showFlashcards = false
                                    viewModel.speakText("Congratulations! You mastered today's professional vocabulary game deck!")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (currentFlashcardIdx == filteredWords.size - 1) "Finish ✓ (+5 XP)" else "Next ▶ (+5 XP)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showFlashcards = false },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Close Practice Deck", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DividerSpacer() {
    Spacer(modifier = Modifier.height(6.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth(0.5f)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))
    )
    Spacer(modifier = Modifier.height(6.dp))
}

