# CampusConnect — User Manual

## Getting started
1. Go to the app URL and click **Register**. Enter your name, university email, and a password
   (8+ characters).
2. You're logged in automatically and land on your **Feed**.

## Feed
- Type into the box at the top and click **Post** to share an update (optionally add an image).
- Click the heart to like a post, click the comment count to open/close comments.
- Click **Follow** on someone else's post to follow them — you'll see a **Following** label once
  you do, and they'll get a notification.
- Switch between **Latest** (everyone, newest first) and **For You** (people you follow, ranked
  first) using the toggle next to the Feed title.
- Tap 📑 on any post to save it for later — it turns into 🔖 and shows up in the **Saved** tab.

## Groups
- Go to **Groups** to see every group on campus.
- Click **Create** to start your own (you become its admin automatically, and a group chat is
  created for you).
- Click **Join** on any group to become a member — this unlocks its chat in the **Chat** tab.

## Chat
- Pick a group from the left list. Messages arrive live — no refresh needed.
- Type a message and hit Enter or click **Send**.

## Study Rooms
- Go to **Study Rooms**, name a room, and click **Create room**.
- Click a room in the list to join its video meeting (powered by Jitsi — no extra login needed)
  and open its shared notes, which everyone in the room can edit.

## Saved
- The **Saved** tab lists every post you've bookmarked, most recently saved first.
- Tap 🔖 on a post there to unsave it — it disappears from this list right away.

## AI Assistant
- Use the dedicated **AI Assistant** page, or the ✨ button in the bottom-right corner from any
  screen.
- Ask things like "find internship posts" or "summarize recent CS study group activity" — it
  searches campus posts for relevant context before answering.

## Notifications
- The **Notifications** tab shows updates (new comments, group invites, etc). Click one to mark
  it read.

## Reporting content
- If you see something inappropriate, use the report action (wired to `POST /api/reports`) —
  campus admins review it from their Admin dashboard.

## For admins
- If your account has the ADMIN role, an **Admin** tab appears in the sidebar.
- **Send an alert to everyone**: type an optional title and a message, click **Send to all
  users**. Anyone currently online sees it as a banner immediately; everyone else sees it the
  next time they open their Notifications tab.
- From there you can also ban a user by ID, delete a post by ID, and resolve or dismiss open reports.
