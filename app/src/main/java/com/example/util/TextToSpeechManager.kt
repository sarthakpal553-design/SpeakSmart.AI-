package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TextToSpeechManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private val prefs = PreferenceHelper(context)

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking = _isSpeaking.asStateFlow()

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState = _errorState.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.let { textToSpeech ->
                val savedCountry = prefs.ttsLocaleCountry
                val customLocale = when (savedCountry) {
                    "IN" -> Locale("en", "IN")
                    "GB" -> Locale.UK
                    "US" -> Locale.US
                    else -> Locale("en", "IN")
                }
                
                val result = if (textToSpeech.isLanguageAvailable(customLocale) >= TextToSpeech.LANG_AVAILABLE) {
                    textToSpeech.setLanguage(customLocale)
                } else {
                    textToSpeech.setLanguage(Locale.UK)
                }

                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TextToSpeechManager", "The Language is not supported or missing data!")
                    _errorState.value = "English speech synthesis engine is missing on this device."
                } else {
                    isInitialized = true
                    textToSpeech.setPitch(1.0f)
                    textToSpeech.setSpeechRate(prefs.ttsSpeedRate)
                    
                    textToSpeech.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeaking.value = false
                            Log.e("TextToSpeechManager", "TTS Speak error: $errorCode")
                        }
                    })
                }
            }
        } else {
            Log.e("TextToSpeechManager", "TTS Initialization failed!")
            _errorState.value = "Failed to initialize English Voice engine."
        }
    }

    fun updateSettings(speedRate: Float, countryCode: String) {
        prefs.ttsSpeedRate = speedRate
        prefs.ttsLocaleCountry = countryCode
        if (!isInitialized) return
        try {
            tts?.setSpeechRate(speedRate)
            val customLocale = when (countryCode) {
                "IN" -> Locale("en", "IN")
                "GB" -> Locale.UK
                "US" -> Locale.US
                else -> Locale("en", "IN")
            }
            tts?.setLanguage(customLocale)
        } catch (e: Exception) {
            Log.e("TextToSpeechManager", "Error applying new settings", e)
        }
    }

    fun speak(text: String) {
        if (!isInitialized) {
            Log.e("TextToSpeechManager", "TTS Not initialized yet!")
            return
        }

        try {
            stop() // Stop any previous speech
            val utteranceId = System.currentTimeMillis().toString()
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            _isSpeaking.value = true
        } catch (e: Exception) {
            Log.e("TextToSpeechManager", "Speak action failed", e)
            _isSpeaking.value = false
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.e("TextToSpeechManager", "Stop speak failed", e)
        }
        _isSpeaking.value = false
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
