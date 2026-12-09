import java.util.List;

/**
 * Frontend class that implements FrontendInterface to generate HTML fragments
 * for a campus navigation web application. This class provides user interface
 * elements for shortest path finding and reachable location queries.
 */
public class Frontend implements FrontendInterface {
    
    private BackendInterface backend;
    
    /**
     * Constructor that initializes the Frontend with a backend instance.
     * @param backend is used for shortest path computations
     */
    public Frontend(BackendInterface backend) {
        this.backend = backend;
    }
    
    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page. This HTML output includes:
     * - a text input field with the id="start", for the start location
     * - a text input field with the id="end", for the destination
     * - a button labelled "Find Shortest Path" to request this computation
     * Ensure that these text fields are clearly labelled, so that the user
     * can understand how to use them.
     * @return an HTML string that contains input controls that the user can
     *         make use of to request a shortest path computation
     */
    @Override
    public String generateShortestPathPromptHTML() {
        StringBuilder html = new StringBuilder();
        
        html.append("<div style='margin: 20px; padding: 20px; border: 1px solid #ccc; border-radius: 5px;'>\n");
        html.append("  <h2>Find Shortest Path</h2>\n");
        html.append("  <p>Enter the start and end locations to find the shortest path between them.</p>\n");
        html.append("  <div style='margin: 10px 0;'>\n");
        html.append("    <label for='start' style='display: inline-block; width: 150px;'>Start Location:</label>\n");
        html.append("    <input type='text' id='start' name='start' style='width: 300px; padding: 5px;' />\n");
        html.append("  </div>\n");
        html.append("  <div style='margin: 10px 0;'>\n");
        html.append("    <label for='end' style='display: inline-block; width: 150px;'>End Location:</label>\n");
        html.append("    <input type='text' id='end' name='end' style='width: 300px; padding: 5px;' />\n");
        html.append("  </div>\n");
        html.append("  <div style='margin: 10px 0;'>\n");
        html.append("    <button type='button' style='padding: 10px 20px; background-color: #4CAF50; color: white; border: none; border-radius: 4px; cursor: pointer;'>Find Shortest Path</button>\n");
        html.append("  </div>\n");
        html.append("</div>\n");
        
        return html.toString();
    }
    
    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page. This HTML output includes:
     * - a paragraph (p) that describes the path's start and end locations
     * - an ordered list (ol) of locations along that shortest path
     * - a paragraph (p) that includes the total travel time along this path
     * Or if there is no such path, the HTML returned should instead indicate 
     * the kind of problem encountered.
     * @param start is the starting location to find a shortest path from
     * @param end is the destination that this shortest path should end at
     * @return an HTML string that describes the shortest path between these
     *         two locations
     */
    @Override
    public String generateShortestPathResponseHTML(String start, String end) {
        StringBuilder html = new StringBuilder();
        
        html.append("<div style='margin: 20px; padding: 20px; border: 1px solid #ccc; border-radius: 5px;'>\n");
        html.append("  <h2>Shortest Path Results</h2>\n");
        
        try {
            // Get the path and times from the backend
            List<String> locations = backend.findLocationsOnShortestPath(start, end);
            List<Double> times = backend.findTimesOnShortestPath(start, end);
            
            // Check if a path was found
            if (locations == null || locations.isEmpty()) {
                html.append("  <p style='color: red;'>No path found between '" + start + "' and '" + end + "'.</p>\n");
                html.append("  <p>Please verify that both locations exist in the graph and that a path connects them.</p>\n");
            } else {
                // Display the start and end locations
                html.append("  <p><strong>From:</strong> " + start + "</p>\n");
                html.append("  <p><strong>To:</strong> " + end + "</p>\n");
                
                // Display the ordered list of locations
                html.append("  <p><strong>Path:</strong></p>\n");
                html.append("  <ol>\n");
                for (String location : locations) {
                    html.append("    <li>" + location + "</li>\n");
                }
                html.append("  </ol>\n");
                
                // Calculate and display total travel time
                double totalTime = 0.0;
                if (times != null && !times.isEmpty()) {
                    for (Double time : times) {
                        totalTime += time;
                    }
                }
                
                html.append("  <p><strong>Total Travel Time:</strong> " + String.format("%.2f", totalTime) + " seconds</p>\n");
            }
        } catch (Exception e) {
            // Handle any errors that occur
            html.append("  <p style='color: red;'>Error: " + e.getMessage() + "</p>\n");
            html.append("  <p>An error occurred while finding the shortest path. Please check your inputs and try again.</p>\n");
        }
        
        html.append("</div>\n");
        
        return html.toString();
    }
    
    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page. This HTML output includes:
     * - a text input field with the id="from", for the start locations
     * - a text input field with the id="time", for the max time limit
     * - a button labelled "Reachable From Within" to submit this request
     * Ensure that these text fields are clearly labelled, so that the user
     * can understand how to use them.
     * @return an HTML string that contains input controls that the user can
     *         make use of to request a ten closest destinations calculation
     */
    @Override
    public String generateReachableFromWithinPromptHTML() {
        StringBuilder html = new StringBuilder();
        
        html.append("<div style='margin: 20px; padding: 20px; border: 1px solid #ccc; border-radius: 5px;'>\n");
        html.append("  <h2>Find Reachable Locations</h2>\n");
        html.append("  <p>Enter a start location and maximum travel time to find all reachable destinations.</p>\n");
        html.append("  <div style='margin: 10px 0;'>\n");
        html.append("    <label for='from' style='display: inline-block; width: 150px;'>Start Location:</label>\n");
        html.append("    <input type='text' id='from' name='from' style='width: 300px; padding: 5px;' />\n");
        html.append("  </div>\n");
        html.append("  <div style='margin: 10px 0;'>\n");
        html.append("    <label for='time' style='display: inline-block; width: 150px;'>Max Travel Time (seconds):</label>\n");
        html.append("    <input type='text' id='time' name='time' style='width: 300px; padding: 5px;' />\n");
        html.append("  </div>\n");
        html.append("  <div style='margin: 10px 0;'>\n");
        html.append("    <button type='button' style='padding: 10px 20px; background-color: #2196F3; color: white; border: none; border-radius: 4px; cursor: pointer;'>Reachable From Within</button>\n");
        html.append("  </div>\n");
        html.append("</div>\n");
        
        return html.toString();
    }
    
    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page. This HTML output includes:
     * - a paragraph (p) describing the start location and travel time allowed
     * - an unordered list (ul) of destinations that can be reached within
     *        that allowed travel time
     * Or if no such destinations can be found, the HTML returned should 
     * instead indicate the kind of problem encountered.
     * @param start is the starting location to search from
     * @param travelTime is the maximum number of seconds away from the start
     *        that will allow a destination to be reported
     * @return an HTML string that describes the closest destinations from the
     *         specified start location.
     */
    @Override
    public String generateReachableFromWithinResponseHTML(String start, double travelTime) {
        StringBuilder html = new StringBuilder();
        
        html.append("<div style='margin: 20px; padding: 20px; border: 1px solid #ccc; border-radius: 5px;'>\n");
        html.append("  <h2>Reachable Locations Results</h2>\n");
        
        try {
            // Get reachable locations from the backend
            List<String> reachableLocations = backend.getReachableFromWithin(start, travelTime);
            
            // Display the start location and travel time
            html.append("  <p><strong>Start Location:</strong> " + start + "</p>\n");
            html.append("  <p><strong>Maximum Travel Time:</strong> " + String.format("%.2f", travelTime) + " seconds</p>\n");
            
            // Check if any locations were found
            if (reachableLocations == null || reachableLocations.isEmpty()) {
                html.append("  <p style='color: orange;'>No locations can be reached from '" + start + "' within " + String.format("%.2f", travelTime) + " seconds.</p>\n");
            } else {
                // Display the unordered list of reachable locations
                html.append("  <p><strong>Reachable Destinations (" + reachableLocations.size() + " locations):</strong></p>\n");
                html.append("  <ul>\n");
                for (String location : reachableLocations) {
                    html.append("    <li>" + location + "</li>\n");
                }
                html.append("  </ul>\n");
            }
        } catch (java.util.NoSuchElementException e) {
            // Handle case where start location doesn't exist
            html.append("  <p style='color: red;'>Error: The start location '" + start + "' does not exist in the graph.</p>\n");
            html.append("  <p>Please verify the location name and try again.</p>\n");
        } catch (Exception e) {
            // Handle any other errors
            html.append("  <p style='color: red;'>Error: " + e.getMessage() + "</p>\n");
            html.append("  <p>An error occurred while finding reachable locations. Please check your inputs and try again.</p>\n");
        }
        
        html.append("</div>\n");
        
        return html.toString();
    }
}
