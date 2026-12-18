package ui;

import javafx.scene.Cursor;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import java.util.function.Consumer;

final class SliderBar extends Pane {
    private static final double W = 320;
    private final Rectangle fill = new Rectangle(0, 10, 0, 8);
    private final Circle knob = new Circle(12, Ui.TEXT);
    private final Consumer<Double> onChange;
    private final Runnable onRelease;

    SliderBar(double initial, Consumer<Double> onChange, Runnable onRelease) {
        this.onChange = onChange;
        this.onRelease = onRelease;
        Rectangle back = new Rectangle(0, 10, W, 8);
        back.setArcWidth(8); back.setArcHeight(8); back.setFill(Ui.LINE);
        fill.setArcWidth(8); fill.setArcHeight(8); fill.setFill(Ui.ACCENT);
        knob.setCenterY(14);
        knob.setStroke(Ui.ACCENT);
        knob.setStrokeWidth(3);
        getChildren().addAll(back, fill, knob);
        setPrefSize(W, 28); setMinSize(W, 28); setMaxSize(W, 28);
        setCursor(Cursor.HAND);
        set(initial);
        setOnMousePressed(e -> update(e.getX()));
        setOnMouseDragged(e -> update(e.getX()));
        setOnMouseReleased(e -> { if (onRelease != null) onRelease.run(); });
    }

    private void update(double x) {
        double v = Math.max(0, Math.min(1, x / W));
        set(v);
        onChange.accept(v);
    }

    private void set(double v) {
        fill.setWidth(W * v);
        knob.setCenterX(Math.max(12, Math.min(W - 12, W * v)));
    }
}
