package com.example.presentation.screens.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.MilkEntry
import com.example.data.preferences.AppSettings
import com.example.data.repository.MilkRepository
import com.example.domain.usecase.ParseVoiceCommandUseCase
import com.example.domain.usecase.VoiceCommand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.*

enum class VoiceState { IDLE, LISTENING, PROCESSING, SUCCESS, ERROR }

class VoiceViewModel(
    private val repository: MilkRepository,
    private val parseVoiceCommandUseCase: ParseVoiceCommandUseCase
) : ViewModel(), TextToSpeech.OnInitListener {

    private val _voiceState = MutableStateFlow(VoiceState.IDLE)
    val voiceState: StateFlow<VoiceState> = _voiceState.asStateFlow()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _parsedResponse = MutableStateFlow("")
    val parsedResponse: StateFlow<String> = _parsedResponse.asStateFlow()

    private val _errorMsg = MutableStateFlow("")
    val errorMsg: StateFlow<String> = _errorMsg.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    fun initSpeech(context: Context) {
        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _voiceState.value = VoiceState.LISTENING
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        _voiceState.value = VoiceState.PROCESSING
                    }
                    override fun onError(error: Int) {
                        val message = when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                            SpeechRecognizer.ERROR_CLIENT -> "Client error"
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mic permission insufficient"
                            SpeechRecognizer.ERROR_NETWORK -> "Network error"
                            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                            SpeechRecognizer.ERROR_NO_MATCH -> "No match, try again"
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Assistant busy"
                            SpeechRecognizer.ERROR_SERVER -> "Server error"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected"
                            else -> "Mic is not available in emulator"
                        }
                        _errorMsg.value = message
                        _voiceState.value = VoiceState.ERROR
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull() ?: ""
                        _recognizedText.value = text
                        processVoiceCommand(text)
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
        }

        if (tts == null) {
            tts = TextToSpeech(context, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsInitialized = true
        }
    }

    fun startListening(tamilEnabled: Boolean) {
        _recognizedText.value = ""
        _parsedResponse.value = ""
        _errorMsg.value = ""
        _voiceState.value = VoiceState.LISTENING

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (tamilEnabled) "ta-IN" else "en-IN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        try {
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _errorMsg.value = "Speech recognition failed to start"
            _voiceState.value = VoiceState.ERROR
        }
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _voiceState.value = VoiceState.IDLE
    }

    fun processVoiceCommand(input: String) {
        _recognizedText.value = input
        _voiceState.value = VoiceState.PROCESSING

        if (input.isBlank()) {
            _errorMsg.value = "Recognized text is empty."
            _voiceState.value = VoiceState.ERROR
            return
        }

        val command = parseVoiceCommandUseCase.parse(input)
        if (command == null) {
            _errorMsg.value = "Could not parse quantity. Try saying 'one litre morning'."
            _voiceState.value = VoiceState.ERROR
            speakText("I didn't quite catch the volume. Try saying 1 litre.")
            return
        }

        viewModelScope.launch {
            val settings = repository.getSettings().first()
            val tamil = settings.tamilVoiceEnabled

            when (command) {
                is VoiceCommand.Add -> {
                    repository.updateSession(command.date, command.session, command.litres)
                    val label = if (command.session == com.example.data.repository.Session.MORNING) {
                        if (tamil) "காலை" else "morning"
                    } else {
                        if (tamil) "மாலை" else "evening"
                    }

                    _parsedResponse.value = if (tamil) {
                        "சரி! ${command.litres} லிட்டர் $label சேர்க்கப்பட்டது."
                    } else {
                        "Added ${command.litres}L to $label session."
                    }
                    _voiceState.value = VoiceState.SUCCESS
                    speakText(_parsedResponse.value, tamil)
                }
                is VoiceCommand.Edit -> {
                    repository.updateSession(command.date, command.session, command.litres)
                    val label = if (command.session == com.example.data.repository.Session.MORNING) {
                        if (tamil) "காலை" else "morning"
                    } else {
                        if (tamil) "மாலை" else "evening"
                    }

                    _parsedResponse.value = if (tamil) {
                        "சரி! $label அமர்வு ${command.litres} லிட்டராக மாற்றப்பட்டது."
                    } else {
                        "Modified $label session to ${command.litres}L."
                    }
                    _voiceState.value = VoiceState.SUCCESS
                    speakText(_parsedResponse.value, tamil)
                }
            }
        }
    }

    private fun speakText(text: String, tamil: Boolean = false) {
        if (isTtsInitialized) {
            tts?.apply {
                language = if (tamil) Locale("ta", "IN") else Locale.US
                speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer?.destroy()
        tts?.shutdown()
    }

    class Factory(
        private val repository: MilkRepository,
        private val parseVoiceCommandUseCase: ParseVoiceCommandUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VoiceViewModel(repository, parseVoiceCommandUseCase) as T
        }
    }
}
