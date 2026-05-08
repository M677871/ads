
# Feed Feature

This package implements feed generation for ConnectHub.

## Main Classes

### FeedGenerator

Location:

```text
features.feed.FeedGenerator
```

Responsibilities:

- Collect posts visible to a user.
- Include the user's own posts.
- Include posts from users they follow.
- Return feed results sorted by newest or most liked.

Data structures used:

- `LinkedHashSet<String>` for visible user IDs.
- `ArrayList<Post>` for collected feed posts.

Why:

- The set prevents duplicate visible user IDs.
- The list is easy to sort and display.

### FeedSorter

Location:

```text
features.feed.FeedSorter
```

Responsibilities:

- Sort posts by newest first.
- Sort posts by most liked first.
- Apply a result limit.

Sorting rules:

- Newest feed: `createdAt` descending, then post ID.
- Most-liked feed: like count descending, then `createdAt` descending, then post ID.

## Data Flow

For a user feed:

1. Start with the current user's ID.
2. Add all user IDs that the current user follows from `SocialGraph`.
3. Collect posts for each visible user from `PostStorage`.
4. Sort the collected posts with `FeedSorter`.
5. Return only the requested limit.

## Complexity

Let:

- `u` = number of visible users.
- `f` = number of visible posts.

Complexity:

- Collect visible users: `O(u)`.
- Collect visible posts: `O(f)`.
- Sort feed: `O(f log f)`.

## Main App Menu Options

Feed is exposed from the main menu:

```text
14. View Feed - Newest
15. View Feed - Most Liked
```

Both options require a logged-in user. If no user is logged in, the app prints:

```text
Please login first.
```
