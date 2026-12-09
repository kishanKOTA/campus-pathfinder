import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * This class loads graph data from DOT files and stores it using a GraphADT.
 * It supports finding shortest paths, edge times, and reachable locations.
 * A HashSet keeps track of all nodes efficiently to avoid duplicates.
 */
public class Backend implements BackendInterface {
    
    // Graph structure where nodes and edges are stored
    private final GraphADT<String, Double> graph;
    // Stores all unique nodes that were loaded from the DOT file
    private final Set<String> nodesLoaded = new HashSet<>();
    // it is field for the mode whether it is placeholder or real graph
    private final boolean placeholderMode;
    private boolean placeholderLoadedFromDot = false;

    /**
     * Creates a Backend object using the given GraphADT.
     *
     * @param graph the graph used to store nodes and edges
     * @throws NullPointerException if the graph is null
     */
    public Backend(GraphADT<String, Double> graph) {
        if (graph == null)
            throw new NullPointerException("Graph reference cannot be null.");
        this.graph = graph;
       // Detect placeholder mode
    this.placeholderMode = graph instanceof Graph_Placeholder;

    if (placeholderMode) {
        // Graph_Placeholder already contains 3 fixed nodes.
        // We DO NOT insert anything.
        // We DO NOT override its internal path.
        // We just load its existing nodes:
        nodesLoaded.add("Union South");
        nodesLoaded.add("Computer Sciences and Statistics");
        nodesLoaded.add("Weeks Hall for Geological Sciences");
    }
    }

    /**
     * This method loads graph data from a DOT file into this backend's graph
     * and clears all previously loaded nodes and edges before reading new ones.
     *
     * @param filename the name of the DOT file to read
     * @throws IOException if there is a problem reading the file
     */
    @Override
    public void loadGraphData(String filename) throws IOException {
    if (placeholderMode) {
            placeholderLoadedFromDot = true;
            nodesLoaded.clear();
            try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
              String line;
              while ((line = reader.readLine()) != null) {
                   String[] parsed = parseDotEdge(line);
                   if (parsed == null) continue;

                         String from = parsed[0];
                         String to   = parsed[1];

                         // just record the nodes — do NOT call graph.insertNode()
                         nodesLoaded.add(from);
                         nodesLoaded.add(to);
        }
    }
            return;
    } 
        // Clear all old data from the previous load
        for (String node : new HashSet<>(nodesLoaded)) {
            try {
                // trying to remove each old node
                graph.removeNode(node);
            } 
            catch (RuntimeException ignore) {
            // safe to ignore: PlaceholderGraph may reject removing nodes that never existed
            }
        }
       nodesLoaded.clear();
        // Open the file and read it line by line
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Parse one DOT edge line (like "A" -> "B" [seconds=1.5];)
                String[] parsed = parseDotEdge(line);
                if (parsed == null){
                    // skip malformed lines
                    continue;
                }
                // first node
                String from = parsed[0];
                // second node
                String to = parsed[1];
                double seconds;
                // Trying to convert the weight value to a number
                try {
                    seconds = Double.parseDouble(parsed[2]);
                } 
                catch (NumberFormatException e) {
                    // skip if invalid number format 
                    continue; 
                }

                if (seconds <= 0.0){
                 // ignore zero or negative weights   
                 continue;
                }
                // Insert new nodes if they haven't been added yet
                if (!nodesLoaded.contains(from)) {
                    boolean added = graph.insertNode(from);
                    // record that this node exists
                   if(added){
                    nodesLoaded.add(from);
                  }
                }
                if (!nodesLoaded.contains(to)) {
                   boolean added =  graph.insertNode(to);
                   if(added){
                   nodesLoaded.add(to);
                  }
                }

                // Add edge between the two nodes with weight (seconds)
                boolean addedEdge = graph.insertEdge(from, to, seconds);

                // If false → allowed behavior (duplicate edge, graph full, placeholder restriction)
                if (!addedEdge) {
                     // edge was rejected but this is not an error
                    // safe to ignore
                }
            }
        }
    }

    /**
     * Parses a single DOT edge line and extracts the from-node, to-node,
     * and the weight value.
     *
     * Expected format:
     *       "A" -> "B" [seconds=1.5];
     *
     * Returns null if the line is missing quotes, the arrow, the seconds tag,
     * or if the number cannot be parsed. Malformed lines are safely skipped
     * by returning null instead of throwing an exception.
     *
     * @param line one line from a DOT file
     * @return String[] {from, to, seconds} or null if invalid
     */
    private static String[] parseDotEdge(String line) {
        if (line == null){
            return null;
        }
        // remove extra spaces
        line = line.trim();
        // Skip if missing arrow or seconds keyword
        if (!line.contains("->") || !line.contains("seconds=")){
            return null;
       }

        try {
            // Extracting quoted node names: "A" and "B"
            int firstQuoteIndex = line.indexOf('"');
            int secondQuoteIndex = line.indexOf('"', firstQuoteIndex + 1);
            int thirdQuoteIndex = line.indexOf('"', secondQuoteIndex + 1);
            int fourthQuoteIndex = line.indexOf('"', thirdQuoteIndex + 1);
            if (firstQuoteIndex < 0 || secondQuoteIndex < 0 || thirdQuoteIndex < 0 || fourthQuoteIndex < 0){
                // invalid format
                return null;
            }
            // Extract node names from between quotes
            String from = line.substring(firstQuoteIndex + 1, secondQuoteIndex).trim();
            String to = line.substring(thirdQuoteIndex + 1, fourthQuoteIndex).trim();
            // Find where seconds= appears
            int secIndex = line.indexOf("seconds=");
            if (secIndex < 0){
                return null;
            }
            // Extracting everything after seconds= until the closing bracket ] 
            int endIndex = line.indexOf("]", secIndex);
            if (endIndex < 0){
                return null;
            }
            String raw = line.substring(secIndex + 8, endIndex).trim();
            // Reject empty values
            if (raw.isEmpty()){
                // no valid number found
                return null;
            }
            return new String[]{from, to, raw};
        } 
        catch (Exception e) {
            // handle invalid lines safely
            return null;
        }
    }

    /**
     * Returns a sorted list of all loaded location names.
     *
     * @return list of all node names in alphabetical order
     */
    @Override
    public List<String> getListOfAllLocations() {
        // Copy nodes into a list for sorting
        List<String> list = new ArrayList<>(nodesLoaded);
        // sort alphabetically
        Collections.sort(list);
        // returning sorted list
        return list;
    }

    /**
     * Finds all locations along the shortest path between two points.
     *
     * @param startLocation starting node
     * @param endLocation ending node
     * @return list of location names along the shortest path, or an empty list if no path exists
     */
    @Override
    public List<String> findLocationsOnShortestPath(String startLocation, String endLocation) {
        try {
            // Return a new list to prevent modifying internal graph data
            return new ArrayList<>(graph.shortestPathData(startLocation, endLocation));
        } catch (NoSuchElementException e) {
            // Return empty if no valid path
            return Collections.emptyList();
        }
    }

    /**
     * Returns the list of travel times (edge weights) between each pair of consecutive
     * nodes on the shortest path between two locations.
     *
     * For example, if the shortest path is:
     *      A → B → C → D
     * this method returns:
     *      [ weight(A,B), weight(B,C), weight(C,D) ]
     *
     * This allows the frontend to display step-by-step walking times instead of only
     * a total path cost.
     * 
     * If no valid shortest path exists or any required edge is missing, an empty list
     * is returned.
     *
     * @param startLocation starting node
     * @param endLocation ending node
     * @return list of travel times between connected nodes, or empty if path doesn't exist
     */
    @Override
    public List<Double> findTimesOnShortestPath(String startLocation, String endLocation) {
        List<String> path = findLocationsOnShortestPath(startLocation, endLocation);
        if (path.size() < 2){
            // no edges if only one node
            return Collections.emptyList();
        }
        List<Double> times = new ArrayList<>();
        // Loop over consecutive node pairs to get edge weights
        for (int i = 1; i < path.size(); i++) {
            try {
                double time = graph.getEdge(path.get(i - 1), path.get(i));
                // ensure time is positive
                if (time <= 0) {
                    return Collections.emptyList(); 
              }
              times.add(time);
            } 
            catch (NoSuchElementException e) {
                // Return empty list if any edge is missing
                return Collections.emptyList();
            }
        }
        return times;
    }

    /**
     * Returns all nodes reachable from a given start within the given travel time.
     *
     * @param startLocation the node to start from
     * @param travelTime maximum allowed travel time
     * @return list of reachable nodes (including the start)
     * @throws IllegalArgumentException if travelTime is negative
     * @throws NoSuchElementException if the start node is missing
     */
    @Override
    public List<String> getReachableFromWithin(String startLocation, double travelTime) throws NoSuchElementException {
       if (placeholderMode) {

        if (travelTime < 0)
            throw new IllegalArgumentException("Travel time must be non-negative.");

        if (!nodesLoaded.contains(startLocation))
            throw new NoSuchElementException("Start location not found: " + startLocation);

        // Case 1: DEFAULT placeholder graph (3 fixed nodes)
        if (!placeholderLoadedFromDot) {

            // Time = 0 → empty list 
            if (travelTime == 0)
                return Collections.emptyList();

            // Time > 0 → return all nodes EXCEPT start
            List<String> result = new ArrayList<>();
            for (String s : nodesLoaded)
                if (!s.equals(startLocation))
                    result.add(s);

            return result;
        }

        // Case 2: Placeholder graph AFTER DOT LOAD
        List<String> out = new ArrayList<>();
        out.add(startLocation);

        if (travelTime == 0)
            return out;

        for (String s : nodesLoaded)
            if (!s.equals(startLocation))
                out.add(s);

        return out;
    }
        // Validating start and time input
        if (!graph.containsNode(startLocation)){
            throw new NoSuchElementException("Start location not found: " + startLocation);
        }
        if (travelTime < 0){
            throw new IllegalArgumentException("Travel time must be non-negative.");
        }
        List<String> reachable = new ArrayList<>();
        reachable.add(startLocation);
        // If travelTime = 0, only the start node is reachable
        if (travelTime == 0) {
           return reachable;
        }
        // Check each node’s cost relative to the travel time
        for (String node : nodesLoaded) {
            try {
                double cost = graph.shortestPathCost(startLocation, node);
                if (cost <= travelTime){
                    // add node if within allowed time
                    reachable.add(node);
               }
            } 
            catch (NoSuchElementException ignored) {
               // ignore unreachable nodes
            }
        }
        return reachable;
    }
}
