package com.davidremington.portfolio.contact

import io.micronaut.context.annotation.Property
import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.http.client.exceptions.HttpClientResponseException
import io.micronaut.json.JsonMapper
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@MicronautTest(transactional = false)
@Property(name = "portfolio.contact.rate-limit.enabled", value = "false")
class ContactControllerTest {

    @Inject
    @field:Client("/")
    lateinit var client: HttpClient

    @Inject
    lateinit var repository: ContactSubmissionRepository

    @Inject
    lateinit var jsonMapper: JsonMapper

    @BeforeEach
    fun clean() = repository.deleteAll()

    @Test
    fun `valid submission is accepted and stored trimmed`() {
        val response = client.toBlocking().exchange(
            post(mapOf("name" to "  Ada Lovelace ", "email" to "ada@example.com", "company" to "   ", "message" to "Hello, let's talk about a role.")),
            ContactResponse::class.java,
        )

        assertEquals(HttpStatus.ACCEPTED, response.status)
        assertEquals("received", response.body()?.status)

        val stored = repository.findAll().single()
        assertEquals("Ada Lovelace", stored.name)
        assertEquals("ada@example.com", stored.email)
        assertNull(stored.company, "blank company should be stored as null")
        assertNotNull(stored.createdAt)
    }

    @Test
    fun `missing and malformed fields return a problem response naming each field`() {
        val error = assertThrows<HttpClientResponseException> {
            client.toBlocking().exchange(post(mapOf("email" to "not-an-email", "message" to "short")), String::class.java)
        }

        assertEquals(HttpStatus.BAD_REQUEST, error.status)
        assertTrue(error.response.contentType.get().toString().startsWith("application/problem+json"))
        assertEquals(setOf("name", "email", "message"), violatedFields(error))
        assertEquals(0, repository.count())
    }

    @Test
    fun `oversized message is rejected`() {
        val error = assertThrows<HttpClientResponseException> {
            client.toBlocking().exchange(
                post(mapOf("name" to "Ada", "email" to "ada@example.com", "message" to "x".repeat(ContactRequest.MAX_MESSAGE + 1))),
                String::class.java,
            )
        }

        assertEquals(HttpStatus.BAD_REQUEST, error.status)
        assertEquals(setOf("message"), violatedFields(error))
    }

    @Test
    fun `non-JSON body is rejected with 415`() {
        val error = assertThrows<HttpClientResponseException> {
            client.toBlocking().exchange(
                HttpRequest.POST("/api/contact", "name=Ada").contentType(MediaType.TEXT_PLAIN),
                String::class.java,
            )
        }

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, error.status)
    }

    private fun post(body: Map<String, String>) =
        HttpRequest.POST("/api/contact", body).contentType(MediaType.APPLICATION_JSON)

    @Suppress("UNCHECKED_CAST")
    private fun violatedFields(error: HttpClientResponseException): Set<String> {
        val body = error.response.getBody(String::class.java).orElseThrow()
        val problem = jsonMapper.readValue(body, Map::class.java) as Map<String, Any?>
        val violations = problem["violations"] as List<Map<String, Any?>>
        return violations.map { (it["field"] as String).substringAfterLast('.') }.toSet()
    }
}
