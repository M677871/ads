
# Data Structures Explained

This document summarizes the main data structures used in ConnectHub and why they fit the project.

## HashMap / Map

Used in:

- `UserStorage`
- `PostStorage`
- `HashtagIndex`
- `SocialGraph`

Examples:

```java
Map<String, User> usersById;
Map<String, User> usersByUsername;
Map<String, Post> postsById;
Map<String, Set<String>> adjacencyList;
```

Why:

- Fast average lookup: `O(1)`.
- Useful when each record has a unique key, such as user ID, username, or post ID.
- Helps avoid scanning a full list every time.

## Graph / Adjacency List

Used in:

- `SocialGraph`

Structure:

```java
Map<String, Set<String>> adjacencyList;
```

Meaning:

```text
followerId -> set of users that followerId follows
```

Why:

- Social media relationships form a graph.
- An adjacency list is efficient for sparse graphs.
- It is easier to add/remove follows than with an adjacency matrix.

Complexity:

- Follow/unfollow: `O(1)` average.
- Show following: `O(k)` where `k` is number of followed users.
- BFS: `O(V + E)`.

## Queue

Used in:

- `PathFinder`
- `SuggestionEngine`

Why:

- BFS needs a queue to process users level by level.
- BFS guarantees the shortest path in an unweighted graph.

Example:

```java
Queue<String> queue = new ArrayDeque<>();
```

## HashSet / Set

Used in:

- follow relationships
- liked users
- BFS visited users

Why:

- Prevents duplicates.
- Fast average membership check.

Examples:

- A user cannot follow the same user twice.
- A user cannot like the same post twice.
- BFS should not visit the same user repeatedly.

## List / ArrayList

Used in:

- all users display list
- posts by user
- comments
- feed results
- shortest path output

Why:

- Easy to append and iterate.
- Preserves order where useful, such as comments and displayed results.

## Dictionary / HashMap Of Lists

Used in:

- `HashtagIndex`

Structure:

```java
Map<String, List<String>> postsByHashtag;
```

Meaning:

```text
#java -> [post-1, post-5, post-9]
```

Why:

- One hashtag can appear in many posts.
- Searching by hashtag becomes a direct map lookup.

## Sorting

Used in:

- newest feed
- most-liked feed
- trending hashtags
- stable user/post display

Why:

- Social media features often rank data.
- Sorting on demand keeps the code simpler than maintaining a permanently sorted structure.

Complexity:

- `O(n log n)` for sorting `n` records.

## Password Hashing

Used in:

- `PasswordHasher`

Technique:

- PBKDF2 with a random salt.

Why:

- Passwords should not be saved as plain text.
- The stored value is a hash string, not the original password.

This is not a data structure, but it is an important backend design decision added to support safe login.
