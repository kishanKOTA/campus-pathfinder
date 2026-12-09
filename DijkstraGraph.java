import java.util.PriorityQueue;
import java.util.List;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * This class extends the BaseGraph data structure with additional methods for
 * computing the total cost and list of node data along the shortest path
 * connecting a provided starting to ending nodes. This class makes use of
 * Dijkstra's shortest path algorithm.
 */
public class DijkstraGraph<NodeType, EdgeType extends Number>
        extends BaseGraph<NodeType, EdgeType>
        implements GraphADT<NodeType, EdgeType> {

    /**
     * While searching for the shortest path between two nodes, a SearchNode
     * contains data about one specific path between the start node and another
     * node in the graph. The final node in this path is stored in its node
     * field. The total cost of this path is stored in its cost field. And the
     * predecessor SearchNode within this path is referenced by the predecessor
     * field (this field is null within the SearchNode containing the starting
     * node in its node field).
     *
     * SearchNodes are Comparable and are sorted by cost so that the lowest cost
     * SearchNode has the highest priority within a java.util.PriorityQueue.
     */
    protected class SearchNode implements Comparable<SearchNode> {
        public Node node;
        public double cost;
        public SearchNode pred;

        public SearchNode(Node startNode) {
            this.node = startNode;
            this.cost = 0;
            this.pred = null;
        }

        public SearchNode(SearchNode pred, Edge newEdge) {
            this.node = newEdge.succ;
            this.cost = pred.cost + newEdge.data.doubleValue();
            this.pred = pred;
        }

        public int compareTo(SearchNode other) {
            if (cost > other.cost)
                return +1;
            if (cost < other.cost)
                return -1;
            return 0;
        }
    }

    /**
     * Constructor that sets the map that the graph uses.
     */
    public DijkstraGraph() {
        super(new HashtableMap<>());
    }

    /**
     * This helper method creates a network of SearchNodes while computing the
     * shortest path between the provided start and end locations. The
     * SearchNode that is returned by this method represents the end of the
     * shortest path that is found: it's cost is the cost of that shortest path,
     * and the nodes linked together through predecessor references represent
     * all of the nodes along that shortest path (ordered from end to start).
     *
     * @param start the starting node for the path
     * @param end   the destination node for the path
     * @return SearchNode for the final end node within the shortest path
     * @throws NoSuchElementException when no path from start to end is found
     *                                or when either start or end data do not
     *                                correspond to a graph node
     */
    protected SearchNode computeShortestPath(Node start, Node end) {
    if (start == null || end == null) {
        throw new NoSuchElementException("Start or end node not found in the graph.");
    }
    // The queue stores SearchNodes ordered by cost (lowest first)
    PriorityQueue<SearchNode> pq = new PriorityQueue<>();
    // PlaceholderMap is used as a set to mark visited nodes
    HashtableMap<Node, Node> visited = new HashtableMap<>();
    // Start with the initial node (cost 0, no predecessor)
    pq.add(new SearchNode(start));
    // Repeatedly explore the node with the smallest known cost
    while (!pq.isEmpty()) {
        // node with the smallest cost so far
        SearchNode current = pq.poll(); 
        // Skip if this node was already processed
        if (visited.containsKey(current.node)){
            continue;
        }
        // Mark node as visited
        visited.put(current.node, current.node);

        // If destination reached, return the complete path information
        if (current.node.equals(end))
            return current;

        // For each unvisited neighbor, calculate new cost and enqueue
        for (Edge edge : current.node.edgesLeaving) {
            if (!visited.containsKey(edge.succ)) {
                pq.add(new SearchNode(current, edge));
            }
        }
    }
    // If all reachable nodes were processed and end was not reached
    throw new NoSuchElementException("No path found from start to end.");
    }

    /**
     * Returns the list of data values from nodes along the shortest path
     * from the node with the provided start value through the node with the
     * provided end value. This list of data values starts with the start
     * value, ends with the end value, and contains intermediary values in the
     * order they are encountered while traversing this shortest path. This
     * method uses Dijkstra's shortest path algorithm to find this solution.
     *
     * @param start the data item in the starting node for the path
     * @param end   the data item in the destination node for the path
     * @return list of data item from nodes along this shortest path
     */
    public List<NodeType> shortestPathData(NodeType start, NodeType end) {
        // the get method will throw NoSuchElementException if start or end is not found 
    Node startNode = nodes.get(start);
    Node endNode = nodes.get(end); 

    // call computeShortestPath to get the searchNode showing the end of the path
    SearchNode result = computeShortestPath(startNode, endNode);
    // list to store path data
    List<NodeType> path = new LinkedList<>();
    // traversing backwards from the end node to the start node using predecessors
    SearchNode current = result;
    while (current != null) {
      // adding the node's data to the start of the list
      path.add(0,current.node.data);
      // move to the predecessor
      current = current.pred;
    }
    // returning the constructed path(start to end)
    return path;
    }

    /**
     * Returns the cost of the path (sum over edge weights) of the shortest
     * path from the node containing the start data to the node containing the
     * end data. This method uses Dijkstra's shortest path algorithm to find
     * this solution.
     *
     * @param start the data item in the starting node for the path
     * @param end   the data item in the destination node for the path
     * @throws NoSuchElementException if either the start of the end node
                                      cannot be found, or there is no path
                                      from the start to the end node
     * @return the cost of the shortest path between these nodes
     */
    public double shortestPathCost(NodeType start, NodeType end) {
        // look up the start and end nodes
    Node startNode = nodes.get(start);
    Node endNode = nodes.get(end);
    // call computeShortestPath to get SearchNode representing the end of path
    SearchNode result = computeShortestPath(startNode, endNode);

    // return the cost stored in final searchNode
    // provided computeShortestPath will return valid searchNode
    // or will throw an exception if no path is found as per the specification
    return result.cost;
    }

    /**
     * Test Case 1:
     * Verifies that the algorithm correctly finds the shortest path
     * in a simple 3-node graph (A → B → C).
     * 
     * - A→B (cost 2)
     * - B→C (cost 3)
     * - A→C (cost 10, longer path)
     *
     * Expected:
     *    shortest path cost = 5
     *    shortest path data = [A, B, C]
     */
   @Test
   public void DijkstraTest1() {
       // Creating a new graph
        DijkstraGraph<String, Integer> g = new DijkstraGraph<>();
        // Inserting nodes
        g.insertNode("A");
        g.insertNode("B");
        g.insertNode("C");

        // Inserting edges with weights
        g.insertEdge("A", "B", 2);
        g.insertEdge("B", "C", 3);
        g.insertEdge("A", "C", 10);   // longer direct path

        // Verifying correct shortest path cost
        assertEquals(5.0, g.shortestPathCost("A", "C"));

        // Verifying correct shortest path sequence
        assertEquals(java.util.List.of("A", "B", "C"), g.shortestPathData("A", "C"));
  }
    /**
     * Test Case 2:
     * Ensures that the algorithm throws a NoSuchElementException
     * when:
     *
     *  1. No path exists between the start and end nodes.
     *  2. One of the requested nodes does not exist in the graph.
     */
   @Test
   public void DijkstraTest2() {
       // Creating a small sized graph
        DijkstraGraph<String, Integer> g = new DijkstraGraph<>();

        g.insertNode("A");
        g.insertNode("B");
        g.insertNode("C");

        // Only one edge added
        g.insertEdge("A", "B", 1);

        // No valid path from A → C → should throw
        assertThrows(NoSuchElementException.class,() -> g.shortestPathCost("A", "C"));

        // Node "A" exists, but B→A edge does NOT exist — should throw
        assertThrows(NoSuchElementException.class,() -> g.shortestPathData("B", "A"));
   }

    /**
     * Test Case 3:
     * Checks the special case where start == end.
     *
     * Expected:
     *    cost = 0
     *    path = [start node]
     */
   @Test
   public void DijkstraTest3() {
       // Create graph with a single node
        DijkstraGraph<Integer, Integer> g = new DijkstraGraph<>();
        g.insertNode(42);

        // When start == end, cost must be 0
        assertEquals(0.0, g.shortestPathCost(42, 42));

        // The path must contain only that one node
        assertEquals(java.util.List.of(42), g.shortestPathData(42, 42));
   }

    /**
     * Test Case 4:
     * Checks that a NoSuchElementException is thrown when the
     * start or end node does not exist in the graph.
     */
    @Test
    public void DijkstraTest4() {
        // Create a simple graph
        DijkstraGraph<String, Integer> g = new DijkstraGraph<>();
        g.insertNode("A");
        g.insertNode("B");
        g.insertEdge("A", "B", 5);

        // Test for a non-existent START node
        assertThrows(NoSuchElementException.class, () -> {
            g.shortestPathCost("X", "B");
        });

        // Test for a non-existent END node
        assertThrows(NoSuchElementException.class, () -> {
            g.shortestPathData("A", "Z");
        });
    }
  /**
   * Lecture Example Test:
   * Uses the exact graph from the lecture slides (A–H) to verify that
   * Dijkstra’s algorithm reproduces the same shortest-path results.
   *
   * Graph structure and weights taken from the lecture PDF.
   */
  @Test
  public void DijkstraTest5() {

        DijkstraGraph<String,Integer> g = new DijkstraGraph<>();

        // Insert nodes A–H
        g.insertNode("A");
        g.insertNode("B");
        g.insertNode("C");
        g.insertNode("D");
        g.insertNode("E");
        g.insertNode("F");
        g.insertNode("G");
        g.insertNode("H");

        // Insert edges EXACTLY as shown in lecture Example graph
        g.insertEdge("A","B",4);
        g.insertEdge("A","C",10);
        g.insertEdge("B","E",2);
        g.insertEdge("C","F",1);
        g.insertEdge("E","D",5);
        g.insertEdge("F","D",3);
        g.insertEdge("F","A",0);
        g.insertEdge("D","G",2);
        g.insertEdge("G","H",4);

       // Expected shortest path A → B → E → D
       assertEquals(4 + 2 + 5, g.shortestPathCost("A","D"));
       assertEquals(java.util.List.of("A","B","E","D"), g.shortestPathData("A","D"));
     }

}

