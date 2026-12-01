package com.example.voice

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class VoiceAssistantManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var initialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            initialized = status == TextToSpeech.SUCCESS
            if (!initialized) {
                Log.w(TAG, "TextToSpeech initialization failed with status=$status")
            } else {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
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
                })
            }
        }
    }

    fun speak(text: String, language: AppLanguage) {
        if (!initialized || text.isBlank()) return
        val locale = when (language) {
            AppLanguage.ENGLISH -> Locale.forLanguageTag("en-IN")
            AppLanguage.KANNADA -> Locale.forLanguageTag("kn-IN")
            AppLanguage.HINDI -> Locale.forLanguageTag("hi-IN")
        }
        val langResult = tts?.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(Locale.forLanguageTag("en-IN"))
        }
        tts?.setSpeechRate(0.92f)
        val utteranceId = UUID.randomUUID().toString()
        _isSpeaking.value = true
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        _isSpeaking.value = false
    }

    companion object {
        private const val TAG = "VoiceAssistantManager"

        fun createSpeechIntent(language: AppLanguage, prompt: String): Intent {
            val localeTag = when (language) {
                AppLanguage.ENGLISH -> "en-IN"
                AppLanguage.KANNADA -> "kn-IN"
                AppLanguage.HINDI -> "hi-IN"
            }
            return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            }
        }

        fun resolveVoiceNavigationRoute(spokenText: String): String? {
            val lower = spokenText.lowercase(Locale.ROOT)
            return when {
                lower.contains("eligib") || lower.contains("check") ||
                    lower.contains("ಅರ್ಹ") || lower.contains("पात्र") -> "eligibility"
                lower.contains("scheme") || lower.contains("pension") || lower.contains("insurance") ||
                    lower.contains("ಯೋಜನೆ") || lower.contains("योजना") -> "schemes"
                lower.contains("app") || lower.contains("track") || lower.contains("checklist") ||
                    lower.contains("ಅರ್ಜಿ") || lower.contains("आवेदन") -> "applications"
                lower.contains("assist") || lower.contains("chat") || lower.contains("help") ||
                    lower.contains("ಸಹಾಯ") || lower.contains("सहायक") -> "assistant"
                lower.contains("centre") || lower.contains("center") || lower.contains("csc") || lower.contains("near") ||
                    lower.contains("ಕೇಂದ್ರ") || lower.contains("केंद्र") -> "centres"
                lower.contains("profile") || lower.contains("account") ||
                    lower.contains("ಪ್ರೊಫೈಲ್") || lower.contains("प्रोफ़ाइल") -> "profile"
                lower.contains("home") || lower.contains("ಮುಖಪುಟ") || lower.contains("होम") -> "home"
                else -> null
            }
        }
    }
}
