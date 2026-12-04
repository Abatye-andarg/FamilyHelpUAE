# FamilyHelpUAE

[![CI](https://github.com/Abatye-andarg/FamilyHelpUAE/actions/workflows/ci.yml/badge.svg)](https://github.com/Abatye-andarg/FamilyHelpUAE/actions/workflows/ci.yml)

A community platform where families in the UAE offer and request everyday help, such as school pick-ups, heavy lifting or sharing food. Families build trust through ratings. A Bayesian reputation score keeps a single 5-star review from outranking a long, solid track record.

**Stack:** Java 17+ · Spring Boot 4 · Spring Security + JWT · Spring Data JPA · MySQL · Caffeine · springdoc OpenAPI · React 19 + Vite

---

## Features

- **Offers and requests.** A family posts what it can offer or what it needs, by category.
- **Tasks and ratings.** An offer is matched to a request as a task. Families rate each other per task (1–5): one rating per family per task, and no rating yourself. Each new rating recalculates the target family's reputation.
- **Messaging.** Direct conversations with unread counts in the navigation bar.
- **Reputation.** Each family's score combines its ratings and its completed tasks (formula below).
- **Interactive API docs.** Swagger UI with JWT sign-in, at `/swagger-ui/index.html`.

## Architecture

```
React SPA (Vite)  ──HTTPS + JWT──▶  Spring Boot REST API  ──JPA──▶  MySQL
                                       │
                                       ├─ Security filter chain: stateless JWT, BCrypt, CORS allow-list
                                       ├─ Controllers → Services → Repositories
                                       └─ Caffeine cache: reputations, global mean, categories
```

The API is a layered monolith: controllers handle HTTP, services hold the business rules, and repositories handle persistence. The UI is a separate single-page app that talks to the API over REST.

## Reputation algorithm

A plain average is easy to game: one 5-star review beats fifty 4.8-star reviews. FamilyHelpUAE uses a **Bayesian average**, which pulls a family's rating toward the platform mean until it has enough reviews to stand on its own. It then adds a small bonus for completed tasks:

```
bayesianRating = (C × m + n × avgRating) / (C + n)          C = 5 (confidence weight)
taskBonus      = min(completedTasks / 10, 1) × 0.5           m = platform-wide mean rating
score          = min(bayesianRating + taskBonus, 5.0)        n = number of reviews
```

| Family | Reviews | Plain average | Score |
|---|---|---|---|
| Newcomer | 1 × 5.0 | 5.00 | **3.33** |
| Established | 50 × 4.8 | 4.80 | **4.64** |

Implementation: [`BayesianReputationAlgorithm.java`](src/main/java/com/abatye/family_help_uae/reputation/BayesianReputationAlgorithm.java). Results are cached and the cache is cleared whenever a new rating arrives.

## Security

- Stateless **JWT** authentication. Tokens are signed with HMAC-SHA, and the lifetime can be configured.
- Passwords are stored as **BCrypt** hashes.
- Method-level authorisation with `@PreAuthorize`.
- A **CORS allow-list** set from the environment. Any other origin's preflight request is rejected with 403.
- Secrets come from environment variables and are never committed. `.dockerignore` keeps local config files out of the image.

## API overview

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/signup`, `POST /api/auth/signin` |
| Families | `GET/PUT/DELETE /api/families/{id}`, `GET /api/families`, `GET /api/families/by-email` |
| Offers, requests, tasks | CRUD on `/api/offers`, `/api/requests`, `/api/tasks` |
| Categories | CRUD on `/api/categories`, `GET /api/categories/by-name` |
| Feedback | CRUD on `/api/feedback` |
| Messages | `/api/messages`, `/conversations`, `/unread-count`, `/mark-as-read` |
| Reputation | `GET /api/reputations/{familyId}`, `POST /api/reputations/{familyId}/recalculate` |

Every endpoint except `/api/auth/**` and the API docs needs `Authorization: Bearer <token>`. The full reference is in Swagger UI.

## Tests

```bash
./mvnw test
```

26 tests, run on every push by GitHub Actions:

- **Reputation algorithm (16 unit tests).** Mean fallback, pull toward the mean, ranking, linear capped task bonus, clamping, rounding and input validation.
- **Auth flow (9 integration tests, H2).** BCrypt storage, duplicate and invalid sign-up, JWT sign-in, wrong password, missing and tampered tokens, and public API docs.

CI also lints and builds the front-end.

## Run locally

**With Docker** (MySQL plus the API):

```bash
docker compose up --build          # API on http://localhost:8080
cd family-help-ui && npm install
VITE_API_BASE_URL=http://localhost:8080/api npm run dev   # UI on http://localhost:5173
```

**Without Docker:** you need Java 17+ and a MySQL database. Set the variables from [`.env.example`](.env.example) in your shell, then run `./mvnw spring-boot:run`.

## Deployment

| Part | Where | Configuration |
|---|---|---|
| UI | Vercel, root directory `family-help-ui` | `VITE_API_BASE_URL`; `vercel.json` handles client-side routes |
| API | Any Docker host | Variables in [`.env.example`](.env.example); the image listens on `$PORT` |
| Database | Managed MySQL | `SPRING_DATASOURCE_*` |

## Project structure

```
src/main/java/com/abatye/family_help_uae/
├── config/        security, CORS, cache, OpenAPI
├── controller/    REST endpoints
├── service/       business rules (interfaces + implementations)
├── repository/    Spring Data JPA repositories
├── model/         JPA entities
├── reputation/    Bayesian reputation algorithm
├── security/      JWT filter, entry point, user details
└── dto/           request and response objects
family-help-ui/    React front-end
```

## Background

Started as a course project for CSC 408 Distributed Information Systems at Abu Dhabi University (Spring 2026), then cleaned up, tested and containerised for this portfolio.
