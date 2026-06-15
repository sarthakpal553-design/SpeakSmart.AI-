package com.example.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class SpeechToTextManager(private val context: Context) {

    private var speechRecognizer: SpeechRecognizer? = null
    
    private val _isListening = MutableStateFlow(false)
    val isListening = _isListening.asStateFlow()

    private val _transcribedText = MutableStateFlow("")
    val transcribedText = _transcribedText.asStateFlow()

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState = _errorState.asStateFlow()

    // Sound volume decibels (0 to 10 approx), used for beautiful mic visual ripple animation
    private val _soundVolume = MutableStateFlow(0f)
    val soundVolume = _soundVolume.asStateFlow()

    fun startListening() {
        if (speechRecognizer == null) {
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                _errorState.value = "Speech recognition is not available on this device."
                return
            }
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(SpeechListener())
            }
        }

        _transcribedText.value = ""
        _errorState.value = null
        _soundVolume.value = 0f

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN") // Tailored for Indian accents!
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        try {
            speechRecognizer?.startListening(intent)
            _isListening.value = true
        } catch (e: Exception) {
            Log.e("SpeechToTextManager", "Failed to start speech recognizer", e)
            _errorState.value = "Failed to start speech recognizer: ${e.localizedMessage}"
            _isListening.value = false
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {
            Log.e("SpeechToTextManager", "Error stopping", e)
        }
        _isListening.value = false
        _soundVolume.value = 0f
    }

    fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    private inner class SpeechListener : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _errorState.value = null
        }

        override fun onBeginningOfSpeech() {
            _isListening.value = true
        }

        override fun onRmsChanged(rmsdB: Float) {
            // Keep volume in a nice positive float range for the UI
            _soundVolume.value = rmsdB.coerceAtLeast(0f)
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            _isListening.value = false
            _soundVolume.value = 0f
        }

        override fun onError(error: Int) {
            val message = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                SpeechRecognizer.ERROR_CLIENT -> "Client-side speech recognizer error."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Audio permission is deficient."
                SpeechRecognizer.ERROR_NETWORK -> "Network issue occurred."
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network speed timed out."
                SpeechRecognizer.ERROR_NO_MATCH -> "I couldn't hear that. Please try speaking again!"
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Mic is busy. Please try again."
                SpeechRecognizer.ERROR_SERVER -> "Google speech engine server error."
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input. Tap and speak again!"
                else -> "Speech recognition error ($error)"
            }
            
            // Only update error if we are actively expecting speech results
            if (error != SpeechRecognizer.ERROR_NO_MATCH || _transcribedText.value.isEmpty()) {
                _errorState.value = message
            }
            _isListening.value = false
            _soundVolume.value = 0f
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            if (!matches.isNullOrEmpty()) {
                _transcribedText.value = matches[0]
            }
            _isListening.value = false
            _soundVolume.value = 0f
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            if (!matches.isNullOrEmpty()) {
                _transcribedText.value = matches[0]
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }
}
