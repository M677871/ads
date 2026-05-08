
# ConnectHub Demo Script

## Before The Demo

Compile from the `ConnectHub` folder:

```powershell
$files = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d .\out $files
```

Run:

```powershell
java -cp .\out app.ConnectHubApp
```

Demo login:

```text
username: yasser
password: DemoPass!2026
```

## Demo Flow

### 1. Start The App

Show that the app automatically loads:

- users
- posts
- follows

Expected line:

```text
Loaded data summary: 5 users, 5 posts, 7 follow relationships.
```

### 2. Login

Choose:

```text
3. Login
```

Enter:

```text
yasser
DemoPass!2026
```

Explain:

- Login is password-based.
- Passwords are checked against PBKDF2 hashes.
- The current user appears in the header.

### 3. View Current Profile

Choose:

```text
4. View Current User Profile
```

Explain:

- User data is retrieved from hash maps.
- Follower/following counts come from the graph.
- Recent posts come from post storage.

### 4. Show Users

Choose:

```text
18. Display All Users
```

Explain:

- Users are stored by ID and username in `HashMap`.
- Display uses a sorted list copy.

### 5. Feed

Choose:

```text
14. View Feed - Newest
15. View Feed - Most Liked
```

Explain:

- Feed includes the current user's posts and followed users' posts.
- Newest feed sorts by date.
- Most-liked feed sorts by like count.

### 6. Hashtags

Choose:

```text
12. Search Posts by Hashtag
```

Try:

```text
#backend
```

Then choose:

```text
13. View Trending Hashtags
```

Explain:

- Hashtag search uses `Map<String, List<String>>`.
- Trending sorts hashtags by frequency.

### 7. Social Graph

Choose:

```text
16. Friend Suggestions
```

Explain:

- Suggestions are based on graph traversal.
- Direct follows are excluded.

Choose:

```text
17. Shortest Connection Between Users
```

Use:

```text
Start: leave blank
Target: karim
```

Explain:

- BFS uses a queue.
- The previous-user map rebuilds the path.

### 8. Create A Post

Choose:

```text
8. Create Post
```

Example:

```text
Testing secure login and #java data structures.
```

Explain:

- Post is stored by ID.
- Hashtag index is updated.
- Unsaved changes are tracked.

### 9. Logout

Choose:

```text
21. Logout
```

Then try:

```text
8. Create Post
```

Expected:

```text
Please login first.
```

Explain:

- Protected features require an active session.

### 10. Save

Login again if needed, or save directly:

```text
20. Save Data
```

Explain:

- Users, posts, hashtags, and follows are written to text files.
- User passwords are stored as hashes, not plain text.

## QA Cases To Mention

- Duplicate username shows a clear message.
- Weak password is rejected.
- Wrong password does not login.
- Correct password logs in.
- Logout clears the current session.
- Protected features are blocked while logged out.
- Saved data loads again after restarting.
