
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

public class PostFileHandler {
    private static final String POST_RECORD = "POST";
    private static final String COMMENT_RECORD = "COMMENT";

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

    private Post findPost(List<Post> posts, String postId) {
        for (Post post : posts) {
            if (post.getId().equals(postId)) {
                return post;
            }
        }
        return null;
    }

    private LocalDateTime parseDate(String value, int lineNumber) throws IOException {
        try {
            return LocalDateTime.parse(value);
        } catch (RuntimeException ex) {
            throw new IOException("Invalid date at posts.txt line " + lineNumber + ": " + value, ex);
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) throws IOException {
        try {
            return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw new IOException("Invalid Base64 value in posts.txt", ex);
        }
    }
}
