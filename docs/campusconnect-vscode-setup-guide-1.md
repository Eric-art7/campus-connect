# CampusConnect — VS Code Setup Guide (clean machine, nothing installed)

This assumes a fresh computer: no Java, no Node, no PostgreSQL, no Maven, no Git, no VS Code
extensions. Follow in order — each layer depends on the one before it.

## 0. What you're installing and why

| Tool | Why |
| --- | --- |
| VS Code | The editor itself |
| Git | Clone/version the repo |
| Java 17 (JDK) | Runs the Spring Boot backend |
| Maven | Builds the backend, resolves its dependencies |
| Node.js 20 + npm | Runs/builds the React frontend |
| PostgreSQL 16 + pgvector | The database, plus the extension `AiService` needs for semantic search |
| VS Code extensions | Java/Spring tooling, ESLint/Prettier, database browser, REST client |

Two install paths are given for the database: **native PostgreSQL** or **Docker**. Docker is
recommended here specifically because pgvector isn't bundled with a stock PostgreSQL install —
the Docker image (`pgvector/pgvector`) has it preinstalled, which sidesteps a manual extension
build.

---

## 1. Install VS Code

- [Download VS Code](https://code.visualstudio.com/download) → download and install for your OS.
- Launch it once to confirm it opens.

## 2. Install Git

| OS | Command |
| --- | --- |
| Windows | Download from [Git for Windows](https://git-scm.com/download/win), run the installer (defaults are fine) |
| macOS | `brew install git` (installs [Homebrew](https://brew.sh) first if you don't have it) |
| Linux (Debian/Ubuntu) | `sudo apt update && sudo apt install git` |

Verify: `git --version`

## 3. Install Java 17 (JDK)

The backend targets Java 17 (see `backend-spring/pom.xml`).

| OS | Command |
| --- | --- |
| Windows | `winget install EclipseAdoptium.Temurin.17.JDK` (or download from [Adoptium](https://adoptium.net)) |
| macOS | `brew install temurin@17` |
| Linux (Debian/Ubuntu) | `sudo apt install openjdk-17-jdk` |

Verify: `java -version` should print `17.x.x`. If you have multiple Java versions, set
`JAVA_HOME` to the 17 install and make sure it's first on `PATH`.

## 4. Install Maven

| OS | Command |
| --- | --- |
| Windows | `winget install Apache.Maven` |
| macOS | `brew install maven` |
| Linux (Debian/Ubuntu) | `sudo apt install maven` |

Verify: `mvn -version` (should also confirm it's using Java 17).

*Alternative*: skip a system-wide Maven install and generate a wrapper instead — from inside
`backend-spring/`, run `mvn wrapper:wrapper` once (using a temporary Maven, e.g. via
`npx maven-wrapper` or a one-time install), which creates `mvnw`/`mvnw.cmd` so future commands
are `./mvnw test` instead of `mvn test` and don't require Maven on `PATH` at all. Not required —
a plain Maven install is simpler for a first-time setup.

## 5. Install Node.js + npm

The frontend needs Node 20 (see `.github/workflows/ci.yml` for the version this project is
built/tested against).

| OS | Command |
| --- | --- |
| Windows | `winget install OpenJS.NodeJS.LTS` |
| macOS | `brew install node@20` |
| Linux (Debian/Ubuntu) | Use nvm rather than apt (apt's version is usually stale): `curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.40.1/install.sh \| bash`, restart the terminal, then `nvm install 20` |

Verify: `node -v` (v20.x) and `npm -v`.

## 6. Install the database

### Option A — Docker (recommended: pgvector comes preinstalled)

1. Install Docker Desktop: [Docker Desktop](https://www.docker.com/products/docker-desktop) (Windows/Mac) or
   `sudo apt install docker.io docker-compose-plugin` (Linux).
2. Run Postgres with pgvector already built in:

   ```bash
   docker run --name campusconnect-db \
     -e POSTGRES_PASSWORD=postgres \
     -e POSTGRES_DB=campusconnect \
     -p 5432:5432 \
     -d pgvector/pgvector:pg16
   ```

3. Load the schema (from the repo root, once `psql` or a GUI is available — see step 7):

   ```bash
   psql -h localhost -U postgres -d campusconnect -f db/schema.sql
   ```

   If you don't have `psql` installed locally, run it inside the container instead:

   ```bash
   docker cp db/schema.sql campusconnect-db:/schema.sql
   docker exec -it campusconnect-db psql -U postgres -d campusconnect -f /schema.sql
   ```

### Option B — Native PostgreSQL install

| OS | Command |
| --- | --- |
| Windows | Installer from [PostgreSQL Windows installer](https://www.postgresql.org/download/windows/) (includes pgAdmin and Stack Builder, which can add pgvector) |
| macOS | `brew install postgresql@16 && brew services start postgresql@16` |
| Linux (Debian/Ubuntu) | `sudo apt install postgresql postgresql-contrib` |

Then install pgvector as an extension (it's a separate package, not bundled):

| OS | Command |
| --- | --- |
| macOS | `brew install pgvector` |
| Linux (Debian/Ubuntu) | `sudo apt install postgresql-16-pgvector` (package name varies by distro/version — search `postgresql-*-pgvector` if this doesn't match) |
| Windows | Use Stack Builder (bundled with the installer) → search "pgvector", or build from source per [pgvector project](https://github.com/pgvector/pgvector) — Docker is genuinely easier on Windows for this reason |

Create the database and load the schema:

```bash
createdb campusconnect
psql -d campusconnect -f db/schema.sql
```

`db/schema.sql` runs `CREATE EXTENSION IF NOT EXISTS vector;` itself, so as long as the pgvector
package is installed on the server, the schema script handles enabling it.

## 7. (Optional but convenient) A GUI or CLI to inspect the database

Any one of:

- **pgAdmin** (bundled with the Windows installer, or [pgAdmin](https://www.pgadmin.org) for other OSes)
- **TablePlus** / **DBeaver** — free, cross-platform GUI clients
- Just `psql` if you're comfortable in a terminal (`brew install libpq` on macOS if you installed
  Postgres via Docker and don't have `psql` otherwise; `sudo apt install postgresql-client` on
  Linux)

---

## 8. Open the project in VS Code

Clone or unzip the project, then open the **root folder** (`campus-connect/`, the one containing
`backend-spring/`, `frontend-react-ts/`, `db/`, `docs/`) in VS Code — not either subfolder
individually. This lets one workspace cover both halves of the stack; the recommended
extensions below work either way, but a single root keeps `launch.json`/`settings.json`
shareable across both.

## 9. Install VS Code extensions

Open the Extensions panel (`Ctrl+Shift+X` / `Cmd+Shift+X`) and install:

**Backend (Java/Spring):**

- `Extension Pack for Java` (vscjava.vscode-java-pack) — Language Support for Java, Debugger,
  Test Runner, Maven for Java, Project Manager for Java, all bundled
- `Spring Boot Extension Pack` (vmware.vscode-boot-dev-pack) — adds the Spring Boot Dashboard
  (a sidebar to start/stop/debug the app without touching the terminal) and `application.yml`
  autocomplete/validation

**Frontend (React/TypeScript):**

- `ESLint` (dbaeumer.vscode-eslint)
- `Prettier - Code formatter` (esbenp.prettier-vscode)
- `Tailwind CSS IntelliSense` (bradlc.vscode-tailwindcss) — this project uses Tailwind, so this
  gives class-name autocomplete in `.tsx` files
- `ES7+ React/Redux/React-Native snippets` (dsznajder.es7-react-js-snippets) — optional,
  quality-of-life

**Database:**

- `PostgreSQL` (ms-ossdata.vscode-pgsql) or `SQLTools` + `SQLTools PostgreSQL Driver`
  (mtxr.sqltools + mtxr.sqltools-driver-pg) — either lets you browse tables and run queries
  without leaving VS Code

**Testing the API directly:**

- `Thunder Client` (rangav.vscode-thunder-client) — a Postman-like REST client inside VS Code,
  useful for hitting `POST /api/auth/register` etc. before the frontend is even running

**Optional:**

- `GitLens` (eamodio.gitlens) — richer Git history/blame if you're working with a team
- `Docker` (ms-azuretools.vscode-docker) — if you went with the Docker database option, this
  lets you start/stop/inspect the container from the sidebar instead of the CLI

---

## 10. Configure environment variables

The backend reads these from the environment (see `docs/07-deployment-guide.md` and
`backend-spring/src/main/resources/application.yml`):

| Variable | Required? | Notes |
| --- | --- | --- |
| `DB_USERNAME` | yes | `postgres` if you used the commands above |
| `DB_PASSWORD` | yes | `postgres` if you used the commands above |
| `JWT_SECRET` | yes | any random string 32+ characters — auth won't start without this |
| `OPENAI_API_KEY` | no | without it, AI chat/embeddings degrade gracefully (keyword search, no LLM call) — see `docs/09-final-report.md` |
| `CLOUDINARY_CLOUD_NAME` / `CLOUDINARY_API_KEY` / `CLOUDINARY_API_SECRET` | no | without these, `POST /api/uploads` returns a clear 503 instead of crashing |

Two ways to set these for VS Code specifically:

### A. Terminal export (simplest, but only lasts for that terminal session)

```bash
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=replace_with_a_long_random_string_at_least_32_chars
export OPENAI_API_KEY=sk-...
```

Run this in VS Code's integrated terminal (`` Ctrl+` ``) before `mvn spring-boot:run`.

### B. `launch.json` (persists, used when you hit F5 to debug)

Create `.vscode/launch.json` in the project root:

```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "CampusConnectApplication",
      "request": "launch",
      "mainClass": "com.campusconnect.CampusConnectApplication",
      "projectName": "campus-connect-backend",
      "env": {
        "DB_USERNAME": "postgres",
        "DB_PASSWORD": "postgres",
        "JWT_SECRET": "replace_with_a_long_random_string_at_least_32_chars",
        "OPENAI_API_KEY": ""
      }
    }
  ]
}
```

Don't commit real secrets here if this repo is shared/pushed anywhere — add `.vscode/launch.json`
to `.gitignore` if it ends up containing real keys, or leave the values blank and rely on option
A for anything sensitive.

---

## 11. Run the backend

**Terminal:**

```bash
cd backend-spring
mvn spring-boot:run
```

**Or via the Spring Boot Dashboard** (from the extension installed in step 9): open the sidebar
icon it adds, find `campus-connect-backend` in the list, click the ▶ play icon. This also gives
you a ⏸ pause/stop button and hot-reload-on-save if you enable DevTools.

**Or press F5** with the `launch.json` from step 10 in place — this gives you breakpoints,
step-through debugging, and variable inspection directly in VS Code.

It should come up on `http://localhost:8080`. Confirm with Thunder Client or curl:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Test User","email":"test@campus.edu","password":"password123"}'
```

A JSON response with a `token` field means the backend, database connection, and JWT config are
all working.

## 12. Run the frontend

```bash
cd frontend-react-ts
npm install
npm run dev
```

Opens on `http://localhost:5173`. The Vite dev server proxies `/api` and `/ws` to `localhost:8080`
(see `vite.config.ts`), so the backend needs to already be running for the frontend to actually
work — not just for it to load.

## 13. Run the test suites (optional but recommended once things are up)

```bash
# backend — needs no running Postgres, uses in-memory H2 (see docs/06-test-plan.md)
cd backend-spring && mvn test

# frontend
cd frontend-react-ts && npm test
```

---

## 14. End-to-end verification checklist

- [ ] `psql -d campusconnect -c "\dx"` (or the GUI's extensions view) shows `vector` installed
- [ ] Backend starts with no stack trace, listening on 8080
- [ ] `POST /api/auth/register` (via Thunder Client or curl) returns a token
- [ ] Frontend loads at `localhost:5173`, register/login works end to end through the UI
- [ ] Create a post, like it, comment on it
- [ ] Open two browser tabs, join the same group in both, confirm chat messages appear live in
      both (proves the WebSocket/STOMP layer is wired correctly)
- [ ] If `OPENAI_API_KEY` is set: ask the AI assistant something and get a real answer back
- [ ] If Cloudinary keys are set: upload an image on a post

---

## Troubleshooting

- **`mvn` not found after install**: close and reopen the terminal (or VS Code entirely) so
  `PATH` changes take effect.
- **Backend can't connect to Postgres**: confirm the container/service is actually running
  (`docker ps` or `pg_isready`), and that `DB_USERNAME`/`DB_PASSWORD` match what you created the
  database with.
- **`CREATE EXTENSION vector` fails**: pgvector isn't installed on the Postgres server itself —
  this is a native package/extension, not something `schema.sql` can install on its own. Go back
  to step 6.
- **Frontend loads but API calls fail with CORS errors**: check `SecurityConfig`'s
  `corsConfigurationSource()` and `WebSocketConfig`'s `setAllowedOriginPatterns` — both are
  currently pinned to `http://localhost:5173`; if you're running the frontend on a different
  port, update both.
- **`JWT_SECRET` missing error on backend startup**: the dev-only fallback in `application.yml`
  only kicks in if the env var is genuinely unset — double check step 10 was applied to the same
  terminal/launch config you're using to start the app.

---

## Resources

Useful download pages and docs referenced in this guide:

- [Visual Studio Code](https://code.visualstudio.com/)
- [Git (official)](https://git-scm.com/)
- [Homebrew (macOS)](https://brew.sh)
- [Adoptium Temurin (Java)](https://adoptium.net)
- [Node.js (LTS)](https://nodejs.org/en/)
- [nvm (Node Version Manager)](https://github.com/nvm-sh/nvm)
- [Docker Desktop](https://www.docker.com/products/docker-desktop)
- [PostgreSQL](https://www.postgresql.org/)
- [pgvector (extension)](https://github.com/pgvector/pgvector)
- [pgvector Docker image (pgvector/pgvector on Docker Hub)](https://hub.docker.com/r/pgvector/pgvector)
- [pgAdmin](https://www.pgadmin.org/)
- [Cloudinary](https://cloudinary.com/)
- [OpenAI Platform](https://platform.openai.com/)
