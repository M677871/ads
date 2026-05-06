
package features.posts_and_hashtags;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HashtagFileHandler {
    public Map<String, List<String>> loadFromFile(Path filePath) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("filePath cannot be null");
        }
        Map<String, List<String>> hashtags = new LinkedHashMap<>();
        if (!Files.exists(filePath)) {
            return hashtags;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\t", -1);
                if (parts.length != 2) {
                    throw new IOException("Invalid hashtags.txt line " + lineNumber
                            + ": expected hashtag<TAB>postId,postId");
                }
                String hashtag = HashtagIndex.normalizeHashtag(parts[0]);
                if (hashtag == null) {
                    throw new IOException("Invalid hashtags.txt line " + lineNumber + ": hashtag cannot be empty");
                }
                hashtags.put(hashtag, parsePostIds(parts[1]));
            }
        }
        return hashtags;
    }

    public int saveToFile(Path filePath, Map<String, List<String>> hashtags) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("filePath cannot be null");
        }

        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        int savedHashtags = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            if (hashtags == null) {
                return 0;
            }

            for (Map.Entry<String, List<String>> entry : hashtags.entrySet()) {
                writer.write(entry.getKey());
                writer.write("\t");
                writer.write(String.join(",", entry.getValue()));
                writer.newLine();
                savedHashtags++;
            }
        }
        return savedHashtags;
    }

    private List<String> parsePostIds(String value) {
        List<String> postIds = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) {
            return postIds;
        }
        for (String postId : value.split(",")) {
            String trimmedPostId = postId.trim();
            if (!trimmedPostId.isEmpty() && !postIds.contains(trimmedPostId)) {
                postIds.add(trimmedPostId);
            }
        }
        return postIds;
    }
}
