
# ConnectHub Backend

ConnectHub is a backend-only social media simulator for an advanced data structures course project. The system supports user registration, follow relationships, post creation, hashtags, likes, comments, feed generation, friend suggestions, and shortest-connection queries between users.

This repository is implemented in Java, so the application entry point is `src/app/ConnectHubApp.java`.

## Project Idea

The project models a small social platform where:

- Users can register and manage a profile.
- Users can follow and unfollow each other through a directed graph.
- Users can create posts, like posts, and comment on posts.
- Posts are indexed by hashtags for search and trending analysis.
- The app can generate a feed by newest posts or most-liked posts.
- The social graph supports friend suggestions and shortest connection search using BFS.

## How To Compile And Run

Open a terminal in the `ConnectHub` folder and run:

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp out app.ConnectHubApp
```

Requirements:

- JDK installed with `javac` and `java` available on PATH.
- Run from the `ConnectHub` folder so the app can use the local `data/` directory.

## Demo Steps

Suggested live demo flow:

1. Start the app.
2. Choose `1` to load sample demo data.
3. Choose `18` to display all users.
4. Choose `3` to confirm or switch the logged-in user.
5. Choose `4` to show the current profile.
6. Choose `14` to view feed by newest.
7. Choose `15` to view feed by most liked.
8. Choose `13` to show trending hashtags.
9. Choose `16` to show friend suggestions.
10. Choose `17` to show the shortest connection between two users.
11. Choose `8` to create a new post.
12. Choose `10` or `11` to like or comment on a post.
13. Choose `20` to save data.

## Yasser's Responsibilities

Yasser's completed integration work in this repo:

- Built the main console application entry flow.
- Added the full backend menu for all major features.
- Connected user, post, hashtag, graph, and feed modules.
- Added logged-in user session management.
- Added sample demo data for presentation use.
- Added startup load and manual save integration.
- Added input validation so invalid menu choices and blank input do not crash the app.
- Updated the README for demo and presentation support.

## Data Structures Used And Why

- `HashMap` / `Map` in user and post storage:
  Fast lookup by ID and username.
- Adjacency list graph with `Map<String, Set<String>>`:
  Efficient representation of follow relationships.
- `Queue` in BFS path finding and suggestion traversal:
  Needed for shortest-path and level-order graph exploration.
- `ArrayList` for users, posts, comments, and returned views:
  Simple iteration and display in menu workflows.
- `LinkedHashSet` / `TreeSet` in likes and follows:
  Prevents duplicates while preserving stable ordering where useful.
- `Map<String, List<String>>` in hashtag indexing:
  Maps each hashtag to the post IDs that contain it.
- Sorting with comparators:
  Used for feeds, trending hashtags, and display order.

## Big-O Table

| Feature | Main Structure / Technique | Time Complexity |
| --- | --- | --- |
| Register user | Hash map insert | `O(1)` average |
| Search user by ID / username | Hash map lookup | `O(1)` average |
| Follow / unfollow user | Adjacency-list set update | `O(1)` average |
| Create post | Hash map insert + hashtag extraction | `O(h)` where `h` is hashtag count |
| Delete post | Hash map remove + hashtag cleanup | `O(h + p)` |
| Like post | Set insert | `O(1)` average |
| Comment on post | List append | `O(1)` average |
| Search posts by hashtag | Hash map lookup + result collection | `O(k)` |
| Trending hashtags | Sort hashtag frequency list | `O(t log t)` |
| Feed by newest / most liked | Collect visible posts + sort | `O(f log f)` |
| Friend suggestions | BFS on follow graph | `O(V + E)` |
| Shortest connection | BFS on follow graph | `O(V + E)` |
| Save users/posts/follows | Linear write over stored records | `O(n)` |

Notes:

- `h` = number of hashtags in the post being processed.
- `p` = number of post IDs removed from hashtag buckets touched by that post.
- `k` = number of posts returned for a hashtag.
- `t` = number of distinct hashtags.
- `f` = number of posts visible in the generated feed.
- `V` = number of users in the graph, `E` = number of follow edges.

## Persistence Notes

- Users are stored in `data/users.txt`.
- Posts, likes, and comments are stored in `data/posts.txt`.
- Hashtag index is stored in `data/hashtags.txt`.
- Follow edges are stored in `data/follows.txt`.
- On startup, the app loads existing data automatically.
- Use menu option `20` to save current data.

## Main Menu

```text
===== ConnectHub Backend =====
1. Load Sample Demo Data
2. Register New User
3. Login / Select User
4. View Current User Profile
5. Search User
6. Follow User
7. Unfollow User
8. Create Post
9. Delete Post
10. Like Post
11. Comment on Post
12. Search Posts by Hashtag
13. View Trending Hashtags
14. View Feed - Newest
15. View Feed - Most Liked
16. Friend Suggestions
17. Shortest Connection Between Users
18. Display All Users
19. Display All Posts
20. Save Data
0. Exit
```
