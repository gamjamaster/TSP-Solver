import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TestEmpirical {
    static String[][] testProblems = {
        {"ulysses16.tsp", "0"},
        {"gr17.tsp", "0"},
        {"ulysses22.tsp", "0"},
        {"gr21.tsp", "0"},
        {"gr24.tsp", "0"},
        {"burma14.tsp", "0"}
    };

    static final int NUM_RUNS = 30;

    public static void main(String[] args) {
        String[] filenames = Arrays.stream(testProblems).map(p -> p[0]).toArray(String[]::new);
        GraphPlotter plotter = new GraphPlotter(filenames);
        Dynamic.plotter = plotter;
        GeneticTSP.plotter = plotter;
        
        List<String> problemNames = new ArrayList<>();
        List<Integer> dpOptimals = new ArrayList<>();
        List<Integer> dpBestCalls = new ArrayList<>();
        List<Double> dpMeanCalls = new ArrayList<>();
        List<Integer> dpMaxCalls = new ArrayList<>();
        List<Integer> gaOptimals = new ArrayList<>();
        List<Integer> gaBestCalls = new ArrayList<>();
        List<Double> gaMeanCalls = new ArrayList<>();
        List<Integer> gaMaxCalls = new ArrayList<>();
        List<Double> gaSuccessRates = new ArrayList<>();
        
        for (String[] problem : testProblems) {
            String filename = problem[0];
            int optimal = Integer.parseInt(problem[1]);
            
            System.out.println("\n=== Testing " + filename + " ===");
            
            Dynamic.currentProblem = filename;
            GeneticTSP.currentProblem = filename;
            
            try {
                TSPParserInterface parser = TSPParserFactory.createParser(filename);
                double[][] costDouble = parser.parse(filename);
                int n = parser.getDimension();
                int[][] cost = new int[n][n];
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        cost[i][j] = (int) Math.round(costDouble[i][j]);
                    }
                }
                
                System.out.println("DP Results:");
                int[] dpCalls = new int[NUM_RUNS];
                int dpDistance = 0;
                for (int run = 0; run < NUM_RUNS; run++) {
                    Dynamic.callCount = 0;
                    if (run == 0) Dynamic.plotter = plotter;
                    dpDistance = Dynamic.tsp(cost);
                    dpCalls[run] = Dynamic.callCount;
                }
                if (optimal == 0) optimal = dpDistance;
                System.out.println("Optimal Distance: " + dpDistance);
                int dpBest = Arrays.stream(dpCalls).min().getAsInt();
                double dpMean = Arrays.stream(dpCalls).average().getAsDouble();
                int dpMax = Arrays.stream(dpCalls).max().getAsInt();
                System.out.println("NFC - Best: " + dpBest +
                                 ", Mean: " + dpMean +
                                 ", Max: " + dpMax);
                System.out.println("Success Rate: 100%");
                
                problemNames.add(filename);
                dpOptimals.add(dpDistance);
                dpBestCalls.add(dpBest);
                dpMeanCalls.add(dpMean);
                dpMaxCalls.add(dpMax);
                
                System.out.println("GA Results:");
                GeneticTSP ga = new GeneticTSP(cost);
                int[] gaCalls = new int[NUM_RUNS];
                int[] gaDistances = new int[NUM_RUNS];
                int successCount = 0;
                for (int run = 0; run < NUM_RUNS; run++) {
                    GeneticTSP.callCount = 0;
                    if (run == 0) GeneticTSP.plotter = plotter;
                    ga.run();
                    gaCalls[run] = GeneticTSP.callCount;
                    gaDistances[run] = ga.bestFitness;
                    if (ga.bestFitness == optimal) successCount++;
                }
                int gaBest = Arrays.stream(gaCalls).min().getAsInt();
                double gaMean = Arrays.stream(gaCalls).average().getAsDouble();
                int gaMax = Arrays.stream(gaCalls).max().getAsInt();
                double successRate = successCount * 100.0 / NUM_RUNS;
                System.out.println("Optimal Distance: " + optimal);
                System.out.println("NFC - Best: " + gaBest +
                                 ", Mean: " + gaMean +
                                 ", Max: " + gaMax);
                System.out.println("Success Rate: " + successRate + "%");
                
                gaOptimals.add(optimal);
                gaBestCalls.add(gaBest);
                gaMeanCalls.add(gaMean);
                gaMaxCalls.add(gaMax);
                gaSuccessRates.add(successRate);
                
            } catch (IOException e) {
                System.out.println("Error parsing " + filename + ": " + e.getMessage());
            }
        }
        
        System.out.println("\n=== Summary of Results ===");
        System.out.printf("%-15s %-12s %-12s %-12s %-12s %-12s %-12s %-12s %-12s %-12s%n", 
                          "Problem", "DP Optimal", "DP Best NFC", "DP Mean NFC", "DP Max NFC", 
                          "GA Optimal", "GA Best NFC", "GA Mean NFC", "GA Max NFC", "GA Success %");
        for (int i = 0; i < problemNames.size(); i++) {
            System.out.printf("%-15s %-12d %-12d %-12.1f %-12d %-12d %-12d %-12.1f %-12d %-12.1f%n",
                              problemNames.get(i), dpOptimals.get(i), dpBestCalls.get(i), dpMeanCalls.get(i), dpMaxCalls.get(i),
                              gaOptimals.get(i), gaBestCalls.get(i), gaMeanCalls.get(i), gaMaxCalls.get(i), gaSuccessRates.get(i));
        }
    }
}