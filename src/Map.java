import java.util.HashMap;

// The class that deals with everything about the map
public class Map {
    // Defining the instance variables to later on be used
    private int columns;
    private int rows;
    private Tile[][] tiles;
    private HashMap<String, Double> travelCosts; // Key: "x1,y1,x2,y2", Value: cost

    // The game map is going to be constructed with the dimensions given from the file
    public Map(int columns, int rows) {
        this.columns = columns;
        this.rows = rows;
        // A tile is to be described by its column and row
        this.tiles = new Tile[columns][rows];
        this.travelCosts = new HashMap<>();

        // Initializing all tiles as grass (type 0) by default
        for (int col = 0; col < columns; col++) {
            for (int row = 0; row < rows; row++) {
                tiles[col][row] = new Tile(col, row, 0); // The data fields of the Tile class are assigned initial value of the column and row given in the file and initial type 0
            }
        }
    }

    // Since the tile types are given differently, the type will be read from the file and assigned in here, with the setTileType setter
    public void setTileType(int column, int row, int type) {
        if (isValidCoordinate(column, row)) {  // If the file has valid coordinates, then it is assigned it's type that is given in the file
            tiles[column][row] = new Tile(column, row, type);
        }
    }

    // Setter for the travel cost between two adjacent tiles
    // The travel cost of the next tile that the player is going to pass to is to be minded in here
    public void setTravelCost(int fromCol, int fromRow, int toCol, int toRow, double cost) {  // The tile that the player is passing FROM and the tile that the player is passing TO is crucial in here
        String key = fromCol + "," + fromRow + "," + toCol + "," + toRow;
        // The cost is going to be provided as the cost of the tile that the player is passing to when this method is called
        travelCosts.put(key, cost);

        // Also add the reverse direction (assuming bidirectional travel)
        String reverseKey = toCol + "," + toRow + "," + fromCol + "," + fromRow;
        travelCosts.put(reverseKey, cost);

        // Add adjacent tiles relationship
        if (isValidCoordinate(fromCol, fromRow) && isValidCoordinate(toCol, toRow)) {
            tiles[fromCol][fromRow].addAdjacentTile(tiles[toCol][toRow]);
            tiles[toCol][toRow].addAdjacentTile(tiles[fromCol][fromRow]);
        }
    }

    // The getter method for the travel cost between two adjacent files
    public double getTravelCost(Tile fromTile, Tile toTile) {
        // To reach the travel cost, we should determine from which tile to which tile the player is going
        // A string key has been defined in order to determine that
        String key = fromTile.getColumn() + "," + fromTile.getRow() + "," +
                toTile.getColumn() + "," + toTile.getRow();
        // We get the value corresponding to the key we've just assigned from the hashmap (which is the cost)
        Double cost = travelCosts.get(key);

        if (cost == null) {
            // If cost is not defined, that means the tiles are not directly connected
            // or one of them is impassable
            return Double.POSITIVE_INFINITY; // Indicates that direct travel is not possible
        }

        return cost;
    }

    // Getter for tile with type Tile with its properties
    // If the tile has valid coordinates it is called with this getter
    public Tile getTile(int column, int row) {
        if (isValidCoordinate(column, row)) {
            return tiles[column][row];
        }
        return null;
    }

    // The coordinates of the tiles and objectives need to be in the borders of the map for them to be valid.
    // A boolean method is defined in order to check whether the coordinates are valid or not
    public boolean isValidCoordinate(int column, int row) {
        if (column >= 0 && column < columns && row >= 0 && row < rows){
            return true;
        } else {
            return false;
        }
    }

    // Getter for the number of columns of the map (Given as the first variable in the first line of the mapData.txt file
    public int getColumns() {
        return columns;
    }

    // Getter for the number of rows of the map (Given as the second variable in the first line of the mapData.txt file
    public int getRows() {
        return rows;
    }
}