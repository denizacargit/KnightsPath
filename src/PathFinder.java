import java.util.*;

// Finding the shortest path in the map
public class PathFinder {
    // The map instance variable is assigned as of type Map so that when we call map, we can reach all the properties of the map in order to find the path
    private Map map;

    // The main constructor of the class
    public PathFinder(Map map) {
        this.map = map;
    }

    // The method finds shortest path from source tile to the target tile
    public List<Tile> findShortestPath(Tile source, Tile target) {
        // If the source or target is not passable, no path can be found
        if (!source.isPassable() || !target.isPassable()) {
            return null;
        }

        // If source and target are the same, return a path with just the source
        if (source.equals(target)) {
            List<Tile> path = new ArrayList<>();
            path.add(source);
            return path;
        }

        // Dijkstra's algorithm for finding the shortest path
        PriorityQueue<Node> queue = new PriorityQueue<>();
        // The distance will be found as the distance between the source and the target
        HashMap<Tile, Double> distances = new HashMap<>();
        HashMap<Tile, Tile> previous = new HashMap<>();

        // Initialize distances
        for (int col = 0; col < map.getColumns(); col++) {
            for (int row = 0; row < map.getRows(); row++) {
                Tile tile = map.getTile(col, row);
                if (tile != null) {
                    // The distance is set as positive infinity in the beginning
                    distances.put(tile, Double.POSITIVE_INFINITY);
                }
            }
        }

        // The initial distance is set as 0 since we will count it later on
        distances.put(source, 0.0);
        queue.add(new Node(source, 0.0));

        while (!queue.isEmpty()) {   // If the queue is not empty
            // .poll() method returns the element with the highest priority (smallest element/in this case the shortest path)
            // The logic goes as that the shortest path will be found by the previous shortest path being compared to the new path that's a candidate for the shortest path)
            Node current = queue.poll();
            Tile currentTile = current.tile;

            // First check if the target has been reached
            // If the target has been reached then we reconstruct the path and make this the shortest path available for the target
            if (currentTile.equals(target)) {
                return reconstructPath(previous, target);
            }

            // We compare the distances of the current node and the shortest path, if the current node is larger we skip this path possibility
            if (current.distance > distances.get(currentTile)) {
                continue;
            }

            // Explore all adjacent tiles
            for (Tile adjacentTile : currentTile.getAdjacentTiles()) {   // We get all the tiles that are adjacent to the current tile in the path that is being constructed
                if (adjacentTile.isPassable()) {
                    double newDistance = distances.get(currentTile) + map.getTravelCost(currentTile, adjacentTile);

                    if (newDistance < distances.get(adjacentTile)) {
                        distances.put(adjacentTile, newDistance);
                        previous.put(adjacentTile, currentTile);
                        queue.add(new Node(adjacentTile, newDistance));
                    }
                }
            }
        }

        // If no path is found we return null
        return null;
    }

    // The method that reconstructs the path by adding the map of tiles up until that point together
    // So previous represents the previous tiles that have been added to the path
    private List<Tile> reconstructPath(HashMap<Tile, Tile> previous, Tile target) {
        List<Tile> path = new ArrayList<>();
        Tile current = target;

        while (current != null) {
            path.add(current);
            current = previous.get(current);
        }

        // Reverse the path to get it from source to target
        Collections.reverse(path);
        return path;
    }

    // The method to calculate the total cost of a path
    // Gets updated any time there's been a step made from one tile to another
    public double calculatePathCost(List<Tile> path) {
        double totalCost = 0.0;

        for (int i = 0; i < path.size() - 1; i++) {
            Tile current = path.get(i);
            Tile next = path.get(i + 1);
            totalCost += map.getTravelCost(current, next);
        }

        return totalCost;
    }

    // Helper class representing a node in the priority queue.
    private class Node implements Comparable<Node> {
        Tile tile;
        double distance;

        public Node(Tile tile, double distance) {
            this.tile = tile;
            this.distance = distance;
        }

        @Override
        public int compareTo(Node other) {
            return Double.compare(this.distance, other.distance);
        }
    }
}