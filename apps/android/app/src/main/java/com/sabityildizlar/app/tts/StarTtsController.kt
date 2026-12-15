package com.sabityildizlar.app.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class StarTtsController(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var turkishAvailable = false
    var onSpeakingChanged: ((Boolean) -> Unit)? = null
    var onAvailabilityMessage: ((String?) -> Unit)? = null

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS || tts == null) {
            ready = false
            turkishAvailable = false
            onAvailabilityMessage?.invoke("Sesli okuma başlatılamadı. Metni okuyarak devam edebilirsiniz.")
            return
        }
        val result = tts?.setLanguage(Locale("tr", "TR"))
        turkishAvailable = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        ready = true
        if (!turkishAvailable) {
            onAvailabilityMessage?.invoke(
                "Cihazda Türkçe ses bulunamadı. Metni okuyarak devam edebilirsiniz."
            )
        } else {
            onAvailabilityMessage?.invoke(null)
        }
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

    fun speak(text: String) {
        if (!ready || !turkishAvailable) {
            onAvailabilityMessage?.invoke(
                if (!ready) "Sesli okuma hazır değil."
                else "Cihazda Türkçe ses bulunamadı. Metni okuyarak devam edebilirsiniz."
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

    fun isTurkishAvailable(): Boolean = turkishAvailable
}
