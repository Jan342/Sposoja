package problems;

import Utility.RandomUtils;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class TSP {

    enum DistanceType {EUCLIDEAN, WEIGHTED}

    public class City {
        public int index;
        public double x, y;
    }

    public class Tour {

        double distance;
        int dimension;
        City[] path;

        public Tour(Tour tour) {
            distance = tour.distance;
            dimension = tour.dimension;
            path = tour.path.clone();
        }

        public Tour(int dimension) {
            this.dimension = dimension;
            path = new City[dimension];
            distance = Double.MAX_VALUE;
        }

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

    String name;
    City start;
    List<City> cities = new ArrayList<>();
    int numberOfCities;
    double[][] weights;
    DistanceType distanceType = DistanceType.EUCLIDEAN;
    int numberOfEvaluations, maxEvaluations;


    public TSP(String path, int maxEvaluations) {
        loadData(path);
        numberOfEvaluations = 0;
        this.maxEvaluations = maxEvaluations;
    }

    public void evaluate(Tour tour) {
        double distance = 0;
        distance += calculateDistance(start, tour.getPath()[0]);
        for (int index = 0; index < numberOfCities; index++) {
            if (index + 1 < numberOfCities)
                distance += calculateDistance(tour.getPath()[index], tour.getPath()[index + 1]);
            else
                distance += calculateDistance(tour.getPath()[index], start);
        }
        tour.setDistance(distance);
        numberOfEvaluations++;
    }

    private double calculateDistance(City from, City to) {
        //TODO implement  ---> DONE
        return switch (distanceType) {
            case EUCLIDEAN -> Math.sqrt(Math.pow(from.x - to.x, 2) + Math.pow(from.y - to.y, 2));
            case WEIGHTED -> weights[from.index - 1][to.index - 1];
            default -> Double.MAX_VALUE;
        };
    }

    public Tour generateTour() {
        //TODO generate random tour, use RandomUtils --> DONE
        Tour randomTour = new Tour(cities.size());
        ArrayList<City> citiesCopy = new ArrayList<>(cities);
        int citiesCounter = randomTour.dimension;
        //randomTour.path[0] = start;
        //citiesCopy.remove(start);

        int index = 0;
        while (citiesCounter > 0){
            int chosenCity = RandomUtils.nextInt(citiesCounter);
            City c = citiesCopy.get(chosenCity);
            randomTour.setCity(index,c);
            index++;
            citiesCounter--;
            citiesCopy.remove(chosenCity);
        }
        return randomTour;
    }

    private void loadData(String path) {
        //TODO set starting city, which is always at index 0 --> DONE

        InputStream inputStream = TSP.class.getClassLoader().getResourceAsStream(path);
        if(inputStream == null) {
            System.err.println("File "+path+" not found!");
            return;
        }

        List<String> lines = new ArrayList<>();
        try(BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {

            String line = br.readLine();
            while (line != null) {
                lines.add(line);
               line = br.readLine();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        //System.out.println(lines);

        boolean read_edge_weight_section = false;
        boolean read_node_coord_section = false;
        boolean read_display_data = false;
        ArrayList<String> parsed_data = new ArrayList<>();
        int index_city = 0;
        for(String l : lines){
            String[] d = l.split(":");
            if(d.length > 1){
                String title = d[0].strip();
                String value = d[1].strip();
                switch (title) {
                    case "NAME" -> name = value;
                    case "DIMENSION" -> numberOfCities = Integer.parseInt(value);
                    case "EDGE_WEIGHT_TYPE" -> {
                        if (value.equals("EXPLICIT")) {
                            distanceType = DistanceType.WEIGHTED;
                        }
                    }
                    case "EDGE_WEIGHT_FORMAT" -> {
                        if (value.equals("FULL_MATRIX")) {
                            weights = new double[numberOfCities][numberOfCities];
                        }
                    }
                }
            }
            else if(d[0].strip().equals("EDGE_WEIGHT_SECTION")){
                read_edge_weight_section = true;
            }
            else if(d[0].strip().equals("NODE_COORD_SECTION")){
                read_node_coord_section = true;
            }
            else if(d[0].strip().equals("DISPLAY_DATA_SECTION")){
                read_display_data = true;
            }
            else if(d[0].strip().equals("EOF")){
                start = cities.getFirst();
            }
            else if(read_edge_weight_section){
                String[] ws = d[0].strip().split(" ");
                int pos_c = 0;
                for(int w = 0; w < ws.length; w++){
                    if(ws[w].isEmpty()) continue;
                    weights[index_city][pos_c++] = Double.parseDouble(ws[w].strip());
                }
                index_city++;
                if(index_city == numberOfCities)
                    read_edge_weight_section = false;
            }
            else if(read_node_coord_section || read_display_data){
                String[] city = d[0].strip().split(" ");
                for (String s : city) {
                    if (!s.isBlank())
                        parsed_data.add(s.strip());
                }
                City c = new City();
                c.index = Integer.parseInt(parsed_data.getFirst());
                c.x = Double.parseDouble(parsed_data.get(1));
                c.y = Double.parseDouble(parsed_data.get(2));
                cities.add(c);
                parsed_data.clear();
            }
        }
    }

    public int getMaxEvaluations() {
        return maxEvaluations;
    }

    public int getNumberOfEvaluations() {
        return numberOfEvaluations;
    }
}
