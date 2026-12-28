# portfolio-website

Source for [davidremington.com](https://davidremington.com): a Kotlin / Micronaut app that
renders the site's pages server-side and serves a contact API.

## Contact API

`POST /api/contact` accepts JSON:

```json
{ "name": "Ada Lovelace", "email": "ada@example.com", "company": "optional", "message": "Hello..." }
```

| Response | When |
| --- | --- |
| `202 Accepted` `{"status":"received"}` | Valid submission, stored in Postgres |
| `400` `application/problem+json` with a `violations` list | Missing, malformed, or oversized fields |
| `415` | Body is not JSON |
| `429` `application/problem+json` + `Retry-After` | Client exceeded the rate limit |

Successful responses carry `X-RateLimit-Limit` and `X-RateLimit-Remaining` headers.

- **Validation:** Jakarta Bean Validation on `ContactRequest`; a 64 KB request size cap.
- **Rate limiting:** a per-client token bucket (Bucket4j). Buckets live in a size-bounded Caffeine
  cache. Forwarding headers are ignored unless a trusted proxy header is configured, so
  clients can't get around the limit by spoofing their address.
- **Logging:** access logs plus application events (stored, validation failed, rate limited)
  without personal data: field names instead of values, email domain instead of address, and
  hashed client keys instead of IPs. Set `LOG_FORMAT=JSON` for one JSON object per line.

## Running locally

Requires JDK 25 and Docker.

The app runs in the `dev` environment by default and connects to a local Postgres container
(`src/main/resources/application-dev.yml`). Start the container once:

```bash
docker run --name pg -p 5432:5432 \
  -e POSTGRES_USER=admin -e POSTGRES_DB=portfolio_site -e POSTGRES_PASSWORD=<choose one> \
  -d postgres:18
```

Then run the app with that password in `DEV_DB_PASSWORD`. In IntelliJ, add it under
*Run Configuration → Environment variables*.

```bash
DEV_DB_PASSWORD=<password> ./gradlew run   # http://localhost:8080
./gradlew test                             # uses its own throwaway Postgres via Test Resources
```

Flyway applies migrations on startup. Deployed environments must set `MICRONAUT_ENVIRONMENTS`
(for example `prod`) so the dev datasource is never used.

## Configuration

| Property | Default | Purpose |
| --- | --- | --- |
| `portfolio.contact.rate-limit.capacity` | `5` | Submissions allowed per client per refill period |
| `portfolio.contact.rate-limit.refill-period` | `1h` | Time for a client's allowance to refill fully |
| `portfolio.contact.rate-limit.client-ip-header` | unset | Real-client-IP header set by a trusted proxy |
| `LOG_FORMAT` (env) | `TEXT` | `TEXT` or `JSON` log output |

## Branching (GitLab Flow)

This repo uses [GitLab Flow](https://about.gitlab.com/topics/version-control/what-is-gitlab-flow/)
with environment branches. Changes always flow downstream, from `main` to `staging` to
`production`, never the other way.

```
feature/*  ──PR──▶  main  ──merge──▶  staging  ──merge──▶  production
```

| Branch | Purpose | Deploys to |
| --- | --- | --- |
| `main` | Integration branch. Always builds and passes tests. | Nothing automatically |
| `staging` | Pre-production. Gets changes by merging `main`. | Staging environment |
| `production` | What is live at davidremington.com. Gets changes by merging `staging`. | Production |

### Day-to-day workflow

1. Branch from `main` with a descriptive prefix: `feature/`, `fix/`, `chore/` or `docs/`
   (for example `feature/project-case-studies`).
2. Open a pull request into `main`. It merges once tests pass.
3. To release, merge `main` into `staging` and check the staging site.
4. When staging looks good, merge `staging` into `production`.

### Rules

- Never commit directly to `staging` or `production`; they only receive merges from upstream.
- **Hotfixes** follow the same direction: fix on a branch from `main`, merge to `main`, then
  promote through `staging` to `production`. If production can't wait, cherry-pick the fix
  from `main` into `production`. Never fix `production` first and merge back up.
- Delete feature branches after they merge.
