package com.example.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.data.preferences.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class VoiceUiState(
    val isListening: Boolean = false,
    val partialText: String = "",
    val rmsDb: Float = 0f
)

class VoiceInputController(
    private val context: Context,
    private val onResultText: (String) -> Unit,
    private val onErrorMessage: (String) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeLanguage: AppLanguage = AppLanguage.EN

    private val _state = MutableStateFlow(VoiceUiState())
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    fun startListening(language: AppLanguage) {
        activeLanguage = language
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onErrorMessage(
                if (language == AppLanguage.HI)
                    "इस डिवाइस पर स्पीच रिकग्निशन उपलब्ध नहीं है। कृपया टाइप करें।"
                else
                    "Speech recognition service is not available on this device. Please type your question."
            )
            return
        }

        stopListeningInternal(cancel = true)

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _state.value = VoiceUiState(isListening = true, partialText = "")
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {
                _state.value = _state.value.copy(rmsDb = rmsdB.coerceIn(0f, 12f))
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                _state.value = _state.value.copy(isListening = false)
            }

            override fun onError(error: Int) {
                _state.value = VoiceUiState(isListening = false)
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> if (activeLanguage == AppLanguage.HI) {
                        "कोई आवाज़ नहीं सुनी गई। कृपया फिर से बोलें।"
                    } else {
                        "No speech detected. Please tap the mic and try again."
                    }
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> if (activeLanguage == AppLanguage.HI) {
                        "माइक्रोफ़ोन अनुमति आवश्यक है।"
                    } else {
                        "Microphone permission is required for voice input."
                    }
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> if (activeLanguage == AppLanguage.HI) {
                        "वॉइस रिकग्निशन के लिए नेटवर्क समस्या हुई।"
                    } else {
                        "Network error during speech recognition."
                    }
                    else -> if (activeLanguage == AppLanguage.HI) {
                        "वॉइस इनपुट शुरू नहीं हो सका (कोड $error)।"
                    } else {
                        "Could not process voice input (error $error)."
                    }
                }
                onErrorMessage(msg)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull()?.trim().orEmpty()
                _state.value = VoiceUiState(isListening = false, partialText = "")
                if (spoken.isNotEmpty()) {
                    onResultText(spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    _state.value = _state.value.copy(partialText = partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val localeTag = if (language == AppLanguage.HI) "hi-IN" else "en-IN"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        _state.value = VoiceUiState(isListening = true)
        recognizer.startListening(intent)
    }

    fun stopListening() {
        stopListeningInternal(cancel = false)
    }

    private fun stopListeningInternal(cancel: Boolean) {
        speechRecognizer?.let { recognizer ->
            try {
                if (cancel) recognizer.cancel() else recognizer.stopListening()
            } catch (_: Exception) {
            }
            if (cancel) {
                try {
                    recognizer.destroy()
                } catch (_: Exception) {
                }
                speechRecognizer = null
            }
        }
        if (cancel) {
            _state.value = VoiceUiState(isListening = false)
        }
    }

    fun destroy() {
        stopListeningInternal(cancel = true)
    }
}
