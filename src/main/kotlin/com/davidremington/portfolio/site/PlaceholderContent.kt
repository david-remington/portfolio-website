package com.davidremington.portfolio.site

import io.micronaut.context.annotation.Factory
import jakarta.inject.Singleton

/** Supplies the site's content. Placeholder copy until the real content is written. */
@Factory
class SiteContentFactory {

    @Singleton
    fun siteContent(): SiteContent = PlaceholderContent.site
}

internal object PlaceholderContent {

    private fun project(slug: String, featured: Boolean = false) = Project(
        slug = slug,
        title = "[Project]",
        summary = "[One or two sentences on the problem and the result.]",
        tags = listOf("[Tech]", "[Tech]", "[Tech]"),
        featured = featured,
        sourceUrl = null,
        overview = "[The problem, who it is for, and the constraints.]",
        architecture = Architecture(
            diagramDescription = "[Architecture diagram description]",
            caption = "[Architecture overview]",
            components = List(3) { Component("[Component]", "[Responsibility]") },
        ),
        decisions = List(2) { "[Decision and trade-off]" },
        outcome = "[Results, what you learned, what you would do next.]",
    )

    val site = SiteContent(
        owner = "David Remington",
        resumeUrl = "/resume.pdf",
        sourceUrl = "https://github.com/david-remington/portfolio-website",
        profiles = listOf(
            Link("GitHub", "https://github.com/david-remington", icon = "github"),
            Link("[LinkedIn]", "#", icon = "linkedin"),
        ),
        hero = Hero(
            role = "Backend engineer",
            tagline = "[Tagline]",
            intro = "[Short introduction: what you build and what you care about.]",
        ),
        highlights = listOf(
            Highlight("[Highlight headline]", "[Supporting line]", "#experience"),
            Highlight("[Highlight headline]", "[Supporting line]", "#about"),
        ),
        projects = listOf(
            project("project-one", featured = true),
            project("project-two"),
            project("project-three"),
        ),
        experience = listOf(
            Role(
                title = "[Role]",
                company = "[Company]",
                start = "[Start]",
                end = "[End]",
                points = List(3) { "[Responsibility or achievement]" },
                stack = listOf("[Tech]", "[Tech]", "[Tech]"),
            ),
        ),
        beyondTheCode = "[Non-technical growth: collaboration, ownership, communication.]",
        toolkit = listOf(
            "Backend" to "server",
            "Databases" to "database",
            "Messaging" to "layers",
            "DevOps & CI/CD" to "rocket",
            "Frontend" to "code",
            "Everyday tools" to "wrench",
        ).map { (name, icon) -> SkillGroup(name, listOf("[Item]", "[Item]", "[Item]"), icon) },
        about = About(
            paragraphs = List(2) { "[Narrative paragraph.]" },
            milestones = List(5) { Milestone("[Year]", "[Milestone]") },
            inPractice = "[How this shows up in day-to-day work.]",
        ),
        education = listOf(
            Education("[Degree]", "[Institution]", "[Dates]", "[Grade]", "[Relevant coursework.]"),
        ),
        exploring = List(4) { Topic("[Topic]", "[Why and what.]") },
        contactIntro = "[Invitation to get in touch.]",
    )
}
