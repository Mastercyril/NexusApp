package com.example.modelife

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * CyrilLinkManager handles voice conversation and audio synthesis for Cyril Link (PAL).
 */
class CyrilLinkManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _lastSpokenText = MutableStateFlow("Chamber presence initialized. QAI2 v18 kernel online.")
    val lastSpokenText: StateFlow<String> = _lastSpokenText.asStateFlow()

    private val _recognizedTranscript = MutableStateFlow("")
    val recognizedTranscript: StateFlow<String> = _recognizedTranscript.asStateFlow()

    private val _audioWaveAmplitudes = MutableStateFlow<List<Float>>(List(16) { 0.2f })
    val audioWaveAmplitudes: StateFlow<List<Float>> = _audioWaveAmplitudes.asStateFlow()

    init {
        try {
            tts = TextToSpeech(context, this)
        } catch (_: Exception) {
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setPitch(0.95f)
            tts?.setSpeechRate(1.02f)
        }
    }

    fun speak(text: String, onComplete: (() -> Unit)? = null) {
        _lastSpokenText.value = text
        _isSpeaking.value = true
        val cleanText = text.replace(Regex("[*#`_~]"), " ").take(400)
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "cyril_link_tts")
        // Generate simulated dynamic speech wave
        _audioWaveAmplitudes.value = List(16) { (0.3f + (Math.random().toFloat() * 0.7f)) }
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
        _audioWaveAmplitudes.value = List(16) { 0.15f }
    }

    fun startListening(onResult: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _recognizedTranscript.value = "Speech recognition unavailable on this device."
            return
        }

        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toString())
            }

            recognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {
                    val norm = (rmsdB / 12.0f).coerceIn(0.1f, 1.0f)
                    _audioWaveAmplitudes.value = List(16) { (norm * (0.4f + Math.random().toFloat() * 0.6f)) }
                }
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    _isListening.value = false
                }
                override fun onError(error: Int) {
                    _isListening.value = false
                }
                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull() ?: ""
                    if (text.isNotBlank()) {
                        _recognizedTranscript.value = text
                        onResult(text)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            recognizer?.startListening(intent)
        } catch (_: Exception) {
            _isListening.value = false
        }
    }

    fun stopListening() {
        recognizer?.stopListening()
        _isListening.value = false
    }

    fun destroy() {
        tts?.stop()
        tts?.shutdown()
        recognizer?.destroy()
    }
}
