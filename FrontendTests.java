import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;

/**
 * Test class for the Frontend implementation. This class contains three test methods
 * that verify the correct functionality of the Frontend class and its HTML generation.
 */
public class FrontendTests {
    
    private Frontend frontend;
    private BackendInterface backend;
    private GraphADT<String, Double> graph;
    
    /**
     * Set up method that initializes the test fixtures before each test.
     * Creates placeholder instances of the graph and backend for testing.
     */
    @BeforeEach
    public void setUp() {
        graph = new Graph_Placeholder();
        backend = new Backend_Placeholder(graph);
        frontend = new Frontend(backend);
    }
    
    /**
     * Test 1: Tests the generateShortestPathPromptHTML() method.
     * 
     * This test verifies that the HTML prompt for shortest path includes:
     * - An input field with id="start" for the start location
     * - An input field with id="end" for the end location
     * - A button labeled "Find Shortest Path"
     * - Appropriate labels and structure for user understanding
     */
    @Test
    public void roleTest1() {
        String html = frontend.generateShortestPathPromptHTML();
        
        // Verify that the HTML contains required elements
        assertTrue(html.contains("id='start'") || html.contains("id=\"start\""), 
                   "HTML should contain input field with id='start'");
        assertTrue(html.contains("id='end'") || html.contains("id=\"end\""), 
                   "HTML should contain input field with id='end'");
        assertTrue(html.contains("Find Shortest Path"), 
                   "HTML should contain 'Find Shortest Path' button");
        
        // Verify labels are present for usability
        assertTrue(html.contains("Start") || html.contains("start"), 
                   "HTML should contain label for start location");
        assertTrue(html.contains("End") || html.contains("end"), 
                   "HTML should contain label for end location");
        
        // Verify it's valid HTML structure
        assertTrue(html.contains("<") && html.contains(">"), 
                   "Should contain HTML tags");
    }
    
    /**
     * Test 2: Tests the generateShortestPathResponseHTML() method.
     * 
     * This test verifies that the HTML response for shortest path includes:
     * - A paragraph describing the start and end locations
     * - An ordered list (ol) of locations along the path
     * - A paragraph with the total travel time
     * - Proper handling when a path exists (using placeholder data)
     */
    @Test
    public void roleTest2() {
        String start = "Union South";
        String end = "Weeks Hall for Geological Sciences";
        String html = frontend.generateShortestPathResponseHTML(start, end);
        
        // Verify the HTML contains information about start and end
        assertTrue(html.contains(start), 
                   "HTML should contain the start location");
        assertTrue(html.contains(end), 
                   "HTML should contain the end location");
        
        // Verify it contains an ordered list for the path
        assertTrue(html.contains("<ol>") || html.contains("<ol"), 
                   "HTML should contain an ordered list for the path");
        assertTrue(html.contains("</ol>"), 
                   "HTML should close the ordered list");
        
        // Verify it contains list items
        assertTrue(html.contains("<li>"), 
                   "HTML should contain list items for locations");
        
        // Verify it mentions travel time
        assertTrue(html.contains("time") || html.contains("Time"), 
                   "HTML should mention travel time");
        
        // Verify expected locations from placeholder appear in response
        assertTrue(html.contains("Computer Sciences and Statistics"), 
                   "HTML should contain intermediate locations from the path");
    }
    
    /**
     * Test 3: Tests both generateReachableFromWithinPromptHTML() and 
     * generateReachableFromWithinResponseHTML() methods.
     * 
     * This test verifies that:
     * - The prompt HTML includes input field with id="from" and id="time"
     * - The prompt HTML includes "Reachable From Within" button
     * - The response HTML includes a paragraph describing start location and time
     * - The response HTML includes an unordered list (ul) of reachable destinations
     */
    @Test
    public void roleTest3() {
        // Test the prompt HTML generation
        String promptHtml = frontend.generateReachableFromWithinPromptHTML();
        
        // Verify prompt contains required elements
        assertTrue(promptHtml.contains("id='from'") || promptHtml.contains("id=\"from\""), 
                   "Prompt HTML should contain input field with id='from'");
        assertTrue(promptHtml.contains("id='time'") || promptHtml.contains("id=\"time\""), 
                   "Prompt HTML should contain input field with id='time'");
        assertTrue(promptHtml.contains("Reachable From Within"), 
                   "Prompt HTML should contain 'Reachable From Within' button");
        
        // Test the response HTML generation
        String start = "Union South";
        double travelTime = 10.0;
        String responseHtml = frontend.generateReachableFromWithinResponseHTML(start, travelTime);
        
        // Verify response contains start location and time
        assertTrue(responseHtml.contains(start), 
                   "Response HTML should contain the start location");
        assertTrue(responseHtml.contains("10") || responseHtml.contains(String.valueOf(travelTime)), 
                   "Response HTML should contain the travel time");
        
        // Verify response contains an unordered list
        assertTrue(responseHtml.contains("<ul>") || responseHtml.contains("<ul"), 
                   "Response HTML should contain an unordered list");
        assertTrue(responseHtml.contains("</ul>"), 
                   "Response HTML should close the unordered list");
        
        // Verify it contains list items for destinations
        assertTrue(responseHtml.contains("<li>"), 
                   "Response HTML should contain list items for destinations");
        
        // The placeholder returns all locations, so verify some expected ones appear
        assertTrue(responseHtml.contains("Union South") || 
                   responseHtml.contains("Computer Sciences and Statistics"), 
                   "Response HTML should contain reachable locations from placeholder");
    }
}
