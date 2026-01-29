// The class for the objectives(coins) in the game and their properties
public class Objective {
    // We need te tile that the objective is on
    private Tile tile;
    private int index;
    private boolean reached;

    // Main constructor of the class
    public Objective(Tile tile, int index) {
        this.tile = tile;
        this.index = index;
        // Reached is not included in constructor parameters because the calues is initialized as false
        this.reached = false;
    }

    // Getter for getting the tile that the objective will be drawn on
    public Tile getTile() {
        return tile;
    }

    // Getter for getting the index the objective has (Meaning whether it's the first objective, second etc)
    public int getIndex() {
        return index;
    }

    // Boolean for the objective being reached or not
    public boolean isReached() {
        return reached;
    }

    // Setter to set the boolean value of the objective as reached (will be initialized as false when the program is dealing with a new objective)
    public void setReached() {
        this.reached = true;
    }
}
