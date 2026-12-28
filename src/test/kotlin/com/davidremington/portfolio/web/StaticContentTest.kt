package com.davidremington.portfolio.web

import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpStatus
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@MicronautTest(transactional = false)
class StaticContentTest {

    @Inject
    @field:Client("/")
    lateinit var client: HttpClient

    @Test
    fun `home page is served at the root`() {
        val response = client.toBlocking().exchange(HttpRequest.GET<Any>("/"), String::class.java)

        assertEquals(HttpStatus.OK, response.status)
        assertTrue(response.contentType.get().toString().startsWith("text/html"))
        assertTrue(response.body()!!.contains("id=\"contact-form\""))
    }

    @Test
    fun `stylesheet and script are served`() {
        listOf("/css/styles.css", "/js/contact.js").forEach { path ->
            val response = client.toBlocking().exchange(HttpRequest.GET<Any>(path), String::class.java)
            assertEquals(HttpStatus.OK, response.status, path)
        }
    }

    @Test
    fun `health endpoint reports up`() {
        val response = client.toBlocking().exchange(HttpRequest.GET<Any>("/health"), String::class.java)

        assertEquals(HttpStatus.OK, response.status)
        assertTrue(response.body()!!.contains("UP"))
    }
}
