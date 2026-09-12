package com.slidingpuzzle.app.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.slidingpuzzle.app.presentation.PraiseKind
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Short spoken praise lines via system TTS. No bundled audio assets required.
 *
 * All TTS work runs on a dedicated background thread — binder calls to the
 * system TTS service can block for a long time on emulators and cold starts,
 * which previously caused ANRs when invoked from the main thread.
 */
class PraiseSpeaker(context: Context) {

    private val appContext = context.applicationContext
    private val ready = AtomicBoolean(false)
    private val enabled = AtomicBoolean(true)
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "praise-tts").apply { isDaemon = true }
    }
    @Volatile private var tts: TextToSpeech? = null

    init {
        executor.execute {
            val engine = TextToSpeech(appContext) { status ->
                executor.execute { onEngineReady(status) }
            }
            tts = engine
        }
    }

    private fun onEngineReady(status: Int) {
        val engine = tts ?: return
        if (status != TextToSpeech.SUCCESS) {
            ready.set(false)
            return
        }
        val result = engine.setLanguage(Locale.US)
        val ok = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        if (ok) {
            engine.setSpeechRate(1.08f)
            engine.setPitch(1.12f)
        }
        ready.set(ok)
    }

    fun setEnabled(value: Boolean) {
        enabled.set(value)
        if (!value) {
            runCatching {
                executor.execute {
                    runCatching { tts?.stop() }
                }
            }
        }
    }

    fun speak(kind: PraiseKind) {
        if (!enabled.get() || !ready.get()) return
        val text = when (kind) {
            PraiseKind.Awesome -> "Awesome!"
            PraiseKind.Excellent -> "Excellent!"
            PraiseKind.Brilliant -> "Brilliant!"
            PraiseKind.Win -> "You did it!"
        }
        runCatching {
            executor.execute {
                if (!enabled.get() || !ready.get()) return@execute
                runCatching {
                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, kind.name)
                }
            }
        }
    }

    fun release() {
        runCatching {
            executor.execute {
                runCatching {
                    tts?.stop()
                    tts?.shutdown()
                }
                tts = null
                ready.set(false)
            }
        }
        executor.shutdown()
    }
}
