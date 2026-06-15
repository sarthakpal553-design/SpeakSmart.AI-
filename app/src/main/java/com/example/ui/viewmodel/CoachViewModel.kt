package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.CoachResponseJson
import com.example.data.api.GeminiCoachService
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessage
import com.example.data.local.HistorySession
import com.example.data.repository.CoachRepository
import com.example.util.PreferenceHelper
import com.example.util.SpeechToTextManager
import com.example.util.TextToSpeechManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CoachViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = CoachRepository(database.databaseDao())

    val speechToTextManager = SpeechToTextManager(application)
    val textToSpeechManager = TextToSpeechManager(application)
    val preferenceHelper = PreferenceHelper(application)
    private val geminiCoachService = GeminiCoachService()

    // Screen destination state for internal routing
    sealed interface AppScreen {
        object Dashboard : AppScreen
        object AdminConsole : AppScreen
        data class Session(val sessionId: Int) : AppScreen
        data class SessionDetail(val sessionId: Int) : AppScreen
    }

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Dashboard)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // History and sessions list
    val sessionsList: StateFlow<List<HistorySession>> = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active session ID
    private val _activeSessionId = MutableStateFlow<Int?>(null)
    val activeSessionId = _activeSessionId.asStateFlow()

    // Active chat messages list, re-loaded whenever activeSessionId changes
    val activeMessages: StateFlow<List<ChatMessage>> = _activeSessionId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getMessagesForSession(id)
            } else {
                flowOf(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Session reference
    private val _activeSession = MutableStateFlow<HistorySession?>(null)
    val activeSession = _activeSession.asStateFlow()

    // Loading states
    private val _isSending = MutableStateFlow(false)
    val isSending = _isSending.asStateFlow()

    private val _coachVoiceSpeaking = textToSpeechManager.isSpeaking
    val coachVoiceSpeaking = _coachVoiceSpeaking

    private val _micListening = speechToTextManager.isListening
    val micListening = _micListening

    private val _userLiveSpeech = speechToTextManager.transcribedText
    val userLiveSpeech = _userLiveSpeech

    private val _audioVolume = speechToTextManager.soundVolume
    val audioVolume = _audioVolume

    private val _currentStreak = MutableStateFlow(preferenceHelper.streakCount)
    val currentStreak = _currentStreak.asStateFlow()

    private val _userXP = MutableStateFlow(preferenceHelper.userXP)
    val userXP = _userXP.asStateFlow()

    private val _userLevel = MutableStateFlow(preferenceHelper.userLevel)
    val userLevel = _userLevel.asStateFlow()

    private val _completedCurriculumDays = MutableStateFlow(preferenceHelper.completedCurriculumDays)
    val completedCurriculumDays = _completedCurriculumDays.asStateFlow()

    private val _activeCurriculumIndex = MutableStateFlow(preferenceHelper.activeCurriculumIndex)
    val activeCurriculumIndex = _activeCurriculumIndex.asStateFlow()

    private val _activeCurriculumDay = MutableStateFlow(preferenceHelper.activeCurriculumDay)
    val activeCurriculumDay = _activeCurriculumDay.asStateFlow()

    private val _savedVocabularyTerms = MutableStateFlow(preferenceHelper.savedVocabularyTerms)
    val savedVocabularyTerms = _savedVocabularyTerms.asStateFlow()

    private val _customVocabularyTerms = MutableStateFlow(preferenceHelper.customVocabularyTerms)
    val customVocabularyTerms = _customVocabularyTerms.asStateFlow()

    private val _completedStreakDaysOfWeek = MutableStateFlow(preferenceHelper.completedStreakDaysOfWeek)
    val completedStreakDaysOfWeek = _completedStreakDaysOfWeek.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(preferenceHelper.isLoggedIn)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _userEmailState = MutableStateFlow(preferenceHelper.userEmail)
    val userEmailState = _userEmailState.asStateFlow()

    private val _userNameState = MutableStateFlow(preferenceHelper.userName)
    val userNameState = _userNameState.asStateFlow()

    private val _userAvatarEmojiState = MutableStateFlow(preferenceHelper.userAvatarEmoji)
    val userAvatarEmojiState = _userAvatarEmojiState.asStateFlow()

    private val _dailyGoalXP = MutableStateFlow(preferenceHelper.dailyGoalXP)
    val dailyGoalXP = _dailyGoalXP.asStateFlow()

    private val _dailyGoalMinutes = MutableStateFlow(preferenceHelper.dailyGoalMinutes)
    val dailyGoalMinutes = _dailyGoalMinutes.asStateFlow()

    private val _todayXpEarned = MutableStateFlow(preferenceHelper.todayXpEarned)
    val todayXpEarned = _todayXpEarned.asStateFlow()

    private val _todayMinutesEarned = MutableStateFlow(preferenceHelper.todayMinutesEarned)
    val todayMinutesEarned = _todayMinutesEarned.asStateFlow()

    init {
        preferenceHelper.checkAndResetDailyMetrics()
        // Refresh state values representing today
        _todayXpEarned.value = preferenceHelper.todayXpEarned
        _todayMinutesEarned.value = preferenceHelper.todayMinutesEarned
    }

    fun loginUser(email: String, password: String): Boolean {
        val trimmedEmail = email.trim()
        val savedEmail = preferenceHelper.userEmail.trim()
        val savedPassword = preferenceHelper.userPasswordPlain.trim()
        
        if (trimmedEmail.equals(savedEmail, ignoreCase = true) && password == savedPassword) {
            preferenceHelper.isLoggedIn = true
            _isLoggedIn.value = true
            _userEmailState.value = preferenceHelper.userEmail
            _userNameState.value = preferenceHelper.userName
            _userAvatarEmojiState.value = preferenceHelper.userAvatarEmoji
            return true
        }
        return false
    }

    fun registerUser(name: String, email: String, password: String, avatar: String): Boolean {
        if (name.isBlank() || email.isBlank() || password.length < 6) return false
        
        preferenceHelper.userName = name.trim()
        preferenceHelper.userEmail = email.trim()
        preferenceHelper.userPasswordPlain = password
        preferenceHelper.userAvatarEmoji = avatar
         preferenceHelper.isLoggedIn = true
        
        _isLoggedIn.value = true
        _userEmailState.value = preferenceHelper.userEmail
        _userNameState.value = preferenceHelper.userName
        _userAvatarEmojiState.value = preferenceHelper.userAvatarEmoji
        return true
    }

    fun logoutUser() {
        preferenceHelper.isLoggedIn = false
        _isLoggedIn.value = false
        _currentScreen.value = AppScreen.Dashboard
    }

    fun toggleSavedVocabulary(term: String) {
        val currentSet = preferenceHelper.savedVocabularyTerms.toMutableSet()
        if (currentSet.contains(term)) {
            currentSet.remove(term)
        } else {
            currentSet.add(term)
        }
        preferenceHelper.savedVocabularyTerms = currentSet
        _savedVocabularyTerms.value = currentSet
    }

    fun addCustomVocabulary(word: String, category: String, definition: String, example: String) {
        val currentSet = preferenceHelper.customVocabularyTerms.toMutableSet()
        val item = "$word|$category|$definition|$example"
        currentSet.add(item)
        preferenceHelper.customVocabularyTerms = currentSet
        _customVocabularyTerms.value = currentSet
    }

    fun removeCustomVocabulary(word: String) {
        val currentSet = preferenceHelper.customVocabularyTerms.toMutableSet()
        val toRemove = currentSet.firstOrNull { it.startsWith("$word|") || it == word }
        if (toRemove != null) {
            currentSet.remove(toRemove)
            preferenceHelper.customVocabularyTerms = currentSet
            _customVocabularyTerms.value = currentSet
        }
    }

    fun triggerStreakActivityManual(dayName: String) {
        val currentSet = preferenceHelper.completedStreakDaysOfWeek.toMutableSet()
        currentSet.add(dayName)
        preferenceHelper.completedStreakDaysOfWeek = currentSet
        _completedStreakDaysOfWeek.value = currentSet
        addXP(10)
    }

    fun claimWeeklyStreakBonus() {
        addXP(100)
    }

    fun markCurriculumDayCompleted(programIdx: Int, dayNum: Int) {
        val key = "${programIdx}:${dayNum}"
        val updatedSet = preferenceHelper.completedCurriculumDays.toMutableSet()
        if (updatedSet.add(key)) {
            preferenceHelper.completedCurriculumDays = updatedSet
            _completedCurriculumDays.value = updatedSet
            addXP(25) // reward +25 XP
        }
    }

    fun resetCurriculumProgress() {
        preferenceHelper.completedCurriculumDays = emptySet()
        _completedCurriculumDays.value = emptySet()
    }

    fun updateActiveCurriculum(programIdx: Int) {
        preferenceHelper.activeCurriculumIndex = programIdx
        _activeCurriculumIndex.value = programIdx
    }

    fun updateActiveCurriculumDay(dayNum: Int) {
        preferenceHelper.activeCurriculumDay = dayNum
        _activeCurriculumDay.value = dayNum
    }

    fun setDailyGoalXP(xp: Int) {
        preferenceHelper.dailyGoalXP = xp
        _dailyGoalXP.value = xp
    }

    fun setDailyGoalMinutes(minutes: Int) {
        preferenceHelper.dailyGoalMinutes = minutes
        _dailyGoalMinutes.value = minutes
    }

    fun addPracticeMinutes(minutes: Int) {
        val newMin = preferenceHelper.todayMinutesEarned + minutes
        preferenceHelper.todayMinutesEarned = newMin
        _todayMinutesEarned.value = newMin
    }

    fun addXP(points: Int) {
        val currentXP = _userXP.value + points
        _userXP.value = currentXP
        preferenceHelper.userXP = currentXP

        val newTodayXP = preferenceHelper.todayXpEarned + points
        preferenceHelper.todayXpEarned = newTodayXP
        _todayXpEarned.value = newTodayXP

        // Calculate level-up: 150 XP per level
        val calculatedLevel = (currentXP / 150) + 1
        if (calculatedLevel > _userLevel.value) {
            _userLevel.value = calculatedLevel
            preferenceHelper.userLevel = calculatedLevel
            // Congratulatory TTS speech
            textToSpeechManager.speak("Fantastic! You have leveled up your English Fluency Level to Level $calculatedLevel!")
        }
    }

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    // Dark Mode preference flow (initialized from preference helper)
    private val _darkModeOverride = MutableStateFlow<Boolean?>(preferenceHelper.isDarkMode)
    val darkModeOverride = _darkModeOverride.asStateFlow()

    // TTS Speaking speed and accent flows
    private val _ttsSpeed = MutableStateFlow(preferenceHelper.ttsSpeedRate)
    val ttsSpeed = _ttsSpeed.asStateFlow()

    private val _ttsCountry = MutableStateFlow(preferenceHelper.ttsLocaleCountry)
    val ttsCountry = _ttsCountry.asStateFlow()

    fun updateTtsSettings(speed: Float, country: String) {
        textToSpeechManager.updateSettings(speed, country)
        _ttsSpeed.value = speed
        _ttsCountry.value = country
    }

    init {
        // Track app launch and update streak
        viewModelScope.launch {
            val streak = preferenceHelper.trackUsageAndCheckStreak()
            _currentStreak.value = streak
        }
    }

    fun setDarkMode(override: Boolean?) {
        preferenceHelper.isDarkMode = override
        _darkModeOverride.value = override
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
        if (screen == AppScreen.Dashboard) {
            textToSpeechManager.stop()
            _activeSessionId.value = null
            _activeSession.value = null
        }
    }

    fun startNewSession(mode: String) {
        viewModelScope.launch {
            _errorMessage.value = null
            textToSpeechManager.stop()
            
            // Create session in Database
            val sessionId = repository.createNewSession(mode)
            _activeSessionId.value = sessionId
            
            // Increment streak on active practice!
            val updatedStreak = preferenceHelper.trackUsageAndCheckStreak()
            _currentStreak.value = updatedStreak

            // Fetch session object
            val session = repository.getSessionById(sessionId)
            _activeSession.value = session

            // Seed initial Coach welcoming greeting based on Mode
            val greetingText = when {
                mode == "Daily English" -> "Hello! I am your AI English Coach. I'm here to chat about everyday topics and help you perfect your conversational English. What would you like to talk about today?"
                mode == "Job Interview" -> "Welcome to your job interview practice. I will roleplay as your hiring manager today. Let's practice. Could you please introduce yourself and tell me why you want this role?"
                mode.startsWith("Job Interview - ") -> {
                    val role = mode.substringAfter(" - ")
                    "Welcome to your Job Interview simulation for the position of $role! I am your hiring director today. Let's begin the evaluation. Could you introduce yourself and guide me through your primary qualifications for this role?"
                }
                mode == "IELTS Speaking" -> "Hello. This is the IELTS Speaking test prep. I will act as your examiner, dividing our practice into sequential topics. Let's begin. Speak clearly. What are your main interests or hobbies?"
                mode == "Travel English" -> "Namaste traveler! I am ready to guide you. Let's practice a real scenario. Imagine checking in at a hotel lobby. How can I help you today, sir/madam?"
                mode == "Business English" -> "Hello. Let's prepare for your upcoming professional updates. We can practice presenting work reports or talking to clients. What project update would you like to review now?"
                else -> "Welcome to AI English Coach. Tell me anything, and let us practice together!"
            }

            val greetingMessage = ChatMessage(
                sessionId = sessionId,
                sender = "ai",
                text = greetingText,
                grammarScore = 0 // Greeting does not require scores
            )
            repository.insertMessage(greetingMessage)

            // Switch screen to active session
            _currentScreen.value = AppScreen.Session(sessionId)

            // Speak greeting
            textToSpeechManager.speak(greetingText)
        }
    }

    fun selectHistorySession(sessionId: Int) {
        viewModelScope.launch {
            _errorMessage.value = null
            textToSpeechManager.stop()
            
            _activeSessionId.value = sessionId
            val session = repository.getSessionById(sessionId)
            _activeSession.value = session

            _currentScreen.value = AppScreen.SessionDetail(sessionId)
        }
    }

    fun selectCurrentSessionToContinue(sessionId: Int) {
        viewModelScope.launch {
            _errorMessage.value = null
            textToSpeechManager.stop()
            
            _activeSessionId.value = sessionId
            val session = repository.getSessionById(sessionId)
            _activeSession.value = session

            _currentScreen.value = AppScreen.Session(sessionId)
        }
    }

    fun deleteSession(sessionId: Int) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                navigateTo(AppScreen.Dashboard)
            }
        }
    }

    fun onRecordMicTap() {
        if (_micListening.value) {
            speechToTextManager.stopListening()
        } else {
            textToSpeechManager.stop()
            speechToTextManager.startListening()
        }
    }

    fun sendUserMessage(text: String) {
        val sessionId = _activeSessionId.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            _errorMessage.value = null
            _isSending.value = true
            textToSpeechManager.stop()

            // 1. Insert user message in Database
            val userMsg = ChatMessage(
                sessionId = sessionId,
                sender = "user",
                text = text
            )
            repository.insertMessage(userMsg)

            // 2. Fetch entire chat history so far
            val currentList = activeMessages.value.filter { it.id != 0 } // exclude tentative id 0

            // 3. Request structured analysis from Gemini Coach
            val mSession = _activeSession.value
            val modeString = mSession?.mode ?: "Daily English"
            
            val coachResult: CoachResponseJson? = geminiCoachService.generateCoachResponse(
                mode = modeString,
                userMessage = text,
                history = currentList
            )

            if (coachResult != null) {
                // Update final scores inside user message in DB
                val updatedUserMsg = userMsg.copy(
                    correctedText = coachResult.correctedText,
                    explanation = coachResult.explanation,
                    improvedText = coachResult.improvedText,
                    grammarScore = coachResult.grammarScore,
                    vocabularyScore = coachResult.vocabularyScore,
                    fluencyScore = coachResult.fluencyScore,
                    confidenceScore = coachResult.confidenceScore
                )
                repository.insertMessage(updatedUserMsg)

                // 2. Insert AI message in DB
                val aiMsg = ChatMessage(
                    sessionId = sessionId,
                    sender = "ai",
                    text = coachResult.aiResponse
                )
                repository.insertMessage(aiMsg)

                // Refresh active session stats
                val updatedSession = repository.getSessionById(sessionId)
                _activeSession.value = updatedSession

                // Grant 15 XP and +2 practicing minutes for conversation interaction
                addXP(15)
                addPracticeMinutes(2)

                _isSending.value = false

                // Speak coach response
                textToSpeechManager.speak(coachResult.aiResponse)
            } else {
                _isSending.value = false
                _errorMessage.value = "Unable to connect with AI English Coach. Please check your internet connection or verify your Gemini API key in Settings!"
            }
        }
    }

    fun speakText(text: String) {
        textToSpeechManager.speak(text)
    }

    fun muteSpeech() {
        textToSpeechManager.stop()
    }

    fun adminSetUserStats(name: String, email: String, avatar: String) {
        preferenceHelper.userName = name.trim()
        preferenceHelper.userEmail = email.trim()
        preferenceHelper.userAvatarEmoji = avatar
        
        _userNameState.value = preferenceHelper.userName
        _userEmailState.value = preferenceHelper.userEmail
        _userAvatarEmojiState.value = preferenceHelper.userAvatarEmoji
    }

    fun adminSetLevelAndXP(level: Int, xp: Int) {
        preferenceHelper.userLevel = level
        preferenceHelper.userXP = xp
        _userLevel.value = level
        _userXP.value = xp
    }

    fun adminSetTodayProgress(todayXP: Int, todayMins: Int) {
        preferenceHelper.todayXpEarned = todayXP
        preferenceHelper.todayMinutesEarned = todayMins
        _todayXpEarned.value = todayXP
        _todayMinutesEarned.value = todayMins
    }

    fun adminSetStreak(streakCount: Int) {
        preferenceHelper.streakCount = streakCount
        _currentStreak.value = streakCount
    }

    fun adminToggleCompletedStreakDay(dayName: String) {
        val currentSet = preferenceHelper.completedStreakDaysOfWeek.toMutableSet()
        if (currentSet.contains(dayName)) {
            currentSet.remove(dayName)
        } else {
            currentSet.add(dayName)
        }
        preferenceHelper.completedStreakDaysOfWeek = currentSet
        _completedStreakDaysOfWeek.value = currentSet
    }

    fun adminClearAllHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
            _activeSessionId.value = null
            _activeSession.value = null
        }
    }

    fun adminInjectMockSessions() {
        viewModelScope.launch {
            val s1Id = repository.createNewSession("Job Interview")
            val s2Id = repository.createNewSession("Business English")
            val s3Id = repository.createNewSession("Travel English")

            val m1 = ChatMessage(sessionId = s1Id, sender = "user", text = "I am a software engineer.", correctedText = "I am a software engineer.", grammarScore = 95, vocabularyScore = 90, fluencyScore = 92, confidenceScore = 88)
            val m2 = ChatMessage(sessionId = s2Id, sender = "user", text = "Let us discuss quarterly profits.", correctedText = "Let us discuss quarterly profits.", grammarScore = 88, vocabularyScore = 85, fluencyScore = 90, confidenceScore = 92)
            val m3 = ChatMessage(sessionId = s3Id, sender = "user", text = "Where is checkout kiosk located?", correctedText = "Where is the checkout kiosk located?", grammarScore = 70, vocabularyScore = 75, fluencyScore = 85, confidenceScore = 80)
            
            repository.insertMessage(m1)
            repository.insertMessage(m2)
            repository.insertMessage(m3)

            addXP(50)
            addPracticeMinutes(15)
        }
    }

    fun adminFullFactoryReset() {
        viewModelScope.launch {
            repository.clearAllHistory()
            _activeSessionId.value = null
            _activeSession.value = null
            
            preferenceHelper.userName = "Fluent Learner"
            preferenceHelper.userEmail = "learner@aienglish.com"
            preferenceHelper.userPasswordPlain = "password123"
            preferenceHelper.userAvatarEmoji = "🦊"
            preferenceHelper.isLoggedIn = false
            preferenceHelper.isDarkMode = null
            preferenceHelper.streakCount = 1
            preferenceHelper.completedStreakDaysOfWeek = emptySet()
            preferenceHelper.completedCurriculumDays = emptySet()
            preferenceHelper.userXP = 0
            preferenceHelper.userLevel = 1
            preferenceHelper.dailyGoalXP = 50
            preferenceHelper.dailyGoalMinutes = 15
            preferenceHelper.todayXpEarned = 0
            preferenceHelper.todayMinutesEarned = 0

            _userNameState.value = "Fluent Learner"
            _userEmailState.value = "learner@aienglish.com"
            _userAvatarEmojiState.value = "🦊"
            _isLoggedIn.value = false
            _darkModeOverride.value = null
            _currentStreak.value = 1
            _completedStreakDaysOfWeek.value = emptySet()
            _completedCurriculumDays.value = emptySet()
            _userXP.value = 0
            _userLevel.value = 1
            _dailyGoalXP.value = 50
            _dailyGoalMinutes.value = 15
            _todayXpEarned.value = 0
            _todayMinutesEarned.value = 0

            _currentScreen.value = AppScreen.Dashboard
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechToTextManager.destroy()
        textToSpeechManager.shutdown()
    }
}
