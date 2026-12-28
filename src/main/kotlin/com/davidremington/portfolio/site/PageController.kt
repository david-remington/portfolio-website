package com.davidremington.portfolio.site

import io.micronaut.http.HttpResponse
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.Produces
import io.micronaut.views.ModelAndView

/** Renders the site's pages from [SiteContent] with the Thymeleaf templates in `views/`. */
@Controller
@Produces(MediaType.TEXT_HTML)
class PageController(private val content: SiteContent) {

    @Get("/")
    fun home(): ModelAndView<Map<String, Any>> = ModelAndView("home", mapOf("site" to content))

    @Get("/projects/{slug}")
    fun project(slug: String): HttpResponse<ModelAndView<Map<String, Any>>> {
        val project = content.project(slug)
            ?: return HttpResponse.notFound(ModelAndView("not-found", mapOf("site" to content)))
        return HttpResponse.ok(ModelAndView("project", mapOf("site" to content, "project" to project)))
    }
}
