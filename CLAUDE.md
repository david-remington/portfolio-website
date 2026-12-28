# Portfolio Website

> Status: scaffolded. The Micronaut app, contact API and tests are in place;
> page content is placeholder until the content model is settled.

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
- **Static content:** Micronaut serves the site's static pages.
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
- **Frontend:** plain HTML/CSS/JS in `src/main/resources/public`, with no build step.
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

- TBD (look and feel, reference sites, accessibility and performance targets)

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
