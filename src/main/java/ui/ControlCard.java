package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import players.PlayerInput;

final class ControlCard {
    static final double HEIGHT = 350;

    private ControlCard() {}

    static Pane create(PlayerInput in, String title, Color color) {
        VBox card = new VBox(10);
        card.setPrefWidth(360);
        card.setPrefHeight(HEIGHT);
        card.setPadding(new Insets(14, 18, 16, 18));
        card.setStyle("-fx-background-color: rgba(20,24,30,0.94); -fx-border-color: " + Ui.hex(color) + "; -fx-border-width: 0 0 0 5;");

        Text heading = Ui.text(title, Ui.display(24), color);
        card.getChildren().addAll(heading,
                row("Accelerate", in.accelerateLabel()),
                row("Brake and reverse", in.brakeLabel()),
                row("Steer", in.leftLabel(), in.rightLabel()),
                row("Handbrake / drift", in.handbrakeLabel()),
                row("Nitro burst", in.nitroLabel()),
                row("Respawn on track", in.respawnLabel()));
        return card;
    }

    private static HBox row(String caption, String... keys) {
        HBox box = new HBox(6);
        box.setAlignment(Pos.CENTER_LEFT);
        for (String k : keys) box.getChildren().add(Ui.keyCap(k));
        Region gap = new Region();
        gap.setMinWidth(8);
        box.getChildren().addAll(gap, Ui.text(caption, Ui.text(15, false), Ui.MUTED));
        return box;
    }
}
