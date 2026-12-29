package com.davidremington.portfolio.site

import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Property
import io.micronaut.context.annotation.Replaces
import io.micronaut.context.annotation.Requires
import io.micronaut.http.HttpRequest
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Pages are driven entirely by [SiteContent]: new entries render with no template changes. */
@MicronautTest(transactional = false)
@Property(name = ContentDrivenRenderingTest.SWITCH, value = "true")
class ContentDrivenRenderingTest {

    @Inject
    @field:Client("/")
    lateinit var client: HttpClient

    @Test
    fun `renders one highlight card per content entry`() {
        val body = client.toBlocking().retrieve(HttpRequest.GET<Any>("/"), String::class.java)

        assertEquals(3, Regex("""class="card highlight-card"""").findAll(body).count())
        assertTrue(body.contains("First highlight"))
        assertTrue(body.contains("Second highlight"))
    }

    @Test
    fun `renders one role card per experience entry on the timeline, in order`() {
        val body = client.toBlocking().retrieve(HttpRequest.GET<Any>("/"), String::class.java)
        val timeline = body.substringAfter("<ol class=\"timeline\">").substringBefore("</ol>")

        assertEquals(ROLES.size, Regex("""<li>\s*<article class="card role-card">""").findAll(timeline).count())

        val positions = ROLES.map { role -> timeline.indexOf(">${role.title}<") }
        assertTrue(positions.none { it < 0 }, "every role title is on the timeline")
        assertEquals(positions.sorted(), positions, "roles appear in content order")

        ROLES.forEach { role ->
            assertTrue(timeline.contains(role.company), "missing company for ${role.title}")
            role.points.forEach { point -> assertTrue(timeline.contains(point), "missing point for ${role.title}") }
            assertTrue(timeline.contains(role.stack.joinToString(", ")), "missing stack for ${role.title}")
        }
    }

    @Test
    fun `escapes content rather than injecting it as markup`() {
        val body = client.toBlocking().retrieve(HttpRequest.GET<Any>("/"), String::class.java)

        assertFalse(body.contains("<script>alert(1)</script>"))
        assertTrue(body.contains("&lt;script&gt;alert(1)&lt;/script&gt;"))
    }

    @Factory
    @Requires(property = SWITCH, value = "true")
    class CustomContentFactory {

        @Singleton
        @Replaces(SiteContent::class)
        fun content(): SiteContent = PlaceholderContent.site.copy(
            highlights = listOf(
                Highlight("First highlight", "One", "#experience"),
                Highlight("Second highlight", "Two", "#about"),
                Highlight("<script>alert(1)</script>", "Three", "#work"),
            ),
            experience = ROLES,
        )
    }

    companion object {
        const val SWITCH = "test.custom-site-content"

        /** Roles with different numbers of points and stack items, newest first. */
        val ROLES = listOf(
            Role("Staff Engineer", "Acme", "2025", "Present", listOf("Led the platform team"), listOf("Kotlin", "Micronaut")),
            Role(
                "Senior Engineer", "Globex", "2022", "2025",
                listOf("Cut p99 latency", "Ran on-call"),
                listOf("Java", "Spring", "Postgres"),
            ),
            Role(
                "Backend Developer", "Initech", "2019", "2022",
                listOf("Built the billing API", "Wrote integration tests", "Mentored interns"),
                listOf("Java"),
            ),
        )
    }
}
