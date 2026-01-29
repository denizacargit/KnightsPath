import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Main class of the game
public class Main {

    // The main entry point for application of the program
    public static void main(String[] args) {
        boolean shouldDraw = false;
        String mapDataFile = "";
        String travelCostsFile = "";
        String objectivesFile = "";

        // Parse command-line arguments
        if (args.length >= 1 && args[0].equals("-draw")) {
            shouldDraw = true;
            // Make sure there are enough arguments after the -draw flag
            if (args.length != 4) {  // The case where the program has the draw flag
                //System.out.println("Usage: java -cp \"out:localPath/stdlib.jar\" Main -draw mapData.txt travelCosts.txt objectives.txt");
                return;
            }
            mapDataFile = args[1];
            travelCostsFile = args[2];
            objectivesFile = args[3];
        } else {
            // No draw flag, just the three files
            if (args.length != 3) {  // The case where the program doesn't have the draw flag
                //System.out.println("Usage: java -cp \"out:localPath/stdlib.jar\" Main mapData.txt travelCosts.txt objectives.txt");
                return;
            }
            mapDataFile = args[0];
            travelCostsFile = args[1];
            objectivesFile = args[2];
        }

        try {
            // Reading the map data from the file and initializing the map accordingly
            Map map = FileHandler.readMapData(mapDataFile);

            // Reading the travel costs from the file and assigning them
            FileHandler.readTravelCosts(travelCostsFile, map);

            // Read objective coordinates from the file and assigning them
            List<int[]> objectiveCoordinates = FileHandler.readObjectives(objectivesFile);

            // Creating the path finder
            PathFinder pathFinder = new PathFinder(map);

            // Creating the visualizer visualizer
            Visualizer visualizer = new Visualizer(map, shouldDraw);

            // Initialize the knight at the starting position
            if (objectiveCoordinates.isEmpty()) { // If there is no initial position for the knight
                //System.out.println("No starting position found in objectives file.");
                return;
            }

            // If there is initial position for the knight
            int[] startingPos = objectiveCoordinates.get(0);
            Tile startingTile = map.getTile(startingPos[0], startingPos[1]);
            // Creating a knight object according to its position
            Knight knight = new Knight(startingTile);

            // Initializing the objectives
            List<Objective> objectives = new ArrayList<>();
            for (int i = 1; i < objectiveCoordinates.size(); i++) {
                int[] pos = objectiveCoordinates.get(i);
                Tile tile = map.getTile(pos[0], pos[1]);
                objectives.add(new Objective(tile, i));
            }

            // Initialize output
            StringBuilder output = new StringBuilder();

            // Process each objective
            double totalCost = 0.0;
            int totalSteps = 0;

            Tile originalStart = knight.getCurrentTile();
            boolean anyReached = false;

            int objective_count = 0;

            // Draw the initial map with all gold coins at objectives
            if (shouldDraw) {
                visualizer.drawMap();
                // Draw all gold coins at objective positions
                for (Objective obj : objectives) {
                    visualizer.drawGoldCoin(obj.getTile());
                }
                visualizer.drawKnight(knight.getCurrentTile());
            }

            for (Objective objective : objectives) {
                Tile knightTile = knight.getCurrentTile();
                Tile targetTile = objective.getTile();

                // Find the shortest path to the current objective
                List<Tile> path = pathFinder.findShortestPath(knightTile, targetTile);

                if (path == null || path.isEmpty()) {
                    // Objective cannot be reached
                    output.append("Objective ").append(objective.getIndex()).append(" cannot be reached!\n");
                    objective_count++;
                    continue;
                }

                output.append("Starting position: ")
                        .append(knight.getCurrentTile())
                        .append("\n");

                // Reset step count for the new objective
                anyReached = true;
                knight.resetStepCount();
                knight.resetTotalCost();

                // Initialize path tracking with the starting tile
                List<Tile> visitedPath = new ArrayList<>();
                visitedPath.add(knightTile);

                // Draw the initial state with the starting path marker
                if (shouldDraw) {
                    visualizer.drawMap();
                    // Draw all gold coins at objective positions
                    for (Objective obj : objectives) {
                        if (!obj.isReached()) {
                            visualizer.drawGoldCoin(obj.getTile());
                        }
                    }
                    // Draw initial path marker at knight's position
                    visualizer.drawPathMarkers(visitedPath);
                    visualizer.drawKnight(knightTile);
                    try {
                        Thread.sleep(200); // Pause for animation
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                // Move the knight along the path and record steps
                double objectiveCost = 0.0;

                for (int i = 1; i < path.size(); i++) {
                    Tile currentTile = path.get(i - 1);
                    Tile nextTile = path.get(i);
                    double stepCost = map.getTravelCost(currentTile, nextTile);

                    objectiveCost += stepCost;
                    totalCost += stepCost;
                    totalSteps++;

                    // Record the step in the output
                    output.append("Step Count: ").append(knight.getTotalSteps() + 1)
                            .append(", move to ").append(nextTile)
                            .append(". Total Cost: ").append(String.format("%.2f", totalCost))
                            .append(".\n");

                    // Move the knight to the next tile
                    knight.moveTo(nextTile, stepCost);

                    // We already added the starting tile, now add the next tile to visited path
                    visitedPath.add(nextTile);

                    // Animate the knight's movement
                    if (shouldDraw) {
                        visualizer.drawMap();
                        // Draw all gold coins at objective positions
                        for (Objective obj : objectives) {
                            if (!obj.isReached()) {
                                visualizer.drawGoldCoin(obj.getTile());
                            }
                        }
                        // Draw path markers for the tiles the knight has already visited
                        visualizer.drawPathMarkers(visitedPath);
                        visualizer.drawKnight(nextTile);
                        Thread.sleep(200); // Pause for animation
                    }
                }

                // Mark the objective as reached
                objective.setReached();
                output.append("Objective ").append(objective.getIndex()).append(" reached!\n");
                objective_count++;

                // Draw final state after reaching this objective (with gold coin removed)
                if (shouldDraw) {
                    visualizer.drawMap();
                    // Draw remaining gold coins (excluding the one just reached)
                    for (Objective obj : objectives) {
                        if (!obj.isReached()) {
                            visualizer.drawGoldCoin(obj.getTile());
                        }
                    }
                    visualizer.drawKnight(knight.getCurrentTile());
                    try {
                        Thread.sleep(500); // Slightly longer pause to show objective completion
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }

            if (anyReached && objective_count != objectives.size()) {
                output.append("Starting position: ")
                        .append(originalStart)
                        .append("\n");
            }

            // Add total steps and cost to the output
            output.append("Total Steps: ").append(totalSteps).append(", Total Cost: ")
                    .append(String.format("%.2f", totalCost));

            // Write the output to file
            FileHandler.writeOutput("out/output.txt", output.toString());

            //System.out.println("Path finding completed. Output written to out/output.txt");

        } catch (IOException e) {
            //System.err.println("Error reading input files: " + e.getMessage());
        } catch (Exception e) {
            //System.err.println("An error occurred: " + e.getMessage());
            //e.printStackTrace();
        }
    }
}