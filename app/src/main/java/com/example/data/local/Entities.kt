package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_sessions")
data class HistorySession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val mode: String,
    val timestamp: Long = System.currentTimeMillis(),
    val avgGrammarScore: Float = 0f,
    val avgVocabularyScore: Float = 0f,
    val avgFluencyScore: Float = 0f,
    val avgConfidenceScore: Float = 0f
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Int,
    val sender: String, // "user" or "ai"
    val text: String,
    val correctedText: String? = null,
    val explanation: String? = null,
    val improvedText: String? = null,
    val grammarScore: Int = 0,
    val vocabularyScore: Int = 0,
    val fluencyScore: Int = 0,
    val confidenceScore: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
