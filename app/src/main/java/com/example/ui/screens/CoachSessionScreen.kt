package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChatMessage
import com.example.ui.viewmodel.CoachViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachSessionScreen(
    viewModel: CoachViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.activeMessages.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()
    val isSending by viewModel.isSending.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val micListening by viewModel.micListening.collectAsState()
    val userLiveSpeech by viewModel.userLiveSpeech.collectAsState()
    val audioVolume by viewModel.audioVolume.collectAsState()
    val ttsSpeaking by viewModel.coachVoiceSpeaking.collectAsState()

    var typedText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    var showVoiceSettings by remember { mutableStateOf(false) }

    // Scroll to bottom when message list expands or shifts
    LaunchedEffect(messages.size, isSending) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Auto-update message input box if speech results settle
    LaunchedEffect(micListening) {
        if (!micListening && userLiveSpeech.isNotBlank()) {
            typedText = userLiveSpeech
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = activeSession?.mode ?: "AI Practice",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Online with AI English Coach",
                            fontSize = 11.sp,
                            color = if (ttsSpeaking) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("session_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back Icon"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showVoiceSettings = !showVoiceSettings },
                        modifier = Modifier.testTag("voice_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Voice settings calibration",
                            tint = if (showVoiceSettings) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { viewModel.muteSpeech() },
                        modifier = Modifier.testTag("mute_voice_button")
                    ) {
                        Icon(
                            imageVector = if (ttsSpeaking) Icons.Filled.VolumeUp else Icons.Filled.VolumeMute,
                            contentDescription = "Mute/Unmute",
                            tint = if (ttsSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            // Message input & Voice FAB at bottom
            SessionInputBar(
                textValue = typedText,
                onTextChange = { typedText = it },
                onSend = {
                    viewModel.sendUserMessage(typedText)
                    typedText = ""
                },
                onMicTap = { viewModel.onRecordMicTap() },
                isListening = micListening,
                liveSpeech = userLiveSpeech,
                volume = audioVolume,
                isSending = isSending
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            val currentSpeed by viewModel.ttsSpeed.collectAsState()
            val currentCountry by viewModel.ttsCountry.collectAsState()

            AnimatedVisibility(visible = showVoiceSettings) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "🎤 Coach Voice Customizer",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Speaking Pace", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0.8f to "Slow", 0.95f to "Med", 1.15f to "Fast").forEach { (rate, label) ->
                                    val isSelected = currentSpeed == rate
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                            .clickable { viewModel.updateTtsSettings(rate, currentCountry) }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Coach Accent", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("IN" to "🇮🇳 Ind", "GB" to "🇬🇧 UK", "US" to "🇺🇸 US").forEach { (country, label) ->
                                    val isSelected = currentCountry == country
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                            .clickable { viewModel.updateTtsSettings(currentSpeed, country) }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            errorMessage?.let { error ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("session_messages_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages) { msg ->
                    SessionChatBubble(
                        message = msg,
                        onReplay = { viewModel.speakText(msg.text) }
                    )
                }

                if (isSending) {
                    item {
                        ThinkingBubblePlaceholder()
                    }
                }
            }
        }
    }
}

@Composable
fun SessionChatBubble(
    message: ChatMessage,
    onReplay: () -> Unit
) {
    val isUser = message.sender == "user"
    var expandedAnalysis by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (isUser) "user_message_bubble" else "ai_message_bubble"),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(0.85f),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        ) {
            if (!isUser) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable { onReplay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolumeUp,
                        contentDescription = "Speak response out loud",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column {
                Box(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isUser) 16.dp else 2.dp,
                                bottomEnd = if (isUser) 2.dp else 16.dp
                            )
                        )
                        .background(
                            if (isUser) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = message.text,
                        color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }

        // Expanded corrections section for USER sentences
        if (isUser && message.grammarScore > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expandedAnalysis = !expandedAnalysis }
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("expand_analysis_button_${message.id}")
            ) {
                Text(
                    text = if (expandedAnalysis) "Hide Coach Analysis" else "Show Coach Analysis (${message.grammarScore}/10)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (expandedAnalysis) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp)
                )
            }

            AnimatedVisibility(
                visible = expandedAnalysis,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                CoachAnalysisPanel(message = message)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachAnalysisPanel(message: ChatMessage) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .padding(top = 8.dp, bottom = 4.dp)
            .testTag("coach_analysis_panel")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Scores Grid
            Text(
                text = "Coach Assessment scores",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ScoreChip(label = "Grammar", score = message.grammarScore)
                ScoreChip(label = "Vocabulary", score = message.vocabularyScore)
                ScoreChip(label = "Fluency", score = message.fluencyScore)
                ScoreChip(label = "Confidence", score = message.confidenceScore)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Grammar Corrections Section
            Text(
                text = "Coach Sentence Comparison",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            GrammarDiffViewer(original = message.text, corrected = message.correctedText ?: message.text)

            Spacer(modifier = Modifier.height(8.dp))

            // Explanation Section
            Text(
                text = "Explanation of Errors",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = message.explanation ?: "Spoken perfectly! No grammar corrections necessary.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Improved Phrasing Section
            if (!message.improvedText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "A More Natural Expression",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                        .padding(8.dp)
                ) {
                    Text(
                        text = message.improvedText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
fun ScoreChip(label: String, score: Int) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$score/10",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                score >= 8 -> Color(0xFF38A169) // Green
                score >= 6 -> Color(0xFFDD6B20) // Orange
                else -> Color(0xFFE53E3E) // Red
            }
        )
    }
}

@Composable
private fun ThinkingBubblePlaceholder() {
    Row(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Card(
            shape = RoundedCornerShape(
                topStart = 16.dp, 
                topEnd = 16.dp, 
                bottomStart = 2.dp, 
                bottomEnd = 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Coach is evaluating...",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    modifier = Modifier.width(100.dp)
                )
            }
        }
    }
}

@Composable
fun SessionInputBar(
    textValue: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicTap: () -> Unit,
    isListening: Boolean,
    liveSpeech: String,
    volume: Float,
    isSending: Boolean
) {
    // Microphone scale changes dynamically depending on speech decibel volume!
    // Creates a breathtaking pulsing voice orb animation.
    val micScaleFactor by animateFloatAsState(
        targetValue = if (isListening) (1.0f + (volume / 20f)).coerceIn(1.0f, 1.6f) else 1.0f,
        animationSpec = tween(100)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // Real-time voice transcribing status
        AnimatedVisibility(
            visible = isListening || (liveSpeech.isNotBlank() && !isListening),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isListening) Color.Red else Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isListening) {
                            if (liveSpeech.isBlank()) "Listening... Please speak now!" else "Mouth: $liveSpeech"
                        } else "Settle speech transcription...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Typing Field
            TextField(
                value = textValue,
                onValueChange = onTextChange,
                placeholder = {
                    Text(
                        text = if (isListening) "Listening..." else "Type English message...",
                        fontSize = 14.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .testTag("typing_field"),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                maxLines = 3,
                enabled = !isListening && !isSending
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Microphone Voice FAB Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(56.dp)
            ) {
                // Secondary pulse ring under mic
                if (isListening) {
                    Box(
                        modifier = Modifier
                            .scale(micScaleFactor * 1.3f)
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.Red.copy(alpha = 0.15f))
                    )
                }
                
                IconButton(
                    onClick = onMicTap,
                    modifier = Modifier
                        .scale(micScaleFactor)
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (isListening) Color.Red else MaterialTheme.colorScheme.primary)
                        .testTag("microphone_fab_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.StopCircle else Icons.Filled.Mic,
                        contentDescription = "Voice microphone recorder",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (textValue.isNotBlank() && !isListening) {
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = onSend,
                    enabled = !isSending,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                        .testTag("send_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send Icon",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrammarDiffViewer(original: String, corrected: String) {
    val origWords = original.split(" ").filter { it.isNotEmpty() }
    val corrWords = corrected.split(" ").filter { it.isNotEmpty() }

    val origClean = origWords.map { it.lowercase().replace(Regex("[^a-zA-Z0-9]"), "") }
    val corrClean = corrWords.map { it.lowercase().replace(Regex("[^a-zA-Z0-9]"), "") }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        // Line 1: User draft (errors crossed in soft red)
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "My Draft: ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFC53030),
                modifier = Modifier.width(62.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                origWords.forEach { word ->
                    val cleanWord = word.lowercase().replace(Regex("[^a-zA-Z0-9]"), "")
                    val isDeleted = cleanWord.isNotEmpty() && cleanWord !in corrClean

                    Text(
                        text = word,
                        fontSize = 13.sp,
                        color = if (isDeleted) Color(0xFFE53E3E) else MaterialTheme.colorScheme.onSurface,
                        style = if (isDeleted) MaterialTheme.typography.bodyMedium.copy(
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        ) else MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isDeleted) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        // Line 2: Coach correction (insertions highlighted in soft green)
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Coach Fit: ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2F855A),
                modifier = Modifier.width(62.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                corrWords.forEach { word ->
                    val cleanWord = word.lowercase().replace(Regex("[^a-zA-Z0-9]"), "")
                    val isInserted = cleanWord.isNotEmpty() && cleanWord !in origClean

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isInserted) Color(0xFFC6F6D5) else Color.Transparent)
                            .padding(
                                horizontal = if (isInserted) 4.dp else 0.dp,
                                vertical = if (isInserted) 1.dp else 0.dp
                            )
                    ) {
                        Text(
                            text = word,
                            fontSize = 13.sp,
                            color = if (isInserted) Color(0xFF22543D) else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isInserted) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
