package ui;

import app.GameManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import objects.Boost;
import objects.Obstacle;
import objects.OilSpill;
import objects.TrackObject;
import objects.TrackObjectKind;
import players.PlayerInput;

public final class HowToPlayScreen implements Screen {
    private final Pane root = Ui.screenBase();

    public HowToPlayScreen(GameManager gm) {
        put(Ui.text("How to play", Ui.display(54), Ui.TEXT), 60, 84);
        put(Ui.text("Two players, one keyboard. Both can steer at the same time.", Ui.text(15, false), Ui.MUTED), 62, 114);

        SkewButton back = new SkewButton("Back", true, 220, 52, gm::showMainMenu);
        back.setLayoutX(1000); back.setLayoutY(52);

        Pane p1 = ControlCard.create(PlayerInput.P1, "Player 1", Ui.P1);
        p1.setLayoutX(60); p1.setLayoutY(146);
        Pane p2 = ControlCard.create(PlayerInput.P2, "Player 2", Ui.P2);
        p2.setLayoutX(440); p2.setLayoutY(146);

        VBox rules = panel(
                Ui.text("How a lap works", Ui.text(18, true), Ui.TEXT),
                wrapped("Pass every checkpoint in order, then cross the finish line. That is one lap.", 350),
                wrapped("Driving back and forth over the line adds nothing, and neither does driving through a gate the wrong way.", 350),
                wrapped("Grass slows you down. Walls slow you down more. Stuck? Respawn puts you back on the road.", 350),
                wrapped("The first player to finish the chosen number of laps wins.", 350));
        rules.setLayoutX(820); rules.setLayoutY(146); rules.setPrefWidth(400); rules.setPrefHeight(ControlCard.HEIGHT);

        VBox other = panel(
                Ui.text("Other keys", Ui.text(18, true), Ui.TEXT),
                keyLine("Esc", "Pause the race"),
                keyLine("F1", "Show gates and hit circles"),
                keyLine("F11", "Full screen"));
        other.setLayoutX(60); other.setLayoutY(520); other.setPrefWidth(360); other.setPrefHeight(200);

        HBox items = new HBox(24,
                legendRow(new Obstacle(0, 0, Obstacle.Style.CONE), TrackObjectKind.OBSTACLE),
                legendRow(new Boost(0, 0, 0), TrackObjectKind.BOOST),
                legendRow(new OilSpill(0, 0), TrackObjectKind.OIL));
        VBox legend = panel(Ui.text("On the track", Ui.text(18, true), Ui.TEXT), items);
        legend.setLayoutX(440); legend.setLayoutY(520); legend.setPrefWidth(780); legend.setPrefHeight(200);

        root.getChildren().addAll(back, p1, p2, rules, other, legend);
    }

    private void put(Text t, double x, double y) { t.setX(x); t.setY(y); root.getChildren().add(t); }

    private static VBox panel(javafx.scene.Node... children) {
        VBox box = new VBox(10, children);
        box.setPadding(new Insets(16, 20, 18, 20));
        box.setStyle("-fx-background-color: rgba(20,24,30,0.94); -fx-border-color: #343c48; -fx-border-width: 0 0 0 5;");
        return box;
    }

    private static Text wrapped(String s, double width) {
        Text t = Ui.text(s, Ui.text(15, false), Ui.MUTED);
        t.setWrappingWidth(width);
        return t;
    }

    private static HBox keyLine(String key, String what) {
        HBox row = new HBox(14, Ui.keyCap(key), Ui.text(what, Ui.text(15, false), Ui.MUTED));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static HBox legendRow(TrackObject sample, TrackObjectKind kind) {
        Group icon = new Group(new TrackObjectView(sample).getNode());
        icon.setScaleX(1.0); icon.setScaleY(1.0);
        Pane iconBox = new Pane(icon);
        iconBox.setMinSize(64, 56); iconBox.setPrefSize(64, 56);
        icon.setLayoutX(32); icon.setLayoutY(28);
        Text name = Ui.text(kind.display(), Ui.text(16, true), Ui.TEXT);
        Text desc = Ui.text(kind.description(), Ui.text(13, false), Ui.MUTED);
        desc.setWrappingWidth(150);
        HBox row = new HBox(8, iconBox, new VBox(2, name, desc));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    @Override public Pane root() { return root; }
}
