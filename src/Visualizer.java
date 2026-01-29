import java.util.List;

// Handles the process of drawing everything in the map
public class Visualizer {
    private Map map;
    private double tileSize;
    private boolean shouldDraw;
    private List<Tile> lastPath; // Store the previous path for clearing

    // Main constructor of the Visualizer class
    public Visualizer(Map map, boolean shouldDraw) {
        this.map = map;
        this.shouldDraw = shouldDraw;
        this.lastPath = null;

        // If the program is not on -draw mode, the screen shouldn't be drawn
        if (shouldDraw) {
            setupCanvas();
        }
    }

    // Setting up the canvas for the animation
    private void setupCanvas() {
        int canvasWidth = map.getColumns();
        int canvasHeight = map.getRows();

        // Using proportional sizing for better visuals
        int baseSize = 10;
        int padding = 550;

        StdDraw.setCanvasSize(map.getColumns() * baseSize + padding, map.getRows() * baseSize + padding);
        StdDraw.setXscale(-0.5, canvasWidth - 0.5);
        StdDraw.setYscale(-0.5, canvasHeight - 0.5);

        tileSize = 1.0; // Unit size for tiles

        // Enable double buffering for smoother animations
        StdDraw.enableDoubleBuffering();

        // Draw the initial map
        drawMap();
    }

    // The method that draws the map
    public void drawMap() {
        // If the map shouldn't be drawn the code should return (if -draw flag not included)
        if (!shouldDraw) return;

        // For clear animation
        StdDraw.clear();

        for (int col = 0; col < map.getColumns(); col++) {
            for (int row = 0; row < map.getRows(); row++) {
                Tile tile = map.getTile(col, row);
                if (tile != null) {
                    drawTile(tile);
                }
            }
        }

        StdDraw.show();
    }

    // Method to draw individual tiles
    private void drawTile(Tile tile) {
        if (!shouldDraw) return;

        int col = tile.getColumn();
        int row = tile.getRow();

        // Convert row coordinate to match StdDraw's coordinate system (origin at bottom-left)
        int adjustedRow = map.getRows() - 1 - row;

        // Set color based on tile type
        switch (tile.getType()) {
            case 0:  // If the tile is of type 0, grass
                StdDraw.picture(col, adjustedRow, "misc\\grassTile.jpeg", tileSize, tileSize);
                break;
            case 1:  // If the tile is of type 1, sand
                StdDraw.picture(col, adjustedRow, "misc\\sandTile.png", tileSize, tileSize);
                break;
            case 2:  // If the tile is of type 2, obstacle
                StdDraw.picture(col, adjustedRow, "misc\\impassableTile.jpeg", tileSize, tileSize);
                break;
        }
    }

    // Method to redraw a specific tile (useful for clearing animations)
    public void redrawTile(Tile tile) {
        if (!shouldDraw) return;
        drawTile(tile);
    }

    // Drawing the knight at the coordinates of the given tile
    public void drawKnight(Tile tile) {
        if (!shouldDraw) return;

        int col = tile.getColumn();
        int row = tile.getRow();

        // Convert row coordinate
        int adjustedRow = map.getRows() - 1 - row;

        // Draw the knight
        StdDraw.picture(col, adjustedRow, "misc\\knight.png", tileSize, tileSize);
        StdDraw.show();
    }

    // Drawing the gold coin at the coordinates of the given tile
    public void drawGoldCoin(Tile tile) {
        if (!shouldDraw) return;

        int col = tile.getColumn();
        int row = tile.getRow();

        // Convert row coordinate
        int adjustedRow = map.getRows() - 1 - row;

        // Draw the gold coin
        StdDraw.picture(col, adjustedRow, "misc\\coin.png", tileSize, tileSize);
    }

    // Clear path markers from the last path
    private void clearLastPathMarkers() {
        if (!shouldDraw || lastPath == null) return;

        // Redraw all tiles in the last path to clear the markers
        for (int i = 1; i < lastPath.size() - 1; i++) { // Skip start and end
            redrawTile(lastPath.get(i));
        }
    }

    // Draw path markers for current path
    public void drawPathMarkers(List<Tile> path) {
        if (!shouldDraw || path == null) return;

        for (int i = 1; i < path.size() - 1; i++) { // Skip first and last
            Tile tile = path.get(i);
            int col = tile.getColumn();
            int row = tile.getRow();

            // Convert row coordinate
            int adjustedRow = map.getRows() - 1 - row;

            // Draw path marker (visually distinct but not overwhelming)
            StdDraw.setPenColor(StdDraw.RED);
            StdDraw.filledCircle(col, adjustedRow, tileSize * 0.15);
        }
    }

}