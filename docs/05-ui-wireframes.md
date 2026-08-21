# CampusConnect — UI Wireframes

Low-fidelity layout reference for each screen. Matches what's implemented in `frontend-react-ts/`.

## Login / Register
```
┌───────────────────────────────┐
│         CampusConnect          │
│                                 │
│  Email      [______________]   │
│  Password   [______________]   │
│                                 │
│         [   Log in   ]         │
│                                 │
│  No account? Register          │
└───────────────────────────────┘
```

## Dashboard shell (applies to every page below)
```
┌────────────┬──────────────────────────────────────┐
│ CampusConn │                                        │
│            │                                        │
│ 🏠 Feed     │              <page content>            │
│ 👥 Groups   │                                        │
│ 💬 Chat     │                                        │
│ 📚 Study    │                                        │
│ 🔖 Saved    │                                        │
│ ✨ AI       │                                        │
│ 🔔 Notifs   │                                        │
│ 🛡️ Admin*   │                                  [✨]  │  ← floating AI button
│            │                                        │
│ ──────────  │                                        │
│ Jane Doe    │                                        │
│ Log out     │                                        │
└────────────┴──────────────────────────────────────┘
  *Admin link only shown if the logged-in user has ROLE_ADMIN
```

## Feed
```
┌──────────────────────────────┐
│ Feed          [Latest|For You]│
│ ┌────────────────────────────┐│
│ │ [ text box: share...      ]││
│ │ 📷 Add image      [ Post ] ││
│ └────────────────────────────┘│
│ ┌────────────────────────────┐│
│ │ (A) Ada Lovelace  [Follow] ││
│ │      2h ago                ││
│ │ Anyone up for CS study?     ││
│ │ ♡ 3    💬 1            📑  ││
│ └────────────────────────────┘│
│ ┌────────────────────────────┐│
│ │ ...next post...             ││
│ └────────────────────────────┘│
└──────────────────────────────┘
  Follow button hidden on your own posts; shows "Following" once you've followed someone.
  📑 saves the post (becomes 🔖 once saved) — saved posts show up under the Saved tab.
```

## Groups
```
┌──────────────────────────────┐
│ Groups                        │
│ ┌────────────────────────────┐│
│ │ Create a group               │
│ │ [name] [description] [Create]│
│ └────────────────────────────┘│
│ ┌────────────────────────────┐│
│ │ CS 101 Study Squad   [Join] ││
│ │ 12 members                  ││
│ └────────────────────────────┘│
│ ┌────────────────────────────┐│
│ │ Photography Club  [Open chat]│  ← already a member
│ └────────────────────────────┘│
└──────────────────────────────┘
```

## Chat
```
┌────────────┬─────────────────────────┐
│ Your groups │  Ada: anyone free at 6? │
│ ▸ CS 101     │  You: yeah I'm in       │
│   Photo Club │                          │
│              │  [ type a message... ] [Send] │
└────────────┴─────────────────────────┘
```

## Study Rooms
```
┌────────────┬─────────────────────────┐
│ [+ new room]│  ┌───────────────────┐  │
│ ▸ Midterm    │  │  (Jitsi video)     │  │
│   review     │  └───────────────────┘  │
│              │  Shared notes           │
│              │  [___________________]  │
└────────────┴─────────────────────────┘
```

## AI Assistant (page + floating widget share the same layout)
```
┌──────────────────────────────┐
│ AI Assistant                  │
│ ┌────────────────────────────┐│
│ │           find internships? ││  ← user, right-aligned
│ │ Found 3 posts mentioning... ││  ← assistant, left-aligned
│ └────────────────────────────┘│
│ [ ask something... ]   [Send] │
└──────────────────────────────┘
```

## Admin
```
┌──────────────────────────────┐
│ Admin                         │
│ ┌────────────────────────────┐│
│ │ 📢 Send alert to all users   ││
│ │ [title]                      ││
│ │ [message.................]   ││
│ │              [Send to all]   ││
│ └────────────────────────────┘│
│ ┌───────────────┬────────────┐│
│ │ Ban a user      │ Delete post││
│ │ [user id][Ban]   │[id][Delete]││
│ └───────────────┴────────────┘│
│ Open reports                  │
│ ┌────────────────────────────┐│
│ │ Spam content [Resolve][Dismiss]│
│ └────────────────────────────┘│
└──────────────────────────────┘
```

## Live system alert banner (shown over any page)
```
┌──────────────────────────────┐
│ 📢 Campus closure              │
│ Classes cancelled tomorrow.  ✕│
└──────────────────────────────┘
```
