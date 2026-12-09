import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * JUnit test class for the Backend class.
 * 
 * Each test method checks one or more backend functionalities:
 * - Path finding
 * - Edge time retrieval
 * - Graph loading and clearing
 * - Reachability within time limits
 */
public class BackendTests {

    /**
     * Helper method to create a small temporary DOT file.
     *
     * @param content text content of the DOT file
     * @return Path to the created file
     * @throws IOException if file cannot be created
     */
    private static Path writeDot(String content) throws IOException {
        Path p = Files.createTempFile("campus-", ".dot");
        Files.writeString(p, content);
        return p;
    }

    /**
     * roleTest1
     * This test verifies two main backend features. It first checks that the shortest path 
     * and travel times between two known nodes are correctly returned by the backend using
     * the placeholder graph. Then, it confirms that loading a DOT file properly adds nodes
     * and edges to the graph and that all loaded locations appear in the list of locations.
     */
    @Test
    public void roleTest1() throws IOException {
        //  Part 1: shortest path & times
        // placeholder graph object
        Graph_Placeholder g = new Graph_Placeholder();
        // backend connected to placeholder
        Backend be = new Backend(g);
        // accesing shortest path between two known placeholder nodes
        List<String> path = be.findLocationsOnShortestPath("Union South", "Weeks Hall for Geological Sciences");
        // The placeholder should return exactly three nodes
        assertEquals(3, path.size(), "Placeholder path should have 3 nodes");
        assertEquals("Union South", path.get(0));
        assertEquals("Computer Sciences and Statistics", path.get(1));
        assertEquals("Weeks Hall for Geological Sciences", path.get(2));
        // Checking the travel times for these edges
        List<Double> times = be.findTimesOnShortestPath("Union South", "Weeks Hall for Geological Sciences");
        // two edges total
        assertEquals(2, times.size(), "Two edges between three nodes");
        assertEquals(1.0, times.get(0), 1e-9, "First edge time should be 1.0");
        assertEquals(2.0, times.get(1), 1e-9, "Second edge time should be 2.0");
         //            Part 2: loadGraphData() and list nodes
         // Create a simple file with one edge (A -> B)
        String smallDot = "digraph campus {\n" +
                         "  \"A\" -> \"B\" [seconds=12.5];\n" +
                         "}\n";
        Path dot = writeDot(smallDot);
        // testing the load file
        be.loadGraphData(dot.toString());
        // Verify that both nodes were added
        List<String> all = be.getListOfAllLocations();
        assertTrue(all.contains("A"), "should include node A");
        assertTrue(all.contains("B"), "should include node B");
        assertEquals(2, all.size(), "should contain exactly two nodes");
    }

    /**
     * roleTest2
     * Tests that loadGraphData() clears existing nodes before loading new data.
     * Ensures old nodes are removed and replaced with the new ones.
     */
    @Test
    public void roleTest2() throws IOException {
        Graph_Placeholder g = new Graph_Placeholder();
        Backend be = new Backend(g);

        // First load: contains A and B
        Path dot1 = writeDot("digraph campus {\n  \"A\" -> \"B\" [seconds=1.0];\n}\n");
        be.loadGraphData(dot1.toString());
        List<String> first = be.getListOfAllLocations();
        assertTrue(first.contains("A") && first.contains("B"), "first load should include A and B");

        // Second load: contains C and D
        Path dot2 = writeDot("digraph campus {\n  \"C\" -> \"D\" [seconds=2.0];\n}\n");
        be.loadGraphData(dot2.toString());
        List<String> second = be.getListOfAllLocations();
        // Ensure C and D exist, and A/B were cleared
        assertTrue(second.contains("C") && second.contains("D"), "second load should include C and D");
        assertFalse(second.contains("A") || second.contains("B"),
                "previous nodes A,B should be cleared on reload");
    }

    /**
     * roleTest3
     * Tests getReachableFromWithin() logic.
     * verifies reachability within a given travel time.
     */
    @Test
    public void roleTest3() throws IOException {
        Graph_Placeholder g = new Graph_Placeholder();
        Backend be = new Backend(g);
        // Create a DOT file with X->Y
        Path dot = writeDot("digraph campus {\n  \"X\" -> \"Y\" [seconds=1.0];\n}\n");
        be.loadGraphData(dot.toString());
        // Check reachable nodes from X within 3 seconds
        List<String> reachable = be.getReachableFromWithin("X", 3.0);
        // start node always included
        assertTrue(reachable.contains("X"), "start should always be included");
        // Time = 0: only start node should appear
        List<String> onlyStart = be.getReachableFromWithin("X", 0.0);
        assertTrue(onlyStart.contains("X"), "start should always be included when time=0");
        // Invalid input cases
        assertThrows(NoSuchElementException.class, () -> be.getReachableFromWithin("Invalid Node", 2.0));
        assertThrows(IllegalArgumentException.class, () -> be.getReachableFromWithin("X", -5.0));
    }

    /**
     * Integration test 1
     * Loads a DOT file into Backend and DijkstraGraph and verifies that
     * the Frontend can render a non-empty shortest-path HTML response.
     */
     @Test
     public void IntegrationTest1() throws IOException {
             // Arrange the graph, backend and frontend
             GraphADT<String, Double> g = new DijkstraGraph<>();
             BackendInterface be = new Backend(g);

             String Dot = "digraph campus {\n" +
                     "  \"A\" -> \"B\" [seconds=3.0];\n" +
                     "}\n";
             Path dot = writeDot(Dot);
             be.loadGraphData(dot.toString());

             FrontendInterface fe = new Frontend(be);

             // call the frontend for HTML describing the path A->B
             String html = fe.generateShortestPathResponseHTML("A", "B");

             // HTML gives A and B and some travel time
             assertTrue(html.contains("A"), "HTML should mention start node A");
             assertTrue(html.contains("B"), "HTML should mention end node B");
             assertTrue(html.contains("Total Travel Time"),
           "HTML should mention total travel time");
      }

       /**
        * Integration test 2
        * Uses Backend and Frontend to confirm that requesting a path
        * between disconnected nodes results in a 'no path' style message.
        */
        @Test
        public void IntegrationTest2() throws IOException {
               // Arranging the graph and backend
               GraphADT<String, Double> g = new DijkstraGraph<>();
               BackendInterface be = new Backend(g);

               // only A -> B but C is not connected
               String Dot = "digraph campus {\n" +
                     "  \"A\" -> \"B\" [seconds=5.0];\n" +
                     "}\n";
               Path dot = writeDot(Dot);
               be.loadGraphData(dot.toString());

               FrontendInterface fe = new Frontend(be);

               // check for path A->C, which does not exist
               String html = fe.generateShortestPathResponseHTML("A", "C");

               // make sure frontend indicates failure or no path
               assertTrue(
                   html.toLowerCase().contains("no path") || html.toLowerCase().contains("error"),
                  "HTML should explain that no path or an error occurred");
           }

           /**
            * Integration test 3:
            * Verifies that the frontend correctly renders reachable locations
            * when the backend loads a simple DOT file (A->B->C).
            */
            @Test
            public void IntegrationTest3() throws IOException {
                    // set up graph and backend
                    GraphADT<String, Double> g = new DijkstraGraph<>();
                    BackendInterface be = new Backend(g);

                    String dotText = "digraph campus {\n" +
                     "  \"A\" -> \"B\" [seconds=2.0];\n" +
                     "  \"B\" -> \"C\" [seconds=2.0];\n" +
                     "}\n";
                    Path dot = writeDot(dotText);
                    be.loadGraphData(dot.toString());

                    FrontendInterface fe = new Frontend(be);

                    // asking for reachable locations from A within 5 seconds
                   String html = fe.generateReachableFromWithinResponseHTML("A", 5.0);

                   // make sure HTML should include A, B, C
                   assertTrue(html.contains("A"), "HTML should show the start location A");
                   assertTrue(html.contains("B"), "HTML should show reachable location B");
                   assertTrue(html.contains("C"), "HTML should show reachable location C");

                   // it Should also show count
                  assertTrue(html.contains("locations"), "HTML should list number of reachable destinations");
          }
  
          /**
           * Integration test 4:
           * Checks that the Backend's getListOfAllLocations is consistent with
           * the underlying graph's node set after loading a DOT file.
           */
           @Test
            public void IntegrationTest4() throws IOException {
             // set up for graph and backend
              DijkstraGraph<String, Double> g = new DijkstraGraph<>();
              Backend be = new Backend(g);

              String Dot = "digraph campus {\n" +
                     "  \"X\" -> \"Y\" [seconds=1.0];\n" +
                     "  \"Y\" -> \"Z\" [seconds=1.0];\n" +
                     "}\n";
               Path dot = writeDot(Dot);
               be.loadGraphData(dot.toString());

                // getting locations from backend and from graph
                List<String> backendLocations = be.getListOfAllLocations();
                List<String> graphNodes = g.getAllNodes();

                // make sure backend's list should contain all nodes from the graph
                 assertTrue(backendLocations.containsAll(graphNodes),
                 "Backend locations should include all nodes from the graph");
           }

}
