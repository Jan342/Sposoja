import Utility.RandomUtils;
import algorithms.GA;
import problems.TSP;

import java.io.FileWriter;
import java.io.IOException;

public class TSPTest {

    private static final int repeatNumber = 30;
    private static final int maxFes = 1000;
    private static final int populationSize = 100;
    private static final double cross = 0.8;
    private static final double mutation = 0.1;

    public static void main(String[] args) {

        //RandomUtils.setSeed(1798554941112L);
        RandomUtils.setSeedFromTime(); // nastavi novo seme ob vsakem zagonu main metode (vsak zagon bo drugačen)
        System.currentTimeMillis();

        String[] paths = {"bays29.tsp", "eil101.tsp", "a280.tsp", "pr1002.tsp", "dca1389.tsp"};
        TSP tspProblem = new TSP(paths[2], maxFes * 280);
        GA ga = new GA(populationSize,cross,mutation);
        TSP.Tour bestPath = ga.execute(tspProblem);
        System.out.println(bestPath.getDistance());


        /*String[] paths = {"bays29.tsp","eil101.tsp","a280.tsp","pr1002.tsp","dca1389.tsp"};
        int[] dimensions = {29,101,280,1002,1389};
        int d = 0;
        for(String p : paths){
            for (int i = 0; i < repeatNumber; i++) {
                TSP tspProblem = new TSP(p, maxFes * dimensions[d]);
                GA ga = new GA(populationSize, cross, mutation);
                TSP.Tour bestPath = ga.execute(tspProblem);
                if(i == repeatNumber - 1){
                    writeProblemResults(bestPath,p.substring(0,p.indexOf('.')),true);
                }
                else{
                    writeProblemResults(bestPath,p.substring(0,p.indexOf('.')),false);
                }
                System.out.println(p + " : " + bestPath.getDistance());
            }
            d++;
        }*/
        //shrani v datoteko
        //System.out.println(RandomUtils.getSeed()); // izpiše seme s katerim lahko ponovimo zagon
    }

    private static void writeProblemResults(TSP.Tour bestPath, String problemName, boolean lastRepeat){
        String filename = "results/" + "LoparGO_" + problemName + ".txt";
        try (FileWriter myWriter = new FileWriter(filename,true)) {
            if(lastRepeat){
                myWriter.write(bestPath.getDistance() + "");
            }
            else{
                myWriter.write(bestPath.getDistance() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error!");
            e.printStackTrace();
        }
    }
}
