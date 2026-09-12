package com.slidingpuzzle.app.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.slidingpuzzle.app.presentation.PraiseKind
import java.util.Locale

/**
 * Short spoken praise lines via system TTS. No bundled audio assets required.
 */
class PraiseSpeaker(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var ready: Boolean = false
    private var enabled: Boolean = true

    override fun onInit(status: Int) {
        val engine = tts ?: return
        if (status != TextToSpeech.SUCCESS) {
            ready = false
            return
        }
        val result = engine.setLanguage(Locale.US)
        ready = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
        if (ready) {
            engine.setSpeechRate(1.08f)
            engine.setPitch(1.12f)
        }
    }

    fun setEnabled(value: Boolean) {
        enabled = value
        if (!value) tts?.stop()
    }

    fun speak(kind: PraiseKind) {
        if (!enabled || !ready) return
        val text = when (kind) {
            PraiseKind.Awesome -> "Awesome!"
            PraiseKind.Excellent -> "Excellent!"
            PraiseKind.Brilliant -> "Brilliant!"
            PraiseKind.Win -> "You did it!"
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, kind.name)
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
    }
}
