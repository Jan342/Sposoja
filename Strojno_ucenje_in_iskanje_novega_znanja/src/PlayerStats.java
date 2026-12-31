import com.google.gson.annotations.SerializedName;

public record PlayerStats(
        @SerializedName("current_league") String currentLeague,
        @SerializedName("matches_won_pct") double matchesWonPct,
        @SerializedName("sets_won_pct") double setsWonPct,
        @SerializedName("games_won_pct") double gamesWonPct,
        @SerializedName("hold_pct") double holdPct,
        @SerializedName("break_pct") double breakPct,
        @SerializedName("aces_pct") double acesPct,
        @SerializedName("double_faults_pct") double doubleFaultsPct,
        @SerializedName("first_serve_pct") double firstServePct,
        @SerializedName("serve_points_won_pct") double servePointsWonPct,
        @SerializedName("return_points_won_pct") double returnPointsWonPct
) {}