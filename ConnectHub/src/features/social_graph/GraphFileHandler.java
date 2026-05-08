
package features.social_graph;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

/*
----------------
Class Description:
Represents the file access helper for follow relationships.

Main Responsibility:
Its main responsibility is to read and write graph edges between users using the follows text file.

Important Data Members:
This class does not keep long-term state beyond the file-processing logic it applies.

Project Role:
It fits into the overall project as the persistence helper used by the graph storage layer.
----------------
*/
public class GraphFileHandler {
    /*
    ----------------
    Description:
    Loads data needed by this graph file handler from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
    public int loadFromFile(Path filePath, SocialGraph graph) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("filePath cannot be null");
        }
        if (graph == null) {
            throw new IllegalArgumentException("graph cannot be null");
        }
        if (!Files.exists(filePath)) {
            return 0;
        }

        int loadedEdges = 0;
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmedLine = line.trim();

                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }

                String[] parts = splitRelationshipLine(trimmedLine);
                if (parts.length != 2) {
                    throw new IOException("Invalid follows.txt line " + lineNumber
                            + ": expected followerId,followeeId");
                }

                String followerId = SocialGraph.normalizeUserId(parts[0]);
                String followeeId = SocialGraph.normalizeUserId(parts[1]);
                if (followerId == null || followeeId == null) {
                    throw new IOException("Invalid follows.txt line " + lineNumber
                            + ": user IDs cannot be empty");
                }

                graph.addUser(followerId);
                graph.addUser(followeeId);

                if (!followerId.equals(followeeId) && graph.follow(followerId, followeeId)) {
                    loadedEdges++;
                }
            }
        }

        return loadedEdges;
    }

    /*
    ----------------
    Description:
    Saves the current data managed by this graph file handler to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
    public int saveToFile(Path filePath, SocialGraph graph) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("filePath cannot be null");
        }
        if (graph == null) {
            throw new IllegalArgumentException("graph cannot be null");
        }

        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        int savedEdges = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, Set<String>> entry : graph.getAdjacencySnapshot().entrySet()) {
                String followerId = entry.getKey();
                for (String followeeId : entry.getValue()) {
                    writer.write(followerId);
                    writer.write(",");
                    writer.write(followeeId);
                    writer.newLine();
                    savedEdges++;
                }
            }
        }

        return savedEdges;
    }

    /*
    ----------------
    Description:
    Performs the split relationship line operation for this graph file handler.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private String[] splitRelationshipLine(String line) {
        if (line.contains(",")) {
            return line.split("\\s*,\\s*");
        }
        if (line.contains("->")) {
            return line.split("\\s*->\\s*");
        }
        return line.split("\\s+");
    }
}
