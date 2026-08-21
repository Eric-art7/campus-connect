# CampusConnect — Test Plan

## 1. Strategy
Tests run against an in-memory H2 database in PostgreSQL-compatibility mode
(`src/test/resources/application-test.yml`), so `mvn test` never needs a real Postgres instance.
Three layers are covered:

| Layer | Tool | What it catches |
|---|---|---|
| Service (unit) | JUnit 5 + Mockito | Business logic, error handling, side effects (audit logs, notification writes) — in isolation, no Spring context |
| Repository | `@DataJpaTest` + H2 | JPA mapping mistakes: cascades, composite keys, foreign key constraints |
| Web layer | `@WebMvcTest` + MockMvc | Request validation, HTTP status codes, response shape — without hitting the database |
| Context | `@SpringBootTest` | The full app (security, JPA, WebSocket, all beans) wires up without errors |

## 2. Coverage map

| Class under test | Test file | Cases |
|---|---|---|
| `AuthService` | `AuthServiceTest` | register hashes password + returns token; rejects duplicate email; login with bad credentials propagates the auth exception |
| `PostService` | `PostServiceTest` | create post with media; toggle like on/off in both directions; add comment |
| `AdminService` | `AdminServiceTest` | ban user + audit log; unknown admin rejected; delete post + audit log; file a report; resolve a report + audit log; broadcast alert delegates to `NotificationService` + audit log; broadcast rejected for unknown admin |
| `FollowService` | `FollowServiceTest` | follow creates the relationship and notifies the followee; follow is idempotent (no duplicate row, no re-notify); can't follow yourself; unfollow removes the relationship |
| `UploadService` | `UploadServiceTest` | rejects unsupported content type; rejects file over 10MB; rejects when Cloudinary isn't configured; rejects an empty file |
| `AuthController` | `AuthControllerTest` | register happy path returns token; blank email → 400; short password → 400; bad login → 401 with error body |
| `PostRepository` / `LikeRepository` | `PostRepositoryTest` | posts persist and are retrievable ordered by recency; the `Like` composite key (`post_id`+`user_id`) enforces one like per user per post; `findForYouFeed` ranks a followed author's post above an older post from a non-followed author |
| WebSocket/STOMP | `ChatWebSocketIntegrationTest` | real STOMP client over a running server: JWT-authenticated CONNECT, `/app/chat.send` → `/topic/room.{id}` round trip, admin broadcast → `/topic/broadcast` delivery |
| Full app context | `CampusConnectApplicationTests` | context loads cleanly |

## 3. Running tests
```bash
cd backend-spring
mvn test
```
```bash
cd frontend-react-ts
npm test        # single run
npm run test:watch  # watch mode
```

## 3a. Frontend coverage (Vitest + React Testing Library)
| Component | Test file | Cases |
|---|---|---|
| `LoginPage` | `pages/__tests__/LoginPage.test.tsx` | renders form; successful login stores auth + navigates to `/feed`; failed login shows server error and does not navigate |
| `PostCard` | `components/__tests__/PostCard.test.tsx` | renders content/author/counts; like toggles and refreshes feed; comments load on click; Follow button hidden on your own post, shown on others'; clicking Follow calls the endpoint; clicking save toggles save state |
| `FeedPage` | `pages/__tests__/FeedPage.test.tsx` | defaults to `/posts` (Latest); switching to For You calls `/posts/for-you`; For-You-specific empty state when following nobody; a new post from `CreatePost` triggers a refetch |
| `CreatePost` | `components/__tests__/CreatePost.test.tsx` | Post button disabled until there's content; text-only submit clears the form; image upload attaches the returned URL to the post; upload failure shows the server error |
| `SystemAlertBanner` | `components/__tests__/SystemAlertBanner.test.tsx` | renders nothing until a broadcast arrives; doesn't connect at all without an auth token; shows the banner instantly on an incoming broadcast; stacks multiple broadcasts newest-first; dismiss button removes it |
| `AdminPage` (broadcast form) | `pages/__tests__/AdminPage.test.tsx` | Send disabled until a message is entered; sends `{title, message}` and shows "Sent ✓"; sends with an empty title when only a message is given |

## 4. What's intentionally not covered yet
- **Remaining frontend surfaces**: `GroupsPage`, `ChatPage` (STOMP-heavy, would need the same
  mock-`Client` pattern as `SystemAlertBanner.test.tsx`), `StudyPage` (Jitsi iframe), `AIPage`,
  `NotificationsPage`, `SavedPage`, and the admin ban/delete-post/resolve-report actions.
- **End-to-end** — no Cypress/Playwright suite. Would cover: register → post → like → comment →
  follow another user → check `/for-you` ranks them first → save a post → join group → chat →
  create study room → ask AI → admin broadcasts an alert and it appears live.
- **CI runs the above, nothing more** — `.github/workflows/ci.yml` runs `mvn test` and
  `npm test` + `npm run build` on every push/PR to `main`; it doesn't yet deploy anywhere or
  run the (nonexistent) e2e suite.

Note on `ChatWebSocketIntegrationTest`: it spins up the app on a random port (`webEnvironment =
RANDOM_PORT`) and connects a real STOMP client — this was written and reviewed in an offline
sandbox with no network access to actually execute Maven, so run `mvn test` locally to confirm
before relying on it in CI. If the raw WebSocket handshake to `/ws/websocket` gets rejected,
check `WebSocketConfig`'s `setAllowedOriginPatterns` first — it's currently pinned to
`http://localhost:5173` for the dev frontend.

## 5. Suggested next additions (priority order)
1. `ChatPage` test using the same fake-STOMP-`Client` pattern as `SystemAlertBanner.test.tsx`.
2. One end-to-end happy-path test covering registration through posting, following, and saving.
