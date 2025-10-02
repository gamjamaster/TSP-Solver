import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class GeoTSPParser implements TSPParserInterface {
    private int dimension;
    private int[][] distanceMatrix;
    private double[][] coordinates;
    
    @Override
    public double[][] parse(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("DIMENSION")) {
                    String[] parts = line.split(":");
                    dimension = Integer.parseInt(parts[1].trim());
                } else if (line.trim().equals("NODE_COORD_SECTION")) {
                    parseCoordinates(reader);
                    break;
                }
            }
        }
        createDistanceMatrixFromCoordinates();
        
        double[][] distDouble = new double[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                distDouble[i][j] = distanceMatrix[i][j];
            }
        }
        return distDouble;
    }
    
    private void parseCoordinates(BufferedReader reader) throws IOException {
        coordinates = new double[dimension + 1][2];
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().equals("EOF") || line.trim().isEmpty()) break;
            String[] parts = line.trim().split("\\s+");
            int nodeId = Integer.parseInt(parts[0]);
            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            coordinates[nodeId][0] = x;
            coordinates[nodeId][1] = y;
        }
    }
    
    private double geoToRadians(double x) {
        int deg = (int) x;
        double min = x - deg;
        double latitude = deg + (min * 100.0) / 60.0;
        return Math.toRadians(latitude);
    }
    
    private void createDistanceMatrixFromCoordinates() {
        distanceMatrix = new int[dimension][dimension];
        double RRR = 6378.388;
        
        for (int i = 0; i < dimension; i++) {
            for (int j = i + 1; j < dimension; j++) {
                double lat1 = geoToRadians(coordinates[i+1][0]);
                double lon1 = geoToRadians(coordinates[i+1][1]);
                double lat2 = geoToRadians(coordinates[j+1][0]);
                double lon2 = geoToRadians(coordinates[j+1][1]);
                
                double q1 = Math.cos(lon1 - lon2);
                double q2 = Math.cos(lat1 - lat2);
                double q3 = Math.cos(lat1 + lat2);
                double arg = 0.5 * ((1.0 + q1) * q2 - (1.0 - q1) * q3);
                arg = Math.max(-1.0, Math.min(1.0, arg));
                
                int d = (int) Math.floor(RRR * Math.acos(arg) + 1.0);
                distanceMatrix[i][j] = d;
                distanceMatrix[j][i] = d;
            }
        }
    }
    
    @Override
    public int getDimension() {
        return dimension;
    }
}
