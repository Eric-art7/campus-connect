# CampusConnect — API Specification

Base URL (local): `http://localhost:8080/api`
Auth: `Authorization: Bearer <jwt>` on every endpoint except `/auth/**`.
WebSocket endpoint: `ws://localhost:8080/ws` (SockJS + STOMP), also requires a Bearer token in the
STOMP `CONNECT` frame headers.

## Auth
| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| POST | `/auth/register` | none | `{fullName, email, password}` | `{token, email, fullName}` |
| POST | `/auth/login` | none | `{email, password}` | `{token, email, fullName}` |
| GET | `/me` | user | — | `{id, email, fullName, roles[]}` |

## Posts / Feed
| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| POST | `/posts` | user | `{content, mediaUrls[]}` | `PostResponse` — also kicks off async embedding for AI search (see AI Assistant section) |
| GET | `/posts?page=0&size=10` | user | — | `Page<PostResponse>` — chronological |
| GET | `/posts/for-you?page=0&size=10` | user | — | `Page<PostResponse>` — ranked in a single SQL query (`PostRepository.findForYouFeed`): posts from people you follow first, then everyone else, each group by recency |
| POST | `/posts/{postId}/like` | user | — | 204 (toggles like) |
| POST | `/posts/{postId}/save` | user | — | 204 (toggles save/bookmark) |
| GET | `/posts/saved?page=0&size=10` | user | — | `Page<PostResponse>` — posts you've saved, newest saved first |
| POST | `/posts/{postId}/comments` | user | `{content}` | `CommentResponse` |
| GET | `/posts/{postId}/comments` | user | — | `CommentResponse[]` |

`PostResponse`: `{id, authorId, authorName, content, mediaUrls[], likeCount, commentCount, likedByMe, savedByMe, followingAuthor, createdAt}`

## Follow
| Method | Path | Auth | Response |
|---|---|---|---|
| POST | `/users/{userId}/follow` | user | `FollowStatusResponse` |
| DELETE | `/users/{userId}/follow` | user | `FollowStatusResponse` |
| GET | `/users/{userId}/follow-status` | user | `FollowStatusResponse` |

`FollowStatusResponse`: `{following, followerCount, followingCount}`. Following someone notifies
them (`NEW_FOLLOWER` notification). You can't follow yourself (400).

## Groups
| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| POST | `/groups` | user | `{name, description}` | `GroupResponse` (also provisions a chat room) |
| POST | `/groups/{groupId}/join` | user | — | 204 |
| GET | `/groups` | user | — | `GroupResponse[]` (all groups) |
| GET | `/groups/mine` | user | — | `GroupResponse[]` (groups I'm a member of) |
| GET | `/groups/{groupId}/chat-room` | user | — | `{chatRoomId}` |

## Chat
| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| GET | `/chat/rooms/{chatRoomId}/messages` | user | — | `ChatMessageResponse[]` (history) |
| STOMP SEND `/app/chat.send` | — | user (via CONNECT header) | `{chatRoomId, content}` | broadcast to `/topic/room.{chatRoomId}` |
| STOMP SUBSCRIBE `/topic/broadcast` | — | user (via CONNECT header) | — | receives `BroadcastAlertPayload` whenever an admin sends a system alert |

## Study Rooms
| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| POST | `/study-rooms` | user | `{groupId?, title, scheduledAt?}` | `StudyRoomResponse` |
| GET | `/study-rooms` | user | — | `StudyRoomResponse[]` |
| GET | `/study-rooms/{roomId}/notes` | user | — | `{content}` |
| PUT | `/study-rooms/{roomId}/notes` | user | `{content}` | `{content}` |

`StudyRoomResponse`: `{id, groupId, title, scheduledAt, jitsiRoomName}` — join the meeting at
`https://meet.jit.si/{jitsiRoomName}` or via the embedded iframe.

## Uploads
| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| POST | `/uploads` | user | `multipart/form-data` with a `file` field (jpeg/png/webp/gif, ≤10MB) | `{url, publicId}` |

Uploads go straight to Cloudinary (`campusconnect/posts` folder); the returned `url` is what you
pass into `POST /posts`'s `mediaUrls[]`.

## AI Assistant
| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| POST | `/ai/chat` | user | `{prompt}` | `{answer, relatedPostIds[]}` |

Retrieval order: pgvector cosine-similarity search over embedded posts (`text-embedding-3-small`,
requires `OPENAI_API_KEY`) first; if that returns nothing (no key set, or no posts embedded yet),
falls back to keyword matching. New posts are embedded automatically in the background at
creation time — see `POST /admin/backfill-embeddings` below for posts created before this existed.

## Notifications
| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| GET | `/notifications` | user | — | `NotificationResponse[]` |
| POST | `/notifications/{id}/read` | user | — | 204 |

## Reports (student-facing)
| Method | Path | Auth | Body | Response |
|---|---|---|---|---|
| POST | `/reports` | user | `{targetPostId?, targetUserId?, reason}` | `ReportResponse` |

## Admin (`ROLE_ADMIN` required)
| Method | Path | Body | Response |
|---|---|---|---|
| POST | `/admin/broadcast` | `{title?, message}` | 204 — sends a SYSTEM_ALERT notification to every user and pushes it live to `/topic/broadcast` |
| POST | `/admin/backfill-embeddings` | — | `{embedded: number}` — embeds any post created before AI semantic search existed |
| POST | `/admin/users/{userId}/ban` | — | 204 |
| DELETE | `/admin/posts/{postId}` | — | 204 |
| GET | `/admin/reports` | — | `ReportResponse[]` (status = OPEN) |
| POST | `/admin/reports/{reportId}/resolve` | `{status: "RESOLVED"\|"DISMISSED"}` | 204 |

## Error format
```json
{ "error": "human-readable message" }
```
Returned with `400` for validation/business errors and `401` for bad credentials.

## Environment variables the backend reads
| Var | Purpose | Default |
|---|---|---|
| `DB_USERNAME` / `DB_PASSWORD` | PostgreSQL credentials | `postgres` / `postgres` |
| `JWT_SECRET` | HMAC signing key (32+ chars) | dev-only fallback, **must** override in prod |
| `OPENAI_API_KEY` | Enables real AI answers | if unset, `/ai/chat` returns matched posts without an LLM call |
