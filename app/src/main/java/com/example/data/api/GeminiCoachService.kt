package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiCoachService {

    private val apiService = GeminiRetrofitClient.service
    private val moshi = GeminiRetrofitClient.moshiInstance

    suspend fun generateCoachResponse(
        mode: String,
        userMessage: String,
        history: List<ChatMessage>
    ): CoachResponseJson? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiCoachService", "Gemini API key is not configured!")
            return@withContext null
        }

        // Construct System Instruction based on correct Mode
        val modeInstructions = when {
            mode == "Daily English" -> "Chat about everyday informal topics like family, routines, hobbies, travel, and food. Be friendly, easygoing, and companionable."
            mode == "Job Interview" -> "Conduct a realistic professional Job Interview. Roleplay as an HR Manager or Technical Interviewer from a top Indian or multinational firm. Ask professional questions based on previous replies."
            mode.startsWith("Job Interview") -> {
                val role = mode.substringAfter(" - ")
                "Conduct an extremely rigorous and realistic professional job interview specifically targeting the role of: $role. Roleplay as an experienced Senior Director or Hiring Lead. Ask rolespecific standard questions and follow up closely on the structural explanation clarity, confident grammar usage, and professional vocabulary."
            }
            mode == "IELTS Speaking" -> "Conduct a structured IELTS Speaking test. Act as an official IELTS Examiner. Score strictly based on vocabulary, grammar, fluency, and presentation structure. Follow standard IELTS speaking criteria."
            mode == "Travel English" -> "Roleplay situational English for Travel. Act as hotel receptionists, flight attendants, immigration officers, taxi drivers, or tour guides."
            mode == "Business English" -> "Practice formal Business English. Roleplay as a corporate colleague, direct manager, or esteemed client. Discuss workplace updates, negotiations, or client requirements."
            else -> "General conversations about English learning."
        }

        val systemInstructionText = """
            You are 'AI English Coach', an expert and highly encouraging personal English speaking tutor dedicated to helping Indian students and job seekers achieve fluency.
            Your tone must be incredibly polite, positive, motivating, and professional. Support the user dynamically as they build confidence.
            
            Evaluate the user's LATEST message for spelling, grammatical accuracy, natural phrasing, and structure.
            Then populate the JSON schema properties EXACTLY as follows:
            - "correctedText": The user's input with spelling, grammatical, and typographical errors corrected. If the input is already perfectly correct, return the original text directly.
            - "explanation": Explain their grammatical or structural error(s) in a friendly, encouraging, and clear way (e.g. 'Instead of ... you can use ... because ...'). Focus on common issues in Indian English. If the text was perfect, write a sweet compliment reinforcing why it was excellent.
            - "improvedText": Provide an alternative way to say the user's message that sounds even more native, elevated, elegant, or professional.
            - "grammarScore": An integer rating (1-10) for grammar and syntax correctness.
            - "vocabularyScore": An integer rating (1-10) for vocabulary selection and correctness.
            - "fluencyScore": An integer rating (1-10) evaluating natural flow and coherence.
            - "confidenceScore": An integer rating (1-10) estimating verbal clarity and construct of thought.
            - "aiResponse": A direct conversational response in character as the English Coach, continuing the conversation or role-play based on the current mode and topic. Keep the response exactly 1 to 2 sentences long, make it very engaging, and ask a clear follow-up question to keep the volley natural.
            
            Strictly follow the selected mode:
            Mode: $mode
            Specific prompt: $modeInstructions
        """.trimIndent()

        // Map Chat History (ensure only valid alternating roles user -> model -> user)
        val apiContents = mutableListOf<Content>()
        
        // Take a clean window of previous messages (e.g., last 12 messages) to prevent context bloat
        val contextHistory = history.takeLast(12)
        
        for (msg in contextHistory) {
            val role = if (msg.sender == "user") "user" else "model"
            apiContents.add(
                Content(
                    parts = listOf(Part(text = msg.text)),
                    role = role
                )
            )
        }

        // Add user's latest utterance
        apiContents.add(
            Content(
                parts = listOf(Part(text = userMessage)),
                role = "user"
            )
        )

        // Construct Schema Properties
        val schemaProperties = mapOf(
            "correctedText" to SchemaProperty("STRING", "Corrected spelling or grammar of user sentence"),
            "explanation" to SchemaProperty("STRING", "Encouraging explanation of corrections or praise if flawless"),
            "improvedText" to SchemaProperty("STRING", "An elevated or more elegant expression of user message"),
            "grammarScore" to SchemaProperty("INTEGER", "Integer scoring on grammar 1-10"),
            "vocabularyScore" to SchemaProperty("INTEGER", "Integer scoring on vocabulary usage 1-10"),
            "fluencyScore" to SchemaProperty("INTEGER", "Integer scoring on sentence fluency 1-10"),
            "confidenceScore" to SchemaProperty("INTEGER", "Integer scoring on confidence and presentation 1-10"),
            "aiResponse" to SchemaProperty("STRING", "Engaging verbal coach conversational response (1-2 sentences with follow-up question)")
        )

        val coachResponseSchema = ResponseSchema(
            type = "OBJECT",
            properties = schemaProperties,
            required = schemaProperties.keys.toList()
        )

        val request = GenerateContentRequest(
            contents = apiContents,
            systemInstruction = Content(parts = listOf(Part(text = systemInstructionText))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                responseSchema = coachResponseSchema,
                temperature = 0.7
            )
        )

        try {
            val response = apiService.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                // Parse the JSON string with Moshi
                val adapter = moshi.adapter(CoachResponseJson::class.java)
                return@withContext adapter.fromJson(jsonText)
            } else {
                Log.e("GeminiCoachService", "Received empty response body from Gemini!")
                null
            }
        } catch (e: Exception) {
            Log.e("GeminiCoachService", "Error calling Gemini: ", e)
            null
        }
    }
}
