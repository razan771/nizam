package com.nizam.app.notification

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.coroutines.resume

data class VoiceGenerationRequest(
    val alarmId: Long,
    val recipientName: String,
    val promptOrText: String,
    val locale: String = "ar",
    val styleHint: String = "هادئ وودود"
)

data class VoiceGenerationResult(
    val localAudioUri: String?,
    val spokenScript: String,
    val isFallback: Boolean,
    val errorMessage: String? = null
)

interface VoiceGenerator {
    suspend fun generate(request: VoiceGenerationRequest): VoiceGenerationResult
}

class SmartVoiceGenerator(context: Context) : VoiceGenerator {
    private val appContext = context.applicationContext

    override suspend fun generate(request: VoiceGenerationRequest): VoiceGenerationResult =
        withContext(Dispatchers.Main.immediate) {
            val alarmDirectory = File(appContext.filesDir, "alarms")
            if (!alarmDirectory.exists() && !alarmDirectory.mkdirs()) {
                return@withContext fallback(request, "تعذر إنشاء مجلد ملفات المنبهات.")
            }
            val audioFile = File(alarmDirectory, "alarm_${request.alarmId}.mp3")
            suspendCancellableCoroutine { continuation ->
                var speech: TextToSpeech? = null
                fun finish(result: VoiceGenerationResult) {
                    if (continuation.isActive) continuation.resume(result)
                    speech?.shutdown()
                    speech = null
                }

                speech = TextToSpeech(appContext) { status ->
                    val engine = speech
                    if (status != TextToSpeech.SUCCESS || engine == null) {
                        finish(fallback(request, "تعذر تهيئة محرك النطق المحلي."))
                        return@TextToSpeech
                    }
                    engine.setSpeechRate(if (request.styleHint.contains("صباح")) 1f else 0.92f)
                    val languageResult = engine.setLanguage(Locale.forLanguageTag(request.locale))
                    if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
                        languageResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        finish(fallback(request, "اللغة العربية غير متاحة في محرك النطق على هذا الجهاز."))
                        return@TextToSpeech
                    }
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            val result = if (audioFile.exists() && audioFile.length() > 0L) {
                                VoiceGenerationResult(
                                    localAudioUri = audioFile.absolutePath,
                                    spokenScript = request.promptOrText,
                                    isFallback = false
                                )
                            } else {
                                fallback(request, "لم ينتج محرك النطق ملفاً صوتياً صالحاً.")
                            }
                            finish(result)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            finish(fallback(request, "تعذر توليد الصوت محلياً."))
                        }
                    })
                    val result = engine.synthesizeToFile(
                        request.promptOrText,
                        Bundle(),
                        audioFile,
                        "alarm_${request.alarmId}"
                    )
                    if (result == TextToSpeech.ERROR) {
                        finish(fallback(request, "تعذر بدء توليد الصوت المحلي."))
                    }
                }
                continuation.invokeOnCancellation {
                    speech?.stop()
                    speech?.shutdown()
                    speech = null
                }
            }
        }

    private fun fallback(request: VoiceGenerationRequest, error: String) = VoiceGenerationResult(
        localAudioUri = null,
        spokenScript = request.promptOrText,
        isFallback = true,
        errorMessage = error
    )
}
