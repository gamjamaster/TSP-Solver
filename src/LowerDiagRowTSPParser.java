import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LowerDiagRowTSPParser implements TSPParserInterface {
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
        List<Double> weights = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            if (line.startsWith("EOF")) break;
            String[] parts = line.trim().split("\\s+");
            for (String p : parts) {
                weights.add(Double.parseDouble(p));
            }
        }
        
        distanceMatrix = new double[dimension][dimension];
        int idx = 0;
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j <= i; j++) {
                distanceMatrix[i][j] = weights.get(idx++);
                distanceMatrix[j][i] = distanceMatrix[i][j]; 
            }
        }
    }

    @Override
    public int getDimension() {
        return dimension;
    }
}
