// The import done in order to deal with input output operations
import java.io.*;
import java.util.*;

// Class that handles all of the file input reading and output creation operations
public class FileHandler {
    // Reading the content of mapData file and assigning the necessary values provided to the variables
    public static Map readMapData(String filePath) throws IOException {
        // Using bufferedReader since it makes the process much faster and also provides methods such as readLine which makes it possible to read the entire line
        // instead of character by character
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {  // The file path in here will be given in the command line
            // The first line gives the row and column number of the screen
            String firstLine = reader.readLine();
            String[] dimensions = firstLine.split("\\s+");
            int columns = Integer.parseInt(dimensions[0]);
            int rows = Integer.parseInt(dimensions[1]);

            Map map = new Map(columns, rows);

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\s+");
                int col = Integer.parseInt(parts[0]);
                int row = Integer.parseInt(parts[1]);
                int type = Integer.parseInt(parts[2]);

                map.setTileType(col, row, type);
            }

            return map;
        }
    }

    // The method that reads the travesl costs from a file
    public static void readTravelCosts(String filePath, Map map) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\s+");
                int fromCol = Integer.parseInt(parts[0]);
                int fromRow = Integer.parseInt(parts[1]);
                int toCol = Integer.parseInt(parts[2]);
                int toRow = Integer.parseInt(parts[3]);
                double cost = Double.parseDouble(parts[4]);

                map.setTravelCost(fromCol, fromRow, toCol, toRow, cost);
            }
        }
    }

    // The method that reads objectives from a file
    public static List<int[]> readObjectives(String filePath) throws IOException {
        List<int[]> objectives = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Skip empty lines
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                // Split by whitespace
                String[] parts = line.split("\\s+");

                // Make sure we have at least two parts for the coordinates
                if (parts.length >= 2) {
                    try {
                        int col = Integer.parseInt(parts[0]);
                        int row = Integer.parseInt(parts[1]);
                        objectives.add(new int[]{col, row});
                    } catch (NumberFormatException e) {
                        //System.err.println("Warning: Skipping invalid objective coordinates: " + line);
                    }
                } else {
                    System.err.println("Line doesn't contain enough coordinates: " + line);
                }
            }
        }

        // Check if we have at least one objective
        if (objectives.isEmpty()) {
            //throw new IOException("No valid objectives found in the file: " + filePath);
        }

        return objectives;
    }

    // Writing the output to a file
    public static void writeOutput(String filePath, String content) throws IOException {
        // Create the directory if it doesn't exist
        File outputFile = new File(filePath);
        outputFile.getParentFile().mkdirs();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            writer.write(content);
        }
    }


}