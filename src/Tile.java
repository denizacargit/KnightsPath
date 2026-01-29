import java.util.ArrayList;

// Represents the three types of tiles in the game
public class Tile {
    // The instance variables of the Tile class
    private int column;
    private int row;
    private int type;
    private ArrayList<Tile> adjacentTiles;

    // Assigning values to the instance variables using the parameters
    public Tile(int column, int row, int type) {
        this.column = column;
        this.row = row;
        this.type = type;
        this.adjacentTiles = new ArrayList<>();
    }

    // The method that will be used to add adjacent tiles to the Arraylist so that we have the list of tiles that are adjacent to each other.
    public void addAdjacentTile(Tile tile) {
        if (!adjacentTiles.contains(tile)) {
            adjacentTiles.add(tile);
        }
    }

   // Getter for the adjacentTiles Arraylist
    public ArrayList<Tile> getAdjacentTiles() {
        return adjacentTiles;
    }

    // All these getters are defined in order to draw the tiles keeping in mind their coordinates and types (the drawing process will be using map and visualizer classes later on)
    // Getter for the column number that the program is at (will be used to draw the tiles)
    public int getColumn() {
        return column;
    }

    // Getter fo the row number that the program is at (again, will be used to draw the tiles)
    public int getRow() {
        return row;
    }

    // Getter for the type of the tile
    public int getType() {
        return type;
    }

    // Checking whether the tile the program is at is passable
    // Only tiles of type 2 are impassable
    public boolean isPassable() {
        if (type == 2){
            return false;
        } else {
            return true;
        }
    }

    // The overriding is done in order to be able to print the coordinates as shown in the output file
    // Returns in order the column and row number of the tile that the program is at
    @Override
    public String toString() {
        return "(" + column + ", " + row + ")";
    }

    // The method defined to make sure 2 tile objects are not in the same position
    @Override
    public boolean equals(Object myObject){
        // Checking if the object we have in our hands (this) has the same instance as the object we're comparing it with (myObject)
        // If they are the same object in memory, basically
        if (this == myObject){
            return true;
        }
        if (myObject == null || this.getClass() != myObject.getClass()){
            return false;
        }
        // Up until this part, we know that the object is a tile but by the next line we safe cast the object's class as tile to access instances fields of tile class
        Tile tile = (Tile) myObject;
        // After being able to access the fields of the object (by assigning it as tile), and we know that the memory places of the object and one of the tiles is the same
        // we check whether the data fields have same values to determine if they're equal
        return column == tile.column && row == tile.row;
    }

    // Using hashCode to put the information about the columns and rows into the memory because using it is more efficient and it can be
    // reached faster from the memory when inside a hashSet for etc.
    // Number 31 used since it's a prime number, for not mathematical confusion (The number 31 is used commonly)
    @Override
    public int hashCode() {
        return 31 * column + row;
    }
}
