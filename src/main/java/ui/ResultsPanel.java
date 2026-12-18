package ui;

import app.GameConfig;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import players.Player;
import race.RaceResult;
import race.RaceTimer;
import java.util.List;

final class ResultsPanel extends StackPane {
    ResultsPanel(RaceResult result, int laps, Runnable primary, Runnable menu) {
        boolean draw = result.isDraw();
        Player winner = result.getWinner();
        Color color = draw ? Ui.ACCENT : Ui.playerColor(winner.getIndex());

        Rectangle dim = new Rectangle(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT, Color.web("#06080b", 0.74));
        VBox box = new VBox(16);
        box.setMaxSize(780, javafx.scene.layout.Region.USE_PREF_SIZE);
        box.setPadding(new Insets(30, 40, 30, 40));
        box.setStyle("-fx-background-color: #1b2026; -fx-border-color: " + Ui.hex(color) + "; -fx-border-width: 0 0 0 8;");

        box.getChildren().add(Ui.text(draw ? "Result" : "Winner", Ui.text(16, true), Ui.MUTED));
        box.getChildren().add(Ui.text(draw ? "Draw" : winner.getName(), Ui.display(64), color));
        HBox summary;
        if (draw) {
            double fastest = -1;
            for (Player p : result.getStandings()) {
                double lap = p.getBestLap();
                if (lap >= 0 && (fastest < 0 || lap < fastest)) fastest = lap;
            }
            summary = new HBox(40,
                    stat("Total time", RaceTimer.format(result.getRaceTime()), Ui.mono(40)),
                    stat("Best lap", RaceTimer.format(fastest), Ui.mono(26)));
        } else {
            summary = new HBox(40,
                    stat("Total time", RaceTimer.format(result.getRaceTime()), Ui.mono(40)),
                    stat("Vehicle", winner.getVehicle().getName(), Ui.text(26, true)),
                    stat("Best lap", RaceTimer.format(winner.getBestLap()), Ui.mono(26)));
        }
        summary.setAlignment(Pos.BOTTOM_LEFT);
        box.getChildren().add(summary);

        GridPane table = new GridPane();
        table.setHgap(26);
        table.setVgap(8);
        table.setPadding(new Insets(14, 0, 6, 0));
        String[] heads = {"Pos", "Driver", "Vehicle", "Laps", "Time"};
        for (int c = 0; c < heads.length; c++) table.add(Ui.text(heads[c], Ui.text(13, true), Ui.MUTED), c, 0);
        List<Player> standings = result.getStandings();
        for (int r = 0; r < standings.size(); r++) {
            Player p = standings.get(r);
            Color pc = Ui.playerColor(p.getIndex());
            table.add(Ui.text(result.getPlace(p) == 1 ? "1st" : "2nd", Ui.text(18, true), pc), 0, r + 1);
            table.add(Ui.text(p.getName(), Ui.text(18, true), Ui.TEXT), 1, r + 1);
            table.add(Ui.text(p.getVehicle().getName(), Ui.text(16, false), Ui.MUTED), 2, r + 1);
            table.add(Ui.text(p.getCompletedLaps() + "/" + laps, Ui.mono(16), Ui.TEXT), 3, r + 1);
            table.add(Ui.text(p.hasFinished() ? RaceTimer.format(p.getFinishTime()) : "DNF", Ui.mono(16), Ui.TEXT), 4, r + 1);
        }
        box.getChildren().add(table);

        HBox buttons = new HBox(18,
                new SkewButton("Restart", true, 260, 58, false, primary),
                new SkewButton("Back to menu", false, 260, 58, false, menu));
        box.getChildren().add(buttons);
        box.getChildren().add(Ui.text("Enter restart   \u00b7   Esc menu", Ui.text(13, false), Ui.MUTED));

        getChildren().addAll(dim, box);
        setPrefSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
    }

    private static VBox stat(String caption, String value, javafx.scene.text.Font font) {
        return new VBox(2, Ui.text(caption, Ui.text(13, true), Ui.MUTED), Ui.text(value, font, Ui.TEXT));
    }
}
