# CampusConnect — Final Project Report

## 1. Summary
CampusConnect is a university community platform combining a social feed, groups, realtime chat,
study rooms with embedded video, an AI assistant, and admin moderation — built as a full stack
portfolio project on React + TypeScript and Spring Boot + PostgreSQL.

## 2. What was delivered
| Area | Status | Notes |
|---|---|---|
| Auth (JWT, BCrypt) | ✅ Done | Register/login/session |
| Social feed | ✅ Done | Posts, likes, comments, pagination |
| Image upload | ✅ Done | Real Cloudinary integration, 10MB limit, type validation |
| Groups | ✅ Done | Create/join, auto-provisioned chat room per group |
| Realtime chat | ✅ Done | WebSocket/STOMP, JWT-authenticated handshake, message history |
| Study rooms | ✅ Done | Embedded Jitsi video, shared notes |
| AI assistant | ✅ Done | Keyword retrieval + OpenAI chat completions; dedicated page + floating widget |
| Notifications | ✅ Done | Per-user list, mark-as-read |
| Admin moderation | ✅ Done | Ban user, delete post, resolve/dismiss reports, audit log |
| Admin broadcast alerts | ✅ Done | System-wide alert: persisted per-user notification + live WebSocket push |
| AI semantic search | ✅ Done | pgvector cosine similarity on `text-embedding-3-small`, keyword fallback, admin backfill endpoint for pre-existing posts |
| Follow/unfollow + For You feed | ✅ Done | Follow notifies the followee; `/posts/for-you` ranks followed authors' posts first via a single SQL query (`PostRepository.findForYouFeed`) |
| Saves | ✅ Done | Bookmark/unbookmark a post, dedicated Saved tab |
| Backend test suite | ✅ Done | Unit (Mockito), repository (`@DataJpaTest`/H2, including For You ranking), web layer (`@WebMvcTest`), WebSocket/STOMP integration test against a real running server, context smoke test |
| Frontend test suite | ✅ Done | Vitest + React Testing Library — login flow, `PostCard` (like/comment/follow/save), `FeedPage` (Latest/For You), `CreatePost` (text + image upload), `SystemAlertBanner` (live broadcast), `AdminPage` broadcast form |
| CI | ✅ Done | GitHub Actions: `mvn test` + package on backend, `npm test` + build on frontend, every push/PR |
| Deployment docs | ✅ Done | Vercel + Railway/Render + Supabase guide |

## 3. What's explicitly out of scope / left for later
- **Frontend test coverage** still doesn't reach `GroupsPage`, `ChatPage`, `StudyPage`, `AIPage`,
  `NotificationsPage`, `SavedPage`, or the admin ban/delete/resolve actions — see `06-test-plan.md`
  §4 for what's next and why `ChatPage` needs the same fake-STOMP-`Client` pattern used for
  `SystemAlertBanner.test.tsx`.
- **`ChatWebSocketIntegrationTest`** was written and reviewed without network access to actually
  run Maven in this sandbox — run it locally to confirm before relying on it in CI (see
  `06-test-plan.md` §4 for what to check if the handshake fails).
- **End-to-end tests** — no Cypress/Playwright suite.
- **Payments, native mobile, marketplace, multi-university federation** — out of scope for v1 by
  design (see `01-project-overview.md`).

## 4. Architecture decisions and why
- **Modular monolith, not microservices** — one Spring Boot app in layered packages
  (`controller`/`service`/`repository`/`model`/`dto`). Simpler to build, debug, and deploy solo,
  while still reading as a "real" production layout rather than a toy structure.
- **Deterministic Jitsi room names** (`UR-CampusConnect-{studyRoomId}`) instead of a separate
  room-provisioning call — one less moving part, and the room always exists exactly when the
  study room does.
- **JWT over STOMP CONNECT headers** for WebSocket auth, mirroring the same `Authorization: Bearer`
  pattern used by REST, instead of a separate session-cookie mechanism — one auth model to reason
  about across both transports.
- **Keyword retrieval before pgvector** for the AI assistant — ships a working assistant now
  without requiring embeddings infrastructure, with an explicit, documented upgrade path.
- **Full future-phase schema created up front** (`db/schema.sql` includes tables through Phase 6)
  — avoids migration churn as features were added incrementally across this build.
- **pgvector via raw JDBC, not JPA mapping** — `vector` has no clean Hibernate type out of the
  box, so `EmbeddingService`/`PostService`/`AiService` write and query it with `JdbcTemplate` and
  a hand-rolled `::vector` cast, while everything else about a post still goes through JPA.
- **For You feed ranks in a single SQL query, not application code** — `PostRepository.findForYouFeed`
  uses `ORDER BY CASE WHEN author_id IN (:followedIds) THEN 0 ELSE 1 END, created_at DESC` so
  ranking scales with the database rather than an in-memory window; the "follows nobody" case
  passes a placeholder UUID instead of an empty collection to keep the `IN` clause unambiguous.

## 5. Known limitations
- Admin role assignment has no self-serve flow — promoting a user to `ADMIN` is a direct database
  edit (`user_roles` table) by design, to avoid a privilege-escalation surface in v1.
- The AI assistant's context window is small (last-matched posts only); no conversation memory
  across turns yet.
- No rate limiting on any endpoint yet — listed as a non-functional requirement in
  `02-requirements.md` but not implemented.

## 6. Recommended next milestone
Per `06-test-plan.md` §5: frontend tests first, then a WebSocket integration test, then an
end-to-end happy-path test — in that order, since each builds confidence for the next.
