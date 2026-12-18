package race;

import players.Player;
import java.util.List;

public final class RaceResult {
    public static final double TIE_TOLERANCE = 0.001;

    private final Player winner;
    private final List<Player> standings;
    private final double raceTime;

    public RaceResult(Player winner, List<Player> standings, double raceTime) {
        this.winner = winner; this.standings = List.copyOf(standings); this.raceTime = raceTime;
    }

    public Player getWinner() { return winner; }

    public boolean isDraw() { return winner == null; }

    public int getPlace(Player player) {
        if (isDraw()) return 1;
        int index = standings.indexOf(player);
        return index < 0 ? standings.size() : index + 1;
    }

    public List<Player> getStandings() { return standings; }

    public double getRaceTime() { return raceTime; }
}
