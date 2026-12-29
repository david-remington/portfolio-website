package com.davidremington.portfolio.site

/**
 * Everything the pages render. Templates only lay this out, so adding a card,
 * project or milestone means adding an entry here, not writing new markup.
 */
data class SiteContent(
    val owner: String,
    val resumeUrl: String,
    /** Where this site's own source code lives. */
    val sourceUrl: String,
    val profiles: List<Link>,
    val hero: Hero,
    val highlights: List<Highlight>,
    val projects: List<Project>,
    val experience: List<Role>,
    val beyondTheCode: String,
    val toolkit: List<SkillGroup>,
    val about: About,
    val education: List<Education>,
    val exploring: List<Topic>,
    val contactIntro: String,
) {
    init {
        require(projects.map { it.slug }.toSet().size == projects.size) { "Project slugs must be unique" }
    }

    /** The owner's name split so the last name can sit on its own line. */
    val ownerLeadingNames: String get() = owner.substringBeforeLast(' ', missingDelimiterValue = "")
    val ownerLastName: String get() = owner.substringAfterLast(' ')

    val featuredProject: Project? get() = projects.firstOrNull { it.featured }
    val otherProjects: List<Project> get() = projects.filterNot { it == featuredProject }

    fun project(slug: String): Project? = projects.firstOrNull { it.slug == slug }
}

/** [icon] names a symbol in `public/img/icons.svg`. */
data class Link(val label: String, val href: String, val icon: String? = null)

data class Hero(
    val role: String,
    val tagline: String,
    val intro: String,
)

data class Highlight(
    val headline: String,
    val subline: String,
    val href: String,
)

data class Project(
    val slug: String,
    val title: String,
    val summary: String,
    val tags: List<String>,
    val featured: Boolean = false,
    val sourceUrl: String? = null,
    val overview: String,
    val architecture: Architecture,
    val decisions: List<String>,
    val outcome: String,
) {
    init {
        require(SLUG.matches(slug)) { "Project slug '$slug' must be lowercase letters, digits and hyphens" }
    }

    val path: String get() = "/projects/$slug"

    private companion object {
        val SLUG = Regex("[a-z0-9]+(-[a-z0-9]+)*")
    }
}

data class Architecture(
    val diagramDescription: String,
    val caption: String,
    val components: List<Component>,
)

data class Component(val name: String, val responsibility: String)

data class Role(
    val title: String,
    val company: String,
    val start: String,
    val end: String,
    val points: List<String>,
    val stack: List<String>,
)

/** [icon] names a symbol in `public/img/icons.svg`. */
data class SkillGroup(val name: String, val items: List<String>, val icon: String = "layers")

data class About(
    val paragraphs: List<String>,
    val milestones: List<Milestone>,
    val inPractice: String,
)

data class Milestone(val year: String, val text: String)

data class Education(
    val degree: String,
    val institution: String,
    val dates: String,
    val grade: String?,
    val coursework: String,
)

data class Topic(val title: String, val description: String)
