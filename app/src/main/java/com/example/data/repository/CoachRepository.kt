package com.example.data.repository

import com.example.data.local.ChatMessage
import com.example.data.local.DatabaseDao
import com.example.data.local.HistorySession
import kotlinx.coroutines.flow.Flow

class CoachRepository(private val dao: DatabaseDao) {

    val allSessions: Flow<List<HistorySession>> = dao.getAllSessions()

    fun getMessagesForSession(sessionId: Int): Flow<List<ChatMessage>> = dao.getMessagesForSession(sessionId)

    suspend fun getSessionById(sessionId: Int): HistorySession? = dao.getSessionById(sessionId)

    suspend fun createNewSession(mode: String): Int {
        val title = when (mode) {
            "Daily English" -> "Daily conversation practice"
            "Job Interview" -> "Job interview simulation"
            "IELTS Speaking" -> "IELTS speaking test practice"
            "Travel English" -> "Travel & hotel situational dialog"
            "Business English" -> "Business communication & meeting"
            else -> "$mode Session"
        }
        val session = HistorySession(
            title = title,
            mode = mode
        )
        return dao.insertSession(session).toInt()
    }

    suspend fun insertMessage(message: ChatMessage): Long {
        val messageId = dao.insertMessage(message)
        // Re-calculate session average scores based on current messages
        updateSessionAverages(message.sessionId)
        return messageId
    }

    suspend fun deleteSession(sessionId: Int) {
        dao.deleteMessagesForSession(sessionId)
        dao.deleteSession(sessionId)
    }

    suspend fun clearAllHistory() {
        dao.deleteAllMessages()
        dao.deleteAllSessions()
    }

    suspend fun insertSessionDirectly(session: HistorySession): Long {
        return dao.insertSession(session)
    }

    private suspend fun updateSessionAverages(sessionId: Int) {
        val session = dao.getSessionById(sessionId) ?: return
        val messages = dao.getMessagesSync(sessionId).filter { it.sender == "user" && it.grammarScore > 0 }
        if (messages.isEmpty()) return
        
        val totalGrammar = messages.sumOf { it.grammarScore }
        val totalVocab = messages.sumOf { it.vocabularyScore }
        val totalFluency = messages.sumOf { it.fluencyScore }
        val totalConfidence = messages.sumOf { it.confidenceScore }
        val count = messages.size.toFloat()
        
        val updatedSession = session.copy(
            avgGrammarScore = totalGrammar / count,
            avgVocabularyScore = totalVocab / count,
            avgFluencyScore = totalFluency / count,
            avgConfidenceScore = totalConfidence / count
        )
        dao.updateSession(updatedSession)
    }
}
