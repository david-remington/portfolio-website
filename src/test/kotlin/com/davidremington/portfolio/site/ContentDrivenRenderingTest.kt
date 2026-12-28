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
        )
    }

    companion object {
        const val SWITCH = "test.custom-site-content"
    }
}
