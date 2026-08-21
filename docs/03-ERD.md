# CampusConnect — Entity Relationship Diagram

Source of truth for columns/constraints is `db/schema.sql`. This is the logical view.

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : "assigned to"
    USERS ||--|| PROFILES : has
    USERS ||--o{ POSTS : authors
    POSTS ||--o{ POST_MEDIA : contains
    POSTS ||--o{ COMMENTS : has
    USERS ||--o{ COMMENTS : writes
    POSTS ||--o{ LIKES : "liked via"
    USERS ||--o{ LIKES : likes
    POSTS ||--o{ SAVES : "saved via"
    USERS ||--o{ SAVES : saves
    USERS ||--o{ FOLLOWS : "follower/followee"
    USERS ||--o{ GROUPS : owns
    GROUPS ||--o{ GROUP_MEMBERS : has
    USERS ||--o{ GROUP_MEMBERS : "member of"
    GROUPS ||--o| CHAT_ROOMS : provisions
    CHAT_ROOMS ||--o{ MESSAGES : contains
    USERS ||--o{ MESSAGES : sends
    GROUPS ||--o{ STUDY_ROOMS : hosts
    USERS ||--o{ STUDY_ROOMS : creates
    STUDY_ROOMS ||--o{ MEETING_SESSIONS : has
    STUDY_ROOMS ||--|| SHARED_NOTES : has
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ REPORTS : files
    POSTS ||--o{ REPORTS : "target of"
    USERS ||--o{ REPORTS : "target of"
    USERS ||--o{ AUDIT_LOGS : "performed by (admin)"

    USERS {
        uuid id PK
        string email UK
        string password_hash
        string full_name
        boolean enabled
        timestamp created_at
    }
    ROLES {
        bigint id PK
        string name UK "STUDENT | GROUP_ADMIN | ADMIN"
    }
    PROFILES {
        uuid user_id PK,FK
        string avatar_url
        string bio
        string department
        string year
        string interests
    }
    POSTS {
        uuid id PK
        uuid author_id FK
        text content
        timestamp created_at
    }
    POST_MEDIA {
        uuid id PK
        uuid post_id FK
        text url
        string media_type
    }
    COMMENTS {
        uuid id PK
        uuid post_id FK
        uuid author_id FK
        text content
        timestamp created_at
    }
    LIKES {
        uuid post_id PK,FK
        uuid user_id PK,FK
    }
    GROUPS {
        uuid id PK
        string name
        text description
        uuid owner_id FK
        timestamp created_at
    }
    GROUP_MEMBERS {
        uuid group_id PK,FK
        uuid user_id PK,FK
        string role
        timestamp joined_at
    }
    CHAT_ROOMS {
        uuid id PK
        boolean is_group
        uuid group_id FK
    }
    MESSAGES {
        uuid id PK
        uuid chat_room_id FK
        uuid sender_id FK
        text content
        timestamp sent_at
    }
    STUDY_ROOMS {
        uuid id PK
        uuid group_id FK
        string title
        timestamp scheduled_at
        uuid created_by FK
    }
    MEETING_SESSIONS {
        uuid id PK
        uuid study_room_id FK
        string jitsi_room_name
        timestamp started_at
        timestamp ended_at
    }
    SHARED_NOTES {
        uuid id PK
        uuid study_room_id FK
        text content
        timestamp updated_at
    }
    NOTIFICATIONS {
        uuid id PK
        uuid user_id FK
        string type
        text payload
        boolean is_read
        timestamp created_at
    }
    REPORTS {
        uuid id PK
        uuid reporter_id FK
        uuid target_post_id FK
        uuid target_user_id FK
        text reason
        string status
        timestamp created_at
    }
    AUDIT_LOGS {
        uuid id PK
        uuid admin_id FK
        string action
        string target_type
        uuid target_id
        timestamp created_at
    }
```

## Key relationship notes
- `users` — `profiles` is 1:1 (shared primary key).
- `groups` — `chat_rooms` is 1:1: every group gets exactly one chat room on creation.
- `study_rooms` — `shared_notes` is 1:1 in the current implementation (one notes doc per room).
- `likes` and `group_members` use composite primary keys (`post_id`+`user_id`, `group_id`+`user_id`)
  instead of a surrogate key, since the pair must be unique.
- `reports.target_post_id` and `reports.target_user_id` are both nullable — exactly one is set
  depending on what's being reported.
