import java.util.*;

// This class is for the bonus part of the assignment
// It implements an algorithm that finds the shortest path possible
public class ShortestRoute {
    private Map map;
    private PathFinder pathFinder;
    private Tile startingTile;
    private List<Tile> objectives;
    private int[][] distances;
    private List<Tile> bestRoute;
    private double bestCost;

    // Main constructor of the class
    public ShortestRoute(Map map, PathFinder pathFinder, Tile startingTile, List<Tile> objectives) {
        this.map = map;
        this.pathFinder = pathFinder;
        this.startingTile = startingTile;
        this.objectives = objectives;
        this.distances = new int[objectives.size() + 1][objectives.size() + 1];
        this.bestRoute = null;
        this.bestCost = Double.POSITIVE_INFINITY;
    }

    // Computing the shortest path that visits all the objectives
    public List<Tile> findShortestRoute() {
        // First, compute the distances between all pairs of objectives
        computeDistances();

        // Using an algorithm named the Held-Karp algorithm to solve the Traveling Salesman Problem
        List<Integer> bestOrder = solveTSP();

        if (bestOrder == null) {
            return null; // No route exists
        }

        // Convert the order to a route of tiles
        return convertOrderToRoute(bestOrder);
    }

    // Computing the distance between all objectives
    private void computeDistances() {
        // The starting tile will be added as an objective
        List<Tile> allPoints = new ArrayList<>();
        allPoints.add(startingTile);
        allPoints.addAll(objectives);

        // Compute shortest paths between all pairs
        for (int i = 0; i < allPoints.size(); i++) {
            for (int j = 0; j < allPoints.size(); j++) {
                if (i == j) {
                    distances[i][j] = 0;
                    continue;
                }

                List<Tile> path = pathFinder.findShortestPath(allPoints.get(i), allPoints.get(j));
                if (path == null) {
                    distances[i][j] = Integer.MAX_VALUE; // No path exists
                } else {
                    double cost = pathFinder.calculatePathCost(path);
                    distances[i][j] = (int) Math.round(cost * 100); // Store as integer to avoid precision issues
                }
            }
        }
    }

    // The method that solves the Traveling Salesman problem using the Held-Karp algorithm
    // Got the calculations from the internet, didn't write these formulas on my own, obviously.
    private List<Integer> solveTSP() {
        int n = objectives.size() + 1; // Number of points to visit including the starting point

        // DP table: dp[mask][i] = min cost to visit all vertices in mask and end at vertex i
        double[][] dp = new double[1 << n][n];
        int[][] parent = new int[1 << n][n];

        // Initialize with infinity
        for (int i = 0; i < (1 << n); i++) {
            Arrays.fill(dp[i], Double.POSITIVE_INFINITY);
            Arrays.fill(parent[i], -1);
        }

        // Base case: start at vertex 0
        dp[1][0] = 0; // 1 = binary 0001, meaning only vertex 0 is visited

        // Fill the DP table
        for (int mask = 1; mask < (1 << n); mask++) {
            for (int i = 0; i < n; i++) {
                // If i is not in the subset, skip
                if ((mask & (1 << i)) == 0) continue;

                // If we're only at the starting vertex, nothing to do
                if (mask == (1 << i)) continue;

                // Try all possible last vertices
                for (int j = 0; j < n; j++) {
                    if (i == j) continue;
                    if ((mask & (1 << j)) == 0) continue;

                    int prevMask = mask & ~(1 << i);
                    double newCost = dp[prevMask][j] + distances[j][i] / 100.0;

                    if (newCost < dp[mask][i]) {
                        dp[mask][i] = newCost;
                        parent[mask][i] = j;
                    }
                }
            }
        }

        // Find the optimal ending vertex for the complete tour
        int fullMask = (1 << n) - 1;
        double minCost = Double.POSITIVE_INFINITY;
        int lastVertex = -1;

        for (int i = 1; i < n; i++) {
            double tourCost = dp[fullMask][i] + distances[i][0] / 100.0;
            if (tourCost < minCost) {
                minCost = tourCost;
                lastVertex = i;
            }
        }

        if (lastVertex == -1) {
            return null; // No solution exists
        }

        // Reconstruct the tour
        List<Integer> tour = new ArrayList<>();
        int mask = fullMask;
        int curr = lastVertex;

        while (curr != 0) {
            tour.add(curr);
            int prev = parent[mask][curr];
            mask &= ~(1 << curr);
            curr = prev;
        }

        // Add the starting vertex
        tour.add(0);

        // Reverse the tour to get it in order
        Collections.reverse(tour);

        // Add the starting vertex at the end to complete the cycle
        tour.add(0);

        // Update best cost
        bestCost = minCost;

        return tour;
    }

    // Method that converts an order of indices to a route of tiles
    private List<Tile> convertOrderToRoute(List<Integer> order) {
        List<Tile> route = new ArrayList<>();
        route.add(startingTile);

        for (int i = 1; i < order.size(); i++) {
            if (order.get(i) == 0) {
                route.add(startingTile);
            } else {
                route.add(objectives.get(order.get(i) - 1));
            }
        }

        return route;
    }

    // Getter method that gets the best cost out of all the shortest routes
    public double getBestCost() {
        return bestCost;
    }

    // Method that creates the full path (expands individual path tiles between each pair of objectives)
    public List<Tile> expandRoute(List<Tile> route) {
        List<Tile> expandedRoute = new ArrayList<>();

        for (int i = 0; i < route.size() - 1; i++) {
            Tile current = route.get(i);
            Tile next = route.get(i + 1);

            List<Tile> path = pathFinder.findShortestPath(current, next);
            if (path != null) {
                // Add all tiles except the last one (to avoid duplicates)
                expandedRoute.addAll(path.subList(0, path.size() - 1));
            }
        }

        // Add the last tile of the route
        expandedRoute.add(route.get(route.size() - 1));

        return expandedRoute;
    }
}