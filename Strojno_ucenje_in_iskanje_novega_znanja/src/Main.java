import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(3003), 0);
        server.createContext("/api/league", new LeagueAPI(new LeagueClassifier()));
        server.start();

        System.out.println("API: http://localhost:3003/api/league");
    }
}