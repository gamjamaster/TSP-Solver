import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class UpperRowTSPParser implements TSPParserInterface {
    private int dimension;
    private double[][] distanceMatrix;
    
    @Override
    public double[][] parse(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("DIMENSION")) {
                    String[] parts = line.split(":");
                    dimension = Integer.parseInt(parts[1].trim());
                } else if (line.trim().equals("EDGE_WEIGHT_SECTION")) {
                    parseEdgeWeights(reader);
                    break;
                }
            }
        }
        return distanceMatrix;
    }
    
    private void parseEdgeWeights(BufferedReader reader) throws IOException {
        distanceMatrix = new double[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            String line = reader.readLine();
            if (line == null || line.trim().isEmpty()) break;
            String[] parts = line.trim().split("\\s+");
            for (int j = i + 1; j < dimension && j - i - 1 < parts.length; j++) {
                distanceMatrix[i][j] = Double.parseDouble(parts[j - i - 1]);
                distanceMatrix[j][i] = distanceMatrix[i][j];
            }
        }
    }
    
    @Override
    public int getDimension() {
        return dimension;
    }
}