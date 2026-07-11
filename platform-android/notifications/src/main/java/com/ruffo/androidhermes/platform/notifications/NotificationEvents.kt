package com.ruffo.androidhermes.platform.notifications

data class RawNotification(
    val packageName: String,
    val title: String?,
    val text: String?,
    val postedAtEpochMillis: Long,
    val extras: Map<String, String?> = emptyMap()
)

data class NotificationEvent(
    val sourcePackage: String,
    val title: String?,
    val redactedText: String?,
    val postedAtEpochMillis: Long,
    val redactionApplied: Boolean
)

object NotificationRedactor {
    private val emailRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val phoneRegex = Regex("(?<!\\d)(?:\\+?\\d[\\d .()\\-]{7,}\\d)(?!\\d)")
    private val tokenRegex = Regex("(?i)\\b(api[_-]?key|token|password|passcode)\\s*[:=]\\s*[A-Za-z0-9._\\-]{4,}\\b")
    private val longNumberRegex = Regex("(?<!\\d)\\d{6,}(?!\\d)")

    fun redact(input: String?): RedactionResult {
        if (input == null) return RedactionResult(null, false)
        var redacted = input
        redacted = emailRegex.replace(redacted, "[redacted-email]")
        redacted = phoneRegex.replace(redacted, "[redacted-phone]")
        redacted = tokenRegex.replace(redacted) { match ->
            val label = match.value.substringBefore(':').substringBefore('=').trim()
            "$label [redacted-secret]"
        }
        redacted = longNumberRegex.replace(redacted, "[redacted-number]")
        return RedactionResult(redacted, redacted != input)
    }
}

data class RedactionResult(val value: String?, val changed: Boolean)

class NotificationEventMapper(
    private val redactor: NotificationRedactor = NotificationRedactor
) {
    fun map(raw: RawNotification): NotificationEvent {
        val text = raw.text ?: raw.extras["android.text"]
        val redacted = redactor.redact(text)
        return NotificationEvent(
            sourcePackage = raw.packageName,
            title = redactor.redact(raw.title).value,
            redactedText = redacted.value,
            postedAtEpochMillis = raw.postedAtEpochMillis,
            redactionApplied = redacted.changed
        )
    }
}
