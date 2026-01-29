// The class that deals with the properties of the knight
public class Knight {
    // Defining the instance variables of the knight
    // We knight the currentTile the knight is at which will be achieved using a data field with type Tile class
    private Tile currentTile;
    private double totalCost;
    private int totalSteps;

    // Main constructor of the class
    public Knight(Tile startingTile) {
        this.currentTile = startingTile;
        // Initially the cost and steps are zero
        this.totalCost = 0.0;
        this.totalSteps = 0;
    }

    // Getter for getting the tile that the knight is at
    public Tile getCurrentTile() {
        return currentTile;
    }

    // The method defined in order to move the knight by updating it's position, will be called when the knight is being moved in the main file
    // Also updates the cost and step variables to show them in the output file
    public void moveTo(Tile newTile, double cost) {
        this.currentTile = newTile;
        this.totalCost += cost;
        this.totalSteps++;
    }

    // Getter for the total cost variable
    public double getTotalCost() {
        return totalCost;
    }

    // Getter for the total number of steps
    public int getTotalSteps() {
        return totalSteps;
    }

    // The step count is to be reset to zero when a new objective is trying to be reached
    public void resetStepCount() {
        this.totalSteps = 0;
    }

    // The total cost is to be reset to zero when a new objective is trying to be reached
    public void resetTotalCost(){
        this.totalCost = 0.0;
    }
}
