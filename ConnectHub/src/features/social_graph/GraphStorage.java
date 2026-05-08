
package features.social_graph;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;

/*
----------------
Class Description:
Represents the persistence-aware wrapper around the social graph.

Main Responsibility:
Its main responsibility is to hold the graph object and coordinate loading and saving follow data.

Important Data Members:
Important data members include the SocialGraph instance, the GraphFileHandler, and the follows file path.

Project Role:
It fits into the overall project as the storage layer behind the social graph feature.
----------------
*/
public class GraphStorage {
    private final SocialGraph graph;
    private final GraphFileHandler fileHandler;
    private Path followsFilePath;

    /*
    ----------------
    Description:
    Creates a new GraphStorage object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new GraphStorage instance is created with its internal fields initialized.
    ----------------
    */
    public GraphStorage() {
        this(new SocialGraph(), defaultFollowsFilePath());
    }

    /*
    ----------------
    Description:
    Creates a new GraphStorage object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new GraphStorage instance is created with its internal fields initialized.
    ----------------
    */
    public GraphStorage(Path followsFilePath) {
        this(new SocialGraph(), followsFilePath);
    }

    /*
    ----------------
    Description:
    Creates a new GraphStorage object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new GraphStorage instance is created with its internal fields initialized.
    ----------------
    */
    public GraphStorage(SocialGraph graph, Path followsFilePath) {
        this.graph = graph;
        this.fileHandler = new GraphFileHandler();
        this.followsFilePath = followsFilePath;
    }

    /*
    ----------------
    Description:
    Returns the graph used by this graph storage.

    Pre-condition:
    None.

    Post-condition:
    The requested graph is returned and the object state is not changed.
    ----------------
    */
    public SocialGraph getGraph() {
        return graph;
    }

    /*
    ----------------
    Description:
    Returns the follows file path used by this graph storage.

    Pre-condition:
    None.

    Post-condition:
    The requested follows file path is returned and the object state is not changed.
    ----------------
    */
    public Path getFollowsFilePath() {
        return followsFilePath;
    }

    /*
    ----------------
    Description:
    Updates the follows file path stored in this graph storage.

    Pre-condition:
    The provided value should be valid for the field being updated.

    Post-condition:
    The stored follows file path is updated to match the provided value.
    ----------------
    */
    public void setFollowsFilePath(Path followsFilePath) {
        this.followsFilePath = followsFilePath;
    }

    /*
    ----------------
    Description:
    Loads data needed by this graph storage from its configured source.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Data is read into memory and the number of loaded records or relationships is returned when applicable.
    ----------------
    */
    public int load() throws IOException {
        graph.clear();
        return fileHandler.loadFromFile(followsFilePath, graph);
    }

    /*
    ----------------
    Description:
    Saves the current data managed by this graph storage to its configured destination.

    Pre-condition:
    Any required file path or storage helper should be available.

    Post-condition:
    Current in-memory data is written out and the number of saved records or relationships is returned when applicable.
    ----------------
    */
    public int save() throws IOException {
        return fileHandler.saveToFile(followsFilePath, graph);
    }

    /*
    ----------------
    Description:
    Performs the snapshot operation for this graph storage.

    Pre-condition:
    None.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public Map<String, Set<String>> snapshot() {
        return graph.getAdjacencySnapshot();
    }

    /*
    ----------------
    Description:
    Performs the default follows file path operation for this graph storage.

    Pre-condition:
    None.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public static Path defaultFollowsFilePath() {
        Path projectLocalPath = Paths.get("data", "follows.txt");
        if (java.nio.file.Files.exists(projectLocalPath)) {
            return projectLocalPath;
        }

        return Paths.get("ConnectHub", "data", "follows.txt");
    }
}
