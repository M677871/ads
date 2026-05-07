
# ConnectHub Project Report

## 1. Project Definition

ConnectHub is a backend-only social networking application built for an Advanced Data Structures course project. It simulates the core behavior of modern social media platforms such as Facebook and X (formerly Twitter), but in a simplified academic form that focuses on data structures, algorithms, and console interaction rather than UI design.

The idea is not to compete with Facebook or X as a real-world platform. Instead, the goal is to model the main backend operations behind a social network:

- user registration and profile management
- follow and unfollow relationships
- creating and deleting posts
- liking posts and adding comments
- searching by hashtag
- viewing trending hashtags
- generating feeds
- suggesting connections
- finding the shortest connection between users

### Is It a New App or Similar to Existing Apps?

ConnectHub is a new educational application, but it is inspired by the behavior of existing social media systems.

Similarities:

- Like Facebook, users can connect with other users and interact through posts.
- Like X, users can publish short text posts and use hashtags.
- Like Instagram and Facebook, users can like posts and comment on them.

Differences:

- ConnectHub is console-based, not web-based or mobile-based.
- It is designed for demonstrating data structures and algorithms, not for real production use.
- It stores and loads data from simple text files instead of using a database.
- It focuses on explaining why certain data structures were chosen.

So, ConnectHub is best described as a small social media backend simulator inspired by Facebook and X, created for academic learning.

## 2. Project Goals

The main goals of the project are:

- to apply advanced data structures in a realistic problem
- to connect multiple features into one complete backend system
- to build a working console application that can be demonstrated live
- to show how graph traversal, hashing, indexing, and sorting solve social media problems

## 3. Main System Modules

The system is divided into the following main parts:

- User Management
- Posts and Hashtags
- Social Graph
- Feed Generation
- App Integration and Menu
- File Persistence

Each part solves a specific backend problem, and all parts are connected through the main menu.

## 4. Data Structures Used

This section explains which data structures were used, what alternatives existed, why they were not selected, and what each chosen structure does in the system.

### 4.1 Users: `HashMap` / `Map` and `ArrayList`

Used in the project:

- `Map<String, User> usersById`
- `Map<String, User> usersByUsername`
- `List<User> users`

Purpose:

- fast user lookup by ID
- fast user lookup by username
- easy iteration over all users for display

Alternative options:

- `ArrayList<User>` only
- `TreeMap<String, User>`
- `LinkedList<User>`

Why not only `ArrayList<User>`?

- Searching for a user by ID or username would require scanning the whole list.
- That would take `O(n)` time.
- In a social network backend, user lookup happens often, so this is inefficient.

Why not `TreeMap<String, User>`?

- `TreeMap` keeps keys sorted, but insertion and lookup are `O(log n)`.
- In this project, sorted lookup is not the main requirement.
- `HashMap` gives average `O(1)` lookup, which is better for frequent searches.

Why not `LinkedList<User>`?

- `LinkedList` is not efficient for random access or searching.
- It provides no advantage for this use case.

Why `HashMap` was chosen:

- average `O(1)` insertion and lookup
- ideal for searching users quickly
- easy to maintain separate indexes for ID and username

Functionality supported:

- register a user
- search a user by ID
- search a user by username
- display all users

### 4.2 Posts: `HashMap`, `Map<String, List<Post>>`, and `ArrayList`

Used in the project:

- `Map<String, Post> postsById`
- `Map<String, List<Post>> postsByUserId`

Purpose:

- direct access to a post by post ID
- grouping posts by author
- fast retrieval of a user's posts

Alternative options:

- one large `List<Post>` for everything
- `TreeMap`
- database-style structures

Why not one large list?

- To find one post by ID, the system would have to scan all posts.
- To find all posts of one user, the system would again scan all posts.
- This is slower and less organized.

Why not `TreeMap`?

- Sorted ordering by key is not needed for the core operations.
- `HashMap` is faster on average for lookup.

Why this structure was chosen:

- `postsById` gives direct access to a post
- `postsByUserId` makes feed and profile generation easier
- lists are simple for storing multiple posts by the same user

Functionality supported:

- create post
- delete post
- display all posts
- display posts for a specific user
- generate feed

### 4.3 Social Graph: Adjacency List

Used in the project:

- `Map<String, Set<String>> adjacencyList`

Purpose:

- represent who follows whom
- each user ID maps to the set of users they follow

Alternative options:

- adjacency matrix
- edge list only
- disjoint set / union-find

Why not adjacency matrix?

- An adjacency matrix needs `O(V^2)` memory, where `V` is the number of users.
- In social networks, each user usually follows only a small subset of all users.
- That makes the graph sparse, so an adjacency matrix wastes space.

Why not only an edge list?

- To find who a user follows, the system would need to scan all edges.
- That is slower than direct adjacency lookup.

Why not union-find?

- Union-find is good for connectivity groups, but not for directed follow relationships.
- It also does not help with shortest path in a directed graph.

Why adjacency list was chosen:

- space-efficient for sparse graphs
- easy to add or remove follow edges
- supports BFS naturally
- good balance between performance and simplicity

Functionality supported:

- follow user
- unfollow user
- view followers
- view following
- friend suggestions
- shortest connection between users

### 4.4 Queue for BFS

Used in the project:

- `Queue<String>` during BFS in path finding and suggestion logic

Purpose:

- explore the graph level by level
- find the shortest path between two users
- discover friends-of-friends

Alternative options:

- stack / DFS
- recursion

Why not DFS?

- DFS does not guarantee the shortest path in an unweighted graph.
- BFS is the correct algorithm when the goal is minimum number of edges.

Why not recursion?

- Recursion may be harder to control and explain for breadth-first traversal.
- BFS naturally uses a queue.

Why queue was chosen:

- it is the standard data structure for BFS
- it guarantees shortest path discovery in unweighted graphs
- it is easy to explain in a demo

Functionality supported:

- shortest connection between users
- friend suggestions through multi-level traversal

### 4.5 Hashtag Index: `Map<String, List<String>>`

Used in the project:

- `Map<String, List<String>> postsByHashtag`

Purpose:

- store each hashtag and the list of post IDs that contain it

Alternative options:

- scan all posts every time a hashtag search is requested
- store hashtags in a tree
- store full post objects under each hashtag

Why not scan all posts every time?

- Each search would require checking every post.
- This is inefficient when the number of posts grows.

Why not store full post objects in the hashtag map?

- That would duplicate post references more heavily.
- Storing post IDs is lighter and keeps a clean separation between indexing and storage.

Why not tree-based storage?

- Alphabetical ordering is not the main requirement.
- Fast average lookup is more important than sorted keys.

Why this structure was chosen:

- direct hashtag lookup
- simple relationship between hashtag and post IDs
- supports trending calculations by counting posts per hashtag

Functionality supported:

- search posts by hashtag
- display trending hashtags

### 4.6 Likes: `Set<String>`

Used in the project:

- `Set<String> likedByUserIds`

Purpose:

- store which users liked a post
- prevent duplicate likes from the same user

Alternative options:

- `List<String>`
- simple integer counter only

Why not `List<String>`?

- A list allows duplicates unless extra checking is added.
- Duplicate likes would cause incorrect counts.

Why not just an integer counter?

- The system needs to know whether a specific user has already liked the post.
- A counter alone cannot answer that.

Why set was chosen:

- no duplicate likes
- fast membership checking
- accurate like count

Functionality supported:

- like post
- prevent duplicate likes
- count likes for trending and feed sorting

### 4.7 Comments: `ArrayList<Comment>`

Used in the project:

- `List<Comment> comments`

Purpose:

- store comments in insertion order

Alternative options:

- `LinkedList<Comment>`
- `Set<Comment>`

Why not `LinkedList<Comment>`?

- Most operations are append and iteration.
- `ArrayList` is simpler and performs well for these tasks.

Why not `Set<Comment>`?

- Comments are not a uniqueness-based structure.
- Two comments may have similar text and still both be valid.

Why `ArrayList` was chosen:

- easy append operation
- preserves order
- easy display in console

Functionality supported:

- add comment
- display comments under each post

### 4.8 Sorting

Used in the project:

- comparator-based sorting of lists

Purpose:

- order feeds by newest
- order feeds by most liked
- order hashtags by popularity

Alternative options:

- priority queue
- maintaining sorted structures all the time

Why not priority queue?

- The project often needs a sorted snapshot of many items for display.
- A priority queue is good for repeatedly removing one best element, but less convenient for full formatted output.

Why not keep everything permanently sorted?

- That adds extra maintenance cost on every insertion.
- For a console backend, sorting when needed is simpler.

Why sorting on demand was chosen:

- simple implementation
- easy to explain
- flexible for multiple ranking types

Functionality supported:

- newest feed
- most-liked feed
- trending hashtags

## 5. Why These Choices Make Sense Together

The selected data structures work well together because each one solves a specific type of backend problem:

- `HashMap` gives fast lookup
- lists make grouped storage and display easy
- sets prevent duplicates
- adjacency list models the follow network naturally
- queue enables BFS for graph algorithms
- sorting helps rank posts and hashtags for presentation

This combination makes the system efficient, simple to explain, and suitable for a course project.

## 6. Main Functionalities of the System

The project supports the following main features:

- user registration
- login and current-user session handling
- profile viewing
- user search
- follow and unfollow
- post creation
- post deletion
- like system
- comment system
- hashtag search
- trending hashtag analysis
- feed by newest posts
- feed by most-liked posts
- friend suggestions
- shortest connection search using BFS
- displaying all users
- displaying all posts
- file save and load
- sample demo data generation

## 7. Menu Options and What Each One Does

The main menu is:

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

### 1. Load Sample Demo Data

This option creates ready-made users, follow relationships, posts, likes, comments, and hashtags for demo purposes. It helps the presenter show all features quickly without manually entering everything.

### 2. Register New User

This option creates a new user profile by entering username, name, and bio. The user is stored in the user storage maps and added to the social graph.

### 3. Login / Select User

This option chooses the active user session. The selected user becomes the current user for actions such as posting, following, liking, and commenting.

### 4. View Current User Profile

This option displays the logged-in user's ID, username, name, bio, follower count, following count, and recent posts.

### 5. Search User

This option searches for a user by username or ID and displays that user's profile information.

### 6. Follow User

This option creates a directed edge in the social graph from the current user to another user. It updates the follow network.

### 7. Unfollow User

This option removes a directed edge in the social graph, meaning the current user stops following another user.

### 8. Create Post

This option creates a post for the current user. The post is stored by ID, grouped under the user, and indexed for hashtags.

### 9. Delete Post

This option deletes one of the current user's posts. The post is removed from post storage and also removed from the hashtag index.

### 10. Like Post

This option adds the current user's ID to the set of users who liked a post. It increases the like count and prevents duplicate likes.

### 11. Comment on Post

This option adds a comment to a selected post. The comment is stored inside the post's comments list.

### 12. Search Posts by Hashtag

This option finds all posts that contain a specific hashtag. The search uses the hashtag index instead of scanning all posts one by one.

### 13. View Trending Hashtags

This option ranks hashtags based on how many posts contain them. It helps show which topics are currently most common in the system.

### 14. View Feed - Newest

This option generates the logged-in user's feed using the user's own posts and the posts of followed users, sorted by newest first.

### 15. View Feed - Most Liked

This option generates the logged-in user's feed using the same visible posts, but sorts them by like count instead of time.

### 16. Friend Suggestions

This option suggests users to follow by exploring the social graph, especially friends-of-friends and nearby users in the follow network.

### 17. Shortest Connection Between Users

This option uses BFS to find the shortest follow path between two users. It shows the connection path and the distance in number of edges.

### 18. Display All Users

This option prints all users in the system, along with summary information such as posts, followers, and following counts.

### 19. Display All Posts

This option prints all posts currently stored in the system, including likes, timestamps, and comments.

### 20. Save Data

This option writes users, posts, hashtags, and follows to text files so the current state can be loaded again later.

### 0. Exit

This option closes the program. If there are unsaved changes, the app can ask whether to save first.

## 8. Educational Value of the Project

This project is valuable because it connects theory with practice. Instead of studying data structures in isolation, the project shows how each structure solves a real backend problem:

- hashing for lookup
- graphs for relationships
- queues for BFS
- lists for ordered collections
- sets for uniqueness
- sorting for ranking and feeds

The result is a complete mini-system that is easy to explain in a course report and in a live demo.

## 9. Conclusion

ConnectHub is a simplified social media backend inspired by Facebook and X. It demonstrates how advanced data structures can be applied in a meaningful application. The project uses hash-based storage for fast lookup, an adjacency-list graph for follow relationships, queues for BFS, a hashtag index for search, sets for like tracking, and sorting for feed and trending behavior.

These choices were made because they offer the best balance between efficiency, clarity, and ease of explanation for an academic console project. The final system is not only functional, but also a strong example of how data structures directly affect software design and performance.
