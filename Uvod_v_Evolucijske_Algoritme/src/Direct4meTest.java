import Utility.RandomUtils;
import algorithms.GA;
import problems.TSP;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class Direct4meTest {

    private static final int REPEATS = 5;
    private static final int DIMENSION = 126;
    private static final int MAX_FES = 1000 * DIMENSION;

    public static void main(String[] args) throws IOException {
        RandomUtils.setSeedFromTime();
        Files.createDirectories(Path.of("results"));

        int[] popSizes = {100, 150, 200};
        double[] crossovers = {0.8, 0.9, 0.85};
        double[] mutations = {0.1, 0.05, 0.15};

        System.out.println("=== Direct4.me ATSP: RAZDALJA (km) ===");
        runExperiment("direct4me_distance.tsp", "results/Direct4me_distance.txt", true, popSizes, crossovers, mutations);

        System.out.println("\n=== Direct4.me ATSP: CAS (ure) ===");
        runExperiment("direct4me_time.tsp", "results/Direct4me_time.txt", false, popSizes, crossovers, mutations);
    }

    private static void runExperiment(
            String tspFile,
            String outputPath,
            boolean isDistance,
            int[] popSizes,
            double[] crossovers,
            double[] mutations
    ) {
        try (FileWriter writer = new FileWriter(outputPath, false)) {
            for (int c = 0; c < popSizes.length; c++) {
                int pop = popSizes[c];
                double cr = crossovers[c];
                double pm = mutations[c];

                double bestOverall = Double.MAX_VALUE;
                double sum = 0.0;

                for (int r = 0; r < REPEATS; r++) {
                    TSP problem = new TSP(tspFile, MAX_FES);
                    GA ga = new GA(pop, cr, pm);
                    TSP.Tour bestTour = ga.execute(problem);
                    double val = bestTour.getDistance();
                    sum += val;
                    if (val < bestOverall) {
                        bestOverall = val;
                    }
                    writer.write(String.format(Locale.US, "pop=%d,cr=%.2f,pm=%.2f,run=%d -> %.1f%n", pop, cr, pm, r + 1, val));
                }

                double avg = sum / REPEATS;
                if (isDistance) {
                    System.out.printf(Locale.US, "pop=%d, cr=%.2f, pm=%.2f | best=%.2f km | avg=%.2f km%n",
                            pop, cr, pm, bestOverall / 1000.0, avg / 1000.0);
                } else {
                    System.out.printf(Locale.US, "pop=%d, cr=%.2f, pm=%.2f | best=%.2f h | avg=%.2f h%n",
                            pop, cr, pm, bestOverall / 3600.0, avg / 3600.0);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
