// https://www.geeksforgeeks.org/dsa/travelling-salesman-problem-using-dynamic-programming/
// Java program to find the shortest possible route
// that visits every city exactly once and returns to
// the starting point using memoization and bitmasking
 
import java.util.*;

  class Dynamic {

      static int[][] memo;
      static int callCount;
      static int updateCount;
      static GraphPlotter plotter;
      static String currentProblem;
      static java.util.List<double[]> dpData = new java.util.ArrayList<>();
 
      static int tsp(int[][] cost) {
        int n = cost.length;
        
        memo = new int[1 << n][n];
        for (int[] row : memo) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        memo[1][0] = 0;
        
        updateCount = 0;
        dpData.clear();
        
        for (int mask = 0; mask < (1 << n); mask++) {
            for (int pos = 0; pos < n; pos++) {
                if ((mask & (1 << pos)) == 0) continue;
                if (memo[mask][pos] == Integer.MAX_VALUE) continue;
                
                for (int next = 0; next < n; next++) {
                    if ((mask & (1 << next)) == 0) {
                        int newMask = mask | (1 << next);
                        int newCost = memo[mask][pos] + cost[pos][next];
                        if (newCost < memo[newMask][next]) {
                            memo[newMask][next] = newCost;
                            updateCount++;
                            if (updateCount % 50000 == 0) {
                                dpData.add(new double[]{updateCount, newCost});
                            }
                        }
                    }
                }
            }
        }
        
        int result = Integer.MAX_VALUE;
        for (int pos = 0; pos < n; pos++) {
            result = Math.min(result, memo[(1 << n) - 1][pos] + cost[pos][0]);
        }
        
        callCount = updateCount;
        
        if (plotter != null && currentProblem != null) {
            plotter.dpSeries.get(currentProblem).setNotify(false);
            for (double[] p : dpData) plotter.dpSeries.get(currentProblem).add(p[0], p[1]);
            plotter.dpSeries.get(currentProblem).setNotify(true);
        }
        dpData.clear();
        return result;  
    }
}