# Portfolio Website

> Status: scaffolded. The Micronaut app, contact API, page templates and tests
> are in place; page copy is placeholder (`site/PlaceholderContent.kt`).

## Goals

- **Purpose:** Help land a backend engineering job.
- **Audience:** Recruiters and engineering managers.
- **Focus:** Show off backend projects built with **Java / Spring** and
  **Kotlin / Micronaut**.
- **What success looks like:** TBD

## Content

- Content and structure are modeled on an example site the owner provides.
- **Never name, link, or otherwise reference that example site in any file in
  this repo** (code, docs, comments, commit messages).
- Sections: TBD

## Tech stack

- **Stack:** the site itself is a **Kotlin / Micronaut** application. The
  codebase is part of the portfolio, so keep it clean, idiomatic and well
  tested.
- **Pages:** rendered server-side with Micronaut Views + Thymeleaf. Page HTML
  is never hand-written per page; it comes from templates and a content model:
  - **Content:** `site/SiteContent.kt` holds the data classes (highlights,
    projects, experience, and so on). `SiteContentFactory` supplies the
    `SiteContent` bean, currently from `PlaceholderContent`. Adding a card,
    project or milestone means adding an entry there, not new markup.
  - **Templates:** `src/main/resources/views`. `home.html`, `project.html` and
    `not-found.html` are pages. `fragments/layout.html` holds the shared
    `<head>`, header and footer, and `fragments/components.html` holds reusable
    parameterised fragments (`highlightCard(highlight)`, `projectCard(project)`,
    `roleCard(role)`, and so on). Reuse or add a fragment rather than
    duplicating markup.
  - **Routes:** `site/PageController.kt` serves `/` and `/projects/{slug}`
    (an unknown slug gets the HTML 404 page). Pages link to each other with
    root-relative URLs (`/#work`), so the shared header works on every page.
  - Output text with `th:text` (escaped). Avoid `th:utext` unless the content
    is trusted and needs markup.
- **Contact endpoint:** an API endpoint where visitors submit their contact
  info. It exists to demonstrate backend fundamentals, so each of these must be
  done properly, not stubbed:
  - **Input validation:** reject malformed or oversized input with clear 400
    responses.
  - **Rate limiting:** limit submissions per client and return 429 when the
    limit is exceeded.
  - **Logging:** structured logs for requests, validation failures and
    rate-limit hits, without logging personal data unnecessarily.
- **Versions:** Micronaut 5, Kotlin 2, JDK 25 (the only JDK Micronaut 5 supports),
  Gradle Kotlin DSL.
- **Persistence:** Postgres through Micronaut Data JDBC; Flyway migrations in
  `src/main/resources/db/migration`.
- **Environments:** `Application.kt` defaults to `dev` when no environment is
  set explicitly.
  - `dev` (`application-dev.yml`) uses the developer's local `pg` container at
    `localhost:5432/portfolio_site`, user `admin`, with the password taken from
    the `DEV_DB_PASSWORD` env var. Never commit the password; the repo is public.
  - Tests run as `test` and get a throwaway Postgres from Micronaut Test
    Resources (needs Docker).
  - Deployments must set `MICRONAUT_ENVIRONMENTS` explicitly.
- **Rate limiting:** Bucket4j token bucket per client in a bounded Caffeine cache
  (`ratelimit/`). State is per instance; moving to multiple instances means a
  shared store such as Redis. Don't use Micronaut's `HttpClientAddressResolver`
  for the client key: it trusts spoofable forwarding headers by default.
- **Frontend assets:** plain CSS/JS served statically from
  `src/main/resources/public`, with no frontend build step or framework. Page
  HTML lives in the templates above, not in `public/`.
- **Still to decide:** email notifications for submissions (provider depends on
  hosting).
- **Hosting / deployment:** under discussion. When deployed behind a proxy, set
  `portfolio.contact.rate-limit.client-ip-header` and `LOG_FORMAT=JSON`.

## Commands

- `DEV_DB_PASSWORD=... ./gradlew run`: start locally at http://localhost:8080
  against the `pg` container
- `./gradlew test`: run the tests

## Code conventions

- Kotlin classes that need Micronaut AOP advice (such as controllers using
  `@Valid`) must be declared `open` explicitly; KSP ignores the all-open plugin.
- Blocking work (JDBC) runs on `@ExecuteOn(TaskExecutors.BLOCKING)`.
- Never log submitted personal data; log field names, IDs, email domains and
  hashed client keys instead.
- **Domain:** `davidremington.com` (owned).

## Design direction

- Styles live in `public/css/styles.css`; design tokens are the custom
  properties at the top. Change a token rather than hard-coding a colour.
- **Dark theme only.** No light mode or theme toggle: the text colour fails
  contrast on light backgrounds.
- **Text:** headings (and the brand name) use `--heading` (near-white
  `#fafafa`). Body text uses `--text` (`#3DDC84`). Secondary text (meta,
  captions, descriptions, tags, footer links) uses `--muted` (grey).
- **Accent:** `--accent` is the same green as body text and marks buttons,
  eyebrows, links, badges, icon tiles and the timeline. Because it matches body
  text, show emphasis with fills, borders or weight, not colour alone. Text on
  green fills uses `--accent-ink`.
- **Header:** sticky at every width. At 720px and below, `js/nav.js` collapses
  the links into a menu toggled by a button (closes on link, Escape, outside
  click). Without JavaScript the links wrap and the header stops sticking, so
  in-page anchors aren't hidden. Keep the 720px breakpoint in `nav.js` and
  `styles.css` in step.
- **Brand mark:** the `brandMark` fragment is a placeholder (dashed tile) until
  a logo exists. Keep the hero free of decorative graphics.
- **Font:** Plus Jakarta Sans, loaded from Google Fonts in
  `fragments/layout.html`.
- **Icons:** Lucide (ISC) symbols in the sprite `public/img/icons.svg`, rendered
  with the `svgIcon(name)` fragment. Add icons to the sprite rather than
  inlining SVGs.
- **Accessibility:** keep text contrast at WCAG AA (4.5:1) or better, keep
  visible `:focus-visible` outlines and the skip link, and label icon-only
  links.

## Repository conventions

- **Remote:** `origin` is `git@github-work:david-remington/portfolio-website.git`
  (public). Push through the `github-work` SSH alias in `~/.ssh/config`, not
  plain `github.com`, or SSH won't use the right key.
- **Commit identity:** personal (`setgithome` alias sets user.name and user.email
  for this repo).
- **Branching:** GitLab Flow with environment branches (full description in
  `README.md`). Changes only flow downstream:
  `feature/*` → PR → `main` → PR → `staging` → PR → `production`.
  - Start every change on a new branch from an up-to-date `main`, prefixed
    `feature/`, `fix/`, `chore/` or `docs/`, then open a PR into `main` with
    `gh pr create --base main`.
  - Promote with PRs from `main` into `staging`, and from `staging` into
    `production`. Never open a PR from a feature branch into `staging` or
    `production`, and never merge back upstream.
  - Hotfixes also go to `main` first. If production can't wait, cherry-pick the
    fix from `main` into a branch off `production` and PR it there.
  - All three branches are protected on GitHub: PRs required (no approval
    needed), admins included, no force pushes or deletions, conversations must
    be resolved. Direct `git push` to them will be rejected.
  - Delete feature branches after merging.
- **IDE:** IntelliJ IDEA. Shared `.idea/` files and `portfolio-website.iml` are
  tracked; per-user IDE files and macOS files are ignored via `.gitignore`.

## Open questions

- TBD
