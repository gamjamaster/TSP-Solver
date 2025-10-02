import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class TSPParserFactory {
    public static TSPParserInterface createParser(String filename) throws IOException {
        String type = getEdgeWeightType(filename);
        String format = getEdgeWeightFormat(filename);

        if ("GEO".equals(type)) {
            return new GeoTSPParser();
        } else if ("EXPLICIT".equals(type)) {
            switch (format) {
                case "LOWER_DIAG_ROW":
                    return new LowerDiagRowTSPParser();
                default:
                    throw new IllegalArgumentException("Not Supported EDGE_WEIGHT_FORMAT: " + format);
            }
        } else {
            throw new IllegalArgumentException("Not Supported EDGE_WEIGHT_TYPE: " + type);
        }
    }

    private static String getEdgeWeightType(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("EDGE_WEIGHT_TYPE")) {
                    String[] parts = line.split(":");
                    return parts[1].trim();
                }
            }
        }
        return "";
    }

    private static String getEdgeWeightFormat(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("EDGE_WEIGHT_FORMAT")) {
                    String[] parts = line.split(":");
                    return parts[1].trim();
                }
            }
        }
        return "";
    }
}
