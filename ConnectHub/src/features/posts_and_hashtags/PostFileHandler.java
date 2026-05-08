
package features.posts_and_hashtags;

import core.models.Comment;
import core.models.Post;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/*
----------------
Class Description:
Represents the file access helper for posts, likes, and comments.

Main Responsibility:
Its main responsibility is to translate between the posts text file format and Post and Comment objects.

Important Data Members:
Important data members include the record type markers used to distinguish post lines from comment lines.

Project Role:
It fits into the overall project as the persistence helper used by PostStorage.
----------------
*/
public class PostFileHandler {
    private static final String POST_RECORD = "POST";
    private static final String COMMENT_RECORD = "COMMENT";

    /*
    ----------------
    Description:
    Loads data needed by this post file handler from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
    public List<Post> loadFromFile(Path filePath) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("filePath cannot be null");
        }
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        List<Post> posts = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\t", -1);
                if (POST_RECORD.equals(parts[0])) {
                    posts.add(parsePost(parts, lineNumber));
                } else if (COMMENT_RECORD.equals(parts[0])) {
                    parseComment(parts, lineNumber, posts);
                } else {
                    throw new IOException("Invalid posts.txt line " + lineNumber
                            + ": expected POST or COMMENT record");
                }
            }
        }
        return posts;
    }

    /*
    ----------------
    Description:
    Saves the current data managed by this post file handler to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
    public int saveToFile(Path filePath, List<Post> posts) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("filePath cannot be null");
        }

        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        int savedPosts = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            if (posts == null) {
                return 0;
            }

            for (Post post : posts) {
                writer.write(String.join("\t",
                        POST_RECORD,
                        post.getId(),
                        post.getUserId(),
                        post.getCreatedAt().toString(),
                        encode(post.getContent()),
                        encode(String.join(",", post.getLikedByUserIds()))));
                writer.newLine();
                savedPosts++;

                for (Comment comment : post.getComments()) {
                    writer.write(String.join("\t",
                            COMMENT_RECORD,
                            comment.getPostId(),
                            comment.getId(),
                            comment.getUserId(),
                            comment.getCreatedAt().toString(),
                            encode(comment.getContent())));
                    writer.newLine();
                }
            }
        }
        return savedPosts;
    }

    /*
    ----------------
    Description:
    Parses input data and converts it into the post representation needed by this class.

    Pre-condition:
    The provided text or record parts should follow the expected format.

    Post-condition:
    Returns the parsed post value or throws an error if the input format is invalid.
    ----------------
    */
    private Post parsePost(String[] parts, int lineNumber) throws IOException {
        if (parts.length != 6) {
            throw new IOException("Invalid posts.txt line " + lineNumber
                    + ": expected POST,postId,userId,createdAt,content,likedBy");
        }
        Set<String> likedBy = new LinkedHashSet<>();
        String decodedLikes = decode(parts[5]);
        if (!decodedLikes.trim().isEmpty()) {
            for (String userId : decodedLikes.split(",")) {
                if (!userId.trim().isEmpty()) {
                    likedBy.add(userId.trim());
                }
            }
        }
        return new Post(parts[1], parts[2], decode(parts[4]), parseDate(parts[3], lineNumber), likedBy, null);
    }

    /*
    ----------------
    Description:
    Parses input data and converts it into the comment representation needed by this class.

    Pre-condition:
    The provided text or record parts should follow the expected format.

    Post-condition:
    Returns the parsed comment value or throws an error if the input format is invalid.
    ----------------
    */
    private void parseComment(String[] parts, int lineNumber, List<Post> posts) throws IOException {
        if (parts.length != 6) {
            throw new IOException("Invalid posts.txt line " + lineNumber
                    + ": expected COMMENT,postId,commentId,userId,createdAt,content");
        }

        Post post = findPost(posts, parts[1]);
        if (post == null) {
            throw new IOException("Invalid posts.txt line " + lineNumber
                    + ": comment references unknown post ID " + parts[1]);
        }
        post.addComment(new Comment(parts[2], parts[1], parts[3], decode(parts[5]), parseDate(parts[4], lineNumber)));
    }

    /*
    ----------------
    Description:
    Performs the find post operation for this post file handler.

    Pre-condition:
    The provided search values should be meaningful for the requested lookup.

    Post-condition:
    The matching result is returned when found; otherwise an empty result, null, or a failure result is returned.
    ----------------
    */
    private Post findPost(List<Post> posts, String postId) {
        for (Post post : posts) {
            if (post.getId().equals(postId)) {
                return post;
            }
        }
        return null;
    }

    /*
    ----------------
    Description:
    Parses input data and converts it into the date representation needed by this class.

    Pre-condition:
    The provided text or record parts should follow the expected format.

    Post-condition:
    Returns the parsed date value or throws an error if the input format is invalid.
    ----------------
    */
    private LocalDateTime parseDate(String value, int lineNumber) throws IOException {
        try {
            return LocalDateTime.parse(value);
        } catch (RuntimeException ex) {
            throw new IOException("Invalid date at posts.txt line " + lineNumber + ": " + value, ex);
        }
    }

    /*
    ----------------
    Description:
    Performs the encode operation for this post file handler.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    /*
    ----------------
    Description:
    Performs the decode operation for this post file handler.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static String decode(String value) throws IOException {
        try {
            return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw new IOException("Invalid Base64 value in posts.txt", ex);
        }
    }
}
