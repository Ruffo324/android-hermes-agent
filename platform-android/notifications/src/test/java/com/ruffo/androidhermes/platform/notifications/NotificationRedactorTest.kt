package com.ruffo.androidhermes.platform.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationRedactorTest {
    @Test
    fun redactsEmailPhoneAndOtpLikeNumbers() {
        val result = NotificationRedactor.redact("Email user@example.com, call +1 415 555 1212, code 123456")

        assertTrue(result.changed)
        assertEquals("Email [redacted-email], call [redacted-phone], code [redacted-number]", result.value)
    }

    @Test
    fun mapperUsesExtrasFallbackAndMarksRedaction() {
        val event = NotificationEventMapper().map(
            RawNotification(
                packageName = "com.example",
                title = "Bank",
                text = null,
                postedAtEpochMillis = 42,
                extras = mapOf("android.text" to "token: abcdef12345")
            )
        )

        assertEquals("com.example", event.sourcePackage)
        assertEquals("token [redacted-secret]", event.redactedText)
        assertTrue(event.redactionApplied)
    }
}
