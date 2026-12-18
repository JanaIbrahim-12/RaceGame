package ui;

import app.GameConfig;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;
import org.jetbrains.annotations.NotNull;
import players.PlayerInput;

final class ControlsBar {
    private ControlsBar() {}

    @org.jetbrains.annotations.NotNull
    static Pane create() {
        HBox root = new HBox(20);
        root.setPrefSize(GameConfig.DESIGN_WIDTH, GameConfig.CONTROLS_HEIGHT);
        root.setMinSize(GameConfig.DESIGN_WIDTH, GameConfig.CONTROLS_HEIGHT);
        root.setMaxSize(GameConfig.DESIGN_WIDTH, GameConfig.CONTROLS_HEIGHT);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #10141a; -fx-border-color: #29313b; -fx-border-width: 1 0 0 0;");

        HBox shared = new HBox(8,
                control("ESC", "PAUSE"),
                control("F1", "DEBUG"),
                control("F11", "FULLSCREEN"));
        shared.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                player("P1", Ui.P1, PlayerInput.P1),
                divider(),
                shared,
                divider(),
                player("P2", Ui.P2, PlayerInput.P2));
        root.setMouseTransparent(true);
        return root;
    }

    private static @NotNull HBox player(String name, Color color, @NotNull PlayerInput input) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER);
        row.getChildren().addAll(
                badge(name, color),
                control(input.accelerateLabel(), "ACCEL"),
                control(input.brakeLabel(), "BRAKE"),
                control(input.leftLabel(), "LEFT"),
                control(input.rightLabel(), "RIGHT"),
                control(input.handbrakeLabel(), "HANDBRAKE"),
                control(input.nitroLabel(), "NITRO"),
                control(input.respawnLabel(), "RESPAWN"));
        return row;
    }

    private static @NotNull StackPane badge(String name, Color color) {
        Polygon shape = Ui.slant(40, 26, 8);
        shape.setFill(color);
        Text label = Ui.text(name, Ui.display(16), Color.web("#0c0e12"));
        StackPane badge = new StackPane(shape, label);
        badge.setMinSize(40, 26);
        badge.setMaxSize(40, 26);
        return badge;
    }

    private static @NotNull VBox control(String key, String caption) {
        VBox box = new VBox(2, Ui.keyCap(key), Ui.text(caption, Ui.text(9, true), Ui.MUTED));
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private static @NotNull Region divider() {
        Region r = new Region();
        r.setMinSize(1, 36);
        r.setMaxSize(1, 36);
        r.setStyle("-fx-background-color: #303946;");
        return r;
    }
}
