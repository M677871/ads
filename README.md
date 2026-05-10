# ConnectHub Backend

ConnectHub is a Java console-based social media backend simulator for a data structures course project. It demonstrates user accounts, secure login, follow relationships, posts, comments, hashtags, feeds, friend suggestions, shortest connection search with BFS, and text-file persistence.

The application entry point is `src/app/ConnectHubApp.java`.

## Main Features

- Register users with unique usernames and strong passwords.
- Login with username/user ID and password.
- Logout from the active session.
- Follow and unfollow users through a directed social graph.
- Create posts, delete your own posts, like posts, and comment on posts.
- Search posts by hashtag and view trending hashtags.
- View feeds sorted by newest or most liked.
- Get friend suggestions from the graph.
- Find the shortest connection between two users using BFS.
- Save and load data from `.txt` files.

## Getting Started

### 1. Clone the Repository

Clone the project to your local machine and navigate into the main project folder:

```bash
git clone https://github.com/M677871/ads.git
cd ads/ConnectHub
```

### 2. Compile and Run

 Requirement: JDK installed with `javac` and `java` available on `PATH`.

**On Windows (PowerShell):**
```powershell
$files = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d .\out $files
java -cp .\out app.ConnectHubApp
```

**On Mac/Linux (Bash):**
```bash
javac -d out $(find src -name "*.java")
java -cp out app.ConnectHubApp
```

## Demo Login

The sample users in `data/users.txt` are already migrated to the secure password format.

Demo accounts:

- `yasser`
- `lina`
- `omar`
- `maya`
- `karim`

Demo password for all sample accounts:

```text
DemoPass!2026
```

## Main Menu

```text
===== ConnectHub Backend =====
Current user: none
1. Load Sample Demo Data
2. Register New User
3. Login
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
21. Logout
0. Exit
```

## Suggested Demo Flow

1. Run the app.
2. Login with username `yasser` and password `DemoPass!2026`.
3. Choose `4` to view the current profile.
4. Choose `14` to view feed by newest.
5. Choose `15` to view feed by most liked.
6. Choose `13` to show trending hashtags.
7. Choose `16` to show friend suggestions.
8. Choose `17` to show the shortest connection between two users.
9. Choose `8` to create a new post.
10. Choose `10` or `11` to like or comment on a post.
11. Choose `21` to logout.
12. Try option `8` while logged out to show access control.
13. Choose `20` to save data.

## Authentication And Password Rules

Registration requires a strong password:

- At least 8 characters.
- Contains uppercase and lowercase letters.
- Contains at least one number.
- Contains at least one symbol.
- Cannot contain spaces.
- Cannot contain the username.
- Cannot contain the word `password`.

Passwords are not saved as plain text. ConnectHub stores salted PBKDF2 hashes through `core.utils.PasswordHasher`.

## Persistence Files

- `data/users.txt`: user profiles and password hashes.
- `data/posts.txt`: posts, likes, and comments.
- `data/hashtags.txt`: hashtag-to-post index.
- `data/follows.txt`: directed follow edges.

`users.txt` format:

```text
USER    userId    username    base64Name    base64Bio    passwordHash
```

Older 5-column user records still load, but login is blocked for those accounts because they do not have a password hash.

## Data Structures Used

- `HashMap` / `Map`: users and posts by ID/username for fast lookup.
- Adjacency-list graph with `Map<String, Set<String>>`: follow relationships.
- `Queue`: BFS for shortest connection and suggestions.
- `HashSet` / `LinkedHashSet` / `TreeSet`: prevent duplicate follows and likes.
- `ArrayList` / `List`: users, posts, comments, and display results.
- `Map<String, List<String>>`: hashtag index.
- Sorting with comparators: feeds, most-liked posts, and trending hashtags.

## Big-O Summary

| Feature | Main Structure / Technique | Time Complexity |
| --- | --- | --- |
| Register user | Hash map insert + password hash | `O(1)` average plus hash cost |
| Login | Hash map lookup + password verification | `O(1)` average plus hash verification |
| Search user | Hash map lookup | `O(1)` average |
| Follow / unfollow | Adjacency-list set update | `O(1)` average |
| Create post | Hash map insert + hashtag extraction | `O(h)` |
| Like post | Set insert | `O(1)` average |
| Comment on post | List append | `O(1)` average |
| Search hashtag | Hash map lookup + result collection | `O(k)` |
| Trending hashtags | Sort hashtag counts | `O(t log t)` |
| Feed sorting | Collect visible posts + sort | `O(f log f)` |
| Friend suggestions | BFS | `O(V + E)` |
| Shortest connection | BFS | `O(V + E)` |
| Save/load files | Linear file processing | `O(n)` |

## Self-Tests

```powershell
java -cp .\out features.user_management.UserMenu --self-test
java -cp .\out features.posts_and_hashtags.PostMenu --self-test
java -cp .\out features.social_graph.SocialMenu --self-test
```

Expected output:

```text
User management self-test passed.
Posts and hashtags self-test passed.
Social graph self-test passed.
```
