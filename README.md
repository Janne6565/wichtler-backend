# wichtler-backend

Spring Boot 4.2 / Java 25 API for Wichtler: invite-only Secret Santa ("Wichteln") rounds with
word invite codes, session-scoped member accounts, exclusions and a hidden draw.

## Run locally

```sh
docker run -d --name wichtler-dev-postgres -e POSTGRES_DB=wichtler -e POSTGRES_USER=wichtler \
  -e POSTGRES_PASSWORD=wichtler -p 5433:5432 postgres:18

JAVA_HOME=$(/usr/libexec/java_home -v 25) \
WICHTLER_DB_URL=jdbc:postgresql://localhost:5433/wichtler WICHTLER_DB_PASSWORD=wichtler \
WICHTLER_JWT_SECRET=<at least 32 random characters> SPRING_PROFILES_ACTIVE=dev \
mvn spring-boot:run
```

The `dev` profile turns off secure cookies and enables `POST /api/v1/auth/dev/admin-login`, so
organisers can sign in without Authentik. Never enable it anywhere else.

## Configuration

| Env var | Purpose |
|---|---|
| `WICHTLER_JWT_SECRET` | HMAC key, required, no default |
| `WICHTLER_DB_URL` / `_USER` / `_PASSWORD` | Postgres |
| `WICHTLER_FRONTEND_URL` | Where the SSO callback redirects to |
| `WICHTLER_OAUTH_CLIENT_ID` / `_CLIENT_SECRET` / `_CALLBACK_URI` | Authentik OIDC client |
| `WICHTLER_OAUTH_ADMIN_GROUP` | Authentik group that may organise (default `wichtler-admins`) |
| `WICHTLER_COOKIE_SECURE` | `true` except on plain-HTTP localhost |

Invite and one-time-password word lists live in `application.yml` under `wichtler.invite-words`
and `wichtler.one-time-password-words`.

## How it fits together

- **Organisers** sign in with Authentik (hand-rolled OIDC code flow, state bound to a cookie).
  Only members of the admin group get in. Each organiser sees only their own rounds.
- **Members** join through `/j/<code>` with display name + password; accounts belong to one round.
- **Auth**: short-lived access token in the response body, refresh token in an httpOnly cookie.
  A `tokenVersion` per account signs everybody out on a password reset or removal.
- **Draw** (`services/draw/AssignmentDrawer`): exact feasibility via bipartite matching, prefers one
  single circle, then avoids mutual pairs. Covered by `AssignmentDrawerTest`.
- The organiser can't see assignments until they reveal them, which is one-way and shown to
  every member.
