package ui;

import javafx.scene.Cursor;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import java.util.function.Consumer;

final class ToggleSwitch extends StackPane {
    private final Rectangle track = new Rectangle(60, 28);
    private final Circle knob = new Circle(11, Color.WHITE);
    private boolean on;

    ToggleSwitch(boolean initial, Consumer<Boolean> onChange) {
        track.setArcWidth(28); track.setArcHeight(28);
        getChildren().addAll(track, knob);
        setPrefSize(60, 28); setMinSize(60, 28); setMaxSize(60, 28);
        setCursor(Cursor.HAND);
        on = initial;
        refresh();
        setOnMouseClicked(e -> { on = !on; refresh(); onChange.accept(on); });
    }

    private void refresh() {
        track.setFill(on ? Ui.ACCENT : Ui.LINE);
        knob.setFill(on ? Color.web("#16120a") : Ui.MUTED);
        knob.setTranslateX(on ? 15 : -15);
    }
}
