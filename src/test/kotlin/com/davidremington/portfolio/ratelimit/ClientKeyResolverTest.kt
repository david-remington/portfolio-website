package com.davidremington.portfolio.ratelimit

import io.micronaut.http.HttpRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class ClientKeyResolverTest {

    @Test
    fun `configured proxy header uses the rightmost entry, not the client-supplied one`() {
        val resolver = ClientKeyResolver(ContactRateLimitConfig().apply { clientIpHeader = "X-Forwarded-For" })
        val request = HttpRequest.POST("/api/contact", "")
            .header("X-Forwarded-For", "1.2.3.4, 198.51.100.7")

        assertEquals("198.51.100.7", resolver.resolve(request))
    }

    @Test
    fun `fingerprint is stable, short, and does not contain the address`() {
        val resolver = ClientKeyResolver(ContactRateLimitConfig())

        val fingerprint = resolver.fingerprint("198.51.100.7")

        assertEquals(fingerprint, resolver.fingerprint("198.51.100.7"))
        assertNotEquals(fingerprint, resolver.fingerprint("198.51.100.8"))
        assertEquals(12, fingerprint.length)
        assertFalse(fingerprint.contains("198"))
    }
}
