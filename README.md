# CampusConnect — Full Build

A university community platform: Instagram-style feed, groups, realtime chat, study rooms with
embedded Jitsi video, an AI assistant, and admin moderation — built as a portfolio-grade full
stack project.

## Status: All 6 phases implemented

| Phase | Feature | Status |
|---|---|---|
| 1 | Auth + profile + app shell | ✅ |
| 2 | Feed: posts, likes, comments | ✅ |
| 3 | Groups + realtime chat (WebSocket/STOMP) | ✅ |
| 4 | Study rooms + Jitsi video + shared notes | ✅ |
| 5 | AI assistant (keyword retrieval + OpenAI) | ✅ |
| 6 | Notifications + admin moderation + audit log | ✅ |
| — | Real Cloudinary image upload | ✅ |
| — | Backend test suite (unit + repository + web layer) | ✅ |
| — | Admin system-wide alert broadcast (live + persisted) | ✅ |
| — | pgvector semantic AI search (with keyword fallback) | ✅ |
| — | Follow/unfollow + "For You" ranked feed | ✅ |
| — | Frontend test suite (Vitest + React Testing Library) | ✅ |
| — | CI (GitHub Actions: backend + frontend on every push) | ✅ |
| — | Saves (bookmark posts) | ✅ |
| — | "For You" ranking pushed into SQL (not in-memory) | ✅ |
| — | WebSocket/STOMP integration test (chat + broadcast) | ✅ |
| — | Expanded frontend tests (Feed, CreatePost, alerts, admin broadcast) | ✅ |

## Structure

```
campus-connect/
├── backend-spring/     # Java 17 + Spring Boot 3 + Spring Security (JWT) + JPA + WebSocket
├── frontend-react-ts/  # React 18 + TypeScript + Vite + Tailwind + Zustand + React Router + STOMP
├── db/schema.sql        # Full PostgreSQL schema, seeded with roles
└── docs/                 # Deliverables: overview, requirements, ERD, API spec, wireframes, test plan, deployment guide, user manual, final report
```

## Deliverables (docs/)
See [`docs/00-INDEX.md`](./docs/00-INDEX.md) for the full reading order. Summary:
1. `01-project-overview.md` — title, problem, objectives, scope, stack, architecture
2. `02-requirements.md` — functional + non-functional requirements
3. `03-ERD.md` — entity relationship diagram (mermaid) + relationship notes
4. `04-api-specification.md` — every REST + WebSocket endpoint, request/response shapes
5. `05-ui-wireframes.md` — low-fidelity layout for every screen
6. `06-test-plan.md` — test strategy, coverage map, how to run, known gaps
7. `07-deployment-guide.md` — Vercel + Railway/Render + Supabase deployment steps
8. `08-user-manual.md` — end-user walkthrough of every feature
9. `09-final-report.md` — what was built, decisions made, limitations, next steps

## Quickstart

### 1. Database
```bash
createdb campusconnect
psql -d campusconnect -f db/schema.sql
```

### 2. Backend
```bash
cd backend-spring
export DB_USERNAME=postgres DB_PASSWORD=postgres
export JWT_SECRET=replace_with_a_long_random_string_at_least_32_chars
export OPENAI_API_KEY=sk-...   # optional — without it, /api/ai/chat still works but skips the LLM call
export CLOUDINARY_CLOUD_NAME=your-cloud-name   # optional — without it, /api/uploads returns 503
export CLOUDINARY_API_KEY=your-api-key
export CLOUDINARY_API_SECRET=your-api-secret
mvn spring-boot:run
```
Runs on `http://localhost:8080`.

Run the test suite (unit + `@DataJpaTest` + `@WebMvcTest` + a real WebSocket/STOMP integration
test + context smoke test, all against an in-memory H2 database — no real Postgres needed):
```bash
mvn test
```
(The WebSocket test spins up the app on a random port and connects a real STOMP client — it was
written offline without network access to run Maven and verify it end to end, so give it a look
the first time you run `mvn test` locally.)

### 3. Frontend
```bash
cd frontend-react-ts
npm install
npm run dev
```
Runs on `http://localhost:5173`, proxying `/api` and `/ws` to the backend.

## What's real vs. stubbed
- **Fully working**: registration/login (BCrypt + JWT), protected routing, posts/likes/comments
  with pagination, real image upload to Cloudinary, saves/bookmarks, groups with auto-provisioned
  chat rooms, realtime chat over authenticated WebSocket/STOMP, study rooms with a real embedded
  Jitsi meeting and shared notes, AI assistant with pgvector semantic search (falls back to
  keyword matching if `OPENAI_API_KEY` is unset or nothing's embedded yet), follow/unfollow with
  a "For You" feed ranked in a single SQL query, notifications, reporting, admin
  ban/delete/resolve/broadcast-alert with an audit trail, a backend test suite (unit, repository,
  web-layer, a real WebSocket/STOMP integration test, context smoke test — all against in-memory
  H2), a frontend test suite (Vitest + React Testing Library) covering the auth flow, `PostCard`,
  `FeedPage`, `CreatePost`, `SystemAlertBanner`, and the admin broadcast form, and CI (GitHub
  Actions) running both suites on every push.
- **Stubbed / left as an upgrade path**:
  - Frontend test coverage doesn't yet reach `GroupsPage`, `ChatPage`, `StudyPage`, `AIPage`,
    `NotificationsPage`, `SavedPage`, or the admin ban/delete/resolve actions.
  - The WebSocket integration test was written without network access to actually run Maven in
    this sandbox — verify it locally before relying on it in CI.
  - No end-to-end (Cypress/Playwright) suite yet.

## Next steps if you keep going
See `docs/06-test-plan.md` §5 for the prioritized list — next up: a `ChatPage` test using the
same fake-STOMP-`Client` pattern as `SystemAlertBanner.test.tsx`, then one end-to-end happy-path
test covering registration through posting, following, and saving.
