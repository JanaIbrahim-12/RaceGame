package ui;

import audio.AudioManager;
import javafx.scene.Cursor;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;

public final class SkewButton extends StackPane {
    private final Polygon shape;
    private final Text label;
    private final boolean primary;
    private final Runnable action;
    private boolean hover, pressed;

    public SkewButton(String text, boolean primary, double w, double h, boolean focusable, Runnable action) {
        this.primary = primary;
        this.action = action;
        shape = Ui.slant(w, h, 16);
        label = Ui.text(text, Ui.display(h * 0.42), Color.WHITE);
        getChildren().addAll(shape, label);
        setPrefSize(w, h); setMinSize(w, h); setMaxSize(w, h);
        setCursor(Cursor.HAND);
        setFocusTraversable(focusable);
        setOnMouseEntered(e -> { hover = true; refresh(); });
        setOnMouseExited(e -> { hover = false; pressed = false; refresh(); });
        setOnMousePressed(e -> { pressed = true; refresh(); });
        setOnMouseReleased(e -> { pressed = false; refresh(); });
        setOnMouseClicked(e -> fire());
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) { fire(); e.consume(); }
        });
        focusedProperty().addListener((o, a, b) -> refresh());
        refresh();
    }

    public SkewButton(String text, boolean primary, double w, double h, Runnable action) {
        this(text, primary, w, h, true, action);
    }

    public void setText(String s) { label.setText(s); }

    private void fire() {
        AudioManager.get().playSfx("click");
        action.run();
    }

    private void refresh() {
        Color fill = primary ? Ui.ACCENT : Ui.PANEL_2;
        if (hover) fill = primary ? Ui.ACCENT.brighter() : Color.web("#323b47");
        if (pressed) fill = fill.darker();
        shape.setFill(fill);
        shape.setStroke(isFocused() ? Color.WHITE : (primary ? Ui.ACCENT.darker() : Ui.LINE));
        shape.setStrokeWidth(isFocused() ? 3 : 2);
        label.setFill(primary ? Color.web("#16120a") : Ui.TEXT);
        setTranslateX(hover ? 6 : 0);
    }
}
