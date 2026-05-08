# Social Graph Feature

## Overview
The Social Graph feature is a core component of the ConnectHub application, providing a robust infrastructure to manage user connections, followers, and network paths. It allows users to build relationships, analyze their social network, and receive intelligent follower suggestions based on mutual connections.

## Key Components
- **FollowManager**: Handles the business logic for following and unfollowing users, ensuring edge integrity.
- **GraphStorage**: Abstracts data access for the overarching social graph operations.
- **GraphFileHandler**: Manages file I/O operations to persist and load graph edges effectively.
- **PathFinder**: Analyzes the network to find the shortest paths and degrees of separation between users.
- **SocialGraph**: Represents the network of users securely using an adjacency list model.
- **SuggestionEngine**: Recommends new connections by calculating mutual friends and network degrees.
- **SocialMenu**: Provides an interactive CLI layer to expose graph functions safely.

## Data Structures Utilized
- **HashMap & Map**: Employed as the foundational adjacency list to map users to their connections for $O(1)$ average lookups.
- **HashSet & Set**: Maintains unique connection limits and prevents duplicate follow edges. 
- **Queue (ArrayDeque)**: Implements Breadth-First Search (BFS) within `PathFinder` to discover shortest paths predictably.
- **ArrayList & List**: Standard collections to maintain ordered sequences like paths and suggested friends.
- **TreeMap & TreeSet**: Maintains naturally sorted elements for consistent presentation within the user interface logic.

## Follow Edge Direction

ConnectHub uses a directed graph:

```text
followerId -> followeeId
```

That means if `user-a` follows `user-b`, the reverse edge does not exist unless
`user-b` also follows `user-a`.

## File Format

Follow relationships are stored in:

```text
data/follows.txt
```

Saved format:

```text
followerId,followeeId
```

The loader also accepts simple whitespace-separated or `follower -> followee`
lines, but saving always writes comma-separated records.

## QA Checks

The social graph self-test checks:

- register users in the graph
- reject self-follow
- reject duplicate follows
- reject missing users
- unfollow existing edges
- reject unfollow when no relationship exists
- generate friend suggestions
- find shortest connection with BFS
- save/load follow relationships

Run from the `ConnectHub` folder:

```powershell
java -cp .\out features.social_graph.SocialMenu --self-test
```
