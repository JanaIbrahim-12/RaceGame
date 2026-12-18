package ui;

import app.GameConfig;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

final class PausePanel extends StackPane {
    PausePanel(Runnable resume, Runnable restart, Runnable menu) {
        Rectangle dim = new Rectangle(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT, Color.web("#06080b", 0.72));
        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(460, 440);
        box.setStyle("-fx-background-color: #1b2026; -fx-border-color: #ffc21a; -fx-border-width: 0 0 0 6; -fx-padding: 30;");
        box.getChildren().addAll(
                Ui.text("Paused", Ui.display(54), Ui.TEXT),
                Ui.text("Take a breath. The race is waiting.", Ui.text(15, false), Ui.MUTED),
                new SkewButton("Resume", true, 340, 58, false, resume),
                new SkewButton("Restart race", false, 340, 52, false, restart),
                new SkewButton("Back to menu", false, 340, 52, false, menu),
                Ui.text("Esc or P resume   \u00b7   R restart   \u00b7   M menu", Ui.text(13, false), Ui.MUTED));
        getChildren().addAll(dim, box);
        setPrefSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        setVisible(false);
    }
}
