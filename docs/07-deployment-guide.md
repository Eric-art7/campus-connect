# CampusConnect — Deployment Guide

Target stack: **Frontend → Vercel · Backend → Railway/Render · Database → Supabase**

## 1. Database (Supabase)
1. Create a new Supabase project.
2. Enable the `vector` extension: Database → Extensions → search "vector" → Enable
   (or run `create extension if not exists vector;` in the SQL editor — `db/schema.sql` also
   does this itself, so this step is a fallback if the schema script's `CREATE EXTENSION` doesn't
   have permission to run on your plan).
3. In the SQL editor, run `db/schema.sql`. This creates the `posts.embedding vector(1536)` column
   and its `ivfflat` index along with everything else — no separate migration needed.
4. Copy the connection string (host, port, db name, user, password).
5. If you have existing posts from before this feature (e.g. from an earlier deploy), call
   `POST /api/admin/backfill-embeddings` once as an admin to embed them retroactively — see
   `04-api-specification.md`.

## 2. Backend (Railway or Render)
1. Push `backend-spring/` to its own GitHub repo (or a subfolder deploy if the platform supports it).
2. Set build command: `mvn -DskipTests package` and start command: `java -jar target/*.jar`.
3. Set environment variables:
   - `DB_USERNAME`, `DB_PASSWORD` — from Supabase
   - `SPRING_DATASOURCE_URL` — override `spring.datasource.url` if not using the default localhost value,
     e.g. `jdbc:postgresql://<supabase-host>:5432/postgres`
   - `JWT_SECRET` — a long random string (32+ chars), **not** the dev default
   - `OPENAI_API_KEY` — your OpenAI key, for real AI answers
   - `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` — from your Cloudinary
     dashboard, for image upload on posts
4. Update `SecurityConfig`'s CORS allowed origin and `WebSocketConfig`'s allowed origin pattern to
   your deployed frontend URL (currently hardcoded to `http://localhost:5173` for local dev).
5. Deploy. Confirm `GET /api/actuator/health` (if you add Actuator) or `POST /api/auth/register`
   responds.

## 3. Frontend (Vercel)
1. Push `frontend-react-ts/` to GitHub (or connect the subfolder).
2. Framework preset: Vite.
3. Set the backend URL: since the app currently proxies `/api` and `/ws` via `vite.config.ts`
   (dev-only), for production point `api/client.ts`'s `baseURL` at your deployed backend URL,
   e.g. `https://campusconnect-backend.up.railway.app/api`, and update the WebSocket URL in
   `ChatPage.tsx` similarly (`new SockJS('https://.../ws')`).
4. Deploy. Confirm login/register works end-to-end against the deployed backend.

## 4. Verification checklist
- [ ] Register a user, confirm a row appears in `users` and `profiles` isn't required yet (only auth for now)
- [ ] Log in, confirm `/api/me` returns roles
- [ ] Create a post, like it, comment on it
- [ ] Create a group, confirm a `chat_rooms` row is created with `group_id` set
- [ ] Open Chat, send a message, confirm it broadcasts live to a second logged-in session
- [ ] Create a study room, confirm the Jitsi iframe loads and shared notes save
- [ ] Ask the AI assistant a question (with `OPENAI_API_KEY` set) and confirm a real answer comes back
- [ ] Follow another user from a post, confirm their posts rank first in `/posts/for-you`
- [ ] Save a post via the 📑 button, confirm it shows up under `/posts/saved` (the Saved tab)
- [ ] File a report as a normal user, then resolve it as an ADMIN account
      (promote a user to ADMIN directly in the `user_roles` table for now — no self-serve promotion by design)
- [ ] Send a broadcast alert as an ADMIN, confirm it appears live for another logged-in session

## 5. CI (GitHub Actions)
`.github/workflows/ci.yml` runs on every push/PR to `main`:
- **backend job**: `mvn test` (against in-memory H2, see `docs/06-test-plan.md`) then `mvn package`
- **frontend job**: `npm install`, `npm test` (Vitest), then `npm run build` (type-check + bundle)

First time only: run `npm install` locally inside `frontend-react-ts/` and commit the generated
`package-lock.json`, then switch the workflow's `npm install` step to `npm ci` for faster,
reproducible installs.

## 6. Secrets checklist
Never commit: `JWT_SECRET`, `OPENAI_API_KEY`, `DB_PASSWORD`. Use each platform's environment
variable manager. Rotate `JWT_SECRET` if it's ever exposed — this invalidates all existing sessions.
