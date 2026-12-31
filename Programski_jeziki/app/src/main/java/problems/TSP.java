package problems;

import Utility.RandomUtils;

// Različica za Android: namesto datoteke dobi matriko izbranih krajev
public class TSP {

    public static class City {
        public int index;
    }

    public static class Tour {
        private double distance = Double.MAX_VALUE;
        private City[] path;

        public Tour(int dimension) {
            path = new City[dimension];
        }

        public Tour(Tour tour) {
            distance = tour.distance;
            path = tour.path.clone();
        }

        @Override
        public Tour clone() {
            return new Tour(this);
        }

        public double getDistance() {
            return distance;
        }

        public void setDistance(double distance) {
            this.distance = distance;
        }

        public City[] getPath() {
            return path;
        }

        public void setPath(City[] path) {
            this.path = path.clone();
        }

        public void setCity(int index, City city) {
            path[index] = city;
            distance = Double.MAX_VALUE;
        }
    }

    private final double[][] weights;
    private final City[] cities;
    private final int maxEvaluations;
    private int numberOfEvaluations = 0;

    public TSP(double[][] weights, int maxEvaluations) {
        this.weights = weights;
        this.maxEvaluations = maxEvaluations;
        cities = new City[weights.length];
        for (int i = 0; i < cities.length; i++) {
            cities[i] = new City();
            cities[i].index = i;
        }
    }

    public void evaluate(Tour tour) {
        City[] path = tour.getPath();
        double distance = 0;
        for (int i = 0; i < path.length; i++) {
            City next = path[(i + 1) % path.length]; // zadnji se vrne na prvega
            distance += weights[path[i].index][next.index];
        }
        tour.setDistance(distance);
        numberOfEvaluations++;
    }

    public Tour generateTour() {
        City[] path = cities.clone();
        for (int i = path.length - 1; i > 0; i--) {
            int j = RandomUtils.nextInt(i + 1);
            City c = path[i];
            path[i] = path[j];
            path[j] = c;
        }
        Tour tour = new Tour(path.length);
        tour.setPath(path);
        return tour;
    }

    public int getMaxEvaluations() {
        return maxEvaluations;
    }

    public int getNumberOfEvaluations() {
        return numberOfEvaluations;
    }
}