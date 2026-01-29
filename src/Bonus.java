import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Bonus class for finding the path with the shortest route that visits all the objectives
public class Bonus {

    public static void main(String[] args) {
        boolean shouldDraw = false;
        String mapDataFile = "";
        String travelCostsFile = "";
        String objectivesFile = "";

        // Checking the command line arguements and assigning variables accordingly
        if (args.length == 4 && args[0].equals("-draw")) {
            shouldDraw = true;
            mapDataFile = args[1];
            travelCostsFile = args[2];
            objectivesFile = args[3];
        } else if (args.length == 3) {
            mapDataFile = args[0];
            travelCostsFile = args[1];
            objectivesFile = args[2];
        } else {
            //System.out.println("Usage: java -cp \"out:localPath/stdlib.jar\" Bonus [-draw] mapData.txt travelCosts.txt objectives.txt");
            return;
        }

        try {
            // Read map data and initialize the map
            Map map = FileHandler.readMapData(mapDataFile);

            // Read travel costs
            FileHandler.readTravelCosts(travelCostsFile, map);

            // Read objectives
            List<int[]> objectiveCoordinates = FileHandler.readObjectives(objectivesFile);

            // Create path finder
            PathFinder pathFinder = new PathFinder(map);

            // Create visualizer
            Visualizer visualizer = new Visualizer(map, shouldDraw);

            // Initialize the knight at the starting position
            if (objectiveCoordinates.isEmpty()) {
                //System.out.println("No starting position found in objectives file.");
                return;
            }

            int[] startingPos = objectiveCoordinates.get(0);
            Tile startingTile = map.getTile(startingPos[0], startingPos[1]);
            Knight knight = new Knight(startingTile);

            // Initialize objectives
            List<Tile> objectives = new ArrayList<>();
            for (int i = 1; i < objectiveCoordinates.size(); i++) {
                int[] pos = objectiveCoordinates.get(i);
                Tile tile = map.getTile(pos[0], pos[1]);
                objectives.add(tile);
            }

            // Initialize output
            StringBuilder output = new StringBuilder();

            // Find the shortest route that visits all objectives
            ShortestRoute shortestRoute = new ShortestRoute(map, pathFinder, startingTile, objectives);
            List<Tile> route = shortestRoute.findShortestRoute();

            if (route == null) {
                output.append("No valid route exists that visits all objectives.\n");
                FileHandler.writeOutput("out/bonus.txt", output.toString());
                return;
            }

            // Expand the route to include all intermediate tiles
            List<Tile> expandedRoute = shortestRoute.expandRoute(route);

            // Reset the knight
            knight = new Knight(startingTile);

            // Move the knight along the expanded route
            int stepCount = 0;
            double totalCost = 0.0;
            Tile previousTile = startingTile;

            for (int i = 1; i < expandedRoute.size(); i++) {
                Tile currentTile = expandedRoute.get(i);
                double stepCost = map.getTravelCost(previousTile, currentTile);

                stepCount++;
                totalCost += stepCost;

                // Record the step in the output
                output.append("Step Count: ").append(stepCount)
                        .append(", move to ").append(currentTile)
                        .append(". Total Cost: ").append(String.format("%.2f", totalCost))
                        .append(".\n");

                // Check if the current tile is an objective
                if (objectives.contains(currentTile)) {
                    int objectiveIndex = objectives.indexOf(currentTile) + 1;
                    output.append("Objective ").append(objectiveIndex).append(" reached!\n");
                }

                // Move the knight to the current tile
                knight.moveTo(currentTile, stepCost);

                // Visualize the movement
                if (shouldDraw) {
                    visualizer.drawMap();

                    // Draw objectives
                    for (Tile objective : objectives) {
                        visualizer.drawGoldCoin(objective);
                    }

                    visualizer.drawKnight(currentTile);
                    Thread.sleep(200); // Pause for animation
                }

                previousTile = currentTile;
            }

            // Add total steps and cost to the output
            output.append("Total Steps: ").append(stepCount).append(", Total Cost: ")
                    .append(String.format("%.2f", totalCost));

            // Write the output to file
            FileHandler.writeOutput("out/bonus.txt", output.toString());


        } catch (IOException e) {
            //System.err.println("Error reading input files: " + e.getMessage());
        } catch (Exception e) {
            //System.err.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
