
package features.social_graph;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;

public class GraphStorage {
    private final SocialGraph graph;
    private final GraphFileHandler fileHandler;
    private Path followsFilePath;

    public GraphStorage() {
        this(new SocialGraph(), defaultFollowsFilePath());
    }

    public GraphStorage(Path followsFilePath) {
        this(new SocialGraph(), followsFilePath);
    }

    public GraphStorage(SocialGraph graph, Path followsFilePath) {
        this.graph = graph;
        this.fileHandler = new GraphFileHandler();
        this.followsFilePath = followsFilePath;
    }

    public SocialGraph getGraph() {
        return graph;
    }

    public Path getFollowsFilePath() {
        return followsFilePath;
    }

    public void setFollowsFilePath(Path followsFilePath) {
        this.followsFilePath = followsFilePath;
    }

    public int load() throws IOException {
        graph.clear();
        return fileHandler.loadFromFile(followsFilePath, graph);
    }

    public int save() throws IOException {
        return fileHandler.saveToFile(followsFilePath, graph);
    }

    public Map<String, Set<String>> snapshot() {
        return graph.getAdjacencySnapshot();
    }

    public static Path defaultFollowsFilePath() {
        Path projectLocalPath = Paths.get("data", "follows.txt");
        if (java.nio.file.Files.exists(projectLocalPath)) {
            return projectLocalPath;
        }

        return Paths.get("ConnectHub", "data", "follows.txt");
    }
}
