package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class ArabicTtsHelper(context: Context) {

  private val _isArabicVoiceAvailable = MutableStateFlow(false)
  val isArabicVoiceAvailable: StateFlow<Boolean> = _isArabicVoiceAvailable.asStateFlow()

  private var tts: TextToSpeech? = null
  private var initialized = false

  init {
    tts = TextToSpeech(context.applicationContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        val engine = tts
        val arLocale = Locale.forLanguageTag("ar-SA")
        val res = engine?.setLanguage(arLocale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
          val fallback = engine?.setLanguage(Locale.forLanguageTag("ar"))
          initialized = fallback != TextToSpeech.LANG_MISSING_DATA && fallback != TextToSpeech.LANG_NOT_SUPPORTED
        } else {
          initialized = true
        }
        engine?.setSpeechRate(0.85f)
        _isArabicVoiceAvailable.value = initialized
      } else {
        initialized = false
        _isArabicVoiceAvailable.value = false
      }
    }
  }

  fun speak(text: String): Boolean {
    if (!initialized || text.isBlank()) return false
    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "abjad_${System.currentTimeMillis()}")
    return true
  }

  fun shutdown() {
    tts?.stop()
    tts?.shutdown()
    tts = null
    initialized = false
  }
}
