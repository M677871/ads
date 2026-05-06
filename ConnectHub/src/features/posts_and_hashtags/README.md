Posts and Hashtags Feature
==========================

This package implements the posts and hashtags part of ConnectHub. It lets users
create posts, delete posts, like posts, add comments, extract hashtags from post
content, search by hashtag, show trending hashtags, and save/load everything from
text files.

Main Classes
------------

Post
----

Location: `core.models.Post`

The `Post` model stores one post's data:

- `id`: unique post ID.
- `userId`: ID of the user who created the post.
- `content`: post text.
- `createdAt`: creation time.
- `likedByUserIds`: users who liked the post.
- `comments`: comments added to the post.

Data structures used:

- `LinkedHashSet<String>` for likes.
  This prevents the same user from liking the same post twice. It also keeps the
  insertion order of likes.
- `ArrayList<Comment>` for comments.
  Comments are kept in the order they were added, so a list is a simple and good
  choice.

Comment
-------

Location: `core.models.Comment`

The `Comment` model stores one comment's data:

- `id`: unique comment ID.
- `postId`: ID of the post this comment belongs to.
- `userId`: ID of the commenter.
- `content`: comment text.
- `createdAt`: comment creation time.

Data structures used:

- No complex structure is needed here because one `Comment` is just one record.

PostStorage
-----------

Location: `features.posts_and_hashtags.PostStorage`

This class stores all posts in memory and connects them to the hashtag index.

Data structures used:

- `HashMap<String, Post> postsById`
  Used to find a post quickly by its ID. This is important for liking, deleting,
  commenting, and loading comments.

- `HashMap<String, List<Post>> postsByUserId`
  Used to find all posts created by a specific user. The key is the user ID, and
  the value is a list of that user's posts.

- `HashtagIndex hashtagIndex`
  Used to keep the hashtag-to-post relationship separate and organized.

Why these structures:

- A `HashMap` gives fast lookup by ID or user ID.
- A `List` is useful for storing multiple posts for the same user.
- Keeping the hashtag logic in its own class makes the code easier to maintain.

PostManager
-----------

Location: `features.posts_and_hashtags.PostManager`

This class contains the main post operations:

- Create post.
- Delete post.
- Like post.
- Add comment.
- Search posts by hashtag.
- Show most liked posts.

Data structures used:

- It mainly uses `PostStorage`.
- It depends on the `HashMap` structures inside `PostStorage` to find and update
  posts efficiently.

Why this class exists:

- `PostManager` controls the rules of the feature.
- For example, it checks that empty content is not accepted and that a missing
  post cannot be liked or commented on.

CommentManager
--------------

Location: `features.posts_and_hashtags.CommentManager`

This class handles comment-related actions.

Data structures used:

- It uses the `List<Comment>` inside each `Post`.

Why a list:

- A post can have many comments.
- Comments should be shown in the order they were added.
- Adding a comment to the end of a list is simple and efficient.

HashtagIndex
------------

Location: `features.posts_and_hashtags.HashtagIndex`

This class extracts hashtags and maps them to posts.

Data structures used:

- `HashMap<String, List<String>> postsByHashtag`
  The key is a hashtag like `#java`.
  The value is a list of post IDs that contain that hashtag.

- `LinkedHashSet<String>` during hashtag extraction.
  This avoids duplicate hashtags inside the same post. For example, if a post
  says `#java #java`, the hashtag is stored once for that post.

- `Pattern` and `Matcher`
  These are used to find hashtags inside normal text.

Why these structures:

- A `HashMap` makes searching by hashtag fast.
- A `List` is used because one hashtag can belong to many posts.
- A `LinkedHashSet` prevents duplicates while keeping the order hashtags were
  found in the post.

TrendingAnalyzer
----------------

Location: `features.posts_and_hashtags.TrendingAnalyzer`

This class sorts data for trending views.

It can show:

- Trending hashtags.
- Most liked posts.

Data structures used:

- `ArrayList<HashtagTrend>` for hashtag trends.
- `ArrayList<Post>` for most liked posts.
- Sorting with `Comparator`.

Why sorting is used:

- Trending hashtags must be ordered by how many posts use each hashtag.
- Most liked posts must be ordered by number of likes.
- If two items have the same count, the code uses a second comparison to keep the
  output stable and predictable.

PostFileHandler
---------------

Location: `features.posts_and_hashtags.PostFileHandler`

This class saves and loads posts and comments from `posts.txt`.

Data structures used:

- `List<Post>` when loading and saving posts.
- `Set<String>` when loading likes for a post.

Why:

- A file is read line by line.
- Loaded posts are collected into a list.
- Likes are stored in a set because one user should not appear twice in the likes
  of the same post.

File format:

- `POST` lines store post data.
- `COMMENT` lines store comment data.
- Post and comment content are encoded using Base64 so commas, tabs, and special
  characters in the text do not break the file format.

HashtagFileHandler
------------------

Location: `features.posts_and_hashtags.HashtagFileHandler`

This class saves and loads the hashtag index from `hashtags.txt`.

Data structures used:

- `Map<String, List<String>>`
  The key is the hashtag.
  The value is the list of post IDs that contain it.

Why:

- This matches the structure used by `HashtagIndex`.
- It makes saving and loading the hashtag map simple.

PostMenu
--------

Location: `features.posts_and_hashtags.PostMenu`

This class gives a console menu for using the feature.

It allows the user to:

- Load posts.
- Save posts.
- Create posts.
- Delete posts.
- Like posts.
- Add comments.
- Search by hashtag.
- Show trending hashtags.
- Show most liked posts.
- Show all posts.

Data structures used:

- It does not store the main data itself.
- It uses `PostStorage`, `PostManager`, `CommentManager`, and `TrendingAnalyzer`.

Why:

- The menu is only responsible for user interaction.
- The actual logic stays in the manager, storage, index, and analyzer classes.

Persistence Files
-----------------

The default files are:

- `data/posts.txt`
- `data/hashtags.txt`

If the program is run from a different directory, it also supports:

- `ConnectHub/data/posts.txt`
- `ConnectHub/data/hashtags.txt`

Self-Test
---------

`PostMenu` includes a self-test. It checks that the main feature works:

- Create posts.
- Like posts.
- Reject duplicate likes.
- Add comments.
- Extract and search hashtags.
- Show trending hashtags.
- Show most liked posts.
- Delete posts.
- Save and load posts, comments, likes, and hashtags.

Command:

```powershell
java -cp out features.posts_and_hashtags.PostMenu --self-test
```

If it prints this, the feature passed the test:

```text
Posts and hashtags self-test passed.
```
