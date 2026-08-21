# CampusConnect — Project Overview

## 1. Project title
CampusConnect

## 2. Problem statement
Students use separate apps for chat, meetings, group study, and community updates. This makes
communication scattered and hard to manage. CampusConnect combines student social interaction,
collaboration, and meeting tools into one platform.

## 3. Objectives
- Create a secure student community platform.
- Allow students to share posts and ideas.
- Support realtime chat and group discussion.
- Provide study rooms and video meetings.
- Add an AI assistant for search and support.
- Give admins tools to manage content, users, and campus-wide communication.

## 4. Scope

**In scope (built):**
Auth, profiles, Instagram-style feed (posts/likes/comments), image upload, groups, realtime
chat, study rooms with embedded video and shared notes, AI assistant, notifications, admin
moderation (ban/delete/reports), and admin system-wide alert broadcasts.

**Out of scope (v1):** payments, native mobile app, marketplace/classifieds, multi-university
federation, offline sync.

## 5. Technology stack
| Layer | Choice |
|---|---|
| Frontend | React 18, TypeScript, Vite, Tailwind CSS, React Router, Zustand, Axios, STOMP/SockJS |
| Backend | Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA, Spring WebSocket |
| Database | PostgreSQL (H2 for tests) |
| Media | Cloudinary |
| AI | OpenAI (gpt-4o-mini), keyword retrieval today, pgvector-ready |
| Video | Jitsi Meet (IFrame API) |
| Deploy target | Frontend → Vercel · Backend → Railway/Render · DB → Supabase |

## 6. Architecture
Modular monolith. One Spring Boot backend organized in layers (`controller`, `service`,
`repository`, `model`, `dto`, `security`, `config`) rather than microservices — simpler to build,
debug, and deploy as a portfolio project while still looking production-shaped. One React SPA
with nested dashboard routing behind a JWT-protected shell.

## 7. Build status
All 6 phases from the original roadmap are implemented, plus real image upload, a backend test
suite, and an admin broadcast-alert feature. See `08-final-report.md` for the full breakdown.

## 8. Repository layout
```
campus-connect/
├── backend-spring/     # Spring Boot API
├── frontend-react-ts/  # React SPA
├── db/schema.sql        # Full PostgreSQL schema
└── docs/                 # This deliverables set
```
