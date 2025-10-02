// https://www.geeksforgeeks.org/dsa/traveling-salesman-problem-using-genetic-algorithm/

import java.util.*;

public class GeneticTSP {
    int V;
    int POP_SIZE = 10000;
    int gen_thres = 1000;
    double temperature = 10000;
    int[][] mp;
    public int bestFitness;
    static int callCount;
    static GraphPlotter plotter;
    static String currentProblem;

    static class Individual {
        List<Integer> gnome;
        int fitness;

        Individual(List<Integer> gnome, int fitness) {
            this.gnome = new ArrayList<>(gnome);
            this.fitness = fitness;
        }
    }

    public GeneticTSP(int[][] cost) {
        this.mp = cost;
        this.V = cost.length;
    }

    int randNum(int start, int end) {
        return (int) (Math.random() * (end - start)) + start;
    }

    int calFitness(List<Integer> gnome) {
        callCount++;
        int f = 0;
        for (int i = 0; i < gnome.size() - 1; i++) {
            int from = gnome.get(i);
            int to = gnome.get(i + 1);
            f += mp[from][to];
        }
        f += mp[gnome.get(gnome.size()-1)][gnome.get(0)];
        return f;
    }

    List<Integer> createGnome() {
        List<Integer> gnome = new ArrayList<>();
        for (int i = 0; i < V; i++) gnome.add(i);
        Collections.shuffle(gnome);
        return gnome;
    }

    List<Integer> mutate(List<Integer> gnome) {
        List<Integer> newG = new ArrayList<>(gnome);
        int i = randNum(0, V);
        int j = randNum(0, V);
        Collections.swap(newG, i, j);
        return newG;
    }

    List<Integer> crossover(List<Integer> parent1, List<Integer> parent2) {
        int cut = randNum(1, V-1);
        Set<Integer> used = new HashSet<>();
        List<Integer> child = new ArrayList<>();
        for (int i = 0; i < cut; i++) {
            child.add(parent1.get(i));
            used.add(parent1.get(i));
        }
        for (int val : parent2) {
            if (!used.contains(val)) child.add(val);
        }
        return child;
    }

    double cooldown(double temp) {
        return temp * 0.99;
    }

    public void run() {
        List<Individual> population = new ArrayList<>();
        for (int i = 0; i < POP_SIZE; i++) {
            List<Integer> gnome = createGnome();
            int fitness = calFitness(gnome);
            population.add(new Individual(gnome, fitness));
        }

        int gen = 1;
        while (temperature > 1000 && gen <= gen_thres) {
            population.sort(Comparator.comparingInt(a -> a.fitness));
            List<Individual> newPop = new ArrayList<>();

            for (int i = 0; i < POP_SIZE; i++) {
                Individual p1 = population.get(randNum(0, POP_SIZE/2));
                Individual p2 = population.get(randNum(0, POP_SIZE/2));
                List<Integer> child = crossover(p1.gnome, p2.gnome);
                child = mutate(child);
                int fit = calFitness(child);
                if (fit <= p1.fitness || Math.random() < Math.exp(-(fit - p1.fitness)/temperature)) {
                    newPop.add(new Individual(child, fit));
                } else {
                    newPop.add(p1);
                }
            }

            temperature = cooldown(temperature);
            population = newPop;
            System.out.println("Generation " + gen + " Best fitness: " + population.get(0).fitness);
            if (plotter != null && currentProblem != null && gen % 10 == 0) plotter.gaSeries.get(currentProblem).add(callCount, population.get(0).fitness);
            gen++;
        }

        Individual best = population.stream().min(Comparator.comparingInt(a -> a.fitness)).get();
        bestFitness = best.fitness;
        System.out.println("Final best fitness: " + best.fitness);
        System.out.println("Tour: " + best.gnome);
    }
}