# ConnectHub Project Report

## 1. Project Definition

ConnectHub is a backend-only social media simulator built in Java for a data structures course project. It is a console application, not a web or mobile app. It models core backend features found in platforms like Facebook and X:

- user registration and secure login
- logout and current-session handling
- follow and unfollow relationships
- creating, deleting, liking, and commenting on posts
- hashtag search and trending analysis
- feed generation
- friend suggestions
- shortest connection search using BFS
- save/load through `.txt` files

The goal is educational: show how data structures and algorithms solve realistic backend problems.

## 2. System Modules

- `core.models`: shared data models such as `User`, `Post`, and `Comment`.
- `core.utils`: shared helpers such as sorting, validation, ID generation, and password hashing.
- `core.exceptions`: domain exceptions such as duplicate username and missing user/post.
- `features.user_management`: account creation, login support, username lookup, validation, and user persistence.
- `features.posts_and_hashtags`: posts, likes, comments, hashtags, and trending analysis.
- `features.social_graph`: follow graph, BFS path finding, and suggestions.
- `features.feed`: visible-post collection and feed sorting.
- `app`: main console menu and session integration.

## 3. Authentication And Session Flow

ConnectHub now uses a real login flow instead of simply selecting a user.

Registration asks for:

- username
- name
- bio
- password
- password confirmation

Login asks for:

- username or user ID
- password

Logout is available from the main menu as option `21`.

Features that modify or depend on the active account require a logged-in user. Examples:

- follow/unfollow
- create post
- delete post
- like post
- comment
- feed
- suggestions

If no user is logged in, the app prints:

```text
Please login first.
```

## 4. Password Handling

Passwords are not saved as plain text. They are converted to salted PBKDF2 hashes by `core.utils.PasswordHasher`.

Strong password rules:

- at least 8 characters
- uppercase letter
- lowercase letter
- number
- symbol
- no spaces
- must not contain the username
- must not contain the word `password`

This keeps the project understandable for students while still demonstrating a correct security design.

## 5. Data Structures Used

### Users

Structures:

- `HashMap<String, User> usersById`
- `HashMap<String, User> usersByUsername`
- `ArrayList<User> users`

Why:

- IDs and usernames need fast lookup.
- Duplicate usernames must be rejected quickly.
- The list is useful for display.

Complexity:

- search by ID: `O(1)` average
- search by username: `O(1)` average
- register user: `O(1)` average plus password hashing cost

### Posts

Structures:

- `HashMap<String, Post> postsById`
- `HashMap<String, List<Post>> postsByUserId`
- `ArrayList<Comment>` inside each post
- `LinkedHashSet<String>` for likes

Why:

- posts are found quickly by ID
- profile/feed views can collect posts by user
- comments preserve insertion order
- likes cannot be duplicated

### Hashtags

Structure:

- `HashMap<String, List<String>> postsByHashtag`

Why:

- one hashtag can belong to many posts
- hashtag search should not scan every post
- trending can count the size of each list

### Social Graph

Structure:

- `Map<String, Set<String>> adjacencyList`

Meaning:

```text
followerId -> followeeId
```

Why:

- social relationships are naturally a graph
- adjacency lists are space-efficient for sparse networks
- sets prevent duplicate follow edges

### BFS Queue

Structures:

- `Queue<String>` for traversal
- `HashSet<String>` for visited users
- `HashMap<String, String>` to rebuild the shortest path

Why:

- BFS finds the shortest path in an unweighted graph.
- Suggestions can explore friends-of-friends level by level.

### Sorting

Used for:

- feed by newest
- feed by most liked
- trending hashtags
- stable display order

Sorting complexity is usually `O(n log n)` for the selected list.

## 6. Main Menu

```text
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

## 7. File Persistence

Files:

- `data/users.txt`
- `data/posts.txt`
- `data/hashtags.txt`
- `data/follows.txt`

User file format:

```text
USER    userId    username    base64Name    base64Bio    passwordHash
```

Post file records:

- `POST` lines store post data and liked user IDs.
- `COMMENT` lines store comments under posts.

Follow file format:

```text
followerId,followeeId
```

The app loads data automatically on startup and saves when option `20` is selected. If there are unsaved changes on exit, the app asks whether to save first.

## 8. Demo Accounts

The default sample data includes these usernames:

- `yasser`
- `lina`
- `omar`
- `maya`
- `karim`

Password for all demo users:

```text
DemoPass!2026
```

## 9. Testing

Compile:

```powershell
$files = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d .\out $files
```

Run:

```powershell
java -cp .\out app.ConnectHubApp
```

Self-tests:

```powershell
java -cp .\out features.user_management.UserMenu --self-test
java -cp .\out features.posts_and_hashtags.PostMenu --self-test
java -cp .\out features.social_graph.SocialMenu --self-test
```

Manual QA checklist:

- Register with a strong password.
- Try registering a duplicate username.
- Try registering with a weak password.
- Login with a wrong password.
- Login with the correct password.
- Access protected features while logged in.
- Logout.
- Try protected features while logged out.
- Save data.
- Restart and confirm login still works from saved data.

## 10. Conclusion

ConnectHub demonstrates how data structures support backend social media features. Hash maps provide fast lookup, adjacency lists model social relationships, queues enable BFS, sets prevent duplicates, lists store ordered collections, and sorting ranks feeds and hashtags. The final system is small enough for a course demo but complete enough to show realistic backend design decisions.
