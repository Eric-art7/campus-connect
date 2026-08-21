# CampusConnect — Requirements Specification

## 1. Problem Statement
Students use separate apps for chat, meetings, group study, and community updates. CampusConnect
combines student social interaction, collaboration, and meeting tools into one platform.

## 2. Users / Roles
- **STUDENT** — default role, full access to social + community + study features
- **GROUP_ADMIN** — a student who owns/moderates a specific group (role stored per-membership)
- **ADMIN** — platform-wide moderation (ban users, delete posts, resolve reports)

## 3. Functional Requirements

### 3.1 Identity (Phase 1 — done)
- FR-1: A user can register with full name, email, password.
- FR-2: A user can log in and receive a JWT.
- FR-3: A user can view their own session (`/api/me`).

### 3.2 Social feed (Phase 2 — done)
- FR-4: A user can create a text post, optionally with image URLs.
- FR-5: A user can view a paginated feed sorted by recency.
- FR-6: A user can like/unlike a post.
- FR-7: A user can comment on a post and view a post's comments.

### 3.3 Community — groups (Phase 3 — done)
- FR-8: A user can create a group (becomes its ADMIN member automatically).
- FR-9: A user can join an existing group.
- FR-10: A user can list all groups and the groups they belong to.
- FR-11: Creating a group provisions a group chat room automatically.

### 3.4 Realtime chat (Phase 3 — done)
- FR-12: A user can send/receive messages in a group chat room in realtime (STOMP over WebSocket).
- FR-13: A user can load prior message history for a chat room.
- FR-14: WebSocket connections are authenticated via JWT passed in the STOMP CONNECT header.

### 3.5 Study rooms + video (Phase 4 — done)
- FR-15: A user can create a study room, optionally tied to a group, with a scheduled time.
- FR-16: A study room has a deterministic Jitsi room name and can be joined via embedded iframe.
- FR-17: A study room has shared notes that any participant can read and update.

### 3.6 AI assistant (Phase 5 — done)
- FR-18: A user can ask a natural-language question to the AI assistant.
- FR-19: The assistant retrieves relevant posts (keyword match today, pgvector-ready) as context.
- FR-20: The assistant calls OpenAI's chat completions API with that context and returns an answer.
- FR-21: The assistant is available both as a dedicated page and a floating widget on every dashboard page.

### 3.7 Notifications & moderation (Phase 6 — done)
- FR-22: A user can view their notifications and mark them read.
- FR-23: A user can report a post or another user.
- FR-24: An ADMIN can view open reports, resolve/dismiss them, ban a user, or delete a post.
- FR-25: Every admin action is written to an audit log.

## 4. Non-Functional Requirements
- NFR-1: All non-auth endpoints require a valid JWT; admin endpoints require `ROLE_ADMIN`.
- NFR-2: Passwords are stored using BCrypt, never in plaintext.
- NFR-3: The frontend is a mobile-responsive single-page app.
- NFR-4: The feed is paginated (default page size 10) to keep load times fast as data grows.
- NFR-5: All write endpoints validate input (`jakarta.validation`) and return structured error JSON.
- NFR-6: The database enforces referential integrity via foreign keys (see `db/schema.sql`).
- NFR-7: CORS is restricted to the configured frontend origin.

## 5. Out of Scope (v1)
Payments, native mobile app, marketplace/classifieds, multi-university federation, offline sync.
