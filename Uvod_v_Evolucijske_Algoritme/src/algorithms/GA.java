package algorithms;

import Utility.RandomUtils;
import problems.TSP;
import visualization.TSPVisualization;

import javax.swing.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class GA {

    int popSize;
    double cr; //crossover probability
    double pm; //mutation probability

    ArrayList<TSP.Tour> population;
    ArrayList<TSP.Tour> offspring;

    public GA(int popSize, double cr, double pm) {
        this.popSize = popSize;
        this.cr = cr;
        this.pm = pm;
    }

    public TSP.Tour execute(TSP problem) {
        population = new ArrayList<>();
        offspring = new ArrayList<>();
        TSP.Tour best = null;
        TSPVisualization tspvis = new TSPVisualization();

        for (int i = 0; i < popSize; i++) {
            TSP.Tour newTour = problem.generateTour();
            problem.evaluate(newTour);
            population.add(newTour);
            //TODO shrani najboljšega (best) ---> DONE

            if(best == null){
                best = newTour.clone();
            }
            else if(best.getDistance() > newTour.getDistance()){
                best = newTour.clone();
            }
        }

        while (problem.getNumberOfEvaluations() < problem.getMaxEvaluations()) {

            //elitizem - poišči najboljšega in ga dodaj v offspring in obvezno uporabi clone()
            offspring.add(best.clone());
            while (offspring.size() < popSize) {
                TSP.Tour parent1 = tournamentSelection();
                TSP.Tour parent2 = tournamentSelection();
                //TODO preveri, da starša nista enaka --> DONE

                if(parent1 == parent2){
                    do {
                        parent2 = tournamentSelection();
                    }while (parent1 == parent2);
                }

                if (RandomUtils.nextDouble() < cr) {
                    TSP.Tour[] children = pmx(parent1, parent2);
                    offspring.add(children[0]);
                    if (offspring.size() < popSize)
                        offspring.add(children[1]);
                } else {
                    offspring.add(parent1.clone());
                    if (offspring.size() < popSize)
                        offspring.add(parent2.clone());
                }
            }

            for (TSP.Tour off : offspring) {
                if (RandomUtils.nextDouble() < pm) {
                    swapMutation(off);
                }
                problem.evaluate(off);
                if(best.getDistance() > off.getDistance()){
                    best = off.clone();
                    TSP.Tour bestDraw = off.clone();
                    SwingUtilities.invokeLater(() -> {
                        tspvis.updateTour(bestDraw);
                    });
                }
            }

            //TODO ovrednoti populacijo in shrani najboljšega (best) --> DONE
            //implementacijo lahko naredimo bolj učinkovito tako, da overdnotimo samo tiste, ki so se spremenili (mutirani in križani potomci)

            population = new ArrayList<>(offspring);
            offspring.clear();
        }
        return best;
    }

    private void swapMutation(TSP.Tour off) {
        //izvedi mutacijo
        int i = RandomUtils.nextInt(off.getPath().length);
        int j;

        do {
            j = RandomUtils.nextInt(off.getPath().length);
        } while (i == j);

        TSP.City[] cities = off.getPath();
        TSP.City c = cities[i];
        off.setCity(i,cities[j]);
        off.setCity(j,c);
    }

    private TSP.Tour[] pmx(TSP.Tour parent1, TSP.Tour parent2) {
        //izvedi pmx križanje, da ustvariš dva potomca
        int cities = parent1.getPath().length;
        int section11 = RandomUtils.nextInt(cities);
        int section12 = RandomUtils.nextInt(cities);

        if(section11 > section12){
            int s = section12;
            section12 = section11;
            section11 = s;
        }

        TSP.Tour p1 = parent1.clone(); //potomec 1
        TSP.Tour p2 = parent2.clone(); //potomec 2

        TSP.Tour[] children = {p1,p2};

        TSP.City[] c1 = p1.getPath();
        TSP.City[] c2 = p2.getPath();

        for(int i = section11; i <= section12; i++){
            TSP.City c = c1[i];
            c1[i] = c2[i];
            c2[i] = c;
        }

        for(int i = 0; i < cities; i++){
            boolean pathExist1 = pathExists(c1,c1[i],section11,section12);
            boolean pathExist2 = pathExists(c2,c2[i],section11,section12);
            if((i < section11 || i > section12) && (pathExist1 || pathExist2)){
                boolean cityExists1 = true;
                boolean cityExists2 = true;
                TSP.City cityExist1 = c1[i];
                TSP.City cityExist2 = c2[i];
                while (cityExists1 || cityExists2){
                    // find city between section 11 and section 12
                    for(int s = section11; s <= section12; s++){
                        if(cityExist1.index == c1[s].index){
                            cityExist1 = c2[s];
                        }
                        if(cityExist2.index == c2[s].index){
                            cityExist2 = c1[s];
                        }
                    }

                    if(!pathExists(c1,cityExist1,section11,section12)){
                        cityExists1 = false;
                    }
                    if(!pathExists(c2,cityExist2,section11,section12)){
                        cityExists2 = false;
                    }
                }
                if(pathExist1){
                    c1[i] = cityExist1;
                }
                if(pathExist2){
                    c2[i] = cityExist2;
                }
            }
        }

        p1.setPath(c1);
        p2.setPath(c2);

        return children;
    }

    private TSP.Tour tournamentSelection() {
        // naključno izberi dva RAZLIČNA posameznika in vrni boljšega
        TSP.Tour s1 = population.get(RandomUtils.nextInt(popSize));
        TSP.Tour s2;

        do {
            s2 = population.get(RandomUtils.nextInt(popSize));
        } while (s1 == s2);

        return s1.getDistance() > s2.getDistance() ? s2 : s1;
    }

    private boolean pathExists(TSP.City[] path, TSP.City city, int section11, int section12){
        for(int i = section11; i <= section12; i++){
            if(path[i].index == city.index) return true;
        }
        return false;
    }

    private boolean isValidTour(TSP.Tour tour) { //for debugging pmx algorithm
        Set<Integer> cities = new HashSet<>();

        for (TSP.City city : tour.getPath()) {
            if (!cities.add(city.index)) {
                return false;
            }
        }

        return cities.size() == tour.getPath().length;
    }
}
