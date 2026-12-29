package com.davidremington.portfolio.site

import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpStatus
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.http.client.exceptions.HttpClientResponseException
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@MicronautTest(transactional = false)
class PageControllerTest {

    @Inject
    @field:Client("/")
    lateinit var client: HttpClient

    @Inject
    lateinit var content: SiteContent

    private fun get(path: String) = client.toBlocking().exchange(HttpRequest.GET<Any>(path), String::class.java)

    @Test
    fun `home page renders every navigable section and the contact form`() {
        val response = get("/")

        assertEquals(HttpStatus.OK, response.status)
        assertTrue(response.contentType.get().toString().startsWith("text/html"))
        val body = response.body()!!
        listOf("top", "main", "work", "experience", "toolkit", "about", "education", "exploring", "contact", "contact-form")
            .forEach { id -> assertTrue(body.contains("id=\"$id\""), "missing #$id") }
    }

    @Test
    fun `home page links to every project page`() {
        val body = get("/").body()!!

        content.projects.forEach { project ->
            assertTrue(body.contains("href=\"${project.path}\""), "missing link to ${project.path}")
        }
    }

    @Test
    fun `each project page renders its case study`() {
        content.projects.forEach { project ->
            val response = get(project.path)

            assertEquals(HttpStatus.OK, response.status, project.path)
            listOf("overview", "architecture", "decisions", "outcome")
                .forEach { id -> assertTrue(response.body()!!.contains("id=\"$id\""), "${project.path} missing #$id") }
        }
    }

    @Test
    fun `every page has a menu toggle wired to the primary menu`() {
        listOf("/", content.projects.first().path).forEach { path ->
            val body = get(path).body()!!

            assertTrue(body.contains("aria-controls=\"primary-menu\""), "$path missing menu toggle")
            assertTrue(body.contains("id=\"primary-menu\""), "$path missing primary menu")
            assertTrue(body.contains("src=\"/js/nav.js\""), "$path missing nav script")
        }
    }

    @Test
    fun `unknown project returns an html 404 page`() {
        val error = assertThrows<HttpClientResponseException> { get("/projects/does-not-exist") }

        assertEquals(HttpStatus.NOT_FOUND, error.status)
        assertTrue(error.response.getBody(String::class.java).get().contains("Page not found"))
    }
}
