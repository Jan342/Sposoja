import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Receives player stats from the backend and sends back the league. */
public class LeagueAPI implements HttpHandler {

    private final Gson gson = new Gson();
    private final LeagueClassifier classifier;

    public LeagueAPI(LeagueClassifier classifier) {
        this.classifier = classifier;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            send(ex, 405, new ErrorResponse("use POST"));
            return;
        }
        try {
            PlayerStats stats = receive(ex);
            if (stats == null || stats.currentLeague() == null) {
                send(ex, 400, new ErrorResponse("missing current_league"));
                return;
            }
            String league = classifier.classify(stats);
            send(ex, 200, new LeagueResponse(league));
        } catch (JsonParseException e) {
            send(ex, 400, new ErrorResponse("invalid JSON"));
        } catch (Exception e) {
            send(ex, 500, new ErrorResponse("classification failed"));
        }
    }

    private PlayerStats receive(HttpExchange ex) throws IOException {
        String json = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return gson.fromJson(json, PlayerStats.class);
    }

    private void send(HttpExchange ex, int status, Object response) throws IOException {
        byte[] body = gson.toJson(response).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(status, body.length);
        ex.getResponseBody().write(body);
        ex.close();
    }
}