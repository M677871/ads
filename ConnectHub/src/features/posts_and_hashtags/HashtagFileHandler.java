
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

/*
----------------
Class Description:
Represents the file access helper for the hashtag index.

Main Responsibility:
Its main responsibility is to load and save hashtag-to-post mappings from the hashtags text file.

Important Data Members:
This class does not keep long-term state beyond the work it performs on the provided file path.

Project Role:
It fits into the overall project as the persistence helper used by the post storage layer.
----------------
*/
public class HashtagFileHandler {
    /*
    ----------------
    Description:
    Loads data needed by this hashtag file handler from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Saves the current data managed by this hashtag file handler to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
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

    /*
    ----------------
    Description:
    Parses input data and converts it into the post ids representation needed by this class.

    Pre-condition:
    The provided text or record parts should follow the expected format.

    Post-condition:
    Returns the parsed post ids value or throws an error if the input format is invalid.
    ----------------
    */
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
