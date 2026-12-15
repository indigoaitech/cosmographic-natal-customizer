package com.sabityildizlar.app.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.sabityildizlar.app.data.AppLanguage
import java.util.Locale

class StarTtsController(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var ready = false
    private var voiceAvailable = false
    private var languageCode: String = "tr"
    var onSpeakingChanged: ((Boolean) -> Unit)? = null
    var onAvailabilityMessage: ((String?) -> Unit)? = null

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS || tts == null) {
            ready = false
            voiceAvailable = false
            onAvailabilityMessage?.invoke(unavailableMessage())
            return
        }
        ready = true
        applyLanguage(languageCode)
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onSpeakingChanged?.invoke(true)
            }

            override fun onDone(utteranceId: String?) {
                onSpeakingChanged?.invoke(false)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onSpeakingChanged?.invoke(false)
            }
        })
    }

    fun setLanguageCode(code: String) {
        languageCode = code
        if (ready) applyLanguage(code)
    }

    private fun applyLanguage(code: String) {
        val locale = AppLanguage.ttsLocale(code)
        val result = tts?.setLanguage(locale)
        voiceAvailable = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        if (!voiceAvailable) {
            onAvailabilityMessage?.invoke(missingVoiceMessage(code))
        } else {
            onAvailabilityMessage?.invoke(null)
        }
    }

    fun speak(text: String) {
        if (!ready || !voiceAvailable) {
            onAvailabilityMessage?.invoke(
                if (!ready) notReadyMessage() else missingVoiceMessage(languageCode)
            )
            return
        }
        stop()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "star-card")
    }

    fun stop() {
        tts?.stop()
        onSpeakingChanged?.invoke(false)
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
        ready = false
    }

    private fun unavailableMessage(): String =
        if (languageCode == "en") {
            "Text-to-speech could not start. You can keep reading the text."
        } else {
            "Sesli okuma başlatılamadı. Metni okuyarak devam edebilirsiniz."
        }

    private fun missingVoiceMessage(code: String): String =
        if (code == "en") {
            "No English voice on this device. You can keep reading the text."
        } else {
            "Cihazda Türkçe ses bulunamadı. Metni okuyarak devam edebilirsiniz."
        }

    private fun notReadyMessage(): String =
        if (languageCode == "en") "Text-to-speech is not ready."
        else "Sesli okuma hazır değil."
}
