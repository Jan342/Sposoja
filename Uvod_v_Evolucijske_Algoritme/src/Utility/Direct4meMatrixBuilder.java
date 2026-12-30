package Utility;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Direct4meMatrixBuilder {

    record Location(int id, String city, String address, String post, double lat, double lon) {}

    private static final String[][] RAW_LOCATIONS = {
        {"1", "Ajdovščina", "Goriška cesta 24", "5270"},
        {"2", "Benedikt", "Čolnikov trg 9", "2234"},
        {"3", "Bled", "Ljubljanska cesta 10", "4260"},
        {"4", "Bohinjska Bistrica", "Trg svobode 2 C", "4264"},
        {"5", "Borovnica", "Molkov trg 12", "1353"},
        {"6", "Bresternica", "Obrobna ulica 1", "2354"},
        {"7", "Brezovica pri Ljubljani", "Podpeška cesta 20", "1351"},
        {"8", "Brežice", "Ulica stare pravde 34", "8250"},
        {"9", "Celje", "Krekov trg 9", "3101"},
        {"10", "Črenšovci", "Ulica Prekmurske čete 14", "9232"},
        {"11", "Črna na Koroškem", "Center 16", "2393"},
        {"12", "Črnomelj", "Kolodvorska cesta 30 A", "8340"},
        {"13", "Dob", "Krtina 144", "1233"},
        {"14", "Dobova", "Ulica bratov Gerjovičev 52", "8257"},
        {"15", "Dravograd", "Trg 4. julija 1", "2370"},
        {"16", "Gorišnica", "Gorišnica 79", "2272"},
        {"17", "Gornja Radgona", "Cesta na Stadion 1", "9250"},
        {"18", "Gornji Grad", "Podsmrečje 20", "3342"},
        {"19", "Gornji Grad", "Attemsov trg 8", "3342"},
        {"20", "Grosuplje", "Partizanska cesta 7", "1290"},
        {"21", "Idrija", "Vodnikova ulica 1", "5280"},
        {"22", "Ivančna Gorica", "Ploščad Osvobodilne fronte 4", "1295"},
        {"23", "Ivanjkovci", "Ivanjkovci 9 B", "2259"},
        {"24", "Izola", "Cankarjev drevored 1", "6310"},
        {"25", "Jesenice", "Cesta Cirila Tavčarja 8", "4271"},
        {"26", "Jesenice na Dolenjskem", "Jesenice 9", "8261"},
        {"27", "Kamnica", "Cesta v Rošpoh 18", "2351"},
        {"28", "Kamnik", "Ljubljanska cesta 14 A", "1241"},
        {"29", "Kidričevo", "Kopališka ulica 2", "2325"},
        {"30", "Kobilje", "Kobilje 30", "9227"},
        {"31", "Kočevje", "Ljubljanska cesta 23", "1330"},
        {"32", "Komenda", "Glavarjeva cesta 39", "1218"},
        {"33", "Koper", "Kolodvorska cesta 9", "6104"},
        {"34", "Kranj", "Dražgoška ulica 8", "4101"},
        {"35", "Kranj", "Škofjeloška cesta 17", "4103"},
        {"36", "Kranj", "Jezerska cesta 41", "4104"},
        {"37", "Kranj", "Ulica Lojzeta Hrovata 2", "4105"},
        {"38", "Kranjska Gora", "Borovška cesta 92", "4280"},
        {"39", "Krško", "Trg Matije Gubca 1", "8271"},
        {"40", "Lenart v Slovenskih goricah", "Partizanska cesta 3", "2230"},
        {"41", "Lendava", "Trg ljudske pravice 7", "9220"},
        {"42", "Lesce", "Alpska cesta 37 B", "4248"},
        {"43", "Ljubljana", "Poljanski nasip 30", "1104"},
        {"44", "Ljubljana", "Pražakova ulica 3", "1106"},
        {"45", "Ljubljana", "Zaloška cesta 57", "1110"},
        {"46", "Ljubljana", "Dunajska cesta 141", "1113"},
        {"47", "Ljubljana", "Riharjeva ulica 38", "1115"},
        {"48", "Ljubljana", "Vodnikova cesta 235", "1117"},
        {"49", "Ljubljana", "Resljeva cesta 14", "1124"},
        {"50", "Ljubljana", "Letališka cesta 12", "1122"},
        {"51", "Ljubljana", "Tacenska cesta 94", "1133"},
        {"52", "Ljubljana", "Hrvaška ulica 8", "1122"},
        {"53", "Ljubljana", "Ob železnici 22", "1110"},
        {"54", "Ljubljana", "Hranilniška ulica 1", "1116"},
        {"55", "Ljubljana", "Dunajska cesta 145", "1113"},
        {"56", "Ljubljana", "Litijska cesta 140", "1119"},
        {"57", "Ljubljana", "Tehnološki park 22a", "1125"},
        {"58", "Ljubljana", "Tržaška cesta 89", "1111"},
        {"59", "Ljubljana", "Cesta dveh cesarjev 73", "1123"},
        {"60", "Ljubljana", "Cesta dveh cesarjev 71", "1123"},
        {"61", "Ljubljana - Črnuče", "Dunajska cesta 361", "1231"},
        {"62", "Ljubljana - Polje", "Zadobrovška cesta 14", "1260"},
        {"63", "Ljubljana - Šentvid", "Prušnikova ulica 2", "1210"},
        {"64", "Makole", "Makole 37", "2321"},
        {"65", "Malečnik", "Malečnik 56", "2229"},
        {"66", "Maribor", "Dominkuševa ulica 4", "2116"},
        {"67", "Maribor", "Istrska ulica 49", "2104"},
        {"68", "Maribor", "Gosposvetska cesta 83", "2101"},
        {"69", "Maribor", "Gosposvetska cesta 84", "2101"},
        {"70", "Maribor", "Pohorska ulica 21a", "2115"},
        {"71", "Maribor", "Prvomajska ulica 35", "2105"},
        {"72", "Maribor", "Radvanjska cesta 63", "2103"},
        {"73", "Maribor", "Razlagova ulica 3", "2116"},
        {"74", "Maribor", "Šarhova ulica 53", "2106"},
        {"75", "Maribor", "Šarhova ulica 59 A", "2106"},
        {"76", "Maribor", "Tyrševa ulica 23", "2101"},
        {"77", "Maribor", "Ulica heroja Šlandra 15", "2116"},
        {"78", "Mengeš", "Trdinov trg 8 A", "1234"},
        {"79", "Metlika", "Naselje Borisa Kidriča 2", "8330"},
        {"80", "Mirna", "Cesta na Fužine 3", "8233"},
        {"81", "Moravče", "Vegova ulica 1", "1251"},
        {"82", "Mozirje", "Savinjska cesta 3", "3330"},
        {"83", "Murska Sobota", "Trg Zmage 6", "9101"},
        {"84", "Murska Sobota", "Ulica Štefana Kovača 43", "9101"},
        {"85", "Muta", "Glavni trg 31", "2366"},
        {"86", "Naklo", "Glavna cesta 24", "4202"},
        {"87", "Nova Gorica", "Kidričeva ulica 19", "5101"},
        {"88", "Nova Gorica", "Industrijska cesta 9", "5102"},
        {"89", "Novo mesto", "Ulica Slavka Gruma 7", "8102"},
        {"90", "Novo mesto", "Novi trg 7", "8105"},
        {"91", "Ormož", "Poštna ulica 2", "2270"},
        {"92", "Petrovci", "Gornji Petrovci 40 E", "9203"},
        {"93", "Polzela", "Malteška cesta 38", "3313"},
        {"94", "Postojna", "Ulica 1. maja 2 A", "6230"},
        {"95", "Preddvor", "Šiška 1", "4205"},
        {"96", "Prevalje", "Trg 32 A", "2391"},
        {"97", "Ptuj", "Mariborska Cesta 19", "2251"},
        {"98", "Rače", "Ljubljanska cesta 14", "2327"},
        {"99", "Radenci", "Panonska cesta 5", "9252"},
        {"100", "Ravne na Koroškem", "Trg svobode 19", "2390"},
        {"101", "Ribnica", "Kolodvorska ulica 2", "1310"},
        {"102", "Selnica ob Dravi", "Slovenski trg 4", "2352"},
        {"103", "Sevnica", "Trg svobode 9", "8290"},
        {"104", "Sežana", "Partizanska cesta 48 A", "6210"},
        {"105", "Slovenj Gradec", "Kidričeva ulica 3a", "2380"},
        {"106", "Spodnji Duplek", "Cesta k Dravi 5", "2241"},
        {"107", "Šempeter pri Gorici", "Vrtojbenska cesta 19 C", "5290"},
        {"108", "Šenčur", "Gasilska cesta 2 A", "4208"},
        {"109", "Šentjernej", "Prvomajska cesta 3", "8310"},
        {"110", "Šentjur", "Mestni trg 5a", "3230"},
        {"111", "Škofja Loka", "Kapucinski trg 14", "4221"},
        {"112", "Šmarje pri Jelšah", "Aškerčev trg 26", "3240"},
        {"113", "Tolmin", "Trg maršala Tita 10", "5220"},
        {"114", "Trbovlje", "Trg revolucije 27", "1420"},
        {"115", "Trbovlje", "Trg Franca Fakina 4", "1422"},
        {"116", "Trebnje", "Goliev trg 11", "8210"},
        {"117", "Tržič", "Predilniška cesta 10", "4290"},
        {"118", "Velenje", "Kidričeva cesta 2a", "3320"},
        {"119", "Vrhnika", "Poštna ulica 2", "1360"},
        {"120", "Vrhnika", "Tržaška cesta 32", "1360"},
        {"121", "Zagorje ob Savi", "Cesta zmage 28", "1410"},
        {"122", "Zgornja Polskava", "Mariborska ulica 26", "2314"},
        {"123", "Žalec", "Ulica heroja Staneta 1", "3310"},
        {"124", "Železniki", "Na Kresu 1", "4228"},
        {"125", "Žiri", "Trg svobode 1", "4226"},
        {"126", "Žirovnica", "Žirovnica 4", "4274"}
    };

    private static final Pattern LAT_PATTERN = Pattern.compile("\"lat\":\"([^\"]+)\"");
    private static final Pattern LON_PATTERN = Pattern.compile("\"lon\":\"([^\"]+)\"");

    public static void main(String[] args) throws Exception {
        Path resourcesDir = Path.of("resources");
        Files.createDirectories(resourcesDir);
        Path csvPath = resourcesDir.resolve("direct4me_locations.csv");

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();

        List<Location> locations;
        if (Files.exists(csvPath)) {
            System.out.println("Nalagam obstojece koordinate iz " + csvPath);
            locations = loadCsv(csvPath);
        } else {
            System.out.println("Geokodiranje " + RAW_LOCATIONS.length + " lokacij prek Nominatim API.");
            locations = geocodeAll(client);
            saveCsv(csvPath, locations);
        }

        int n = locations.size();
        double[][] distances = new double[n][n];
        double[][] durations = new double[n][n];

        System.out.println("Pridobivam asimetricni FULL_MATRIX prek OSRM Table API za " + n + " lokacij.");
        fetchOsrmMatrices(client, locations, distances, durations);

        writeTspFile(
                resourcesDir.resolve("direct4me_distance.tsp"),
                "direct4me_distance",
                "Direct4.me paketniki - cestne razdalje v metrih ",
                locations,
                distances
        );
        writeTspFile(
                resourcesDir.resolve("direct4me_time.tsp"),
                "direct4me_time",
                "Direct4.me paketniki - casi voznje v sekundah ",
                locations,
                durations
        );

        System.out.println("Ustvarjene datoteke v " + resourcesDir.toAbsolutePath());
    }

    private static List<Location> geocodeAll(HttpClient client) throws Exception {
        List<Location> result = new ArrayList<>();
        for (String[] row : RAW_LOCATIONS) {
            int id = Integer.parseInt(row[0]);
            String city = row[1];
            String address = row[2];
            String post = row[3];
            String cleanCity = city.replaceAll(" - .*", "");

            String[] queries = {
                address + ", " + cleanCity + ", Slovenia",
                address + ", " + post + " " + cleanCity + ", Slovenia",
                cleanCity + ", Slovenia"
            };

            double[] coords = null;
            for (int qIdx = 0; qIdx < queries.length; qIdx++) {
                coords = queryNominatim(client, queries[qIdx]);
                Thread.sleep(1100);
                if (coords != null) {
                    if (qIdx > 0) {
                        System.out.printf("  [%d] Fallback (%d): %s -> %.6f, %.6f%n", id, qIdx, queries[qIdx], coords[0], coords[1]);
                    }
                    break;
                }
            }

            if (coords == null) {
                throw new IllegalStateException("Geokodiranje ni uspelo za: " + id + " " + city + " - " + address);
            }
            result.add(new Location(id, city, address, post, coords[0], coords[1]));
            if (id % 15 == 0 || id == RAW_LOCATIONS.length) {
                System.out.println("Geokodirano: " + id + " / " + RAW_LOCATIONS.length);
            }
        }
        return result;
    }

    private static double[] queryNominatim(HttpClient client, String query) throws IOException, InterruptedException {
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = "https://nominatim.openstreetmap.org/search?q=" + encoded + "&countrycodes=si&format=json&limit=1";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "Direct4meATSPStudentProject/1.0")
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) return null;

        Matcher latM = LAT_PATTERN.matcher(resp.body());
        Matcher lonM = LON_PATTERN.matcher(resp.body());
        if (latM.find() && lonM.find()) {
            return new double[]{Double.parseDouble(latM.group(1)), Double.parseDouble(lonM.group(1))};
        }
        return null;
    }

    private static void fetchOsrmMatrices(
            HttpClient client,
            List<Location> locations,
            double[][] distances,
            double[][] durations
    ) throws Exception {
        int n = locations.size();
        StringBuilder coordsBuilder = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) coordsBuilder.append(';');
            coordsBuilder.append(String.format(Locale.US, "%.6f,%.6f", locations.get(i).lon(), locations.get(i).lat()));
        }
        String allCoords = coordsBuilder.toString();

        int blockSize = 45;
        for (int sStart = 0; sStart < n; sStart += blockSize) {
            int sEnd = Math.min(n, sStart + blockSize);
            String sources = joinIndices(sStart, sEnd);

            for (int dStart = 0; dStart < n; dStart += blockSize) {
                int dEnd = Math.min(n, dStart + blockSize);
                String destinations = joinIndices(dStart, dEnd);

                String url = "https://router.project-osrm.org/table/v1/driving/" + allCoords
                        + "?annotations=distance,duration&sources=" + sources + "&destinations=" + destinations;

                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("User-Agent", "Direct4meATSPStudentProject/1.0")
                        .timeout(Duration.ofSeconds(30))
                        .GET()
                        .build();

                HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() != 200) {
                    throw new IllegalStateException("OSRM napaka HTTP " + resp.statusCode() + ": " + resp.body());
                }

                double[][] blockDist = parseJsonMatrix(resp.body(), "distances", sEnd - sStart, dEnd - dStart);
                double[][] blockDur = parseJsonMatrix(resp.body(), "durations", sEnd - sStart, dEnd - dStart);

                for (int i = 0; i < sEnd - sStart; i++) {
                    for (int j = 0; j < dEnd - dStart; j++) {
                        distances[sStart + i][dStart + j] = blockDist[i][j];
                        durations[sStart + i][dStart + j] = blockDur[i][j];
                    }
                }
                System.out.printf("OSRM blok [%d..%d) x [%d..%d) koncan.%n", sStart, sEnd, dStart, dEnd);
                Thread.sleep(250);
            }
        }
    }

    private static String joinIndices(int start, int end) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < end; i++) {
            if (i > start) sb.append(';');
            sb.append(i);
        }
        return sb.toString();
    }

    private static double[][] parseJsonMatrix(String json, String fieldName, int rows, int cols) {
        String key = "\"" + fieldName + "\":[[";
        int start = json.indexOf(key);
        if (start < 0) {
            throw new IllegalStateException("Polje " + fieldName + " manjka v OSRM odgovoru.");
        }
        start += key.length() - 2;

        int depth = 0;
        int end = start;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) {
                    end = i + 1;
                    break;
                }
            }
        }

        String matrixText = json.substring(start + 1, end - 1);
        String[] rowStrings = matrixText.split("\\],\\[");
        double[][] out = new double[rows][cols];
        for (int r = 0; r < rows; r++) {
            String cleanRow = rowStrings[r].replace("[", "").replace("]", "");
            String[] vals = cleanRow.split(",");
            for (int c = 0; c < cols; c++) {
                String v = vals[c].trim();
                out[r][c] = v.equals("null") ? 1e9 : Double.parseDouble(v);
            }
        }
        return out;
    }

    private static void saveCsv(Path csvPath, List<Location> locations) throws IOException {
        StringBuilder sb = new StringBuilder("id,city,address,post,lat,lon\n");
        for (Location loc : locations) {
            sb.append(String.format(
                    Locale.US,
                    "%d,\"%s\",\"%s\",\"%s\",%.6f,%.6f%n",
                    loc.id(), loc.city(), loc.address(), loc.post(), loc.lat(), loc.lon()
            ));
        }
        Files.writeString(csvPath, sb.toString(), StandardCharsets.UTF_8);
    }

    private static List<Location> loadCsv(Path csvPath) throws IOException {
        List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
        List<Location> list = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            int id = Integer.parseInt(parts[0]);
            String city = parts[1].replace("\"", "");
            String address = parts[2].replace("\"", "");
            String post = parts[3].replace("\"", "");
            double lat = Double.parseDouble(parts[4]);
            double lon = Double.parseDouble(parts[5]);
            list.add(new Location(id, city, address, post, lat, lon));
        }
        return list;
    }

    private static void writeTspFile(
            Path path,
            String name,
            String comment,
            List<Location> locations,
            double[][] matrix
    ) throws IOException {
        int n = locations.size();
        StringBuilder sb = new StringBuilder();
        sb.append("NAME: ").append(name).append('\n');
        sb.append("TYPE: TSP\n");
        sb.append("COMMENT: ").append(comment).append('\n');
        sb.append("DIMENSION: ").append(n).append('\n');
        sb.append("EDGE_WEIGHT_TYPE: EXPLICIT\n");
        sb.append("EDGE_WEIGHT_FORMAT: FULL_MATRIX\n");
        sb.append("DISPLAY_DATA_TYPE: TWOD_DISPLAY\n");
        sb.append("EDGE_WEIGHT_SECTION\n");

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (j > 0) sb.append(' ');
                sb.append(String.format(Locale.US, "%.1f", matrix[i][j]));
            }
            sb.append('\n');
        }

        sb.append("DISPLAY_DATA_SECTION\n");
        for (Location loc : locations) {
            sb.append(String.format(Locale.US, "%d %.6f %.6f%n", loc.id(), loc.lat(), loc.lon()));
        }
        sb.append("EOF\n");

        Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
    }
}
