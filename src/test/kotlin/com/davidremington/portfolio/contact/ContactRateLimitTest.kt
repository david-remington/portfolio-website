package com.davidremington.portfolio.contact

import io.micronaut.context.annotation.Property
import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.http.client.exceptions.HttpClientResponseException
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@MicronautTest(transactional = false)
@Property(name = "portfolio.contact.rate-limit.capacity", value = "2")
class ContactRateLimitTest {

    @Inject
    @field:Client("/")
    lateinit var client: HttpClient

    @Test
    fun `requests over capacity get 429, even with spoofed forwarding headers`() {
        val blocking = client.toBlocking()

        val first = blocking.exchange(validSubmission("203.0.113.1"), String::class.java)
        assertEquals(HttpStatus.ACCEPTED, first.status)
        assertEquals("2", first.header("X-RateLimit-Limit"))
        assertEquals("1", first.header("X-RateLimit-Remaining"))

        val second = blocking.exchange(validSubmission("203.0.113.2"), String::class.java)
        assertEquals("0", second.header("X-RateLimit-Remaining"))

        // A different X-Forwarded-For on each request must not reset the limit,
        // because no trusted proxy header is configured.
        val error = assertThrows<HttpClientResponseException> {
            blocking.exchange(validSubmission("203.0.113.3"), String::class.java)
        }
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, error.status)
        assertTrue(error.response.contentType.get().toString().startsWith("application/problem+json"))
        val retryAfter = error.response.header("Retry-After")
        assertNotNull(retryAfter)
        assertTrue(retryAfter!!.toLong() > 0)
    }

    private fun validSubmission(spoofedIp: String) =
        HttpRequest.POST(
            "/api/contact",
            mapOf("name" to "Ada", "email" to "ada@example.com", "message" to "Hello, let's talk about a role."),
        )
            .contentType(MediaType.APPLICATION_JSON)
            .header("X-Forwarded-For", spoofedIp)
}
