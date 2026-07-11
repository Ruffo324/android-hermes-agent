package com.ruffo.androidhermes.platform.speech

data class SpeechAvailability(
    val recognitionAvailable: Boolean,
    val synthesisAvailable: Boolean,
    val reason: String? = null
)

data class SpeechRecognitionRequest(
    val localeTag: String = "en-US",
    val partialResults: Boolean = true,
    val maxDurationMillis: Long? = null
)

sealed class SpeechRecognitionResult {
    data class FinalTranscript(val text: String, val confidence: Float? = null) : SpeechRecognitionResult()
    data class PartialTranscript(val text: String) : SpeechRecognitionResult()
    data class Unavailable(val reason: String) : SpeechRecognitionResult()
    data class Error(val message: String, val recoverable: Boolean = true) : SpeechRecognitionResult()
}

data class SpeechSynthesisRequest(
    val text: String,
    val localeTag: String = "en-US"
)

interface SpeechAdapter {
    fun availability(): SpeechAvailability
    fun recognize(request: SpeechRecognitionRequest): Sequence<SpeechRecognitionResult>
    fun speak(request: SpeechSynthesisRequest): Result<Unit>
}

class NoOpSpeechAdapter(
    private val reason: String = "Speech adapter is not wired yet."
) : SpeechAdapter {
    override fun availability(): SpeechAvailability = SpeechAvailability(
        recognitionAvailable = false,
        synthesisAvailable = false,
        reason = reason
    )

    override fun recognize(request: SpeechRecognitionRequest): Sequence<SpeechRecognitionResult> =
        sequenceOf(SpeechRecognitionResult.Unavailable(reason))

    override fun speak(request: SpeechSynthesisRequest): Result<Unit> = Result.failure(IllegalStateException(reason))
}
