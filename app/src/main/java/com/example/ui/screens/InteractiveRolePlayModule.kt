package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.CoachViewModel

data class Scenario(
    val id: String,
    val title: String,
    val emoji: String,
    val category: String,
    val difficulty: String,
    val description: String,
    val defaultPersona: String,
    val alternativePersonas: List<String>,
    val tasks: List<String>,
    val quickPhrases: List<String>,
    val gradientColors: List<Color>
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveRolePlayModule(
    viewModel: CoachViewModel,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedScenarioId by remember { mutableStateOf<String?>(null) }
    
    // Scenario items database
    val scenarios = remember {
        listOf(
            Scenario(
                id = "order_food",
                title = "Ordering Gourmet Dinner",
                emoji = "🥩",
                category = "Travel & Dining",
                difficulty = "Beginner",
                description = "You are dining at a high-end Italian bistro. Practice asking about gluten-free food options, request details on the Chef's Wagyu Steak cut, allergy precautions, and then pair it successfully with an organic red wine.",
                defaultPersona = "Polite Bistro Waiter",
                alternativePersonas = listOf("Gourmet Chef", "Casual Food Truck Server", "Stern French Maître D'"),
                tasks = listOf(
                    "Ask for gluten-free substitutes or allergy info.",
                    "Inquire how the premium ribeye steak is cooked.",
                    "Request a recommended beverage/wine pairing."
                ),
                quickPhrases = listOf(
                    "Are there any gluten-free adjustments for this pasta?",
                    "I'd like my steak cooked medium-rare, please.",
                    "What vintage of Pinot Noir would you recommend?"
                ),
                gradientColors = listOf(Color(0xFFE53E3E), Color(0xFFDD6B20))
            ),
            Scenario(
                id = "london_directions",
                title = "Lost in London Underground",
                emoji = "🚇",
                category = "Travel & Dining",
                difficulty = "Intermediate",
                description = "You details are scrambled at King's Cross. You must ask a busy transit officer directions toward the British Museum, explain you are new to the city, check Oyster ticket card options, and handle line delay issues.",
                defaultPersona = "Busy British Rail Guard",
                alternativePersonas = listOf("Relaxed Local Commuter", "Automated Station Help Desk", "Friendly London Cab Driver"),
                tasks = listOf(
                    "Explain your destination & lost status.",
                    "Inquire how to purchase Oyster travel cards.",
                    "Ask about service delays on the Piccadilly Line."
                ),
                quickPhrases = listOf(
                    "Excuse me, which platform should I take for the Piccadilly Line?",
                    "Can I buy an Oyster card at this automated machine?",
                    "How long is the delay on the northern bound service?"
                ),
                gradientColors = listOf(Color(0xFF3182CE), Color(0xFF4FD1C5))
            ),
            Scenario(
                id = "elevator_pitch",
                title = "Elevator Pitch & Networking",
                emoji = "🤝",
                category = "Careers",
                difficulty = "Advanced",
                description = "You find yourself walking next to a Venture Capital Director at a technology expo. Present who you are, pitch your innovative start-up idea within 40 seconds, request feedback, and swap LinkedIn handles.",
                defaultPersona = "Curious Multi-Million Dollar VC",
                alternativePersonas = listOf("Co-founder Seeking Developer", "High-Profile Recruiter", "Skeptical Tech Journalist"),
                tasks = listOf(
                    "Open with a brief 30-second professional hook.",
                    "Explain your value proposition clearly.",
                    "Secure a follow-up meeting or LinkedIn contact details."
                ),
                quickPhrases = listOf(
                    "Hi! I specialize in developing offline-first local SQLite caching engines...",
                    "Our active users doubled this quarter by streamlining standard layouts.",
                    "Would you mind if we connected on LinkedIn to schedule a quick chat?"
                ),
                gradientColors = listOf(Color(0xFF805AD5), Color(0xFFED64A6))
            ),
            Scenario(
                id = "hotel_upgrade",
                title = "Hotel Check-In & Upgrade",
                emoji = "🏨",
                category = "Travel & Dining",
                difficulty = "Intermediate",
                description = "You arrive at your hotel in Tokyo but find out the reservation lists a room facing a noisy construct site. Cooperatively ask the receptionist to change rooms, check options on a high floor, and check check-out times.",
                defaultPersona = "Courteous Front Desk Agent",
                alternativePersonas = listOf("Impatient Concierge", "Strict Duty Manager", "Night Shift Receptionist"),
                tasks = listOf(
                    "Mention your reservation name and noise sensitivity.",
                    "Ask if a room upgrade or higher floor is currently empty.",
                    "Request details about late check-out privileges."
                ),
                quickPhrases = listOf(
                    "I have a reservation under the name Julian, is there any room available away from the street?",
                    "Do you have any premium rooms facing the garden today?",
                    "Would it be possible to request a late checkout at 1 PM?"
                ),
                gradientColors = listOf(Color(0xFF319795), Color(0xFF38A169))
            ),
            Scenario(
                id = "salary_negotiation",
                title = "Salary Target Negotiation",
                emoji = "📈",
                category = "Careers",
                difficulty = "Advanced",
                description = "You received a competitive developer offer. Discuss base compensation targets with human resources, showcase metrics from your recent software delivery, outline long-term goals, and negotiate flexibility on stocks.",
                defaultPersona = "Pragmatic Senior HR Lead",
                alternativePersonas = listOf("Startup Engineering Lead", "Aggressive Corporate Recruiter", "Strategic COO"),
                tasks = listOf(
                    "Acknowledge the original offer with professional enthusiasm.",
                    "Present performance facts to justify a 10% base improvement.",
                    "Inquire about bonus payouts or stock option adjustments."
                ),
                quickPhrases = listOf(
                    "Thank you so much for the offer! I am fully aligned with this business scope.",
                    "Based on my lead role in modernizing Compose layouts, I was hoping to target a slightly higher base...",
                    "Is there flexibility in the signing bonus or stock options allocation?"
                ),
                gradientColors = listOf(Color(0xFFD69E2E), Color(0xFFE53E3E))
            ),
            Scenario(
                id = "health_checkup",
                title = "Doctor Consult Clinic Diagnostics",
                emoji = "🩺",
                category = "Daily Lifestyle",
                difficulty = "Beginner",
                description = "Explain physical symptoms like persistent heavy headaches, sleep troubles, and elevated caffeine reliance, query safe dosage instructions, ask about prescription costs, and book a follow-up consultation.",
                defaultPersona = "Sympathetic GP Doctor",
                alternativePersonas = listOf("Hurried Emergency Room Doctor", "Holistic Health Advisor", "Pharmacist on Duty"),
                tasks = listOf(
                    "Describe your symptoms (severity, frequency, starting day).",
                    "Ask for specific advice on when and how to take prescribed medicine.",
                    "Coordinate a follow-up callback next Monday."
                ),
                quickPhrases = listOf(
                    "I've been dealing with a throbbing headache and fatigue since Tuesday morning.",
                    "Should I take these pills with meals or on an empty stomach?",
                    "Can we schedule a checkup for next week to evaluate the improvement?"
                ),
                gradientColors = listOf(Color(0xFF4A5568), Color(0xFF718096))
            )
        )
    }

    // Filter scenarios by category
    val filteredScenarios = remember(selectedCategory) {
        if (selectedCategory == "All") {
            scenarios
        } else {
            scenarios.filter { it.category == selectedCategory }
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_roleplay_module")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title Header Block
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎭", fontSize = 20.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Interactive Role-Play Arena",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Practice English with responsive AI personae in real-world simulations",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Category filter row chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("All", "Travel & Dining", "Careers", "Daily Lifestyle").forEach { category ->
                    val isChecked = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(32.dp))
                            .background(
                                if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            )
                            .clickable { selectedCategory = category }
                            .border(
                                width = 1.dp,
                                color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(32.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("roleplay_filter_chip_$category"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isChecked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Scrollable scenario lists
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                filteredScenarios.forEach { scenario ->
                    val isExpanded = expandedScenarioId == scenario.id
                    
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (isExpanded) 4.dp else 1.dp
                        ),
                        border = BorderStroke(
                            width = if (isExpanded) 1.5.dp else 0.8.dp,
                            color = if (isExpanded) scenario.gradientColors.first().copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    expandedScenarioId = if (isExpanded) null else scenario.id
                                    if (!isExpanded) {
                                        viewModel.speakText("Exploring role-play scenario: ${scenario.title}. Double-tap to start simulated chat.")
                                    }
                                }
                            )
                            .testTag("roleplay_item_card_${scenario.id}")
                    ) {
                        Column {
                            // Primary Info Row (Snippet)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Emoji / Status Box
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(colors = scenario.gradientColors)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = scenario.emoji,
                                        fontSize = 22.sp
                                    )
                                }

                                // Title & Difficulty details
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = scenario.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        
                                        // Category Indicator
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    MaterialTheme.colorScheme.surfaceVariant,
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = scenario.difficulty,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = when (scenario.difficulty) {
                                                    "Beginner" -> Color(0xFF38A169)
                                                    "Intermediate" -> Color(0xFFDD6B20)
                                                    else -> Color(0xFFE53E3E)
                                                }
                                            )
                                        }
                                    }
                                    
                                    Text(
                                        text = "Category: ${scenario.category} • Actor: ${scenario.defaultPersona}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Expansion toggle indicator
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Expand details icon",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // EXPANDABLE RICH DETAILS CONSOLE
                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = fadeIn() + expandVertically(animationSpec = spring(stiffness = Spring.StiffnessLow)),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                var selectedPersona by remember { mutableStateOf(scenario.defaultPersona) }

                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    // Situation Card Box
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "THE CHALLENGE SITUATION",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.2.sp,
                                            color = scenario.gradientColors.first()
                                        )
                                        Text(
                                            text = scenario.description,
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                                    // SELECT VARIABLE ACTOR / PERSONA SELECTOR
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "SELECT CONVERSATION PARTNER PERSONA",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.2.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val personas = listOf(scenario.defaultPersona) + scenario.alternativePersonas
                                            personas.distinct().forEach { p ->
                                                val isPersonaChecked = selectedPersona == p
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(
                                                            if (isPersonaChecked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                                        )
                                                        .clickable {
                                                            selectedPersona = p
                                                            viewModel.speakText("Character partner changed to $p.")
                                                        }
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (isPersonaChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        if (isPersonaChecked) {
                                                            Icon(
                                                                imageVector = Icons.Default.CheckCircle,
                                                                contentDescription = "Active",
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(11.dp)
                                                            )
                                                        } else {
                                                            Text("👤", fontSize = 10.sp)
                                                        }
                                                        Text(
                                                            text = p,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = if (isPersonaChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                                    // SCENARIO KEY TARGETS
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "REQUIRED SPEECH LOG CHALLENGES",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.2.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        
                                        scenario.tasks.forEachIndexed { idx, task ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "${idx + 1}",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                                Text(
                                                    text = task,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                                    // CRITICAL PROMPTS & PHRASES (TAP TO SPEAK HELPERS)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "HELPFUL PHRASES FOR SPEECH CONFIDENCE",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.2.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        
                                        scenario.quickPhrases.forEach { phrase ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.surface)
                                                    .clickable {
                                                        viewModel.speakText(phrase)
                                                    }
                                                    .border(BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)), RoundedCornerShape(8.dp))
                                                    .padding(8.dp)
                                            ) {
                                                IconButton(
                                                    onClick = { viewModel.speakText(phrase) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.VolumeUp,
                                                        contentDescription = "Audio helper prompt",
                                                        tint = scenario.gradientColors.first(),
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "\"$phrase\"",
                                                    fontSize = 10.5.sp,
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }

                                    // LAUNCH ENGINES BUTTON
                                    Button(
                                        onClick = {
                                            val fullTitle = "Role-Play Scenario [Partner: $selectedPersona] - ${scenario.title}"
                                            viewModel.startNewSession(fullTitle)
                                            viewModel.speakText("Entering simulated role-play as custom client or learner. Let's start speaking!")
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.Transparent
                                        ),
                                        contentPadding = PaddingValues(),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("launch_roleplay_btn_${scenario.id}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                                .background(
                                                    Brush.horizontalGradient(colors = scenario.gradientColors)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayArrow,
                                                    contentDescription = "Start game icon",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "START ACTIVE ROLE-PLAY NOW",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    letterSpacing = 1.sp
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
    }
}
